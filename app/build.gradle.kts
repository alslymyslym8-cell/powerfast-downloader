import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI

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

// Base directory containing powerfast-update.json and powerfast-<version>-release.apk.
val updateBase = URI(System.getenv("PF_UPDATE_BASE_URL")?.takeIf { it.isNotBlank() }
    ?: "https://github.com/alslymyslym8-cell/powerfast-downloader/releases/latest/download/")
require(updateBase.scheme == "https" && updateBase.host != null && updateBase.rawUserInfo == null &&
    updateBase.port in setOf(-1, 443) && updateBase.rawQuery == null && updateBase.rawFragment == null)
val updateBaseUrl = updateBase.toASCIIString().trimEnd('/') + "/"

android {
    namespace = "com.powerfast.downloader"
    compileSdk = 36

    defaultConfig {
        buildConfigField("String", "UPDATE_BASE_URL", "\"$updateBaseUrl\"")
        applicationId = "com.powerfast.downloader" // permanent (D-094)
        testInstrumentationRunner = "com.powerfast.downloader.widget.WidgetAcceptance"
        minSdk = 26
        targetSdk = 36
        versionCode = (System.getenv("PF_VERSION_CODE") ?: "1").toInt()
        versionName = "0.3.0-r1a.2"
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
    testImplementation(libs.junit4)
    implementation(project(":core"))
    implementation(project(":model"))
    implementation(project(":downloads"))
    // R1b (D-104): torrent (libtorrent4j), HLS/DASH streams, built-in browser (process ":browser").
    implementation(project(":torrent"))
    implementation(project(":streams"))
    implementation(project(":browser"))
    testImplementation(libs.junit4)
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
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
