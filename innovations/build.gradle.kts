import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :innovations — Team R5 signature innovations (N-001…N-112, FR-314…FR-381), pure Kotlin/JVM logic.
// No Android classes, no project dependencies, no third-party runtime dependencies (Kotlin stdlib only).
// The Android side (platform APIs only, no Google Play Services) lives in :nearby.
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
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("innovations tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}

licenseReport {
    configurations = arrayOf("runtimeClasspath")
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
