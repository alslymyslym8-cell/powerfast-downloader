# R0 plan — exit conditions mapped to this repository

Source of the exit list: `BEYOND_ADM/13_ROADMAP/Development_Roadmap.md` §4.0 and §4.1. Decisions: D-094 (name, package), D-095 (R0 only), D-096 (Samsung devices), D-097 (non-Samsung testing not sought), D-099 (spikes work on any phone; results from any phone accepted).
Date: 2026-11-19 · Status of this plan: written before the first CI run; **nothing here has been compiled yet** (the authoring workspace cannot reach Maven Central, Google Maven or the Gradle distribution server).

Status words: **READY** = code/workflow written, waiting for the first green CI run; **SPONSOR** = needs the sponsor's devices or action; **OPEN** = not started in R0 code; **DONE** = verified.

## §4.1 R0 exit conditions

| # | Exit condition (abridged) | Where in this repository | Status |
|---|---|---|---|
| 1 | Written verdict for every spike gated at R0: S1, S2 device part, S6, S7, S8, S18, S19, OkHttp OT-1…OT-6 | OT-1…OT-6: `core/src/test/kotlin/com/powerfast/core/ot/OT{1..6}*.kt`, run by `ci.yml` (`:core:test`), reports in artifact `core-test-reports`. Device spikes: `spikes/` screens S1, S2, S6, S7, S8, S19 (table below). S18: no screen (manual baseline of ADM/1DM/FDM, see below) | OT: READY · S1/S2/S6/S7/S8/S19: SPONSOR (run on devices) · S18: SPONSOR · Verdicts: OPEN until results return |
| 2 | Signed ADM parity list for R1a from the ADM 14.0.x device inventory (DT-001) | Not code. Inputs come from S18 / DT-001 on the sponsor's devices | SPONSOR |
| 3 | Licence scan of the R1a dependency set (all permissive; NFR-COMP-08) | `ci.yml` job `licence` (jk1 `generateLicenseReport` + `checkLicense`), allow-list `config/licence/allowed-licenses.json`, list `docs/DEPENDENCIES.md`, artifact `licence-reports`. Scans the R0 set (OkHttp, Okio, Kotlin stdlib, AndroidX, Compose); the full R1a set is scanned when R1a dependencies are added | READY (R0 set); R1a set OPEN |
| 4 | Package names frozen; signing keys (core, Extractor Pack) generated, backed up in two places, recovery tested once; no developer registration (D-077); dated revisit point for D-077 | Package frozen in `app/build.gradle.kts` (`com.powerfast.downloader`, D-094). Signing from secrets only: `.github/workflows/release.yml`. Procedure: README "Key custody". No key in the repository (`.gitignore` blocks `*.jks`/`*.keystore`) | Package: DONE (D-094) · Keys, backups, recovery test: SPONSOR · D-077 revisit date: OPEN (Release_Strategy RS-D3) |
| 5 | Prototype: a segmented download resumes after kill -9 on three storage back-ends | JVM, file back-end: `core/src/test/kotlin/com/powerfast/core/KillResumeTest.kt` (8 × SIGKILL of a child JVM, then SHA-256). Device: spikes S2 mode A with back-ends app-private file, MediaStore Downloads, SAF folder (`spikes/.../s2/`) | JVM: READY · Device (3 back-ends): SPONSOR |
| 6 | PS thresholds fixed from S18 and written into Performance_Standards | Needs S18 results; checkpoint cost per device comes from S2 (`checkpointP95Micros`, `checkpointCostFraction`) | SPONSOR → then OPEN (document update) |
| 7 | ADR-002…ADR-006, ADR-016, ADR-019 re-read against the R0 verdicts; each accepted or reopened | Engineering inputs: OT-1/OT-3 (ADR-002, ADR-019), OT-1 (ADR-003), S2 + journal tests (ADR-004), S6/S7/S8 (ADR-005), S1/S19 (ADR-006), S2 worker process + SQLite single writer (ADR-016) | OPEN until verdicts exist |
| 8 | Engineering base: module-graph check, CI with licence scan, SBOM, 16 KB alignment, product fault-injection server, reference devices and media | Module graph: root `build.gradle.kts` task `checkModuleGraph` (CI step). CI + licence: `ci.yml`. SBOM: dependency lists only (artifact `dependency-lists`); a CycloneDX SBOM plugin is **not** added yet. 16 KB: `zipalign -c -P 16` step in `ci.yml`. Fault server: `core/src/test/java/com/powerfast/testserver/FaultServer.java` (+ `Socks5TestServer`, `CountingTcpRelay`), runnable with `./gradlew :core:runFaultServer`. Reference devices: D-096. Reference media: deterministic generator in the fault server and in `spikes/.../common/LocalServers.kt` | Module graph, CI, licence, 16 KB, fault server: READY · SBOM (CycloneDX): OPEN · Reference media set for real files: OPEN |
| 9 | Device set declared (Q3, Q7) | D-096: Galaxy Tab S7+, Galaxy S23 Ultra, Galaxy S24 Ultra. D-097: other brands not sought; D-099: the spikes app works on any phone and results from any phone are accepted. Huawei (Q7): not applicable | DONE (sponsor decisions) |
| 10 | Velocity pilot: rows and test cases per week measured on R0 work; R1a re-estimated before the freeze | Measured from this repository's history (commits, test count) once work continues; not code | OPEN |

