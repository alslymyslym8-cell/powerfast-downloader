# Overnight Open Decisions — alignment after correction round 1

| Field | Value |
|---|---|
| Phase | Alignment of Phases 8–10 after correction round 1 (fast track D-075, download module only) |
| Owner role | PM-1 (project manager), with PR (requirements), AR (architecture) and RD (roadmap) |
| Date | 2026-11-18 |
| Status | DRAFT — aligned after correction round 1. Final-check sync (2026-11-18, NF-1, wording and references only): §2 test-case row re-synced to the inventory. Fast track D-075, not yet reviewed. *Every choice below was made overnight by the alignment team.* **Sync pass (2026-11-18, evening): sponsor ruling D-078 (17:47) approved OD-1, OD-2, OD-3, OD-4, OD-6, OD-7 and OD-8; OD-5 stays open until the device tests (S6–S8, S18)** |
| Inputs used | `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` (F-1…F-21); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §9 (correction log); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §9.7, §13.3, §14–§16; ADR-015, ADR-018; `/home/claude/project/SPIKES/SUMMARY.md` and S2 RESULT; Research_Standards §24, §25; Decision_Log D-073, D-076 (as cited in the brief and the documents above) |
| Limits | Decisions were taken to make the files agree with each other and with the sponsor's rulings (security limited to the six §24 essentials; payment out of scope). No new research and no device test. Where a choice depends on a later device test (S10, S15), that is said. Platform behaviour of the package installer is tagged [K] in the architecture (known, not re-read) |


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## ملخص عربي

(تحديث المزامنة مساء 18-11-2026: وافق صاحب المشروع على OD-1 إلى OD-4 وOD-6 إلى OD-8 بالقرار D-078؛ يبقى OD-5 مفتوحاً حتى اختبارات الأجهزة.) هذا الملف يجمع القرارات التي اتخذها فريق المواءمة ليلاً حتى تتفق ملفات المرحلتين 8 و 9 بعد جولة التصحيح الأولى، وكلها بانتظار قرار صاحب المشروع ولا يُعدّ أيٌّ منها موافقة منه. اخترنا في كل تعارض القراءة الأقرب إلى قراراته (الأمن مقتصر على البنود الستة في §24، والدفع خارج النطاق) وإلى الأدلة: (1) حساب البايتات «محدود بنقطة حفظ واحدة ومتسق بعد الانهيار» بدل «دقيق تماماً»، لأن تجربة S2 أثبتت أن القتل المفاجئ قد يُضيّع ما بعد آخر نقطة حفظ؛ (2) قاعدة واحدة لكلمات المرور في النسخ الاحتياطي: لا تدخل نسخ Android أبداً، ولا تدخل ملف تصدير إلا باختيار المستخدم وبكلمة مرور تشفّره؛ (3) زر Safe Browsing مؤجَّل لأنه ليس من البنود الستة؛ (4) المحدِّث يعتمد على TLS ومطابقة البصمة وتحقّق Android نفسه من توقيع الحزمة، دون سلسلة توقيع إضافية؛ (5) مانع الإعلانات: قوائم hosts في الإصدار الأول ومحرك الفلاتر في الثاني؛ (6) وحدة المزامنة والمستضيفات مؤجلة معمارياً. وفي آخر الملف قائمة البنود الأحد عشر التي حُذفت من المعمارية لأن صاحب المشروع استبعد العمل الأمني المتخصص، لتأكيده.

## 1. Decisions

Numbering follows System_Architecture §14 (OD-1 to OD-5); OD-6 to OD-8 are new. OD-5 (default speed floor and watchdog window) stays open for Team K after device tests and is not decided here. **OD-5 is still OPEN after D-078** (sponsor item; needs S6–S8 and S18 device results).

