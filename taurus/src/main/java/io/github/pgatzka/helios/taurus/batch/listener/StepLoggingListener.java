package io.github.pgatzka.helios.taurus.batch.listener;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.slf4j.spi.LoggingEventBuilder;
import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.listener.StepExecutionListener;
import org.springframework.batch.core.step.StepExecution;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
public class StepLoggingListener implements StepExecutionListener {

    @Override
    public void beforeStep(@NonNull StepExecution stepExecution) {
        baseEvent(stepExecution).log("Step started");
    }

    @Override
    public @Nullable ExitStatus afterStep(@NonNull StepExecution stepExecution) {
        LoggingEventBuilder builder = baseEvent(stepExecution)
                .addKeyValue("exitStatus", stepExecution.getExitStatus().getExitCode())
                .addKeyValue("readCount", stepExecution.getReadCount())
                .addKeyValue("writeCount", stepExecution.getWriteCount())
                .addKeyValue("filterCount", stepExecution.getFilterCount())
                .addKeyValue("skipCount", stepExecution.getSkipCount())
                .addKeyValue("commitCount", stepExecution.getCommitCount())
                .addKeyValue("rollbackCount", stepExecution.getRollbackCount());

        LocalDateTime startTime = stepExecution.getStartTime();
        if (startTime != null) {
            builder.addKeyValue("durationMs", Duration.between(startTime, LocalDateTime.now()).toMillis());
        }

        builder.log("Step finished");
        return null;
    }

    private LoggingEventBuilder baseEvent(StepExecution stepExecution) {
        return log.atInfo()
                .addKeyValue("stepName", stepExecution.getStepName())
                .addKeyValue("stepExecutionId", stepExecution.getId())
                .addKeyValue("jobExecutionId", stepExecution.getJobExecution().getId())
                .addKeyValue("startTime", stepExecution.getStartTime());
    }
}