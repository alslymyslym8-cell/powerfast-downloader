# IR-10 — Independent code review of PowerFast Downloader R0 (commit 3c02e2a)

Reviewer: IR-10 (independent; did not write the code) · Date: 2026-11-19
Scope: every Gradle file, `gradle/libs.versions.toml`, `.github/workflows/ci.yml` and `release.yml`; `:core` main and test code against ADR-002, ADR-003, ADR-004, ADR-019 (and ADR-001, -005, -006, -016 where touched); `:app` and `:spikes` Android code at compileSdk 36; secrets, circumvention, Samsung-only scope (D-096/D-097), Arabic-first resources.
References: Development_Roadmap §4.0–4.1, ADR-001…006, -016, -019, SPIKES/DEVICE_SPIKE_REQUESTS.md, Decision_Log D-094…D-097.

## Method and limits

- Read every file in the repository.
- Compiled, with the local Kotlin 2.0.21 compiler embedded in Gradle 8.14.3 (no download): all of `:core` main except `OkHttpTransport.kt` (an `okhttp3.Dns` stub stood in for OkHttp), and the three Java test fixtures (`javac`, JDK 21, `--release` not forced). **Result: they compiled with no errors.**
- Ran a local loopback harness (127.0.0.1 only; no network): `SegmentedDownloader` with a `HttpURLConnection` transport against the product `FaultServer`: clean 12 MiB download SHA-256 match, 4 segments; 6 pause/cancel cycles then COMPLETE with SHA-256 match; `Socks5SocketFactory` + `RemoteResolutionDns` through `Socks5TestServer`: target sent as a domain name (ATYP 3), 0 IP requests, wrong password refused.
- Ran a timing experiment for finding 1 (below).
- I could **not** compile anything that uses OkHttp 5, mockwebserver3, okhttp-tls, AndroidX, Compose or `android.jar`. Statements about those APIs come from my knowledge of OkHttp 5.x, AGP 8.x and the Android 34–36 SDKs, not from a compiler.
- The gradle-wrapper.jar has the same SHA-256 as the wrapper inside the official Gradle 8.14.3 distribution (`7d3a4ac4…6172`), so the wrapper validation in `gradle/actions/setup-gradle@v4` will pass.

## Summary

| Severity | Count |
|---|---|
| Blocker | 0 |
| High | 1 |
| Medium | 7 |
| Low | 17 |

I found no compile error that I am sure of in any module. The main risk to the first CI run is the test suite's timing, not the build. Finding 1 can fail OT-3, an R0 exit test. Finding 2 makes EngineTest fail about 3 % of the time.

**Confidence that the first CI run is fully green: about 55 %.** Build and `:core:test` job: about 60 %. Licence job: about 80 %. The reasons are in "Confidence" at the end.

## Versions (libs.versions.toml, wrapper, workflow actions)

As far as I know, every pinned version exists and they work together. I did not find a version I believe is missing.

| Item | Pinned | My assessment | Fallback I am confident exists |
|---|---|---|---|
| Gradle wrapper | 8.14.3 | Exists; checksum matches the official distribution | — |
| AGP | 8.11.1 | Exists; needs Gradle ≥ 8.13 and JDK 17; supports compileSdk 36 | 8.10.1 |
| Kotlin (KGP, Compose compiler plugin `org.jetbrains.kotlin.plugin.compose`) | 2.2.20 | Exists; the Compose plugin id and its tie to the Kotlin version are right for Kotlin 2.x; works with AGP 8.11.1 and Gradle 8.14 | 2.2.0 or 2.1.21 |
| OkHttp, mockwebserver3, okhttp-tls | 5.1.0 | Exist. ADR-002 says to pin the newest stable version; 5.1.0 is older than the 5.5.1 seen in the README. Upgrade after the first green run, not before | 5.0.0 |
| JUnit BOM | 5.12.2 | Exists (platform launcher 1.12.2 comes from the BOM) | 5.11.4 |
| androidx.core:core-ktx | 1.16.0 | Exists; needs compileSdk ≥ 35 (36 is set) | 1.15.0 |
| androidx.activity:activity-compose | 1.10.1 | Exists | 1.9.3 |
| Compose BOM | 2025.05.00 | Exists (Compose 1.8.1, Material3 1.3.2) | 2025.04.01 |
| jk1 dependency-license-report | 2.9 | Exists on the Gradle Plugin Portal | 2.8 |
| actions/checkout, setup-java, upload-artifact @v4; android-actions/setup-android@v3; gradle/actions/setup-gradle@v4 | — | All exist and are current or one major version behind | — |

