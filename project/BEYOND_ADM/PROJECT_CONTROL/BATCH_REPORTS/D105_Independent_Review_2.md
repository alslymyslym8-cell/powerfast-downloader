# Independent Review 2 — re-check of the fixes to the D-105 Universal Acquisition deliverables

| Field | Value |
|---|---|
| Reviewed | The corrections recorded in `03_TECHNICAL_RESEARCH/Universal_Acquisition/MASTER/D105_Fix_Log.md`, as they stand in the `MASTER/` files (17 registries, 9 xlsx reports, backlog, gap analysis, status reconciliation, source staging, licence snapshots, CI log extract) |
| Against | First review `PROJECT_CONTROL/BATCH_REPORTS/D105_Independent_Review.md` (0 Critical, 3 High, 7 Medium, 10 Low; conditions on H-1, H-2, H-3, M-1, M-2, M-3, M-5); Decision_Log D-105, D-106, D-107 and D-082 (2); `07_FEASIBILITY/Circumvention_Exclusions.md`; Research_Standards §15 |
| Reviewer | Second independent reviewer (Research_Standards §15). A freshly started agent. It wrote none of the deliverables, did not write the first review and made none of the corrections |
| Date | 2026-11-25 (deliverables and fix log dated 2026-11-19) |
| Status | Reviewer's report. Recommendations only; the Board rules on acceptance (D-107 (3)) |
| Method | Python (`python3 -I`, scripts kept outside the project tree in `/home/claude/rev2_scripts`, read-only) over every CSV and every xlsx sheet; `git show` / `git ls-tree` / `git grep` (read-only) at the cited commits in `/home/claude/pf-r1a-discovery`; GitHub REST (`gh api …/actions/runs/…`, `…/jobs`, `…/jobs/135367377034/logs`) for the six CI runs and the main job log; `sha256sum` over the licence snapshots. The signature-sourcing check was re-implemented and re-run independently. No reviewed file was edited and no build tool of `MASTER/tools/` was executed |
| Limits | Sample-based where noted (24 claim-to-test checks; licence clause checks on 8 libraries). No device, no build, no test run. libmagic was read from `/tmp/d105src/filemagic` (commit bbffb78, the same copy the corrector used; see R2-L2). Standing disclosure (§15): reviewer, first reviewer and authors run on the same underlying model, and the project controller writes all briefs |

## ملخص عربي

**الحكم: مقبول بشروط.** أعدتُ فحص كل الإصلاحات بـPython ومقابل الكود وسجلات CI. **لا توجد ملاحظات حرجة ولا عالية. وجدتُ 3 ملاحظات متوسطة و6 منخفضة.**

**ما ثبت أنه أُصلح فعلاً:**
- **H-1:** أعدتُ تنفيذ فحص المصادر للقواعد الـ470 بشكل مستقل، وحصلتُ على الأرقام نفسها: 335 لها مصدر، 48 مصدرها جزئي، 87 بلا مصدر. القواعد الـ135 صارت فئة F و«غير مدعوم». لا يوجد صف في أي سجل حالته أعلى من «غير مدعوم» وفئة دليله تبدأ بـF. كل صيغة حالتها مبنية على قاعدة توقيع لها قاعدة واحدة على الأقل ذات مصدر (193 من 193).
- **H-2:** البروتوكولات الثمانية والمُرمِّزات الـ19 كلها «غير مدعوم» الآن، وهي مسجّلة في ملف المطابقة (36 صفاً). كل مخطط بروتوكول بقيت له حالة مذكور فعلاً في اختبار عند الـcommit 92ad0de.
- **H-3:** الصف BL-01061 «مستبعد (تحايل على ضوابط الوصول)» ويحمل المعرّفات الأربعة A-0428 وA-0431 وA-0439 وB-0709 مع إجابات §23 الست. الصف BL-00718 «غير مجدول — يحتاج مراجعة قانونية» فقط. لا يوجد صف آخر يحمل هذه المعرّفات.
- **M-1:** كل صف له حالة يحمل رقم تشغيل CI في الصف نفسه (ما عدا ملاحظة شكلية في 6 صفوف مُرمِّزات، R2-L1).
- **M-2:** كل الـ45 استشهاداً بصيغة «صنف.دالة» موجودة عند الـcommits المذكورة.
- **M-3:** 56 ملف ترخيص كامل النص، وكل قيم SHA-256 تطابق الملفات (56 من 56، و54 صفاً في تقرير التراخيص). ادعاء Bento4 صحيح الآن.
- **M-5:** تقرير DRM موسوم «JVM-ONLY» وتقرير الانحدار موسوم «PARTIAL». نزّلتُ سجل CI للتشغيل 44467087826 بنفسي: بصمته تطابق المسجّلة، وفيه 68 اختباراً ناجحاً و0 فاشل (30 للتورنت و38 للبث)، وهي الأرقام نفسها في التقريرين.
- لا توجد عبارة «مدعوم بالكامل» كحالة في أي مكان. الملاحظات المنخفضة العشر الأولى أُصلحت.

