plugins {
    id("textile-compose-library")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":"))
            api("org.jetbrains.compose.ui:ui-text:1.10.3")
            api("org.jetbrains.compose.runtime:runtime:1.10.3")
        }
    }
}
