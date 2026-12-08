package io.github.pgatzka.fence.configuration;

import io.github.pgatzka.fence.properties.FenceProperties;
import io.github.pgatzka.fence.tasklet.ProvisionDirectoryTasklet;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@Configuration
public class TaskletConfiguration {

    @Bean
    ProvisionDirectoryTasklet provisionLoadDirectoryTasklet(FenceProperties properties) {
        return new ProvisionDirectoryTasklet(
                properties.workingDirectory(),
                List.of("loads/load-{id}"),
                Map.of()
        );
    }

}
