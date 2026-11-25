import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :cloud — R4 cloud storage through official APIs with the user's own OAuth sign-in (FR-066, FR-071, FR-310, FR-311, FR-356):
// Google Drive, Dropbox, OneDrive/SharePoint adapters behind one interface; OAuth 2.0 + PKCE public clients;
// tus 1.0.0, S3 multipart and Google resumable uploads; relay, sync safety, encrypted app-data backup.
// Pure Kotlin/JVM. OAuth client IDs come from configuration; no client secret or key is stored in this repository.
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
            println("cloud tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
