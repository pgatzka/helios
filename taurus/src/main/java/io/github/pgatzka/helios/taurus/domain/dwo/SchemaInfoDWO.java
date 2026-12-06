package io.github.pgatzka.helios.taurus.domain.dwo;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public record SchemaInfoDWO(
        @Nullable Long id,
        long infoSourceId,
        @NonNull String name,
        long jobExecutionId
) implements DataWriteObject {
}
