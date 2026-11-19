# System Architecture — Download Module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 9 — Complete System Architecture (fast track D-075, download module only) |
| Owner role | AR (Architecture), with Team K for performance (Deliverables_Map items 12 and "Technical Architecture") |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19): BD-06 fixes applied to §9.0, §9.2, §9.3, §9.5, §13.5 (single certificate rule; default extraction limits; P0 R1a file-name containment; N-111 moved to R2); see "Correction log — Board ruling D-093" at the end. Earlier: DRAFT — sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening): §13.1 trace re-run for FR-001…FR-384, D-083 (1) applied to FR-324 (§18.2). Before that: DRAFT — correction round 3 (Chief Architect, 2026-11-18): D-077, D-078, D-079 applied; Phases 1–7 review C-1, C-6, C-10, C-12, C-13, C-15; Red Team RT-OBJ-009, -013, -014; DSK-008 aria2 correction (ADR-003); consistency re-check with Database_Design and API_Specifications (§18). Earlier: aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18; see §17). Revised after independent review (correction round 1). Entry condition not met: Phase 8 is not accepted (review F-7; D-075, approved by sponsor ruling D-078) |
| Inputs used | `/home/claude/out/build_plan.md` §2–§4, §6, §7.3, §9 (cited as BP §n); `/home/claude/research/team7_platform_tech.md` (T7 §n); `board_C_review.md` (BC Vn, Cn, Mn, Xn — Board C corrections win over Team 7); `board_B_review.md` §5 (BB-L, verified licence table); `team1_adm_android.md`, `onedm_android_apk.md`, `fdm_android_apk.md`, `team3_desktop.md`, `team5_protocols.md`, `team6_media_capture.md`; Decision_Log D-075, D-076, D-077, D-078, D-079; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md`; `05_RED_TEAM/Red_Team_Report.md`; `03_TECHNICAL_RESEARCH/` proposals (Download_Engines, Android_APIs, Universal_Acquisition, Media_Processing); `02_INDIVIDUAL_AUDITS/Other_Applications/DSK-008_Dossier.md`; aria2 manual 1.37.0 and Google help 16561738 (both re-read 2026-11-18); `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` (FR-001 to FR-347, file of 10:12, for correction round 1; the trace in §13.1 was re-run against the corrected file, FR-001 to FR-381, in the alignment pass), `Non_Functional_Requirements.md` §12 (NFR-SAF-01 to -06), `Performance_Standards.md`, `Feature_Prioritization.md` §5.2; filed spike results `/home/claude/project/SPIKES/SUMMARY.md` and `S2`, `S16`, `X2`–`X6` `RESULT.md` (server workspace, not phones); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` (IR-02, cited as "review F-n") |
| Limits | No device was used. Nothing here was tested on Android. Spike numbers come from a Linux VM (2 vCPU, OpenJDK 21, localhost) with the JDK HTTP clients; **no OkHttp code ran in any spike** (Maven Central refused, SUMMARY.md). Platform facts are as read by Team 7 and re-checked by Board C. The requirement trace (§13.1) was re-run by the alignment team against the corrected Functional_Requirements.md (FR-001 to FR-381). Security architecture is DEFERRED (Research_Standards §25): only the six essential safety considerations of §24 are covered (§9), and content restored from build-plan sections the sponsor excluded has been removed (§9.7). Payment is OUT OF CURRENT SCOPE. No code or pseudocode. |

**ملخص عربي.** هذه الوثيقة تصف معمارية وحدة التنزيل، وقد عُدِّلت بعد المراجعة المستقلة (جولة التصحيح الأولى). الفكرة الأساسية: محرك التنزيل آلة حالات مكتوبة بـ Kotlin/JVM نقي، تُحفظ حالتها في قاعدة البيانات لا في الذاكرة، ويمكن قتلها في أي لحظة ثم استئنافها بايتاً ببايت. ما تغيّر في هذه الجولة: (1) أُدخلت نتائج الـ spikes المسجّلة في كل سجل قرار: الترتيب «كتابة ← fdatasync ← تسجيل الإزاحة» كل ثانيتين مع SQLite WAL؛ اتصالات HTTP/1.1 منفصلة أو مجمّع اتصالات لكل مقطع، ولا عميل HTTP/2 مشترك أبداً؛ burst صغير (0.1 ثانية) لمحدِّد السرعة لأن burst الثانية الواحدة فشل؛ (2) حُذف الادعاء الخاطئ بأن OkHttp جُرِّب: لم يعمل أي كود OkHttp، وأضفنا اختبارات له؛ (3) تعريف «التوقف» صار حداً أدنى للسرعة لا مجرد صمت، وفحص صفحة بوابة الدخول (HTML) يأتي قبل منطق ETag و If-Range؛ (4) جدول تتبّع يربط كل متطلب وظيفي (FR-001 إلى FR-381 بعد إعادة التتبّع في جولة المواءمة) بموديول، وتصميم لسجل الكتل ذاتي الإصلاح (N-004)، وسجل البيانات المستهلكة صار يُكتب مع كل checkpoint؛ (5) حُذفت بنود أمنية أُعيدت من أقسام استبعدها صاحب المشروع، وبند مفتاح الترخيص، وبقيت البنود الستة الأساسية فقط. أُضيف سجلا قرار جديدان: محرك حجب الإعلانات (ADR-018) ومكدّس البروكسي (ADR-019). سجل التصحيحات في آخر الوثيقة.

---

## 1. Scope

This architecture covers Wave 1 of the product: download managers, download engines, media and stream acquisition, torrent and P2P, browser capture, and cloud or remote download (FAST_TRACK_BRIEF "Situation"). It does not cover file management, documents or AI features of the wider platform; those modules appear only as boundaries.

Working decisions this document builds on (Decision_Log D-076, sponsor instruction "do what you and your team recommend", for lawyer review where stated):

| # | Working decision | Source |
|---|---|---|
| W1 | Closed core using permissive libraries only; optional, separately distributed GPL-3.0 "Extractor Pack" APK, subject to a lawyer's review | D-076 (a); BP §2.1 option (b) |
| W2 | Built-in browser engine: Android System WebView | D-076 (a); BP §2.4 |
| W3 | Android first, with a pure Kotlin/JVM core | D-076 (a); BP §2.5 |
| W4 | minSdk 26, targetSdk 36 | D-076 (a); BP §2.6 |
| W5 | Gates are provisional (Board, sponsor approval pending). The overnight decisions D-075, OD-1…OD-4 and OD-6…OD-8 are approved by sponsor ruling D-078; OD-5 stays open | D-075, D-078 |

## 2. Architectural drivers

Each driver is a verified fact that forces a structural choice. "Verified" means read from the primary source by Team 7 or Board C, or measured in a filed workspace spike (marked "VM"); none was tested on Android.

| # | Driver (fact) | Source | Structural consequence |
|---|---|---|---|
| AD1 | `dataSync` and `mediaProcessing` foreground services are limited to 6 h per 24 h per type at target 35+; at the limit `onTimeout` is called and the service has seconds to stop | BC V1, V2 | No single always-on service; engine must stop cleanly within about a second and hand off (ADR-005) |
| AD2 | A `BOOT_COMPLETED` receiver cannot start a `dataSync` service at target 35+ | BC V4 | No boot-time resume through a service (§8.5) |
| AD3 | UIDT jobs exist from Android 14, can be scheduled only while the app is visible, and **must** declare a network constraint; `ACCESS_NETWORK_STATE` is needed | BC V8, V9, V10, C1 | UIDT is the host for "user tapped Download"; network policy is a per-job decision (ADR-005) |
| AD4 | UIDT can be stopped by the system; Task Manager "Stop" kills the process with no callback and no reschedule | BC V12 | State lives in the database, never only in memory; journal mandatory (ADR-004) |
| AD5 | Android 15, all apps: network requests started outside a valid process lifecycle fail with host-lookup or socket errors | BC M3 | Every engine request runs inside a job, a foreground service or while the app is visible; no retries from a cached process |
| AD6 | Android 15: stopped state cancels pending intents; `BOOT_COMPLETED` only after the next launch | BC M2 | Alarms and jobs are rebuilt on every app start (§8.5) |
| AD7 | Android 16, all apps: jobs that continue after the app is hidden, and jobs running alongside a foreground service, obey the runtime quota; whether UIDT is exempt is not documented | BC V13, M12 | Never run a job and an FGS for the same work at the same time; S6 device test |
| AD8 | Android 17 memory limiter kills outlier processes | BC V16 | Browser, media processing and plug-in process separate (§6) |
| AD9 | Target 34: dynamically loaded DEX/JAR/APK must be read-only; target 37 extends this to native libraries | BC M5 | Platform-compliance rules for post-install code (ADR-012, ADR-010) |
| AD10 | 16 KB page sizes: NDK r28+, AGP 8.5.1+, every `.so` must comply | BC V21 | Native components limited to libtorrent, FFmpeg (optional), Cronet (optional), ad-block engine (R2, ADR-018); alignment check is a release gate |
| AD11 | GPL-3.0 youtubedl-android, its GPL FFmpeg, NewPipe Extractor and linked aria2 are not usable in a closed APK; yt-dlp source and wheel are Unlicense; Chaquopy, QuickJS-NG, Deno are MIT; libtorrent BSD-3; libtorrent4j and jlibtorrent MIT; OkHttp Apache-2.0; adblock-rust MPL-2.0 | BB-L §5 | GPL code only in the separate pack (ADR-009); licence check in CI |
| AD12 | One shared HTTP/2 client carries all segments on one TCP connection: 4 segments → 1 connection, 3.85 MB/s; one client (pool) per segment → 5 connections, 13.08 MB/s, against a server capping each connection at 4 MB/s (VM, JDK HttpClient) | S16 RESULT "HTTP/2 vs HTTP/1.1"; T7 §3.2 | Segmented transfers never share one HTTP/2 client; HTTP/1.1 per segment or a pool per segment (ADR-003) |
| AD13 | SAF tree grants on Android 11+ exclude the internal root, the root of "reliable" SD volumes and `Download`; `DocumentFile.canWrite()` is unreliable | BC V24, V25 | Three storage back-ends behind one interface (ADR-006) |
| AD14 | Target 35: TLS 1.0/1.1 disallowed by the platform | BC V19 | No legacy TLS lane; per-download override only for certificate errors, with a warning |
| AD15 | An HTTP stack can ignore a configured SOCKS proxy without any error: JDK HttpClient returned 206 while the SOCKS server saw 0 connections (VM) | S16 RESULT "SOCKS5"; SUMMARY defect 7 | One proxy resolver for every transport; fail closed; proxy conformance test (ADR-019) |
| AD16 | A silence-only watchdog is defeated by a slow-loris server (1 byte every 2 s: 41 s instead of about 6 s for 20 MiB) | S2 RESULT defect 3 | Minimum-speed watchdog in the engine (API §2.1) |

## 3. Layered view (diagram in words)

Read as horizontal bands from top to bottom. Calls go downward only. Events go upward as observable streams owned by the core (BP §3.13).

1. **Entry points.** Share (`SEND`, `SEND_MULTIPLE`), `VIEW` for http/https and by file extension, `PROCESS_TEXT`, `magnet:` scheme, `.torrent` files, the automation intent API (API_Specifications §4), Quick Settings tile, widget, app shortcuts, notification actions, the local RPC server (off by default), and the Extractor Pack callback channel.
2. **Presentation.** Module `app`: Compose screens (list, details, add, queues, settings, onboarding with the reliability check-up), view models, themes, RTL. Beside it, in process `:browser`, the browser UI.
3. **Features.** `capture`, `browser`, `media`, `torrent`, `remote`, `updater`, `diagnostics`; later `hosters` and `sync` (both outside Wave 1 depth).
4. **Automation.** `rules`, `pipeline`, `plugin-host` (with the `:sandbox` isolated process and the bridge to the Extractor Pack).
5. **Core.** `engine-core`: task state machine, queue, segment scheduler, response classifier, resume validator, block ledger, byte accounting, hierarchical rate limiter, retry policy, stall watchdog (minimum speed), event bus. Pure Kotlin/JVM.
6. **Adapters.** `protocol-http` (OkHttp 5), `protocol-h3` (Cronet, optional, later), `protocol-ftp`, `protocol-sftp`, `protocol-smb`, `protocol-webdav` (later), `torrent-session` (libtorrent wrapper), `storage` (direct file, MediaStore, SAF), `net` (network binding, proxy resolver, DNS, captive-portal signal).
7. **Execution.** `scheduler`: host selector, UIDT jobs, foreground services (`dataSync`, `mediaProcessing`, optional `specialUse`), exact alarms, boot receiver, FGS budget tracker, kill detection through `ApplicationExitInfo`.
8. **Data.** `data`: Room on SQLite in WAL mode, the progress journal and block ledger, the byte ledger, DataStore for settings, Android Keystore for keys, the encrypted credential vault.
9. **Platform.** JobScheduler, AlarmManager, ConnectivityManager, MediaStore, SAF, PackageInstaller, System WebView, native libraries (libtorrent; optional FFmpeg and Cronet; ad-block engine from R2).

Vertical, crossing all bands: `safety` (renamed from `security` in correction round 1; it holds only the §24 items: single filename sanitiser, TLS policy, Keystore wrapper and credential vault). Outside the box, joined by one dashed line labelled "public documented IPC": the **Extractor Pack APK** (Python, yt-dlp, JavaScript runtime, optional GPL FFmpeg).

## 4. Module catalogue

Numbers follow BP §3.2; number 19 is absent in the build plan's list. The build plan's licence-key `Entitlement` item is not part of this design: payment is OUT OF CURRENT SCOPE (Research_Standards §25); see §9.7 item 9 (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping the licence-key `Entitlement` module).

| # | Module | Layer | Kind | Responsibility | Must not | Main ADR |
|---|---|---|---|---|---|---|
| 1 | `app` | Presentation | Android, Compose | Screens, navigation, onboarding, reliability check-up, notifications, widgets, tiles, shortcuts, localisation, permission wizard | Download logic; direct network access | ADR-001 |
| 2 | `engine-core` | Core | Pure Kotlin/JVM | Task state machine; queue; dynamic segment scheduler; response classifier (§8.2 step 3); resume and validation; block ledger (N-004, §13.2); byte accounting (§13.3); hierarchical rate limiter; retry and back-off; stall watchdog with minimum speed; mirror scheduler; event bus; interfaces `Transport`, `StorageBackend`, `Journal`, `Clock`, `NetworkSelector`, `ProxyResolver`, `HostLease` | Import any `android.*` type; know HTTP or files except through interfaces; cancel I/O by thread interrupt (§10.3 SR-1) | ADR-001, ADR-002, ADR-004 |
| 3 | `protocol-http` | Adapters | JVM (OkHttp 5) | Streaming probe, ranged GET with `If-Range`, connection policy for segments (HTTP/1.1 or pool per segment), body read timeout, redirects, auth challenges, cookies hand-in, DoH option | Write to the database; buffer a response body | ADR-002, ADR-003 |
| 3a | `protocol-h3` | Adapters | Android (Cronet) | Optional single-stream HTTP/3 lane | Be the default | ADR-002 |
| 3b | `protocol-ftp/sftp/smb` | Adapters | JVM (Commons Net, sshj, smbj) | Other transfer protocols behind `Transport` | Write to the database; bypass `ProxyResolver` | ADR-002, ADR-019 |
| 4 | `torrent` | Features + Adapters | Android + native | libtorrent session through a Java wrapper; magnet; DHT/PEX/LSD; file selection; seeding limits; rate limits joined to the global budget; proxy from `ProxyResolver` | Content search | ADR-007 |
| 5 | `media` | Features | Android | Generic HLS/DASH/Smooth parsing; quality choice; segment download through `engine-core`; DRM detection and refusal; mux through Media3 | Site-specific extraction | ADR-011 |
| 6 | `browser` | Features | Android, process `:browser` | WebView behind `BrowserEngine`; tabs; incognito; sniffing; ad blocking (ADR-018); sends "discoveries" to `capture` | Start a download silently; write to the main database | ADR-008, ADR-018 |
| 7 | `capture` | Features | Android | All link intake: share, `VIEW`, `PROCESS_TEXT`, magnet, clipboard in foreground only, QR, import files, automation intent API, browser discoveries | Start without a confirmation screen (except an explicitly enabled trusted-caller rule, NFR-SAF-04) | ADR-008, API §4 |
| 8 | `pipeline` | Automation | Core + Android | Post-download steps: hash check, mux, archive extraction, rename, move, open/share; each step idempotent and journalled | Run heavy native steps inside the main process | ADR-011 |
| 9 | `rules` | Automation | Pure Kotlin/JVM | "Condition → action" rules: categories, per-host profiles, network/battery/charging conditions, quotas | Run external code | — |
| 10 | `plugin-host` | Automation | Android (main process) + `:sandbox` | Plug-in tiers T1–T3; bridge to `:sandbox` (basic process isolation) and to the Extractor Pack; performs every network fetch a plug-in asks for, through `engine-core` and `net` | Load DEX or native code from outside an installed APK (AD9) | ADR-009, ADR-012 |
| 11 | `storage` | Adapters | Android | `StorageBackend` implementations: direct file, MediaStore, SAF; pre-flight checks; pre-allocation; free-space watch | Store a bare path as identity | ADR-006 |
| 12 | `data` | Data | Room | Entities, DAOs, migrations, progress journal, block ledger, byte ledger, event log, backup/import | Business logic | ADR-004, Database_Design |
| 13 | `scheduler` | Execution | Android | Host selection; UIDT; FGS; alarms; boot; FGS budget tracking; kill detection | Protocol details | ADR-005 |
| 14 | `net` | Adapters | Android | Network monitoring; per-`Network` clients; `ProxyResolver` for every transport; DNS; metered, Data Saver, VPN, captive-portal signal | Let any transport connect around a configured proxy | ADR-002, ADR-019 |
| 15 | `remote` | Features | Android | Local HTTP server: aria2-compatible JSON-RPC, REST, outgoing webhooks, web UI; off by default; token mandatory | Listen on LAN by default | ADR-013 |
| 17 | `diagnostics` | Features | Android | Local event log, error explainer, user-reviewed diagnostic bundle, opt-in crash reports, kill forensics (N-008) | Device identifiers; analytics | ADR-014 |
| 18 | `updater` | Features | Android | Update manifest over TLS; hash check of the downloaded APK; `PackageInstaller` session; T1 rule updates | Install anything without user confirmation or with a hash mismatch | ADR-015 |
| 20 | `safety` | Cross-cutting | Android + JVM parts | The §24 items only: filename sanitiser; Keystore wrapper; credential vault; TLS policy | Grow into a security workstream (§25) | §9 |
| 16, 21 | `sync`, `hosters` | Features | Android | Backup/hand-over; hoster accounts (the user's own), debrid (only after counsel), cloud APIs | Ship before legal review (`hosters`); unlock or unrestrict hoster links, decrypt link containers, solve captchas (circumvention, EXCLUDED 2026-11-18) | Outside Wave 1 depth |

## 5. Dependency rules

The rule is "dependencies point inward, toward the pure core" (BP §3.3). Each rule is checked automatically in continuous integration by a module-graph check; a violation fails the build.

| # | Rule |
|---|---|
| DR1 | `app` depends on feature modules through their public interfaces only. |
| DR2 | `browser`, `capture`, `remote`, `torrent`, `media`, `hosters` depend on `engine-core`, `data` and `safety`. None depends on another; they communicate through events owned by `engine-core`. |
| DR3 | `scheduler` depends on `engine-core`, `net` and `data`. `engine-core` never depends on `scheduler`; it receives a host lease through the `HostLease` interface. |
| DR4 | `protocol-*`, `storage` and `net` implement interfaces defined in `engine-core` (dependency inversion). |
| DR5 | `engine-core`, `rules` and `pipeline-core` contain no Android types. They compile and run their tests on a plain JVM. |
| DR6 | `plugin-host` depends on the public interfaces of `capture`, `rules` and `pipeline` only. No closed module depends on plug-in code. |
| DR7 | No closed module has a GPL or AGPL dependency, direct or transitive. A licence scan over the dependency tree fails the build; it also produces the dependency inventory (SBOM) from which the open-source notices screen is generated (BP licence hygiene and attribution, `out/build_plan.md` lines 472, 759; Research_Standards §13). The SBOM is kept as a licence artefact, not as a supply-chain control. |
| DR8 | Nothing in the core APK contains code from the Extractor Pack, and the pack contains no code from the core. The only shared artefact is the published IPC contract document. |
| DR9 | Only `data` talks to SQLite. Only the main process opens the main database (single-writer rule, §6). |
| DR10 | Native code (`.so`) exists only in `torrent`, optional `media-ffmpeg`, optional `protocol-h3` and the R2 ad-block engine (ADR-018); each passes the 16 KB alignment check. |
| DR11 | Every component that opens a network connection obtains its route from `net`'s `ProxyResolver` (ADR-019). A transport that cannot honour the resolved proxy refuses the request. |

## 6. Process and isolation model

| Process | Contents | Why separate | Talks to main process by |
|---|---|---|---|
| Main (`:` default) | `app`, `engine-core`, `protocol-*`, `torrent`, `scheduler`, `net`, `data`, `remote`, `plugin-host` (bridge part) | Single database writer; no IPC between UI and engine on the hot path | — |
| `:browser` | WebView, tabs, browser data (separate database), ad-block matcher | Largest memory user; a crash must not kill downloads (BP §3.4; AD8) | Bound service messages: "discovery", "request cookies for origin" |
| `:media` | FFmpeg (optional), archive extraction, transcoding | Native code on downloaded input; own `mediaProcessing` FGS budget (AD1) | Bound service: job request in, progress and result out |
| `:sandbox` | QuickJS-NG for T2 plug-ins, declared `isolatedProcess` | Basic isolation: a plug-in crash or memory spike must not kill downloads (AD8); the process has no network or file access of its own, so every fetch goes through the main process and therefore through the proxy resolver and the rate limiter | Bound service; per-call time and memory limits for stability (ADR-012) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a plug-in broker with host allow-list, capability grants and call logging) |
| Extractor Pack (other APK, own UID) | Python, yt-dlp, JavaScript runtime, optional GPL FFmpeg | Licence, size and legal-risk isolation (W1) | Bound service, versioned public contract (API §3; ADR-009) |