### OD-1 — Byte ledger: "exact" or "within tolerance"

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | FP §5.2 and FR X-7 said byte accounting "must be exact in R1"; NFR-DATA-03 and PS-15 (a) said "within a tolerance fixed after measurement"; the corrected design (System_Architecture §13.3) commits the ledger in the checkpoint transaction and cannot record bytes received between the last checkpoint and a hard kill |
| Options | (a) bounded by one checkpoint interval, crash-consistent, never double-counted; (b) (a) plus reconciliation with the platform's per-app traffic counters after a kill (correction rows marked "estimated"); (c) keep "exact" and write durably on every socket read |
| Choice | **(a) now; (b) decided after device test S10** |
| Reason | The loss of up to one checkpoint after `kill -9` is a measured fact: spike S2 (1,306 kills over 55 downloads) re-fetched a median of 0.80 s and p90 of 1.80 s of transfer per kill, because no write can follow a hard kill. (c) conflicts with the checkpoint cost budget (PS-08) and the 2 s cadence S2 and X2 support. The requirements now say what the design can meet; nothing is counted twice and committed counts are never lost |
| Files changed | `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` (X-7, correction table); `Non_Functional_Requirements.md` (NFR-DATA-03); `Performance_Standards.md` (PS-15); `Feature_Prioritization.md` (§5.2); `13_ROADMAP/Dependency_Map.md` (§8.1, §8.4); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` (§12 AR-R9, §13.3, §14) |

### OD-7 — Credential backup rule (review F-16)

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | NFR-SAF-01 allowed secrets in an opted-in, password-protected user export; the earlier architecture excluded them from all backups; after correction round 1 NFR-SAF-01, System_Architecture §9.1 and Database_Design §4.6 agreed in substance but used different words ("export password" vs "passphrase-encrypted"), and three FRs still contradicted the rule (plain CSV password export in FR-117; "continue without encryption" saving raw passwords in FR-278; cloud backup simply excluding credentials in FR-356) |
| Options | (a) the NFR-SAF-01 rule, written once and used everywhere; (b) exclude credentials from every backup and export |
| Choice | **(a), as single rule CR-1:** credentials (passwords, tokens, cookies) never enter Android auto-backup or device-to-device transfer and never appear in plain text in any export; a user-initiated export includes them only when the user opts in ("include passwords") and sets an export password, which encrypts them (key derived from that password; restoring asks for it); restoring any other backup marks credentials "needs re-entry" |
| Reason | It is the rule NFR-SAF-01, System_Architecture §9.1 and Database_Design §4.6 already agree on; it keeps the T1 behaviour users expect (1DM ODM-1045, ODM-1084) and stays inside §24 "secure credential storage" |
| Files changed | `Non_Functional_Requirements.md` (NFR-SAF-01); `Functional_Requirements.md` (FR-117, FR-278, FR-356); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` (§9.1, with the corrected list of user exports FR-258, FR-262, FR-265, FR-271, FR-356); `Database_Design.md` (§1, §4.6, §8); `11_UI_UX/UI_UX_Specification.md` (S-12, S-14); `12_TESTING/Quality_Acceptance_Standards.md` (§2 item 8) |

### OD-3 — Safe Browsing toggle in FR-115 (baseline row B-0215)

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | B-0215 "Save-Data header and Safe Browsing toggle" (P1, R2) sits in FR-115; Safe Browsing as a WebView security policy was removed from the architecture (§9.7 item 1) |
| Options | (a) keep the toggle as a plain browser setting; (b) mark the Safe Browsing part out of current scope (DEFERRED) and keep Save-Data |
| Choice | **(b)** |
| Reason | Safe Browsing is malicious-URL protection. It is not one of the six §24 essentials (credential storage, safe network connections, authentication compatibility, basic data protection, file integrity, archive extraction), and dedicated security research is DEFERRED (D-073, D-076, §25). The app leaves the WebView's own default unchanged and builds no toggle. The Save-Data header is ordinary behaviour and stays |
| Files changed | `Functional_Requirements.md` (FR-115 statement and criterion); `Feature_Prioritization.csv` (B-0215 rationale); `System_Architecture.md` (§14); test cases with a Safe Browsing check retired (`Test_Case_Inventory_staging.csv`, see §2) |

