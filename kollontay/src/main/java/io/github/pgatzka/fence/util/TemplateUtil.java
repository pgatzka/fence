package io.github.pgatzka.fence.util;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TemplateUtil {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{(\\w+)}");

    /**
     * Replaces every {@code {name}} placeholder in {@code template} with its value from {@code values}.
     *
     * @throws IllegalStateException if {@code values} has no value for a placeholder; the message lists the
     *                               available placeholder names
     */
    public static String expand(String template, Map<String, String> values) {
        return PLACEHOLDER.matcher(template).replaceAll(match -> {
            String name = match.group(1);
            String value = values.get(name);
            if (value == null) {
                throw new IllegalStateException(
                        "No value for placeholder: " + name + ", available: " + new TreeSet<>(values.keySet())
                );
            }
            return Matcher.quoteReplacement(value);
        });
    }

}
