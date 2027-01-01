# STATIC audit: static analysis tools (D-114)

Branch `audit-static`. Area tag: STATIC.

## Status: CI not run (billing block)
GitHub Actions has started no jobs since about 03:12Z on 2026-11-25. Run 45538830509 (Static analysis) and
45538830395 (CI) were refused with "recent account payments have failed or your spending limit needs to be
increased". Only the sponsor can fix this. **Android Lint, detekt and R8 have not produced any report yet.** The tables
below come from reading the code and from two local scripts (string resources and resource references). When CI
works again, run the workflow and add its findings here.

## What is in the repository
| File | Purpose |
|---|---|
| `.github/workflows/static-analysis.yml` | Runs on push to `audit-static` and on `workflow_dispatch` (so the lead can run it on `main`). One job, in this order: detekt, Lint, R8 release build, summary, commit reports. |
| `config/static/static-analysis.init.gradle` | Gradle init script. It changes no module build file. On every Android module it sets Lint `abortOnError=false`, `warningsAsErrors=false`, XML + text reports in `build/reports/static/`, and turns on the requested checks plus related security and crash checks. `checkDependencies=true` is set on application modules, so the `:app` report also covers the library modules. It also applies `com.android.lint` to the pure-JVM modules, so `:app` can analyse `:core`, `:model`, `:discovery` and `:streams-core` too; if that plugin cannot be applied, the script logs a warning and skips it. With `-PpfR8Audit=true` it turns on R8 + resource shrinking for `:app` release and signs that build with the CI runner's auto-generated **debug** key. No key is ever committed. |
| `config/static/r8-audit.pro` | `-printconfiguration`, `-printusage`, `-printseeds`. The workflow writes these files under absolute paths. |
| `config/detekt/detekt-audit.yml` | detekt 1.23.8 CLI config, run with no baseline: the default rules, plus every potential-bugs and coroutines rule and the exceptions rules (swallowed / too-generic catches). `maxIssues: -1`. |
| `config/static/summarize.py` | Writes `SUMMARY.md`: Lint counts per id, each Error/Fatal/Security/crash-class issue with file:line, and the potential-bugs/coroutines/exceptions findings from detekt. The summary is also printed to the job log. |

Reports are committed to branch **`audit-reports`** under `static/<run-id>-<sha>/` and `static/latest/` (no upload-artifact). They include the Lint XML/TXT, the detekt XML/TXT/MD, the R8 logs, `missing_rules.txt`, and gzipped configuration/usage/seeds/mapping files. If R8 stops on missing classes, the job writes `missing_rules.txt`, then runs the build a second time with those rules so the remaining problems also show. Findings alone never make the job fail. The job fails only when a Lint task or the R8 build could not run.

Known limits:
- detekt runs without type resolution (no classpath), so rules that need types (IgnoredReturnValue, UnnecessarySafeCall, Deprecation, HasPlatformType, some coroutine rules) report little or nothing.
- The release build on `main` has `isMinifyEnabled = false`, so any R8 finding is **latent**: it becomes a crash only when minification is switched on.

## Findings so far (manual pre-triage; Lint/detekt/R8 pending)
Severities follow the D-114 brief: P0 crash/data loss/security, P1 feature broken, P2 degraded, P3 minor.

| # | Sev | File:line | Evidence | Status |
|---|---|---|---|---|
| STATIC-1 | P1 (tooling) | `.github/workflows/*` | No analyser has run on this codebase before. Lint was only an implicit side effect (`lint { abortOnError = false }` in `app/build.gradle.kts`, never run in CI). | Workflow added; CI not run (billing). |
| STATIC-2 | P2 (latent) | `app/build.gradle.kts:39` | `release { isMinifyEnabled = false }`. The shipped APK is unshrunk, so there is no R8 coverage yet. Also, `lintVitalRelease` has only ever run inside `release.yml`. | The R8 job will measure this. Open (decision for the lead). |
| STATIC-3 | P2 | `streams/src/main/kotlin/com/powerfast/streams/android/service/StreamMergeService.kt:72` | `ServiceCompat.startForeground(...)` had no try/catch. A refused promotion (ForegroundServiceStartNotAllowedException, or a type/permission SecurityException on API 34+) would crash the main process, which also hosts the downloads. `DownloadsService` already guards the same call. | **Fixed** (try/catch → log + stopSelf; the merge runs inline in the caller). Not compiled yet (CI blocked). |
| STATIC-4 | P2 | `downloads/src/main/kotlin/com/powerfast/downloads/host/DownloadsService.kt:30-37` | If `startForeground` throws after `startForegroundService`, the catch calls `stopSelf()`. On API 28+, stopping a service that is still waiting for `startForeground` makes the system post SERVICE_FOREGROUND_CRASH ("did not then call startForeground"), so this catch may not prevent a crash. | Open, for ENGINE. Rare path; needs an emulator check before any change. |
| STATIC-5 | P3 | `browser/src/main/res/values/strings.xml` | The default `values/` of `:browser` is English. Every other module uses Arabic as the default (TEAM_BRIEF rule). Users with a third locale get English in the browser and Arabic in the rest of the app. Keys and format arguments match across values/ar/en. | Open, for UI/browser (not a one-line fix). |
| STATIC-6 | P3 (security, low) | `browser/src/main/kotlin/com/powerfast/browser/engine/WebViewEngine.kt:182,186` | The media-report bridge accepts messages from every origin (`setOf("*")`, and the `addJavascriptInterface` fallback), so any frame can inject fake "media found" entries. The listener posts to the UI thread and only adds sniffer rows, so this is spoofing, not code execution. | Open, for SECURITY/bug-browser (by design for capture; document it). |
| STATIC-7 | P3 | `torrent/src/main/kotlin/com/powerfast/torrent/android/WatchFolderScanner.kt:71`; about 111 `runCatching {}` sites | `runCatching` around suspend calls also catches `CancellationException` (detekt SuspendFunSwallowedCancellation). Cancellation can then be lost and a scan or step keeps running after its scope is cancelled. | Open. detekt will list every site; fix per team. |

Checked and clean (no finding):
- Every `PendingIntent` sets FLAG_IMMUTABLE, or FLAG_MUTABLE on 31+ with an explicit component (updater session).
- No `registerReceiver` calls, so no API 34 RECEIVER_EXPORTED crash risk.
- Every receiver and service is `exported=false`, except the browser alias (http/https only). `BrowserActivity.urlFrom` also accepts only http(s) URLs shorter than 8192 characters, which covers explicit intents.
- No TrustAll X509TrustManager or custom HostnameVerifier. `SecureRandom` is used without a seed.
- No Java 9+ APIs in the pure-JVM modules (they would fail on API 26).
- Every notify call checks POST_NOTIFICATIONS / areNotificationsEnabled.
- Every `R.string`/`R.plurals` reference resolves, and no key is missing between values/, values-ar/ and values-en/ in any module. Format arguments match; the plural forms differ by locale only as expected.
- `AppGraph` lateinit fields are never read in the `:browser` process (BrowserBridgeService runs in the main process).

## How the lead runs it later
`gh workflow run static-analysis.yml --ref main` (the workflow file must be on `main`), then read
`audit-reports:static/latest/SUMMARY.md` or the job log (`.../actions/jobs/<id>/logs`).
