package io.github.pgatzka.helios.taurus.batch.configuration;

import io.github.pgatzka.helios.taurus.batch.listener.JobLoggingListener;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.JobParametersValidator;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobConfiguration {

    @Bean
    Job loadJob(JobRepository jobRepository, JobParametersValidator loadJobValidator, Step prepareLoadStep, Step loadSchemasStep, Step loadTablesStep, Step loadColumnsStep, Step cleanupStep) {
        return new JobBuilder(jobRepository)
                .validator(loadJobValidator)
                .start(prepareLoadStep)
                .next(loadSchemasStep)
                .next(loadTablesStep)
                .next(loadColumnsStep)
                .next(cleanupStep)
                .listener(new JobLoggingListener())
                .build();
    }

}
