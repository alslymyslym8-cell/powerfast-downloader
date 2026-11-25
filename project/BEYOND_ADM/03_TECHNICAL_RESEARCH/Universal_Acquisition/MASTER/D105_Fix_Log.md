# D-105 (c) Fix Log: response to the independent review

| Field | Value |
|---|---|
| Review | `PROJECT_CONTROL/BATCH_REPORTS/D105_Independent_Review.md`, ACCEPTED WITH CONDITIONS (0 Critical, 3 High, 7 Medium, 10 Low) |
| Corrector | UA research lead (D-105 (c)), the author of the deliverables |
| Date | 2026-11-19 |
| Scope | All 3 High, all 7 Medium and all 10 Low findings. Every change is in `MASTER/` and `MASTER/tools/`. No code repository was modified (the branches were read with `git show` only), and the merge pipeline was not run. |
| Re-check | Research_Standards §15 requires that a reviewer other than the corrector re-checks H-1, H-2, H-3, M-1, M-2, M-3 and M-5 before any status in these registries is cited as evidence. |
| Rebuild | `cd tools && python3 -I sig_sourcing.py && python3 -I build_registries.py && python3 -I build_gap.py && python3 -I build_backlog.py && python3 -I build_xlsx.py && python3 -I build_unsupported_md.py && python3 -I build_gap_md.py && python3 -I build_test_reports.py && python3 -I build_readme.py` |

**ملخص عربي.** صُحّحت كل الملاحظات العالية والمتوسطة، والملاحظات المنخفضة العشر كلها:
- فُحصت قواعد التوقيع الـ470 التي يشحنها :discovery قاعدةً قاعدة مقابل Tika وlibmagic. 335 منها لها مصدر أولي. الباقي (135) صار فئة F و«غير مدعوم»، وقائمتها لفريق الكود في `DISCOVERY_SIGNATURE_SOURCING_D105.csv`.
- خُفّضت 62 صيغة و171 امتداداً.
- خُفّض كل ما كان يستشهد باختبار لا يختبره فعلاً: 8 بروتوكولات وبروتوكولان آخران، و4 تقنيات بث، و19 مُرمِّزاً.
- فُصلت عناصر الالتفاف من الفئة (أ) في صف debrid إلى صف «مستبعد»، ووُضع الباقي في «غير مجدول حتى المراجعة القانونية».
- أُنتج تقرير اختبارات DRM (نتائج JVM فقط) وتقرير الانحدار (جزئي، من تشغيل main رقم 44467087826).

## Status counts before and after

| Registry (overall_status) | Before | After | Cause |
|---|---|---|---|
| Formats, Partially Supported | 388 | 326 | H-1: 62 formats whose only identification is an unsourced or partly sourced `:discovery` rule, or (Raw YUV) no signature at all |
| Extensions, Partially Supported | 564 | 393 | H-1: the extension is in neither Tika nor mime-db, or its format rests only on unsourced rules |
| Shipped signature rules, Partially Supported | 470 | 335 | H-1: 87 UNSOURCED + 48 PARTLY SOURCED rules are now class F, Unsupported |
| MIME types, Partially Supported | 296 | 295 | H-1 (types in neither Tika nor mime-db) and L-3 (case-insensitive duplicates aligned) |
| Protocols, Detection Only + Analysis Only + Requires… | 26 | 16 | H-2: scp, nfs, rsync, tftp, afp, gopher, s3, gs, plus http3 and metalink (no test names them) |
| Streaming, Detection Only | 11 | 7 | H-2: RTP, Icecast, SHOUTcast, WebSocket. Zixi and NDI keep "Requires External Dependency", with detection now Unsupported |
| Video / audio codecs, Detection Only | 9 / 16 | 2 / 4 | H-2: only avc1, vp9, mp4a.40.2, ac-3, opus and vorbis are exercised |
| Media containers / archives, Detection Only | 29 / 36 | 26 / 33 | follow the format rows (H-1) |
| Media segments | 23 Partially Supported | 9 Partially Supported + 14 Detection Only | segment-file rows inherit the format test evidence and are Detection Only (M-1) |
| DRM, Detection Only | 0 | 4 | L-2: DRM-006…009 aligned with `:discovery` |

No row of any file holds "Fully Supported" as a status (D-107 (2)). No row with a Partially Supported, Detection Only or Analysis Only status starts its evidence class with F. Every such row in the 17 registries now names a CI run ID (generic check in `tools/align_apply.post`).

