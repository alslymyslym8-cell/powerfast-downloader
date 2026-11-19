# Database Quality-Control Record — Wave 1 (Phase 3)

| Header | Value |
|---|---|
| Phase | 3 — Research Consolidation (fast track D-075, download module only) |
| Owner role | CB-3 with the CQO (QC officer) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `04_MASTER_FEATURE_DATABASE/` (Feature_Traceability, Feature_Matrix, Tier1_Evidence_Verification, Registry_Source_baseline_master.csv SHA-256 `ba17d0350898b9ed…`); `IMPORT_PRE_PHASE1/`; `/home/claude/research/*_merge_map.csv`, `adm_merge_review2.csv`; `/home/claude/apk_out/` (ADM 14.0.38 readings, read only); dossiers in `02_INDIVIDUAL_AUDITS/`; D-079…D-088 |
| Limits | Checks are by script over the files named; nothing was installed, run or tested. Classes rest on records read earlier by other agents; this pass re-read only the ADM APK readings for the five leftover rows. All checks were run by the same model family that built the data (§15 disclosure); an independent re-check is still required (IR4-12) |

**ملخص عربي.** تحديث D-091: أُعيد تشغيل الفحوص بعد قبول ثمانية مقترحات من ملفات التدقيق المصحّحة (S-0100…S-0107) وتصحيح عمود found_in لعدة صفوف؛ القائمة الرئيسية 2,845 صفاً. هذا سجل ضبط الجودة لقاعدة الميزات الموحدة (المرحلة 3)، أُعيد تشغيله بعد قرار المجلس D-088. القائمة الرئيسية الآن 2,845 صفاً بعد قبول 99 صفاً من قائمة الانتظار (S-0001…S-0099) بمعرّفاتها F- نفسها، وأُضيفت أسماء التطبيقات التي اقترحتها ملفات التدقيق إلى عمود found_in بفئة دليلها، وصُحّح اسم Xunlei لسطح المكتب. نتيجة الفحوص: 18 من 18 ناجحة أو موثقة، وفحص المستويات **مستوفى مع 13 استثناءً مسجلاً** (صفوف تبقى في T0 مؤقتاً حتى اختبار DT-001)، وخرجت 8 صفوف ليست ميزات أو خارج النطاق من أرضية خط الأساس، وأعيد تصنيف C-0407 إلى T4. لذلك **اجتاز ضبط الجودة مع استثناءات مسجلة**؛ يبقى التحقق المستقل مطلوباً.

## 1. Verdict

**Database QC: PASSED — met with 13 recorded exceptions (D-088 (1)).** Every other mechanical check passes; the tier check is met with the 13 recorded T0 exceptions of §5.3, provisional until DT-001 and on the R1a weak-evidence freeze list. Gate effect: §21 condition 10 is met with recorded exceptions; an independent re-check (§15, IR4-12) is still required.

## 2. How the evidence class was derived (rules applied by script)

| Step | Rule | Source |
|---|---|---|
| 1 | Records per row: Tier 1 verification records (by our_id and product), import traceability records (by feature_id), Phase 2 dossier re-reads with a per-row result table (DSK-004…007, ADJ-001), two APK conflict resolutions (A-0123, A-0521 from FDM-0174/0182) | Tier1_Evidence_Verification.csv; IMPORT_PRE_PHASE1 Feature_Traceability_import.csv; dossiers |
| 2 | Repackaged 1DM+ APK records: INADMISSIBLE, count toward nothing | D-079 (5), D-082 (1) |
| 3 | Tier 1 NOT FOUND / CONTRADICTED: the product's claim is not counted and the import record for that product is superseded; a Tier 1 record that re-checked the same source supersedes the import record | IR4-04 |
| 4 | Dossier citation NOT CONFIRMED / CONTRADICTED: that product's import record is not counted (row kept, D-087) | D-087 |
| 5 | Static APK reading D (Medium); "likely" readings D Low and cannot establish T0; vendor manuals/help/changelogs A; store listings and vendor marketing E; readable source C | D-079 (1)(2)(4) |
| 5a | Board ruling D-090 (IR7-01): class A or C only for a verbatim read of the page or file (raw file or read-only clone, never built or run); a record read only through a summarising fetch, or by an unrecorded method, is class D, confidence Low ("summarised read, D-090") until re-read verbatim | D-090 |
| 6 | Import records that point only to a consolidated research row (no per-row URL) count at their class with confidence capped Low | IMPORT_NOTE §4 item 6 |
| 7 | Row class = strongest admissible class among A–D (A>B>C>D); else E if an admissible E record exists; else F. Confidence = best confidence among records of that class; capped Low where the row's own text says part of it is unverified | §2; task rule |
| 8 | Status in the master derived from the class: A–D confirmed (likely if every best record is likely/partial), E likely, F unverified; 1DM+ rows keep "unverified (repackaged source, D-082)" | RT-OBJ-006 |

