# Application Dossier — Free Download Manager (desktop, FDM 6) — DOCUMENTATION-ONLY SHORT FORM

> **Short-form, documentation-only dossier — no build examined.** Re-classed on 2026-11-18 (Phase 2 correction round) on the recommendation of independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md` §5, finding F-08). As a full Tier 1 audit this dossier stays **REJECTED — FURTHER WORK REQUIRED**. It is **not counted as an audited application** in any coverage figure (Research_Standards §11); status reports and the Phase 2 gate must list it separately from the audited applications. Checklist coverage is "0 INSPECTED by design". **If FDM desktop remains a Tier 1 application after the Phase 1 gate, a full audit (installed desktop build examined, by a desktop-capable reviewer or from vendor support material) is required before Wave 1 closes** (task T-D3-01, Board-tracked gap).
>
> Definition used here (IR-03 §5 condition 7): *short form* = full evidence, condensed presentation (AND-005, DSK-008); *documentation-only* = no product build examined; evidence is vendor pages, third-party pages and shared-code readings only (this dossier).

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **short-form documentation-only dossier — no build examined** |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams"); verifier Team K (Team Registry) |
| Date | 2026-11-18 |
| Status | DOCUMENTATION-ONLY (re-classed 2026-11-18). IR-03 verdict: REJECTED as a full audit; re-class recommended and acceptable WITH CONDITIONS. Conditions 1, 3, 4, 5, 6 applied in this file; conditions 2 and 7 need other owners (see Correction log). Re-check by a reviewer other than the author pending (§15). Not counted as an audited application |
| Inputs used | `team3_desktop.md` §1.6, §2, §3, §5; `board_B_review.md`; `fdm_android_apk.md` §1, §5 (desktop QML compiled into the Android library — caveat below); `baseline_master.csv` rows naming "FDM", "FDM (desktop)", "FDM (legacy)", "FDM (legacy 3.9)"; official pages fetched 2026-11-18 (S5–S8) |
| Limits | No desktop build was downloaded, installed or read. No official settings reference for FDM 6 exists (S2 line 7, S1 §5 item 4). The desktop QML evidence comes from the **Android** APK 6.36.0, where the desktop interface is compiled in but never loaded; it shows what the shared code base contains, not what a given desktop release shows on screen. `Tier1_Evidence_Verification.csv` now holds 49 FDM desktop rows; its result is carried in the Tier 1 section below. SRC and EV IDs not yet assigned; local labels S1–S10 are used |

**ملخص عربي.** (تصحيح 2026-11-18: أُعيد تصنيف هذا الملف «ملفاً مختصراً قائماً على التوثيق فقط — لم تُفحص أي نسخة»؛ لا يُحتسب تطبيقاً مدقَّقاً، ويبقى مرفوضاً كتدقيق كامل؛ وإذا بقي FDM لسطح المكتب ضمن الفئة الأولى بعد بوابة المرحلة الأولى فيلزم تدقيق كامل قبل إغلاق الموجة الأولى. نتيجة التحقق Tier1: ‏37 مؤكَّد، 11 غير موجود، 1 لم يُفحص من 49.) هذا ملف تدقيق FDM لسطح المكتب (ويندوز وماك ولينكس)، الإصدار 6.36.0 حسب صفحة التحميل الرسمية. لم نثبّت النسخة المكتبية ولم نقرأها؛ الأدلة من صفحة الميزات الرسمية، وتقرير الفريق 3، ومراجعة المجلس B، ومن واجهة سطح المكتب (ملفات QML) الموجودة داخل مكتبة تطبيق أندرويد 6.36.0 — وهذه تُستخدم دليلاً على سطح المكتب مع تحفّظ واضح: هي شيفرة مشتركة، وليست مشاهدة لنسخة مكتبية. أهم ما يميّز FDM المكتبي: الوسوم (Tags) مع مجلدات افتراضية، والتصدير والاستيراد (قوائم وإعدادات)، وربط مضاد الفيروسات، ونظام الإضافات (Add-ons) بملفات ‎.fda‎ وبيئة Python/Deno، والتقاط التحميلات من المتصفحات مع استثناءات، واختيار جودة الفيديو والترجمات، والإيقاف التلقائي للجهاز، ومراقبة مجلد ملفات التورنت، والتحكم عن بُعد من أندرويد. الثغرات الكبرى: لا مرجع رسمي للإعدادات، ولا سجل إصدارات كامل، ولا قياسات أداء.

Application ID: DSK-003 · Team: B · Lead Analyst: B-T1 (overnight fast-track agent) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: 2B (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT — DOCUMENTATION-ONLY SHORT FORM (not an audited application)

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED AS A DOCUMENTATION-ONLY DOSSIER, WITH CONDITIONS. 10 claims checked, 0 failed. Sources: the desktop QML in `/home/claude/apk_out/fdm/extracted/qrc/`, `fdm_android_apk.md`, `Tier1_Evidence_Verification.csv`, and one WebFetch of the official download page, which counts as class D (D-090). Labels: the documentation-only label conforms to D-082(3), D-086 and D-087: 0 INSPECTED, PARTIAL lines rest on class A, D or E, and the dossier is excluded from the audited count. D-079(3) conforms (desktop QML D Low). Conditions: the banner should cite D-082(3) / D-086 / D-087 and `_Dossier_Template.md` in place of the IR-03 working definition (V-01). D-090: S5 (download page), S7 (blog) and S8 (privacy policy) are class A but were read by fetch, so they should be class D Low unless re-read verbatim (V-02). The full desktop audit (T-D3-01) remains a Board-tracked gap.**

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Board ruling D-079 applies (Decision_Log) | — |
| Vendor download page (versions, platforms), release posts on the vendor blog (S7), privacy policy (S8) | **D, confidence Low** (D-090: read by fetch, no verbatim read recorded; class A under D-079(4) only after a verbatim read; applied by PM-1, 2026-11-19, for IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 7) and gate-record condition V-01) |
| Vendor features page (S6) and other marketing claims, store listings | E (D-079(4)) |
| Desktop QML compiled into the Android APK 6.36.0 (S3) | **D, confidence Low** (D-079(3)), with the caveat "shared code base, not observed in a desktop build"; the same QML is class D in AND-006 for the Android product (D-079(1)) |
| Independent review or encyclopaedia (Wikipedia, TechSpot, TechRadar via team3) | D |
| team3 row marked "unverified" | F |

## Sources

| Label | Source | Version covered | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/team3_desktop.md` §1.6 (rows with sources F-FEAT, F-WIKI, F-TS, F-BLOG, J-TR), §2 matrix, §3 complaints, §5 item 4 | 6.x; legacy 3.9 | 2026-11-18 |
| S2 | `/home/claude/research/board_B_review.md` (rows 16–17, recommendation 3, line 7) | — | 2026-11-18 |
| S3 | `/home/claude/research/fdm_android_apk.md` §1 (554 QML files, 281 desktop), §5 (desktop-only items) | Android 6.36.0.7132 library | 2026-11-18 |
| S4 | `/home/claude/out/baseline_master.csv` rows naming FDM desktop (49 rows; recounted on the 18:27 rebuild, unchanged) | — | 2026-11-18 |
| S11 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM desktop rows, after the D-079 relabel of 2026-11-18) | — | 2026-11-18 |
| S5 | https://www.freedownloadmanager.org/download.htm | 6.36.0 and older builds | 2026-11-18 |
| S6 | https://www.freedownloadmanager.org/features.htm | Names 6.35 | 2026-11-18 |
| S7 | https://www.freedownloadmanager.org/blog/ (first page only) | 6.29, 6.31, 6.34 | 2026-11-18 |
| S8 | https://www.freedownloadmanager.org/privacy.htm (undated) | — | 2026-11-18 |
| S9 | https://en.wikipedia.org/wiki/Free_Download_Manager, https://www.techspot.com/downloads/231-free-download-manager.html, https://www.techradar.com/best/free-download-manager?artc_pg=2 | as cited by team3 (not re-read here) | 2026-11-18 (team3) |
| S10 | `AND-006_Dossier.md` (FDM Android) | 6.36.0 | 2026-11-18 |

Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00049; S2 SRC-00027; S3 SRC-00031; S4 SRC-00066; S5 not registered; S6 SRC-00587; S7 SRC-00586; S8 not registered; S9 SRC-00229 (Wikipedia), SRC-00677 (TechSpot), SRC-00675 (TechRadar); S10 and S11 are project files.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: feature names only; no screenshots or layout of the 6.x main window | E, D Low | S1, S3 §5, S6 |
| 2 | Every settings screen and submenu | PARTIAL: settings named in desktop QML (S3 §5) with caveat; no official reference | D Low | S3 §5; S2 line 7 |
| 3 | Advanced and expert settings | NOT INVESTIGATED: no source lists them | — | — |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED | — | — |
| 5 | Task details and context menus | NOT INVESTIGATED: desktop context menus are only assumed to match Android and were not verified; the standalone per-download window has one third-party source (TechSpot) only (review F-08, condition 3) | D (window only) | S1 (F-TS); S3 §5 |
| 6 | Queue management and scheduling | PARTIAL: scheduler start / stop, program launch, shutdown; user-defined list ordering (QML) | D, D Low | S1 (F-WIKI, F-TS); S3 §5 |
| 7 | Browser integrations and extensions | PARTIAL: official Firefox extension (Wikipedia); capture rules in QML (skip domains / extensions, minimum size, INSERT-key bypass) | D, D Low | S1; S3 §5 |
| 8 | Protocols and file formats | PARTIAL: HTTP(S), BitTorrent, magnet confirmed; FTP / SFTP / HLS from shared engine modules only; legacy RTSP / MMS / FLV | D, D Low | S1; S3 §3; S10 §10 |
| 9 | Import and export | PARTIAL: export all / selected / completed (own format, CSV, URL list), import downloads, export / import settings — QML only | D Low | S3 §5 |
| 10 | Notifications and background behavior | PARTIAL: system tray and Dock options; Dock progress (TechSpot) | D, D Low | S1 (F-TS); S3 §5 |
| 11 | Error handling and recovery | NOT INVESTIGATED for desktop (Android error catalogue in S10 comes from the shared translation files and may apply) | — | — |
| 12 | Advanced configuration | NOT INVESTIGATED | — | — |
| 13 | Accessibility and customization | PARTIAL: languages (24 per vendor, 30 per Wikipedia); columns, compact view (QML) | E, D, D Low | S6; S1; S3 §5 |
| 14 | Developer APIs and integrations | PARTIAL: add-on system (.fda, Python / Deno dependencies); remote-access server for the Android client; no public API documentation found | E, D Low | S6; S3 §5 |
| 15 | Release-note-only features | PARTIAL: 6.16.2 items (TechSpot), 6.29 / 6.31 / 6.34 teasers (truncated) | D Low, D | S7; S1 (F-TS, F-BLOG) |
| 16 | Documentation, source code or testing discoveries | PARTIAL: desktop QML inside the Android library (caveat) | D Low | S3 |
| 17 | Release history | PARTIAL: download page lists 6.36.0, 6.30.3, 6.24, 5.1.38, 3.9.7; blog first page lists 6.29, 6.31, 6.34; blog pages 2–24 not read | D Low | S5, S7 |
| 18 | Developer documentation | NOT INVESTIGATED: none found | — | — |

