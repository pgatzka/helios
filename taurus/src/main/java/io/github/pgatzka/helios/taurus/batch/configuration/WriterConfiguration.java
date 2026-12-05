package io.github.pgatzka.helios.taurus.batch.configuration;

import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import io.github.pgatzka.helios.taurus.domain.service.SchemaInfoService;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WriterConfiguration {

    @Bean
    ItemWriter<SchemaInfoDWO> schemaWriter(SchemaInfoService schemaInfoService) {
        return chunk -> schemaInfoService.upsertAll(chunk.getItems());
    }

}
