# Evidence Coverage Report — Wave 1 (download module)

| Header | Value |
|---|---|
| Phase | 4 — Competitive Baseline (draft) |
| Owner role | CB-3 with the CQO |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`, `APPLICATION_REGISTRY.csv` (promoted), dossiers in `02_INDIVIDUAL_AUDITS/`, `01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md`, D-080…D-087 |
| Limits | Counts what was discovered and read. 100% of discovered features is not 100% of the features that exist (§11). Chinese stores NOT INVESTIGATED (D-080 (3)) |

**ملخص عربي.** تقرير التغطية وفق §11: دُقِّق 15 تطبيقاً تدقيقاً كاملاً من أصل 630 تطبيقاً مسجلاً (وملفات التوثيق فقط الخمسة غير محسوبة: EagleGet وDAP وLoader Droid وXunlei وFDM لسطح المكتب). من بنود قائمة التدقيق في الملفات الكاملة: 97 مفحوصة و155 جزئية و18 غير مفحوصة. نسبة الميزات بفئات A–D في القائمة الرئيسية 64.1%، وE 3.8%، وF 32.2% (منها 774 صفاً مصدرها الوحيد نسخة 1DM+ المعدّلة).

## 1. Applications audited vs registered

| Measure | Count |
|---|---|
| Applications in the live registry (after promotion; 26 seed + 484 Wave 1) | 630 |
| Technologies in the live registry (promoted) | 144 (71 after IR7-04 + 73 import rows incl. TEC-010 promoted under IR8-08, 2026-11-19) |
| Tier 1 products (D-081) | 20 (21 records) |
| Tier 2 records | 137 (none audited) |
| **Audited (full-form dossier, counted)** | **15**: ADJ-001 yt-dlp (with TEC-010), AND-001 ADM, AND-002 1DM / 1DM+, AND-003 Download Navi, AND-005 Turbo DM, AND-006 FDM Android, DSK-001 IDM, DSK-002 JDownloader 2, DSK-004 XDM, DSK-005 Motrix, DSK-006 Persepolis, DSK-007 uGet, DSK-008 aria2, DSK-029 qBittorrent, DSK-221 Cat-Catch |
| Documentation-only dossiers (excluded from audited counts, D-082 (3), D-086, D-087) | 5: AND-004 Download Accelerator Plus (Android) (D-086), AND-007 Loader Droid (D-086), AND-050 Xunlei (Android) (D-086), DSK-003 FDM desktop (D-082 (3), D-086), DSK-009 EagleGet (D-087) |
| Tier 1 products with no dossier yet | 0: none — all Tier 1 products have a dossier (third batch: ADJ-001, DSK-029, DSK-221) |
| Audited share of registered applications | 2.4% |
| Audited share of Tier 1 products | 15 of 20 (75.0%) |

AND-002 counts as audited (full dossier on genuine-app web sources plus the repackaged copy), but its APK evidence counts toward nothing (D-082); five of its 12 INSPECTED lines rest only on that copy. All dossiers are drafts, not yet cross-reviewed (Phase 2 exit not met, IR4-02).

## 2. Checklist lines (§5, 18 per application)

| Application | INSPECTED | PARTIAL | NOT INVESTIGATED | Form |
|---|---|---|---|---|
| ADJ-001 yt-dlp (with TEC-010) | 5 | 12 | 1 | full |
| AND-001 ADM | 8 | 9 | 1 | full |
| AND-002 1DM / 1DM+ | 12 | 6 | 0 | full |
| AND-003 Download Navi | 14 | 4 | 0 | full |
| AND-005 Turbo DM | 9 | 6 | 3 | full |
| AND-006 FDM Android | 9 | 7 | 2 | full |
| DSK-001 IDM | 6 | 11 | 1 | full |
| DSK-002 JDownloader 2 | 1 | 15 | 2 | full |
| DSK-004 XDM | 4 | 13 | 1 | full |
| DSK-005 Motrix | 3 | 15 | 0 | full |
| DSK-006 Persepolis | 5 | 11 | 2 | full |
| DSK-007 uGet | 2 | 13 | 3 | full |
| DSK-008 aria2 | 12 | 5 | 1 | full |
| DSK-029 qBittorrent | 4 | 14 | 0 | full |
| DSK-221 Cat-Catch | 3 | 14 | 1 | full |
| AND-004 Download Accelerator Plus (Android) | 0 | 8 | 10 | documentation-only (D-086) |
| AND-007 Loader Droid | 0 | 8 | 10 | documentation-only (D-086) |
| AND-050 Xunlei (Android) | 0 | 5 | 13 | documentation-only (D-086) |
| DSK-003 FDM desktop | 0 | 12 | 6 | documentation-only (D-082 (3), D-086) |
| DSK-009 EagleGet | 0 | 9 | 9 | documentation-only (D-087) |
| **Audited total (15 × 18 = 270)** | **97** (35.9%) | **155** (57.4%) | **18** (6.7%) | |
| Documentation-only total (5 × 18 = 90) | 0 | 42 | 48 | not counted |

Source: the coverage statement at the end of each dossier.

## 3. Share of features by evidence class

| Class | Master rows | Share | Before D-091 |
|---|---|---|---|
| A | 279 | 9.8% | 664 |
| B | 0 | 0.0% | 0 |
| C | 255 | 9.0% | 182 |
| D | 1,289 | 45.3% | 959 |
| E | 107 | 3.8% | 111 |
| F | 915 | 32.2% | 921 |
| Total | 2,845 | 100% | 2,837 |

Counts toward a verified baseline (A–D): 1,823 master rows (64.1%). Not verified (E–F): 1,022. Of class D, 757 are Low confidence. No class B evidence exists (no sponsor device test yet: DT-001, DT-002).

## 4. Coverage by category

See `Category_Scheme.md` §2 (rows, tiers and classes per category). Every one of the 26 categories has A–D rows. Lowest A–D shares: B2 Built-in browser 21% (most rows come from the 1DM+ copy only), C6 Security and privacy 40%, C3 Appearance 44%, C7 Statistics and logs 47%.

## 5. Open questions

| # | Question | Owner |
|---|---|---|
| 1 | 13 recorded T0 exceptions (D-088 (1)): provisional until DT-001 | Sponsor (DT-001) |
| 2 | 774 1DM+-only rows: genuine-app check (DT-002 or genuine APK) | Sponsor |
| 3 | Tier 1 products without a full dossier: 5 documentation-only (excluded); Xunlei is Tier 1 by D-081 but documentation-only; 137 Tier 2 records not audited (IR4-02) | Board (scoping) |
| 4 | Staging rows: closed — 99 accepted by D-088 (2) (S-0001…S-0099) and 8 dossier proposals by D-091 (1) (S-0100…S-0107) | — |
| 5 | Aliases: closed — 14 accepted by D-088 (2); the 4 Phase 3 overlaps are kept as distinct rows by Phase 8 | Phase 4 owner (wording) |
| 6 | DSK-010, ADJ-001, DSK-029 added to the live application registry (D-088 (6)); DSK-221 was already there. DSK-035 Xunlei (desktop), named by 7 rows (D-088 (4)), added by D-091 (4); 52 TEC- records of the import are not in the live technology registry | PM-1; Board for DSK-035 |
| 7 | Chinese stores NOT INVESTIGATED; browser extensions and Arabic carried to Wave 2 (D-080) | Discovery lead |
| 8 | `found_in` additions: closed — 76 additions and 4 widenings applied by D-088 (3); 22 additions, 7 removals or relabels and 9 rewordings by D-091 (1) | — |
| 9 | RT-OBJ-016 searches never run (Jalali/Hijri, ECH, sync sources, Hypercore/Hyphanet/Tribler, Termux/Shizuku, dual-SIM, thunder://) | Discovery lead / RT-2 |

## 6. Remaining uncertainty

2,845 discovered features are recorded. They are not all features that exist: Chinese stores, Tier 2 products, browser extensions and the areas in §5 item 8 were not examined. "Confirmed" means read, never tested.

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: first §11 coverage report for Wave 1 | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after D-088: class shares re-computed; open questions 1, 4, 5, 6, 8 updated. Regenerated after D-091 on 2,845 master rows | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-090 / IR7-01 (Verifier team, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | Board ruling D-090 applied (IR7-01, Verifier team): class A or C now needs a verbatim read. Of the 498 class A/C records in Tier1_Evidence_Verification.csv, 126 cite GitHub source files and were re-read verbatim on 2026-11-19 (curl of raw files pinned to mirror/jdownloader f274b298 and aniyomiorg/aniyomi 97414446): 119 held (11 of them NOT FOUND results that the verbatim read confirms; 5 class A records become C because only the source code was read verbatim; 10 mixed records keep C for the source part only, confidence capped Medium), 7 failed: 6 NOT FOUND results were wrong and are corrected (A-0136, C-0043, B-0547, C-0282 CONFIRMED; B-0087, B-0499 PARTIAL), and A-0531 does not hold in the verbatim source (becomes D Low). The other 372 records (IDM, 1DM, ADM and JDownloader vendor pages) cannot be reached here (the proxy refuses those hosts, 403) and become class D, confidence Low, note "summarised read, D-090". Of the 104 class A import records (IMPORT_PRE_PHASE1 Feature_Traceability_import.csv), 21 curl.se / rclone.org records were re-read verbatim from read-only sparse clones of the official documentation sources (curl/curl 0a108352 docs/cmdline-opts; rclone/rclone a6779f3d docs/content; nothing built or run): all 21 hold, EV-00321 with one detail corrected (MQTT, not MQTT(S)); the other 83 become class D, confidence Low. Registry classes re-derived by the unchanged §2 rules: A 670 → 279, C 200 → 255, D 950 → 1,289, E 107, F 918 → 915 (395 rows changed class: A→D 340, A→C 51, F→C 3, D→C 1; 79 of them P0: A→D 61, A→C 18). Draft baseline 1,267 → 1,271: B-0499, B-0547, C-0043 and C-0282 enter (corrected results); no row leaves. 9 master statuses re-derived by override (reason "IR7-01 status re-derived"). The rebuild also picked up dossier edits made after 01:43 (116 evidence_basis line references; A-0271 confidence Medium → Low and status likely, DSK-005 l.122 now PARTIAL; 32 Unverified_Findings source texts). As of the IR7-01 rebuild (before about 02:20, 2026-11-19) the live PROJECT_CONTROL/FEATURE_REGISTRY.csv was NOT rewritten (another team was editing it): the re-derived registry was PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv; the classes in this document and in the 04_ CSVs followed the staging file until the registry owner adopted it [superseded: adopted at about 02:20, see the IR-08 log line]. Application and technology counts are read from the live registries as found at 02:3x (IR7-04 work in progress by another team). No independent re-check yet (§15). Class table and "Counts toward a verified baseline" restated; 1DM+-only figure corrected 775 → 774 (computed). | IR7-01 (Final_Independent_Review_2.md); Board ruling D-090; scripts /home/claude/work/ir701/ (census.py, match.py, relabel_d090.py, build_registry_ir701.py = d091/build_registry.py with outputs redirected, write_docs_ir701.py = d091/write_docs.py with the 1DM+ count computed) |
| 2026-11-19 | IR8-01 (PM-1): the registry lead adopted the re-derived registry at about 02:20 — live `PROJECT_CONTROL/FEATURE_REGISTRY.csv` is now byte-identical to `FEATURE_REGISTRY_IR701_D090_staging.csv` (SHA-256 1381832460194cd636875047959359356ddd2f34aef43810d8ec23862aa168c4, 2,122,278 bytes, 2,845 rows; checked with sha256sum); previous live file kept as `PROJECT_CONTROL/FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv` (SHA-256 5d59c3ba…eb4f8a). The D-090 log line above saying the live registry "is NOT rewritten" is marked as of its time. `Registry_Source_Manifest.csv` row updated. Classes in the live registry: A 279 / C 255 / D 1,289 / E 107 / F 915 | Final_Independent_Review_3.md IR8-01 |
| 2026-11-19 | IR8-08 (PM-1): the 73 import technology rows not yet live (incl. TEC-010) promoted unchanged from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/TECHNOLOGY_REGISTRY_import.csv` into `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` (backup `TECHNOLOGY_REGISTRY_backup_before_IR8-08_2026-11-19.csv`); live technology count 71 → 144, checked with Python csv. Technology count in this file updated | Final_Independent_Review_3.md IR8-08 |
