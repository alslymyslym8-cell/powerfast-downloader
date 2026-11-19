# Android API paper — Background execution

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | Team I (Android platform), with UA-10 (Deliverables_Map "Android API papers") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/research/team7_platform_tech.md` §1 (T7); `/home/claude/research/board_C_review.md` V1–V14, C1, C9, C10, C16, M1–M3, M6, M12, X11 (BC; **Board C corrections win**); `09_SYSTEM_ARCHITECTURE/ADR/ADR-005_Execution_Host_Per_Android_Version.md`; `System_Architecture.md` AD1–AD8, §8.1, §8.5 (SA); `SPIKES/DEVICE_SPIKE_REQUESTS.md` S6, S7, S8, S17; `team5_protocols.md` row 198 |
| Limits | Documentation only; no behaviour was observed on a device. OEM behaviour is UNKNOWN except for the dontkillmyapp.com ranking. Tags: **[V]** read on a primary page by Team 7 or Board C on 2026-11-18; **[K]** not verified; **[U]** looked for, not found. No code. |

**ملخص عربي.** لا توجد خدمة واحدة تعمل للأبد. على Android 15 فأعلى (target 35+) خدمة `dataSync` الأمامية لها 6 ساعات فقط في كل 24 ساعة، ثم يستدعي النظام `onTimeout` ويجب أن تتوقف خلال ثوانٍ وإلا يُقتل التطبيق. البديل لما يبدأه المستخدم هو «مهمة نقل بيانات يبدأها المستخدم» (UIDT) من Android 14، ولا تُجدول إلا والتطبيق ظاهر، ويجب أن تحمل قيد شبكة إلزامياً (تصحيح المجلس C1). على Android 16 تُحتسب المهام التي تستمر بعد إخفاء التطبيق أو تعمل بجانب خدمة أمامية من حصة وقت المهام. مستقبِل الإقلاع لا يستطيع تشغيل `dataSync`. «الإيقاف القسري» يلغي المنبهات، و Private Space يوقف التطبيق عند قفلها، والشركات المصنعة (هواوي، شاومي، ون بلس، سامسونج) تقتل التطبيقات بقوة. لذلك المحرك آلة حالات تُحفظ في قاعدة البيانات ويمكن إيقافها في أي لحظة، ويختار «المضيف» حسب الإصدار والمحفّز (ADR-005).

---

## 1. Foreground services

| # | Fact | Tag | Source |
|---|---|---|---|
| BE-1 | Target 35+: `dataSync` and `mediaProcessing` each get 6 h per 24 h, tracked per type, shared by all services of that type in the app. | [V] | BC V1 (fgs/timeout, updated 2026-11-16) |
| BE-2 | At the limit the system calls `Service.onTimeout(int, int)`; the service has a few seconds to stop. Google describes the failure both as a fatal `RemoteServiceException` and (service-types page, `mediaProcessing`) as an ANR: treat it as "the app dies". | [V] | BC V2, C10 |
| BE-3 | The timer resets when the user brings the app to the foreground. With the budget spent, starting another service of that type throws `ForegroundServiceStartNotAllowedException`. | [V] | BC V3 |
| BE-4 | Whether the 6 h window slides or resets at a fixed point is not documented. | [U] | T7 §1.5; S7 |
| BE-5 | `specialUse` needs `FOREGROUND_SERVICE_SPECIAL_USE` and a subtype property that Play reviewers read; no time limit is stated. On-device enforcement for sideloaded apps is unknown. | [V] / [U] | T7 §1.1; ADR-005 option D |
| BE-6 | `shortService`: about 3 minutes, not sticky, cannot start other services. | [V] | T7 §1.1 |
| BE-7 | `systemExempted` is listed for apps holding an exact-alarm permission, but **it is not a download host** (Board C correction C9). | [V] partial | BC V7, C9 |
| BE-8 | Android 14+: every foreground service, including WorkManager long-running workers, must declare a type. | [V] | T7 §1.1 |
| BE-9 | Android 12+: background FGS starts are blocked except listed exemptions: exact alarm firing, user interaction with a notification, battery-optimisation exemption, boot broadcasts (subject to BE-12), high-priority FCM, apps allowed to start activities from the background. | [V] | BC V6 (restrictions-bg-start, updated 2026-11-16) |
| BE-10 | Target 35+: `SYSTEM_ALERT_WINDOW` alone no longer exempts a background FGS start; a visible overlay window is also needed. | [V] | BC V5 |
| BE-11 | Android 17, all apps: background-audio hardening; a built-in player or audible completion alert needs a foreground service with the right capability. | [V] | BC M11, V17 |

## 2. Boot, stopped state, process lifecycle, Private Space

| # | Fact | Tag | Source |
|---|---|---|---|
| BE-12 | Target 35+: a `BOOT_COMPLETED` receiver cannot start `dataSync`, `camera`, `mediaPlayback`, `phoneCall`, `mediaProjection` or `microphone` services (`ForegroundServiceStartNotAllowedException`). | [V] | BC V4 |
| BE-13 | Android 15, all apps: when an app enters the stopped state (force stop), its pending intents are cancelled and `BOOT_COMPLETED` arrives only after the user launches the app again. Some OEM skins may treat swipe-away as force stop: board recollection, unverified. | [V] / [K] | BC M2 |
| BE-14 | Android 15, all apps: network requests begun outside a valid process lifecycle fail with host-lookup or socket errors. | [V] | BC M3 |
| BE-15 | Private Space (Android 15): apps installed there are stopped when the space is locked and cannot run foreground or background work. | [V] | BC M6 |
| BE-16 | Alarms are cancelled on shutdown; they must be rescheduled from a boot receiver (the app must have been launched once). | [V] | T7 §1.1 (alarms page) |
| BE-17 | Android 17, all apps: a system memory limiter kills outlier processes (`MemoryLimiter:AnonSwap` in `ApplicationExitInfo`). | [V] | BC V16 |

## 3. User-initiated data transfer (UIDT) jobs

| # | Fact | Tag | Source |
|---|---|---|---|
| BE-18 | Android 14 (API 34)+, plain `JobScheduler`, no Jetpack wrapper; needs `RUN_USER_INITIATED_JOBS` and `setUserInitiated(true)`. | [V] | BC V8 |
| BE-19 | Can be scheduled only while the app is visible or may start activities from the background; an activity in Recents does not count; otherwise `RESULT_FAILURE`. | [V] | BC V9 |
| BE-20 | **Mandatory network constraint**: a user-initiated job must declare a required network (`setRequiredNetwork` or `setRequiredNetworkType`); scheduling a job with a network constraint needs `ACCESS_NETWORK_STATE`. Team 7 had listed the setter as "allowed" only. | [V] | BC V10, C1, M1 |
| BE-21 | Not subject to App Standby quotas; maximum priority, cannot be changed; several can run at once; a notification via `setNotification()` in `onStartJob()` is mandatory; the job appears in Task Manager. | [V] | BC V11 |
| BE-22 | `setEstimatedNetworkBytes()` / `updateEstimatedNetworkBytes()` inform how long the job may run. | [V] | T7 §1.1 |
| BE-23 | Stop conditions: constraint lost, "ran longer than necessary", thermal, low memory; the system retries. `onStopJob()` is not guaranteed. Task Manager "Stop" kills the whole process with no callback and no reschedule. | [V] | BC V12 |
| BE-24 | Whether a persisted UIDT job re-runs after reboot without the app becoming visible. | [U] | T7 §1.5; S6 |

Consequence of BE-20 (Board C C1): "Wi-Fi only" versus "any network" is a job-level decision; a change of network policy on a running task means rescheduling under another job; a dual-network download cannot rely on one job's `getNetwork()` (ADR-005 Consequences; SA AD3).

## 4. JobScheduler and WorkManager on Android 16+

| # | Fact | Tag | Source |
|---|---|---|---|
| BE-25 | Android 16, all apps regardless of target: jobs started while the app is visible that continue after it is hidden, and jobs running concurrently with a foreground service, obey the job runtime quota. WorkManager and `DownloadManager` are affected. | [V] | BC V13 |
| BE-26 | The Android 16 page does not say whether UIDT jobs are exempt; the `JobInfo.Builder` reference says UIDT is not subject to quotas. The interaction must be tested. | [U] | BC V13 gap, M12; S6 |
| BE-27 | New stop reason `STOP_REASON_TIMEOUT_ABANDONED`; `JobScheduler#getPendingJobReasonsHistory` added. | [V] | BC V14 |
| BE-28 | WorkManager long-running workers can exhaust job quota on Android 16+; Google's own page points to a directly launched FGS or UIDT for user-triggered downloads; WorkManager is recommended for deferrable transfers under about 10 minutes. | [V] | T7 §1.1 |

