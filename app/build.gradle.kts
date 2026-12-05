plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.remindr.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.remindr.app"
        minSdk = 23
        targetSdk = 34
        versionCode = 14
        versionName = "3.3.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("signing/remindr-personal.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "remindr2026"
            keyAlias = System.getenv("KEY_ALIAS") ?: "remindr"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "remindr2026"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            isMinifyEnabled = false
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

dependencies {
}
