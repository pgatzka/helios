package io.github.pgatzka.helios.taurus.properties;

import com.zaxxer.hikari.HikariConfig;
import io.github.pgatzka.helios.taurus.SupportedDatabase;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;
import java.util.Map;

@Validated
public record InfoSourceProperties(
        HikariConfig config,
        @DefaultValue("false") boolean enabled,
        @DefaultValue("-") String cron,
        @DefaultValue("false") boolean onStartup,
        ZoneId zone,
        @NotBlank SupportedDatabase database,
        Map<String, SchemaProperties> schemas
) {

    public boolean isSchemaIgnored(String name) {
        if (schemas == null) return false;
        if (schemas.containsKey("*") && schemas.get("*").ignore()) return true;
        return schemas.containsKey(name) && schemas.get(name).ignore();
    }

    public boolean isTableIgnored(String schemaName, String name) {
        if (schemas == null) return false;
        if (schemas.containsKey("*")) return schemas.get("*").isTableIgnored(name);
        if (schemas.containsKey(schemaName)) return schemas.get(schemaName).isTableIgnored(name);
        return false;
    }

    public boolean isColumnIgnored(String schemaName, String tableName, String name) {
        if (schemas == null) return false;
        if (schemas.containsKey("*")) return schemas.get("*").isColumnIgnored(tableName, name);
        if (schemas.containsKey(schemaName)) return schemas.get(schemaName).isColumnIgnored(tableName, name);
        return false;
    }

}