Other build checks that passed: plugin ids are right; namespace and applicationId are `com.powerfast.downloader` (D-094) and `com.powerfast.downloader.spikes`; the catalog aliases (`okhttp` and `okhttp-tls`, `junit-bom`) are legal prefixes; JVM target 17 is the same for Java and Kotlin in all modules; `kotlin { compilerOptions }` is valid for both kotlin-jvm and kotlin-android with KGP 2.2; `buildFeatures.compose = true` is set and no `kotlinCompilerExtensionVersion` is left; the artifact paths `app/build/outputs/apk/debug/app-debug.apk` and `spikes/build/outputs/apk/debug/spikes-debug.apk` are right; the debug keystore is reused by the second spikes build in the same job; jk1 `filters`/`renderers` typing works from Kotlin (Java array parameters accept `Array<out T>`); `excludeOwnGroup` keeps `project(':core')` out of `:app`'s licence check.

## Findings

### High

**1. [High] OT-3 can fail on CI because the probe response can use up the one-time drop.**
`core/src/test/kotlin/com/powerfast/core/ot/OT3ProxyBypassTest.kt:38`, `core/src/test/java/com/powerfast/testserver/FaultServer.java:277-279`.
`dropOnceAt=3000000` cuts the *first* response for the file that reaches byte 3,000,000. The probe asks for `Range: bytes=0-`, and the server starts streaming the whole 8 MiB body before the client cancels. Through the SOCKS relay there are four socket buffers on the path, so the server can pass 3,000,000 bytes before the cancel lands. If it does, the cut hits the discarded probe, no segment is cut, and `assertTrue(r.retries >= 1, "retry exercised")` fails (`inj_drop_once` still equals 1).
Measured here on loopback, with a raw client that reads the headers and then closes:
- through SOCKS, closing 3 ms after the headers: 7 of 20 runs used up the drop;
- through SOCKS, closing at once: 0 of 20;
- direct connection, closing 3 ms after the headers: 1 of 20 in one run and 4 of 20 in another.

A cold test JVM on a shared 4-vCPU runner (JIT, GC) easily adds a few milliseconds between the headers and `call.cancel()`.
**Fix:** make the fault apply only to ranged requests whose start is greater than 0. For example, in `FaultServer`, apply `dropOnceAt` only when `partial && start > 0`, or add a `dropOnceMinStart` option. Or point the drop at the last segment and make the probe use `nofault`. Keep `assertEquals(1L, b.stat("inj_drop_once"))`.

### Medium

**2. [Medium] The probe has no retry: one transient 5xx or I/O error fails the whole download, and EngineTest is flaky because of it.**
`core/src/main/kotlin/com/powerfast/core/engine/SegmentedDownloader.kt:131-139`; `core/src/test/kotlin/com/powerfast/core/EngineTest.kt:127-136`.
`run()` returns FAILED/HTTP_ERROR on the first probe IOException or non-2xx answer. `randomFaultsStillGiveByteExactFile` sets `e503 = 0.03` for every request, the probe included (the server uses an unseeded `new Random()`). So about 3 % of CI runs fail on the probe. Against real servers, a single 503 or 429 at the start kills a download that segments would have retried, ignoring `Retry-After` (ADR-003 decision 3).
**Fix:** run the probe through the same retry and back-off policy as segments: 429 and 503 with `Retry-After`, and IOException up to `maxRetriesPerSegment`. Until then, give the probe `nofault` in that test.

