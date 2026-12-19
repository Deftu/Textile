import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("textile-base")
}

repositories {
    google()
}

kotlin {
    jvm {
        // Compose itself needs Java 11.
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(11))
    }
}

// Text alone does not need Compose's renderer, and PolyCompose, which brings its own to Minecraft,
// refuses to start next to it. Applications get it from Compose UI.
// Every Compose module has to exclude it: Gradle drops the exclusion of a single one when the
// project also depends on `ui-text` directly without its transitive dependencies.
for (name in listOf("jvmApiElements", "jvmRuntimeElements")) {
    configurations.named(name) {
        exclude(group = "org.jetbrains.skiko")
    }
}
