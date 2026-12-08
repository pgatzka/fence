package io.github.pgatzka.fence.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.nio.file.Files;
import java.nio.file.Path;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AssertionUtil {

    public static void assertNotNull(Object value, String name) {
        if (value == null) {
            throw new IllegalStateException("Value is null: " + name);
        }
    }

    public static void assertExists(Path path) {
        if (!Files.exists(path)) {
            throw new IllegalStateException("Path does not exist: " + path);
        }
    }

    public static void assertDirectory(Path path) {
        if (!Files.isDirectory(path)) {
            throw new IllegalStateException("Path is not a directory: " + path);
        }
    }

}