**3. [Medium] The retry budget is per segment for its whole life and never resets after progress.**
`SegmentedDownloader.kt:268, 327-333`.
`attempts` only grows. A long segment on a flaky mobile link that drops 21 times, while still making progress each time, ends the task with TOO_MANY_RETRIES. ADR-003 decision 3 and API §2.1 describe a retry budget that keeps the task resumable.
**Fix:** reset `attempts` (or a back-off level) when an attempt moved `seg.offset` forward, and keep a separate budget for attempts with no progress.

**4. [Medium] A 206 that is shorter than the requested range is treated as a failure.**
`SegmentedDownloader.kt:286-289, 311`.
The engine checks only the start of `Content-Range`. A server or CDN that answers `bytes=a-b` with a smaller range (for example 1 MiB pieces) reaches end of stream and throws "early end of stream". Each piece then costs one retry, so big segments on such servers hit finding 3.
**Fix:** parse the end of `Content-Range` and read to it. When the response ends there, go round the loop without counting a failure. Also check that the total in `Content-Range` equals `totalSize`.

**5. [Medium] The checkpoint thread is never stopped or joined, so it can write a stale entry after the final commit.**
`SegmentedDownloader.kt:159-170, 179-185`.
After `workers.join()` the code sets `stopped = true` and commits the final state (`complete = true`). The checkpoint thread may already have passed its `if (!stopped)` check. It then commits `complete = false` with `seq + 1` after the final commit, so `load()` returns an incomplete state. After a pause, the old thread can also commit through the same `Journal` object while the next `SegmentedDownloader` uses it, as in OT-6 and in the S2 worker. The data is not lost, because every commit is preceded by a sync and the CRC slots protect torn writes. But the COMPLETE flag can be lost, and two writers can touch one slot.
**Fix:** interrupt the checkpoint thread (it does no file I/O while it sleeps, so SR-1 is not broken) and `join()` it before the final `checkpoint()`, or replace it with a `ScheduledExecutorService` that you shut down and await. Also make `FileJournal.commit` `@Synchronized`.

**6. [Medium] A ranged download with no validator has no change detection (ADR-004 rule 5).**
`SegmentedDownloader.kt:144, 172, 271-277`; `Probe.kt:25-26`.
When the server supports ranges but gives no strong ETag and no Last-Modified, `validator` is null. Segments are then fetched with `Range` and no `If-Range`, on several connections and across resumes. A resource that changes between segments or between runs is silently mixed. ADR-004 rule 5 requires verified resume (N-003) when there is no strong validator. The R0 plan's list of gaps does not mention this one.
**Fix:** for R0, either download such files on one connection without resume (fall back to the non-range path), or record the gap in `docs/R0_PLAN.md` "Deviations". In R1a, add the verified-resume re-read.

**7. [Medium] S2's "SQLite WAL, synchronous=FULL" journal may not set FULL on the connection that writes.**
`spikes/src/main/kotlin/com/powerfast/downloader/spikes/s2/SqliteJournal.kt:29`.
`rawQuery("PRAGMA synchronous=FULL")` runs as a statement that SQLite reports as read-only. In WAL mode, Android's connection pool may run it on a secondary (reader) connection, so the primary connection keeps the platform's default WAL sync mode. The code does record the mode it finds on the primary connection (`synchronousMode`), which helps, but the S2 device runs (50 forced restarts, an R0 exit) could measure the wrong setting.
**Fix:** in `onConfigure`, call `db.execPerConnectionSQL("PRAGMA synchronous=FULL", null)` (API 30+), or use `SQLiteDatabase.OpenParams.Builder().setSynchronousMode("FULL")`. On API < 30, run the pragma inside `beginTransaction()`. Make the S2 screen show a warning when `synchronousMode != 2`.

**8. [Medium] On a resume, the only check that the file matches the journal cannot fail.**
`SegmentedDownloader.kt:124-128`; `Storage.kt:41-43` (`presize`).
The resume check compares the file length with the largest committed offset. The file is pre-sized to `totalSize` at task start, so the check always passes, even when the file was truncated or replaced by an all-zero sparse copy. The checksum ledger is R1a work, but nothing at present stands in for ADR-004 rule 5's "re-check the last committed blocks".
**Fix:** for R0, write the actual written high-water mark or a CRC of the last 64 KiB per segment into the journal and check it on resume. At minimum, list the gap in R0_PLAN.

