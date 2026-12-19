pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "textile"

for (module in listOf("ansi", "compose", "compose-minecraft", "discord", "minecraft")) {
    // Kotlin names the artifact of every target after the project.
    include(":textile-$module")
    project(":textile-$module").projectDir = file(module)
}
