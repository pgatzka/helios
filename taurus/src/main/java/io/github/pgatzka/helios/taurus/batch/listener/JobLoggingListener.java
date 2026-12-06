package io.github.pgatzka.helios.taurus.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
public class JobLoggingListener implements JobExecutionListener {

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        baseEvent(jobExecution).log("Job started");
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        LoggingEventBuilder builder = baseEvent(jobExecution)
                .addKeyValue("endTime", jobExecution.getEndTime())
                .addKeyValue("exitStatus", jobExecution.getExitStatus().getExitCode());

        LocalDateTime startTime = jobExecution.getStartTime();
        if (startTime != null) {
            builder.addKeyValue("durationMs", Duration.between(startTime, LocalDateTime.now()).toMillis());
        }

        builder.log("Job finished");
    }

    private LoggingEventBuilder baseEvent(JobExecution jobExecution) {
        LoggingEventBuilder builder = log.atInfo()
                .addKeyValue("jobName", jobExecution.getJobInstance().getJobName())
                .addKeyValue("jobExecutionId", jobExecution.getId())
                .addKeyValue("startTime", jobExecution.getStartTime());
        jobExecution.getJobParameters()
                .forEach(parameter -> builder.addKeyValue(parameter.name(), parameter.value()));
        return builder;
    }

}