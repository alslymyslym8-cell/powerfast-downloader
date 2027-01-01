import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :core — pure Kotlin/JVM (ADR-001). No Android classes may be used here.
plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.license.report)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.zxing.core)
    implementation(libs.jsoup)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.bouncycastle)
    testImplementation(libs.okhttp.mockwebserver3)
    testImplementation(libs.okhttp.tls)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    maxParallelForks = 1
    // The kill -9 test starts a child JVM with this classpath (R0 exit 5).
    systemProperty("powerfast.testClasspath", sourceSets["test"].runtimeClasspath.asPath)
    // The JDK that runs Gradle (JDK 17 in CI) also runs the child JVM.
    systemProperty("powerfast.javaBin", File(System.getProperty("java.home"), "bin/java").absolutePath)
    testLogging {
        events("passed", "failed", "skipped")
        showStandardStreams = false
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    reports.junitXml.required.set(true)
    reports.html.required.set(true)
}

// Manual use of the fault-injection server: ./gradlew :core:runFaultServer --args="port=18080 drop=0.01"
tasks.register<JavaExec>("runFaultServer") {
    group = "verification"
    description = "Starts the local fault-injection HTTP server (test fixture)."
    classpath = sourceSets["test"].runtimeClasspath
    mainClass.set("com.powerfast.testserver.FaultServer")
}

licenseReport {
    configurations = arrayOf("runtimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
