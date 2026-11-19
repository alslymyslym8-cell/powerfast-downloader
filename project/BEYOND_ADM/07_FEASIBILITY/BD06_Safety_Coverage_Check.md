# BD-06 Essential-Safety Coverage Check (Research_Standards §24) — download module, fast track

| Field | Value |
|---|---|
| Phase | 7 gate check (fast track D-075, download module only). It covers Phases 8–10 as drafted. This is the check that `Phase_7_Signoff.md` §1 and `Non_Functional_Requirements.md` (status line) record as not done. Condition CP-3 of `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md` depends on it |
| Owner role | Chief Architect (BD-06), Research_Standards §24 |
| Date | 2026-11-19 |
| Status | DRAFT — fast track D-075, not yet reviewed. Board sign-offs elsewhere are provisional, sponsor approval pending. Nothing here says that the sponsor approved anything |
| Inputs used | `00_GOVERNANCE/Research_Standards.md` §24, §25; `00_GOVERNANCE/Decision_Log.md` D-078, D-083, D-084, D-085, D-091; `07_FEASIBILITY/Phase_7_Signoff.md`; `07_FEASIBILITY/Android_Feasibility_Report.md` §8; `08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md` (NFR-SAF-01…06, NFR-PRIV-05/-06, NFR-COMP-06, NFR-RTL-08); `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` (FR index, FR blocks, §24 tag lines, read with Python); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (column `essential_safety_24`, read only); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §6, §9.0–§9.7, §13.4, §13.5, §14; ADR-008, ADR-009, ADR-010, ADR-012, ADR-013, ADR-014, ADR-015, ADR-019; `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` (1,138 cases: 787 PLANNED = active, 49 HELD, 302 RETIRED; counted with Python); `03_TECHNICAL_RESEARCH/Universal_Acquisition/Authentication_Encryption_Report.md`; `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` ES-06; `12_TESTING/Quality_Acceptance_Standards.md`, `Testing_QA_Plan.md` §6.5, §8; `05_RED_TEAM/Red_Team_Missing_Features.csv` (RTF-0006) |
| Limits | A desk check of documents only. No test has run; "verified by" means a test case is designed, not that it was executed. Another team is synchronising counts in `08_PRODUCT_REQUIREMENTS/` now: those files were read, not edited. Counts are as read on 2026-11-19 and may move with that sync. The Chief Architect role co-authored NFR §12 and System_Architecture §9, so this is a self-check, not an independent review (§15 disclosure). Domain research for item 6 (Team Q) does not exist. Dedicated security work is DEFERRED (§25) and is not assessed |

## ملخص عربي

هذا هو فحص كبير المعماريين (BD-06) لبنود السلامة الأساسية الستة في §24، وهو الشرط CP-3 لحزمة المرحلة 11. لكل بند وجدنا متطلباً غير وظيفي بقبول قابل للقياس (NFR-SAF-01…06)، وتصميماً في المعمارية (§9)، وحالة اختبار فعّالة واحدة على الأقل تُعدّ مانعة للإصدار. لذلك **لا يوجد بند غير مغطّى**، لكن **كل البنود الستة «مغطاة مع ثغرات»**. أهم الثغرات: (1) الاستخراج الآمن للأرشيفات بلا بحث من الفريق Q، وقيم الحدود الافتراضية لم تُحدَّد في المرحلة 10، ولا يوجد اختبار يمنع خروج أسماء الملفات الواردة (Content-Disposition وقوائم ملفات التورنت) خارج المجلد قبل R3. (2) تعارض بين المتطلبات والمعمارية في استثناء الشهادة: المتطلبات تسمح باستثناء دائم لكل موقع (S-0102، قرار D-091)، والمعمارية وتقرير UA-4 يسمحان فقط بالسماح لتنزيل واحد. (3) حالات اختبار السلامة الكبرى تجمع مراحل إصدار مختلفة في حالة واحدة، وخطة الاختبار تؤخّر فحص WebView إلى R2b مع أن المتصفح يصدر في R1b. (4) بعض النصوص قديمة: ملاحظة NFR تقول إن تقارير المجالات لم تُكتب، وقد كُتب ثلاثة منها. أما §25: لا شيء من الأمن المؤجَّل عاد إلى المتطلبات غير الوظيفية أو المعمارية أو قرارات ADR أو الاختبارات الفعّالة. لكن معايير مؤقتة في بعض المتطلبات الوظيفية اللاحقة (R4 وR5+) ما زالت تذكر بيانات تحديث موقَّعة، وحزماً موقَّعة، وقوائم مضيفين مسموح بها. هذه بنود أُزيلت سابقاً لأنها أمن مؤجَّل، ونقترح إعادة صياغتها. لم نعدّل أي ملف لفريق آخر. **الحكم: مغطّى مع ثغرات.**

