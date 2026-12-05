package io.github.pgatzka.helios.taurus.batch;

import io.github.pgatzka.helios.taurus.SupportedDatabase;
import io.github.pgatzka.helios.taurus.domain.dro.InfoSourceDRO;
import io.github.pgatzka.helios.taurus.domain.service.InfoSourceService;
import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobScheduler implements SchedulingConfigurer {

    private final HeliosProperties properties;

    private final JobOperator jobOperator;

    private final Job loadJob;
    private final InfoSourceService infoSourceService;

    @Override
    public void configureTasks(@NonNull ScheduledTaskRegistrar registrar) {
        properties.infoSources().forEach((name, infoSourceProperties) -> {
            boolean cronEnabled = !ScheduledTaskRegistrar.CRON_DISABLED.equals(infoSourceProperties.cron());
            ZoneId zone = infoSourceProperties.zone() != null ? infoSourceProperties.zone() : ZoneId.systemDefault();
            CronExpression cron = cronEnabled ? CronExpression.parse(infoSourceProperties.cron()) : null;

            Runnable task = () -> {
                launchJob(name, infoSourceProperties.database());
                logNextExecution(name, cron, zone);
            };

            if (infoSourceProperties.onStartup()) {
                registrar.addOneTimeTask(task, properties.startupLoadDelay());
            }

            if (cronEnabled) {
                registrar.addTriggerTask(task, new CronTrigger(infoSourceProperties.cron(), zone));
            }
            logNextExecution(name, cron, zone);
        });
    }

    private void logNextExecution(String name, @Nullable CronExpression cron, ZoneId zone) {
        if (cron == null) {
            log.atInfo()
                    .setMessage("Load job has no schedule")
                    .addKeyValue("name", name)
                    .log();
            return;
        }
        log.atInfo()
                .setMessage("Next load job execution")
                .addKeyValue("name", name)
                .addKeyValue("next", cron.next(ZonedDateTime.now(zone)))
                .log();
    }

    private void launchJob(String name, SupportedDatabase type) {
        InfoSourceDRO infoSource = infoSourceService.getByName(name);

        JobParameters parameters = new JobParametersBuilder()
                .addString("infoSourceName", name)
                .addLocalDateTime("timestamp", LocalDateTime.now())
                .addString("type", type.name())
                .addLong("infoSourceId", infoSource .id())
                .toJobParameters();
        try {
            jobOperator.start(loadJob, parameters);
        } catch (Exception e) {
            log.atError()
                    .setMessage("Failed to launch load job")
                    .addKeyValue("name", name)
                    .setCause(e)
                    .log();
        }

    }

}
