# Independent Review — D-105 Universal Acquisition deliverables (MASTER folder)

| Field | Value |
|---|---|
| Reviewed | `03_TECHNICAL_RESEARCH/Universal_Acquisition/MASTER/` (17 registries, 7 xlsx reports, 13 md documents, gap analysis, backlog, status reconciliation, source staging, proposed staging rows S-0108…S-0171, proposed test cases TC-01152…TC-01233, proposed release changes) |
| Against | Sponsor directive `00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt` and `Universal_Acquisition_Additional_Requirements_2026-11-19.md`; Decision_Log D-105, D-106, D-107; Research_Standards §1, §2, §8, §13, §15 and Board rulings D-079, D-082, D-090; `07_FEASIBILITY/Circumvention_Exclusions.md` |
| Reviewer | Independent reviewer (Research_Standards §15). A freshly started agent; it wrote none of the reviewed files and did not take part in building them |
| Date | 2026-11-19 |
| Status | Reviewer's report. Recommendations only: the Board rules on acceptance (D-107 (3)). Nothing here is a Board or sponsor decision |
| Method | Python (`python3 -I`, scripts outside the project tree, read-only) over every CSV, every xlsx sheet and the md files; `git show` / `git ls-tree` (read-only) at the cited commits in `/home/claude/pf-r1a-discovery` (all branches of the product repository are present there; `/home/claude/pf-integrate` and `/home/claude/powerfast-downloader` are worktrees of the same repository); `gh run view` for the six cited CI runs. 20 claim-to-test spot checks, 10 licence spot checks. No reviewed file was edited |
| Limits | Sample-based where noted. Licence spot checks use the local snapshot `tools/src_snapshots/lic_results.txt`, which holds only the first 160 characters of each licence file. No web page was fetched. No device, nothing built or run. Standing disclosure (§15): reviewer and authors run on the same underlying model, and the project controller writes all briefs |

## ملخص عربي

**الحكم: مقبول بشروط.** راجعتُ مخرجات القرار D-105 في مجلد MASTER بالكامل باستخدام Python. **ما هو سليم:** لا توجد أي حالة «مدعوم بالكامل» (Fully Supported) في أي سجل أو تقرير؛ تظهر العبارة فقط في التعريفات أو عند اقتباس ما تقوله وحدة `:discovery` عن نفسها، وهذا مسجّل في ملف المطابقة. ملفات CSV الأربعة والعشرون سليمة البنية، ولا تكرار في المعرّفات. كل بند مذكور في الأقسام §3 إلى §11 من التوجيه موجود في السجل المناسب، وكل رقم متطلب من §0 إلى §25 موجود في تحليل الفجوات، وكذلك المتطلبات الإضافية AR-01 إلى AR-10. عمليات CI الست المذكورة حقيقية وناجحة، وتطابق الفروع والـ commits المذكورة. أصناف الاختبار الأربعة والثلاثون المذكورة موجودة كلها. الصفوف المقترحة (64) وحالات الاختبار (82) بالصيغة نفسها التي يقرؤها خط الدمج، ولا تتعارض معرّفاتها مع غيرها، وكل منها مرتبط ببند في تحليل الفجوات. لم أجد أي اقتراح لكسر DRM أو استخراج مفاتيح.

**ما يجب إصلاحه:** وجدتُ 3 ملاحظات عالية الخطورة و7 متوسطة و10 منخفضة، ولا ملاحظات حرجة.
1. نحو 163 من 470 توقيعاً تستخدمها `:discovery` في التعرّف الفعلي على الملفات ليس لها مصدر أوّلي. أخذتها الوحدة من معرفة النموذج، ومع ذلك وُسمت بالصنف C. وهناك 179 صيغة و131 امتداداً بحالة «مدعوم جزئياً» ودليلها من الصنف F. هذا يخالف القاعدة المعلنة في المجلد: «الصنف F لا يُستخدم في التعرّف الذي يُشحن».
2. هناك 27 حالة («اكتشاف فقط» أو «مدعوم جزئياً») تستشهد باختبار لا يفحص العنصر نفسه: 8 بروتوكولات (scp وnfs وrsync وtftp وafp وgopher وs3 وgs) و19 ترميز صوت أو فيديو (منها HEVC وAV1 وFLAC وDTS-HD).
3. بند الـ backlog رقم BL-00718 (وسيط Debrid) مصنّف «قابل للتنفيذ (مخطط)» بأولوية P2. لكنه يضم أربعة بنود من الصنف (أ) المستبعدة نهائياً بالقرار D-082 (2): A-0428 وA-0431 وA-0439 وB-0709.

