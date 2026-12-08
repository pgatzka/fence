plugins {
    alias(libs.plugins.org.sonarqube)
}

sonar {
    properties {
        property("sonar.projectKey", "io.github.pgatzka:fence")
        property("sonar.organization", "pgatzka")
        property("sonar.host.url", "https://sonarcloud.io")
    }
}
