package io.github.pgatzka.fence.tasklet;

import io.github.pgatzka.fence.service.DownloadService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.batch.test.MetaDataInstanceFactory;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class FileDownloadTaskletTest {

    private static final long JOB_INSTANCE_ID = 7L;

    @TempDir
    Path tempDir;

    DownloadService downloadService = mock(DownloadService.class);

    @Test
    void downloadsExpandedUriToExpandedFile() throws Exception {
        FileDownloadTasklet tasklet = new FileDownloadTasklet(
                downloadService,
                "https://example.org/{gameMode}/items_{language}?load={id}",
                tempDir,
                "loads/load-{id}/{gameMode}/{language}.json",
                Map.of("gameMode", "pve", "language", "en")
        );

        RepeatStatus status = tasklet.execute(stepContribution(), null);

        assertEquals(RepeatStatus.FINISHED, status);
        verify(downloadService).download(
                URI.create("https://example.org/pve/items_en?load=7"),
                tempDir.resolve("loads/load-7/pve/en.json")
        );
    }

    @Test
    void propagatesDownloadFailure() throws Exception {
        IOException failure = new IOException("failed");
        URI uri = URI.create("https://example.org/items");
        doThrow(failure).when(downloadService).download(uri, tempDir.resolve("items.json"));
        FileDownloadTasklet tasklet = new FileDownloadTasklet(downloadService, uri.toString(), tempDir, "items.json", Map.of());

        IOException exception = assertThrows(IOException.class, () -> tasklet.execute(stepContribution(), null));

        assertSame(failure, exception);
    }

    @Test
    void throwsForUnknownPlaceholderWithoutDownloading() {
        FileDownloadTasklet tasklet = new FileDownloadTasklet(
                downloadService,
                "https://example.org/{gameMode}/items",
                tempDir,
                "items.json",
                Map.of()
        );

        assertThrows(IllegalStateException.class, () -> tasklet.execute(stepContribution(), null));

        verifyNoInteractions(downloadService);
    }

    private static StepContribution stepContribution() {
        JobExecution jobExecution = MetaDataInstanceFactory.createJobExecution("loadJob", JOB_INSTANCE_ID, 11L);

        return MetaDataInstanceFactory.createStepExecution(jobExecution, "fileDownloadStep", 13L).createStepContribution();
    }

}