## §4.0 spikes in this repository

| Spike | Gate | Screen / test | What it measures | Pass criterion shown | Status |
|---|---|---|---|---|---|
| OT-1 | R0 exit | `OT1ConnectionsPerSegmentTest` | (a) HTTP/1.1 forced toward an HTTP/2-capable TLS server, (b) pool per segment toward an HTTP/2-only (h2c) server; connections counted server-side by `CountingTcpRelay`; control: shared HTTP/2 client | N connections (+1 probe) | READY |
| OT-2 | R0 exit | `OT2Socks5AuthTest` | SOCKS5 user/password through our socket factory; wrong password | All bytes via proxy, counted at proxy; wrong password refused | READY |
| OT-3 | R0 exit | `OT3ProxyBypassTest` | Probe, segments, redirect to another host name, engine retry after a cut response, remote DNS; SOCKS4 refusal | 0 direct connections, 0 local DNS; unsupported case refuses | READY |
| OT-4 | R0 exit | `OT4ReadTimeoutWatchdogTest` | Silent server vs read timeout; slow-loris vs read timeout alone (control) and vs the engine speed floor | Silence ends at read timeout; slow-loris ended by speed floor | READY |
| OT-5 | R0 exit | `OT5StreamingProbeTest` | Probe against a server ignoring Range with a 2 GiB 200; adoption as single stream | Bounded memory; closed after headers | READY |
| OT-6 | R0 exit | `OT6CancelDuringWritesTest` | Repeated cancel while writes and 50 ms syncs run; control showing interrupt closes a shared FileChannel | No closed channel; SHA-256 exact | READY |
| S1 | R0 exit | spikes → S1 | 8/16/32 positional writers, 64 KiB chunks, 2 GiB, through filesDir, app-external (FUSE), MediaStore, SAF (internal/SD/OTG); MB/s incl. sync; positional support | SAF ≥ 70 % of direct path on the same medium [estimate] | SPONSOR |
| S2 device | R0 exit | spikes → S2 | :core engine in a separate process vs in-app loopback server; A: SIGKILL cycles; B: forced restart as power cut; SHA-256, lost bytes, boot→resume, checkpoint p95 and cost; SQLite WAL `synchronous=FULL` or file journal; 3 back-ends | 50 power cuts, 0 byte differences, checkpoint cost ≤ 5 % | SPONSOR |
| S6 | R0 exit (R1a freeze entry) | spikes → S6 | UIDT job, 20 GB screen-off, stop reasons, network loss/return, reboot restore | 20 GB completes screen-off (applied per tested phone, D-099) | SPONSOR |
| S7 | R0 exit (R1a freeze entry) | spikes → S7 | dataSync FGS heartbeat in Doze; `onTimeout` handling; crashes from exit info; adb commands to shorten the limit | No crash at timeout in 20 attempts; answers on Doze network and window type | SPONSOR (adb needs a PC — SD-08 still open) |
| S8 | R0 exit (R1a freeze entry) | spikes → S8 | Swipe vs force stop: alarm, job, heartbeat, exit reason, rebuild time | Rebuild ≤ 1 s; behaviour table per device | SPONSOR |
| S18 | R0 exit | none (manual) | Baseline of ADM, 1DM, FDM; ADM settings inventory | Measurement table; signed ADM parity list | SPONSOR |
| S19 | R0 exit | spikes → S19 | allocateBytes, posix_fallocate, sparse setLength, far positional write, >4 GiB on FAT32, MediaStore per volume, mount types | Behaviour matrix | SPONSOR |
| S15 | R1a exit (not R0) | spikes → S15 | PackageInstaller self-update with the CI update APK; status sequence; one-tap vs silent | At least one-tap on every version | SPONSOR (optional in R0) |
| S16 device | R1a exit (FR-032) | spikes → S16 | Part 1: N segments × 3 connection modes toward an HTTP/2 URL, client-side connection counts; Part 2: SOCKS5 auth via own socket factory on Android, wrong password, internet URL via proxy | N TCP connections proven by packet capture (PCAPdroid) | SPONSOR (optional in R0) |
| S4 | R4 entry | — | Not part of R0 | — | Not in scope |

