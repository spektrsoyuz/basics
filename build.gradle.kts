import net.minecrell.pluginyml.bukkit.BukkitPluginDescription
import net.minecrell.pluginyml.paper.PaperPluginDescription

plugins {
    id("java")
    id("maven-publish")
    alias(libs.plugins.shadow)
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
        url = uri("https://repo.spektrsoyuz.com/releases")
    }
}

dependencies {
    // Library dependencies
    implementation(libs.config.adapter)
    implementation(libs.configurate.hocon)
    implementation(libs.hikaricp)
    implementation(libs.bundles.jdbi)

    compileOnly(libs.paper.api)

    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito.core)
    testImplementation(libs.paper.api)

    testRuntimeOnly(libs.junit.platform.launcher)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.named<Test>("test") {
    useJUnitPlatform()
    jvmArgs("-Xshare:off")

    maxHeapSize = "1G"
}

tasks {
    build {
        dependsOn(shadowJar)
    }
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("basics")
        minimize()
    }
}

paper {
    name = "basics"
    version = project.version.toString()
    main = "com.spektrsoyuz.basics.BasicsPlugin"
    description = "A lightweight essential commands plugin"
    apiVersion = "26.3"
    website = "https://spektrsoyuz.com"
    authors = listOf("SpektrSoyuz")
    foliaSupported = true

    serverDependencies {

    }

    permissions {

    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])

            artifactId = providers.gradleProperty("artifactId").get()
        }
    }

    repositories {
        maven {
            name = "SpektrSoyuz"

            val releasesUrl = uri("https://repo.spektrsoyuz.com/releases")
            val snapshotsUrl = uri("https://repo.spektrsoyuz.com/snapshots")

            url = if (version.toString().endsWith("-SNAPSHOT")) snapshotsUrl else releasesUrl

            credentials {
                username = providers.gradleProperty("repositoryUser")
                    .orElse(providers.environmentVariable("REPOSITORY_USER"))
                    .orNull
                password = providers.gradleProperty("repositoryToken")
                    .orElse(providers.environmentVariable("REPOSITORY_TOKEN"))
                    .orNull
            }

            authentication {
                create<BasicAuthentication>("basic")
            }
        }
    }
}