## 1. Method

For each §24 item the check asks five questions:

1. Which NFR and FRs implement it?
2. Which architecture section or ADR designs it?
3. Which **active** (PLANNED) test cases verify it?
4. In which release does it land?
5. What is missing?

FR lists come from three sources: the "Essential safety (§24) applies" line of each FR block, explicit `NFR-SAF-0n` references in FR criteria, and the `essential_safety_24` column of `Feature_Prioritization.csv`. The tags were imported from the registry and are noisy. For example, FR-004 Integrity and FR-166 Checksums carry "Authentication compatibility", and FR-168 Archive extraction carries only "Secure credential storage". The FR lists below are therefore the FRs that actually implement the item, not the raw tag counts. The raw tag counts are given for reference.

Verdict scale:

- **COVERED**: requirement, design and active verifying test, with no material gap.
- **COVERED WITH GAPS**: all three exist, but there are gaps to fix before the release where the item lands.
- **NOT COVERED**: the requirement, the design or every active test is missing.

## 2. Summary

| # | §24 item | NFR | Design | Main active tests (release blockers) | First lands | Verdict |
|---|---|---|---|---|---|---|
| 1 | Secure credential storage | NFR-SAF-01 (+ NFR-PRIV-05) | SA §9.1; ADR-014; ADR-009 item 5 | TC-00572, TC-00987, TC-00559 | R1a | **COVERED WITH GAPS** |
| 2 | Safe network connections | NFR-SAF-02 (+ NFR-PRIV-08) | SA §9.2; ADR-008, ADR-013, ADR-015 item 1, ADR-019 | TC-00573, TC-01084, TC-01017, TC-00608 | R1a | **COVERED WITH GAPS** |
| 3 | Authentication compatibility | NFR-SAF-03 | SA §9.6; UA-4 report §2–§5 | TC-00574, TC-01042 | R1a (intake), R2 (methods), R4 (cloud OAuth) | **COVERED WITH GAPS** |
| 4 | Basic data protection | NFR-SAF-04 (+ NFR-PRIV-06) | SA §9.5; ADR-008; Android_Feasibility_Report §8 | TC-01083, TC-00449, TC-01012 | R1a | **COVERED WITH GAPS** |
| 5 | File integrity verification | NFR-SAF-05 (+ NFR-COMP-06) | SA §9.4; ADR-004; ADR-015 item 3; ES-06 | TC-00576, TC-00845, TC-00567 | R1a | **COVERED WITH GAPS** |
| 6 | Safe archive extraction | NFR-SAF-06 (+ NFR-RTL-08) | SA §9.3, §9.5 (sanitiser); §6 `:media` | TC-00577, TC-00273 | R3 (archives); R1a/R1b (inbound names, design only) | **COVERED WITH GAPS** |

Every NFR-SAF failure is a release blocker that cannot be waived (Quality_Acceptance_Standards §1 and its "Essential safety" row). Testing_QA_Plan §6.5 maps each NFR-SAF item to the cases above.

## 3. Item tables