**ما بقي (الملاحظات المتوسطة):**
1. **R2-M1:** فحص المصادر يقبل تطابق البايتات مع قاعدة لصيغة أخرى. 8 قواعد وُسمت «لها مصدر» بهذه الطريقة. صيغتان (CUR وdBase) لا يوجد أي جزء من قاعدتهما في مصدر للصيغة نفسها، ومع ذلك حالتهما «مدعوم جزئياً».
2. **R2-M2:** 4 صفوف ما زالت تستشهد باختبار لا يفحص العنصر: STR-005 (CMAF)، STR-007 (LL-DASH)، ENC-017 (WinZip AES)، FMT-0004 (Matroska audio).
3. **R2-M3:** الصف DRT-024 في تقرير DRM يذكر اسم اختبار غير موجود عند commit الفرع الرئيسي (تغيّر الاسم بعد القرار D-106).

**الشروط:** تُصحَّح الملاحظات المتوسطة الثلاث (نحو 10 صفوف) قبل الاستشهاد بهذه الصفوف دليلاً. باقي السجلات يمكن الاستشهاد بها الآن ضمن حدود «JVM فقط» (D-107 (2)). لا حاجة لمراجعة ثالثة كاملة؛ يكفي فحص هذه الصفوف.

## Summary (English)

**Verdict: ACCEPTED WITH CONDITIONS.** New findings: **0 Critical, 0 High, 3 Medium, 6 Low.**

All seven conditions of the first review (H-1, H-2, H-3, M-1, M-2, M-3, M-5) are fixed in substance, and the ten Lows are fixed. The three Medium findings are residual defects of the same kinds as H-1 and H-2, limited to about 10 rows, plus one wrong test name in the new DRM report.

| First-review finding | Result of the re-check |
|---|---|
| H-1 unsourced shipped signature rules; class F behind claimed statuses | **FIXED**, with one residual (R2-M1: 2 formats fully, 3 partly, on cross-format byte matches) |
| H-2 27 statuses citing a test that does not exercise the item | **FIXED** for all 27 rows; 4 further rows of the same kind found (R2-M2) |
| H-3 Debrid backlog row bundling class (a) IDs | **FIXED** |
| M-1 claimed statuses without a CI run | **FIXED** (form issue in 6 codec rows, R2-L1) |
| M-2 methods cited under the wrong class | **FIXED** |
| M-3 licence "read" claim and thin licence evidence | **FIXED** |
| M-5 reasons for the not-produced reports | **FIXED**; numbers match the CI log (one wrong method name, R2-M3) |
| M-4, M-6, M-7 (not conditions) | Spot-checked: fixed |
| L-1 … L-10 | Spot-checked: all ten fixed |

**Conditions:**
- Correct R2-M1, R2-M2 and R2-M3 before the affected rows (FMT cur and dbase and their extension rows, STR-005, STR-007, ENC-017, FMT-0004, DRT-024) are cited as evidence.
- Every other registry status may now be cited, within the JVM-only cap of D-107 (2).
- A full third review is not needed. A check of the corrected rows by someone other than the corrector is enough (§15).

## 1. Checks performed and results

