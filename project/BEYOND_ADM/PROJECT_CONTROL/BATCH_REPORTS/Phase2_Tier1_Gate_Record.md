# Phase 2 gate record — Tier 1 (Wave 1, download module)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module); gate record under Research_Standards §27 and Board ruling D-092(4) |
| Owner role | VR-D1, Verifier named by D-092(2). VR-D1 wrote and corrected none of the dossiers before 2026-11-19. On that date it made the small fixes listed in §4 (D-092(3)) |
| Date | 2026-11-19 |
| Status | Gate record. All gates under D-075 are "provisional, sponsor approval pending". This record approves nothing on the sponsor's behalf. VR-D1's own edits of 2026-11-19 (Verifier lines, review rows, R-02, R-03, R-04, R-06) have not yet been checked by anyone else; the final independent review spot-checks them (D-092(3)) |
| Inputs used | `00_GOVERNANCE/Decision_Log.md` D-079, D-081, D-082, D-086–D-092; `PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md` (IR-03), `Phase_2_Dossier_Review_2.md` (IR-05), `Phase_2_Dossier_Review_3.md` (IR-06); the 20 Tier 1 dossiers in `02_INDIVIDUAL_AUDITS/`; `01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md`; `_Dossier_Template.md` |
| Limits | VR-D1 verified 7 dossiers itself (AND-001, AND-005, AND-006, DSK-001, DSK-003, DSK-007, DSK-008). For the other 13, this record repeats the latest independent review (IR-05 or IR-06) and does not re-verify them. WebFetch was used 5 times (budget 10): IDM news and options pages, and the FDM download page. Those reads count as class D (D-090). Nothing was installed, built or run |

## ملخص بالعربية

هذا سجل بوابة المرحلة الثانية للمستوى الأول. يضم المستوى الأول 20 منتجاً، ولكل منتج ملف تدقيق. خمسة عشر منها تطبيقات مدقَّقة. يُحتسب 1DM على مصادر الفئة A وE فقط إلى أن يُقرأ التطبيق الأصلي. الخمسة الباقية ملفات توثيقية فقط وتُدرج على حدة: FDM لسطح المكتب، وDAP لأندرويد، وLoader Droid، وXunlei لأندرويد، وEagleGet. الشرطان (2) و(3) من القرار D-092 تحققا. تحقق VR-D1 من الملفات السبعة التي لم يكن لها مُتحقِّق ووقّعها: 101 ادعاء، لم يفشل أي منها، و6 جزئية سببها أرقام تجاوزتها إعادة بناء الملفات لاحقاً أو اقتباس غير حرفي. وأُنجزت التصحيحات الصغيرة R-02 وR-03 وR-04 وR-06. لذلك تُغلق بوابة المستوى الأول بموجب D-092(4)، إغلاقاً مؤقتاً بانتظار موافقة الراعي (D-075). تبقى تعديلات VR-D1 بانتظار تدقيق عيّني في المراجعة المستقلة النهائية، وتبقى الشروط المنخفضة والفجوات التي يتابعها المجلس قائمة. خروج المرحلة الثانية للمستوى الثاني ما يزال مفتوحاً بانتظار قرار الراعي SD-12.

## 1. The 20 Tier 1 products

Form: **full**, **short** (full evidence, condensed presentation) or **documentation-only** (D-082(3), D-086, D-087: no access to the product; never INSPECTED; excluded from audited-application counts). "Verifier" means the named Verifier under D-090 and D-092. Where a corrector is named, D-092(1) records IR-06 as the independent check of that corrector's work.

