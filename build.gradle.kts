import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("java")
    alias(libs.plugins.lombok)
    alias(libs.plugins.plugin.yml.paper)
}

group = providers.gradleProperty("group").get()

val baseVersion = providers.gradleProperty("baseVersion").get()
val isCiRelease = providers.environmentVariable("GITHUB_EVENT_NAME").orNull == "release"
val isLocalRelease = providers.gradleProperty("release").isPresent
val tagVersion = providers.environmentVariable("GITHUB_REF_NAME").orNull?.removePrefix("v")

version = when {
    isCiRelease && !tagVersion.isNullOrBlank() -> tagVersion
    isLocalRelease -> baseVersion
    else -> "$baseVersion-SNAPSHOT"
}

repositories {
    mavenCentral()

    // Library repositories
    maven {
        name = "papermc"
        url = uri("https://repo.papermc.io/repository/maven-public/")
    }
    maven {
        name = "reposilite"
        url = uri("https://repo.spektrsoyuz.com/releases/")
    }
    maven("https://maven.enginehub.org/repo/")
}

dependencies {
    // Library dependencies
    paperLibrary(libs.config.adapter)
    paperLibrary(libs.configurate.hocon)
    paperLibrary(libs.hikaricp)
    paperLibrary(libs.bundles.jdbi)

    compileOnly(libs.paper.api)

    // Plugin dependencies
    implementation(platform(libs.intellectualsites.bom))
    compileOnly(libs.bundles.fawe)

    // Test dependencies
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.paper.api)
    testImplementation(libs.config.adapter)
    testImplementation(libs.configurate.hocon)
    testImplementation(libs.hikaricp)
    testImplementation(libs.bundles.jdbi)

    testRuntimeOnly(libs.junit.platform.launcher)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks {
    generatePaperPluginDescription {
        useDefaultCentralProxy()
    }
    test {
        useJUnitPlatform()
        dependsOn("generatePaperPluginDescription")
        jvmArgs("-Xshare:off")

        maxHeapSize = "1G"
    }
}

paper {
    name = "basics"
    version = project.version.toString()
    main = "com.spektrsoyuz.basics.BasicsPlugin"
    description = "A lightweight essential commands plugin"
    apiVersion = "26.4"
    website = "https://spektrsoyuz.com"
    authors = listOf("SpektrSoyuz")
    foliaSupported = true
    loader = "com.spektrsoyuz.basics.BasicsPluginLoader"
    generateLibrariesJson = true

    serverDependencies {
        // Optional dependencies
        register("Vault") {
            load = PaperPluginDescription.RelativeLoadOrder.AFTER
            required = false
            joinClasspath = true
        }
        register("FastAsyncWorldEdit") {
            load = PaperPluginDescription.RelativeLoadOrder.AFTER
            required = false
            joinClasspath = true
        }
    }

    permissions {

    }
}