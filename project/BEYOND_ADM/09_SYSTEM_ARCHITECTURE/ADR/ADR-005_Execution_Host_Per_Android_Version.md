# ADR-005 — Execution host chosen per Android version and trigger

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, pending device spikes S6, S7, S8
Inputs: BP §3.1, §3.7; T7 §1.2–1.5; BC V1–V14, C1, C9, C10, C16, M2, M3, M6, M12, X11. Limits: every behaviour here is from documentation; none was observed on a device; OEM behaviour is UNKNOWN.

**ملخص عربي.** المحرك لا يعرف من يشغّله. عند ضغط المستخدم «تنزيل» على Android 14 فأعلى نستخدم UIDT job مع قيد شبكة إلزامي. على Android 8–13 خدمة أمامية `dataSync`. البدء المجدول عبر منبه دقيق يبدأ `dataSync` ضمن حد 6 ساعات على Android 15 فأعلى، ثم إشعار «متابعة» بضغطة. لا نشغّل job وخدمة أمامية معاً. بعد إعادة التشغيل لا `dataSync`؛ إشعار بضغطة واحدة.

## Context

Platform rules (verified by Board C on 2026-11-18 from developer.android.com):

| Rule | Source |
|---|---|
| `dataSync`/`mediaProcessing`: 6 h per 24 h per type at target 35+; `onTimeout`, seconds to stop; timer resets when the app comes to the foreground | BC V1–V3 |
| Boot receiver cannot start `dataSync` at target 35+ | BC V4 |
| Background FGS start blocked except listed exemptions (exact alarm, notification interaction, battery exemption, …) | BC V6 |
| `systemExempted` is not a download host | BC V7, C9 |
| **Competitor practice (static APK reading, class D, D-079):** FDM 6.36.0 (target 36) and 1DM+ 20.0 (target 35; repackaged copy, confidence Low) run their whole engine in a `specialUse` FGS in a separate process, citing the 6 h `dataSync` cap; no competitor read uses UIDT. ADM 14.0.38 uses a `dataSync` FGS | FDM-0281, FDM-0282, ODM-1300, ODM-1334; T1 A525; Reliability_Recovery_Specification R-P1 |
| UIDT: Android 14+, `RUN_USER_INITIATED_JOBS`, only while visible, network constraint mandatory, notification mandatory, not subject to App Standby quotas | BC V8–V11, C1 |
| UIDT can be stopped; Task Manager Stop kills with no callback | BC V12 |
| Android 16: jobs continuing after hide and jobs alongside an FGS obey runtime quota; UIDT exemption undocumented | BC V13, M12 |
| Android 15: network outside valid lifecycle fails; stopped state cancels pending intents; Private Space stops apps on lock | BC M2, M3, M6 |

## Options

| Option | For | Against |
|---|---|---|
| A. One long-running `dataSync` FGS for everything | Simple; how ADM 14.0.38 works (`com.dv.get.Back`, type `dataSync`, T1 A525) | Breaks on Android 15+ after 6 h; cannot start from boot |
| B. WorkManager for all downloads | Jetpack-managed; persisted | No UIDT wrapper in Jetpack (BC V8); subject to quotas (Android 16 change affects WorkManager, BC V13) |
| C. UIDT only | Best fit for user-started transfers | Cannot be scheduled from alarm, boot or headless intent; Android 14+ only |
| D. `specialUse` FGS for everything | No stated time limit; what FDM and 1DM+ do (static reading) | Purpose-justification type; enforcement on sideloaded apps UNKNOWN (BP §3.7); Play reviewers read the subtype (BE-5) — less relevant while D-077 keeps us off Play; policy risk |
| **E. Pluggable host chosen per trigger and version, with a stoppable engine** | Each trigger uses the strongest legal host; engine survives any stop | More code paths; needs device matrix testing |

## Decision

Option E. Host matrix (BP §3.7, T7 §1.3, corrected by Board C):

