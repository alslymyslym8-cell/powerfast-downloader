# IMPORT_NOTE — pre-Phase-1 research import (D-074)

Phase: pre-Phase-1 import (staging) · Owner role: PM-1 (lead) · Date: 2026-11-18 · Status: REGENERATED, NOT YET INDEPENDENTLY REVIEWED; full refresh (SY-7) after Board ruling D-091 on the 2,845-row master, 2,738 pre-Phase-1 rows (§9); earlier: feature files refreshed in the sync pass (2026-11-18, evening, §6) · Inputs: `/home/claude/out/baseline_master.csv` (2,738 rows, 18:34 baseline with the sync-pass overrides, SHA-256 `3c51c219…8e56c0f`; earlier build: 2,727 rows of 10:39), `/home/claude/research/` (reports, APK readings, reviewed merge maps), `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (F- IDs) · Limits: nothing re-read or tested for this import.

ملخص (تحديث D-091): أُعيد توليد الحزمة كاملة على القائمة الرئيسية الحالية (2,845 صفاً منها 2,738 صفاً من بحث ما قبل المرحلة الأولى، §9). ملخص سابق: هذه الحزمة تنقل بحث ما قبل المرحلة الأولى إلى صيغ المشروع، وأُعيد توليدها على القائمة الرئيسية الحالية (2,738 صفاً بعد تمريرة المزامنة؛ كانت 2,727). لا يُعدّ أي صف فيها متحققاً منه وفق Research_Standards، ولا يجوز نقلها إلى السجلات الحية قبل مراجعة مستقلة.

## 1. What this is

Staging files that carry the research done on 2026-11-18, before Phase 1 was authorised, into the project's registry formats. Every row is marked as a pre-Phase-1 import, not verified under Research_Standards. Facts not in our research are `NOT INVESTIGATED` or `UNKNOWN`. Evidence classes are *proposed* (§2): APK static reading D; open-source code C; official documentation A; other web pages D; our status "likely" → E, "unverified" → F. Access date for all records: 2026-11-18. The live registries (`PROJECT_CONTROL/*_REGISTRY.csv`) were not touched.

## 2. Files and counts (data rows)

| File | Rows |
|---|---|
| PROJECT_CONTROL/FEATURE_REGISTRY_import.csv | 2,738 (sync pass; was 2,727) |
| PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv (our_id, Arabic text, tier, status, notes) | 2,738 (sync pass; was 2,727) |
| 04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv | 3,951 (sync pass: 3,927 kept as relabelled under D-079 + 24 appended; §6) |
| PROJECT_CONTROL/APPLICATION_REGISTRY_import.csv (18 seed updates, 120 new) | 138 |
| PROJECT_CONTROL/TECHNOLOGY_REGISTRY_import.csv | 98 |
| PROJECT_CONTROL/SOURCE_REGISTRY_import.csv | 686 |
| PROJECT_CONTROL/EVIDENCE_STORE/Evidence_Manifest_import.csv | 53 |
| PROJECT_CONTROL/app_name_map.csv | 246 |
| PROJECT_CONTROL/category_domain_map.csv | 53 |
| 06_INNOVATION/Innovation_Proposals_import.csv | 120 |
| 03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix_candidates_import.csv | 132 |
| 03_TECHNICAL_RESEARCH/Universal_Acquisition/File_Format_Registry_candidates_import.csv | 22 |
| RESEARCH_RECORDS/ (stored copies of the research files) | 53 files |

Headers equal the live project files exactly. The innovation file has no live template yet; its columns follow the ten Phase 6 fields plus our own. Byte sizes and SHA-256: `IMPORT_MANIFEST.csv`.

## 3. ID rules

- **Feature IDs (F-):** taken exactly from `Feature_Prioritization.csv` for the same our_id (2,706 rows). 2,703 match the previous import. 3 (A-0498, C-0256, C-0267) carry the ID of a row retired at the 10:39 rebuild, as Phase 8 decided; their prefix differs from the domain this import would compute (noted in `_extra`). 21 rows Phase 8 marked "F-ID pending" got new IDs: the next free number in the domain. Five retired IDs are not reused: F-PRO-0183 (FDM-0172), F-UIX-0312 (TDM-0049), F-UIX-0313 (TDM-0054), F-FIL-0089 (FDM-0233), F-CFG-0093 (TDM-0055).
- **App, technology, source and innovation IDs:** unchanged from the previous build (all 138, 98, 686 and 120 rows identical). No new source was needed.
- **Evidence IDs (EV-):** reused by natural key. Traceability: feature_id + source_id + app_id; 3,894 reused (3,205 identical, 689 with changed text, mainly the merge-review note), 33 new, 27 old IDs retired with their rows. Manifest: stored file; 53 reused (2 files changed: baseline_master.csv and the .xlsx).
- PRT- and FMT- IDs are not assigned; they belong to Phase 2.

## 4. Known weaknesses

1. **1DM+ matches:** 165 of 691 automatic matches (24%) were wrong or partial before the row-by-row review. Corrected, but the review itself was not independently checked.
2. **Four other apps** (FDM, Turbo DM, Flud, tTorrent): the review changed 35 of 803 decisions (about 4%). Residual errors are likely. The ADM merge map was not reviewed row by row.
3. **The 1DM+ APK was repackaged by a third party** (signing file BALA.RSA, mod strings). It is not the developer's build; premium features were probably unlocked.
4. **"Confirmed" means read, not tested.** Nothing was installed, run or measured. All APK findings are static readings.
5. **Requirements additions** (124 R- rows): sources were read through WebFetch, an automated reader that returns summaries, not full pages. No person read them.
6. Only 109 traceability records cite a URL. 1,465 point to a consolidated report row (class D, provisional); the reports hold the URLs per product. No record reached class C.
7. 77 feature rows name no application or technology (only documents or absence findings); 32 of these name only a placeholder ("none found", "hypothesis").
8. App names in `found_in` were normalised by judgement (cross-platform names such as FDM, Gopeed, AB DM); see `app_name_map.csv`.
9. Domains and scope flags (security DEFERRED, payment OUT OF SCOPE) were set by rules, not by reading each row.

## 5. How to review before promotion

1. Re-run the integrity checks: every CSV parses; FEATURE_REGISTRY_import has 2,738 unique feature_id rows (sync pass); every evidence_id in it exists in the traceability file; every source_id resolves; hashes match `IMPORT_MANIFEST.csv`.
2. Compare our_id → feature_id with `Feature_Prioritization.csv`; confirm the 21 new IDs and the 3 carried IDs.
3. Sample at least 5% of the matched APK rows per app (more for 1DM+), checking the cited resource in the stored APK reading.
4. Check every class A and E/F record, and a sample of class D, against Research_Standards §2; the reviewer assigns the final class.
5. Read the 77 rows without an application and decide whether they stay.
6. Confirm scope flags against §24–25.
7. Promote only rows that pass, with the reviewer's name in `verified_by`. Until then, nothing here is evidence.

## 6. Sync pass (PM with the Chief Architect, 2026-11-18, evening)

How the feature files were produced (unchanged method): `/home/claude/merge_tools2/build2.py` reads `/home/claude/out/baseline_master.csv`, takes each F- ID from `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv`, reuses earlier IDs from this folder, and writes the package to a staging folder. For the sync pass a copy (`/home/claude/work/sync/build3.py`) was run on the 2,738-row master with two changes only: the row-count checks (2,727 → 2,738) and reuse of this folder's earlier F- ID for rows that Phase 8 still marked "F-ID pending". Only these files were taken from that run:

| File | Change |
|---|---|
| PROJECT_CONTROL/FEATURE_REGISTRY_import.csv | Replaced: 2,738 rows. 2,701 F- IDs unchanged; 21 rows Phase 8 had marked "F-ID pending" keep this folder's earlier IDs; 16 rows new in the 18:34 master got new IDs (A-0120, B-0027, B-0613, A-0447, FDM-0197, FDM-0183, FDM-0211, FDM-0276, FLD-0071, FLD-0074, TTL-0056, TTL-0062, TDM-0127, TDM-0143, TDM-0230, ADM-0465); 5 retired rows dropped (A-0498, A-0537, B-0707, C-0341, ADM-0299; their F- IDs are not reused). 16 circumvention rows now show the master's "restricted or infeasible (access-control circumvention, §23; D-082)" feasibility. All 37 formerly pending F- IDs were written back to `Feature_Prioritization.csv` (0 mismatches) |
| PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv | Replaced: 2,738 rows; the D-079 note "evidence only from a repackaged 1DM+ APK — counts toward nothing until DT-002" is in `our_notes` of the 775 1DM+-only rows (from the master) |
| 04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv | **Kept as relabelled under D-079** (3,927 rows unchanged). 24 records needed by the new or changed feature rows were appended, with the same D-079 relabel script (`/home/claude/work/relabel_import.py`; 14 relabelled) and a note in `correction_2026_11_18`. 47 older records are no longer referenced by the feature file (records of the 5 retired rows and of matches changed by merge review 2); they are kept, not deleted |
| Not refreshed | Application, technology, source, manifest, innovation and candidate files, and RESEARCH_RECORDS (which still holds the 2,727-row master of 10:39 as a stored research record). A full run would add 10 sources and 10 stored files from research written after 17:51 (merge review 2); that belongs to the review before promotion |

Checks (Python `csv`): FEATURE_REGISTRY_import 2,738 unique feature_id; every evidence_id it cites exists in the traceability file (0 missing); every traceability source_id exists in SOURCE_REGISTRY_import (0 missing); IMPORT_MANIFEST.csv re-hashed for the changed files.

## 7. Correction log — Board ruling D-084 (2026-11-18)

| Change | Where |
|---|---|
| `PROJECT_CONTROL/FEATURE_REGISTRY_import.csv` refreshed by the §6 method (`/home/claude/work/sync/build3.py`, run with `python3 -I` on the master rebuilt with the D-084 overrides, SHA-256 `f0050153…ecda965bc`); only this file was taken from the run. 5 rows changed, field `android_feasibility` only: F-NET-0102 (A-0451), F-NET-0103 (A-0452), F-NET-0105 (A-0454), F-NET-0106 (B-0728), F-NET-0107 (B-0730) now "restricted or infeasible (access-control circumvention, §23; D-082, D-084)". 21 circumvention rows in all. `FEATURE_REGISTRY_import_extra.csv` came out byte-identical and was not replaced; traceability and the other files unchanged | PROJECT_CONTROL/FEATURE_REGISTRY_import.csv |
| `IMPORT_MANIFEST.csv` re-hashed for that file (every other listed file re-checked: hashes match) | IMPORT_MANIFEST.csv |

Checks (Python `csv`): 2,738 unique feature_id; every evidence_id cited exists in the traceability file (0 missing).

## 8. Correction log — Board ruling D-088 (consolidation team with PR, 2026-11-18)

| Change | Where |
|---|---|
| `PROJECT_CONTROL/FEATURE_REGISTRY_import.csv` refreshed by the §6 method: a copy of `build3.py` (`/home/claude/work/d088/build4.py`, run with `python3 -I`, package written to `/home/claude/work/d088/pkg4`) on the master rebuilt after D-088 (2,837 rows, SHA-256 `3f0893e0…1b5cc6ec`); only this file was taken. Inputs to the run: the 2,738 pre-Phase-1 rows only (the 99 accepted staging rows S-0001…S-0099 are Phase 3/4 rows and live in the registry, not in this import); for the 65 rows that received a D-088 (3) dossier found_in addition (76 additions) the pre-D-088 found_in was used (dossier evidence is carried by the live registry, not by pre-Phase-1 records); "Xunlei (desktop)" (D-088 (4)) maps to the same DSK-035; KOReader (RT-OBJ-008, row R-0078) is recorded as a placeholder name (no product ID in the pre-Phase-1 catalogue); the round-4 status "unverified (repackaged source, D-082)" is read as "unverified". Header columns are the 27 template columns (the live registry's Phase 3 columns are not part of the import) | PROJECT_CONTROL/FEATURE_REGISTRY_import.csv |
| Result: 2,738 rows, all F- IDs unchanged; 936 rows differ from the D-084 version: `verification_status` 929 and `evidence_class` 914 (status changes of correction round 4 IR4-03, of Phase 3/4 RT-OBJ-006 and of D-088 (3) reached the import for the first time), `detailed_description` 4 (qBittorrent widenings A-0304, A-0321, A-0340, A-0366, D-088 (3)), `evidence_ids` 3 (A-0017 stale ADM record dropped; A-0275 and C-0209 records changed by correction round 4), `security_implications` 1 | same |
| `04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv`: 3 records needed by the changed rows appended (D-079 relabel script `relabel_import.py` applied; note in `correction_2026_11_18`). The run numbered them EV-04052…EV-04054; they were renumbered EV-04141…EV-04143 because EV-04042…EV-04140 are the live records of the staging rows accepted by D-088 (2) (Feature_Traceability.csv); 3,954 records. The live build keeps those staging IDs (build_registry.py ignores records marked "D-088 import refresh" when it numbers staging evidence) | 04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv |
| `IMPORT_MANIFEST.csv` re-hashed for the two files; the other 65 listed files re-checked: hashes match. `FEATURE_REGISTRY_import_extra.csv`, the application, source, manifest and candidate files were not taken (full refresh still SY-7) | IMPORT_MANIFEST.csv |

Checks (Python `csv`): 2,738 unique feature_id; every evidence_id cited exists in the traceability file (0 missing); traceability IDs unique.

## 9. Full refresh (SY-7) — Board ruling D-091 final sync (PR with the consolidation team, 2026-11-18)

| Change | Where |
|---|---|
| Full run of the §6 method (copy `/home/claude/work/d091/build5.py` of `build4.py`, `python3 -I`, package written to `/home/claude/work/d091/pkg5`, log `run5.log`) on the master rebuilt after D-091 (2,845 rows, SHA-256 `bc829411…996a7a00`). Inputs: the 2,738 pre-Phase-1 rows only (S-0001…S-0107 live in the registry); the pre-D-088 found_in for the D-088 (3) rows and the pre-D-091 found_in for the 29 rows whose found_in D-091 (1) changed (dossier evidence is carried by the live registry); new evidence IDs start after the live records (EV-04152 onward) so no live ID is reused | whole folder |
| **Taken from the run (all files except one):** FEATURE_REGISTRY_import.csv (2,738 rows; F- IDs unchanged; 14 rows differ: 11 status/class from the D-091 re-derivation, 3 descriptions — X-0025, B-0273, A-0304 rewordings), FEATURE_REGISTRY_import_extra.csv (2,738), APPLICATION_REGISTRY_import.csv (138), TECHNOLOGY_REGISTRY_import.csv (98), SOURCE_REGISTRY_import.csv (686 → 696: 10 sources for the research files written after 17:51, merge review 2), EVIDENCE_STORE/Evidence_Manifest_import.csv (53 → 63), app_name_map.csv (246 → 248), category_domain_map.csv, Innovation_Proposals_import.csv (120), the two candidate files (132, 22), and RESEARCH_RECORDS (stored copies refreshed; `baseline_master.csv` there is now the 2,845-row master, stored as a research record) | PROJECT_CONTROL/, 03_/, 06_/, RESEARCH_RECORDS/ |
| **Kept:** 04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv (3,954 records). The run generated no new record (3,903 reused by natural key, 0 new) and no longer generates 51 old records (rows retired or links changed by merge review 2), which are kept, never deleted. The regenerated copies differ from the stored ones only in the "Our status" echo and the class derived from it (915 records): that status is now the Phase 3/4 status derived from the registry class (RT-OBJ-006), so taking it would feed the live classification back into its own input; the stored D-079-relabelled pre-Phase-1 records are kept | 04_MASTER_FEATURE_DATABASE/ |
| IMPORT_MANIFEST.csv rebuilt: every file in the folder hashed (75 files; the 10 older RESEARCH_RECORDS files of merge review 2 that the run no longer copies are kept and listed) | IMPORT_MANIFEST.csv |

Checks (Python `csv`): FEATURE_REGISTRY_import 2,738 unique feature_id; every evidence_id it cites exists in the traceability file (0 missing); traceability IDs unique (3,954); every SRC- source_id in the traceability file exists in SOURCE_REGISTRY_import (0 missing). SY-7 is closed by this refresh.