| # | Product | Dossier | Form | Latest review and verdict | Verifier | Conditions carried |
|---|---|---|---|---|---|---|
| 1 | ADM | AND-001 | Full | VR-D1, 2026-11-19: VERIFIED WITH CONDITIONS (15 claims / 0 failed / 2 partial). Earlier: IR-05 ACCEPTED | VR-D1 | V-01 Low: mirrored vendor changelogs to D Low (D-090) or re-read verbatim. V-02 Low: refresh Tier 1 and import counts (files rebuilt 19:52 / 20:55) |
| 2 | 1DM / 1DM+ | AND-002 | Full | IR-06, 2026-11-19: wording closed (N-14). IR-03 ACCEPTED WITH CONDITIONS; evidence provisional | VR-C2 (corrector); IR-06 independent check (D-092(1)) | Counts only on class A / E vendor sources until genuine 1DM evidence (DT-002 or a genuine APK). The repackaged-APK rows count toward nothing (D-082(1), D-088(5)) |
| 3 | Download Navi (historical) | AND-003 | Full | IR-06, 2026-11-19: ACCEPTED | VR-C2; IR-06 independent check | None |
| 4 | Download Accelerator Plus (Android) | AND-004 | Documentation-only (short) | IR-06, 2026-11-19: ACCEPTED (documentation-only) | VR-C2; IR-06 independent check | Not an audited application |
| 5 | Turbo Download Manager | AND-005 | Short | VR-D1, 2026-11-19: VERIFIED (14 / 0 / 1). Earlier: IR-05 ACCEPTED (short form) | VR-D1 | V-01 Low: import count (240 records, exact app_id) |
| 6 | FDM (Android) | AND-006 | Full | VR-D1, 2026-11-19: VERIFIED WITH CONDITIONS (16 / 0 / 2). Earlier: IR-05 ACCEPTED | VR-D1 | V-01 Low: S6 / S9 to D Low (D-090) or re-read verbatim. V-02 Low: refresh Tier 1 section (259 / 28 / 25 / 23 / 2) and import count |
| 7 | Loader Droid | AND-007 | Documentation-only (short) | IR-06, 2026-11-19: ACCEPTED (documentation-only) | VR-C2; IR-06 independent check | Not an audited application |
| 8 | IDM | DSK-001 | Full | VR-D1, 2026-11-19: VERIFIED WITH CONDITIONS (14 / 0 / 0). Earlier: IR-05 ACCEPTED WITH CONDITIONS | VR-D1 | V-01 **Medium**: record a verbatim read of the vendor pages behind the 241 class A rows, or reclass them D Low (D-090). Board-tracked gap: trial-install decision |
| 9 | JDownloader 2 | DSK-002 | Full | IR-06, 2026-11-19: N-14 closed. IR-03 ACCEPTED WITH CONDITIONS; IR-05 re-check | VR-C2; IR-06 independent check | None |
| 10 | FDM (desktop) | DSK-003 | **Documentation-only** (short) | VR-D1, 2026-11-19: VERIFIED AS DOCUMENTATION-ONLY, WITH CONDITIONS (10 / 0 / 0). Earlier: IR-03 / IR-05 REJECTED as a full audit; re-class acceptable | VR-D1 | V-01 Low: cite D-082(3) / D-086 / D-087 in the banner. V-02 Low: S5 / S7 / S8 to D Low (D-090). Board-tracked gap: full desktop audit. Not an audited application |
| 11 | XDM | DSK-004 | Full (redone from clone) | IR-06, 2026-11-19: ACCEPTED WITH CONDITIONS (24 / 0 / 1) | IR-06 (Verifier of record, D-092(1)); corrector VR-B2 | R-02 (S-0014) and R-04 applied by VR-D1 2026-11-19; spot-check pending |
| 12 | Motrix | DSK-005 | Full | IR-06, 2026-11-19: ACCEPTED WITH CONDITIONS (19 / 0 / 0) | VR-B2; IR-06 independent check | R-02 ("du" = S-0107; Transmission = A-0342) applied by VR-D1; spot-check pending |
| 13 | Persepolis | DSK-006 | Full | IR-06, 2026-11-19: ACCEPTED (14 / 0 / 0) | VR-B2; IR-06 independent check | None |
| 14 | uGet (historical) | DSK-007 | Full | VR-D1, 2026-11-19: VERIFIED (17 / 0 / 0). Earlier: IR-05 ACCEPTED WITH CONDITIONS (N-17) | VR-D1 | N-17 / R-06 applied by VR-D1; spot-check pending |
| 15 | aria2 | DSK-008 | Short | VR-D1, 2026-11-19: VERIFIED WITH CONDITIONS (15 / 0 / 1). Earlier: IR-05 ACCEPTED (short form) | VR-D1 | V-01 Low: cite the clone for class A facts or reclass S4 / S5 D Low. V-02 Low: `--peer-id-prefix` = A-0342 class (a) (D-091(2)). V-03 Low: one non-verbatim quotation; ADR-003 already corrected |
| 16 | EagleGet (historical) | DSK-009 | Documentation-only (short) | IR-06, 2026-11-19: ACCEPTED (documentation-only, D-087) | VR-C2; IR-06 independent check | Not an audited application |
| 17 | yt-dlp (+ TEC-010 embedded engine) | ADJ-001 | Full | IR-06, 2026-11-19: ACCEPTED WITH CONDITIONS (18 / 0 / 0) | VR-C2; IR-06 independent check | R-03 (Y2 → D Low) applied by VR-D1; spot-check pending. R-08 Info (master counts disclosed) |
| 18 | qBittorrent | DSK-029 | Full | IR-06, 2026-11-19: ACCEPTED (13 / 0 / 0) | VR-C2; IR-06 independent check | R-08 Info only |
| 19 | Cat-Catch | DSK-221 | Full | IR-06, 2026-11-19: ACCEPTED WITH CONDITIONS (13 / 0 / 0) | VR-C2; IR-06 independent check | R-03 (K10 → D Low) applied by VR-D1; spot-check pending |
| 20 | Xunlei (Android) | AND-050 | Documentation-only (short) | IR-06, 2026-11-19: ACCEPTED (documentation-only) | VR-C2; IR-06 independent check | Not an audited application. Active product |

Twenty products, 21 Tier 1 records: TEC-010 is covered by ADJ-001 (D-081(1)). Every dossier now names a Verifier who is not its author. The seven VR-D1 dossiers each carry a signed line and a review-record row.

## 2. Counts

