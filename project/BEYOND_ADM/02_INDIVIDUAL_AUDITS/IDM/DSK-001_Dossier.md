# Application Dossier — Internet Download Manager (IDM), Windows

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module) |
| Owner role | Audit teams (Deliverables Map row 3); this dossier: Team B, Phase 2 audit team (Teams A and B) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `team2_idm_1dm.md` Part A, A3, C, D (SRC-00048); `board_A_review.md` §2.2, §3, §4, §5, §6 (SRC-00026); IDM rows of `/home/claude/out/baseline_master.csv` (258 rows); import `Feature_Traceability_import.csv` (evidence-class counts); vendor pages re-read 2026-11-18: news.html (SRC-00599), support/options.html (SRC-00633), support/using_idm/using_idm.html (SRC-00638). |
| Limits | No IDM installer or binary was read or run; no trial was installed (board_A remediation 8 not done). All features come from vendor documentation and third-party pages. Menus and dialogs not described on the vendor pages read are recorded as UNKNOWN investigation tasks; no value from memory is stated (corrected 2026-11-18, review F-07). `Tier1_Evidence_Verification.csv` (rewritten 18:25, relabelled under D-079 on 2026-11-18) is summarised in its own section near the end. No security testing (§25). Prices recorded as facts only. IDM is a desktop product: no device-test request exists for it (DT-001/002/004 cover Android apps only). |

## ملخص بالعربية

(تصحيح 2026-11-18: قسم التحقق Tier1 استُبدل بالنتيجة الحالية — 228 مؤكَّد، 23 غير موجود، 7 لم تُفحص من 258؛ صفحة الميزات التسويقية صارت من الفئة E بقرار المجلس D-079؛ حُذفت القيم المأخوذة من الذاكرة وصارت مهام «غير معروف».)

هذا ملف التدقيق الكامل لبرنامج IDM لنظام ويندوز من شركة Tonec، وهو المرجع المكتبي الأول. كل المعلومات مأخوذة من صفحات المطوّر الرسمية (الميزات، سجل الإصدارات، الأسئلة الشائعة، صفحات المساعدة) وبعض المصادر الخارجية؛ لم يُثبَّت البرنامج ولم تُقرأ ملفاته. الإصدار الحالي 6.43 Build 18 بتاريخ 4 نوفمبر 2026. أهم ما يميزه: التقسيم الديناميكي للملف أثناء التحميل وإعادة استخدام الاتصالات حتى 32 اتصالاً، والتكامل العميق مع المتصفحات عبر إضافة ولوحة "تحميل هذا الفيديو"، وطوابير متعددة مع جدولة وإجراءات بعد الانتهاء، وأداة Site Grabber لنسخ المواقع، وتحديث الرابط المنتهي، وحصص التحميل، وواجهة سطر الأوامر. لا يدعم التورنت، ولا يوجد إصدار أندرويد رسمي. نحو نصف الميزات (128 من 258) مصنّفة "مكتبية فقط" T2، و22 منها منخفضة الجدوى و6 محظورة على أندرويد. ما يزال مفتوحاً: قوائم البرنامج الكاملة وحوار التحميل الدفعي وقيم القوائم المنسدلة، وتحتاج تثبيت النسخة التجريبية (لا يوجد طلب اختبار له حالياً).

Application ID: DSK-001 · Team: B (Phase 2 audit team A/B) · Lead Analyst: Team B agent (fast track) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: Phase 2 fast track (Wave 1) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED WITH CONDITIONS. 14 claims checked, 0 failed (all confirmed). Sources: two WebFetch reads of vendor pages (news.html, support/options.html), which count as class D (D-090), plus `Tier1_Evidence_Verification.csv` and `Feature_Traceability_import.csv`, read verbatim. Labels: D-079 conforms (help pages, FAQ and version history A; features page E). D-090: the 241 class A rows and the A cells in this dossier rest on vendor pages "re-read 2026-11-18" with no record that the read was verbatim. Under D-090 each such page must be re-read verbatim, with the method recorded, or the rows classed D Low (condition V-01, Medium). My 8 fetched facts all matched; they show the content is right, not that the class is. The IDM trial-install decision remains a Board-tracked gap.**

Evidence-class convention (Board ruling D-079): vendor manuals, help pages, FAQ pages and the version history (internetdownloadmanager.com) = **A** (official, not tested); the vendor features page (SRC-00598) and other marketing pages = **E** (D-079(4)); Wikipedia, Softpedia and other third-party pages = **D/E**; "likely" = **E**; "unverified" = **F**. Pretrained knowledge or recollection is never evidence (Research_Standards §1 rule 2): such items are UNKNOWN investigation tasks with no values stated. The import package marks IDM rows D/E/F provisionally because per-row source links were not carried; this dossier links rows to vendor pages through team2 row IDs `I-###`.

