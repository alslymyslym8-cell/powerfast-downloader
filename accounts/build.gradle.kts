import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :accounts — Team R3 (desktop parity). Pure Kotlin/JVM, Kotlin stdlib only. Accounts and site sign-ins: encrypted credential vault, bearer tokens and API keys, cookie import, HTTP auth scheme choice (Basic/Digest), temporary disabling.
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
    implementation(project(":r3-common"))
    testImplementation(libs.junit4)
}

tasks.test {
    useJUnit()
    testLogging {
        events("failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    afterSuite(KotlinClosure2<TestDescriptor, TestResult, Unit>({ desc, result ->
        if (desc.parent == null) {
            println("${project.name} tests: ${result.testCount} run, ${result.successfulTestCount} passed, ${result.failedTestCount} failed, ${result.skippedTestCount} skipped")
        }
    }))
}

licenseReport {
    configurations = arrayOf("runtimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