| # | Check | Result |
|---|---|---|
| 1 | No status above Unsupported rests on class F (all 17 registries, every `*_support` and `overall_status` column) | PASS. 0 claimed rows have an evidence class that starts with F. In composite classes the status-bearing part ("detection: …") is C or own-test evidence; the F parts cover descriptive columns. Exceptions: FMT-0004 and FMT-0079 have no "detection:" part (R2-M2) |
| 2 | Independent re-run of the signature sourcing (470 rules at 92ad0de against 1,632 Tika byte rules and 10,384 libmagic rules) | PASS. 335 SOURCED, 48 PARTLY SOURCED, 87 UNSOURCED; 0 disagreements with `DISCOVERY_SIGNATURE_SOURCING_D105.csv`. The snapshot of `signatures.csv` is byte-identical to `git show 92ad0de` (SHA-256 1ad5c93e…). Weakness in the matching rule: R2-M1 |
| 3 | Signature rows SIG-01288…SIG-01757 | PASS. 335 Partially Supported, class C; 135 Unsupported, class F |
| 4 | Format rows backed by a shipped rule have at least one SOURCED rule | PASS (193 of 193). FMT-0028 and FMT-0030 (Raw YUV) are Unsupported |
| 5 | H-2 rows | PASS. PRT-017, 020, 021, 041, 045, 047, 092, 093 and the 19 codec rows are Unsupported. 36 "self-report not evidenced" rows in `STATUS_RECONCILIATION_D105.csv`. All 23 schemes that keep a status are named in `UrlResolverTest` or `RegistryConsistencyTest` at 92ad0de; scp, nfs, rsync, tftp, afp, gopher, s3, gs, http3 and metalink are named in neither |
| 6 | H-3 | PASS. BL-01061: implementable "No (see §23 answers)", priority "EXCLUDED (access-control circumvention)", release "Not scheduled", IDs A-0428, A-0431, A-0439, B-0709, six §23 answers filled, detection "Yes — classify and refuse". BL-00718: "Not scheduled — legal review required before scheduling", IDs A-0429, A-0430, A-0432, A-0436, A-0438, B-0710. No other backlog row holds the four IDs. PRT-062 is Unsupported, "Not scheduled", in the CSV and in the matrix "Status" sheet. Of the 28 IDs in Circumvention_Exclusions §3, the only other one in the backlog is B-0429 (R2-L4) |
| 7 | Every claimed status has a CI run ID | PASS at row level: 0 rows with Partially Supported, Detection Only or Analysis Only lack `run 44…` somewhere in the row. In 6 codec rows and 15 adapter rows the run is in a column other than `test_evidence` (R2-L1) |
| 8 | The six CI runs (REST) | PASS. 44467087826 main 7151a19, 44464971173 r1a-discovery 92ad0de, 44461465980 r1b-streams a92a856, 44462917778 r1b-browser 131d009, 44461519636 r1a-engine 5d321ad, 44460843661 r1b-torrent a1aa6aa: all `success`, branches and SHAs as cited |
| 9 | Cited test methods exist | PASS. All 45 distinct `Class.method` citations in the CSVs exist at a cited commit. The three M-2 methods are under the corrected classes |
| 10 | Claim-to-test spot checks (24) | 20 confirmed, 4 failed (§3; R2-M2) |
| 11 | Licence snapshots | PASS. 56 files; `SHA256SUMS` verifies 56 of 56; the 54 rows of the "Libraries" sheet with a local copy carry the matching full SHA-256; the hash prefixes in the SRC rows match. Bento4 text read: GPL or non-GPL commercial licence, as claimed. BSD-3 confirmed for libtorrent, netcdf-java, shaka-packager, nanohttpd; BSD-2 for zstd-jni and streamlink. mkvtoolnix and librist stay "not read", class F |
| 12 | `MASTER_DRM_TEST_REPORT.xlsx` | PASS on label and counts. Title and every result row say JVM-ONLY: 33 JVM rows + 5 NOT RUN. The 9 `:streams-core` ProtectionTest rows each have a PASSED line in the main job log. One wrong method name (R2-M3) |
| 13 | `MASTER_REGRESSION_TEST_REPORT.xlsx` | PASS. Title says PARTIAL. Job log 135367377034 downloaded by the reviewer: SHA-256 6911a703…7165 equals `job_log.sha256`. Log: 68 per-test PASSED lines, 0 FAILED, 0 test SKIPPED; 23 SKIPPED lines are Gradle tasks; `:core:test` FROM-CACHE; `:model:test` NO-SOURCE. The 68 test rows of the report equal the 68 log lines one for one (torrent 30, streams-core 38). 5 NOT RUN rows (`:discovery`, emulator, device, rig, full §19.7 set) |
| 14 | "Fully Supported" | PASS. Never a status. It appears only as the §22 definition in the legends, as a zero-count column header, as the quoted `:discovery` self-report (reconciliation file, and the "self-report not evidenced" notes), in the directive text and in one expected result of a proposed test case |
| 15 | Totals of `IMPLEMENTATION_STATUS_REPORT.md` §3 and the matrix "Summary" sheet | PASS. Equal to counts taken from the CSVs (e.g. formats 326, extensions 393, MIME 295, shipped rules 335) |
| 16 | Lows L-1 … L-10, and M-6, M-7 | PASS on spot checks: lower-case system IDs; DRM-006…009 Detection Only; ENC-001 R1b; MIME-02140/02141 aligned; staging status "confirmed", R2 release strings; no test case with steps under 40 characters; environment labels E1/E2/E3 as in Testing_QA_Plan; `metadata_signals` filled in 33 of 33 DRM rows; gap rows §20.3-01/08/09 COVERED |

