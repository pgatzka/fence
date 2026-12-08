package io.github.pgatzka.fence.tasklet;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.test.MetaDataInstanceFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProvisionDirectoryTaskletTest {

    private static final long JOB_INSTANCE_ID = 7L;

    @TempDir
    Path tempDir;

    @Test
    void expandsIdToJobInstanceId() throws IOException {
        ProvisionDirectoryTasklet tasklet = new ProvisionDirectoryTasklet(tempDir, List.of("loads/load-{id}"), Map.of());

        RepeatStatus status = tasklet.execute(stepContribution(), null);

        assertEquals(RepeatStatus.FINISHED, status);
        assertTrue(Files.isDirectory(tempDir.resolve("loads/load-7")));
    }

    @Test
    void createsOneDirectoryPerTemplate() throws IOException {
        ProvisionDirectoryTasklet tasklet = new ProvisionDirectoryTasklet(
                tempDir,
                List.of("load-{id}/input", "load-{id}/output"),
                Map.of()
        );

        tasklet.execute(stepContribution(), null);

        assertTrue(Files.isDirectory(tempDir.resolve("load-7/input")));
        assertTrue(Files.isDirectory(tempDir.resolve("load-7/output")));
    }

    @Test
    void expandsGivenPlaceholders() throws IOException {
        ProvisionDirectoryTasklet tasklet = new ProvisionDirectoryTasklet(
                tempDir,
                List.of("loads/load-{id}/{gameMode}/{endpoint}"),
                Map.of("gameMode", "pve", "endpoint", "items")
        );

        tasklet.execute(stepContribution(), null);

        assertTrue(Files.isDirectory(tempDir.resolve("loads/load-7/pve/items")));
    }

    @Test
    void acceptsExistingDirectory() throws IOException {
        Files.createDirectories(tempDir.resolve("load-7"));
        ProvisionDirectoryTasklet tasklet = new ProvisionDirectoryTasklet(tempDir, List.of("load-{id}"), Map.of());

        tasklet.execute(stepContribution(), null);

        assertTrue(Files.isDirectory(tempDir.resolve("load-7")));
    }

    @Test
    void throwsForUnknownPlaceholder() {
        ProvisionDirectoryTasklet tasklet = new ProvisionDirectoryTasklet(tempDir, List.of("{gameMode}"), Map.of());

        assertThrows(IllegalStateException.class, () -> tasklet.execute(stepContribution(), null));
    }

    private static StepContribution stepContribution() {
        JobExecution jobExecution = MetaDataInstanceFactory.createJobExecution("loadJob", JOB_INSTANCE_ID, 11L);

        return MetaDataInstanceFactory.createStepExecution(jobExecution, "prepareLoadJobStep", 13L).createStepContribution();
    }

}