## HIGH

| Finding | Change | Files |
|---|---|---|
| **H-1** Shipped identification rested on unsourced rules labelled class C | 1. New `tools/sig_sourcing.py` checks every `:discovery` clause (OFFSET:HEX) of the 470 rules at 92ad0de against the 1,632 Tika byte rules (SRC-01001) and the 10,384 libmagic rules of `file/file` @bbffb78 (new source SRC-01076, Magdir read verbatim). A clause is sourced when it lies inside a source pattern at the same offset. Result: SOURCED 335, PARTLY SOURCED 48, UNSOURCED 87 (89 `:discovery` formats affected). 2. The signature rows SIG-01288…SIG-01757 take their class from this check. A SOURCED rule is class C and names the matching sources. Every other rule is class F (test_status: "a test of an unsourced rule is not evidence") and Unsupported. 3. A format row is Partially Supported only if at least one of its rules is SOURCED, or it is identified by a tested structural or text-sniff detector, or (extension-only formats) its extension is in Tika or mime-db. Raw YUV is forced to Unsupported. When the curated [K] signature text is not what backs the status, the row's notes say so. 4. Extension rows need the extension in Tika or mime-db and a source-backed format. MIME rows need the type in Tika or mime-db. 5. Protocol rows with an F class keep detection only where an own test names the scheme. Their class now says so ("detection: test evidence …"). 6. The list for the code team is in **`DISCOVERY_SIGNATURE_SOURCING_D105.csv`**: one row per rule, with source_check, matched sources and the action for the `:discovery` owner ("cite a primary specification … or mark the rule unverified in signatures.csv before the R1a exit"). 7. Every downgrade is in `STATUS_RECONCILIATION_D105.csv`. 8. The totals of `IMPLEMENTATION_STATUS_REPORT.md` §3 and of the matrices no longer count these rows | `tools/sig_sourcing.py`, `tools/align_apply.py` (fmt_backing, EXT_BACKED, MIME_BACKED, SIGROWS), `tools/build_registries.py` (SRC-01076), `DISCOVERY_SIGNATURE_SOURCING_D105.csv`, all registries and xlsx |
| **H-2** 27 statuses cited a test that does not exercise the item | 1. `TESTED_SCHEMES` lists the schemes that UrlResolverTest or RegistryConsistencyTest names at 92ad0de. Protocol and streaming rows mapped to any other scheme are Unsupported, with test_status "Not tested (no test exercises scheme …)". 2. `TESTED_CODEC_ROWS` = VCD-001, VCD-006, ACD-001, ACD-008, ACD-009 and ACD-014. The 19 rows the review names are Unsupported ("identifier not exercised by any test"). 3. 36 rows "self-report not evidenced" were added to `STATUS_RECONCILIATION_D105.csv`: the 10 protocols, the streaming schemes and the 19 codecs | `tools/align_apply.py`, `STATUS_RECONCILIATION_D105.csv` |
| **H-3** A planned backlog row bundled class (a) exclusions | 1. A generic split in `build_backlog.py`: any row holding a class (a) ID (A-0428, A-0431, A-0439, B-0709) loses those IDs to a new row **BL-01061**. That row has implementable "No (see §23 answers)", priority "EXCLUDED (access-control circumvention)", release "Not scheduled" and the six §23 answers. Its detection answer is "Yes, classify and refuse". 2. The remaining class (c) IDs of **BL-00718** (A-0429, A-0430, A-0432, A-0436, A-0438, B-0710) are now "Not scheduled — legal review required before scheduling" (priority and release). No legitimate debrid adapter is planned. 3. In `MASTER_PROTOCOL_REGISTRY.csv`, PRT-062 now has the EXCLUDED / legal-review priority, release "Not scheduled", status Unsupported and a note on the split. The Protocol matrix sheets read this value | `tools/build_backlog.py`, `tools/align_apply.post`, `Implementation_Backlog_D105.csv`, `MASTER_PROTOCOL_REGISTRY.csv`, `MASTER_PROTOCOL_SUPPORT_MATRIX.xlsx` |

## MEDIUM