### 3.1 Secure credential storage (NFR-SAF-01)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-01, with single rule CR-1 (OD-7, approved by the sponsor in D-078); NFR-PRIV-05 |
| FRs implementing it | R1a: FR-002 (per-host credentials), FR-032 (proxy passwords), FR-083 (add dialog), FR-258 (backup, C-0366: device transfer excludes credentials), FR-262 (settings/profile export), FR-293 (intent `Cookie`/`Authorization`, task-scoped). R2: FR-041, FR-117, FR-207, FR-265, FR-267, FR-271 (vault, PIN/biometric). R3: FR-028, FR-067, FR-168 (archive passwords). R4: FR-066, FR-356. Raw tag count: 45 FR blocks; 82 rows in `Feature_Prioritization.csv` (53 IN SCOPE, 16 held under D-079) |
| Design | SA §9.1: AES-GCM under an Android Keystore key, one key per purpose, ciphertext plus alias only (Database_Design §4.6), CR-1 backup rule. ADR-014: redaction of logs and crash reports. SA §9.0: cookies handed only to the expected Extractor Pack (ADR-009 item 5, certificate check on bind); plug-ins get cookies only with per-site consent (ADR-012). UA-4 report §7: credential types |
| Active tests | TC-00572 (P0, NFR), TC-00559 (P0, NFR-PRIV-05), TC-00987 (P0, FR-258 device transfer: 0 credentials restored), TC-00070, TC-00071, TC-00127–TC-00131, TC-00300, TC-00446, TC-00448, TC-00658, TC-00663, TC-00712, TC-00799, TC-01019, TC-01072. HELD: TC-00299, TC-00447, TC-00874. RETIRED with reason: TC-00060, TC-00124, TC-00430, TC-00433, TC-00436, TC-00439, TC-00442, TC-00444, TC-00445 |
| Release | R1a (proxy, per-host and intent credentials, backup); vault R2; cloud tokens R4 |
| Gaps | **G1-1** TC-00572's expected result still uses the pre-CR-1 wording ("backup without user encryption contains 0 secrets"). It does not test: 0 secrets in device-to-device transfer, an opted-in export encrypted under the export password, an export without opt-in carrying 0 secrets, or "needs re-entry" after restoring any other backup. TC-00559 uses the old "encrypted or exclude" wording. **G1-2** NFR §12 still says the UA-4 report is "not yet written". `Authentication_Encryption_Report.md` now exists, and its proposals A-2 (a cookie-file export falls under CR-1) and A-3 (netrc and URI credentials imported into the vault) are not reflected in FR-040 and FR-041. **G1-3** ADR-009 item 5 (pack certificate check on bind) has no test, and Phase_7_Signoff P-5 sends it to counsel (L2). It lands in R4, so it does not block R1 |

**Verdict: COVERED WITH GAPS.**

