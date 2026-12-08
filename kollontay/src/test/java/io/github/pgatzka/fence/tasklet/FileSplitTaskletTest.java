package io.github.pgatzka.fence.tasklet;

import io.github.pgatzka.fence.service.SplitService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.test.MetaDataInstanceFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class FileSplitTaskletTest {

    private static final long JOB_INSTANCE_ID = 7L;

    @TempDir
    Path tempDir;

    SplitService splitService = mock(SplitService.class);

    @Test
    void splitsExpandedFileIntoExpandedTargetDirectory() throws IOException {
        FileSplitTasklet tasklet = new FileSplitTasklet(
                splitService,
                tempDir,
                "loads/load-{id}/{gameMode}/data/{endpoint}.json",
                "loads/load-{id}/{gameMode}/data",
                "{endpoint}",
                Map.of("gameMode", "pve", "endpoint", "items")
        );

        RepeatStatus status = tasklet.execute(stepContribution(), null);

        assertEquals(RepeatStatus.FINISHED, status);
        verify(splitService).split(
                tempDir.resolve("loads/load-7/pve/data/items.json"),
                tempDir.resolve("loads/load-7/pve/data"),
                "items"
        );
    }

    @Test
    void propagatesSplitFailure() throws IOException {
        IOException failure = new IOException("failed");
        doThrow(failure).when(splitService).split(tempDir.resolve("items.json"), tempDir.resolve("data"), "items");
        FileSplitTasklet tasklet = new FileSplitTasklet(splitService, tempDir, "items.json", "data", "items", Map.of());

        IOException exception = assertThrows(IOException.class, () -> tasklet.execute(stepContribution(), null));

        assertSame(failure, exception);
    }

    private static StepContribution stepContribution() {
        JobExecution jobExecution = MetaDataInstanceFactory.createJobExecution("loadJob", JOB_INSTANCE_ID, 11L);

        return MetaDataInstanceFactory.createStepExecution(jobExecution, "fileSplitStep", 13L).createStepContribution();
    }

}
