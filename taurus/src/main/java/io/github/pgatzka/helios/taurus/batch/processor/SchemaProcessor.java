package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.SchemaRow;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import io.github.pgatzka.helios.taurus.properties.InfoSourceProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class SchemaProcessor implements ItemProcessor<SchemaRow, SchemaInfoDWO>, StepExecutionListener {

    private final SchemaInfoService schemaInfoService;

    private final HeliosProperties properties;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    private @Value("#{jobParameters['infoSourceName']}") String infoSourceName;

    private @Value("#{stepExecution.jobExecution.id}") long jobExecutionId;

    @Override
    public @Nullable SchemaInfoDWO process(@NonNull SchemaRow item) throws Exception {
        InfoSourceProperties infoSourceProperties = properties.infoSources().get(infoSourceName);
        if (infoSourceProperties.isSchemaIgnored(item.name())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.name())
                    .log("Schema is skipped as it is ignored");
            return null;
        }
        Optional<SchemaInfoDRO> schema = schemaInfoService.findByInfoSourceIdAndName(infoSourceId, item.name());
        return schema.map(dro -> new SchemaInfoDWO(dro.id(), dro.infoSourceId(), dro.name(), jobExecutionId)).orElseGet(() -> new SchemaInfoDWO(null, infoSourceId, item.name(), jobExecutionId));
    }

}
