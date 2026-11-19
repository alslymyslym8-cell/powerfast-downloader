# Phase 2 Dossier Review 2 — independent reviewer IR-05

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module); independent verification under Research_Standards §5, §6, §15 |
| Owner role | Independent reviewer IR-05 (fresh agent; wrote none of the dossiers under review and none of the corrections) |
| Date | 2026-11-18 |
| Status | Review record. It does not approve anything on the sponsor's behalf. D-088(7): the dossiers written today stay drafts until this re-check is acted on |
| Dossiers reviewed | **New (12):** AND-003 Download Navi, AND-004 Download Accelerator Plus (Android), AND-007 Loader Droid, AND-050 Xunlei Android, DSK-004 XDM, DSK-005 Motrix, DSK-006 Persepolis, DSK-007 uGet, DSK-009 EagleGet, ADJ-001 yt-dlp (+TEC-010), DSK-029 qBittorrent, DSK-221 Cat-Catch. **Re-check (8):** AND-001, AND-002, DSK-001, AND-006, DSK-003, DSK-002, AND-005, DSK-008 against IR-03 findings F-01…F-20 |
| Rules applied | Research_Standards §1, §2, §5, §6, §8, §10, §15, §24, §25; Decision_Log D-079 (evidence classes), D-082 (inadmissible repackaged APK; circumvention never a feature; documentation-only), D-084, D-085, D-086, D-087 (documentation-only may carry PARTIAL with A / E / D, never INSPECTED), D-088 |
| Inputs used | The 20 dossiers; `_Dossier_Template.md`; `Phase_2_Dossier_Review.md` (IR-03); `Decision_Log.md`; `07_FEASIBILITY/Circumvention_Exclusions.md`; `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv`, `Unverified_Findings.csv`; `/home/claude/out/baseline_master.csv` (file time 20:37); `/home/claude/research/*_merge_map.csv`; `SOURCE_REGISTRY_import.csv`. **Primary sources:** read-only shallow `git clone` of the eight open-source repositories into `/tmp/ir05_src/` (xdm 9cbbbb3 2026-11-17; Motrix `master` 7012040 and `main` 6ca7b0d; persepolis 109e952; uget2 6ee0ed2; yt-dlp 2d596f4; qBittorrent d9aae7f; cat-catch f86e980) plus the existing read-only Navi clone `/tmp/src/download-navi` (10c7f9e, the commit the dossier names); 14 WebFetch calls (1 rate-limited and repeated; budget 30) listed in §2 |
| Limits | Nothing was built, installed or run; repositories were read as text. The clones were taken on 2026-11-18, a few hours after the dossiers; each disagreement below was checked against the commit history to make sure the file already said the same thing before the dossier's read (dates given). "Confirmed" means the cited source says what the dossier says, not that the feature was tested. Standing disclosure (§15): all agents run on the same underlying model and the project controller writes their briefs |

## ملخص بالعربية

راجعتُ بصفتي مراجعاً مستقلاً (IR-05) ملفات التدقيق الاثني عشر المكتوبة اليوم، وأعدت فحص تصحيحات الملفات الثمانية السابقة. كل الملفات تحتوي أجزاء القالب كاملة (قائمة الفحص ذات 18 بنداً، جرد الشاشات، الأقسام الـ24، التعارضات، المجهولات، بيان التغطية، سجل المراجعة). تتبعتُ 125 ادعاءً إلى مصادرها الأولية — غالباً بقراءة الشيفرة نفسها بعد استنساخ المستودعات للقراءة فقط: فشل 8 وجاء 3 جزئياً. سبعة من الثمانية الفاشلة سببها أن الفرق قرأت الشيفرة عبر أداة جلب تلخّص النص ثم صنّفتها C أو A كأنها قراءة حرفية. أخطرها ملف XDM: له إصدار منشور 9.0.10 («الأحدث» منذ 12 نوفمبر) بينما يقول الملف إنه لا يوجد إصدار للنسخة 9؛ والمحرك xdm-core مرخّص الآن GPLv3 (و Apache-2.0 فقط حتى 9.0.9) بينما يقترح الملف دراسته كمحرك Apache-2.0؛ وملف README يحتوي فعلاً عبارة رفض DRM ويوتيوب، ووحدة أندرويد موجودة في المستودع. لذلك أوصي برفض ملف XDM وإعادة العمل عليه، وقبول الأحد عشر الباقية بشروط. تصحيحات الملفات الثمانية السابقة سليمة: 17 من 20 ملاحظة أُغلقت و3 أُغلقت جزئياً (صياغة لم تُحدَّث بعد قرارات المجلس D-082/D-086). التوصية: لا يُغلق باب المرحلة الثانية لقائمة المستوى الأول الآن.

## 1. Verdicts

### 1.1 New dossiers

| Dossier | Verdict | Claims checked / failed / partial | Main conditions |
|---|---|---|---|
| AND-003 Download Navi | **ACCEPTED WITH CONDITIONS** | 11 / 0 / 0 | F-Droid listing class A → E per D-079(4) or record why (N-13); assign Verifier (N-05) |
| AND-004 DAP (Android) | **ACCEPTED WITH CONDITIONS** (documentation-only) | 8 / 0 / 0 | Label "documentation-only" per D-086 and drop "Board to confirm" (N-06); Tier 1 file statement (N-16) |
| AND-007 Loader Droid | **ACCEPTED WITH CONDITIONS** (documentation-only) | 9 / 0 / 1 | As AND-004; LD-21 "ad space shows download info" not in S2 — cite S1 only or mark UNKNOWN |
| AND-050 Xunlei Android | **ACCEPTED WITH CONDITIONS** (documentation-only) | 10 / 1 / 0 | Current version V25.3.10 (2026-11-12), not V25.2.10 (N-04); label per D-086 (N-06) |
| DSK-004 XDM | **REJECTED — FURTHER WORK REQUIRED** | 12 / 4 / 0 | Re-read from a clone: release status, licence, README statements, Android module (N-01); class the HLS page hook and A-0342 (N-07) |
| DSK-005 Motrix | **ACCEPTED WITH CONDITIONS** | 11 / 1 / 0 | v2.4.3 is the published "Latest" release (17 Nov); §2, §3, §17, §20, C1 to be corrected (N-03) |
| DSK-006 Persepolis | **ACCEPTED WITH CONDITIONS** | 8 / 0 / 0 | Line 2 to PARTIAL or justify (N-11); assign Verifier |
| DSK-007 uGet | **ACCEPTED WITH CONDITIONS** | 9 / 0 / 0 | C2 can be closed: `COPYING` is LGPL-2.1 (N-17); assign Verifier |
| DSK-009 EagleGet | **ACCEPTED WITH CONDITIONS** (documentation-only) | 12 / 0 / 0 | Evidence-class rule says it is *not* documentation-only; D-087 rules that it is — re-label (N-06) |
| ADJ-001 yt-dlp | **ACCEPTED WITH CONDITIONS** | 11 / 1 / 1 | Withdraw conflict CY-2 and fix the Y3 range (N-09); extractor count task T-Y-01 stays |
| DSK-029 qBittorrent | **ACCEPTED WITH CONDITIONS** | 12 / 0 / 1 | Line 3 to PARTIAL; add the 6 libtorrent rows not listed, incl. the torrent directory-depth limit (N-10) |
| DSK-221 Cat-Catch | **ACCEPTED WITH CONDITIONS** | 12 / 1 / 0 | Withdraw conflict CK-1 — `manifest.json` reads 2.7.4 since 27 Oct (N-08); line 2 (N-11) |
| **Total (12)** | 1 rejected, 11 accepted with conditions (4 of them documentation-only) | **125 / 8 / 3** | Every dossier: Verifier "not yet assigned" (N-05) |