## 3. Checks run

| # | Check | Result | Detail |
|---|---|---|---|
| 1 | Every CSV parses with Python csv; no row has extra or missing fields | **PASS** | 9 files; none malformed; rows: FEATURE_REGISTRY.csv 2,845, Feature_Traceability.csv 4,061, Feature_Matrix.csv 2,845, Unverified_Findings.csv 1,322, Duplicate_Merge_Record.csv 518, Minimum_Baseline.csv 2,845, Registry_Source_baseline_master.csv 2,845, APPLICATION_REGISTRY.csv 630, TECHNOLOGY_REGISTRY.csv 144 (71 at the QC run; 144 after the IR8-08 promotion of 73 import rows, re-parsed with Python csv by PM-1 on 2026-11-19: 144 rows × 25 fields, IDs unique, none malformed) |
| 2 | Feature IDs unique and in the §4 format F-<DOMAIN>-#### | **PASS** | 2,845 rows, 2,845 unique F- IDs; 2,845 unique our_id |
| 3 | Master and registry agree (every master row once; accepted staging rows keep their F- IDs, D-088 (2)) | **PASS** | master 2,845 = registry MASTER rows 2,845; staging rows 0; 107 accepted rows (S-0001…S-0099 by D-088 (2), S-0100…S-0107 by D-091 (1)) carry the F- IDs reserved for them |
| 4 | Every registry row traces to at least one evidence record that exists (§3, Phase 3 exit) | **PASS** | 2,845 of 2,845 rows traced; missing: none |
| 5 | Evidence IDs unique in Feature_Traceability.csv | **PASS** | 4,061 records, 4,061 unique EV IDs |
| 6 | Every row has one evidence class A–F and a confidence (§2, §21 condition 4) | **PASS** | class distribution (all rows): A 279, C 255, D 1,289, E 107, F 915 |
| 7 | No class A–D row rests only on inadmissible, superseded or not-confirmed records (D-079, D-082) | **PASS** | 0 rows; 1DM+ records counted toward nothing: 2,258 records excluded |
| 8 | Tier logic: T0 only with admissible ADM evidence (class A–D for AND-001, not "likely"-only, not NOT FOUND) | **MET WITH 13 RECORDED EXCEPTIONS (D-088 (1))** | 446 of 467 T0 rows have admissible ADM evidence; 13 recorded exceptions provisional until DT-001 (§5.3); 8 out-of-scope or non-feature rows keep the letter T0 as a record only and are outside the floor; C-0407 re-tiered T0 → T4; other failures: 0 |
| 9 | No row raised to T1 by a 1DM+ match alone (merge.py fix) | **PASS** | 13 rows keep their own tier (log key ODM_tier_raise_blocked). Separate known residue: 774 1DM+-only rows still carry the letter T1 as a pointer (correction round 4, IR4-03) with class F |
| 10 | Master status equals the status derived from evidence (RT-OBJ-006) | **PASS** | 155 statuses changed by override in Phase 3/4, 4 after D-088 (3) and 11 after D-091; mismatches after rebuild: 0 |
| 11 | Access-control circumvention rows recorded as restricted or infeasible and excluded (D-082 (2), D-084) | **PASS** | 24 rows, all scope EXCLUDED |
| 12 | DAP desktop rows relabelled "DAP (desktop)" (D-086); Xunlei desktop rows relabelled "Xunlei (desktop)" (D-088 (4)) | **PASS** | 47 rows relabelled (source_app_ids DSK-010); 8 rows keep plain "DAP": the AND-004 dossier (l.133) found them consistent with the Android listing, so they map to AND-004; Xunlei: the 7 rows named by the AND-050 dossier (l.125–135) relabelled "Xunlei (desktop)" (DSK-035); A-0424, A-0425, B-0169, B-0708 keep plain "Xunlei" (not named as desktop facts by the dossier) |
| 13 | Registry source copy byte-identical to the rebuilt master | **PASS** | SHA-256 ba17d0350898b9edf20c3423e85d81f9d9c967aacd52da1e318d77da1a6889cb |
| 14 | Rows whose own text says part of the claim is unverified | **FLAGGED** | 85 rows (class A–D): confidence capped Low; listed in Unverified_Findings.csv (IR4-10, RT-OBJ-006) |
| 15 | found_in names ADM but tier is not T0 | **INFO** | 12 rows: found_in records who claims the feature; tier and class record the admissible basis (convention kept from correction round 4) |
| 16 | Duplicates reconciled (§21 condition 6) | **PASS** | 175 merged by merge.py; 9 aliases (Phase 8) + 15 accepted by D-088 (2) (14 same-name, R-0021); 6 bundled rows split (D-088 (2)); 54 same-name groups all decided; staging overlap checks closed by D-088 (2); 4 items OPEN: the 4 Phase 3 overlaps (B-0579, C-0062, C-0142, C-0206), which Phase 8 now keeps as distinct rows with their own priorities (Feature_Prioritization.md §18) |
| 17 | Dossier found_in additions, removals, widenings and rewordings applied with the dossier evidence class (D-088 (3), D-091 (1)) | **PASS** | 98 found_in additions (76 D-088, 22 D-091), 7 removals or relabels (D-091), 4 qBittorrent widenings, 12 rewordings (D-091) applied by master_overrides.csv; each addition adds a dossier record (class C; A for XDM for Android; D for EagleGet) |
| 18 | Every count of verified or baseline rows excludes class F (D-088 (5)) | **PASS** | 0 class F rows in the draft baseline; the 774 1DM+-only rows keep the letter T1 as a pointer; tier counts without class F: T0 464, T1 763, T2 450, T3 201, T4 52 |

