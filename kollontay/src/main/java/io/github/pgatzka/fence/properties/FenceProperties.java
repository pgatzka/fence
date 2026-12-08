package io.github.pgatzka.fence.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.net.URI;
import java.nio.file.Path;

import static io.github.pgatzka.fence.util.AssertionUtil.assertDirectory;
import static io.github.pgatzka.fence.util.AssertionUtil.assertExists;
import static io.github.pgatzka.fence.util.AssertionUtil.assertNotNull;

/**
 * @param workingDirectory existing directory in which every load creates its own directory
 * @param apiUri           base URI of the API the data is loaded from
 */
@ConfigurationProperties("fence")
public record FenceProperties(Path workingDirectory, @DefaultValue("https://json.tarkov.dev/") URI apiUri) {

    public FenceProperties {
        assertNotNull(workingDirectory, "fence.working-directory");
        assertExists(workingDirectory);
        assertDirectory(workingDirectory);
        assertNotNull(apiUri, "fence.api-uri");
    }

}
