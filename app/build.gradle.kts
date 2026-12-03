plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.rifat.neonsnake"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.rifat.neonsnake"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        create("release") {
            storeFile = file("signing/neonsnake.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD") ?: "neonsnake2026"
            keyAlias = System.getenv("KEY_ALIAS") ?: "neonsnake"
            keyPassword = System.getenv("KEY_PASSWORD") ?: "neonsnake2026"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    implementation("androidx.core:core-ktx:1.13.1")
}
