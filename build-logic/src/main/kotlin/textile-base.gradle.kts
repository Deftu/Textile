import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

plugins {
    kotlin("multiplatform")
    `maven-publish`
    signing
}

repositories {
    mavenCentral()
}

kotlin {
    explicitApi()

    jvm {
        withSourcesJar()
    }

    js(IR) {
        generateTypeScriptDefinitions()
        binaries.library()
        browser()
        nodejs()
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        generateTypeScriptDefinitions()
        binaries.library()
        browser()
    }

    macosArm64()
    iosArm64()
    iosSimulatorArm64()
}

tasks.named<Jar>("jvmJar") {
    // Forge and NeoForge dev runs do not let mods see a library without this.
    manifest.attributes(
        "FMLModType" to "GAMELIBRARY",
        // Otherwise the name comes from the file name, which differs between the classpath and a mod that
        // bundles this jar, and NeoForge rejects the two as separate modules with the same packages.
        "Automatic-Module-Name" to "dev.deftu.${project.name.replace('-', '.')}",
    )
}

// Loom and ModDevGradle name a bundled jar after its capability. The mod bundles this one, so that
// it gets the same name as in mods that bundle the published library, and loaders keep only one copy.
configurations.consumable("bundledElements") {
    attributes {
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(KotlinPlatformType.attribute, KotlinPlatformType.jvm)
    }
    outgoing.capability("$group:${project.name}-jvm:$version")
    outgoing.artifact(tasks.named("jvmJar"))
}

publishing {
    val username = providers.gradleProperty("deftu.publishing.username")
        .orElse(providers.environmentVariable("DEFTU_PUBLISHING_USERNAME"))
    val password = providers.gradleProperty("deftu.publishing.password")
        .orElse(providers.environmentVariable("DEFTU_PUBLISHING_PASSWORD"))

    repositories {
        for (channel in listOf("Releases", "Snapshots")) {
            maven("https://maven.deftu.dev/${channel.lowercase()}") {
                name = "Deftu$channel"
                credentials {
                    this.username = username.orNull
                    this.password = password.orNull
                }
            }
        }
    }
}

if (hasProperty("signing.password")) {
    signing {
        sign(publishing.publications)
    }
}
