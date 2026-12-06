package io.github.pgatzka.helios.taurus.batch.configuration;

import io.github.pgatzka.helios.taurus.batch.listener.StepLoggingListener;
import io.github.pgatzka.helios.taurus.batch.processor.ColumnProcessor;
import io.github.pgatzka.helios.taurus.batch.processor.SchemaProcessor;
import io.github.pgatzka.helios.taurus.batch.processor.TableProcessor;
import io.github.pgatzka.helios.taurus.batch.row.ColumnRow;
import io.github.pgatzka.helios.taurus.batch.row.SchemaRow;
import io.github.pgatzka.helios.taurus.batch.row.TableRow;
import io.github.pgatzka.helios.taurus.batch.tasklet.CleanupTasklet;
import io.github.pgatzka.helios.taurus.domain.dwo.ColumnInfoDWO;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import io.github.pgatzka.helios.taurus.domain.dwo.TableInfoDWO;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class StepConfiguration {

    @Bean
    Step prepareLoadStep(JobRepository jobRepository, Tasklet prepareLoadTasklet) {
        return new StepBuilder(jobRepository)
                .tasklet(prepareLoadTasklet)
                .listener(new StepLoggingListener())
                .build();
    }

    @Bean
    Step loadSchemasStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, JdbcCursorItemReader<SchemaRow> schemaReader, SchemaProcessor schemaProcessor, ItemWriter<SchemaInfoDWO> schemaWriter) {
        return new StepBuilder(jobRepository)
                .<SchemaRow, SchemaInfoDWO>chunk(500)
                .transactionManager(transactionManager)
                .reader(schemaReader)
                .processor(schemaProcessor)
                .writer(schemaWriter)
                .listener(new StepLoggingListener())
                .build();
    }

    @Bean
    Step loadTablesStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, JdbcCursorItemReader<TableRow> tableReader, TableProcessor tableProcessor, ItemWriter<TableInfoDWO> tableWriter) {
        return new StepBuilder(jobRepository)
                .<TableRow, TableInfoDWO>chunk(500)
                .transactionManager(transactionManager)
                .reader(tableReader)
                .processor(tableProcessor)
                .writer(tableWriter)
                .listener(new StepLoggingListener())
                .build();
    }

    @Bean
    Step loadColumnsStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, JdbcCursorItemReader<ColumnRow> columnReader, ColumnProcessor columnProcessor, ItemWriter<ColumnInfoDWO> columnWriter) {
        return new StepBuilder(jobRepository)
                .<ColumnRow, ColumnInfoDWO>chunk(500)
                .transactionManager(transactionManager)
                .reader(columnReader)
                .processor(columnProcessor)
                .writer(columnWriter)
                .listener(new StepLoggingListener())
                .build();
    }

    @Bean
    Step cleanupStep(JobRepository jobRepository, CleanupTasklet cleanupTasklet) {
        return new StepBuilder(jobRepository)
                .tasklet(cleanupTasklet)
                .listener(new StepLoggingListener())
                .build();
    }

}
