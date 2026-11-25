import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :nearby — Team R5 Android side of the signature innovations (N-028 offline share, N-106 phone-to-phone
// update check, N-091 spoken status, N-102/N-104 device signals). Platform APIs only: Wi-Fi Direct through
// android.net.wifi.p2p, the system text-to-speech, PackageManager. No Google Play Services, no androidx,
// no third-party dependency: the only dependency is the pure-JVM :innovations module.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.powerfast.nearby"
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

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":innovations"))
}