## Screen and setting inventory

All desktop screens below are named from the desktop QML in the Android library (S3 §5) unless another source is given. None was seen on screen. Status therefore PARTIAL at best.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Main window and download list | Application start | Columns; compact view; user-defined ordering; tags | PARTIAL | D Low | S3 §5 |
| Per-download standalone window | Open a download | Progress window; option to launch file automatically on completion (6.16.2) | PARTIAL | D Low | S1 (F-TS); S3 §5 |
| Tags editor | Tag menu | Add tag, Edit tag, colour, extensions auto-assigned, per-tag default folder, Untag | PARTIAL | D Low | S3 §5 |
| Export dialog | Menu → Export | Export all / selected / completed; own format, CSV, list of URLs | PARTIAL | D Low | S3 §5 |
| Import dialog | Menu → Import | Import downloads; import settings | PARTIAL | D Low | S3 §5 |
| Antivirus settings | Settings | Select antivirus, path, arguments with `%path%`, automatic check after download | PARTIAL | D Low | S3 §5 |
| Add-ons page | Menu → Add-ons | Install from `.fda`, automatic add-on updates, dangerous-permission warnings, Python and Deno dependency installers, "Allow add-ons to use web browser cookies" | PARTIAL | D Low | S3 §5; S6 (add-on support, E — features page) |
| Browser integration settings | Settings | Capture from desktop browsers; skip domains; skip extensions; minimum size; INSERT-key bypass | PARTIAL | D Low | S3 §5 |
| Add download (media) | Add a supported media URL | Quality; Max. video quality; File type Video / Audio; Download subtitles + language list; Add dates to file names; Language for batches | PARTIAL | D Low | S3 §5 |
| Power options | Settings / menu | Auto shutdown (Shutdown / Sleep / Hibernate); prevent sleep for non-resumable downloads | PARTIAL | D Low | S3 §5; S1 (F-WIKI scheduler shutdown) |
| Torrent settings (desktop extras) | Settings → BitTorrent | Monitor folder for new .torrent files; delete .torrent after finish; default torrent client and magnet association (plus the Android BitTorrent options of S10, assumed shared — not verified) | PARTIAL | D Low | S3 §5 |
| Remote access (server side) | Preferences | "Remote access to FDM is enabled"; ID and QR code shown for the Android app | PARTIAL | D Low | S3 §5; S10 FDM-0271 |
| Update dialog and What's new | On update | Update dialog; What's new | PARTIAL | D Low | S3 §5 |
| Create portable version | Menu | Create portable version | PARTIAL | D Low | S3 §5 (feature flag CreatePortableVersion also registered in the Android build, S3 §2) |
| System tray and Dock options | Settings | Tray, Dock; Dock progress bar (macOS) | PARTIAL | D Low | S3 §5; S1 (F-TS) |
| Customize sounds dialog | Settings | Sound per event | PARTIAL | D Low | S3 §5 |
| Traffic limits, Downloads, Network, Advanced settings pages | Settings | Assumed to match the Android pages of S10; NOT verified for desktop | NOT INVESTIGATED | — | — |
| Scheduler | Menu or download | Start / stop downloads, launch programs, shut down at set times | PARTIAL | D | S1 (F-WIKI, F-TS) |
| Feature-voting page (web, not app) | freedownloadmanager.org | Public feature voting | PARTIAL | D Low | S5 news headline; S1 |