وفي الملاحظات المتوسطة: 36 أرشيفاً بحالة «اكتشاف فقط» بينما خانة الاختبار تقول «لم يُشغَّل»، وأسماء اختبارات منسوبة إلى أصناف خاطئة، وادعاء أن ترخيص Bento4 «قُرئ» وهو لم يُقرأ. أما الأسباب المذكورة لعدم إنتاج التقارير الثلاثة: فسبب تقرير المتصفح صحيح. سبب تقرير الانحدار غير دقيق، لأن تشغيل CI على الفرع الرئيسي المدمج موجود (القرار D-107). وسبب تقرير DRM صحيح جزئياً فقط، لأن نتائج JVM لتعرّف DRM وتصنيفه موجودة.

**الشروط:** تُصحَّح الملاحظات العالية الثلاث والمتوسطة M-1 وM-2 وM-3 وM-5، ثم يعيد فحصها مراجع غير الذي صحّحها (§15). بعد ذلك فقط تُستخدم السجلات دليلاً على أي حالة دعم. يمكن تمرير الصفوف المقترحة وحالات الاختبار إلى خط الدمج بعد إصلاح M-6 وL-7.

## Summary (English)

**Verdict: ACCEPTED WITH CONDITIONS.** Findings: **0 Critical, 3 High, 7 Medium, 10 Low.**

**What holds:**
- No row, cell or sheet claims "Fully Supported" as a status (D-107 (2) rule met). The phrase appears only in definitions or when quoting `:discovery`'s self-reports (38 rows in `STATUS_RECONCILIATION_D105.csv`).
- All 24 CSVs parse with a constant column count. No duplicate primary IDs.
- Every list item in Directive §3–§11 (including §5.2, §6.1, §7.1–§7.3) is present in a registry. Every numbered requirement of §0–§25 has a row in `Directive_Gap_Analysis.csv`, and AR-01…AR-10 (plus AR-11, the "do not omit" rule) are covered.
- The six CI runs cited (44464971173, 44461465980, 44462917778, 44461519636, 44460843661, 44467087826) exist and concluded `success`, on the branches and SHAs cited.
- All 34 cited test classes exist at the cited commits. The 470 shipped signature rules match the `:discovery` `signatures.csv` at 92ad0de exactly.
- Staging rows and test cases use the exact headers of the pipeline inputs. Their IDs are contiguous and clash with nothing, and each maps to a gap item.
- Nothing proposes DRM bypass, key extraction or licence-server spoofing.

**What fails:**
- **(H-1)** About 163 of the 470 shipped `:discovery` signature rules have no primary source. They are labelled class C, and 179 format rows, 131 extension rows and 6 protocol rows hold "Partially Supported" on class F evidence. This breaks the folder's own rule that class F never backs shipped identification.
- **(H-2)** 27 Detection Only / Partially Supported statuses cite a test that does not exercise the item.
- **(H-3)** The Debrid adapter (PRT-062 / BL-00718) is "Yes (planned)", P2, while bundling four class (a) items that D-082 (2) excludes permanently.

**Not-produced reports:**
- MASTER_BROWSER_DETECTION_TESTS: the reason is valid.
- MASTER_DRM_TEST_REPORT: the reason is only partly valid. JVM results exist for §19.6 identification, metadata parsing and classification.
- MASTER_REGRESSION_TEST_REPORT: the reason is factually wrong. An integrated `main` CI run (44467087826) existed before the deliverables were built (D-107 (1)).

**Conditions:**
- Fix H-1, H-2, H-3, M-1, M-2, M-3 and M-5, and have them re-checked by a reviewer other than the corrector (§15), before any registry status is cited as evidence.
- The proposed staging rows and test cases may enter the next merge-pipeline run once M-6 and L-7 are fixed.

## 1. Checks performed and results

