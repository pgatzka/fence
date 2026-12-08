package io.github.pgatzka.fence.configuration;

import io.github.pgatzka.fence.tasklet.ProvisionDirectoryTasklet;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StepConfiguration {

    @Bean
    Step prepareLoadJobStep(JobRepository jobRepository, ProvisionDirectoryTasklet provisionLoadDirectoryTasklet) {
        return new StepBuilder(jobRepository)
                .tasklet(provisionLoadDirectoryTasklet)
                .build();
    }

}