## Sections

### 1. Application identity and developer

Free Download Manager, desktop edition. Vendor: same company as AND-006 (team4 names SoftDeluxe, Inc. for the Android listing; the desktop publisher name was not re-read). First released 2004 (S1, Wikipedia, D). Claims 180 million users (S1, vendor claim, E). Shares its download core with the Android app (S3 §3, `libvmsclshared`).

### 2. Supported platforms

| Platform | Current package | Source |
|---|---|---|
| Windows 11 / 10 | 6.36.0, 64-bit, 50 MB, also on Microsoft Store | S5 (D Low) |
| Windows 8.1 / 8 / 7 | 6.24 (64- and 32-bit); 5.1.38 also offered | S5 (D Low) |
| Windows XP | 3.9.7, 32-bit | S5 (D Low) |
| macOS | 6.36.0 DMG for ARM (57 MB) and Intel (60 MB); 6.30.3 for macOS 12; 6.24 for 10.12–11; 5.1.38 for 10.11 | S5 (D Low) |
| Linux | 6.36.0 DEB or Flathub (40 MB); 6.24 DEB for Ubuntu 20.04 and earlier | S5 (D Low) |
| Android (separate app) | See AND-006 | S5, S10 |

### 3. Current version and research date

6.36.0 per the download page (S5, D Low). The features page still says "Version 6.35 — now available" (S6). Research date 2026-11-18.

