package io.github.pgatzka.fence.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import static io.github.pgatzka.fence.util.AssertionUtil.assertDirectory;
import static io.github.pgatzka.fence.util.AssertionUtil.assertExists;

/**
 * Splits a data file into one file per entry, working on the JSON tree only.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SplitService {

    private static final Pattern FILE_NAME = Pattern.compile("[A-Za-z0-9_-][A-Za-z0-9._-]*");

    private final JsonMapper jsonMapper;

    /**
     * Splits the {@code data} of {@code source} into the files {@code <section>/<id>.json} below
     * {@code targetDirectory}.
     * <p>
     * If {@code data} is an array or a map, it is the only section and is called {@code name}. Otherwise every
     * field of {@code data} is a section called like the field. A section is written depending on what it is:
     * <ul>
     *     <li>a map, which is an object where every value is an object whose {@code id} is the key it is
     *     stored under: one file per entry, called like the key</li>
     *     <li>an array where every element is an object with its own {@code id}: one file per element, called
     *     like the id</li>
     *     <li>an empty object or array: a directory without files, because it cannot be told what it would
     *     hold</li>
     *     <li>anything else, including an array whose elements have no ids: one file, called like the
     *     section</li>
     * </ul>
     *
     * @throws IllegalStateException if {@code targetDirectory} does not exist or is not a directory, if
     *                               {@code source} has no {@code data}, or if a section or id cannot be used
     *                               as a file name
     * @throws IOException           if a directory or file cannot be written
     */
    public void split(Path source, Path targetDirectory, String name) throws IOException {
        assertExists(targetDirectory);
        assertDirectory(targetDirectory);

        JsonNode data = jsonMapper.readTree(source).get("data");
        if (data == null) {
            throw new IllegalStateException("No data in file: " + source);
        }

        if (data.isObject() && !data.isEmpty() && entries(data) == null) {
            for (Map.Entry<String, JsonNode> section : data.properties()) {
                writeSection(targetDirectory, section.getKey(), section.getValue());
            }
        } else {
            writeSection(targetDirectory, name, data);
        }
    }

    private void writeSection(Path targetDirectory, String section, JsonNode node) throws IOException {
        Path directory = Files.createDirectories(targetDirectory.resolve(fileName(section)));

        Map<String, JsonNode> entries = entries(node);
        String kind;
        if (entries == null) {
            kind = "single";
            entries = Map.of(section, node);
        } else if (entries.isEmpty()) {
            kind = "empty";
        } else {
            kind = node.isArray() ? "array" : "map";
        }

        for (Map.Entry<String, JsonNode> entry : entries.entrySet()) {
            jsonMapper.writeValue(directory.resolve(fileName(entry.getKey()) + ".json"), entry.getValue());
        }

        log.atInfo()
                .setMessage("Split section")
                .addKeyValue("section", section)
                .addKeyValue("kind", kind)
                .addKeyValue("files", entries.size())
                .addKeyValue("directory", directory)
                .log();
    }

    /**
     * The entries of a map or of an array of objects with ids, by id. {@code null} if {@code node} is neither.
     */
    private static Map<String, JsonNode> entries(JsonNode node) {
        Map<String, JsonNode> entries = new LinkedHashMap<>();
        if (node.isObject()) {
            for (Map.Entry<String, JsonNode> entry : node.properties()) {
                if (!entry.getKey().equals(id(entry.getValue()))) {
                    return null;
                }
                entries.put(entry.getKey(), entry.getValue());
            }
            return entries;
        }
        if (node.isArray()) {
            for (JsonNode element : node.values()) {
                String id = id(element);
                if (id == null || entries.put(id, element) != null) {
                    return null;
                }
            }
            return entries;
        }
        return null;
    }

    private static String id(JsonNode node) {
        return node.isObject() ? node.path("id").stringValue(null) : null;
    }

    private static String fileName(String name) {
        if (!FILE_NAME.matcher(name).matches()) {
            throw new IllegalStateException("Not usable as file name: " + name);
        }
        return name;
    }

}
