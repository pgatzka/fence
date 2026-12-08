package io.github.pgatzka.fence.service;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DownloadServiceTest {

    private static final String CONTENT = "file content";

    @TempDir
    Path tempDir;

    HttpServer server;

    DownloadService downloadService = new DownloadService();

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/file", exchange -> {
            byte[] body = CONTENT.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.createContext("/missing", exchange -> {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        });
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void downloadWritesFile() throws Exception {
        Path target = tempDir.resolve("file.txt");

        downloadService.download(uri("/file"), target);

        assertEquals(CONTENT, Files.readString(target));
    }

    @Test
    void downloadOverwritesExistingFile() throws Exception {
        Path target = Files.writeString(tempDir.resolve("file.txt"), "old content");

        downloadService.download(uri("/file"), target);

        assertEquals(CONTENT, Files.readString(target));
    }

    @Test
    void downloadThrowsWhenParentDoesNotExist() {
        Path target = tempDir.resolve("missing").resolve("file.txt");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> downloadService.download(uri("/file"), target));

        assertEquals("Path does not exist: " + target.getParent(), exception.getMessage());
    }

    @Test
    void downloadThrowsWhenParentIsNotDirectory() throws IOException {
        Path parent = Files.createFile(tempDir.resolve("parent"));
        Path target = parent.resolve("file.txt");

        IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> downloadService.download(uri("/file"), target));

        assertEquals("Path is not a directory: " + parent, exception.getMessage());
    }

    @Test
    void downloadThrowsOnErrorStatus() {
        Path target = tempDir.resolve("file.txt");

        IOException exception = assertThrows(IOException.class,
                () -> downloadService.download(uri("/missing"), target));

        assertEquals("Download of " + uri("/missing") + " failed with status 404", exception.getMessage());
        assertFalse(Files.exists(target));
    }

    private URI uri(String path) {
        return URI.create("http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort() + path);
    }

}