### 4. Official documentation and sources

Features page (S6), download page (S5), news blog (S7, first page), privacy policy (S8), support page `freedownloadmanager.org/support.htm` (linked from the app, not fetched), public feature-voting page (S5 headline). No user manual, settings reference or developer documentation for FDM 6 was found (S1 §5 item 4; S2 line 7). Board B recommendation 3 asks for the settings list from the installed application or support site; this dossier closes that only partially, through the desktop QML caveat.

### 5. Complete feature inventory

Feature IDs are master-list IDs (S4) where one exists; "QML-n" marks desktop-QML items without a master row. EV IDs: not assigned.

| Feature ID | Description | Status | Class | Source |
|---|---|---|---|---|
| A-0001 | Segmented multi-connection download ("Parallel connections. Faster transfers.") | Stated on the vendor features page (E), not independently verified | E | S6 |
| A-0046 | Pause / resume / restart; resume of interrupted transfers | Stated on the vendor features page (E), not independently verified | E | S6 |
| A-0292, A-0294 | Built-in BitTorrent client; magnet links (libtorrent per Wikipedia) | Stated on the vendor features page (E), not independently verified | E, D | S6, S1 |
| A-0343, A-0345 | Torrent file / folder selection and priorities | Advertised but unclear (shared core) | D | S4 |
| A-0380 | Enable / disable seeding and scope | Advertised but unclear (shared core) | D | S4 |
| A-0113, C-0342 | Traffic control modes low / medium / high | Concept stated on the vendor features page (E); modes per Wikipedia (D) | E, D | S6; S1; S2 row 17 |
| A-0123 | Snail mode (one-click throttle) | Unknown for desktop; confirmed for Android | F (desktop) | S1 marks unverified; S10 FDM-0174 |
| A-0521 | Pause slow downloads so others go first | Unknown for desktop | F | S4 |
| B-0615 | Scheduler: start / stop downloads, launch programs, shut down PC | Stated on the vendor features page (E), not independently verified | E, D | S6; S1 (F-WIKI, F-TS) |
| C-0337 | Per-host rules with wildcards / smart file management by extension | Advertised but unclear | D | S1 (F-WIKI); S4 |
| B-0527, B-0569 | Media preview while downloading; format conversion | Stated on the vendor features page (E), not independently verified | E | S6 |
| A-0441, B-0673 | Add-ons for downloads from supported sites; 6.29 "enhanced add-ons support"; 6.31 "enhanced sandbox behaviour" | Stated on the vendor features page (E), not independently verified | D Low (S7 release posts), E (S6) | S6, S7 |
| A-0475 | Remote control: start downloads on the PC from Android | Stated on the vendor features page (E), not independently verified | E | S6 |
| B-0039 | Browser integration; official Firefox extension; clipboard import | Advertised but unclear | D | S1 (F-WIKI) |
| A-0102, B-0110 | Batch download and simultaneous download from several mirrors; batch pattern with `*` | Advertised but unclear (mirrors stated for legacy 3.9 on the vendor page) | E (3.9), D (6.x) | S6; S1 |
| C-0116 | Standalone per-download window | Advertised but unclear | D | S1 (F-TS) |
| C-0184, B-0654 | Launch file automatically on completion | Advertised but unclear | D | S1 (F-TS) |
| A-0058 | "Check for update" re-download if the file changed (6.16.2) | Advertised but unclear | D | S1 (F-TS) |
| A-0148 | File-exists policy rename / overwrite / ask (6.16.2) | Advertised but unclear | D | S1 (F-TS) |
| C-0181 | macOS Dock total speed and progress | Advertised but unclear | D | S1 (F-TS) |
| C-0231 | Interface languages: 24 (vendor) or 30 (Wikipedia) | Stated on the vendor features page (E): 24 | E | S6 |
| A-0140 | Download diagnostics and logs | Advertised but unclear | D | S4 |
| A-0486 | Self-hosted web UI / headless (legacy web remote control) | Stated on the vendor features page (E) for legacy 3.9 only | E | S6 |
| QML-1 | Tags with colours, auto-assigned extensions, per-tag default folder | Unknown (QML caveat) | D Low | S3 §5 |
| QML-2 | Export downloads (own format, CSV, URL list); import downloads | Unknown (QML caveat) | D Low | S3 §5 |
| QML-3 | Export / import settings | Unknown (QML caveat) | D Low | S3 §5 |
| B-0562, C-0395 | Antivirus hook with `%path%` arguments and automatic check | Unknown (QML caveat); legacy antivirus hook per Wikipedia | D Low (QML), D (Wikipedia) | S3 §5; S1 |
| QML-4 | Add-on management: .fda install, auto-updates, permission warnings, Python / Deno dependency installers, browser-cookie access switch | Unknown (QML caveat) | D Low | S3 §5 |
| QML-5 | Capture rules: skip domains, skip extensions, minimum size, INSERT-key bypass | Unknown (QML caveat) | D Low | S3 §5 |
| QML-6 | Media options: quality, max video quality, video / audio, subtitles with language list, dates in file names, batch language | Unknown (QML caveat) | D Low | S3 §5 |
| QML-7 | Auto shutdown / sleep / hibernate; prevent sleep for non-resumable downloads | Unknown (QML caveat) | D Low | S3 §5 |
| QML-8 | Monitor folder for .torrent files; delete .torrent after finish; default client and magnet association | Unknown (QML caveat) | D Low | S3 §5 |
| QML-9 | Create portable version | Unknown (QML caveat); portable mode was a legacy 3.9 feature | D Low | S3 §5; S6 |
| QML-10 | Remote-access server for the Android client | Unknown (QML caveat); vendor confirms remote start from Android | D Low, E | S3 §5; S6 |
| QML-11 | System tray and Dock options; columns; compact view; custom list order; Customize sounds | Unknown (QML caveat) | D Low | S3 §5 |
| QML-12 | In-app updater with What's new | Unknown (QML caveat) | D Low | S3 §5 |
| — | No ads; free | Stated on the vendor features page (E) | E | S6 |
| A-0165, B-0468 | Legacy 3.9: Site Explorer / FTP browser | Stated on the vendor features page (E; legacy, not in 6.x) | E | S6 |
| B-0431 | Legacy 3.9: HTML Spider | Stated on the vendor features page (E; legacy) | E | S6 |
| B-0109 | Legacy 3.9: partial ZIP download | Stated on the vendor features page (E; legacy) | E | S6 |
| B-0566 | Legacy: community opinions on files | Stated on the vendor features page (E; legacy) | E | S6 |
| A-0505 | Legacy: upload manager | Advertised but unclear | D | S1 (F-TS) |
| A-0175, A-0176, B-0387 | Legacy: RTSP, MMS, FLV streams | Advertised but unclear | D | S1 (F-WIKI) |
| C-0178 | Legacy: floating drop target | Advertised but unclear | D | S1 |
| C-0314 | Legacy: portable mode / custom data directory | Stated on the vendor features page (E; legacy) | E | S6 |
| A-0283 | Legacy: Site Manager with per-site credentials and connection limits | Advertised but unclear | D | S1 (F-WIKI) |