| # | Check (brief item) | Result |
|---|---|---|
| 1a | Every item named in §3.1–§3.18 present in `MASTER_EXTENSION_REGISTRY` and `MASTER_FORMAT_REGISTRY` | PASS. All §3 list tokens (e.g. Snap → `.snap` FMT-0305, Flatpak → FMT-0304) found; the only non-matches are prose lines of §3.6 ("initialization segments", "CMAF fragments"…), which are in `MASTER_MEDIA_SEGMENT_REGISTRY` |
| 1b | §3.3/§3.4 codecs, §3.5 manifests, §3.6 segments, §3.12 archives, §4.1–§4.4 protocols, §5.1/§5.2 streaming, §6.1 browser, §7.1 DRM, §7.2 encryption, §8.1–8.2 torrent, §11 specialised | PASS on presence (VCD-, ACD-, MAN-, SEG-, ARC-, PRT-, STR-001…025, BRR-001…020, DRM-001…007, ENC-001…011, SPC-). §7.3: only partly registered (finding M-7) |
| 1c | Every directive requirement number in `Directive_Gap_Analysis.csv` | PASS. Independent re-extraction of every bullet, numbered item and comma list of §0–§25 and the Final Directive. 0 missing; per-section counts equal or higher (higher where the analysis splits rules out of prose) |
| 1d | AR-01…AR-10 covered | PASS (AR-01…AR-11 present; AR-03 NEW → S-0164; AR-10 COVERED by A-0061, C-0345, C-0366, FR-258, FR-348) |
| 2a | No "Fully Supported" (D-107) | PASS (CSV, xlsx, md searched) |
| 2b | Every Partially Supported / Detection Only / Analysis Only claim cites a CI run and existing tests | PARTIAL. 1,146 claimed rows carry a run citation. 827 do not (M-1). Runs and classes verified. 3 method citations point to the wrong class (M-2). 27 rows cite a test that does not cover them (H-2) |
| 2c | Spot-check of 20 claims by reading the test source | 13 confirmed, 3 mis-cited (right test, wrong class), 4 failed. See §3 |
| 3a | Duplicate IDs, malformed rows | PASS for IDs and row shape. Duplicate MIME value case-insensitively (L-3) |
| 3b | Signature hex validity | PASS for all 470 `:discovery` clauses and every Tika hex/string value. 192 of 202 curated (class F) rows are free text, not machine-readable (L-4) |
| 3c | MIME syntax (RFC 6838 restricted-name, parameters) | PASS for all 3,327 MIME rows and every MIME column in the other registries. Remarks in L-3 |
| 3d | Licence claims (10 spot checks) | 10 of 10 consistent with the stored excerpts. Bento4 claim contradicts its own source record, and excerpts too short to verify clause-level claims (M-3) |
| 3e | Evidence class consistent with source; class F never used for shipped identification | FAIL (H-1) |
| 4 | Staging rows S-0108…S-0171 and TC-01152…TC-01233: format, ID clashes, mapping to gap items | PASS on format, IDs and mapping. Vocabulary issues (M-6, L-7, L-8) |
| 5 | Circumvention | No proposal of DRM bypass, key extraction or access-control bypass. One backlog/registry row plans class (a) items (H-3) |
| 6 | Validity of the reasons for the 3 not-produced reports | 1 valid, 1 partly valid, 1 factually wrong (M-5) |

## 2. Findings

Severity scale: **Critical** = the deliverable must not be used. **High** = must be fixed and re-reviewed before the registries are cited as evidence or merged. **Medium** = must be fixed before the merge-pipeline run. **Low** = fix in the next pass.

### HIGH