| Trigger | Android 8–13 | Android 14 | Android 15–17 |
|---|---|---|---|
| User taps Download, app visible | FGS `dataSync` | UIDT job with network constraint | UIDT job with network constraint |
| Scheduled start or Wi-Fi returns | Exact alarm → FGS `dataSync` | Exact alarm → FGS `dataSync`; or persisted job with network constraint | Exact alarm → FGS `dataSync` within the 6 h budget, `onTimeout` hand-off; persisted job as second path |
| After reboot | Boot receiver → FGS | Boot receiver → FGS | No `dataSync` from boot; persisted job where the system re-runs it (UNKNOWN, S6), else one-tap "Resume downloads" notification |
| Mux, archive extraction | FGS `dataSync` | FGS `dataSync` | FGS `mediaProcessing` for media; UIDT or `dataSync` for the rest |
| Torrent seeding, very long queues | FGS `dataSync` | FGS `dataSync` | Opt-in `specialUse` mode only after S7, clearly user-controlled |
| Share from another app | Visible confirmation, then host by row 1 | same | same |

Supporting rules: always implement `onTimeout` (checkpoint, stop within about 1 s, post "Continue"); track the FGS budget ourselves; one job per network policy (unmetered / any); update estimated network bytes; never run a job and an FGS for the same work at once; rebuild alarms and jobs on every app start; detect Private Space and warn; reliability check-up in onboarding (notification permission, battery exemption, exact-alarm permission, OEM autostart steps from dontkillmyapp, self-test with `ApplicationExitInfo`). Live Update promotion only for the single top download, degrade silently.

## Consequences

- `engine-core` exposes a `HostLease`: start, revoke with deadline, and "lease lost" events. All hosts implement it.
- Network policy is a job-level property; changing "Wi-Fi only" on a running task reschedules it under another job.
- Dual-network bonding cannot rely on one job's network (BC C1); it is a separate later decision (S10).

## Risks

| Risk | Mitigation | Test |
|---|---|---|
| UIDT under Android 16 quota | FGS fallback | S6 |
| FGS loses network in deep Doze without battery exemption | Check-up asks for exemption | S7 |
| 6 h window semantics (sliding or fixed) unknown | Own tracker assumes the stricter reading | S7 |
| OEM swipe-away equals force stop | Rebuild on open; report missed starts | S8 |
| **UIDT path unproven in the market** (no competitor read uses it; C-13) | S6 is an entry condition of the R1a freeze; if UIDT fails on a declared device, the user-tap row falls back to FGS `dataSync` and the long-queue row to the opt-in `specialUse` mode | S6 |
| `specialUse` on a sideloaded, unverified build behaves differently from the documentation (D-077) | Opt-in only, user-controlled; S7 adds a check of a `specialUse` sideloaded build | S7 |
| 6 h limit ends a night window (RT-OBJ-013) | User-visible fallback "6-hour limit reached — tap to continue" (R1a entry condition); retry budget keeps the task resumable (API §2.1) | S7 |
| A multi-hour live recording under UIDT has no byte estimate and may be stopped as "ran longer than necessary" | Added as a case of S6 (3-hour HLS live recording, screen off) | S6 (Background_Execution §9; Media_Acquisition LV-6) |
| Google tightens rules in Android 18 | Host abstraction keeps change local | Annual target review |

## Evidence

BC §2.1 V1–V14 and corrections C1, C9, C10, C16; BC §4 M2, M3, M6, M12; BC X11 (alarm-started service allowed within budget; boot-started `dataSync` not); T7 §1.3; T1 A525 (ADM uses a `dataSync` FGS).

## Revisit when

S6, S7 or S8 results arrive (any UIDT failure on a declared device reopens the first row of the matrix); Android 18 behaviour changes are published.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-13 | Competitor `specialUse` practice recorded in Context and Option D; risk "UIDT path unproven in the market" with S6 as R1a-freeze gate; S7 `specialUse` sideloaded check | Reliability_Recovery_Specification R-P1 |
| RT-OBJ-013 | 6 h fallback message; S6–S8 before the R1a freeze | Red_Team_Report; Development_Roadmap §4.0 |
| Background_Execution §9; Media LV-6 | Live-recording case added to S6 | 03_TECHNICAL_RESEARCH |
| D-078 | "pending sponsor review" on D-075 replaced | D-078 |