Rows marked "unverified" by team3 (tags, per-download connection count, proxy settings, HLS support, checksum display) are partly answered by the desktop QML (tags) and by the shared engine (HLS module, hash page) only with the caveat; they remain UNKNOWN for a desktop build.

### 6. Advanced features

Add-on system with sandboxing and its own dependency installers (QML-4; 6.31 "enhanced sandbox behaviour", S7); antivirus hook (B-0562); browser-capture rules (QML-5); export / import (QML-2, QML-3); remote-access server for phones (QML-10); traffic modes (A-0113).

### 7. Small features and settings

Dock progress (C-0181); launch on completion (C-0184); INSERT-key capture bypass (QML-5); dates in file names (QML-6); prevent sleep only for non-resumable downloads (QML-7); delete .torrent after finish (QML-8); per-tag default folder (QML-1).

### 8. Hidden or less obvious capabilities

NOT INVESTIGATED for the desktop build. The Android build has a hidden Troubleshooting page opened by repeated taps on the settings title (S10 FDM-0258); whether the desktop has the same trigger is UNKNOWN.

### 9. Download engine technologies

The shared core seen in the Android library: libcurl 8.7.1 with libssh2 and OpenSSL 3 for HTTP / FTP / SFTP, libtorrent 2.x, HLS and fragment modules, FFmpeg (S3 §3). Whether the desktop builds use the same libraries and versions: UNKNOWN (likely shared, not verified). Wikipedia states the torrent client is built on libtorrent (S1, D). 6.34 announced "a fully redesigned core" (S7, truncated); what changed is UNKNOWN.

