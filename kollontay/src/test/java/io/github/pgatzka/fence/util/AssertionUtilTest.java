package io.github.pgatzka.fence.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.github.pgatzka.fence.util.AssertionUtil.assertDirectory;
import static io.github.pgatzka.fence.util.AssertionUtil.assertExists;
import static io.github.pgatzka.fence.util.AssertionUtil.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class AssertionUtilTest {

    @TempDir
    Path tempDir;

    @Test
    void assertNotNullAcceptsValue() {
        assertDoesNotThrow(() -> assertNotNull(tempDir, "tempDir"));
    }

    @Test
    void assertNotNullThrowsForNull() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> assertNotNull(null, "tempDir"));

        assertEquals("Value is null: tempDir", exception.getMessage());
    }

    @Test
    void assertExistsAcceptsExistingDirectory() {
        assertDoesNotThrow(() -> assertExists(tempDir));
    }

    @Test
    void assertExistsAcceptsExistingFile() throws IOException {
        Path file = Files.createFile(tempDir.resolve("file.txt"));

        assertDoesNotThrow(() -> assertExists(file));
    }

    @Test
    void assertExistsThrowsForMissingPath() {
        Path missing = tempDir.resolve("missing");

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> assertExists(missing));

        assertEquals("Path does not exist: " + missing, exception.getMessage());
    }

    @Test
    void assertDirectoryAcceptsDirectory() {
        assertDoesNotThrow(() -> assertDirectory(tempDir));
    }

    @Test
    void assertDirectoryThrowsForFile() throws IOException {
        Path file = Files.createFile(tempDir.resolve("file.txt"));

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> assertDirectory(file));

        assertEquals("Path is not a directory: " + file, exception.getMessage());
    }

    @Test
    void assertDirectoryThrowsForMissingPath() {
        Path missing = tempDir.resolve("missing");

        assertThrows(IllegalStateException.class, () -> assertDirectory(missing));
    }

}
