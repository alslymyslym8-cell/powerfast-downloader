import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// :model — the R1a contract between the download service (:downloads) and the UI (:app).
// Pure Kotlin/JVM; changes here need both sides updated in the same commit.
plugins {
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    api(libs.kotlinx.coroutines.core)
}
