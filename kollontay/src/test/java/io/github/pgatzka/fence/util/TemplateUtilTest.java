package io.github.pgatzka.fence.util;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.github.pgatzka.fence.util.TemplateUtil.expand;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class TemplateUtilTest {

    @Test
    void expandReturnsTemplateWithoutPlaceholdersUnchanged() {
        assertEquals("loads/load", expand("loads/load", Map.of()));
    }

    @Test
    void expandReplacesMultiplePlaceholders() {
        Map<String, String> values = Map.of("id", "7", "gameMode", "pve");

        assertEquals("loads/load-7/pve", expand("loads/load-{id}/{gameMode}", values));
    }

    @Test
    void expandReplacesRepeatedPlaceholder() {
        assertEquals("7/7", expand("{id}/{id}", Map.of("id", "7")));
    }

    @Test
    void expandInsertsValueLiterally() {
        assertEquals("a$1\\b", expand("{value}", Map.of("value", "a$1\\b")));
    }

    @Test
    void expandThrowsForMissingValue() {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> expand("load-{id}", Map.of("gameMode", "pve", "endpoint", "items"))
        );

        assertEquals("No value for placeholder: id, available: [endpoint, gameMode]", exception.getMessage());
    }

}