## Manufacturer coverage (D-097)

| Behaviour | Samsung (Tab S7+, S23 Ultra, S24 Ultra) | Xiaomi / Oppo / realme / Huawei / other non-Samsung |
|---|---|---|
| UIDT completion and restore (S6) | To be measured | NOT INVESTIGATED — out of scope by sponsor decision D-097 |
| FGS in Doze, 6 h limit (S7) | To be measured | NOT INVESTIGATED — out of scope by sponsor decision D-097 |
| Swipe vs force stop (S8) | To be measured | NOT INVESTIGATED — out of scope by sponsor decision D-097 |
| SAF/FUSE write cost, volumes (S1, S19) | To be measured | NOT INVESTIGATED — out of scope by sponsor decision D-097 |
| Journal durability on device flash (S2) | To be measured | NOT INVESTIGATED — out of scope by sponsor decision D-097 |

The S6 build-plan criterion names four manufacturers; with D-097/D-099 it is met only on the brands someone actually tests. Whether that is enough for the R1a freeze is a Board/sponsor question to record at the R0 exit.

## Deviations and known gaps in R0 code

- The product journal on Android is meant to be Room on SQLite WAL (ADR-004). `:core` ships a JVM two-slot file journal behind the `Journal` interface; the spikes app adds a plain SQLite implementation of the same interface for S2. Room is not used yet.
- The engine is a skeleton: no block ledger checksums, no mirrors, no rate limiter, no captive-portal check (X5), no network binding. Those are R1a work.
- SOCKS4/4a is refused (fail closed) until R2 (FR-037).
- CycloneDX SBOM not yet added (only dependency lists).
- Library versions are unverified until the first CI run (`gradle/libs.versions.toml`).
- Ranged download with no strong validator (no strong ETag, no Last-Modified at least 1 s older than Date): ADR-004 rule 5 asks for verified resume (N-003). R0 does not have it, so such files use one stream from zero and are never resumed (IR-10 #6, #14). Verified resume is R1a work.
- Resume check: R0 records a CRC32 of the last 64 KiB committed in each segment and checks it on resume; a segment that fails restarts. This stands in for "re-check the last committed blocks" (ADR-004 rule 5) until the R1a block ledger (IR-10 #8). Back-ends that cannot read back skip the check and say so in an event.
- ADR-003 decision 4 (start with 1 connection, then ramp up) and the cost rule for splits in decision 2(b) are not implemented: the engine opens `connections` (default 4) at once and splits on remaining size only (IR-10 #15). R1a work.
- The probe in the default connection mode goes through the HTTP/1.1-only client, so `protocolSeen` is always `http/1.1` (IR-10 #16). Probing with the routed client changes OT-1(a)'s connection path and needs its own CI run; R1a work.
- OT-1 exact connection counts assume every worker claims its first segment before any segment ends (IR-10 #25); unlikely to fail on CI, not yet hardened.


## Change log

- 2026-11-19: D-099 — device-specific (Samsung-only) wording removed from the spikes app; result files record manufacturer, skin, model and Android version.
