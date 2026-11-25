import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :plugins — R4 plug-in architecture (Directive D-105 §12.3; FR-182, FR-188, FR-349, FR-369, FR-370).
// Pure Kotlin/JVM, Kotlin stdlib only. Builds on :discovery's Adapter/AdapterRegistry.
// Third-party plug-ins are DATA ONLY (declarative manifests, rules, extractor specs): this module has
// no class loader, no script engine and refuses packages that contain executable code.
plugins {
    alias(libs.plugins.kotlin.jvm)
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
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("plugins tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