**H-1 — Shipped identification rests on unsourced signature rules labelled class C. Class F is used for shipped identification.**
- *Files/rows:*
  - `MASTER_FILE_SIGNATURE_REGISTRY.csv` SIG-01288…SIG-01757 (`rule_type = discovery clause`, evidence class "C (own shipped rule read from the branch at the CI-green commit)", status Partially Supported).
  - Of these 470 rules, about 163 share no prefix at the same offset with any of the 1,085 verbatim Tika rules (SRC-01001), and nothing else in the folder sources them. Examples: SIG-01414 `ivf`, SIG-01443 `dts-core`, SIG-01448 `truehd`, SIG-01454 `wavpack`, SIG-01559 `bzip2`, SIG-01608 `qcow2`, SIG-01680 `npy`, and the dwg-*, nifti*, unity*, wad* rules.
  - The same bytes written by the UA lead are class F with the note "must be verified against a primary specification before it is shipped". Example: SIG-01258 `93 NUMPY` (F) against SIG-01680 `npy` (C, shipped).
  - `MASTER_FORMAT_REGISTRY.csv`: 179 rows are Partially Supported with "signature F [K]" (94 with MIME C, 85 with MIME F). Examples: FMT-0028 DVR-MS, signature "curated [K] (class F, unverified)". FMT-0030 Raw YUV has no signature at all ("headerless; size heuristics only") yet holds detection Partially Supported, citing SignatureCoverageTest.
  - `MASTER_EXTENSION_REGISTRY.csv`: 131 rows Partially Supported with evidence class "F [K]", source "none (curated [K])" (e.g. EXT-00005 `.264`, EXT-00006 `.265`).
  - `MASTER_PROTOCOL_REGISTRY.csv`: 6 rows (PRT-042, PRT-079, PRT-088, PRT-092, PRT-093, PRT-094).
- *Why it matters:*
  - README §"Summary" and §"Rules followed" state that `[K]` facts are class F and "never used for shipped identification".
  - D-079 (1) and D-090 tie class C to readable source code read verbatim. Reading the project's own code proves what the code does, not that a magic number is correct for the format.
  - `SignatureCoverageTest.everyRuleMatchesItsSynthesisedBytes` synthesises the bytes from the rule itself. It proves the matcher, not the rule (Directive §2.2 "Do not fabricate format identification").
- *Required fix:*
  1. Record a per-rule source for every shipped `:discovery` signature: Tika rule ID, `file/file` magic (licence already read, SRC-0104x) or a primary specification read verbatim. Relabel every rule without one as class F, confidence Low.
  2. Cap the format, extension and protocol rows that depend only on such rules at a status that says so. Do not count them in the "Partially Supported" totals of IMPLEMENTATION_STATUS_REPORT.md and the matrices.
  3. Raise the list with the `:discovery` owner so that unsourced rules either get a source or are marked unverified in `signatures.csv` before the R1a exit.

**H-2 — 27 statuses cite a test that does not exercise the item.**
- *Files/rows and evidence:*
  - `MASTER_PROTOCOL_REGISTRY.csv` PRT-017 scp, PRT-020 nfs, PRT-021 rsync, PRT-041 gopher, PRT-045 s3, PRT-047 gs, PRT-092 tftp, PRT-093 afp: detection Partially Supported on "UrlResolverTest scheme recognition".
    - At 92ad0de neither `UrlResolverTest` nor `RegistryConsistencyTest.protocolRegistryCoversTheBriefAndStaysHonest` mentions these 8 schemes. The latter lists http, https, ftp, ftps, sftp, smb, dav, davs, magnet, ed2k, ipfs, ipns, rtmp, rtmps, rtsp, srt, data, blob, rist, mms, news, file and content.
    - The self-reported "Fully Supported" for these 8 in `protocols.csv` is equally unsupported.
  - `MASTER_VIDEO_CODEC_REGISTRY.csv` VCD-002, VCD-003, VCD-004, VCD-005, VCD-009, VCD-022, VCD-023, and `MASTER_AUDIO_CODEC_REGISTRY.csv` ACD-002, ACD-003, ACD-004, ACD-005, ACD-006, ACD-007, ACD-010, ACD-011, ACD-015, ACD-016, ACD-018, ACD-019: Detection Only on `SelectionAndJournalTest.outputContainerFollowsCodecs` (a92a856).
    - That test exercises only `avc1`, `vp9`, `mp4a.40.2`, `ac-3`, `opus` and `vorbis`.
    - The code's prefix lists (`Selection.kt` l.145–148, `StreamResolver.kt` l.250) do not contain `dtsh`/`dtsl` (ACD-019 DTS-HD) or `lhvC` (VCD-022).
    - The `mp4a` prefix does not distinguish HE-AAC v1/v2, xHE-AAC or AAC-ELD (ACD-002…005). Profile-level detection is claimed but not implemented.
- *Required fix:* set these rows to Unsupported (or keep the status only after adding a parametrised test that names each identifier and citing it), and add the 8 schemes to the STATUS_RECONCILIATION as "self-report not evidenced".

