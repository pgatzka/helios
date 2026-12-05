package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.SchemaRow;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@StepScope
@RequiredArgsConstructor
public class SchemaProcessor implements ItemProcessor<SchemaRow, SchemaInfoDWO>, StepExecutionListener {

    private final SchemaInfoService schemaInfoService;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    @Override
    public @Nullable SchemaInfoDWO process(@NonNull SchemaRow item) throws Exception {
        Optional<SchemaInfoDRO> schema = schemaInfoService.findByInfoSourceIdAndName(infoSourceId, item.name());
        return schema.map(dro -> new SchemaInfoDWO(dro.id(), dro.infoSourceId(), dro.name())).orElseGet(() -> new SchemaInfoDWO(null, infoSourceId, item.name()));
    }

}
