package io.github.pgatzka.helios.taurus.batch.configuration;

import com.zaxxer.hikari.HikariDataSource;
import io.github.pgatzka.helios.taurus.DataSourceRegistry;
import io.github.pgatzka.helios.taurus.batch.row.ColumnRow;
import io.github.pgatzka.helios.taurus.batch.row.SchemaRow;
import io.github.pgatzka.helios.taurus.batch.row.TableRow;
import io.github.pgatzka.helios.taurus.batch.row.mapper.ColumnRowMapper;
import io.github.pgatzka.helios.taurus.batch.row.mapper.SchemaRowMapper;
import io.github.pgatzka.helios.taurus.batch.row.mapper.TableRowMapper;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class ReaderConfiguration {

    @Bean
    @JobScope
    JdbcCursorItemReader<SchemaRow> schemaReader(@Value("#{jobParameters['infoSourceName']}") String infoSourceName, @Value("classpath:queries/#{jobParameters['type']}/schemas.sql") Resource resource, DataSourceRegistry dataSourceRegistry, SchemaRowMapper schemaRowMapper) throws IOException {
        HikariDataSource dataSource = dataSourceRegistry.get(infoSourceName);
        String sql = resource.getContentAsString(StandardCharsets.UTF_8);
        return new JdbcCursorItemReaderBuilder<SchemaRow>()
                .name("schemaReader")
                .sql(sql)
                .dataSource(dataSource)
                .fetchSize(500)
                .rowMapper(schemaRowMapper)
                .build();
    }

    @Bean
    @JobScope
    JdbcCursorItemReader<TableRow> tableReader(@Value("#{jobParameters['infoSourceName']}") String infoSourceName, @Value("classpath:queries/#{jobParameters['type']}/tables.sql") Resource resource, DataSourceRegistry dataSourceRegistry, TableRowMapper tableRowMapper) throws IOException {
        HikariDataSource dataSource = dataSourceRegistry.get(infoSourceName);
        String sql = resource.getContentAsString(StandardCharsets.UTF_8);
        return new JdbcCursorItemReaderBuilder<TableRow>()
                .name("tableReader")
                .sql(sql)
                .dataSource(dataSource)
                .fetchSize(500)
                .rowMapper(tableRowMapper)
                .build();
    }

    @Bean
    @JobScope
    JdbcCursorItemReader<ColumnRow> columnReader(@Value("#{jobParameters['infoSourceName']}") String infoSourceName, @Value("classpath:queries/#{jobParameters['type']}/columns.sql") Resource resource, DataSourceRegistry dataSourceRegistry, ColumnRowMapper columnRowMapper) throws IOException {
        HikariDataSource dataSource = dataSourceRegistry.get(infoSourceName);
        String sql = resource.getContentAsString(StandardCharsets.UTF_8);
        return new JdbcCursorItemReaderBuilder<ColumnRow>()
                .name("columnReader")
                .sql(sql)
                .dataSource(dataSource)
                .fetchSize(500)
                .rowMapper(columnRowMapper)
                .build();
    }

}
