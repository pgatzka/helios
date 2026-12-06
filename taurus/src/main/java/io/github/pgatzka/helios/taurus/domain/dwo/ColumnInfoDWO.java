package io.github.pgatzka.helios.taurus.domain.dwo;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public record ColumnInfoDWO(
        @Nullable Long id,
        long tableInfoId,
        @NonNull String name,
        @NonNull String type,
        boolean nullable,
        @Nullable Integer length,
        @Nullable Integer precision,
        long jobExecutionId
) implements DataWriteObject {
}
