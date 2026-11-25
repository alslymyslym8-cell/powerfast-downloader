# Dependency list (R0) — NFR-COMP-08

Declared in `gradle/libs.versions.toml`. Licences as published by each project; the CI `licence` job
(jk1 dependency-license-report + `checkLicense`) checks the resolved set, including transitive
dependencies, against `config/licence/allowed-licenses.json` (Apache-2.0, MIT, BSD only).
Versions are **to be verified by the first CI run**.

| Dependency | Version | Used by | Licence | Shipped in APK |
|---|---|---|---|---|
| com.squareup.okhttp3:okhttp (+ okio) | 5.1.0 | :core → :app, :spikes | Apache-2.0 | yes |
| org.jetbrains.kotlin:kotlin-stdlib | 2.2.20 | all | Apache-2.0 | yes |
| androidx.core:core-ktx | 1.16.0 | :app, :spikes | Apache-2.0 | yes |
| androidx.activity:activity-compose | 1.10.1 | :app, :spikes | Apache-2.0 | yes |
| androidx.compose (BOM) ui, foundation, material3 | BOM 2025.05.00 | :app, :spikes | Apache-2.0 | yes |
| com.squareup.okhttp3:mockwebserver3, okhttp-tls | 5.1.0 | :core tests | Apache-2.0 | no |
| org.junit (BOM) jupiter, platform-launcher | 5.12.2 | :core tests | EPL-2.0 | no (test only; not in the scanned runtime configurations) |
| androidx.webkit:webkit | 1.14.0 | :browser (R1b) | Apache-2.0 | yes |
| androidx.room (runtime, ktx, compiler via KSP) | 2.8.3 | :browser (R1b) browser.db | Apache-2.0 | runtime yes |
| androidx.compose.material:material-icons-core | BOM 2025.05.00 | :browser (R1b) | Apache-2.0 | yes |
| junit:junit | 4.13.2 | :browser tests | EPL-1.0 | no (test only) |
| Gradle plugins: AGP 8.11.1, Kotlin 2.2.20, Compose compiler 2.2.20, jk1 license report 2.9 | — | build | Apache-2.0 | no |
| Gradle wrapper | 8.14.3 | build | Apache-2.0 | no |

R1a increment 2 adds test-only dependencies of `:downloads` (never in the APK): Robolectric 4.14.1 (MIT) and
androidx.test:core 1.6.1 (Apache-2.0), for Room migration/DAO/recovery tests on the JVM.

`:discovery` (D-105) adds no dependency: Kotlin stdlib at runtime, the JUnit BOM above for its tests.

No GPL or LGPL code is linked (D-076 strategy (b): closed core, permissive libraries).

`:media-core` and `:media` (D-109, Directive §10) add no shipped dependency: `:media-core` uses the Kotlin stdlib and
`:discovery`; `:media` uses androidx.media3 transformer + common 1.8.0 (Apache-2.0), already shipped through `:streams`,
plus core-ktx, coroutines-android and the Compose BOM above. Test-only (androidTest classpath of `:media`, never in the
APK): androidx.test:runner 1.6.2 and androidx.test.ext:junit 1.2.1 (Apache-2.0), junit 4.13.2 (EPL-1.0),
androidx.test:core 1.6.1. FFmpeg is **not** a dependency (ADR-011: optional, separately signed LGPL module, not built).