### 3.2 Safe network connections (NFR-SAF-02)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-02; NFR-PRIV-08 (no silent proxy bypass) |
| FRs implementing it | R1a: FR-005 (HTTPS→HTTP flag), FR-034, FR-270 (C-0404 cleartext rule). R1b: FR-102–FR-110 (WebView, via TC-01084). R2: FR-026 (FTPS), FR-038, FR-039, FR-115, FR-141 (S-0102 per-site certificate exception, D-091), FR-273. R3: FR-067, FR-068, FR-070 (served API). Raw tag count: 24 FR blocks; 32 rows |
| Design | SA §9.2: platform trust store and Network Security Config, no global bypass, https→http stops in NEEDS_USER, no TLS 1.0/1.1. ADR-008: WebView file and content access off, mixed content blocked. ADR-013: RPC off by default, loopback, mandatory token. ADR-015 item 1: updater over TLS. ADR-019: proxy honoured or request refused. UA-4 report §6 (TL-1…TL-12) |
| Active tests | TC-00573 (P0, NFR), TC-01084 (P0, WebView), TC-01017 (P0, cleartext only for http://), TC-00608 (P0, proxy leak), TC-00069, TC-00672, TC-01021, TC-01138, TC-00048–TC-00050 (FTPS/Metalink/SFTP host-key facets), TC-00127–TC-00131 (served-API defaults). RETIRED with reason: 44 cases (the 41 WebView-checklist cases replaced by TC-01084, plus TC-00041, TC-00045, TC-00047, TC-00125) |
| Release | R1a (engine TLS, redirects, proxy); R1b (WebView); R2 (certificate exceptions, mTLS); R3 (served API) |
| Gaps | **G2-1 Requirements and architecture disagree on the bypass scope.** NFR-SAF-02, FR-273, TC-01021 and S-0102/TC-01138 (D-091) allow an explicit **per-site** exception bound to a host and a SHA-256 fingerprint. SA §9.2 and UA-4 TL-2 allow only a **per-download "allow this server once"**, and SA §9.0 has no control for a stored per-site exception. UA-4 proposal A-1 (restrict FR-273 to the per-download form) was not applied, and D-091 went the other way. **G2-2** Testing_QA_Plan §8 makes TC-01084 (WebView checks) an R2b exit item, but the built-in browser ships in R1b (FR-102–FR-110 are P0, R1b). **G2-3** TC-00573 puts R1a facets (certificate set, redirect, MITM), an R3 facet (served API 401) and a WebView facet into one case. It names only the JVM rig environment, but its MITM and WebView steps need a device. "TLS 1.0/1.1 not offered" has no explicit step. **G2-4** "HTTPS trackers validated" (NFR-SAF-02 requirement text) has no active test. **G2-5** `Protocol_Transfer_Matrix.csv` is header-only. The UA-3 content is in `_staging` (78 rows), so NFR §12's "pending report" note is partly stale |

**Verdict: COVERED WITH GAPS.**

### 3.3 Authentication compatibility (NFR-SAF-03)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-03 |
| FRs implementing it | R1a: FR-002, FR-083, FR-293 (intent `Authorization`, `Cookie`, headers). R2: FR-040 (cookies), FR-041 (Basic, Digest, Bearer, netrc, 401/403 prompt, OAuth PKCE, device grant, signed-link awareness), FR-088, FR-117, FR-118. R1b: FR-107 (browser cookies). R4: FR-066, FR-364. Raw tag count: 40 FR blocks; 76 rows. Several tags are wrong (FR-004, FR-166, FR-191, FR-280 carry this tag with no authentication behaviour) |
| Design | SA §9.6 methods table; UA-4 report §2 (schemes), §3 (cookies), §4 (tokens, signed URLs), §5 (OAuth); SA §8.4 step 9 (expiring URLs) |
| Active tests | TC-00574 (P0, NFR), TC-00070, TC-00071, TC-01042, TC-01043, TC-00127 (cloud OAuth facet) |
| Release | R1a (intake of headers and cookies from intents and the add dialog); R2 (full methods, FR-041); R4 (cloud OAuth) |
| Gaps | **G3-1** The UA-1 "compatibility matrix" that §24 names as the record is `Website_Platform_Compatibility_Matrix.csv`, and it is header-only. "Methods sites actually use" therefore rests on the UA-4 report and baseline rows, not on a site survey. **G3-2** TC-00574 is one P0 release-blocking case for methods that land in R1a, R2 and R4, with no release scoping. As written, an R1a gate would demand OAuth and Digest, which are R2. **G3-3** Digest needs add-on code whose licence and maintenance are NOT INVESTIGATED (UA-4 §2). NTLM/Negotiate are recorded as restricted in UA-4, but proposal A-5 is not yet in the baseline. **G3-4** FR-041 still has only the older combined facet case TC-00071 (FR §3 notes this) |

**Verdict: COVERED WITH GAPS.**

### 3.4 Basic data protection (NFR-SAF-04)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-04; NFR-PRIV-06 (approved permission list, each justified by an FR) |
| FRs implementing it | R1a: FR-065, FR-269 (permissions), FR-293 (intent confirmation). R2: FR-086, FR-099, FR-118, FR-181, FR-183, FR-224, FR-249, FR-267, FR-295, FR-299. R3: FR-070. Held (D-079): FR-137, FR-228, FR-266, FR-275, FR-288. Raw tag count: 27 FR blocks; 56 rows (13 are APK-annex rows, not features) |
| Design | SA §9.5: app-private storage, permission baseline and "never" list, minimal exported components, confirmation before any start, immutable PendingIntents, explicit URI grants. ADR-008 (WebView). Android_Feasibility_Report §8: permission table, which agrees with SA §9.5 |
| Active tests | TC-01083 (P0, NFR, replaces retired TC-00575 without fuzzing), TC-00449, TC-01012, TC-01013, TC-01025, TC-01052 (FR-269), TC-01042 (intent confirmation), TC-01050, TC-01113, TC-00559 |
| Release | R1a |
| Gaps | **G4-1** No active case checks the NFR-SAF-04 clause "sensitive data (history, cookies, credentials, logs) in app-private storage" as a location check. TC-00572 scans only for secret values. The clause "private downloads kept out of the gallery when the user asks" has no active case. **G4-2** NFR §12 still says the Android Feasibility Report is "not yet written". It exists, and its §8 covers this item |

**Verdict: COVERED WITH GAPS** (minor).

### 3.5 File integrity verification (NFR-SAF-05)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-05; NFR-COMP-06 (update hash) |
| FRs implementing it | R1a: FR-001 (hash-checked join), FR-004 (MD5/SHA-1/SHA-256, expected hash), FR-166 (checksums), FR-200, FR-280, FR-294 (updater: release key, no downgrade). R1b: FR-051 (torrent). R2: FR-007, FR-010, FR-014, FR-018, FR-054, FR-057, FR-305, FR-324 (N-111, D-083(1) narrow). R3: FR-027 (Metalink, PGP S-0091), FR-175 (PGP, S-0101 helper-tool SHA-256), FR-383. Raw tag count: 33 FR blocks; 63 rows |
| Design | SA §9.4: length check, block ledger (FR-318), hash sources, `If-Range` with strong validators, `IS_PENDING` until verified, libtorrent piece hashing. ADR-004 (journal). ADR-015 item 3 (APK SHA-256 against the manifest; platform signer rule). Download_Engine_Specification ES-06.1–ES-06.2 |
| Active tests | TC-00576 (P0, NFR), TC-00845 (P0, failed-verification state), TC-00016, TC-00627, TC-00628, TC-00265, TC-00268, TC-00846, TC-00001 (join hash), TC-00049, TC-00567 (P0, foreign-key and downgrade refusal), TC-00490, TC-01102, TC-01117 (FR-324, no malware verdict) |
| Release | R1a |
| Gaps | **G5-1** D-085: RTF-0006 ("update of this product signed with the same key") exists only in `05_RED_TEAM/Red_Team_Missing_Features.csv` and in registry staging, not in the registry or an FR. Its behaviour is in FR-294 [C-0473, C-0475] and TC-00567. However, ADR-015 item 3 rests on the platform signer rule marked "[K: platform behaviour, not re-read]". **G5-2** NFR-SAF-05 requires "integrity status recorded in the provenance record (N-061)", but N-061 is FR-325, P3, R5, "architecture deferred" (SA §13.5). R1a cannot meet that clause as written. **G5-3** ADR-015 Consequences and SA §13.5 still list N-111 as "FR-324, R5, architecture deferred". D-083(1) moved it to P1, R2. **G5-4** NFR §12 still says the UA-7 Download Engine Specification is "not yet written". It exists (ES-06) |

**Verdict: COVERED WITH GAPS** (minor).

### 3.6 Safe archive extraction (NFR-SAF-06)

| Aspect | Finding |
|---|---|
| NFR | NFR-SAF-06; NFR-RTL-08 (RTL-override neutralised); NFR-STO-03 (name limits) |
| FRs implementing it | R3: FR-168 (auto-extract, formats, multi-part, password, queue; criteria cite NFR-SAF-06), FR-175 (P2: RAR, deep extraction, overwrite policy, extract during download, S-0008 entry-path and size/count checks; provisional criterion cites NFR-SAF-06). Related inbound-name FRs: FR-170 (R2, templates and sub-directories), FR-246 (R1a), FR-046/FR-048 (R1b, torrent file lists). Raw tags: only 2 rows tagged (B-0543, S-0008). Untagged extraction rows include F-ARC-0001…0016, FR-184 (packagizer "extract"), FR-306 (look inside ZIP), and F-BRW-0059 (per-download auto-extract flag, R2) |
| Design | SA §9.3: extraction in `:media`, into a new empty app-private directory, then moved; canonical-path containment; `..`, absolute, drive-letter and escaping-symlink entries refused; limits on expanded size, entry count, nesting depth, compression ratio and free space; partial output deleted. SA §9.5: one sanitiser for every inbound name (Content-Disposition, URL path, torrent file lists, Metalink names, archive entries, provider names), with containment |
| Active tests | TC-00577 (P0, NFR suite), TC-00273 (FR-168), TC-00266 (cited by R1a FR-004 and FR-166), TC-00275 (cited by FR-170), TC-00279; name handling: TC-00418, TC-00548, TC-00852. RETIRED with reason: TC-00270, TC-00274, TC-00276, TC-00277, TC-00278 |
| Release | R3 (first archive extraction, FR-168). Inbound-name containment is needed from R1a (Content-Disposition) and R1b (torrent) |
| Gaps | **G6-1** No domain research: Team Q's archive dossiers and format papers do not exist (`03_TECHNICAL_RESEARCH/File_Processing/` is empty). **G6-2** SA §9.3 says the default limit values are "set in Phase 10". No Phase 10 file sets them (searched `12_TESTING/`, `09_SYSTEM_ARCHITECTURE/`). **G6-3** No active test checks path containment for **non-archive** inbound names (`../` or absolute paths in Content-Disposition, torrent file lists, Metalink names, FR-170 templates), although SA §9.5 assigns the sanitiser to NFR-SAF-06 and these paths ship in R1a/R1b. TC-00418, TC-00548 and TC-00852 test only RTL-override, legality and length. **G6-4** TC-00577 does not name a nesting-depth fixture, and it covers compression ratio only through "zip bomb". **G6-5** Mis-mapping: TC-00266 ("safe extraction suite") is cited by P0 R1a FRs FR-004 and FR-166, which contain no extraction. TC-00275 maps the extraction suite to FR-170 (renaming). The §24 tag on FR-168 reads "Secure credential storage" only |

**Verdict: COVERED WITH GAPS** (the most serious of the six). The archive suite lands in R3. Its two blocking gaps (G6-2 limit values, G6-3 inbound-name containment) must close before R1a/R1b test exit for G6-3, and before R3 for G6-2.

## 4. Proposed fixes (not applied)

| # | Gap | Proposed fix | Owner | Before | Status (Board ruling D-093, 2026-11-19) |
|---|---|---|---|---|---|
| F-1 | G1-1 | Rewrite TC-00572 (and the TC-00559 expected result) to the CR-1 text. Steps: auto-backup, device-to-device transfer, export without opt-in (0 secrets), opted-in export (encrypted, export password asked on restore), restore of another backup ("needs re-entry") | Phase 10 (CQO) with PR | R1a test exit | APPLIED (D-093): TC-00572 rewritten to CR-1 (R1a); TC-00559 expected result to CR-1; vault step split to TC-01150 (R2) |
| F-2 | G1-2, G4-2, G5-4, G2-5 | Update NFR §12 "pending report" column and the coverage note: UA-4 report, Android_Feasibility_Report §8 and Download_Engine_Specification ES-06 now exist; only Team Q (item 6) and the UA-1 matrix are missing. Apply UA-4 proposals A-2 and A-3 to FR-040 and FR-041 | PR (after the count sync) | Next 08_ sync | APPLIED (D-093): NFR header, §12 owning-domain column and coverage note updated; FR-040 (A-2) and FR-041 (A-3) criteria added. G2-5 (live Protocol_Transfer_Matrix.csv header-only) noted, not changed |
| F-3 | G2-1 | Decide one bypass rule and write it identically in NFR-SAF-02, FR-273, SA §9.0/§9.2 and UA-4 TL-2. Recommended: keep D-091's S-0102 form (explicit per-site exception bound to host and SHA-256 fingerprint, visible and removable in Settings, never global), and add it to SA §9.2 and §9.0 | Chief Architect with PR and UA-4 | R2 (FR-141, FR-273) | APPLIED per D-093 (1) (R1a "allow once"; R2 per-site opt-in with fingerprint) in NFR-SAF-02, FR-034 (R1a), FR-273, FR-141, SA §9.0/§9.2, TC-00669, TC-01138, TC-01021. UA-4 TL-2 not edited (UA-4's file); SA §9.2 says how it is read |
| F-4 | G2-2 | Move TC-01084 to the R1b test exit in Testing_QA_Plan §8 | Phase 10 | R1b | APPLIED (D-093): TC-01084 in the R1b exit (Testing_QA_Plan §8) |
| F-5 | G2-3, G3-2 | Split TC-00573 and TC-00574 by release facet: R1a (certificates, redirect, MITM, TLS 1.0/1.1 refusal, intent headers and cookies); R1b (WebView); R2 (Basic/Digest/OAuth/device grant, certificate exceptions); R3 (served API 401); R4 (cloud OAuth). Give each split case its own environment (rig vs device) | Phase 10 | R1a test entry | APPLIED (D-093): TC-00573 and TC-00574 limited to R1a (rig); new TC-01139 (R1a device), TC-01141 (R3), TC-01142 (R1b), TC-01143 (R2), TC-01144 (R4); also TC-00572 → TC-01150 (R2) and TC-01083 → TC-01151 (R3) |
| F-6 | G2-4 | Add a case: tracker announce over HTTPS with an invalid certificate is refused by default (torrent, R1b) | Phase 10 | R1b | APPLIED (D-093): TC-01140 (R1b) |
| F-7 | G3-1, G3-3 | Fill the UA-1 compatibility matrix for the R1–R2 reference sites (method actually used per site). Record the Digest add-on licence check and A-5 (NTLM/Negotiate restricted) at the full-baseline re-run | UA-1, UA-4 | R2 | NOT APPLIED: UA-1 matrix and UA-4 records are outside this pass; open for R2 |
| F-8 | G4-1 | Add a case: after a full session, history, cookies, logs and journal exist only under app-private paths (file listing of shared storage shows only finished files). Add a case for "keep private downloads out of the gallery" | Phase 10 | R1a / release of that row | APPLIED (D-093): TC-01145 (R1a), TC-01146 (R2, FR-255) |
| F-9 | G5-1 | Accept RTF-0006 into the registry mapped to FR-294 (D-085 wording). Add S15 device confirmation of the platform signer rule to ADR-015 item 3 so it no longer rests on a [K] note | Registry owner; AR | R1a | PARTLY APPLIED (D-093): RTF-0006 same-key check in NFR-COMP-06, FR-294, ADR-015 item 3 (with S15), TC-00567. Registry acceptance of RTF-0006 not done (live registry not edited; registry owner) |
| F-10 | G5-2, G5-3 | NFR-SAF-05: "integrity status recorded on the task (and in the provenance record once N-061 exists)". ADR-015 Consequences and SA §13.5: N-111 is FR-324, P1, R2 (D-083(1)) | PR; AR | Next sync | APPLIED (D-093): NFR-SAF-05 per release; ADR-015 Consequences and SA §13.5 (N-111 = FR-324, P1, R2); TC-00576 |
| F-11 | G6-1, G6-2 | Commission the Team Q archive paper (formats in FR-168/FR-175, library behaviour on Android, known traversal and bomb cases). Set the default limits (expanded size, entry count, nesting depth, compression ratio, free-space margin) in Quality_Acceptance_Standards and record them in SA §9.3 | Team Q; Phase 10; AR | R3 design freeze | PARTLY APPLIED (D-093): default limits in SA §9.3, Testing_QA_Plan §6.5.1 (fixtures AX-01…AX-14), QAS §1/§3. Team Q archive paper not commissioned or written; open before R3 design freeze |
| F-12 | G6-3 | Extend NFR-SAF-06 acceptance and add a P0 case: inbound names with `../`, absolute paths, separators and control characters from Content-Disposition, URL path, Metalink and torrent file lists are contained in the target folder (0 writes outside), R1a/R1b. Add the same check to the FR-170 template case | PR; Phase 10 | R1a test exit (torrent part R1b) | APPLIED per D-093 (2): NFR-SAF-06 and FR-246 [C-0283] (P0, R1a); TC-01147 (R1a, release blocker), TC-01148 (R1b), TC-01149 (R3); TC-00852 step 3 |
| F-13 | G6-4, G6-5 | Add nesting-depth and high-ratio (non-bomb) fixtures to TC-00577. Remove TC-00266 from FR-004 and FR-166, and TC-00275 from FR-170 (or re-scope them). Correct the §24 tag lines of FR-004, FR-166, FR-168 and the `essential_safety_24` tags of the extraction rows at the full-baseline re-run | Phase 10; PR | Next sync | APPLIED (D-093): TC-00577 fixtures; TC-00266, TC-00275 RETIRED; FR-004, FR-166, FR-168 tag lines and their CSV tags corrected. FR-175 extraction-row tags left for the full-baseline re-run |