## 2. Findings

Severity scale as in the first review: **High** = must be fixed and re-reviewed before the registries are cited. **Medium** = must be fixed before the affected rows are cited or merged. **Low** = fix in the next pass.

### MEDIUM

**R2-M1 — The sourcing check accepts byte matches from unrelated formats (residual of H-1).**
- *Where:* `tools/sig_sourcing.py` `clause_sourced()`. A clause counts as sourced when any Tika or libmagic rule of any format has the same bytes at the same offset.
- *Evidence:* 8 SOURCED rules have no single source that covers all their clauses:
  - `cur` (`0:00000200 & 5:00`): credited to Tika Lotus 1-2-3 and Tika audio/ac3. No clause comes from a cursor or icon rule.
  - `dbase3` (`0:03 & 29:00 & 30:0000`): credited to libmagic pgp, libmagic modem and Tika image/bmp. No clause comes from a dBase rule.
  - `bmp` (second clause from Tika x-touhou), `bzip2` (version byte from libmagic archive), `ebu-stl` (second clause from Tika model/vnd.dwf), `pbm-bin`, `pgm-bin`, `ppm-bin` (first and second clause from different sources). In these six the main clause is from the right format.
- *Effect:* the formats cur, dbase, bmp, bzip2 and ebu-stl have no other SOURCED rule. Their format rows (e.g. FMT-0394 dBase, FMT-0152 BMP, FMT-0133 EBU STL) and the extension rows that depend on them are Partially Supported on this basis. For cur and dbase the basis is a coincidence of bytes.
- *Required fix:* require that all clauses of a rule are matched by one source entry (same Tika type or same libmagic file), or record the cross-format matches as PARTLY SOURCED. Set cur and dbase to class F, Unsupported, and add them to the list for the `:discovery` owner. Re-run the build.

**R2-M2 — Four more statuses cite a test that does not exercise the item (residual of H-2).**
- STR-005 CMAF and STR-007 Low-Latency DASH: detection and analysis Partially Supported, overall Analysis Only, on `ProtectionTest.detectorSmoothHdsLowLatency` (a92a856, l.151–169). That test exercises Smooth Streaming, HDS and LL-HLS. No test at a92a856 or 92ad0de names CMAF, `cmfc`/`styp`/`moof`, or an LL-DASH signal (`availabilityTimeOffset`, chunked transfer).
- ENC-017 WinZip AES: detection Partially Supported, overall Detection Only, on `:discovery` ProtectionTest. The test flips ZIP general-purpose bit 0 (ZipCrypto, ENC-016). Nothing tests the AES extra field, and `zip-aes` is not in the `RegistryConsistencyTest` list.
- FMT-0004 Matroska audio: Partially Supported on the `:browser` `MediaClassifierTest` (131d009). The test names `.webm` and `.opus`; `.mka` is in the code list but in no test. The evidence class of this row ("signature F [K]; MIME C; …") has no detection part. FMT-0079 has the same class form, but `.opus` is tested.
- Note: ENC-009 `cens` and ENC-010 `cbc1` are named only in a registry-presence assertion (`RegistryConsistencyTest` l.157). That is the same level of evidence the first review accepted for ftps, sftp and mms, so they are not counted here; the limit should be stated in the rows.
- *Required fix:* set the four rows to Unsupported (or add tests that name the items and cite them), add them to `STATUS_RECONCILIATION_D105.csv`, and give FMT-0079 a "detection:" basis.