### Low

**9. [Low] A fresh start does not continue the sequence number of an old journal for the same task.** `SegmentedDownloader.kt:94, 130-156`; `Journal.kt:55`. If the task id stays the same but the URL changes, `seq` starts again at 0 while a slot keeps the old, higher `seq`. `load()` then keeps returning the old state, and every run starts the download from zero. **Fix:** call `journal.clear()` before the first commit of a fresh plan, or start from `existing.seq`.

**10. [Low] The connection to the SOCKS proxy uses `Socket()`, which consults the JVM-wide `ProxySelector`.** `core/src/main/kotlin/com/powerfast/core/net/Socks5SocketFactory.kt:42`. On the JDK, `new Socket()` is a `SocksSocketImpl` and asks `ProxySelector.getDefault()` about `socket://proxyHost:port`. A JVM-wide `socksProxyHost` would therefore tunnel the hop to our proxy through another proxy. **Fix:** `private inner class Socks5Socket : Socket(Proxy.NO_PROXY)`.

**11. [Low] SOCKS5 accepts the username/password method when no credentials were offered.** `Socks5SocketFactory.kt:66-81`. If `user == null` the code offers only method 0, but a reply choosing method 2 makes it send empty credentials. **Fix:** throw unless the method chosen is one that was offered.

**12. [Low] The placeholder addresses can collide and allow HTTP/2 connection reuse across two hosts.** `Socks5SocketFactory.kt:107-116` (`RemoteResolutionDns`). Only 17 bits of `hashCode()` choose the placeholder. Two host names with the same placeholder and a certificate covering both could share one HTTP/2 connection, which goes to the first host's tunnel. **Fix:** give each name its own address from a counter-backed map in 198.18.0.0/15, or set `.connectionPool(ConnectionPool())` and `Protocol.HTTP_1_1` for SOCKS routes until this is tested.

**13. [Low] `InputStream.nullInputStream()` needs Android API 33; the apps have minSdk 26.** `core/src/main/kotlin/com/powerfast/core/transport/OkHttpTransport.kt:85`. The branch cannot run, because `Response.body` is non-null in OkHttp 5, and the line only produces compiler warnings ("unnecessary safe call", "elvis never used"). It is still a latent `NoSuchMethodError` in shared core code. **Fix:** `val stream = response.body.byteStream()`.

**14. [Low] `Last-Modified` is sent as `If-Range` without checking that it is strong.** `Probe.kt:25-26`. RFC 9110 §13.1.5 allows a date in `If-Range` only if it is strong (at least 1 s older than `Date`). Otherwise, servers ignore `If-Range` or answer 200. **Fix:** use `Last-Modified` only when `Date − Last-Modified ≥ 1 s`; otherwise treat the file as having no validator (finding 6).

**15. [Low] ADR-003 decision 4 says to start with 1 connection, and decision 2(b) has a cost rule for splits; neither is implemented.** `SegmentedDownloader.kt:15-17, 145-146, 173`; `Segments.kt:39-47`. The engine opens `connections` (4) at once and splits on remaining size only. Acceptable for an R0 skeleton. **Fix:** list both in R0_PLAN "Deviations", or add the ramp-up.

**16. [Low] The probe always records `http/1.1` in the default mode, not the protocol the server offers.** `Probe.kt:37`; `OkHttpTransport.kt` (probe goes through `http11Client`). ADR-003 decision 1 stores `protocolSeen` to decide on option B. **Fix:** probe with the routed client (ALPN offers h2 and http/1.1) and record that protocol.

**17. [Low] The journal directory is not synced after the slot files are created.** `Journal.kt:58-71`. The first commit's directory entry may not be durable. This matters only for the JVM file journal; the product journal is SQLite. **Fix:** after the first creation, open the directory with `FileChannel.open(dir.toPath(), READ)` and call `force(true)` on Linux.

