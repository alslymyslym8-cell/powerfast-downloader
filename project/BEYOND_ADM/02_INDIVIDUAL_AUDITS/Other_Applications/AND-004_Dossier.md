# Application Dossier — Download Accelerator Plus (Android)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **short form**, every section present |
| Owner role | Team A, Android download managers (Deliverables Map row 3). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-06 / N-16 applied by VR-C2 (correction log). **Documentation-only dossier (D-086)** — excluded from audited-application counts. Tier 1 by D-081; **historical reference** (abandoned: last build 20211021, October 2021) |
| Inputs used | APKMirror product page and one release page (WebFetch); English Wikipedia "Download Accelerator Plus" (WebFetch); one web search; attempted and failed: Google Play listing and APKPure page (client errors); `team4_android.md` §9 (23 rows) and lines 1314, 1336, 1356, 1360, 1410; `team3_desktop.md` §1.15 (desktop DAP); `board_B_review.md` row 27; Wave1 records W1-0004 (AND-004), W1-0046 (DSK-010), AND-113; `baseline_master.csv` (78 rows cite DAP) |
| Limits | No APK, no install (D-079). No vendor website or documentation found for the Android app; the only description is the store-style text mirrored on APKMirror (E). The Play listing could not be read, so current availability is UNKNOWN. This is a **Documentation-only dossier** (D-082(3) as amended by D-086 and D-087; definition in `_Dossier_Template.md`): no access to the product; lines are PARTIAL only where vendor documentation (A), a store listing (E) or credible third-party evidence (D) covers them, never INSPECTED; every other line NOT INVESTIGATED; **excluded from audited-application counts**. D-086 names AND-004 expressly and rules that DAP Android (Rubycell) and DAP desktop (DSK-010, SpeedBit) are separate products; line 17 PARTIAL on APKMirror metadata (class D) is allowed by D-087 |

**ملخص عربي.** ملف مختصر لتطبيق Download Accelerator Plus لأندرويد (الحزمة com.rubycell.apps.internet.download.manager، وعنوان الدعم support@rubycell.com). آخر إصدار 20211021 في أكتوبر 2021، فهو مرجع تاريخي. **ليس منتجاً واحداً مع DAP لسطح المكتب**: نسخة الحاسوب من SpeedBit (ويندوز وماك، آخر إصدار 2013–2014)، ولم نجد أي مصدر يربط Rubycell بـSpeedBit؛ ويكيبيديا لا تذكر أي نسخة أندرويد. لذلك كتبنا ملفاً لأندرويد فقط، وتبقى نسخة الحاسوب سجلاً منفصلاً (DSK-010، المستوى 3). كل الأدلة هنا من نص وصف المتجر (فئة E) غير المتحقق منه: تحميل متعدد الأجزاء مع تحسين حجم المخزن، التقاط الروابط من الحافظة، مسح رمز QR، متصفح بتبويبات، تجديد الروابط المنتهية، واجهة لوحية بلوحين، وفي الاشتراك المدفوع: الجدولة و«الوضع الخاص» بقفل ورمز وتشفير الملفات. من بين 78 صفاً في القائمة الرئيسية تذكر DAP، معظمها (47) يصف نسخة الحاسوب من SpeedBit لا تطبيق أندرويد.

