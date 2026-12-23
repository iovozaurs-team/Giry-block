plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.giry.mobile"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.giry.mobile"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        debug {
            // Debug-only ADB export via run-as. Do not distribute this build as a secure release.
            isDebuggable = true
        }
        release {
            isMinifyEnabled = false
            // Release is not debuggable; export should use the in-app SAF flow.
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}
