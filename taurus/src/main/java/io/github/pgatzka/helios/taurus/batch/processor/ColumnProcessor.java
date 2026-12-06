package io.github.pgatzka.helios.taurus.batch.processor;

import io.github.pgatzka.helios.taurus.batch.row.ColumnRow;
import io.github.pgatzka.helios.taurus.domain.dro.ColumnInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.ColumnInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.ColumnInfoService;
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
public class ColumnProcessor implements ItemProcessor<ColumnRow, ColumnInfoDWO> {

    private final SchemaInfoService schemaInfoService;

    private final TableInfoService tableInfoService;

    private final ColumnInfoService columnInfoService;

    private final HeliosProperties properties;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    private @Value("#{jobParameters['infoSourceName']}") String infoSourceName;

    private @Value("#{stepExecution.jobExecution.id}") long jobExecutionId;

    @Override
    public @Nullable ColumnInfoDWO process(@NonNull ColumnRow item) throws Exception {
        InfoSourceProperties infoSourceProperties = properties.infoSources().get(infoSourceName);
        if (infoSourceProperties.isSchemaIgnored(item.schemaName())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.schemaName())
                    .addKeyValue("tableName", item.name())
                    .log("Table is skipped as its schema is ignored");
            return null;
        }
        if (infoSourceProperties.isTableIgnored(item.schemaName(), item.tableName())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.schemaName())
                    .addKeyValue("tableName", item.tableName())
                    .log("Table is skipped as it is ignored");
            return null;
        }
        if (infoSourceProperties.isColumnIgnored(item.schemaName(), item.tableName(), item.name())) {
            log.atDebug()
                    .addKeyValue("schemaName", item.schemaName())
                    .addKeyValue("tableName", item.tableName())
                    .addKeyValue("columnName", item.name())
                    .log("Column is skipped as it is ignored");
            return null;
        }
        SchemaInfoDRO schema = schemaInfoService.getByInfoSourceIdAndName(infoSourceId, item.schemaName());
        TableInfoDRO table = tableInfoService.getBySchemaIdAndName(schema.id(), item.tableName());
        Optional<ColumnInfoDRO> column = columnInfoService.findByTableInfoIdAndName(table.id(), item.name());
        return column.map(dro -> new ColumnInfoDWO(dro.id(), dro.tableInfoId(), dro.name(), item.type(), item.nullable(), item.length(), item.precision(), jobExecutionId)).orElseGet(() -> new ColumnInfoDWO(null, table.id(), item.name(), item.type(), item.nullable(), item.length(), item.precision(), jobExecutionId));
    }

}