## 5. §25 check — has deferred security been reintroduced?

| Area (§25 DEFERRED) | NFRs | Architecture / ADRs | Active tests | Finding |
|---|---|---|---|---|
| Threat model, security architecture, security review and sign-off | None. NFR §12 states these are DEFERRED | None. SA §9 is "design-level controls only"; §9.7 item 8 removed threat-model framing | None | Not reintroduced. `10_SECURITY/` holds only its DEFERRED README |
| Malware scanning, malicious-URL protection, reputation | None | §9.7 item 1 (Safe Browsing) removed; OD-3 defers the Safe Browsing toggle | TC-01117 asserts that *no* malware verdict is shown | Not reintroduced. D-083(1) and D-084(2): N-052 DEFERRED; FR-324 limited to hash and same-key |
| Anti-tamper, pinning, signed update manifest, supply chain | NFR-COMP-06 names TLS, hash and Android's own signer check only (OD-4) | ADR-015: no pinning, no signed manifest (§9.7 items 5–6). SSH host-key verification (FR-028, TC-00050) is §24 safe connections, not anti-tamper | No active case tests signed manifests or signed packs (Testing_QA_Plan §2 excludes them) | **Latent reintroduction in provisional FR criteria (see below)** |
| Sandboxing, fuzzing, penetration testing | Fuzzing removed from NFR-SAF-04 (F-8) | `:sandbox` is stability isolation only (OD-2; §9.7 item 3 broker removed) | TC-00575 (fuzzing) RETIRED, replaced by TC-01083 | Not reintroduced |
| Secure deletion | None | None | None | Not reintroduced |