**18. [Low] The 16 KB alignment step only fails when the last APK fails.** `.github/workflows/ci.yml:94-96`. `zipalign … && echo` inside a `for` loop: under `bash -e`, a failing command on the left of `&&` does not stop the script, and the loop's exit status is that of its last command. **Fix:** `zipalign -c -P 16 -v 4 "$apk" > /dev/null || { echo "::error::$apk not 16 KB aligned"; exit 1; }`.

**19. [Low] The release workflow gives the signing secrets to every step, including third-party actions, and saves a Gradle cache.** `.github/workflows/release.yml:20-25, 43`. **Fix:** move `KEYSTORE_BASE64` and the passwords to the `env:` of the two steps that use them, and run `setup-gradle` with `cache-read-only: true` in the release job.

**20. [Low] S7 calls `stopSelf()` after a failed `startForeground`, which crashes the app.** `spikes/src/main/kotlin/com/powerfast/downloader/spikes/s7/S7.kt:91-98`. A service started with `startForegroundService` that stops before calling `startForeground` crashes ("did not then call startForeground"). The crash lands in the exit records that S7's pass criterion counts. **Fix:** log the failure; S7 should then post a normal notification and record that the run was not counted, rather than stopping the service before `startForeground`. Or catch the `ForegroundServiceStartNotAllowedException` at the `startForegroundService` call in `S7.start`.

**21. [Low] Spike services can stay running with no work.** `s6/S6.kt:93-106` (no `jobFinished` when `runLoop` returns false because no URL is set); `s2/S2Worker.kt:60-61` (returns START_NOT_STICKY after `startForeground` without `stopSelf` when an extra is missing). **Fix:** call `jobFinished(params, false)` or `stopSelf()` on these paths.

**22. [Low] MediaStore targets stay `IS_PENDING = 1`.** `spikes/.../common/Descriptors.kt:46`. Files are never published, and the system removes pending items after about 7 days, which can confuse S1, S2 and S19 result checks done later. **Fix:** set `IS_PENDING = 0` after a successful run, or note this in the steps.

**23. [Low] Both apps target SDK 36, which enforces edge-to-edge drawing, but the Compose roots do not apply window insets.** `app/src/main/kotlin/com/powerfast/downloader/MainActivity.kt:44-49`; `spikes/.../MainActivity.kt:56-60`. The first line and the last buttons can sit under the status and navigation bars. This also affects RTL checks in S9 later. **Fix:** `Modifier.fillMaxSize().safeDrawingPadding()` (or `windowInsetsPadding(WindowInsets.safeDrawing)`) on the root `Column`.

**24. [Low] KillResumeTest may finish the download before the eight kills.** `core/src/test/kotlin/com/powerfast/core/KillResumeTest.kt:62, 67-74`. At 1.5 MB/s per connection × 4 connections, 24 MiB takes about 4 s of transfer, while the children run for 8 × 0.7–1.6 s, so the last kills may hit a completed task. The test still passes but proves less. **Fix:** use `rate=500000`, or assert that `progress` is not yet at the full size after kill 4.

**25. [Low] OT-1 exact connection counts depend on every worker claiming its segment before any segment finishes.** `OT1ConnectionsPerSegmentTest.kt:141, 165`; `SegmentedDownloader.kt:237-243, 255-258`. If a worker finished a 2 MiB segment before another thread started, it would claim a second segment and reuse its pooled HTTP/1.1 connection (count N instead of N + 1). This is unlikely: a TLS handshake takes much longer than a thread start. **Fix:** in OT-1, bind each worker to one fixed segment (test-only option), or assert `N ≤ count ≤ N + 1` and check `poolsCreated`.

## Checked and found correct