### 10. Supported protocols and file types

HTTP, HTTPS, BitTorrent, magnet (E / D). FTP, SFTP, HLS: shared-core evidence only (D, caveat). Legacy 3.9: RTSP, MMS, FLV (D). Metalink: not found in the shared core (S3 §2 item 9).

### 11. Browser integrations

Official Firefox extension (Wikipedia via S1, D); capture from desktop browsers with skip rules, minimum size and INSERT-key bypass (QML-5, D Low). Which browsers are supported in 6.36 and whether Chrome uses Manifest V3: NOT INVESTIGATED.

### 12. Automation capabilities

Scheduler with program launch and shutdown (B-0615); auto shutdown / sleep / hibernate (QML-7); folder monitoring for .torrent files (QML-8); add-ons (QML-4). No scripting language, CLI or documented API was found.

### 13. User interface and customization

6.29 introduced a new desktop interface (S7); 6.x described as "streamlined UI with simpler configuration" (S6). Columns, compact view, tray / Dock options (QML-11). Users call the UI dated and non-native (S1 §3, D) — this predates 6.29 in part; date of the complaint sources not recorded.

### 14. Performance characteristics

No measurements. Vendor claim "Parallel connections. Faster transfers." (E). Reviewer complaints: pause / resume not reliable, "unreliable resume on long downloads" in a 2026 comparison (S1 §3, D). No device or desktop test is requested; desktop testing is outside the sponsor's device-test channel (DT requests are phone tests).

### 15. Security and privacy (six essential considerations only)

| Consideration | What is known | Class |
|---|---|---|
| Secure credential storage | Shared core stores HTTP credentials in SQL (Android evidence, S10 FDM-0103); desktop storage form UNKNOWN; add-ons may be allowed to use browser cookies (QML-4) | D |
| Safe network connections | Shared SSL warning dialog with remember-host (S10 FDM-0104), assumed shared; not verified on desktop | D |
| Authentication compatibility | HTTP and proxy auth prompts (shared strings); legacy Site Manager stored per-site logins | D |
| Basic data protection | Privacy policy names Flurry Analytics with opt-out (S8, D Low); Android build carries Firebase instead (S10) — desktop SDKs UNKNOWN. 2023 incident: the official site intermittently redirected Linux users to a back-doored build (S1, D); recorded as a fact only — supply-chain security is deferred (Directive Part 6) | D Low, D |
| File integrity verification | Hash page MD5 … SHA-512 in shared QML (S10 FDM-0155); legacy community file ratings | D |
| Safe archive extraction | No extraction feature found in 6.x; legacy partial ZIP download only | E (legacy, features page) |

### 16. Offline capabilities

NOT INVESTIGATED for desktop. Local functions in the shared core (conversion, hashing, list management) work on local data (S10).

### 17. Limitations

YouTube downloading removed on 16 Oct 2021 after a Google complaint (S1, D); closed source since v5 (S1, D); legacy tools (Site Explorer, HTML Spider, partial ZIP, portable mode) dropped from 6.x (S6, E); Windows 7 / 8 users stuck on 6.24 (S5, D Low); no official settings reference (S2).

### 18. Missing features

Measured against JDownloader and aria2 in this batch: no link-crawler staging area, no hoster accounts, no captcha handling, no archive extraction, no Metalink, no documented RPC or CLI, no event scripting (S1 §2 matrix, D).

### 19. Pricing and licensing

Free, no ads, donations accepted (S6, E). Licence: proprietary freeware since v5; v2.5–3.9.7 were GPL open source (S1, D; vendor features page says 3.9 was open source, S6, E). Payment infrastructure out of scope.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Cross-platform with a phone companion that can drive the PC | No public documentation of settings |
| Torrent, HTTP and media in one manager; conversion built in | Closed source; trust damaged by the 2023 Linux incident (S1) |
| Add-on system for site support with a sandbox | Resume reliability complaints (S1 §3) |
| Traffic modes for browsing while downloading | Lost legacy power tools (spider, site explorer, partial ZIP) |

