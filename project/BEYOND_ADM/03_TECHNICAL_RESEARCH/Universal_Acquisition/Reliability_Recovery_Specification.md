# Reliability and Recovery Specification — Universal Acquisition (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 Technical Research (Wave 1, download module), research layer under Phase 9 (ADR-004, ADR-005, ADR-006, ADR-016, ADR-017; System_Architecture §7, §8.2, §10.3, §13.2–13.3; API §2.1, §2.1b) |
| Owner role | UA-9 (Deliverables_Map item 8) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Entry condition | Phase 2 needs an approved Tier 1 list; not met (fast track D-075, sponsor review pending) |
| Inputs used | `team7_platform_tech.md` (T7) §1–3, §8; `board_C_review.md` (BC) V1–V19, M1–M6, M12; `/home/claude/project/SPIKES/SUMMARY.md`, S2, X2, X3, X5, X6 RESULT.md, `DEVICE_SPIKE_REQUESTS.md`; APK readings `team1_adm_android.md` (T1), `onedm_android_apk.md` (ODM), `fdm_android_apk.md` (FDM), `turbodm_android_apk.md` (TDM), `torrent_apps_apk.md`; `team2_idm_1dm.md` (T2); `team4_android.md` (T4); `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` (FR-003, FR-006, FR-010, FR-013, FR-019, FR-318, FR-319, FR-327, FR-328, FR-332, FR-333, FR-348), `Performance_Standards.md` (PS-06, PS-07, PS-08, PS-13, PS-15), `Non_Functional_Requirements.md` (NFR-REL, NFR-STO); `Test_Case_Inventory_staging.csv` |
| Limits | Every Android behaviour here is from documentation verified by Board C, or from static APK readings; none was observed on a device. Spike numbers come from a Linux VM with JDK clients (SUMMARY.md). No real power cut has been run. OEM behaviour is UNKNOWN until S6–S8 |

## ملخص عربي

هذه الوثيقة تحدد كيف ينجو التنزيل من كل ما يمكن أن يقطعه: قتل العملية، وانقطاع الكهرباء، وانتهاء صلاحية الرابط، وأخطاء الخادم، وبوابات الدخول في شبكات الفنادق والمقاهي، وامتلاء الذاكرة، وحدود Android على العمل في الخلفية. الأساس مثبت جزئياً: في تجربة S2 قتلنا المحمّل 1,306 مرة ولم يفسد أي ملف من 55، لكن قطع الكهرباء الحقيقي لم يُجرَّب بعد ويحتاج جهازاً. أهم ما وجدناه في هذه المرحلة: (1) تطبيقان منافسان (FDM و 1DM+) يشغّلان التنزيل كله في خدمة أمامية من نوع specialUse داخل عملية منفصلة، بنص صريح يقول إن dataSync لم يعد يصلح للتنزيلات التي تتجاوز 6 ساعات، بينما قرارنا الحالي يجعل specialUse اختيارياً ومحصوراً؛ و ADM و Turbo ما زالا على targetSdk 34 فلم يواجها حد الست ساعات بعد؛ (2) لم نجد أي منافس يستخدم مهام UIDT، فنحن أول من يعتمد عليها ويجب اختبارها جيداً على أجهزة المصنّعين؛ (3) خطة المعمارية لا تذكر قيد «الذاكرة غير منخفضة» على المهام ولا مراقبة المساحة أثناء التنزيل بعتبة إيقاف، وهما موصى بهما في تقرير الفريق 7. التغييرات المقترحة في القسم 11.

## 1. Scope and principles

This specification covers resume and journaling, power-cut and process-kill recovery, link expiry and refresh, retry and back-off, captive portals, storage-full handling, network changes and Android background limits. It does not repeat Phase 9 decisions; it states the failure model, the required recovery behaviour, the evidence, and the gaps.

Principles (all already in Phase 9; restated because every rule below depends on them):

