import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :sources — R4 research, education and open-data sources through their official public interfaces (FR-308, FR-385)
// and parsers for minor link and container formats (FR-351, FR-352): arXiv, Zenodo, OAI-PMH, DOI, Unpaywall, Hugging Face,
// Kaggle, GitHub Releases, PyPI, Internet Archive, OPDS 1.2, CKAN, Discourse, Moodle; thunder, ed2k, IPFS/IPNS gateways, Gopher, Gemini text, NZB, yEnc.
// Pure Kotlin/JVM; network only through :plugins HttpFetcher. Tokens are the user's own and are never logged.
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
            println("sources tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}
