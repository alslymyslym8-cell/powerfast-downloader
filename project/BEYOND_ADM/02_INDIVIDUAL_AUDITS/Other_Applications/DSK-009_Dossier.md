# Application Dossier — EagleGet (historical reference)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **short form**, every section present; closed-source, discontinued product audited as a historical reference (D-081(1)) |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams"). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); condition N-06 applied by VR-C2 (correction log). **Documentation-only dossier (D-087)** — excluded from audited-application counts |
| Inputs used | `team3_desktop.md` §1.13, §2 matrix, §3 (row "EagleGet"), §5 item 12; `board_B_review.md` row 26 (9 of 9 claims verified against Softpedia); `board_C_review.md` (automatic link re-capture, row 1); `baseline_master.csv` (19:27, 52 rows naming EagleGet); `Feature_Traceability_import.csv` (52 DSK-009 rows); `Wave1_Discovery_Records.csv` W1-0016; Softpedia review and AlternativeTo page re-read 2026-11-18 (S4, S5) |
| Limits | No access to the product: EagleGet is closed source and discontinued; no binary was obtained, installed or run, and none should be (the installer is reported to bundle third-party software, S5). The vendor site could not be read (the web archive is blocked to this tool). All evidence is third-party (review, directory, user comments) — class D at best; nothing here is class A, B or C. Version and dates of the last build are not confirmed. EV IDs not assigned; local labels S1–S5 |

**ملخص عربي.** ملف تدقيق مختصر لبرنامج EagleGet كمرجع تاريخي: مدير تحميل مجاني مغلق المصدر لويندوز من مطوّر مقره الصين، متوقف عن التطوير، وموقع AlternativeTo يحذّر من أن مثبّته قد يضم برامج أخرى (مثل EagleGet iNewTab)، وذكر مستخدم أنه يضم خدمة بروكسي Luminati، وشكا آخر من استهلاك 50–60% من المعالج. لم نصل إلى البرنامج نفسه، فكل الأدلة من مراجعة Softpedia وصفحة AlternativeTo (فئة D). البروتوكولات: HTTP وHTTPS وFTP وMMS وRTSP. أبرز الميزات: كاشف الفيديو في المتصفح (فشل في اختبار Softpedia)، تحديث الروابط المنتهية تلقائياً، التحقق بـ MD5/SHA1، جدولة لمرة واحدة أو لأيام محددة مع حد زمني يوقف التحميل، طوابير حسب الفئة، منظّف المهام، وضع الألعاب الصامت، تصدير القائمة كقاعدة بيانات أو نص. أكدنا 49 من 52 صفاً في القائمة الرئيسية (كلها D)، ولا نقترح صفوفاً جديدة. الدرس الأهم للمنتج: الثقة — لا حزم برمجيات مرفقة ولا استهلاك خفي للموارد.

