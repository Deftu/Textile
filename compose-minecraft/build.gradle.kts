plugins {
    id("textile-compose-library")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":textile-compose"))
            api(project(":textile-minecraft"))
        }
    }
}
