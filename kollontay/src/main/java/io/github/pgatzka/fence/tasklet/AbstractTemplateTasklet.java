package io.github.pgatzka.fence.tasklet;

import io.github.pgatzka.fence.util.TemplateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.core.step.tasklet.Tasklet;

import java.util.HashMap;
import java.util.Map;

/**
 * Base class for tasklets that are configured with templates containing {@code {name}} placeholders.
 * <p>
 * Placeholders are expanded from the values given to the constructor. {@code {id}} is always available and
 * expands to the id of the job instance the step runs in.
 */
@RequiredArgsConstructor
public abstract class AbstractTemplateTasklet implements Tasklet {

    private final Map<String, String> placeholders;

    protected String expand(String template, StepContribution contribution) {
        long jobInstanceId = contribution.getStepExecution().getJobExecution().getJobInstance().getId();
        Map<String, String> values = new HashMap<>(placeholders);
        values.put("id", String.valueOf(jobInstanceId));

        return TemplateUtil.expand(template, values);
    }

}
