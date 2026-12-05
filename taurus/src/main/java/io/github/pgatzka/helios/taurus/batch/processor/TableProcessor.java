package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.TableRow;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.TableInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import io.github.pgatzka.helios.taurus.domain.service.TableInfoService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@JobScope
@RequiredArgsConstructor
public class TableProcessor implements ItemProcessor<TableRow, TableInfoDWO> {

    private final SchemaInfoService schemaInfoService;

    private final TableInfoService tableInfoService;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    @Override
    public @Nullable TableInfoDWO process(@NonNull TableRow item) throws Exception {
        SchemaInfoDRO schema = schemaInfoService.getByInfoSourceIdAndName(infoSourceId, item.schemaName());
        Optional<TableInfoDRO> table = tableInfoService.findBySchemaIdAndName(schema.id(), item.name());
        return table.map(dro -> new TableInfoDWO(dro.id(), dro.schemaInfoId(), dro.name())).orElseGet(() -> new TableInfoDWO(null, schema.id(), item.name()));
    }

}