**R2-M3 — `MASTER_DRM_TEST_REPORT.xlsx` row DRT-024 names a test that does not exist at the cited commit.**
- The row cites `DrmClassificationTest.aes128IdentityIsEncryptedAndNotOffered` for run 44467087826 at main 7151a19. At 7151a19 the method is `aes128IdentityIsEncryptedAndFollowsTheSharedPolicy` (renamed with D-106). The old name exists only at 131d009.
- The behaviour changed with the rename (plain AES-128 follows the shared policy flag and is no longer "not offered"), so the row describes a result that this run did not produce.
- The other 32 JVM rows were checked: every method exists at its cited commit.
- *Required fix:* correct the method name and the "what it shows" text of DRT-024 (read the browser test list at 7151a19, not at 131d009).

### LOW

**R2-L1 — Run citation in the wrong column.** VCD-001, VCD-006, ACD-001, ACD-008, ACD-009 and ACD-014 are Detection Only with `test_evidence` = "none"; the run and test are in `known_limitations`. The fix log says every claimed row names its run in the evidence. Move the citation. STR-013 RTMPE has `detection_support` "Detection Only (planned; refusal)" with no run; it should read Unsupported with the plan in the notes.

**R2-L2 — libmagic evidence is outside the project record.** 130 of the 335 SOURCED rules (82 formats) have at least one clause credited to libmagic. The Magdir files are read from `/tmp/d105src/filemagic`; no copy or hash is in `tools/src_snapshots/`. SRC-01076 pins the commit (bbffb78), so the source can be fetched again, and the re-run here reproduced the result. Store a hash of the Magdir tree or the matched lines, as was done for the licences.

**R2-L3 — Class label differs between two files.** `DISCOVERY_SIGNATURE_SOURCING_D105.csv` labels the 48 PARTLY SOURCED rules "C (rule bytes found verbatim in part of the clauses only)". The signature registry labels the same rules class F. The registry is right; align the list.

**R2-L4 — BL-00769 RTMPE (B-0429, class (a) DRM circumvention).** The row is implementable "No" with the §23 answers and "detected and refused", which is correct. Its capability title is "Detect, analyse and retrieve: RTMPE", priority P4, release "Unscheduled". Circumvention_Exclusions §3 l.59 sets B-0429 to priority "EXCLUDED (DRM circumvention)", release "Not scheduled". Align the fields and drop "retrieve" from the title.

**R2-L5 — The sourcing check also gives false negatives.** It needs the whole clause inside one source pattern, so well-known rules fail: `gzip` (`0:1F8B08`; Tika has `1F8B`), `qcow2` (libmagic has `QFI\xFB` and the version as a child rule), and 27 ISOBMFF brand rules. FMT-0255 GZIP and ARC-006 are therefore Unsupported. This errs on the safe side and breaks no rule, but the list sent to the `:discovery` owner is longer than needed. Also, the 393 extension and 295 MIME statuses rest on table presence in Tika or mime-db plus a registry-load test, not on a per-item test; the rows should say so.

**R2-L6 — Small labelling points.**
- Both new workbooks say "Generated … by tools/build_xlsx.py"; the fix log names `build_test_reports.py`.
- README l.58 and l.61 list the two workbooks with "sheets:" empty (they have Legend, Results, Summary).
- RG-001 `:core:test` is counted under "Passed (task succeeded)" although its note says FROM-CACHE and that no test ran in this run; a result label "FROM-CACHE (not executed)" would be clearer.
- SRC-01040 and SRC-01050 name two local files but give one hash (the hash of the first file). Both hashes are in `SHA256SUMS`.
- The 6 kept codec rows list `avc3` beside `avc1`; the test names only `avc1`.

## 3. Spot checks of claims against test sources (24)

