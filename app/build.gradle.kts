
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.nexar.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.nexar.launcher"
        minSdk = 23
        targetSdk = 28
        versionCode = 2
        versionName = "2.0.0-feature-preview"
    }

    // Java and Kotlin JVM target compatibility
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