## 4. Class distribution

| Class | Master rows | Share | of which accepted S- rows (D-088 (2), D-091 (1)) | Before D-091 |
|---|---|---|---|---|
| A | 279 | 9.8% | 38 | 664 |
| B | 0 | 0.0% | 0 | 0 |
| C | 255 | 9.0% | 46 | 182 |
| D | 1,289 | 45.3% | 19 | 959 |
| E | 107 | 3.8% | 4 | 111 |
| F | 915 | 32.2% | 0 | 921 |
| Total | 2,845 | 100% | 107 | 2,837 |

Class changes against the pre-D-091 registry (same rows): A→C 54, A→D 341, C→A 2, D→A 3, D→C 8, E→A 2, E→C 2, F→A 2, F→C 4. Cause: the D-091 found_in additions add a class C (A) dossier record to the rows they name, and the corrected dossiers (verbatim re-reads under D-090) re-class some rows up or down (e.g. A-0031 A→D: Persepolis release note now D Low). Statuses re-derived after D-091: A-0178 confirmed→likely, A-0239 likely→confirmed, A-0295 unverified→confirmed, A-0299 likely→confirmed, A-0312 likely→confirmed, A-0324 likely→confirmed, A-0330 confirmed→likely, ODM-0859 unverified (repackaged source, D-082)→confirmed, B-0193 likely→confirmed, B-0505 likely→confirmed, X-0025 unverified→likely. (After D-088: A-0269 likely→confirmed, B-0124 unverified→confirmed, B-0204 unverified→confirmed, X-0013 unverified→confirmed.)

Confidence within classes (master): A/Low 27; A/Medium 252; C/High 66; C/Low 20; C/Medium 169; D/High 2; D/Low 757; D/Medium 530; E/Low 107; F/Low 915. Class F contains the 774 rows whose only source is the repackaged 1DM+ APK (held, D-079 (5)). No row is class B (no sponsor testing yet).

Tier × class (master): T0·A 30; T0·C 47; T0·D 385; T0·E 2; T0·F 3; T1·A 114; T1·C 74; T1·D 539; T1·E 36; T1·F 855; T2·A 73; T2·C 131; T2·D 214; T2·E 32; T2·F 28; T3·A 58; T3·C 2; T3·D 112; T3·E 29; T3·F 16; T4·A 4; T4·C 1; T4·D 39; T4·E 8; T4·F 13

## 5. Leftovers resolved in this pass

### 5.1 Five T0 P0 rows without admissible ADM evidence (IR4-04 W4, RT-OBJ-007 (a))

