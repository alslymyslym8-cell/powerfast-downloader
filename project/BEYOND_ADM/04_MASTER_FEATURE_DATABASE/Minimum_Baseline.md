# Verified Minimum Competitive Baseline — DRAFT (Wave 1, download module)

| Header | Value |
|---|---|
| Phase | 4 — Competitive Baseline (draft; approval after Phase 5) |
| Owner role | CB with the CQO |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `Minimum_Baseline.csv`; `Quality_Control_Record.md`; `Evidence_Coverage_Report.md`; `05_RED_TEAM/Red_Team_Report.md`, `Objection_Responses.md` |
| Limits | Draft. Not approved by the Board or the sponsor. Built on dossiers that are themselves drafts; QC met with 13 recorded T0 exceptions (D-088 (1)) |

**ملخص عربي.** هذه مسودة خط الأساس (المرحلة 4) بعد قرارَي المجلس D-088 وD-091. القاعدة: تدخل الميزة إذا كان لها دليل من الفئات A–D من تطبيق دُقِّق، وكانت ممكنة تقنياً وقانونياً على Android وضمن النطاق، ولا يُحتسب أي صف من الفئة F. النتيجة 1,271 ميزة من أصل 2,845: الحد الأدنى (الموجود في ADM) 406 ميزة منها 13 استثناءً مسجلاً مؤقتاً حتى اختبار DT-001، وميزات Android التنافسية 508، وميزات سطح المكتب 301، وميزات الأدوات المتخصصة 54، وخارج مديري التحميل 2. لم يُعتمد خط الأساس بعد؛ الاعتماد للمجلس ثم قرار الراعي.

Status: **DRAFT ISSUED 2026-11-18, REVISED UNDER D-088 AND D-091 — NOT APPROVED.** Row list: `Minimum_Baseline.csv` (column `in_draft_baseline`).

## 1. Baseline rule (as in the template, made operational)

A master row enters the draft baseline when all hold:
1. Evidence class A–D, from at least one **audited** application (full-form dossier: ADJ-001, AND-001, AND-002, AND-003, AND-005, AND-006, DSK-001, DSK-002, DSK-004, DSK-005, DSK-006, DSK-007, DSK-008, DSK-029, DSK-221). Documentation-only dossiers do not count (D-082 (3), D-086, D-087). Class F never counts (D-088 (5)).
2. The row is a feature in scope: not excluded as circumvention (D-082 (2)), not DEFERRED or OUT OF CURRENT SCOPE (§25), not an alias, umbrella header, UI string or APK annex item, not held on 1DM+ evidence (D-079 (5)).
3. A T0 row also needs admissible ADM evidence (QC check 8), or is one of the 13 recorded exceptions of D-088 (1) (provisional until DT-001). The 8 out-of-scope or non-feature T0 rows of D-088 (1) are outside the floor.

Class E and F items are listed separately (`Unverified_Findings.md`). Feasibility levels (high/medium/low) are kept as attributes; only "restricted or infeasible" excludes.

## 2. Result

| Layer | Meaning | Rows | Before D-091 |
|---|---|---|---|
| FLOOR (in ADM) | T0 with admissible ADM evidence, plus the 13 recorded exceptions (D-088 (1)) — the minimum: the product must match ADM here | 406 (of which recorded exceptions: 11) | 406 |
| ANDROID COMPETITIVE | T1: in another Android app, A–D from an audited app | 508 | 498 |
| DESKTOP-DERIVED | T2: desktop only today (separated, §21 condition 7) | 301 | 288 |
| SPECIALISED TOOLS | T3 with A–D evidence from an audited tool (yt-dlp ADJ-001, qBittorrent DSK-029, Cat-Catch DSK-221) | 54 | 54 |
| OUTSIDE DOWNLOAD MANAGERS | T4 with A–D evidence from an audited application | 2 | 2 |
| **Draft baseline** | | **1,271** | 1,248 |
| Not in the draft | see reasons below | 1,574 | |

Correction (D-088 pass): the first issue of this file gave 1,155 rows but listed only the T0–T2 layers (1,115) and said T3/T4 rows never enter; its own CSV had 39 T3 and 1 T4 rows in the draft. Both are now shown. Accepted staging rows in the draft: 70 of D-088 (2) and 7 of D-091 (1) (S-0107 is excluded as circumvention). D-091 also brought in rows whose class rose on the corrected dossiers (A-0081, A-0086, A-0295, A-0300, A-0311, A-0312, B-0031, B-0193, B-0505, C-0474, X-0025); none left.

