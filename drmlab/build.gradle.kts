import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :drmlab — the AUTHORIZED DRM TEST LABORATORY (Directive D-105 §7.4; DRM_RESEARCH_ARCHITECTURE.md Part B).
// Clear Key only, with content and keys this lab generates itself: a licence-server simulator for its own test keys,
// CENC protection-metadata inspection (PSSH / KID / tenc / schm), licence renewal and expiry tests.
// JVM only and NEVER part of the app: no Android module may depend on it (LabIsolationTest fails the build if one does).
// It cannot extract, accept or use keys of any commercial DRM system; such content is refused.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":discovery"))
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
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("drmlab tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
