import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :discovery — Universal Resource Discovery Engine core (Directive D-105 §2, §12, §13, §18, §21, §22).
// Pure Kotlin/JVM (ADR-001 style): no Android classes, no project dependencies, no third-party
// runtime dependencies (Kotlin stdlib only). Registries are versioned CSV files in src/main/resources.
plugins {
    alias(libs.plugins.kotlin.jvm)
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
    // One summary line in the CI log (Directive §25: report passed and failed counts).
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("discovery tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