## 5. Doze, App Standby, exact alarms

| # | Fact | Tag | Source |
|---|---|---|---|
| BE-29 | In Doze: network suspended, wake locks ignored, jobs and WorkManager deferred, standard alarms deferred. | [V] | T7 §1.1 |
| BE-30 | `setAndAllowWhileIdle()` / `setExactAndAllowWhileIdle()` fire at most once per 9 minutes per app; `setAlarmClock()` always fires. | [V] | T7 §1.1 |
| BE-31 | An app exempt from battery optimisation may use the network and hold partial wake locks in Doze; request with `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Play restricts who may ask; off-Play this is not enforced (inference). | [V] / inference | T7 §1.1 |
| BE-32 | Whether an FGS alone keeps network access in deep Doze without the exemption. | [U] | T7 §1.1; S7 |
| BE-33 | Target 31+: an exact alarm needs `SCHEDULE_EXACT_ALARM` or (33+) `USE_EXACT_ALARM`. `SCHEDULE_EXACT_ALARM` is not pre-granted on fresh installs at target 33+; the user grants it. `USE_EXACT_ALARM` is restricted by Play policy to alarm/calendar apps. | [V] | T7 §1.1 |
| BE-34 | Exact alarms are unaffected by FGS launch restrictions, so an alarm may start an FGS (within the 6 h budget). An alarm cannot schedule a UIDT job, because the app is not visible (BE-19). | [V] | T7 §1.1; BC V6, X11 |

## 6. OEM background killers

| Fact | Tag | Source |
|---|---|---|
| dontkillmyapp.com ranking (worst first): Huawei, Xiaomi, OnePlus, Samsung (5/5); Meizu, Asus, Ulefone, Oppo (4/5); Wiko, Lenovo, Vivo, realme, Motorola, Blackview, Tecno (3/5); Sony, Unihertz (2/5); Pixel/AOSP, Nokia, HTC 0. The site offers a per-vendor API with user instructions and a benchmark app. | [V] | T7 §1.1 (fetched 2026-11-18) |
| Exact per-OEM settings paths (autostart, "no restrictions", lock in recents) for HyperOS, One UI 7/8, ColorOS, EMUI/HarmonyOS in 2026. | [U] | T7 §1.1; BC M23 |
| UIDT and Live Update behaviour on HyperOS, EMUI, ColorOS is undocumented. | [U] | T7 §1.4 |
| Some vendor skins add their own install scanners and confirmation timers for sideloaded APKs. | [K] board recollection | BC M23 |

Tecno and Infinix matter for the target market (T7 §8.3 item 6); Tecno is rated 3/5.

## 7. Notifications

| Fact | Tag | Source |
|---|---|---|
| Live Updates need `POST_PROMOTED_NOTIFICATIONS`, `setOngoing(true)`, a title, `setRequestPromotedOngoing`, an allowed style (standard, BigText, Call, Progress, Metric), no custom `RemoteViews`, not colorized, not a group summary, channel not `IMPORTANCE_MIN`. Downloads are not named as appropriate or inappropriate; OEMs may add criteria. | [V] | T7 §1.1 |
| `POST_NOTIFICATIONS` is a runtime permission from Android 13; if denied, FGS/UIDT notifications still appear in Task Manager but not in the shade. | [K] | T7 §1.1 |

## 8. Execution-host decision (consistent with ADR-005)

This paper adopts ADR-005 Option E without change. Summary of the host matrix (full table in ADR-005 "Decision"):

| Trigger | Android 8–13 | Android 14 | Android 15–17 |
|---|---|---|---|
| User taps Download, app visible | FGS `dataSync` | UIDT + network constraint | UIDT + network constraint |
| Scheduled start / Wi-Fi returns | Exact alarm → FGS `dataSync` | Exact alarm → FGS; or persisted job | Exact alarm → FGS within 6 h budget, `onTimeout` hand-off; persisted job as second path |
| After reboot | Boot receiver → FGS | Boot receiver → FGS | No `dataSync` from boot; persisted job if it re-runs (S6), else one-tap "Resume downloads" notification (BC C16) |
| Mux / extraction | FGS `dataSync` | FGS `dataSync` | FGS `mediaProcessing` (separate 6 h budget) |
| Seeding / very long queues | FGS `dataSync` | FGS `dataSync` | Opt-in `specialUse` only after S7 |
| Share from another app | Visible confirmation sheet, then row 1 | same | same |

Rules carried from ADR-005 and SA: implement `onTimeout` (checkpoint, stop within about 1 s, post "Continue"); never run a job and an FGS for the same work (BE-25); rebuild alarms and jobs on every app start (BE-13); engine requests only inside a job, an FGS or while visible (BE-14, SA AD5); detect Private Space and warn (BE-15); reliability check-up in onboarding (notification permission, battery exemption, exact-alarm permission, OEM steps from the dontkillmyapp API, `ApplicationExitInfo` self-test).

## 9. Media and live-recording specifics (input to the Media Acquisition Specification)

- A live recording has no known byte count, so `setEstimatedNetworkBytes()` (BE-22) cannot be accurate. Whether the system then stops the job as "ran longer than necessary" (BE-23) is UNKNOWN. **Proposal:** add a live-recording case to S6 (a 3-hour HLS live recording under UIDT with screen off). Listed in the hand-off report.
- A scheduled live recording (wait for a premiere) starts from an alarm and therefore runs under FGS `dataSync`; on Android 15+ it shares the 6 h budget with every other alarm-started download.
- Muxing after a download runs under `mediaProcessing` on Android 15+ (its own 6 h budget), in process `:media` (ADR-011).

## 10. Device tests this paper depends on

| Test | Question | Status |
|---|---|---|
| S6 | UIDT across manufacturers; reboot restoration; Android 16 quota interaction | Requested, not run |
| S7 | FGS network in deep Doze; sliding or fixed 6 h window; clean `onTimeout` | Requested, not run |
| S8 | Swipe-away versus force stop per OEM; rebuild time | Requested, not run |
| S17 | Android 17 memory limiter with browser + torrent + FFmpeg | Requested, not run |
