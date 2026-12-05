package io.github.pgatzka.helios.taurus.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;
import java.util.Map;

@ConfigurationProperties("helios")
public record HeliosProperties(
        @DefaultValue("5s") Duration startupLoadDelay,
        Map<String, InfoSourceProperties> infoSources
) {

}