| # | Claim (row) | Test read at the cited commit | Result |
|---|---|---|---|
| 1 | PRT-013 FTP detection | `UrlResolverTest` (92ad0de), `ftp://` cases | CONFIRMED |
| 2 | PRT-014 FTPS detection | `RegistryConsistencyTest.protocolRegistryCoversTheBriefAndStaysHonest` l.162 | CONFIRMED (scheme lookup only) |
| 3 | PRT-029 ed2k | `UrlResolverTest`, 7 ed2k lines | CONFIRMED |
| 4 | PRT-034 Usenet | `UrlResolverTest` (`news:`, nntp) | CONFIRMED |
| 5 | PRT-003 HTTP/2 | `OT1ConnectionsPerSegmentTest.a_http11ForcedTowardHttp2CapableServer` (5d321ad) | CONFIRMED |
| 6 | PRT-078 SOCKS5 | `OT2Socks5AuthTest` (allTrafficGoesThroughAuthenticatedProxy, wrongPassword…) | CONFIRMED |
| 7 | PRT-001 captive portal (M-2) | `downloads/DownloadsLogicTest.captivePortalExpectation` | CONFIRMED, class now correct |
| 8 | ADP-010 range-ignoring server (M-2) | `ot/OT5StreamingProbeTest.rangeIgnoringServerIsAdoptedAsSingleStream` | CONFIRMED, class now correct |
| 9 | BRR-011 EME, 7 classes (M-2) | `CorrelationTest.sevenClasses` (131d009) | CONFIRMED, class now correct |
| 10 | STR-018 RIST | `UrlResolverTest` (`rist://`) | CONFIRMED |
| 11 | STR-026 MMS | `RegistryConsistencyTest` l.162 | CONFIRMED (scheme lookup only) |
| 12 | STR-005 CMAF analysis | `ProtectionTest.detectorSmoothHdsLowLatency` (a92a856) | **FAILED** (not exercised) |
| 13 | STR-007 LL-DASH analysis | same | **FAILED** (not exercised) |
| 14 | ENC-001 AES-128 HLS | `StreamDownloaderTest.clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri` | CONFIRMED |
| 15 | ENC-014 TLS | `OT1ConnectionsPerSegmentTest` with `HeldCertificate` | CONFIRMED |
| 16 | ENC-017 WinZip AES | `:discovery` `ProtectionTest` l.56–64 | **FAILED** (ZipCrypto flag only) |
| 17 | FMT-0290 APKS | `StructuralDetectionTest.apks` | CONFIRMED |
| 18 | FMT-0299 MSIX | `StructuralDetectionTest.msix` | CONFIRMED |
| 19 | FMT-0335 glTF | `TextSniffTest` gltf fixture | CONFIRMED |
| 20 | MAN-012 ASX | `TextSniffTest` asx fixture | CONFIRMED |
| 21 | FMT-0004 Matroska audio | `MediaClassifierTest` (131d009) | **FAILED** (`.mka` not tested) |
| 22 | VCD-001, VCD-006, ACD-001, 008, 009, 014 | `SelectionAndJournalTest.outputContainerFollowsCodecs` (avc1, vp9, mp4a.40.2, opus, vorbis, ac-3) | CONFIRMED |
| 23 | PRT-026 BitTorrent v2/hybrid | `TorrentLogicTest` "parses v2 and hybrid links" (a1aa6aa) | CONFIRMED |
| 24 | SEG-019 init segment; DRM-006 common PSSH | `StreamDownloaderTest.drmInInitSegmentStopsTheJob`, `ProtectionTest.initSegmentProtectionBoxes`; `:discovery` `ProtectionTest.requiresLicense` | CONFIRMED |

Totals: 20 confirmed, 4 failed (R2-M2). All cited classes and methods in the sample exist at the cited commits.

## 4. Required actions

1. R2-M1: tighten the sourcing rule to one source per rule; set cur and dbase to class F, Unsupported; re-state bmp, bzip2, ebu-stl and the PNM rules as the tightened rule decides; rebuild.
2. R2-M2: downgrade or test STR-005, STR-007, ENC-017 and FMT-0004; record them in the reconciliation file.
3. R2-M3: correct DRT-024.
4. R2-L1 … R2-L6 in the next pass.
5. Have the corrected rows checked by someone other than the corrector (§15). Until then the registries remain "DRAFT — NOT INDEPENDENTLY VERIFIED" for those rows only.
