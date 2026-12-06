package io.github.pgatzka.helios.taurus.domain.dro;

import io.github.pgatzka.helios.taurus.domain.core.DataReadObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.UUID;


public record InfoSourceDRO(
        long id,
        @NonNull OffsetDateTime createdAt,
        @NonNull OffsetDateTime updatedAt,
        @NonNull UUID key,
        @NonNull String name,
        boolean enabled,
        @Nullable Long jobExecutionId
) implements DataReadObject {
}
