# Unverified and Unresolved Findings — Wave 1

| Header | Value |
|---|---|
| Phase | 4 — Competitive Baseline (draft) |
| Owner role | CB |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `FEATURE_REGISTRY.csv`; `Tier1_Evidence_Verification.csv`; dossiers in `02_INDIVIDUAL_AUDITS/Other_Applications/` (D-087); master |
| Limits | Lists what is not verified; nothing here was re-read in this pass except as stated |

**ملخص عربي.** كل ما لم يُتحقق منه: الصفوف من فئتي E وF، والاستشهادات التي لم تؤكدها ملفات التدقيق الجديدة (122 استشهاداً، تبقى في القائمة ولا تُحذف وفق D-087)، ونتائج NOT FOUND وCONTRADICTED في التحقق من المستوى الأول، والصفوف التي يقول نصها إن جزءاً منها غير متحقق منه. القائمة الكاملة في Unverified_Findings.csv (1,322 بنداً).

Full list: `Unverified_Findings.csv` (1,322 items). Nothing listed here may be presented as verified (§10).

## 1. Summary

| Item type | Count |
|---|---|
| FEATURE CLASS F | 915 |
| FEATURE CLASS E | 107 |
| TIER1 NOT FOUND | 89 |
| SELF-DECLARED PARTLY UNVERIFIED (IR4-10) | 85 |
| DOSSIER CITATION NOT CONFIRMED (D-087) | 50 |
| DOSSIER CITATION NOT CONFIRMED (desktop product not audited) (D-087) | 47 |
| DOSSIER CITATION PARTLY CONFIRMED (D-087) | 20 |
| DOSSIER CITATION CONTRADICTED (D-087) | 4 |
| TIER1 CONTRADICTED | 4 |
| DOSSIER CITATION NOT FOUND (D-087) | 1 |

## 2. Master citations the new dossiers could not confirm (D-087)

Kept in the master, not deleted. The product's import record is not counted toward the row's class.

| Dossier | Application | Items |
|---|---|---|
| DSK-010 | DAP desktop (DSK-010, SpeedBit; via AND-004 dossier) | 47 |
| DSK-007 | uGet | 20 |
| ADJ-001 | yt-dlp (with TEC-010) | 11 |
| DSK-004 | XDM | 8 |
| AND-050 | Xunlei (Android) | 7 |
| DSK-029 | qBittorrent | 6 |
| AND-003 | Download Navi | 5 |
| AND-004 | Download Accelerator Plus (Android) | 5 |
| AND-007 | Loader Droid | 4 |
| AND-005 | Turbo DM | 3 |
| DSK-009 | EagleGet | 3 |
| DSK-006 | Persepolis | 2 |
| DSK-005 | Motrix | 1 |

Counts reconcile with the dossiers (D-091: corrected dossiers re-parsed): XDM 8 (5 not confirmed, 3 partial; 10 closed as confirmed), uGet 20 of 41, Download Navi 5, Persepolis 2 (C-0183 per-download, A-0277 partial; B-0048, B-0056, B-0273 closed), Motrix 1, Loader Droid 4, Xunlei 7 (desktop facts; relabelled "Xunlei (desktop)" by D-088 (4)), DAP Android 5, DAP desktop 47, EagleGet 3, Turbo DM 3 contradictions, yt-dlp 11 (B-0560 and A-0280 kept as records; yt-dlp removed from their found_in by D-091 (1)), qBittorrent 6 (corrected dossier: 6 PARTIAL, 0 not confirmed).

## 3. Features not verified

- Class F: 915 master rows — 774 from the repackaged 1DM+ copy only (held until DT-002 or a genuine APK), the rest with no admissible record.
- Class E: 107 master rows (store listings, marketing pages, single secondary sources).
- 85 class A–D rows whose own text says part of the claim is unverified (confidence capped Low; split the verified and unverified parts).
- Tier 1 results NOT FOUND (89) and CONTRADICTED (4): the product's claim is not counted.

## 4. Unresolved items

