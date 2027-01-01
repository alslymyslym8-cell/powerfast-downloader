import com.github.jk1.license.filter.LicenseBundleNormalizer
import com.github.jk1.license.render.InventoryHtmlReportRenderer
import com.github.jk1.license.render.JsonReportRenderer
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :mdm — the Mister Download Manager engine inside PowerFast: its lifetime (MdmEngineHost over
// :mdm-engine's MdmNative and :mdm-bridge's client) and its own Compose screen (MdmScreen).
// An additional, opt-in engine: off until the user turns it on; the app's own engine is untouched.
// Pure logic (state machine, polling, list mapping, formatting, the protected-page gate) lives in
// com.powerfast.mdmui with no android.* imports and is covered by JVM tests; platform code is in
// .android, Compose UI in .ui. The keep-alive is the downloads service's HostedWork, wired in :app.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.license.report)
}

android {
    namespace = "com.powerfast.mdmui"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    api(project(":mdm-bridge"))
    implementation(project(":mdm-engine"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    api(libs.kotlinx.coroutines.android)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)

    testImplementation(libs.junit4)
    testImplementation(project(":core")) // Json for the engine stand-in of the tests
}

licenseReport {
    configurations = arrayOf("releaseRuntimeClasspath")
    filters = arrayOf(LicenseBundleNormalizer())
    renderers = arrayOf(InventoryHtmlReportRenderer("index.html"), JsonReportRenderer())
    allowedLicensesFile = rootProject.file("config/licence/allowed-licenses.json")
}
