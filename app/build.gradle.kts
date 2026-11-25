import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :app — PowerFast Downloader UI (R1a, D-101). Talks to the download service only through
// com.powerfast.model.DownloadsApi (:model); see PowerFastApp.kt for the single injection seam.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.license.report)
}

// Release signing comes only from the environment (release.yml decodes repository secrets).
// No key is stored in this repository.
val releaseKeystore: String? = System.getenv("PF_KEYSTORE_FILE")

android {
    namespace = "com.powerfast.downloader"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.powerfast.downloader" // permanent (D-094)
        minSdk = 26
        targetSdk = 36
        versionCode = (System.getenv("PF_VERSION_CODE") ?: "1").toInt()
        versionName = "0.4.0-r1a.3"
    }

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = file(releaseKeystore)
                storePassword = System.getenv("PF_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("PF_KEY_ALIAS")
                keyPassword = System.getenv("PF_KEY_PASSWORD")
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false // R0 shell; R8 rules come with features
            if (releaseKeystore != null) signingConfig = signingConfigs.getByName("release")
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
        // 16 KB pages (AD10): libtorrent4j natives stay uncompressed and page-aligned in the APK.
        jniLibs.useLegacyPackaging = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))
    implementation(project(":model"))
    implementation(project(":downloads"))
    // R1b (D-104): torrent (libtorrent4j), HLS/DASH streams, built-in browser (process ":browser").
    implementation(project(":torrent"))
    implementation(project(":streams"))
    implementation(project(":browser"))
    // Self-update (ADR-015): manifest check, verification, PackageInstaller session, update sheet.
    implementation(project(":updater"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    // R1a increment 3: JVM tests of the list logic (test classpath only).
    testImplementation(libs.junit4)
    // Team R3 (desktop parity): pure-JVM feature packages; the app holds only thin glue (com.powerfast.downloader.r3).
    implementation(project(":r3-common"))
    implementation(project(":archive"))
    implementation(project(":links"))
    implementation(project(":rpc"))
    implementation(project(":stats"))
    implementation(project(":accounts"))
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
