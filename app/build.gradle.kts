plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.aichatpro.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.aichatpro.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    // Java 与 Kotlin 的 JVM target 必须一致，否则 AGP 8.x 报
    // "Inconsistent JVM-target compatibility detected ... (1.8) and (17)"
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
