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
| D. `specialUse` FGS for everything | No stated time limit | Purpose-justification type; enforcement on sideloaded apps UNKNOWN (BP §3.7); policy risk |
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
| Google tightens rules in Android 18 | Host abstraction keeps change local | Annual target review |

## Evidence

BC §2.1 V1–V14 and corrections C1, C9, C10, C16; BC §4 M2, M3, M6, M12; BC X11 (alarm-started service allowed within budget; boot-started `dataSync` not); T7 §1.3; T1 A525 (ADM uses a `dataSync` FGS).

## Revisit when

S6, S7 or S8 results arrive; Android 18 behaviour changes are published.