1. **The process can die at any instant with no callback** (BC V12: Task Manager Stop kills with no callback and no reschedule). Every recovery starts from persisted state only (ADR-004; System_Architecture §7).
2. **The journal never runs ahead of durable data**: write → fdatasync → commit (ADR-004 Decision 1). S2's negative control shows the order is load-bearing: journal-ahead corrupted 6 of 7 files (S2 "Negative controls").
3. **A lost execution lease is never a failure** (System_Architecture §7): it becomes WAITING_HOST and resumes from the journal.
4. **No silent wrong file**: a byte is kept only if it is proved to belong to the same resource version (If-Range, block ledger, overlap check). Doubt goes to the user, not to the file.
5. **Every loop is bounded**: every retry path draws on a budget (SR-2).

## 2. Failure model

| # | Event | What Android or the server does | Detection at next opportunity | Required recovery | Evidence | Tests |
|---|---|---|---|---|---|---|
| F-1 | Process killed (`kill -9`, OEM killer, memory limiter, Task Manager Stop) | No callback (BC V12); Android 17 memory limiter can kill (BC V16) | `ApplicationExitInfo` reason at next start (System_Architecture §8.2 step 11) | RUNNING → WAITING_HOST; resume from committed offsets; tell the user why (FR-348 [A-0048]; NFR-REL-07) | S2: 1,306 kills, 55/55 SHA-256 match; re-download per kill median 0.80 s, p90 1.80 s | TC-01062, TC-01066, TC-00504, TC-00610 |
| F-2 | Power cut or hard reboot | Page cache lost; storage may or may not honour fdatasync | Journal and block ledger at boot | Trust committed offsets; re-check last committed blocks; roll back to first mismatch (§13.2) | NOT RUN: a VM cannot cut power; S2 crash-model check found 0 violations in 31 jobs (code follows the order; device behaviour unknown) | TC-01063, TC-00609 |
| F-3 | Reboot (clean) | Target 35+: boot receiver cannot start `dataSync` (BC V4); Android 15: after a force stop, `BOOT_COMPLETED` arrives only after the user opens the app (BC M2) | Boot receiver or first app open | One-tap "Resume downloads" notification; persisted job where the system re-runs it (UNKNOWN, S6) (ADR-005) | BC V4, M2 | TC-00137, TC-00508 |
| F-4 | `dataSync` FGS reaches 6 h / 24 h (target 35+) | `onTimeout`; a few seconds to stop, else the app dies (BC V1, V2) | `onTimeout` callback | Checkpoint, stop within about 1 s, post "Continue"; own budget tracker (ADR-005) | BC V1–V3 | RT-3 (PEP §6) |
| F-5 | UIDT job stopped (constraint lost, thermal, low memory, Android 16 quota) | Job stop reason; Task Manager Stop gives no callback (BC V12, V13, M12) | Stop reason; `getPendingJobReasonsHistory` (BC V14) | Checkpoint; WAITING_NETWORK or WAITING_HOST; reschedule under the same network policy | BC V8–V14 | TC-00508, TC-00610 |
| F-6 | Swipe from Recents on some OEMs equals force stop | Stopped state cancels pending intents and alarms (BC M2) | App open | Rebuild alarms and jobs on every start (ADR-005); report missed starts | Board member recollection, unverified (BC M2); S8 | TC-00634 |
| F-7 | Network lost, or Wi-Fi ↔ cellular switch | Sockets reset; Android 15: requests outside a valid lifecycle fail like network errors (BC M3) | Network callback; read errors | Pause affected segments; resume within PS-13 once a validated network matches the task's policy (FR-006 [A-0047]; NFR-REL-10) | T7 §8.2 target < 3 s (proposal) | TC-00635, TC-00511, TC-00590 |
| F-8 | Captive portal or expired voucher | HTML login page returned with 200, or redirect, instead of the file | Classification row 2 (§8.2) and the network's captive-portal capability | Discard body, never write, never restart; WAITING_NETWORK; open sign-in; resume after re-validation (FR-333) | X5: 22 injected pages over 10 downloads, 10/10 intact (HTML-200 style only) | TC-00617 |
| F-9 | Link expired (signed URL, one-time link, session cookie gone) | 401, 403, 410, or a redirect to a page | Classification row 9 | NEEDS_USER (LINK_EXPIRED) or automatic refresh by recipe/pack; accept the new link only after a same-resource proof | T2 I-012 (IDM refresh); T1 #24 (ADM refresh) | TC-00640, TC-00651, TC-00616 |
| F-10 | Resource changed on the server | 200 to `If-Range`, or new validator or length | Classification rows 4–5 | RESOURCE_CHANGED → NEEDS_USER; never mix versions | S2: 7 jobs finished on a changed version, all correct; without If-Range 1 of 2 mixed | TC-00505, TC-00607 |
| F-11 | Server inconsistency (length changes while If-Range is ignored; wrong Content-Range) | Endless retry risk | Classification rows 3–4 | Re-probe once; RETRY_WAIT; after 3 [estimate] mismatches → FAILED SERVER_INCONSISTENT | S2 defect 2 | TC-00603 |
| F-12 | Slow-loris or stalled server | Bytes trickle, silence timer never fires | Speed-floor watchdog | Close the connection (no interrupt), return range to scheduler (API §2.1b) | S2 defect 3: 41 s instead of ~6 s | TC-00604 |
| F-13 | Disk full / quota / folder missing | `ENOSPC` or write error; sparse files reserve nothing (X3) | Write error; free-space monitor | Checkpoint; NEEDS_USER (DISK_FULL); no data loss; resume after space is freed (§6) | X3; FR-013 | TC-00645, TC-00528 |
| F-14 | Removable media removed or SAF grant lost | Write errors; persisted URI grant invalid (T7 §2.1) | Write error; grant check at start | Resumable error (NFR-STO-05); ask to re-pick folder | T7 §2.4 | TC-00532 |
| F-15 | Thermal pressure | UIDT may be stopped for thermal (BC V12) | Thermal status | Lower connections and heavy work (NFR-BAT-03) | — | TC-00520 |
| F-16 | Private Space locked | Apps there are stopped (BC M6) | Detection at start | Warn at onboarding (ADR-005) | BC M6 | — |

