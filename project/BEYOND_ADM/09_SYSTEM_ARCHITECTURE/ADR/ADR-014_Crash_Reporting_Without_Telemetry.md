# ADR-014 — Crash reporting without telemetry: opt-in ACRA to a self-hosted endpoint, user sees the report first

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; hosting jurisdiction open (BC M22)
Inputs: BP §3.2 module 17, §4, §9.5; T7 §6.1, §6.3 item 3; BC M22; onedm_android_apk.md line 2312 ("no Crashlytics; diagnostics switch off by default"). Limits: ACRA licence Apache-2.0 is tagged [K] in T7 (not re-read by a Board); no back end chosen.

**ملخص عربي.** لا تحليلات ولا تتبع. تقارير الأعطال مغلقة افتراضياً أو يُسأل المستخدم عند أول عطل، وتُرسل عبر ACRA إلى خادم نملكه بعد أن يرى المستخدم التقرير. لا معرّفات جهاز، لا IP مخزَّن، والروابط والأسماء والمسارات تُنقَّح. بديل offline: تصدير التقرير كملف.

## Context

- Privacy by default: no ads SDK, no analytics, no account (T7 §6.3 item 2).
- Stability target proposal: crash-free ≥ 99.8%, ANR < 0.1% (BP §7.3) — measurable only from opt-in reports.
- A hosted account can be closed by de-risking like a payment account (BC M22).
- 1DM+ ships with no Crashlytics and diagnostics off by default (`onedm_android_apk.md` line 2312).

## Options

| Option | For | Against |
|---|---|---|
| A. Firebase Crashlytics | Mature dashboards | Google account and SDK; device identifiers; conflicts with privacy stance; Huawei devices without GMS |
| **B. ACRA, opt-in, to self-hosted endpoint; local export alternative** | No third-party tracking; user reviews content | We operate a back end; small sample bias |
| C. Self-hosted Sentry | Rich grouping | Heavier server; SDK size |
| D. No crash reporting; local logs only | Maximum privacy | No stability measurement |

## Decision

Option B, with Option D's local export always available. Content: stack trace, app and OS version, device model class, process name, last N event-log lines after redaction. Redaction removes URLs, filenames, paths, cookies, headers and anything from the credential vault; the user sees the final text and can edit or cancel. No device identifiers; the endpoint does not store IP addresses. `ApplicationExitInfo` data (kill reasons) is included only as reason codes. Aggregate crash-free figures are labelled "from users who opted in".

## Consequences

- `diagnostics` owns a redaction function tested with fixtures containing secrets.
- Back-end hosting location and operator to be decided (open item, sponsor).

## Risks

| Risk | Mitigation |
|---|---|
| Too few reports to see problems | In-app "send diagnostic bundle" from error screens |
| Redaction misses a secret | Allow-list approach: only listed fields leave the device |
| Host account closed | Endpoint URL in signed config; export-to-file fallback |

## Evidence

T7 §6.1 (ACRA can post to a self-hosted back end [V]); T7 §6.3 item 3; BP §9.5; BC M22; onedm_android_apk.md line 2312.

## Revisit when

Hosting decision; Phase 8 stability requirements.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |
