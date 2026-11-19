from rep import apply
P = '/home/claude/project/BEYOND_ADM/02_INDIVIDUAL_AUDITS/FDM/AND-006_Dossier.md'
R = [
("| Status | DRAFT — fast track D-075, not yet reviewed |",
 "| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |"),
("`fdm_apk_delta.csv` (288 rows); `fdm_merge_map.csv`;",
 "`fdm_apk_delta.csv` (288 rows); `fdm_merge_map.csv` (18:27, after merge review 2: 249 MATCH, 37 NEW, 2 NOISE), `fdm_merge_review2.csv`, `merge_review2_summary.md`; `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM Android rows, after the D-079 relabel);"),
("`04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` did not exist when this dossier was written, so no per-row verification from it is used. SRC and EV identifiers are not yet assigned (the live registries were not edited); local source labels S1–S12 are used instead |",
 "`04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` did not exist when this dossier was first written; its result is now carried in the Tier 1 section (added 2026-11-18). EV identifiers are not yet assigned (the live registries were not edited); local source labels S1–S12 are used, with proposed SRC IDs from the import registry listed under Sources |"),
("**ملخص عربي.** هذا ملف تدقيق تطبيق FDM لأندرويد،",
 "**ملخص عربي.** (تصحيح 2026-11-18: بقرار المجلس D-079 صارت القراءة الثابتة للـ APK من الفئة D بثقة متوسطة بدلاً من C، والبنود المستنتجة من الرموز D بثقة منخفضة؛ أرقام الدمج الحالية 249 مطابق و37 جديد و2 ضجيج بعد المراجعة الثانية؛ خطوات FDM الإضافية (أرقام أوضاع الحركة وإعدادات المشاركة في التورنت) موجودة الآن في طلب الاختبار DT-004.) هذا ملف تدقيق تطبيق FDM لأندرويد،"),
("| Item read from QML source text, translation files or manifest inside the shipped APK (\"confirmed from APK resources\", \"confirmed from manifest\") | C | Source text and declarations of the shipped build, read statically (S1). Runtime behaviour not observed |\n| Item inferred from native symbols, Java constants or loose strings (\"inferred from symbols or loose strings\") | D | Credible technical evidence, but meaning is inferred; confidence Medium or Low |\n| Official web page of the vendor (features, download, privacy) | A for facts the vendor states about itself (versions, platforms, policy text); E for performance or quality claims | Research_Standards §2 |",
 "| Board ruling D-079 (Decision_Log, 2026-11-18) governs this table | — | Replaces the earlier rule, which gave class C to QML read from the APK |\n| Item read from QML text, translation files or manifest inside the shipped APK (\"confirmed from APK resources\", \"confirmed from manifest\") | **D, confidence Medium** | D-079(1): static reading of a closed-source binary, including QML / rcc read directly, is class D; C is reserved for readable source code of open-source projects. Runtime behaviour not observed |\n| Item inferred from native symbols, Java constants or loose strings (\"inferred from symbols or loose strings\"; delta status \"likely\") | **D, confidence Low** | D-079(2): cannot by itself establish a T0 or confirmed status |\n| Desktop QML found in the same library, used as evidence for the **desktop** product (DSK-003) | D, confidence Low | D-079(3) |\n| Vendor download page and blog release posts; privacy policy | A for facts the vendor states about itself (versions, platforms, policy text) | D-079(4) |\n| Vendor features page and other marketing claims | E | D-079(4) |"),
("| S3 | `/home/claude/research/fdm_merge_map.csv`, `fdm_merge_review.csv` | Merge decisions against the master list: 253 MATCH, 33 NEW, 2 NOISE | 6.36.0 | 2026-11-18 |",
 "| S3 | `/home/claude/research/fdm_merge_map.csv` (file time 18:27, after merge review 2), `fdm_merge_review.csv`, `fdm_merge_review2.csv`, `merge_review2_summary.md` | Merge decisions against the master list, current: **249 MATCH, 37 NEW, 2 NOISE**. History: 261 / 25 / 2 before review 1; 253 / 33 / 2 after review 1 (09:21, `fdm_merge_map_before_review2.csv`). Merge review 2 checked all 253 MATCH rows and changed 28 (11.1 %); FDM-0183, FDM-0197, FDM-0211 and FDM-0276 became NEW | 6.36.0 | 2026-11-18 |"),
("| S5 | `/home/claude/out/baseline_master.csv` | Master list rows naming \"FDM Android 6.36.0 (APK)\" (299), \"FDM Android 6.36.0\" (33), \"FDM Android\" (16) | — | 2026-11-18 |",
 "| S5 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows) | Master list rows naming \"FDM Android 6.36.0 (APK)\" (281), \"FDM Android 6.36.0\" (37), \"FDM Android\" (16); 323 rows in all (recounted after the 18:27 rebuild; were 299 / 33 / 16) | — | 2026-11-18 |"),
("| S12 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-005`,",
 "| S13 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM Android rows, after the D-079 relabel of 2026-11-18) | Per-row source verification | 6.36.0 | 2026-11-18 |\n| S12 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-005`,"),
("## Audit depth checklist",
 "Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00031 (the APK itself SRC-00011); S2 SRC-00032; S3 SRC-00033, SRC-00035 (review-2 files not yet registered); S4 SRC-00050; S5 SRC-00066; S6 not registered; S7 SRC-00587; S8 SRC-00586; S9 not registered; S10 SRC-00027; S11 SRC-00049; S12 and S13 are project files. Final IDs come when the live registries are built.\n\n## Audit depth checklist"),
("| Features page | Still says \"Version 6.35 — now available\" | S7 (A) |",
 "| Features page | Still says \"Version 6.35 — now available\" | S7 (E, marketing page under D-079(4)) |"),
("All 288 rows of the static APK inventory are listed below (ID, description, status, class). Status uses the Research_Standards §2 vocabulary: rows read from QML or manifest are \"Officially documented, not independently verified\" in the sense of being written in the shipped build, but not observed running. EV IDs: not yet assigned for any row. The master-list mapping of each row is in S3.\n\nLegend: Status \"Read\" = written in the shipped build's QML, translations or manifest, not observed running (vocabulary: Officially documented, not independently verified); \"Inferred\" = from symbols or loose strings (vocabulary: Unknown until tested). Class per the rule at the top. EV ID: not assigned for any row.",
 "All 288 rows of the static APK inventory are listed below (ID, description, status, class). EV IDs: not yet assigned for any row. The master-list mapping of each row is in S3 (current map after merge review 2; FDM-0183, FDM-0197, FDM-0211 and FDM-0276 are now NEW rows).\n\nLegend (corrected 2026-11-18, review F-18): Status \"Read\" = read statically from the shipped build's QML, translations or manifest; not observed running and **not** official documentation (vocabulary: read from the APK, not independently verified). \"Inferred\" = from symbols or loose strings (vocabulary: Unknown until tested). Class per D-079: Read → D Medium; Inferred → D Low."),
("Free; no advertising SDK; no Play Billing; donation menu and banner; in-app rating prompt (FDM-0285–0287, class C/D). The vendor states \"Free & safe: No ads, no charge\" (S7, A).",
 "Free; no advertising SDK; no Play Billing; donation menu and banner; in-app rating prompt (FDM-0285–0287, class D Medium / D Low). The vendor features page states \"Free & safe: No ads, no charge\" (S7, E)."),
("| C5 | Snail mode, pause-slow-downloads | Master rows A-0123 and A-0521 marked \"unverified\" (S5) | APK confirms both (FDM-0174, 0182) | **Proposed change** to the master list: raise both to confirmed for FDM Android, class C |",
 "| C5 | Snail mode, pause-slow-downloads | Master rows A-0123 and A-0521 marked \"unverified\" (S5) | APK confirms both (FDM-0174, 0182) | **Proposed change** to the master list: raise both to confirmed for FDM Android, class D Medium (D-079) |\n| C9 | Tier 1 verification vs APK rows | This dossier's rows linked to master rows A-0047, A-0373, B-0300, B-0350, C-0235, C-0387, ADM-0448, C-0430 | S13: NOT FOUND for FDM Android on re-check; B-0277 and C-0473 CONTRADICTED; 36 rows PARTIAL | Carried as UNKNOWN (NOT FOUND) or as contradicted; see Tier 1 section |"),
("| T-A6-01 | Which analytics run, and is there any opt-out? | Read the current Play data-safety section and privacy policy date; observe network traffic only if the sponsor approves | — |",
 "| T-A6-01 | Which analytics run, and is there any opt-out? | Read the current Play data-safety section and privacy policy date. Network-traffic observation is **DEFERRED** (security research, Research_Standards §25 / Directive Part 6; review F-15) | — |"),
("| T-A6-02 | Default numbers of Low / Medium / High traffic modes; which switches start on | Screenshots of Settings → Traffic limits and the mode dialog after a fresh install | Add to DT-004 (proposed extra step: screenshot Traffic limits before the run) |",
 "| T-A6-02 | Default numbers of Low / Medium / High traffic modes; which switches start on | Screenshots of Settings → Traffic limits and the mode dialog after a fresh install | **In DT-004**: the FDM extra step (added 18:02) asks for screenshots of the traffic / speed-mode numbers for each mode |"),
("| T-A6-04 | Seeding default after a torrent finishes | Screenshot details of a finished legal torrent | Proposed addition to DT-004 |",
 "| T-A6-04 | Seeding default after a torrent finishes | Screenshot of the torrent seeding settings | **In DT-004**: the FDM extra step (added 18:02) asks for the torrent seeding settings |"),
("| T-A6-06 | Remote-control protocol and encryption | Vendor documentation; no reverse engineering beyond static reading | — |",
 "| T-A6-06 | Remote-control protocol and encryption | **DEFERRED** (encryption strength is security research, Research_Standards §25; review F-15); only the vendor's own statement may be recorded | — |"),
("Checklist lines inspected: 9/18 (INSPECTED), 7 PARTIAL, 2 NOT INVESTIGATED (17 release history, 18 developer documentation) · Features by evidence class (288 APK rows): A 0 / B 0 / C 251 / D 37 / E 0 / F 0; separately, store-listing and review claims from team4 are E or D and add no new feature · Open questions: 8 (T-A6-01…08), one covered by DT-004",
 "Checklist lines inspected: 9/18 (INSPECTED, all by static reading), 7 PARTIAL, 2 NOT INVESTIGATED (17 release history, 18 developer documentation) · Features by evidence class (288 APK rows, D-079): A 0 / B 0 / C 0 / D 288 (251 Medium, 37 Low) / E 0 / F 0; separately, store-listing and review claims from team4 are E or D and add no new feature · Import records for AND-006 (exact app_id): 333 — D 330 (286 Medium + 1 provisional Medium, 43 Low), F 3 · Merge map (18:27): 249 MATCH / 37 NEW / 2 NOISE · Tier 1 verification (S13): 337 rows — 263 CONFIRMED, 28 LIKELY, 36 PARTIAL, 8 NOT FOUND, 2 CONTRADICTED; 25 rows need a re-check after merge review 2 · Open questions: 8 (T-A6-01…08); three covered by DT-004 (T-A6-02, 03, 04); two DEFERRED (T-A6-01 traffic part, T-A6-06)"),
("| — | — | Not yet reviewed (fast track D-075) | — |",
 "| — | — | Not yet reviewed (fast track D-075) | — |\n| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-01 evidence class; F-03 Tier 1 section; DT-004 note stale; F-13 SRC IDs; F-15 tasks beyond §24; F-18 vocabulary |\n| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |"),
]
TIER1 = """## Tier 1 evidence verification (S13, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 337 FDM Android rows. Verification basis: 299 cross-reference through the merge map (APK not re-read), 34 APK delta row cited directly, 4 sources read directly by the Verifier.

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 263 | Static reading only; nothing executed |
| LIKELY | 28 | The cited delta rows are \"likely\" (inferred); class D, confidence Low (D-079(2)); cannot establish T0 or confirmed status |
| PARTIAL | 36 | The APK supports only part of the master row (e.g. A-0070, R-0009, C-0024 …); the other part is UNKNOWN for FDM Android |
| NOT FOUND | 8 | A-0047, A-0373, B-0300, B-0350, C-0235, C-0387, ADM-0448, C-0430 — carried as **UNKNOWN** for FDM Android |
| CONTRADICTED | 2 | B-0277, C-0473 — the APK says otherwise; treat the master claim as wrong for FDM Android |
| Classes (after D-079) | D 334 (297 Medium, 36 Low, 1 third-party D), E 3 (store listing only) | The CSV and this dossier now agree (review F-01): static reading is D for all 333 static rows |
| Merge review 2 effect | 25 rows | Their FDM link was removed by `fdm_merge_review2.csv` after the CSV was written (18:26); the CSV's correction column flags them; the results were kept and need a re-check |

Device follow-up: DT-004 (FDM extra step) for traffic-mode numbers and seeding defaults.

"""
LOG = """
## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence-class rule replaced by Board ruling D-079; 393 table rows relabelled (Read C → D Medium, Inferred D → D Low, mixed cells likewise; 288 §5 rows now D 251 Medium / 37 Low); status-vocabulary misuse fixed (static reading is not \"officially documented\"); features page reclassed E; merge counts set to the current map 249 / 37 / 2 with history; master label counts recounted on the 18:27 rebuild (281 / 37 / 16); Tier 1 section and conflict C9 added; T-A6-02 and T-A6-04 now point to the DT-004 FDM extra step (added 18:02); T-A6-01 (traffic observation) and T-A6-06 marked DEFERRED; proposed SRC IDs listed; header status and review record updated | Review F-01, F-03, F-13, F-15, F-18; D-079; `fdm_merge_map.csv` 18:27; `merge_review2_summary.md`; DT-004 |
"""
s = open(P, encoding='utf-8').read()
i = s.index('## Coverage statement')
s = s[:i] + TIER1 + s[i:]
open(P, 'w', encoding='utf-8').write(s)
apply(P, R, LOG)
