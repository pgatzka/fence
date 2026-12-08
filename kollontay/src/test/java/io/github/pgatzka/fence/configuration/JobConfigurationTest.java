package io.github.pgatzka.fence.configuration;

import com.sun.net.httpserver.HttpServer;
import io.github.pgatzka.fence.tarkov.Endpoint;
import io.github.pgatzka.fence.tarkov.GameMode;
import io.github.pgatzka.fence.tarkov.Language;
import io.github.pgatzka.fence.test.TestcontainersConfiguration;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.step.StepExecution;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBatchTest
@SpringBootTest(properties = "spring.batch.job.enabled=false")
@Import(TestcontainersConfiguration.class)
public class JobConfigurationTest {

    @TempDir
    static Path tempDir;

    static HttpServer server;

    @Autowired
    JobOperatorTestUtils jobOperatorTestUtils;

    @Autowired
    Job loadJob;

    /**
     * Stands in for the API: answers every request with a map that has one entry holding the requested path.
     */
    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            byte[] body = body(exchange.getRequestURI().getPath()).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
    }

    static String body(String path) {
        return "{\"data\":{\"entry\":" + entry(path) + "}}";
    }

    static String entry(String path) {
        return "{\"id\":\"entry\",\"path\":\"" + path + "\"}";
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("fence.working-directory", tempDir::toString);
        registry.add("fence.api-uri", () -> "http://localhost:" + server.getAddress().getPort() + "/");
    }

    @Test
    void loadJobIsNamedAfterItsBean() {
        assertEquals("loadJob", loadJob.getName());
    }

    @Test
    void loadJobDownloadsAndSplitsTheDataOfEveryGameMode() throws Exception {
        jobOperatorTestUtils.setJob(loadJob);

        JobExecution jobExecution = jobOperatorTestUtils.startJob();

        assertEquals(BatchStatus.COMPLETED, jobExecution.getStatus());

        Set<String> stepNames = jobExecution.getStepExecutions().stream()
                .map(StepExecution::getStepName)
                .collect(Collectors.toSet());
        assertEquals(expectedStepNames(), stepNames);

        Path loadDirectory = tempDir.resolve("loads").resolve("load-" + jobExecution.getJobInstance().getId());
        for (GameMode gameMode : GameMode.values()) {
            Path gameModeDirectory = loadDirectory.resolve(gameMode.getPrettyName());
            for (Endpoint endpoint : Endpoint.values()) {
                String dataPath = "/%s/%s".formatted(gameMode.getId(), endpoint.getId());
                Path dataDirectory = gameModeDirectory.resolve("data");
                assertEquals(body(dataPath), Files.readString(dataDirectory.resolve(endpoint.getId() + ".json")));
                assertEquals(
                        entry(dataPath),
                        Files.readString(dataDirectory.resolve(endpoint.getId()).resolve("entry.json"))
                );

                Path translationsDirectory = gameModeDirectory
                        .resolve("translations")
                        .resolve(endpoint.getId());
                if (!endpoint.isTranslated()) {
                    assertTrue(Files.notExists(translationsDirectory), translationsDirectory + " was created");
                    continue;
                }
                for (Language language : Language.values()) {
                    assertEquals(
                            body("/%s/%s_%s".formatted(gameMode.getId(), endpoint.getId(), language.getId())),
                            Files.readString(translationsDirectory.resolve(language.getId() + ".json"))
                    );
                }
            }
        }
    }

    private static Set<String> expectedStepNames() {
        Set<String> stepNames = new HashSet<>();
        stepNames.add("prepareLoadJobStep");
        for (GameMode gameMode : GameMode.values()) {
            String mode = gameMode.getPrettyName();
            stepNames.add("prepareLoadFlowStep-" + mode);
            for (Endpoint endpoint : Endpoint.values()) {
                stepNames.add("downloadDataStep-%s-%s".formatted(mode, endpoint.getId()));
                stepNames.add("splitDataStep-%s-%s".formatted(mode, endpoint.getId()));
                if (!endpoint.isTranslated()) {
                    continue;
                }
                for (Language language : Language.values()) {
                    stepNames.add("downloadTranslationStep-%s-%s-%s".formatted(mode, endpoint.getId(), language.getId()));
                }
            }
        }
        return stepNames;
    }

}