| Finding | Change | Files |
|---|---|---|
| **M-1** Claimed statuses without a CI run in the row | 1. Every registry now has `test_status` and `test_evidence` columns, inserted after `overall_status` where they were missing. 2. Archive: test_status is the JVM result for detection and "Not run" for extraction, and test_evidence carries the format's run citation. 3. MIME: run, branch, commit and test for every Partially Supported row (`:discovery` RegistryConsistencyTest; browser MediaClassifierTest for the 7 browser MIME types). 4. Signatures: run citation plus SignatureCoverageTest, described as a matcher test. 5. Segments: the segment-file rows inherit the format row's evidence and are Detection Only; segment representations cite the streams run. 6. Encryption: every row mapped to `:discovery` cites run 44464971173. TLS cites OT1ConnectionsPerSegmentTest (HTTPS MockWebServer with a HeldCertificate, run 44461519636). 7. A generic check fails a row that claims a status without `run 44…` (now 0 rows) | `tools/build_registries.py` (out), `tools/align_apply.py` (post) |
| **M-2** Test methods cited under the wrong class | `CorrelationTest.sevenClasses` and `CorrelationTest.encryptedChildMakesMasterProtected` (BRR-011 and the gap rows through `CODE['P_DRM_7CLASS']`); `downloads/DownloadsLogicTest.captivePortalExpectation` (ADP-009, PRT-001); `ot/OT5StreamingProbeTest.rangeIgnoringServerIsAdoptedAsSingleStream` (ADP-010). A full re-check of every `Class.method` cited in the tools, against the test sources at the cited commits, found three more: `DownloadsLogicTest` (secretHeadersAreRecognised, headerInjectionIsRejected; they were under r1a/LogicTest), `CorrelationTest.redaction` (was BrowserRulesTest.redaction, also in BROWSER_MEDIA_INSTRUMENTATION.md and SECURITY_AND_PRIVACY_DESIGN.md), and the torrent v2/hybrid citation (TorrentLogicTest at a1aa6aa, not MagnetLinkTest). All are fixed. No cited method is now missing at its commit | `tools/align.py`, `tools/evidence.py`, `tools/build_gap.py`, `tools/align_apply.py`, two docs |
| **M-3** Licence report: a false "read" claim; local evidence too thin | 1. Full licence texts are stored in `tools/src_snapshots/licences/` (56 files plus `SHA256SUMS`). 2. Bento4: `Documents/LICENSE.txt` was read at the re-check (GPL-2.0 or a non-GPL commercial licence from Axiomatic Systems). The row and SRC-01051 now agree: file read, class C, local copy and hash given. smbj: `LICENSE_HEADER` was read (Apache-2.0); the POM licence was not checked. 3. The clause-level claims were verified against the full texts: BSD-3 for libtorrent, netcdf-java, shaka-packager and nanohttpd; BSD-2 for zstd-jni and streamlink; aria2 LICENSE.OpenSSL (linking exception); 7-Zip-JBinding License.txt (LGPL + unRAR restriction). 4. dcm4che: the file holds only the MPL-1.1 text with an unfilled "Alternatively…" template, so the tri-licence is now marked [K]. 5. MKVToolNix and librist are still "not read": codeberg and code.videolan.org could not be reached. 6. `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx` has new columns `licence_local_copy` and `licence_sha256`. Every licence SRC row names its local copy and hash | `tools/data_libs.py`, `tools/build_registries.py` (LIC_FIX, local_copy, licence_sha256), `tools/build_xlsx.py`, `SOURCE_REGISTRY_staging_D105.csv` |
| **M-4** The copied guide stated a rule that D-107 (2) overrides | A project-record note was added before the rule in `FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` (l.36–41). It says that D-107 (2) needs emulator or device functional tests for Fully Supported, that JVM tests cap a capability at Partially Supported, and that signature rules need a primary source. It asks the `:discovery` owner to update the guide and, if wanted, `RegistryConsistencyTest.statusLabelsAreTheDirectiveNames` and the loader. The note is marked as not part of the `:discovery` source | `FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` |
| **M-5** Reasons for the not-produced reports: one wrong, one partly valid | 1. **`MASTER_DRM_TEST_REPORT.xlsx`**, labelled JVM-ONLY: 33 JVM results. `:discovery` ProtectionTest (9) and RegistryConsistencyTest (2) at 92ad0de, run 44464971173. `:streams-core` ProtectionTest (9; per-test PASSED lines in main run 44467087826). `:browser` DrmClassificationTest (11) and CorrelationTest.sevenClasses / encryptedChildMakesMasterProtected (2). The 5 §19.6 lab items are NOT RUN. 2. **`MASTER_REGRESSION_TEST_REPORT.xlsx`**, labelled PARTIAL. It is built from the job log of main run 44467087826 (fetched through the jobs API because the proxy blocks artifact download). It holds the module tasks (`:core:test` FROM-CACHE; downloads and browser task success without per-test lines) and 68 per-test PASSED lines, 0 FAILED. The "23 SKIPPED" in the log are Gradle tasks. `:discovery`, emulator, device and rig suites are NOT RUN. The log extract and its SHA-256 are in `tools/src_snapshots/ci_44467087826/`, and the source is SRC-01077. 3. The wrong reason was withdrawn from README and IMPLEMENTATION_STATUS_REPORT §7. The browser-detection report stays not produced (the review confirmed the reason). 4. The gap rows §20.2-07 and §20.2-10 are PARTIAL | `tools/build_test_reports.py`, the two xlsx, `README.md`, `IMPLEMENTATION_STATUS_REPORT.md`, `tools/build_gap.py` |
| **M-6** Emulator labelled E4 | Environment codes now follow Testing_QA_Plan §7 exactly: "E4 emulators" became "E2 CI (emulator API 26/36)", the packet-capture case is "E4 Device lab (packet capture)", and the names are "E1 Developer JVM" and "E3 Rig lab". E4 is used only for physical devices | `tools/build_gap.py` (_env), `proposed_test_cases_D105.csv` |
| **M-7** Gap traceability incomplete; §11.1-05 had no plan | 1. `registry_ids` were filled for §6.1 (BRR-001…BRR-020; HTML5 video/audio and dynamic player configurations mapped by hand), §3.16 and §11.2 (FMT and SPC rows), §8.1 (PRT-025, PRT-026, PRT-079 and the BitTorrent metainfo manifest), §11.1 (FMT-0432, SPC-007, SPC-021), §11.2-07 (SPC-008) and §7.3 (DRM-* and ENC-* ranges). Blank FEAT/LIST rows in §3–§11 went from 306 to 242; the rest are §9/§10 capability rows and rules with no registry by design. 2. A new **`metadata_signals`** column in `MASTER_DRM_REGISTRY.csv` covers Initialization Data, License Server Configuration and License Request/Response Metadata (recorded as present, never contacted, stored, replayed or forged). 3. §11.1-05 Image sequences links to FMT-0432 and its backlog row ("Identify … Image sequence (numbered frames)"), with directive_ref §11.1-05 | `tools/build_gap.py`, `tools/build_registries.py`, `tools/build_backlog.py` |

