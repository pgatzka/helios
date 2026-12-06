package io.github.pgatzka.helios.taurus.batch.tasklet;

import io.github.pgatzka.helios.taurus.domain.dro.InfoSourceDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.InfoSourceDWO;
import io.github.pgatzka.helios.taurus.domain.service.InfoSourceService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@StepScope
@RequiredArgsConstructor
public class PrepareLoadTasklet implements Tasklet {

    private final InfoSourceService infoSourceService;

    private @Value("#{jobParameters['infoSourceId']}") long infoSourceId;

    private @Value("#{stepExecution.jobExecution.id}") long jobExecutionId;

    @Override
    public @Nullable RepeatStatus execute(@NonNull StepContribution contribution, @NonNull ChunkContext chunkContext) throws Exception {
        InfoSourceDRO infoSource = infoSourceService.getById(infoSourceId);
        InfoSourceDWO dwo = new InfoSourceDWO(infoSource.id(), infoSource.name(), infoSource.enabled(), jobExecutionId);
        infoSourceService.upsert(dwo);
        return RepeatStatus.FINISHED;
    }

}