### 21. Features worth adopting

Traffic modes (A-0113); tags with per-tag folders and auto-assigned extensions (QML-1); export / import of lists in CSV and URL-list form (QML-2); capture rules with domain / extension skip and minimum size (QML-5); prevent sleep only for non-resumable work (QML-7, Android analogue: keep wake only when resume is impossible); legacy partial ZIP download (B-0109) as a T2 candidate.

### 22. Features worth improving

Remote control: relay-only model (S10 FDM-0275) — offer LAN-first; antivirus hook: on Android hand off to an installed scanner (team3 §4); add-ons: publish a permission model the user can read.

### 23. Features not worth implementing

Desktop tray / Dock options, auto shutdown / hibernate, default-torrent-client association for desktop OSes — no Android equivalent beyond notification and system defaults. Legacy RTSP / MMS / FLV.

### 24. Technical feasibility on Android

FDM is the one desktop product here whose own Android port exists (AND-006). The port shows which desktop features the vendor did **not** carry to Android although the code is in the same library: tags, export / import, antivirus, add-ons, capture rules, media pickers, power options, folder watch (S3 §5). That is evidence of product choice, not of technical impossibility. Tags, export / import, media pickers and folder watch are feasible on Android (team3 §4 for folder watch via SAF). Add-ons on Android would need a sandbox; our ADR-012 (QuickJS in an isolated process) is consistent with that. No change to Phase 8–10 documents is proposed from this dossier.

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| C1 | Current version | Features page: 6.35 (S6) | Download page: 6.36.0 (S5) | Download page newer |
| C2 | Languages | Vendor: 24 (S6) | Wikipedia: 30 (S1); Android build ships 35 (S10) | Unresolved for desktop; task T-D3-03 |
| C3 | Analytics | Privacy policy: Flurry (S8) | Android build: Firebase (S10) | Desktop SDKs UNKNOWN; task T-D3-04 |
| C4 | Snail mode | team3: unverified (S1) | Present in shared QML and Android (S10 FDM-0174) | Likely present on desktop; not verified |
| C5 | Desktop QML as evidence | — | Desktop interface compiled into Android 6.36.0 library (S3) | Used only as class D, confidence Low, with caveat throughout (D-079(3)) |
| C6 | Tier 1 verification vs this dossier | This dossier lists A-0123, A-0140, A-0283, A-0343, A-0380, A-0521, B-0110, B-0039, C-0178, C-0337 as FDM desktop features | S11: these rows (and C-0416) are NOT FOUND for FDM desktop on the sources read | Marked UNKNOWN for the desktop (see Tier 1 section) |

## Unknowns and investigation tasks

| Task | Question | How to close | Device test |
|---|---|---|---|
| T-D3-01 | Full desktop settings tree for 6.36 — **Board-tracked gap**; if FDM desktop stays Tier 1 after the Phase 1 gate, a full audit is required before Wave 1 closes | Screenshots of each preferences page from an installed desktop build, or vendor support site | None (desktop) |
| T-D3-02 | Which desktop QML features are visible in released 6.36 | Same as T-D3-01 | None |
| T-D3-03 | Language count | Language menu of 6.36 | None |
| T-D3-04 | Analytics in desktop builds; privacy-policy date | Vendor statement | None |
| T-D3-05 | Release history 6.0 → 6.36 | Blog pages 2–24, feature-voting page | None |
| T-D3-06 | What changed in the 6.34 "redesigned core" | Full blog post (truncated in fetch) | None |
| T-D3-07 | Browser extensions available today and their Manifest version | Chrome / Firefox / Edge store pages | None |

## Tier 1 evidence verification (S11, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 49 FDM desktop rows (verification basis: 48 DIRECT — source read by the Verifier on 2026-11-18; 1 NONE).

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 37 | On vendor pages, Wikipedia or TechSpot; after D-079 the vendor features page counts as E, so these are E or D confirmations, not A |
| NOT FOUND | 11 | A-0123 snail mode, A-0140 diagnostics and logs, A-0283 legacy Site Manager, A-0343 torrent file selection, A-0380 seeding switch, A-0521 pause slow downloads, B-0110 batch pattern, B-0039 browser integration / Firefox extension, C-0178 legacy drop target, C-0337 per-host rules, C-0416. **All 11 are UNKNOWN for the desktop product** in this dossier; absence from the pages read is not proof of absence |
| NOT CHECKED | 1 | B-0673 (vendor blog posts 6.29 / 6.31 not re-fetched) |
| Classes (after D-079) | D 28 / E 20 / F 1 | No row is class A: the CSV's A rows rested on the features page or store listing (now E) or on the features page plus a third-party page (now D) |
| Confidence | High 16 / Medium 17 / Low 16 | Unchanged by the relabel |