Rules:

1. **Single writer.** Only the main process writes the main database. Other processes send messages; the main process validates and writes.
2. **No shared memory objects across processes.** Everything crossing a boundary is a message with a declared schema and size limit.
3. **Crash containment.** A crash in `:browser`, `:media`, `:sandbox` or the pack moves the affected task to a waiting or failed state with a reason code; downloads in the main process continue.
4. **Memory budgets** per process are set in the Performance Engineering Plan §3; whether separation alone avoids the Android 17 memory limiter is device spike S17.
5. WebView process isolation and multi-profile availability across WebView versions are UNKNOWN (T7 §6.5); settled by S5.

## 7. Engine core: task life cycle

The engine is a state machine whose state is persisted at every transition (ADR-004). It assumes the process may die at any moment without a callback (AD4).

| State | Meaning | Leaves to |
|---|---|---|
| QUEUED | Accepted and persisted; waiting for a queue slot | WAITING_HOST, PAUSED, CANCELLED |
| WAITING_HOST | Has a slot; waiting for an execution host lease (job, FGS or visible app) | PROBING, RUNNING (resume), PAUSED |
| WAITING_NETWORK | Network policy not met (Wi-Fi only, roaming, Data Saver) or captive portal suspected (§8.2 step 3) | WAITING_HOST, PAUSED |
| PROBING | First request: range support, length, validators, filename, content type | RUNNING, NEEDS_USER, FAILED, RETRY_WAIT, WAITING_NETWORK |
| RUNNING | Segments transferring | VERIFYING, PAUSED, RETRY_WAIT, WAITING_NETWORK, WAITING_HOST (lease lost), NEEDS_USER, FAILED |
| RETRY_WAIT | Back-off after a transient error (429/503 with `Retry-After`, reset, stall by silence or by speed floor, length mismatch while the validator is unchanged) | WAITING_HOST, FAILED (retry budget spent) |
| NEEDS_USER | Needs a decision: link expired, login, resource changed, server stopped honouring ranges, response looks like a web page instead of a file, proxy cannot be honoured, storage permission lost, disk full | WAITING_HOST after the user acts, CANCELLED |
| PAUSED | User or rule paused; or free space fell below the threshold during a transfer (reason LOW_SPACE; returns to QUEUED by itself when space returns — ADR-006, API §2.2). A write that actually fails for lack of space is NEEDS_USER (DISK_FULL) | QUEUED |
| VERIFYING | Length check; block-ledger check; hash check where a hash is known | POST_PROCESSING, COMPLETED, FAILED (integrity) |
| POST_PROCESSING | Pipeline steps running (mux, extract, move) | COMPLETED, FAILED |
| COMPLETED / FAILED / CANCELLED | Terminal (FAILED can be retried by the user, returning to QUEUED) | QUEUED (user retry) |

A lost host lease (job stopped, FGS timeout, process killed) never becomes FAILED. On the next start it becomes WAITING_HOST and resumes from the journal. Every retry path draws on the task's retry budget, so no state pair can loop without end (S2 defect 2, §10.3 SR-2). The budget is a count **and** a minimum persistence time not shorter than ADM's ≈ 34 min (API §2.1c; `task.retryEpisodeStartedAt`; review C-10); lease losses, WAITING_NETWORK and captive-portal waits do not consume it.

## 8. Data flows (sequence tables)

### 8.1 Add a download from the share sheet

| Step | Actor | Action | Persisted |
|---|---|---|---|
| 1 | Other app | Sends `SEND` (text or URI) or `VIEW` to our exported capture activity | — |
| 2 | `capture` | Parses extras; takes the first http/https/ftp/magnet link, or a shared `content:` URI as a local-source copy task (FR-024); validates every extra against API §4 (types, length limits, schemes); other schemes give UNSUPPORTED_SCHEME (API §4.5) | — |
| 3 | `capture` | Recognises ADM and 1DM compatibility extras (API §4.3, §4.4) and maps them to our fields | — |
| 4 | `capture` → `app` | Shows the visible confirmation sheet: name (sanitised), size if known, folder, queue, network policy (NFR-SAF-04: no silent start) | — |
| 5 | User | Confirms (or edits) | — |
| 6 | `engine-core` | Creates Task, Source, initial Segment rows in one transaction; state QUEUED | Task, Source, Segment |
| 7 | `scheduler` | App is visible: on Android 14+ schedules a UIDT job carrying the task's network constraint (unmetered or any) and an estimated byte count; on Android 8–13 starts an FGS `dataSync` | ExecutionRecord |
| 8 | `scheduler` → `engine-core` | Job starts; grants a host lease; engine moves task to PROBING and continues with §8.2 | Task.state |
| 9 | `app` | Notification with progress (mandatory for UIDT, BC V11) | — |

Failure rows: if the shared link is invalid, the sheet says so and nothing is persisted. If the user dismisses the sheet, nothing is persisted. If UIDT scheduling returns failure (app not visible), the task stays QUEUED and a "Start" notification is posted.

### 8.2 Segmented HTTP download with resume after process kill

| Step | Actor | Action | Persisted |
|---|---|---|---|
| 1 | `engine-core` | Asks `protocol-http` to probe through the route from `ProxyResolver` (ADR-019): one request with `Range: bytes=0-`, `Accept-Encoding: identity` (T7 §3.3 items 2, 4). The probe **streams**: it returns after the headers and never buffers the body; the open body is either adopted as the first segment's stream or closed at once (S2 defect 5, SR-5) | — |
| 2 | `protocol-http` | Returns status, total length, strong ETag or Last-Modified, `Accept-Ranges`, content type, first bytes for type sniffing, filename from `Content-Disposition`, protocol negotiated | Source.validator, contentLength, acceptsRanges, protocolSeen |
| 3 | `engine-core` | **Classifies the response before any validator logic**, in the order of the table below (X5, SR-8) | Task.state, stateReason |
| 4 | `safety` | Sanitises the filename (§9.5) | Task.displayName |
| 5 | `storage` | Pre-flight: free space with margin, FAT32 4 GiB limit, name legality; pre-allocates where the back-end allows, sparse otherwise, never zero-fill (ADR-006, X3) | Task.destinationRef |
| 6 | `engine-core` | If 206 and length known: segmented mode. Starts with one connection and adds connections up to the per-host limit; each new or freed connection splits the largest remaining segment at its midpoint, at a block boundary, never below the minimum segment size, and only when the remaining time of that segment exceeds the split cost (ADR-003 split rule, S16) | Segment rows |
| 7 | `protocol-http` | Each segment uses its own TCP connection: HTTP/1.1 by default, or a separate connection pool per segment when the origin is HTTP/2-only; never one shared HTTP/2 client (ADR-003, S16). Sends `If-Range` with the stored strong validator on **every** ranged request, including splits and resumes (SR-6). Every read has a body read timeout (SR-4) | — |
| 8 | `engine-core` | Watchdog per connection: silence longer than the read timeout, or throughput below the speed floor over the watchdog window, closes that connection (without thread interrupt) and returns its remaining range to the scheduler (API §2.1, SR-3) | — |
| 9 | `engine-core` + `storage` | Writes bytes at the segment's position and checksums each completed block in memory. On the checkpoint tick (about every 2 s and on every state change): makes file data durable (data sync) first, then commits in **one** database transaction: all active segments' committed offsets, the checksums of blocks completed since the last tick (block ledger, §13.2) and the byte-ledger deltas (§13.3) (ADR-004) | Segment.committedOffset, block_hash, data_ledger |
| 10 | — | **Process is killed** (Task Manager Stop, OEM killer, memory limiter, `kill -9`). No callback runs | Database holds last committed tick |
| 11 | Next start | Any start: user opens app, persisted job re-runs, alarm fires. `diagnostics` reads `ApplicationExitInfo` and records why the last session ended; `scheduler` rebuilds alarms and jobs (AD6) | EventLog |
| 12 | `engine-core` | Tasks that were RUNNING become WAITING_HOST. When a lease is granted: loads segments; trusts committed offsets only; checks file length ≥ largest committed end; re-reads and re-checksums the last committed blocks of each segment and rolls back to the first mismatching block (§13.2) | Segment.committedOffset (on roll-back) |
| 13 | `protocol-http` | Resumes each segment from its committed offset with `If-Range`; the response goes through the same classification (step 3) | Task.state |
| 14 | `engine-core` | Verified resume (N-003, FR-327): after a long gap, a link change or a missing strong validator, re-fetch the last N KiB before each offset and compare with disk; on mismatch, roll the segment back (BP §3.6 item 5) | — |
| 15 | `engine-core` | All segments done → VERIFYING (length; block ledger; hash if known) → POST_PROCESSING or COMPLETED. MediaStore files have `IS_PENDING` cleared only now | Task.state, completedAt |

**Response classification order (step 3; applies to the probe and to every ranged response).** The first matching row decides; later rows are not evaluated.

| Order | Condition | Outcome | Evidence |
|---|---|---|---|
| 1 | Connect, DNS, TLS or proxy error | Error code (API §2.1); TLS errors never silently bypassed (§9.2) | — |
| 2 | **Captive-portal suspect:** status 200 or 206 whose content type is HTML/XHTML, or whose first bytes are HTML markup, when the Source's probed type is not HTML; or `net` reports the captive-portal capability for the network | Body discarded, never written; **not** treated as "resource changed"; task → WAITING_NETWORK, reason CAPTIVE_PORTAL; user asked to sign in (N-007, FR-333, opens the sign-in page from R2); resume when the network is re-validated | X5 RESULT (22 injected pages, 10/10 files intact; an engine that checks ETag first would restart from zero on each portal hit) |
| 2a | Probe only: HTML response with no captive-portal signal and no earlier probe type | NEEDS_USER, reason LOOKS_LIKE_WEB_PAGE ("this link returns a web page, not a file") (FR-305) | X5 limits: only the HTML-200 portal style was tested |
| 3 | 206 whose `Content-Range` start differs from the requested start | Response discarded; connection retried (WRONG_RANGE) | S2 fault "wrong Content-Range" handled |
| 4 | 206 whose `Content-Range` total differs from the stored length | **Length-change rule:** checkpoint, stop all segments, re-probe (streaming). Validator or length changed → RESOURCE_CHANGED (NEEDS_USER). Unchanged → RETRY_WAIT with back-off; after 3 [estimate] consecutive mismatches → FAILED, reason SERVER_INCONSISTENT | S2 defect 2 (endless retry without this rule) |
| 5 | 200 to a request carrying `If-Range` | Compare the new validator and length with the stored ones. Different → RESOURCE_CHANGED (NEEDS_USER: "file changed on server; restart?"). Same → RANGE_IGNORED (NEEDS_USER: "server no longer resumes; restart from zero?"). Bytes never written | S2 "content change → 200 on If-Range"; SUMMARY defect 6 |
| 6 | 200 to a range request without a validator | RANGE_IGNORED; same handling as row 5, second case | S2 fault "Range ignored" |
| 7 | 416 | Re-probe | T7 §3.3 item 4 |
| 8 | 429 or 503 | RETRY_WAIT honouring `Retry-After`; with mirrors, switch at once to another mirror and demote this one (X6) | X6 RESULT point 3 |
| 9 | 401, 403, 410 | AUTH_REQUIRED or LINK_EXPIRED → NEEDS_USER or pack `refresh` (§8.4 step 9) | — |
| 10 | 206 with matching start and total | Accept; stream to storage | — |

**Validator rules.** `If-Range` uses a strong ETag; a weak ETag is not used (T7 §3.1, MDN). A Last-Modified date is used for `If-Range` only when it qualifies as a strong validator under HTTP rules [K: RFC 9110 not re-read]; otherwise the Source has no validator. With no validator, segmentation is allowed inside one session only while every 206 matches the probed total; resuming across sessions requires verified resume (step 14) first; the details screen says "this server gives no version check" (FR-009).

Non-range servers (200 to the probe, or no length): single connection, no segmentation, resume impossible; the UI says so before start.

### 8.3 Torrent

| Step | Actor | Action | Persisted |
|---|---|---|---|
| 1 | `capture` | Receives `magnet:` or a `.torrent` file/URL; confirmation sheet | — |
| 2 | `torrent` | Adds to the libtorrent session in metadata-only mode for magnets; on metadata, shows the file list for selection (names sanitised one by one, §9.5) | TorrentMeta, TorrentFile |
| 3 | `scheduler` | Same host rules as HTTP (UIDT when user-started on 14+, FGS otherwise) | ExecutionRecord |
| 4 | `torrent` | Session settings take rate limits from the hierarchical limiter's global and per-task budgets, so HTTP and torrent share one budget (T7 §3.3 item 11; ADR-017); proxy settings from `ProxyResolver` (ADR-019) | — |
| 5 | `torrent` | Saves libtorrent resume data on every state change and on the checkpoint tick; stored as a blob reference beside TorrentMeta (Database_Design §4.4); session byte counters sampled on the tick into the byte ledger | TorrentMeta.resumeDataRef, data_ledger |
| 6 | — | Process killed | — |
| 7 | `torrent` | On restart, re-adds the torrent with saved resume data; libtorrent re-checks pieces as needed | — |
| 8 | `torrent` | Completion → VERIFYING is libtorrent's piece hashing; then seeding per ratio/time limits | uploadedBytes |
| 9 | `scheduler` | Seeding after completion on Android 15+ draws on the `dataSync` budget; long unattended seeding is an opt-in `specialUse` mode only after S7 (BP §3.7 matrix) | — |

WebTorrent is off by default (T5 line 53: libtorrent 2.1 warns of wider attack surface).

### 8.4 Media extraction through the Extractor Pack over IPC

| Step | Actor | Action | Persisted |
|---|---|---|---|
| 1 | `capture` | Link from share or browser; generic sniffing first (direct file, HLS, DASH found by `media`) | — |
| 2 | `plugin-host` | If no generic result and the pack is installed: binds the pack's extraction service. Before binding, checks the pack's signing certificate against the expected pack certificate, because cookies may be handed over (API §3.2; mapped to NFR-SAF-01, §9.0) | — |
| 3 | `plugin-host` → pack | Sends `extract` with URL, optional cookies for that origin (only with user consent per site), user-agent, proxy route (ADR-019), preferred formats; a request ID and a deadline | — |
| 4 | Pack | Runs yt-dlp in its own process; returns a JSON result: title, variants (URL, protocol, container, codecs, resolution, bitrate, size if known), required headers, subtitle tracks, expiry hints, DRM flag | — |
| 5 | `plugin-host` | Validates the result against the contract schema and size limits; unknown fields ignored; URLs must be http/https | — |
| 6 | `capture` → `app` | Shows the format picker; user chooses | — |
| 7 | `engine-core` | Creates Task(s) with kind `stream` or `http`; **the core engine downloads the bytes** (not the pack) | Task, Source, StreamJob |
| 8 | `pipeline` | If separate audio and video were chosen: mux with Media3 first; optional LGPL FFmpeg in `:media` (ADR-011); or, only if the user asks, a mux request to the pack's own FFmpeg over the same IPC (file passed by descriptor) | PipelineStep |
| 9 | `engine-core` | If a URL expires during download (403/410), asks the pack to `refresh` with the original page URL, then resumes into the same file (BP §3.6 item 6) | Source.expiresAt |

If the pack is absent, step 2 offers a link to the pack's separate download page; the core works fully without it (BP §3.12). If the DRM flag is set by the pack or by `media` signals, the task is refused with "protected content cannot be downloaded" (BP §3.10).

### 8.5 Scheduled start under Android 15+ limits

| Step | Actor | Action | Persisted |
|---|---|---|---|
| 1 | User | Sets "start queue Q at 02:00, Wi-Fi only" | Schedule |
| 2 | `scheduler` | If `SCHEDULE_EXACT_ALARM` is granted (not automatic at target 33+): sets an exact alarm; otherwise an inexact window and the UI says "may start late" (BP §3.7) | Schedule.alarmState |
| 3 | `scheduler` | Also schedules a persisted regular job with the network constraint as a second path (T7 §1.3) | — |
| 4 | Alarm | Fires; the exact-alarm exemption allows starting an FGS from the background (BC V6) | — |
| 5 | `scheduler` | Checks network policy (Wi-Fi); starts FGS `dataSync`; asks the budget tracker how much of the 6 h / 24 h window remains | ExecutionRecord.fgsBudgetUsed |
| 6 | `engine-core` | Runs queue Q under the lease | — |
| 7 | System | Budget reached → `onTimeout` | — |
| 8 | `scheduler` → `engine-core` | Revokes the lease; engine checkpoints all segments (with block ledger and byte ledger) and stops within about one second (BP §3.7 rule 1); I/O is stopped by flags, never by thread interrupt (SR-1) | Segment.committedOffset |
| 9 | `app` | Posts "Continue downloads" notification. A tap makes the app visible, which resets the FGS timer and allows UIDT jobs (BC V3, V9) | — |
| 10 | Alternative | If the persisted job from step 3 runs first, it takes the lease instead; never both at once (AD7) | — |
| 11 | Force stop | If the user force-stopped the app (or the OEM treats swipe-away as force stop, S8), the alarm is gone (AD6); it is rebuilt on the next app start and the missed start is reported | EventLog |
| 12 | Reboot | No `dataSync` from boot (AD2). A persisted job may re-run (UNKNOWN, S6); otherwise a one-tap "Resume downloads" notification (BC C16) | — |

