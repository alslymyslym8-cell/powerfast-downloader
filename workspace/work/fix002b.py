from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/JDownloader/DSK-002_Dossier.md'
RESTR = 'restricted or infeasible (access-control circumvention, Research_Standards §23)'
R = [
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |"),
("`baseline_master.csv` rows naming \"JDownloader\" or \"JDownloader 2\" (175 rows);",
 "`baseline_master.csv` rows naming \"JDownloader\" or \"JDownloader 2\" (175 rows when written; 174 in the 18:27 rebuild, B-0429 no longer names JDownloader); `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (175 JD rows, after the D-079 relabel);"),
("`Tier1_Evidence_Verification.csv` did not exist at writing time. SRC and EV IDs not yet assigned; local labels S1–S9 are used |",
 "`Tier1_Evidence_Verification.csv` did not exist at first writing; its per-row class and result are now carried in §5 and in the Tier 1 section. EV IDs not yet assigned; local labels S1–S9 are used, with proposed SRC IDs listed under Sources |"),
("**ملخص عربي.** هذا ملف تدقيق JDownloader 2",
 "**ملخص عربي.** (تصحيح 2026-11-18: حلّ الكابتشا آلياً (OCR)، وخدمات حل الكابتشا المدفوعة، وإعادة الاتصال لتغيير عنوان IP لتجاوز حدود المستضيفين، وفك الروابط عبر خدمات debrid — كلها مصنّفة الآن «مقيّدة أو غير ممكنة (تحايل على ضوابط الوصول، المعايير §23)»، وهي ميزات لدى المنافس فقط وليست ميزات لمنتجنا. فئة الدليل لكل سطر صارت من ملف التحقق Tier1: ‏C ‏118، A ‏31، D ‏17، E ‏2، F ‏7.) هذا ملف تدقيق JDownloader 2"),
("| Setting or behaviour read in the public source mirror (team3 sources J-GS, J-LG, J-EX, J-RC, J-LC, J-PK, J-FWC, J-CRC, J-FF, J-ACC, J-MYCFG, J-API-CFG and others) | C — source read, not run; mirror may lag the live build |\n| Official knowledge-base article, my.jdownloader.org developer or apps page, jdownloader.org download page | A |",
 "| Board ruling D-079 applies | Per-row class is taken from `Tier1_Evidence_Verification.csv` (after the D-079 relabel) |\n| Setting or behaviour read in the public source mirror (team3 sources J-GS, J-LG, J-EX, J-RC, J-LC, J-PK, J-FWC, J-CRC, J-FF, J-ACC, J-MYCFG, J-API-CFG and others) | C — readable source code of an open-source project (D-079(1)); read, not run; mirror may lag the live build |\n| Official knowledge-base article, my.jdownloader.org developer documentation, jdownloader.org download page | A (D-079(4)) |\n| my.jdownloader.org apps page (product / client list) and other marketing pages | E (D-079(4)) |"),
("| S9 | `09_SYSTEM_ARCHITECTURE` ADR-012, ADR-013; `team3_desktop.md` §4 | Our Phase 9 drafts, for §24 consistency only | 2026-11-18 |",
 "| S9 | `09_SYSTEM_ARCHITECTURE` ADR-012, ADR-013; `team3_desktop.md` §4 | Our Phase 9 drafts, for §24 consistency only | 2026-11-18 |\n| S10 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (JD rows, after the D-079 relabel) | Per-row source verification | 2026-11-18 |\n\nProposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00049; S2 SRC-00027; S3 SRC-00066; S4 not registered; S5 SRC-00515 (KB index; articles SRC-00516 onward); S6 not registered; S7 SRC-00449; S8 SRC-00352; S9 and S10 are project files. Final IDs come when the live registries are built."),
("| 14 | Developer APIs and integrations | INSPECTED at the level of the published API namespaces and transport; method-level behaviour not read | A | S1 (J-API); S7 |",
 "| 14 | Developer APIs and integrations | PARTIAL: published API namespaces and transport read; method-level behaviour not read (review F-10) | A | S1 (J-API); S7 |"),
("| Settings → Captcha | Settings | Dialog solvers; browser solver; paid services (9kw, Anti-Captcha, 2Captcha, DeathByCaptcha, ImageTyperz, CheapCaptcha, CaptchaSolutions, EndCaptcha); sound; countdowns | PARTIAL | C, A | S1 |",
 f"| Settings → Captcha | Settings | Dialog solvers (user solves); browser solver (user solves); paid services (9kw, Anti-Captcha, 2Captcha, DeathByCaptcha, ImageTyperz, CheapCaptcha, CaptchaSolutions, EndCaptcha) — the paid services and OCR are **{RESTR}**; sound; countdowns | PARTIAL | C, A | S1 |"),
("| Settings → Reconnect | Settings | Methods (LiveHeader, UPnP, external program, batch, device scripts — names only); wizard; IP check; timings | PARTIAL | C, F | S1 (J-RC); S2 row 17 |",
 f"| Settings → Reconnect | Settings | Methods (LiveHeader, UPnP, external program, batch, device scripts — names only); wizard; IP check; timings. Purpose: a new IP to get past per-IP hoster limits — **{RESTR}** | PARTIAL | C, F | S1 (J-RC); S2 row 17 |"),
("All 175 master-list rows that name JDownloader, with tier and Android feasibility from the master list. Class: confirmed rows rest on the source mirror (C) or KB (A) per team3 §1.5; the per-row split between C and A was not made in this pass (listed as incomplete). EV IDs: not assigned.",
 f"All 175 master-list rows that named JDownloader when this dossier was written (174 in the 18:27 rebuild: B-0429 no longer names it), with tier and Android feasibility from the master list. Class (corrected 2026-11-18, review F-11): the per-row class and verification result now come from `Tier1_Evidence_Verification.csv` after the D-079 relabel (S10) — C 118, A 31, D 17, E 2, F 7. Rows marked **{RESTR}** describe JDownloader's means of getting past site access controls and per-IP limits (captcha OCR, paid captcha solvers, IP reconnect, debrid unlock); they are recorded as competitor facts only and are not product features (review F-06). EV IDs: not assigned."),
("| Accounts | Premium and multi-hoster (\"debrid\") accounts; cookie login from browser exports | C, A |",
 f"| Accounts | Premium accounts and cookie login from browser exports; multi-hoster (\"debrid\") unlock is **{RESTR}** | C, A |"),
("| Captcha | OCR (JAntiCaptcha), dialogs, browser solver, paid services, remote solving through MyJDownloader | C, A |",
 f"| Captcha | Dialogs, browser solver and remote solving through MyJDownloader (the user solves the captcha); OCR (JAntiCaptcha) and paid solving services are **{RESTR}** | C, A |"),
("| IP reconnect | Router scripts / UPnP / external program to obtain a new IP for per-IP hoster limits | C, F |",
 f"| IP reconnect | Router scripts / UPnP / external program to obtain a new IP for per-IP hoster limits — **{RESTR}** | C, F |"),
("enable / disable reconnect; reconnect now; switch captcha service; restart JD (C).",
 f"enable / disable reconnect; reconnect now; switch captcha service; restart JD (C). The reconnect and captcha-service actions are {RESTR}."),
("Captcha-solving services are paid third-party services (about $1.50 per 1000 per team3, D) — recorded as a fact only.",
 f"Captcha-solving services are paid third-party services (about $1.50 per 1000 per team3, D) — recorded as a fact only; they are {RESTR}."),
("captcha → only user-solved in WebView, no paid solving services by default (scope decision for the product team);",
 f"captcha → only user-solved in WebView (the user answers the challenge); automatic OCR and paid solving services are {RESTR} and are not offered at all, not merely off by default (review F-06; the Board is asked to confirm, see Correction log);"),
("IP reconnect via router scripts (A-0451–A-0454, A-0728, A-0730): phones rarely control the router, and on mobile data there is none (S1 §4); built-in captcha OCR (A-0455);",
 f"IP reconnect via router scripts (A-0451–A-0454, B-0728, B-0730), built-in captcha OCR (A-0455), paid captcha solvers (A-0458) and debrid link unlock (B-0709): **{RESTR}** — they exist to get past site access controls and per-IP rate limits; this is the reason they are excluded, not only feasibility (phones rarely control the router, and on mobile data there is none, S1 §4);"),
("Of the 175 master rows naming JDownloader, 110 are T2 (desktop only), 44 T1, 19 T0, 2 T3; Android feasibility in the master list is high for 107, medium 51, low 16, blocked 1 (S3, counted 2026-11-18).",
 "Of the 175 master rows naming JDownloader when written, 110 were T2 (desktop only), 44 T1, 19 T0, 2 T3; feasibility high 107, medium 51, low 16, blocked 1. Recount on the 18:27 rebuild: 174 rows — T2 111, T1 43, T0 19, T3 1; feasibility high 107, medium 51, low 16; status confirmed 166, likely 7, unverified 1 (S3). **Proposed change (Phase 4 owner):** under Research_Standards §23 the circumvention rows (A-0451–A-0455, A-0458, B-0709, B-0728, B-0730) should be classified \"restricted or infeasible\" in the master list, which today carries them with feasibility low / medium / high."),
("| C4 | Reconnect methods | team3: LiveHeader / UPnP / external tool \"from prior knowledge\" (likely) | Board B: names found in the mirror's reconnect plugin folder (names-only) | Names now evidenced (C), behaviour still unread |",
 "| C4 | Reconnect methods | team3: LiveHeader / UPnP / external tool \"from prior knowledge\" (likely) | Board B: names found in the mirror's reconnect plugin folder (names-only) | Names now evidenced (C), behaviour still unread |\n| C6 | Tier 1 verification vs this dossier | Rows listed here as JD features | S10: 23 rows NOT FOUND for JD (A-0136, A-0194, A-0444, A-0457, B-0087, B-0128, B-0273, B-0315, B-0482, B-0496, B-0497, B-0499, B-0509, B-0510, B-0511, B-0547, B-0657, B-0718, C-0043, C-0192, C-0282, C-0468, X-0013); A-0458 PARTIAL | NOT FOUND rows carried as UNKNOWN (see Tier 1 section) |"),
("| T-D2-04 | Behaviour of reconnect plugins and NZB handling | Read the named source files | None |",
 f"| T-D2-04 | NZB handling; reconnect plugins only as a competitor fact (reconnect is {RESTR}) | Read the named source files | None |"),
("Checklist lines inspected: 2/18 (6, 14), 14 PARTIAL, 2 NOT INVESTIGATED (15, 17) · Features by evidence class (175 master rows): A/C 167 (confirmed; C or A per team3 source, split not made) / B 0 / D 7 (likely) / E 0 / F 1 (unverified) · Open questions: 6 (T-D2-01…06)",
 "Checklist lines inspected: 1/18 (6), 15 PARTIAL, 2 NOT INVESTIGATED (15, 17) · Features by evidence class (175 rows, per-row from S10 after D-079): A 31 / B 0 / C 118 / D 17 / E 2 / F 7 · Tier 1 verification (S10): 144 CONFIRMED, 1 PARTIAL, 23 NOT FOUND (UNKNOWN for JD), 7 NOT CHECKED · Master list (18:27): 174 rows · Circumvention rows marked restricted or infeasible: 12 (9 whole rows, 3 in part) · Open questions: 6 (T-D2-01…06)"),
("| — | — | Not yet reviewed (fast track D-075) | — |",
 "| — | — | Not yet reviewed (fast track D-075) | — |\n| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-06 circumvention items; F-11 per-row class; F-03 Tier 1 section; line 14 → PARTIAL; F-13 SRC IDs |\n| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |"),
]
TIER1 = """## Tier 1 evidence verification (S10, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 175 JD rows (168 sources read directly by the Verifier on 2026-11-18; 7 not read).

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 144 | C 118 (source mirror), A 31 (KB, API docs), D 17 (Wikipedia, third-party blog), E 2 (apps page) — classes across all 175 rows |
| PARTIAL | 1 | A-0458 paid captcha solvers (also restricted, see §5) |
| NOT FOUND | 23 | Listed in conflict C6; carried as **UNKNOWN** for JDownloader; absence from the sources read is not proof of absence |
| NOT CHECKED | 7 | A-0419, B-0318, B-0505, B-0691, B-0709, C-0189, C-0429 |

"""
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: captcha OCR (A-0455), paid captcha solvers (A-0458), IP reconnect for per-IP limits (A-0451–A-0454, B-0728, B-0730) and debrid unlock (B-0709), plus the related parts of A-0443, B-0608, B-0662 and the Captcha / Reconnect / Accounts entries in the inventory, §6, §12, §19, §22 and §23, marked **restricted or infeasible (access-control circumvention, Research_Standards §23)** — competitor facts only, not product features; per-row class and result for all 175 §5 rows taken from the Tier 1 CSV after D-079 (was \"C/A\" for 167 rows); evidence-class rule restated; line 14 → PARTIAL; Tier 1 section and conflict C6 added; master recount on the 18:27 rebuild (174); proposed SRC IDs listed; header status and review record updated. The exclusion register `07_FEASIBILITY/Circumvention_Exclusions.md` is written by another agent and was not edited. Still open: a Board ruling that these capabilities may never be product functionality (review F-06), and the master-list relabel (Phase 4 owner) | Review F-03, F-06, F-10, F-11, F-13; D-079; Research_Standards §23 |
"""
s = open(P, encoding='utf-8').read()
i = s.index('## Coverage statement')
s = s[:i] + TIER1 + s[i:]
open(P, 'w', encoding='utf-8').write(s)
apply(P, R, LOG)