### OD-4 — "Signed updater" in NFR-COMP-06 vs the removed signed-manifest chain

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | NFR-COMP-06 required "the in-app signed updater"; the signed update manifest, pinned keys, key rotation and endpoint pinning were removed (§9.7 items 5–6) |
| Options | (a) keep only APK signature verification by Android itself, plus TLS and the SHA-256 match against the update manifest; (b) reinstate a signed manifest (supply-chain work); (c) defer the updater's integrity entirely |
| Choice | **(a)** |
| Reason | Android's package installer itself refuses an update not signed with the installed app's certificate [K: platform behaviour, not re-read]; relying on it is not dedicated security work. The SHA-256 match is the §24 "file integrity" item (NFR-SAF-05) and TLS is "safe network connections" (NFR-SAF-02). (b) is supply-chain security, DEFERRED by §25. (c) would leave the P0 updater (C-0473) without an integrity check that §24 already covers. A detached per-APK signature on the download page is also DEFERRED |
| Files changed | `Non_Functional_Requirements.md` (NFR-COMP-06 and its acceptance); `PRD.md` (risk 13); `Feature_Prioritization.md` (§5.2); `13_ROADMAP/Dependency_Map.md` (§5, §8.1, §10); `13_ROADMAP/Release_Strategy.md` (release integrity, download page); `System_Architecture.md` (§13.4, §14); `ADR/ADR-015_Self_Updater_Signed_Manifest.md`. **Correction (RD, correction round 2, 2026-11-18):** the Release_Strategy entry above was not true when written — §6 still prescribed a manifest signed with an offline key and two pinned keys (re-review claim #20, FAILED). Release_Strategy §5–§8, Maintenance_Strategy §2.2/§5/§6, Testing_QA_Plan and Development_Roadmap were aligned to this choice only in correction round 2; list of removed items: `13_ROADMAP/Development_Roadmap.md`, Correction log |

### OD-6 — Ad-block row B-0223 (P0, R1)

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | B-0223 "Ad blocker (hosts, network and cosmetic filters)" combines ADM's hosts blocking (T0) with 1DM/Brave filter rules (T1); ADR-018 meets the first in R1 and the second in R2 and asked Phase 8 to split the row |
| Options | (a) split: hosts-list part P0/R1, filter-engine part R2; (b) keep the whole row in R1 (adblock-rust and a JNI wrapper in the MVP) |
| Choice | **(a)**, per ADR-018 |
| Reason | The T0 rule only requires ADM parity in R1, and ADM blocks with hosts files only (T1 A363–A365, cited in ADR-018). A native filter engine in R1 would add a fourth native library and its 16 KB alignment work to the MVP for a T1 capability |
| Files changed | `Functional_Requirements.md` (FR-108 statement and criterion; FR-116 statement and new criterion); `Feature_Prioritization.csv` (B-0223 rationale; the row stays counted once); `ADR/ADR-018_Ad_Block_Engine.md` (scope note) |

### OD-8 — FR-070 (sync/hosters) beyond Wave 1 depth

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

| Field | Content |
|---|---|
| Decision needed | FR-070 (A5 other P1 features) has an R2 row (now split to FR-357) although its modules `hosters`/`sync` are outside Wave 1 depth and have no ADR |
| Options | (a) mark the architecture deferred and keep priority and release; (b) design `hosters`/`sync` now; (c) move the R2 row to a later release |
| Choice | **(a)** |
| Reason | Wave 1 depth stops before `hosters`/`sync` (System_Architecture §13.1); changing priorities is a Phase 8 re-run, not an alignment task |
| Files changed | `Functional_Requirements.md` (FR-070, FR-357, FR-358 "Architecture: DEFERRED"); `System_Architecture.md` (§13.1); `13_ROADMAP/Dependency_Map.md` (§9 open-node column) |

### OD-2 — Items removed from the architecture (System_Architecture §9.7)

**Sponsor ruling: APPROVED (D-078, 2026-11-18 17:47).**

Kept as AR left it: none reinstated. The list is copied in §3 below for the sponsor's confirmation.

## 2. Alignment results recorded with these decisions

| Item | Result |
|---|---|
| FR trace (System_Architecture §13.1, Dependency_Map §9) | All 381 FRs traced (FR-001…FR-381). Designed home: 313 of 381; architecture deferred: 68 (R5/R5+, P4, and `hosters`/`sync`). *Sync pass: FR-001…FR-384 (381 active); designed home 315 of 381; deferred 66* |
| Test cases (`Test_Case_Inventory_staging.csv`) | 1,099 cases TC-00001…TC-01099: 805 active (PLANNED), 294 RETIRED with a reason (none deleted). P0: 330 of 330 row-named criteria have a real test design (314 round-2 designs, 13 older specific cases, 3 older scoped facet cases that do test them); the final check's random sample of 40 P0 criteria graded 38 GOOD, 2 PARTIAL, 0 POOR. P1: about 183 of 200 FRs have a real design (153 round-2, 30 older specific); 13 have only an OUTLINE design; 4 (FR-041, FR-087, FR-168, FR-283) still have only older generic shared facet cases. P2–P4: 81 FRs (28 P2, 31 P3, 22 P4) have no case; that deferral needs the sponsor's explicit acceptance. 300 of 381 FRs cite cases. No case has been run (counted with Python from `Test_Case_Inventory_staging.csv` and `Functional_Requirements.md`, 2026-11-18, final-check sync after `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_10_Final_Check.md` NF-1). Round 1 had 1,084 cases (794 active, 290 retired); round 2 rewrote 465 cases and added TC-01085…TC-01099 *Sync pass: 1,117 cases (767 active, 49 HELD, 301 RETIRED); P2–P4 deferred by D-083 (2).* |
| Scope-driven retirements | 41 cases whose steps checked Safe Browsing and JavaScript-bridge settings (OD-3; §9.7 items 1–2) and TC-00575 (fuzzing of exported components) were retired and replaced by TC-01083 (scripted intent tests, NFR-SAF-04) and TC-01084 (WebView file/content access and mixed content, NFR-SAF-02) |

## 3. Removed overnight because the sponsor excluded dedicated security work — for his confirmation

Copied from `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §9.7 (AR, correction round 1). Each item can be reinstated only on the sponsor's instruction (Research_Standards §25).

| # | Removed item | Where it was | Origin | Reason | What remains |
|---|---|---|---|---|---|
| 1 | Safe Browsing switched on as a WebView security policy | ADR-008 Decision | Full build plan §7.5 | Malicious-URL protection is DEFERRED (§25) | Nothing at architecture level. Note: FR-115 (P1, R2) contains a baseline row "Save-Data header and Safe Browsing toggle"; whether that row is in scope under §25 is a Phase 8 / sponsor question (§14 OD-3) |
| 2 | "No `addJavascriptInterface` on arbitrary origins" WebView rule | ADR-008 | Full build plan §7.5 | WebView hardening beyond NFR-SAF-02, which names only file access off and mixed content blocked | File and content access off; mixed content blocked |
| 3 | Plug-in broker with declared host allow-list, capability grants and call logging; "malicious plug-in" risk handling | ADR-012; §6; PEP §3 | BP §3.12; review F-8 | Sandboxing is DEFERRED (§25); FP defers B-0671 "Sandboxed plugin marketplace" | Basic isolation: `:sandbox` `isolatedProcess`, fetches done by the main process (for proxy and rate limits), per-call time and memory limits for stability |
| 4 | Signed plug-in repository; offline-key-signed post-install updates of plug-ins and of the pack's Python files (BP §3.12 rules) | ADR-012; ADR-009 rule 7; ADR-010 update policy; ADR-015 consequences | BP §3.12, §9.1 | Supply-chain security is DEFERRED (§25) | Platform rule AD9 (dynamically loaded code read-only) as compliance |
| 5 | Update manifest signed with an offline key, two pinned public keys, key rotation | ADR-015 | BP §9.1 "other keys" row; full build plan §9.3 | Supply-chain security is DEFERRED (§25) | TLS (NFR-SAF-02) and APK hash match (NFR-SAF-05); user confirms each install; the platform requires an update to carry the installed app's signing certificate [K: platform behaviour, not re-read] (§14 OD-4) |
| 6 | Certificate pinning of our update and manifest endpoints | §9.2 | Full build plan §7.5 | Beyond NFR-SAF-02 | Platform trust store |
| 7 | Separate LAN "add-only" RPC token (SABnzbd pattern); failed-token back-off per client; POLICY_BLOCKED and abuse RATE_LIMITED errors | ADR-013; API §5.1, §5.3 | Full build plan §7.5 | Hardening beyond NFR-SAF-02 (off by default, authenticated, LAN-bound) | Off by default, loopback default, mandatory token, optional TLS |
| 8 | "Intent-spoofing" framing of input checks; citations of the full build plan §7.5 for intent validation, downgrade and sanitiser | §8.1, §9.2, §9.5 | Full build plan §7.5 | Threat-model content (§25) | The same checks stay only where a §24 item or a functional requirement needs them (NFR-SAF-02, -04, -06; FR-024; API §4.5) |
| 9 | `Entitlement` (licence keys) module (BP §3.2 no. 19 slot) and `entitlement` entity | §4 intro; Database_Design §3 | BP §3.2 | Payment is OUT OF CURRENT SCOPE (§25) | Nothing. The purchase part of ADM-0492 (in FR-270) has no module (§13) |
| 10 | ADR-015 option D wording "needs a security decision (full build plan §9.3 item 7)" | ADR-015 | Full build plan §9.3 | Excluded source | Option D kept as an option, rejected on reach and need for root/Shizuku |
| 11 | "Only on this network" torrent binding cited to the full build plan §7.5 | ADR-007 | Full build plan §7.5 | Excluded source | Kept as a network rule (A3/A4 FRs), cited to the requirements instead |

**Sponsor action requested:** confirm the removal of each of the 11 items, or name the items to reinstate. **Done: OD-2 approved by D-078 — the 11 items stay removed.**

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| D-078 recorded: OD-1, OD-2, OD-3, OD-4, OD-6, OD-7, OD-8 APPROVED by the sponsor; OD-5 OPEN until device tests; §3 removal list confirmed through OD-2 | Header, Arabic summary, each OD heading, §1 intro, §3 |
| §2 trace and test counts annotated with the sync-pass values | §2 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
