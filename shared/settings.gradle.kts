pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
    // animal-sniffer е и в Maven Central (ru.vyarus:gradle-animalsniffer-plugin) — направо оттам, без
    // маркера в Gradle Plugin Portal (в CI порталът понякога не отговаря и lint падаше при настройката).
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id == "ru.vyarus.animalsniffer") useModule("ru.vyarus:gradle-animalsniffer-plugin:${requested.version}")
        }
    }
}
dependencyResolutionManagement {
    repositories { mavenCentral() }
    versionCatalogs {
        create("libs") { from(files("../gradle/libs.versions.toml")) }
    }
}
rootProject.name = "shared"
