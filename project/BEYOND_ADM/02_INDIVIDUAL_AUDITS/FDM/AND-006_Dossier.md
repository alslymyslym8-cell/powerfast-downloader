# Application Dossier — Free Download Manager for Android (FDM Android)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only) |
| Owner role | Team A, Android download managers (Deliverables Map row 3, "Audit teams"); verifier Team B (Team Registry) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS. Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `/home/claude/research/fdm_android_apk.md` (static APK reading, 6.36.0.7132); `fdm_apk_delta.csv` (288 rows); `fdm_merge_map.csv` (18:27, after merge review 2: 249 MATCH, 37 NEW, 2 NOISE), `fdm_merge_review2.csv`, `merge_review2_summary.md`; `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM Android rows, after the D-079 relabel); `team4_android.md` §1; `team3_desktop.md` §1.6; `board_B_review.md`; `/home/claude/out/baseline_master.csv` (rows naming FDM); official pages fetched 2026-11-18 (S6–S9) |
| Limits | Nothing was installed or run. Every APK finding is a static reading of resources, manifest and symbols. "Confirmed" means read, never tested. `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` did not exist when this dossier was first written; its result is now carried in the Tier 1 section (added 2026-11-18). EV identifiers are not yet assigned (the live registries were not edited); local source labels S1–S12 are used, with proposed SRC IDs from the import registry listed under Sources |

**ملخص عربي.** (تصحيح 2026-11-18: بقرار المجلس D-079 صارت القراءة الثابتة للـ APK من الفئة D بثقة متوسطة بدلاً من C، والبنود المستنتجة من الرموز D بثقة منخفضة؛ أرقام الدمج الحالية 249 مطابق و37 جديد و2 ضجيج بعد المراجعة الثانية؛ خطوات FDM الإضافية (أرقام أوضاع الحركة وإعدادات المشاركة في التورنت) موجودة الآن في طلب الاختبار DT-004.) هذا ملف تدقيق تطبيق FDM لأندرويد، الإصدار 6.36.0 (رمز الإصدار 14265)، مبني على قراءة ثابتة لملف APK دون تشغيله، وعلى صفحات الموقع الرسمي. التطبيق مكتوب بـ Qt 6 / QML، ومحرك التحميل يعمل في عملية منفصلة (`:service`) كخدمة أمامية من نوع `specialUse` مع تبرير مكتوب بأن التحميلات قد تتجاوز 6 ساعات. يجمع التطبيق تحميل HTTP/HTTPS/FTP/SFTP المجزّأ مع محرك تورنت (libtorrent 2.x)، ومتصفحاً داخلياً يلتقط حتى طلبات POST، ومحولات MP3/MP4 عبر FFmpeg، والتحقق من سلامة الملف (MD5 إلى SHA-512)، وأوضاع حركة البيانات (منخفض/متوسط/مرتفع + «وضع الحلزون»)، وجدولة أسبوعية، والتحكم عن بُعد في نسخة سطح المكتب عبر خادم وسيط للشركة. لا إعلانات ولا مشتريات داخلية، لكن يحتوي Google Analytics for Firebase دون مفتاح إيقاف ظاهر، وهذا يتعارض مع سياسة الخصوصية (التي تذكر Flurry) ومع نموذج أمان البيانات في المتجر (كما نقله الفريق 4). أهم الثغرات: القيم الافتراضية المخزنة في C++ (أرقام الأوضاع)، والسلوك الفعلي في الخلفية، والسرعة؛ وهذه مرتبطة بطلب الاختبار DT-004.

Application ID: AND-006 · Team: A · Lead Analyst: A-T1 (overnight fast-track agent) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED WITH CONDITIONS. 16 claims checked, 0 failed, 2 partial (14 confirmed). Sources: `/home/claude/apk_out/fdm/` (manifest, extracted QML / qm / symbol listings), `/home/claude/apk_in/fdm/fdm.apk` read as a zip (never installed or run), `fdm_apk_delta.csv`, `fdm_merge_map.csv` and the Tier 1 / import CSVs. One WebFetch of the official download page; that read counts as class D (D-090). Labels: D-079 conforms (QML / manifest D Medium, 'likely' D Low, features page E). D-090: S6 (download page) and S9 (privacy policy) are cited as class A, but they were read on 2026-11-18 by fetch with no verbatim read recorded, so they should be class D Low (condition V-01). Partial: the Tier 1 results and the import count are out of date after later rebuilds (condition V-02).**

## Evidence-class rule used in this dossier

| Evidence | Class given | Why |
|---|---|---|
| Board ruling D-079 (Decision_Log, 2026-11-18) governs this table | — | Replaces the earlier rule, which gave class C to QML read from the APK |
| Item read from QML text, translation files or manifest inside the shipped APK ("confirmed from APK resources", "confirmed from manifest") | **D, confidence Medium** | D-079(1): static reading of a closed-source binary, including QML / rcc read directly, is class D; C is reserved for readable source code of open-source projects. Runtime behaviour not observed |
| Item inferred from native symbols, Java constants or loose strings ("inferred from symbols or loose strings"; delta status "likely") | **D, confidence Low** | D-079(2): cannot by itself establish a T0 or confirmed status |
| Desktop QML found in the same library, used as evidence for the **desktop** product (DSK-003) | D, confidence Low | D-079(3) |
| Vendor download page and blog release posts; privacy policy | D, confidence Low for facts the vendor states about itself (versions, platforms, policy text): read by fetch with no verbatim read recorded (S6, S9); class A only after a verbatim read | D-079(4); D-090 (applied to S6 / S9 cells by PM-1, 2026-11-19, for IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 7) and gate-record condition V-01) |
| Vendor features page and other marketing claims | E | D-079(4) |
| Store listing or third-party review quoted by team4 | E (listing claims) or D (independent reviewers, confidence noted) | Store listing was not re-read in this session |
| Device testing | B — none yet; DT-004 is open | — |

## Sources

| Label | Source | Type | Version covered | Access date |
|---|---|---|---|---|
| S1 | `/home/claude/research/fdm_android_apk.md` | Static APK reading (Qt resources, QML, translations, manifest, dex, symbols) | 6.36.0.7132, versionCode 14265 | 2026-11-18 |
| S2 | `/home/claude/research/fdm_apk_delta.csv` | Row-level inventory, 288 rows FDM-0001…FDM-0288 | 6.36.0 | 2026-11-18 |
| S3 | `/home/claude/research/fdm_merge_map.csv` (file time 18:27, after merge review 2), `fdm_merge_review.csv`, `fdm_merge_review2.csv`, `merge_review2_summary.md` | Merge decisions against the master list, current: **249 MATCH, 37 NEW, 2 NOISE**. History: 261 / 25 / 2 before review 1; 253 / 33 / 2 after review 1 (09:21, `fdm_merge_map_before_review2.csv`). Merge review 2 checked all 253 MATCH rows and changed 28 (11.1 %); FDM-0183, FDM-0197, FDM-0211 and FDM-0276 became NEW | 6.36.0 | 2026-11-18 |
| S4 | `/home/claude/research/team4_android.md` §1 and open questions | Play listing https://play.google.com/store/apps/details?id=org.freedownloadmanager.fdm and reviews (GuidingTech, Android Authority, MakeUseOf, IzzyOnDroid) as read by team4 | Listing updated 31 Jul 2026; APKMirror 6.35.1.7021 | 2026-11-18 (by team4) |
| S5 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows) | Master list rows naming "FDM Android 6.36.0 (APK)" (281), "FDM Android 6.36.0" (37), "FDM Android" (16); 323 rows in all (recounted after the 18:27 rebuild; were 299 / 33 / 16) | — | 2026-11-18 |
| S6 | https://www.freedownloadmanager.org/download.htm | Official download page | 6.36.0 (Android armv8 and armv7 APKs, Play link) | 2026-11-18 |
| S7 | https://www.freedownloadmanager.org/features.htm | Official features page | Names 6.35 as current | 2026-11-18 |
| S8 | https://www.freedownloadmanager.org/blog/ | Official news (first page only) | 6.29, 6.31, 6.34 posts | 2026-11-18 |
| S9 | https://www.freedownloadmanager.org/privacy.htm | Official privacy policy (no date on page) | — | 2026-11-18 |
| S10 | `/home/claude/research/board_B_review.md` | Board B spot-check; FDM 6 settings gap; licence table | — | 2026-11-18 |
| S11 | `/home/claude/research/team3_desktop.md` §1.6, §3 | Desktop FDM catalogue and complaints (context only) | 6.x desktop | 2026-11-18 |
| S13 | `04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv` (FDM Android rows, after the D-079 relabel of 2026-11-18) | Per-row source verification | 6.36.0 | 2026-11-18 |
| S12 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-005`, `ADR-002`, `ADR-007`, `ADR-008`, `ADR-011`, `ADR-013`, `ADR-017`; `08_PRODUCT_REQUIREMENTS` | Our own Phase 8–10 drafts, used only for the consistency check in §24 | — | 2026-11-18 |

Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00031 (the APK itself SRC-00011); S2 SRC-00032; S3 SRC-00033, SRC-00035 (review-2 files not yet registered); S4 SRC-00050; S5 SRC-00066; S6 not registered; S7 SRC-00587; S8 SRC-00586; S9 not registered; S10 SRC-00027; S11 SRC-00049; S12 and S13 are project files. Final IDs come when the live registries are built.

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED (static: both "New" and "Classic" layouts) | D Medium | S1 §4 Main list, Navigation; FDM-0001…0016, 0022–0023, 0247 |
| 2 | Every settings screen and submenu | INSPECTED (static). Engine defaults held in C++ not recovered | D Medium | S1 §4 Settings, Downloads settings, Proxy, Traffic limits, Sounds, BitTorrent, Remote control, Advanced; FDM-0254 |
| 3 | Advanced and expert settings | INSPECTED (static) | D Medium | FDM-0168, 0202, 0219, 0221, 0230, 0248, 0257 |
| 4 | Hidden, contextual, long-press actions | INSPECTED (static): hidden Troubleshooting page, long-press multi-select, state-dependent menu items | D Medium | FDM-0009, 0258–0263; S1 §2 item 10 |
| 5 | Task details and context menus | INSPECTED (static) | D Medium | FDM-0032…0063, 0065…0081 |
| 6 | Queue management and scheduling | INSPECTED (static). No named queues exist; implicit "Queued" state; per-download weekly scheduler | D Medium, D Low | FDM-0034, 0180, 0184, 0214–0218 |
| 7 | Browser integrations and extensions | PARTIAL: built-in WebView browser and system intents read; browser layout XML not decoded; no browser extension exists on Android | D Medium, D Low | FDM-0111…0139 |
| 8 | Protocols and file formats | PARTIAL: HTTP(S), FTP, SFTP, BitTorrent, magnet read; HLS / fragments inferred from module names; which video sites work not tested | D Medium, D Low | FDM-0140…0146, 0169–0171, 0186–0191 |
| 9 | Import and export | INSPECTED (static): import of URL lists from clipboard and .txt; no list or settings export in the Android interface | D Medium | FDM-0025, 0026; S1 §6 |
| 10 | Notifications and background behavior | PARTIAL: service, channels, actions read; event-notification conditions inferred; runtime behaviour untested (DT-004) | D Medium, D Low | FDM-0147, 0218–0220, 0236–0241, 0245, 0281, 0282 |
| 11 | Error handling and recovery | INSPECTED (static) | D Medium | FDM-0040, 0047, 0104–0110, 0192, 0199–0204, 0269 |
| 12 | Advanced configuration | PARTIAL: setting keys known; numeric defaults of Low / Medium / High modes, partial-file suffix and which switches start on are not recovered | D Medium, D Low | S1 §2 item 1; FDM-0185, 0198 |
| 13 | Accessibility and customization | PARTIAL: theme, font zoom, two UI styles, 35 languages, RTL mirroring read; TalkBack labels, contrast and touch-target sizes NOT INVESTIGATED | D Medium | FDM-0246–0253 |
| 14 | Developer APIs and integrations | PARTIAL: no public API or intent contract is documented; manifest intents and `fdm://` pairing scheme read; remote-control protocol not analysed | D Medium, D Low | FDM-0111–0119, 0271–0276 |
| 15 | Release-note-only features | PARTIAL: one 2026 Play "What's new" item via team4 ("pause slow downloads"); no Android release notes found on the official blog | E (S4) | S4 §1; S8 |
| 16 | Documentation, source code or testing discoveries | INSPECTED: static APK reading (no testing) | D Medium, D Low | S1 whole |
| 17 | Release history (all available release notes) | NOT INVESTIGATED for Android: the official blog's first page has only desktop posts; Play release history and older blog pages (2–24) were not read | — | S8 |
| 18 | Developer documentation | NOT INVESTIGATED: no developer documentation was found or searched for beyond the official pages listed | — | — |

