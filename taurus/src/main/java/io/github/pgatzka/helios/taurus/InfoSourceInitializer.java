package io.github.pgatzka.helios.taurus;

import io.github.pgatzka.helios.taurus.domain.dro.InfoSourceDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.InfoSourceDWO;
import io.github.pgatzka.helios.taurus.domain.service.InfoSourceService;
import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import io.github.pgatzka.helios.taurus.properties.InfoSourceProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class InfoSourceInitializer {

    private final HeliosProperties properties;

    private final InfoSourceService infoSourceService;

    @EventListener(ApplicationReadyEvent.class)
    void onApplicationReadyEvent() {
        Map<String, InfoSourceDRO> existing = infoSourceService.findAll().stream()
                .collect(Collectors.toMap(InfoSourceDRO::name, Function.identity()));
        Map<String, InfoSourceProperties> configured = properties.infoSources();

        Set<String> names = new HashSet<>(existing.keySet());
        names.addAll(configured.keySet());

        List<InfoSourceDWO> changes = names.stream()
                .map(name -> toChange(name, existing.get(name), configured.get(name)))
                .flatMap(Optional::stream)
                .toList();

        infoSourceService.upsertAll(changes);
        log.atInfo()
                .setMessage("Synced info sources")
                .addKeyValue("changedCount", changes.size())
                .addKeyValue("totalCount", names.size())
                .log();
    }

    private static Optional<InfoSourceDWO> toChange(String name, InfoSourceDRO existing, InfoSourceProperties config) {
        boolean enabled = config != null && config.enabled();
        if (existing == null) {
            return Optional.of(new InfoSourceDWO(null, name, enabled, null));
        }
        return existing.enabled() == enabled
                ? Optional.empty()
                : Optional.of(new InfoSourceDWO(existing.id(), name, enabled, null));
    }

}