### 1.2 Re-check of the earlier eight (IR-03 F-01…F-20)

| Dossier | IR-03 verdict | Correction log present | Re-check result | Remaining |
|---|---|---|---|---|
| AND-001 ADM | ACCEPTED WITH CONDITIONS | Yes | F-01, F-09, F-12, F-18 closed | None. **Now ACCEPTED** |
| AND-002 1DM / 1DM+ | ACCEPTED WITH CONDITIONS | Yes | F-02, F-05, F-16 closed; F-04 partly | Banner still says admissibility is "for the Board and the sponsor"; D-082(1) has ruled the copy inadmissible (pointer only) — wording (N-14). Evidence stays provisional until DT-002 / genuine APK |
| DSK-001 IDM | ACCEPTED WITH CONDITIONS | Yes | F-03, F-07, F-10, F-14 closed | Trial-install decision (PM / sponsor) still open, as the dossier states |
| AND-006 FDM Android | ACCEPTED WITH CONDITIONS | Yes | F-01, F-03, F-13, F-15, F-18 closed | None. **Now ACCEPTED** |
| DSK-003 FDM desktop | REJECTED as full audit; re-class acceptable | Yes | F-08 closed in the dossier (conditions 1, 3–6) | Conditions 2 (gate lists it separately) and 7 (definition in template / Research_Standards) belong to other owners; D-082(3)/D-086 define the label in the Decision Log only (N-15). Full audit before Wave 1 closes if FDM desktop stays Tier 1 |
| DSK-002 JDownloader 2 | ACCEPTED WITH CONDITIONS | Yes | F-03, F-10, F-11, F-13 closed; F-06 closed in substance | Text still asks the Board to confirm; D-082(2), D-084, D-085 have ruled — cite them (N-14) |
| AND-005 Turbo DM | ACCEPTED WITH CONDITIONS | Yes | F-01, F-02 (187 / 42 / 12 recounted from `turbodm_merge_map.csv`), F-10, F-17 closed | None. **Now ACCEPTED** (short form) |
| DSK-008 aria2 | ACCEPTED WITH CONDITIONS | Yes | F-10, F-11, F-19 closed; ADR-003 correction routed | None. **Now ACCEPTED** (short form) |

Of the 20 IR-03 findings: **17 closed, 3 partly closed (F-04, F-06, F-08 — wording or other owners), 0 open.** F-20 (no independent re-check) is closed by this report. Verification method per finding is in §4.

## 2. Method

1. Each new dossier was read in full against the template: header line, evidence-class rule, sources, 18-line checklist, screen inventory, 24 sections, master cross-check, proposed rows, conflicts, unknowns, coverage, review record. All 12 carry every part (checked by script and by reading).
2. Each checklist status was judged against the dossier's own wording and the source. INSPECTED needs the area's contents read; a line whose text says contents, defaults or labels were not read is PARTIAL (the standard IR-03 applied).
3. Claims were traced to primary sources. For the eight open-source products the repositories were cloned read-only and the exact files the dossiers cite were read. Where a clone disagreed, `git log` was used to confirm the file already said so before the dossier's read on 2026-11-18.
4. WebFetch reads (14 calls, budget 30), all 2026-11-18: Motrix release v2.4.3 (2 calls, first rate-limited); F-Droid Download Navi; APKMirror DAP; ghacks Loader Droid; Xunlei privacy policy; Tencent YYB Xunlei; Softpedia EagleGet; qbittorrent.org news; AMO Cat-Catch API; XDM release v9.0.10; AlternativeTo EagleGet; en.wikipedia Download Accelerator Plus. Tags were also listed with `git ls-remote` (XDM, Motrix, Persepolis, yt-dlp).
5. Counts were recomputed from `baseline_master.csv`, `Tier1_Evidence_Verification.csv`, the merge maps and `SOURCE_REGISTRY_import.csv` (29 proposed SRC IDs looked up; all exist and match).
6. Evidence classes were compared with D-079 / D-086 / D-087 and across dossiers; circumvention items with `Circumvention_Exclusions.md` and D-082(2), D-084, D-085.

## 3. Cross-dossier results

### 3.1 Template conformance (new dossiers)

| Dossier | Form | Checklist 18 | Inventory | 24 sections | Master cross-check | Proposed rows | Conflicts / Unknowns / Coverage / Review | Coverage matches checklist |
|---|---|---|---|---|---|---|---|---|
| AND-003 | Full | Yes | 25 rows | Yes | 127 rows: 122 / 5 | 8 | Yes | 14 / 4 / 0 — yes |
| AND-004 | Doc-only | Yes | 8 rows | Yes | 78 rows: 24 + 7 + 47 | 0 | Yes | 0 / 8 / 10 — yes |
| AND-007 | Doc-only | Yes | 9 rows | Yes | 34 rows: 30 / 4 | 0 | Yes | 0 / 8 / 10 — yes |
| AND-050 | Doc-only | Yes | 10 rows | Yes | 11 rows: 4 / 7 | 5 | Yes | 0 / 5 / 13 — yes |
| DSK-004 | Full | Yes | 22 rows | Yes | 56 rows: 38 / 18 | 8 + 16 widenings | Yes | 4 / 13 / 1 — yes |
| DSK-005 | Full | Yes | 26 rows | Yes | 33 rows: 32 / 1 | 10 + 15 widenings | Yes | 3 / 15 / 0 — yes |
| DSK-006 | Full | Yes | 26 rows | Yes | 33 rows: 29 / 4 | 6 + 13 widenings | Yes | 5 / 11 / 2 — yes |
| DSK-007 | Full | Yes | 14 rows | Yes | 41 rows: 21 / 20 | 4 + 11 widenings | Yes | 2 / 13 / 3 — yes |
| DSK-009 | Short (doc-only by D-087) | Yes | 14 rows | Yes | 52 rows: 49 / 3 | 0 + 3 widenings | Yes | 0 / 9 / 9 — yes |
| ADJ-001 | Full | Yes | 22 option surfaces | Yes | 102 rows: 91 / 5 / 6 | 10 | Yes | 5 / 12 / 1 — yes |
| DSK-029 | Full | Yes | 20 rows | Yes | 97 rows: 86 / 7 / 4 | 15 + 4 widenings | Yes | 4 / 14 / 0 — yes |
| DSK-221 | Full | Yes | 25 rows | Yes | 0 rows (14 widenings) | 9 | Yes | 3 / 14 / 1 — yes |

