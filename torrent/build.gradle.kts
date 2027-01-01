import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :torrent — R1b torrent client (ADR-007, D-104): libtorrent 2.1 through libtorrent4j (MIT; libtorrent BSD-3),
// TorrentApi, session in the main process, Compose screens. Pure rules live in com.powerfast.torrent.logic
// and are tested on the JVM; the native session is only touched in com.powerfast.torrent.engine.
plugins {
    // Same AGP artifact as com.android.application (resolved once in the root build), so no version here.
    id("com.android.library")
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)   // r1b: Room table for torrent records
    alias(libs.plugins.room)
    alias(libs.plugins.license.report)
}

room {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.powerfast.torrent"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
        testInstrumentationRunner = "android.app.Instrumentation"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = false
    }

    packaging {
        // 16 KB pages (AD10): native libraries stay uncompressed and page-aligned inside APKs.
        jniLibs.useLegacyPackaging = false
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            it.useJUnitPlatform()
            it.testLogging { events("passed", "failed", "skipped") }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":model"))
    api(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // ADR-007 / S3: libtorrent4j 2.1.0-38 (libtorrent 2.1.0.0, NDK r28c, API 24+). Java API + one native jar per ABI.
    implementation(libs.libtorrent4j)
    implementation(libs.libtorrent4j.android.arm64)
    implementation(libs.libtorrent4j.android.arm)
    implementation(libs.libtorrent4j.android.x64)

    // r1b: torrent.db (torrent_meta). Same Room version as :downloads and :browser.
    implementation(libs.room.runtime)
    ksp(libs.room.compiler)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testRuntimeOnly(libs.libtorrent4j.linux)
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
