pluginManagement {
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases")
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

rootProject.name = "TheyAreNotStandingOnAir"

stonecutter {
    create(rootProject) {
        versions("26.3", "26.4")
        vcsVersion = "26.3"
    }
}