Master counts in the new dossiers were taken on the 18:27 / 19:27 rebuild; the 20:37 rebuild applied D-088(3) `found_in` additions (e.g. Download Navi 135, XDM 81, yt-dlp 112 rows now). This is expected drift, not an error (N-18). The proposed SRC IDs (S-labels mapped to SRC-00049, -00027, -00287…-00289, -00251, -00562, -00130, -00589, -00095, -00493, -00399, -00479, -00299, -00386, -00490, -00669, -00093, -00411, -00412, -00415, -00395, -00661, -00396, -00239, -00257, -00590, -00245, -00443) all exist in the import registry with matching URLs. Unconfirmed master citations are listed in every dossier and appear in `Unverified_Findings.csv` (XDM 22, uGet 21, yt-dlp 14 lines), as D-087 requires.

### 3.2 Evidence-class consistency (D-079, D-086, D-087)

| # | Kind of evidence | Use in the new dossiers | Result |
|---|---|---|---|
| EC-1 | Readable source of an open-source project | C in AND-003, DSK-004…007, ADJ-001, DSK-029, DSK-221 | Consistent with D-079(1). **But** in DSK-004, DSK-005, DSK-006, DSK-221, ADJ-001 and DSK-029 the "source" was read through WebFetch, whose helper model summarises; 7 of the 8 failed claims trace to this (N-02) |
| EC-2 | Vendor README / docs / changelogs / privacy policy | A everywhere | Consistent with D-079(4) |
| EC-3 | Store listings | E in AND-004, AND-007, AND-050, DSK-221 (AMO) | Consistent — except AND-003, which classes the F-Droid listing A for version, date and licence (N-13) |
| EC-4 | APK mirror metadata (APKMirror version list, permission summary) | D Medium (AND-004) | Acceptable under D-087 |
| EC-5 | Third-party reviews and directories | D (AND-007, DSK-009; Wikipedia D in AND-050, ADJ-001, DSK-029) | Consistent with D-087 |
| EC-6 | Team reports not re-read | Import's provisional class (D / E), flagged "not re-read" | Consistent |
| EC-7 | Not found in any source read | F / UNKNOWN with a task | Consistent with §1 rule 4 |
| EC-8 | Documentation-only lines | AND-004, AND-007, AND-050: PARTIAL with E / D / A, never INSPECTED | Consistent with D-086 / D-087; labels not yet updated (N-06) |

No dossier uses B. No dossier presents E or F as verified.

### 3.3 Circumvention (§8, D-082(2), D-084, D-085)

| Dossier | Result |
|---|---|
| ADJ-001 | **PASS.** Impersonation, `--xff`, geo-verification proxy, EJS / JS runtimes, PO tokens and DRM are "restricted or infeasible", competitor facts only; cookies-from-browser (b) with boundary; throttle detection and generic `hls_key` held (c); player-client selection left unclassed and sent to Team P. A model treatment |
| DSK-221 | **PASS.** Deep-search key harvesting proposed (a); cache capture, recordings, UMP capture, manifest hooking, one-time URLs, image-wrapper stripping referred (c); AES-128 with playlist key (b) within B-0357 |
| DSK-029 | **PASS.** Nothing circumventing found; anonymous mode correctly treated as privacy; 5.3.0 X-Forwarded-For bypass recorded as a fixed vulnerability (verified on the news page) |
| DSK-004 | **CONDITIONAL.** (1) Torrent client-identity choice (`torrentClient`, peer-ID prefix and user agent) is rejected only as "low value"; A-0342 is class (a) EXCLUDED in `Circumvention_Exclusions.md` and must be named so. (2) N8 "HLS playlist capture by an injected page hook" is proposed as a new row and as worth adopting without a class; the source (`hls-hook.js` header comment) says it exists because "some CDNs sign a playlist link for a single request" — the same question DSK-221 refers to Team P as class (c) (one-time URLs). Same mechanism, two treatments (N-07) |
| DSK-005 | PASS. UA presets of other clients (Transmission, "du") fit A-0271 class (b) |
| DSK-006, DSK-007, DSK-009, AND-003, AND-004, AND-007, AND-050 | PASS. EagleGet's antivirus hook and AND-050's resource search are facts only; AND-050 risk-control scanning recorded and not researched (§25) |

### 3.4 Payment and security scope

No payment research in any dossier: §19 records prices, editions and licences as facts and states the exclusion (D-040). Security sections stay within the six §24 items; facts beyond them (CVE fixes in yt-dlp and qBittorrent notes, antivirus hooks, Mark-of-the-Web, bundled installers, risk-control scanning) are recorded as facts and marked "not researched (§25)". AND-003's archive-extraction observation (no `..` check, `ArchiveExtractor.java` line 172–180 confirmed) is correctly framed as a §24 design lesson, not an exploitability finding. **PASS** for all 12.

## 4. Re-check of IR-03 findings F-01…F-20