- **ADR-004 order (write → fdatasync → commit):** `checkpoint()` copies the offsets under the segment lock before `storage.sync()` (`force(false)` = fdatasync), then commits. A copied offset only covers bytes whose `write` returned before the sync began. The first commit at task start is present (rule 9).
- **If-Range:** sent on every ranged request when a validator exists; a 200 to a ranged request ends the task with RESOURCE_CHANGED and never mixes versions. The `Content-Range` start is checked.
- **Segment split:** halves at least `minSegment`, block-aligned where possible, done under the segment lock. The worker that owns the old segment can write at most one 64 KiB buffer past the new end. Those bytes are identical when a validator exists, and the offset is clamped, so no wrong data is committed.
- **Cancellation (SR-1):** pause and the watchdog cancel the OkHttp call; no thread that writes files is ever interrupted; storage stays open (OT-6 and the control test show why).
- **SOCKS5 (ADR-019 rule 3):** names are sent with ATYP 3; `RemoteResolutionDns` never resolves locally; RFC 1929 sub-negotiation is right; the reply's bound address is skipped correctly. `ProxyRoute.Socks4` is refused (fail closed). Direct uses `Proxy.NO_PROXY`, so the system proxy selector is never asked. An HTTP proxy has no route back to a direct connection (OkHttp does not fall back from an explicit proxy).
- **OT-1…OT-6 against the OkHttp 5.x API as I know it:** the test code uses `mockwebserver3.Dispatcher`, `MockResponse.Builder().code/addHeader/body/build`, `RecordedRequest.headers`, `MockWebServer.useHttps(SSLSocketFactory)`, `var protocols`, `var dispatcher`, `hostName`, `close()`, and `HeldCertificate.Builder`/`HandshakeCertificates` with `sslSocketFactory()` and `trustManager`. All of these match OkHttp 5.x. The JUnit `assertEquals` overloads all get the same types (no Int/Long mix-up). The test methods match ADR-002's table, except finding 1.
- **Android API use at compileSdk 36:**
  - `JobService.setNotification(params, id, notification, JOB_END_NOTIFICATION_POLICY_DETACH)` (API 34) is called in `onStartJob`.
  - `JobInfo.Builder.setUserInitiated(true)` has a network constraint and `RUN_USER_INITIATED_JOBS`, and is scheduled from a button press while the app is visible.
  - `Service.onTimeout(int, int)` (API 35) is overridden in S7 and S8.
  - Every FGS declares `foregroundServiceType="dataSync"`, has `FOREGROUND_SERVICE_DATA_SYNC`, and uses `ServiceCompat.startForeground` with the matching type.
  - The boot receiver only logs, so no dataSync FGS is started from boot (Android 15 rule).
  - `PackageInstaller` use is correct: session, `openWrite`, `fsync`, `commit` with an explicit `FLAG_MUTABLE` broadcast, and `setRequireUserAction` guarded by API 31. The `PENDING_USER_ACTION` confirmation is started from the receiver.
  - The exact alarm is guarded by `canScheduleExactAlarms()`.
  - Persisted jobs have `RECEIVE_BOOT_COMPLETED`.
  - The FileProvider authority matches the authority used in code.
  - Cleartext traffic is limited to 127.0.0.1 and localhost.
  - API levels are checked for API 28/29/30/31/34 calls.
- **ADR-001:** `:core` applies only kotlin-jvm and has no project dependency; `checkModuleGraph` enforces this.
- **Secrets:** there is no keystore, key, password or token in the repository. `.gitignore` blocks `*.jks`, `*.keystore` and `keystore.properties`. Signing reads environment variables only. The release job checks the secrets and deletes the keystore.
- **Circumvention:** nothing related to DPI, ByeDPI (SD-04 OUT), VPN or access-control bypass. The test URL guidance says no site that needs a bypass.
- **Samsung-only scope (D-096/D-097):** every spike's `scopeNote` limits it to the three Samsung devices and records other brands as NOT INVESTIGATED. A non-Samsung device gets a warning. No non-Samsung code paths are sought.
- **Arabic-first:** in `:app`, the default `values/` is Arabic, there are explicit `values-ar` and `values-en`, `supportsRtl="true"`, and `localeConfig` lists ar first. The Arabic display name is open per D-094 and documented. The spikes app is bilingual in its UI text.

## Confidence

- **Build and `:core:test` job, about 60 %.** I see no compile error. The risks are:
  - finding 1 (OT-3 timing, the largest);
  - finding 2 (≈ 3 % EngineTest flake);
  - small differences between the mockwebserver3 or OkHttp 5.1.0 API and what I remember, which I could not compile against;
  - finding 25.
