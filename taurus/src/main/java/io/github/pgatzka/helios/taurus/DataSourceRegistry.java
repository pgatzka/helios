package io.github.pgatzka.helios.taurus;

import com.zaxxer.hikari.HikariDataSource;
import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class DataSourceRegistry implements DisposableBean {

    private final Map<String, HikariDataSource> dataSources = new LinkedHashMap<>();

    DataSourceRegistry(HeliosProperties properties) {
        properties.infoSources().forEach((name, infoSourceProperties) -> {
            if (infoSourceProperties.enabled()) {
                dataSources.put(name, new HikariDataSource(infoSourceProperties.config()));
            }
        });
    }

    public HikariDataSource get(String name) {
        HikariDataSource dataSource = dataSources.get(name);
        if (dataSource == null) {
            throw new IllegalStateException("Missing configuration for info source '" + name + "'");
        }
        return dataSource;
    }

    @Override
    public void destroy() throws Exception {
        dataSources.values().forEach(HikariDataSource::close);
    }
}
