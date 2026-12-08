package io.github.pgatzka.fence.configuration;

import io.github.pgatzka.fence.factory.FlowFactory;
import io.github.pgatzka.fence.tarkov.GameMode;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.FlowJobBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JobConfiguration {

    /**
     * The prepare step followed by one load flow per {@link GameMode}, executed one after another.
     */
    @Bean
    Job loadJob(JobRepository jobRepository, Step prepareLoadJobStep, FlowFactory flowFactory) {
        FlowBuilder<FlowJobBuilder> flow = new JobBuilder(jobRepository)
                .incrementer(new RunIdIncrementer())
                .flow(prepareLoadJobStep);
        for (GameMode gameMode : GameMode.values()) {
            flow = flow.next(flowFactory.loadFlow(gameMode));
        }
        return flow.end().build();
    }

}
