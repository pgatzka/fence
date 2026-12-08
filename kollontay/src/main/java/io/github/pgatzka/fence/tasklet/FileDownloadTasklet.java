package io.github.pgatzka.fence.tasklet;

import io.github.pgatzka.fence.service.DownloadService;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.Map;

/**
 * Downloads one resource to a file inside a base directory, replacing an existing file. The directory of the
 * file must exist.
 * <p>
 * Both the URI and the relative path of the file are templates that may contain placeholders, for example
 * {@code https://example.org/{gameMode}/items} and {@code loads/load-{id}/{gameMode}/items.json}.
 */
public class FileDownloadTasklet extends AbstractTemplateTasklet {

    private final DownloadService downloadService;

    private final String uriTemplate;

    private final Path baseDirectory;

    private final String fileTemplate;

    public FileDownloadTasklet(
            DownloadService downloadService,
            String uriTemplate,
            Path baseDirectory,
            String fileTemplate,
            Map<String, String> placeholders
    ) {
        super(placeholders);
        this.downloadService = downloadService;
        this.uriTemplate = uriTemplate;
        this.baseDirectory = baseDirectory;
        this.fileTemplate = fileTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext)
            throws IOException, InterruptedException {
        URI uri = URI.create(expand(uriTemplate, contribution));
        Path file = baseDirectory.resolve(expand(fileTemplate, contribution));

        downloadService.download(uri, file);

        return RepeatStatus.FINISHED;
    }

}
