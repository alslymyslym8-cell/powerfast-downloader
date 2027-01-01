import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :mdm-bridge — client for the Mister Download Manager (MDM) engine's automation API: one JSON line
// over a loopback socket, the port and token read from the engine's ipc.json. Pure Kotlin/JVM (ADR-001):
// no Android classes and no MDM code linked; the engine runs as its own process or library and this
// module only talks to it. MdmDownloads maps the engine's list onto :model's DownloadItem.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    api(project(":model"))
    implementation(project(":core"))

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    // The live tests start the real engine when MDM_ENGINE_BIN names it; without it they are skipped.
    environment("MDM_ENGINE_BIN", System.getenv("MDM_ENGINE_BIN") ?: "")
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    reports.junitXml.required.set(true)
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("mdm-bridge tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
