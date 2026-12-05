package io.github.pgatzka.helios.taurus.batch.configuration;

import io.github.pgatzka.helios.taurus.domain.dwo.ColumnInfoDWO;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import io.github.pgatzka.helios.taurus.domain.dwo.TableInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.ColumnInfoService;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import io.github.pgatzka.helios.taurus.domain.service.TableInfoService;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WriterConfiguration {

    @Bean
    ItemWriter<SchemaInfoDWO> schemaWriter(SchemaInfoService schemaInfoService) {
        return chunk -> schemaInfoService.upsertAll(chunk.getItems());
    }

    @Bean
    ItemWriter<TableInfoDWO> tableWriter(TableInfoService tableInfoService) {
        return chunk -> tableInfoService.upsertAll(chunk.getItems());
    }

    @Bean
    ItemWriter<ColumnInfoDWO> columnWriter(ColumnInfoService columnInfoService) {
        return chunk -> columnInfoService.upsertAll(chunk.getItems());
    }

}