**Board ruling D-090 applied to the text labels (PM-1, 2026-11-19, for IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 7) and gate-record condition V-01, Medium):** no verbatim read of the internetdownloadmanager.com pages is recorded (the 2026-11-18 re-reads and VR-D1's reads were summarising fetches; the vendor host refuses direct fetches), so the vendor manuals, help pages, FAQ and version history are **class D, confidence Low**, not A. Every former class A cell and prose label in this dossier now reads "D Low". Verification results (CONFIRMED / NOT FOUND / NOT CHECKED, claims checked by the Verifier) are not changed. The current `Tier1_Evidence_Verification.csv` holds no class A row for IDM (D 241, E 10, F 7); the counts "A 241" below are as of 2026-11-18 (after D-079).

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL (toolbar, columns, category tree from vendor help; full menu bar not documented) | D Low, F | SRC-00638 re-read; I-147–I-169 |
| 2 | Every settings screen and submenu | INSPECTED (Options dialog: 9 tabs with their options, vendor help re-read) | D Low | SRC-00633 re-read 2026-11-18 |
| 3 | Advanced and expert settings | PARTIAL (connection exceptions, quotas, PAC, temp dir; dropdown values and timeout defaults unknown) | D Low, F | I-005–I-026, I-174–I-181; team2 D #1 |
| 4 | Hidden, contextual, long-press actions | PARTIAL (force/prevent keys, refresh address, queue context items; full context menu unverified) | D Low, F | I-012, I-045, I-127; board_A §5 |
| 5 | Task details and context menus | PARTIAL (Properties, progress dialog, complete dialog; progress-dialog tab names unverified) | D Low, F | I-140, I-157–I-160 |
| 6 | Queue management and scheduling | INSPECTED (scheduler help page) | D Low | SRC-00631; I-114–I-130 |
| 7 | Browser integrations and extensions | INSPECTED (options help, news; features page E) | D Low, E | I-038–I-059 |
| 8 | Protocols and file formats | INSPECTED (HTTP, HTTPS, FTP, MMS, RTMP; no BitTorrent) | D Low | I-027–I-037 |
| 9 | Import and export | PARTIAL (text import documented; list export and its format UNKNOWN, U2) | D Low, F | I-111, I-112, I-205 |
| 10 | Notifications and background behavior | PARTIAL (sounds, tray, dialogs; sound event list unverified) | D Low, F | I-170–I-173 |
| 11 | Error handling and recovery | PARTIAL (resume, retry limits, refresh address; error message list NOT INVESTIGATED) | D Low | I-009–I-014, I-120 |
| 12 | Advanced configuration | PARTIAL (registry-based; key named) | D Low | I-205 |
| 13 | Accessibility and customization | PARTIAL (fonts, DPI, dark mode, skins, languages documented; screen-reader support NOT INVESTIGATED — review F-10) | D Low | I-150–I-153, I-208–I-210 |
| 14 | Developer APIs and integrations | PARTIAL (command line documented; COM API unverified) | D Low, F | SRC-00624; I-192–I-204 |
| 15 | Release-note-only features | INSPECTED (news page from 2.8, 2001, to 6.43 build 18) | D Low | SRC-00599 re-read |
| 16 | Documentation, source code or testing discoveries | NOT INVESTIGATED (closed source; no binary reading; no trial installed) | — | board_A remediation 8 |
| 17 | Release history | INSPECTED (complete vendor news list from 2.8 to 6.43 b18) | D Low | SRC-00599 |
| 18 | Developer documentation | PARTIAL (command-line page only; no SDK documentation found) | D Low | SRC-00624 |

## Screen and setting inventory

From vendor help pages unless marked. Items not found on the vendor pages read are marked UNKNOWN with a task number; no values from recollection are given (corrected 2026-11-18, review F-07).

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main window: toolbar | Main window | Add URL, Resume, Stop, Stop All, Delete, Delete Completed, Options, Scheduler, Start Queue, Stop Queue, Tell A Friend (Grabber button not in vendor list — board_A §3 #10) | Documented | D Low | SRC-00638 re-read |
| Main window: toolbar right-click | Right-click toolbar | Look for new toolbars; Customize… (styles Large/Small 3D, Large/Small Neon; skins) | Documented | D Low | SRC-00638; I-150 |
| Main window: download list and columns | Main window | File name, size, status, time left, transfer rate, description, Q, last-try date, Parent web page (6.39); column header right-click "Columns"; drag, sort | Documented (exact labels partly) | D Low | SRC-00638; I-147, I-148 |
| Main window: Categories tree | Left pane | Music, Video, Programs, Documents "etc." (General, Compressed per Softpedia only); other tree nodes UNKNOWN (U11); Grabber projects, Queues; add/edit/delete category | Documented / partly third-party | D Low, D | SRC-00638; I-131, I-137 |
| Download context menu | Right-click a download | Add to Queue, Delete from Queue, Properties (documented); Refresh download address (FAQ); other items UNKNOWN (U5) | Partial | D Low | SRC-00638; I-012; I-145, I-146 |
| Menu bar (Tasks, File, Downloads, View, Help, Registration) | Main window | Only "Downloads" named on the vendor page; Tasks > Import > From text file documented; other menu contents UNKNOWN (U5) | Partial | D Low | SRC-00638; I-111; team2 D #5 |
| Options > General | Downloads → Options | Browser integration basic/advanced; per-browser toggles; Add Browser…; IEMonitor module; Keys (force/prevent); run at startup; URL clipboard monitoring; customise download panels | Documented | D Low | SRC-00633 re-read; I-039–I-045, I-054, I-072 |
| Options > File Types | Options | File types taken over; sites excluded (wildcards); address exceptions "Edit list…" | Documented | D Low | SRC-00633 |
| Options > Connection | Options | Connection type/speed; per-server Exceptions table; Download Limits quota "N MB per M hours" (SRC-00633). Default max connections 8, selectable up to 32 (6.18 b8): team2 I-005, sourced to I-NEWS (SRC-00599), I-F8 (SRC-00611, FAQ connections), X-HDG (SRC-00426, third-party) and I-OPT-OLD (SRC-00527, old manual) — **not** stated on SRC-00633 (review F-14). Full dropdown value list UNKNOWN (U1) | Partial | D Low | SRC-00633; I-005 (SRC-00599, SRC-00611, SRC-00426, SRC-00527); I-006–I-008, I-018 |
| Options > Save To | Options | Default folder per category; remember last folder; Temporary Directory | Documented | D Low | SRC-00633; I-024, I-135 |
| Options > Downloads | Options | Download Complete dialog; progress dialog view (normal, minimized, hidden); silent mode; Download File Info start behaviour; queue selection panel; ignore modification time on resume; User-Agent for manual downloads; virus checking (scanner path, parameters, `[File]`) | Documented | D Low | SRC-00633; I-011, I-023, I-126, I-156, I-159, I-161, I-188 |
| Options > Proxy / Socks | Options | Get System; per-protocol proxy; automatic configuration script (PAC); use browser's proxy; bypass list; Use FTP in PASV; proxy login | Documented | D Low | SRC-00633; I-055, I-174–I-180 |
| Options > Site logins | Options | URL + user + password entries per directory; New | Documented | D Low | SRC-00633; I-184 |
| Options > Dial-Up / VPN | Options | Connection, user/password, Save Password, redial count (0 = endless) and interval | Documented | D Low | SRC-00633; I-181 |
| Options > Sounds | Options | Sound file per event, Browse, Play; event list UNKNOWN (U5) | Partial | D Low | SRC-00633; I-170, I-171 |
| Keys dialog | Options > General > Keys | Force key, prevent key (Ctrl / Alt; Ins / Del recommended) | Documented | D Low | I-045 |
| Add URL dialog | Toolbar Add URL | URL with history dropdown; Use authorization (user, password) | Documented | D Low | I-166, I-167 |
| Download File Info dialog | On capture / Add URL | URL, category (+ create category), save as, description, Download Later, Start Download, Cancel; ZIP Preview; start immediately while dialog open | Documented | D Low | I-136, I-143, I-155, I-156 |
| Progress dialog | During download | Progress, average speed, time left, state, resume capability, per-connection segment chart, Pause, Cancel; tab chooser (tab names UNKNOWN, U3) | Partial | D Low | I-157, I-158, I-130 |
| Download Complete dialog | After finish | Open, Open with, Open folder, don't show again, drag icon | Documented | D Low | SRC-00635; I-160 |
| Properties dialog | Context menu → Properties | Save location, URL, description, login, Open, referrer page link | Documented | D Low | SRC-00636; I-140 |
| Delete confirmation | Delete | Checkbox "also delete file" | Documented | D Low | I-138 |
| Scheduler | Toolbar Scheduler | Queues list (Main, Synchronization, custom); start time (once / daily days), stop time, periodic sync interval, retry limit, simultaneous files, post-queue actions (hang up, shut down, sleep, hibernate, force terminate, open file / run program), files list with reorder and drag, Start Now / Start Queue / Stop Queue, wake from sleep | Documented | D Low | SRC-00631; I-114–I-129 |
| Speed limiter | Downloads menu / tray | Turn on, Turn off, Settings; per-download limit; further options UNKNOWN (U4) | Partial | D Low | SRC-00604; I-015–I-017 |
| Site Grabber wizard (4 steps) | Toolbar/Tasks → Grabber | Step 1 start page, login, logout exclusions, templates; Step 2 save location, category, subfolders, link conversion, overwrite; Step 3 depth (site / other sites), scope toggles, JavaScript, page filters; Step 4 file filters, size and path filters, auto-download | Documented | D Low | SRC-00629; I-080–I-099 |
| Grabber main window | After wizard | Toolbar (explore, check, download, add to IDM, update, schedule, statistics), file list, site tree, thumbnails, item actions | Documented | D Low | SRC-00626; I-100–I-103 |
| Grabber settings / scheduler | Grabber window | Files explored at once, simultaneous downloads, link text as description, IE cache lookup; schedule modes, start/stop, periodic sync, completion actions, retry twice | Documented | D Low | SRC-00628, SRC-00627; I-104–I-107 |
| Browser extension: context menu | Right-click in browser | Download with IDM; Download all links with IDM (filter/tick dialog); selected-text links; customisable items | Documented (filter dialog details UNKNOWN, U12) | D Low | I-046–I-049 |
| Browser: "Download this video" panel | Over web players | Format/resolution list, subtitles if configured, disable globally / per site, minimum size | Documented | D Low | SRC-00620; I-060–I-075 |
| Browser: selected-links download panel | Select several links | Floating panel | Documented | D Low | I-050 |
| Clipboard prompt | Copy a matching URL | Start dialog with login fields | Documented | D Low | SRC-00623; board_A §4 #22 |
| Drop target | Tasks > Show drop target / tray | Basket window; links can also be dropped on main window | Documented | D Low | I-162; SRC-00625 |
| Tray icon menu | Notification area | Speed Limiter, drop target entries; classic icon option | Documented | D Low | I-163 |
| Import from text file | Tasks > Import | Scan for URLs, editable list | Documented | D Low | SRC-00632; I-111 |
| Batch download dialog | Tasks > Add batch download | Existence and contents UNKNOWN: not described on the vendor pages read (U2) | NOT INVESTIGATED | — | I-109; board_A §5 |
| Registration dialog; Quick Update | Help / Registration | Serial registration; weekly update check with change list | Documented | D Low | I-213, I-214 |
| Command line | idman.exe | `/d /s /p /f /q /h /n /a`, Unicode; `/skipdlgs` installer switch | Documented | D Low | SRC-00624; SRC-00607 |

## Sections

### 1. Application identity and developer

| Item | Finding | Class | Source |
|---|---|---|---|
| Name | Internet Download Manager (IDM) | D Low | SRC-00598 |
| Developer | Tonec. Vendor footer "Tonec FZE"; Wikipedia "Tonec Inc., an American company" — legal entity unresolved | D Low / D | SRC-00598; SRC-00234 |
| First release | Version 2.8, 2 June 2001 (copyright line from 1999) | D Low | SRC-00599 re-read |
| Implementation | Native C/C++ on Win32; state in registry `HKCU\Software\DownloadManager` | D / E | SRC-00234, SRC-00666, SRC-00606 |
| Android app | None by Tonec; "IDM" apps on Android are unrelated (1DM was renamed from IDM in 2021) | D Low | SRC-00602 |

### 2. Supported platforms

Windows 7, 8/8.1, 10, 11 (32 and 64 bit); Windows on ARM browser integration from 6.42 b1; XP/Vista support ended at 6.41 b2; 98/ME at 6.05. No macOS, Linux, Android or iOS (D Low, SRC-00602, SRC-00599).

### 3. Current version and research date

| Item | Value | Class | Source |
|---|---|---|---|
| Current version | 6.43 Build 18, 4 Nov 2026 (fixes: download panel not appearing, antivirus screen protection hiding it, 403 errors, faster video conversion) | D Low | SRC-00599 re-read 2026-11-18 |
| Previous builds | 6.43 b15 (8 Oct 2026), 6.43 b12 (1 Oct 2026) | D Low | SRC-00599 re-read |
| Cadence | 6.42 line Nov 2023 – May 2026, 64 builds; mostly video-recognition and 403 fixes | D Low | SRC-00599 |
| Version audited | Documentation of 6.43 b18 era; no binary | — | — |
| Research date | 2026-11-18 | — | — |

### 4. Official documentation and sources

Vendor features page (SRC-00598), news / changelog (SRC-00599), options help (SRC-00633), using-IDM pages (SRC-00635–SRC-00638), command line (SRC-00624), scheduler (SRC-00631), grabber pages (SRC-00626–SRC-00630), segmentation (SRC-00634), import (SRC-00632), clipboard and drag-and-drop pages (SRC-00623, SRC-00625), FAQ function/video/site/problem pages (SRC-00600–SRC-00621), buy page (SRC-00500), old options manual (SRC-00527). Third-party: Wikipedia (SRC-00234), Softpedia (SRC-00667), sflorg (SRC-00666), helpdeskgeek (SRC-00426), techjockey (SRC-00673). Not read: vendor pages listed in board_A remediation 9 (grabber Action dialog, other-OS FAQ, category, URL history, scanner setup, takeover prevention, small-HTML problem).

### 5. Complete feature inventory

| Inventory | Rows | Where |
|---|---|---|
| Team 2 IDM rows | 215 (I-001…I-215): about 190 confirmed or likely, about 25 unverified or assumed absent | team2 Part A |
| Board A additions | 4 (credentials in clipboard prompt; drop on main window; queue membership rules; one-file-per-site recipe) | board_A §4 #22–#25 |
| Baseline rows naming IDM | 258 (recounted on the 18:27 rebuild: T2 129, T1 69, T0 60; was T2 128, T1 70); status 246 confirmed, 7 likely, 5 unverified | `baseline_master.csv` |
| Evidence records in the import (proposed) | 258 on 258 features: D 246, E 7, F 5 (provisional; per-row links not carried; rows whose app_id contains DSK-001) | `Feature_Traceability_import.csv` (filter DSK-001) |
| Tier 1 verification (per row, after D-079) | 258: 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED; A 241, E 10, F 7 | `Tier1_Evidence_Verification.csv` |

**Feature counts by category — baseline rows naming IDM (258)**

| Category | Rows | Category | Rows |
|---|---|---|---|
| B4 Site and content capture | 34 | C2 Notifications, widgets, tiles, overlays, dialogs | 8 |
| C1 Main interface and download list | 33 | A2 Protocols and sources | 7 |
| B1 Link capture and adding downloads | 32 | C3 Appearance and personalisation | 7 |
| A1 Download engine | 23 | C5 Settings and profiles | 7 |
| B3 Media and stream download | 20 | C9 Monetisation and distribution | 7 |
| A3 Network | 19 | C6 Security and privacy | 5 |
| A6 Queues and concurrency | 17 | A5 Cloud/hosters/remote/sync | 4 |
| B6 Scheduling and automation | 15 | B5 Post-download processing | 4 |
| C4 File management and storage | 10 | C8 Platform integration and accessibility | 4 |
| B2 Built-in browser | 1 | B7 Hoster/account and captcha | 1 |

**Feature counts by area — team2 rows (215)**: engine 26, protocols 11, browser integration 22, media 20, grabber and batch 34, scheduler and queues 17, files and categories 16, UI 23, notifications 4, network 10, authentication 4, security 4, CLI 13, backup 3, localisation 3, monetisation 5 (team2 A2.1–A2.16 row ranges).

Android feasibility of the 258 baseline rows: high 179, medium 51, low 22, blocked 6.

**Key features (selection)**

| Feature (row) | Description | Status | Class |
|---|---|---|---|
| Dynamic segmentation (I-001–I-004) | Split during download; free connection halves the largest remaining segment; connection reuse; minimum segment guard | Officially documented | D Low |
| Connections (I-005) | Default 8, up to 32 | Officially documented | D Low |
| Per-server exceptions (I-008) | Connection count per site | Officially documented | D Low |
| Refresh download address (I-012) | Reopens page, captures new link, resumes partial file | Officially documented | D Low |
| Download quota (I-018) | N MB per M hours, auto pause/resume | Officially documented | D Low |
| Browser integration (I-038–I-058) | Extension for Chrome/Firefox/Edge (MV3), click monitoring, keys, context menus, panels, exclusions | Officially documented | D Low |
| Video panel (I-060–I-075) | Format list, TS/HLS, A+V merge, TS→MP4, MKV, AV1, 4K/8K, live stop-and-save, subtitles | Officially documented | D Low |
| Site Grabber (I-080–I-108) | Crawler with 4-step wizard, filters, templates, link conversion, scheduling | Officially documented | D Low |
| Queues and scheduler (I-114–I-129) | Main, synchronisation and custom queues; times; retries; post-actions; wake from sleep | Officially documented | D Low |
| Proxy and auth (I-174–I-186) | Per-protocol, SOCKS, PAC, bypass, Basic/Negotiate/NTLM/Kerberos/Digest, site logins | Officially documented | D Low |
| Virus scan hook (I-188) | Run scanner after download | Officially documented | D Low |
| CLI (I-192–I-202) | 8 switches + silent installer | Officially documented | D Low |

### 6. Advanced features

Dynamic segmentation with connection reuse; per-server connection exceptions; download quotas; synchronisation queue (re-download changed files); Site Grabber with depth per site, JavaScript processing, link rewriting and project scheduling; advanced (network-level) integration capturing downloads from any application; PAC scripts and browser-proxy reuse with automatic fallback (6.35); NTLM/Kerberos/Negotiate auth; set file date from server; temporary directory; wake from sleep for queues (D Low, I-001–I-008, I-018, I-041, I-055, I-080–I-107, I-115, I-128, I-176, I-185).

### 7. Small features and settings

Ignore file-modification time on resume (I-011); duplicate-link dialog (I-019); Unicode file names (I-144); ZIP preview before download (I-143); start data while dialog open (I-156); double-click action (I-165); taskbar progress (I-164); URL history (I-166); minimum size for video button (I-074); "Parent web page" column (I-147); classic tray icon (I-163); Tell a Friend (I-169).

### 8. Hidden or less obvious capabilities

| Capability | Evidence | Class |
|---|---|---|
| Force / prevent keys (Ctrl-click, Alt-click; Ins / Del) | I-045 | D Low |
| Subtitle capture by adding SRT/VTT or `*` to panel file types | I-073 | D Low |
| One-file-per-site recipe: dedicated queue with 1 file + 1-connection exception | board_A §4 #25 | D Low |
| Grabber retries only twice; move to main queue for unlimited | I-107 | D Low |
| Concurrency and shutdown options do not apply to manually started downloads | I-129 | D Low |
| Third-party extensions may not drive the CLI | I-201 | D Low |
| Credentials entry in clipboard prompt | board_A §4 #22 | D Low |

### 9. Download engine technologies (engines embedded)

| Component | Finding | Class | Source |
|---|---|---|---|
| Download engine | Tonec's own native engine (C/C++, Win32); dynamic segmentation design documented by the vendor | D Low (design) / D (language) | SRC-00634; SRC-00234 |
| Transport | HTTP, HTTPS with TLS 1.3 (6.37), HTTP/2 (6.43 b10), FTP, MMS, RTMP; IPv6 (6.26) | D Low | SRC-00599 |
| Browser capture | Browser extension "IDM Integration Module" (Chrome MV3), IEMonitor module, network-level advanced integration | D Low | I-039, I-041, I-043 |
| Media processing | Built-in TS→MP4 conversion, A+V merge, MKV muxing; which library is used is UNKNOWN (closed source; NOT INVESTIGATED) | D Low / F | I-064–I-068 |
| Third-party libraries | NOT INVESTIGATED (no binary reading) | — | — |

### 10. Supported protocols and file types

HTTP, HTTPS, HTTP/2, FTP (passive mode), MMS, RTMP (legacy), IPv6, HTTP 308 redirects (D Low, I-027–I-034). Not supported: BitTorrent ("for legal reasons", D Low, I-036). SFTP, magnet, ed2k, metalink: not mentioned on the vendor site (F, I-037). MPEG-DASH not named explicitly (F, I-077). File types taken over are an editable extension list (D Low, I-051). Video formats: TS, MP4, MKV, AV1, 4K/8K recognition (D Low, I-064–I-070).

### 11. Browser integrations

Extension for Chrome, Firefox, Edge (Chrome MV3 since 6.42 b42); supported browsers include Edge, Chrome, Firefox, Opera, IE, Safari and "all other popular browsers"; Add Browser for any executable; basic vs advanced integration; per-browser toggles; click monitoring by extension list; site and address exclusions with wildcards; force/prevent keys; context menus (single link, all links, selected text); selected-links panel; HTTPS capture in Chrome (6.18); hoster capture rules; Google Drive downloads; use browser's proxy; video panel over web players (D Low, I-038–I-058, I-060–I-075). No built-in browser (I-059).

### 12. Automation capabilities

Scheduler with multiple queues, start/stop times on chosen days, periodic synchronisation, retry limits, simultaneous files per queue, post-queue actions (hang up, shut down, sleep, hibernate, terminate processes, open file / run program), wake PC from sleep, start queues on launch (D Low, I-114–I-128); Grabber project scheduler (I-105–I-106); command line (I-192–I-200); quota pause/resume (I-018). No scripting or plug-in API documented; COM API unverified (F, I-203).

### 13. User interface and customization

Classic Win32 window with categories tree, customisable columns, toolbar styles and downloadable skins, dark mode (6.37 b8), fonts and Windows text scaling (6.40), high DPI (6.18), search bar (6.39), silent mode, drop target, tray menu, taskbar progress (D Low, I-147–I-168). Languages: 30+ named incl. Arabic, Farsi, Hebrew (RTL); community translation (D Low, I-208–I-210). Criticised as old-fashioned (D, SRC-00234 quoting Softpedia).

### 14. Performance characteristics

No measurement exists. Vendor claims "up to 8 times" (page body) and "up to 5 times" (meta description of the same page) (D Low, inconsistent; SRC-00598, SRC-00634). Positions saved several times per minute (D Low, I-009). Large-list sorting sped up in 6.41 b14 (D Low, I-021). Known slow assembly at 99 % on large files (D Low/D, I-004; A3 #8). No IDM measurement is planned; DT-004 covers Android apps only.

### 15. Security and privacy (six essential considerations only, §24)

| Consideration | What IDM documents | Class | Source |
|---|---|---|---|
| Secure credential storage | Site logins list and saved dial-up password; storage location UNKNOWN (registry-based settings suggest registry storage; not documented) | D Low / F | I-184, I-181, I-205 |
| Safe network connections | TLS 1.3 support (6.37); certificate-validation behaviour NOT documented | D Low / F | I-028 |
| Authentication compatibility | Basic, Negotiate, NTLM, Kerberos, Digest; per-download credentials; site logins scoped by directory; browser cookies and session via extension | D Low / E | I-184–I-187 |
| Basic data protection | Vendor states no adware/spyware; no ads; registry storage | D Low | I-190, I-215 |
| File integrity verification | No MD5/SHA verification in vendor documentation (assumed absent) | F | I-191 |
| Safe archive extraction | Not applicable: IDM does not extract archives (ZIP preview lists contents only) | D Low | I-143 |

Additional fact recorded (not researched further, §25): post-download virus-scan hook (I-188).

### 16. Offline capabilities

Site Grabber can mirror a site for offline browsing with link conversion (D Low, I-080, I-089). The application needs a licence after the 30-day trial; licence check behaviour offline UNKNOWN.

### 17. Limitations (and user complaints)

| # | Limitation / complaint | Source | Class |
|---|---|---|---|
| 1 | Windows only | SRC-00602, SRC-00673, SRC-00666 | D Low / D |
| 2 | No BitTorrent (legal reasons) | SRC-00609 | D Low |
| 3 | Paid after 30-day trial; no free tier | SRC-00500, SRC-00673 | D Low |
| 4 | Constant updates chasing video-site and 403 breakage | SRC-00599 | D Low |
| 5 | Video panel fragility (not shown, wrong position, only 360p, fragments, TS instead of MP4) | SRC-00599, SRC-00621 | D Low |
| 6 | No playlist or bulk video capture; grabber does not work on streaming video | SRC-00620, SRC-00673 | D Low / D |
| 7 | Google Drive video and view-only files cannot be downloaded | SRC-00601 | D Low |
| 8 | Stuck at 99 % / slow rebuilding of temp parts; needs contiguous free space | SRC-00613, SRC-00666 | D Low / D |
| 9 | Security-software conflicts (resume, panel, Controlled Folder Access) | SRC-00614 | D Low |
| 10 | Unwanted takeover of downloads; duplicate dialogs | SRC-00613 | D Low |
| 11 | Speed limiter is per download, no true global cap | SRC-00604 | D Low |
| 12 | Concurrency limit applies only inside queues | SRC-00610 | D Low |
| 13 | Registry-based settings; migration needs registry export and identical paths | SRC-00606 | D Low |
| 14 | Old-fashioned UI | SRC-00234 | D |
| 15 | Proxy/VPN mismatches cause 403 / "not permitted" | SRC-00617 | D Low |
| 16 | Grabber retries only twice | SRC-00627 | D Low |

### 18. Missing features

BitTorrent, magnet, metalink, SFTP (D Low / F); checksum verification (F); cloud sync or backup (F); remote control or mobile companion (absence, team2 A3 #18); built-in browser (D Low, I-059); official Android, macOS, Linux versions (D Low).

### 19. Pricing and licensing

| Item | Finding | Class | Source |
|---|---|---|---|
| Licence | Proprietary | D Low | SRC-00500 |
| Prices | 1 PC: USD 11.95 per year or USD 24.95 lifetime; 2+ PCs: USD 9.95 per year or USD 19.95 lifetime per PC | D Low | SRC-00500 (Board A verified) |
| Trial | 30 days, all features, no email or card | D Low | SRC-00598 |
| Registered-only feature | Delete Completed | D Low | I-139 |
| Ads, SDKs, analytics | No ads (vendor); no adware/spyware claim; third-party SDKs and analytics NOT INVESTIGATED (no binary reading) | D Low / — | I-190, I-215 |
| Updates | Weekly check with change list and confirmation | D Low | I-214 |

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Dynamic segmentation with connection reuse — the reference design | Windows only, no Android version |
| Deep browser integration and video panel across browsers | No BitTorrent, no checksum |
| Multiple queues, sync queue, post-actions, quotas | Per-download speed limit only; concurrency only in queues |
| Site Grabber (mirroring, filters, scheduling) | Registry settings, no one-click backup |
| Proxy/auth depth (PAC, NTLM, Kerberos) | Constant breakage-fix builds; panel fragility |
| Refresh download address for expired links | Paid only after trial |
| Command line and silent install | Old-fashioned UI |

### 21. Features worth adopting

Dynamic segmentation and connection reuse; refresh download address; download quota per time window; per-server connection exceptions; multiple named queues with own concurrency, schedules and post-actions; synchronisation queue (ETag / Last-Modified re-check); site exclusion and address exception lists; force/prevent equivalents (long-press, per-site rules, quick toggle); ZIP preview via range requests; Site Grabber with depth, filters and templates; credentials scoped by URL path; parent-web-page column; set file date from server; Arabic and RTL support as baseline (team2 Part C rows 1–23 as guidance).

### 22. Features worth improving

Speed limiter → hierarchical global + per-queue + per-download (ADR-017); concurrency that applies to all downloads; settings in a portable, exportable format instead of the registry; checksum verification; playlist / bulk media capture; resilient video capture less dependent on site-specific fixes.

### 23. Features not worth implementing

Dial-up / VPN redial and "hang up modem" actions (I-181, I-182) — obsolete and not applicable on Android; Windows shutdown / hibernate actions (need root or Shizuku on Android; team2 Part C #11); IEMonitor and legacy player panels (WMP, RealPlayer, Silverlight, FLV; I-043, I-076); MMS and RTMP (low value, team2 Part C #24); Windows toolbar skins (I-150); external command-line virus scanner hook (no general CLI scanners on Android, team2 Part C #9). Recorded, not removed from the baseline (§12).

### 24. Technical feasibility on Android

| Aspect | Finding | Source |
|---|---|---|
| Baseline view | 258 rows: high 179, medium 51, low 22, blocked 6; tiers T2 (desktop only) 128, T1 70, T0 60 | `baseline_master.csv` |
| Android constraints that change IDM features (analyst guidance, not product-sourced) | Capture from any app: VpnService (TLS limits visibility) or AccessibilityService, both Play-restricted but possible for a direct APK; hotkeys → long-press/tiles; queue scheduling → exact alarms + WorkManager + battery-optimisation exemption; shutdown/hibernate → not possible without root; dial-up → network/SSID/metered rules; PAC → needs a JS evaluator; Kerberos rarely practical; drop target → share sheet / drag-and-drop in multi-window and DeX | team2 Part C #2–#17 (marked unsourced there) |
| Engines | IDM's own engine is closed source and Windows-native; nothing is reusable. Our ADR-002 / ADR-003 (OkHttp 5 transport, own segmentation, HTTP/1.1 multi-connection segments) re-implement the documented dynamic-segmentation behaviour | ADR-002, ADR-003 |
| Consistency with Phases 8–10 | No disagreement found. ADR-013 (aria2-compatible local RPC) covers IDM's CLI role on Android; ADR-019 (proxy stack) covers proxy depth; ADR-017 covers the speed-limiter improvement | ADR-013, ADR-017, ADR-019 |
| Distribution | D-077 (no Google developer registration) makes the VpnService / AccessibilityService capture options available without Play policy review; risks are recorded, not decided here | D-077 |

## Conflicts between sources

| # | Conflict | Sources | Status |
|---|---|---|---|
| C1 | Legal entity Tonec FZE vs Tonec Inc. | SRC-00598 vs SRC-00234 | OPEN |
| C2 | Speed claim "up to 8 times" vs "up to 5 times" on the same page | SRC-00598 | Recorded both |
| C3 | Queues "unlimited" vs no limit stated | I-116; board_A §3 #8 | Corrected: "additional queues can be created; no limit stated" |
| C4 | Toolbar "Grabber" button | I-149 vs SRC-00638 re-read | Corrected: not in vendor list |
| C5 | Predefined categories General and Compressed (Softpedia) vs vendor "Music, Video, Programs, Documents etc." | I-131; SRC-00638 | Third-party only for General, Compressed |
| C6 | Batch-from-clipboard dialog (I-110) vs vendor clipboard page describing single-URL monitoring | board_A §3 #9 | Downgraded to F |
| C7 | Connection advice 16/32 (new FAQ) vs 4–8 (old manual) | I-005 | Old manual obsolete |
| C8 | Third-party claim that IDM cannot pause/resume | SRC-00673 vs SRC-00598 | Disregarded (vendor documents resume) |
| C9 | Speed limiter "off by default" not stated on cited page | board_A §3 #12 | Marked likely (E) |

## Unknowns and investigation tasks

No device-test request applies to IDM (DT-001, DT-002, DT-004 are Android-only). The items below need a Windows trial install, which board_A remediation 8 ordered and which has not been done; no new request is invented here — the gap is reported for the PM to decide.

| # | Unknown | Status |
|---|---|---|
| U1 | Connection dropdown values, timeout and retry defaults | UNKNOWN — needs trial install (board_A remediation 8); no values from recollection are recorded |
| U2 | Batch-download dialog; batch from clipboard; list export and its file format | UNKNOWN — investigation task (not on the vendor pages read) |
| U3 | Progress-dialog tab names; per-download completion actions | UNKNOWN |
| U4 | Speed-limiter units and further limiter options | UNKNOWN |
| U5 | Sound event list; full menu bar and download context menu | UNKNOWN |
| U6 | MPEG-DASH by name; DRM stance | UNKNOWN (DRM never researched as functionality, §8) |
| U7 | COM/SDK API; maximum queues and files per queue | UNKNOWN |
| U8 | Legal entity; refund policy | UNKNOWN |
| U9 | Credential storage location; TLS certificate validation behaviour | UNKNOWN |
| U10 | Vendor pages not yet read (board_A remediation 9) | NOT INVESTIGATED |
| U11 | Category-tree nodes beyond Music, Video, Programs, Documents | UNKNOWN |
| U12 | "Download all links" filter dialog contents | UNKNOWN |
| U13 | The 23 Tier 1 NOT FOUND rows (see Tier 1 section) | UNKNOWN for IDM |

## Tier 1 evidence verification (replaced 2026-11-18; file rewritten 18:25, relabelled under D-079)

The earlier text of this section ("all 258 rows NOT CHECKED, class F, Low") described the 17:58 state of the file and is withdrawn (review F-03). Current state of `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` for IDM:

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 228 | Vendor help, FAQ and version-history pages read directly by the Verifier on 2026-11-18 (251 rows with a direct read) |
| NOT FOUND | 23 | A-0029, A-0117, A-0270, A-0290, A-0496, A-0542, B-0034, B-0043, B-0122, B-0367, B-0384, B-0425, B-0426, B-0594, B-0595, B-0653, C-0167, C-0183, C-0224, C-0287, C-0356, C-0386, C-0388 — carried as **UNKNOWN** for IDM (U13); absence on the pages read is not proof of absence |
| NOT CHECKED | 7 | A-0419, C-0469, C-0472, C-0494, C-0498, C-0499, C-0500 (no source read; several are out of scope: payment) |
| Classes (after D-079) | A 241, E 10, F 7 | The 10 E rows rest only on the vendor features page (marketing, D-079(4)) |
| Confidence | High 200, Medium 46, Low 12 | — |

This dossier's own re-reads (news page, Options help, Using-IDM page) agree with the CSV.

## Coverage statement

Checklist lines inspected: 6 INSPECTED, 11 PARTIAL, 1 NOT INVESTIGATED (line 16) of 18 · Features by evidence class (per row, Tier 1 CSV after D-079): A 241 / B 0 / C 0 / D 0 / E 10 / F 7 (total 258); the import's provisional classes (D 246, E 7, F 5) are superseded for these rows by the verified per-row classes · Tier 1 verification: 251 of 258 rows checked — 228 CONFIRMED, 23 NOT FOUND, 7 NOT CHECKED · Open questions: 13 (U1–U13); conflicts 9 (2 open). Coverage is of documented features; it is not a claim of 100 % of IDM's features.

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-03 stale Tier 1 section; F-07 memory-sourced F rows; F-10 line 13; F-14 source attribution; trial-install gap |
| Correction round (author side) | 2026-11-18 | Conditions applied except the trial-install decision (PM / sponsor) | Re-check by a reviewer other than the author still required (§15, review F-20) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED WITH CONDITIONS. 14 claims checked, 0 failed. **Confirmed (WebFetch, class D reads):** (1) 6.43 Build 18, released Nov 04, 2026, with the four fixes listed in §3; (2) 6.43 b15 Oct 08, 2026 and b12 Oct 01, 2026; (3) version 2.8 released June 2, 2001; (4) 6.18 Build 8 "support up to 32 simultaneous connections per download"; (5) the Options dialog lists nine tabs, General through Sounds (the page also says "seven tabs", an inconsistency within the vendor page); (6) the Download Limits quota; (7) the automatic configuration script (PAC); (8) redials "0 - endlessly". **Confirmed (project files):** (9) Tier 1 228 CONFIRMED / 23 NOT FOUND / 7 NOT CHECKED; (10) classes A 241 / E 10 / F 7; (11) confidence High 200 / Medium 46 / Low 12; (12) 251 DIRECT reads; (13) the 23 NOT FOUND and 7 NOT CHECKED ids exactly as listed; (14) import records whose app_id contains DSK-001: 258 (D 246, E 7, F 5) | V-01 (Medium): D-090 verbatim-read record for the vendor pages behind the 241 class A rows, or reclass them D Low (owner: Team B / Tier 1 CSV owner). Board-tracked gap: IDM trial-install decision (PM / sponsor) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: Tier 1 section replaced with the current CSV result (228 / 23 / 7; A 241, E 10, F 7); memory-sourced F values removed and turned into UNKNOWN tasks (U1, U2, U4, U5 reworded; U11–U13 added; batch-download dialog row → NOT INVESTIGATED); line 13 → PARTIAL; Options > Connection "8 default, up to 32" re-attributed to I-005's sources; evidence convention restated under D-079 (features page E); master recount on the 18:27 rebuild (T2 129, T1 69, T0 60); header, Arabic note and review record updated. Not fixed here: the trial-install gap (board_A remediation 8) needs a PM / sponsor decision | Review F-03, F-07, F-10, F-14; D-079 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Class A labels resting on vendor pages read only through summaries relabelled to class D, confidence Low per D-090: 109 table cells and 18 prose labels; D-090 note added under the evidence-class convention. Verification results not changed | Audit depth checklist; screen inventory; §1, §3, §5, §17 and other tables; §2, §8–§10, §13, §14, §16, §18 prose; convention paragraph |