| # | What was asked | What I checked | Result |
|---|---|---|---|
| F-01 | One class scheme (now D-079) across dossiers | AND-006: 0 remaining "C" cells, 0 "Officially documented, not independently verified"; AND-005: no C for static reading; DSK-003: desktop QML D Low, line 27; Play listings E in AND-001 / AND-002; Tier1 CSV FDM Android D 334 / E 3 | **Closed** |
| F-02 | Merge counts | `turbodm_merge_map.csv` 187 / 42 / 12 (later than IR-03's 190 / 39 / 12 because merge review 2 ran at 18:27 — dossier explains); `onedm_merge_map.csv` 578 / 778 / 13 | **Closed** |
| F-03 | Tier 1 sections | DSK-001 228 / 23 / 7, A 241 / E 10 / F 7 — matches CSV exactly; DSK-003 37 / 11 / 1; DSK-002 C 118 / A 31 / D 17 / E 2 / F 7; AND-006, AND-005, DSK-008 sections present | **Closed** |
| F-04 | Ruling on the repackaged 1DM+ copy | D-079(5) labels applied (banner, all rows D Low, 759 R2 rows held); D-082(1) has since ruled the copy inadmissible except as a pointer, but the banner still says admissibility "is for the Board and the sponsor" | **Partly closed** (wording, N-14) |
| F-05 | AND-002 lines 3, 13 → PARTIAL; provisional marking | Lines 31, 41 PARTIAL; coverage 12 / 6 / 0 with provisional lines named | **Closed** |
| F-06 | JD circumvention items | All named rows marked "restricted or infeasible", competitor facts only; text still "the Board is asked to confirm" | **Closed in substance**; cite D-082(2), D-084, D-085 (N-14) |
| F-07 | IDM memory values | No recollection values left (line 47, U1); F used only for UNKNOWN items with tasks | **Closed** |
| F-08 | DSK-003 re-class | Banner, status, coverage "0 INSPECTED by design", line 5 NOT INVESTIGATED (line 57) | **Closed in dossier**; conditions 2 and 7 with other owners (N-15) — **partly closed** overall |
| F-09 | ADM 14.0.44 unconfirmed | C8, Limits line 10, inventory row 84 | **Closed** |
| F-10 | Over-stated INSPECTED lines | DSK-001 line 13 PARTIAL; DSK-002 line 14 PARTIAL; AND-005 line 3 PARTIAL; DSK-008 line 4 NOT INVESTIGATED | **Closed** |
| F-11 | Per-row class JD / aria2 | JD per-row from Tier1 CSV; aria2 import class D 155 / E 4 with task T-D8-05 | **Closed** |
| F-12 | ADM U8 / C1 device-test links | U8 NOT INVESTIGATED, "no request raised", payment out of scope | **Closed** |
| F-13 | SRC IDs | Proposed SRC lines in all five; spot-checked IDs exist | **Closed** |
| F-14 | IDM 8 / 32 attribution | Inventory row 59 now cites I-005 sources | **Closed** |
| F-15 | AND-006 T-A6-01 / -06 | Both DEFERRED (lines 641, 646) | **Closed** |
| F-16 | AND-002 AES-128 sentence | Line 330 states decryption with an authorised key, not DRM | **Closed** |
| F-17 | AND-005 185 / 56 vs 176 / 65 | Conflict C9 records both; per-row follows S2 | **Closed** |
| F-18 | Wording fixes | AND-006 vocabulary fixed; DT-004 pointers current; AND-001 "contains" method stated (line 134) | **Closed** |
| F-19 | DSK-008 "80 rows" | Reworded; 81 on the 18:27 master | **Closed** |
| F-20 | Independent re-check of corrections | This report (different agent from the correction authors) | **Closed** |

## 5. Per-dossier review

Checklist tables list only the lines where I differ or where the evidence needed a note; every other line is **Agree**. Claim results: CONFIRMED / PARTIAL / FAILED.

### 5.1 AND-003 — Download Navi (full form, historical)

**Checklist.** All 18 lines Agree. Lines 3, 7, 9 rest on code read in full (absence in line 9 is shown in menus, strings and preference files, not inferred from documentation). Line 18 PARTIAL is right (CONTRIBUTING.md unread).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Add dialog rejects non-HTTP; "TODO: change after add FTP support" at `AddDownloadViewModel` line 260 | Clone 10c7f9e, lines 259–261 | CONFIRMED |
| 2 | Defaults: max active 3, retries 5 | `SettingsRepositoryImpl` lines 83–84 | CONFIRMED |
| 3 | Timeout 20 s | `HttpConnection.DEFAULT_TIMEOUT = 20 * SECOND_IN_MILLIS` | CONFIRMED |
| 4 | `Accept-Encoding: identity`; WebView cookies sent | `HttpConnection` lines 116–124 | CONFIRMED |
| 5 | minSdk 19, targetSdk 33, versionCode 15, versionName 1.6.2 | `app/build.gradle` | CONFIRMED |
| 6 | 264 / 264 Arabic strings; 27 locales | strings.xml counts; 26 language folders + default | CONFIRMED |
| 7 | 999 pathPattern lines in the manifest | grep count 999 | CONFIRMED |
| 8 | `allowBackup`, `fullBackupContent`, `usesCleartextTraffic` true | Manifest lines 35–38 | CONFIRMED |
| 9 | NEWS: 14 versions 1.0 (2019-04-14) → 1.6.2 (2022-03-15); RAR removed; Android 12 battery note in 1.6.1 | `NEWS.md` | CONFIRMED |
| 10 | Archive entry name joined to output path; no `..` / canonical check | `ArchiveExtractor.java` lines 172–180 (`entry.getName()` → `fs.createFile`) | CONFIRMED (dossier's Medium confidence is right; SAF path not read) |
| 11 | F-Droid: GPL-3.0-or-later, Yaroslav Pronin, 1.6.2 added 19 Mar 2022; 1.4, 1.5 listed | WebFetch SRC-00251 | CONFIRMED |

Proposed rows P-NAV-1…8 are sensible and checked against the master (P-NAV-4 overlap flagged). Small point: §14 says the buffer size was "not recorded" — it is 8,192 bytes (`PieceThreadImpl` line 81).

### 5.2 AND-004 — Download Accelerator Plus, Android (documentation-only)

**Checklist.** All Agree under D-086 / D-087 (line 17 PARTIAL class D from APKMirror is allowed by D-087). Header still says "Board to confirm the label" (N-06). No Tier 1 file statement (N-16).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 10 builds 20190824 → 20211021 (uploaded 2021-10-26) | WebFetch APKMirror | CONFIRMED |
| 2 | Support address support@rubycell.com; no SpeedBit mention | Same | CONFIRMED |
| 3 | QR scan; refresh dead links; buffer-size optimisation | Same | CONFIRMED |
| 4 | Premium: private mode (passcode, hidden files, encryption), schedule | Same | CONFIRMED |
| 5 | Wikipedia: stable 2013-10-29; Windows and Mac OS X; no Android, no Rubycell | WebFetch en.wikipedia | CONFIRMED |
| 6 | 78 master rows cite DAP | baseline recount: 78 | CONFIRMED |
| 7 | Split 24 Android-labelled / 7 plain / 47 desktop | Recount: 22 + 1 + 1 Android, 7 plain, 47 now "DAP (desktop)" (relabel applied after the dossier, D-086) | CONFIRMED |
| 8 | Class tally D 2 / E 15 / F 1 (17 rows, one dual) | Dossier table recount | CONFIRMED |

The "one product or two" analysis is well evidenced and matches D-086's ruling.

### 5.3 AND-007 — Loader Droid (documentation-only)

**Checklist.** All Agree under D-087 (PARTIAL lines rest on ghacks / AlternativeTo, class D). Limits text asks the Board which label applies; D-086 / D-087 have answered (N-06).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Three parts per file (LD-01) | WebFetch ghacks SRC-00589 | CONFIRMED |
| 2 | Companion "LD Ultimate Link Interceptor" (LD-05) | Same | CONFIRMED |
| 3 | HTML pages blocked by default; special page mode (LD-14) | Same | CONFIRMED |
| 4 | Wi-Fi only by default; mobile and roaming optional (LD-08) | Same | CONFIRMED |
| 5 | Time-window scheduling; speed limit; media rescan; completion sound | Same | CONFIRMED |
| 6 | Readme tutorial pages (LD-20) | Same | CONFIRMED |
| 7 | LD-21 "licence key removes ads; ad space shows download info" (S1, S2) | ghacks says a pro version removes ads; no licence key, no ad-space statement | PARTIAL — cite S1 only (not re-read here) or mark the second half UNKNOWN |
| 8 | 34 master rows cite Loader Droid | Recount 34 | CONFIRMED |
| 9 | Class tally D 19 / E 11 / F 1 | Dossier recount | CONFIRMED |

### 5.4 AND-050 — Xunlei Android (documentation-only)

**Checklist.** All Agree. Line 16 PARTIAL from the vendor privacy policy (A) is proper use of documentation-only (D-086).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Policy "迅雷基本功能隐私政策", updated 2026-10-28, effective 2026-11-04 | WebFetch i.xunlei.com | CONFIRMED |
| 2 | Clipboard read "每分钟不会超过10次" (XL-10) | Same | CONFIRMED |
| 3 | AES for sensitive data; storage in mainland China | Same | CONFIRMED |
| 4 | Ad / analytics SDKs 穿山甲, 巨量引擎, 广点通 / 优量汇, 腾讯广告 | Same (IP collection frequencies quoted) | CONFIRMED |
| 5 | Album backup Wi-Fi only by default; fingerprint unlock (Android) | Same | CONFIRMED |
| 6 | YYB: 2.6亿 downloads, 4.7, developer 深圳市迅雷网络技术有限公司 | WebFetch YYB | CONFIRMED |
| 7 | 10T–30T member cloud; cloud (offline) download | Same | CONFIRMED |
| 8 | "无广告" badge vs ad SDKs (C2) | Same; badge present | CONFIRMED |
| 9 | **Current version V25.2.10 (25.2.10.195), 2026-08-28** | YYB today: **V25.3.10 (25.3.10.294), updated 2026-11-12** — a date before the dossier's read | **FAILED** (N-04) |
| 10 | 11 master rows; 7 desktop-only | Consistent with D-088(4) relabel of 7 rows to "Xunlei (desktop)" | CONFIRMED |

### 5.5 DSK-004 — XDM (full form) — REJECTED, further work required

**Checklist.** Statuses are honest for what was read; line 2 PARTIAL and line 9 NOT INVESTIGATED are correct. But the reading itself is unreliable (N-01, N-02): the tree was truncated, files came through a summariser, and four identity-level facts are wrong.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | AppConfig defaults: parallel 3, segments 8, retries 5, speed limit 100, proxy port 8080, keep awake true, min video 1024 KB, ignore cert errors false, batch-as-one browser true / clipboard false | Clone 9cbbbb3 `AppConfig.kt` lines 369–461 | CONFIRMED |
| 2 | Proxy password never saved | Line 212 "29 is unused: the proxy password is never saved" | CONFIRMED |
| 3 | DHT true; encryption 0–2 (default 0) | Lines 491–493 | CONFIRMED |
| 4 | 7 settings pages | `SettingsWindow.kt` lines 69–75 | CONFIRMED |
| 5 | Extension 3.6, Chrome 103+, `open-bulk` Alt+Shift+D | `chrome-extension/manifest.json` | CONFIRMED |
| 6 | `MIN_XDM_VERSION` 9.0.9; `downloads.onDeterminingFilename` hand-off | `app.js` line 34; `request-watcher.js` comments | CONFIRMED |
| 7 | Local port 8597 | README line 146 | CONFIRMED |
| 8 | Row menu items incl. Retry failed, Copy URL, Change folder | `DownloadRowMenu.kt` CTX_* constants | CONFIRMED |
| 9 | **"XDM 9 has no published release; latest published build 7.2.11"** (§3, §17, Limits) | Release **v9.0.10 published 12 Nov, marked "Latest"** (WebFetch); tags v9.0.9, v9.0.10 (`git ls-remote`) | **FAILED** |
| 10 | **README: `xdm-core` Apache-2.0 "(no version limit)"; app GPL-3.0** (§19, C1, §24 "could be studied as a reference engine … Apache-2.0") | README lines 215–230 (commit 2026-11-17): `xdm-core`, shared modules and Android app are **GPL v3** with the additional terms in `xdm-android/NOTICE`; Apache-2.0 only for `xdm-core` **up to 9.0.9**; root `LICENSE` is GPL v3 | **FAILED** |
| 11 | **Today's README has no YouTube / DRM statement** (C4, B-0425 not confirmed) | README lines 246–247: "XDM does not support downloading from YouTube"; "does not support DRM-protected content and does not circumvent DRM" | **FAILED** |
| 12 | **Android module not mentioned in README; not seen** (C2, X-0025 not confirmed, §2) | Root folder `xdm-android/` exists; README lines 220–225 describe the Android app, F-Droid build and GitHub APKs | **FAILED** |

The rejection is for these errors in sections 2, 3, 19, 24 and three conflicts, which drive two master rows (X-0025, B-0425) and a licence-based reuse suggestion. Research_Standards §10 ("a source that does not support its claim"). The rest of the work (AppConfig, row menu, extension) is good and can be kept. Required: re-read from a clone (README, LICENSE / LICENSES / NOTICE, `xdm-core`, `xdm-android`, releases), redo §2, §3, §17, §19, §24, C1, C2, C4, C5, re-test X-0025 and B-0425, and settle N-07.

### 5.6 DSK-005 — Motrix (full form)

**Checklist.** All Agree; line 17 PARTIAL is right, but its content is wrong (claim 11).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | v1 `max-concurrent-downloads` 5; `rpc-secret` empty | `master` `ConfigManager.js` lines 69, 78 | CONFIRMED |
| 2 | `follow-metalink` true, `enable-dht6` true, DHT port 26701, BT port 21301, `continue`, auto-renaming | Lines 54–68 | CONFIRMED |
| 3 | Keep seeding sets ratio 0 / 525,600 min; off restores 1 / 60 | `Basic.vue` lines 547–548 | CONFIRMED |
| 4 | Random port ranges BT 20000–24999, DHT 25000–29999 | `Advanced.vue` lines 661–665 | CONFIRMED |
| 5 | UA presets incl. Transmission and "du" | `src/shared/ua.js` | CONFIRMED |
| 6 | README "Up to 10 concurrent", "64 threads", 1.8.0 bundle-ID note | `master` README lines 60, 129–130 | CONFIRMED |
| 7 | v1 Lab page exists (not read) | `Lab.vue` present | CONFIRMED |
| 8 | v2 QuickJS sandbox, hooks `beforeCreate` / `beforeFinalize` / `afterComplete` / `onError`, signed `.moext`, three official plugins | `main` README lines 74, 93, 120–122 | CONFIRMED |
| 9 | v2 README languages "Simplified Chinese and English" (C2) | README line 80 | CONFIRMED |
| 10 | v2 README names release 2.4.3 | README lines 22–27 | CONFIRMED |
| 11 | **Newest published v2 is v2.0.0-beta.52 pre-release; "v2 is beta only"; "v2 unreleased"** (§3, §17, §20, C1) | Release **v2.4.3 published 17 Nov, "Latest", not pre-release** (WebFetch); tags v2.1.1 … v2.4.3; `docs/release-notes/2.4.3.md` | **FAILED** (N-03) |

Proposed rows N1–N10 are sensible; N3 / N8 / N10 are good §24-adjacent practices recorded without security research.

### 5.7 DSK-006 — Persepolis (full form)

**Checklist.** Line 2 INSPECTED although "visible labels not read" and defaults are in `returnDefaultSettings()` (not read) — by the IR-03 standard (and DSK-004 line 2) this is PARTIAL (N-11). Others Agree.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Connections 1–64, default 64 | `addlink_ui.py` lines 323–326; `useful_tools.py` line 250 `'connections': 64` | CONFIRMED |
| 2 | HTTPS proxy radio hidden "until https support" | `addlink_ui.py` lines 190–194 | CONFIRMED |
| 3 | Queue speed dial 0–10 | `mainwindow_ui.py` line 341 | CONFIRMED |
| 4 | "Download bottom of the list first"; "Keep System Awake!" | Lines 739, 744 | CONFIRMED |
| 5 | Video Finder "Start Mixing" | Line 751 | CONFIRMED |
| 6 | 18 locales | 18 translation files | CONFIRMED |
| 7 | Latest 5.2.0 | Tags: 5.2.0 newest | CONFIRMED |
| 8 | Proposed SRC-00386 is the same `setting.py` | Registry row | CONFIRMED |

Minor: "No commits since 2025-10-09" — `master` HEAD is 2025-08-11; the later push date (W1-0013) is probably another branch (`test`). Word it as "last push" not "commits".

### 5.8 DSK-007 — uGet (full form, historical)

**Checklist.** All Agree; lines 15, 17, 18 NOT INVESTIGATED with the blockage stated.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Schedule states Turn off / Upload only (reserved) / Limited speed / Normal | `UgtkSetting.h` lines 56–61 | CONFIRMED |
| 2 | 7 × 24 weekly grid | Line 202 `// [7][24] 1 week, 7 days, 24 hours` | CONFIRMED |
| 3 | `start_in_offline_mode`, `offline_mode`, `apply_recent` | Lines 168, 171, 255 | CONFIRMED |
| 4 | Plug-in matching order; aria2 token | Lines 213, 225 | CONFIRMED |
| 5 | Completion `command` and `on_error` | Lines 242–243 | CONFIRMED |
| 6 | Menus: HTML import, Export to text, Save category as, Offline Mode, Hibernate | `UgtkMenubar-ui.c` lines 130–249 | CONFIRMED |
| 7 | MEGA, RSS and YouTube modules exist | `uget/UgetPluginMega.c`, `UgetRss.c`, `UgetMedia-youtube.c` | CONFIRMED |
| 8 | Licence LGPL-2.1 likely (C2) | `COPYING` header: GNU LGPL 2.1 | CONFIRMED — C2 can close (N-17) |
| 9 | 21 confirmed rows listed | Dossier recount 21 | CONFIRMED |

### 5.9 DSK-009 — EagleGet (documentation-only by D-087)

**Checklist.** All Agree as a documentation-only dossier (D-087 allows PARTIAL on class D). The evidence-class paragraph says it is **not** a documentation-only dossier; D-087 rules the opposite (N-06).

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Protocols HTTP, HTTPS, FTP, MMS, RTSP | WebFetch Softpedia SRC-00669 | CONFIRMED |
| 2 | MD5 / SHA1 verification | Same | CONFIRMED |
| 3 | 1.1 GB: 6:18 vs Firefox 20:55, Chrome 27:23 | Same | CONFIRMED (correctly not adopted as a benchmark, §9c) |
| 4 | Scheduler: fixed time, once or weekdays, time limit | Same | CONFIRMED |
| 5 | Export as EagleGet database or plain text | Same | CONFIRMED |
| 6 | Video sniffer failed in Softpedia's test; disable pre-downloads; silent mode | Same | CONFIRMED |
| 7 | No version or review date on the page | Same | CONFIRMED |
| 8 | AlternativeTo: Discontinued; installer may contain iNewTab | WebFetch SRC-00093 | CONFIRMED |
| 9 | User reports: Luminati bundled (disclosed), 50–60 % CPU | Same | CONFIRMED |
| 10 | "HTTP and SOCKET proxy"; TaskMonitor; up to 20 languages | Same | CONFIRMED |
| 11 | Page updated 14 Mar 2024; developer in China | Same | CONFIRMED |
| 12 | SRC-00669 registered with the wrong source type | Registry: "APK mirror or download portal listing" | CONFIRMED (dossier's correction proposal is right) |

The C-0483 wording challenge ("hidden ad fraud" unsupported) is well founded on the sources read.

### 5.10 ADJ-001 — yt-dlp (full form)

**Checklist.** All Agree. Line 4 NOT INVESTIGATED "not applicable" follows the DSK-008 handling. Lines 1–2 INSPECTED for a CLI (option groups as "screens") is reasonable.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Python 3.11+ | README line 2316 and dependencies | CONFIRMED |
| 2 | `player_client` default `tv_samsung,visionos,web`; some clients need `po_token` | README line 1862 | CONFIRMED |
| 3 | `--retries` default 10; `--concurrent-fragments` default 1 | README lines 556–565 | CONFIRMED |
| 4 | Licence: Unlicense; PyInstaller executables GPLv3+; git / sdist / wheel only Unlicense | README lines 141–149 | CONFIRMED |
| 5 | CVE-2026-50574 removed aria2c HLS / DASH; CVE-2026-50019, -50023, -55404 | `Changelog.md` lines 169, 266–270 | CONFIRMED |
| 6 | `report_drm` → "This video is DRM protected" as expected error | `extractor/common.py` lines 1224–1227 | CONFIRMED |
| 7 | Releases 2026.10.26 and 2026.10.21 | Tags | CONFIRMED |
| 8 | yt-dlp-ejs Unlicense bundling MIT / ISC | README line 213 | CONFIRMED |
| 9 | About 135 extractors "Currently broken" (estimate) | 136 in `supportedsites.md` | CONFIRMED |
| 10 | About 1,300 entries (estimate, CY-1) | 1,734 list lines | PARTIAL — the dossier labels it an unreliable tool estimate and opens T-Y-01, which is the right handling |
| 11 | **CY-2: `Changelog.md` newest heading 2026.08.19 in the first 100,000 characters; changelog may lag the releases page** | `Changelog.md` has `### 2026.10.26` at line 7 since commit f264a6c (26 Oct); the first 100,000 characters run 2026.10.26 → 2025.12.08 | **FAILED** — the conflict is an artefact of the reading tool (N-09); the "2025.11.12 … 2026.08.19" range for Y3 is also wrong |

The §8 circumvention table is the best in the set and should be the pattern for the others.

### 5.11 DSK-029 — qBittorrent (full form)

**Checklist.** Line 3 INSPECTED claims "every Advanced row label read from source — 34 rows in the qBittorrent section and 51 in the libtorrent section". The qBittorrent section has 34 (confirmed); the libtorrent section has **57** row IDs, including `LOAD_TORRENT_MAX_DIRECTORY_DEPTH` (added 9 Nov, before the read) and the two I2P length-variance rows, which the inventory does not list → line 3 PARTIAL (N-10). Others Agree.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | 5.3.0, 19 Oct 2026; libtorrent 1.2.20 / 2.1.2; Qt 6.11.2 | WebFetch qbittorrent.org/news | CONFIRMED |
| 2 | 5.3.0: X-Forwarded-For auth bypass fixed; SMTP injection fixed; Sec-Fetch-Site | Same | CONFIRMED |
| 3 | 5.3.0: Clone Rule, Ignore dotfiles, IP-range ban, STUN, match-all share limits, multiple recipients | Same | CONFIRMED |
| 4 | Heavy-seeder read-performance warning for lt 2.1.x | Same | CONFIRMED |
| 5 | Licence text (source GPLv2+, binaries GPLv3+, OpenSSL exception) | Clone `COPYING` | CONFIRMED |
| 6 | Advanced rows: reannounce on IP / port change, SSRF mitigation, MOTW / quarantine, Ignore SSL errors | `advancedsettings.cpp` lines 325, 363, 379, 382 | CONFIRMED |
| 7 | Bdecode limits; hashing threads; STUN server; resume-data storage type; RAM limit (lt 2, not Linux / macOS) | Lines 238–255, 413, 535–548 and `#if` at the enum | CONFIRMED |
| 8 | qBittorrent section 34 rows | Enum count 34 | CONFIRMED |
| 9 | libtorrent section 51 rows, all listed | Enum count 57; 3 rows absent from the inventory | PARTIAL (N-10) |
| 10 | No "Enable OS cache" row in source (CQ-3) | Not present | CONFIRMED |
| 11 | A-0300 / A-0330 Wikipedia only → D; A-0311 / A-0312 F | Dossier rows; Wikipedia not re-read | CONFIRMED as recorded |
| 12 | Class tally A 84 / C 9 / D 2 / F 2 | Dossier recount | CONFIRMED |

P-DSK029-02 (malformed-torrent limits) should add the directory-depth limit found above.

### 5.12 DSK-221 — Cat-Catch (full form)

**Checklist.** Line 2 INSPECTED with defaults (`options.js`) and labels (`i18n.js`) unread → PARTIAL by the same standard (N-11). Others Agree.

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Permissions tabs, webRequest, downloads, storage, webNavigation, alarms, declarativeNetRequest, scripting, sidePanel, contextMenus; Chrome 93+ | Clone `manifest.json` | CONFIRMED |
| 2 | Eight keyboard commands | 8 + `_execute_action` | CONFIRMED |
| 3 | `search.js` hooks atob, JSON.parse, TextDecoder, DataView, Array slice / join; `catCatchAddKey` | Clone counts (8, 4, 5, 13, 4 / 3, 27) | CONFIRMED |
| 4 | UMP capture cap 4 GB | `ump.js` line 18 | CONFIRMED |
| 5 | 18 settings sections | 18 `optionsTitle` headings in `options.html` | CONFIRMED |
| 6 | Only AES-128-CBC; SAMPLE-AES-CTR not supported | `js/m3u8.js` line 792 check | CONFIRMED |
| 7 | AMO 2.7.4; 16,797 daily users; 4.64 from 69; GPL-3.0-only; author 笨猫猫; updated 2026-10-26 | WebFetch AMO API | CONFIRMED |
| 8 | CHANGELOG newest 2.7.4 | `CHANGELOG.md` line 3 | CONFIRMED |
| 9 | Zero master rows cited Cat-Catch | True at the dossier's time; D-088(3) has since added it to 14 rows | CONFIRMED |
| 10 | No DRM statement documented (T-K-04) | Recorded as UNKNOWN with a task | CONFIRMED as recorded |
| 11 | Circumvention classes (a) / (c) / (b) | `Circumvention_Exclusions.md`; consistent | CONFIRMED |
| 12 | **CK-1: `manifest.json` on master still reads 2.7.2** | `manifest.json` reads **2.7.4 since commit 7a05f7a (27 Oct)**; unchanged by later commits | **FAILED** (N-08) |

## 6. Findings

| # | Severity | Dossier(s) | Finding | Evidence | Required action |
|---|---|---|---|---|---|
| N-01 | **High** | DSK-004 | Four identity-level facts are contradicted by the repository as it stood before the dossier's read: XDM 9.0.10 is a published "Latest" release (not "no release; latest 7.2.11"); `xdm-core` is GPL v3 with Apache-2.0 only up to 9.0.9 (not Apache-2.0 without limit — and §24 proposes studying it as an Apache engine); README states no YouTube and no DRM support (dossier says absent, B-0425 left unconfirmed); `xdm-android/` exists and README describes it (dossier says unknown, X-0025 left unconfirmed) | §5.5 claims 9–12; README lines 215–247; release page | Rework from a clone; correct §2, §3, §17, §19, §24, C1, C2, C4, C5; re-test X-0025, B-0425 |
| N-02 | **High** | DSK-004, DSK-005, DSK-221, ADJ-001, DSK-029 (method also in DSK-006) | Source and repository pages were read through WebFetch, whose helper model summarises and truncates, then recorded as class C / A verbatim evidence. 7 of the 8 failed claims and the qBittorrent omission trace to this. A read-only `git clone` worked in this session for every repository | §5.5, 5.6, 5.10, 5.11, 5.12 | Board / PM rule: for full-form open-source dossiers, class C needs the file read verbatim (clone or raw file with no summariser); summarised reads count as D until re-read. Re-read the cited files for the five dossiers |
| N-03 | Medium | DSK-005 | v2.4.3 is the published "Latest" release (17 Nov); the dossier says the newest v2 is beta.52 and that v2 is beta only / unreleased; it saw "2.4.3" in the README but resolved C1 as UNKNOWN | §5.6 claim 11 | Correct §2, §3, §17, §20, C1; close T-D5-01 |
| N-04 | Medium | AND-050 | YYB lists V25.3.10 (25.3.10.294), updated 2026-11-12; the dossier records V25.2.10, 2026-08-28 | §5.4 claim 9 | Correct §3 and header summary; note the read time |
| N-05 | Medium | All 12 | Verifier "not yet assigned" in every new dossier; the Phase 2 exit gate needs each dossier "verified, cross-reviewed and accepted" (Research_Standards §27) | Header lines | Assign the team Verifiers (Team B / K / C) before the gate |
| N-06 | Medium | AND-004, AND-007, AND-050, DSK-009 | Labels lag the Board rulings: AND-004 / AND-050 say "Board to confirm the label"; AND-007 asks which label applies; DSK-009 says it is **not** a documentation-only dossier, while D-087 rules that it is | Headers, Limits, evidence-class rule | Label each "documentation-only dossier (D-086 / D-087)"; keep them out of audited counts |
| N-07 | Medium | DSK-004 (vs DSK-221) | (1) Peer-ID / client-identity choice rejected as "low value"; A-0342 is class (a) EXCLUDED — say "restricted or infeasible". (2) N8 "HLS playlist capture by an injected page hook" is proposed and "worth adopting" with no class; `hls-hook.js` exists to read playlists that CDNs sign "for a single request" — DSK-221 refers the same mechanism (one-time URLs, manifest hooking) to Team P as class (c) | `Circumvention_Exclusions.md` row A-0342; `hls-hook.js` header; DSK-221 §8 | Class N8 (c) pending Team P, or record why observing the player's own response is (b); fix §23 wording |
| N-08 | Low | DSK-221 | Conflict CK-1 is spurious: `manifest.json` reads 2.7.4 since 27 Oct | §5.12 claim 12 | Withdraw CK-1; keep the registry update |
| N-09 | Low | ADJ-001 | Conflict CY-2 is spurious: `Changelog.md` starts with 2026.10.26; Y3 range misstated | §5.10 claim 11 | Withdraw CY-2; correct the Y3 range and line 15 / 17 wording; T-Y-02 reduces to older history |
| N-10 | Low | DSK-029 | Line 3 INSPECTED with "every Advanced row" — 57 libtorrent row IDs in source, 51 counted, 3 not listed (max directory depth, I2P length variance × 2) | §5.11 claim 9 | Line 3 → PARTIAL or complete the list; add directory depth to P-DSK029-02 |
| N-11 | Low | DSK-006, DSK-221 | Line 2 INSPECTED while labels and defaults were not read; DSK-004 marks the same situation PARTIAL | Checklist line 2 | → PARTIAL (coverage 4 / 12 / 2 and 2 / 15 / 1) or state the reason for the difference |
| N-12 | Low | AND-007 | LD-21 second half ("ad space shows download info") not supported by S2 | §5.3 claim 7 | Cite S1 only or mark UNKNOWN |
| N-13 | Low | AND-003 | F-Droid listing classed A for version, date and licence; D-079(4) puts store listings at E (the licence is also in the repository, so it can be C / A from there) | Evidence-class rule, §1 | Re-source to the repository or class E |
| N-14 | Low | AND-002, DSK-002 | Correction text still asks the Board for rulings it has since given (D-082(1); D-082(2), D-084, D-085) | AND-002 banner line 13; DSK-002 §22 / correction log | Cite the rulings |
| N-15 | Low | Governance (IR-03 §5 conditions 2, 7) | "Documentation-only" is defined only in the Decision Log (D-082(3), D-086, D-087); `_Dossier_Template.md` and Research_Standards unchanged; gate list owner not yet acting | File times 09:16 | Governance owner to add one definition; gate owner to list the five documentation-only dossiers separately |
| N-16 | Low | AND-004, AND-007, AND-050 | No statement on `Tier1_Evidence_Verification.csv` (it holds no rows for them) — the F-03 pattern | Coverage statements | Add "no rows (NOT CHECKED)" |
| N-17 | Info | DSK-007 | C2 licence can close: `COPYING` is GNU LGPL 2.1 (read in the GitHub import) | Clone 6ee0ed2 | Close T-D7-01 part 1 |
| N-18 | Info | All 12 | Master counts predate the 20:37 rebuild (D-088(3) widenings: Navi 135, XDM 81, yt-dlp 112, Cat-Catch 23 now) | baseline recount | Note the rebuild time in coverage; no other change |
| N-19 | Info | AND-003, AND-004, AND-007, DSK-009 | "Confirmed" master rows are reported as totals with exceptions only (122 / 19 / 30 / 49), not per row | Master cross-check sections | Per-row mapping when EV IDs are assigned |

High: 2 (N-01, N-02). Medium: 5. Low: 9. Info: 3.

Positive results: every dossier reports coverage honestly and marks unknowns with tasks; no payment research; §24 sections stay in scope; ADJ-001 and DSK-221 apply D-082(2) carefully; AND-004's two-product analysis and AND-050's separation of desktop facts are sound and already applied by the Board (D-086, D-088(4)); the corrections to the earlier eight were thorough and honest about what remains open.

## 7. Phase 2 gate for Tier 1

**Recommendation: do not close the Phase 2 gate for Tier 1 yet.**

| Gate requirement (Research_Standards §27: "every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted") | State |
|---|---|
| A dossier for each of the 20 Tier 1 products (D-081) | Met — 20 dossiers exist |
| Accepted | Not met — DSK-004 XDM rejected (N-01); 11 new and 3 earlier dossiers carry conditions |
| Verified by the team Verifier | Not met — Verifier unassigned in all 12 new dossiers (N-05) |
| Cross-reviewed (independent, §15) | Met for all 20 by IR-03 + IR-05, but the conditions and the DSK-004 rework need one more re-check by a reviewer other than their authors |
| Audited counts honest | Five Tier 1 products have documentation-only dossiers (DSK-003, AND-004, AND-007, AND-050, DSK-009); two of them are active products (FDM desktop, Xunlei). They count as dossiers but not as audited applications (D-082(3), D-086, D-087); 1DM+ rests on inadmissible evidence until DT-002 (D-082(1)) |

The gate can close for Tier 1 when: (1) DSK-004 is re-done from a clone and accepted on re-check; (2) the conditions in §1 (N-03, N-04, N-06, N-07 at least) are applied; (3) N-02's rule is set and the five summariser-based dossiers re-read their cited files; (4) Verifiers are assigned and sign; (5) a reviewer other than the authors re-checks (2)–(4); (6) the gate record lists the five documentation-only dossiers separately and carries the Board-tracked gaps (FDM desktop full audit before Wave 1 closes; 1DM+ genuine-app evidence; IDM trial-install decision). Tier 2 dossiers are outside this review and still needed for the full Phase 2 exit.

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-05 (fresh independent agent) | 2026-11-18 | New 12: 11 ACCEPTED WITH CONDITIONS, DSK-004 REJECTED — FURTHER WORK REQUIRED; earlier 8: IR-03 findings 17 closed, 3 partly closed; Phase 2 Tier 1 gate not to close yet | N-01…N-19 above |
