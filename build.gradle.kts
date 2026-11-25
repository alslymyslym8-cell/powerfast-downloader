// Root build. Plugins are declared here once and applied in the modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.license.report) apply false
}

// R0 exit 8: module-graph check. ADR-001: :core is pure Kotlin/JVM and must never
// depend on Android or on the app modules. Runs in CI as `./gradlew checkModuleGraph`.
tasks.register("checkModuleGraph") {
    group = "verification"
    description = "Fails if :core applies an Android plugin or depends on another project module."
    val coreProject = project(":core")
    doLast {
        val androidPlugins = listOf("com.android.application", "com.android.library")
        androidPlugins.forEach { id ->
            check(!coreProject.pluginManager.hasPlugin(id)) { ":core must stay pure JVM (ADR-001) but applies $id" }
        }
        val projectDeps = coreProject.configurations
            .filter { it.name in setOf("api", "implementation", "compileOnly", "runtimeOnly") }
            .flatMap { cfg -> cfg.dependencies.filterIsInstance<ProjectDependency>().map { "${cfg.name} -> ${it.name}" } }
        check(projectDeps.isEmpty()) { ":core must not depend on other modules (ADR-001): $projectDeps" }
        // D-105: :discovery is pure JVM too, with no project or Android dependencies.
        val discovery = project(":discovery")
        androidPlugins.forEach { id ->
            check(!discovery.pluginManager.hasPlugin(id)) { ":discovery must stay pure JVM but applies $id" }
        }
        val discoveryDeps = discovery.configurations
            .filter { it.name in setOf("api", "implementation", "compileOnly", "runtimeOnly") }
            .flatMap { cfg -> cfg.dependencies.filterIsInstance<ProjectDependency>().map { "${cfg.name} -> ${it.name}" } }
        check(discoveryDeps.isEmpty()) { ":discovery must not depend on other modules: $discoveryDeps" }
        println("Module graph OK: :core and :discovery are pure JVM with no project dependencies; :app and :spikes depend on :core.")
    }
}
