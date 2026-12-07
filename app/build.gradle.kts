// Single source of truth for the version: shown in the app and used in every APK file name.
val appVersionName = "0.3.1"
val appVersionCode = 4

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "dev.acido.pickment"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "dev.acido.pickment"
        minSdk = 31
        targetSdk = 37
        versionCode = appVersionCode
        versionName = appVersionName
    }

    // One fixed, committed debug key: without it every CI run makes a new random key and
    // Android refuses to install a new APK over the previous one ("App not installed").
    // Debug-only and public on purpose; a real release key would live in a repo secret.
    signingConfigs {
        getByName("debug") {
            storeFile = file("pickment-debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

// APKs come out as pickment-v<version>-<buildType>.apk, e.g. pickment-v0.2.0-debug.apk
base {
    archivesName = "pickment-v$appVersionName"
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material.color.utilities)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
