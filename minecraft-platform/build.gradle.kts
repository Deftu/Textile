import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType
import org.polyfrost.gradle.features.loader.GenerateModsToml

plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
}

polyfrost {
    fabricApi = false
    tests { mixinTest = false }

    publishing {
        maven = true
        mavenDependencies = true
        mavenArtifactId = "textile-minecraft-platform-{mc}-{loaderId}"
        mavenRepositories("releases", "snapshots")
    }
}

kotlin.explicitApi()

// The Polyfrost plugin asks for the loader the mod is compiled with, which would lock out everyone on an older one.
tasks.withType<GenerateModsToml>().configureEach { loaderVersion = polyfrost.prop("mod.min_loader") }

dependencies {
    val bundle = if (configurations.findByName("jarJar") != null) "jarJar" else "include"
    for (module in listOf("textile", "textile-minecraft")) {
        val library = "dev.deftu:$module:${polyfrost.prop("mod.version")}"
        api(library)
        bundle(library) {
            isTransitive = false
            attributes { attribute(KotlinPlatformType.attribute, KotlinPlatformType.jvm) }
            capabilities { requireCapability("dev.deftu:$module-jvm") }
        }
    }

    // Optional at runtime. The bridge may only use what 4.17 and 5.x share.
    compileOnly("net.kyori:adventure-api:4.25.0")
    compileOnly("net.kyori:adventure-text-serializer-gson:4.25.0")
}

// ModDevGradle publishes the Forge jar through these, and leaves the dependencies out.
configurations.matching { it.name == "reobfApiElements" || it.name == "reobfRuntimeElements" }.configureEach {
    extendsFrom(configurations.api.get())
}

// Without Mixins nothing writes the refmap mappings that the Forge reobfuscation reads.
tasks.matching { it.name == "reobfJar" }.configureEach {
    val mappings = layout.buildDirectory.file("mixin/textile.refmap.json.mappings.tsrg").get().asFile
    doFirst {
        mappings.parentFile.mkdirs()
        mappings.writeText("tsrg2 left right\n")
    }
}