Application ID: DSK-009 · Team: B · Lead Analyst: B-T1 (overnight fast-track agent, audit team B Phase 2) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2B (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule

Board ruling D-079 applies. Softpedia review → D (credible independent third-party review; the same class the JDownloader dossier gives third-party reviews). AlternativeTo page and its user comments → D (directory; user reports), Low confidence for single user comments. Vendor pages: not reachable, so no class A evidence. Rows with import status "likely" keep class E until re-read. This is a **Documentation-only dossier** (D-082(3) as amended by D-086 and D-087; definition in `_Dossier_Template.md`): no access to the product; lines are PARTIAL only where vendor documentation (A), a store listing (E) or credible third-party evidence (D) covers them, never INSPECTED; every other line NOT INVESTIGATED; **excluded from audited-application counts**. D-087 rules expressly that EagleGet (DSK-009) is documentation-only on the basis of its third-party (class D) evidence; the first draft's statement that it was *not* documentation-only is withdrawn.

## Sources

| Label | Source | Version | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/team3_desktop.md` §1.13, §3, §5 item 12 (team3 sources E-SP, E-ALT) | "last builds 2.0.4.x" (team3, not confirmed) | 2026-11-18 |
| S2 | `/home/claude/research/board_B_review.md` row 26; `board_C_review.md` §(automatic link re-capture) | — | 2026-11-18 |
| S3 | `/home/claude/out/baseline_master.csv` (52 rows); `Feature_Traceability_import.csv` (52 rows: D 47, E 5) | — | 2026-11-18 |
| S4 | https://www.softpedia.com/reviews/windows/EagleGet-Review-471244.shtml (re-read today) | Version and review date not stated on the page | 2026-11-18 |
| S5 | https://alternativeto.net/software/eagleget/about (re-read today; page updated 14 Mar 2024) | — | 2026-11-18 |

Proposed SRC IDs (import source registry): S4 SRC-00669 (registered there as "APK mirror or download portal listing" — the page is a review; type to be corrected); S5 SRC-00093. Failed: web.archive.org snapshot of eagleget.com (blocked to this tool).

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: large main window, tray icon, close-to-tray, add-download fields (link, name, folder), sort keys — from the review's description only | D | S4 |
| 2 | Every settings screen and submenu | PARTIAL: connection and general settings as listed by the review; not every screen | D | S4 |
| 3 | Advanced and expert settings | NOT INVESTIGATED — no access to the product; the sources do not cover expert settings | — | — |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED — no access; sources do not describe context menus | — | — |
| 5 | Task details and context menus | NOT INVESTIGATED — no access; sources do not describe a task-details view | — | — |
| 6 | Queue management and scheduling | PARTIAL: start options, scheduler (fixed time, once or chosen weekdays, time limit), queues by category, remove finished task | D | S4 |
| 7 | Browser integrations and extensions | PARTIAL: IE, Chrome, Firefox, Opera; add other browsers; setup closes browsers; video sniffer | D | S4, S5 |
| 8 | Protocols and file formats | PARTIAL: HTTP, HTTPS, FTP, MMS, RTSP (review's list; not tested) | D | S4 |
| 9 | Import and export | PARTIAL: export list as EagleGet database or plain text and import it later; import from other managers per AlternativeTo | D | S4, S5 |
| 10 | Notifications and background behavior | PARTIAL: completion notification, sound, open file / folder; silent (gaming) mode; tray | D | S4 |
| 11 | Error handling and recovery | PARTIAL: retries, auto-resume at start-up, automatic refresh of expired addresses | D | S4, S5 |
| 12 | Advanced configuration | NOT INVESTIGATED — no access; no configuration files or registry keys documented in the sources | — | — |
| 13 | Accessibility and customization | PARTIAL: multilingual ("up to 20 languages"); nothing on accessibility | D | S4, S5 |
| 14 | Developer APIs and integrations | NOT INVESTIGATED — closed product; no API or command line in any source read | — | — |
| 15 | Release-note-only features | NOT INVESTIGATED — vendor changelog unreachable (site gone, archive blocked) | — | — |
| 16 | Documentation, source code or testing discoveries | NOT INVESTIGATED — closed source, no vendor documentation reachable, no testing (and none advisable: bundled installer) | — | — |
| 17 | Release history | NOT INVESTIGATED — same as line 15; "2.0.4.x last builds" (team3) unconfirmed | — | S1 |
| 18 | Developer documentation | NOT INVESTIGATED — none found | — | — |

## Screen and setting inventory

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Installer | Setup | Option to decline Windows-startup entry; reset preferences on reinstall; closes running browsers; may include other software (iNewTab) | PARTIAL | D | S4, S5 |
| Main window and tray | App start | Large list window; tray icon; close sends to tray (option: close exits); sort by date, type, name, size | PARTIAL | D | S4 |
| New download dialog | Add | Link, file name, save folder; start automatically / manually / scheduler or queue | PARTIAL | D | S4 |
| Settings > Connection | Settings | Retries; max threads (default and per download); max simultaneous downloads; speed limit; auto-resume at start-up; disable pre-downloads; file time from server; user agent; proxy (types not given by Softpedia; "HTTP and SOCKET" per AlternativeTo) | PARTIAL | D | S4, S5 |
| Settings > General | Settings | Run at Windows start-up; disable update checks; close button exits; automatic categorisation; default folder; overwrite existing files | PARTIAL | D | S4 |
| Settings > Monitoring | Settings | Clipboard monitoring (can be off); website monitoring with blacklist; file types to download automatically; sites needing login with credentials | PARTIAL | D | S4 |
| Scheduler | Scheduler | Fixed time; once or chosen weekdays; time limit that stops a download; remove task when finished | PARTIAL | D | S4 |
| Queues | Main window | Queues by category: software, documents, compressed, media | PARTIAL | D | S4 |
| Video sniffer and media grabber | Browser while media plays | Pick a detected stream; convert format; can be disabled; failed in Softpedia's test | PARTIAL | D | S4 |
| Task cleaner | Tools | Clear completed, failed or all; optionally delete files | PARTIAL | D | S4 |
| Completion actions | Tools / scheduler | Shutdown, sleep, hibernate, exit; notification, sound, open file / folder | PARTIAL | D | S4 |
| Checksum and antivirus | Finished task | Verify MD5 or SHA1; scan with external antivirus | PARTIAL | D | S4 |
| TaskMonitor | — | "TaskMonitor for tracking running and completed tasks" (floating window not stated) | PARTIAL | D | S5 |
| Context menus, task details, about, update dialogs | — | Not described in any source | NOT INVESTIGATED | — | — |

## Sections

1. **Identity and developer.** EagleGet, developer "EagleGet, based in China" (eagleget.com, unreachable) (S5). Freeware, proprietary (S5).
2. **Platforms.** Windows 8 / 8.1, 7, Vista, XP; portable edition; browser extensions for IE, Chrome, Firefox, Opera (S4, S5).
3. **Version and research date.** UNKNOWN. Team3 / registry say "2.0.4.x (last builds)" (S1), not confirmed today; Softpedia's page shows no version or date (S4). Listed "Discontinued" on AlternativeTo (page updated 14 Mar 2024; no date of discontinuation) (S5). Research date 2026-11-18.
4. **Official documentation.** None reachable. Third-party only (S4, S5).
5. **Complete feature inventory.** 52 master rows name EagleGet: T0 20, T2 20, T1 12; 47 confirmed, 5 likely; import class D 47, E 5 (S3). Re-read today against S4 and S5: **49 confirmed (class D)**, including the five "likely" rows A-0145 automatic refresh of expired links (S5), A-0038 pre-download toggle (S4 "disable pre-downloads"), A-0550 / B-0611 start options (S4), B-0642 exit on completion (S4) — these move from E to D. **3 not confirmed:** B-0117 import links from a text file (S4 only says the exported list can be imported again, not an arbitrary link file); C-0179 floating task monitor (S5 names a TaskMonitor but not that it floats); C-0483 "hidden ad fraud and bundled adware" (S5 shows disclosed bundling — iNewTab warning, and a user saying Luminati is "disclosed openly" — but nothing supports "hidden ad fraud"; the row's wording should be reviewed). Examples of confirmed rows: A-0002 max threads, A-0079 download time limit, A-0137 / B-0539 / C-0303 server file time, A-0175 MMS, A-0176 RTSP, B-0042 add browser, B-0051 site blacklist, B-0122 own list export / import, B-0527 convert format, B-0594 weekday selection, B-0644 remove finished, C-0190 silent mode, C-0314 portable mode, C-0356 import from other managers.
6. **Advanced features.** Automatic refresh of expired download addresses (S5); browser video sniffer with stream choice and conversion (S4); website monitoring with blacklist and a list of login-required sites (S4).
7. **Small features and settings.** Download time limit; remove task when finished; close button exits instead of minimising; disable update checks; overwrite existing files; reset preferences on reinstall (S4).
8. **Hidden or less obvious capabilities.** Per user reports, a resource-sharing component (high CPU, 50–60 % on a low-end laptop, 2019) and a bundled proxy service (Luminati, 2018) (S5, D, Low — single user comments). Recorded as competitor facts, not researched further (§25).
9. **Download engine technologies.** Multi-threaded segmented download with configurable thread count (S4, S5); engine details UNKNOWN.
10. **Protocols and file types.** HTTP, HTTPS, FTP, MMS, RTSP (S4).
11. **Browser integrations.** Extensions for IE, Chrome, Firefox, Opera; any other browser can be added; website monitoring with blacklist; installer closes browsers (S4). Poor Chromium integration reported (S1; S5 "browser compatibility problems").
12. **Automation capabilities.** Scheduler (fixed time, once or weekdays, time limit); completion actions shutdown / sleep / hibernate / exit; auto-resume at start-up (S4).
13. **Interface and customization.** About 20 languages; tray; sort keys; silent (gaming) mode (S4, S5).
14. **Performance characteristics.** Softpedia: a 1.1 GB file took 6 min 18 s with EagleGet vs 20 min 55 s (Firefox) and 27 min 23 s (Chrome) (S4, D) — a single uncontrolled third-party run, not a benchmark; Research_Standards §9c: not adopted as a performance claim. User report of 50–60 % CPU (S5, D, Low).
15. **Security and privacy (six considerations).** Credential storage: a list of login-required sites with credentials exists; how they are stored is UNKNOWN (S4). Safe connections: HTTPS supported; certificate handling UNKNOWN. Authentication: site logins (S4). Data protection: UNKNOWN; installer bundling recorded as a fact (S5). File integrity: MD5 / SHA1 verification (S4). Archive extraction: none. Antivirus hook recorded as a fact only. No security testing.
16. **Offline capabilities.** UNKNOWN.
17. **Limitations.** Discontinued; Windows only; video sniffer failed in Softpedia's test; YouTube format selection broken (team3); crash / BSOD report (S1, S4, S5).
18. **Missing features.** No BitTorrent, no HLS / DASH, no remote control, no API (none in any source) (S1, S4).
19. **Pricing and licensing.** Free of charge; proprietary (S5). No payment research (D-040).
20. **Strengths and weaknesses.** Strengths: broad classic feature set (scheduler with time limit, categories, task cleaner, silent mode, expired-link refresh). Weaknesses: bundled software and reported resource use destroyed trust; discontinued; failing media sniffer.
21. **Features worth adopting.** Download time limit (stop after N minutes) as a per-task option; automatic refresh of an expired address (on Android via the in-app WebView re-capture, Board C row 1); task cleaner with "also delete files"; per-site login list (fits UA-4 secure credential storage, §24).
22. **Features worth improving.** Silent mode → follow Android Do-Not-Disturb and notification channels; website blacklist → per-site capture rules.
23. **Features not worth implementing.** Any bundled third-party software, "resource sharing" or proxy-network SDK — directly contrary to the trust requirement in `team8_user_needs.md` row 13 (abandonment / distrust); MMS / RTSP legacy streams (low value); external antivirus hook (malware judgement DEFERRED, D-083(1)).
24. **Technical feasibility on Android.** All adoptable items (time limit, expired-link refresh through WebView, task cleaner, site logins in Android Keystore-backed storage) are feasible in our architecture; nothing here needs desktop-only capabilities except the browser-extension integration (replaced by share / VIEW intents, team3 §4).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Proxy types | team3: HTTP and SOCKS (S1) | Softpedia: proxy types not specified (S4); AlternativeTo: "HTTP and SOCKET proxy" (S5) | HTTP + SOCKS likely (D) |
| C2 | Import | team3 / C-0356: import from other managers (S1) | Softpedia: re-import of its own exported list (S4); AlternativeTo: import from other managers (S5) | Both recorded; B-0117 not confirmed |
| C3 | Bundling characterisation | C-0483: "hidden ad fraud and bundled adware" | AlternativeTo: installer "may contain other softwares"; user says the proxy bundle is disclosed openly (S5) | Disclosed bundling supported; "hidden ad fraud" unsupported — row wording to be reviewed (Phase 4 owner) |
| C4 | Version | Registry / team3: 2.0.4.x last builds | No source read today states a version | UNKNOWN |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D9-01 | Last version and date (needs a reachable archive of eagleget.com or a download-portal changelog) | None |
| T-D9-02 | Context menus, task-details view, TaskMonitor form | None (no installation advised) |
| T-D9-03 | Re-word or re-source C-0483 | None |

## Proposed new master rows (not added)
None. Every EagleGet capability found today already has a master row. Additions to `found_in` of existing rows: C-0336 Site Manager / per-site profiles (login-required sites list); C-0332 desktop window behaviour toggles (close exits); C-0358 reset app data (reset preferences on reinstall).

## Master rows citing EagleGet that could not be confirmed (3)
B-0117, C-0179, C-0483 (see §5 and C3).

## Coverage statement

Checklist lines inspected: 0/18; PARTIAL 9 (1, 2, 6, 7, 8, 9, 10, 11, 13; all class D); NOT INVESTIGATED 9 (3, 4, 5, 12, 14, 15, 16, 17, 18; reason: closed, discontinued product with no access and no vendor documentation) · Features (52 master rows, today's re-check): confirmed 49 (all D), not confirmed 3 · Tier 1 verification file: no EagleGet rows (NOT CHECKED) · Documentation-only dossier (D-087): excluded from audited-application counts · Proposed new rows: 0 · Open questions: 3

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | Short-form, third-party-evidence-only dossier |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (documentation-only) | N-06 (D-087 rules it documentation-only), N-05 |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Conditions applied (log below) | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source |
|---|---|---|---|
| 1 | N-06 label | Evidence-class paragraph, Status and Coverage now label the dossier documentation-only per D-087; the contrary statement is withdrawn | Decision_Log D-082(3), D-086, D-087 |
| 2 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
| 3 | Not changed | Checklist (9 PARTIAL on class D, allowed by D-087), features, C-0483 challenge, SRC-00669 type correction (IR-05: 12 checked, 0 failed) | — |
