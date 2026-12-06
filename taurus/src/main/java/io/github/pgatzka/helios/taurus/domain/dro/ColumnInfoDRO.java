package io.github.pgatzka.helios.taurus.domain.dro;

import io.github.pgatzka.helios.taurus.domain.core.DataReadObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.UUID;


public record ColumnInfoDRO(
        long id,
        @NonNull OffsetDateTime createdAt,
        @NonNull OffsetDateTime updatedAt,
        @NonNull UUID key,
        long tableInfoId,
        @NonNull String name,
        @NonNull String type,
        boolean nullable,
        @Nullable Integer length,
        @Nullable Integer precision,
        long jobExecutionId
) implements DataReadObject {
}
