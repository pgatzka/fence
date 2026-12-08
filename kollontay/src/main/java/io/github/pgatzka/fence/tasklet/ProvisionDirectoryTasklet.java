package io.github.pgatzka.fence.tasklet;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.StepContribution;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Creates one directory per template inside a base directory, including missing parent directories.
 * <p>
 * A template is a relative path that may contain placeholders, for example {@code loads/load-{id}/{gameMode}}.
 */
@Slf4j
public class ProvisionDirectoryTasklet extends AbstractTemplateTasklet {

    private final Path baseDirectory;

    private final List<String> templates;

    public ProvisionDirectoryTasklet(Path baseDirectory, List<String> templates, Map<String, String> placeholders) {
        super(placeholders);
        this.baseDirectory = baseDirectory;
        this.templates = templates;
    }

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws IOException {
        for (String template : templates) {
            Path directory = baseDirectory.resolve(expand(template, contribution));
            Files.createDirectories(directory);

            log.atInfo()
                    .setMessage("Provisioned directory")
                    .addKeyValue("directory", directory)
                    .log();
        }

        return RepeatStatus.FINISHED;
    }

}
