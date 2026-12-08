plugins {
    id("fence.java")
    alias(libs.plugins.io.spring.dependency.management)
    alias(libs.plugins.org.springframework.boot)
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    developmentOnly(libs.bundles.kollontay.developmentOnly)
    implementation(libs.bundles.kollontay.implementation)
    implementation(project(":partisan"))
    runtimeOnly(libs.bundles.kollontay.runtimeOnly)
    testImplementation(libs.bundles.kollontay.testImplementation)
    testRuntimeOnly(libs.bundles.kollontay.testRuntimeOnly)

    mockitoAgent(libs.org.mockito.mockito.core) { isTransitive = false }
}

tasks {
    withType<Test>().configureEach {
        jvmArgs("-javaagent:${mockitoAgent.asPath}", "-Xshare:off")
    }
    bootRun {
        systemProperties(
            "spring.profiles.active" to "development",
            "spring.docker.compose.file" to rootDir.resolve("compose.yaml").absolutePath
        )
    }
}