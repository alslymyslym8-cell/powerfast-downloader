# ADR-018 — Ad-block engine: own hosts-list matcher in R1; adblock-rust filter engine behind an interface from R2

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — aligned after correction round 1 (alignment team, OD-6). Revised after independent review (correction round 1), new ADR (review F-13) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: FR-108 (P0, R1: pop-up blocker; ad blocker with hosts, network and cosmetic filters, row B-0223; default filter sources with auto-update, B-0224), FR-103 (P0, R1, includes ADM-0396 "Ad blocker is outdated" banner), FR-116, FR-128, FR-132 (P1, R2: filter subscriptions, per-site disable, hosts management, element hiding); baseline rows B-0221, B-0223, B-0224, ADM-0396 (`/home/claude/out/baseline_master.csv`); `team1_adm_android.md` A363–A365, A399, A400, A549; `onedm_android_apk.md` ODM-0122, ODM-0310, ODM-0370–ODM-0380; `team6_media_capture.md` lines 181–184, 311–312, 354, 367; BB-L §5 line 294 (adblock-rust MPL-2.0); BP licence table line 485; ADR-008. Limits: no engine was prototyped or measured; adblock-rust has no official Android binding (T6 line 311); AdblockAndroid's maintenance state is unclear (T6 line 312). Ad blocking is a product feature here, not security research (no malicious-URL protection is designed).

**ملخص عربي.** في الإصدار الأول نطابق ADM: حجب بقوائم hosts (قائمة مضمّنة ومصادر يحررها المستخدم وتحديث تلقائي كل عدد من الأيام ورسالة «مانع الإعلانات قديم») بمطابِق نكتبه بأنفسنا بـ Kotlin داخل عملية المتصفح. من الإصدار الثاني نضيف قواعد الشبكة والفلاتر التجميلية بصيغة EasyList/uBO عبر محرك adblock-rust (ترخيص MPL-2.0) خلف واجهة، مع غلاف JNI نكتبه نحن. AdblockAndroid مرفوض لأن صيانته غير واضحة وترخيصه LGPL.

## Context

- ADM 14.0.38 blocks ads in its browser with a hosts file only: bundled `res/raw/alive_hosts.txt`, user-editable host sources, auto-update every N days, "Ad blocker is outdated" message, import/export (T1 A363–A365, A399, A400, A549, "confirmed from APK strings"; A549 "inferred from code strings"). This is the T0 part of B-0223 and ADM-0396 (both P0, R1).
- 1DM+ manages hosts files and filters, with hosts sources, whitelist and "skip ad blocker scriptlets in Cloudflare challenge frames" (ODM-0122, ODM-0310, ODM-0370–ODM-0380). The baseline text of B-0223 also names network-rule and cosmetic filters from 1DM and Brave (T1 tier, not ADM).
- WebView has no extension API; blocking is done in `shouldInterceptRequest` and cosmetic rules by injecting CSS/JS (T6 lines 182, 367; ADR-008).
- Engines: adblock-rust (Brave), network + cosmetic, uBO syntax, MPL-2.0, active, no official Android/Kotlin binding, JNI wrapper needed (T6 line 311; BB-L line 294 "usable; file-level copyleft"); AdblockAndroid, C++ from brave/ad-block, LGPL-2.1, activity unclear (T6 line 312).

## Options

| Option | For | Against | Licence |
|---|---|---|---|
| **A. Own hosts-list matcher (Kotlin, pure JVM) in `:browser`** | ADM parity (T0); no native code; small; easy to test on a JVM | Hosts lists only: no path rules, no cosmetic filters | Own code |
| **B. adblock-rust through our own JNI wrapper, behind an `AdBlockEngine` interface** | EasyList/AdGuard/uBO syntax, network + cosmetic + scriptlets (T6 lines 181–184); active upstream | Native library per ABI and 16 KB alignment (AD10); JNI wrapper to write and maintain; MPL-2.0 duties for modified files | MPL-2.0 |
| C. AdblockAndroid | Ready WebView integration | Maintenance unclear; LGPL-2.1 (relinking duty for a closed app) | LGPL-2.1 |
| D. GeckoView with uBlock Origin | Full extension | Rejected in ADR-008 (50–80 MB per ABI, memory on 2 GB devices) | MPL-2.0 / GPL-3.0 (uBO) |

## Decision

A for R1, B from R2, both behind one `AdBlockEngine` interface in `browser` (process `:browser`).

1. **R1 (FR-108, FR-103):** hosts-list matching of request hosts in `shouldInterceptRequest`; bundled default list plus user-editable sources; auto-update every N days through the core download engine (so proxy, network rules and byte accounting apply); "list is outdated" banner when the last update is older than the interval (ADM-0396); pop-up blocking through WebView's window-opening controls (B-0221); per-site disable. Lists are stored in `browser.db` and as files in app-private storage.
2. **R2 (FR-116, FR-128, FR-132):** adblock-rust behind the same interface for network rules, cosmetic filters (CSS injection by `evaluateJavascript`), filter subscriptions ("Subscribe" links), element-hiding picker. The hosts matcher stays as the fallback when the native library cannot load.
3. Licence handling: adblock-rust files are used unmodified where possible; any modified MPL file is published (BP licence notes, MPL-2.0); the notices screen lists it (DR7).
4. Matching runs off the WebView's UI thread; the matcher's memory counts against the `:browser` budget (PEP §3).

**Scope note for Phase 8:** B-0223 is one P0/R1 row that combines ADM's hosts blocking (T0) with 1DM's network and cosmetic filters (T1). Split by the alignment team (decision OD-6) (overnight decision OD-6, approved by sponsor ruling D-078; it replaced keeping all of B-0223, filter engine included, in R1): the hosts-list part is P0/R1 in FR-108; the filter-engine part is R2 in FR-116.

## Consequences

- A fourth native library from R2 (DR10 updated); alignment check applies.
- Filter-list downloads are ordinary engine tasks of kind "system", visible in data usage.

## Risks

| Risk | Mitigation |
|---|---|
| JNI wrapper effort or adblock-rust API changes | Interface; hosts matcher fallback; pin a version |
| Large filter lists cost memory on 2 GB devices | Low-memory mode: hosts lists only, or reduced list set (PEP §7) |
| Requests not visible to `shouldInterceptRequest` (service workers) | Same limit as capture (ADR-008, S5); cosmetic rules cover part of it |
| Default list source becomes unavailable | Several default sources; bundled fallback list |

## Evidence

T1 A363–A365, A399, A400, A549; ODM-0122, ODM-0310, ODM-0370–ODM-0380; baseline B-0221, B-0223, B-0224, ADM-0396; T6 lines 181–184, 311–312, 354, 367; BB-L §5 line 294; BP licence table line 485; FR-103, FR-108, FR-116, FR-128, FR-132.

## Revisit when

R2 planning (JNI wrapper estimate); S5 capture results; adblock-rust publishes an Android binding.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
