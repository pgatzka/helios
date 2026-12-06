package io.github.pgatzka.helios.taurus.domain.dwo;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteObject;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;


public record InfoSourceDWO(
        @Nullable Long id,
        @NonNull String name,
        boolean enabled,
        @Nullable Long jobExecutionId
) implements DataWriteObject {
}
