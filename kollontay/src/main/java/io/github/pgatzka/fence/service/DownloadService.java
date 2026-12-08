package io.github.pgatzka.fence.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static io.github.pgatzka.fence.util.AssertionUtil.assertDirectory;
import static io.github.pgatzka.fence.util.AssertionUtil.assertExists;

@Slf4j
@Service
public class DownloadService {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * Downloads the resource at {@code uri} to {@code path}, replacing an existing file.
     *
     * @throws IllegalStateException if the parent of {@code path} does not exist or is not a directory
     * @throws IOException           if the request fails, the response status is not 2xx or the file cannot be written
     */
    public void download(URI uri, Path path) throws IOException, InterruptedException {
        Path parent = path.toAbsolutePath().getParent();
        assertExists(parent);
        assertDirectory(parent);

        log.atInfo()
                .setMessage("Downloading file")
                .addKeyValue("uri", uri)
                .addKeyValue("path", path)
                .log();

        HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
        HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());

        try (InputStream body = response.body()) {
            int statusCode = response.statusCode();
            if (statusCode < 200 || statusCode >= 300) {
                throw new IOException("Download of " + uri + " failed with status " + statusCode);
            }
            long bytes = Files.copy(body, path, StandardCopyOption.REPLACE_EXISTING);

            log.atInfo()
                    .setMessage("Downloaded file")
                    .addKeyValue("uri", uri)
                    .addKeyValue("path", path)
                    .addKeyValue("bytes", bytes)
                    .log();
        }
    }

}