## 9. Essential safety items (Research_Standards §24)

Design-level controls only. Dedicated security research is DEFERRED (§25); this section holds the six items the application needs to work safely, and nothing else. Every control below is mapped to a §24 item and to its Phase 8 requirement (NFR-SAF-01 to -06, Non_Functional_Requirements §12). Controls that could not be mapped were removed in correction round 1 (§9.7).

### 9.0 Control-to-§24 map

| Control (where) | §24 item | Phase 8 requirement |
|---|---|---|
| Keystore-encrypted vault; redaction in logs and reports (§9.1; ADR-014) | Secure credential storage | NFR-SAF-01 |
| Cookies and credentials only to the expected Extractor Pack (certificate check on bind; §8.4 step 2; API §3.2) | Secure credential storage | NFR-SAF-01 |
| Plug-ins receive cookies only with per-site user consent (ADR-012) | Secure credential storage | NFR-SAF-01 |
| Platform trust store, no global bypass, per-download "allow this server once" with warning (R1a), https→http redirect not followed silently, no TLS 1.0/1.1 (§9.2) | Safe network connections | NFR-SAF-02 |
| Per-site certificate exception (R2, S-0102, FR-141): explicit opt-in that shows the SHA-256 fingerprint before storing; store of host + fingerprint in the browser process (ADR-008); listed and removable in Settings; a changed fingerprint shows the error again (§9.2; D-093 (1)) | Safe network connections | NFR-SAF-02 |
| HTTPS tracker announces use the same validation; no tracker-specific bypass (§9.2) | Safe network connections | NFR-SAF-02 |
| WebView: file and content access off; mixed content blocked (ADR-008) | Safe network connections; basic data protection | NFR-SAF-02 |
| Served API off by default, loopback by default, token mandatory, optional TLS in LAN mode (ADR-013) | Safe network connections | NFR-SAF-02 |
| Proxy honoured by every transport or the request is refused (ADR-019) | Safe network connections ("no silent bypass"); basic data protection | NFR-SAF-02, NFR-SAF-04 |
| Authentication methods table (§9.6) | Authentication compatibility | NFR-SAF-03 |
| App-private storage, minimum permissions, minimal exported components, visible confirmation before any start (§9.5; §8.1) | Basic data protection | NFR-SAF-04 |
| Length check, block ledger, hashes, `If-Range` with strong validators, `IS_PENDING` until verified (§9.4) | File integrity verification | NFR-SAF-05 |
| Updater: hash of the downloaded APK must match the manifest; the APK must carry the installed copy's signing key, checked by the updater before the installer (RTF-0006, D-085; ADR-015 item 3; D-093) | File integrity verification | NFR-SAF-05, NFR-COMP-06 |
| Extraction limits with default values and path containment (§9.3); one sanitiser with containment for all inbound names, P0 from R1a (§9.5; D-093 (2)) | Safe archive extraction | NFR-SAF-06 |

### 9.1 Credential storage

- Secrets (site passwords, proxy and FTP passwords, tokens, cookies kept for a site profile) are encrypted with AES-GCM under a key held in Android Keystore, hardware-backed where available (BP §3.5 notes; T7 §6.2). The vault uses Keystore directly, with no extra security library. Team 7 states that Jetpack Security was deprecated in 2025; that statement is UNVERIFIED (T7 §6.1, tagged [K]) and is not a reason for this choice (review F-14).
- The `Credential` table stores ciphertext and a key alias only (Database_Design §4.6). Secrets never appear in logs, event messages, diagnostic bundles or crash reports; the redaction step is in `diagnostics` (ADR-014).
- **Backup rule (single rule CR-1 (alignment decision OD-7) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export): credentials (passwords, tokens, cookies) never enter Android auto-backup or device-to-device transfer and never appear in plain text in any export; a user-initiated export includes them only when the user opts in ("include passwords") and sets an export password, which encrypts them (key derived from that password; restoring asks for it); restoring any other backup marks credentials "needs re-entry"; follows NFR-SAF-01, review F-16):** the Keystore key never leaves the device. User-initiated exports are FR-258 and FR-265 (backup), FR-262 (settings and profile export), FR-271 (vault import/export) and FR-356 (cloud backup); each secret in an opted-in export is re-encrypted under the key derived from the export password.
- Keys bound to biometrics are invalidated when biometrics change (T7 §6.4); downloads never depend on such keys; only the optional private vault does.
- Target 37 caps Keystore at 50,000 keys per app (T7 §6.1): one key per purpose, never one per credential.

### 9.2 TLS validation

- Platform trust store with Network Security Config. User-added CAs are not trusted by default (T7 §3.3 item 9); a user-chosen custom CA or client certificate is a per-site setting (FR-273).
- Certificate validation is always on. There is no global "ignore certificate errors" switch. **Single certificate rule (Board ruling D-093 (1), 2026-11-19; the same rule is in NFR-SAF-02, FR-034, FR-273, FR-141, TC-00669 and TC-01138):**
  - **R1a:** only a per-download "allow this server once", with a warning naming the problem; it covers that one download, is recorded on the Source row and shown in the details screen, and stores nothing per site (TC-00573).
  - **R2:** the per-site exception S-0102 (FR-141) arrives as an explicit opt-in, separate from "allow once". Before storing, the dialog shows the certificate's SHA-256 fingerprint. The exception is bound to host and fingerprint, listed in Settings with host, fingerprint and date, and removable; a different fingerprint or another host shows the error again (TC-01138, TC-01021). The store lives in the browser process (ADR-008) and is read by the engine for the same host.
  - UA-4 report TL-2 describes only the R1a form; it is read together with this rule (the report belongs to UA-4 and was not edited here).
- Cleartext http is allowed for downloads (many mirrors are http) but warned; a redirect from https to http is not followed silently: the task stops in NEEDS_USER (NFR-SAF-02 "never as a silent downgrade").
- TLS 1.0/1.1 are not available at target 35 (AD14) and are never enabled by the app; TC-00573 (rig) and TC-01139 (device ClientHello capture) check it. Certificate Transparency becomes default at target 37 (BC V17); compatibility is checked before moving target.
- HTTPS trackers (torrent, R1b) are validated with the same rules; there is no tracker-specific bypass (TC-01140).

### 9.3 Archive extraction safety

- Extraction runs in `:media`, into a new empty app-private directory, then moved to the destination (T7 §6.1, Google zip path traversal guidance).
- Every entry's canonical path must stay inside that directory. Entries with `..`, a leading `/`, a drive letter or a symbolic link that points outside are refused. The Android 14 `ZipFile` check is never cleared (BC V26).
- Limits, all configurable, with these **default values (set in Phase 10 by Board ruling D-093 (2), 2026-11-19; design defaults, not measured; Team Q to confirm or change them in its archive paper, BD-06 F-11)**. Exceeding a limit stops extraction, deletes the partial output and names the limit; the user may raise a limit for one archive after a warning. Fixtures AX-01…AX-14: Testing_QA_Plan §6.5.1.

| Limit | Default | Applies to | Basis |
|---|---|---|---|
| Total expanded size | 8 GiB per archive (all levels together), and never more than free space minus the margin below | Whole extraction | Project default: large media and game archives exceed the 1 GB example of SonarSource rule RSPEC-5042, so the cap is higher and the free-space check is the main guard |
| Compression ratio (expanded ÷ compressed) | 100 : 1, for the whole archive and for any single entry, checked as soon as the expanded output passes 64 MiB | Whole archive and each entry | Project default; RSPEC-5042 example uses 10 : 1, which ordinary text archives exceed; the 64 MiB floor lets small, highly compressible archives pass |
| Entry count | 10,000 entries | Whole extraction | RSPEC-5042 example value (THRESHOLD_ENTRIES 10000), read 2026-11-19 |
| Nesting depth (archive inside archive) | 0 by default: inner archives are kept as files, not expanded (RSPEC-5042 advises against recursive expansion). With deep extraction on (FR-175, P2, R3): at most 3 levels, the limits above counted across all levels | Recursive extraction | RSPEC-5042 recommended practice; level 3 is a project default |
| Directory depth | 32 path components below the target; each component ≤ 255 bytes (NFR-STO-03) | Each entry path | Project default |
| Free-space margin | Expanded size must fit in free space minus the larger of 512 MiB and 5% of the volume, checked before extraction and again during it | Target volume | Project default (NFR-STO-01 free-space rule) |
- Entry names go through the same sanitiser as download names (§9.5).

### 9.4 File integrity

- Length check at completion for every task.
- Block ledger (N-004, FR-318): a checksum per block, committed with the offsets; checked after every restart for the last committed blocks and on demand for the whole file (§13.2).
- Hash verification where a hash is known: from Metalink, from the user (pasted), from a published checksum file on the same page, or from the Extractor Pack metadata. Algorithms: MD5, SHA-1, SHA-256 at least (ADM and 1DM offer MD5 and SHA-256: `onedm_android_apk.md` line 2312; T1 §2A checksum algorithms).
- Resume is validated by `If-Range` with strong validators only, on every ranged request (§8.2 validator rules).
- Torrent integrity is libtorrent's piece hashing.
- MediaStore entries stay `IS_PENDING` until verification passes, so other apps never see a partial file.

### 9.5 Data protection (and the single filename sanitiser)

- Database, settings, journal, cookies and browser data live in app-private storage. Only finished files go to shared storage.
- Minimum permissions (T7 §6.3 item 1). Baseline: `INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS`, FGS type permissions, `RUN_USER_INITIATED_JOBS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`. Asked in context only: all-files access, exact alarms, battery exemption, `CHANGE_NETWORK_STATE`, `REQUEST_INSTALL_PACKAGES`, `ACCESS_LOCAL_NETWORK` (target 37). Never: SMS, contacts, location, accessibility, device admin, notification listener (Play Protect blocks some of these for sideloaded installs, BC V37, M8).
- Exported components are the minimum set (API §4.1). Each exported entry only parses and shows a confirmation; no silent start except a trusted-caller rule the user enabled explicitly (NFR-SAF-04). `PendingIntent`s are immutable. Shares use explicit `FLAG_GRANT_READ_URI_PERMISSION` (implicit grants removed in Android 18, BC V16).
- **One sanitiser for every inbound name** (NFR-SAF-06; also needed for FAT32/exFAT name legality, ADR-006): `Content-Disposition`, URL path, redirect targets, intent file-name extras, torrent file lists, Metalink names, archive entries, output templates, names from other apps' providers. **Containment is a P0 R1a requirement (Board ruling D-093 (2); FR-246 [C-0283]; release blocker TC-01147, then TC-01148 for torrent lists in R1b and TC-01149 for Metalink in R3).** Reserved device names (CON, NUL, AUX, COM1…, LPT1…) are renamed. It strips separators, `..`, control characters and bidi-override characters (NFR-SAF-06 test set includes "Unicode and RTL-override names"), reserved names, trailing dots and spaces; caps length at 255 bytes; resolves the canonical path and confirms containment; renames on collision.
- No device identifiers anywhere; diagnostics are local unless the user sends them (ADR-014).

### 9.6 Authentication compatibility

| Method | Where handled | Notes |
|---|---|---|
| HTTP Basic and Digest | `protocol-http` authenticator | Credential from vault, scoped by host or URL prefix |
| Cookies | Per task, from the browser (with consent), the share intent (`extra_cookies`, ADM `Cookie` header), or a site profile | Never sent to a different host after redirect unless the cookie domain matches |
| Bearer / custom headers | Per task or site profile | `Authorization` header accepted from the automation intent (ADM reads it, T1 A517) |
| Referer and User-Agent | Per task or site profile | Many hosts require them (1DM extras `extra_referer`, `extra_useragent`) |
| FTP user/password, SFTP password and key | `protocol-ftp`, `protocol-sftp` | Keys stored in the vault |
| Proxy authentication (HTTP, SOCKS5) | `net` (ADR-019) | SOCKS5 user/password: our own socket-level handshake in `net`. OkHttp's own SOCKS5-auth path is untested (no OkHttp code ran; T7 line 250 tags it [K]/[U]). On the VM, `HttpURLConnection` with SOCKS5 auth moved 4 parallel ranges through the proxy (4 authenticated connections, SHA-256 match) and a wrong password was refused (S16 RESULT "SOCKS5") |
| OAuth device-code / PKCE (debrid, cloud) | `hosters` with AppAuth-Android | Outside Wave 1 depth |
| Signed, expiring URLs | Source.expiresAt + re-capture from page or pack `refresh` | §8.4 step 9 |

### 9.7 Removed in correction round 1 (review F-8; sponsor brief: security DEFERRED, payment OUT OF CURRENT SCOPE)

These items had been restored from build-plan sections the sponsor excluded (`/home/claude/research/build_plan.md` §7.5 and §9.3, removed from the out/ copy at the client's request) or go beyond what a §24 item needs. They are removed from every Phase 9 document. None is lost: each stays listed here so the sponsor can reinstate it (§25 rules: reinstating needs the sponsor's instruction). The project manager is asked to carry this list into `Author_Decisions_for_Approval.md` (not written by AR, to avoid editing another owner's file).

| # | Removed item | Where it was | Origin | Reason | What remains |
|---|---|---|---|---|---|
| 1 | Safe Browsing switched on as a WebView security policy | ADR-008 Decision | Full build plan §7.5 | Malicious-URL protection is DEFERRED (§25) | Nothing at architecture level. Note: FR-115 (P1, R2) contains a baseline row "Save-Data header and Safe Browsing toggle"; whether that row is in scope under §25 is a Phase 8 / sponsor question (§14 OD-3) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 1; the alternative is to reinstate it) |
| 2 | "No `addJavascriptInterface` on arbitrary origins" WebView rule | ADR-008 | Full build plan §7.5 | WebView hardening beyond NFR-SAF-02, which names only file access off and mixed content blocked | File and content access off; mixed content blocked (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 2; the alternative is to reinstate it) |
| 3 | Plug-in broker with declared host allow-list, capability grants and call logging; "malicious plug-in" risk handling | ADR-012; §6; PEP §3 | BP §3.12; review F-8 | Sandboxing is DEFERRED (§25); FP defers B-0671 "Sandboxed plugin marketplace" | Basic isolation: `:sandbox` `isolatedProcess`, fetches done by the main process (for proxy and rate limits), per-call time and memory limits for stability (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 3; the alternative is to reinstate it) |
| 4 | Signed plug-in repository; offline-key-signed post-install updates of plug-ins and of the pack's Python files (BP §3.12 rules) | ADR-012; ADR-009 rule 7; ADR-010 update policy; ADR-015 consequences | BP §3.12, §9.1 | Supply-chain security is DEFERRED (§25) | Platform rule AD9 (dynamically loaded code read-only) as compliance (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 4; the alternative is to reinstate it) |
| 5 | Update manifest signed with an offline key, two pinned public keys, key rotation | ADR-015 | BP §9.1 "other keys" row; full build plan §9.3 | Supply-chain security is DEFERRED (§25) | TLS (NFR-SAF-02) and APK hash match (NFR-SAF-05); user confirms each install; the platform requires an update to carry the installed app's signing certificate [K: platform behaviour, not re-read] (§14 OD-4) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 5; the alternative is to reinstate it) |
| 6 | Certificate pinning of our update and manifest endpoints | §9.2 | Full build plan §7.5 | Beyond NFR-SAF-02 | Platform trust store (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 6; the alternative is to reinstate it) |
| 7 | Separate LAN "add-only" RPC token (SABnzbd pattern); failed-token back-off per client; POLICY_BLOCKED and abuse RATE_LIMITED errors | ADR-013; API §5.1, §5.3 | Full build plan §7.5 | Hardening beyond NFR-SAF-02 (off by default, authenticated, LAN-bound) | Off by default, loopback default, mandatory token, optional TLS (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 7; the alternative is to reinstate it) |
| 8 | "Intent-spoofing" framing of input checks; citations of the full build plan §7.5 for intent validation, downgrade and sanitiser | §8.1, §9.2, §9.5 | Full build plan §7.5 | Threat-model content (§25) | The same checks stay only where a §24 item or a functional requirement needs them (NFR-SAF-02, -04, -06; FR-024; API §4.5) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 8; the alternative is to reinstate it) |
| 9 | `Entitlement` (licence keys) module (BP §3.2 no. 19 slot) and `entitlement` entity | §4 intro; Database_Design §3 | BP §3.2 | Payment is OUT OF CURRENT SCOPE (§25) | Nothing. The purchase part of ADM-0492 (in FR-270) has no module (§13) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 9; the alternative is to reinstate it) |
| 10 | ADR-015 option D wording "needs a security decision (full build plan §9.3 item 7)" | ADR-015 | Full build plan §9.3 | Excluded source | Option D kept as an option, rejected on reach and need for root/Shizuku (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 10; the alternative is to reinstate it) |
| 11 | "Only on this network" torrent binding cited to the full build plan §7.5 | ADR-007 | Full build plan §7.5 | Excluded source | Kept as a network rule (A3/A4 FRs), cited to the requirements instead (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping item 11; the alternative is to reinstate it) |

## 10. Spike evidence used

The spikes in `/home/claude/project/SPIKES/` are throwaway JVM measurements on a Linux VM (2 vCPU Xeon 2.1 GHz, 8 GB RAM, ext4, OpenJDK 21.0.13, localhost), not on Android (D-076 (c); whether the spikes fit the letter of D-076 (c) is a question for the sponsor, review F-12). All seven RESULT.md files and SUMMARY.md were filed between 10:28 and 10:40 and are used below. **No OkHttp code ran in any spike**: Maven Central was refused by the workspace proxy (HTTP 403), so the JDK `HttpClient` and `HttpURLConnection` were used (S2 RESULT "Setup"; SUMMARY.md). OkHttp behaviour is therefore untested; ADR-002 lists the tests it needs.

### 10.1 Verdicts and their effect

