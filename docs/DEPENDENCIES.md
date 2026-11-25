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

`:protocols-core` (D-109, Directive §4.2) adds one shipped library and one test-only library; details and
the choice of library in `docs/PROTOCOLS_STATUS.md` §5:

| Dependency | Version | Used by | Licence | Shipped in APK |
|---|---|---|---|---|
| com.github.mwiede:jsch (maintained JSch fork; bundles JZlib and jBCrypt code) | 0.2.16 | :protocols-core (SFTP, SCP) | BSD-3-Clause ("Revised BSD"), ISC for jBCrypt | yes, once :app depends on the module (≈ 545 KB jar) |
| org.apache.sshd:sshd-sftp (+ sshd-core, sshd-common, slf4j-api) | 2.12.1 | :protocols-core tests (in-process SFTP server) | Apache-2.0 (slf4j-api MIT) | no (test only) |

FTP/FTPS, WebDAV and Metalink add no library (own code on JDK sockets/JSSE, OkHttp from `:core`, platform XML parser).
`:protocols-core` is checked against `protocols-core/allowed-licenses.json`: the project allow-list plus the
licence names JSch declares ("Revised BSD", "BSD", "ISC"), all permissive (D-076).
R1a team B (branch `r1a-team-b`, D-110) adds no dependency: the new code uses the Kotlin standard library, OkHttp (already in `:core`), AndroidX core and Compose Material 3 (already in `:app`).
Team r1b (R1b completion) adds no new library: `:torrent` now also uses androidx.room 2.8.3 (runtime, compiler
via KSP; Apache-2.0, already used by `:downloads` and `:browser`) for `torrent.db`.
## R1a Team C (r1ac)

No new dependency. The widget, tiles, SAF folders, notifications and settings pages use the Android framework and the
libraries already listed (AndroidX Core, Activity, Lifecycle, Compose Material 3, Material Icons).
`:media-core` and `:media` (D-109, Directive §10) add no shipped dependency: `:media-core` uses the Kotlin stdlib and
`:discovery`; `:media` uses androidx.media3 transformer + common 1.8.0 (Apache-2.0), already shipped through `:streams`,
plus core-ktx, coroutines-android and the Compose BOM above. Test-only (androidTest classpath of `:media`, never in the
APK): androidx.test:runner 1.6.2 and androidx.test.ext:junit 1.2.1 (Apache-2.0), junit 4.13.2 (EPL-1.0),
androidx.test:core 1.6.1. FFmpeg is **not** a dependency (ADR-011: optional, separately signed LGPL module, not built).