## Screen and setting inventory

Paths are given for the "New" UI unless stated. Status INSPECTED here always means "read statically from QML or manifest", never seen on a screen.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| Downloads list (New UI) | Launcher → FDM | Unified HTTP + torrent list; Filter (All files / Active / Completed / Uncompleted / Missing Files); Sort (8 options); Select menu; search; per-row start/pause and ⋮; thumbnails; empty-state texts | INSPECTED | D Medium | FDM-0001, 0003–0005, 0007–0016 |
| Downloads list (Classic UI) | Settings → UI style: Classic | Filter bar All / Active / Completed; sort dialog by date / name / size; drawer + floating "+" | INSPECTED | D Medium | FDM-0002, 0006, 0023 |
| Bottom navigation (New UI) | Always visible | Downloads, Search, Add (+), Settings, Menu | INSPECTED | D Medium | FDM-0022 |
| Main menu | Menu tab or drawer | Paste urls from clipboard; Paste urls from file; Start / Stop all seeding; Browser; Settings; Contact support; Submit a bug report; Connect to / Disconnect from remote FDM; Support development; About; Quit; (Self Test, not registered) | INSPECTED | D Medium | FDM-0024–0027, 0064, 0264, 0267 |
| Selection mode bar | Long-press a row | "Selected: N", Start, Pause, Delete, Select all / none, More (context menu for the selection) | INSPECTED | D Medium | FDM-0009–0011 |
| Download context menu | ⋮ on a row, or More in selection | Save and complete; Abort; Priority High / Normal / Low; Restart; Open; Show in folder; Share file; Report problem; Enable auto retry for this kind of errors; Show info; Files; Rename file; Move to…; Delete file; Remove from list; Sequential download; Play while downloading; Add mirror; Open download page; Copy link; Check for update; Change URL; Convert to mp3; Convert to mp4; File integrity; Schedule; torrent: Add trackers, Disable seeding, Ignore upload ratio limit, Force reannounce | INSPECTED (state-dependent visibility from QML conditions only) | D Medium | FDM-0032–0063 |
| Download details page | Tap an unfinished row, or Show info | Tabs Info, Details, Files, Connections, Converted; state, sizes, speeds, ratio, added-at, saved-in, web page, priority, progress map; torrent peers, seeds, availability, trackers table | INSPECTED | D Medium | FDM-0065–0081 |
| Files tree context menu | Details → Files → long-press / menu | Priority High / Normal / Low / Skip; Open; Show in folder; File integrity; Convert video to mp3; Convert to mp4 | INSPECTED | D Medium | FDM-0076, 0077 |
| Add download page | "+" | URL field ("Enter URL or choose torrent file"), clipboard pre-fill, .torrent picker, querying info, Download / Download later | INSPECTED | D Medium | FDM-0082–0087 |
| Add download options page | After info query | Save to (recent folders), folder picker, file name, size / free space / write check, Play while downloading (≥ 40 MB media), scheduler button, file selection tree | INSPECTED | D Medium | FDM-0088–0094 |
| Batch add page | Several links added | Create subfolder; link list with check boxes; cap 100 links; Load more; skipped-links summary | INSPECTED | D Medium | FDM-0095–0099 |
| Rename file page | Context menu → Rename file | Enter new name; duplicate-name error | INSPECTED | D Medium | FDM-0043 |
| Change download URL page | Context menu → Change URL | Enter new URL; file location; Start download option | INSPECTED | D Medium | FDM-0055 |
| Add mirror page | Context menu → Add mirror (mirror-capable downloads) | Enter mirror URL | INSPECTED | D Medium | FDM-0051 |
| Add trackers page | Torrent context menu → Add trackers | One tracker per line; last entry remembered | INSPECTED | D Medium | FDM-0060 |
| MP3 converter page | Context menu → Convert to mp3 | Save to; constant bitrate 8–320 kbps (default 256) or VBR presets (default 220–260) | INSPECTED | D Medium | FDM-0148–0150 |
| MP4 converter page | Context menu → Convert to mp4 | Save to (remembered) | INSPECTED | D Medium | FDM-0151 |
| File integrity page | Context menu → File integrity | MD5 / SHA-1 / SHA-256 / SHA-512; Compare with; Verification OK / failed | INSPECTED | D Medium | FDM-0155, 0156 |
| Scheduler dialog | Context menu → Schedule, or add page | Scheduler switch; From / To time; All the day; weekdays / Everyday; saved as default for new downloads | INSPECTED | D Medium | FDM-0214–0217 |
| Traffic usage mode dialog | Toolbar mode button | Slow / Moderate / Fast cards with speed and max parallel downloads; Snail mode switch; Change traffic limits | INSPECTED | D Medium | FDM-0030, 0173–0175 |
| Settings home | Settings tab | Language; general switches; Downloads settings; Network settings; Traffic limits; Sounds settings; BitTorrent settings; Remote control settings; Advanced settings; Troubleshooting (hidden); Default settings (reset) | INSPECTED | D Medium | FDM-0254, 0255 |
| General settings | Settings home | Use mobile network; Allow data roaming; Theme System / Light / Dark; UI style New / Classic; (update switches present but feature not registered) | INSPECTED | D Medium, D Low | FDM-0205, 0206, 0246, 0247, 0256 |
| Language dialog | Settings → Language | 35 languages with flags | INSPECTED | D Medium | FDM-0249, 0250 |
| Downloads settings | Settings → Downloads settings | Start without confirmation; auto-remove deleted files; auto-remove completed (immediately / N days); auto retry failed; do not download web pages; use server time; default folder automatic / fixed; suggest folders by type / by URL; path macros | INSPECTED | D Medium | FDM-0192–0194, 0222–0229 |
| Network settings (title "Proxy settings") | Settings → Network settings | System proxy / No proxy / Configure manually; HTTP, HTTPS, FTP, SOCKS5 host + port; validation. No proxy user / password fields | INSPECTED | D Medium | FDM-0207–0211; S1 §6 |
| Traffic limits | Settings → Traffic limits | Per mode Low / Medium / High: download limit, upload limit, max connections, max connections per server, max simultaneous downloads, stop seeding at ratio; additional downloads to optimise speed; pause slow downloads (threshold and time) | INSPECTED (numeric mode defaults not recovered) | D Medium | FDM-0167, 0176–0183 |
| Sounds settings | Settings → Sounds settings | Use sounds; four events with test / mute / browse | INSPECTED | D Medium | FDM-0242, 0243 |
| BitTorrent settings | Settings → BitTorrent settings | Encryption policy; DHT; PeX; LSD; uTP; system port / custom port; UPnP / NAT-PMP; predefined trackers list | INSPECTED | D Medium | FDM-0157–0166 |
| Remote control settings | Settings → Remote control settings | Don't use network proxy for remote access | INSPECTED | D Medium | FDM-0212 |
| Advanced settings | Settings → Advanced settings | Fonts zoom; launch at startup; do not share on battery; battery threshold; backup interval; file-exists reaction; enable logging | INSPECTED | D Medium | FDM-0168, 0202, 0219, 0221, 0230, 0248, 0257 |
| Troubleshooting (hidden) | Tap the settings title several times | Archive logs; Archive service data; enhanced logging; LT alerts logging; downloads-management logging; developer test links; Hide | INSPECTED | D Medium | FDM-0258–0263 |
| Folder picker | Save to → folder button | Storage switcher; breadcrumb; Create folder; sort | INSPECTED | D Medium | FDM-0231–0233 |
| Built-in browser | Main menu → Browser, or share to "FDM Browser" | Tabs; address bar with Google fallback; refresh / stop; Back to FDM; bookmarks; Download media; Download all links; Download selected links; Desktop site; Clear cookies; Clear site data | PARTIAL (layout XML not decoded; toolbar order unknown) | D Medium, D Low | FDM-0120–0139 |
| Browser link long-press menu | Long-press a link in the browser | Open in new tab (other items UNKNOWN) | PARTIAL | D Medium | FDM-0123 |
| Bookmarks screen | Browser menu → Bookmarks | List, pull-to-refresh, long-press remove | INSPECTED | D Medium | FDM-0127 |
| Browser intro dialog | First browser use | Explanation and Continue | INSPECTED | D Medium | FDM-0121 |
| Connect to remote FDM dialog | Main menu → Connect to remote FDM | ID field; scan QR; auto-connect at start-up | INSPECTED | D Medium | FDM-0271–0273 |
| Remote session screens | During a remote connection | Connecting / Getting data / Error; Retry / Cancel / Abort; local-only actions disabled | INSPECTED | D Medium | FDM-0274, 0276 |
| QR scanner | Connect dialog → scan | ZXing camera activity | INSPECTED (manifest) | D Medium | FDM-0272 |
| Submit a bug report page | Main menu | Title, Description, Name, E-mail, attach logs, Submit | INSPECTED | D Medium | FDM-0266 |
| About dialog | Main menu → About | Version, build date, copyright, third-party notices | INSPECTED | D Medium | FDM-0268 |
| Dialogs: duplicates, auth, proxy auth, SSL, SSH host key, mobile data, file exists, remote changed, expired link, non-resumable pause, delete failure, extraneous files, moving failed, convert conflicts, convert failed, invalid settings, quit, missing permissions, crash | Raised by state | See feature rows | INSPECTED | D Medium | FDM-0027, 0028, 0044, 0047, 0048, 0100–0110, 0152, 0153, 0183, 0244, 0269 |
| Notification shade | While the service runs | "Downloading…" with total progress; PAUSE ALL; SNAIL MODE; channels Service and Miscellaneous; Ready to play; added / complete / failed (conditions inferred) | PARTIAL | D Medium, D Low | FDM-0147, 0236–0241 |
| Share sheet targets "FDM" and "FDM Browser" | Any app → Share | Text links to FDM; text links into the built-in browser | INSPECTED (manifest) | D Medium | FDM-0117–0119 |
| Rating prompt and donation banner | Shown by the app over time | "Enjoy FDM?"; "Help shape FDM"; Support the project | INSPECTED | D Medium | FDM-0286, 0287 |
| Home-screen widget, Quick Settings tile, launcher shortcuts | — | Not declared in the manifest | INSPECTED (absence in manifest) | D Medium | S1 §3, §6 |

## Sections

### 1. Application identity and developer

| Field | Value | Source |
|---|---|---|
| Name | Free Download Manager (launcher label "FDM") | S1 §3 |
| Package | `org.freedownloadmanager.fdm` | S1 header |
| Developer | SoftDeluxe, Inc. (per team4; not re-read on the Play page in this session) | S4 §1 |
| Relation to DSK-003 | Same vendor and same shared download core (`libvmsclshared`); the APK even carries the desktop QML interface, unused on a phone | S1 §1, §3 |
| Category | Download manager with torrent client and built-in browser | S1 |

### 2. Supported platforms

| Item | Value | Class | Source |
|---|---|---|---|
| Android minimum / target | minSdk 28 (Android 9), targetSdk 36 | D Medium | FDM-0284 |
| ABI of the build read | arm64-v8a only | D Medium | FDM-0284 |
| Other Android builds offered | Official site offers a 64-bit (armv8, 58 MB) and a 32-bit (armv7, 52 MB) APK of 6.36.0, plus a Google Play link | D Low | S6 |
| Android TV, Chromebook, wearables | No leanback entry declared; Chromebook / wearables NOT INVESTIGATED | D Medium | S1 §3 |
| Orientation | Unspecified (rotates); small-screen breakpoints < 500 px and < 400 px | D Medium | FDM-0253 |

### 3. Current version and research date

| Item | Value | Source |
|---|---|---|
| Version read | 6.36.0.7132, versionCode 14265 | S1 |
| Official download page | 6.36.0 for Android (both ABIs) | S6 (D Low) |
| Features page | Still says "Version 6.35 — now available" | S7 (E, marketing page under D-079(4)) |
| Earlier evidence | APKMirror 6.35.1.7021 uploaded 22 Sep 2026; Play listing updated 31 Jul 2026 | S4 (team4) |
| Research date | 2026-11-18 | — |

