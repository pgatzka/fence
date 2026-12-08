package io.github.pgatzka.fence.factory;

import io.github.pgatzka.fence.tarkov.Endpoint;
import io.github.pgatzka.fence.tarkov.GameMode;
import io.github.pgatzka.fence.tarkov.Language;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.stereotype.Component;

/**
 * Creates the flows that are generated per {@link GameMode} and therefore not exposed as beans.
 */
@Component
@RequiredArgsConstructor
public class FlowFactory {

    private final StepFactory stepFactory;

    public Flow loadFlow(GameMode gameMode) {
        return new FlowBuilder<Flow>("loadFlow-" + gameMode.getPrettyName())
                .start(stepFactory.prepareLoadFlowStep(gameMode))
                .next(downloadDataFlow(gameMode))
                .next(downloadTranslationsFlow(gameMode))
                .next(splitDataFlow(gameMode))
                .build();
    }

    /**
     * Downloads the data of every endpoint, one after another.
     */
    public Flow downloadDataFlow(GameMode gameMode) {
        FlowBuilder<Flow> flow = new FlowBuilder<>("downloadDataFlow-" + gameMode.getPrettyName());
        for (Endpoint endpoint : Endpoint.values()) {
            flow = flow.next(stepFactory.downloadDataStep(gameMode, endpoint));
        }
        return flow.build();
    }

    /**
     * Downloads the translations of every translated endpoint in every language, one after another.
     */
    public Flow downloadTranslationsFlow(GameMode gameMode) {
        FlowBuilder<Flow> flow = new FlowBuilder<>("downloadTranslationsFlow-" + gameMode.getPrettyName());
        for (Endpoint endpoint : Endpoint.values()) {
            if (!endpoint.isTranslated()) {
                continue;
            }
            for (Language language : Language.values()) {
                flow = flow.next(stepFactory.downloadTranslationStep(gameMode, endpoint, language));
            }
        }
        return flow.build();
    }

    /**
     * Splits the downloaded data of every endpoint, one after another.
     */
    public Flow splitDataFlow(GameMode gameMode) {
        FlowBuilder<Flow> flow = new FlowBuilder<>("splitDataFlow-" + gameMode.getPrettyName());
        for (Endpoint endpoint : Endpoint.values()) {
            flow = flow.next(stepFactory.splitDataStep(gameMode, endpoint));
        }
        return flow.build();
    }

}
