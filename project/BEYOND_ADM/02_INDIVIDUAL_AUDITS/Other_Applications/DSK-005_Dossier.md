# Application Dossier — Motrix (v1 legacy line and Motrix v2 "Motrix Turbo", stable since 2.0.0)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, open-source product |
| Owner role | Team B, Desktop download managers (Deliverables Map row 3, "Audit teams") |
| Date | 2026-11-18 |
| Status | DRAFT — correction round under Board ruling D-090 (every cited file re-read verbatim; IR-05 `Phase_2_Dossier_Review_2.md` N-02, N-03, N-05). Awaiting re-check by a reviewer other than the authors. Not yet accepted |
| Inputs used | Read-only clone `/home/claude/clones/motrix_vrb2/repo` of https://github.com/agalwood/Motrix (`git clone --depth 50 --no-single-branch`): branch `main` **6ca7b0d** (2026-11-17 10:46 +0800, "chore(release): prepare 2.4.3 with dependency updates (#2533)") and branch `master` **7012040** (2023-06-07, v1) — the commits IR-05 read. Tags (`git ls-remote`, 95) and tag commits v1.8.19, v2.0.0, v2.3.0, v2.4.3. Release pages `/releases` and `/releases/tag/v2.4.3` (WebFetch). `team3_desktop.md`, `board_B_review.md` (import provenance only). `/home/claude/out/baseline_master.csv` (20:55; 59 rows name Motrix). `04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv` (1 Motrix line). `07_FEASIBILITY/Circumvention_Exclusions.md` |
| Limits | Nothing was built, installed or run. GitHub API and raw release pages returned 403 to direct requests in this session, so **release-page labels are D, confidence Low (D-090)**; tags, `package.json` and `docs/release-notes/*.md` in the clone are C / A. The release list page that WebFetch returns is stale (only betas, none "Latest") — conflict C1. v2 settings were read from the settings cards and the shared Zod schemas; the English labels come from `src/shared/locales/en-US.json` via a read-only helper (`/home/claude/vrb2_scripts/tkeys.py`, outside the clone). The browser extension (separate repository `motrixapp/motrix-extension`), the CLI and the plugin SDK were not cloned. The v2 engine fork (`motrixapp/aria2`) was not read. EV IDs not assigned; local labels M1–M14 |

**ملخص عربي.** أُعيدت قراءة كل ملف مذكور في هذا الملف حرفياً من نسخة مستنسخة للقراءة فقط (الفرع main عند 6ca7b0d للإصدار الثاني، والفرع master عند 7012040 للإصدار الأول). أهم تصحيح: الإصدار الثاني من Motrix **مستقر ومنشور** — أول إصدار مستقر 2.0.0 بتاريخ 24 أكتوبر 2026، وأحدثها v2.4.3 بتاريخ 17 نوفمبر 2026 («الأحدث» على صفحة الإصدار)، وآخر إصدار من الخط الأول 1.8.19 (مايو 2023). قرأنا الآن إعدادات الإصدار الثاني كاملة (ثماني بطاقات: عام، المظهر، التحميلات، بت تورنت، التكامل، الشبكة، متقدم، حول) بقيمها الافتراضية: 10 تحميلات متزامنة (حتى 200)، ملفات أداء (تلقائي/متوازن/سرعة عالية/أقصى حتى 64 اتصالاً)، حدود سرعة منخفضة مجدولة بالأيام والساعات، حجز نسبة من عرض النطاق لبقية التطبيقات، وكيل بنطاقات استخدام منفصلة، تشخيص الشبكة (STUN وفحص المنافذ عبر خدمات خارجية)، وإقران إضافات المتصفح مع تمييز «رسمية/موثّقة/غير موثّقة». وتبيّن أن الإصدار الثاني يدعم مهام HLS ودمج الوسائط، وأن فيه حالة «عدم تطابق البصمة». ملاحظة امتثال جديدة: الإصدار الأول كان يحوي قالب وكيل مستخدم «du» هو هوية عميل Baidu Netdisk الرسمي — سُجّل كحقيقة عن المنافس وأُحيل للفريق القانوني.

Application ID: DSK-005 · Team: B · Lead Analyst: B-T1 (original author, overnight fast-track agent) · **Verifier: VR-B2 (correction round, not the original author)** · Batch: 2B (fast track) · Research date: 2026-11-18 (correction round read 21:05–21:20) · Dossier status: DRAFT (correction round, D-090)

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| Source and locale files in the clone (either branch), read verbatim | C (D-079(1), D-090); read, never built or run |
| `README.md` (either branch), `docs/*.md`, `docs/release-notes/*.md`, `LICENSE` read verbatim in the clone | A (D-079(4)), verbatim per D-090 |
| Tags and tag commits | C |
| GitHub release pages through WebFetch | D, confidence Low |
| team3 / Board B rows not re-read | D, the import's provisional class |

## Sources