| Spike | Filed verdict | Key measured result (VM) | Effect on this design | ADR status line |
|---|---|---|---|---|
| S2 resume and journal | INCONCLUSIVE (partial PASS) | 1,306 `kill -9` across 55 downloads of 1 MiB–2 GiB: 55/55 SHA-256 identical, 7 with content change mid-download; negative controls caught (journal-ahead 6 of 7; no `If-Range` 1 of 2); re-download per kill median 0.80 s, p90 1.80 s of transfer; 2 s checkpoint had no measurable cost (median 311.7 MB/s vs 277.6 MB/s with no checkpoint, ±15 % noise). 50 power cuts NOT RUN (a VM cannot cut power) | Order write → fdatasync → journal and 2 s cadence kept; defects 1–6 become engine requirements (§10.3) | ADR-004: S2 INCONCLUSIVE pending device power cuts |
| S16 segmentation, HTTP/2, SOCKS5 | INCONCLUSIVE (OkHttp and packet capture not available) | Dynamic 8 connections 7.15 s vs fixed 26.44 s when connection speeds differ (V); dynamic 1.2 % (4) and 6.5 % (8) slower when equal (U); HTTP/2 shared client 1 TCP connection 3.85 MB/s, client per segment 5 connections 13.08 MB/s, HTTP/1.1 4 connections 15.09 MB/s (different server); JDK `HttpClient` silently bypassed a SOCKS proxy; `HttpURLConnection` SOCKS5 with auth worked | Dynamic splitting kept with a split-cost rule; HTTP/2-only origins get a pool per segment instead of one connection; proxy resolver and fail-closed rule (ADR-019) | ADR-002, ADR-003: S16 INCONCLUSIVE |
| X2 journal write cost | PASS (VM) | WAL FULL, 8 × 32 segments: p95 0.532 ms, 12,328 B per checkpoint (22.2 MB/h at 2 s); WAL NORMAL 0.131 ms; rollback journal 1.473 ms, 32,768 B | SQLite WAL kept; tick transaction uses `synchronous=FULL` because it now carries the byte ledger and block hashes (ADR-004, Database_Design §7.1) | ADR-004: X2 PASS (VM) |
| X3 pre-allocation | INCONCLUSIVE for phones | 4 GiB: sparse 0.001 s (reserves nothing), fallocate 0.009 s, zero-fill 6.195 s; 32 writers: sparse up to 65 extents vs 18 fallocated | Pre-allocate where the back-end allows; sparse plus free-space margin otherwise; never zero-fill | ADR-006: X3 INCONCLUSIVE for phones |
| X4 rate limiter | PASS at 0.1 s burst, FAIL at 1 s burst | Global 40.00 ± 0.02 MB/s; max-min fair shares; with a 1 s burst D1 ran at 27.35 MB/s for 8 s, 9.4 % over its 25 MB/s cap | Burst per node set to 0.1 s of the node's rate (ADR-017) | ADR-017: rule set from X4 |
| X5 captive portal | PASS (simulated HTML-200 portal only) | 22 injected login pages over 10 downloads, 10/10 files intact | Portal classification before validator logic (§8.2 step 3) | — (System_Architecture §8.2; API §2.1) |
| X6 multi-mirror | PASS (own criterion) | 64 MiB, slow mirror first: first-only 12.82 s, round-robin 6.89 s, adaptive 6.29 s; flaky mirror share 21 % → 8 % | Adaptive mirror scheduler with demotion; learn per-connection versus per-host limits (FR-015, R2) | ADR-002 (mirror note) |

### 10.2 What the spikes do not show

- Nothing about phones: flash fsync latency, FUSE/SAF write cost, Doze, OEM killers, memory limiter (DEVICE_SPIKE_REQUESTS.md).
- Nothing about OkHttp, Cronet or libtorrent behaviour.
- No real network: no loss, no real RTT (netem unavailable, S16 Limits).
- No real power cut (S2).

### 10.3 Engine requirements from spike defects

Each defect the spikes exposed (SUMMARY.md "Defects", S2 RESULT defect table, X4, X5, X6) now has a home.

| ID | Requirement | Source | Home |
|---|---|---|---|
| SR-1 | Never cancel file I/O by thread interrupt; stop transfers with flags and by closing network streams. (An interrupt inside a write or sync closes the shared file channel for every thread.) | SUMMARY defect 1; S2 defect 1 (4 of 15 cost-round runs crashed) | ADR-004 Decision 7; `engine-core` "must not" (§4) |
| SR-2 | A `Content-Range` total that differs from the stored length triggers the length-change rule (re-probe; changed → NEEDS_USER; unchanged → bounded retries) — never an endless retry | SUMMARY defect 2; S2 defect 2 | §8.2 classification row 4; API §2.1 |
| SR-3 | Minimum-speed watchdog per connection (speed floor over a window), in addition to a silence timeout | SUMMARY defect 3; S2 defect 3 (slow-loris: 41 s instead of ~6 s) | API §2.1 watchdog; §8.2 step 8 |
| SR-4 | Every transport has a body read timeout so a blocked read always returns; the watchdog can also close the stream from another thread | SUMMARY defect 4; S2 defect 4 (JDK client: request timeout covers headers only) | API §2.1; ADR-002 test OT-4 |
| SR-5 | The probe streams and stops after headers; no response body is ever buffered whole | SUMMARY defect 5; S2 defect 5 | §8.2 step 1; API §2.1 probe |
| SR-6 | `If-Range` with a strong validator on every ranged request; without a validator, the no-validator rule applies | SUMMARY defect 6; S2 negative control (no `If-Range`: 1 of 2 files mixed versions) | §8.2 validator rules; ADR-004 Decision 4 |
| SR-7 | No transport may bypass a configured proxy; refuse instead; a proxy-conformance test counts connections at the proxy for every transport | SUMMARY defect 7; S16 SOCKS T1 | ADR-019; PEP RT-1 |
| SR-8 | Classify captive-portal HTML before any ETag / `If-Range` logic | X5 verdict | §8.2 step 3 row 2 |
| SR-9 | Rate-limiter burst per node ≈ 0.1 s of the node's rate; idle nodes do not accumulate more | X4 FAIL at 1 s | ADR-017 |
| SR-10 | Segments never share one HTTP/2 client: HTTP/1.1 per segment, or a connection pool per segment for HTTP/2-only origins | S16 HTTP/2 table | ADR-003 |
| SR-11 | Split only above the minimum segment size (1 MiB initial) and only when the segment's remaining time exceeds about 2 × RTT plus connection set-up | S16 "What it means" point 3 | ADR-003 |
| SR-12 | Test harness: the crash-model check covers every journal write, including the first one at download start | S2 defect 6 | PEP §4.3 |
| SR-13 | Mirror scheduler learns whether a mirror limits per connection or per host; per-mirror validators before mixing mirrors | X6 points 2 and 4 | ADR-002 (mirrors); FR-015 (R2) |
| SR-14 | Pre-allocate where possible; sparse files reserve nothing, so free-space checks need a margin | X3 | ADR-006 |

## 11. Architecture Decision Records — index and Phase 9 exit coverage

Research_Standards §27, Phase 9 exit: "Alternatives, trade-offs and risks documented for every major decision."

| ADR | Decision | Options compared | Trade-offs | Risks | Evidence cited | Spike or test status (correction round 1) |
|---|---|---|---|---|---|---|
| ADR-001 | Pure Kotlin/JVM core, Android first | 4 | Yes | Yes | Yes | — |
| ADR-002 | Own segmentation engine on OkHttp 5 | 4 | Yes | Yes | Yes | S16 INCONCLUSIVE; OkHttp untested (tests OT-1 to OT-6 added; R0 exit). Round 3: libcurl "feasible, rejected for cost" (C-12); library-unavailable fallback |
| ADR-003 | HTTP/1.1 per segment; pool per segment for HTTP/2-only origins | 4 | Yes | Yes | Yes | S16 INCONCLUSIVE (JDK only). Round 3: aria2 defaults corrected (1 per server, min split 20M; manual 1.37.0; DSK-008 C3) |
| ADR-004 | Progress journal: write → fdatasync → commit, 2 s, WAL; block ledger; byte ledger in the tick | 4 | Yes | Yes | Yes | S2 INCONCLUSIVE (kill half PASS, power cuts not run); X2 PASS (VM) |
| ADR-005 | Execution host per Android version and trigger | 5 | Yes | Yes | Yes | Device spikes S6–S8 pending; gate of the R1a freeze. Round 3: competitors' `specialUse` practice and "UIDT unproven in the market" risk (C-13) |
| ADR-006 | Storage back-ends: MediaStore, SAF, all-files | 4 | Yes | Yes | Yes | X3 INCONCLUSIVE for phones; S1, S19 pending |
| ADR-007 | libtorrent through jlibtorrent (libtorrent4j as fallback), 2.0 line | 4 | Yes | Yes | Yes | S3 pending (R1b freeze); library-unavailable fallback |
| ADR-008 | WebView browser behind `BrowserEngine` | 3 | Yes | Yes | Yes | S5 pending |
| ADR-009 | GPL Extractor Pack as separate APK over IPC | 4 | Yes | Yes | Yes | S12, counsel pending (R4 entry). Round 3: no registration (D-077) |
| ADR-010 | yt-dlp runtime in the pack | 4 | Yes | Yes | Yes | S4 pending (R4 entry); library-unavailable fallback |
| ADR-011 | Media3 first; own LGPL FFmpeg build, optional | 4 | Yes | Yes | Yes | S11 pending (R1b freeze); library-unavailable fallback |
| ADR-012 | Plug-in tiers; JS plug-ins in QuickJS-NG in a basic `isolatedProcess` | 4 | Yes | Yes | Yes | Scope reduced (§9.7 items 3, 4) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced the plug-in broker and signed plug-in repository) |
| ADR-013 | Local remote-control API, aria2-compatible JSON-RPC | 4 | Yes | Yes | Yes | Scope reduced (§9.7 item 7) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced the LAN "add-only" token and failed-token back-off) |
| ADR-014 | Crash reporting without telemetry | 4 | Yes | Yes | Yes | — |
| ADR-015 | Self-updater: manifest over TLS, hash check, `PackageInstaller` | 4 | Yes | Yes | Yes | S15 pending (R1a exit, incl. refused update of an unverified app); round 3: D-077 and refused-update fallback (item 9); scope reduced (§9.7 item 5) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a manifest signed with an offline key and pinned keys) |
| ADR-016 | Process model and single-writer database | 3 | Yes | Yes | Yes | S17 pending |
| ADR-017 | Hierarchical token-bucket rate limiter shared with torrent; 0.1 s burst | 3 | Yes | Yes | Yes | X4: PASS at 0.1 s, FAIL at 1 s |
| **ADR-018** | Ad-block engine: hosts matcher in R1, adblock-rust filter engine from R2 (new, review F-13) | 4 | Yes | Yes | Yes | No spike; S5 capture test touches it |
| **ADR-019** | Proxy stack: one resolver for every transport, own SOCKS5 handshake, fail closed (new, review F-13) | 4 | Yes | Yes | Yes | S16 SOCKS evidence (JDK); OkHttp untested; library-unavailable fallback (fail closed) |

Coverage: 19 of 19 recorded major decisions have alternatives, trade-offs, risks and evidence. Decisions still without an ADR, scheduled for the full-baseline re-run or the release that needs them: DI framework (Koin versus Hilt) — before Phase 11 starts; archive library (libarchive-android versus 7-Zip-JBinding) — before R3 (FR-168 is R3); FTP/SFTP/SMB library confirmation — before R2 (FR-026); multi-network bonding — before R2 (FR-036); `hosters` and cloud — before R3/R4; Conscrypt (own TLS stack for old Android, FR-039; needs a measured need first, Authentication_Encryption A-4) — before R2; AppAuth-Android (OAuth sign-in) — before R4 (Implementation_Dependencies ID-2).

## 12. Main architectural risks

| # | Risk | Likelihood / impact (judgement) | Mitigation | Settled by |
|---|---|---|---|---|
| AR-R1 | UIDT quota interaction on Android 16+ and OEM behaviour undocumented | Medium / High | Host abstraction; FGS fallback per OEM | S6 (device) |
| AR-R2 | Lawyer rejects GPL separation | Medium / Medium | Same IPC contract; permissive pack (Chaquopy + yt-dlp source + QuickJS-NG + LGPL FFmpeg) | S12, counsel |
| AR-R3 | Journal cost on cheap flash exceeds budget (now with `synchronous=FULL`, block hashes and ledger rows in the tick) | Medium / Medium | Adaptive checkpoint interval; batch transaction; NORMAL sync as fallback | S2 device part (fsync p95 on eMMC) |
| AR-R4 | SAF random-write cost too high on SD/OTG | Medium / Medium | Temporary internal segments, then join | S1 |
| AR-R5 | Memory limiter kills main process under torrent + many segments | Low–Medium / High | Process split; buffer caps | S17 |
| AR-R6 | Silent proxy bypass in a transport (observed for JDK HttpClient on the VM) | Medium / High for privacy | One `ProxyResolver`; fail closed; RT-1 at the proxy for every transport | RT-1; ADR-019 |
| AR-R7 | **Unverified developer (D-077, accepted risk):** from 30 Sep 2026 in the first countries and globally in 2027, new installs of our core and Extractor Pack are blocked on certified devices except through the advanced flow or ADB; updates may fail when the flow is off; signing-key loss would also block any later registration | High (dated by Google) / High for reach | Keys frozen and backed up (S13 key custody only, no registration); refused-update fallback (ADR-015 item 9); advanced-flow and ADB help; free limited distribution (≤ 20 devices) for testers if the sponsor rules it compatible; dated revisit of D-077 (Release_Strategy RS-D3) | Sponsor revisit of D-077; S15 refused-update case |
| AR-R8 | OkHttp behaves differently from the JDK clients used in the spikes (connection pooling across segments, SOCKS5 auth, read timeout) | Medium / High | Tests OT-1 to OT-6 (ADR-002) before Phase 11 code freezes the transport; transport behind an interface | OT tests on JVM and device (S16 device request) |
| AR-R9 | Byte accounting cannot be exact after a hard kill (bytes received after the last tick are lost); requirements now ask for bounded accounting (OD-1 resolved overnight, `PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-1, approved by sponsor ruling D-078; it replaced "exact" byte accounting) | Certain / Medium | Ledger in the tick transaction; bounded loss; optional reconciliation with platform counters | §13.3; OD-1 |
| AR-R11 | UIDT path unproven in the market: FDM and 1DM+ (static reading) run their engines in `specialUse` FGS processes; none uses UIDT (C-13) | Medium / High | FGS fallback per OEM; opt-in `specialUse` mode; S6 before the R1a freeze | S6, S7 |
| AR-R12 | A chosen library is unavailable or fails its test (OkHttp 5, jlibtorrent/libtorrent4j, Chaquopy/youtubedl-android, own FFmpeg build) (RT-OBJ-014) | Medium / Medium | "Library unavailable" fallback row in ADR-002, -007, -010, -011, -019; each test is a gate of the release that needs it (Development_Roadmap §4.0) | OT-1…OT-6, S3, S4, S11 |
| AR-R10 | Speed floor aborts legitimate very slow links | Medium / Medium | Floor applies per connection; when all connections are below it, the task drops to one connection and the trickle profile (N-006) instead of aborting | RT-8 on device with shaped links |

## 13. Requirements trace (review F-6)

### 13.1 Functional requirements → modules

Source: `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` §5–§6 (FR-001 to FR-384 after Phase 8 correction round 3; trace re-run in the sync pass, 2026-11-18 evening; earlier runs: FR-001 to FR-381 by the alignment team). Columns: category code (A1 … C9; NEW = new categories FR-305 to FR-312; INN = innovations), FR title, priority, release split as given in the FR, module(s), main entities (Database_Design), deciding ADR or section. "Architecture deferred" means the FR is scheduled for R4, R5, R5+ or is P4 unscheduled, or belongs to `hosters`/`sync` (outside Wave 1 depth); it is designed when its release is planned. Where an FR spans releases (review F-19), the module shown serves all its rows unless the row says otherwise.

Coverage (re-run after Board ruling D-091 (2026-11-18), FR-001 to FR-387, Python): 387 numbers, 383 active (FR-211, FR-277, FR-297, FR-304 emptied by Phase 8: no prioritised row; lines kept with priority "—"). With a designed home: 316 (87 of 87 P0, 192 of 201 P1, 28 of 34 P2, 9 of 38 P3, 0 of 23 P4). Architecture deferred: 67 (P1: FR-066, FR-069, FR-070, FR-186, FR-187, FR-310, FR-356, FR-357, FR-358; P2: FR-071, FR-188, FR-308, FR-311, FR-359, FR-371; P3: 29; P4: 23). All 93 FRs with R1a or R1b rows have a home (93 of 93). D-091: release labels re-read for every FR (75 lines changed since the sync pass, including the D-088 and D-091 moves: FR-062 lost ODM-0859, FR-063 gained it, FR-141 gained S-0102, FR-158 holds S-0014 and S-0021 for legal review, FR-021/101/175/279/290 gained S-0103/S-0104/S-0101/S-0100/S-0105); new rows FR-385 (OPDS catalogue client, R4) → `capture`, `protocol-http`; FR-386 (SBOM and licence texts, R3) → release engineering, About screen; FR-387 (application instance name, P4) architecture deferred; FR-211 emptied by D-088. Earlier run: Coverage (re-run in the sync pass after Phase 8 correction round 3, FR-001 to FR-384, Python): 384 numbers, 381 active (FR-277, FR-297, FR-304 emptied by Phase 8: no prioritised row; lines kept with priority "—"). With a designed home: 315 (87 of 87 P0, 192 of 201 P1, 27 of 33 P2, 9 of 38 P3, 0 of 22 P4). Architecture deferred: 66 (P1: FR-066, FR-069, FR-070, FR-186, FR-187, FR-310, FR-356, FR-357, FR-358; P2: FR-071, FR-188, FR-308, FR-311, FR-359, FR-371; P3: 29; P4: 22). FR-324 (N-111) is P1 in R2 after GIP C-2 was applied in the narrow form of D-083 (1) and now has a home (`updater`, ADR-015). All 93 FRs with R1a or R1b rows have a home (93 of 93). Release and priority are taken from the current FR file (213 FRs changed release label, mainly R1 → R1a/R1b and rows held under D-079). New FRs: FR-382 (N-022 waste meter, R2) → `engine-core` byte accounting, §13.3; FR-383 (N-107 delta self-update, R3) → `updater`, ADR-015; FR-384 (HLS/DASH, R1b, split from FR-023) → `protocol-http`, `media`, `pipeline`, ADR-002, ADR-011. FR-380 (N-101 thermal back-off) moved R5 → R2 by GIP C-6 and now has a home (`engine-core`, `scheduler`, ADR-005). FR-319, FR-327, FR-328 are now P1 (GIP C-1) with unchanged homes. Rows held under D-079 keep their FR's module; they are not built until DT-002 confirms them. FRs split by release (FR-349 to FR-384) inherit the module of the FR they were split from, except R5/R5+ parts, which are architecture deferred. FR-070 and its split parts FR-357 (R2) and FR-358 (R4) are architecture deferred: `hosters`/`sync` is outside Wave 1 depth (`PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-8, approved by sponsor ruling D-078). *Earlier text (correction round 1): 313 of 381 with a home; 92 FRs with R1 rows.*