## LOW

| Finding | Change |
|---|---|
| **L-1** Stale statements | The README "Not produced" table and the gap rows §20.3-01/08/09 now reflect that the three docs are in MASTER (the rows are COVERED). The 1,085 Tika rows now say "Not applicable: this Tika rule is not shipped … reference data only" |
| **L-2** Internal inconsistencies | PRT-026 test_status is now the torrent JVM result, citing TorrentLogicTest "parses v2 and hybrid links". DRM-006…009 are overall Detection Only, and the difference is in STATUS_RECONCILIATION |
| **L-3** MIME registry | The mime-db lookup is case-insensitive, so `application/x-mpegurl` is found. MIME-02140 and MIME-02141 are marked as the same type with aligned status. Types under a non-IANA top-level type (e.g. `gzip/document`, `drawing/*`) are marked "alias, not registrable" |
| **L-4** Signature machine-readability | The 13 Tika rows with no type say "string (Tika default when type is omitted)". 33 curated rows are converted to `OFFSET:HEX` (original text kept in notes, assumed offset 0 flagged). The other 169 are typed "curated free text (not machine-readable; offset not stated)". All curated rows stay class F, Unsupported |
| **L-5** Mislabelled total | IMPLEMENTATION_STATUS_REPORT now says "1,085 Tika rules + 202 curated class F rows + 470 shipped `:discovery` rules". The "471" rule count is corrected to 470 in the status report, UNIVERSAL_MEDIA_DISCOVERY_ARCHITECTURE.md and the gap CODE text (the file has 471 lines including its header) |
| **L-6** DRM-017 UUID case | All system IDs are lower-cased (`644fe7b5-…-0762ffb054b4`) |
| **L-7** Staging vocabulary | `status` = "confirmed" (master vocabulary; the requirement was read verbatim in the sponsor directive). "PROPOSED row (D-107 (3) …)" is moved to the start of `notes`. R2a/R2b become "R2 (build plan Phase 2: Android-market parity)", exactly as in Feature_Prioritization.csv, with the R2a/R2b placement kept in notes. An assert checks every release string against Feature_Prioritization.csv. The next-free feature IDs must still be re-checked at merge |
| **L-8** Thin test steps | Every case with steps under 40 characters is expanded to numbered steps: prepare the preconditions, the original actions, measure against the expected result (threshold), and record the result |
| **L-9** Source timing | SRC-01010 now reads "~05:30Z (after run 44464971173 completed)" |
| **L-10** ENC-001 release | R1b (D-106 / D-107 (1): plain AES-128 HLS behind the policy flag ships in 0.2.0-r1b.1). The counsel flag FR-149 is noted |

