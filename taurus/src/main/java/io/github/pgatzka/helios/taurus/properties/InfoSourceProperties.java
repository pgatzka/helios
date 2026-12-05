package io.github.pgatzka.helios.taurus.properties;

import com.zaxxer.hikari.HikariConfig;
import io.github.pgatzka.helios.taurus.SupportedDatabase;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;

@Validated
public record InfoSourceProperties(
        HikariConfig config,
        @DefaultValue("false") boolean enabled,
        @DefaultValue("-") String cron,
        @DefaultValue("false") boolean onStartup,
        ZoneId zone,
        @NotBlank SupportedDatabase database
) {
}
