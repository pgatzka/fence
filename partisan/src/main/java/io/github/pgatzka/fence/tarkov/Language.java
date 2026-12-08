package io.github.pgatzka.fence.tarkov;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Language {
    // CS("cs", "czech"),
    // DE("de", "german"),
    // ES("es", "spanish"),
    // ES_MX("es-mx", "spanish-mexico"),
    // FR("fr", "french"),
    // HU("hu", "hungarian"),
    // ID("id", "indonesian"),
    // IT("it", "italian"),
    // JA("ja", "japanese"),
    // KO("ko", "korean"),
    // PL("pl", "polish"),
    // PT("pt", "portuguese"),
    // RO("ro", "romanian"),
    // RU("ru", "russian"),
    // SK("sk", "slovak"),
    // TH("th", "thai"),
    // TR("tr", "turkish"),
    // VN("vn", "vietnamese"),
    // ZH("zh", "chinese"),
    EN("en", "english");

    private final String id;

    private final String prettyName;
}
