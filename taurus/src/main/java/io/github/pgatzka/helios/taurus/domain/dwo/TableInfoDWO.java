package io.github.pgatzka.helios.taurus.domain.dwo;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public record TableInfoDWO(
        @Nullable Long id,
        long schemaInfoId,
        @NonNull String name,
        long jobExecutionId
) implements DataWriteObject {
}