## 3. Resume and journaling (RR-1)

| ID | Rule | Phase 9 anchor | Research addition |
|---|---|---|---|
| RR-1.1 | Checkpoint about every 2 s and on every state change: all active segments' committed offsets, block checksums and byte-ledger deltas in one SQLite WAL transaction with `synchronous=FULL` | ADR-004 Decisions 2–4 | Stricter than competitors read: IDM saves "several times a minute" (T7 §3.1 [V]); aria2 control file every 60 s by default (T3 line 165). X2 measured 0.53 ms p95 per tick for 8 × 32 segments on the VM; phone eMMC fsync latency is the open number (X2 point 4) |
| RR-1.2 | On resume: trust committed offsets only; file length ≥ largest committed end; re-check the last committed blocks; send `If-Range` on every range | ADR-004 Decision 5; §8.2 steps 12–13 | Sparse holes read as zeros, so length is not proof of data (X3 point 3) |
| RR-1.3 | Verified resume (overlap re-fetch and comparison) after a long gap, a link change or with no strong validator | FR-327 (N-003); §8.2 step 14 | IDM offers "ignore file modification time" because some servers change timestamps on every request (T2 I-011): with Last-Modified only, verified resume is the safe equivalent |
| RR-1.4 | Queue state (order, states, per-task settings, schedules, user-paused flags) is part of the same journal | FR-348 [A-0061] | aria2 session file (`--save-session`) is the reference behaviour (T3 line 166) |
| RR-1.5 | Torrent resume data saved on the same tick | ADR-004 Decision 6; ADR-007 | — |
| RR-1.6 | Byte accounting is crash-consistent and bounded (one tick may be uncounted) | §13.3; OD-1 (provisional, awaiting the sponsor) | — |

## 4. Power-cut and process-kill recovery (RR-2)

