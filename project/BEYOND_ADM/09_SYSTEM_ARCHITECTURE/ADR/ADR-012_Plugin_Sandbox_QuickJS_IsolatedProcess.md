# ADR-012 — Plug-ins: three tiers; JavaScript plug-ins in QuickJS-NG inside a basic `isolatedProcess`

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; scope reduced to basic isolation (review F-8) · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §3.12 (tiers T1–T3); BC M5, X9, C12; BB-L §5 (QuickJS-NG MIT); T3 (JDownloader plug-in model, LinkCrawler); T6 line 296; FR-182 (P1, R4: JavaScript extension system, in-app extension store, developer mode); FR-091, FR-137; Feature_Prioritization (B-0671 "Sandboxed plugin marketplace" DEFERRED). Limits: QuickJS-NG performance on low-end ARM UNKNOWN (BP §4); no prototype. Dedicated sandbox security research and supply-chain controls are DEFERRED (Research_Standards §25); this ADR covers only the structure and basic isolation.

**ملخص عربي.** الإضافات ثلاث طبقات: قواعد تصريحية (JSON) يفسّرها المحرك؛ سكربتات JavaScript تعمل في QuickJS-NG داخل عملية معزولة عادية حتى لا يوقف انهيارها أو استهلاكها للذاكرة التنزيلات؛ وحزم مرافقة كتطبيقات مستقلة. كل طلب شبكة من الإضافة ينفّذه المحرك الرئيسي، فيمرّ عبر البروكسي ومحدِّد السرعة. حُذفت في جولة التصحيح الأولى عناصر أمنية أُعيدت من أقسام مستبعدة: الوسيط بقائمة المضيفات المسموحة وسجل الاستدعاءات، والمستودع الموقَّع، وتحديثات بمفتاح offline. هذه مؤجلة بقرار صاحب المشروع.

## Context

- Users of JDownloader-class tools expect hoster and decrypter plug-ins and link-crawler rules (T3; BP §3.11). FR-182 schedules the JavaScript extension system for R4; crawler rules (FR-091) and userscripts (FR-137) arrive in R2.
- Board C asked to reconcile "never download executable code" with runtime-updated extractors (BC X9, C12).
- Target 34 requires dynamically loaded DEX/JAR/APK to be read-only; target 37 extends this to native libraries (BC M5; AD9).
- Android 17's memory limiter kills outlier processes (BC V16; AD8): a script engine should not share the download process.

## Options

| Option | For | Against |
|---|---|---|
| A. No plug-ins; everything in core releases | Simplest | Slow response to site changes; no community extension |
| B. DEX/JAR plug-ins loaded in-process | Full Kotlin power | Code-loading rules (AD9); a plug-in crash kills downloads; Play Protect risk |
| **C. Tiered: T1 declarative data, T2 JS in a separate `isolatedProcess`, T3 companion APKs** | Most needs met by data; script crashes and memory spikes contained; heavy engines isolated by Android's app boundary | Bridge API to design; JS performance on low-end |
| D. WebAssembly runtime | Language-neutral | Additional native runtime; no evidence gathered on Android runtimes |

## Decision

Option C.

| Tier | Runs where | What it can do | Update |
|---|---|---|---|
| T1 rules (URL patterns, site profiles, sniffing patterns, crawler rules, tracker lists) | Interpreter in core | Nothing beyond the rule schema | Rule files fetched over TLS, checked by hash (§24 file integrity), versions only move forward |
| T2 JS plug-ins (hosters, decrypters = link crawlers, event scripts; never captcha or challenge solvers, debrid unlockers or other access-control circumvention, NFR-LEG-03) | QuickJS-NG in `:sandbox` declared `isolatedProcess` | Ask the main process to fetch a URL; read the returned page; return links and headers. The process has no network or file access of its own | Installed by the user; developer mode with a warning (FR-182) |
| T3 companion APKs (Extractor Pack, optional aria2 bridge) | Own app, own UID | Versioned bound-service contract | Own APK |

Rules kept:

1. **Basic isolation:** T2 code runs only in `:sandbox`. A crash or out-of-memory there fails the plug-in call, not the downloads (AD8; System_Architecture §6 rule 3).
2. **Fetches by the main process:** every network request a plug-in asks for is executed by `engine-core` through `net`, so the user's proxy (ADR-019), network rules and rate limits apply, and bytes are counted (§13.3). Plug-ins never download file bytes themselves; they return links to the engine.
3. **Stability limits:** per-call time and memory limits stop a runaway script (memory budget, PEP §3).
4. **Platform compliance (AD9):** no native code from outside an installed APK; the core never loads DEX/JAR/APK dynamically; post-install files are stored read-only.
5. **Credentials:** cookies are given to a T2 plug-in only for a site where the user granted it (secure credential storage, §24; NFR-SAF-01).

Removed in correction round 1 (System_Architecture §9.7 items 3–4) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping the broker, call logging and signed plug-in repository): a broker enforcing a declared host allow-list and capability grants, call logging as a security control, a signed plug-in repository, offline-key-signed monotonic post-install updates.

## Consequences

- T2 plug-ins cannot download bytes themselves; they return links to the engine.
- Whether a plug-in may reach a given host is the user's choice at install time, not an enforced capability, until dedicated security work is reinstated.

## Risks

| Risk | Mitigation |
|---|---|
| A plug-in misuses cookies for a site the user granted | Per-site grant only; revocable in settings; dedicated controls DEFERRED (§25) |
| QuickJS-NG slow | Time limits; heavy work belongs in T3 |
| Isolated-process resource limits on OEM devices | Device test in S17 run |

## Evidence

BP §3.12; BC M5, X9, C12, V16; BB-L §5; T6 line 296 (YTDLnis separately updatable packages); FR-091, FR-137, FR-182; review F-8.

## Revisit when

FR-182 is scheduled in detail (R4); the sponsor reinstates dedicated security work (§25) or rules on §9.7 items 3–4.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- T2 tier row bounded: "decrypter" means link crawler; plug-ins that add access-control circumvention are refused by the signed repository (proposal, Legal_Restrictions_Report R10). Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |
| §9.7 consistency | The circumvention log's "refused by the signed repository" refers to a repository that was removed in correction round 1 (§9.7 item 4; OD-2 approved by D-078). Read it as: plug-ins that add access-control circumvention are not listed or offered by the project; there is no signed repository | System_Architecture §9.7 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