**Latent reintroductions (provisional criteria, not yet scheduled for build):**

| FR | Release | Text | Conflicts with |
|---|---|---|---|
| FR-346 [N-110] | R5+ | "Updates fetched from each channel verify against the **signed manifest**; a tampered channel file is refused" | OD-4 / SA §9.7 item 5 (signed update manifest removed, supply chain DEFERRED) |
| FR-346 [N-108, N-112]; FR-338 [N-045] | R5+ | "Packs with invalid signature refused"; N-045 "a pack cannot contact undeclared hosts" | §9.7 item 4 (signed plug-in/pack repository) and item 3 (host allow-list) |
| FR-344 [N-097, N-095] | R5+ | Capability-sandboxed scripting limited to declared hosts; add-only scoped tokens | §9.7 item 3 (capability grants) and item 7 (separate add-only token) |
| FR-144 | R4 | "Self-update of the extractor and its runtime packages installs only **signed packs**" | Acceptable if it means the pack APK's same-key check (D-085 pattern); conflicts with §9.7 item 4 if it means signed post-install Python updates |
| FR-099 [S-0075] | R2 (held, D-079) | Opt-out list "updated with signed packs (N-109 channel)" | Same as FR-144 |

**Proposed fix F-14 (not applied).** *Status (Board ruling D-093, 2026-11-19): APPLIED — FR-346 (N-108, N-110, N-112), FR-338 (N-045), FR-344 (N-095, N-097), FR-144 and FR-099 (S-0075) reworded; deferred parts marked DEFERRED (§25) with the previous text kept.* Reword these criteria to the in-scope form of D-083(1)/D-085: SHA-256 match plus the same signing key as the installed copy or pack APK, user-confirmed. Mark the signing-chain, host allow-list and scoped-token parts DEFERRED (§25), as OD-3 did for Safe Browsing. They stay recorded and are never deleted, and only the sponsor can reinstate them. Owner: PR, at the next 08_ sync. None of these items is in R1a, R1b or R2a, so none blocks the Phase 11 package.

**§25 result:** nothing deferred has been reintroduced into the NFRs, the architecture, the ADRs or the active tests. Six provisional FR criteria in later releases (R2 held, R4, R5+) still use deferred wording and need F-14.

## 6. Overall result

All six §24 items have a measurable requirement, a design and at least one active, release-blocking test. None is NOT COVERED. All six have gaps. The gaps to close first are:

- Item 6: G6-3 (inbound-name containment, untested though it ships in R1a/R1b) and G6-2 (no default limit values).
- Item 2: G2-1 (per-site vs per-download bypass conflict) and G2-2 (WebView check scheduled one release late).
- Items 2 and 3: G2-3/G3-2 (the release-blocking NFR cases are not split by release, so an R1a gate would demand R2–R4 behaviour).

For CP-3 of `14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md`, this file is the BD-06 record: "DONE (07_FEASIBILITY/BD06_Safety_Coverage_Check.md, 2026-11-19), COVERED WITH GAPS". Fixes F-1…F-14 are proposals for the file owners. No file outside this one was edited.

BD-06 safety coverage check: COVERED WITH GAPS, 2026-11-19