- **Licence job, about 80 %.** All resolved runtime modules I expect (AndroidX, Compose, Kotlin, kotlinx-coroutines, OkHttp, Okio, JSpecify, JetBrains annotations, listenablefuture) publish Apache-2.0 under names on the allow-list once normalised. The risk is a transitive module whose POM has no licence.
- **Overall first run fully green: about 55 %.** Fixing finding 1 and giving the probe `nofault` in EngineTest (finding 2) would raise the build job to about 75–80 %.

## Resolution (correction round, 2026-11-19)

Fixed in commits `331e6a6` (core), `90652a7` (spikes/app), `62caf14` (CI); this document and the R0_PLAN gaps in the docs commit.
Note: the review names commit 3c02e2a; the code it reviewed is the same as `af1b970` on `main`.

Verification: `:core` main (with an `okhttp3` stub for `Dns`/`OkHttpClient`) and the test sources that do not need OkHttp, mockwebserver3 or okhttp-tls were compiled with the local Kotlin 2.0.21 compiler and run against the product `FaultServer`, using an `HttpURLConnection` stand-in for `OkHttpTransport` and a minimal JUnit stub (loopback only, no network). Passed: `ReviewFixesTest` (12 new tests), `JournalTest`, `SegmentPlannerTest`, `EngineTest`, OT-4, OT-5, OT-6, `KillResumeTest`. The SOCKS5 factory was checked directly against `Socks5TestServer` (auth OK, wrong password and missing credentials end in `ProxyAuthException`, 0 IP requests; 5 000 names got 5 000 distinct placeholders). The OT-3 drop scenario (redirect target with `dropOnceAt=3000000`, direct) ran 20 times: 20 × one segment cut, retry exercised, SHA-256 match. Not compiled here: `OkHttpTransport.kt`, OT-1, OT-2, OT-3 (OkHttp/mockwebserver3), and all `:app`/`:spikes` code (no `android.jar`, AndroidX, Compose). CI must confirm those.