## For the `:discovery` owner (outside MASTER, not changed here)

1. `DISCOVERY_SIGNATURE_SOURCING_D105.csv` lists 135 rules (87 UNSOURCED, 48 PARTLY SOURCED). Each needs a primary source, or a mark of unverified in `signatures.csv`, before the R1a exit (review H-1 (3)).
2. `protocols.csv` self-reports "Fully Supported" detection for schemes that no test exercises (scp, nfs, rsync, tftp, afp, gopher, s3, gs, …). Either add cases to UrlResolverTest or lower the self-report.
3. `docs/FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` l.36–38 conflicts with D-107 (2) (M-4).

---

# Part 2: response to the second review (2026-11-25)

| Field | Value |
|---|---|
| Review | `PROJECT_CONTROL/BATCH_REPORTS/D105_Independent_Review_2.md`, ACCEPTED WITH CONDITIONS (0 Critical, 0 High, 3 Medium, 6 Low) |
| Corrector | UA research lead (D-105 (c)), the author of the deliverables and of the first set of fixes |
| Date | 2026-11-25 |
| Scope | All 3 Medium and all 6 Low findings. Changes are in `MASTER/` and `MASTER/tools/` only. Code repositories were read with `git show` / `git grep`; none was modified. The merge pipeline was not run. |
| Check still needed | Research_Standards §15: the rows listed under "Rows to check" must be checked by someone other than the corrector before they are cited. |

## Status counts before and after part 2

| Registry (overall_status) | After part 1 | After part 2 | Cause |
|---|---|---|---|
| Shipped signature rules, Partially Supported | 335 | 327 | R2-M1: 8 rules whose clauses match only different source entries are now PARTLY SOURCED, class F |
| Formats, Partially Supported | 326 | 317 | R2-M1 (7 formats) and R2-M2 (2 formats) |
| Extensions, Partially Supported | 393 | 383 | R2-M1 (8 extensions) and R2-M2 (2 extensions) |
| Archives, Detection Only | 33 | 31 | R2-M1: BZIP2 and TAR+BZIP2 |
| Streaming, Analysis Only | 6 | 5 | R2-M2: CMAF |
| Encryption, Detection Only | 7 | 6 | R2-M2: WinZip AES |

## MEDIUM

