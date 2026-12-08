package io.github.pgatzka.fence.factory;

import io.github.pgatzka.fence.tarkov.Endpoint;
import io.github.pgatzka.fence.tarkov.GameMode;
import io.github.pgatzka.fence.tarkov.Language;
import io.github.pgatzka.fence.tasklet.FileDownloadTasklet;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.stereotype.Component;

/**
 * Creates the steps that are not exposed as beans, for example because one is generated per {@link GameMode}.
 */
@Component
@RequiredArgsConstructor
public class StepFactory {

    private final JobRepository jobRepository;

    private final TaskletFactory taskletFactory;

    public Step prepareLoadFlowStep(GameMode gameMode) {
        return new StepBuilder("prepareLoadFlowStep-" + gameMode.getPrettyName(), jobRepository)
                .tasklet(taskletFactory.provisionLoadFlowDirectoryTasklet(gameMode))
                .build();
    }

    public Step downloadDataStep(GameMode gameMode, Endpoint endpoint) {
        String name = "downloadDataStep-%s-%s".formatted(gameMode.getPrettyName(), endpoint.getId());

        return fileDownloadStep(name, taskletFactory.downloadDataTasklet(gameMode, endpoint));
    }

    public Step downloadTranslationStep(GameMode gameMode, Endpoint endpoint, Language language) {
        String name = "downloadTranslationStep-%s-%s-%s"
                .formatted(gameMode.getPrettyName(), endpoint.getId(), language.getId());

        return fileDownloadStep(name, taskletFactory.downloadTranslationTasklet(gameMode, endpoint, language));
    }

    public Step splitDataStep(GameMode gameMode, Endpoint endpoint) {
        return new StepBuilder("splitDataStep-%s-%s".formatted(gameMode.getPrettyName(), endpoint.getId()), jobRepository)
                .tasklet(taskletFactory.splitDataTasklet(gameMode, endpoint))
                .build();
    }

    /**
     * A step that downloads one file.
     */
    public Step fileDownloadStep(String name, FileDownloadTasklet fileDownloadTasklet) {
        return new StepBuilder(name, jobRepository)
                .tasklet(fileDownloadTasklet)
                .build();
    }

}