The 11 NOT FOUND rows are carried as UNKNOWN; the §5 rows that name them keep their old wording but must be read with this table (conflict C6).

## Coverage statement

**Documentation-only dossier: 0 INSPECTED by design.** Checklist lines: 0 INSPECTED; 12 PARTIAL; 6 NOT INVESTIGATED (3, 4, 5, 11, 12, 18) · Features by evidence class after D-079 (46 rows in §5, counted by first-listed class; 7 rows carry a second class): A 1 / B 0 / C 0 / D 27 (13 of them D Low, desktop QML) / E 16 (vendor features page) / F 2 · Tier 1 verification (S11): 49 rows — 37 CONFIRMED, 11 NOT FOUND (UNKNOWN for the desktop), 1 NOT CHECKED; classes D 28 / E 20 / F 1 · Not counted as an audited application · Open questions: 7 (T-D3-01…07); none can use DT-003 or DT-004, which are phone tests

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | Desktop build not inspected; flag "incomplete" per Board B recommendation 3 |
| IR-03 (independent reviewer) | 2026-11-18 | REJECTED — FURTHER WORK REQUIRED as a full audit; re-class to documentation-only recommended, acceptable WITH CONDITIONS (IR-03 §5) | F-01 (QML class), F-03 (Tier 1 result), F-08 (0 / 18 inspected), line 5 over-stated |
| Correction round (author side) | 2026-11-18 | Re-classed as documentation-only; conditions 1, 3, 4, 5, 6 applied | Conditions 2 (status reports / gate list it separately) and 7 (label defined once in the template or Research_Standards) need their owners; re-check by a reviewer other than the author required (§15) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED as a documentation-only dossier, WITH CONDITIONS. 10 claims checked, 0 failed. **Confirmed:** (1) 554 QML files: 216 mobile, 48 common and 9 bt make the 273 Android files, leaving 281 desktop files (268 `qml_ui/desktop` plus 13 bt); (2) the antivirus page with `%path%` arguments (`desktop/SettingsPage/AntivirusSettings.qml`); (3) the add-ons page and `.fda` install (`desktop/PluginsPage/PluginsPage.qml`); (4) the "INSERT key is pressed" capture bypass; (5) 49 Tier 1 rows: 37 CONFIRMED, 11 NOT FOUND, 1 NOT CHECKED (B-0673); (6) classes D 28 / E 20 / F 1; (7) confidence High 16 / Medium 17 / Low 16; (8) the 11 NOT FOUND ids exactly as listed; (9) basis 48 DIRECT / 1 NONE; (10) download page: Windows 11/10 6.36.0 50 MB; Windows 8.1/8/7 6.24; XP 3.9.7; macOS 6.36.0 ARM 57 MB / Intel 60 MB, 6.30.3, 6.24, 5.1.38; Linux 6.36.0 DEB / Flathub 40 MB (WebFetch, class D read). The label check passes (D-082(3), D-086, D-087) | V-01 (Low): cite D-082(3) / D-086 / D-087 and the template in the banner. V-02 (Low): S5, S7 and S8 to class D Low under D-090, or re-read them verbatim. Board-tracked gap: full FDM desktop audit (T-D3-01) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: **re-classed as a short-form documentation-only dossier** (title banner, Phase and Status lines, Arabic note); excluded from audited-application counts; full audit required if FDM desktop stays Tier 1 (T-D3-01 Board-tracked); line 5 → NOT INVESTIGATED; coverage restated as 0 INSPECTED by design (0 / 12 / 6); evidence classes relabelled per D-079 — desktop QML D Medium → D Low, vendor features page A → E (58 table cells changed; §5 first-listed classes now A 1 / D 27 / E 16 / F 2); Tier 1 section added (37 / 11 / 1; 11 NOT FOUND → UNKNOWN); conflict C6 added; review record updated. Not fixed here: condition 2 (MASTER_PROJECT_STATUS and the Phase 2 gate must list this dossier separately — those files belong to the PM / gate owner) and condition 7 (define "documentation-only" once in `_Dossier_Template.md` or Research_Standards — governance owner); the definition is recorded in the banner above meanwhile | Review §5, F-01, F-03, F-08; D-079(3), (4) |
| 2026-11-18 | Proposed SRC IDs from the import source registry listed under Sources (local labels kept until the live registries exist) | Review F-13 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| S5 (download page), S7 (blog release posts) and S8 (privacy policy) relabelled from class A to class D, confidence Low per D-090: rule row, 5 table cells and 8 prose labels. Verification results not changed; current Tier 1 CSV for FDM desktop: D 28, E 20, F 1, no class A | Evidence-class rule; checklist; screen inventory; §3, §5, §15, §17 |
