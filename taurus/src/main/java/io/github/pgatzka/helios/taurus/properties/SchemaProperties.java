package io.github.pgatzka.helios.taurus.properties;

import org.springframework.boot.context.properties.bind.DefaultValue;

import java.util.Map;

public record SchemaProperties(@DefaultValue("false") boolean ignore, Map<String, TableProperties> tables) {

    public boolean isTableIgnored(String name) {
        if (tables == null) return false;
        if (tables.containsKey("*") && tables.get("*").ignore()) return true;
        return tables.containsKey(name) && tables.get(name).ignore();
    }

    public boolean isColumnIgnored(String tableName, String name) {
        if (tables == null) return false;
        if(tables.containsKey("*")) return tables.get("*").isColumnIgnored(name);
        if(tables.containsKey(tableName)) return tables.get(tableName).isColumnIgnored(name);
        return false;
    }

}
