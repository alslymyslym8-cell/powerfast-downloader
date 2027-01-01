import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :downloads — R1a download service (D-101): Room persistence, foreground service host, Android storage,
// network rules and notifications around the pure-JVM engine in :core. Implements the :model contract.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
    alias(libs.plugins.license.report)
}

android {
    namespace = "com.powerfast.downloads"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        // Robolectric (Room DAO / migration / recovery tests on the JVM; R1a increment 2).
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Migration-safe schema history (Database_Design: versioned schemas, a written migration per version).
room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(project(":model"))
    implementation(project(":core"))
    implementation(project(":discovery"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit4)
    testImplementation(libs.okhttp.mockwebserver3)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}

// Print every unit test result (Robolectric DAO/migration/recovery tests included) in the CI log.
tasks.withType<Test>().configureEach {
    // Robolectric fetches Android by itself; Google's copy of Maven Central does not limit CI machines.
    systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