**What is proved (VM):** the write → fdatasync → journal order gives byte-identical files across 1,306 `kill -9` cycles, sizes 1 MiB–2 GiB, with fault injection; the harness detects planted defects (S2). **What is not proved:** that phone storage honours fdatasync, and that SQLite WAL survives a power cut on cheap devices (ADR-004 Limits; S2 Verdict).

| ID | Rule | Evidence or test |
|---|---|---|
| RR-2.1 | No thread interrupt touches file I/O; stop by flags and by closing network streams | S2 defect 1 (4 of 15 cost-round runs crashed); SR-1; TC-00602 |
| RR-2.2 | Block ledger detects storage that lied about sync, and corrupted blocks on a bad SD card; only those blocks are re-fetched | FR-318 (N-004); RT-11; TC-00609 |
| RR-2.3 | The crash-model check runs on every journal write in the test harness, including the first | S2 defect 6; SR-12 |
| RR-2.4 | Device acceptance: 50 power cuts per S2 device run, 200 before each major release, on a removable-battery device and a cheap device; 0 corrupted files; record data re-downloaded per cut, time from boot to resume, checkpoint p95 on the device flash | DEVICE_SPIKE_REQUESTS S2; PS-06, PS-07, PS-08; TC-01063 |
| RR-2.5 | If device fsync p95 makes a 2 s FULL checkpoint exceed PS-08, raise the interval adaptively, then fall back to `synchronous=NORMAL` (an older offset only means more re-download) | ADR-004 Decision 4; X2 point 1 |
| RR-2.6 | At next start, read `ApplicationExitInfo`, mark each interrupted task with the cause and the last checkpoint time; run the survival self-test on request | FR-319 (N-008); TC-00610, TC-01066 |

## 5. Link expiry and refresh (RR-3)