| Finding | Change | Files |
|---|---|---|
| **R2-M1** The sourcing check credited byte matches from unrelated formats | `tools/sig_sourcing.py` now collects every source entry that carries each clause. A rule is SOURCED only when one entry (the same Tika type or the same libmagic Magdir file) carries all its clauses. A rule whose clauses match only different entries is PARTLY SOURCED, class "F (clauses match only rules of different, unrelated source entries — coincidence of bytes, not a source)". Re-run: SOURCED 327, PARTLY SOURCED 56, UNSOURCED 87. The 8 rules that changed are exactly the 8 the review names: `cur`, `dbase3`, `bmp`, `bzip2`, `ebu-stl`, `pbm-bin`, `pgm-bin`, `ppm-bin`. They are in the list for the `:discovery` owner with the action text. Formats with no other SOURCED rule and no structural or text detector went to Unsupported, class F: FMT-0394 dBase, FMT-0152 BMP, FMT-0257 BZIP2, FMT-0258 TAR+BZIP2, FMT-0133 EBU STL, and FMT-0134 Spruce STL and FMT-0331 STL (stereolithography), which share the `.stl` extension that `:discovery` reads as ebu-stl. Their extension rows (.bmp, .dib, .bz2, .tbz, .tbz2, .cur, .dbf, .stl) and archive rows ARC-008 and ARC-009 followed. The Netpbm format (FMT-0169) and ICO (FMT-0156, which also lists `.cur`) keep their status through other SOURCED rules; the `.cur` extension row itself is Unsupported. Each format downgrade is in `STATUS_RECONCILIATION_D105.csv` | `tools/sig_sourcing.py`, `DISCOVERY_SIGNATURE_SOURCING_D105.csv`, format, extension, signature and archive registries, xlsx |
| **R2-M2** Four more statuses cited a test that does not exercise the item | **STR-005 CMAF**: Unsupported (no test names CMAF or its brands). **STR-007 LL-DASH**: kept at Analysis Only, with the citation replaced by a test that does exercise it: `:discovery` `ManifestInspectionTest.dashDynamicAndLowLatency` at 92ad0de (an MPD with `type="dynamic"`, `ServiceDescription/Latency` and `availabilityTimeOffset` is reported as `ll-dash`). The row states the limit: manifest-level signal only, chunked transfer not tested. The second review said no test names an LL-DASH signal; this one does (l.131–137), so it needs the checker's eye. **ENC-017 WinZip AES**: Unsupported, "Not tested". **FMT-0004 Matroska audio**: Unsupported. The cause was general, so the fix is general: the browser basis now counts only the eight extensions `MediaClassifierTest` names at 131d009 (.m3u8, .mpd, .mp4, .webm, .mp3, .opus, .ts, .m4s), not the longer code list. That also set **FMT-0079** to Unsupported: its extension is `.weba`, not `.opus`, and no test names `.weba`, so there is no detection basis to give it. Extension rows .mka and .weba followed. Other changes of the same kind: each streaming row in the detect set now cites its own test (Smooth, HDS, LL-HLS, fMP4); each encryption row cites the fixture that exercises it; ENC-009 `cens` and ENC-010 `cbc1` state "registry-presence assertion only" in test_status and test_evidence; BRR-027 cites the CorrelationTest sprite assertion. Every format row that keeps a browser basis has a "detection: test evidence …" part in its class. STR-005, STR-007, ENC-017, FMT-0004 and FMT-0079 are in the reconciliation file | `tools/align.py` (STREAMS_DETECT, ENC_EVID, BROWSER_EXT_TESTED), `tools/align_apply.py`, `tools/build_registries.py` |
| **R2-M3** DRT-024 named a test that does not exist at the cited commit | The browser rows of the DRM report are now read from the test sources at main 7151a19 (`/home/claude/pf-integrate`, read-only), the commit of the run they cite. DRT-024 is `DrmClassificationTest.aes128IdentityIsEncryptedAndFollowsTheSharedPolicy`. Its "what it shows" text describes the post-D-106 behaviour: the playlist is classified ENCRYPTED and its downloadable flag equals `StreamPolicy.CLEAR_KEY_AES128`. The branch-run reference was removed from these rows. Counts are unchanged (33 JVM-ONLY, 5 NOT RUN) | `tools/build_test_reports.py`, `MASTER_DRM_TEST_REPORT.xlsx` |

## LOW

| Finding | Change |
|---|---|
| **R2-L1** Run citation in the wrong column | VCD-001, VCD-006, ACD-001, ACD-008, ACD-009 and ACD-014 carry run and test in `test_evidence`, with the token the test names. STR-013 RTMPE has `detection_support` Unsupported, with the plan (detect and refuse) in notes. The check "claimed status needs `run 44…` in test_evidence or test_coverage" now finds 0 rows in all 17 registries |
| **R2-L2** libmagic evidence outside the project record | The 362 Magdir files and COPYING of `file/file` @bbffb78 are in `tools/src_snapshots/libmagic_bbffb78/` with `SHA256SUMS` (SHA-256 of that file: cc1c9ba0ba7828dd…). `sig_sourcing.py` reads this copy. SRC-01076 names it |
| **R2-L3** Class label differed between two files | The sourcing list now labels every PARTLY SOURCED rule class F, as the signature registry does |
| **R2-L4** BL-00769 RTMPE | Title "Detect and refuse (EXCLUDED, never retrieved): RTMPE (encrypted RTMP)", priority "EXCLUDED (DRM circumvention)", release "Not scheduled", as Circumvention_Exclusions §3 sets for B-0429. The §23 answers are unchanged |
| **R2-L5** False negatives; basis of extension and MIME statuses | Not changed: the check still needs the whole clause inside one source pattern, which errs on the safe side (gzip, qcow2 and 27 ISOBMFF brand rules stay unsourced until the `:discovery` owner cites a source). Every Partially Supported extension and MIME row now says in `test_evidence` that its basis is table presence in Tika or mime-db plus the registry-load test, not a per-item test |
| **R2-L6** Labelling | The two test workbooks say they were generated by `tools/build_test_reports.py`. Every legend now gives the data date and the rebuild date. README lists their sheets (Legend, Results, Summary). RG-001 has the result "FROM-CACHE (not executed in this run)". SRC-01040 and SRC-01050 give both hashes. The six kept codec rows say that only the named token is tested (VCD-001: "avc3 is not") |

