package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.ColumnRow;
import io.github.pgatzka.helios.taurus.domain.dro.ColumnInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.ColumnInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.ColumnInfoService;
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
public class ColumnProcessor implements ItemProcessor<ColumnRow, ColumnInfoDWO> {

    private final SchemaInfoService schemaInfoService;

    private final TableInfoService tableInfoService;
    private final ColumnInfoService columnInfoService;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    @Override
    public @Nullable ColumnInfoDWO process(@NonNull ColumnRow item) throws Exception {
        SchemaInfoDRO schema = schemaInfoService.getByInfoSourceIdAndName(infoSourceId, item.schemaName());
        TableInfoDRO table = tableInfoService.getBySchemaIdAndName(schema.id(), item.tableName());
        Optional<ColumnInfoDRO> column = columnInfoService.findByTableInfoIdAndName(table.id(), item.name());
        return column.map(dro -> new ColumnInfoDWO(dro.id(), dro.tableInfoId(), dro.name(), item.type(), item.nullable(), item.length(), item.precision())).orElseGet(() -> new ColumnInfoDWO(null, table.id(), item.name(), item.type(), item.nullable(), item.length(), item.precision()));
    }

}