| ID | Rule | Rows → FR | Competitor reference | Evidence or test |
|---|---|---|---|---|
| RR-3.1 | 401/403/410, or a redirect from the file URL to an HTML page, on a task that worked before → LINK_EXPIRED, checkpoint, no bytes written | A-0135 → FR-018 | ADM status "link is outdated - need to refresh it" (T1 #24) | §8.2 row 9; TC-00650 |
| RR-3.2 | Manual refresh: reopen the remembered origin page in the built-in browser; the next download of the same name is offered as the new address; or the user pastes a URL | A-0142, A-0143 → FR-006 | IDM: opens the original page, waits for the user to trigger the download, captures the new link and asks if unsure (T2 I-012); ADM remembers the source page (T1 #24) | TC-00640 |
| RR-3.3 | Accept a new link only if it serves the same resource: same length and a matching strong validator, else an overlap comparison of already-written bytes (N-003); a different file is refused and the partial data kept | A-0142, A-0143 → FR-006 | — | FR-327; TC-00611, TC-00640 |
| RR-3.4 | Automatic refresh: replay the stored capture recipe (origin page and steps) in the WebView; ask the user only for captcha or login; for media variants call the Extractor Pack `refresh` | A-0144, A-0145 → FR-019; N-002 → FR-332 | 1DM+ and EagleGet "automatic refresh" (evidence likely) | ADR-010; API pack `refresh`; TC-00651, TC-00616 |
| RR-3.5 | Signed links: read expiry hints (query parameters such as an expiry time) when present and refresh before expiry when the task is queued for later | R-0052 → FR-041 | Amazon S3 user guide (row source) | Provisional; no test case yet beyond TC-00071 |
| RR-3.6 | Change URL, headers or proxy mid-download without losing verified bytes | A-0146 → FR-019 | Ghost Downloader 3 (row source) | NFR-DATA-04; TC-00525 |

## 6. Storage-full and storage-loss handling (RR-4)

| ID | Rule | Anchor | Research addition |
|---|---|---|---|
| RR-4.1 | Pre-flight: free space including temporary and merge overhead with a margin; FAT32 4 GiB limit; name legality | ADR-006; API `preflight` (NO_SPACE, FILE_TOO_LARGE_FOR_FS) | ADM warns that > 4 GB needs exFAT/NTFS (T1 A204) |
| RR-4.2 | Reserve real space where the back-end allows (fallocate, `StorageManager.allocateBytes`); sparse otherwise | SR-14; X3 (fallocate 4 GiB 0.009 s; sparse reserves 0 bytes) | ADM tip: turn off empty-file creation if large files hang before start (T1 A203) — reservation can itself stall on some storage; time it (PS-20, S19) |
| RR-4.3 | During transfer, monitor free space; pause the task (not fail) at a threshold that leaves the device usable; offer "free up space" | **Not in Phase 9** (gap) | T7 §2.3 item 6: watch free space, pause at a threshold, surface the free-up action, and set "storage not low" on jobs |
| RR-4.4 | A write error with no space → checkpoint first, then NEEDS_USER (DISK_FULL); data already synced is kept; resume after space returns gives a SHA-256 match | §7 NEEDS_USER; FR-013 [A-0092] | TC-00645 |
| RR-4.5 | Removable media unplugged or grant lost → resumable error; re-validate grants at every start; never store a bare path | NFR-STO-05; ADR-006 (`destinationRef`) | T7 §2.4: users unplug OTG drives mid-write |
| RR-4.6 | On FAT/exFAT or providers that are not seekable: temp-then-join or few ordered segments; the join verifies by hash | NFR-STO-04; ADR-006 | X3 cannot answer this; S1 and S19 device runs |

## 7. Retry and back-off (RR-5)

**Policy per error class** (defaults are Phase 10 values; this table fixes the shape).

| Class | Examples | Wait rule | Budget effect | Other action |
|---|---|---|---|---|
| Transient transport | Reset, mid-body cut, DNS failure, TLS handshake timeout | Exponential with full or decorrelated jitter, capped (FR-010 [R-0041]) | Counts | After repeated resets on one host, reduce its connection count (ADR-003 Decision 3) |
| Throttling | 429, 503 | `Retry-After` when given overrides the computed wait (FR-003 [A-0064]) | Counts | With mirrors, switch at once and demote this mirror for the `Retry-After` time (X6 point 3) |
| Stall | Silence > read timeout; speed below floor | Immediate reconnect of that range; back-off if it repeats | Counts | Range returns to the scheduler (work-stealing) |
| Server inconsistency | Wrong Content-Range start; length change with unchanged validator | Re-probe once, then back-off | 3 [estimate] consecutive → FAILED | SR-2 |
| Not retryable | Resource changed; auth required; link expired; captive portal; disk full; proxy cannot be honoured | No automatic retry | Does not count | NEEDS_USER or WAITING_NETWORK |
| Network absent | No validated network matching the policy | Wait for the network callback, not a timer | Does not count | Resume within PS-13 |

| ID | Rule | Evidence |
|---|---|---|
| RR-5.1 | Waits are jittered so many tasks do not retry in step after a network returns | FR-010 [R-0041] (AWS architecture blog, row source) |
| RR-5.2 | The default budget must persist at least as long as ADM's: ADM gives up after 128 errors with a 16 s pause after each (about 34 minutes of persistence at minimum); 1DM+ retries 999,999 times every 5 s; Turbo 5 trials; aria2 5 tries. Express the budget as a count and a minimum persistence time | T1 A196, A197; ODM-1354; TDM-0022; T3 line 52 |
| RR-5.3 | "Always retry" (1DM+) stays opt-in with its warning about data and battery waste, and still never loops on a length change | ODM-0079; SR-2 |
| RR-5.4 | Retries run only inside a valid execution lease: Android 15 fails network requests begun outside a valid process lifecycle with host-lookup or socket errors that look like network faults (BC M3). A cached-process retry timer must not fire transfers | BC M3; ADR-005 |
| RR-5.5 | Timer-based queue retry (Turbo "Retry Queue on Time Interval") is not relied on: Turbo itself warns that interval retries are not guaranteed on newer Android with the screen off (TDM-0023). Use persisted jobs with network constraints instead | TDM-0019, TDM-0020, TDM-0023; ADR-005 |
| RR-5.6 | Trickle mode switches on below a measured speed: one connection, long timeouts, small ranges, checkpoint after every small piece | FR-328 (N-006); API §2.1b trickle values; TC-00612 |

## 8. Captive portals and vouchers (RR-6)

| ID | Rule | Evidence or gap |
|---|---|---|
| RR-6.1 | Classify the portal before any ETag or `If-Range` logic: HTML content type or HTML magic bytes for a non-HTML resource → portal suspect | X5 (an ETag-first engine would restart from zero on every portal hit); SR-8 |
| RR-6.2 | Use the network's captive-portal capability and the "validated" state as a second signal; pause every task on that network, open the sign-in page, resume on re-validation | FR-333 (N-007); device test, not run (X5 Limits) |
| RR-6.3 | Voucher expiry mid-download (common on paid Wi-Fi) looks like F-8 on the next range: the same classification applies; no HTML byte is ever written | FR-333; TC-00617 |
| RR-6.4 | Untested portal styles must be covered before R2: 302 redirect to another host; portal that labels HTML as `application/octet-stream` (magic-byte sniff needed); TLS interception (certificate error → never bypass, §9.2) | RT-9 (PEP §6); X5 Limits |

## 9. Android background limits (RR-7)

### 9.1 Platform rules that shape recovery (verified by Board C from developer.android.com)

| Rule | Consequence for recovery | Source |
|---|---|---|
| `dataSync` and `mediaProcessing`: 6 h per 24 h per type at target 35+; `onTimeout` with seconds to stop | Checkpoint and stop on `onTimeout`; never assume a long single session | BC V1–V3 |
| Boot receiver cannot start `dataSync` at target 35+ | Boot resume is a notification or a persisted job | BC V4 |
| UIDT: Android 14+, only while visible, network constraint mandatory, notification mandatory, not subject to standby quotas | User-started transfers run as UIDT; the network policy is a job property | BC V8–V11, M1 |
| Android 16: jobs that continue hidden and jobs alongside an FGS obey the runtime quota; UIDT interaction undocumented | Do not run a job and an FGS for the same work; test UIDT under Android 16 (S6) | BC V13, M12 |
| Stopped state cancels pending intents; Private Space stops apps on lock | Rebuild alarms and jobs at every start; warn | BC M2, M6 |
| Requests outside a valid lifecycle fail | Every engine request inside a lease (RR-5.4) | BC M3 |

### 9.2 What competitors do (static readings)

| App | Target SDK | Download host | Separate process | Boot | Source |
|---|---|---|---|---|---|
| ADM 14.0.38 | 34 | FGS `dataSync` (`com.dv.get.Back`) | Not stated | BOOT_COMPLETED receiver; "auto-start service after turning on phone" | T1 A493, A525, A526, A277 |
| 1DM+ 20.0 (repackaged copy) | 35 | FGS **`specialUse`** ("can run for days … over 100 GB"), process `:DownloadService` | Yes | BOOT_COMPLETED and QUICKBOOT_POWERON | ODM-1300, ODM-1334, ODM-1302 |
| FDM Android 6.36.0 | 36 | FGS **`specialUse`**: "downloads … could take more than 6 hours to complete, so dataSync is not suitable anymore" | Yes (`:service`) | BOOT_COMPLETED, QUICKBOOT_POWERON, POWER_CONNECTED | FDM-0281, FDM-0282, FDM line 52 |
| Turbo DM 8.05 | 34 | FGS `dataSync`; WorkManager present; warns interval retries are unreliable with the screen off | No | No app boot receiver | TDM-0126, TDM-0235, TDM-0023 |
| Flud 1.8.3.1 / tTorrent Lite 1.8.3 | 29 / 30 | Service with persistent notification, no FGS type | — | tTorrent: two boot receivers | torrent_apps_apk lines 95, 423 |
| Any Android app in Team 4's group | — | No app found using UIDT jobs | — | — | T4 line 1327 |

Reading: ADM and Turbo target 34, so the 6 h `dataSync` cap (target 35+) has not yet reached them. The two competitors that target 35/36 moved the whole engine to `specialUse` in a separate process. Nobody uses UIDT. Our plan (ADR-005) is the first to rely on UIDT for user-started transfers and keeps `specialUse` as an opt-in for seeding and long queues after S7. That is the compliant path, but it is unproven in the market, so the S6–S8 device runs are a gate, not a formality. Whether sideloaded `specialUse` use faces enforcement is UNKNOWN (BP §3.7 as cited by ADR-005).

### 9.3 Rules

| ID | Rule | Anchor | Tests |
|---|---|---|---|
| RR-7.1 | Host per trigger and Android version (UIDT / FGS `dataSync` / alarm-started FGS / notification) | ADR-005 matrix | TC-00508, TC-00563 |
| RR-7.2 | `onTimeout` and every job stop: checkpoint within the stop window, post "Continue" | ADR-005 | RT-3 |
| RR-7.3 | Rebuild alarms and jobs at every app start; read `ApplicationExitInfo`; explain the stop in Arabic with the OEM step (dontkillmyapp) | ADR-005; FR-319 | TC-00610, TC-01066 |
| RR-7.4 | Onboarding reliability check-up: notification permission, battery exemption, exact-alarm permission, OEM autostart, short screen-off self-test | ADR-005; FR-319 | TC-00610 |
| RR-7.5 | The engine runs with a stoppable `HostLease`; FGS start in the background only under a listed exemption | ADR-005; BC V6 | TC-00634 |

## 10. Network change recovery (RR-8)

| ID | Rule | Anchor | Tests |
|---|---|---|---|
| RR-8.1 | On loss of the bound network, checkpoint and move affected tasks to WAITING_NETWORK; do not count against the retry budget | §7; RR-5 | TC-00635 |
| RR-8.2 | On a new validated network, resume only tasks whose policy allows it (Wi-Fi only, unmetered, roaming) and only after re-validating the captive-portal state | FR-031; RR-6.2 | TC-00051, TC-00661 |
| RR-8.3 | Segments re-open on the new network with fresh DNS on that network; every resumed range carries `If-Range` | T7 §3.1 (bind DNS too) | TC-00511, TC-00590 |
| RR-8.4 | With a VPN active, binding to an underlying network bypasses the VPN: off by default with a privacy warning | T7 §3.3 item 7 | TC-00671 |

## 11. Proposed changes to Phases 8–10 (not applied)

| ID | Target | Proposed change | Evidence |
|---|---|---|---|
| R-P1 | ADR-005 (Context and Risks) | Record that FDM 6.36.0 (target 36) and 1DM+ 20.0 (target 35) run their whole engine in a `specialUse` FGS in a separate process, citing the 6 h `dataSync` cap, and that no competitor uses UIDT. Add a risk "UIDT path unproven in the market" with S6 as gate, and add to S7 a check of how a `specialUse` sideloaded build behaves | FDM-0281, FDM-0282, ODM-1300, ODM-1334; T4 line 1327 |
| R-P2 | ADR-006 / API `storage` / System_Architecture §8.2 | Add in-transfer free-space monitoring with a pause threshold and the "storage not low" job constraint | T7 §2.3 item 6 |
| R-P3 | FR-003, API §2.1 (retry budget) | Default retry budget = count **and** minimum persistence time not shorter than ADM's (128 × 16 s ≈ 34 min) | T1 A196, A197 |
| R-P4 | FR-019 / FR-041 | Add an acceptance criterion for RR-3.5 (pre-emptive refresh of signed links queued for later) or record it as P2 | R-0052 |
| R-P5 | Testing plan | Add a device check that a retry timer in a cached process does not start transfers outside a lease (BC M3) | BC M3 |

## 12. Not investigated / unknown

- Real fsync behaviour of phone storage under power loss; WAL power-loss behaviour on cheap devices (S2 device part).
- OEM behaviour of UIDT, FGS in Doze, swipe-away (S6, S7, S8).
- Whether the system re-runs persisted jobs after reboot without opening the app (ADR-005 "UNKNOWN, S6").
- Enforcement of `specialUse` for sideloaded apps.
- Captive-portal styles other than HTML-200 (RT-9).
