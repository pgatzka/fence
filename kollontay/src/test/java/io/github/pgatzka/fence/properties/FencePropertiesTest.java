package io.github.pgatzka.fence.properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class FencePropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withUserConfiguration(TestConfiguration.class);

    @TempDir
    Path tempDir;

    @Test
    void bindsExistingDirectory() {
        contextRunner
                .withPropertyValues("fence.working-directory=" + tempDir)
                .run(context -> {
                    assertNull(context.getStartupFailure());
                    assertEquals(tempDir, context.getBean(FenceProperties.class).workingDirectory());
                });
    }

    @Test
    void apiUriDefaultsToTarkovDev() {
        contextRunner
                .withPropertyValues("fence.working-directory=" + tempDir)
                .run(context -> assertEquals(
                        URI.create("https://json.tarkov.dev/"),
                        context.getBean(FenceProperties.class).apiUri()
                ));
    }

    @Test
    void bindsApiUri() {
        contextRunner
                .withPropertyValues("fence.working-directory=" + tempDir, "fence.api-uri=http://localhost:8080/api")
                .run(context -> assertEquals(
                        URI.create("http://localhost:8080/api"),
                        context.getBean(FenceProperties.class).apiUri()
                ));
    }

    @Test
    void failsOnStartupWithoutWorkingDirectory() {
        contextRunner.run(context -> assertNotNull(context.getStartupFailure()));
    }

    @Test
    void failsOnStartupForMissingWorkingDirectory() {
        contextRunner
                .withPropertyValues("fence.working-directory=" + tempDir.resolve("missing"))
                .run(context -> assertNotNull(context.getStartupFailure()));
    }

    @Test
    void failsOnStartupIfWorkingDirectoryIsAFile() throws IOException {
        Path file = Files.createFile(tempDir.resolve("file.txt"));

        contextRunner
                .withPropertyValues("fence.working-directory=" + file)
                .run(context -> assertNotNull(context.getStartupFailure()));
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties(FenceProperties.class)
    static class TestConfiguration {

    }

}
