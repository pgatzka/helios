package io.github.pgatzka.helios.taurus.batch.tasklet;

import io.github.pgatzka.helios.taurus.domain.dro.ColumnInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.InfoSourceDRO;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.service.ColumnInfoService;
import io.github.pgatzka.helios.taurus.domain.service.InfoSourceService;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import io.github.pgatzka.helios.taurus.domain.service.TableInfoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@StepScope
@RequiredArgsConstructor
public class CleanupTasklet implements Tasklet {

    private final InfoSourceService infoSourceService;

    private final SchemaInfoService schemaInfoService;

    private final TableInfoService tableInfoService;

    private final ColumnInfoService columnInfoService;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    private @Value("#{stepExecution.jobExecution.id}") long jobExecutionId;

    private int deletedSchemaCount = 0;

    private int deletedTableCount = 0;

    private int deletedColumnCount = 0;

    @Override
    public @Nullable RepeatStatus execute(@NonNull StepContribution contribution, @NonNull ChunkContext chunkContext) throws Exception {
        InfoSourceDRO infoSource = infoSourceService.getById(infoSourceId);

        Map<Long, SchemaInfoDRO> schemas = schemaInfoService.findAllByInfoSourceId(infoSource.id()).stream().collect(Collectors.toMap(SchemaInfoDRO::id, Function.identity()));
        List<SchemaInfoDRO> outdatedSchemas = schemas.values().stream().filter(schema -> schema.jobExecutionId() != jobExecutionId).toList();
        deleteSchemas(outdatedSchemas);

        Map<Long, TableInfoDRO> tables = tableInfoService.findAllBySchemaInfoIds(schemas.keySet()).stream().collect(Collectors.toMap(TableInfoDRO::id, Function.identity()));
        List<TableInfoDRO> outdatedTables = tables.values().stream().filter(table -> table.jobExecutionId() != jobExecutionId).toList();
        deleteTables(outdatedTables);

        Map<Long, ColumnInfoDRO> columns = columnInfoService.findAllByTableInfoIds(tables.keySet()).stream().collect(Collectors.toMap(ColumnInfoDRO::id, Function.identity()));
        List<ColumnInfoDRO> outdatedColumns = columns.values().stream().filter(column -> column.jobExecutionId() != jobExecutionId).toList();
        deleteColumns(outdatedColumns);

        log.atInfo()
                .setMessage("Deleted outdated schemas")
                .addKeyValue("count", deletedSchemaCount)
                .log();

        log.atInfo()
                .setMessage("Deleted outdated tables")
                .addKeyValue("count", deletedTableCount)
                .log();

        log.atInfo()
                .setMessage("Deleted outdated columns")
                .addKeyValue("count", deletedColumnCount)
                .log();

        return RepeatStatus.FINISHED;
    }

    private void deleteSchemas(List<SchemaInfoDRO> schemas) {
        List<Long> ids = schemas.stream().map(SchemaInfoDRO::id).toList();
        List<TableInfoDRO> tables = tableInfoService.findAllBySchemaInfoIds(ids);
        deleteTables(tables);
        deletedSchemaCount += schemaInfoService.deleteByIds(ids);
    }

    private void deleteTables(List<TableInfoDRO> tables) {
        List<Long> ids = tables.stream().map(TableInfoDRO::id).toList();
        List<ColumnInfoDRO> columns = columnInfoService.findAllByTableInfoIds(ids);
        deleteColumns(columns);
        deletedTableCount += tableInfoService.deleteByIds(ids);
    }

    private void deleteColumns(List<ColumnInfoDRO> columns) {
        List<Long> ids = columns.stream().map(ColumnInfoDRO::id).toList();
        deletedColumnCount += columnInfoService.deleteByIds(ids);
    }

}
