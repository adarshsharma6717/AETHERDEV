rootProject.name = "MySandvik"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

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

include(":domain")
include(":data-mock")
include(":designsystem")
include(":presentation")
include(":composeApp")
