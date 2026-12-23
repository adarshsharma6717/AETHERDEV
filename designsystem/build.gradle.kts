plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget()
    jvm("desktop")
    iosArm64()
    iosSimulatorArm64()

    jvmToolchain(17)

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.ui)
            implementation(compose.components.resources)
        }
        androidMain.dependencies {
            implementation(libs.androidx.core)
        }
    }
}

android {
    namespace = "com.sandvik.mysandvik.designsystem"
    compileSdk = 36
    defaultConfig.minSdk = 26
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.sandvik.mysandvik.designsystem.resources"
}
