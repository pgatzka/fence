package io.github.pgatzka.fence.tarkov;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Endpoint {
    BARTERS("barters", "/{{gameMode}}/barters"),
    CRAFTS("crafts", "/{{gameMode}}/crafts"),
    HIDEOUT("hideout", "/{{gameMode}}/hideout", "/{{gameMode}}/hideout/{{language}}"),
    ITEMS("items", "/{{gameMode}}/items", "/{{gameMode}}/items/{{language}}"),
    MAPS("maps", "/{{gameMode}}/maps", "/{{gameMode}}/maps/{{language}}"),
    TASKS("tasks", "/{{gameMode}}/tasks", "/{{gameMode}}/tasks/{{language}}"),
    TRADERS("traders", "/{{gameMode}}/traders", "/{{gameMode}}/traders/{{language}}");

    private final String id;

    private final String dataURI;

    private final boolean translated;

    private final String translationsURI;

    Endpoint(String id, String dataURI) {
        this(id, dataURI, false, null);
    }

    Endpoint(String id, String dataURI, String translationsURI) {
        this(id, dataURI, true, translationsURI);
    }

}
