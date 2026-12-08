package io.github.pgatzka.fence.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SplitServiceTest {

    @TempDir
    Path tempDir;

    SplitService splitService = new SplitService(new JsonMapper());

    @Test
    void splitWritesOneFilePerEntryOfMapSection() throws IOException {
        Path source = source("""
                {"data": {"armorMaterials": {
                    "Aramid": {"id": "Aramid", "destructibility": 0.25},
                    "Ceramic": {"id": "Ceramic", "destructibility": 0.8}
                }}}
                """);

        splitService.split(source, tempDir, "items");

        assertEquals(List.of("armorMaterials/Aramid.json", "armorMaterials/Ceramic.json"), files());
        assertEquals("{\"id\":\"Aramid\",\"destructibility\":0.25}", read("armorMaterials/Aramid.json"));
        assertEquals("{\"id\":\"Ceramic\",\"destructibility\":0.8}", read("armorMaterials/Ceramic.json"));
    }

    @Test
    void splitWritesOneFilePerElementOfArraySectionWithIds() throws IOException {
        Path source = source("""
                {"data": {"skills": [{"id": "AimDrills", "name": "Aim"}, {"id": "Endurance", "name": "End"}]}}
                """);

        splitService.split(source, tempDir, "items");

        assertEquals(List.of("skills/AimDrills.json", "skills/Endurance.json"), files());
        assertEquals("{\"id\":\"Endurance\",\"name\":\"End\"}", read("skills/Endurance.json"));
    }

    @Test
    void splitWritesOneFileForArraySectionWithoutIds() throws IOException {
        Path source = source("""
                {"data": {
                    "playerLevels": [{"level": 1, "exp": 0}, {"level": 2, "exp": 1000}],
                    "specialItems": ["a", "b"],
                    "mixed": [{"id": "a"}, {"name": "b"}],
                    "duplicates": [{"id": "a"}, {"id": "a"}]
                }}
                """);

        splitService.split(source, tempDir, "items");

        assertEquals(
                List.of(
                        "duplicates/duplicates.json",
                        "mixed/mixed.json",
                        "playerLevels/playerLevels.json",
                        "specialItems/specialItems.json"
                ),
                files()
        );
        assertEquals(
                "[{\"level\":1,\"exp\":0},{\"level\":2,\"exp\":1000}]",
                read("playerLevels/playerLevels.json")
        );
        assertEquals("[\"a\",\"b\"]", read("specialItems/specialItems.json"));
    }

    @Test
    void splitWritesOneFileForSectionThatIsNeitherMapNorArray() throws IOException {
        Path source = source("""
                {"data": {"fleaMarket": {"name": "FleaMarket", "minPlayerLevel": 15}, "version": 3}}
                """);

        splitService.split(source, tempDir, "items");

        assertEquals(List.of("fleaMarket/fleaMarket.json", "version/version.json"), files());
        assertEquals("{\"name\":\"FleaMarket\",\"minPlayerLevel\":15}", read("fleaMarket/fleaMarket.json"));
        assertEquals("3", read("version/version.json"));
    }

    @Test
    void splitTreatsObjectAsSingleIfAnIdDiffersFromItsKey() throws IOException {
        Path source = source("""
                {"data": {"section": {"a": {"id": "a"}, "b": {"id": "other"}}, "items": {"x": {"id": "x"}}}}
                """);

        splitService.split(source, tempDir, "items");

        assertEquals(List.of("items/x.json", "section/section.json"), files());
        assertEquals("{\"a\":{\"id\":\"a\"},\"b\":{\"id\":\"other\"}}", read("section/section.json"));
    }

    @Test
    void splitCreatesDirectoryWithoutFilesForEmptySection() throws IOException {
        Path source = source("""
                {"data": {"stationaryWeapons": {}, "prestige": []}}
                """);

        splitService.split(source, tempDir, "maps");

        assertEquals(List.of(), files());
        assertTrue(Files.isDirectory(tempDir.resolve("stationaryWeapons")));
        assertTrue(Files.isDirectory(tempDir.resolve("prestige")));
    }

    @Test
    void splitUsesNameIfDataIsMap() throws IOException {
        Path source = source("""
                {"data": {"54cb": {"id": "54cb", "name": "Prapor"}, "579d": {"id": "579d", "name": "Fence"}}}
                """);

        splitService.split(source, tempDir, "traders");

        assertEquals(List.of("traders/54cb.json", "traders/579d.json"), files());
        assertEquals("{\"id\":\"579d\",\"name\":\"Fence\"}", read("traders/579d.json"));
    }

    @Test
    void splitUsesNameIfDataIsArray() throws IOException {
        Path source = source("""
                {"data": [{"id": "b1"}, {"id": "b2"}]}
                """);

        splitService.split(source, tempDir, "barters");

        assertEquals(List.of("barters/b1.json", "barters/b2.json"), files());
        assertEquals("{\"id\":\"b2\"}", read("barters/b2.json"));
    }

    @Test
    void splitThrowsIfFileHasNoData() throws IOException {
        Path source = source("""
                {"translations": []}
                """);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> splitService.split(source, tempDir, "items")
        );

        assertEquals("No data in file: " + source, exception.getMessage());
    }

    @Test
    void splitThrowsIfKeyIsNotUsableAsFileName() throws IOException {
        Path source = source("""
                {"data": {"../outside": {"id": "../outside"}}}
                """);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> splitService.split(source, tempDir, "items")
        );

        assertEquals("Not usable as file name: ../outside", exception.getMessage());
        assertEquals(List.of(), files());
    }

    @Test
    void splitThrowsIfTargetDirectoryDoesNotExist() throws IOException {
        Path source = source("""
                {"data": []}
                """);

        assertThrows(IllegalStateException.class, () -> splitService.split(source, tempDir.resolve("missing"), "items"));
    }

    // The source is kept next to the target directory, so that it does not show up in files().
    private Path source(String content) throws IOException {
        return Files.writeString(Files.createTempFile(tempDir.getParent(), "source", ".json"), content);
    }

    private String read(String file) throws IOException {
        return Files.readString(tempDir.resolve(file));
    }

    private List<String> files() throws IOException {
        try (Stream<Path> paths = Files.walk(tempDir)) {
            return paths.filter(Files::isRegularFile)
                    .map(path -> tempDir.relativize(path).toString().replace('\\', '/'))
                    .sorted()
                    .toList();
        }
    }

}