### 4. Official documentation and sources

The vendor publishes a features page (S7), a download page (S6), a news blog whose first page carries only desktop release posts (S8), a support page linked from the app (`freedownloadmanager.org/support.htm`, FDM-0267, not fetched), and a privacy policy (S9). No settings reference or user manual for FDM 6 was found (S10 line 7; S11 §5 item 4). Board B asked for the FDM section to stay marked "incomplete" until a settings list is obtained (S10 recommendation 3); the APK reading S1 now supplies that settings list for Android.

### 5. Complete feature inventory

All 288 rows of the static APK inventory are listed below (ID, description, status, class). EV IDs: not yet assigned for any row. The master-list mapping of each row is in S3 (current map after merge review 2; FDM-0183, FDM-0197, FDM-0211 and FDM-0276 are now NEW rows).

Legend (corrected 2026-11-18, review F-18): Status "Read" = read statically from the shipped build's QML, translations or manifest; not observed running and **not** official documentation (vocabulary: read from the APK, not independently verified). "Inferred" = from symbols or loose strings (vocabulary: Unknown until tested). Class per D-079: Read → D Medium; Inferred → D Low.

| Feature ID | Screen | Description | Status | Class |
|---|---|---|---|---|
| FDM-0001 | Main list | Single unified download list (HTTP and torrent items together) — One list for all download types; batch parents shown as one row | Read | D Medium |
| FDM-0002 | Main list | Filter bar (Classic UI): All / Active / Completed — 3 quick filters above the list | Read | D Medium |
| FDM-0003 | Main list | Filter menu (New UI): All files / Active / Completed / Uncompleted — 'Uncompleted' only appears while unfinished downloads exist; button label 'Filter' | Read | D Medium |
| FDM-0004 | Main list | 'Missing Files' filter — Shown only when at least one download has missing files; auto-resets when none remain | Read | D Medium |
| FDM-0005 | Main list | Sort menu (New UI): Old / Newest, A-Z / Z-A, By size: small / large, By status: ascending / descending — 8 options, button label 'Sort'; stored in AppSettings SortBy + SortAscendingOrder | Read | D Medium |
| FDM-0006 | Main list | Sort dialog (Classic UI): By date / By name / By size with Ascending / Descending — Radio list + direction | Read | D Medium |
| FDM-0007 | Main list | Search in downloads by title — Search field / toolbar; live title filter; message 'No results found for "…"' with 'Show all' | Read | D Medium |
| FDM-0008 | Main list | Empty-state messages — 'Download list is empty. Add new download URL.', 'No active downloads', 'No completed downloads' | Read | D Medium |
| FDM-0009 | Main list | Multi-select mode (long-press a row) — Long press checks the row; header shows 'Selected: %1' with an abort (X) button | Read | D Medium |
| FDM-0010 | Main list | Select menu: All / Downloads only / Uploads only / Completed / Stopped — Checks every row of the chosen state in one tap; button label 'Select' | Read | D Medium |
| FDM-0011 | Main list | Selection action bar: Start, Pause, Delete, Select all / none, More — 5 buttons; 'More' opens the context menu for the whole selection | Read | D Medium |
| FDM-0012 | Main list | Tap behaviour on a row — Finished file -> open; finished folder -> open folder; batch parent -> show children; otherwise -> details … | Read | D Medium |
| FDM-0013 | Main list | Row content: title, progress bar, download / upload speed, status text, priority mark — Speed shown while running; '%1 left' remaining time; locked rows dimmed to 40 % | Read | D Medium |
| FDM-0014 | Main list | File icon / media preview thumbnail in each row — Preview image per download; video thumbnails extracted with FFmpeg | Read | D Medium |
| FDM-0015 | Main list | Per-row start / pause button — Round action button on every row; shows a check mark when selected | Read | D Medium |
| FDM-0016 | Main list | Per-row menu button (three dots) — Opens the item context menu | Read | D Medium |
| FDM-0017 | Statuses | Download status set — Requesting info, Queued, Paused / Stopped, Download complete / Completed, Unknown file size, '%1 left', … | Read | D Medium |
| FDM-0018 | Statuses | Long-operation states — Moving, Converting to mp3, Converting to mp4, Calculating hash (Checking for viruses exists in the shared … | Read | D Medium |
| FDM-0019 | Statuses | Missing-file states: 'Disk is missing' / 'File is missing' — Shown on finished rows whose storage or file disappeared | Read | D Medium |
| FDM-0020 | Statuses | Environment wait reasons — Low battery, Data roaming disabled, No Internet connection, Mobile data use disabled (shown in the toolbar … | Read | D Medium |
| FDM-0021 | Main list | Batch (parent) download drill-down — Parent row -> 'Show downloads'; child list with a back header showing the batch title; Android Back closes it | Read | D Medium |
| FDM-0022 | Navigation | Bottom navigation bar (New UI) — Downloads list, Search, centre Add (+) button, Settings, Menu | Read | D Medium |
| FDM-0023 | Navigation | Left drawer + floating '+' button (Classic UI) — Hamburger opens a drawer with the main menu and 'Add new download'; round '+' button hides while scrolling | Read | D Medium |
| FDM-0024 | Main menu | Main menu action set — Paste urls from clipboard, Paste urls from file, Start/Stop all seeding downloads, Browser, Settings, … | Read | D Medium |
| FDM-0025 | Main menu | Paste urls from clipboard — Adds every URL found in the clipboard (multi-link) | Read | D Medium |
| FDM-0026 | Main menu | Paste urls from file — File dialog: Text files (*.txt) / All files; one URL per line; errors 'Line %1 contains an invalid URL…', … | Read | D Medium |
| FDM-0027 | Main menu | Quit with confirmation — 'Are you sure you want to quit?' | Read | D Medium |
| FDM-0028 | Main menu | Quit warning listing operations that cannot be resumed — 'There are operations with no resume capability in progress': Downloads with no resume support (%1), … | Read | D Medium |
| FDM-0029 | Navigation | Android Back key handling — Pops the page stack, leaves select / search mode, closes batch view, then exits | Read | D Medium |
| FDM-0030 | Main toolbar | Traffic usage mode button (Low / Medium / High / Snail) — Opens the mode dialog; current mode shown in the toolbar / status area; title 'Traffic usage mode' | Read | D Medium |
| FDM-0031 | Main toolbar | Header colour changes while Snail mode is on — appTitleBgColorInSnailMode replaces the normal title colour | Read | D Medium |
| FDM-0032 | Download context menu | Save and complete — Visible when the download can be finalised early (e.g. unknown-size / stream download); keeps what was … | Read | D Medium |
| FDM-0033 | Download context menu | Abort (running file operation) — Aborts a long operation such as moving, converting or hashing | Read | D Medium |
| FDM-0034 | Download context menu | Set priority: High / Normal / Low — Checkable group; also for a multi-selection | Read | D Medium |
| FDM-0035 | Download context menu | Restart — Re-downloads from scratch | Read | D Medium |
| FDM-0036 | Download context menu | Open — Opens the finished file with the system handler (hidden in remote-control mode) | Read | D Medium |
| FDM-0037 | Download context menu | Show in folder — Opens the containing folder (Samsung My Files intent or generic folder intent); 'No supported file … | Read | D Medium |
| FDM-0038 | Download context menu | Share file — ACTION_SEND with EXTRA_STREAM through the app's FileProvider; chooser title 'Share File' | Read | D Medium |
| FDM-0039 | Download context menu | Report problem (failed download) — Sends an error report for the failed download; consent dialog 'A bug report will be sent to the server… We … | Read | D Medium |
| FDM-0040 | Download context menu | Enable auto retry for this kind of errors — Per-error-class user override of the auto-retry policy; restarts the download when switched on | Read | D Medium |
| FDM-0041 | Download context menu | Show info — Opens the download details page | Read | D Medium |
| FDM-0042 | Download context menu | Files — Opens the details page on the Files tab | Read | D Medium |
| FDM-0043 | Download context menu | Rename file — Finished single-file downloads; page 'Rename file' / 'Enter new name'; error 'A file with that name … | Read | D Medium |
| FDM-0044 | Download context menu | Move to... — Folder picker; failure dialog 'Moving download failed' / 'Unable to move: %1' with Try again / Cancel | Read | D Medium |
| FDM-0045 | Download context menu | Delete file — Dialog 'Delete this file?' / 'Delete selected files?' with OK / 'Delete files', 'Remove from list', Cancel | Read | D Medium |
| FDM-0046 | Download context menu | Remove from list — Removes the entry and keeps the file | Read | D Medium |
| FDM-0047 | Dialogs | Delete-failure dialog: Try again / Ignore / Ignore all / Abort — 'Download deleting failed' | Read | D Medium |
| FDM-0048 | Dialogs | Extraneous-files warning when deleting a download folder — 'Extraneous files are detected' — 'The following folder contains extraneous files. Do you still want to … | Read | D Medium |
| FDM-0049 | Download context menu | Sequential download — Shown when the download type supports it (torrent) | Read | D Medium |
| FDM-0050 | Download context menu | Play file while it is still downloading — Shown when supported (previewable media) | Read | D Medium |
| FDM-0051 | Download context menu | Add mirror — Page 'Add mirror' / 'Enter mirror URL' for downloads flagged SupportsMirrors | Read | D Medium |
| FDM-0052 | Download context menu | Open download page — Opens the source web page of the download | Read | D Medium |
| FDM-0053 | Download context menu | Copy link — Copies the download URL | Read | D Medium |
| FDM-0054 | Download context menu | Check for update — Checks whether the remote resource changed | Read | D Medium |
| FDM-0055 | Download context menu | Change URL — Page 'Change download URL': 'Enter new URL', 'File location: %1', 'Start download' option | Read | D Medium |
| FDM-0056 | Download context menu | Convert to mp3 — Opens the MP3 converter page for one or several downloads | Read | D Medium |
| FDM-0057 | Download context menu | Convert to mp4 — Opens the MP4 converter page | Read | D Medium |
| FDM-0058 | Download context menu | File integrity — Finished single-file downloads whose file is present | Read | D Medium |
| FDM-0059 | Download context menu | Schedule — Opens the scheduler dialog for the item or the selection | Read | D Medium |
| FDM-0060 | Download context menu | Add trackers — Text area, one tracker per line; last entry remembered (btAddTString) | Read | D Medium |
| FDM-0061 | Download context menu | Disable seeding — Per download (disablePostFinishedTasks) | Read | D Medium |
| FDM-0062 | Download context menu | Ignore upload ratio limit — Per download override of 'Stop seeding at ratio' | Read | D Medium |
| FDM-0063 | Download context menu | Force reannounce — Only for running torrents | Read | D Medium |
| FDM-0064 | Main menu | Start all seeding downloads / Stop all seeding downloads — Shown when seeding-capable finished downloads exist | Read | D Medium |
| FDM-0065 | Download details | Details page tabs: Info, Details, Files, Connections, Converted — Tabs appear according to download type; toolbar menu button opens the context menu | Read | D Medium |
| FDM-0066 | Download details | Size and progress fields — State, Total size / Downloaded '%1 of %2', Remaining, Progress | Read | D Medium |
| FDM-0067 | Download details | Download speed / Upload speed fields — Live values | Read | D Medium |
| FDM-0068 | Download details | Uploaded amount and ratio — 'Uploaded … ratio …' | Read | D Medium |
| FDM-0069 | Download details | Added at — Date / time the download was added; 'Today' / 'Yesterday' relative labels | Read | D Medium |
| FDM-0070 | Download details | Saved in / File — Destination folder and file name | Read | D Medium |
| FDM-0071 | Download details | Web page / Domain — Source page link and host | Read | D Medium |
| FDM-0072 | Download details | Priority selector inside details — High / Normal / Low | Read | D Medium |
| FDM-0073 | Download details | Progress map (segment map) — Graphical map of downloaded parts | Read | D Medium |
| FDM-0074 | Download details | Connections tab: Host / Port / Connection count — 'There are no connections' when empty | Read | D Medium |
| FDM-0075 | Download details | Files tab: tree with Name / Size / Progress / Priority — 'Filter by name...' field in the New UI | Read | D Medium |
| FDM-0076 | Download details | Per-file priority: High / Normal / Low / Skip — Changeable while downloading | Read | D Medium |
| FDM-0077 | Download details | File actions inside the tree — Open, Show in folder, File integrity, Convert video to mp3, Convert to mp4 | Read | D Medium |
| FDM-0078 | Download details | Converted tab — Converted files and folders with 'Filter by name...', Open, Show in folder / Open folder, '%n file(s)', … | Read | D Medium |
| FDM-0079 | Download details | Torrent details: Peers / Seeds with connected counts — 'Peers: N (connected: %1)', 'Seeds: N (connected: %1)' | Read | D Medium |
| FDM-0080 | Download details | Availability and Last seen complete — Hidden once the torrent is finished; 'N/A' when unknown | Read | D Medium |
| FDM-0081 | Download details | Tracker table: Tracker URL + Status — Status 'Updating...', 'OK', error text or warning, colour-coded | Read | D Medium |
| FDM-0082 | Add download | Add download page with URL field — Label 'Enter URL or choose torrent file'; title 'Add download' | Read | D Medium |
| FDM-0083 | Add download | URL pre-filled from the clipboard when it holds an acceptable link — Checked with AcceptableUrlTool, text is selected | Read | D Medium |
| FDM-0084 | Add download | Choose a .torrent file from storage — Folder button next to the URL field; filter 'Bittorrent files (*.torrent)' | Read | D Medium |
| FDM-0085 | Add download | Query file info before starting — 'Querying info. Please wait...' with a busy indicator; then the options page opens | Read | D Medium |
| FDM-0086 | Add download | Download / Download later buttons — 'Download later' adds the item paused; available already while info is being queried | Read | D Medium |
| FDM-0087 | Add download | 'Server has returned a web page.' error with open-in-browser link — 'Click to open it in the web browser.' | Read | D Medium |
| FDM-0088 | Add download | 'Save to' combo with recent folders — Recent folders list; each entry removable with an X | Read | D Medium |
| FDM-0089 | Add download | Folder picker button for this download — Opens the in-app folder picker | Read | D Medium |
| FDM-0090 | Add download | File name field — Editable before the download starts | Read | D Medium |
| FDM-0091 | Add download | Size / free-space line and write-access check — 'Size: %1 (Disk space: %2)', 'Disk space: %1', 'Size: %1', 'No write access to the selected directory' … | Read | D Medium |
| FDM-0092 | Add download | 'Play file while it is still downloading' checkbox — Only for previewable media files of at least 40 MB | Read | D Medium |
| FDM-0093 | Add download | Scheduler button in the add page — Highlighted when a schedule is set | Read | D Medium |
| FDM-0094 | Add download | File selection tree at add time — For multi-file downloads; selected size updates the size line | Read | D Medium |
| FDM-0095 | Add download (batch) | 'Create subfolder' field for batch downloads — Replaces 'File name' when several links are added | Read | D Medium |
| FDM-0096 | Add download (batch) | Link list with per-link check boxes, Select all / Select none — 'Download links (%1 selected)' | Read | D Medium |
| FDM-0097 | Add download (batch) | Selection cap of 100 links per batch — 'You can select no more than %1 links at a time'; batchDownloadMaxUrlsCount default 100 | Read | D Medium |
| FDM-0098 | Add download (batch) | 'Load more' lazy retrieval of further links — Also triggered when the list is scrolled to the end | Read | D Medium |
| FDM-0099 | Add download (batch) | Skipped-links summary — 'Skipped downloads: duplicates (%1), invalid (%1), unsupported (%1)' | Read | D Medium |
| FDM-0100 | Dialogs | 'The download already exists' dialog — Skip / Skip all (%1) / Download | Read | D Medium |
| FDM-0101 | Dialogs | HTTP authentication prompt — 'Authentication required', 'The site says: "%1"', Username, Password, Remember | Read | D Medium |
| FDM-0102 | Dialogs | Proxy authentication prompt — 'The proxy %1 requires a username and password.' | Read | D Medium |
| FDM-0103 | Dialogs | Saved credentials ('Remember') — Stored by host / realm | Read | D Medium |
| FDM-0104 | Dialogs | SSL certificate warning — 'Security risk' — 'SSL Certificate is not valid.' with SHA-256 and SHA1 fingerprints; Accept / Continue … | Read | D Medium |
| FDM-0105 | Dialogs | Unknown SSH host key prompt — 'The authenticity of the host can't be established.', '%1 key fingerprints', 'If you trust this host, … | Read | D Medium |
| FDM-0106 | Dialogs | Mobile data usage prompt — 'Waiting for Wi-Fi to start download.' — 'Would you like to enable usage of mobile data? *' Yes / No, … | Read | D Medium |
| FDM-0107 | Dialogs | File-exists dialog — 'Warning: file exists already': Rename (countdown, auto-chosen) / Overwrite / Abort; 'Remember my choice … | Read | D Medium |
| FDM-0108 | Dialogs | 'Remote resource changed' dialog — Always re-download / Re-download / Cancel | Read | D Medium |
| FDM-0109 | Dialogs | Expired-link dialog ('Download Failure') — 'Can't resume download. Download link likely expired…' — 'Update download' opens the source page; Close | Read | D Medium |
| FDM-0110 | Dialogs | Pause warning for non-resumable downloads — 'This download can't be resumed after pausing' — Pause / Cancel | Read | D Medium |
| FDM-0111 | System integration | Open-with handler for http / https links (any MIME type) — ACTION_VIEW, BROWSABLE, scheme http/https, mimeType */* | Read | D Medium |
| FDM-0112 | System integration | Link handler by file extension (967 extensions) — http/https pathPattern for 967 extensions (7z, apk, avi, exe, iso, mkv, mp3, mp4, pdf, rar, torrent, zip … | Read | D Medium |
| FDM-0113 | System integration | magnet: link handler — ACTION_VIEW scheme magnet | Read | D Medium |
| FDM-0114 | System integration | .torrent handler (MIME application/x-bittorrent over http, https, content) — ACTION_VIEW | Read | D Medium |
| FDM-0115 | System integration | Local *.torrent file handler (file:// path pattern) — ACTION_VIEW scheme file, pathPattern *.torrent | Read | D Medium |
| FDM-0116 | System integration | fdm:// custom scheme — Used for remote-control pairing: fdm://remote_control/?id=%1&password=%2 | Read | D Medium |
| FDM-0117 | System integration | Share target on the main activity (ACTION_SEND */*) — Text links and shared file content (file name read from _display_name) | Read | D Medium |
| FDM-0118 | System integration | Share target 'FDM' for text links (SendActivity) — ACTION_SEND text/plain, excluded from recents | Read | D Medium |
| FDM-0119 | System integration | Share target 'FDM Browser' (SendToBrowserActivity) — ACTION_SEND text/plain; opens the shared link in the built-in browser | Read | D Medium |
| FDM-0120 | Built-in browser | Built-in web browser (WebView, separate task) — Menu item 'Browser'; task affinity ':webbrowser'; removed from recents automatically | Read | D Medium |
| FDM-0121 | Built-in browser | First-use explanation dialog — 'You're about to open a built-in web browser. It helps you to add downloads… (e.g. Google Drive downloads) … | Read | D Medium |
| FDM-0122 | Built-in browser | Tabs: New tab / Close tab, tab strip — Several tabs; tab state saved (browserTabs, selectedBrowserTab) | Read | D Medium |
| FDM-0123 | Built-in browser | Open in new tab (link context menu) — Long-press on a link | Read | D Medium |
| FDM-0124 | Built-in browser | Address bar ('Enter URL') with Google search fallback — Non-URL text is sent to https://www.google.com/search?q=…; no search-engine choice | Read | D Medium |
| FDM-0125 | Built-in browser | Refresh / Stop buttons and page progress bar — Action | Inferred | D Low |
| FDM-0126 | Built-in browser | 'Back to FDM' menu item — 'Back to %1' returns to the download list | Read | D Medium |
| FDM-0127 | Built-in browser | Bookmarks: Add bookmark / Remove bookmark / Bookmarks list — Separate Bookmarks screen with pull-to-refresh; long-press to remove with 'Are you sure you want to remove … | Read | D Medium |
| FDM-0128 | Built-in browser | Download media — Menu item enabled when the page has detected media (bibHasMedia / bibDownloadMedia) | Read | D Medium |
| FDM-0129 | Built-in browser | Download all links — Collects a[href] and img[src] from the page; 'No links found' / 'Unable to collect links' | Read | D Medium |
| FDM-0130 | Built-in browser | Download selected links — Only links inside the current text selection; 'No links in selection' | Read | D Medium |
| FDM-0131 | Built-in browser | Desktop site — Per tab; rewrites the User-Agent to an X11 Linux profile and widens the viewport | Read | D Medium |
| FDM-0132 | Built-in browser | Clear cookies — Confirm 'Clear all browser cookies? This will sign you out of websites.' YES / NO; toast 'Cookies cleared' | Read | D Medium |
| FDM-0133 | Built-in browser | Clear site data — Confirm 'Clear all browser cookies and website storage?…'; toast 'Site data cleared' | Read | D Medium |
| FDM-0134 | Built-in browser | Downloads started in the browser are handed to the download manager — URL, cookies, request and response headers and page URL are passed (NewDownloadInfo) | Inferred | D Low |
| FDM-0135 | Built-in browser | POST / form-submit capture for downloads — Injected script hooks form submit and XMLHttpRequest so POST bodies reach the downloader | Read | D Medium |
| FDM-0136 | Built-in browser | SSL error prompt in the browser — 'SSL Certificate Error' with reason (not trusted / hostname mismatch / expired / not yet valid) and … | Inferred | D Low |
| FDM-0137 | Built-in browser | Web pages follow the app dark theme — WebView ALGORITHMIC_DARKENING / FORCE_DARK driven by the app theme | Inferred | D Low |
| FDM-0138 | Built-in browser | Clipboard URL offered in the address bar — m_allowAutoPasteFromClipboard / getUrlFromClipboard | Inferred | D Low |
| FDM-0139 | Built-in browser | Persistent cookie store shared with downloads — Cookies kept in SharedPreferences 'cookieStore' | Inferred | D Low |
| FDM-0140 | Engine modules | HLS (m3u8) download module — libdownloadsm3u: extended M3U parser, stream download, playlist reloader | Inferred | D Low |
| FDM-0141 | Engine modules | Live playlist reloading for HLS — m3umediaplaylistreloader | Inferred | D Low |
| FDM-0142 | Engine modules | Fragment / segment downloader for media — libdownloadsfragments; independentsegmentsdownloader in the shared core | Inferred | D Low |
| FDM-0143 | Engine modules | Merge separate audio and video streams with FFmpeg — Status 'Merging media streams'; error '%1 returned non-zero (%2) exit status' | Read | D Medium |
| FDM-0144 | Engine modules | Default preferred video height 1080 (no quality picker in the mobile UI) — defaultPreferredVideoHeight: 1080; quality / file-type / subtitle pickers exist only in the desktop QML | Read | D Medium |
| FDM-0145 | Engine modules | Subtitle language defaults in the download builder — defaultSubtitlesList (Afrikaans, Albanian, Amharic …); no mobile selector | Inferred | D Low |
| FDM-0146 | Store build | YouTube downloading is switched off in this build — Feature flag YT (11) is never registered; string 'YouTube downloads are not available' | Inferred | D Low |
| FDM-0147 | Notifications | 'Ready to play' notification — Opens the partially downloaded audio / video with ACTION_VIEW (audio/*, video/*) | Read | D Medium |
| FDM-0148 | MP3 converter | Convert to mp3 page: Save to + bitrate mode — 'Convert to mp3 with adjustable bitrate'; 'Constant bitrate of value' or 'Variable bitrate (VBR)'; path … | Read | D Medium |
| FDM-0149 | MP3 converter | Constant bitrate list — 320 (CD quality), 256 (High quality, default), 224, 192 (Medium quality), 160, 128 (Radio quality), 112, … | Read | D Medium |
| FDM-0150 | MP3 converter | VBR presets — From 220–260, 190–250, 170–210, 150–195, 140–185, 120–150, 100–130, 80–120, 70–105, 45–85 kbps (default … | Read | D Medium |
| FDM-0151 | MP4 converter | Convert to mp4 page: Save to — Destination folder only; last folder remembered (mp4ConverterDestinationDir) | Read | D Medium |
| FDM-0152 | Converter dialogs | Destination-exists policy for conversion — 'Destination files already exists': Overwrite All / Rename All / Skip All / Abort | Read | D Medium |
| FDM-0153 | Converter dialogs | 'Convert failed' dialog with the list of failed files — Message | Read | D Medium |
| FDM-0154 | Engine modules | Bundled FFmpeg (LGPL) with libmp3lame and dav1d — Built without network; mp4 muxer, mpegts demuxer, concat/file protocols; errors 'FFmpeg was not found.', … | Inferred | D Low |
| FDM-0155 | File integrity | Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512 — Progress 'Calculating %1%' | Read | D Medium |
| FDM-0156 | File integrity | 'Compare with' field — Result 'Verification OK' / 'Verification failed' | Read | D Medium |
| FDM-0157 | BitTorrent settings | BitTorrent settings page — Settings > BitTorrent settings | Read | D Medium |
| FDM-0158 | BitTorrent settings | Encryption — No encryption allowed / Prefer encryption / Require encryption (BtEncryptionPolicy) | Read | D Medium |
| FDM-0159 | BitTorrent settings | Enable DHT to find more peers — BtEnableDht | Read | D Medium |
| FDM-0160 | BitTorrent settings | Enable PeX to find more peers — BtEnablePex; shows 'Restart is required' | Read | D Medium |
| FDM-0161 | BitTorrent settings | Enable Local Peer Discovery to find more peers — BtEnableLsd | Read | D Medium |
| FDM-0162 | BitTorrent settings | Enable uTP — BtEnableUtp | Read | D Medium |
| FDM-0163 | BitTorrent settings | Use system defined port for incoming connections — Shows 'Current port: %1' while on (BtSessionPort <= 0) | Read | D Medium |
| FDM-0164 | BitTorrent settings | Custom port — 0–65535, digits only | Read | D Medium |
| FDM-0165 | BitTorrent settings | Use UPnP / NAT-PMP port forwarding — BtEnablePortForwarding | Read | D Medium |
| FDM-0166 | BitTorrent settings | Enable list of predefined trackers — Editable list, one per line ('Please enter one item per line'); accepts http, https, udp, ws, wss; help … | Read | D Medium |
| FDM-0167 | Traffic limits | Stop seeding at ratio (per traffic mode) — Low / Medium / High each: 1, 2, 3, 4, Unlimited, Custom… (decimal > 0) | Read | D Medium |
| FDM-0168 | Advanced settings | Do not share files when running on battery — DisablePostFinishedTasksOnBattery | Read | D Medium |
| FDM-0169 | Engine modules | Magnet metadata retrieval — Status 'Requesting info' | Inferred | D Low |
| FDM-0170 | Engine modules | Torrent engine: libtorrent 2.x — libdownloadsbt (10.3 MB); DHT bootstrap dht.libtorrent.org:25401 | Inferred | D Low |
| FDM-0171 | Engine modules | Fast-resume data with rejection handling — Error 'Fast resume failure' | Read | D Medium |
| FDM-0172 | Dialogs | Merge trackers when the same torrent is added again — String 'Merge trackers' in the torrent translation file; shown by the duplicate-download logic | Inferred | D Low |
| FDM-0173 | Traffic mode dialog | Traffic mode dialog: Slow / Moderate / Fast mode cards — Each card shows 'Download speed' (or Unlimited) and 'Max. number of simultaneous downloads'; tap selects | Read | D Medium |
| FDM-0174 | Traffic mode dialog | Snail mode switch — 'Frees bandwidth without stopping downloads.' / 'Frees up as much Internet bandwidth as possible without … | Read | D Medium |
| FDM-0175 | Traffic mode dialog | 'Change traffic limits' shortcut — Opens Settings > Traffic limits | Read | D Medium |
| FDM-0176 | Traffic limits | Download speed limit per mode (Low / Medium / High) — 32, 64, 128, 256, 512, 1024, 1536, 2048, 4096 KB/s, Unlimited, Custom… (whole KB/s, max 6 digits, > 0) | Read | D Medium |
| FDM-0177 | Traffic limits | Upload speed limit per mode — Same option list as download speed | Read | D Medium |
| FDM-0178 | Traffic limits | Maximum number of connections per mode — Integer > 0 for Low / Medium / High | Read | D Medium |
| FDM-0179 | Traffic limits | Maximum number of connections per server per mode — Integer > 0 | Read | D Medium |
| FDM-0180 | Traffic limits | Maximum number of simultaneous downloads per mode — Integer > 0; shown in the mode dialog as 'Maximum parallel downloads' | Read | D Medium |
| FDM-0181 | Traffic limits | Enable additional downloads to optimize speed — Sets MaxAdditionalSmallDownloads and MaxAdditionalDownloadsIfTotalSpeedIsTooSlow to 1 / 0 | Read | D Medium |
| FDM-0182 | Traffic limits | Pause slow downloads and let others go first — 'Speed does not exceed' 0 / 32 / 64 / 128 / 256 / 512 KB/s / Custom 'for' 30 seconds / 1 / 3 / 5 / 10 minutes | Read | D Medium |
| FDM-0183 | Traffic limits | Validation of traffic settings — 'Invalid traffic limits settings. Close anyway?' | Read | D Medium |
| FDM-0184 | Engine | Implicit waiting queue ('Queued') — Downloads beyond the simultaneous limit wait as 'Queued' | Read | D Medium |
| FDM-0185 | Engine | Traffic mode restored at start-up — DmCoreSettings keys CurrentTrafficUsageMode, RestoreCurrentTrafficUsageModeAtStartup | Inferred | D Low |
| FDM-0186 | Engine modules | Multi-connection segmented HTTP download — Sections with Range requests (wwwdownloadsection); per-server connection caps from the traffic mode | Inferred | D Low |
| FDM-0187 | Engine modules | Resume detection — Accept-Ranges / Content-Range parsing; error 'No resume support' | Inferred | D Low |
| FDM-0188 | Engine modules | Embedded libcurl 8.7.1 transfer engine — With zlib and libssh2 1.11.0; OpenSSL 3 | Inferred | D Low |
| FDM-0189 | Engine modules | HTTP / HTTPS downloads — Message | Read | D Medium |
| FDM-0190 | Engine modules | FTP downloads — FTP proxy fields in settings; curl ftp / ftps protocol strings | Inferred | D Low |
| FDM-0191 | Engine modules | SFTP downloads through libssh2 — SFTP / SCP code linked in; host-key prompt in the UI | Inferred | D Low |
| FDM-0192 | Downloads settings | Automatically retry failed downloads — AutoRetryFailedDownloads | Read | D Medium |
| FDM-0193 | Downloads settings | Do not download web pages — DetectUnwantedDownloadErrors | Read | D Medium |
| FDM-0194 | Downloads settings | Use server time for file creation — TakeLastModifiedDateFromServer | Read | D Medium |
| FDM-0195 | Engine modules | ETag comparison between downloads — WwwDownloadSection::compareDownloadsByHttpEtag | Inferred | D Low |
| FDM-0196 | Engine modules | File name from Content-Disposition (quoted, RFC 5987 UTF-8, base64 encoded-word) — Four regular expressions for filename / filename* | Inferred | D Low |
| FDM-0197 | Engine modules | Default User-Agent imitates Chrome on Android — 'Mozilla/5.0 (Linux; Android %1) … Chrome/114.0.5735.196 Mobile Safari/537.36'; key … | Inferred | D Low |
| FDM-0198 | Engine modules | Suffix for partial files — DmCoreSettings key PartialDownloadFileSuffix (value not recovered) | Inferred | D Low |
| FDM-0199 | Errors | HTTP status error catalogue — Named 4xx / 5xx errors (Bad Request, Unauthorized, Forbidden, Not Found, Too Many Requests, Bad Gateway, … | Read | D Medium |
| FDM-0200 | Errors | Transport and file error catalogue — Connection refused / closed / failure, Host not found, Timed out, SSL handshake failed, Network error, … | Read | D Medium |
| FDM-0201 | Errors | 'Unwanted behavior detected' / 'Resource changed on server' / 'Files were modified' errors — Engine-level guard messages | Read | D Medium |
| FDM-0202 | Advanced settings | Backup the list of downloads every … — Switch + 5 minutes / 15 minutes / 1 hour / 3 hours (default) / 1 day | Read | D Medium |
| FDM-0203 | Errors | Damaged download list recovery — 'The list of downloads is damaged. %1 has failed to restore it from backup.' — 'Would you like to erase it … | Read | D Medium |
| FDM-0204 | Engine modules | Downloads reset on network change — ResetDownloadsOnNetworkChangeManager | Inferred | D Low |
| FDM-0205 | Settings (general) | Use mobile network — AllowToUseMobileNetworks; off = Wi-Fi only | Read | D Medium |
| FDM-0206 | Settings (general) | Allow data roaming — AllowToUseRoamingNetworks; note 'Using mobile data while roaming may result in additional charges.' | Read | D Medium |
| FDM-0207 | Proxy settings | Proxy mode: System proxy / No proxy / Configure manually — Page title 'Proxy settings' (menu entry 'Network settings') | Read | D Medium |
| FDM-0208 | Proxy settings | Manual HTTP and HTTPS proxy (Address, Port) — Port 1–65535 | Read | D Medium |
| FDM-0209 | Proxy settings | Manual FTP proxy (Address, Port) — Action | Read | D Medium |
| FDM-0210 | Proxy settings | Manual SOCKS5 proxy (Address, Port) — Action | Read | D Medium |
| FDM-0211 | Proxy settings | Proxy validation — 'Invalid proxy settings' when no host is given or a port is out of range; applied 500 ms after typing | Read | D Medium |
| FDM-0212 | Remote control settings | Don't use network proxy (for remote access) — DontUseNetworkProxyForRemoteAccess | Read | D Medium |
| FDM-0213 | Manifest | Cleartext HTTP allowed — usesCleartextTraffic=true | Read | D Medium |
| FDM-0214 | Scheduler dialog | Per-download Scheduler switch — 'Start and pause downloads at specified time'; works for a multi-selection | Read | D Medium |
| FDM-0215 | Scheduler dialog | From / To time pickers and 'All the day' — Minutes resolution; 'All the day' = 00:00–24:00 | Read | D Medium |
| FDM-0216 | Scheduler dialog | Weekday selection and 'Everyday' — Sun–Sat check boxes, first day follows the locale; Apply disabled until a day is chosen ('Set days of the … | Read | D Medium |
| FDM-0217 | Scheduler dialog | Schedule remembered as default for new downloads — EnableSchedulerForNewDownloads + ScheduleForNewDownloads saved when set from the add page | Read | D Medium |
| FDM-0218 | Background | Alarm that starts the service at the next schedule time — MyAlarmReceiver + setStartServiceAlarm / AndroidAppServiceStartScheduler | Read | D Medium |
| FDM-0219 | Advanced settings | Launch at startup (minimized) — Autostart after boot (BOOT_COMPLETED, QUICKBOOT_POWERON) | Read | D Medium |
| FDM-0220 | Background | Service relaunch when the charger is connected — AutoStartBroadcastReceiver also listens to ACTION_POWER_CONNECTED | Read | D Medium |
| FDM-0221 | Advanced settings | Do not allow downloads if battery level drops below … — Switch + 5 %–100 % in 5 % steps, default 15 % | Read | D Medium |
| FDM-0222 | Downloads settings | Automatically remove completed downloads from download list — Switch + 'Immediately' or 'In' N 'days' | Read | D Medium |
| FDM-0223 | Downloads settings | Automatically remove deleted files from download list — AutoRemoveDownloadsWithMissingFiles | Read | D Medium |
| FDM-0224 | Downloads settings | Start downloading without confirmation — SilentModeForNewDownloads; skips the add dialog | Read | D Medium |
| FDM-0225 | Downloads settings | Default download folder: automatic or fixed — 'Choose default download folder automatically' / 'Fixed default download folder' | Read | D Medium |
| FDM-0226 | Downloads settings | Suggest folders based on file type — DownloadPathDependsOnFileType | Read | D Medium |
| FDM-0227 | Downloads settings | Suggest folders based on download URL — DownloadPathDependsOnSourceUrl | Read | D Medium |
| FDM-0228 | Downloads settings | Path macros for the fixed folder — %content_type%, %server%, %path_on_server%, %year%, %month%, %day%, %date% ('Macros' menu) | Read | D Medium |
| FDM-0229 | Downloads settings | Built-in content-type folders — Video, Music, Pictures, Documents, Miscellaneous | Read | D Medium |
| FDM-0230 | Advanced settings | File exists reaction — Rename / Overwrite / Always ask | Read | D Medium |
| FDM-0231 | Folder picker | In-app folder picker with storage switcher — 'Select folder' / 'Select file'; storages from Android volumes (label, primary, removable); breadcrumb … | Read | D Medium |
| FDM-0232 | Folder picker | Create folder — Dialog 'Create folder' | Read | D Medium |
| FDM-0233 | Folder picker | Sort folder content — By date / By name / By size, Ascending / Descending (New UI: Old, Newest, A-Z, Z-A, By size: small / large) | Read | D Medium |
| FDM-0234 | Background | Removable-storage monitoring — MEDIA_MOUNTED / MEDIA_UNMOUNTED receiver; periodic refresh fallback; feeds the 'Disk is missing' state | Inferred | D Low |
| FDM-0235 | Manifest | Storage permission with legacy external storage — WRITE_EXTERNAL_STORAGE, requestLegacyExternalStorage and preserveLegacyExternalStorage = true; no … | Read | D Medium |
| FDM-0236 | Notifications | Foreground-service notification with total progress and speed — Title 'Downloading...'; progress bar (determinate / indeterminate); text '%1 of %2 at %3' / '%1 of unknown … | Read | D Medium |
| FDM-0237 | Notifications | Notification action 'PAUSE ALL' — NotificationActionService action pauseAll | Read | D Medium |
| FDM-0238 | Notifications | Notification action 'SNAIL MODE' / 'DISABLE SNAIL MODE' — NotificationActionService action toggleSnail | Read | D Medium |
| FDM-0239 | Notifications | Two notification channels — 'Free Download Manager Service Channel' and 'Miscellaneous notifications' | Read | D Medium |
| FDM-0240 | Notifications | Event notifications: download added / complete / failed — 'Download added', 'Download complete', 'Downloads complete', 'Download failed', 'Downloads failed'; keys … | Inferred | D Low |
| FDM-0241 | Notifications | 'Actions required' notice — 'Actions are required for the download to proceed' / 'Actions required' | Inferred | D Low |
| FDM-0242 | Sounds settings | Use sounds — EnableSoundNotifications | Read | D Medium |
| FDM-0243 | Sounds settings | Per-event sounds — Downloads added / Downloads completed / Downloads failed / No active downloads; each with play (test), … | Read | D Medium |
| FDM-0244 | Permissions dialog | Missing-permissions dialog — '%1 is missing permissions': Storage '(required)' and Notifications with reasons; 'Grant permissions', … | Read | D Medium |
| FDM-0245 | Background | Wake lock while the service runs — WAKE_LOCK permission; acquireWakeLock / releaseWakeLock | Read | D Medium |
| FDM-0246 | Settings (general) | Choose theme: System / Light / Dark — Default System; note 'A light theme will be used, if the system theme is unknown.' | Read | D Medium |
| FDM-0247 | Settings (general) | UI style: New / Classic — uiVersion 2 / 1; two complete layouts (bottom bar vs drawer + toolbar) | Read | D Medium |
| FDM-0248 | Advanced settings | Fonts zoom — 70 %, 80 %, 90 %, 100 %, 110 %, 120 %, 130 %, 140 % (New UI only) | Read | D Medium |
| FDM-0249 | Settings (general) | Language picker — 35 interface languages (English + 34 translation files) with flag icons | Read | D Medium |
| FDM-0250 | Settings (general) | Shipped translations — ar, bg, bn_BD, cs_CZ, da, de, el, es, fa, fr, hi, hu, id, it, ja, ko, lt, lv, my, nl, pl, pt_BR, pt_PT, … | Read | D Medium |
| FDM-0251 | Localisation | Arabic translation and right-to-left layout — fdm_ar.qm: 1,429 main strings + 32 torrent strings; LayoutMirroring enabled for RTL locales | Read | D Medium |
| FDM-0252 | Layout | Material-style controls — Qt Quick Controls Material; IBM Plex Sans font bundled | Read | D Medium |
| FDM-0253 | Layout | Adaptive layout for small screens and rotation — smallScreen < 500 px, verySmallScreen < 400 px; orientation unspecified | Read | D Medium |
| FDM-0254 | Settings | Settings map — Language, general switches, Downloads settings, Network settings, Traffic limits, Sounds settings, … | Read | D Medium |
| FDM-0255 | Settings | Reset settings — 'Default settings' — 'Restore default settings?'; enabled only when something differs from defaults | Read | D Medium |
| FDM-0256 | Settings (general) | Check for updates automatically / Install updates automatically — Present in the QML but gated by the Updates feature, which the Android binary never registers (updates … | Inferred | D Low |
| FDM-0257 | Advanced settings | Enable logging (Restart is required) — App.setLogDisabled | Read | D Medium |
| FDM-0258 | Troubleshooting | Hidden Troubleshooting page — Revealed by tapping the settings title several times (NClicksTrigger); 'Hide' link removes it again | Read | D Medium |
| FDM-0259 | Troubleshooting | Archive logs... / Archive service data... — Saves a ZIP ('Zip files (*.zip)') through a file dialog; 'Failed' on error | Read | D Medium |
| FDM-0260 | Troubleshooting | Enable enhanced logging — Debug verbosity; restart required | Read | D Medium |
| FDM-0261 | Troubleshooting | Enable LT alerts logging — libtorrent alerts; restart required | Read | D Medium |
| FDM-0262 | Troubleshooting | Enable downloads management logging — Restart required | Read | D Medium |
| FDM-0263 | Troubleshooting | Debug links 'Show GP vote offer UI' / 'Show Support project UI' — Untranslated developer test links | Read | D Medium |
| FDM-0264 | Main menu | 'Self Test' menu item / Self Test Mode — Only when the self-test module is available; SelfTest feature is not registered in this build | Inferred | D Low |
| FDM-0265 | Manifest | Android system backup allowed — allowBackup=true, fullBackupOnly=false | Read | D Medium |
| FDM-0266 | Bug report | Submit a bug report page — Title, Description, Name, E-mail, 'Attach %1 log files (recommended)', 'Required fields', Submit / … | Read | D Medium |
| FDM-0267 | Main menu | Contact support — External link to freedownloadmanager.org/support.htm | Read | D Medium |
| FDM-0268 | About | About dialog — 'Version %1 (%2)', build date, copyright '© %1, %2-%3'; third-party library notices (FFmpeg LGPL, OpenSSL) | Read | D Medium |
| FDM-0269 | Crash handling | Crash reporter with automatic restart — 'An internal error occurred. %1 needs to be restarted for further use.', 'Restart %1 automatically', … | Read | D Medium |
| FDM-0270 | Settings | 'Restart is required' link that restarts the app — Process restart through ProcessPhoenix ('triggering rebirth') | Read | D Medium |
| FDM-0271 | Remote control | Connect to remote FDM (desktop) by ID — 'Here you can connect to %1 running on your Windows/macOS/Linux PC'; ID field (upper-cased); ID and QR … | Read | D Medium |
| FDM-0272 | Remote control | Pair by scanning a QR code — QRCodeScannerActivity (ZXing) with CAMERA permission; toast 'Please grant camera permission to use the QR … | Read | D Medium |
| FDM-0273 | Remote control | Automatically connect at start-up — 'Automatically connect at %1 startup' | Read | D Medium |
| FDM-0274 | Remote control | Remote session screens — 'Connecting to remote %1 (%2)...', 'Getting data from remote %1 (%2)...', 'Loading', 'Connection to %1', … | Read | D Medium |
| FDM-0275 | Remote control | Relay through a vendor master server over TLS — fdmrc.freedownloadmanager.org; bundled CA certificate; password inside the pairing URL | Inferred | D Low |
| FDM-0276 | Remote control | Local-only actions hidden during a remote session — Open, Show in folder, Share file, Move to and Settings are disabled while connected | Read | D Medium |
| FDM-0277 | Third-party SDKs | Google Analytics for Firebase — AppMeasurement services / receiver, FirebaseInitProvider, AD_ID and install-referrer permissions; no … | Read | D Medium |
| FDM-0278 | Telemetry | Vendor telemetry endpoint — up.freedownloadmanager.org/fdm6/report/ with telemetryEvent / telemetryCategory parameters, app version, … | Inferred | D Low |
| FDM-0279 | Manifest | Requested permission set — INTERNET, ACCESS_NETWORK_STATE, WRITE_EXTERNAL_STORAGE, POST_NOTIFICATIONS, FOREGROUND_SERVICE, … | Read | D Medium |
| FDM-0280 | Manifest | No account or sign-in — No login UI in the mobile QML; the only identifiers are the remote-control ID and analytics IDs | Inferred | D Low |
| FDM-0281 | Background | Foreground service of type specialUse — Subtype text: 'This service is used to perform downloads created by the user which could take more than 6 … | Read | D Medium |
| FDM-0282 | Background | Download engine in a separate ':service' process — Same native library started with the '-service' argument; UI and engine talk over local IPC | Read | D Medium |
| FDM-0283 | System integration | Interface language follows the Android locale by default — AppSettings keys LocaleName, AndroidActivitySystemLocaleName | Inferred | D Low |
| FDM-0284 | Build | 64-bit only build, Android 9+ — Only lib/arm64-v8a; minSdk 28, targetSdk 36; 16 KB page-size link flags in the FFmpeg build | Read | D Medium |
| FDM-0285 | Business model | No advertising SDK and no in-app billing — No ad-network or billing classes in classes.dex; AD_ID permission comes with Firebase Analytics | Inferred | D Low |
| FDM-0286 | Business model | Donation prompts — Menu 'Support development'; banner 'Help shape %1' with 'Suggest & Support'; 'Support the project' / … | Read | D Medium |
| FDM-0287 | Business model | In-app rating prompt — 'Enjoy %1?' Not, really / Yes! -> 'Thanks a lot! Please rate on Google Play.' (OK, sure! / No, thanks / … | Read | D Medium |
| FDM-0288 | Distribution | Updates delivered by Google Play — In-app updater switched off (see update toggles); market:// link used for the store page | Inferred | D Low |

Store-listing and review claims (team4, S4) that add nothing beyond the APK rows are not repeated; the ones that conflict with the APK are in "Conflicts between sources".

### 6. Advanced features

| Feature | Detail | IDs | Class |
|---|---|---|---|
| Engine in its own process | `MyService` in `:service`, same native library started with `-service`, UI talks to it over local IPC | FDM-0282 | D Medium |
| Long-running foreground service without the 6-hour cap | `foregroundServiceType` specialUse with the written subtype "downloads … could take more than 6 hours to complete, so dataSync is not suitable anymore" | FDM-0281 | D Medium |
| Traffic usage modes | Three modes, each with its own download / upload limits, connection caps, per-server caps, max parallel downloads and seeding ratio; plus Snail mode | FDM-0167, 0173–0181 | D Medium |
| Queue self-tuning | "Enable additional downloads to optimize speed" and "Pause slow downloads and let others go first" with threshold and duration | FDM-0181, 0182 | D Medium |
| Per-error-class auto retry | User can enable auto retry for a specific error class from the failed item | FDM-0040 | D Medium |
| Browser capture with POST bodies | Injected script hooks form submit and XHR so POST downloads reach the engine; cookies and headers are handed over | FDM-0134, 0135 | D Medium, D Low |
| Mirrors | Add mirror URL to a running download | FDM-0051 | D Medium |
| Expired-link refresh | Dialog opens the source page to refresh the link; Change URL page | FDM-0055, 0109 | D Medium |
| Remote resource change detection | Check for update; "Remote resource changed" dialog with Always re-download; ETag comparison | FDM-0054, 0108, 0195 | D Medium, D Low |
| HLS and fragmented media with FFmpeg merge | Modules `libdownloadsm3u`, `libdownloadsfragments`; status "Merging media streams" | FDM-0140–0143 | D Low, D Medium |
| Torrent controls | Encryption policy, DHT / PeX / LSD / uTP, port, UPnP / NAT-PMP, predefined trackers, per-download seeding off, ratio override, reannounce, sequential download, per-file priority | FDM-0049, 0060–0063, 0076, 0157–0167 | D Medium |
| Remote control of desktop FDM | Pair by ID or QR; relay via vendor server | FDM-0271–0276 | D Medium, D Low |
| Download-list database backup and damaged-list recovery | Backup every 5 min … 1 day; restore-from-backup error path | FDM-0202, 0203 | D Medium |
| Path macros | `%content_type%`, `%server%`, `%path_on_server%`, `%year%`, `%month%`, `%day%`, `%date%` | FDM-0228 | D Medium |

### 7. Small features and settings

Examples that a casual review misses: "Save and complete" for streams of unknown size (FDM-0032); quit warning that counts non-resumable operations (FDM-0028); warning before pausing a non-resumable download (FDM-0110); extraneous-files guard when deleting a folder (FDM-0048); "Missing Files" filter and missing-disk state (FDM-0004, 0019, 0234); recent folders removable one by one (FDM-0088); write-access check before Download is enabled (FDM-0091); play-while-downloading offered only for media ≥ 40 MB (FDM-0092); batch cap 100 links with "Load more" (FDM-0097, 0098); skipped-links counts (FDM-0099); Snail-mode header colour (FDM-0031); per-event sounds (FDM-0243); font zoom 70–140 % (FDM-0248); "Today / Yesterday" labels (FDM-0069); charger-connected wake-up (FDM-0220); battery threshold default 15 % (FDM-0221).

### 8. Hidden or less obvious capabilities

| Capability | How to reach it | IDs | Class |
|---|---|---|---|
| Troubleshooting page with log archiving and three logging levels | Tap the settings title several times (NClicksTrigger) | FDM-0258–0263 | D Medium |
| Feature flags present but not registered in this build: Updates, Telemetry, YT (YouTube), SelfTest, RemoteControlServer, MarkOfTheWeb, FilesQuickLook | Not reachable; read from disassembly of `addFeature` calls (conditions not fully traced) | S1 §2 item 2; FDM-0146, 0256, 0264, 0278 | D Low |
| Default User-Agent imitating Chrome 114 on Android; no UA field | Not reachable from UI | FDM-0197 | D Low |
| Downloads reset on network change | Engine behaviour | FDM-0204 | D Low |
| Desktop interface (tags, export / import, antivirus hook, add-ons, browser-capture rules, media quality pickers, auto-shutdown) compiled into the same library but not loaded on a phone | Not reachable | S1 §5 | D Medium (presence in the Android library only; for the desktop product D Low, D-079(3)) |

### 9. Download engine technologies

| Layer | Technology | Source | Class |
|---|---|---|---|
| UI | Qt 6 / QML, Qt Quick Controls Material, IBM Plex Sans | S1 §1, §3; FDM-0252 | D Medium |
| HTTP / FTP / SFTP | libcurl 8.7.1 with libssh2 1.11.0 and zlib, OpenSSL 3, inside `libdownloadswww` | FDM-0188 | D Low |
| Segmentation | Range-based sections (`wwwdownloadsection`), per-server connection caps from the traffic mode; per-download thread count not exposed | FDM-0186; S1 §2 item 4 | D Low |
| Resume | Accept-Ranges / Content-Range parsing; "No resume support" error | FDM-0187 | D Low |
| BitTorrent | libtorrent 2.x in `libdownloadsbt`; DHT bootstrap dht.libtorrent.org:25401 | FDM-0170 | D Low |
| Media | `libdownloadsm3u` (HLS), `libdownloadsfragments`, FFmpeg (libavformat 62) with libmp3lame and dav1d, built without network | FDM-0140–0143, 0154 | D Low, D Medium |
| Persistence | Qt SQL + SQLite; download-list backups | S1 §3; FDM-0203 | D Medium |
| Process model | UI process + `:service` engine process + `:webbrowser` task + `:custom_activity` share targets + `:phoenix` restart | S1 §3 table | D Medium |

### 10. Supported protocols and file types

| Protocol or type | Evidence | Class |
|---|---|---|
| HTTP, HTTPS | Manifest schemes, engine module | D Medium |
| FTP (and FTPS strings in curl) | FTP proxy field; curl protocol table; no ftp:// link filter | D Low |
| SFTP (and SCP code linked) | libssh2 symbols; SSH host-key prompt | D Low |
| BitTorrent (.torrent via http, https, content, file) and magnet | Manifest filters; libtorrent | D Medium |
| HLS (m3u8), fragmented media, audio + video merge | Module names; merge status string | D Low |
| `data:`, Metalink, WebDAV, SMB, ed2k | Metalink "not found"; others NOT INVESTIGATED | — |
| File-type handler | VIEW for http/https paths ending in 967 extensions | D Medium (FDM-0112) |
| Conversion outputs | MP3 (CBR / VBR), MP4 | D Medium |

### 11. Browser integrations

There is no extension for any mobile browser. Capture paths are: the system "open with" chooser for http/https links (any MIME) and for 967 file extensions (FDM-0111, 0112); share targets "FDM" and "FDM Browser" (FDM-0117–0119); clipboard pre-fill in the add page (FDM-0083); and the built-in WebView browser with media detection, link collection and POST capture (FDM-0120–0139). Background clipboard monitoring was looked for and not found (S1 §6).

### 12. Automation capabilities

Weekly per-download scheduler with start and pause times (FDM-0214–0217), alarm-driven service start (FDM-0218), start at boot (FDM-0219), charger-connected restart (FDM-0220), auto retry with per-error override (FDM-0040, 0192), auto-remove completed or missing (FDM-0222, 0223), silent add (FDM-0224), path rules by type and source URL plus macros (FDM-0225–0228), traffic-mode self-tuning (FDM-0181, 0182). No public intent API, no Tasker plugin, no scripting, no webhooks were found (S1 §6; checklist line 14).

### 13. User interface and customization

Two complete interface generations switchable in settings (FDM-0247); System / Light / Dark theme (FDM-0246); browser pages darkened with the app theme (FDM-0137, inferred); font zoom (FDM-0248); 35 interface languages including a full Arabic file of 1,429 strings with right-to-left mirroring (FDM-0249–0251). Not present: list density options, colour accents, custom columns (desktop only, S1 §5).

### 14. Performance characteristics

No measurements exist. The Play listing claims "up to 10x" acceleration (S4, class E, unverified). Engine limits that bound performance are user settings per traffic mode (FDM-0176–0180), but their default numbers are held in C++ and were not recovered (S1 §2 item 1). Background survival, resume after the app is swiped away, and screen-off behaviour are open and are the subject of DT-004.

### 15. Security and privacy (six essential considerations only, Research_Standards §24)

| Consideration | What the app visibly does | IDs | Class | Gap |
|---|---|---|---|---|
| Secure credential storage | HTTP credentials saved on "Remember" in an SQL table keyed by host / realm; browser cookies kept in SharedPreferences "cookieStore"; `allowBackup=true` | FDM-0103, 0139, 0265 | D Medium, D Low | Whether stored values are encrypted: UNKNOWN. With allowBackup on, app data may be included in device backups |
| Safe network connections | Invalid certificate raises a "Security risk" dialog with fingerprints; Accept / Continue remembers the host; `usesCleartextTraffic=true` | FDM-0104, 0136, 0213 | D Medium, D Low | User-approved exceptions persist per host; whether they can be reviewed or revoked: UNKNOWN |
| Authentication compatibility | HTTP auth prompt with realm; proxy auth prompt (but no proxy credential fields in settings); SSH host-key prompt; browser hands cookies, headers and POST data to the engine | FDM-0101, 0102, 0105, 0134, 0135 | D Medium, D Low | Digest / NTLM support NOT INVESTIGATED |
| Basic data protection | 14 permissions including CAMERA (QR pairing), RECORD_AUDIO, MODIFY_AUDIO_SETTINGS, BLUETOOTH, AD_ID; Google Analytics for Firebase with no opt-out switch found; FileProviders not exported | FDM-0277, 0279 | D Medium | Purpose of RECORD_AUDIO and BLUETOOTH not established |
| File integrity verification | MD5, SHA-1, SHA-256, SHA-512 with compare field; "Checking files" for torrents | FDM-0017, 0155, 0156 | D Medium | No automatic check against a published hash |
| Safe archive extraction | No archive extraction in the Android build | S1 §6 | D Medium (absence) | Not applicable |

The privacy policy (S9) names Flurry Analytics and an opt-out; the APK reading lists Firebase Analytics, not Flurry, and finds no in-app opt-out. Remote-control traffic goes through `fdmrc.freedownloadmanager.org` with a bundled CA certificate and the pairing password inside the pairing URL; protocol and encryption strength were not analysed (FDM-0275, S1 §2 item 7). No security testing was done (Directive Part 6).

### 16. Offline capabilities

Files, the download list, converters and hash checks work on local data (FDM-0148–0156). The app waits with explicit reasons when there is no network, roaming is off or mobile data is disallowed (FDM-0020, 0106). The scheduler and boot receiver restart work when conditions return (FDM-0218–0220). Behaviour without network at start-up beyond these strings: NOT INVESTIGATED.

### 17. Limitations

| Limitation | Source |
|---|---|
| No per-download speed limit or thread count; no custom User-Agent or headers; no cookie import; no per-download proxy; no proxy credentials fields | S1 §6; FDM-0197 |
| No named queues, no drag reordering, no categories editor | S1 §6 |
| No widget, Quick Settings tile, shortcuts, background clipboard monitor | S1 §3, §6 |
| No list or settings export / import, no cloud backup | S1 §6 |
| YouTube downloading switched off in this build | FDM-0146 (D); S4 (listing) |
| Video quality fixed at preferred height 1080; no quality, format or subtitle picker on mobile | FDM-0144, 0145 |
| Only Google as browser search fallback; no history screen, no incognito | FDM-0124; S1 §6 |
| Build read is 64-bit only, Android 9+ | FDM-0284 |
| Simplified New UI hides size and remaining amount (user complaint) | S4 (team4 line 1378), D |

### 18. Missing features

Measured against the master list (S3, S5): archive extraction, built-in media player, ad blocker, app lock or private mode, statistics or speed graph, Metalink, multi-network, cloud integrations, RSS, scripting or API, hoster accounts. These are absences in the Android interface found by search (S1 §6); "not found" is not proof of absence for runtime-only features.

### 19. Pricing and licensing

Free; no advertising SDK; no Play Billing; donation menu and banner; in-app rating prompt (FDM-0285–0287, class D Medium / D Low). The vendor features page states "Free & safe: No ads, no charge" (S7, E). Licence of the app: proprietary freeware since v5 (S11 §1.6, class D via team3; Wikipedia). Third-party notices shown in About include FFmpeg (LGPL) and OpenSSL (FDM-0268); the licences of the other bundled libraries were NOT INVESTIGATED here. Payment infrastructure: out of current scope (Directive Part 6).

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| One list for HTTP, media and torrent, with mature torrent controls | Few per-download controls (no thread count, speed cap, headers) |
| Engine isolated in its own process with a long-running specialUse service | Analytics SDK without opt-out; privacy-policy text does not match the SDK found |
| Clear, specific error and recovery dialogs (expired link, remote changed, non-resumable pause) | Built-in browser is basic (Google-only search, no history) and reviewers call it buried (S4) |
| Traffic modes and Snail mode give one-tap bandwidth control | No widgets, tiles, shortcuts or background clipboard capture |
| Full Arabic translation with RTL | YouTube off; no quality picker on mobile |
| No ads, no paid tier | Desktop features (tags, add-ons, export) not on Android although compiled in |

### 21. Features worth adopting

| Feature | IDs | Note |
|---|---|---|
| Traffic modes with per-mode limits and a one-tap Snail mode, also in the notification | FDM-0030, 0173–0181, 0238 | Fits ADR-017 hierarchical limiter |
| "Pause slow downloads and let others go first" and "additional downloads to optimize speed" | FDM-0181, 0182 | Queue rule rarely seen elsewhere (S4 line 1306) |
| Per-error-class auto-retry override from the failed item | FDM-0040 | — |
| Quit warning that lists non-resumable operations; pause warning for non-resumable downloads | FDM-0028, 0110 | — |
| Expired-link dialog that opens the source page; Change URL; Add mirror | FDM-0051, 0055, 0109 | — |
| Remote-resource-changed dialog with "Always re-download" | FDM-0108 | — |
| POST and form capture in the built-in browser | FDM-0135 | Fits ADR-008 |
| Extraneous-files guard before deleting a folder | FDM-0048 | Data-safety value |
| Missing-file / missing-disk states with auto-cleanup option | FDM-0004, 0019, 0223, 0234 | — |
| Download-list backup schedule and damaged-list recovery | FDM-0202, 0203 | — |
| Path macros and folder suggestion by type and URL | FDM-0225–0228 | — |

### 22. Features worth improving

Scheduler (add per-queue and recurring speed rules, not only per download); built-in browser (search-engine choice, history, entry point on the main screen); integrity check (accept a pasted hash automatically from page or sidecar file; FDM requires manual compare); remote control (local LAN mode and user-visible encryption statement instead of a vendor relay only); notifications (expose the added / complete / failed switches that exist as keys but have no mobile UI, FDM-0240).

### 23. Features not worth implementing

Two parallel complete UI generations (FDM-0247) — doubles interface maintenance; developer debug links left in the shipped hidden page (FDM-0263); a Chrome-114 default User-Agent that cannot be changed (FDM-0197); legacy external-storage flags (FDM-0235), which our storage ADR-006 replaces.

### 24. Technical feasibility on Android

FDM proves on current Android (targetSdk 36) that the following work in a shipping product: a multi-process engine, libtorrent 2.x, an LGPL FFmpeg build, a WebView browser with POST capture, and a specialUse foreground service. Consistency with our Phase 8–10 drafts (S12):

| FDM pattern | Our decision | Agreement |
|---|---|---|
| specialUse FGS for all downloads, written ">6 hours" justification | ADR-005 option D rejected as "policy risk"; specialUse only as opt-in for seeding after S7 | Consistent, but **proposed change**: add FDM 6.36.0 as evidence that a Play-distributed competitor ships specialUse for every download (FDM-0281). Under D-077 (no Google developer registration) Play review does not apply to us; enforcement on sideloaded apps stays UNKNOWN |
| Engine in a separate `:service` process | ADR-016 single-writer database; process model | No conflict found; FDM shows UI and engine in separate processes with IPC |
| libcurl + OpenSSL native engine | ADR-002 own segmentation on OkHttp 5 | Different choice; no evidence here that changes ADR-002 |
| libtorrent 2.x | ADR-007 libtorrent wrapper | Consistent |
| FFmpeg LGPL, built without network | ADR-011 Media3 first, LGPL FFmpeg | Consistent |
| Vendor relay for remote control | ADR-013 local aria2-compatible RPC, off by default | Different by design; FDM's relay model is recorded, not proposed |
| Analytics SDK | ADR-014 crash reporting without telemetry | We differ deliberately |

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| C1 | Seeding on Android | team4: "Seeding disabled … download-only (no seeding)", likely (S4, GuidingTech) | APK: seeding switches, Start / Stop all seeding, Disable seeding per download, stop-at-ratio per mode, "Do not share files when running on battery" (FDM-0061, 0062, 0064, 0167, 0168) | APK shows seeding is implemented. Default (on or off) is UNKNOWN; check in DT-004 follow-up |
| C2 | Permissions | Listing (via team4): only file-write and network permissions | APK: 14 permissions incl. CAMERA, RECORD_AUDIO, BLUETOOTH, AD_ID (FDM-0279) | APK is the primary evidence for 6.36.0; listing statement is outdated or simplified |
| C3 | Data collection | Play data-safety form (via team4): no data collected or shared. Privacy policy S9: Flurry Analytics with opt-out | APK: Google Analytics for Firebase, AD_ID, no in-app opt-out; Flurry not among third-party code listed in S1 | Three-way conflict; record, do not resolve. Investigation task T-A6-01 |
| C4 | Languages | team4: 20+; features page: 24; Wikipedia (desktop): 30 | APK: 35 (English + 34 translation files, el and sv partial) | APK count applies to Android 6.36.0 |
| C5 | Snail mode, pause-slow-downloads | Master rows A-0123 and A-0521 marked "unverified" (S5) | APK confirms both (FDM-0174, 0182) | **Proposed change** to the master list: raise both to confirmed for FDM Android, class D Medium (D-079) |
| C9 | Tier 1 verification vs APK rows | This dossier's rows linked to master rows A-0047, A-0373, B-0300, B-0350, C-0235, C-0387, ADM-0448, C-0430 | S13: NOT FOUND for FDM Android on re-check; B-0277 and C-0473 CONTRADICTED; 36 rows PARTIAL | Carried as UNKNOWN (NOT FOUND) or as contradicted; see Tier 1 section |
| C6 | Checksum, proxy | team4: "not found in any source" | APK: hash page and proxy page (FDM-0155, 0207–0210) | APK supersedes |
| C7 | Current version | Features page: 6.35 (S7) | Download page and APK: 6.36.0 (S6, S1) | Features page lags |
| C8 | ABI | APK read: arm64-v8a only (FDM-0284) | Download page also offers a 32-bit armv7 APK of 6.36.0 (S6) | Different builds; the 64-bit-only statement applies to the build read |

## Unknowns and investigation tasks

| Task | Question | How to close | Linked device test |
|---|---|---|---|
| T-A6-01 | Which analytics run, and is there any opt-out? | Read the current Play data-safety section and privacy policy date. Network-traffic observation is **DEFERRED** (security research, Research_Standards §25 / Directive Part 6; review F-15) | — |
| T-A6-02 | Default numbers of Low / Medium / High traffic modes; which switches start on | Screenshots of Settings → Traffic limits and the mode dialog after a fresh install | **In DT-004**: the FDM extra step (added 18:02) asks for screenshots of the traffic / speed-mode numbers for each mode |
| T-A6-03 | Download speed, resume after swipe-away, screen-off continuation | Exactly the DT-004 protocol | **DT-004** (open) |
| T-A6-04 | Seeding default after a torrent finishes | Screenshot of the torrent seeding settings | **In DT-004**: the FDM extra step (added 18:02) asks for the torrent seeding settings |
| T-A6-05 | Which video sites the browser "Download media" handles; whether any add-on runs on Android | Device test on legal sample pages | Not yet requested |
| T-A6-06 | Remote-control protocol and encryption | **DEFERRED** (encryption strength is security research, Research_Standards §25; review F-15); only the vendor's own statement may be recorded | — |
| T-A6-07 | Android release history | Play "What's new" history; older blog pages 2–24 | — |
| T-A6-08 | Purpose of RECORD_AUDIO and BLUETOOTH permissions | Vendor statement or Play data-safety section | — |

## Tier 1 evidence verification (S13, read 2026-11-18 after the D-079 relabel)

`Tier1_Evidence_Verification.csv` holds 337 FDM Android rows. Verification basis: 299 cross-reference through the merge map (APK not re-read), 34 APK delta row cited directly, 4 sources read directly by the Verifier.

| Result | Rows | Note |
|---|---|---|
| CONFIRMED | 263 | Static reading only; nothing executed |
| LIKELY | 28 | The cited delta rows are "likely" (inferred); class D, confidence Low (D-079(2)); cannot establish T0 or confirmed status |
| PARTIAL | 36 | The APK supports only part of the master row (e.g. A-0070, R-0009, C-0024 …); the other part is UNKNOWN for FDM Android |
| NOT FOUND | 8 | A-0047, A-0373, B-0300, B-0350, C-0235, C-0387, ADM-0448, C-0430 — carried as **UNKNOWN** for FDM Android |
| CONTRADICTED | 2 | B-0277, C-0473 — the APK says otherwise; treat the master claim as wrong for FDM Android |
| Classes (after D-079) | D 334 (297 Medium, 36 Low, 1 third-party D), E 3 (store listing only) | The CSV and this dossier now agree (review F-01): static reading is D for all 333 static rows |
| Merge review 2 effect | 25 rows | Their FDM link was removed by `fdm_merge_review2.csv` after the CSV was written (18:26); the CSV's correction column flags them; the results were kept and need a re-check |

Device follow-up: DT-004 (FDM extra step) for traffic-mode numbers and seeding defaults.

## Coverage statement

Checklist lines inspected: 9/18 (INSPECTED, all by static reading), 7 PARTIAL, 2 NOT INVESTIGATED (17 release history, 18 developer documentation) · Features by evidence class (288 APK rows, D-079): A 0 / B 0 / C 0 / D 288 (251 Medium, 37 Low) / E 0 / F 0; separately, store-listing and review claims from team4 are E or D and add no new feature · Import records for AND-006 (exact app_id): 333 — D 330 (286 Medium + 1 provisional Medium, 43 Low), F 3 · Merge map (18:27): 249 MATCH / 37 NEW / 2 NOISE · Tier 1 verification (S13): 337 rows — 263 CONFIRMED, 28 LIKELY, 36 PARTIAL, 8 NOT FOUND, 2 CONTRADICTED; 25 rows need a re-check after merge review 2 · Open questions: 8 (T-A6-01…08); three covered by DT-004 (T-A6-02, 03, 04); two DEFERRED (T-A6-01 traffic part, T-A6-06)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | — |
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS | F-01 evidence class; F-03 Tier 1 section; DT-004 note stale; F-13 SRC IDs; F-15 tasks beyond §24; F-18 vocabulary |
| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log) | Re-check by a reviewer other than the author still required (§15, review F-20) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED WITH CONDITIONS. 16 claims checked, 0 failed, 2 partial. **Confirmed:** (1) `org.freedownloadmanager.fdm` 6.36.0.7132, versionCode 14265; (2) minSdk 28, targetSdk 36; (3) only arm64-v8a libraries in the APK; (4) foreground service type 0x40000000 (specialUse) with the subtype text "…could take more than 6 hours to complete, so dataSync is not suitable anymore."; (5) three components in `:service`; (6) the permission list includes CAMERA, RECORD_AUDIO, BLUETOOTH and AD_ID (14 permissions plus the dynamic-receiver permission); (7) 34 `translations/main/fdm_*.qm` files; (8) `libcurl/8.7.1` and `SSH-2.0-libssh2_1.11.0` in libdownloadswww; (9) libtorrent v2 symbols in libdownloadsbt; (10) delta 288 rows, 251 confirmed and 37 likely; (11) merge map 249 / 37 / 2; (12) Tier 1 basis 299 / 34 / 4 and classes D 334 (297 Medium, 36 Low, 1 D) / E 3; (13) 554 QML files, 281 of them outside the Android UI; (14) official download page: 6.36.0 64-bit APK 58 MB and 32-bit APK 52 MB (WebFetch, class D read). **Partial:** (15) Tier 1 results now read CONFIRMED 259, LIKELY 28, PARTIAL 25, NOT FOUND 23, CONTRADICTED 2 (CSV rewritten at 19:52, after this dossier; the 25 merge-review-2 rows were re-checked); (16) import records with an exact app_id are now 337 (D 290 Medium, 44 Low; F 3) after the 20:55 sync pass, not 333 | V-01 (Low): S6 and S9 to class D Low under D-090, or re-read them verbatim. V-02 (Low): refresh the Tier 1 section (the NOT FOUND list grows from 8 to 23 rows), conflict C9 and the coverage counts (owner: Team A) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence-class rule replaced by Board ruling D-079; 393 table rows relabelled (Read C → D Medium, Inferred D → D Low, mixed cells likewise; 288 §5 rows now D 251 Medium / 37 Low); status-vocabulary misuse fixed (static reading is not "officially documented"); features page reclassed E; merge counts set to the current map 249 / 37 / 2 with history; master label counts recounted on the 18:27 rebuild (281 / 37 / 16); Tier 1 section and conflict C9 added; T-A6-02 and T-A6-04 now point to the DT-004 FDM extra step (added 18:02); T-A6-01 (traffic observation) and T-A6-06 marked DEFERRED; proposed SRC IDs listed; header status and review record updated | Review F-01, F-03, F-13, F-15, F-18; D-079; `fdm_merge_map.csv` 18:27; `merge_review2_summary.md`; DT-004 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| S6 (download page) and S9 (privacy policy) relabelled from class A to class D, confidence Low per D-090 (read only through a summarising fetch): rule row, §2 table cell, §4 source note. Verification results not changed; current Tier 1 CSV for FDM Android: D 334, E 3, no class A | Evidence-class rule table; §2; §4 |