**H-3 — Circumvention boundary: a planned backlog item bundles class (a) exclusions.**
- *Files/rows:*
  - `Implementation_Backlog_D105.csv` BL-00718 "Transfer protocol adapter: Debrid APIs (Real-Debrid, AllDebrid, Premiumize, TorBox)": implementable "Yes (planned)", priority P2, the six §23 answers blank. Its feature_db_ids include A-0428 (Real-Debrid unrestrict), A-0431 (AllDebrid link unlock), A-0439 (link-container decryption via provider) and B-0709 (Debrid link unlock), all class (a) in Circumvention_Exclusions.md (l.51–54).
  - `MASTER_PROTOCOL_REGISTRY.csv` PRT-062: implementation_priority P2, while its own notes carry the "CIRCUMVENTION CORRECTION … EXCLUDED". The same applies to MASTER_PROTOCOL_SUPPORT_MATRIX.xlsx sheets "Protocols §4.5" and "Status".
- *Why it matters:* D-082 (2) says class (a) "can never be product functionality" and is recorded as "restricted or infeasible". A P2 "planned" adapter that carries these IDs would re-schedule them through the backlog, which Directive §23 forbids deleting.
- *Required fix:*
  1. Split the row. The class (a) IDs go to a row with implementable "No (see §23 answers)", priority "EXCLUDED (access-control circumvention)" and the six §23 answers (detection still possible: yes, classify and refuse).
  2. The class (c) items (A-0429, A-0430, A-0432, A-0436, A-0438) go to "Not scheduled — legal review required before scheduling".
  3. Nothing else in the folder proposes DRM bypass, CDM or key extraction, licence-server spoofing or user-key decryption of DRM streams. DRM rows are detect-classify-refuse, the DRM lab is Clear Key, self-generated content and vendor programmes only, and D-106 AES-128 HLS is kept inside the class (b) boundary.

### MEDIUM

**M-1 — 827 claimed statuses have no CI run in their row; 36 contradict their own test_status.**
- `MASTER_ARCHIVE_REGISTRY.csv` ARC-001…ARC-033, ARC-035, ARC-036, ARC-038: detection Partially Supported and overall **Detection Only** while `test_status` = "Not run". There is no test_evidence column.
- `MASTER_MIME_TYPE_REGISTRY.csv`: 296 rows Partially Supported with no test_status or test_evidence column (e.g. MIME-00043 `application/appx`).
- `MASTER_FILE_SIGNATURE_REGISTRY.csv`: 470 rows name SignatureCoverageTest but no run ID.
- `MASTER_MEDIA_SEGMENT_REGISTRY.csv`: 14 rows, e.g. SEG-001, SEG-002.
- `MASTER_ENCRYPTION_REGISTRY.csv`: 11 rows, e.g. ENC-001, ENC-006, ENC-007, ENC-008.
- *Fix:* cite run ID, branch, commit and test per row (as the format and extension registries do), and set ARC test_status to the JVM result.

**M-2 — Three test methods cited under the wrong class.**
- `DrmClassificationTest.sevenClasses`: the method is `CorrelationTest.sevenClasses` (`browser/.../CorrelationTest.kt` l.79 at 131d009). Cited in `MASTER_BROWSER_RESOURCE_REGISTRY.csv` BRR-011 and 16 gap rows (§5.3-12, §6.1-11, §6.5-17, §7-R2, §7.3-03, §7.3-11, §7.5-R1, §7.5-01…07, §7.5-R2, §13-07).
- `r1a/LogicTest.captivePortalExpectation`: the method is in `downloads/src/test/.../DownloadsLogicTest.kt` l.37. Cited in `MASTER_ADAPTER_REGISTRY.csv` ADP-009 and `MASTER_PROTOCOL_REGISTRY.csv` PRT-001.
- `ReviewFixesTest.rangeIgnoringServerIsAdoptedAsSingleStream`: the method is in `core/src/test/.../ot/OT5StreamingProbeTest.kt` l.51. Cited in ADP-010.
- The methods exist at the cited commits, so the claims stand. The citations must be corrected.

