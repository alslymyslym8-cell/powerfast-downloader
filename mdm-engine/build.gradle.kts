import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :mdm-engine — the Mister Download Manager engine as a native library (libpfmdm.so) and the one
// Kotlin class that loads it (MdmNative). The engine's source is GPL-3.0-or-later; everything else
// in the app talks to it only through :mdm-bridge (JSON over a loopback socket).
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

// The helper programs video look-ups need (helpers/, HELPERS.md): Python with yt-dlp, QuickJS and
// ffmpeg, about 37 MB per ABI. `-Ppfmdm.helpers=false` builds without them: the engine then answers
// a video look-up with "no-ytdlp", as it did before they were added.
val withHelpers = (findProperty("pfmdm.helpers") as String?) != "false"

android {
    namespace = "com.powerfast.mdmengine"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // libpfmdm.so calls MdmNative and org.rustls.platformverifier by name.
        consumerProguardFiles("consumer-rules.pro")
    }

    sourceSets {
        getByName("main") {
            if (withHelpers) {
                // The programs, as lib*.so (helpers/SHA256SUMS), and their licences as the APK's
                // assets (licenses/mdm-helpers/).
                jniLibs.srcDir("helpers/jniLibs")
                assets.srcDir("helpers/assets")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }

    // The helper programs (HELPERS.md) run only from nativeLibraryDir: the test APK's native
    // libraries are compressed, so the system extracts them on install (the app module needs the
    // same: HELPERS.md "What the app module must do"). The *.zip.so files are zips, not programs:
    // nothing to strip.
    packaging {
        jniLibs {
            useLegacyPackaging = true
            keepDebugSymbols += "**/*.zip.so"
        }
    }
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    // rustls-platform-verifier's Java half (CertificateVerifier and two small classes): the engine's
    // HTTPS certificate checks go through it to Android's own. The classes of the project's
    // rustls-platform-verifier-0.2.0.aar, the version upstream/Cargo.lock pins
    // (rustls-platform-verifier-android 0.2.0); MIT OR Apache-2.0, licences beside it in libs/.
    implementation(files("libs/rustls-platform-verifier-0.2.0.jar"))

    // EngineOnDeviceTest: the library on an emulator or device (.github/workflows/mdm-emulator.yml).
    androidTestImplementation(project(":mdm-bridge"))
    androidTestImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
}

// Rebuilds src/main/jniLibs/<abi>/libpfmdm.so (and libc++_shared.so) from ffi/ and upstream/ with
// cargo-ndk: `./gradlew :mdm-engine:cargoBuildEngine [-Ppfmdm.abis=arm64-v8a,x86_64]`. Not part of
// any other task: a normal build packages the committed libraries. It takes tens of minutes per ABI
// (whole-program optimisation); build-engine.sh says what it needs installed.
tasks.register<Exec>("cargoBuildEngine") {
    group = "build"
    description = "Rebuilds libpfmdm.so (the MDM engine) for Android with cargo-ndk"
    val abis = ((findProperty("pfmdm.abis") as String?) ?: "arm64-v8a,x86_64").split(',').map(String::trim)
    workingDir = projectDir
    commandLine(listOf("bash", file("build-engine.sh").path) + abis)
}
