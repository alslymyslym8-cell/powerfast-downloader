import java.security.MessageDigest
import com.github.jk1.license.License
import com.github.jk1.license.PomData
import com.github.jk1.license.ProjectData
import com.github.jk1.license.filter.DependencyFilter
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

// Test APKs: with one fixed key, a new test APK installs over the old one and the app's data stays. ci.yml decodes
// the key from the repository secret TEST_KEYSTORE_BASE64. Without it the debug key of the building machine is used,
// which is a new one on every CI run.
val testKeystore: String? = System.getenv("PF_TEST_KEYSTORE_FILE")

android {
    namespace = "com.powerfast.downloader"
    compileSdk = 36

    defaultConfig {
        manifestPlaceholders["powerFastLabel"] = "@string/app_name"
        applicationId = "com.powerfast.downloader" // permanent (D-094)
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        targetSdk = 36
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        versionCode = (System.getenv("PF_VERSION_CODE") ?: "1").toInt()
        versionName = "0.9.0-rc1"
    }

    signingConfigs {
        if (testKeystore != null) {
            create("test") {
                storeFile = file(testKeystore)
                storeType = "PKCS12"
                storePassword = "powerfast-test" // not a secret: the whole keystore file is the secret
                keyAlias = "powerfast-test"
                keyPassword = "powerfast-test"
            }
        }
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
        debug {
            versionNameSuffix = "-pf2.5.3"
            if (testKeystore != null) signingConfig = signingConfigs.getByName("test")
            if (providers.gradleProperty("pfPreview").orNull == "true") {
                applicationIdSuffix = ".preview253"
                manifestPlaceholders["powerFastLabel"] = "PowerFast Preview"
            }
        }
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
        // Audit (ANDROID): lint the merged manifest and every library module (NewApi below minSdk 26, exported components).
        checkDependencies = true
        textReport = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
        // 16 KB pages (AD10): libtorrent4j natives stay uncompressed and page-aligned in the APK.
        jniLibs.useLegacyPackaging = true // the MDM helpers (python, ffmpeg) are programs run from nativeLibraryDir
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Bundle both languages at build time so recognition never needs network access.
val ocrModels by configurations.creating {
    isCanBeConsumed = false
    isTransitive = false
}
val prepareOcrAssets by tasks.registering(Sync::class) {
    from(ocrModels)
    into(layout.buildDirectory.dir("generated/ocrAssets"))
    val checksums = mapOf(
        "ara" to "e3206d3dc87fd50c24a0fb9f01838615911d25168f4e64415244b67d2bb3e729",
        "eng" to "7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2",
    )
    eachFile {
        val language = name.substringBefore('-').substringBefore('.')
        val digest = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
        check(digest.joinToString("") { "%02x".format(it) } == checksums.getValue(language))
        path = "tessdata/$language.traineddata"
    }
}
android.sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/ocrAssets"))
// The program for the home computer (docs/ORIGINAL_IDEAS.md 22) travels inside the app.
val prepareShrinker by tasks.registering(Sync::class) {
    from(rootProject.file("tools/shrinker/powerfast_shrink.py"))
    into(layout.buildDirectory.dir("generated/shrinkerAssets"))
}
android.sourceSets.getByName("main").assets.srcDir(layout.buildDirectory.dir("generated/shrinkerAssets"))
tasks.named("preBuild") { dependsOn(prepareOcrAssets, prepareShrinker) }

// IdeasOnDeviceTest (.github/workflows/ideas-emulator.yml) uses the same small files as the tests of :core.
android.sourceSets.getByName("androidTest").assets.srcDir("../core/src/test/resources/ideas")

dependencies {
    androidTestImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    implementation("com.github.adaptech-cz.Tesseract4Android:tesseract4android:4.8.0@aar")
    add(ocrModels.name, "tessdata:ara:1@traineddata")
    add(ocrModels.name, "tessdata:eng:1@traineddata")
    implementation(project(":core"))
    // Only the FTP part is used (X15); its SFTP library would bring duplicate files and licences to check.
    implementation(project(":protocols-core")) { exclude(group = "com.github.mwiede") }
    implementation(libs.jsoup)
    // The player for "whole film first, sharp later" (docs/ORIGINAL_IDEAS.md 3).
    implementation(libs.media3.common)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.ui)
    implementation(libs.vosk) { exclude(group = "net.java.dev.jna") }
    implementation(libs.jna) { artifact { type = "aar" } }
    implementation(project(":model"))
    implementation(project(":downloads"))
    // R1b (D-104): torrent (libtorrent4j), HLS/DASH streams, built-in browser (process ":browser").
    implementation(project(":torrent"))
    implementation(project(":streams"))
    implementation(project(":media"))
    implementation(project(":browser"))
    // Self-update (ADR-015): manifest check, verification, PackageInstaller session, update sheet.
    implementation(project(":updater"))
    // The MDM engine as an additional, opt-in engine with its own screen (:mdm → :mdm-bridge, :mdm-engine).
    implementation(project(":mdm"))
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
    // PrivateFolderOnDeviceTest: the app on an emulator (.github/workflows/private-folder-emulator.yml).
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
}

// The JitPack AAR omits license metadata. Use the license from the exact upstream tag.
class TesseractLicenseMetadata : DependencyFilter {
    override fun filter(data: ProjectData): ProjectData {
        val module = data.allDependencies.singleOrNull {
            it.group == "com.github.adaptech-cz.Tesseract4Android" &&
                it.name == "tesseract4android" && it.version == "4.8.0"
        } ?: return data
        if (module.poms.none { it.licenses.isNotEmpty() }) {
            val source = "https://github.com/adaptech-cz/Tesseract4Android/blob/4.8.0/LICENSE"
            val metadata = PomData()
            metadata.licenses.add(License("Apache-2.0", source))
            module.poms.add(metadata)
        }
        return data
    }
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(TesseractLicenseMetadata(), LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