Class of the draft rows: A 244, C 243, D 784 (no class F, D-088 (5)).

Reasons a row is not in the draft (first reason): class F 915; no A–D record from an audited application 467; class E 107; NOT A FEATURE — NOT A FEATURE (UI copy / message) 31; EXCLUDED — restricted or infeasible (D-082 (2)) 15; OUT OF CURRENT SCOPE (payment, §25) 14; DEFERRED (dedicated security research, §25) 5; NOT A FEATURE — NOT A FEATURE (claim or fact without behavio 3; EXCLUDED — EXCLUDED (infeasible) 3.

Floor rows by their Phase 8 priority: P0 405, P2 1. Phase 8 was re-synced with this master under D-088 (Feature_Prioritization.md §18); Phases 8–10 must still be re-derived from the approved baseline (RT-OBJ-001).

## 3. Completeness gate (Directive Part 2 §21)

| # | Condition | Status | Evidence |
|---|---|---|---|
| 1 | Discovery registry reviewed | MET (with conditions) | Phase 1 Verifier and batch 1X/1Y/1Z; D-080; staging registries promoted to live (630 apps, 144 technologies after the IR8-08 promotion of 73 import rows, 2026-11-19) |
| 2 | All priority applications audited | **NOT MET** | 15 of 20 Tier 1 products audited in full; 5 documentation-only; 0 pending; 137 Tier 2 not audited (IR4-02) |
| 3 | All feature categories examined | PARTLY MET | Every working category has rows and A–D evidence; AI and later-wave domains are outside Wave 1 (D-075); NOT INVESTIGATED areas in Coverage §5 |
| 4 | Every finding has an evidence classification | MET | QC checks 6–7: one class A–F and a confidence per row |
| 5 | Unknown and unverified documented | MET | `Unverified_Findings.md` / `.csv` (1,322 items) |
| 6 | Duplicates reconciled | MET (with conditions) | `Duplicate_Merge_Record.md`: same-name groups decided; 15 aliases and 6 splits accepted (D-088 (2)); the 4 Phase 3 overlaps kept as distinct rows by Phase 8 (wording open) |
| 7 | Desktop-only and Android-only separated | MET | Tier T2 and the matrix flags; DAP desktop relabelled (D-086); Xunlei desktop relabelled (D-088 (4)) |
| 8 | Technical and legal restrictions assessed | PARTLY MET | Feasibility and implementation class per row; circumvention exclusions applied; per-row legal class not done (RT-OBJ-010); channel restrictions mostly NOT INVESTIGATED |
| 9 | Red Team gap analysis | MET (Phase 5) | Red_Team_Report.md; Objection_Responses.md |
| 10 | Database passed QC | MET WITH RECORDED EXCEPTIONS | Quality_Control_Record.md: tier check met with 13 recorded T0 exceptions (D-088 (1)); independent re-check still required |

**Phase 4 exit (conditions 1–8 and 10): NOT MET** — condition 2 fails (Tier 1 audits incomplete); 3 and 8 partly met; 10 met with recorded exceptions. The draft is issued so that the Board and the Red Team can review it.

## 4. Approval record — for the Board (left blank)

| Item | Entry |
|---|---|
| Reviewed by (Board seats) | |
| Date | |
| Decision (APPROVED / APPROVED WITH CONDITIONS / REJECTED — FURTHER RESEARCH REQUIRED) | |
| Conditions | |
| Decisions on: 22 T0 exceptions (QC §5.3) | D-088 (1) (Board, under D-076): 8 recorded only, C-0407 re-tiered, 13 recorded exceptions provisional until DT-001 |
| Decisions on: 99 staging rows (accept / reject each) | D-088 (2): all 99 accepted with the class and tier their source supports (S-0001…S-0099); D-091 (1): 8 more dossier proposals accepted (S-0100…S-0107) |
| Decisions on: same-name aliases and RT-OBJ-017 splits | D-088 (2): 14 aliases and the RT-OBJ-017 / RT-OBJ-010 splits accepted (R-0021 alias of A-0174 with the A-0174 split) |
| Sponsor decision (only the sponsor fills this) | |

Never record here that the sponsor approved anything unless the sponsor did.

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Template replaced by the first draft baseline (it said NOT ESTABLISHED) | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Revised under D-088: accepted rows, recorded T0 exceptions, class F excluded; T3/T4 layers now shown; Board decisions entered in §4. Revised under D-091: counts re-computed ("Before" column = before D-091) | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-090 / IR7-01 (Verifier team, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | Board ruling D-090 applied (IR7-01, Verifier team): class A or C now needs a verbatim read. Of the 498 class A/C records in Tier1_Evidence_Verification.csv, 126 cite GitHub source files and were re-read verbatim on 2026-11-19 (curl of raw files pinned to mirror/jdownloader f274b298 and aniyomiorg/aniyomi 97414446): 119 held (11 of them NOT FOUND results that the verbatim read confirms; 5 class A records become C because only the source code was read verbatim; 10 mixed records keep C for the source part only, confidence capped Medium), 7 failed: 6 NOT FOUND results were wrong and are corrected (A-0136, C-0043, B-0547, C-0282 CONFIRMED; B-0087, B-0499 PARTIAL), and A-0531 does not hold in the verbatim source (becomes D Low). The other 372 records (IDM, 1DM, ADM and JDownloader vendor pages) cannot be reached here (the proxy refuses those hosts, 403) and become class D, confidence Low, note "summarised read, D-090". Of the 104 class A import records (IMPORT_PRE_PHASE1 Feature_Traceability_import.csv), 21 curl.se / rclone.org records were re-read verbatim from read-only sparse clones of the official documentation sources (curl/curl 0a108352 docs/cmdline-opts; rclone/rclone a6779f3d docs/content; nothing built or run): all 21 hold, EV-00321 with one detail corrected (MQTT, not MQTT(S)); the other 83 become class D, confidence Low. Registry classes re-derived by the unchanged §2 rules: A 670 → 279, C 200 → 255, D 950 → 1,289, E 107, F 918 → 915 (395 rows changed class: A→D 340, A→C 51, F→C 3, D→C 1; 79 of them P0: A→D 61, A→C 18). Draft baseline 1,267 → 1,271: B-0499, B-0547, C-0043 and C-0282 enter (corrected results); no row leaves. 9 master statuses re-derived by override (reason "IR7-01 status re-derived"). The rebuild also picked up dossier edits made after 01:43 (116 evidence_basis line references; A-0271 confidence Medium → Low and status likely, DSK-005 l.122 now PARTIAL; 32 Unverified_Findings source texts). As of the IR7-01 rebuild (before about 02:20, 2026-11-19) the live PROJECT_CONTROL/FEATURE_REGISTRY.csv was NOT rewritten (another team was editing it): the re-derived registry was PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv; the classes in this document and in the 04_ CSVs followed the staging file until the registry owner adopted it [superseded: adopted at about 02:20, see the IR-08 log line]. Application and technology counts are read from the live registries as found at 02:3x (IR7-04 work in progress by another team). No independent re-check yet (§15). Draft baseline counts restated (1,271; class of draft rows A 244, C 243, D 784; T1 508, T2 301). | IR7-01 (Final_Independent_Review_2.md); Board ruling D-090; scripts /home/claude/work/ir701/ (census.py, match.py, relabel_d090.py, build_registry_ir701.py = d091/build_registry.py with outputs redirected, write_docs_ir701.py = d091/write_docs.py with the 1DM+ count computed) |
| 2026-11-19 | IR8-01 (PM-1): the registry lead adopted the re-derived registry at about 02:20 — live `PROJECT_CONTROL/FEATURE_REGISTRY.csv` is now byte-identical to `FEATURE_REGISTRY_IR701_D090_staging.csv` (SHA-256 1381832460194cd636875047959359356ddd2f34aef43810d8ec23862aa168c4, 2,122,278 bytes, 2,845 rows; checked with sha256sum); previous live file kept as `PROJECT_CONTROL/FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv` (SHA-256 5d59c3ba…eb4f8a). The D-090 log line above saying the live registry "is NOT rewritten" is marked as of its time. `Registry_Source_Manifest.csv` row updated. Classes in the live registry: A 279 / C 255 / D 1,289 / E 107 / F 915 | Final_Independent_Review_3.md IR8-01 |
| 2026-11-19 | IR8-08 (PM-1): the 73 import technology rows not yet live (incl. TEC-010) promoted unchanged from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/TECHNOLOGY_REGISTRY_import.csv` into `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` (backup `TECHNOLOGY_REGISTRY_backup_before_IR8-08_2026-11-19.csv`); live technology count 71 → 144, checked with Python csv. Technology count in this file updated | Final_Independent_Review_3.md IR8-08 |