**Tier 1 audited applications (15).** AND-001 ADM; AND-002 1DM / 1DM+ (counted on class A / E vendor sources only until genuine 1DM evidence, D-082(1)); AND-003 Download Navi (historical); AND-005 Turbo DM (short form); AND-006 FDM Android; DSK-001 IDM; DSK-002 JDownloader 2; DSK-004 XDM; DSK-005 Motrix; DSK-006 Persepolis; DSK-007 uGet (historical); DSK-008 aria2 (short form); ADJ-001 yt-dlp (+ TEC-010); DSK-029 qBittorrent; DSK-221 Cat-Catch.

**Documentation-only dossiers (5), listed separately.** These are dossiers, not audited applications (D-082(3), D-086, D-087): DSK-003 FDM desktop, AND-004 Download Accelerator Plus (Android), AND-007 Loader Droid, AND-050 Xunlei Android, DSK-009 EagleGet. Two of them are active products: FDM desktop and Xunlei Android.

## 3. Board-tracked gaps

| Gap | Dossier | Remedy | Owner |
|---|---|---|---|
| Full FDM desktop audit | DSK-003 | An installed desktop build examined, or vendor support material, before Wave 1 closes, if FDM desktop stays Tier 1 (T-D3-01) | PM / Team B |
| Genuine 1DM / 1DM+ evidence | AND-002 | DT-002 on the Play version or a genuine APK. Until then the 1DM+ APK rows count toward nothing (D-082(1), D-088(5)) | Sponsor (DT-002) / PM |
| IDM trial-install decision | DSK-001 | Decide whether a Windows trial install is made (board_A remediation 8); U1–U5 depend on it | PM / sponsor |

## 4. Small fixes made under D-092(3) (by VR-D1, 2026-11-19)

| Item | Dossier | Change | Correction-log line |
|---|---|---|---|
| R-02 | DSK-005 | "du" preset = S-0107, class (a), EXCLUDED; "Transmission" presets = A-0342, class (a), EXCLUDED (D-091(2)): §5a A-0271 row, §8, §23, T-D5-07 closed, P-03 decided, comparison table, coverage | Correction log row 11 |
| R-02 | DSK-004 | S-0014 = class (c), with counsel (D-091(2)): §5b, totals, §22, §23, P-04, coverage | Correction log row 15 |
| R-03 | ADJ-001 | Y2 releases page → class D, Low (D-090); facts re-cited to Changelog.md / README / clone tags | Correction log row 9 |
| R-03 | DSK-221 | K10 releases API → class D, Low (D-090) | Correction log row 9 |
| R-04 | DSK-004 | `hls-hook.js` l.105–107 (`window.fetch`) and l.138 (`XMLHttpRequest.prototype`), checked in clone 9cbbbb3 | Correction log row 16 |
| R-06 / N-17 | DSK-007 | `COPYING` read verbatim (GNU LGPL 2.1, clone 6ee0ed2); C2 closed; T-D7-01 part 1 closed | New Correction log |

No fix changed a feature status. No class (a) or (c) item is presented as a feature.

## 5. Gate status

| Gate requirement (§27; D-092(4)) | State |
|---|---|
| A dossier for each of the 20 Tier 1 products (D-081) | **Met** — 20 dossiers (§1) |
| Verified by a named Verifier who is not the author (D-090; D-092(1)–(2)) | **Met** — the 7 dossiers without a Verifier are signed by VR-D1 (101 claims checked, 0 failed, 6 partial). For the other 13, D-092(1) records IR-06 as the independent check |
| Cross-reviewed (§15) | **Met** — IR-03, IR-05, IR-06. VR-D1's own 2026-11-19 edits are to be spot-checked in the final independent review (D-092(3)) |
| Accepted | **Met** — every dossier is ACCEPTED or ACCEPTED WITH CONDITIONS (Low / Medium record or wording items), or accepted as documentation-only |
| Audited counts honest | **Met** — 15 audited applications; 5 documentation-only dossiers listed separately; 1DM counted on class A / E only |
| Small fixes R-02, R-03, R-04, R-06 (D-092(3)) | **Done** (§4) |

**Phase 2 gate for Tier 1: CLOSED under D-092(4), provisional pending sponsor approval (D-075).** These items remain open:

- The final independent review's spot-check of VR-D1's edits.
- The Low / Medium conditions in §1. The only Medium one is DSK-001 V-01: the D-090 verbatim-read record for the IDM class A rows.
- The cross-cutting D-090 point. AND-001, AND-006, DSK-001, DSK-003 and DSK-008 cite vendor web pages as class A with no recorded verbatim read. The facts sampled all held; only the class label is at issue.
- The three Board-tracked gaps in §3.
- R-07: Research_Standards change optional.

**Phase 2 exit for Tier 2: OPEN**, pending sponsor decision SD-12. That decision is either to accept the Wave 1 Phase 2 gate on the Tier 1 dossiers, with the Tier 2 audits done in the Wave 1 re-run, or to wait for the Tier 2 dossiers (`14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md` CP-4, SD-12). No Tier 2 dossier exists yet. res-downloader, All Video Downloader & Player, Hammel, Mister Download Manager and Gopeed are first in line (D-081(2)).

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed. The final independent review spot-checks the VR-D1 edits listed in §4 and the signed lines (D-092(3)) | — |
