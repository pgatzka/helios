package io.github.pgatzka.helios.taurus;

import io.github.pgatzka.helios.taurus.properties.HeliosProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(HeliosProperties.class)
public class Application {

    static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
