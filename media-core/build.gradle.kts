import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :media-core — Directive §10 (D-109): pure Kotlin/JVM media inspection and subtitle conversion.
// Reads container structure without decoding (ISO BMFF, Matroska/WebM, MPEG-TS, Ogg, WAV, FLAC, MP3,
// ADTS, AVI), converts text subtitles, detects text encodings, and decides output containers by codec
// compatibility. No Android classes and no third-party runtime dependency (Kotlin stdlib only);
// :discovery is used for the adapter descriptor and the §22 status names.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.license.report)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    api(project(":discovery"))

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    reports.junitXml.required.set(true)
    reports.html.required.set(true)
    // One summary line in the CI log (Directive §25: report passed and failed counts).
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("media-core tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}

licenseReport {
    configurations = arrayOf("runtimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