| # | Sev. | Status | Resolution |
|---|---|---|---|
| 1 | High | Fixed | `FaultServer` applies `dropOnceAt` only to ranged responses whose start is > 0, so the probe (`bytes=0-`) can never use up the drop; `assertEquals(1L, b.stat("inj_drop_once"))` kept. |
| 2 | Medium | Fixed | `probeWithRetry()`: 408/429/500/502/503/504 (with `Retry-After`) and I/O errors retried with the segment back-off, up to `maxRetriesPerSegment`; 4xx fails at once; proxy refusals (`ProxyAuthException`, `ProxyUnsupportedException`, searched through the cause/suppressed chain) are not retried. The probe call is registered so `pause()` cancels it. `EngineTest` keeps `e503` on the probe. Test: `probeRetriesTransient503` (new `fail503Once` option), `probeDoesNotRetry404`. |
| 3 | Medium | Fixed | Retry count resets when a failed attempt moved the segment by at least `retryResetProgressBytes` (default 256 KiB) and after every response read to its end; attempts without real progress keep the `maxRetriesPerSegment` budget (OT-4 slow-loris still ends with TOO_MANY_RETRIES). Tests: `retryCountResetsAfterProgress` and control `retryCountWithoutResetRunsOut` (new `cutEvery` option). |
| 4 | Medium | Fixed | `ContentRange.parse` reads start, end and total. The body is read to the response's end; a short 206 then asks for the rest without counting a failure. A total that differs from the probed size → RESOURCE_CHANGED. Tests: `short206IsPartialProgress` (`maxChunk`, `maxRetriesPerSegment = 0`), `contentRangeParsing`. |
| 5 | Medium | Fixed | The checkpoint thread waits on a `CountDownLatch` and is joined before the final `checkpoint()`. It is not interrupted, because it may be inside `FileChannel.force` (SR-1). `FileJournal.commit` is `@Synchronized`. Test: `finalCommitIsTheLastCommit` (interval 1 ms, 5 runs; journal says complete). |
| 6 | Medium | Fixed (R0 fallback) | Ranges without a strong validator → one stream from zero, never resumed; recorded in `docs/R0_PLAN.md` "Deviations". Verified resume (N-003) stays R1a. Test: `rangesWithoutValidatorUseOneStream` (`novalidator` option). |
| 7 | Medium | Fixed (not compiled here) | `onConfigure`: `execPerConnectionSQL("PRAGMA synchronous=FULL")` on API 30+, after `enableWriteAheadLogging`; below API 30 the pragma runs inside a transaction (primary connection). The worker records `journalSyncFull`; the S2 screen warns and says the run does not count when it is not `2`. |
| 8 | Medium | Fixed | Each `SegmentRecord` carries a CRC32 of the last 64 KiB committed (computed after the fdatasync, over bytes below the copied offsets). On resume a segment whose bytes differ restarts from its start. `Storage.read` added; descriptor back-ends in the spikes app get a readable channel on the same descriptor; a back-end that cannot read skips the check with an event. Journal format bumped (slot magic `PFJ2`, payload format marker); older journals are ignored and the task starts afresh. Tests: `resumeCheckDetectsReplacedFile` (file zeroed, same length → `resumedFromBytes == 0`, SHA-256 match), control `resumeCheckPassesForUntouchedFile`, `JournalTest.olderFormatIsIgnored`. |
| 9 | Low | Fixed | A fresh plan continues from the old journal's `seq`. Test: `freshStartContinuesOldSequence`. |
| 10 | Low | Fixed | `Socks5Socket : Socket(Proxy.NO_PROXY)`. |
| 11 | Low | Fixed | The method chosen must be the one offered, otherwise `ProxyAuthException`. |
| 12 | Low | Fixed | `RemoteResolutionDns` gives each name (case-insensitive) its own placeholder from a counter over 198.18.0.0/15. |
| 13 | Low | Fixed (not compiled here) | `response.body.byteStream()`. |
| 14 | Low | Fixed | `Probe.strongLastModified`: a date is used only when `Date − Last-Modified ≥ 1 s`; otherwise no validator (→ #6). Test: `lastModifiedMustBeStrong`. |
| 15 | Low | Recorded | Listed in `docs/R0_PLAN.md` "Deviations" (ramp-up from 1 connection and the split cost rule are R1a work). |
| 16 | Low | Not fixed | Probing through the routed client changes OT-1(a)'s connection path, and it cannot be verified without OkHttp here; recorded in R0_PLAN for R1a, with a CI run of its own. |
| 17 | Low | Fixed | After a slot file is created, the directory is opened read-only and forced (best effort; ignored where the platform cannot). |
| 18 | Low | Fixed | `zipalign … || { echo "::error::…"; exit 1; }`. |
| 19 | Low | Fixed | Signing secrets are in the `env:` of the three steps that use them only; `setup-gradle` with `cache-read-only: true`. |
| 20 | Low | Fixed (reporting; not compiled here) | `S7.start` catches a refused `startForegroundService`; any foreground start failure is logged "run not counted", and the summary verdict becomes NOT COUNTED. A crash the platform records after a failed `startForeground` cannot be avoided by the service, so it is excluded by the verdict instead. |
| 21 | Low | Fixed (not compiled here) | S6 returns `false` from `onStartJob` when no test URL is set; the S2 worker leaves the foreground and stops when `url` or `task` is missing. |
| 22 | Low | Partly fixed (not compiled here) | S2 sets `IS_PENDING = 0` on a completed MediaStore download. S1 and S19 already delete their MediaStore items after each run. |
| 23 | Low | Fixed (not compiled here) | `safeDrawingPadding()` on the root `Column` in both apps. |
| 24 | Low | Fixed | `rate=500000` (8.48 s of seeded child run time × 2 MB/s ≈ 17 MB < 24 MiB) and an assertion that the last kill hit an unfinished task. Local run: committed 2.4 → 13.0 MB over the 8 kills. |
| 25 | Low | Not fixed | Needs a test-only segment binding or a looser assertion, and OT-1 cannot be run here; recorded in R0_PLAN. |

Also in this round: `actions/setup-java` bumped from v4 to v5 in `ci.yml` and `release.yml`.
