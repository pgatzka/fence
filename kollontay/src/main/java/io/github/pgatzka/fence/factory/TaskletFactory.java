package io.github.pgatzka.fence.factory;

import io.github.pgatzka.fence.properties.FenceProperties;
import io.github.pgatzka.fence.service.DownloadService;
import io.github.pgatzka.fence.service.SplitService;
import io.github.pgatzka.fence.tarkov.Endpoint;
import io.github.pgatzka.fence.tarkov.GameMode;
import io.github.pgatzka.fence.tarkov.Language;
import io.github.pgatzka.fence.tasklet.FileDownloadTasklet;
import io.github.pgatzka.fence.tasklet.FileSplitTasklet;
import io.github.pgatzka.fence.tasklet.ProvisionDirectoryTasklet;
import io.github.pgatzka.fence.util.TemplateUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Creates the tasklets that are generated per {@link GameMode} and therefore not exposed as beans.
 */
@Component
@RequiredArgsConstructor
public class TaskletFactory {

    private static final String LOAD_FLOW_DIRECTORY_TEMPLATE = "loads/load-{id}/{gameMode}";

    private static final String DATA_DIRECTORY_TEMPLATE = LOAD_FLOW_DIRECTORY_TEMPLATE + "/data";

    private static final String TRANSLATIONS_DIRECTORY_TEMPLATE = LOAD_FLOW_DIRECTORY_TEMPLATE + "/translations";

    private final FenceProperties properties;

    private final DownloadService downloadService;

    private final SplitService splitService;

    /**
     * Provisions the directory of a game mode with its data directory and one translations directory per
     * translated endpoint.
     */
    public ProvisionDirectoryTasklet provisionLoadFlowDirectoryTasklet(GameMode gameMode) {
        List<String> templates = new ArrayList<>();
        templates.add(LOAD_FLOW_DIRECTORY_TEMPLATE);
        templates.add(DATA_DIRECTORY_TEMPLATE);
        for (Endpoint endpoint : Endpoint.values()) {
            if (endpoint.isTranslated()) {
                templates.add(TRANSLATIONS_DIRECTORY_TEMPLATE + "/" + endpoint.getId());
            }
        }

        return new ProvisionDirectoryTasklet(
                properties.workingDirectory(),
                templates,
                Map.of("gameMode", gameMode.getPrettyName())
        );
    }

    /**
     * Downloads the data of an endpoint to {@code loads/load-{id}/{gameMode}/data/{endpoint}.json}.
     */
    public FileDownloadTasklet downloadDataTasklet(GameMode gameMode, Endpoint endpoint) {
        return new FileDownloadTasklet(
                downloadService,
                apiUri(endpoint.getDataURI(), Map.of("gameMode", gameMode.getId())),
                properties.workingDirectory(),
                DATA_DIRECTORY_TEMPLATE + "/{endpoint}.json",
                Map.of("gameMode", gameMode.getPrettyName(), "endpoint", endpoint.getId())
        );
    }

    /**
     * Downloads the translations of an endpoint in one language to
     * {@code loads/load-{id}/{gameMode}/translations/{endpoint}/{language}.json}.
     */
    public FileDownloadTasklet downloadTranslationTasklet(GameMode gameMode, Endpoint endpoint, Language language) {
        return new FileDownloadTasklet(
                downloadService,
                apiUri(
                        endpoint.getTranslationsURI(),
                        Map.of("gameMode", gameMode.getId(), "language", language.getId())
                ),
                properties.workingDirectory(),
                TRANSLATIONS_DIRECTORY_TEMPLATE + "/{endpoint}/{language}.json",
                Map.of(
                        "gameMode", gameMode.getPrettyName(),
                        "endpoint", endpoint.getId(),
                        "language", language.getId()
                )
        );
    }

    /**
     * Splits the downloaded data of an endpoint into the files
     * {@code loads/load-{id}/{gameMode}/data/<section>/<entry>.json}.
     */
    public FileSplitTasklet splitDataTasklet(GameMode gameMode, Endpoint endpoint) {
        return new FileSplitTasklet(
                splitService,
                properties.workingDirectory(),
                DATA_DIRECTORY_TEMPLATE + "/{endpoint}.json",
                DATA_DIRECTORY_TEMPLATE,
                "{endpoint}",
                Map.of("gameMode", gameMode.getPrettyName(), "endpoint", endpoint.getId())
        );
    }

    // The API knows a game mode by its id, while the directories use its pretty name, so the path of the URI
    // is expanded here and not by the tasklet.
    private String apiUri(String pathTemplate, Map<String, String> values) {
        String baseUri = StringUtils.trimTrailingCharacter(properties.apiUri().toString(), '/');

        return baseUri + TemplateUtil.expand(pathTemplate, values);
    }

}
