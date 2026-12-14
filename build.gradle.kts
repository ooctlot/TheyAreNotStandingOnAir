import java.util.Properties

plugins {
    `java-library`
    id("dev.kikugie.loom-back-compat")
    `maven-publish`
}

val modId = providers.gradleProperty("mod_id").get()
val minecraftVersion = sc.current.version
val javaVersion = 25
val versionProperties = Properties().apply {
    project.file("gradle.properties").reader().use { load(it) }
}
val loaderVersion = versionProperties.getProperty("fabric_loader_version")
    ?: error("Missing fabric_loader_version for $minecraftVersion")

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

base {
    archivesName = "$modId-$minecraftVersion"
}

repositories {
    mavenCentral()
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()
    modImplementation("net.fabricmc:fabric-loader:$loaderVersion")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.processResources {
    val metadata = mapOf(
        "mod_id" to modId,
        "name" to providers.gradleProperty("mod_name").get(),
        "description" to providers.gradleProperty("mod_description").get(),
        "version" to project.version.toString(),
        "minecraft_version" to minecraftVersion,
        "loader_version" to loaderVersion
    )
    inputs.properties(metadata)
    filesMatching("fabric.mod.json") {
        expand(metadata)
    }
}

tasks.jar {
    from(rootProject.file("LICENSE")) {
        rename { "${it}_$modId" }
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = "$modId-$minecraftVersion"
            from(components["java"])
        }
    }
}
