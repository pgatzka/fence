package io.github.pgatzka.fence.tasklet;

import io.github.pgatzka.fence.service.SplitService;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

/**
 * Splits one data file inside a base directory into one file per entry, see {@link SplitService}.
 * <p>
 * The relative path of the file, the relative path of the target directory and the name of the data are
 * templates that may contain placeholders, for example {@code loads/load-{id}/{gameMode}/data/{endpoint}.json},
 * {@code loads/load-{id}/{gameMode}/data} and {@code {endpoint}}.
 */
public class FileSplitTasklet extends AbstractTemplateTasklet {

    private final SplitService splitService;

    private final Path baseDirectory;

    private final String fileTemplate;

    private final String targetDirectoryTemplate;

    private final String nameTemplate;

    public FileSplitTasklet(
            SplitService splitService,
            Path baseDirectory,
            String fileTemplate,
            String targetDirectoryTemplate,
            String nameTemplate,
            Map<String, String> placeholders
    ) {
        super(placeholders);
        this.splitService = splitService;
        this.baseDirectory = baseDirectory;
        this.fileTemplate = fileTemplate;
        this.targetDirectoryTemplate = targetDirectoryTemplate;
        this.nameTemplate = nameTemplate;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws IOException {
        Path file = baseDirectory.resolve(expand(fileTemplate, contribution));
        Path targetDirectory = baseDirectory.resolve(expand(targetDirectoryTemplate, contribution));

        splitService.split(file, targetDirectory, expand(nameTemplate, contribution));

        return RepeatStatus.FINISHED;
    }

}