Decided by reading `research/adm_apk_delta.csv`, `adm_merge_review2.csv` and the ADM 14.0.38 readings (`/home/claude/apk_out/strings_default.xml`, `AndroidManifest.xml`, `public.xml`; the task named `apk_out/adm/`, which does not exist — the ADM readings sit at the top of `apk_out/`, `manifest_info.json` package com.dv.adm 14.0.38). Nothing was executed. Re-tier by `master_overrides.csv`.

| Row | Was | Now | Evidence | Phase 8 now (P · release · FR) |
|---|---|---|---|---|
| B-0579 Open with preferred app | T0 | **T1** | ADM-0034 (s111 "Open", system chooser) moved to C-0082/C-0081 by merge review 2 (verdict WRONG for B-0579). Per-type default apps: genuine 1DM web research (team2 D-135), Download Navi, AB DM. ADM part = C-0082 (T0) | P1 · R2 (build plan Phase 2:  · FR-172 |
| C-0062 Tap to start/stop, tap finished to open | T0 | **T1** | Gesture not visible to static reading (ADM-0024/0025/0034 are menu actions). Tap on a finished item = C-0123 (T0, ADM-0050, s813). Per-row start/pause: FDM-0015, FLD-0097 | P1 · R2 (build plan Phase 2:  · FR-215 |
| C-0142 Notification channels | T0 | **T1** | No ADM channel ID read; s227/s231 are setting labels (C-0136/C-0139/C-0148); only ADM source is an APKMirror 7.5.2 listing (E). Channels read: FDM-0239, FLD-0030, TTL-0121 (TDM-0056 likely) | P0 · R1a (MVP core: engine, j · FR-222 |
| C-0206 Material design interface | T0 | **T1** | No delta row for the Material style; ADM Material You toggle s1081 = C-0212 (T0, ADM-0319). FDM-0252 Material controls | P1 · R2 (build plan Phase 2:  · FR-237 |
| C-0467 Screen-reader usability | T0 | **T4** | Only a blind-users download site (E, likely); Tier 1 NOT FOUND; no download manager documents it; requirement rests on §18 "accessibility" | P0 · R1a (MVP core: engine, j · FR-294 |

### 5.2 Other corrections in the master (overrides, reasons in `master_overrides.csv`)

| Item | Change | Basis |
|---|---|---|
| merge.py 1DM+ tier raise | `ODM_tier_to_T1` removed: a 1DM+ match no longer raises a tier; 13 rows return to their own tier (A-0145 T1→T2, A-0202 T1→T3, A-0203 T1→T3, A-0239 T1→T2, A-0371 T1→T2, A-0416 T1→T3, A-0418 T1→T3, B-0288 T1→T3, B-0441 T1→T2, B-0449 T1→T2, B-0452 T1→T2, B-0454 T1→T2, C-0475 T1→T2) | D-079 (5), D-082 (1), IR4-03 |
| DAP desktop | 47 rows relabelled "DAP (desktop)" (source_app_ids DSK-010) | D-086; AND-004 dossier l.134 |
| R-0078 OPDS client | T4 → T1 (KOReader, Red Team source) | RT-OBJ-008 |
| A-0152 HTTP/2 | T2 → T4 (Android libraries OkHttp/Cronet; no Android download manager documents it) | RT-OBJ-008 |
| A-0017 Turbo mode | stale adm_evidence ADM-0196;ADM-0197 cleared | RT-OBJ-008 |
| A-0123, A-0521 | unverified → confirmed for FDM Android (FDM-0174, FDM-0182; D Medium); desktop UNKNOWN | RT-OBJ-006/008; AND-006 dossier C5 |
| Status column | 155 statuses set from the evidence class: confirmed→unverified 100, likely→confirmed 21, confirmed→likely 17, likely→unverified 15, unverified→confirmed 1, unverified→likely 1 | RT-OBJ-006 |
| A-0434, A-0436 | Split accepted (D-088 (2)): unlocking part class (a) EXCLUDED, transfer/torrent part class (c) with counsel; parents are umbrella headers | RT-OBJ-010/017, IR4-11, D-088 (2) |
| A-0174, A-0405, A-0184, B-0675 | Split accepted (D-088 (2)); parents are umbrella headers; R-0021 is an alias of A-0174 | RT-OBJ-017, D-088 (2) |

### 5.3 T0 rows without admissible ADM evidence — Board ruling D-088 (1) applied

| Row | Feature | Phase 8 now | ADM evidence found | D-088 (1) |
|---|---|---|---|---|
| A-0019 | Social-network / file-host accelerator claim | NOT A FEATURE (claim or fact w | Tier1 CONFIRMED; provisional consolidated-report record ; status likely | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| A-0156 | HLS (m3u8) as a download protocol | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| A-0157 | MPEG-DASH (mpd) as a download protocol | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| A-0269 | Mobile / desktop User-Agent choice | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| A-0271 | User-Agent presets / switcher | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| A-0272 | Custom request headers | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| ADM-0552 | Code: text encoding: CP1251 fallback when readin | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| B-0355 | Progressive media files | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0013 | Row info: speed, size, time | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0063 | Long-press opens context menu | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0151 | Notifications for finished, queued and failed | P0 | Tier1 CONFIRMED | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| ADM-0551 | Code: MIME map: Built-in extension to MIME table | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0368 | No account required | NOT A FEATURE (claim or fact w | Tier1 NOT FOUND for this product | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0452 | Intent: target folder | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0453 | Intent: request headers | P0 | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 LIKELY ( | Recorded T0 exception, provisional until DT-001; R1a weak-evidence freeze list |
| C-0477 | Banner ad | OUT OF CURRENT SCOPE | Tier1 CONFIRMED | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0478 | Full-screen interstitial ads | OUT OF CURRENT SCOPE | Tier1 NOT FOUND for this product | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0481 | Store flags: "Contains ads" and "In-app purchase | OUT OF CURRENT SCOPE | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 NOT FOUN | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0485 | What ADM Pro gates | OUT OF CURRENT SCOPE | SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked); Tier1 NOT FOUN | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0495 | Purchase restore across devices | OUT OF CURRENT SCOPE | Tier1 NOT CHECKED (user reviews not fetched; out of current scope); provisional consolidated-report record ; status like | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0510 | Sibling build outside the store | NOT A FEATURE (claim or fact w | Tier1 NOT CHECKED (4PDA threads refuse automated reading per team1; provisional consolidated-report record | Recorded only: leaves the baseline floor, keeps its record (T0 letter kept as a record of the ADM claim) |
| C-0407 | Statistics on past downloads | P2 | Tier 1 NOT FOUND for ADM; no other product evidence | Re-tiered T0 → T4 by its other evidence (none remains: class F); Phase 8 P1 → P2 |

### 5.4 Other D-088 items applied

| Item | Change | Where |
|---|---|---|
| D-088 (2) staging rows | 99 rows accepted into the master as S-0001…S-0099 (input file `/home/claude/work/accepted_staging_rows.csv`, read by merge.py before the overrides); each keeps its F- ID and its evidence record; tier as its source supports: T1 21, T2 47, T3 27, T4 4 | master, registry, traceability |
| D-088 (2) aliases and splits | 14 same-name aliases and R-0021 (alias of A-0174) accepted (rows kept, never deleted); 6 bundled rows split, parents kept as umbrella headers | Duplicate_Merge_Record.csv; Feature_Prioritization.csv |
| D-088 (3) found_in | 76 dossier found_in additions (XDM 17, Motrix 16, Persepolis 14, uGet 12, EagleGet 3, Cat-Catch 14) and 4 qBittorrent widenings, applied with the dossier's class (C; EagleGet D). The ruling's figure "76 (incl. 4 widenings)" counted the 76 found_in records; all 80 proposals are applied | master_overrides.csv (reason "D-088 (3)") |
| D-088 (4) Xunlei | A-0110, A-0188, A-0426, A-0427, A-0476, C-0217, C-0502: found_in "Xunlei (desktop)" (DSK-035) | master_overrides.csv |
| D-088 (5) class F | Baseline and verified counts exclude class F (check 18); 1DM+-only rows keep T1 as a pointer | Minimum_Baseline.csv |
| D-088 (6) registry | DSK-010, ADJ-001, DSK-029 added to `PROJECT_CONTROL/APPLICATION_REGISTRY.csv` from the pre-Phase-1 import | APPLICATION_REGISTRY.csv |
| D-091 (1) new rows | S-0100 Loopback integration endpoint that refuses web-page origins, (T2, class C); S-0101 External helper-tool installer that checks SHA-256 against t (T2, class C); S-0102 Per-site certificate exception with fingerprint, reviewable  (T1, class A); S-0103 Reserve a share of the connection for other apps (limit comp (T2, class C); S-0104 Browser-companion pairing with identity tiers (official / ve (T2, class C); S-0105 Network diagnostics: NAT-type detection by STUN and incoming (T2, class C); S-0106 Magnet file-selection window with a timeout; download all fi (T2, class C); S-0107 User-Agent preset that imitates a specific vendor's own clie (T2, class C) | master, registry (new F- IDs, new EV- records EV-04144…), Feature_Prioritization.csv |
| D-091 (1) found_in | 22 additions (XDM 9, Motrix 9, Persepolis 2, Cat-Catch 2) with the dossier class; removals or relabels: B-0502 (XDM), B-0560 and A-0280 (yt-dlp) removed; B-0029, A-0522 'XDM v7/8 (not re-read)'; B-0388, B-0528 'XDM v7/8 legacy (not read; absent in v9)'; rewordings S-0016, S-0022, S-0024, X-0025, B-0273, S-0046, S-0051, S-0053, A-0304; ODM-0859 T1 → T2 (XDM desktop evidence) | master_overrides.csv (reason "D-091") |
| D-091 (1) unverified findings | Dossier citations re-parsed from the corrected dossiers: XDM 18 → 8 (10 closed, now confirmed), Persepolis 5 → 2 (B-0048, B-0056, B-0273 closed), qBittorrent 11 → 6 | Unverified_Findings.csv |
| D-091 (2) classes | S-0107 class (a) EXCLUDED; A-0342 confirmed (a) for XDM and Motrix; JS-challenge part of S-0016 under B-0278; S-0014, S-0021 class (c) | Circumvention_Exclusions.md |
| D-091 (1), (4) registry | DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 version / licence / developer fields updated; DSK-035 Xunlei (desktop) added from the import | APPLICATION_REGISTRY.csv |

## 6. What this QC does not cover

- No independent re-check (§15): a reviewer other than the author must sample the classes (suggested: the 13 recorded T0 exceptions, all A–D rows of the five re-tiers, the 99 accepted rows, the 80 dossier found_in records, 5% of class D).
- The import's provisional classes (step 6) were not re-read row by row; {S['class_master'].get('D', 0):,} master rows are class D, many of them on consolidated-report records with confidence Low.
- Per-row legal class (permitted / terms-sensitive / evasion / DRM) for every row is not done (RT-OBJ-010 remains with Team P); only the circumvention list is applied.
- `channel_restrictions` stays NOT INVESTIGATED for most rows (§12).

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Created: first QC record for the consolidated Wave 1 database | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | QC re-run after Board ruling D-088: tier check met with 13 recorded exceptions (§5.3); checks 17–18 added; staging rows accepted (§5.4); class table re-computed. Re-run again after D-091 (§5.4 D-091 rows) | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-090 / IR7-01 (Verifier team, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | Board ruling D-090 applied (IR7-01, Verifier team): class A or C now needs a verbatim read. Of the 498 class A/C records in Tier1_Evidence_Verification.csv, 126 cite GitHub source files and were re-read verbatim on 2026-11-19 (curl of raw files pinned to mirror/jdownloader f274b298 and aniyomiorg/aniyomi 97414446): 119 held (11 of them NOT FOUND results that the verbatim read confirms; 5 class A records become C because only the source code was read verbatim; 10 mixed records keep C for the source part only, confidence capped Medium), 7 failed: 6 NOT FOUND results were wrong and are corrected (A-0136, C-0043, B-0547, C-0282 CONFIRMED; B-0087, B-0499 PARTIAL), and A-0531 does not hold in the verbatim source (becomes D Low). The other 372 records (IDM, 1DM, ADM and JDownloader vendor pages) cannot be reached here (the proxy refuses those hosts, 403) and become class D, confidence Low, note "summarised read, D-090". Of the 104 class A import records (IMPORT_PRE_PHASE1 Feature_Traceability_import.csv), 21 curl.se / rclone.org records were re-read verbatim from read-only sparse clones of the official documentation sources (curl/curl 0a108352 docs/cmdline-opts; rclone/rclone a6779f3d docs/content; nothing built or run): all 21 hold, EV-00321 with one detail corrected (MQTT, not MQTT(S)); the other 83 become class D, confidence Low. Registry classes re-derived by the unchanged §2 rules: A 670 → 279, C 200 → 255, D 950 → 1,289, E 107, F 918 → 915 (395 rows changed class: A→D 340, A→C 51, F→C 3, D→C 1; 79 of them P0: A→D 61, A→C 18). Draft baseline 1,267 → 1,271: B-0499, B-0547, C-0043 and C-0282 enter (corrected results); no row leaves. 9 master statuses re-derived by override (reason "IR7-01 status re-derived"). The rebuild also picked up dossier edits made after 01:43 (116 evidence_basis line references; A-0271 confidence Medium → Low and status likely, DSK-005 l.122 now PARTIAL; 32 Unverified_Findings source texts). As of the IR7-01 rebuild (before about 02:20, 2026-11-19) the live PROJECT_CONTROL/FEATURE_REGISTRY.csv was NOT rewritten (another team was editing it): the re-derived registry was PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv; the classes in this document and in the 04_ CSVs followed the staging file until the registry owner adopted it [superseded: adopted at about 02:20, see the IR-08 log line]. Application and technology counts are read from the live registries as found at 02:3x (IR7-04 work in progress by another team). No independent re-check yet (§15). QC checks 1–18 re-run on the rebuilt files: all PASS / MET (check 8 met with the 13 recorded exceptions; check 10 PASS after the 9 status overrides; check 14 FLAGGED 85 rows; check 15 INFO). Count fixed: class F holds 774 rows whose only source is the repackaged 1DM+ APK (the text said 775; the figure is now computed from the master). | IR7-01 (Final_Independent_Review_2.md); Board ruling D-090; scripts /home/claude/work/ir701/ (census.py, match.py, relabel_d090.py, build_registry_ir701.py = d091/build_registry.py with outputs redirected, write_docs_ir701.py = d091/write_docs.py with the 1DM+ count computed) |

| CSV file | Change (IR7-01, D-090) |
|---|---|
| `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` | 498 class A/C records: 126 re-read verbatim (119 held, 6 corrected, 1 failed → D); 372 → D (summarised read, D-090), confidence Low; note in column correction_2026_11_18; verification_basis records method, pinned URL/commit and date |
| `IMPORT_PRE_PHASE1/04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv` | 104 class A records: 21 re-read verbatim and held (EV-00321 wording corrected); 83 → D (summarised read, D-090), confidence Low; note in column correction_2026_11_18 |
| `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv` | Rebuilt from the import: phase3_admissibility shows the new class for the 104 records |
| `04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv` | Rebuilt: class / confidence per row re-derived (395 class changes) |
| `04_MASTER_FEATURE_DATABASE/Minimum_Baseline.csv` | Rebuilt: evidence_class and confidence re-derived; 4 rows enter the draft (B-0499, B-0547, C-0043, C-0282); 1,271 YES |
| `04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv` | Rebuilt: 1,322 items |
| `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` | Byte copy of the master rebuilt with 9 IR7-01 status overrides; SHA-256 ba17d0350898b9edf20c3423e85d81f9d9c967aacd52da1e318d77da1a6889cb |
| `PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv` | New staging file: the registry re-derived under D-090 (live FEATURE_REGISTRY.csv not touched by IR7-01; the registry owner adopted this file as the live registry at about 02:20, IR8-01) |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | IR8-01 (PM-1): the registry lead adopted the re-derived registry at about 02:20 — live `PROJECT_CONTROL/FEATURE_REGISTRY.csv` is now byte-identical to `FEATURE_REGISTRY_IR701_D090_staging.csv` (SHA-256 1381832460194cd636875047959359356ddd2f34aef43810d8ec23862aa168c4, 2,122,278 bytes, 2,845 rows; checked with sha256sum); previous live file kept as `PROJECT_CONTROL/FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv` (SHA-256 5d59c3ba…eb4f8a). The D-090 log line above saying the live registry "is NOT rewritten" is marked as of its time. `Registry_Source_Manifest.csv` row updated. Classes in the live registry: A 279 / C 255 / D 1,289 / E 107 / F 915 | Final_Independent_Review_3.md IR8-01 |
| 2026-11-19 | IR8-08 (PM-1): the 73 import technology rows not yet live (incl. TEC-010) promoted unchanged from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/TECHNOLOGY_REGISTRY_import.csv` into `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` (backup `TECHNOLOGY_REGISTRY_backup_before_IR8-08_2026-11-19.csv`); live technology count 71 → 144, checked with Python csv. Technology count in this file updated | Final_Independent_Review_3.md IR8-08 |
