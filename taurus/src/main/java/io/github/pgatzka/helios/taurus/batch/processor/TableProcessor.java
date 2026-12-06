package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.TableRow;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.TableInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import io.github.pgatzka.helios.taurus.domain.service.TableInfoService;
import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import io.github.pgatzka.helios.taurus.properties.InfoSourceProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class TableProcessor implements ItemProcessor<TableRow, TableInfoDWO> {

    private final SchemaInfoService schemaInfoService;

    private final TableInfoService tableInfoService;

    private final HeliosProperties properties;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    private @Value("#{jobParameters['infoSourceName']}") String infoSourceName;

    private @Value("#{stepExecution.jobExecution.id}") long jobExecutionId;

    @Override
    public @Nullable TableInfoDWO process(@NonNull TableRow item) throws Exception {
        InfoSourceProperties infoSourceProperties = properties.infoSources().get(infoSourceName);
        if (infoSourceProperties.isSchemaIgnored(item.schemaName())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.schemaName())
                    .addKeyValue("tableName", item.name())
                    .log("Table is skipped as its schema is ignored");
            return null;
        }
        if (infoSourceProperties.isTableIgnored(item.schemaName(), item.name())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.schemaName())
                    .addKeyValue("tableName", item.name())
                    .log("Table is skipped as it is ignored");
            return null;
        }
        SchemaInfoDRO schema = schemaInfoService.getByInfoSourceIdAndName(infoSourceId, item.schemaName());
        Optional<TableInfoDRO> table = tableInfoService.findBySchemaIdAndName(schema.id(), item.name());
        return table.map(dro -> new TableInfoDWO(dro.id(), dro.schemaInfoId(), dro.name(), jobExecutionId)).orElseGet(() -> new TableInfoDWO(null, schema.id(), item.name(), jobExecutionId));
    }

}
