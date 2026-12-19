plugins {
    id("textile-library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(project(":"))
        }
    }
}
