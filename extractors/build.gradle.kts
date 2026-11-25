import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :extractors — R4 generic and declarative extractors (FR-144…FR-152, FR-365) for publicly accessible,
// unprotected media through public interfaces: OpenGraph, JSON-LD, oEmbed, HTML5 media, RSS/Atom/podcast feeds, M3U lists.
// Pure Kotlin/JVM. No site-specific circumvention, no signature or cipher solving, no DRM handling beyond refusal.
// Network access only through :plugins HttpFetcher.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    api(project(":plugins"))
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
            println("extractors tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
