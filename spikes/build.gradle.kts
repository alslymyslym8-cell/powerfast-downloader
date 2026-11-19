import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :spikes — device measurement app for the R0 device spikes (Development_Roadmap §4.0).
// Separate application id so it never touches the product app's data or signature.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// S15 needs a second APK with a higher versionCode signed by the same key: CI builds it with
// -PspikesVersionCode=2 in the same job (same debug keystore). See .github/workflows/ci.yml.
val spikesVersionCode = (findProperty("spikesVersionCode") as String?)?.toInt() ?: 1

android {
    namespace = "com.powerfast.downloader.spikes"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.powerfast.downloader.spikes"
        minSdk = 26
        targetSdk = 36
        versionCode = spikesVersionCode
        versionName = "0.0.$spikesVersionCode-r0-spikes"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        abortOnError = false
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
}
