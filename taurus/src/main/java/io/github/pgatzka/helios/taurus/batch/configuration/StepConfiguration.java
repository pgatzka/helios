package io.github.pgatzka.helios.taurus.batch.configuration;

import io.github.pgatzka.helios.taurus.batch.processor.SchemaProcessor;
import io.github.pgatzka.helios.taurus.batch.row.SchemaRow;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class StepConfiguration {

    @Bean
    Step loadSchemasStep(JobRepository jobRepository, JdbcCursorItemReader<SchemaRow> schemaReader, SchemaProcessor schemaProcessor, ItemWriter<SchemaInfoDWO> schemaWriter, PlatformTransactionManager transactionManager) {
        return new StepBuilder(jobRepository)
                .<SchemaRow, SchemaInfoDWO>chunk(500)
                .transactionManager(transactionManager)
                .reader(schemaReader)
                .processor(schemaProcessor)
                .writer(schemaWriter)
                .build();
    }

}
