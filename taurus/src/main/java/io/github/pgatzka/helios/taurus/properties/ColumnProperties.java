package io.github.pgatzka.helios.taurus.properties;

import org.springframework.boot.context.properties.bind.DefaultValue;

public record ColumnProperties(@DefaultValue("false") boolean ignore) {
}