Application ID: AND-004 · Team: A · Lead Analyst: A-T1 (Phase 2 audit team A agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## One product or two?

| Point | Android (AND-004) | Desktop (DSK-010) | Source |
|---|---|---|---|
| Publisher | Not named; support e-mail domain rubycell.com | SpeedBit Ltd. | S1; S3 |
| Package / platform | `com.rubycell.apps.internet.download.manager`, Android | Windows, Mac OS X | search result URL (APKPure, S5); S3 |
| Years | Builds 2019-08 → 2021-10 on APKMirror | Stable 2013-10-29 (Wikipedia infobox) or 10.0.6.0 2014-07-21 (W1-0046) | S1; S3; W1-0046 |
| Link between them | None found: APKMirror page does not mention SpeedBit; Wikipedia mentions no Android version | — | S1, S3 |

**Finding:** not shown to be one vendor product — same brand name, different publisher and era. This dossier covers **Android only**. The desktop product stays a separate registry record (DSK-010, Tier 3, outside D-081) and is not audited here. Whether Rubycell licensed the brand from SpeedBit is UNKNOWN (task T-A4-01). The discovery record's "one list names a different publisher" conflict (W1-0004) stays open.

## Evidence-class rule

D-079: store-listing description (mirrored on APKMirror) → **E**; APKMirror version list and permission summary → **D** (independent mirror of the binaries' metadata), confidence Medium; Malavida and other third-party lists → D Low / E as team4 recorded them (not re-read). Wikipedia → D Low (desktop only).

## Sources

| Label | Source | Version / date | Access date | SRC ID |
|---|---|---|---|---|
| S1 | APKMirror https://www.apkmirror.com/apk/rubycell/download-accelerator-plus/ | 10 versions 20190824 → 20211021 (uploaded 2021-10-26) | 2026-11-18 | SRC-00562 |
| S2 | APKMirror release page …/download-accelerator-plus-20200930-release/ (permission summary, what's-new lines) | 20200930 page | 2026-11-18 | under SRC-00562 |
| S3 | https://en.wikipedia.org/wiki/Download_Accelerator_Plus | desktop | 2026-11-18 | not registered |
| S4 | `/home/claude/research/team4_android.md` §9 (Malavida SRC-00443; drfone list) | — | 2026-11-18 | — |
| S5 | Web search result URL https://apkpure.com/download-accelerator-plus/com.rubycell.apps.internet.download.manager (page itself not readable) | — | 2026-11-18 | not registered |
| S6 | `/home/claude/research/team3_desktop.md` §1.15 (desktop, Softpedia SRC-00668, AlternativeTo SRC-00092) | 10.0.6.0 | 2026-11-18 | — |
| S7 | `/home/claude/out/baseline_master.csv` (78 rows citing DAP) | — | 2026-11-18 | — |

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: listing names list sorting, categories, material design, multi-pane tablet layout; no screenshot read | E | S1 |
| 2 | Every settings screen and submenu | NOT INVESTIGATED: no source lists settings | — | — |
| 3 | Advanced and expert settings | NOT INVESTIGATED | — | — |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED ("rich context menu" claimed, contents unknown) | — | S1 |
| 5 | Task details and context menus | NOT INVESTIGATED | — | — |
| 6 | Queue management and scheduling | PARTIAL: simultaneous downloads or queue for later; scheduled download (Premium) | E | S1 |
| 7 | Browser integrations and extensions | PARTIAL: catches links on copy or open; works with stock browser, Chrome, Firefox; built-in browser with tabs, history, bookmarks, media-link catching | E | S1 |
| 8 | Protocols and file formats | NOT INVESTIGATED: protocols not stated ("all formats" refers to file content) | — | S1 |
| 9 | Import and export | NOT INVESTIGATED: TXT import rests on Malavida via team4, not re-read | — | S4 |
| 10 | Notifications and background behavior | NOT INVESTIGATED (vibration permission "for notification effects" only) | — | S2 |
| 11 | Error handling and recovery | PARTIAL: auto-resume after network errors; "smart error handling" for threads; refresh dead links | E | S1 |
| 12 | Advanced configuration | PARTIAL: buffer-size optimisation, speed quotas, extra file extensions | E | S1 |
| 13 | Accessibility and customization | PARTIAL: themes (Premium), tablet layout; languages and accessibility UNKNOWN | E | S1 |
| 14 | Developer APIs and integrations | NOT INVESTIGATED | — | — |
| 15 | Release-note-only features | PARTIAL: "restore tab in the browser" fix (20211021); "Support to download on more websites" (version unstated) | E | S1, S2 |
| 16 | Documentation, source code or testing discoveries | NOT INVESTIGATED: no documentation, source or APK | — | — |
| 17 | Release history | PARTIAL: 10 builds listed with upload dates 2019-08-24 → 2021-10-26; earlier builds (e.g. 20161125 in a search result) exist; per-version notes absent | D | S1 |
| 18 | Developer documentation | NOT INVESTIGATED: none found | — | — |

## Screen and setting inventory

| Screen or menu | Path | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Download list | Launcher | Sort by name, size, type, order; categorise by type; context menu | PARTIAL | E | S1 |
| Tablet layout | Landscape | Multi-pane, full-screen view | PARTIAL | E | S1 |
| Add download | Clipboard, link open, share UNKNOWN, QR scan | Auto-catch; QR scanner (camera permission) | PARTIAL | E, D | S1, S2 |
| Built-in browser | UNKNOWN | Tabs, history, bookmarks, restore tab, music / video link catching | PARTIAL | E | S1 |
| Settings | UNKNOWN | Speed quota; default save to external SD; extra file extensions; media scan; buffer optimisation; proxy and data-usage options (Malavida via team4, not re-read) | PARTIAL (names only) | E | S1, S4 |
| Premium screen | UNKNOWN | Remove ads; private mode (passcode, hidden files, encryption); schedule; themes | PARTIAL | E | S1 |
| Private mode | Premium | Passcode lock, hidden files, file encryption | PARTIAL | E | S1 |
| Task details, notifications, about | — | — | NOT INVESTIGATED | — | — |

## Sections

1. **Identity and developer.** Download Accelerator Plus for Android; publisher shown only through support@rubycell.com (S1); package `com.rubycell.apps.internet.download.manager` (S5 URL). Proprietary (W1-0004). Not shown to be the SpeedBit product (see above).
2. **Platforms.** Android only. minSdk UNKNOWN; listing says SD-card direct download works "except on Android 4.4" (S1), so it shipped on 4.4-era devices.
3. **Version and research date.** 20211021 (uploaded 2021-10-26) (S1, D). Research date 2026-11-18. **Historical reference.** Play availability UNKNOWN (fetch failed). Possible re-listing AND-113 (`com.idownow.dadownload` on Tencent YYB) — identity not checked.
4. **Official documentation.** None found. The listing text is the only first-party wording (S1).
5. **Complete feature inventory.** 23 rows in team4 §9 (S4). Re-read here against S1 / S2:

   | Local ID | Feature | Status | Class | Source |
   |---|---|---|---|---|
   | DAP-01 | Multi-part, multi-thread download with buffer-size optimisation | Advertised | E | S1 |
   | DAP-02 | Auto-catch links on clipboard copy or on opening a downloadable link | Advertised | E | S1 |
   | DAP-03 | Works with stock browser, Chrome, Firefox | Advertised | E | S1 |
   | DAP-04 | QR-code scan to add a download | Advertised; camera permission | E, D | S1, S2 |
   | DAP-05 | Pause / resume where supported; auto-resume after network error; thread error handling | Advertised | E | S1 |
   | DAP-06 | Refresh dead links with new ones and continue | Advertised | E | S1 |
   | DAP-07 | Speed quota (maximum speed) | Advertised | E | S1 |
   | DAP-08 | Simultaneous downloads or queue for later | Advertised | E | S1 |
   | DAP-09 | Direct download to SD card, external SD as default for media | Advertised | E | S1 |
   | DAP-10 | User-added file extensions to catch | Advertised | E | S1 |
   | DAP-11 | Media scan for players | Advertised | E | S1 |
   | DAP-12 | Built-in browser: tabs, history, bookmarks, restore tab, media-link catching | Advertised | E | S1 |
   | DAP-13 | Sort by name, size, type, order; categorise by type | Advertised | E | S1 |
   | DAP-14 | Tablet multi-pane layout, full-screen view; material design; rich context menu | Advertised | E | S1 |
   | DAP-15 | Premium: remove ads; private mode (passcode, hidden files, file encryption); schedule; themes | Advertised | E | S1 |
   | DAP-16 | Add from TXT file; proxy; data-usage options | Third-party list (team4 "likely") | D Low | S4 (not re-read) |
   | DAP-17 | Link integrity check | Single weak source | F | S4 |
6. **Advanced features.** Private mode with file encryption (DAP-15); dead-link refresh (DAP-06); QR add (DAP-04).
7. **Small features and settings.** Extra extensions (DAP-10); media scan (DAP-11); restore tab (DAP-12).
8. **Hidden or less obvious capabilities.** NOT INVESTIGATED.
9. **Download engine technologies.** UNKNOWN beyond "multi-part, multi-thread, buffer optimisation" (E). Team4 records AdMob, Google Analytics, Crashlytics, Firebase from IzzyOnDroid (S4, not re-read).
10. **Protocols and file types.** UNKNOWN.
11. **Browser integrations.** DAP-02, DAP-03, DAP-12.
12. **Automation capabilities.** Auto-catch; auto-resume; Premium scheduling (details UNKNOWN).
13. **Interface and customization.** DAP-13, DAP-14; themes are Premium.
14. **Performance characteristics.** No measurements; "fastest-ever speed" and the third-party "up to 600 %" claim (S4) are marketing (§9c).
15. **Security and privacy (§24).** Credential storage, safe connections, authentication: UNKNOWN. Data protection: permissions summary — internet, storage, camera (QR), vibration (S2, D); ad and analytics SDKs per team4 (not re-read). File integrity: UNKNOWN. Archive extraction: none advertised. "File encryption" in private mode is advertised only; method UNKNOWN.
16. **Offline capabilities.** "Download and play offline" (S1, E) — files are played by other apps after media scan.
17. **Limitations.** Abandoned since 2021; SD-card limitation on Android 4.4 (S1); team4 notes SD write failure on 4.4 (S4 line 1360).
18. **Missing features.** UNKNOWN (no settings or protocol evidence); no torrent mentioned.
19. **Pricing and licensing.** Free with ads; Premium subscription (S1, E). Proprietary. Prices and payment not researched (§25).
20. **Strengths and weaknesses.** Strengths (as advertised): private mode with encryption, tablet layout, QR add. Weaknesses: abandoned, ads and trackers (team4), no verifiable detail.
21. **Features worth adopting.** Private downloads folder with passcode and hidden files (master C-0373, C-0375 exist); landscape two-pane layout (C-0240); QR add (B-0153).
22. **Features worth improving.** Private mode with a stated encryption method and Android Keystore-held keys (our §24 credential and data-protection rules); dead-link refresh with server-validator checks.
23. **Features not worth implementing.** Ad-supported model; "speed booster" marketing.
24. **Technical feasibility on Android.** All advertised features are feasible on minSdk 26 (camera QR via CameraX or an intent, SAF for SD cards, foreground service). "Direct to SD card" needs SAF on current Android rather than raw paths.

## Master list cross-check (S7)

78 rows cite DAP. They split into three groups:

| Group | Rows | Result |
|---|---|---|
| Labelled "DAP Android" | 24 | 19 consistent with S1 (E, unverified). **Not confirmed (5):** B-0117 import from TXT (only Malavida via team4, not re-read); B-0734 broken-link detection (drfone list only; S1 has "refresh dead links", not detection); C-0430 third-party crash SDK (IzzyOnDroid via team4, not re-read); C-0477 banner ad (ads confirmed, banner format not stated); C-0479 ad networks and SDKs (not re-read) |
| Labelled plain "DAP", consistent with the Android listing | 7 | A-0001, A-0047, A-0080, A-0112, A-0143, A-0510, B-0029 — consistent with S1 (E) |
| Labelled plain "DAP" or "DAP (desktop)" and describing the SpeedBit desktop product (team3 §1.15, Softpedia / AlternativeTo) | 47 | **Not confirmed in this dossier** (desktop product, separate vendor, not audited): A-0114, A-0130, A-0020, A-0108, A-0139, A-0160, A-0165, A-0237, A-0246, A-0283, A-0284, A-0254, A-0448, A-0544, A-0545, A-0549, B-0083, B-0048, B-0051, B-0124, B-0307, B-0468, B-0553, B-0569, B-0520, B-0531, B-0562, B-0593, B-0642, B-0594, B-0610, B-0646, B-0732, C-0023, C-0085, C-0125, C-0094, C-0038, C-0178, C-0259, C-0260, C-0356, C-0374, C-0390, C-0397, C-0414, C-0483. Proposal to the Phase 4 owner: relabel these `found_in` entries "DAP (desktop, SpeedBit)" so they are not read as Android evidence. A-0130 (data-usage options) and A-0237 (proxy) also have an Android claim via Malavida (team4), not re-read |

## Proposed new master rows

None. Every capability in S1 / S2 already has a master row (A-0001, A-0047, A-0080, A-0112, A-0143, A-0510, B-0020, B-0026, B-0029, B-0153, B-0169, B-0170, B-0176, B-0182, B-0187, B-0197, B-0590, C-0026, C-0044, C-0206, C-0240, C-0269, C-0304, C-0373, C-0375, C-0489).

## Conflicts between sources

| # | Topic | Claim A | Claim B | Resolution |
|---|---|---|---|---|
| C1 | Publisher | rubycell (support address, S1) | "one list names a different publisher" (W1-0004, team4 open item 9) | Open (T-A4-01) |
| C2 | Same product as desktop DAP | Seed list treats DAP as one product | Different publisher, years, no link in S1 / S3 | Treated as two products |
| C3 | Desktop last release | 10.0.6.0, 2014-07-21 (W1-0046, Wikipedia comparison) | Stable 2013-10-29 (Wikipedia article infobox) | Desktop record owner; not this dossier |
| C4 | Master attribution | 54 rows cite plain "DAP" or "DAP (desktop)" without an Android label | 47 of them come from the desktop product | Relabel proposal above |

## Unknowns and investigation tasks

| Task | Question | How |
|---|---|---|
| T-A4-01 | Is Rubycell a SpeedBit licensee or an unrelated brand user | Play developer page or company records; a person with access |
| T-A4-02 | Settings, protocols, notifications | Genuine APK static reading; not requested (historical product) |
| T-A4-03 | Is AND-113 (`com.idownow.dadownload`) a re-listing | Registry owner |

## Coverage statement

Documentation-only dossier (D-082(3), D-086; excluded from audited-application counts). `Tier1_Evidence_Verification.csv`: no rows for AND-004 (NOT CHECKED). Checklist: INSPECTED 0 / PARTIAL 8 (1, 6, 7, 11, 12, 13, 15, 17) / NOT INVESTIGATED 10 (2, 3, 4, 5, 8, 9, 10, 14, 16, 18) · Features by evidence class (17 rows): A 0 / B 0 / C 0 / D 2 (1 with E) / E 15 / F 1 — none verified · Master: 78 rows cite DAP; Android-labelled 24 (19 consistent, 5 not confirmed); plain-labelled consistent with Android 7; desktop-derived 47 not confirmed here · Proposed new rows: 0 · Open questions: 3 · Conflicts: 4

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | No product access; all feature evidence E |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (documentation-only) | N-06 (label lags D-086), N-16 (no Tier 1 file statement), N-05 |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Conditions applied (log below) | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source |
|---|---|---|---|
| 1 | N-06 label | "Board to confirm the label" removed; labelled documentation-only dossier per D-086 (which names AND-004) in Status, Limits and Coverage | Decision_Log D-082(3), D-086, D-087 |
| 2 | N-16 Tier 1 file | Coverage states that `Tier1_Evidence_Verification.csv` holds no AND-004 rows (NOT CHECKED) | IR-05 N-16 |
| 3 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 4 | Not changed | Checklist statuses, features and classes (IR-05: 8 claims, 0 failed); the 47 desktop rows' relabel to "DAP (desktop)" is the Phase 4 owner's (D-086) | — |
