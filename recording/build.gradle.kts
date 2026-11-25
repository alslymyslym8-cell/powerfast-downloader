import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :recording — R4 real-time stream detection and RECORD workflows (Directive D-105 §5), kept apart from file download:
// Icecast/SHOUTcast recording (ICY metadata, limits, split by title), RTSP description (SDP) analysis, RTMP detection.
// Encrypted or protected live streams (RTMPE, SRTP, key management in SDP) are detected and refused.
// Pure Kotlin/JVM.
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
            println("recording tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
