package io.github.pgatzka.helios.taurus.properties;

import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.Map;

public record TableProperties(@DefaultValue("false") boolean ignore, Map<String, ColumnProperties> columns) {

    public boolean isColumnIgnored(String name) {
        if (columns == null) return false;
        if (columns.containsKey("*") && columns.get("*").ignore()) return true;
        return columns.containsKey(name) && columns.get(name).ignore();
    }

}