**M-3 — Licence report: one false "read" claim; local evidence too thin for clause-level claims.**
- `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx` sheet Libraries, row bento4: licence "GPL-2.0 or commercial licence (Documents/LICENSE.txt read)". In the same row, licence_file_read is "not found on GitHub raw" and evidence is "F [K] (not read)". SRC-01051 says "not read", class F. The parenthesis must go.
- smbj, mkvtoolnix and librist are correctly flagged F [K].
- Spot checks: okhttp, media3, libtorrent, jlibtorrent, ffmpeg, jcifs-ng, adblock-rust, xz-java, yt-dlp and icu4j are consistent with the stored text.
- `tools/src_snapshots/lic_results.txt` keeps only the first 160 characters of each file and no hash. Claims that need the full text cannot be re-verified from project evidence: BSD-2 vs BSD-3 (libtorrent, zstd-jni, streamlink, netcdf-java, shaka-packager, nanohttpd), aria2's "OpenSSL exception", 7-Zip-JBinding's unRAR restriction, libarchive's per-file licences and dcm4che's tri-licence.
- *Fix:* store the full text or a SHA-256 per SRC (as SRC-01001/01002 do).

**M-4 — A project-record copy states a rule that D-107 (2) overrides.**
- `FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` l.36–38: "a capability may be `Fully Supported` or `Partially Supported` only with passing tests in this repository". This allows Fully Supported on JVM tests.
- D-107 (2) caps JVM/CI evidence at Partially Supported. This rule is the source of the 38 self-reported "Fully Supported" values.
- *Fix:* the `:discovery` owner updates the guide (and `RegistryConsistencyTest.statusLabelsAreTheDirectiveNames` / the loader, if they should reject Fully Supported without device evidence), then the copy is refreshed. Until then, add a D-107 note to the project copy.

**M-5 — Reasons for the not-produced reports: one wrong, one partly valid.** (README §"Not produced"; IMPLEMENTATION_STATUS_REPORT.md l.92–94)
- MASTER_REGRESSION_TEST_REPORT.xlsx:
  - The stated reason, "today only per-branch CI exists", is **wrong**. D-107 (1) records the integration of R1b into `main` with CI 44467087826 green (05:43Z, jobs "Core tests (incl. OT-1…OT-6)", ":torrent", ":streams", licence scan). That run predates the deliverables (08:35Z).
  - A *complete* §19.7 regression report is still impossible: `:discovery` is not merged and no emulator or device suite has run. A partial report with the real JVM results and explicit NOT RUN rows is possible.
- MASTER_DRM_TEST_REPORT.xlsx: **partly valid.**
  - The lab items of §19.6 (Clear Key workflow, licence simulator, expiration, compatibility) cannot exist before R4.
  - DRM identification, encryption-metadata parsing and protected-content classification have JVM results: `ProtectionTest` (discovery and streams), `RegistryConsistencyTest.drmSystemIdsAreTheVerifiedDashIfValues`, `DrmClassificationTest`, `CorrelationTest.sevenClasses`. The project's own TC-01212, TC-01213 and TC-01218 are E1 JVM cases.
- MASTER_BROWSER_DETECTION_TESTS.xlsx: **valid.** §19.4 asks for detection in pages (HTML5, iframes, blob, MSE, …), which needs WebView runs (spike S5). The JVM browser tests cover classification logic only.
- *Fix:* correct the regression reason. Either produce partial regression and DRM reports with real rows, or obtain a Board ruling to defer them, and record the ruling.

**M-6 — Proposed test cases use environment labels that conflict with Testing_QA_Plan §E.**
- `proposed_test_cases_D105.csv` uses "E4 emulators" (21 rows, plus combinations such as "E3 rig lab and E4 emulators", "E1 JVM tests and E4 emulators") and other new composite strings.
- Testing_QA_Plan l.237–240 defines E4 = Device lab (physical device matrix) and puts emulators API 26/36 under E2 CI.
- Under D-107 (2), whether a case ran on an emulator or a device decides a status, so the label must be exact.
- *Fix:* map to E1–E9 as defined, for example "E2 CI (emulator API 26/36)" or "E4 Device lab".

**M-7 — Gap-analysis traceability incomplete; one directive item has no plan.**
- `Directive_Gap_Analysis.csv` leaves `registry_ids` blank where registry rows exist: §6.1 (20 rows; BRR-001…BRR-020 exist), §3.16 (6; FMT-0354…FMT-0359), §8.1 (4), §11.2 (7) and others. 301 FEAT/LIST rows of §3–§11 have no registry link in total (some §9/§10 capability rows legitimately have none).
- §7.3 items "Initialization Data", "License Server Configuration", "License Request Metadata" and "License Response Metadata" are not represented as a field or row in any registry. They appear only in DRM_RESEARCH_ARCHITECTURE.md.
- §11.1-05 "Image sequences" (PARTIAL) has no registry ID, proposal, backlog entry (directly or through its feature rows) or test case.
- *Fix:* fill `registry_ids`; add DRM-metadata fields (e.g. `metadata_signals`) to the DRM or manifest registry for the §7.3 items; give §11.1-05 a backlog row.

