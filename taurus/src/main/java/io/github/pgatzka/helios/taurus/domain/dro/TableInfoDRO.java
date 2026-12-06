package io.github.pgatzka.helios.taurus.domain.dro;

import io.github.pgatzka.helios.taurus.domain.core.DataReadObject;
import org.jspecify.annotations.NonNull;

import java.time.OffsetDateTime;
import java.util.UUID;


public record TableInfoDRO(
        long id,
        @NonNull OffsetDateTime createdAt,
        @NonNull OffsetDateTime updatedAt,
        @NonNull UUID key,
        long schemaInfoId,
        @NonNull String name,
        long jobExecutionId
) implements DataReadObject {
}