| Label | Source | Branch / commit | Read |
|---|---|---|---|
| M1 | v1 `README.md` | master 7012040 | verbatim (lines 15, 29–119, 126–131, 60, 233) |
| M2 | v1 `src/main/core/ConfigManager.js` (defaults lines 40–131) | master 7012040 | verbatim |
| M3 | v1 `src/renderer/components/Preference/Basic.vue`, `Advanced.vue`; `src/shared/ua.js` | master 7012040 | verbatim (cited lines) |
| M4 | v2 `README.md` (307 lines) | main 6ca7b0d | verbatim |
| M5 | v2 settings cards `src/renderer/routes/settings/card-registry.tsx` and `cards/*.tsx` (general, appearance, downloads, performance, speed-limit, engine-tuning, bit-torrent, bt-peer-geo, integration/*, network, proxy, advanced, settings-file, about, app-update, update-channel, automatic-update) | main 6ca7b0d | verbatim, labels via M6 |
| M6 | v2 `src/shared/locales/en-US.json` (26 locale files in the folder) | main 6ca7b0d | verbatim |
| M7 | v2 schemas `src/shared/schemas/{engine-settings, app-settings, proxy-settings, tracker-settings}.ts`; `src/shared/constants/{engine-performance-profiles, user-agents}.ts`; `src/shared/utils/rpc-secret.ts` | main 6ca7b0d | verbatim |
| M8 | v2 `src/shared/{commands-catalog, keybindings-catalog}.ts`; `src/shared/types/task.ts` | main 6ca7b0d | verbatim |
| M9 | v2 `src/core/plugin/secret-store-libsodium.ts` (header) | main 6ca7b0d | verbatim |
| M10 | `docs/release-notes/` (2.0.0-beta.1 … 2.4.3; read: 2.4.3, 2.0.0, beta.41, 46, 47, 48, 50) | main 6ca7b0d | verbatim |
| M11 | `LICENSE` (MIT, "Copyright 2018-present Dr_rOot"), both branches | both | verbatim |
| M12 | Tags: v1.5.15 … v1.8.19 (last v1, a0a1fe9, 2023-05-03); v2.0.0-beta.1 … beta.52; v2.0.0 (954e62c, 2026-10-24), v2.0.1, v2.1.0, v2.1.1, v2.2.0, v2.2.1, v2.3.0 (7892be2, 2026-11-05), v2.4.0, v2.4.1, v2.4.2, v2.4.3 (6ca7b0d, 2026-11-17) | `git ls-remote`, `git log -1 <tag>` | C |
| M13 | Release pages `/releases` (page 1) and `/releases/tag/v2.4.3` | WebFetch 2026-11-18 | D, Low |
| M14 | Import provenance: `team3_desktop.md` §1.3, §2–§5; `board_B_review.md` rows 5–8, issue 13 | not re-read for facts | D |

Proposed SRC IDs: M1 SRC-00479 (now read verbatim from the clone); repository page SRC-00299; issue list SRC-00300. **Proposed new SRC entries:** "Motrix repository clone, main 6ca7b0d and master 7012040 (files M2–M11)"; "Motrix release page v2.4.3 (WebFetch, D Low)".

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: v2 feature list, Dashboard / Downloads / Settings screenshots named, 24 command IDs, menus by command; renderer task list and detail drawer code not read | A, C | M4, M8 |
| 2 | Every settings screen and submenu | **INSPECTED** for v2: eight cards (General, Appearance, Downloads, BitTorrent, Integration, Network, Advanced, About; NAS card only in the web build) read with English labels and schema defaults. v1: Basic and Advanced read; v1 Lab page not read (v1 is legacy) | C | M5, M6, M7, M3 |
| 3 | Advanced and expert settings | INSPECTED: v2 performance profiles and custom parameters, reliability, disk, RPC, recovery data, DNS, NAT, diagnostics; v1 Advanced | C | M5, M7, M3 |
| 4 | Hidden, contextual, long-press actions | PARTIAL: 24 command IDs, 9 default shortcuts, "Re-download with options... (Alt+Click)"; task context-menu composition and tray menu not read | C | M8, M6 |
| 5 | Task details and context menus | PARTIAL: task commands; "Keep statistics visible with details open"; task detail drawer not read | C, A | M8, M5, M10 |
| 6 | Queue management and scheduling | INSPECTED: simultaneous downloads (default 10, 1–200), move up / down, pause / resume all, magnet file-selection timeout, **scheduled low-speed limits by day and time**, shutdown after downloads (one-time); no start / stop time scheduler for tasks found | C, A | M5, M7, M8, M10 |
| 7 | Browser integrations and extensions | PARTIAL: v2 Integration card read (pairing requests, connected extensions, identity labels, trusted extension IDs, bridge ports 16802–16806); extension source (separate repository) not read | C, A | M5, M6, M4 |
| 8 | Protocols and file formats | INSPECTED: HTTP, FTP, BitTorrent, magnet; task kinds `direct`, `bt`, `hls`, `mux`; bridge source kinds include `dash`; v1 Metalink following and `thunder:` handler (off); `motrix://` and `magnet:` handlers, `.torrent` association | A, C | M1, M2, M4, M8 |
| 9 | Import and export | PARTIAL: v2 Migration Assistant imports v1 tasks as paused records; configuration file path (copy / open folder); no task-list export found | A, C | M4, M5 |
| 10 | Notifications and background behavior | INSPECTED: system and in-app notifications for completed / failed (all on), unread badge, run mode (Dock and menu bar / Menu bar only / Dock only on macOS; open main window / start in tray elsewhere), open at login, lightweight mode, warn before quit, Dock / taskbar progress, tray speed | C | M5, M7 |
| 11 | Error handling and recovery | INSPECTED: connect timeout 30 s, no-data timeout 30 s, attempts 5, retry delay 10 s, minimum speed, recovery data and progress save interval, SQLite schema 6 backup, failure reasons and hints (disk full, checksum mismatch, path too long …) | C, A | M5, M6, M7, M4 |
| 12 | Advanced configuration | INSPECTED: v2 engine schema (`engine-settings.ts`) and app schema with defaults; v1 `system` and `user` stores | C | M7, M2 |
| 13 | Accessibility and customization | PARTIAL: theme System / Light / Dark, accent colour, reduce motion, hardware acceleration, language (26 locale files incl. Arabic and Persian), size and speed units; screen-reader support not looked at | C | M5, M6, M7 |
| 14 | Developer APIs and integrations | PARTIAL: RPC port 16800 and secret; `@motrix/cli`; MDXP JSON-RPC 2.0 schemas; plugin hooks and SDK (README); `docs/bridge-pairing-protocol.md` exists (not read) | A, C | M4, M7 |
| 15 | Release-note-only features | PARTIAL: `docs/release-notes/` holds every v2 note from beta.1 to 2.4.3 (verbatim, A); 7 read, the rest not | A | M10 |
| 16 | Documentation, source code or testing discoveries | INSPECTED: §8 | C, A | M2–M10 |
| 17 | Release history | INSPECTED: 95 tags with dates for the key releases (C); in-repo release notes for all v2 versions (A); release-page labels D Low | C, A, D | M12, M10, M13 |
| 18 | Developer documentation | PARTIAL: README development and tech-stack sections; `docs/` lists 13 topics (EN / zh-CN) — read: release notes only; `CONTRIBUTING.md`, `SECURITY.md` not read | A | M4, M10 |

## Screen and setting inventory

v2 labels are English strings from `en-US.json`; defaults from the schemas (M7).

| Screen or menu | Path | Items and options found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| v2 Settings > General | Settings card "General" ("Startup, quitting and notifications") | Startup and quitting: Open at login (off); Show app in (macOS: Dock and menu bar / Menu bar only / Dock only); When opening Motrix (Open Main Window / Start in System Tray); lightweight mode ("Downloads continue. Reopening is slower…", off); warn before quitting with running downloads. Notifications: Download completed; Download failed (Off / System / In-app / Both; all on); Unread badge | INSPECTED | C | M5, M7 |
| v2 Settings > Appearance | card "Appearance" | Theme (System default / Light / Dark); Accent color; Reduce motion; Liquid Glass (macOS 26+); Hardware acceleration (on); Language (follows system); Size and speed units (system / decimal 1000 / binary 1024); Keep statistics visible with details open; Tray icon color; Dock / taskbar progress; Show speed in menu bar | INSPECTED | C | M5, M7 |
| v2 Settings > Downloads | card "Downloads" | Save folders (default folder; directory preferences); New tasks: Autofill links from clipboard (on). Performance: Download performance profile Automatic (default) / Balanced / High speed / Maximum / custom; Max connections per server; Max connections per file; Min segment size; Disk cache; Simultaneous downloads (10). Speed limits: Standard limits; Low speed limits; Speed mode; Automatic rules: Schedule low speed (Start, End, Days; "An end time before the start continues into the next day"); Reserve bandwidth for other apps (connection speeds, Estimate connection speed, Reserve for other apps %). Connections and retries: Connection timeout (30 s); No-data timeout (30 s); Maximum attempts (5); Retry delay (10 s); Minimum connection speed (0 = off); User-Agent (default `Motrix/2.0`; presets Motrix, Chrome, Firefox, Safari, Transmission). Disk and files: When deleting task files (Move to trash default / Delete permanently); Reserve disk space (Do not reserve default / Preallocate / Set file size / System allocation); File modification time (Download time default / Time from server); Progress save interval | INSPECTED | C | M5, M6, M7 |
| v2 Settings > BitTorrent | card "BitTorrent" ("Magnets, seeding and trackers") | New magnet tasks: Choose files before downloading; Download all if no selection is made; Time to choose files (s); Magnet loading timeout (s). Seeding: Share ratio limit (1); Seed time limit (60 min). Trackers: Update tracker list automatically (on, every 12 h, 1–168); Check tracker availability (on; timeout 5,000 ms; slow threshold 3,000 ms; minimum success rate 0.5; trackers per task 50, 5–200); blacklist (in Trackers page). Incoming connections: BT listen port (6881); DHT listen port (6881); Enable DHT (on). Peers: Max peers per torrent (128); Local peer discovery (on). Peer locations: Show country or region; location data source / custom `.mmdb` URL; Update automatically | INSPECTED | C | M5, M6, M7 |
| v2 Settings > Integration | card "Integration" ("Browsers, default apps and tools") | Browser extensions: pairing requests; Connected extensions (per browser profile; Disconnect / Disconnect all); identity labels "Official Motrix extension" / "Verified extension" / "Unverified extension"; Trusted extensions (add an extension ID for Chrome / Edge or Firefox); fallback-port warning (bridge ports 16802–16806). Default app: Open .torrent files with Motrix; Open magnet links with Motrix (Windows / Linux / macOS variants). Command-line tools: install `@motrix/cli` (needs Node.js 22). Media tools (FFmpeg). AppImage desktop integration | INSPECTED | C | M5, M6 |
| v2 Settings > Network | card "Network" ("Proxy, DNS and connection checks") | Proxy: Import from system; Enable proxy; Server (http / https / socks5; port 8080); Proxy login (Username, Password); Use proxy for (File downloads / Plugin installation and updates / App updates / Tracker list updates; "BT peers, DHT and UDP trackers connect directly"); Connect directly to (bypass list). DNS lookup (Auto / System DNS / Built-in DNS). Port mapping (NAT): enable; preferred protocol; mapping duration. Network diagnostics: Detect NAT type ("Uses third-party STUN servers"); Check incoming ports ("Uses a third-party service…"); Automatic checks and interval | INSPECTED | C | M5, M6, M7 |
| v2 Settings > Advanced | card "Advanced" ("RPC, progress and recovery") | RPC port (16800; restart required); RPC secret (show / hide / Generate; "Required for RPC connections"); Save recovery data; Recovery data file; Completed recovery records (All / Latest… / Do not retain); Progress save interval; Configuration file (Copy path / Open folder) | INSPECTED | C | M5, M7 |
| v2 Settings > About | card "About" | Version; Portable mode; resources (repository, website, manual, plugins, changelog, acknowledgments); App updates: Update channel Stable / Beta; Check automatically; check / download / restart and install | INSPECTED | C | M5, M6 |
| v2 Settings > Synology NAS | web build only | Download folders and client connections | NOT INVESTIGATED (web build) | C (existence) | M5 |
| v2 keyboard shortcuts | App | Ctrl/Cmd+Q, +, (preferences), +N, +Shift+N, +O, +L, +Shift+P, +Shift+R, +M | INSPECTED | C | M8 |
| v2 command set | Menus, tray, shortcuts | 24 commands incl. `motrix.torrent.create`, move up / down, clear stopped, select all, `app.recoverInterface` | INSPECTED (IDs) | C | M8 |
| v2 Dashboard, Downloads list, task detail drawer, Trackers page, Plugins marketplace, notification centre | App | Named in README / locale; layouts not read | PARTIAL | A, C | M4, M6 |
| v2 Migration Assistant | First run after upgrade | Imports selected v1 tasks as paused records; resuming needs an explicit action | PARTIAL | A | M4 |
| v2 headless server web UI | Port 8080 (MDXP 16801) | Not read | NOT INVESTIGATED (exists per README) | A | M4 |
| v2 CLI | `motrix add / list / watch --stats / pair` | As listed | INSPECTED (README) | A | M4 |
| v1 Preferences > Basic | v1 | Appearance, run mode, language, startup, default directory, transfer limits, BT settings (force encryption; keep seeding), task management | INSPECTED (legacy) | C | M3 |
| v1 Preferences > Advanced | v1 | Auto-update; proxy with scope; BT tracker sources; RPC port and secret (16-character generator); ports with random buttons; protocols magnet (on) / thunder (off); User-Agent presets Aria2, Transmission, Chrome, du; developer paths; log level; session reset; factory reset | INSPECTED (legacy) | C | M3 |
| v1 Lab page, main window, tray, Touch Bar | v1 | Not read (legacy) | NOT INVESTIGATED | — | — |

## Sections

### 1. Application identity and developer
Motrix, github.com/agalwood/Motrix; MIT, "Copyright 2018-present Dr_rOot" (M11). v2 README: "**Motrix Turbo** is Motrix v2, rebuilt from the ground up with Electron, React, and TypeScript … The download core is independent of the UI" (l.15); two runtimes: desktop app and headless server with web UI (l.17–20) (M4). Successor fork Rayburst (DSK-013) is a separate product.

### 2. Supported platforms
v2 (M4 l.145–168): macOS 13+ arm64 / x64; Windows 10+ x64 and arm64 (.exe NSIS / .zip; "unsigned and may trigger a Windows SmartScreen warning"); Linux x64 / arm64 AppImage, deb, rpm; Snap (strictly confined), Flatpak, Arch `.pacman`; "All 32-bit packages remain unavailable." Headless server on Node.js or Docker (Docker Hub and GHCR; l.180–199); NAS (Synology DSM 7, fnOS) per `docs/docker-server.md` reference. Portable mode on Windows (`docs/portable-mode.md`, settings strings). v1 (M1): Windows, macOS, Linux via installer, Chocolatey, scoop, Homebrew, AppImage, Snap, AUR, Flatpak. No Android or iOS.

### 3. Current version and research date
**v2.4.3, stable**, tag v2.4.3 → 6ca7b0d (2026-11-17 10:46 +0800); `package.json` `"version": "2.4.3"`; `docs/release-notes/2.4.3.md` "Changes since 2.4.2" (M7/M10/M12, C / A). Release page: heading "v2.4.3", "released this 17 Nov 03:17", "Latest", no "Pre-release" label, "Assets 48" (M13, D Low). **First stable v2: 2.0.0** (954e62c, 2026-10-24): "Motrix 2.0.0 is the first stable release of Motrix v2" (`docs/release-notes/2.0.0.md` l.5–6). Stable releases since: 2.0.1, 2.1.0, 2.1.1, 2.2.0, 2.2.1, 2.3.0 (2026-11-05), 2.4.0, 2.4.1, 2.4.2, 2.4.3 (M12). **v1 (legacy):** last tag v1.8.19 (a0a1fe9, 2023-05-03); `master` `package.json` 1.8.19 (M12). Research date 2026-11-18.

### 4. Official documentation and sources
Two READMEs (M1, M4); `docs/` 13 topics in English and Chinese (app links, Arch Linux, bridge pairing protocol, Docker server, Flatpak, legacy migration, manual media merge, official optional plugins, plugin hook runtime and plan, portable mode, production builds, window size) and `docs/release-notes/` (M10); `SECURITY.md`, `CONTRIBUTING.md`, `THIRD_PARTY_NOTICES.md` (not read); motrix.app manual (not read).

### 5. Complete feature inventory
The master (20:55) names Motrix in **59 rows**: the 33 rows of the first version, 16 `found_in` widenings and 10 staging rows S-0022…S-0031 applied by D-088 from the first version. All 59 re-checked against the clone.

**5a. The 33 rows of the first version**

| Feature ID | Feature | Tier | Today's result | Class | Evidence |
|---|---|---|---|---|---|
| A-0001 | Multi-part segmented download | T0 | Confirmed. v1 README "Supports 64 threads in a single task" (l.130); v2 "Maximum" profile split 64, max connections per server 64 (`MAX_CONNECTIONS_PER_SERVER = 64`) — answers Board B issue 13 for v2 (engine fork not read) | A, C | M1; M7 profiles l.1, 49–54 |
| A-0112 | Global speed limit | T0 | Confirmed (standard and low limits, units) | C | M5 |
| A-0007 / A-0025 | Split count / max connections per server | T1 | Confirmed (v2 "Max connections per file" 1–128, "per server" 1–64) | C | M7 engine l.38–44 |
| A-0048 / A-0061 | Auto-resume / session save and restore | T1 | Confirmed (v2 "Save recovery data", SQLite sessions; v1 resume all on launch) | C, A | M5, M4 l.71 |
| A-0120 | Named speed-limit profiles | T2 | Confirmed ("multiple speed-limit profiles"; standard / low speed modes) | A, C | M4 l.70; M5 |
| A-0178 | Metalink | T1 | Confirmed for v1 (`follow-metalink` true); v2 not checked | C | M2 l.66 |
| A-0271 | User-Agent presets | T0 | Confirmed for the standard presets only. v2: Motrix, Chrome, Firefox, Safari (A-0271, class (b)); v2 "Transmission" and v1 "Transmission" are evidence for **A-0342** (class (a), EXCLUDED), and v1 **du** for **S-0107** (class (a), EXCLUDED) — Board ruling D-091(2); see §8 / §23. v1 also: Aria2, Chrome | C | M7 `user-agents.ts` l.9–27; M3 `ua.js` l.1–11 |
| A-0292 / A-0328 / A-0374 | Torrent client; UPnP / NAT-PMP; up / down limits | T0 | Confirmed | A, C | M4 l.67–70; M5 |
| A-0317 | Tracker list from URL | T1 | Confirmed (sources; auto update every 12 h) | C | M7 tracker l.111–120 |
| A-0319 | Tracker health checks | T2 | Confirmed (probe, thresholds, success rate) | C | M5, M7 |
| A-0441 / B-0671 | Plugins / sandboxed marketplace | T1 / T2 | Confirmed | A | M4 l.74, 93–94, 120–122 |
| A-0461 | aria2 JSON-RPC | T1 | Confirmed (RPC port 16800, secret) | C | M7 engine l.26–30 |
| A-0501 | Cloud-relayed remote control without port forwarding | T1 | **Not confirmed**: "Internet access requires a TLS reverse proxy and firewall rules around the origin ports"; no relay described | A | M4 l.216–217 |
| A-0486 / A-0494 | Headless server with web UI / CLI | T2 | Confirmed | A | M4 l.20, 96–105 |
| A-0509 | Max simultaneous downloads | T0 | Confirmed: v1 default 5 (README "Up to 10"); v2 default 10, range 1–200 | C, A | M2 l.69; M1 l.129; M7 engine l.37 |
| B-0006 / B-0007 | magnet handler / .torrent association | T0 | Confirmed (v2 Integration > Default app) | A, C | M4 l.81; M5 |
| B-0039 | Browser extension | T2 | Confirmed (Chrome Web Store, Edge Add-ons, Firefox Add-ons) | A | M4 l.124–132 |
| B-0164 / C-0443 | Custom protocol handlers / deep-link scheme | T2 / T1 | Confirmed (`motrix://`, `magnet:`; v1 `thunder` switch, absent in v2 source) | A, C | M4 l.81; M2 l.120 |
| C-0086 | Delete with file | T0 | Confirmed (trash or permanent) | C | M5 |
| C-0079 / C-0188 | Dashboard / notification centre | T2 | Confirmed | A, C | M4 l.72–73; M5 |
| C-0149 | Finish notification toggle | T1 | Confirmed (completed / failed, system / in-app) | C | M7 app l.56–59 |
| C-0180 / C-0181 | Tray / taskbar-Dock progress | T2 | Confirmed (v2 Dock / taskbar progress, tray speed) | C | M5 |
| C-0411 | Database-backed history | T1 | Confirmed (SQLite schema 6; completed recovery records retention) | A, C | M4 l.29–31; M5 |

Totals (33): confirmed 32, not confirmed 1 (A-0501) — unchanged count; several rows now rest on v2 source instead of the README only.

**5b. The 26 rows added from the first version (D-088), re-checked**

| Feature ID | Today's result | Class | Evidence |
|---|---|---|---|
| A-0247 scoped proxy | Confirmed (v1 scope; v2 four scopes) | C | M3; M7 proxy l.20–23 |
| A-0327 force encryption | Confirmed for v1 only (`btForceEncryption`); no v2 setting found on the BitTorrent card | C | M3 Basic.vue l.196 |
| A-0329 listening port control | Confirmed | C | M3 l.660–667; M5 |
| A-0386 torrent creation | Confirmed (`motrix.torrent.create`) | C | M8 |
| A-0330 IPv6 DHT | Confirmed for v1 (`enable-dht6` true); v2 not stated | C | M2 l.65 |
| A-0543 / C-0125 move up / down | Confirmed | C | M8 |
| B-0053 native messaging | Confirmed | A | M4 l.91 |
| B-0364 merge audio and video | Confirmed (`mux` task kind; manual media merge plugin + FFmpeg, beta.47) | C, A | M8 task.ts l.40–45; M10 |
| X-0013 in-app FFmpeg installer | Confirmed ("verified one-click FFmpeg installation", beta.46) | A | M10 beta.46 l.5, 13–16 |
| B-0646 shutdown after downloads | Confirmed ("The Downloads footer can shut down the computer once all downloads …"; one-time action) | A | M10 beta.46 l.26, 69 |
| C-0085 re-download | Confirmed ("Re-download", "Re-download with options... (Alt+Click)") | C | M6 l.956–957 |
| C-0358 reset app data | Confirmed for v1 (session reset, factory reset) | C | M3 Advanced.vue l.418–421 |
| C-0413 activity charts | Confirmed ("live task activity charts and history navigation", beta.50) | A | M10 beta.50 l.5, 11 |
| C-0421 log level | Confirmed for v1 | C | M3 Advanced.vue l.405 |
| C-0469 keyboard shortcuts | Confirmed (9 accelerators) | C | M8 |
| S-0022 remote-access secret generator | Confirmed, **row text to correct**: v1 16 characters (`randomize('Aa0', 16)`, revealed 2 s); v2 8 characters from a 55-character alphabet via WebCrypto (`generateRpcSecret`), seeded on first run | C | M3 Advanced.vue l.678–686; M7 rpc-secret.ts l.1–18; engine l.27–30 |
| S-0023 plugin manifest with capabilities and URL-scoped permissions | Confirmed | A | M4 l.122 |
| S-0024 signed plugin packages | Signed `.moext` and verification confirmed; **"unsigned optional installs refused or flagged" not supported**: beta.47 says "Motrix verifies their signed archives" and "Signed plugin security policy enforcement is implemented, but production trust and the signed feed remain unconfigured in this release" | A | M4 l.93; M10 beta.47 l.23–26, 59–62 |
| S-0025 plugin hooks | Confirmed (`beforeCreate`, `beforeFinalize`, `afterComplete`, `onError`) | A | M4 l.120 |
| S-0026 migration assistant, paused records | Confirmed | A | M4 l.32–34 |
| S-0027 show config, session, log locations | Confirmed (v1 developer paths; v2 configuration file and recovery data file) | C | M3; M5 |
| S-0028 manual interface recovery | Confirmed (`app.recoverInterface`; beta.48 "manual renderer recovery … without restarting the engine") | C, A | M8; M10 beta.48 l.6, 24–25 |
| S-0029 server HTTPS by default | Confirmed ("HTTPS remains the default operator requirement"; HTTP only with `MOTRIX_ALLOW_INSECURE_OPERATOR_HTTP=true` and a startup warning) | A | M4 l.213–216 |
| S-0030 first-launch consent for URL-scheme registration | Confirmed (AppImage asks on first launch; "declining leaves your system untouched") | A | M4 l.154–157 |
| S-0031 dependency inventory, licence texts, SPDX SBOM | Confirmed ("an SPDX 2.3 SBOM under `legal/`") | A | M4 l.307 |

Totals (26): 26 confirmed as facts (A-0327, A-0330, C-0358, C-0421 for v1 only); 2 row texts to correct (S-0022, S-0024).

### 6. Advanced features
Sandboxed plugins (QuickJS, "without Node.js APIs or direct file and network access", declared capabilities and URL-scoped host permissions, signed `.moext`, hooks, official plugins Filename Template, Page Scraper, URL Resolver) (M4). Headless server with device-code pairing approved by an operator, HTTPS by default, non-root runtime, read-only root filesystem (M4 l.194–217). Performance profiles (Automatic, Balanced, High speed, Maximum, custom) (M7). Scheduled low-speed mode and adaptive "Reserve bandwidth for other apps" computed from entered or estimated link speeds (M5). Magnet file selection with a timeout that downloads everything if the user makes no choice (M5). Network diagnostics: NAT type by STUN and incoming-port reachability by third-party HTTPS services, each with a privacy hint (M5). Peer country / region from a downloadable `.mmdb` database (M5). Browser-extension pairing with identity tiers and a trusted-ID list (M5). HLS tasks with segment, subtitle and audio phases and FFmpeg muxing (M8). Torrent creation (M8).

### 7. Small features and settings
Autofill links from clipboard into the new-task dialog (on); size and speed units decimal or binary; unread badge style; lightweight mode; warn before quit; file deletion to trash by default; disk-space reservation modes; minimum connection speed; progress save interval; recovery-record retention; tracker blacklist; fallback bridge port warning; v1 random-port buttons and RPC secret generator (M5, M7, M3).

### 8. Hidden or less obvious capabilities
- **v1 "du" User-Agent preset** (M3 `ua.js` l.4): `DU_UA = 'netdisk;6.0.0.12;PC;PC-Windows;10.0.16299;WindowsBaiduYunGuanJia'` — the client string of Baidu Netdisk's own Windows client. The v1 "Transmission" preset (`Transmission/3.00`) and v2 "Transmission" (`Transmission/4.1.3`) present another BitTorrent client's identity. v2 dropped "du" (`user-agents.ts`, M7). These presets fall outside the A-0268 / A-0271 class (b) boundary ("Standard User-Agent strings (browser, mobile, desktop or the app's own) … not used to evade a block that a site has applied to this app", `Circumvention_Exclusions.md` row A-0268). Recorded as competitor facts only. **Classed by Board ruling D-091(2):** "du" = new row **S-0107**, class (a), EXCLUDED; the "Transmission" presets = **A-0342**, class (a), EXCLUDED (`Circumvention_Exclusions.md` rows for S-0107 and A-0342) (§23). The first version and IR-05 treated the presets as class (b) without reading the "du" string.
- v1 `rpc-secret` empty by default (M2 l.78); v2 schema comment: "Missing/invalid persisted values are a first-run sentinel seeded by SettingsManager while loading … An explicitly persisted empty string disables tokens" (M7 engine l.27–30).
- v1 keep seeding sets ratio 0 and 525,600 minutes; off restores 1 and 60 (M3 Basic.vue l.546–549). v1 config defaults also hold `seed-ratio` 2 and `seed-time` 2880 (M2 l.79–80); v2 defaults ratio 1, 60 minutes (M7).
- v1 default User-Agent is a Chrome 111 string (`CHROME_UA`, M3 `ua.js` l.3); v2 default is `Motrix/2.0` (M7 engine l.53).
- v2 plugin secrets: "libsodium-backed SecretStore … File-backed key, no OS keychain" (`secret-store-libsodium.ts` header) (M9).
- v2 bridge for extensions binds ports 16802–16806 and warns when it falls back (M6).

### 9. Download engine technologies
v1: aria2 child process with JSON-RPC (M2). v2: "A Motrix-maintained fork of aria2, bundled with the app"; better-sqlite3 sessions; Fastify + WebSocket server; QuickJS sandbox (M4 l.268–280). Engine fork not read. Licence of the aria2 fork: GPL engine issue as in DSK-008 / ADR-002 (not re-read here).

### 10. Supported protocols and file types
HTTP(S), FTP, BitTorrent, magnet (M1 l.15; M4 l.13); HLS as a task kind (`TaskKind.Hls`, phases `hls_segment`, `hls_subtitle`, `hls_audio`); DASH and HLS media handed over by the extension (`BridgeSourceMeta.kind: 'direct' | 'hls' | 'dash' | 'mux' | 'magnet'`) (M8 task.ts l.40–55, 263); FFmpeg mux. v1 also: Metalink following, `thunder:` handler (off). `motrix://`, `.torrent`. **The first version's "No HLS / DASH" is withdrawn for v2.** ed2k: not found.

### 11. Browser integrations
v2: Motrix Extension (separate repository; Chrome, Edge, Firefox, MV3) "pairs securely with the desktop app over native messaging" (M4 l.91); Integration card manages pairing requests, connected extensions per browser profile, identity labels, and trusted extension IDs (M5). Server-side extension pairing needs `MOTRIX_REMOTE_EXTENSION_ENABLED=true` and a WS / WSS URL (M4 l.209–213). v1: OS protocol handlers only. Third-party "Motrix WebExtension" (DSK-201) is separate.

### 12. Automation capabilities
CLI `add`, `list`, `watch --stats` (NDJSON), `pair`; plugin hooks; scheduled low-speed limits by days and hours; one-time shutdown after downloads; resume on launch (v1); network diagnostics on an interval (M4, M5, M10).

### 13. User interface and customization
Theme System / Light / Dark, accent colour, reduce motion, Liquid Glass (macOS 26+), hardware acceleration, units, 26 locale files incl. `ar.json` and `fa.json` (README l.80 still says "Simplified Chinese and English UI, with more languages planned" — C2), customisable Dashboard (M4, M5, M6).

### 14. Performance characteristics
No measurements. v2 defaults: Automatic profile (split 16, per-server 64, min segment 4 MB, disk cache 32 MB), 10 simultaneous downloads, no speed limit (M7). "64 threads" (v1 README) corresponds in v2 to the Maximum profile (split 64); whether the fork actually sustains 64 connections per server was not read or tested. §9c: no speed claim adopted.

### 15. Security and privacy (six essential considerations only)

| Consideration | What Motrix visibly does / states | Class | Source |
|---|---|---|---|
| Secure credential storage | v2 proxy Username and Password are separate settings fields (`proxy-settings.ts` l.40–41); whether they are encrypted at rest was not read. Plugin secrets: libsodium secretbox with a file-backed key (`secrets.lockbox`, chmod 0600), no OS keychain. v1: proxy credentials inside the server URL in the config store | C | M7, M9, M3 |
| Safe network connections | v2 server: HTTPS by default, HTTP only by explicit flag with a startup warning; no certificate-bypass setting found in the v2 cards | A, C | M4, M5 |
| Authentication compatibility | Proxy login; device-code pairing for CLI and agents; extension pairing with identity labels | A, C | M4, M5 |
| Basic data protection | v2 RPC secret seeded at first run (v1 empty); network diagnostics carry privacy hints for third-party STUN and reachability services; server runs non-root | C, A | M7, M5, M4 |
| File integrity verification | v2 failure reason "File checksum did not match" and detail "Publisher's SHA-256" exist; how a hash is supplied was not read; FFmpeg install verified | C, A | M6 l.1216, 1233; M10 |
| Safe archive extraction | None found | — | — |

No security testing. Plugin sandbox and signing recorded as facts only (§25).

### 16. Offline capabilities
Local operation; tracker updates, update checks, location data and diagnostics need network.

### 17. Limitations
Windows v2 packages unsigned (M4 l.167–168); fast release cadence (2.0.0 to 2.4.3 in 24 days, M12); signed plugin feed and production trust not configured as of beta.47 (later state not read); v1 line frozen since 2023 (M12); no start / stop time scheduler for tasks (only speed scheduling); no ed2k; no media sniffing in the app itself (media arrives from the extension or URL-resolver plugins).

### 18. Missing features
Task start / stop scheduler, task-list export, archive extraction; checksum entry UI not seen (M5).

### 19. Pricing and licensing
Free; MIT, "Copyright 2018-present Dr_rOot" on both branches (M11). v2 bundles an aria2 fork (GPL engine, see DSK-008). Release packages include "a generated dependency inventory, consolidated license texts, and an SPDX 2.3 SBOM under `legal/`" (M4 l.307). Payment not researched (D-040).

### 20. Strengths and weaknesses
Strengths: complete, well-documented v2 settings model; performance profiles; scheduled and adaptive speed limits; sandboxed, permissioned, signed plugins; headless server with secure defaults; extension identity tiers; recovery data with schema backups. Weaknesses: unsigned Windows builds; very fast change; v1 users on a frozen line; README partly stale (languages, Electron version — C6).

### 21. Features worth adopting
Plugin manifest with declared capabilities and URL-scoped permissions; signed plugin packages with verification; migration that imports tasks paused; HTTPS-by-default remote access; performance profiles with a custom option; scheduled low-speed mode by day and hour; bandwidth reserve for other apps; magnet file-selection window with a timeout; trusted-extension list with identity labels (maps to our share-target / companion-app trust); network diagnostics with explicit privacy hints for third-party services; move-to-trash as the default for deleting task files.

### 22. Features worth improving
Proxy password: store in Android Keystore-backed storage (§24); v2's RPC secret length (8 characters, about 46 bits per its own comment) is weaker than v1's 16 — use a longer token for any remote control; checksum: expose a field for the expected hash, not only a failure state.

### 23. Features not worth implementing
- **User-Agent presets that present another client's identity** (v1 "du" = Baidu Netdisk Windows client; "Transmission" in v1 and v2) — outside the A-0268 / A-0271 class (b) boundary. "du" serves to obtain from a cloud-storage service what it gives only its own client. **Board ruling D-091(2): "du" = S-0107, class (a), EXCLUDED; "Transmission" presets = A-0342, class (a), EXCLUDED — restricted or infeasible, competitor facts only** (P-03 decided). Only standard browser strings and our own identity may be offered.
- Touch Bar, macOS tray speedometer, Liquid Glass (desktop only); `thunder:` handler (link decoding rule unverified, Board B row 8; dropped in v2).

### 24. Technical feasibility on Android
aria2-based core: GPL engine issue as in DSK-008 / ADR-002. QuickJS-sandbox plugins are feasible on Android (team3 §4, D). Native messaging and URL-scheme registration map to intent filters (`magnet:`, custom scheme). Headless server and device-code pairing map to our remote-control plans (ADR-013). Speed scheduling and bandwidth reserve map to WorkManager constraints plus an in-engine limiter. MIT licence permits study and reuse of Motrix's own code (not the aria2 fork) (M11).

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Current v2 version | Release list page (WebFetch, first version and today): newest v2.0.0-beta.52, all "Pre-release" (M13) | Tags v2.0.0 … v2.4.3; `package.json` 2.4.3; `docs/release-notes/2.4.3.md`; v2.4.3 page "Latest" (M12, M10, M13) | **Resolved: v2.4.3 stable (2026-11-17).** The list page WebFetch returns is stale; release-page labels stay D Low. T-D5-01 closed |
| C2 | Languages | v2 README l.80: "Simplified Chinese and English UI, with more languages planned" | 26 locale files incl. Arabic and Persian; beta.41 "ships 25 interface languages, including Arabic and Persian" | Source and release notes win; README line stale |
| C3 | Concurrency | v1 README "Up to 10 concurrent download tasks" | v1 default 5 (M2 l.69); v2 default 10, max 200 (M7) | **Resolved**: v1 5 by default; v2 10 by default |
| C4 | Stars | W1-0012: 58,493 | Repository page: 55.1k (first version, summarised) | Unchanged; page figure not re-read |
| C5 | Which line is "Motrix" | team3: front page v2, raw README v1 | `main` = v2 (default), `master` = v1 | Resolved: two branches; v2 current |
| C6 | Electron version | README l.270: "Electron 44" | `docs/release-notes/2.4.3.md`: "Update **Electron to 45.3.3**" | Release notes newer; README tech-stack table stale |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D5-01 | Closed: v2 stable exists (C1) | — |
| T-D5-02 | Closed: v2 settings schema and every card read | — |
| T-D5-03 | Read the Motrix Extension source (`motrixapp/motrix-extension`) and `docs/bridge-pairing-protocol.md` | None |
| T-D5-04 | v1 Lab page (legacy; low priority) | None |
| T-D5-05 | Reconcile import 34 rows vs master 33 (now 59) rows | None |
| T-D5-06 | Where and how the v2 proxy password is stored; how a publisher SHA-256 reaches a task | None |
| T-D5-07 | Closed 2026-11-19: D-091(2) classed "du" (S-0107) and "Transmission" (A-0342) as class (a), EXCLUDED (P-03 decided) | — |

## Proposed changes (not applied; for the Phase 4 owner and Team P)

| # | Target | Proposed change | Evidence | Class |
|---|---|---|---|---|
| P-01 | S-0022 wording | "Remote-access secret generator (random token from a cryptographic source, masked field with brief reveal; Motrix v1 16 characters, v2 8 characters seeded on first run)" | M3, M7 | C |
| P-02 | S-0024 wording | Drop "unsigned optional installs refused or flagged"; use "Signed plugin packages, signature verified before install" | M10 beta.47 | A |
| P-03 | A-0271 / Circumvention_Exclusions | **Decided by D-091(1)–(2), applied in `Circumvention_Exclusions.md`:** "du" = S-0107 class (a), EXCLUDED; "Transmission" presets = A-0342 class (a), EXCLUDED; A-0271 boundary note added. Nothing left to propose | M3 `ua.js` l.4; M7 | C |
| P-04 | `found_in` additions | A-0121 Speed schedule by weekday and time (scheduled low speed); A-0081 Disk cache; A-0086 File allocation modes; C-0087 Delete options trash / permanent; A-0394 GeoIP peer location; C-0314 Portable mode; C-0474 Update channels; A-0156 HLS (v2 task kind); B-0031 or B-0029 **not** proposed (autofill reads the clipboard when a new-task dialog opens; check B-0063 / "paste on open" rows first) | M5, M7, M8 | C |
| P-05 | New rows | **N11** Reserve a share of the connection for other apps: limit computed from the user's link speeds or an estimate from recent peak speeds (A2 / speed control) — M5, C. **N12** Browser-companion pairing with identity tiers (official / verified / unverified) and a user-managed trusted-ID list — M5, C. **N13** Network diagnostics: NAT-type detection by STUN and incoming-port reachability check, each marked as using a third-party service — M5, C (check against DSK-029 STUN proposals). **N14** Magnet file-selection window with a timeout; download all if no choice is made — M5, C | M5 | C |
| P-06 | Registry DSK-005 | `current_version` 2.4.3 (2026-11-17); note "v2 stable since 2.0.0 (2026-10-24); v1 legacy, last 1.8.19 (2023-05-03)" | M12 | C |
| P-07 | SRC registry | Two new entries (see Sources) | — | — |

## Master rows citing Motrix that could not be confirmed (1)
A-0501 (cloud-relayed remote control without port forwarding): README l.216–217 says Internet access needs a TLS reverse proxy; no relay. Stays at import class D; `Unverified_Findings.csv` line 1057 unchanged except the citation (now M4 l.216–217, verbatim).

## Coverage statement

Checklist lines inspected: **9/18** (2, 3, 6, 8, 10, 11, 12, 16, 17); PARTIAL 9 (1, 4, 5, 7, 9, 13, 14, 15, 18); NOT INVESTIGATED 0 · Features (59 master rows naming Motrix, master 20:55): confirmed 58 (A / C; 4 of them for v1 only), not confirmed 1 (A-0501) · Tier 1 verification file: no Motrix rows (NOT CHECKED) · Proposed changes: 7 (P-01…P-07) incl. 4 new rows (N11–N14) and 8 widenings · Open questions: 4 (T-D5-03…06; T-D5-07 closed by D-091(2), 2026-11-19) · Release-page facts: D Low only

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-05 (independent) | 2026-11-18 | ACCEPTED WITH CONDITIONS | N-03 (v2.4.3 is the published Latest; §2, §3, §17, §20, C1), N-02 (summarised reads), N-05 (no Verifier) |
| VR-B2 (Verifier, correction round, not the original author) | 2026-11-18 | All cited files re-read verbatim from the clone; v2 settings read; N-02, N-03, N-05 addressed | Extension, CLI, engine fork not read; re-check by a reviewer other than B-T1 and VR-B2 still needed |

Verifier: VR-B2 (correction round, not the original author)

## Correction log (VR-B2, 2026-11-18)

| # | Finding | Action |
|---|---|---|
| 1 | N-03 current version | §2, §3, §17, §20, C1 rewritten: v2 stable since 2.0.0, current 2.4.3; T-D5-01 closed; title changed |
| 2 | N-02 method | Every cited file re-read from the clone (both branches); release-page facts downgraded to D Low; README and release notes read verbatim from the clone |
| 3 | N-05 Verifier | VR-B2 named |
| 4 | Task: "re-read v2 settings from the clone" | All eight v2 cards read with labels and schema defaults; checklist line 2 PARTIAL → INSPECTED, lines 6, 10, 11, 17 → INSPECTED |
| 5 | Not in the review: "No HLS / DASH" | Withdrawn for v2 (task kinds, bridge kinds) |
| 6 | Not in the review: "no scheduler" | Corrected: scheduled low-speed limits exist; task start / stop scheduler still absent |
| 7 | Not in the review: v1 "du" preset | Identified as the Baidu Netdisk client string; class question referred (P-03) |
| 8 | Not in the review: S-0022, S-0024 row texts | Corrections proposed (P-01, P-02) |
| 9 | Not in the review: 26 rows added by D-088 | All re-checked (4 hold for v1 only) |
| 10 | Not in the review: C3, C6 | C3 resolved; C6 added |
| 11 | IR-06 R-02 (VR-D1, 2026-11-19, D-092(3)) | Wording brought into line with Board ruling D-091(2): v1 "du" preset = S-0107, class (a), EXCLUDED; v1 / v2 "Transmission" presets = A-0342, class (a), EXCLUDED (§5a A-0271 row now separates the standard presets (b) from the A-0342 / S-0107 evidence; §8; §23; T-D5-07 closed; P-03 marked decided; comparison table; coverage open-question count 5 → 4). No feature status changed; nothing is presented as a feature. To be spot-checked in the final independent review |

## Changes against the previous version (B-T1, 19:59)

| Area | Previous | Now |
|---|---|---|
| Method | Summarising fetch; v2 settings files "not found" | Clone; v2 settings read in full |
| Current version | "v2 beta only"; newest v2.0.0-beta.52; C1 UNKNOWN | v2.4.3 stable (2026-11-17); first stable 2.0.0 (2026-10-24); v1 last 1.8.19 (2023-05-03) |
| v2 concurrency | not read | default 10, 1–200 |
| Protocols | "No HLS / DASH" | v2 HLS tasks, DASH via extension, FFmpeg mux |
| Scheduling | "no scheduler" | scheduled low-speed limits; bandwidth reserve |
| Checksum | "No checksum feature seen" | checksum-mismatch state and publisher SHA-256 detail (mechanism unread) |
| UA presets | class (b), "low value" | "du" = Baidu Netdisk client string: S-0107, class (a); "Transmission" = A-0342, class (a) (D-091(2)) |
| Languages C2 | README vs beta.41 | 26 locale files in source |
| Checklist INSPECTED | 3 (8, 12, 16) | 9 (2, 3, 6, 8, 10, 11, 12, 16, 17) |
| Rows | 33 checked (32 / 1) | 59 checked (58 / 1) |
| Proposed rows | N1–N10 (since accepted as S-0022…S-0031) | P-01…P-07: 2 row-text corrections, 4 new rows N11–N14, 8 widenings |
| Verifier | "Team K (not yet assigned)" | VR-B2 |