### LOW

**L-1 — Stale statements.**
- README §"Not produced" and `Directive_Gap_Analysis.csv` §20.3-01, §20.3-08 and §20.3-09 (PARTIAL, "not yet copied") say UNIVERSAL_ACQUISITION_ARCHITECTURE.md, FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md and UNKNOWN_RESOURCE_ANALYSIS_GUIDE.md are not in the folder. They are (08:53), byte-identical to `docs/` on r1a-discovery HEAD.
- 1,085 Tika signature rows say "Not run (discovery module not yet committed)", although 92ad0de is committed.

**L-2 — Internal status inconsistencies.**
- PRT-026 has test_status "Not run" while test_evidence cites the green `TorrentLogicTest` ("parses v2 and hybrid links", l.53).
- DRM-006…DRM-009 have overall "Unsupported" while detection is Partially Supported. `:discovery` reports Detection Only, and the difference is missing from STATUS_RECONCILIATION_D105.csv.

**L-3 — MIME registry.**
- MIME-02140 `application/x-mpegURL` and MIME-02141 `application/x-mpegurl` are the same type (MIME types are case-insensitive) but carry different statuses.
- MIME-02141 says "not in mime-db", yet the mime-db snapshot holds `application/x-mpegurl`.
- Tika aliases with non-registrable top-level types (MIME-02689 `gzip/document`, MIME-02681/02682 `drawing/*`) should be marked "alias, not registrable".

**L-4 — Signature registry machine-readability.**
- 192 of 202 curated rows hold free text in `value` (SIG-01086 "1A 45 DF A3 EBML", SIG-01094 "NSVf or NSVs [K]") with an empty offset.
- 13 Tika rows have an empty `rule_type` (e.g. SIG-00059).

**L-5 — Mislabelled total.** IMPLEMENTATION_STATUS_REPORT.md table: "1,287 Tika rules". The actual split is 1,085 Tika rules plus 202 curated class F rows.

**L-6 — DRM-017** UUID `644fe7b5-260f-4fad-949a-0762ffb054B4` is mixed-case (the `:discovery` value is lower-case).

**L-7 — Staging-row vocabulary at merge.**
- `proposed_staging_rows_D105.csv` has the exact 21-column header of `/home/claude/work/accepted_staging_rows.csv`. IDs S-0108…S-0171 are contiguous with no clash (accepted max S-0107), and feature IDs are next-free per prefix (e.g. F-FIL-0156 after F-FIL-0155).
- However, `merge.py` copies `status` verbatim, and "proposed (not yet accepted; Board ruling needed)" is not a master status (confirmed, likely, unverified…).
- The release strings "R2a (build plan Phase 2: …)" and "R2b (…)" (18 rows) do not exist in `Feature_Prioritization.csv` (which uses "R2 (build plan Phase 2: …)").
- *Fix:* set the accepted status at merge, align the release strings, and re-check the next-free feature IDs at merge time.

**L-8 — Thin test steps.** 21 proposed cases have steps under 25 characters (TC-01183 "1. Download.", TC-01192 "1. Open. 2. Wait.", TC-01196 "1. Open."), below the inventory standard (Testing_QA_Plan l.338: numbered steps, measurement, threshold). Expected results are measurable, so this is low severity.

**L-9 — Source timing.** SRC-01010 says the CI results were read "~04:45Z", but it backs run 44464971173, created 05:24Z.

**L-10 — ENC-001** says release R2a, but D-106 and D-107 (1) put plain AES-128 HLS (behind the policy flag) into 0.2.0-r1b.1 already. The release field should read R1b, with the counsel flag noted.

## 3. Spot checks of claims against test sources (20)