| Item | Status | Owner |
|---|---|---|
| RTF-0005 DPI-circumvention transport | EXCLUDED pending sponsor (SP-A); not staged | Sponsor |
| RTF-0006 update signed with the same key | Criterion of NFR-COMP-06 / FR-294 (D-085), not a row | PR |
| C-0483 "hidden ad fraud and bundled adware" (EagleGet) | Wording unsupported (S5 shows disclosed bundling only) — reword | Phase 4 owner |
| Xunlei rows A-0110, A-0188, A-0426, A-0427, A-0476, C-0217, C-0502 | Closed: relabelled "Xunlei (desktop)" by D-088 (4); DSK-035 now in the live registry (D-091 (4)) | — |
| 13 recorded T0 exceptions (D-088 (1)) | Provisional until DT-001; R1a weak-evidence freeze list (Quality_Control_Record §5.3) | Sponsor (DT-001) |

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: first unverified-findings file (D-087 applied) | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after D-088: Xunlei relabel and T0 exceptions closed or updated; counts re-computed (accepted class E rows now listed as master rows) | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-090 / IR7-01 (Verifier team, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | Board ruling D-090 applied (IR7-01, Verifier team): class A or C now needs a verbatim read. Of the 498 class A/C records in Tier1_Evidence_Verification.csv, 126 cite GitHub source files and were re-read verbatim on 2026-11-19 (curl of raw files pinned to mirror/jdownloader f274b298 and aniyomiorg/aniyomi 97414446): 119 held (11 of them NOT FOUND results that the verbatim read confirms; 5 class A records become C because only the source code was read verbatim; 10 mixed records keep C for the source part only, confidence capped Medium), 7 failed: 6 NOT FOUND results were wrong and are corrected (A-0136, C-0043, B-0547, C-0282 CONFIRMED; B-0087, B-0499 PARTIAL), and A-0531 does not hold in the verbatim source (becomes D Low). The other 372 records (IDM, 1DM, ADM and JDownloader vendor pages) cannot be reached here (the proxy refuses those hosts, 403) and become class D, confidence Low, note "summarised read, D-090". Of the 104 class A import records (IMPORT_PRE_PHASE1 Feature_Traceability_import.csv), 21 curl.se / rclone.org records were re-read verbatim from read-only sparse clones of the official documentation sources (curl/curl 0a108352 docs/cmdline-opts; rclone/rclone a6779f3d docs/content; nothing built or run): all 21 hold, EV-00321 with one detail corrected (MQTT, not MQTT(S)); the other 83 become class D, confidence Low. Registry classes re-derived by the unchanged §2 rules: A 670 → 279, C 200 → 255, D 950 → 1,289, E 107, F 918 → 915 (395 rows changed class: A→D 340, A→C 51, F→C 3, D→C 1; 79 of them P0: A→D 61, A→C 18). Draft baseline 1,267 → 1,271: B-0499, B-0547, C-0043 and C-0282 enter (corrected results); no row leaves. 9 master statuses re-derived by override (reason "IR7-01 status re-derived"). The rebuild also picked up dossier edits made after 01:43 (116 evidence_basis line references; A-0271 confidence Medium → Low and status likely, DSK-005 l.122 now PARTIAL; 32 Unverified_Findings source texts). As of the IR7-01 rebuild (before about 02:20, 2026-11-19) the live PROJECT_CONTROL/FEATURE_REGISTRY.csv was NOT rewritten (another team was editing it): the re-derived registry was PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv; the classes in this document and in the 04_ CSVs followed the staging file until the registry owner adopted it [superseded: adopted at about 02:20, see the IR-08 log line]. Application and technology counts are read from the live registries as found at 02:3x (IR7-04 work in progress by another team). No independent re-check yet (§15). Unverified_Findings.csv 1,331 → 1,322 items (rows whose Tier 1 NOT FOUND was corrected leave the list); 1DM+-only figure corrected 775 → 774 (computed). | IR7-01 (Final_Independent_Review_2.md); Board ruling D-090; scripts /home/claude/work/ir701/ (census.py, match.py, relabel_d090.py, build_registry_ir701.py = d091/build_registry.py with outputs redirected, write_docs_ir701.py = d091/write_docs.py with the 1DM+ count computed) |
| 2026-11-19 | IR8-01 (PM-1): the registry lead adopted the re-derived registry at about 02:20 — live `PROJECT_CONTROL/FEATURE_REGISTRY.csv` is now byte-identical to `FEATURE_REGISTRY_IR701_D090_staging.csv` (SHA-256 1381832460194cd636875047959359356ddd2f34aef43810d8ec23862aa168c4, 2,122,278 bytes, 2,845 rows; checked with sha256sum); previous live file kept as `PROJECT_CONTROL/FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv` (SHA-256 5d59c3ba…eb4f8a). The D-090 log line above saying the live registry "is NOT rewritten" is marked as of its time. `Registry_Source_Manifest.csv` row updated. Classes in the live registry: A 279 / C 255 / D 1,289 / E 107 / F 915 | Final_Independent_Review_3.md IR8-01 |
