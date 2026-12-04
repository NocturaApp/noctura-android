// Proiectul Android Noctura: un singur modul, `app`. Miezul Rust stă în `core/`
// și se compilează din `app/build.gradle.kts`, prin `scripts/build-core.sh`.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "noctura-android"
include(":app")