| # | Claim (row) | Test read | Result |
|---|---|---|---|
| 1 | PRT-013 FTP detection | `UrlResolverTest` l.105–108 (`ftp://…` → protocol ftp) | CONFIRMED |
| 2 | PRT-035 IPFS detection | `UrlResolverTest` (ipfs cases) | CONFIRMED |
| 3 | PRT-017 SCP | `UrlResolverTest`, `RegistryConsistencyTest` l.161–175 | FAILED (not exercised) |
| 4 | PRT-020 NFS | as above | FAILED |
| 5 | PRT-092 TFTP / PRT-045 S3 | as above | FAILED |
| 6 | PRT-001 HTTP (captive portal) | `DownloadsLogicTest.captivePortalExpectation` | MIS-CITED (exists, wrong class) |
| 7 | ADP-010 range-ignoring server | `OT5StreamingProbeTest.rangeIgnoringServerIsAdoptedAsSingleStream` | MIS-CITED |
| 8 | BRR-011 EME, 7 classes | `CorrelationTest.sevenClasses` | MIS-CITED |
| 9 | SIG-01288…01757 shipped rules | `SignatureCoverageTest` (dynamic test per rule, truncation refusal) | CONFIRMED for the matcher; does not establish rule correctness (H-1) |
| 10 | DRM-001…027 system IDs | `RegistryConsistencyTest.drmSystemIdsAreTheVerifiedDashIfValues` | CONFIRMED (7 explicit UUIDs, rest through the commercial/non-commercial loop) |
| 11 | STR-003 Smooth Streaming Analysis Only | `ManifestInspectionTest.smoothStreaming` | CONFIRMED |
| 12 | STR-004 HDS Analysis Only | `ManifestInspectionTest.hdsF4m` | CONFIRMED |
| 13 | SEG-022 LL-HLS byte ranges | `ManifestInspectionTest.llHlsAndByteRanges` (92ad0de) | CONFIRMED |
| 14 | VCD-001 H.264 Detection Only | `SelectionAndJournalTest.outputContainerFollowsCodecs` | CONFIRMED |
| 15 | VCD-002 HEVC / VCD-004 AV1 | same test | FAILED (not exercised) |
| 16 | ACD-019 DTS-HD | same test; code prefix lists | FAILED (no test, identifier absent from code) |
| 17 | Checksums MD5 / SHA-256 / SHA-512 (ADP engine rows) | `LogicTest.checksums` | CONFIRMED |
| 18 | PRT-026 BitTorrent v2/hybrid Analysis Only | `TorrentLogicTest` "parses v2 and hybrid links" | CONFIRMED (test_status inconsistent, L-2) |
| 19 | ENC-001 AES-128 HLS Partially Supported | `StreamDownloaderTest.clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri` | CONFIRMED (key from the playlist's own URI, D-106 boundary) |
| 20 | STR-001 HLS manifest analysis | `HlsParserTest.mediaPlaylistMapRangesDiscontinuityGapEndlist`, `ProtectionTest.hlsSampleAesRefusedWithoutFetchingKey` | CONFIRMED |

Totals: 13 confirmed (including #9 with the caveat), 3 mis-cited, 4 failed (#3, #4, #5 and the #15/#16 group; the full extent is in H-2).

## 4. Required fixes before acceptance is complete

1. H-1: record a source per shipped signature rule; relabel unsourced rules class F, Low; restate the format, extension and protocol statuses and totals that depend on them.
2. H-2: downgrade or test the 8 protocol and 19 codec rows; record the 8 unevidenced self-reports in STATUS_RECONCILIATION.
3. H-3: split PRT-062 / BL-00718 so that the class (a) IDs are "restricted or infeasible / EXCLUDED" with §23 answers and the class (c) IDs are "legal review required".
4. M-1, M-2, M-3, M-5: per-row run citations and the ARC test_status; correct the three class names; fix the bento4 claim and store full licence evidence; correct the not-produced reasons and produce partial reports or record a Board deferral.
5. M-4, M-6, M-7: D-107 note in FORMAT_ADAPTER_DEVELOPMENT_GUIDE; E-code mapping for the proposed cases; `registry_ids`, §7.3 fields and §11.1-05 backlog.
6. L-1…L-10 in the next pass. L-7 before the staging rows go through `merge.py`.
7. Re-check by a reviewer who did not make the corrections (§15). Until then the registries stay "DRAFT — NOT INDEPENDENTLY VERIFIED" for the items above.
