plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(fromPlugin(libs.plugins.io.freefair.lombok))
}

fun fromPlugin( pluginProvider: Provider<PluginDependency>): Provider<String> {
    return pluginProvider.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}" }
}