| FR | Cat. | Title | P | Release | Module(s) | Main entities | ADR / section |
|---|---|---|---|---|---|---|---|
| FR-001 | A1 | Segmentation | P0 | R1a (6) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-002 | A1 | Connections | P0 | R1a (4) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-003 | A1 | Retry | P0 | R1a (3) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-004 | A1 | Integrity | P0 | R1a (3) | `engine-core` (VERIFYING), `pipeline` (HASH) | task.expectedHash, hashState | §9.4; ADR-004 |
| FR-005 | A1 | Error handling | P0 | R1a (3) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-006 | A1 | Other P0 features of this category | P0 | R1a (13) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-007 | A1 | Segmentation | P1 | R2 (10) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-008 | A1 | Connections | P1 | R2 (6); not scheduled until legal review (1: A-0034) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-009 | A1 | Resume | P1 | R2 (7); held pending DT-002 (D-079) (1) | `engine-core` (resume validator, response classifier) | segment, source.validator* | ADR-004; §8.2 |
| FR-010 | A1 | Retry | P1 | R2 (9) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-011 | A1 | Timeouts | P1 | R2 (3) | `engine-core` (stall watchdog), `protocol-http` | — | API §2.1 STALL; §10.3 |
| FR-012 | A1 | Buffers and I/O | P1 | R2 (4) | `engine-core`, `storage` | — | PEP §3; ADR-004 |
| FR-013 | A1 | Allocation | P1 | R2 (3) | `storage` | task.writeStrategy | ADR-006 |
| FR-014 | A1 | Integrity | P1 | R2 (5) | `engine-core` (VERIFYING), `pipeline` (HASH) | task.expectedHash, hashState | §9.4; ADR-004 |
| FR-015 | A1 | Mirrors | P1 | R2 (5) | `engine-core` (mirror scheduler) | source.mirrorRank, failureCount | ADR-002; §10 (X6) |
| FR-016 | A1 | Speed limiting | P1 | R2 (4) | `engine-core` (rate limiter) | task.speedLimit, queue.speedLimit | ADR-017 |
| FR-017 | A1 | Quotas | P1 | R2 (3) | `engine-core`, `rules` | data_ledger, data_budget | §13.3 |
| FR-018 | A1 | Error handling | P1 | R2 (6) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-019 | A1 | Link refresh | P1 | R2 (2) | `engine-core`, `plugin-host` | source.expiresAt, task.sourcePageUrl | ADR-009; §8.4 |
| FR-020 | A1 | Other P1 features of this category | P1 | R2 (12); held pending DT-002 (D-079) (5) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-021 | A1 | Grouped P2 requirements | P2 | R3 (40) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-022 | A1 | Grouped P4 requirements | P4 | Unscheduled (2) | `engine-core`, `protocol-http`, `storage` (P4, unscheduled; not designed) | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-023 | A2 | HTTP family | P0 | R1a (1) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-024 | A2 | Other P0 features of this category | P0 | R1a (1) | `capture`, `storage` (local-source copy) | source | API §4.5 |
| FR-025 | A2 | HTTP family | P1 | R2 (4) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-026 | A2 | FTP family | P1 | R2 (6) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-027 | A2 | Metalink | P1 | R3 (8) | `capture` (parse), `engine-core` (mirrors) | source | ADR-002; API §5.2 |
| FR-028 | A2 | Other P1 features of this category | P1 | R3 (3) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-029 | A2 | Grouped P2 requirements | P2 | R3 (30) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-030 | A2 | Grouped P4 requirements | P4 | Unscheduled (13) | `protocol-http`, `protocol-ftp/sftp/smb` (P4, unscheduled; not designed) | source | ADR-002 |
| FR-031 | A3 | Wi-Fi and mobile rules | P0 | R1a (5) | `net`, `scheduler` (job network constraint) | task.networkPolicy | ADR-005 |
| FR-032 | A3 | Proxy | P0 | R1a (3) | `net` (proxy stack) | proxy, credential (PROXY) | ADR-019 |
| FR-033 | A3 | User-Agent | P0 | R1a (4) | `protocol-http` | site_profile.userAgent | ADR-002 |
| FR-034 | A3 | Other P0 features of this category | P0 | R1a (4) | `protocol-http`, `safety` (TLS policy) | source.headersRef, credential | §9.2, §9.6 |
| FR-035 | A3 | Wi-Fi and mobile rules | P1 | R2 (5) | `net`, `scheduler` | task.networkPolicy | ADR-005 |
| FR-036 | A3 | Multi-network | P1 | R2 (7) | `net`, `engine-core` | segment.networkTag | ADR-002 |
| FR-037 | A3 | Proxy | P1 | R2 (10); held pending DT-002 (D-079) (3) | `net` (proxy stack) | proxy, credential (PROXY) | ADR-019 |
| FR-038 | A3 | DNS | P1 | R2 (6) | `net` | — | ADR-002 |
| FR-039 | A3 | TLS | P1 | R2 (2) | `protocol-http`, `safety` (TLS policy) | source.tlsOverride | §9.2 |
| FR-040 | A3 | Cookies | P1 | R2 (3) | `protocol-http`, `safety` (vault) | credential (COOKIE_SET) | §9.6 |
| FR-041 | A3 | Authentication | P1 | R2 (10) | `protocol-http`, `safety` (vault) | credential | §9.6 |
| FR-042 | A3 | Data usage limit | P1 | held pending DT-002 (D-079) (2) | `engine-core`, `rules` | data_ledger, data_budget | §13.3 |
| FR-043 | A3 | Other P1 features of this category | P1 | R2 (6); held pending DT-002 (D-079) (3) | `net`, `protocol-http` | source, site_profile | ADR-002, ADR-019 |
| FR-044 | A3 | Grouped P2 requirements | P2 | R3 (19); held pending DT-002 (D-079) (1) | `net`, `protocol-http` | source, site_profile | ADR-002, ADR-019 |
| FR-045 | A3 | Grouped P4 requirements | P4 | Unscheduled (3) | `net`, `protocol-http` (P4, unscheduled; not designed) | source, site_profile | ADR-002, ADR-019 |
| FR-046 | A4 | Sources and metadata | P0 | R1b (3) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-047 | A4 | Transport and connectivity | P0 | R1b (6) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-048 | A4 | Files and download control | P0 | R1b (6) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-049 | A4 | Seeding | P0 | R1b (4) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-050 | A4 | Settings and info | P0 | R1b (4) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-051 | A4 | Properties | P0 | R1b (11) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-052 | A4 | Settings | P0 | R1b (3) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-053 | A4 | Other P0 features of this category | P0 | R1b (7) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-054 | A4 | Sources and metadata | P1 | R2 (6) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-055 | A4 | Trackers | P1 | R2 (7) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-056 | A4 | Transport and connectivity | P1 | R2 (5) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-057 | A4 | Files and download control | P1 | R2 (20) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-058 | A4 | Queueing | P1 | R2 (1) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-059 | A4 | RSS | P1 | R3 (3) | `rules`, `torrent` | to design (RSS feed entity, R3) | ADR-007 |
| FR-060 | A4 | Torrent settings | P1 | R2 (1); held pending DT-002 (D-079) (12) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-061 | A4 | Details | P1 | held pending DT-002 (D-079) (12) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-062 | A4 | Other P1 features of this category | P1 | R2 (7); held pending DT-002 (D-079) (5) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-063 | A4 | Grouped P2 requirements | P2 | R3 (45) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-064 | A4 | Grouped P4 requirements | P4 | Unscheduled (7) | `torrent` (P4, unscheduled; not designed) | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-065 | A5 | Other P0 features of this category | P0 | R1a (1) | `capture` | task | API §4 |
| FR-066 | A5 | Cloud storage | P1 | R4 (2) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-067 | A5 | Remote control of other tools | P1 | R3 (8) | `remote` (client side, R3) | to design (remote server profiles) | ADR-013 |
| FR-068 | A5 | Served API and web UI | P1 | R3 (11) | `remote` | rpc_gid | ADR-013; API §5 |
| FR-069 | A5 | Cross-device | P1 | R3 (2) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-070 | A5 | Other P1 features of this category | P1 | R3 (4) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred (overnight decision OD-8, approved by sponsor ruling D-078; it replaced designing `hosters`/`sync` now) |
| FR-071 | A5 | Grouped P2 requirements | P2 | R4 (17); not scheduled until legal review (10: A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-072 | A5 | Grouped P4 requirements | P4 | Unscheduled (6) | `hosters`, `sync` (outside Wave 1 depth) (P4, unscheduled; not designed) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-073 | A6 | Concurrency | P0 | R1a (7) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-074 | A6 | Other P0 features of this category | P0 | R1a (2) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-075 | A6 | Concurrency | P1 | R2 (6) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-076 | A6 | Multiple queues | P1 | R2 (5) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-077 | A6 | Per-queue settings | P1 | R2 (4) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-078 | A6 | Ordering and priority | P1 | R2 (4) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-079 | A6 | Per-domain parts | P1 | held pending DT-002 (D-079) (3) | `engine-core` | site_profile.maxConnections | ADR-003 |
| FR-080 | A6 | Other P1 features of this category | P1 | R2 (4) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-081 | A6 | Grouped P2 requirements | P2 | R3 (20) | `engine-core` (queue), `scheduler` | task, queue | ADR-005 |
| FR-082 | B1 | Share and open-with | P0 | R1a (8) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-083 | B1 | Add-download dialog | P0 | R1a (10) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-084 | B1 | Import and export of link lists | P0 | R1a (3) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-085 | B1 | Other P0 features of this category | P0 | R1a (6) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-086 | B1 | Share and open-with | P1 | R2 (17) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-087 | B1 | Clipboard | P1 | R2 (3) | `capture` (foreground clipboard only) | — | API §4 |
| FR-088 | B1 | Desktop browser integration | P1 | R2 (4) | `capture`, `remote` (REST add) | task | API §5.4 |
| FR-089 | B1 | Add-download dialog | P1 | R2 (12) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-090 | B1 | Batch and pattern URLs | P1 | R2 (3) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-091 | B1 | Link grabber and crawler | P1 | R2 (9) | `capture`, `plugin-host` (T1 crawler rules) | — | ADR-012 |
| FR-092 | B1 | Intent API and deep links | P1 | R2 (3) | `capture` | task.origin, callerPackage | API §4 |
| FR-093 | B1 | Add download (batch) | P1 | R2 (3) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-094 | B1 | Download editor | P1 | held pending DT-002 (D-079) (12) | `app`, `capture` | task, source | API §2.8 |
| FR-095 | B1 | Export links | P1 | held pending DT-002 (D-079) (5) | `app`, `data` | — | Database_Design §6 |
| FR-096 | B1 | Batch download | P1 | held pending DT-002 (D-079) (6) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-097 | B1 | Import | P1 | held pending DT-002 (D-079) (1) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-098 | B1 | Thumbnails > Advanced | P1 | R2 (3) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-099 | B1 | Other P1 features of this category | P1 | R2 (14); held pending DT-002 (D-079) (9) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-100 | B1 | Grouped P2 requirements | P2 | R3 (47) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-101 | B1 | Grouped P4 requirements | P4 | Unscheduled (14) | `capture`, `app` (P4, unscheduled; not designed) | task, source | API §4; ADR-008 |
| FR-102 | B2 | Settings | P0 | R1b (8) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-103 | B2 | Browser UI | P0 | R1b (9) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-104 | B2 | Tabs | P0 | R1b (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-105 | B2 | Bookmarks and history | P0 | R1b (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-106 | B2 | Download hooks | P0 | R1b (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-107 | B2 | Resource sniffer | P0 | R1b (3) | `browser`, `capture`, `media` | — | ADR-008; API §2.7 |
| FR-108 | B2 | Ad blocking | P0 | R1b (3) | `browser` (ad-block engine) | browser.db (filter lists) | ADR-018 |
| FR-109 | B2 | System integration | P0 | R1b (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-110 | B2 | Other P0 features of this category | P0 | R1b (8) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-111 | B2 | Tabs | P1 | R2 (8); held pending DT-002 (D-079) (5) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-112 | B2 | Bookmarks and history | P1 | R2 (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-113 | B2 | Download hooks | P1 | R2 (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-114 | B2 | Resource sniffer | P1 | R2 (7) | `browser`, `capture`, `media` | — | ADR-008; API §2.7 |
| FR-115 | B2 | Privacy | P1 | R2 (10) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-116 | B2 | Ad blocking | P1 | R2 (6) | `browser` (ad-block engine) | browser.db (filter lists) | ADR-018 |
| FR-117 | B2 | Passwords, cookies and login | P1 | R2 (5) | `browser`, `safety` (vault) | credential | ADR-008; §9.1 |
| FR-118 | B2 | Site rules | P1 | R2 (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-119 | B2 | Reading and page tools | P1 | R2 (7) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-120 | B2 | Search and start page | P1 | R2 (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-121 | B2 | Toolbar and gestures | P1 | R2 (3) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-122 | B2 | General | P1 | held pending DT-002 (D-079) (8) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-123 | B2 | Bookmarks | P1 | held pending DT-002 (D-079) (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-124 | B2 | Display | P1 | held pending DT-002 (D-079) (10) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-125 | B2 | Browser privacy | P1 | held pending DT-002 (D-079) (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-126 | B2 | Accessibility | P1 | held pending DT-002 (D-079) (8) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-127 | B2 | Advanced | P1 | held pending DT-002 (D-079) (16) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-128 | B2 | Adblock | P1 | held pending DT-002 (D-079) (65) | `browser` (ad-block engine) | browser.db (filter lists) | ADR-018 |
| FR-129 | B2 | Browser menu | P1 | held pending DT-002 (D-079) (16) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-130 | B2 | Saved pages | P1 | held pending DT-002 (D-079) (6) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-131 | B2 | History | P1 | held pending DT-002 (D-079) (19) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-132 | B2 | Hide element | P1 | held pending DT-002 (D-079) (5) | `browser` (ad-block engine, cosmetic) | browser.db | ADR-018 |
| FR-133 | B2 | Page resources | P1 | held pending DT-002 (D-079) (47) | `browser`, `capture` | — | ADR-008 |
| FR-134 | B2 | Site settings | P1 | held pending DT-002 (D-079) (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-135 | B2 | Text viewer | P1 | held pending DT-002 (D-079) (4) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-136 | B2 | Open in app | P1 | held pending DT-002 (D-079) (13) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-137 | B2 | Userscripts | P1 | held pending DT-002 (D-079) (30) | `browser` (script injection), `plugin-host` | plugin_install | ADR-008, ADR-012 |
| FR-138 | B2 | Reader | P1 | held pending DT-002 (D-079) (5) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-139 | B2 | Options (strings only) | P1 | held pending DT-002 (D-079) (6) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-140 | B2 | Engine | P1 | R2 (2); held pending DT-002 (D-079) (1) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-141 | B2 | Other P1 features of this category | P1 | R2 (11); held pending DT-002 (D-079) (12) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-142 | B2 | Grouped P2 requirements | P2 | R3 (2); held pending DT-002 (D-079) (1) | `browser` (`:browser`) | browser.db | ADR-008 |
| FR-143 | B3 | Other P0 features of this category | P0 | R1b (3) | `media`, `pipeline` | stream_job, pipeline_step | ADR-011 |
| FR-144 | B3 | Extraction engine | P1 | R4 (9) | Extractor Pack via `plugin-host` | stream_job | ADR-009, ADR-010 |
| FR-145 | B3 | Formats and quality | P1 | R4 (12) | Extractor Pack via `plugin-host`, `media` | stream_job | ADR-009, ADR-010 |
| FR-146 | B3 | Playlists and channels | P1 | R4 (11) | Extractor Pack via `plugin-host` | stream_job | ADR-009 |
| FR-147 | B3 | Workflow | P1 | R2 (5) | `capture`, `app` | task | API §3 |
| FR-148 | B3 | Subtitles | P1 | R4 (4); held pending DT-002 (D-079) (1) | Extractor Pack, `media` | stream_job.subtitleTracks | ADR-009 |
| FR-149 | B3 | Stream protocols | P1 | R2 (8); not scheduled until legal review (1: B-0358) | `media` (DRM-signal refusal before any key is used; a user-supplied HLS key only for clear-key streams without a DRM signal; B-0358 held for counsel — Circumvention_Exclusions.md; review C-4) | stream_job | ADR-011 |
| FR-150 | B3 | Live streams | P1 | R2 (3) | `media` | stream_job.isLive | ADR-011 |
| FR-151 | B3 | Metadata | P1 | R4 (5) | Extractor Pack, `pipeline` | stream_job | ADR-009 |
| FR-152 | B3 | SponsorBlock | P1 | R4 (4) | Extractor Pack, `pipeline` | pipeline_step | ADR-009 |
| FR-153 | B3 | Sniffer | P1 | held pending DT-002 (D-079) (12) | `browser`, `media` | stream_job | ADR-008 |
| FR-154 | B3 | Browser media | P1 | held pending DT-002 (D-079) (13) | `browser`, `media` | stream_job | ADR-008 |
| FR-155 | B3 | Stream | P1 | held pending DT-002 (D-079) (2) | `media` | stream_job | ADR-011 |
| FR-156 | B3 | Overlay player | P1 | held pending DT-002 (D-079) (11) | `app` (player) | — | ADR-011 |
| FR-157 | B3 | Other P1 features of this category | P1 | R2 (2); held pending DT-002 (D-079) (3); not scheduled until legal review (1: ODM-0974) | `media`, `plugin-host` → Extractor Pack | stream_job, task | ADR-009, ADR-010, ADR-011 |
| FR-158 | B3 | Grouped P2 requirements | P2 | R3 (36); not scheduled until legal review (3: B-0386, S-0014, S-0021) | `media`, `plugin-host` → Extractor Pack | stream_job, task | ADR-009, ADR-010, ADR-011 |
| FR-159 | B3 | Grouped P4 requirements | P4 | Unscheduled (10) | `media`, `plugin-host` → Extractor Pack (P4, unscheduled; not designed) | stream_job, task | ADR-009, ADR-010, ADR-011 |
| FR-160 | B4 | Site grabber | P1 | R3 (1) | `capture`, `browser` | task | ADR-008 |
| FR-161 | B4 | Page saving | P1 | R2 (2) | `capture`, `browser` | task | ADR-008 |
| FR-162 | B4 | Grabber | P1 | held pending DT-002 (D-079) (15) | `capture`, `browser` | task | ADR-008 |
| FR-163 | B4 | Other P1 features of this category | P1 | R2 (3); held pending DT-002 (D-079) (1) | `capture`, `browser` | task | ADR-008 |
| FR-164 | B4 | Grouped P2 requirements | P2 | R3 (55); not scheduled until legal review (1: S-0012) | `capture`, `browser` | task | ADR-008 |
| FR-165 | B4 | Grouped P4 requirements | P4 | Unscheduled (5) | `capture`, `browser` (P4, unscheduled; not designed) | task | ADR-008 |
| FR-166 | B5 | Checksums | P0 | R1a (4) | `pipeline` (HASH), `safety` (§9.4) | task.expectedHash, pipeline_step | §9.4 |
| FR-167 | B5 | Other P0 features of this category | P0 | R1a (4) | `pipeline`, `app` | pipeline_step, category | ADR-006 |
| FR-168 | B5 | Archive extraction | P1 | R3 (6) | `pipeline`, `:media` (extraction) | pipeline_step | §9.3 |
| FR-169 | B5 | Conversion | P1 | R2 (2); held pending DT-002 (D-079) (1) | `media`, `:media` | pipeline_step | ADR-011 |
| FR-170 | B5 | Renaming | P1 | R2 (4) | `pipeline`, `safety` (sanitiser) | pipeline_step | §9.5 |
| FR-171 | B5 | Duplicates | P1 | R2 (2) | `capture`, `engine-core` (DUPLICATE) | task | API §2.8 |
| FR-172 | B5 | Player and viewer | P1 | R2 (16) | `app` (player/viewer) | — | ADR-011 |
| FR-173 | B5 | Move after finish | P1 | held pending DT-002 (D-079) (3) | `pipeline`, `storage` | pipeline_step | ADR-006 |
| FR-174 | B5 | Other P1 features of this category | P1 | R2 (15); held pending DT-002 (D-079) (5) | `pipeline`, `:media` | pipeline_step | ADR-011 |
| FR-175 | B5 | Grouped P2 requirements | P2 | R3 (29) | `pipeline`, `:media` | pipeline_step | ADR-011 |
| FR-176 | B5 | Grouped P4 requirements | P4 | Unscheduled (3) | `pipeline`, `:media` (P4, unscheduled; not designed) | pipeline_step | ADR-011 |
| FR-177 | B6 | Scheduler | P0 | R1a (8) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-178 | B6 | Conditions | P0 | R1a (3) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-179 | B6 | Actions after completion | P0 | R1a (4) | `pipeline`, `rules` | queue.postAction | ADR-005 |
| FR-180 | B6 | Other P0 features of this category | P0 | R1a (1) | `capture`, `rules` | rule | API §4 |
| FR-181 | B6 | Scheduler | P1 | R2 (7); held pending DT-002 (D-079) (8) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-182 | B6 | Extensions and plugins | P1 | R4 (4) | `plugin-host`, `:sandbox` (R4) | plugin_install | ADR-012 |
| FR-183 | B6 | Other P1 features of this category | P1 | R2 (6); held pending DT-002 (D-079) (2) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-184 | B6 | Grouped P2 requirements | P2 | R3 (23); held pending DT-002 (D-079) (1) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-185 | B6 | Grouped P4 requirements | P4 | Unscheduled (13) | `scheduler`, `rules` (P4, unscheduled; not designed) | schedule, rule, queue | ADR-005 |
| FR-186 | B7 | Saved passwords | P1 | held pending DT-002 (D-079) (3) | `hosters` (outside Wave 1 depth) | credential | Architecture deferred |
| FR-187 | B7 | Other P1 features of this category | P1 | R3 (2); held pending DT-002 (D-079) (1) | `hosters` (outside Wave 1 depth) | credential | Architecture deferred |
| FR-188 | B7 | Grouped P2 requirements | P2 | R4 (6); not scheduled until legal review (1: B-0710) | `hosters` (outside Wave 1 depth) | credential | Architecture deferred |
| FR-189 | B7 | Grouped P4 requirements | P4 | Unscheduled (1) | `hosters` (outside Wave 1 depth) (P4, unscheduled; not designed) | credential | Architecture deferred |
| FR-190 | C1 | Quick options | P0 | R1a (3) | `app` | task (read) | ADR-001 |
| FR-191 | C1 | Properties | P0 | R1a (25) | `app`, `data` | task, source, segment (read) | API §2.8 |
| FR-192 | C1 | Lists and tabs | P0 | R1a (6) | `app` | task (read) | ADR-001 |
| FR-193 | C1 | Row content | P0 | R1a (8) | `app` | task (read) | ADR-001 |
| FR-194 | C1 | Filtering | P0 | R1a (4) | `app` | task (read) | ADR-001 |
| FR-195 | C1 | Multi-select | P0 | R1a (3) | `app` | task (read) | ADR-001 |
| FR-196 | C1 | Bulk actions | P0 | R1a (3) | `app` | task (read) | ADR-001 |
| FR-197 | C1 | Gestures | P0 | R1a (3) | `app` | task (read) | ADR-001 |
| FR-198 | C1 | Drawers and toolbars | P0 | R1a (11) | `app` | task (read) | ADR-001 |
| FR-199 | C1 | Context menu | P0 | R1a (8) | `app` | task (read) | ADR-001 |
| FR-200 | C1 | Editor | P0 | R1a (13) | `app` | task (read) | ADR-001 |
| FR-201 | C1 | Other P0 features of this category | P0 | R1a (9) | `app`, `engine-core` (state + reason) | task.state, stateReason | §7 |
| FR-202 | C1 | Lists and tabs | P1 | R2 (6) | `app` | task (read) | ADR-001 |
| FR-203 | C1 | Grouping | P1 | R2 (3) | `app` | task (read) | ADR-001 |
| FR-204 | C1 | Bulk actions | P1 | R2 (3) | `app` | task (read) | ADR-001 |
| FR-205 | C1 | Drawers and toolbars | P1 | R2 (4) | `app` | task (read) | ADR-001 |
| FR-206 | C1 | Properties | P1 | R2 (5) | `app`, `data` | task, source (read) | API §2.8 |
| FR-207 | C1 | Editor | P1 | R2 (5) | `app` | task (read) | ADR-001 |
| FR-208 | C1 | General | P1 | held pending DT-002 (D-079) (11) | `app` | task (read) | ADR-001 |
| FR-209 | C1 | Tabs | P1 | held pending DT-002 (D-079) (3) | `app` | task (read) | ADR-001 |
| FR-210 | C1 | Main menu | P1 | held pending DT-002 (D-079) (9) | `app` | task (read) | ADR-001 |
| FR-211 | C1 | Selection | — | none — emptied in Phase 8 (correction round 3 or Board ruling D-088) | `app` | task (read) | ADR-001 |
| FR-212 | C1 | Drawer filters | P1 | held pending DT-002 (D-079) (5) | `app` | task (read) | ADR-001 |
| FR-213 | C1 | List | P1 | held pending DT-002 (D-079) (5) | `app` | task (read) | ADR-001 |
| FR-214 | C1 | States | P1 | held pending DT-002 (D-079) (16) | `app`, `engine-core` (state + reason) | task.state, stateReason | §7 |
| FR-215 | C1 | Other P1 features of this category | P1 | R2 (25); held pending DT-002 (D-079) (8) | `app` | task (read) | ADR-001 |
| FR-216 | C1 | Grouped P2 requirements | P2 | R3 (26) | `app` | task (read) | ADR-001 |
| FR-217 | C2 | Service notification | P0 | R1a (3) | `app`, `scheduler` (FGS/UIDT notification) | execution_record | ADR-005 |
| FR-218 | C2 | Command buttons | P0 | R1a (2) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-219 | C2 | Notification settings | P0 | R1a (7) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-220 | C2 | Sounds and vibration | P0 | R1a (7) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-221 | C2 | Overlay | P0 | R1b (6) | `app` (overlay) | — | ADR-001 |
| FR-222 | C2 | Other P0 features of this category | P0 | R1a (10) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-223 | C2 | Notification settings | P1 | R2 (7) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-224 | C2 | Notification content | P1 | R2 (4) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-225 | C2 | Sounds and vibration | P1 | R2 (3) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-226 | C2 | Completion dialogs | P1 | R2 (3) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-227 | C2 | Notifications | P1 | R2 (4); held pending DT-002 (D-079) (8) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-228 | C2 | Overlay window | P1 | held pending DT-002 (D-079) (4) | `app` (overlay) | — | ADR-001 |
| FR-229 | C2 | Other P1 features of this category | P1 | R2 (6); held pending DT-002 (D-079) (6) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-230 | C2 | Grouped P2 requirements | P2 | R3 (9) | `app` (notifications, widgets, tiles) | — | ADR-005 |
| FR-231 | C2 | Grouped P4 requirements | P4 | Unscheduled (1) | `app` (notifications, widgets, tiles) (P4, unscheduled; not designed) | — | ADR-005 |
| FR-232 | C3 | Themes | P0 | R1a (4) | `app` | DataStore settings | ADR-001 |
| FR-233 | C3 | Colours | P0 | R1a (5) | `app` | DataStore settings | ADR-001 |
| FR-234 | C3 | Languages | P0 | R1a (3) | `app` | DataStore settings | ADR-001 |
| FR-235 | C3 | Screen sizes | P0 | R1a (3) | `app` | DataStore settings | ADR-001 |
| FR-236 | C3 | Other P0 features of this category | P0 | R1a (5) | `app` | DataStore settings | ADR-001 |
| FR-237 | C3 | Themes | P1 | R2 (7); held pending DT-002 (D-079) (7) | `app` | DataStore settings | ADR-001 |
| FR-238 | C3 | Custom theme colours | P1 | held pending DT-002 (D-079) (37) | `app` | DataStore settings | ADR-001 |
| FR-239 | C3 | Other P1 features of this category | P1 | R2 (11); held pending DT-002 (D-079) (2) | `app` | DataStore settings | ADR-001 |
| FR-240 | C3 | Grouped P2 requirements | P2 | R3 (7) | `app` | DataStore settings | ADR-001 |
| FR-241 | C3 | Grouped P4 requirements | P4 | Unscheduled (1) | `app` (P4, unscheduled; not designed) | DataStore settings | ADR-001 |
| FR-242 | C4 | Save locations | P0 | R1a (5) | `storage` | task.destinationRef, category | ADR-006 |
| FR-243 | C4 | Categories | P0 | R1a (4) | `rules`, `storage` | category | ADR-006 |
| FR-244 | C4 | SD card and external storage | P0 | R1a (3) | `storage` | task.destinationRef, category | ADR-006 |
| FR-245 | C4 | File operations | P0 | R1a (3) | `storage` | task.destinationRef, category | ADR-006 |
| FR-246 | C4 | Other P0 features of this category | P0 | R1a (5) | `storage` | task.destinationRef, category | ADR-006 |
| FR-247 | C4 | Save locations | P1 | R2 (5) | `storage` | task.destinationRef, category | ADR-006 |
| FR-248 | C4 | Categories | P1 | R2 (4) | `rules`, `storage` | category | ADR-006 |
| FR-249 | C4 | SD card and external storage | P1 | R2 (4) | `storage` | task.destinationRef, category | ADR-006 |
| FR-250 | C4 | Naming | P1 | R2 (4) | `safety` (sanitiser), `storage` | task.displayName | §9.5 |
| FR-251 | C4 | Temporary files | P1 | R2 (7) | `storage` | segment.tempRef | ADR-006 |
| FR-252 | C4 | File operations | P1 | R2 (4); held pending DT-002 (D-079) (3) | `storage` | task.destinationRef, category | ADR-006 |
| FR-253 | C4 | Folder picker | P1 | held pending DT-002 (D-079) (9) | `storage`, `app` | task.destinationRef | ADR-006 |
| FR-254 | C4 | Download editor | P1 | held pending DT-002 (D-079) (3) | `storage` | task.destinationRef, category | ADR-006 |
| FR-255 | C4 | Other P1 features of this category | P1 | R2 (13); held pending DT-002 (D-079) (5) | `storage` | task.destinationRef, category | ADR-006 |
| FR-256 | C4 | Grouped P2 requirements | P2 | R3 (10) | `storage` | task.destinationRef, category | ADR-006 |
| FR-257 | C4 | Grouped P4 requirements | P4 | Unscheduled (2) | `storage` (P4, unscheduled; not designed) | task.destinationRef, category | ADR-006 |
| FR-258 | C5 | Backup | P0 | R1a (3) | `data` (backup/import) | all except secrets | §9.1; Database_Design §8 |
| FR-259 | C5 | Startup | P0 | R1a (4) | `app`, `scheduler` (rebuild alarms/jobs) | schedule | ADR-005 |
| FR-260 | C5 | Exit behaviour | P0 | R1a (3) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-261 | C5 | Profiles | P0 | R1a (3) | `engine-core`, `app` | site_profile | Database_Design §4.5 |
| FR-262 | C5 | Other P0 features of this category | P0 | R1a (8) | `app`, `scheduler` | DataStore settings | ADR-005 |
| FR-263 | C5 | Settings structure | P1 | R2 (5) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-264 | C5 | Exit behaviour | P1 | R2 (3) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-265 | C5 | Backup | P1 | R2 (6); held pending DT-002 (D-079) (8) | `data` (backup/import) | all except secrets unless user-encrypted | §9.1; Database_Design §8 |
| FR-266 | C5 | Settings sections | P1 | held pending DT-002 (D-079) (12) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-267 | C5 | Other P1 features of this category | P1 | R2 (16); held pending DT-002 (D-079) (2) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-268 | C5 | Grouped P2 requirements | P2 | R3 (3) | `app`, `data` | DataStore settings, site_profile | Database_Design §6 |
| FR-269 | C6 | Permissions | P0 | R1a (5) | `app` (permission wizard) | — | §9.5 |
| FR-270 | C6 | Other P0 features of this category | P0 | R1a (4); held pending DT-002 (D-079) (1) | `app` (about, help, privacy policy); purchase part: none | — | §9.5; purchase OUT OF CURRENT SCOPE |
| FR-271 | C6 | Password vault | P1 | R2 (4) | `safety` (vault), `app` | credential | §9.1 |
| FR-272 | C6 | Privacy | P1 | R2 (4) | `engine-core`, `app`, `diagnostics` | task (private flag, to add) | §9.5 |
| FR-273 | C6 | Certificates | P1 | R2 (3) | `safety` (TLS policy), `protocol-http` | source.tlsOverride, credential | §9.2 |
| FR-274 | C6 | Browser privacy | P1 | held pending DT-002 (D-079) (3) | `browser` | browser.db | ADR-008 |
| FR-275 | C6 | Website permissions | P1 | held pending DT-002 (D-079) (9) | `browser` | browser.db (site permissions) | ADR-008 |
| FR-276 | C6 | Password manager | P1 | held pending DT-002 (D-079) (7) | `safety` (vault), `app` | credential | §9.1 |
| FR-277 | C6 | Permissions | — | none — emptied in Phase 8 (correction round 3 or Board ruling D-088) | `app` (permission wizard) | — | §9.5 |
| FR-278 | C6 | Other P1 features of this category | P1 | R2 (3); held pending DT-002 (D-079) (2) | `storage`, `safety` (Keystore) | to design (private-file key reference) | §9.1 |
| FR-279 | C6 | Grouped P2 requirements | P2 | R3 (6) | `safety`, `app` | credential | §9 |
| FR-280 | C7 | Error explanations | P0 | R1a (3) | `diagnostics`, `engine-core` (reason codes) | task.stateReason, event_log | ADR-014 |
| FR-281 | C7 | Other P0 features of this category | P0 | R1a (2) | `diagnostics`, `engine-core` (reason codes) | task.errorCode, event_log | ADR-014 |
| FR-282 | C7 | History | P1 | R2 (4) | `app` | task (history) | Database_Design §5 |
| FR-283 | C7 | Logs | P1 | R2 (7) | `diagnostics` | event_log, execution_record | ADR-014 |
| FR-284 | C7 | Debug export | P1 | R2 (3) | `diagnostics` | event_log | ADR-014 |
| FR-285 | C7 | Help | P1 | held pending DT-002 (D-079) (4) | `diagnostics` | event_log, execution_record | ADR-014 |
| FR-286 | C7 | Userscripts | P1 | held pending DT-002 (D-079) (6) | `browser` | plugin_install | ADR-008 |
| FR-287 | C7 | Properties | P1 | held pending DT-002 (D-079) (9) | `app` | task, source, segment (read) | API §2.8 |
| FR-288 | C7 | Errors | P1 | held pending DT-002 (D-079) (1) | `diagnostics`, `engine-core` (reason codes) | task.errorCode, event_log | ADR-014 |
| FR-289 | C7 | Other P1 features of this category | P1 | R2 (7); held pending DT-002 (D-079) (1) | `diagnostics` | event_log, execution_record | ADR-014 |
| FR-290 | C7 | Grouped P2 requirements | P2 | R3 (7) | `diagnostics` | event_log, execution_record | ADR-014 |
| FR-291 | C7 | Grouped P4 requirements | P4 | Unscheduled (2) | `diagnostics` (P4, unscheduled; not designed) | event_log, execution_record | ADR-014 |
| FR-292 | C8 | Link handling | P0 | R1a (4) | `capture` | — | API §4.1 |
| FR-293 | C8 | Intent API | P0 | R1a (5) | `capture` | task.origin, callerPackage | API §4.2–4.4 |
| FR-294 | C8 | Other P0 features of this category | P0 | R1a (8) | `capture`, `app`, `updater`, `scheduler` | execution_record | API §4; ADR-005; ADR-015 |
| FR-295 | C8 | Link handling | P1 | R2 (4) | `capture` | — | API §4.1 |
| FR-296 | C8 | Intent API | P1 | R2 (5) | `capture` | task.origin, callerPackage | API §4.2–4.4 |
| FR-297 | C8 | Permissions | — | none — emptied in Phase 8 (correction round 3 or Board ruling D-088) | `app` (permission wizard) | — | §9.5 |
| FR-298 | C8 | System download service | P1 | R2 (6) | `capture`, `scheduler` | — | ADR-005 |
| FR-299 | C8 | Other P1 features of this category | P1 | R2 (7); held pending DT-002 (D-079) (5) | `capture`, `app` | — | API §4 |
| FR-300 | C8 | Grouped P2 requirements | P2 | R3 (12) | `capture`, `app` | — | API §4 |
| FR-301 | C8 | Grouped P4 requirements | P4 | Unscheduled (2) | `capture`, `app` (P4, unscheduled; not designed) | — | API §4 |
| FR-302 | C9 | Distribution | P0 | R1a (3) | `updater`, `app` ("Rate this app" hidden when there is no store listing, D-077) | — | ADR-015; Release_Strategy §2 |
| FR-303 | C9 | Distribution | P1 | R2 (4) | `updater`; build and distribution | — | ADR-015; ADR-009 (pack) |
| FR-304 | C9 | Other P1 features of this category | — | none — emptied in Phase 8 (correction round 3 or Board ruling D-088) | `app` | — | — |
| FR-305 | NEW | Other P1 features of this category | P1 | R2 (3) | `engine-core` (response classifier), `pipeline` | task | §8.2 step 3; §10.3 |
| FR-306 | NEW | Grouped P2 requirements | P2 | R3 (19) | `engine-core` (response classifier), `pipeline` | task | §8.2 step 3 |
| FR-307 | NEW | Grouped P4 requirements | P4 | Unscheduled (6) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-308 | NEW | Grouped P2 requirements | P2 | R4 (15) | `protocol-*`, `plugin-host` (T1 rules) (R4) | source | Architecture deferred (R4) |
| FR-309 | NEW | Grouped P4 requirements | P4 | Unscheduled (1) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-310 | NEW | Other P1 features of this category | P1 | R4 (1) | `engine-core` (task kind) (R4) | task.kind (codes to add) | Architecture deferred (R4) |
| FR-311 | NEW | Grouped P2 requirements | P2 | R4 (7) | `engine-core`, `protocol-http` (upload) (R4) | — | Architecture deferred (R4) |
| FR-312 | NEW | Grouped P4 requirements | P4 | Unscheduled (1) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-313 | INN | Commit card: cost, time and risk before download (N-013) | P3 | R2 (1) — roadmap sub-release R2a; GIP C-5 applied by Board ruling D-084 (2026-11-18) (3) after the roadmap check (Development_Roadmap §3.3); was R5. Ships with a user-entered tariff only; the tariff pack N-109 (FR-381), ledger N-015 and planner N-016 stay R5, so "from the tariff they entered or N-109" below means the entered tariff until R5 | Not designed (R5): needs tariff/price entity; bytes from `data_ledger` | data_ledger (input only) | Architecture deferred (R5) |
| FR-314 | INN | Use-it-before-it-expires planner (N-016) | P3 | R5 (1) | Not designed (R5) | data_budget (input only) | Architecture deferred (R5) |
| FR-315 | INN | Bundle ledger with expiry and voucher types (N-015) | P3 | R5 (1) | Not designed (R5): bundle/voucher entity extends `data_budget` | data_budget | Architecture deferred (R5) |
| FR-316 | INN | Visit mode: fill a limited-time connection (N-021) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred (R5) |
| FR-317 | INN | Link-expiry clock and expiry-aware queue (N-001) | P3 | R5 (1) | `engine-core` (expiry already stored); queue logic not designed (R5) | source.expiresAt | Architecture deferred (R5) |
| FR-318 | INN | Self-healing block ledger for power cuts (N-004) | P3 | R1a (1) | `engine-core` (block ledger), `data` | block_hash (new) | §13.2; ADR-004; Database_Design §4.4 |
| FR-319 | INN | Survival self-test and kill forensics (N-008) | P1 | R1a (1) | `diagnostics`, `scheduler` | execution_record, event_log | ADR-005, ADR-014 |
| FR-320 | INN | Decision trace: a 'why?' on everything (N-087) | P3 | R5 (1) | `engine-core` (reason codes); "why?" UI not designed (R5) | task.stateReason, event_log | Architecture deferred (R5) |
| FR-321 | INN | Built-in offline sharing with resume and verification (N-028) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred (R5) |
| FR-322 | INN | Sneakernet shopping list (N-029) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred (R5) |
| FR-323 | INN | Offline app and engine updates phone to phone (N-106) | P3 | R5 (1) | `updater` (receiving-side checks, ADR-015 item 6); hand-over not designed (R5) | — | Architecture deferred (R5) |
| FR-324 | INN | Genuine-copy verifier (N-111) | P1 | R2 (1) | `updater` (APK hash and signing-certificate check, offline; same check as an incoming update) | update manifest (published SHA-256 and release-key fingerprint) | ADR-015; §9 (§24 file integrity only, D-083 (1)) |
| FR-325 | INN | Provenance record for every file (N-061) | P3 | R5 (1) | Not designed (R5): needs a provenance entity | — | Architecture deferred (R5) |
| FR-326 | INN | Family profiles with an approval queue (N-064) | P3 | R5+ (1) | Not designed (R5+) | — | Architecture deferred (R5+) |
| FR-327 | INN | Verified resume by overlap and sampling (N-003) | P1 | R1a (1) | `engine-core` (verified resume) | segment | ADR-004 item 4 |
| FR-328 | INN | Trickle mode for very slow links (N-006) | P1 | R1a (1) | `engine-core` (trickle profile: one connection, low speed floor) | site_profile | ADR-003; API §2.1 |
| FR-329 | INN | Arabic-first interface engineering (N-084) | P3 | R1a (1) | `app` | — | ADR-001 |
| FR-330 | INN | Screen-reader-complete experience (N-085) | P3 | R1a (1) | `app` | — | ADR-001 |
| FR-331 | INN | Simple and expert modes with bundled searchable Arabic help (N-086) | P3 | R1a (1) | `app` | DataStore settings | ADR-001 |
| FR-332 | INN | Re-capture recipe for expired links (N-002) | P3 | R2 (1) | `capture`, `browser`, `engine-core` | task.sourcePageUrl; recipe entity to design (R2) | ADR-008 |
| FR-333 | INN | Voucher and captive-network guard (N-007) | P3 | R2 (1) | `net` (captive-portal signal), `engine-core` (response classifier) | task.stateReason | §8.2 step 3; X5 |
| FR-334 | INN | Grouped P3 innovations: 01 Reliability & recovery | P3 | R5+ (4) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-335 | INN | Grouped P3 innovations: 02 Data cost & weak networks | P3 | R5 (8) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-336 | INN | Grouped P4 innovations: 02 Data cost & weak networks | P4 | Unscheduled (1) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-337 | INN | Grouped P3 innovations: 03 Intelligence (on-device) | P3 | R5+ (9) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-338 | INN | Grouped P3 innovations: 04 Universality & plugins | P3 | R5+ (9) | Not designed (R5+) | — | Architecture deferred |
| FR-339 | INN | Grouped P3 innovations: 05 Trust & safety | P3 | R5 (2) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-340 | INN | Grouped P3 innovations: 06 Multi-device & remote | P3 | R5+ (6) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-341 | INN | Grouped P4 innovations: 06 Multi-device & remote | P4 | Unscheduled (1) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-342 | INN | Grouped P3 innovations: 07 Organisation & lifecycle | P3 | R5+ (8) | Not designed (R5+) | — | Architecture deferred |
| FR-343 | INN | Grouped P3 innovations: 08 UX & accessibility | P3 | R5+ (5) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-344 | INN | Grouped P3 innovations: 09 Developer & power-user surface | P3 | R5+ (6) | Not designed (R5+) | — | Architecture deferred |
| FR-345 | INN | Grouped P3 innovations: 10 Energy & device health | P3 | R5+ (4) | Not designed (R5/R5+); flash-friendly writes partly covered by adaptive checkpoint interval | — | Architecture deferred; ADR-004 |
| FR-346 | INN | Grouped P3 innovations: 11 Community & distribution | P3 | R5+ (3) | Not designed (R5/R5+) | — | Architecture deferred |
| FR-347 | INN | Grouped P4 innovations: 11 Community & distribution | P4 | Unscheduled (1) | Not designed (P4, unscheduled) | — | Architecture deferred |
| FR-348 | A1 | Resume after process death and power loss | P0 | R1a (5) | `engine-core` (journal, resume validator, response classifier), `storage`, `scheduler` (restart at next process start) | task, segment, source.validator*, block_hash | ADR-004; ADR-005; §8.2; §13.2 |
| FR-349 | A1 | Grouped P2 requirements — R4 part (split from FR-021) | P2 | R4 (2) | `engine-core`, `protocol-http`, `storage` | task, source, segment | ADR-002, ADR-003, ADR-004 |
| FR-350 | A2 | Other P1 features of this category — R2 part (split from FR-028) | P1 | R2 (2) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-351 | A2 | Other P1 features of this category — R4 part (split from FR-028) | P1 | R4 (1) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-352 | A2 | Grouped P2 requirements — R4 part (split from FR-029) | P2 | R4 (11) | `protocol-http`, `protocol-ftp/sftp/smb` | source | ADR-002 |
| FR-353 | A4 | Sources and metadata — R3 part (split from FR-054) | P1 | R3 (1) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-354 | A4 | Files and download control — R3 part (split from FR-057) | P1 | R3 (2) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-355 | A4 | Other P1 features of this category — R3 part (split from FR-062) | P1 | R3 (3) | `torrent` | torrent_meta, torrent_file | ADR-007, ADR-017 |
| FR-356 | A5 | Cross-device — R4 part (split from FR-069) | P1 | R4 (2) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-357 | A5 | Other P1 features of this category — R2 part (split from FR-070) | P1 | held pending DT-002 (D-079) (1) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred (overnight decision OD-8, approved by sponsor ruling D-078; it replaced designing `hosters`/`sync` now) |
| FR-358 | A5 | Other P1 features of this category — R4 part (split from FR-070) | P1 | R4 (1) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred (overnight decision OD-8, approved by sponsor ruling D-078; it replaced designing `hosters`/`sync` now) |
| FR-359 | A5 | Grouped P2 requirements — R3 part (split from FR-071) | P2 | R3 (28) | `hosters`, `sync` (outside Wave 1 depth) | credential (HOSTER_TOKEN) | Architecture deferred |
| FR-360 | B1 | Grouped P2 requirements — R4 part (split from FR-100) | P2 | R4 (1) | `capture`, `app` | task, source | API §4; ADR-008 |
| FR-361 | B3 | Stream protocols — R4 part (split from FR-149) | P1 | R4 (1) | `media` | stream_job | ADR-011 |
| FR-362 | B3 | Metadata — R2 part (split from FR-151) | P1 | R2 (4) | Extractor Pack, `pipeline` | stream_job | ADR-009 |
| FR-363 | B3 | Overlay player — R4 part (split from FR-156) | P1 | held pending DT-002 (D-079) (2) | `app` (player) | — | ADR-011 |
| FR-364 | B3 | Other P1 features of this category — R4 part (split from FR-157) | P1 | R4 (1) | `media`, `plugin-host` → Extractor Pack | stream_job, task | ADR-009, ADR-010, ADR-011 |
| FR-365 | B3 | Grouped P2 requirements — R4 part (split from FR-158) | P2 | R4 (31); not scheduled until legal review (1: B-0277) | `media`, `plugin-host` → Extractor Pack | stream_job, task | ADR-009, ADR-010, ADR-011 |
| FR-366 | B4 | Page saving — R4 part (split from FR-161) | P1 | R4 (1) | `capture`, `browser` | task | ADR-008 |
| FR-367 | B4 | Grouped P2 requirements — R4 part (split from FR-164) | P2 | R4 (7) | `capture`, `browser` | task | ADR-008 |
| FR-368 | B5 | Duplicates — R3 part (split from FR-171) | P1 | R3 (1) | `capture`, `engine-core` (DUPLICATE) | task | API §2.8 |
| FR-369 | B6 | Other P1 features of this category — R4 part (split from FR-183) | P1 | R4 (2) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-370 | B6 | Grouped P2 requirements — R4 part (split from FR-184) | P2 | R4 (11) | `scheduler`, `rules` | schedule, rule, queue | ADR-005 |
| FR-371 | B7 | Grouped P2 requirements — R3 part (split from FR-188) | P2 | R3 (7) | `hosters` (outside Wave 1 depth) | credential | Architecture deferred |
| FR-372 | C7 | Grouped P2 requirements — R4 part (split from FR-290) | P2 | R4 (2) | `diagnostics` | event_log, execution_record | ADR-014 |
| FR-373 | C8 | Android TV interface (R4 part, split from FR-294) | P0 | R4 (1) | `app` (TV layout) | — | ADR-001 |
| FR-374 | INN | Grouped P3 innovations: 01 Reliability & recovery — R5 part (split from FR-334) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred |
| FR-375 | INN | Grouped P3 innovations: 02 Data cost & weak networks — R5+ part (split from FR-335) | P3 | R5+ (6) | Not designed (R5+) | — | Architecture deferred |
| FR-376 | INN | Grouped P3 innovations: 03 Intelligence (on-device) — R5 part (split from FR-337) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred |
| FR-377 | INN | Grouped P3 innovations: 05 Trust & safety — R5+ part (split from FR-339) | P3 | R5+ (2) | Not designed (R5+) | — | Architecture deferred |
| FR-378 | INN | Grouped P3 innovations: 06 Multi-device & remote — R5 part (split from FR-340) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred |
| FR-379 | INN | Grouped P3 innovations: 08 UX & accessibility — R5 part (split from FR-343) | P3 | R5 (2) | Not designed (R5) | — | Architecture deferred |
| FR-380 | INN | Grouped P3 innovations: 10 Energy & device health — R5 part (split from FR-345) | P3 | R2 (1) | `engine-core` (thermal back-off profile), `scheduler` | site_profile; execution_record | ADR-005 (sync pass: moved to R2 by GIP C-6) |
| FR-381 | INN | Grouped P3 innovations: 11 Community & distribution — R5 part (split from FR-346) | P3 | R5 (1) | Not designed (R5) | — | Architecture deferred |
| FR-382 | INN | Waste meter and true on-wire cost (N-022) | P3 | R2 (1) | `engine-core` (byte accounting), `data` | ledger (byte accounting, §13.3) | §13.3; ADR-004 |
| FR-383 | INN | Delta updates for the app itself (N-107) | P3 | R3 (1) | `updater` (delta rebuild, then the same hash and signing-certificate check as a full update) | update manifest | ADR-015 |
| FR-384 | A2 | HLS and DASH as download protocols — R1b part | P0 | R1b (2) | `protocol-http` (HLS/DASH playlist and segment fetch), `media`, `pipeline` (merge) | task, source, segment | ADR-002, ADR-011 |
| FR-385 | NEW | Other P1 features of this category | P1 | R4 (1) | `capture` (OPDS catalogue parse), `protocol-http` | source, task | ADR-002 (R4; catalogue client designed with the source plug-ins) |
| FR-386 | C9 | Grouped P2 requirements | P2 | R3 (1) | Release engineering (build pipeline output: dependency inventory, licence texts, SPDX SBOM); `app` About / licences screen | — (build artefact) | NFR-COMP; ADR-015 |
| FR-387 | C5 | Grouped P4 requirements | P4 | Unscheduled (1) | `settings` (P4, unscheduled; not designed) | settings | Architecture deferred |

### 13.2 Home for N-004 per-block checksums (FR-318, P3, R1)

FR-318 asks for "a checksum for every block as it arrives … stored in a durable journal; after a power cut or kill it re-checks only the last unconfirmed blocks and re-fetches just the damaged ones; the same ledger later reveals corruption caused by a bad SD card". The earlier Database_Design §4.4 folded the journal into `segment` offsets with no block hashes (review F-6). The design now keeps the offsets in `segment` and adds a block ledger beside them; the two are written in the same tick transaction, so they cannot disagree.

| Aspect | Design |
|---|---|
| Block | Fixed size per task, chosen at task creation; default 1 MiB [estimate], equal to the minimum segment size (ADR-003), so a block never spans two segments. Split points are snapped to block boundaries |
| Checksum | A fast non-cryptographic checksum of the CRC-32C class per block, computed in memory as bytes arrive [estimate: algorithm and CPU cost to be confirmed by PS-03 profiling]; a published SHA-256 or MD5 for the whole file stays the final integrity check (§9.4) |
| Entity | `block_hash` (Database_Design §4.4): task, block index, checksum, committed-at tick. One row per completed block; a 4 GiB file has 4,096 rows |
| Write path | On the checkpoint tick: data sync first, then one transaction that writes segment offsets, the checksums of blocks completed since the previous tick (only blocks wholly below the committed offset) and the byte-ledger deltas (ADR-004 Decision 1–3) |
| After a kill or power cut | For each segment, re-read from disk the blocks committed in the last two ticks [estimate] and compare checksums; at the first mismatch, roll `committedOffset` back to the start of that block; re-fetch from there with `If-Range`. Without a mismatch, nothing is re-fetched beyond the normal tail after the last tick |
| Bad-storage check | On demand, and at VERIFYING for files on removable media: every block is re-read and compared; damaged blocks are reported and, while the server still matches the stored validator, re-fetched one by one |
| Retention | Kept while the task exists (so a later SD-card check is possible); deleted with the task; excluded from backups |
| Not used for | Torrent (libtorrent piece hashes already do this) and TEMP_THEN_JOIN parts after the join (the ledger refers to final-file offsets, so it stays valid after a join) |
| Cost | Rows per tick = MiB transferred per tick (e.g. about 20 at 10 MB/s with a 2 s tick). X2 measured up to 256 row updates per checkpoint at 0.532 ms p95 (WAL FULL, VM); block rows are inserts, so the device cost is measured in the S2 device part and RT-11 |
| Test | FR-318 criterion: 50 power cuts in the S2 device part, SHA-256 match, only the tail re-checked; RT-11 (PEP §6) corrupts blocks on disk and checks that only those blocks are re-fetched |

### 13.3 Byte accounting and the ledger flush (FP §5.2, NFR-DATA-03, PS-15)

The earlier design aggregated `data_ledger` in memory and flushed it once per minute, so a kill could lose up to a minute of accounting (review F-6). Corrected design:

| Aspect | Design |
|---|---|
| Counting point | `engine-core` counts every byte read from a socket per task and per network handle, including bytes later discarded (portal pages, overlaps, verified-resume re-reads from the server, roll-backs), because they cost the user data. Torrent: libtorrent session counters per torrent, sampled on the tick [K: libtorrent statistics API not re-read]. Updater and plug-in fetches go through the same engine and are counted under a "system" task row |
| Flush | The deltas since the previous tick are added to `data_ledger` **in the same transaction as the segment offsets and block hashes**, at every tick and on every state change and lease revoke. The accounting is therefore crash-consistent with the journal |
| Loss bound after a hard kill | Bytes received after the last tick are not recorded: at most one tick interval of transfer per active connection. The S2 measure of re-download per kill (median 0.80 s, p90 1.80 s of transfer, VM) is of the same order. Example: at 1.3 Mbit/s (a typical Yemeni mobile speed cited in PRD §2.2 U1) a 2 s tick is about 0.33 MB [computed] |
| Reconciliation (option) | On the next start, compare the app's per-app network counters kept by the platform with the ledger for the gap and add a correction row marked "estimated" [K: platform per-app traffic statistics not re-read; to be checked by S10]. Not designed further until OD-1 is decided |
| Not counted by the engine | Page loads in `:browser` and the Extractor Pack's own extraction traffic; both appear in the device counter, so PS-15 (a) compares like with like only if these are listed separately |

**Conflict, recorded as open decision OD-1 (§14); resolved overnight by the alignment team and approved by sponsor ruling D-078: the requirements now say "bounded by one checkpoint, crash-consistent" (FR X-7, NFR-DATA-03, FP §5.2), option (a), with (b) reconciliation decided after S10.** (overnight decision OD-1, approved by sponsor ruling D-078; it replaced "exact" byte accounting) Original text: FP §5.2 says byte accounting "must be exact in R1"; NFR-DATA-03 and PS-15 (a) require agreement "within a tolerance fixed after measurement". The corrected design meets the NFR form (bounded, crash-consistent) but cannot be exact for the bytes received between the last tick and a hard kill, because no write can follow a `kill -9`. Making it exact would need a durable write per socket read, which conflicts with ADR-004's cost budget (PS-08 ≤ 5 %). The architecture asks the Phase 8 owner and the sponsor to choose between "bounded by one tick" and "bounded plus platform reconciliation".

### 13.4 Non-functional requirements → architecture

| NFR group (Non_Functional_Requirements.md) | Home |
|---|---|
| NFR-REL-01 to -04 (no silent corruption, crash-safe journal, bounded loss, `If-Range`) | ADR-004; §8.2; block ledger §13.2 |
| NFR-REL-05 (reason codes) | §7 states and reasons; `diagnostics` (ADR-014) |
| NFR-REL-06 (interrupted connections, stall, 429/503, GOAWAY) | §8.2 classification; API §2.1 watchdog |
| NFR-REL-07 (background behaviour), NFR-COMP-02 | ADR-005; §8.5 |
| NFR-REL-08 (> 4 GiB, 100,000-file torrents) | ADR-006; Database_Design §4.7; RT-6 |
| NFR-REL-09 (72 h soak), NFR-REL-10 (network change) | PEP §4, §7; `net` |
| NFR-PERF-01 to -06, NFR-BAT-01 to -04 | Performance_Engineering_Plan (PB↔PS crosswalk §2) |
| NFR-DATA-01, -02 (no unrequested data use, metered) | `net` + `scheduler` network constraint (ADR-005); PS-15 (b) |
| NFR-DATA-03 (byte accounting) | §13.3; OD-1 |
| NFR-DATA-04 (minimise re-download) | ADR-004; block ledger §13.2; X6 mirror scheduler |
| NFR-DATA-05, -06 | `updater` metered rules (ADR-015); ADR-017 torrent budget |
| NFR-STO-01 to -06 | ADR-006; §9.5 sanitiser |
| NFR-A11Y-*, NFR-RTL-*, NFR-L10N-* | `app` (ADR-001); sanitiser for NFR-RTL-07/-08 (§9.5) |
| NFR-PRIV-01 to -07 | ADR-014; §9.1, §9.5; `browser` incognito (ADR-008) |
| NFR-COMP-01, -03, -04, -05, -07, -08 | W4; AD10; ADR-008; PEP §7; API §4.3; DR7 and ADR-009 |
| NFR-COMP-06 (distribution; updater integrity) | ADR-015: TLS, SHA-256 match against the manifest, Android's own APK signature check on install; the signed-manifest part is removed (§9.7 item 5); OD-4 resolved overnight as option (a) (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys) |
| NFR-LEG-01, -02 | §8.4 DRM refusal (ADR-011); no content search (`torrent` "must not") |
| NFR-SAF-01 to -06 | §9.0 map |

### 13.5 R5 and later items without an entity

As the review asked (F-6), the following carry "architecture deferred" explicitly; none has an entity or module yet: commit card N-013 (tariff and price), bundle ledger N-015 (price, voucher), planner N-016, visit mode N-021, provenance record N-061, offline sharing N-028, sneakernet list N-029, phone-to-phone updates N-106 (beyond ADR-015 item 6), family profiles N-064, and the grouped innovation FRs FR-334 to FR-347. Their inputs that already exist are noted in §13.1 (e.g. `data_ledger` for N-013, `source.expiresAt` for N-001). The genuine-copy verifier N-111 is no longer here: it is FR-324, P1, R2 (D-083 (1)), with its home in `updater` (§13.1) (Board ruling D-093, BD-06 F-10).

## 14. Open decisions

| # | Decision needed | Options | Recommendation | Owner |
|---|---|---|---|---|
| OD-1 | Byte accounting: "exact" (FP §5.2) or "within tolerance" (NFR-DATA-03, PS-15) | (a) bounded by one tick, crash-consistent; (b) (a) plus reconciliation with platform per-app counters after a kill | (b) if S10 shows the platform counters are per app and reliable; otherwise (a). **Resolved overnight (alignment team; approved by sponsor ruling D-078):** requirements now state (a), bounded and crash-consistent; (b) decided after S10 (`PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-1, approved by sponsor ruling D-078; it replaced "exact" byte accounting) | PR (Phase 8), sponsor |
| OD-2 | Reinstate any item removed in §9.7 | Each item separately | None reinstated by AR (overnight decision OD-2, approved by sponsor ruling D-078; it replaced reinstating any of the 11 items); the list is for the sponsor (§25). Copied by PM-1 into `PROJECT_CONTROL/Overnight_Open_Decisions.md` ("removed overnight because the sponsor excluded dedicated security work — for his confirmation") | Sponsor, via PM-1 |
| OD-3 | FR-115's "Safe Browsing toggle" row: in scope or DEFERRED under §25 | Keep as a plain browser setting; defer | Phase 8 decides; architecture can host a plain setting in `browser` either way. **Resolved overnight:** the Safe Browsing part of B-0215 is DEFERRED (not a §24 item); the app leaves the WebView default unchanged; Save-Data header stays in FR-115 (`PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-3, approved by sponsor ruling D-078; it replaced keeping the Safe Browsing toggle as a plain browser setting) | PR, sponsor |
| OD-4 | Updater integrity beyond TLS and hash (NFR-COMP-06 says "signed updater") | (a) TLS + hash + platform signer rule; (b) add a signed manifest (removed item 5) | (a) for now, because (b) is supply-chain work DEFERRED by §25. **Resolved overnight:** (a); NFR-COMP-06 now names TLS, hash match and Android's own APK signature check, and no signed-manifest chain (`PROJECT_CONTROL/Overnight_Open_Decisions.md`) (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys) | Sponsor, PR |
| OD-5 | Default speed floor and watchdog window (API §2.1) | Values marked [estimate] | Fix after device tests on shaped links (RT-8) | Team K |

**Status after D-078 (round 3):** the sponsor approved OD-1, OD-2, OD-3, OD-4 (and OD-6, OD-7, OD-8, recorded in `PROJECT_CONTROL/Overnight_Open_Decisions.md`) as resolved overnight; OD-5 stays open until the device tests on shaped links (RT-8).

## 15. Findings not fixed in this round

These findings touch documents that are not Phase 9 documents, or decisions that are not AR's call.

| Finding | Reason |
|---|---|
| F-12 (spike scope under D-076 (c)) | Spike records and the decision log belong to the spike runner and PM-1; AR only notes the open question (§10) |
| F-20 (X6 CSV `args` column; SUMMARY S16 row) | Spike record files are owned by the spike runner; AR's documents quote the RESULT.md tables, which are correct (review claims 52, 56) |
| F-14 (Android Auto claim) | Phase 8 documents (PRD §6, FP §4.2) |
| F-4, Phase 8 part (Performance_Standards §4 and FP §5.1) | Resolved by the alignment team: both now cite `/home/claude/project/SPIKES/SUMMARY.md` |
| F-8, Phase 8 part (NFR-SAF-04 "fuzzing of exported components"; QAS §3 security tests) | Phase 8 / Phase 10 documents; Phase 9 adds no fuzzing or security test |
| F-1, F-2, F-3, F-9, F-10, F-11, F-15, F-19, F-21 | Phase 8 documents; §13.1 must be re-run if the Phase 8 correction renumbers FRs |

## 16. Correction log (correction round 1)

Findings are those of `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md`. Only findings that touch Phase 9 documents are listed; Phase 8 findings (F-1, F-2, F-3, F-9, F-10, F-11, F-15, F-19, F-21) belong to the Phase 8 owner.

| Finding | What changed | Where |
|---|---|---|
| F-4 (HIGH) | Every ADR re-read against the filed RESULT.md files; spike verdict recorded in each affected ADR status line; interim numbers replaced by filed ones (S2: 55 jobs, 1,306 kills, median 0.80 s, p90 1.80 s; claim #37) | ADR-002, ADR-003, ADR-004, ADR-006, ADR-017; System_Architecture §10; Database_Design §7.1; PEP §8 |
| F-4 | ADR-017: burst rule set (0.1 s of the node's rate per node; X4 FAIL at 1 s) | ADR-017 |
| F-4 | ADR-002/ADR-003: S16 INCONCLUSIVE recorded; dynamic splitting with a split-cost rule (wins when speeds differ, loses 1.2–6.5 % when equal); HTTP/2-only origins now use a pool per segment (5 connections, 13.08 MB/s vs 1 connection, 3.85 MB/s) instead of a single connection; JDK HttpClient silent SOCKS bypass recorded | ADR-002, ADR-003, ADR-019; §2 AD12, AD15 |
| F-4 | ADR-004: write → fdatasync → journal order, 2 s cadence, WAL kept per S2 and X2; `synchronous=FULL` for the tick; S2 INCONCLUSIVE pending power cuts; no thread interrupts (S2 defect 1) | ADR-004; Database_Design §7.1 |
| F-4 | ADR-006: X3 INCONCLUSIVE for phones recorded; pre-allocation rule stated | ADR-006 |
| F-4 | `STALL` redefined: silence timeout **and** minimum-speed watchdog; body read timeout required on every transport; streaming probe; If-Range and length-change rules; response classification with the captive-portal check before ETag/`If-Range` logic | API §2.1; System_Architecture §8.2; §10.3 SR-1 to SR-14 |
| F-5 (HIGH) | False sentence "the workspace spike resolved `okhttp-jvm` 5.3.2 … the version actually exercised" deleted; ADR-002 now states that no OkHttp code ran (Maven Central refused) and that OkHttp behaviour is untested; tests OT-1 to OT-6 added | ADR-002; PEP §6 RT-7; §10 |
| F-6 (HIGH) | FR-to-module trace for all 347 FRs; NFR trace; R5 items marked "architecture deferred" | §13.1, §13.4, §13.5 |
| F-6 | N-004 / FR-318 per-block checksums designed: `block_hash` entity in the tick transaction | §13.2; Database_Design §3, §4.4; ADR-004 |
| F-6 | Byte ledger flushed in the tick transaction instead of once per minute; remaining conflict with "exact" recorded as OD-1 | §13.3; §14; Database_Design §3, §4.8, §7 |
| F-7 (MEDIUM) | Status lines state that the Phase 8 entry condition is not met (D-075, approved by sponsor ruling D-078) | Headers of all Phase 9 files |
| F-8 (MEDIUM) | Security content beyond §24 removed and listed (11 items); every kept control mapped to a §24 item and NFR-SAF; full build plan §7.5/§9.3 citations removed; `security` module renamed `safety` | §9.0, §9.7; ADR-007, ADR-008, ADR-009, ADR-010, ADR-012, ADR-013, ADR-015; API header, §3.2, §5; PEP §3 |
| F-8 / sponsor brief | Licence-key entitlement module and entity removed (payment OUT OF CURRENT SCOPE) | §4; Database_Design §3 |
| F-13 (MEDIUM) | ADR-018 ad-block engine and ADR-019 proxy stack added; other missing ADRs scheduled with a release | ADR-018, ADR-019; §11 |
| F-14 (MEDIUM, Phase 9 part) | "Jetpack Security deprecated in 2025" marked UNVERIFIED and no longer used as a design reason | §9.1 |
| F-16 (LOW) | One credential-backup rule, following NFR-SAF-01 (auto-backup never holds secrets; user export only when passphrase-encrypted) | §9.1; Database_Design §1, §4.6, §8 |
| F-17 (LOW) | Webhooks specified (events, payload, retries); aria2 notification names filled from team3 line 153; request-size cap aligned with aria2's default | API §5.2, §5.4 |
| F-18 (LOW) | PB↔PS crosswalk added; PS governs where values differ | PEP §2 |
| — | Other changes: AD12, AD15, AD16 drivers; DR10, DR11; `engine-core` responsibilities; task states; open decisions OD-1 to OD-5; risks AR-R8 to AR-R10 | §2, §4, §5, §7, §12, §14 |

## 17. Alignment log (after correction round 1)

Alignment team: PM-1 with PR, AR and RD, 2026-11-18. Purpose: bring the Phase 8 and Phase 9 corrections, made in parallel, back into step. Decisions taken overnight are recorded for the sponsor in `PROJECT_CONTROL/Overnight_Open_Decisions.md` (none is a sponsor decision).

| Item | What changed | Where |
|---|---|---|
| FR renumbering (FR-001 to FR-381) | §13.1 re-run for all 381 FRs: release and priority from the current FR file; split FRs inherit the parent's module, R5/R5+ parts deferred; FR-348 given `engine-core`/`storage`/`scheduler`; FR-373 (Android TV) given `app`. Result: designed home for 313 of 381 (86/86 P0, 191/200 P1, 27/33 P2, 9/40 P3, 0/22 P4); all 92 FRs with R1 rows have a home | §13.1 |
| OD-1 byte ledger | Requirements now ask for bounded, crash-consistent accounting (what §13.3 can meet) | §13.3, §14, AR-R9 |
| OD-7 credential backup (review F-16) | Single rule CR-1 written identically in all files; FR list of user exports corrected (FR-258, FR-262, FR-265, FR-271, FR-356) | §9.1 |
| OD-3, OD-4 | Resolved for the sponsor's review (Safe Browsing part deferred; updater integrity = TLS + hash + Android's APK signature check) | §14, §13.4 |
| OD-6 B-0223 | Split per ADR-018: hosts-list R1 (FR-108), filter engine R2 (FR-116) | ADR-018 scope note |
| OD-8 FR-070 | FR-070 and its parts FR-357, FR-358 architecture deferred (`hosters`/`sync` outside Wave 1 depth) | §13.1 |
| §9.7 list | Copied for the sponsor's confirmation into `PROJECT_CONTROL/Overnight_Open_Decisions.md` | §14 OD-2 |
| Correction round 2 (re-review N-9) | Marker "provisional — overnight decision OD-n awaiting the sponsor", with the alternative it replaced, added here (§4 intro, §6, §9.1, all 11 rows of §9.7, §11 ADR index, AR-R9, §13.1 FR-070/357/358, §13.3, §13.4, §14) and in Database_Design (§1, §4.6, §7, §8, Limits), API_Specifications §5.1, Performance_Engineering_Plan §3, ADR-004, ADR-007, ADR-008, ADR-009, ADR-010, ADR-012, ADR-013, ADR-015, ADR-018 (those files have no correction log; their Status lines note the change). No design changed | listed |
| Correction round 2 (re-review N-12, wording only) | Header "Inputs used" and Arabic summary now state that the trace covers FR-001 to FR-381 | Header |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Module table row 16/21 `hosters`: "Must not" extended with the excluded circumvention functions; NFR-LEG-03 applies to every module and to the Extractor Pack. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## 18. Correction log — correction round 3 (Chief Architect, 2026-11-18)

Inputs: Decision_Log D-077, D-078, D-079; `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` §7 (C-1…C-18); `05_RED_TEAM/Red_Team_Report.md`; `03_TECHNICAL_RESEARCH/` proposals; DSK-008 dossier; SPIKES/SUMMARY.md; `07_FEASIBILITY/Circumvention_Exclusions.md` (kept unchanged).

| Item | Change | Where |
|---|---|---|
| D-078 | Every "provisional — overnight decision OD-n awaiting the sponsor" marker in Phase 9 files replaced by "overnight decision OD-n, approved by sponsor ruling D-078"; "D-075, pending sponsor review" replaced; OD-5 stays open (§14). Historical log entries (§16, §17) that quote the old marker are kept as history | All Phase 9 files and 11_UI_UX |
| C-1, RT-OBJ-009, D-077 | AR-R7 rewritten as an accepted D-077 risk; ADR-009 and ADR-015 no longer say "register"; ADR-015 item 9 refused-update fallback | §12; ADR-009; ADR-015 |
| C-6 (FR-302) | ADR-015 cited FR-302 for the updater's "release key, no downgrade" criterion; that criterion is FR-294 (C-0473, C-0475). FR-302's C-0515 "Rate this app" is hidden in the direct-APK build (no `market://` link under D-077) | ADR-015; §13.1 row FR-302 (module `app` added) |
| C-10 | Retry budget = count and minimum persistence time ≥ ADM's ≈ 34 min | §7; API §2.1c; Database_Design `task.retryEpisodeStartedAt` |
| C-12 | ADR-002 Option C: libcurl feasible on Android (FDM ships 8.7.1), rejected for cost. A-0221 / FR-350 conflict proposed to Phase 8 | ADR-002 |
| C-13 | ADR-005 Context, Option D and Risks; AR-R11 | ADR-005; §12 |
| C-15 | Performance sweep includes 32 connections | Performance_Engineering_Plan §4.2 |
| RT-OBJ-013 | 6 h fallback message; S6–S8 gate the R1a freeze | ADR-005; Development_Roadmap §4.0 |
| RT-OBJ-014 | Library-unavailable fallback rows; AR-R12 | ADR-002, -007, -010, -011, -019; §12 |
| DSK-008 C3 | aria2 defaults corrected in ADR-003 after re-reading the aria2 1.37.0 manual (1 connection per server; `--min-split-size` 20M, 1M–1024M; `--split` 5) | ADR-003 |
| D-079 | APK readings cited as class D; 1DM+ items confidence Low and "repackaged source"; API §4.4 rows support no release item until confirmed | ADR-005, ADR-007; API §4.4 |
| C-4 | FR-149 trace row carries the DRM-signal guard (Phase 8 FR text already changed by the circumvention correction) | §13.1 |
| Research proposals | Free-space pause (R-P2, SC-6): ADR-006, API §2.2, §7 PAUSED row. ADR-007 competitor engines (Engine_Design 5, P-5). ADR-008 POST-body and URI-grant risks (B-1, B-2). Conscrypt and AppAuth listed as decisions still without an ADR (ID-2). Live-recording case added to S6 (ADR-005) | ADRs; §7; §11 |
| ADR numbering | Unchanged (ADR-001…ADR-019). No new ADR: every change refines an existing decision | §11 |

### 18.1 Consistency re-check: System_Architecture ↔ Database_Design ↔ API_Specifications (round 3)

Method: script read of the three files (field names in the §13.1 trace against Database_Design; state names in §7 against Database_Design `task.state` and the API), then a hand check of the items below.

| Check | Result |
|---|---|
| Entities and fields named in §13.1 exist in Database_Design | Yes, except items explicitly marked "to design" (remote server profiles, private flag, recipe entity, tariff input) — consistent with §13.5 |
| Task states §7 = Database_Design `task.state` list | Yes (13 states; COMPLETED/FAILED/CANCELLED terminal in both) |
| LOW_SPACE pause | Added consistently: §7 PAUSED row, API §2.2 `freeSpace`, ADR-006 risk, Database_Design reason code |
| Retry budget | §7 sentence, API §2.1c and Database_Design `task.retryEpisodeStartedAt` agree (count **and** time) |
| `protocolSeen`, `destinationRef`, `expectedHash`, `hashState`, `callerPackage` | Present in System_Architecture and Database_Design; API passes them as parameters without naming the column (by design) |
| Credential rule CR-1 | Same wording in §9.1, Database_Design §4.6 and §8, UI S-14 (OD-7 approved by D-078) |
| Byte accounting | Bounded by one tick in §13.3, ADR-004 and Database_Design §7 (OD-1 approved by D-078) |
| Not fixed | NFR-COMP-06 and FR texts are Phase 8 files; any renumbering by the parallel Phase 8 correction requires §13.1 to be re-run — *done in the sync pass (§18.2)* |

### 18.2 Sync pass after Phase 8 correction round 3 (PM with the Chief Architect, 2026-11-18, evening)

| Item | Change | Where |
|---|---|---|
| FR-382…FR-384 added by Phase 8 | §13.1 trace re-run for FR-001…FR-384 with Python: priority and release re-read for every FR (213 changed); three new rows; three emptied FRs marked; FR-380 given a home (moved to R2); coverage line rewritten (315 of 381 with a home; 93 of 93 R1a/R1b FRs); FR-324 (N-111, now P1 R2) given a home in `updater` | §13.1 |
| D-083 (1) | N-111 / FR-324 stays limited to checking hashes and signatures of downloaded files and of the product's own updates (§24 file integrity); FR-383's check is the same hash and signing-certificate check as a full update. Nothing that judges whether third-party software is malicious is designed (DEFERRED, §25) | §13.1 rows FR-324, FR-383 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the Chief Architect role, consolidation team)

| Change | Where |
|---|---|
| §13.1 trace re-run for FR-001…FR-387 with Python (`/home/claude/work/d091/sa13.py`): priority and release re-read from Functional_Requirements.md for every FR (75 lines changed since the sync-pass run, which predated D-088); rows added for FR-385, FR-386, FR-387 (D-088); FR-211 marked emptied; coverage line rewritten: 383 active FRs, 316 with a designed home | §13.1 |
| D-091 rows: S-0100 loopback endpoint (FR-279, C6) sits with the local API surface of ADR-013 (reject web-page origins, non-loopback Host, state-changing GET); S-0101 helper-tool installer (FR-175) uses the same SHA-256 and signer check as the updater (ADR-015) for the Extractor Pack (ADR-009/010); S-0102 per-site certificate exception (FR-141) lives in the browser process (ADR-008) with a host + SHA-256 fingerprint store; S-0105 STUN / port check (FR-290) is an opt-in diagnostic that names the third-party service. No new module or ADR is needed | §13.1 (homes of the FRs) |
| D-091 (3): no XDM code enters the core (ADR-002 correction log) | ADR-002 |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where | BD-06 fix |
|---|---|---|
| Single certificate rule (D-093 (1)): R1a "allow this server once" per download; R2 per-site exception S-0102 as an explicit opt-in showing the fingerprint, removable; control rows added to the map | §9.0, §9.2 | F-3 |
| TLS 1.0/1.1 never enabled, with its tests; HTTPS trackers validated with the same rules | §9.0, §9.2 | F-5, F-6 |
| Default extraction limits written (size, ratio, entry count, nesting depth, directory depth, free-space margin) with their basis; fixtures in Testing_QA_Plan §6.5.1 | §9.3 | F-11 |
| Sanitiser: containment is a P0 R1a requirement with release-blocking test TC-01147 (D-093 (2)); redirect, intent and template names added; reserved device names | §9.0, §9.5 | F-12 |
| N-111 removed from the "architecture deferred" list: FR-324, P1, R2, home `updater` | §13.5 | F-10 |
| Updater row of the control map: same-key check (RTF-0006) | §9.0 | F-9 |
| Not edited: UA-4 report TL-2 (UA-4's file); §9.2 states how it is read | — | F-3 |

