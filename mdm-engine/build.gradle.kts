import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :mdm-engine — the Mister Download Manager engine as a native library (libpfmdm.so) and the one
// Kotlin class that loads it (MdmNative). The engine's source is GPL-3.0-or-later; everything else
// in the app talks to it only through :mdm-bridge (JSON over a loopback socket).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.powerfast.mdmengine"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