## Rows to check (for a checker other than the corrector)

| File | Rows | Expected |
|---|---|---|
| `DISCOVERY_SIGNATURE_SOURCING_D105.csv` | cur, dbase3, bmp, bzip2, ebu-stl, pbm-bin, pgm-bin, ppm-bin | PARTLY SOURCED, class F (cross-entry) |
| `MASTER_FILE_SIGNATURE_REGISTRY.csv` | SIG-01481 (bmp), SIG-01487 (cur), SIG-01517, SIG-01518, SIG-01519 (pbm/pgm/ppm-bin), SIG-01559 (bzip2), SIG-01719 (dbase3), SIG-01757 (ebu-stl) | Unsupported, class F |
| `MASTER_FORMAT_REGISTRY.csv` | FMT-0394, FMT-0152, FMT-0257, FMT-0258, FMT-0133, FMT-0134, FMT-0331 (R2-M1); FMT-0004, FMT-0079 (R2-M2) | Unsupported |
| `MASTER_EXTENSION_REGISTRY.csv` | EXT-00171 .bmp, EXT-00192 .bz2, EXT-00305 .cur, EXT-00327 .dbf, EXT-00352 .dib, EXT-01536 .stl, EXT-01583 .tbz, EXT-01584 .tbz2 (R2-M1); EXT-00965 .mka, EXT-01771 .weba (R2-M2) | Unsupported |
| `MASTER_ARCHIVE_REGISTRY.csv` | ARC-008, ARC-009 | Unsupported |
| `MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv` | STR-005 | Unsupported |
| | STR-007 | Analysis Only on `ManifestInspectionTest.dashDynamicAndLowLatency` (92ad0de) |
| | STR-013 | detection Unsupported, overall Protected / Not Downloadable |
| | STR-003, STR-004, STR-006, STR-009 | status unchanged, new per-row citations |
| `MASTER_ENCRYPTION_REGISTRY.csv` | ENC-017 | Unsupported |
| | ENC-009, ENC-010 | Detection Only, limit stated |
| `MASTER_VIDEO_CODEC_REGISTRY.csv`, `MASTER_AUDIO_CODEC_REGISTRY.csv` | VCD-001, VCD-006, ACD-001, ACD-008, ACD-009, ACD-014 | Detection Only, citation in test_evidence |
| `MASTER_BROWSER_RESOURCE_REGISTRY.csv` | BRR-027 | Partially Supported, cites the sprite assertion |
| `MASTER_DRM_TEST_REPORT.xlsx` | DRT-024, and DRT-021…DRT-033 (method names now read at 7151a19) | names exist at 7151a19 |
| `MASTER_REGRESSION_TEST_REPORT.xlsx` | RG-001 | FROM-CACHE (not executed in this run) |
| `Implementation_Backlog_D105.csv` | BL-00769 | EXCLUDED (DRM circumvention), Not scheduled |
| `STATUS_RECONCILIATION_D105.csv` | 154 rows; the new ones name "review 2" or the 7 R2-M1 formats | present |
| `SOURCE_REGISTRY_staging_D105.csv` | SRC-01076, SRC-01040, SRC-01050 | snapshot path; two hashes each |
| `tools/src_snapshots/libmagic_bbffb78/` | `sha256sum -c SHA256SUMS` | 363 files OK (362 Magdir files + COPYING) |
