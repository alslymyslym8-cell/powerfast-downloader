# Master Feature Database — All Features (Markdown view)

| Header | Value |
|---|---|
| Phase | 3 — Research Consolidation |
| Owner role | CB |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `PROJECT_CONTROL/FEATURE_REGISTRY.csv` (single source of truth), built from `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` (SHA-256 `ba17d0350898b9edf20c3423e85d81f9d9c967aacd52da1e318d77da1a6889cb`) |
| Limits | Readable view regenerated from the registry; edit the registry, never this file |

**ملخص عربي.** هذا العرض المقروء لسجل الميزات: 2,845 ميزة كلها في القائمة الرئيسية، منها 99 صفاً قُبلت بقرار المجلس D-088 (S-0001…S-0099) و8 صفوف بقرار D-091 (S-0100…S-0107). لكل صف فئة دليل وثقة ومستوى.

Features recorded: **2,845 master rows** (2,738 + 99 accepted staging rows, D-088 (2), + 8 dossier proposals, D-091 (1)); staging rows: 0.

## Canonical paths (RT-OBJ-021)

| Object | Canonical file | Note |
|---|---|---|
| Feature registry | `PROJECT_CONTROL/FEATURE_REGISTRY.csv` | single source of truth for Phase 3 onward |
| Registry source (master list) | `04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv` | byte copy of `/home/claude/out/baseline_master.csv`, which is the build output of `/home/claude/work/merge.py` with `master_overrides.csv`; the copy outside the tree is a working file, not a deliverable. SHA-256 in `Registry_Source_Manifest.csv` |
| Evidence records | `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv` | §3 |
| Matrix | `04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv` | |

## Record format

The 27 template columns of `FEATURE_REGISTRY.csv` are unchanged in name and order. Phase 3 appended eight columns:

| Column | Meaning |
|---|---|
| our_id | Research row ID (A-/B-/C-/R-/X-/ADM-/FDM-/ODM-/TDM-/FLD-/TTL-), or S- for a staging row accepted by D-088 (2) (its former STG- ID is in phase3_note) |
| tier | T0 in ADM (with admissible evidence; 13 recorded exceptions, D-088 (1)), T1 other Android app (a pointer only for class F 1DM+ rows, D-088 (5)), T2 desktop only, T3 specialised tools, T4 outside download managers |
| evidence_confidence | High / Medium / Low (Quality_Control_Record §2) |
| evidence_basis | Up to six admissible records: app:class/confidence (source) |
| admissible_records, excluded_records | Counts of records counted and not counted |
| row_type | MASTER (no STAGING row remains after D-088 (2)) |
| phase3_note | Creation or correction note for the row |

`verification_status` uses the §2 vocabulary with "read, not tested" qualifiers; `priority` is copied from Phase 8 and marked "(Phase 8 draft)".

## Counts

| Domain | Rows | A | C | D | E | F |
|---|---|---|---|---|---|---|
| AOS | 74 | 4 | 4 | 45 | 1 | 20 |
| ARC | 16 | 0 | 9 | 5 | 1 | 1 |
| AUT | 85 | 7 | 22 | 33 | 6 | 17 |
| BRW | 703 | 15 | 51 | 227 | 17 | 393 |
| CFG | 105 | 3 | 7 | 53 | 0 | 42 |
| CLD | 140 | 13 | 14 | 76 | 18 | 19 |
| DOC | 4 | 0 | 0 | 3 | 0 | 1 |
| ENG | 238 | 29 | 39 | 138 | 8 | 24 |
| FIL | 154 | 9 | 22 | 81 | 7 | 35 |
| MED | 263 | 87 | 10 | 91 | 6 | 69 |
| MSC | 59 | 3 | 2 | 31 | 9 | 14 |
| NET | 111 | 19 | 15 | 58 | 5 | 14 |
| PLG | 14 | 1 | 4 | 9 | 0 | 0 |
| PRO | 277 | 77 | 20 | 125 | 19 | 36 |
| SEC | 44 | 1 | 4 | 13 | 0 | 26 |
| SYN | 10 | 0 | 1 | 4 | 2 | 3 |
| UIX | 548 | 11 | 31 | 297 | 8 | 201 |

## Features by domain

### AOS

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-AOS-0001 | B-0587 | Install APK after download | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-AOS-0002 | B-0588 | APK family types recognised | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-AOS-0003 | B-0589 | Split-APK / OBB installer | B5 Post-download processing | T1 | E / Low | IN SCOPE |
| F-AOS-0004 | C-0436 | Link handler in "Complete action using" | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0005 | C-0438 | Browser registered and removable as system browser | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0006 | C-0439 | File-type handler for .torrent | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0007 | C-0440 | Extra scheme handlers: magnet, ftp, sftp | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0008 | C-0445 | Share / Send target | C8 Platform integration and  | T0 | D / Medium | ALIAS / RETIRED — MERGED INTO B-0001 (RT |
| F-AOS-0009 | C-0447 | Multi-item share (SEND_MULTIPLE) | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0010 | C-0451 | Intent: add a download | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0011 | C-0452 | Intent: target folder | C8 Platform integration and  | T0 | D / Low | IN SCOPE |
| F-AOS-0012 | C-0453 | Intent: request headers | C8 Platform integration and  | T0 | C / Medium | IN SCOPE |
| F-AOS-0013 | C-0454 | Selectable as external downloader | C8 Platform integration and  | T0 | C / High | IN SCOPE |
| F-AOS-0014 | C-0459 | Start-all / pause-all service actions | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0015 | C-0463 | Android TV (leanback) | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0016 | C-0467 | Screen-reader (TalkBack) usability | C8 Platform integration and  | T4 | F / Low | IN SCOPE |
| F-AOS-0017 | C-0470 | Battery-saver and battery-optimisation warnings | C8 Platform integration and  | T0 | D / Medium | IN SCOPE |
| F-AOS-0018 | C-0441 | Default BT client and association switches | C8 Platform integration and  | T1 | A / Medium | IN SCOPE |
| F-AOS-0019 | C-0442 | System download handler / VIEW_DOWNLOADS | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0020 | C-0443 | Custom deep-link scheme | C8 Platform integration and  | T1 | A / Medium | IN SCOPE |
| F-AOS-0021 | C-0444 | Web-link intent | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0022 | C-0455 | Named extras for name, cookies, referer, User-Agent | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0023 | C-0456 | Multi-file intent keys | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0024 | C-0457 | Intent behaviour flags | C8 Platform integration and  | T1 | F / Low | IN SCOPE |
| F-AOS-0025 | C-0458 | Open-browser intents | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0026 | C-0461 | Tasker intents with type and background flag | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0027 | C-0462 | Hand-off to another downloader | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0028 | C-0464 | Chrome OS support | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0029 | C-0468 | Large text / OS font scale | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0030 | C-0471 | Background-survival guidance | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0031 | C-0473 | In-app updater | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0032 | C-0474 | Update channels | C8 Platform integration and  | T1 | C / Medium | IN SCOPE |
| F-AOS-0033 | C-0475 | Periodic update check with change list | C8 Platform integration and  | T2 | A / Medium | IN SCOPE |
| F-AOS-0034 | FDM-0284 | 64-bit only build, Android 9+ | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0035 | ODM-1247 | Android DownloadManager supports only flagged direct HTTP(S) downloads | C8 Platform integration and  | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AOS-0036 | ODM-1299 | FOREGROUND_SERVICE_MEDIA_PLAYBACK | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0037 | ODM-1309 | QUERY_ALL_PACKAGES | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0038 | ODM-1310 | PACKAGE_USAGE_STATS | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0039 | ODM-1312 | CAMERA | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0040 | ODM-1313 | RECORD_AUDIO | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0041 | ODM-1314 | ACCESS_FINE_LOCATION | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0042 | ODM-1315 | USE_BIOMETRIC / USE_FINGERPRINT | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0043 | ODM-1317 | INSTALL_SHORTCUT | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0044 | ODM-1318 | c2dm RECEIVE | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0045 | ODM-1319 | Optional hardware features | C8 Platform integration and  | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AOS-0046 | ODM-1333 | Add to Homescreen | C8 Platform integration and  | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AOS-0047 | ODM-1340 | CheckAppVersion service | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0048 | ODM-1343 | SystemDownloadCompleteReceiver | C8 Platform integration and  | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-AOS-0049 | ODM-1366 | Native ABIs | C8 Platform integration and  | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AOS-0050 | ODM-1367 | Multi-process architecture | C8 Platform integration and  | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AOS-0051 | R-0104 | System DownloadManager capability envelope for hand-off decisions | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0052 | R-0105 | System downloader constraints: metered, roaming, charging, device idle, extra he | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0053 | R-0106 | System downloader destination limits and automatic clean-up on Android 10+ | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0054 | R-0107 | System downloader status and reason codes surfaced in our list | C8 Platform integration and  | T1 | D / Low | IN SCOPE |
| F-AOS-0055 | R-0109 | Publish finished files through MediaStore.Downloads instead of addCompletedDownl | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0056 | X-0009 | Foreground-service type declarations (specialUse / dataSync) | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0057 | C-0469 | Keyboard shortcuts | C8 Platform integration and  | T2 | C / Medium | IN SCOPE |
| F-AOS-0058 | C-0472 | Firewall / security-software guide | C8 Platform integration and  | T2 | D / Low | IN SCOPE |
| F-AOS-0059 | C-0476 | Media-library hand-off by tag | C8 Platform integration and  | T2 | D / Low | IN SCOPE |
| F-AOS-0060 | C-0465 | Wear OS companion | C8 Platform integration and  | T3 | F / Low | IN SCOPE |
| F-AOS-0061 | C-0466 | Android Auto | C8 Platform integration and  | T3 | F / Low | IN SCOPE |
| F-AOS-0062 | R-0108 | System recommended size limit over mobile data as an advisory default | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0063 | R-0110 | User-initiated data transfer job: stop reasons, user Stop and estimated-bytes up | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0064 | R-0111 | Samsung DeX readiness: resizable windows, runtime configuration changes, no touc | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0065 | R-0112 | Keep the download process alive across the phone / DeX switch | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0066 | R-0113 | External monitor / connected-display support with display-change robustness | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0067 | R-0114 | Multi-instance windows and launching a window on a chosen display | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0068 | R-0115 | Full keyboard operation: shortcuts, shortcut helper, Tab / arrow focus, Enter /  | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0069 | R-0116 | Mouse and trackpad support: right-click context menus, hover feedback, pointer i | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0070 | R-0117 | Cross-app drag and drop of links and files on Android | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0071 | R-0118 | Large-screen quality tiers as acceptance targets with a reference device set | C8 Platform integration and  | T4 | D / Low | IN SCOPE |
| F-AOS-0072 | TDM-0025 | Background Mobile Data status and shortcut | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0073 | TDM-0127 | Service intent actions | C8 Platform integration and  | T1 | D / Medium | IN SCOPE |
| F-AOS-0074 | S-0076 | F-Droid-compatible repository client | C8 Platform integration and  | T4 | A / Medium | IN SCOPE |

### ARC

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-ARC-0001 | B-0508 | Auto-extract after download | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-ARC-0002 | B-0509 | Supported archive formats | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-ARC-0003 | B-0511 | Multi-part archives | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-ARC-0004 | B-0512 | Archive password | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-ARC-0005 | B-0514 | Delete archives after extraction | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-ARC-0006 | B-0519 | Extraction queue and progress | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-ARC-0007 | B-0510 | RAR / RAR5 extraction | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-ARC-0008 | B-0513 | Password list with auto-try | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-ARC-0009 | B-0515 | Custom extraction path and sub-folder pattern | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-ARC-0010 | B-0516 | Deep extraction | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-ARC-0011 | B-0517 | Do-not-extract file blacklist | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-ARC-0012 | B-0518 | Extraction overwrite policy and CPU priority | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-ARC-0013 | B-0520 | ZIP preview and extract during download | B5 Post-download processing | T2 | F / Low | IN SCOPE |
| F-ARC-0014 | B-0523 | Skip recovery volumes | B5 Post-download processing | T2 | E / Low | IN SCOPE |
| F-ARC-0015 | B-0524 | Join split files (.001 / HJSplit) | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-ARC-0016 | B-0521 | Archive creation | B5 Post-download processing | T3 | D / Low | IN SCOPE |

### AUT

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-AUT-0002 | ADM-0303 | Settings > Scheduler: Close program — after stopping | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0003 | B-0590 | Scheduler: start at a set time | B6 Scheduling and automation | T0 | C / Low | IN SCOPE |
| F-AUT-0004 | B-0591 | Use system alarm for exact starts | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0005 | B-0592 | Scheduler switches Wi-Fi on and off | B6 Scheduling and automation | T0 | D / Medium | EXCLUDED — EXCLUDED (infeasible) |
| F-AUT-0006 | B-0593 | Start and stop times | B6 Scheduling and automation | T0 | C / Medium | IN SCOPE |
| F-AUT-0007 | B-0595 | One-time or recurring schedule | B6 Scheduling and automation | T0 | C / Medium | IN SCOPE |
| F-AUT-0008 | B-0596 | Daily download window | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0009 | B-0614 | Start queues or unfinished tasks at launch | B6 Scheduling and automation | T0 | C / High | IN SCOPE |
| F-AUT-0010 | B-0620 | Battery low auto-stop | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0011 | B-0621 | Download only when charging | B6 Scheduling and automation | T0 | D / Low | IN SCOPE |
| F-AUT-0012 | B-0625 | Per-link allowed connection type | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0013 | B-0632 | Auto-add of intercepted downloads | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0014 | B-0640 | Automatic actions after completion | B6 Scheduling and automation | T0 | C / Low | IN SCOPE |
| F-AUT-0015 | B-0641 | Turn Wi-Fi off after downloads | B6 Scheduling and automation | T0 | D / Medium | EXCLUDED — EXCLUDED (infeasible) |
| F-AUT-0016 | B-0642 | Exit app on completion | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0017 | B-0653 | Per-download on-completion options | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0018 | B-0654 | Open file or folder automatically | B6 Scheduling and automation | T0 | D / Medium | IN SCOPE |
| F-AUT-0019 | B-0594 | Weekday selection | B6 Scheduling and automation | T1 | D / Medium | IN SCOPE |
| F-AUT-0020 | B-0597 | Wi-Fi-only scheduler | B6 Scheduling and automation | T1 | F / Low | IN SCOPE |
| F-AUT-0021 | B-0599 | Scheduler survives reboot | B6 Scheduling and automation | T1 | D / Medium | IN SCOPE |
| F-AUT-0022 | B-0600 | Disable auto scheduling | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0023 | B-0603 | Wake device for a scheduled queue | B6 Scheduling and automation | T1 | D / Medium | IN SCOPE |
| F-AUT-0024 | B-0606 | Scheduled actions: start, stop, pause, unpause | B6 Scheduling and automation | T1 | C / High | IN SCOPE |
| F-AUT-0025 | B-0612 | Per-queue scheduler | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0026 | B-0623 | Unmetered-only / metered interrupt | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0027 | B-0631 | Large-file threshold alert | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0028 | B-0644 | Remove finished entries automatically | B6 Scheduling and automation | T1 | C / Medium | IN SCOPE |
| F-AUT-0029 | B-0665 | Post-download scripts | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0030 | B-0666 | Webhooks | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0031 | B-0684 | Tasker-callable exit | B6 Scheduling and automation | T1 | F / Low | IN SCOPE |
| F-AUT-0032 | FDM-0220 | Service relaunch when the charger is connected | B6 Scheduling and automation | T1 | D / Medium | IN SCOPE |
| F-AUT-0033 | ODM-0051 | Remove links after (n) days | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0034 | ODM-0054 | Switch off Wifi only after all downloads are finished | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0035 | ODM-0135 | Add newly added links to scheduled files list | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0036 | ODM-0950 | Custom retry count | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0037 | ODM-0951 | Scheduler speed limit (speedLimit) | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0038 | ODM-0952 | Disable notifications | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0039 | ODM-0953 | Enable vibration | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0040 | ODM-0954 | Enable sound | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0041 | ODM-0955 | Select ringtone | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0042 | ODM-0956 | Recurrence picker (recurrencepicker) | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0043 | ODM-0957 | Note: If you use a task killer to kill the app or kill the app from recent tasks | B6 Scheduling and automation | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-AUT-0044 | ODM-0959 | In order to use download scheduler the app requires schedule alarms permission.  | B6 Scheduling and automation | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-AUT-0045 | ODM-1350 | Internal broadcast/service actions | B6 Scheduling and automation | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-AUT-0046 | ODM-1351 | State broadcasts | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0047 | B-0601 | Periodic synchronisation runs | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0048 | B-0605 | Scheduler rule types | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0049 | B-0607 | Scheduled actions: speed, chunks, connections, stop mark | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0050 | B-0608 | Scheduled actions: accounts, reconnect, captcha service, restart | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0051 | B-0610 | Global scheduler with queue insertion | B6 Scheduling and automation | T2 | F / Low | IN SCOPE |
| F-AUT-0052 | B-0611 | Start mode per download | B6 Scheduling and automation | T2 | E / Low | IN SCOPE |
| F-AUT-0053 | B-0615 | Scheduled launch of programs or shutdown | B6 Scheduling and automation | T2 | D / Medium | IN SCOPE |
| F-AUT-0054 | B-0633 | Domain rules | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0055 | B-0634 | Packagizer rule engine | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0056 | B-0635 | Packagizer actions: folder, name, rename, move | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0057 | B-0636 | Packagizer actions: priority, extract, start, chunks | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0058 | B-0637 | Packagizer variables | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0059 | B-0638 | Link filter addon | B6 Scheduling and automation | T2 | E / Low | IN SCOPE |
| F-AUT-0060 | B-0639 | Restart failed downloads automatically | B6 Scheduling and automation | T2 | E / Low | IN SCOPE |
| F-AUT-0061 | B-0646 | Shutdown / sleep / hibernate | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0062 | B-0647 | Shutdown per download and per queue with cancellable warning | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0063 | B-0650 | Force processes to terminate | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0064 | B-0651 | Open a file or run a program | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0065 | B-0652 | Post-actions skipped on manual stop | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0066 | B-0655 | E-mail notification on completion | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0067 | B-0656 | Push notification services | B6 Scheduling and automation | T2 | E / Low | IN SCOPE |
| F-AUT-0068 | B-0657 | Growl notifications | B6 Scheduling and automation | T2 | F / Low | IN SCOPE |
| F-AUT-0069 | B-0659 | Grabber completion actions | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0070 | B-0660 | Event Scripter (JavaScript) | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0071 | B-0661 | Script triggers: download and package events | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0072 | B-0662 | Script triggers: extraction, crawler, reconnect, captcha, timer, API | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0073 | B-0663 | Custom-button script triggers | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-AUT-0074 | B-0664 | Command hooks on download events | B6 Scheduling and automation | T2 | C / Medium | IN SCOPE |
| F-AUT-0075 | B-0678 | Folder Watch with job files | B6 Scheduling and automation | T2 | C / Medium | IN SCOPE |
| F-AUT-0076 | B-0679 | Crawl-job fields | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-AUT-0077 | B-0680 | Hot folder for link files | B6 Scheduling and automation | T2 | E / Low | IN SCOPE |
| F-AUT-0078 | R-0025 | Abort rule on maximum file size | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0079 | B-0629 | Device-idle requirement | B6 Scheduling and automation | T3 | D / Low | IN SCOPE |
| F-AUT-0080 | B-0667 | Exec hooks in extractor tools | B6 Scheduling and automation | T3 | A / Medium | IN SCOPE |
| F-AUT-0081 | B-0677 | Generic feed watch that queues enclosures | B6 Scheduling and automation | T3 | E / Low | IN SCOPE |
| F-AUT-0082 | B-0613 | Automatic stop when the queue is empty | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-AUT-0083 | S-0023 | Plugin manifest with declared capabilities and URL-scoped host permissions shown | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0084 | S-0024 | Signed plugin packages, signature verified before install | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0085 | S-0025 | Plugin lifecycle hooks: before create, before finalize, after complete, on error | B6 Scheduling and automation | T2 | A / Medium | IN SCOPE |
| F-AUT-0086 | S-0038 | Weekly 7 × 24 hour-grid scheduler with a state per hour (off / limited speed / n | B6 Scheduling and automation | T2 | C / Medium | IN SCOPE |

### BRW

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-BRW-0001 | ADM-0552 | Code: text encoding: CP1251 fallback when reading link lists / names | B1 Link capture and adding d | T0 | D / Low | IN SCOPE |
| F-BRW-0002 | B-0001 | Share-sheet target for links (ACTION_SEND) | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0003 | B-0002 | Share multiple items (ACTION_SEND_MULTIPLE) | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0004 | B-0003 | Open-with handler for http/https links (ACTION_VIEW) | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0005 | B-0006 | magnet: link handler | B1 Link capture and adding d | T0 | A / Medium | IN SCOPE |
| F-BRW-0006 | B-0007 | .torrent file association | B1 Link capture and adding d | T0 | A / Medium | IN SCOPE |
| F-BRW-0007 | B-0008 | Share a web page to the built-in browser | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0008 | B-0015 | Disable link handler / Editor from system | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0009 | B-0022 | Non-direct link opens in built-in browser | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0010 | B-0029 | Background clipboard monitoring | B1 Link capture and adding d | T0 | C / Low | IN SCOPE |
| F-BRW-0011 | B-0063 | Multi-line link entry (one link per line) | B1 Link capture and adding d | T0 | C / Medium | IN SCOPE |
| F-BRW-0012 | B-0067 | Quick auto-add without editor | B1 Link capture and adding d | T0 | C / Low | IN SCOPE |
| F-BRW-0013 | B-0069 | Per-download destination folder | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0014 | B-0075 | Per-download Scheduler option | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0015 | B-0076 | Checksum field in the add dialog | B1 Link capture and adding d | T0 | D / Low | IN SCOPE |
| F-BRW-0016 | B-0083 | Per-task proxy | B1 Link capture and adding d | T0 | D / Medium | ALIAS / RETIRED — MERGED INTO A-0246 (RT |
| F-BRW-0017 | B-0087 | Duplicate-link dialog on add | B1 Link capture and adding d | T0 | C / Low | IN SCOPE |
| F-BRW-0018 | B-0088 | Resume-unsupported warning | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0019 | B-0089 | Download later / add paused | B1 Link capture and adding d | T0 | C / Medium | ALIAS / RETIRED — MERGED INTO A-0511 (RT |
| F-BRW-0020 | B-0093 | Category picker and recent folders | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0021 | B-0096 | Rename before download / keep original name | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0022 | B-0098 | Open page URL from editor | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0023 | B-0110 | Batch pattern downloader with * placeholder | B1 Link capture and adding d | T0 | C / Low | IN SCOPE |
| F-BRW-0024 | B-0111 | Letter ranges in batch patterns | B1 Link capture and adding d | T0 | D / Low | IN SCOPE |
| F-BRW-0025 | B-0117 | Import links from a text file | B1 Link capture and adding d | T0 | C / Medium | IN SCOPE |
| F-BRW-0026 | B-0118 | Import screen tools: Stop, Sorting, Delete duplicates | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0027 | B-0120 | Export links / downloads to a text file | B1 Link capture and adding d | T0 | C / Medium | IN SCOPE |
| F-BRW-0028 | B-0166 | Launcher app shortcut "Add download" | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0029 | B-0167 | Quick Settings tile as capture entry | B1 Link capture and adding d | T0 | D / Medium | IN SCOPE |
| F-BRW-0030 | B-0004 | ftp:// link handler | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0031 | B-0005 | sftp:// link handler | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0032 | B-0009 | Text-selection action (PROCESS_TEXT) | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0033 | B-0010 | Shared text file of links as batch input | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0034 | B-0011 | Download card drawn over the sharing app | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0035 | B-0012 | Extra share entry "download immediately" | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0036 | B-0013 | Terminal entry in share menu | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0037 | B-0014 | Keep download card on top (display over apps) | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0038 | B-0016 | Set as default BitTorrent client | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |
| F-BRW-0039 | B-0020 | Automatic interception of downloads started in other apps | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0040 | B-0021 | Companion link-interceptor add-on app | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0041 | B-0023 | Special page mode for shared pages | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0042 | B-0024 | Block page-only downloads | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0043 | B-0025 | Media discovery on a shared web page | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0044 | B-0026 | File-types list for automatic capture | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0046 | B-0028 | Saved links for later | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0047 | B-0031 | Clipboard check when app comes to foreground | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |
| F-BRW-0048 | B-0032 | Multi-link clipboard import | B1 Link capture and adding d | T1 | A / Low | IN SCOPE |
| F-BRW-0049 | B-0033 | Clipboard capture can skip the editor | B1 Link capture and adding d | T1 | F / Low | IN SCOPE |
| F-BRW-0050 | B-0037 | Add-links dialog pre-filled from clipboard | B1 Link capture and adding d | T1 | C / High | IN SCOPE |
| F-BRW-0051 | B-0047 | Add all links inside selected text | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0052 | B-0048 | "Download all links" on a page with filter dialog | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |
| F-BRW-0053 | B-0056 | Browser cookies and session passed to downloader | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0054 | B-0057 | Desktop extension sends links to the phone app | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0055 | B-0080 | Custom HTTP headers per task | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0056 | B-0081 | Cookies per download | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0057 | B-0082 | Username / password per download | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0058 | B-0084 | Mirrors field | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0059 | B-0086 | Per-download auto-extract flag | B1 Link capture and adding d | T1 | C / High | IN SCOPE |
| F-BRW-0060 | B-0090 | Queue picker on add | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0061 | B-0091 | Remember last queue + long-press Add | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0062 | B-0097 | Name and extension split fields | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0063 | B-0100 | Resolve step with file list | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0064 | B-0101 | Direct download (skip resolving) | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0065 | C-0267 | Multi-add save strategy | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-BRW-0066 | B-0106 | Download-later prompt (now / on Wi-Fi / at time) | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0067 | B-0112 | BigNumber support in batch patterns | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0068 | B-0113 | Pattern preview and list-size cap | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0069 | B-0115 | Batch as one group or one download per link | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0070 | B-0119 | Import with download-location choice | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0071 | B-0131 | Page-level link grabber | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0072 | B-0132 | Grabber: multiple start URLs, recursion level, thread count | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0073 | B-0133 | Grabber: regex search, size filter, export links | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0074 | B-0134 | Cloud folder expansion in grabber | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0075 | B-0135 | Open a tab for all links | B1 Link capture and adding d | T1 | F / Low | IN SCOPE |
| F-BRW-0076 | B-0136 | Magnet links from page preview | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0077 | B-0138 | Deep analyse of arbitrary pages | B1 Link capture and adding d | T1 | C / High | IN SCOPE |
| F-BRW-0078 | B-0150 | Sub-folder by package | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0079 | B-0152 | Save all images on a page | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0080 | B-0153 | Add a download by scanning a QR code | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0081 | B-0154 | Short code / URL entry with a TV remote | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0082 | B-0159 | Named intent extras for one download | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0083 | B-0161 | Intent flags: secure_uri, force_editor, hide_browser_option | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0084 | B-0168 | Remote intake through a chat bot | B1 Link capture and adding d | T1 | E / Low | IN SCOPE |
| F-BRW-0085 | FDM-0097 | Selection cap of 100 links per batch | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0086 | FDM-0098 | 'Load more' lazy retrieval of further links | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0087 | FDM-0099 | Skipped-links summary | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0088 | ODM-0020 | Capture all valid urls | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0089 | ODM-0021 | Exclude extensions | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0090 | ODM-0022 | Auto open webpage in browser | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0091 | ODM-0025 | Show action dialog when any of these conditions are met | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0092 | ODM-0026 | Autostart download | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0093 | ODM-0181 | Skip download editor when row is clicked in Captured file list inside the Browse | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0094 | ODM-0182 | Skip download editor when ... option is clicked in Captured file list inside the | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0095 | ODM-0184 | Use filename returned from the server for image download | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0096 | ODM-0185 | Skip download editor when website initiates a download | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0097 | ODM-0525 | Copy download link | B1 Link capture and adding d | T1 | F / Low | ALIAS / RETIRED — MERGED INTO C-0084 (D- |
| F-BRW-0098 | ODM-0526 | Copy download link | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0099 | ODM-0611 | Export links! | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0100 | ODM-0808 | Import from text file | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0101 | ODM-0848 | Download link | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0102 | ODM-0849 | Stream link (linkStream) | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0103 | ODM-0851 | Open in browser (open_browser) | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0104 | ODM-0858 | Size | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0105 | ODM-0863 | If possible use webpage title as file name while saving webpages | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0106 | ODM-0885 | Redownload file and remove old download link | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0107 | ODM-0888 | Add anyway | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0108 | ODM-0890 | A possible download link for the requested link is found. It may not be correct  | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0109 | ODM-0891 | Select any file to download. (%s represents a possible download link for the req | B1 Link capture and adding d | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0110 | ODM-0892 | Server returned an invalid file type %s. If you know the correct file type (e.g. | B1 Link capture and adding d | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0111 | ODM-0893 | Use link text as file name | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0112 | ODM-0904 | Use the asterisk(*) wildcard for the file name pattern. For example: http://www. | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0113 | ODM-0907 | No wildcard(*) character in download link | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0114 | ODM-0908 | Discard links with error | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0115 | ODM-0909 | Discard duplicate links | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0116 | ODM-0910 | Skip server connection | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0117 | ODM-0911 | Shared per-download options in batch dialog | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0118 | ODM-0916 | Import from text file | B1 Link capture and adding d | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0808 ( |
| F-BRW-0119 | ODM-0917 | Hide duplicate | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0120 | ODM-0918 | Total links imported: %s | B1 Link capture and adding d | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0121 | ODM-0921 | Export all download links | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0122 | ODM-0922 | Export only selected download links | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0123 | ODM-0923 | Export file name as well | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0124 | ODM-0924 | Export download links to a text file | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0125 | ODM-1179 | Disable download link extraction from webpage html | B1 Link capture and adding d | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0126 | ODM-1188 | We are sorry download from Youtube is unavailable as it violates Youtube's terms | B1 Link capture and adding d | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0127 | R-0013 | Form-based (POST) download with custom method and body | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0128 | TDM-0042 | Retrieve File Size for Images | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0129 | TDM-0044 | Video Preview for large files only | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0130 | TDM-0045 | Retrieve File Size for Videos | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0131 | TDM-0155 | URL validation messages | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0132 | TDM-0201 | Iframe content scan | B1 Link capture and adding d | T1 | D / Low | IN SCOPE |
| F-BRW-0133 | B-0034 | Credentials in clipboard prompt | B1 Link capture and adding d | T2 | F / Low | IN SCOPE |
| F-BRW-0134 | B-0035 | Clipboard monitoring filtered by extension list | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0135 | B-0036 | Global hotkey to add URL from clipboard | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0136 | B-0038 | Pre-parser finds archive passwords in pasted text | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0137 | B-0039 | Browser extension / integration module | B1 Link capture and adding d | T2 | A / Medium | IN SCOPE |
| F-BRW-0138 | B-0040 | Automatic takeover of browser downloads | B1 Link capture and adding d | T2 | A / Medium | IN SCOPE |
| F-BRW-0139 | B-0041 | Advanced (network-level) capture from any application | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0140 | B-0042 | Add Browser button for custom browsers | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0141 | B-0043 | Per-browser enable/disable | B1 Link capture and adding d | T2 | F / Low | IN SCOPE |
| F-BRW-0142 | B-0044 | IE click-monitor module | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0143 | B-0045 | Force / prevent capture keys | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0144 | B-0046 | Context menu "Download with ..." | B1 Link capture and adding d | T2 | A / Medium | IN SCOPE |
| F-BRW-0145 | B-0049 | Customisable browser context-menu items | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0146 | B-0050 | Floating panel for selected links | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0147 | B-0051 | Site exclusion list for capture | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0148 | B-0052 | Address exceptions list | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0149 | B-0053 | Native messaging launches the app | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0150 | B-0054 | Local listener port for extension hand-off | B1 Link capture and adding d | T2 | A / Medium | IN SCOPE |
| F-BRW-0151 | B-0055 | Embedded extension API with confirmation and hints | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0152 | B-0060 | Drag and drop links onto the main window | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0153 | B-0099 | Start downloading while the dialog is shown | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0154 | B-0103 | Add-links dialog package fields | B1 Link capture and adding d | T2 | C / Low | IN SCOPE |
| F-BRW-0155 | B-0104 | Download-folder and package-name history | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0156 | B-0108 | Archive content preview before download | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0157 | B-0109 | Partial ZIP download | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0158 | B-0114 | Parameterised URIs with sets and stepped ranges | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0159 | B-0116 | OneClick! reuse of last selection settings | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0160 | B-0122 | Import / export of the manager's own list file | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0161 | B-0124 | Import links from an HTML page or playlist file | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0162 | B-0125 | Input file with mirrors and per-URI options | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0163 | B-0126 | Deferred reading of huge input lists | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0164 | B-0128 | Extra container and import formats | B1 Link capture and adding d | T2 | E / Low | IN SCOPE |
| F-BRW-0165 | B-0129 | Auto-import and auto-open containers after download | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0166 | B-0137 | LinkGrabber staging area | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0167 | B-0139 | Crawler thread pool | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0168 | B-0140 | Crawler retry tasks by error type | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0169 | B-0141 | LinkCrawler rules (five types) | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0170 | B-0142 | Direct-HTTP acceptance policy | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0171 | B-0143 | Auto-confirm and auto-start of grabbed links | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0172 | B-0144 | Offline package and Various package | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0173 | B-0145 | Archive packagizer | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0174 | B-0146 | Split package by hoster | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0175 | B-0147 | File-name correction across split parts | B1 Link capture and adding d | T2 | C / High | IN SCOPE |
| F-BRW-0176 | B-0148 | LinkGrabber filters (permanent exclusion) | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0177 | B-0149 | Views (quick filters) | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0178 | B-0151 | Mass selection with reusable filters | B1 Link capture and adding d | T2 | D / Low | IN SCOPE |
| F-BRW-0179 | B-0164 | Custom protocol handlers (motrix://, thunder://, ed2k://) | B1 Link capture and adding d | T2 | A / Low | IN SCOPE |
| F-BRW-0180 | B-0130 | Bulk import from bookmarks, history, RSS and read-later exports | B1 Link capture and adding d | T3 | D / Low | IN SCOPE |
| F-BRW-0181 | R-0036 | API call recipe that returns the real download URL | B1 Link capture and adding d | T3 | D / Low | IN SCOPE |
| F-BRW-0182 | R-0053 | Recognise S3 presigned URLs and plan around their expiry | B1 Link capture and adding d | T3 | D / Low | IN SCOPE |
| F-BRW-0183 | R-0055 | Recognise Google Cloud Storage V4 signed URLs | B1 Link capture and adding d | T3 | D / Low | IN SCOPE |
| F-BRW-0184 | R-0056 | Recognise Azure SAS tokens (start / expiry / permissions) | B1 Link capture and adding d | T3 | D / Low | IN SCOPE |
| F-BRW-0185 | R-0054 | Signed-header caveat for Range / If-Range on presigned URLs | B1 Link capture and adding d | T4 | D / Low | IN SCOPE |
| F-BRW-0186 | R-0103 | Download-button detection inside pages | B1 Link capture and adding d | T4 | F / Low | IN SCOPE |
| F-BRW-0187 | ADM-0348 | Settings > Browser: Visit history | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0188 | ADM-0352 | Settings > Browser: Playing video in landscape | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0189 | ADM-0359 | Settings > Browser: Question — New tab — In background — Open | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0190 | ADM-0368 | Settings > Browser: Swap side menus — swap Left and Right menus | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0191 | ADM-0369 | Settings > Browser: Reverse order — open tabs in Left Menu | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0192 | ADM-0371 | Settings > Browser: Bottom action bar — for context menu | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0193 | ADM-0372 | Settings > Browser: Option list — in left menu | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0194 | ADM-0373 | Settings > Browser: Bottom action bar — in left menu | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0195 | ADM-0374 | Browser: Url | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0196 | ADM-0375 | Browser: Back | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0197 | ADM-0376 | Browser: Forward | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0198 | ADM-0377 | Browser: Home | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0199 | ADM-0378 | Browser: Refresh | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0200 | ADM-0391 | Browser: Copy link | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0201 | ADM-0396 | Browser: Ad blocker is outdated — Ad blocker update — Update manually | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0202 | ADM-0398 | Browser: Authorization — username — password | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0203 | ADM-0399 | Browser: SSL Certificate Error — Date of certificate is invalid. — Certificate i | B2 Built-in browser | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0204 | ADM-0400 | Browser: WebView error | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0205 | B-0169 | Built-in web browser | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0206 | B-0170 | Multiple tabs | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0207 | B-0171 | Close all tabs | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0208 | B-0177 | Remember tabs on exit | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0209 | B-0178 | Open link in new or background tab | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0210 | B-0182 | Bookmarks | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0211 | B-0183 | Bookmark folders with custom sort | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0212 | B-0186 | Import / export bookmarks | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0213 | B-0187 | Browsing history | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0214 | B-0190 | Tapped links are passed to the download editor | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0215 | B-0191 | Long-press image download | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0216 | B-0194 | Refresh an expired link from the browser | B2 Built-in browser | T0 | D / Medium | ALIAS / RETIRED — MERGED INTO A-0142 (RT |
| F-BRW-0217 | B-0195 | File upload from the browser | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0218 | B-0197 | Media sniffer in the browser | B2 Built-in browser | T0 | C / Medium | IN SCOPE |
| F-BRW-0219 | B-0198 | Sniffer badge and captured list | B2 Built-in browser | T0 | C / Medium | IN SCOPE |
| F-BRW-0220 | B-0205 | Capture audio/video toggle | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0221 | B-0207 | Custom User-Agent | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0222 | B-0208 | Desktop mode | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0223 | B-0211 | Clear cookies, history and cache | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0224 | B-0221 | Pop-up blocker | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0225 | B-0223 | Ad blocker (hosts, network and cosmetic filters) | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0226 | B-0224 | Default filter sources with auto-update | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0227 | B-0252 | Dark mode for web pages | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0228 | B-0255 | JavaScript toggle and block images | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0229 | B-0257 | Search engine choice | B2 Built-in browser | T0 | D / Low | IN SCOPE |
| F-BRW-0230 | B-0261 | Bottom address bar | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0231 | B-0266 | Top menu Send and Open | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0232 | B-0269 | Disable browser from system | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0233 | B-0271 | Tabs-only left menu and selection mode | B2 Built-in browser | T0 | D / Medium | IN SCOPE |
| F-BRW-0234 | B-0172 | Tab drawer with drag reorder | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0235 | B-0173 | Clone tab | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0236 | B-0174 | Multi-select and range-select tabs | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0237 | B-0175 | Frozen tabs | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0238 | B-0176 | Reopen closed tabs / undo close | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0239 | B-0179 | Paste-and-go | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0240 | B-0180 | Swipe on address bar to switch tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0241 | B-0181 | Multi-window and tablet toolbar | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0242 | B-0184 | Open all bookmarks in a folder | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0243 | B-0185 | Bookmark all tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0244 | B-0188 | History multi-select and open in background tab | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0245 | B-0189 | Bookmarklets | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0246 | B-0192 | Configurable long-press menus | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0247 | B-0193 | Floating download button over pages | B2 Built-in browser | T1 | C / Medium | IN SCOPE |
| F-BRW-0248 | B-0196 | blob: and data: URI downloads | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0249 | B-0199 | Captured list: size and type filters | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0250 | B-0200 | Captured list: duration, resolution and language filters | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0251 | B-0201 | Captured list: regex name search and page title | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0252 | B-0202 | Captured list: hide experimental or no-audio items | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0253 | B-0203 | Captured list: multi-download and share link | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0254 | B-0204 | Custom sniffer types | B2 Built-in browser | T1 | C / Medium | IN SCOPE |
| F-BRW-0255 | B-0206 | View page source and page resources | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0256 | B-0209 | Incognito mode | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0257 | B-0210 | Incognito-specific options | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0258 | B-0212 | Clear browsing data on exit | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0259 | B-0213 | Cache and cookies enable toggles | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0260 | B-0214 | Do Not Track | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0261 | B-0215 | Save-Data header and Safe Browsing toggle | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0262 | B-0216 | WebRTC blocking | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0263 | B-0218 | SSL padlock details | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0264 | B-0219 | External-app confirmation | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0265 | B-0220 | Block website | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0266 | B-0222 | Popup handler with preview | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0267 | B-0225 | "Subscribe" links add filter lists | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0268 | B-0226 | Per-site ad-block disable | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0269 | B-0227 | Blocked counter and reset | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0270 | B-0228 | Filter creation dialog and loadurl rule type | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0271 | B-0229 | Hide element picker | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0272 | B-0231 | Userscript manager | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0273 | B-0232 | Per-script permissions and updates | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0274 | B-0233 | Real browser-extension support | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0275 | B-0234 | Password manager vault | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0276 | B-0235 | Password autofill, save prompts, multiple accounts and notes | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0277 | B-0236 | Password import / export | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0278 | B-0240 | Separate WebView process for incognito cookies | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0279 | B-0241 | Cloudflare / CAPTCHA fix option | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0280 | B-0245 | Site logins scoped by URL path | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0281 | B-0246 | Per-site browser permissions | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0282 | B-0247 | Per-site display settings | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0283 | B-0248 | Reader mode | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0284 | B-0249 | Read page aloud | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0285 | B-0250 | Page translation | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0286 | B-0251 | Print page | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0287 | B-0253 | Find in page | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0288 | B-0254 | Reverse image search | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0289 | B-0256 | Forced interactions | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0290 | B-0258 | Start page shortcuts and voice search | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0291 | B-0259 | News feed and simple homepage switch | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0292 | B-0260 | In-browser search to download | B2 Built-in browser | T1 | E / Low | IN SCOPE |
| F-BRW-0293 | B-0262 | Address bar actions | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0294 | B-0263 | Reorderable shortcut / menu strip | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0295 | B-0264 | One-hand mode and gesture options | B2 Built-in browser | T1 | F / Low | IN SCOPE |
| F-BRW-0296 | B-0270 | Hide browser from the app menu | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0297 | B-0272 | Home-screen shortcut to the WebView | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0298 | FDM-0121 | First-use explanation dialog | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0299 | ODM-0176 | Disable refresh | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0300 | ODM-0177 | Don't select url on address bar click | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0301 | ODM-0179 | Show floating button at bottom to switch to home screen (download list) quickly | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0302 | ODM-0180 | Show switch to home screen button on left side | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0303 | ODM-0183 | Skip download editor when download image option is used by long pressing on an i | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0304 | ODM-0186 | Enable Adobe Flash | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0305 | ODM-0189 | Enable Color Mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0306 | ODM-0192 | Make ... selection persistent and apply in all tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0307 | ODM-0194 | Homepage | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0308 | ODM-0200 | Search by image (Incognito) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0309 | ODM-0221 | Exclude bookmarks from search suggestion | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0310 | ODM-0222 | Allow bookmarklets in search suggestion | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0311 | ODM-0223 | Bookmark item width to be used in bookmark page | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0312 | ODM-0226 | Delete all bookmarks | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0313 | ODM-0228 | Disable dark mode in preview dialog | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0314 | ODM-0229 | Swap bookmark and tab drawers | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0315 | ODM-0230 | Hide status bar while browsing | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0316 | ODM-0231 | Force enable zoom in pages which don't support zoom | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0317 | ODM-0232 | Show current tab number along with total tab count | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0318 | ODM-0233 | Show page loaded time below tab name | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0319 | ODM-0234 | Full-screen Mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0320 | ODM-0235 | Use wide viewport | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0321 | ODM-0236 | Load pages in overview mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0322 | ODM-0237 | Enable text reflow | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0323 | ODM-0238 | Text size | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0324 | ODM-0249 | Clear cache on exit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0325 | ODM-0250 | Clear history on exit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0326 | ODM-0251 | Clear cookies on exit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0327 | ODM-0252 | Clear web storage on exit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0328 | ODM-0267 | Add ... launcher icon in app drawer | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0329 | ODM-0269 | Reverse tab & bookmark drawer list if bottom address bar is enabled | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0330 | ODM-0271 | Height percentage used for browser menu | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0331 | ODM-0274 | Add extra space in address bar icons for people with bigger fingers | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0332 | ODM-0276 | Height percentage used in hand mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0333 | ODM-0277 | Back button press action in Browser if no url left in back stack of current tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0334 | ODM-0278 | Back button long press action in Browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0335 | ODM-0279 | Use old method for long press action in browser because new method doesn't work | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0336 | ODM-0281 | Ask before opening new tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0337 | ODM-0283 | Force enable text selection/copy/paste in pages which don't support them | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0338 | ODM-0285 | Set bottom margin (dp) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0339 | ODM-0286 | Show target url in popup message | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0340 | ODM-0287 | Set maximum number of characters for target url shown in the popup/new tab warni | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0341 | ODM-0288 | Show message when these are blocked: ... | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0342 | ODM-0289 | Make Incognito tab default | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0343 | ODM-0290 | Disable swipe to open drawer in Browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0344 | ODM-0293 | Tab closed message duration | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0345 | ODM-0294 | Download link capture behaviour | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0346 | ODM-0298 | Enable Cookies in Incognito Mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0347 | ODM-0301 | Pause Javascript timers when Browser Tab is paused or switched | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0348 | ODM-0303 | Text Encoding | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0349 | ODM-0304 | Rendering Mode | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0350 | ODM-0305 | URL Box Contents | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0351 | ODM-0308 | Enable old preview url style | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0352 | ODM-0309 | Set website domain to app mapping | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0353 | ODM-0310 | Skip ad blocker scriptlets in Cloudflare challenge frames | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0354 | ODM-0311 | Enable WebView debugging | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0355 | ODM-0371 | Manage whitelist | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0356 | ODM-0373 | Disable default hosts file | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0357 | ODM-0374 | Download and rebuild hosts | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0358 | ODM-0375 | Auto download and rebuild hosts every %s days | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0359 | ODM-0376 | Help | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0360 | ODM-0377 | Add | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0361 | ODM-0378 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0362 | ODM-0379 | Delete all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0363 | ODM-0380 | Import from text file | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0364 | ODM-0381 | Export to a text file | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0365 | ODM-0385 | Exit Browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0366 | ODM-0388 | Add domain to whitelist | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0367 | ODM-0389 | Remove domain from whitelist | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0368 | ODM-0400 | Return to 1DM+ | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0369 | ODM-0408 | Copy link | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0370 | ODM-0409 | Add to Homescreen | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0371 | ODM-0411 | Force context menu (long press) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0372 | ODM-0414 | Hosts & filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0373 | ODM-0416 | Settings | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0374 | ODM-0418 | Read webpage aloud | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0375 | ODM-0424 | Open in App | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0376 | ODM-0425 | Block Images | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0377 | ODM-0426 | Ask before opening new tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0378 | ODM-0427 | Save open tabs and restore on next launch | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0379 | ODM-0430 | Share link to browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0380 | ODM-0433 | Copy all tab links | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0381 | ODM-0455 | Browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0382 | ODM-0494 | Manage open tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0383 | ODM-0531 | Warning | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0384 | ODM-0532 | Add filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0385 | ODM-0533 | Edit filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0386 | ODM-0534 | Edit filters (combined mode) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0387 | ODM-0535 | Delete filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0388 | ODM-0536 | Copy filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0389 | ODM-0537 | Share filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0390 | ODM-0538 | Save filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0391 | ODM-0539 | Save filters (As high priority) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0392 | ODM-0540 | Details | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0393 | ODM-0541 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0394 | ODM-0542 | Help | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0395 | ODM-0544 | Filter settings | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0396 | ODM-0545 | Update filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0397 | ODM-0546 | Force update filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0398 | ODM-0548 | Manage hosts whitelist | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0399 | ODM-0549 | Manage disabled filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0400 | ODM-0550 | Manage hide elements | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0401 | ODM-0551 | Delete filter cache | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0402 | ODM-0552 | Reset Adblocker to default | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0403 | ODM-0553 | Watch Tutorial | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0404 | ODM-0554 | Update | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0405 | ODM-0555 | Force update | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0406 | ODM-0556 | Edit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0407 | ODM-0557 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0408 | ODM-0558 | Copy link | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0409 | ODM-0560 | View source file | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0410 | ODM-0561 | Delete filter cache | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0411 | ODM-0562 | Details | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0412 | ODM-0563 | View | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0413 | ODM-0565 | View in browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0414 | ODM-0566 | View live page | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0415 | ODM-0567 | Edit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0416 | ODM-0568 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0417 | ODM-0571 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0418 | ODM-0572 | Sort | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0419 | ODM-0573 | Sort: Date desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0420 | ODM-0574 | Sort: Date asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0421 | ODM-0575 | Sort: Name desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0422 | ODM-0576 | Sort: Name asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0423 | ODM-0577 | Filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0424 | ODM-0578 | Limit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0425 | ODM-0579 | Select all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0426 | ODM-0581 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0427 | ODM-0582 | Open in new tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0428 | ODM-0584 | Open in incognito tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0429 | ODM-0585 | Copy link | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0430 | ODM-0586 | Clear History | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0431 | ODM-0612 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0432 | ODM-0613 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0433 | ODM-0614 | Edit filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0434 | ODM-0615 | Import | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0435 | ODM-0616 | Export | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0436 | ODM-0617 | Open in new tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0437 | ODM-0619 | Open in incognito tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0438 | ODM-0620 | Copy link | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0439 | ODM-0622 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0440 | ODM-0623 | View | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0441 | ODM-0624 | Edit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0442 | ODM-0626 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0443 | ODM-0627 | Edit | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0444 | ODM-0628 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0445 | ODM-0629 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0446 | ODM-0630 | Edit filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0447 | ODM-0631 | Delete filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0448 | ODM-0637 | Copy | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0449 | ODM-0639 | Details | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0450 | ODM-0640 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0451 | ODM-0641 | Status | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0452 | ODM-0642 | Status filter: All | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0453 | ODM-0643 | Status filter: Blocked | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0454 | ODM-0644 | Status filter: Redirected | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0455 | ODM-0645 | Status filter: Allowed | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0456 | ODM-0646 | Status filter: Whitelisted | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0457 | ODM-0647 | Status filter: Cosmetic filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0458 | ODM-0648 | Status filter: First party | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0459 | ODM-0649 | Status filter: Third party | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0460 | ODM-0651 | Type filter: All | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0461 | ODM-0652 | Type filter: Webpage | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0462 | ODM-0653 | Type filter: IFrame | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0463 | ODM-0654 | Type filter: Popup | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0464 | ODM-0655 | Type filter: New Tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0465 | ODM-0656 | Type filter: Download | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0466 | ODM-0657 | Type filter: Load url | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0467 | ODM-0658 | Type filter: JS | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0468 | ODM-0659 | Type filter: CSS | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0469 | ODM-0660 | Type filter: Image | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0470 | ODM-0661 | Type filter: Audio | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0471 | ODM-0662 | Type filter: Video | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0472 | ODM-0663 | Type filter: Font | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0473 | ODM-0664 | Type filter: Ajax | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0474 | ODM-0665 | Type filter: WebSocket | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0475 | ODM-0666 | Type filter: unknown | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0476 | ODM-0668 | Disable the blocking filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0477 | ODM-0669 | Disable the whitelisting filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0478 | ODM-0670 | Allow this resource | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0479 | ODM-0671 | Allow this popup | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0480 | ODM-0672 | Allow this new tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0481 | ODM-0673 | Allow this download | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0482 | ODM-0674 | Allow this load url request | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0483 | ODM-0675 | Block resource domain | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0484 | ODM-0676 | Block resource url | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0485 | ODM-0677 | Block resource using filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0486 | ODM-0678 | Block popup using filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0487 | ODM-0679 | Block new tab using filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0488 | ODM-0680 | Block download using filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0489 | ODM-0681 | Block load url request using filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0490 | ODM-0682 | Open in new tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0491 | ODM-0683 | Open in incognito tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0492 | ODM-0684 | Open link in download editor | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0493 | ODM-0685 | Copy link | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0494 | ODM-0687 | Details | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0495 | ODM-0698 | Select all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0496 | ODM-0699 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0497 | ODM-0701 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0498 | ODM-0702 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0499 | ODM-0703 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0500 | ODM-0704 | Save | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0501 | ODM-0705 | Text size | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0502 | ODM-0706 | Word wrap | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0503 | ODM-0725 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0504 | ODM-0726 | Help | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0505 | ODM-0727 | Sort | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0506 | ODM-0728 | Sort: Domain name asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0507 | ODM-0729 | Sort: Domain name desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0508 | ODM-0730 | Sort: Mapping asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0509 | ODM-0731 | Sort: Mapping desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0510 | ODM-0732 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0511 | ODM-0733 | Import | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0512 | ODM-0734 | Export | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0513 | ODM-0735 | Export all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0514 | ODM-0736 | Reset | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0515 | ODM-0737 | View | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0516 | ODM-0738 | Export | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0517 | ODM-0739 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0518 | ODM-0741 | Copy source url | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0519 | ODM-0742 | Check for updates | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0520 | ODM-0743 | Manage permissions | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0521 | ODM-0744 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0522 | ODM-0745 | Help | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0523 | ODM-0746 | Sort | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0524 | ODM-0747 | Sort: Name asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0525 | ODM-0748 | Sort: Name desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0526 | ODM-0749 | Sort: Date added asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0527 | ODM-0750 | Sort: Date added desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0528 | ODM-0751 | Sort: Date updated asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0529 | ODM-0752 | Sort: Date updated desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0530 | ODM-0753 | Sort: Execution count asc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0531 | ODM-0754 | Sort: Execution count desc | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0532 | ODM-0755 | Enable all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0533 | ODM-0756 | Disable all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0534 | ODM-0757 | Check for updates automatically | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0535 | ODM-0758 | Import | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0536 | ODM-0759 | Export | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0537 | ODM-0760 | Export all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0538 | ODM-0761 | Delete | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0539 | ODM-0762 | Delete all | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0540 | ODM-0770 | Search | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0541 | ODM-0772 | Invert color | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0542 | ODM-0773 | Text size | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0543 | ODM-0775 | Reset text color & size | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0544 | ODM-0776 | Save | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0545 | ODM-1048 | Enable cosmetic filters to hide html elements | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0546 | ODM-1049 | Enable generic cosmetic filters (Note: it may add some delay in initial page req | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0547 | ODM-1050 | Save raw filter lines while building the filter engine so they can be viewed in  | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0548 | ODM-1052 | Number of parts used for filter download | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0549 | ODM-1053 | Enable iframe url caching so they can be matched & blocked (Note: it may add som | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0550 | ODM-1054 | Filter name (optional) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0551 | ODM-1055 | Trusted filter source | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0552 | ODM-1056 | Details | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0562 ( |
| F-BRW-0553 | ODM-1057 | Create filter | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0554 | ODM-1058 | Manual filters | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0555 | ODM-1059 | Manage disabled filters | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0549 ( |
| F-BRW-0556 | ODM-1060 | Adblock whitelist | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0557 | ODM-1061 | Hosts management | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0558 | ODM-1062 | Page Resources | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0559 | ODM-1063 | Adblock filters are outdated. Do you want to update them? | B2 Built-in browser | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0560 | ODM-1064 | This page wants to add a filter list | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0561 | ODM-1065 | Disable Adblocker on this website | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0562 | ODM-1066 | Fix Adblocker issues | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0563 | ODM-1067 | Default filter lists (built-in subscriptions) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0564 | ODM-1068 | Scriptlet / redirect resources (uBlock-style) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0565 | ODM-1069 | Block normally | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0566 | ODM-1083 | Reset Password Manager? | B2 Built-in browser | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0567 | ODM-1086 | Install from url | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0568 | ODM-1087 | Userscript sources | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0569 | ODM-1089 | Manage permissions | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0743 ( |
| F-BRW-0570 | ODM-1090 | Allow connection? | B2 Built-in browser | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0571 | ODM-1091 | This script uses GM_cookie, so it can steal your cookies. Only use it if you tru | B2 Built-in browser | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0572 | ODM-1092 | Check for updates automatically | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0757 ( |
| F-BRW-0573 | ODM-1093 | Allow download without confirmation | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0574 | ODM-1096 | GM_* API surface | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0575 | ODM-1097 | Subresource integrity for @require/@resource | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0576 | ODM-1124 | Shortcut tiles | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0577 | ODM-1131 | Never offer or auto-translate these languages | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0578 | ODM-1139 | Clone Tab | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO B-0173 (D- |
| F-BRW-0579 | ODM-1141 | Filter | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0577 ( |
| F-BRW-0580 | ODM-1142 | Limit | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0578 ( |
| F-BRW-0581 | ODM-1143 | Allow duplicate urls in Browsing History | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0582 | ODM-1146 | Select/Reorder shortcut items | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0583 | ODM-1148 | Hand button to reach the top of the screen | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0584 | ODM-1150 | Use browser setting | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0585 | ODM-1151 | Domain to app mapping | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0586 | ODM-1159 | Url stack | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0587 | ODM-1160 | Load all lazy tabs | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0588 | ODM-1161 | CPU: %s RAM: %s Open Tabs: %s | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0589 | ODM-1162 | Max Tabs Reached | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0590 | ODM-1164 | %s would like to use your %s | B2 Built-in browser | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0591 | ODM-1166 | Set as default browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0592 | ODM-1171 | Rendering Mode | B2 Built-in browser | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0304 ( |
| F-BRW-0593 | ODM-1172 | Text encoding list | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0594 | ODM-1173 | Stop video auto play in browser | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0595 | ODM-1174 | Close current tab after opening new tab | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0596 | ODM-1175 | Capture anchor & image long press event | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0597 | ODM-1176 | Try to fix the keyboard fluctuation when browser menu is opened while keyboard i | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0598 | ODM-1177 | Show tabs in navigation drawer | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0599 | ODM-1178 | Set maximum number of lines for target url shown in the popup/new tab warning di | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0600 | ODM-1365 | Lightning browser base (acr.browser.lightning) | B2 Built-in browser | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0601 | TDM-0086 | Enable Fullscreen for videos | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0602 | TDM-0226 | Fullscreen video in browser | B2 Built-in browser | T1 | D / Low | IN SCOPE |
| F-BRW-0603 | TDM-0227 | System WebView update prompt | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0604 | B-0230 | uBO-syntax scriptlets, redirect resources and user rules | B2 Built-in browser | T3 | D / Low | IN SCOPE |
| F-BRW-0605 | B-0441 | Overwrite existing files | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0606 | B-0443 | Crawl depth levels | B4 Site and content capture | T1 | D / Low | IN SCOPE |
| F-BRW-0607 | B-0449 | File-type filters | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0608 | B-0452 | Size and path filters | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0609 | B-0454 | Grabber main window | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0610 | B-0457 | Thumbnail view for grabbed pictures | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0611 | B-0461 | Grabber retry limit | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0612 | B-0470 | Save page offline | B4 Site and content capture | T1 | D / Low | IN SCOPE |
| F-BRW-0613 | B-0478 | Page to PDF | B4 Site and content capture | T1 | E / Low | IN SCOPE |
| F-BRW-0614 | B-0480 | Reader-mode text extraction | B4 Site and content capture | T1 | D / Low | IN SCOPE |
| F-BRW-0615 | ODM-0516 | Create ... account | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0616 | ODM-0600 | Search | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0617 | ODM-0601 | Filter | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0618 | ODM-0602 | Sort | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0619 | ODM-0603 | Sort: Size desc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0620 | ODM-0604 | Sort: Size asc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0621 | ODM-0605 | Sort: Detected asc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0622 | ODM-0606 | Sort: Detected desc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0623 | ODM-0607 | Sort: Name desc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0624 | ODM-0608 | Sort: Name asc | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0625 | ODM-0609 | Sort: File type | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0626 | ODM-0610 | Set number of threads | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0627 | ODM-0962 | Recurse into pages which are from same domain only | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0628 | ODM-0963 | Select file types to grab | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0629 | ODM-0965 | Select tabs to grab | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0630 | ODM-0966 | Export all page links | B4 Site and content capture | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-BRW-0631 | ODM-0967 | Grabber is already running. Please cancel it or let it finish | B4 Site and content capture | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-BRW-0632 | B-0431 | Site grabber / spider | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0633 | B-0432 | Four-step grabber wizard | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0634 | B-0433 | Project templates | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0635 | B-0434 | Start page and protocol | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0636 | B-0435 | Site login for crawling | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0637 | B-0436 | Logout page exclusion | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0638 | B-0437 | Named saved projects | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0639 | B-0438 | Save by category or to a single folder | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0640 | B-0439 | Keep relative sub-folders | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0641 | B-0440 | Convert links for offline browsing | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0642 | B-0442 | Add checked files to the main list | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0643 | B-0444 | Ignore popup windows | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0644 | B-0445 | Do not explore parent directories | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0645 | B-0446 | Explore all sites within the main domain | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0646 | B-0447 | JavaScript processing while crawling | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0647 | B-0448 | Page include / exclude filters | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0648 | B-0450 | Search files on this site only | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0649 | B-0451 | Hide duplicates found in different locations | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0650 | B-0453 | Auto-download all matches | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0651 | B-0455 | Grabber item actions | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0652 | B-0456 | Grabber statistics window | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0653 | B-0458 | Grabber concurrency settings | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0654 | B-0459 | Link text used as description | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0655 | B-0460 | Look up files in browser cache | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0656 | B-0462 | Back navigation in the wizard | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0657 | B-0463 | Scheduled grabber projects | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0658 | B-0466 | Mirror update / timestamping | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0659 | B-0468 | Site Explorer / FTP browser | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0660 | B-0469 | Integrated offline reader | B4 Site and content capture | T2 | E / Low | IN SCOPE |
| F-BRW-0661 | R-0001 | Recursive retrieval with depth limit | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0662 | R-0002 | Mirror preset (recursion + timestamping + infinite depth) | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0663 | R-0003 | Convert links for offline viewing and fetch page requisites | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0664 | R-0004 | Crawl scope controls: no-parent, directory include/exclude, host spanning with d | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0665 | R-0005 | Accept / reject lists by suffix, wildcard and full-URL regex | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0666 | R-0006 | Spider mode: check that links exist without saving | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0667 | R-0007 | Polite crawl pacing: fixed wait and random wait | B4 Site and content capture | T2 | D / Low | IN SCOPE |
| F-BRW-0668 | B-0464 | Crawl limits and robots.txt | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0669 | B-0465 | Page requisites | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0670 | B-0467 | Pre-fetch and delete | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0671 | B-0471 | Single-file HTML page | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0672 | B-0472 | Auto-save pages | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0673 | B-0473 | Annotate before saving | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0674 | B-0474 | Self-extracting ZIP page | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0675 | B-0475 | Proof of existence and cloud upload of saved pages | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0676 | B-0476 | MHTML web archive | B4 Site and content capture | T3 | F / Low | IN SCOPE |
| F-BRW-0677 | B-0477 | WARC capture | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0678 | B-0479 | Full-page screenshot | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0679 | B-0481 | Multi-format snapshot bundle | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-BRW-0680 | B-0493 | Git / code repository capture | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0681 | B-0494 | Proxy-based capture of other devices | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0682 | X-0023 | Content catalogue with size variants | B4 Site and content capture | T3 | E / Low | IN SCOPE |
| F-BRW-0683 | FDM-0135 | POST / form-submit capture for downloads | B1 Link capture and adding d | T1 | D / Medium | IN SCOPE |
| F-BRW-0684 | FDM-0126 | 'Back to FDM' menu item | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0685 | TDM-0209 | Address bar with URL autocomplete and search | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0686 | TDM-0220 | Block Domain / Block Link / Block Image from page | B2 Built-in browser | T1 | D / Medium | IN SCOPE |
| F-BRW-0687 | TDM-0041 | Image Preview for URL Link | B4 Site and content capture | T1 | D / Medium | IN SCOPE |
| F-BRW-0688 | TDM-0205 | Grabber limit and error notices | B4 Site and content capture | T1 | D / Medium | IN SCOPE |
| F-BRW-0689 | B-0027 | Cross-edition link hand-off | B1 Link capture and adding d | T1 | F / Low | IN SCOPE |
| F-BRW-0690 | S-0006 | Browser mixed-content compatibility mode | B2 Built-in browser | T1 | A / Medium | IN SCOPE |
| F-BRW-0691 | S-0009 | Recognise share codes / links in the clipboard locally before any upload | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |
| F-BRW-0692 | S-0019 | Extension ↔ app version handshake with warning badge | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0693 | S-0020 | Browser keyboard shortcut to grab all links on the page | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0694 | S-0030 | First-launch consent before registering URL-scheme / desktop integration | B1 Link capture and adding d | T2 | A / Medium | IN SCOPE |
| F-BRW-0695 | S-0033 | Start the download manager when the browser starts | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0696 | S-0034 | Per-browser integration switch that installs or removes the native-messaging hos | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0697 | S-0041 | Apply the most recent download settings to new downloads | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |
| F-BRW-0698 | S-0067 | Capture-rule regex tester | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0699 | S-0068 | Copy templates for captured items | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0700 | S-0069 | Hand-off to an external downloader with an argument template | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0701 | S-0072 | Captured-list grouping by time | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0702 | S-0073 | Captured-list auto-clear policy | B1 Link capture and adding d | T1 | C / Medium | IN SCOPE |
| F-BRW-0703 | S-0102 | Per-site certificate exception with fingerprint, reviewable and removable in Set | B2 Built-in browser | T1 | A / Medium | IN SCOPE |
| F-BRW-0704 | S-0104 | Browser-companion pairing with identity tiers (official / verified / unverified) | B1 Link capture and adding d | T2 | C / Medium | IN SCOPE |

### CFG

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-CFG-0001 | ADM-0305 | Settings > Scheduler: For downloading on schedule requires a running service of  | C5 Settings and profiles | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CFG-0002 | ADM-0407 | Settings > Data: successfully saved — successfully loaded — error saving — error | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0003 | C-0316 | Settings sections map | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0004 | C-0322 | Autostart after boot | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0005 | C-0323 | Resume unfinished downloads at launch | C5 Settings and profiles | T0 | C / Medium | IN SCOPE |
| F-CFG-0006 | C-0327 | Exit options | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0007 | C-0328 | Exit on completion | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0008 | C-0333 | Keep screen on | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0009 | C-0336 | Site Manager (per-site profiles) | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0010 | C-0338 | Per-domain part count | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0011 | C-0339 | Connection-type profiles | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0012 | C-0343 | Live limit change while downloading | C5 Settings and profiles | T0 | C / Low | IN SCOPE |
| F-CFG-0013 | C-0345 | Backup and restore of downloads and settings | C5 Settings and profiles | T0 | D / Low | IN SCOPE |
| F-CFG-0014 | C-0357 | Settings and profile export / import | C5 Settings and profiles | T0 | C / Medium | IN SCOPE |
| F-CFG-0015 | C-0358 | Reset / clear app data | C5 Settings and profiles | T0 | C / Medium | IN SCOPE |
| F-CFG-0016 | C-0359 | Help menu | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0017 | C-0361 | App info and policy page | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0018 | C-0363 | Auto-start downloads after adding | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0019 | C-0364 | Add new downloads to top or bottom | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0020 | C-0365 | Auto-stop service when inactive | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0021 | C-0366 | Android system backup | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0022 | C-0367 | In-settings tips and warnings | C5 Settings and profiles | T0 | D / Medium | IN SCOPE |
| F-CFG-0023 | C-0317 | Grouped settings tree | C5 Settings and profiles | T1 | F / Low | IN SCOPE |
| F-CFG-0024 | C-0318 | Settings search | C5 Settings and profiles | T1 | F / Low | IN SCOPE |
| F-CFG-0025 | C-0319 | Full engine-option editor | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0026 | C-0320 | Quick-options favourites | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0027 | C-0321 | UI update rate | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0028 | C-0325 | First-run tutorial | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0029 | C-0326 | Onboarding wizard with restore | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0030 | C-0329 | App behaviour after finish, pause, stop or error | C5 Settings and profiles | T1 | F / Low | IN SCOPE |
| F-CFG-0031 | C-0330 | Terminate app | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0032 | C-0331 | Press back again to exit | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0033 | C-0334 | Keep device awake (wake lock / Wi-Fi lock) | C5 Settings and profiles | T1 | A / Medium | IN SCOPE |
| F-CFG-0034 | C-0337 | Per-host rules with wildcards | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0035 | C-0340 | Profile switching by network or SSID | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0036 | C-0342 | Speed mode presets | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0037 | C-0344 | Speed limiter on/off switch | C5 Settings and profiles | T1 | C / High | IN SCOPE |
| F-CFG-0038 | C-0346 | Selective export / import of data | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0039 | C-0348 | Password-protected backup | C5 Settings and profiles | T1 | F / Low | IN SCOPE |
| F-CFG-0040 | C-0349 | Selective restore | C5 Settings and profiles | T1 | F / Low | IN SCOPE |
| F-CFG-0041 | C-0350 | Scheduled / automatic backups | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0042 | C-0351 | Backup Wi-Fi and retention rules | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0043 | C-0352 | Backup to clipboard | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0044 | C-0355 | Export / import download list as JSON | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0045 | C-0360 | In-app changelog, help pages and feedback | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0046 | C-0362 | Tell a Friend | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0047 | FDM-0028 | Quit warning listing operations that cannot be resumed | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0048 | FDM-0270 | 'Restart is required' link that restarts the app | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0049 | ODM-0001 | General Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0050 | ODM-0004 | Retry settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0051 | ODM-0005 | Proxy settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0052 | ODM-0009 | Browser settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0053 | ODM-0165 | General Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0054 | ODM-0166 | Media Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0055 | ODM-0167 | Bookmark Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0056 | ODM-0168 | Display Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0057 | ODM-0169 | Privacy Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0058 | ODM-0170 | Website permissions | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0059 | ODM-0173 | Accessibility Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0060 | ODM-0174 | Advanced Settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0061 | ODM-0570 | Reset configurations | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0062 | ODM-1035 | Run automatically | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0063 | ODM-1036 | Interval (hours) | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0064 | ODM-1037 | Backups to keep | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0065 | ODM-1041 | Delete Backups | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0066 | ODM-1042 | Last successful backup: %s | C5 Settings and profiles | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CFG-0067 | ODM-1043 | Save all settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0068 | ODM-1044 | Select providers to reset | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0069 | ODM-1046 | Backup file associations (.1dmbak, .idmbak, .1dmpw, .1dmus) | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0070 | ODM-1047 | Export settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0071 | ODM-1272 | Sync settings | C5 Settings and profiles | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0072 | ODM-1274 | Make sure you have exported the data if it needs to be imported later.Are you su | C5 Settings and profiles | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CFG-0073 | ODM-1341 | AppActionBackupService + WorkManager | C5 Settings and profiles | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-CFG-0074 | C-0324 | Launch countdown before auto-start | C5 Settings and profiles | T2 | C / High | IN SCOPE |
| F-CFG-0075 | C-0332 | Desktop window behaviour toggles | C5 Settings and profiles | T2 | A / Medium | IN SCOPE |
| F-CFG-0077 | C-0356 | Export / import lists in own format and from other managers | C5 Settings and profiles | T2 | D / Low | IN SCOPE |
| F-CFG-0078 | X-0007 | Help filtered by tag or keyword | C5 Settings and profiles | T2 | D / Low | IN SCOPE |
| F-CFG-0079 | ADM-0492 | About, help and purchase: https://advancedapp.kz/faq_en.htm — https://adm.dimonv | C6 Security and privacy | T0 | D / Medium | IN SCOPE |
| F-CFG-0080 | C-0389 | Privacy policy and data-safety declaration | C6 Security and privacy | T0 | D / Medium | IN SCOPE |
| F-CFG-0081 | C-0373 | Passcode-protected private mode | C6 Security and privacy | T1 | D / Low | DEFERRED (dedicated security research, § |
| F-CFG-0082 | C-0382 | Secure URL mode | C6 Security and privacy | T1 | F / Low | IN SCOPE |
| F-CFG-0083 | C-0383 | Incognito downloads | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-CFG-0084 | C-0384 | Disable previews | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-CFG-0085 | C-0387 | Usage-analytics toggle | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-CFG-0086 | C-0388 | Tracker-free build | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-CFG-0087 | ODM-0244 | Save form data | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0088 | ODM-0246 | Request 'Do Not Track' | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0089 | ODM-0247 | Remove Identifying Headers | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0090 | ODM-0297 | Enable Cookies | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CFG-0091 | ODM-1275 | Before viewing/downloading any file always keep copyright in your mind. Using a  | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CFG-0092 | ODM-1328 | Panic trigger (info.guardianproject.panic.action.TRIGGER) | C6 Security and privacy | T1 | F / Low | DEFERRED (dedicated security research, § |
| F-CFG-0094 | TDM-0074 | Enable Third Party Cookies | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-CFG-0095 | TDM-0083 | Cookie and tracking policy | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-CFG-0096 | C-0374 | Lock and hide downloads | C6 Security and privacy | T2 | F / Low | DEFERRED (dedicated security research, § |
| F-CFG-0097 | C-0386 | Clear add-URL history | C6 Security and privacy | T2 | F / Low | IN SCOPE |
| F-CFG-0098 | C-0390 | Trace cleaner and file shredder add-ons | C6 Security and privacy | T2 | F / Low | DEFERRED (dedicated security research, § |
| F-CFG-0099 | C-0400 | Mark-of-the-Web / quarantine flag | C6 Security and privacy | T2 | A / Medium | DEFERRED (dedicated security research, § |
| F-CFG-0100 | C-0401 | Dangerous file-type warning | C6 Security and privacy | T3 | F / Low | IN SCOPE |
| F-CFG-0101 | C-0402 | Private Space warning | C6 Security and privacy | T3 | F / Low | IN SCOPE |
| F-CFG-0102 | FLD-0057 | Keep running in background | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0103 | TDM-0064 | Action on Back Press | C5 Settings and profiles | T1 | D / Low | IN SCOPE |
| F-CFG-0104 | FDM-0183 | Validation of traffic settings | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0105 | FDM-0211 | Proxy validation | C5 Settings and profiles | T1 | D / Medium | IN SCOPE |
| F-CFG-0106 | TDM-0143 | No networks / mobile data notices | C5 Settings and profiles | T1 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CFG-0107 | S-0066 | Application instance name | C5 Settings and profiles | T3 | C / Medium | IN SCOPE |

### CLD

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-CLD-0001 | A-0506 | Intent API to add a download | A5 Cloud, hosters, debrid, r | T0 | D / Medium | IN SCOPE |
| F-CLD-0002 | A-0412 | Google Drive file and folder download | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0003 | A-0416 | Dropbox download | A5 Cloud, hosters, debrid, r | T3 | F / Low | IN SCOPE |
| F-CLD-0004 | A-0417 | MEGA public file and folder links | A5 Cloud, hosters, debrid, r | T1 | C / Medium | IN SCOPE |
| F-CLD-0005 | A-0418 | MEGA account, cloud drive and transfer quota | A5 Cloud, hosters, debrid, r | T3 | F / Low | IN SCOPE |
| F-CLD-0006 | A-0441 | Source extensions / add-ons for sites | A5 Cloud, hosters, debrid, r | T1 | A / Medium | IN SCOPE |
| F-CLD-0007 | A-0461 | aria2 remote client (JSON-RPC) | A5 Cloud, hosters, debrid, r | T1 | C / Medium | IN SCOPE |
| F-CLD-0008 | A-0462 | Multiple server profiles | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0009 | A-0463 | Remote connection methods | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0010 | A-0465 | Remote notification service | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0011 | A-0466 | DirectDownload from server to phone | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0012 | A-0468 | Transmission remote (RPC) | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0013 | A-0475 | Remote start on PC from Android app | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0014 | A-0478 | JSON-RPC / XML-RPC / WebSocket server | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0015 | A-0479 | RPC authentication and TLS | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0016 | A-0480 | RPC CORS and request-size limits | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0017 | A-0481 | RPC method set and notifications | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0018 | A-0482 | Caller-chosen download ID | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0019 | A-0483 | aria2-compatible RPC served by the app | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0020 | A-0484 | REST API with token | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0021 | A-0485 | MCP endpoint for AI agents | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-CLD-0022 | A-0487 | Torrent web UI and remote API served by the client | A5 Cloud, hosters, debrid, r | T1 | A / Medium | IN SCOPE |
| F-CLD-0023 | A-0488 | Compatibility with existing remotes | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0024 | A-0489 | Daemon / thin-client split | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0025 | FDM-0272 | Pair by scanning a QR code | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0026 | FDM-0273 | Automatically connect at start-up | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0027 | ODM-1038 | Wifi only | A5 Cloud, hosters, debrid, r | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CLD-0028 | A-0419 | MediaFire links | A5 Cloud, hosters, debrid, r | T2 | F / Low | IN SCOPE |
| F-CLD-0029 | A-0424 | Cloud drive tied to the downloader | A5 Cloud, hosters, debrid, r | T2 | E / Low | EXCLUDED — EXCLUDED (non-goal) |
| F-CLD-0030 | A-0425 | Offline (cloud) download | A5 Cloud, hosters, debrid, r | T2 | E / Low | EXCLUDED — EXCLUDED (non-goal) |
| F-CLD-0031 | A-0426 | High-speed member channel | A5 Cloud, hosters, debrid, r | T2 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-CLD-0032 | A-0427 | Membership tiers unlocking speed and removing ads | A5 Cloud, hosters, debrid, r | T2 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-CLD-0033 | A-0440 | Hoster and decrypter plugin ecosystem | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0034 | A-0442 | Free-hoster handling | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0035 | A-0443 | Premium / multi-hoster account manager | A5 Cloud, hosters, debrid, r | T2 | C / Medium | IN SCOPE |
| F-CLD-0036 | A-0444 | Account usage rules | A5 Cloud, hosters, debrid, r | T2 | F / Low | IN SCOPE |
| F-CLD-0037 | A-0445 | Per-plugin settings | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0038 | A-0448 | One-click hosting downloads with stored credentials | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0039 | A-0449 | Container files (DLC / CCF / RSDF and others) | A5 Cloud, hosters, debrid, r | T2 | D / Medium | IN SCOPE |
| F-CLD-0040 | A-0450 | Click'n'Load 2 listener | A5 Cloud, hosters, debrid, r | T2 | C / Medium | IN SCOPE |
| F-CLD-0041 | A-0455 | Built-in captcha OCR | A5 Cloud, hosters, debrid, r | T2 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0042 | A-0456 | Captcha dialogs | A5 Cloud, hosters, debrid, r | T2 | C / Medium | IN SCOPE |
| F-CLD-0043 | A-0457 | Browser-based captcha solver | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0044 | A-0458 | Paid captcha-solver services | A5 Cloud, hosters, debrid, r | T2 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0045 | A-0459 | Remote captcha solving / relay | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0046 | A-0460 | Captcha quality rules and skip logic | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0047 | A-0470 | MyJDownloader remote | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0048 | A-0471 | MyJDownloader direct connection modes | A5 Cloud, hosters, debrid, r | T2 | C / High | IN SCOPE |
| F-CLD-0049 | A-0472 | Remote extraction and account management | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0050 | A-0476 | Remote download to NAS / router / PC | A5 Cloud, hosters, debrid, r | T2 | E / Low | IN SCOPE |
| F-CLD-0051 | A-0477 | Hand-off of torrents to another client | A5 Cloud, hosters, debrid, r | T2 | E / Low | IN SCOPE |
| F-CLD-0052 | A-0486 | Self-hosted web UI / headless server | A5 Cloud, hosters, debrid, r | T2 | A / Medium | IN SCOPE |
| F-CLD-0053 | A-0490 | Web front-end for a download daemon | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0054 | A-0491 | Local deprecated API port | A5 Cloud, hosters, debrid, r | T2 | C / High | IN SCOPE |
| F-CLD-0055 | A-0492 | Remote control by chat (IRC / XMPP) | A5 Cloud, hosters, debrid, r | T2 | E / Low | IN SCOPE |
| F-CLD-0056 | A-0493 | Command-line switches | A5 Cloud, hosters, debrid, r | T2 | A / Medium | IN SCOPE |
| F-CLD-0057 | A-0494 | Headless CLI download | A5 Cloud, hosters, debrid, r | T2 | A / Medium | IN SCOPE |
| F-CLD-0058 | A-0495 | Daemon and config-file options | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-CLD-0059 | A-0496 | COM / SDK API for third-party programs | A5 Cloud, hosters, debrid, r | T2 | F / Low | IN SCOPE |
| F-CLD-0060 | A-0413 | Google Workspace document export | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0061 | A-0414 | Drive public links, abuse flag and quota handling | A5 Cloud, hosters, debrid, r | T3 | E / Low | IN SCOPE |
| F-CLD-0062 | A-0415 | OneDrive / SharePoint download | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0063 | A-0420 | pCloud | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0064 | A-0421 | Telegram file downloads | A5 Cloud, hosters, debrid, r | T3 | E / Low | IN SCOPE |
| F-CLD-0065 | A-0423 | OAuth client patterns | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0066 | A-0428 | Real-Debrid: unrestrict hoster links | A5 Cloud, hosters, debrid, r | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0067 | A-0429 | Real-Debrid: cloud torrents | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0068 | A-0430 | Debrid streaming / transcode links | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0069 | A-0431 | AllDebrid: link unlock and magnets | A5 Cloud, hosters, debrid, r | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0070 | A-0432 | Device-friendly debrid authentication | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0071 | A-0433 | New-location login verification | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0072 | A-0434 | Premiumize: transfers and direct download | A5 Cloud, hosters, debrid, r | T3 | D / Low | UMBRELLA HEADER — split into S-0096, S-0 |
| F-CLD-0073 | A-0435 | Cache check (instant availability) | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0074 | A-0436 | TorBox: torrents, Usenet and web downloads | A5 Cloud, hosters, debrid, r | T3 | D / Low | UMBRELLA HEADER — split into S-0098, S-0 |
| F-CLD-0075 | A-0437 | Push finished downloads to other clouds | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0076 | A-0438 | Supported-host detection | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0077 | A-0439 | Link container decryption via provider | A5 Cloud, hosters, debrid, r | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0078 | A-0467 | qBittorrent remote (WebAPI v2) | A5 Cloud, hosters, debrid, r | T3 | A / Medium | IN SCOPE |
| F-CLD-0079 | A-0469 | Synology Download Station remote | A5 Cloud, hosters, debrid, r | T3 | E / Low | IN SCOPE |
| F-CLD-0080 | A-0473 | Deluge remote | A5 Cloud, hosters, debrid, r | T3 | E / Low | IN SCOPE |
| F-CLD-0081 | A-0474 | NZBGet / SABnzbd remote | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0082 | B-0724 | Pause media capture during site checks | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE |
| F-CLD-0083 | B-0734 | Broken-link detection and recovery | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE |
| F-CLD-0084 | ODM-0695 | Update | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CLD-0085 | ODM-0696 | Delete | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CLD-0086 | ODM-0697 | Delete all | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CLD-0087 | ODM-0880 | Use the password for all subdomains (Note: use this option carefully since it'll | B7 Hoster/account and captch | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-CLD-0088 | ODM-1026 | Sign In | B7 Hoster/account and captch | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-CLD-0089 | B-0690 | Silent plugin updates | B7 Hoster/account and captch | T2 | C / High | IN SCOPE |
| F-CLD-0090 | B-0691 | Plugin blacklist | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0091 | B-0695 | Hoster-unavailable retry waits | B7 Hoster/account and captch | T2 | C / High | IN SCOPE |
| F-CLD-0092 | B-0697 | Capture rules and guides for file-hosting sites | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0093 | B-0699 | File-hosting site downloads on a NAS service | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0094 | B-0700 | Generic XFileSharing and Cloudflare handlers | B7 Hoster/account and captch | T2 | E / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0095 | B-0702 | Premium on/off toggle and account refresh | B7 Hoster/account and captch | T2 | C / Medium | IN SCOPE |
| F-CLD-0096 | B-0703 | Account temp-disable timeouts | B7 Hoster/account and captch | T2 | C / Medium | IN SCOPE |
| F-CLD-0097 | B-0706 | Download password for protected hoster files | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0099 | B-0708 | Vendor membership tiers | B7 Hoster/account and captch | T2 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-CLD-0100 | B-0709 | Debrid link unlock | B7 Hoster/account and captch | T2 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0101 | B-0718 | Browser / WebView captcha solver | B7 Hoster/account and captch | T2 | F / Low | IN SCOPE |
| F-CLD-0102 | B-0722 | Silent mode for captcha dialogs | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0103 | B-0723 | Interactive captcha handlers | B7 Hoster/account and captch | T2 | E / Low | IN SCOPE |
| F-CLD-0104 | B-0731 | Bulk online-status check | B7 Hoster/account and captch | T2 | D / Low | IN SCOPE |
| F-CLD-0105 | B-0732 | Colour-coded link checker | B7 Hoster/account and captch | T2 | F / Low | IN SCOPE |
| F-CLD-0106 | X-0011 | Plugin update manager addon | B7 Hoster/account and captch | T2 | E / Low | IN SCOPE |
| F-CLD-0107 | B-0710 | Delayed-link polling and redirector extraction | B7 Hoster/account and captch | T3 | D / Low | IN SCOPE |
| F-CLD-0108 | R-0065 | arXiv API search and PDF fetch with pacing | NEW: Research, education and | T3 | D / Medium | IN SCOPE |
| F-CLD-0109 | R-0066 | Zenodo records API with rate-limit handling and MD5 checksums | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0110 | R-0068 | Zenodo OAI-PMH endpoint with DCAT distribution links | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0111 | R-0070 | Legal open-access copy lookup by DOI (Unpaywall API) | NEW: Research, education and | T3 | E / Low | IN SCOPE |
| F-CLD-0112 | R-0071 | Hugging Face Hub repository download with file patterns, revision pinning and dr | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0113 | R-0073 | Kaggle API dataset and competition download with token | NEW: Research, education and | T3 | F / Low | IN SCOPE |
| F-CLD-0114 | R-0074 | GitHub Releases API: list assets, direct asset download, published SHA-256 diges | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0115 | R-0075 | PyPI JSON API file list with digests and yanked flag | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0116 | R-0076 | Internet Archive item metadata API with per-file checksums | NEW: Research, education and | T3 | D / Low | IN SCOPE |
| F-CLD-0117 | R-0077 | Internet Archive download by item and file name with alternative servers | NEW: Research, education and | T3 | E / Low | IN SCOPE |
| F-CLD-0118 | R-0067 | OAI-PMH harvesting of repository metadata | NEW: Research, education and | T4 | D / Low | IN SCOPE |
| F-CLD-0119 | R-0069 | DOI resolution with content negotiation for metadata | NEW: Research, education and | T4 | D / Low | IN SCOPE |
| F-CLD-0120 | R-0072 | Chunk-deduplicated transfer (Xet storage) for model and dataset files | NEW: Research, education and | T4 | D / Low | IN SCOPE |
| F-CLD-0121 | R-0078 | OPDS 1.2 catalogue client with acquisition-type filtering | NEW: Research, education and | T1 | D / Low | IN SCOPE |
| F-CLD-0122 | R-0079 | Course-material download from learning platforms through their official interfac | NEW: Research, education and | T4 | F / Low | IN SCOPE |
| F-CLD-0123 | R-0080 | Open-data portal client (dataset search and resource download) | NEW: Research, education and | T4 | F / Low | IN SCOPE |
| F-CLD-0124 | R-0081 | Forum thread attachment harvest through official forum APIs | NEW: Research, education and | T4 | F / Low | IN SCOPE |
| F-CLD-0125 | FDM-0276 | Local-only actions hidden during a remote session | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0126 | TTL-0056 | UPnP for web interface port | A5 Cloud, hosters, debrid, r | T1 | D / Medium | IN SCOPE |
| F-CLD-0127 | A-0447 | Only-premium mode | A5 Cloud, hosters, debrid, r | T2 | E / Low | IN SCOPE |
| F-CLD-0128 | S-0010 | Cloud playback of stored videos (speed, HD) without downloading | A5 Cloud, hosters, debrid, r | T1 | A / Medium | EXCLUDED — EXCLUDED (non-goal) |
| F-CLD-0129 | S-0013 | Phone album auto-backup to cloud, Wi-Fi only by default | A5 Cloud, hosters, debrid, r | T4 | A / Medium | EXCLUDED — EXCLUDED (non-goal) |
| F-CLD-0130 | S-0022 | Remote-access secret generator (random token from a cryptographic source, masked | A5 Cloud, hosters, debrid, r | T2 | C / Medium | IN SCOPE |
| F-CLD-0131 | S-0061 | WebUI hardening options | A5 Cloud, hosters, debrid, r | T2 | A / Medium | IN SCOPE |
| F-CLD-0132 | S-0062 | Login-failure ban and session timeout | A5 Cloud, hosters, debrid, r | T2 | A / Medium | IN SCOPE |
| F-CLD-0133 | S-0063 | Local-subnet authentication bypass | A5 Cloud, hosters, debrid, r | T3 | A / Medium | IN SCOPE |
| F-CLD-0134 | S-0064 | Alternative WebUI | A5 Cloud, hosters, debrid, r | T3 | A / Medium | IN SCOPE |
| F-CLD-0135 | S-0065 | Dynamic DNS update | A5 Cloud, hosters, debrid, r | T3 | A / Medium | IN SCOPE |
| F-CLD-0136 | S-0070 | Send captured items to a user HTTP endpoint | A5 Cloud, hosters, debrid, r | T1 | C / Medium | IN SCOPE |
| F-CLD-0137 | S-0071 | Publish captured items over MQTT | A5 Cloud, hosters, debrid, r | T3 | C / Medium | IN SCOPE |
| F-CLD-0138 | S-0096 | Premiumize: cloud transfers (create from URI or file, list, retry, delete, folde | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0139 | S-0097 | Premiumize: direct download of hoster links (directdl) | A5 Cloud, hosters, debrid, r | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-CLD-0140 | S-0098 | TorBox: torrent and Usenet downloads (requestdl, async create, queued over-limit | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-CLD-0141 | S-0099 | TorBox: web downloads of hoster links | A5 Cloud, hosters, debrid, r | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |

### DOC

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-DOC-0001 | B-0488 | Manga chapter download | B4 Site and content capture | T1 | D / Low | IN SCOPE |
| F-DOC-0002 | B-0489 | Comic archive output (CBZ / ZIP) | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-DOC-0003 | B-0490 | Web serial to e-book with incremental update | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-DOC-0004 | B-0491 | News / recipe-based e-book builder | B4 Site and content capture | T3 | F / Low | IN SCOPE |

### ENG

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-ENG-0001 | A-0001 | Multi-part segmented download | A1 Download engine | T0 | A / Medium | IN SCOPE |
| F-ENG-0002 | A-0002 | Global maximum parts/threads setting | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0003 | A-0003 | Per-download thread count | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0004 | A-0006 | Minimum segment size guard | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0005 | A-0012 | Part assembly (merge) at completion | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0006 | A-0016 | Smart download toggle | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0007 | A-0018 | Mobile-network accelerator (2G/3G/4G) | A1 Download engine | T0 | D / Low | NOT A FEATURE — NOT A FEATURE (claim or  |
| F-ENG-0008 | A-0019 | Social-network / file-host accelerator claim | A1 Download engine | T0 | E / Low | NOT A FEATURE — NOT A FEATURE (claim or  |
| F-ENG-0009 | A-0026 | Per-server connection exceptions table | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0010 | A-0027 | Per-host rule set (threads, speed, credentials, UA) | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0011 | A-0028 | Per-download "Downloading" options in Editor | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0012 | A-0035 | Fetch size and name before start | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0013 | A-0039 | Large-file support (over 2 GB / 4 GB) | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0014 | A-0040 | Background downloading service | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0015 | A-0046 | Pause / resume / restart | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0016 | A-0047 | Auto-resume after errors or connection loss | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0017 | A-0064 | Automatic retry on failure | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0018 | A-0065 | Maximum retries setting | A1 Download engine | T0 | C / Medium | IN SCOPE |
| F-ENG-0019 | A-0075 | "Too many errors" stop condition | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0020 | A-0085 | Pre-allocation ("create empty file") | A1 Download engine | T0 | A / Medium | IN SCOPE |
| F-ENG-0021 | A-0091 | FAT32 4 GB limit error | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0022 | A-0093 | Checksum option in Editor | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0023 | A-0094 | Hash of finished file (MD5 / SHA-1 / SHA-256) | A1 Download engine | T0 | A / Medium | IN SCOPE |
| F-ENG-0024 | A-0095 | Expected-hash verification per download | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0025 | A-0112 | Global speed limit, changeable live | A1 Download engine | T0 | C / High | IN SCOPE |
| F-ENG-0026 | A-0114 | Per-download speed limit | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0027 | A-0129 | Auto-cancel large downloads | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0028 | A-0134 | Redirect handling (incl. 307/308) | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0029 | A-0136 | Duplicate link policy | A1 Download engine | T0 | C / Medium | IN SCOPE |
| F-ENG-0030 | A-0142 | Refresh download address through the browser | A1 Download engine | T0 | D / Low | IN SCOPE |
| F-ENG-0031 | A-0143 | Manual URL replacement on an existing download | A1 Download engine | T0 | C / Medium | IN SCOPE |
| F-ENG-0032 | A-0148 | File-exists conflict policy | A1 Download engine | T0 | C / High | IN SCOPE |
| F-ENG-0033 | ADM-0196 | Settings > Downloading: Multi-Threading | A1 Download engine | T0 | D / Medium | IN SCOPE |
| F-ENG-0034 | A-0004 | Dynamic file segmentation | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0035 | A-0007 | Total split count per file (--split) | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0036 | A-0008 | Piece length boundary for HTTP/FTP | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0037 | A-0009 | Segment selection algorithm | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0038 | A-0010 | Sequential (in-order) download for preview | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0039 | A-0011 | Direct-to-final-file writing (no merge step) | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0040 | A-0013 | Merge parts on phone storage / force phone storage | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0041 | A-0015 | Advanced download method (extra queued parts) | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0042 | A-0017 | Turbo mode | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0043 | A-0021 | Adaptive segmentation from probe and bandwidth | A1 Download engine | T1 | E / Low | IN SCOPE |
| F-ENG-0044 | A-0025 | Max connections per server | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0045 | A-0030 | Live change of connection limit on a running download | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0046 | A-0031 | Range fallback for servers without ranges or unknown size | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0047 | A-0033 | Fixed-size HTTP chunk requests against throttling | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0048 | A-0034 | Throttle detection and re-extraction | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0049 | A-0036 | Dry run (existence check only) | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0050 | A-0037 | HEAD for first request | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0051 | A-0042 | Hand-off to Android system downloader | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0052 | A-0043 | External downloader engine (aria2c) | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0053 | A-0044 | Parallel post-processing | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0054 | A-0048 | Auto-resume after process death / crash | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0055 | A-0049 | Resume after shutdown or power failure with frequent checkpoints | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0056 | A-0050 | Control-file auto-save interval | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0057 | A-0051 | Continue a partial file started by another tool | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0058 | A-0052 | Always-resume and max resume-failure tries | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0059 | A-0053 | Allow overwrite / remove control file | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0060 | A-0054 | Allow piece-length change | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0061 | A-0056 | Validator checks on resume (ETag / size change) | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0062 | A-0057 | Conditional GET (only if newer) | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0063 | A-0058 | Re-download if the file changed ("check for update") | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0064 | A-0061 | Session save and restore | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0065 | A-0062 | Session list backups | A1 Download engine | T1 | C / High | IN SCOPE |
| F-ENG-0066 | A-0066 | Unlimited retries with custom delay | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0067 | A-0067 | Always retry (even unrecoverable errors) | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0068 | A-0068 | Retry wait with HTTP 503 retry | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0069 | A-0069 | Max file-not-found count | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0070 | A-0070 | Per-error-class retry wait times | A1 Download engine | T2 | C / High | IN SCOPE |
| F-ENG-0071 | A-0072 | Per-download retry flag | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0072 | A-0073 | Retry all failed / restart failed | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0073 | A-0074 | Separate retry counters and backoff functions | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0074 | A-0076 | Connection timeout setting | A1 Download engine | T1 | C / Low | IN SCOPE |
| F-ENG-0075 | A-0077 | I/O (socket) timeout | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0076 | A-0078 | Lowest-speed limit (stall watchdog) | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0077 | A-0079 | Stop after N seconds / download time limit | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0078 | A-0080 | Write buffer size | A1 Download engine | T1 | C / Low | IN SCOPE |
| F-ENG-0079 | A-0081 | Disk cache | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0080 | A-0082 | Memory-mapped file I/O | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0081 | A-0083 | Socket receive buffer size | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0082 | A-0084 | Event-poll method and open-file limit | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0083 | A-0086 | File allocation modes | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0084 | A-0087 | Sparse file allocation | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0085 | A-0092 | Disk-error safety (full disk / missing folder) | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0086 | A-0097 | Piece-level integrity check and repair | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0087 | A-0098 | Real-time chunk checksum | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0088 | A-0099 | Hash-check-only mode | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0089 | A-0100 | Want-Digest header control | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0090 | A-0101 | Error handler against corrupt files | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0091 | A-0102 | Multi-source (mirror) download | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0092 | A-0103 | Mixed HTTP/FTP + BitTorrent for one file | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0093 | A-0104 | Mirror selection strategy | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0094 | A-0105 | Per-server performance profile | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0095 | A-0106 | Reuse used URIs | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0096 | A-0111 | GitHub / HuggingFace mirror acceleration | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0097 | A-0113 | Speed presets / traffic modes | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0098 | A-0115 | Speed limit per piece | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0099 | A-0118 | Remember limiter state across restarts | A1 Download engine | T1 | C / High | IN SCOPE |
| F-ENG-0100 | A-0123 | One-click temporary throttle ("Snail mode") | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0101 | A-0127 | Daily download / data-usage limit | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0102 | A-0128 | Download limit inside the scheduler | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0103 | A-0130 | Data-usage optimisation options | A1 Download engine | T1 | F / Low | IN SCOPE |
| F-ENG-0104 | A-0132 | Block HTML page downloads | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0105 | A-0135 | Expired redirect URL retry | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0106 | A-0137 | Server file time on local file | A1 Download engine | T1 | C / High | IN SCOPE |
| F-ENG-0107 | A-0138 | Server file-name parsing | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0108 | A-0140 | Download diagnostics and logs | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0109 | A-0141 | Distinct exit / error codes | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0110 | A-0144 | Listen for URL update | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0111 | A-0145 | Automatic refresh of expired links | A1 Download engine | T2 | E / Low | IN SCOPE |
| F-ENG-0112 | A-0146 | Change URL / headers / proxy mid-download | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0113 | FDM-0032 | Save and complete | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0114 | ODM-0140 | Auto restart non resumable links | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0115 | ODM-0147 | Apply speed limit to all | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0116 | ODM-0499 | Remove | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0117 | ODM-0522 | Change settings | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0118 | ODM-0832 | Canceling | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0119 | ODM-0874 | Number of parts | A1 Download engine | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0120 | R-0009 | Retry classification switches (connection refused, chosen HTTP codes, host error | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0121 | R-0015 | File naming after redirects and from Content-Disposition as explicit options | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0122 | TDM-0016 | Defensive Connection | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0123 | TDM-0092 | HTTP client selector | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0124 | TDM-0094 | Connection balancer | A1 Download engine | T1 | D / Low | IN SCOPE |
| F-ENG-0125 | A-0005 | Connection reuse without reconnect | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0126 | A-0020 | Acceleration modes (normal to extreme) | A1 Download engine | T2 | F / Low | IN SCOPE |
| F-ENG-0127 | A-0022 | Work stealing / slow-worker handling | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0128 | A-0023 | Dynamic connection spawn | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0129 | A-0024 | Automatic reset of hanging connections | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0130 | A-0029 | Connection type / line speed setting | A1 Download engine | T2 | F / Low | IN SCOPE |
| F-ENG-0131 | A-0038 | Pre-download while the dialog is open (toggle) | A1 Download engine | T2 | E / Low | IN SCOPE |
| F-ENG-0132 | A-0045 | Automatic capture of split files | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0133 | A-0055 | Ignore file modification time on resume | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0134 | A-0063 | CDN URL caching for resume | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0135 | A-0071 | Plugin retry count | A1 Download engine | T2 | C / High | IN SCOPE |
| F-ENG-0136 | A-0096 | Automatic hash check after download (CRC/SFV/MD5/SHA1) | A1 Download engine | T2 | C / Medium | IN SCOPE |
| F-ENG-0137 | A-0107 | Mirror detection by name and size | A1 Download engine | T2 | C / High | IN SCOPE |
| F-ENG-0138 | A-0108 | Automatic mirror search | A1 Download engine | T2 | F / Low | IN SCOPE |
| F-ENG-0139 | A-0109 | Mirror fail-over across workers | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0140 | A-0110 | P2SP multi-source acceleration | A1 Download engine | T2 | E / Low | EXCLUDED — EXCLUDED (non-goal) |
| F-ENG-0141 | A-0116 | Limiter applied per download (not aggregate) | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0142 | A-0117 | Limiter "always turn on at start" | A1 Download engine | T2 | F / Low | IN SCOPE |
| F-ENG-0143 | A-0119 | Pause mode as trickle throttle | A1 Download engine | T2 | C / Medium | IN SCOPE |
| F-ENG-0144 | A-0121 | Speed schedule by weekday and time | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0145 | A-0122 | Automatic slow-down when other apps use the network | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0146 | A-0124 | Token-bucket limiter | A1 Download engine | T2 | E / Low | IN SCOPE |
| F-ENG-0147 | A-0126 | Rolling download quota (N MB per M hours) | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0148 | A-0139 | Link checker before download | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0149 | A-0147 | One-time-link site rules | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0150 | R-0008 | Timestamping: download only if the remote copy is newer or the size differs | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0151 | R-0011 | Start download at an arbitrary byte offset | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0152 | R-0012 | Byte quota for an automatic batch | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0153 | R-0016 | Redirect-chain limit, chain record and credential policy across hosts | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0154 | R-0020 | Store the source URL and referrer in file extended attributes | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0155 | R-0022 | Arbitrary byte-range fetch forms | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0156 | R-0023 | Transient-error set with exponential back-off, Retry-After and total retry time | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0157 | R-0028 | ETag save / compare and time conditions for re-download only when changed | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0158 | R-0039 | Reconnect back-off with base, multiplier and maximum | A1 Download engine | T2 | D / Low | IN SCOPE |
| F-ENG-0159 | X-0012 | Engine plug-in matching order | A1 Download engine | T2 | C / Medium | IN SCOPE |
| F-ENG-0160 | A-0125 | Random rate range per file | A1 Download engine | T3 | D / Low | IN SCOPE |
| F-ENG-0161 | R-0041 | Jittered exponential back-off (full or decorrelated jitter) | A1 Download engine | T4 | D / Medium | IN SCOPE |
| F-ENG-0162 | R-0042 | Adaptive concurrency controller driven by throttling signals (429 / 503 / stalls | A1 Download engine | T4 | F / Low | IN SCOPE |
| F-ENG-0163 | R-0043 | Idle-bandwidth mode that yields to interactive traffic | A1 Download engine | T4 | D / Low | IN SCOPE |
| F-ENG-0164 | A-0509 | Maximum simultaneous downloads | A6 Queues and concurrency | T0 | A / Medium | IN SCOPE |
| F-ENG-0165 | A-0510 | Implicit waiting queue | A6 Queues and concurrency | T0 | D / Medium | IN SCOPE |
| F-ENG-0166 | A-0511 | Add to queue vs start now | A6 Queues and concurrency | T0 | D / Medium | IN SCOPE |
| F-ENG-0167 | A-0512 | Start all / stop all / pause all | A6 Queues and concurrency | T0 | D / Medium | IN SCOPE |
| F-ENG-0168 | A-0513 | Max simultaneous downloads per host | A6 Queues and concurrency | T0 | C / High | IN SCOPE |
| F-ENG-0169 | A-0514 | Separate concurrency cap on mobile data | A6 Queues and concurrency | T0 | D / Medium | IN SCOPE |
| F-ENG-0170 | A-0518 | Force download (bypass the limit) | A6 Queues and concurrency | T0 | C / High | IN SCOPE |
| F-ENG-0171 | A-0543 | Manual reorder of the queue | A6 Queues and concurrency | T0 | C / Medium | IN SCOPE |
| F-ENG-0172 | A-0544 | Move to top / bottom | A6 Queues and concurrency | T0 | D / Medium | IN SCOPE |
| F-ENG-0173 | A-0515 | Independent limits for tasks, stream connections and BT peers | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0174 | A-0516 | Auto-increase parallel downloads on low speed | A6 Queues and concurrency | T1 | C / High | IN SCOPE |
| F-ENG-0175 | A-0517 | Auto-tune concurrency from bandwidth | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0176 | A-0519 | Limit the queue to one download at a time | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0177 | A-0520 | Random delay between downloads | A6 Queues and concurrency | T1 | A / Medium | IN SCOPE |
| F-ENG-0178 | A-0521 | Pause slow downloads so others go first | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0179 | A-0522 | Multiple named queues | A6 Queues and concurrency | T1 | C / Medium | IN SCOPE |
| F-ENG-0180 | A-0525 | Periodic queue runs | A6 Queues and concurrency | T1 | D / Medium | IN SCOPE |
| F-ENG-0181 | A-0527 | Queue selection on add | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0182 | A-0528 | Queue membership column and context actions | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0183 | A-0530 | Download without a queue | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0184 | A-0532 | Simultaneous files per queue | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0185 | A-0534 | Per-queue start / stop schedule | A6 Queues and concurrency | T1 | C / Medium | IN SCOPE |
| F-ENG-0187 | A-0540 | Start Now / Start Queue / Stop Queue controls | A6 Queues and concurrency | T1 | D / Medium | IN SCOPE |
| F-ENG-0188 | A-0541 | Clear all queue items | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0189 | A-0545 | Queue position on add | A6 Queues and concurrency | T1 | D / Medium | IN SCOPE |
| F-ENG-0190 | A-0547 | Per-download priority | A6 Queues and concurrency | T1 | C / Medium | IN SCOPE |
| F-ENG-0191 | A-0551 | Pause the real download after metadata | A6 Queues and concurrency | T1 | D / Medium | IN SCOPE |
| F-ENG-0192 | A-0552 | Kept-results limit and purge | A6 Queues and concurrency | T1 | D / Low | IN SCOPE |
| F-ENG-0193 | ODM-0595 | Export data | A6 Queues and concurrency | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0194 | ODM-0596 | Import data | A6 Queues and concurrency | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0195 | ODM-0597 | Delete all | A6 Queues and concurrency | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-ENG-0196 | TDM-0163 | Enqueue / Reset (all or selected) | A6 Queues and concurrency | T1 | D / Medium | IN SCOPE |
| F-ENG-0197 | A-0523 | Main (one-time) download queue | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0198 | A-0524 | Synchronization queue | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0199 | A-0526 | Queues by category | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0200 | A-0529 | Move items between queues | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0201 | A-0531 | Packages / groups as queue units | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0202 | A-0533 | Per-queue speed limit | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0203 | A-0535 | Retry limit per file in a queue | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0204 | A-0536 | Post-queue actions | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0205 | A-0538 | Queue auto-advance | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0206 | A-0539 | Start queues on app launch | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0207 | A-0542 | One-file-per-site queue recipe | A6 Queues and concurrency | T2 | F / Low | IN SCOPE |
| F-ENG-0208 | A-0548 | Stop mark / stop after current download | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0209 | A-0549 | Exclude from queue | A6 Queues and concurrency | T2 | F / Low | IN SCOPE |
| F-ENG-0210 | A-0550 | Start options per item | A6 Queues and concurrency | T2 | E / Low | IN SCOPE |
| F-ENG-0211 | R-0024 | Request-start rate limit (transfers per time unit) | A6 Queues and concurrency | T2 | A / Medium | IN SCOPE |
| F-ENG-0212 | R-0026 | Parallel transfers with a cap and multiplexing preference | A6 Queues and concurrency | T2 | A / Medium | IN SCOPE |
| F-ENG-0213 | R-0040 | Per-site sequential command queue with at / repeat scheduling | A6 Queues and concurrency | T2 | D / Low | IN SCOPE |
| F-ENG-0214 | R-0047 | Separate limits for checkers (metadata probes) and transfers | A6 Queues and concurrency | T3 | A / Medium | IN SCOPE |
| F-ENG-0215 | R-0044 | Download dependencies between tasks (start B only after A succeeds) | A6 Queues and concurrency | T4 | E / Low | IN SCOPE |
| F-ENG-0216 | R-0045 | Dependency failure policy (cancel, skip or hold dependants) | A6 Queues and concurrency | T4 | F / Low | IN SCOPE |
| F-ENG-0217 | R-0046 | Priority classes with pre-emption and time-sharing inside a class | A6 Queues and concurrency | T4 | D / Low | IN SCOPE |
| F-ENG-0218 | R-0119 | OS-level managed transfer service model (jobs that outlive the app, upload-reply | NEW: Enterprise and managed- | T4 | D / Low | IN SCOPE |
| F-ENG-0219 | R-0124 | LAN peer caching of already-downloaded content | NEW: Enterprise and managed- | T4 | D / Low | IN SCOPE |
| F-ENG-0220 | R-0038 | FXP: direct server-to-server FTP transfer | NEW: Transfer modes and resu | T2 | D / Low | IN SCOPE |
| F-ENG-0221 | R-0058 | Server-side copy / move inside one cloud remote | NEW: Transfer modes and resu | T3 | A / Medium | IN SCOPE |
| F-ENG-0222 | R-0059 | Cloud-to-cloud transfer relayed through the device as a stream | NEW: Transfer modes and resu | T3 | A / Medium | IN SCOPE |
| F-ENG-0223 | R-0060 | Sync safety options: immutable files and backup directory for overwritten items | NEW: Transfer modes and resu | T3 | A / Medium | IN SCOPE |
| F-ENG-0224 | R-0063 | S3 multipart upload with resume by listing parts | NEW: Transfer modes and resu | T3 | D / Low | IN SCOPE |
| F-ENG-0225 | R-0064 | Google resumable upload session | NEW: Transfer modes and resu | T3 | D / Low | IN SCOPE |
| F-ENG-0226 | R-0057 | Transfer mode as a task attribute: direct download, remote transfer, synchronisa | NEW: Transfer modes and resu | T4 | A / Medium | IN SCOPE |
| F-ENG-0227 | R-0061 | tus 1.0.0 resumable upload client | NEW: Transfer modes and resu | T4 | D / Low | IN SCOPE |
| F-ENG-0228 | R-0062 | tus extensions: creation, expiration, checksum, termination, concatenation | NEW: Transfer modes and resu | T4 | D / Low | IN SCOPE |
| F-ENG-0229 | TDM-0154 | Web page URL choice: download HTML, open in browser or get files | A1 Download engine | T1 | D / Medium | IN SCOPE |
| F-ENG-0230 | A-0120 | Named speed-limit profiles | A1 Download engine | T2 | A / Medium | IN SCOPE |
| F-ENG-0231 | S-0001 | Length probe with "Range: bytes=0-" when the server sends no Content-Length | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0232 | S-0002 | Request "Accept-Encoding: identity" so byte offsets match the file | A1 Download engine | T1 | C / Medium | IN SCOPE |
| F-ENG-0233 | S-0005 | Store temporary redirects (302 / 307) as the item's permanent URL | A1 Download engine | T1 | A / Medium | IN SCOPE |
| F-ENG-0234 | S-0018 | Retry only the failed items of a finished batch | A1 Download engine | T2 | C / Medium | IN SCOPE |
| F-ENG-0235 | S-0032 | Queue option to download the bottom of the list first (reverse order) | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0236 | S-0036 | Fixed wait time between queue items | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0237 | S-0039 | Offline mode, including start in offline mode | A6 Queues and concurrency | T2 | C / Medium | IN SCOPE |
| F-ENG-0238 | S-0047 | File-access retries | A1 Download engine | T3 | A / Medium | IN SCOPE |
| F-ENG-0239 | S-0103 | Reserve a share of the connection for other apps (limit computed from the user's | A1 Download engine | T2 | C / Medium | IN SCOPE |

### FIL

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-FIL-0001 | B-0496 | MD5 | B5 Post-download processing | T0 | D / Medium | IN SCOPE |
| F-FIL-0002 | B-0497 | SHA-1 | B5 Post-download processing | T0 | D / Medium | IN SCOPE |
| F-FIL-0003 | B-0498 | SHA-256 | B5 Post-download processing | T0 | D / Medium | IN SCOPE |
| F-FIL-0004 | B-0501 | Verify against an expected hash after download | B5 Post-download processing | T0 | C / Medium | ALIAS / RETIRED — MERGED INTO A-0095 (RT |
| F-FIL-0005 | B-0502 | On-demand hash calculation in details | B5 Post-download processing | T0 | D / Medium | IN SCOPE |
| F-FIL-0006 | B-0541 | "Beautiful" file-name cleanup | B5 Post-download processing | T0 | D / Low | IN SCOPE |
| F-FIL-0007 | B-0551 | Cataloguing by file type | B5 Post-download processing | T0 | C / Low | IN SCOPE |
| F-FIL-0008 | B-0556 | Already-downloaded warning | B5 Post-download processing | T0 | D / Medium | IN SCOPE |
| F-FIL-0009 | B-0503 | Checksum checker tool for several items | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0010 | B-0543 | Illegal-character fix and fallback name | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0011 | B-0544 | Restrict and trim file names | B5 Post-download processing | T1 | A / Medium | IN SCOPE |
| F-FIL-0012 | B-0545 | Output name templates | B5 Post-download processing | T1 | A / Medium | IN SCOPE |
| F-FIL-0013 | B-0549 | Sub-directory by playlist, site or tag | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0014 | B-0553 | Category rules by extension, URL pattern and site | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-FIL-0015 | B-0554 | Auto-categorise with reset | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0016 | B-0557 | Replace duplicate downloads | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0017 | B-0558 | Prevent duplicates by URL, config or archive | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0018 | B-0561 | History clean-up: remove duplicates and deleted | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-FIL-0019 | FDM-0078 | Converted tab | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-FIL-0020 | ODM-0129 | Use a separate service to delete m3u8/mp-dash temp files. This will improve the  | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0021 | ODM-1006 | Target location | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0022 | ODM-1009 | Move files only if source and target paths are on different storage partitions | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0023 | ODM-1010 | Disable cataloging in target location | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0024 | ODM-1335 | TempFilesDeletionService | B5 Post-download processing | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-FIL-0025 | B-0499 | CRC / SFV | B5 Post-download processing | T2 | C / Low | IN SCOPE |
| F-FIL-0026 | B-0504 | Automatic hash check with retry | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-FIL-0027 | B-0505 | Sidecar / Metalink checksum compare | B5 Post-download processing | T2 | C / Low | IN SCOPE |
| F-FIL-0028 | B-0546 | Renaming masks that create sub-folders | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-FIL-0029 | B-0547 | Regex file-name clean-up maps | B5 Post-download processing | T2 | C / Medium | IN SCOPE |
| F-FIL-0030 | B-0507 | PGP signature verification | B5 Post-download processing | T3 | F / Low | IN SCOPE |
| F-FIL-0031 | B-0548 | Path routing by file role | B5 Post-download processing | T3 | A / Medium | IN SCOPE |
| F-FIL-0032 | B-0560 | Duplicate detection by content hash | B5 Post-download processing | T3 | D / Low | IN SCOPE |
| F-FIL-0033 | ADM-0113 | Editor (add / edit download): Cataloging | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0034 | ADM-0551 | Code: MIME map: Built-in extension to MIME table (zip, pdf, doc, epub, jar, xls, | C4 File management and stora | T0 | D / Low | IN SCOPE |
| F-FIL-0035 | C-0247 | Default download folder | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0036 | C-0248 | Folder picker with new-folder | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0037 | C-0250 | Recent and favourite folders | C4 File management and stora | T0 | C / High | IN SCOPE |
| F-FIL-0038 | C-0251 | Save as default from dialog | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0039 | C-0258 | Cataloging: folder per file type | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0040 | C-0259 | Built-in category list | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0041 | C-0260 | Custom categories with extension lists | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0042 | C-0262 | Auto-categorise on add | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0043 | C-0269 | Save to SD card | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0044 | C-0270 | SD-card button in path pickers | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0045 | C-0271 | System folder picker (SAF) | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0046 | C-0278 | Free-space check before start | C4 File management and stora | T0 | C / High | IN SCOPE |
| F-FIL-0047 | C-0279 | FAT32 large-file error | C4 File management and stora | T0 | D / Medium | ALIAS / RETIRED — MERGED INTO A-0091 (RT |
| F-FIL-0048 | C-0281 | "Beautiful" cleaned file name | C4 File management and stora | T0 | D / Low | ALIAS / RETIRED — MERGED INTO B-0541 (RT |
| F-FIL-0049 | C-0297 | Rename | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0050 | C-0299 | Change folder of an existing download | C4 File management and stora | T0 | C / Medium | IN SCOPE |
| F-FIL-0051 | C-0302 | Track files deleted outside the app | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-FIL-0052 | C-0307 | Clear old finished downloads automatically | C4 File management and stora | T0 | D / Low | IN SCOPE |
| F-FIL-0053 | C-0249 | Hide non-writable directories | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0054 | C-0252 | Ask where to save each time | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0055 | C-0253 | Path placeholders | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0056 | C-0254 | Sub-folder per site, playlist or metadata | C4 File management and stora | T1 | C / Medium | IN SCOPE |
| F-FIL-0057 | C-0255 | Separate video and audio folders | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0058 | C-0264 | Reorder categories | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0059 | C-0265 | Reset categories to defaults | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0060 | C-0266 | Use category folder by default | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0061 | C-0272 | Storage root selection | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0062 | C-0273 | USB OTG storage | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0063 | C-0274 | App-private storage and storage-mode choice | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0064 | C-0275 | All-files access option | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0065 | C-0277 | Storage info screen | C4 File management and stora | T1 | A / Medium | IN SCOPE |
| F-FIL-0066 | C-0282 | Illegal-character and long-name fixes | C4 File management and stora | T1 | C / Medium | IN SCOPE |
| F-FIL-0067 | C-0284 | File-name templates with preview | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0068 | C-0285 | Fix mislabeled file types | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0069 | C-0286 | Extra recognised file types | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0070 | C-0287 | Automatic renaming on name collision | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0071 | C-0288 | Replace-file prompt | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0072 | C-0290 | Temporary folder for parts | C4 File management and stora | T1 | A / Medium | IN SCOPE |
| F-FIL-0073 | C-0291 | Incomplete-file suffix | C4 File management and stora | T1 | A / Medium | IN SCOPE |
| F-FIL-0074 | C-0292 | Download to cache then move | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0075 | C-0293 | Clear temporary files | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0076 | C-0294 | Temp-file manager with sizes | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0077 | C-0295 | Delete partial file on cancel | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0078 | C-0296 | Delete file on error | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0079 | C-0298 | Move after download | C4 File management and stora | T1 | C / Medium | IN SCOPE |
| F-FIL-0080 | C-0303 | Use server time for the file | C4 File management and stora | T1 | C / High | IN SCOPE |
| F-FIL-0081 | C-0304 | Media rescan | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0082 | C-0306 | Default apps per file type | C4 File management and stora | T1 | F / Low | IN SCOPE |
| F-FIL-0083 | C-0309 | Remove links after download | C4 File management and stora | T1 | F / Low | IN SCOPE |
| F-FIL-0084 | C-0310 | Built-in file manager | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0085 | C-0311 | Hidden folder | C4 File management and stora | T1 | F / Low | IN SCOPE |
| F-FIL-0086 | C-0312 | Private directory | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0087 | FDM-0047 | Delete-failure dialog: Try again / Ignore / Ignore all / Abort | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0088 | FDM-0048 | Extraneous-files warning when deleting a download folder | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0090 | FDM-0234 | Removable-storage monitoring | C4 File management and stora | T1 | D / Low | IN SCOPE |
| F-FIL-0091 | FLD-0013 | Show hidden files/folders | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0092 | ODM-0023 | Automatically rename file and start/add download if download with same file name | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0093 | ODM-0306 | Set directory for saving web pages | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0094 | ODM-0307 | If possible use webpage title as file name while saving webpages | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0095 | ODM-0361 | Search | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0096 | ODM-0362 | Sort | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0097 | ODM-0363 | Sort: Date desc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0098 | ODM-0364 | Sort: Date asc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0099 | ODM-0365 | Sort: Name desc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0100 | ODM-0366 | Sort: Name asc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0101 | ODM-0367 | Sort: Size desc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0102 | ODM-0368 | Sort: Size asc | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0103 | ODM-0369 | Create folder | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0104 | ODM-0508 | Open | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0105 | ODM-0528 | Copy/Move/Rename file(s) | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0106 | ODM-0857 | Save as | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0107 | ODM-0861 | Download Location | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0108 | ODM-0895 | Keep folder structure while downloading | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0109 | ODM-0912 | Change settings | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0110 | ODM-1017 | Copy file(s) | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0111 | ODM-1020 | Select default app to open %s files | C4 File management and stora | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-FIL-0112 | ODM-1022 | Delete file(s) from storage as well | C4 File management and stora | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-FIL-0113 | ODM-1023 | Android has introduced Scoped storage which restricts file access to apps. %s ne | C4 File management and stora | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-FIL-0114 | ODM-1336 | MediaScannerService | C4 File management and stora | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-FIL-0115 | C-0263 | Create category from the add dialog | C4 File management and stora | T2 | D / Low | IN SCOPE |
| F-FIL-0116 | C-0268 | Categories with own limits | C4 File management and stora | T2 | D / Low | IN SCOPE |
| F-FIL-0117 | C-0283 | Unicode and Arabic file names | C4 File management and stora | T2 | D / Low | IN SCOPE |
| F-FIL-0118 | C-0300 | Move / rename follow-through | C4 File management and stora | T2 | C / High | IN SCOPE |
| F-FIL-0119 | C-0301 | Delete empty sub-folders | C4 File management and stora | T2 | C / High | IN SCOPE |
| F-FIL-0120 | C-0308 | Auto-clean finished items policy | C4 File management and stora | T2 | C / Medium | IN SCOPE |
| F-FIL-0121 | C-0314 | Custom data directory / portable mode | C4 File management and stora | T2 | C / Medium | IN SCOPE |
| F-FIL-0122 | C-0315 | Tags searchable by the OS | C4 File management and stora | T2 | D / Low | IN SCOPE |
| F-FIL-0123 | X-0001 | Create destination folder at download start | C4 File management and stora | T2 | C / High | IN SCOPE |
| F-FIL-0124 | C-0257 | Append label to save path | C4 File management and stora | T3 | A / Medium | IN SCOPE |
| F-FIL-0125 | C-0276 | Zero-permission default save | C4 File management and stora | T3 | D / Low | IN SCOPE |
| F-FIL-0126 | R-0018 | Adjust extension from the declared content type | NEW: Content detection and f | T2 | D / Low | IN SCOPE |
| F-FIL-0127 | R-0082 | Magic-byte rule engine (offset / type / test, nested and indirect rules) | NEW: Content detection and f | T4 | D / Medium | IN SCOPE |
| F-FIL-0128 | R-0083 | Layered detection order: magic first, then file name, then declared type | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0129 | R-0084 | Container-aware detection (look inside ZIP and OLE2 containers) | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0130 | R-0085 | User-defined file types (custom signature and glob definitions) | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0131 | R-0086 | Browser-grade MIME sniffing on the first 1445 bytes | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0132 | R-0087 | Detect an HTML or XML page delivered in place of the expected file | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0133 | R-0088 | Font file signatures (TTF, OTF, TTC, WOFF, WOFF2, EOT) | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0134 | R-0089 | Archive signatures (GZIP, ZIP, RAR 4.x) | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0135 | R-0090 | Container sniffing algorithms for MP4, WebM and MP3 plus image / audio tables | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0136 | R-0091 | HDF5 signature at offsets 0, 512, 1024, 2048 ... | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0137 | R-0092 | Parquet detection and remote footer peek by Range request | NEW: Content detection and f | T4 | D / Low | IN SCOPE |
| F-FIL-0138 | R-0093 | NetCDF classic and other scientific containers (FITS, MAT, NPY) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0139 | R-0094 | 3D model formats (GLB / glTF, STL, OBJ, FBX, PLY, 3MF) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0140 | R-0095 | Database files (SQLite and others) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0141 | R-0096 | E-book containers (EPUB, MOBI / AZW, FB2, DjVu, CBZ) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0142 | R-0097 | Office and document families (OOXML, ODF, OLE2, PDF, RTF) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0143 | R-0098 | Executable and package types (ELF, PE, Mach-O, DEX, APK / AAB / XAPK, scripts) | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0144 | R-0099 | Text, source-code and subtitle identification (BOM, charset, shebang, WEBVTT hea | NEW: Content detection and f | T4 | E / Low | IN SCOPE |
| F-FIL-0145 | R-0100 | Specialised technical formats (disk images, firmware, GIS, CAD) through rule pac | NEW: Content detection and f | T4 | F / Low | IN SCOPE |
| F-FIL-0146 | R-0101 | Post-download structure validation (ZIP directory, MP4 moov, PDF trailer) | NEW: Content detection and f | T4 | F / Low | IN SCOPE |
| F-FIL-0147 | R-0102 | Identification from embedded metadata (EXIF, ID3, PDF info, container tags) | NEW: Content detection and f | T4 | F / Low | IN SCOPE |
| F-FIL-0148 | FDM-0147 | 'Ready to play' notification | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-FIL-0149 | FDM-0155 | Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512 | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-FIL-0150 | FDM-0228 | Path macros for the fixed folder | C4 File management and stora | T1 | D / Medium | IN SCOPE |
| F-FIL-0151 | S-0004 | Add a missing file extension from the MIME type after adding | C4 File management and stora | T1 | A / Medium | IN SCOPE |
| F-FIL-0152 | S-0026 | Migration assistant importing tasks from an older version as paused records, nev | C4 File management and stora | T2 | A / Medium | IN SCOPE |
| F-FIL-0153 | S-0040 | Save a category (queue) with its downloads to a file and open it later | C4 File management and stora | T2 | C / Medium | IN SCOPE |
| F-FIL-0154 | S-0074 | File name from a page element | B5 Post-download processing | T1 | C / Medium | IN SCOPE |
| F-FIL-0155 | S-0101 | External helper-tool installer that checks SHA-256 against the publisher's diges | B5 Post-download processing | T2 | C / Medium | IN SCOPE |

### MED

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-MED-0001 | ADM-0097 | Editor (add / edit download): Streams | B3 Media and stream download | T0 | D / Medium | IN SCOPE |
| F-MED-0002 | B-0355 | Progressive media files | B3 Media and stream download | T0 | D / Low | IN SCOPE |
| F-MED-0003 | B-0366 | TS to MP4 conversion | B3 Media and stream download | T0 | D / Medium | IN SCOPE |
| F-MED-0004 | B-0273 | Site extractor framework | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0005 | B-0274 | Generic extractor fallback | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0006 | B-0275 | Self-update of the extractor engine | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0007 | B-0276 | Native in-process extractor (no Python) | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0008 | B-0277 | YouTube downloading | B3 Media and stream download | T1 | C / Medium | IN SCOPE |
| F-MED-0009 | B-0278 | JS challenge solving (EJS) | B3 Media and stream download | T1 | A / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0010 | B-0279 | PO token provisioning | B3 Media and stream download | T1 | A / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0011 | B-0280 | Player-client selection | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0012 | B-0281 | Extractor arguments | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0013 | B-0282 | Hidden-browser assisted extraction | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0014 | B-0283 | Extractor plugin system | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0015 | B-0284 | Runtime packages upgradable separately | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0016 | B-0286 | Social-media download buttons | B3 Media and stream download | T1 | F / Low | IN SCOPE |
| F-MED-0017 | B-0288 | Multi-item picker for carousel posts | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0018 | B-0289 | WhatsApp Status and similar status saving | B3 Media and stream download | T1 | E / Low | IN SCOPE |
| F-MED-0019 | B-0292 | File name from page title | B3 Media and stream download | T1 | D / Medium | IN SCOPE |
| F-MED-0020 | B-0297 | Format listing | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0021 | B-0299 | Format sorting string | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0022 | B-0300 | Quality / codec / container presets | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0023 | B-0301 | Quality picker for sniffed streams | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0024 | B-0303 | Multiple audio / video streams in one file | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0025 | B-0304 | Merge output container choice | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0026 | B-0306 | One-tap audio-only / mute / remux variants | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0027 | B-0307 | Audio extraction with format and quality | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0028 | B-0308 | Dubbed audio / preferred language | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0029 | B-0309 | Format filters in the picker | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0030 | B-0310 | Audio / video / command tabs with remembered type | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0031 | B-0311 | Hide unsupported streams | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0032 | B-0315 | Playlist download | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0033 | B-0316 | Per-item playlist editing | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0034 | B-0317 | Bulk edit and sort of playlist items | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0035 | B-0319 | Channel download | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0036 | B-0320 | Observe sources / subscriptions | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0037 | B-0321 | Future uploads only | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0038 | B-0322 | Sync with source | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0039 | B-0323 | Retry missing downloads of a source | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0040 | B-0330 | Download archive | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0041 | B-0331 | Search as input | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0042 | B-0332 | Recommendations and personal feeds | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0043 | B-0334 | M3U / IPTV channel lists | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0044 | B-0335 | Live TV channel catalogue | B3 Media and stream download | T1 | E / Low | IN SCOPE |
| F-MED-0045 | B-0336 | Quick-download mode / Smart Mode | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0046 | B-0338 | Retry failed fetches | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0047 | B-0340 | Custom command templates | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0048 | B-0341 | Built-in terminal | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0049 | B-0346 | Custom post-processor arguments / extra flags per item | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0050 | B-0349 | Subtitle capture in the sniffer | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0051 | B-0350 | Subtitle download with language list | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0052 | B-0351 | Embed subtitles | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0053 | B-0352 | Burn-in subtitles | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0054 | B-0353 | Subtitle format conversion | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0055 | B-0357 | HLS AES-128 clear-key decryption | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0056 | B-0358 | HLS key and IV supplied by the user | B3 Media and stream download | T1 | C / Medium | IN SCOPE |
| F-MED-0057 | B-0364 | Merge separate audio and video | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0058 | B-0365 | Force merge with missing parts | B3 Media and stream download | T1 | F / Low | IN SCOPE |
| F-MED-0059 | B-0368 | MKV output | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0060 | B-0373 | Download sections / clip by time or chapter | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0061 | B-0374 | Multi-cut with merge | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0062 | B-0375 | Crop video | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0063 | B-0377 | Concurrent fragment downloads | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0064 | B-0379 | Keep fragments | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0065 | B-0384 | blob: / MSE playback detection | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0066 | B-0386 | SABR-era YouTube delivery handling | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0067 | B-0387 | RTMP / MMS / RTSP legacy streams | B3 Media and stream download | T2 | A / Low | IN SCOPE |
| F-MED-0068 | B-0389 | Live stream recording | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0069 | B-0391 | Live from start | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0070 | B-0392 | Wait for scheduled video | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0071 | B-0402 | Cookie injection into the native extractor | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0072 | B-0403 | Embed thumbnail / cover art | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0073 | B-0404 | Save thumbnail as file | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0074 | B-0405 | Embed metadata tags | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0075 | B-0406 | Edit metadata before download | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0076 | B-0407 | Album-artist and playlist-as-album options | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0077 | B-0409 | Embed chapters | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0078 | B-0410 | Split by chapters | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0079 | B-0413 | Metadata sidecar files | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0080 | B-0414 | Lyrics fetch and embed | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0081 | B-0420 | SponsorBlock: mark segments as chapters | B3 Media and stream download | T1 | A / Low | IN SCOPE |
| F-MED-0082 | B-0421 | SponsorBlock: remove segments | B3 Media and stream download | T1 | A / Medium | IN SCOPE |
| F-MED-0083 | B-0422 | SponsorBlock custom API URL | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0084 | B-0424 | DeArrow and Return YouTube Dislike add-ons | B3 Media and stream download | T1 | D / Low | IN SCOPE |
| F-MED-0085 | B-0427 | DRM play-request handling option | B3 Media and stream download | T1 | F / Low | IN SCOPE |
| F-MED-0086 | ODM-0131 | Download subtitles inside Videos folder | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0087 | ODM-0178 | Show download floating button at bottom right instead of showing download button | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0088 | ODM-0202 | Play video in landscape mode when entering Full-screen | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0089 | ODM-0203 | Try to keep Video aspect ratio in PIP mode | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0090 | ODM-0204 | Media playback on minimize | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0091 | ODM-0208 | Show buffering indicator | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0092 | ODM-0209 | Overlay toolbar position (portrait) | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0093 | ODM-0210 | Overlay toolbar position (landscape) | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0094 | ODM-0211 | Single-line scrollable overlay toolbar | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0095 | ODM-0212 | Show overlay toolbar icon labels | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0096 | ODM-0213 | Overlay auto-hide delay | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0097 | ODM-0214 | Overlay gesture area height | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0098 | ODM-0215 | Double-tap skip interval | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0099 | ODM-0216 | Touch and hold to seek | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0100 | ODM-0219 | Video Player Overlay Persist Settings | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0101 | ODM-0296 | Show webpage title in captured file list | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0102 | ODM-0349 | Stream | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0103 | ODM-0350 | Stream | B3 Media and stream download | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0349 ( |
| F-MED-0104 | ODM-0353 | Download | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0105 | ODM-0354 | Remove link | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0106 | ODM-0355 | Copy download link | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0107 | ODM-0357 | Show download link | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0108 | ODM-0358 | Search by image | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0109 | ODM-0359 | Search by image in background | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0110 | ODM-0382 | Download count | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0111 | ODM-0899 | %1$s (video %2$s + audio %3$s) | B3 Media and stream download | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MED-0112 | ODM-0903 | Enter both the video link and the audio link | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0113 | ODM-0971 | Show video links which don't have audio | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0114 | ODM-0972 | 1) If the Video player provides multiple video source and video is not captured, | B3 Media and stream download | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MED-0115 | ODM-0973 | Note: Always preview link using the %s or %s option from the 3 dot menu before d | B3 Media and stream download | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MED-0116 | ODM-0974 | Click here to view captured AES-128 decryption keys | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0117 | ODM-0978 | Disable custom sniffing | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0118 | ODM-0980 | Content type/Mime type | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0119 | ODM-1101 | Mute | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0120 | ODM-1102 | Rotate | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0121 | ODM-1104 | Custom speed | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0122 | ODM-1106 | Visual Boost | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0123 | ODM-1108 | Bg play | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0124 | ODM-1109 | Minimize | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0125 | ODM-1110 | Download | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0126 | ODM-1111 | Video info | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0127 | ODM-1112 | Jump to time | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0128 | ODM-1116 | Subtitle delay (milliseconds) | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0129 | ODM-1117 | Subtitle text color | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0130 | ODM-1118 | Drag toolbar | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0131 | ODM-1119 | Report playback issue | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0132 | ODM-1120 | This video could not be decoded. | B3 Media and stream download | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MED-0133 | ODM-1122 | Stream using | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0134 | ODM-1193 | DRM video playback choices | B3 Media and stream download | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0135 | ODM-1337 | MediaPlaybackService | B3 Media and stream download | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-MED-0136 | B-0290 | "Download this video" floating panel | B3 Media and stream download | T2 | C / Medium | IN SCOPE |
| F-MED-0137 | B-0291 | Capture from the start regardless of playback position | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0138 | B-0293 | Panel file-type list | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0139 | B-0294 | Minimum size for the video button | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0140 | B-0295 | Disable panel globally or per site | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0141 | B-0296 | Legacy player panels and FLV saving | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0142 | B-0313 | 4K / 8K and AV1 recognition | B3 Media and stream download | T2 | A / Low | IN SCOPE |
| F-MED-0143 | B-0314 | Variants per media link | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0144 | B-0318 | Single video or whole playlist prompt | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0145 | B-0367 | MP4 instead of TS switch | B3 Media and stream download | T2 | F / Low | IN SCOPE |
| F-MED-0146 | B-0370 | Track selection filters | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0147 | B-0388 | Adobe HDS | B3 Media and stream download | T2 | F / Low | IN SCOPE |
| F-MED-0148 | B-0390 | Live stream stop-and-save | B3 Media and stream download | T2 | D / Low | IN SCOPE |
| F-MED-0149 | B-0425 | DRM detection and refusal | B3 Media and stream download | T2 | A / Medium | IN SCOPE |
| F-MED-0150 | B-0426 | Panel for protected content with fallback attempt | B3 Media and stream download | T2 | F / Low | IN SCOPE |
| F-MED-0151 | B-0285 | Geo-verification proxy and X-Forwarded-For workaround | B3 Media and stream download | T3 | A / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0152 | B-0287 | TikTok without watermark and original audio | B3 Media and stream download | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0153 | B-0298 | Format selection expressions | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0154 | B-0302 | Check formats before download | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0155 | B-0305 | Prefer free formats | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0156 | B-0312 | HDR / Dolby Vision / VVC awareness | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0157 | B-0324 | Date filters | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0158 | B-0325 | Match filters | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0159 | B-0326 | File-size limits for items | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0160 | B-0327 | Age limit | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0161 | B-0328 | Max downloads / break on existing | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0162 | B-0329 | Skip playlist after N errors | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0163 | B-0333 | Metadata-driven music matching | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0164 | B-0342 | Config files, aliases and presets | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0165 | B-0343 | Simulate / JSON metadata dump | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0166 | B-0344 | Custom progress template | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0167 | B-0345 | Compatibility options | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0168 | B-0354 | External subtitle search | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0169 | B-0359 | HLS fMP4 / CMAF segments | B3 Media and stream download | T3 | E / Low | IN SCOPE |
| F-MED-0170 | B-0360 | HLS discontinuities and ad-segment filtering | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0171 | B-0362 | DASH live (dynamic MPD) | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0172 | B-0363 | Smooth Streaming (ISM) | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0173 | B-0369 | MPEG-TS container for live HLS | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0174 | B-0371 | Multi-audio and multi-subtitle muxing | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0175 | B-0372 | Partial range of a stream | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0176 | B-0376 | Binary merge vs remux modes | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0177 | B-0378 | Skip or abort on unavailable fragments | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0178 | B-0380 | HTTP chunk size for throttled hosts | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0179 | B-0383 | Offline cache download with requirements | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0180 | B-0385 | HLS redundant-stream failover and interstitials | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0181 | B-0393 | Live edge, DVR window and catch-up | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0182 | B-0394 | Real-time merge while recording | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0183 | B-0395 | Record while playing | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0184 | B-0396 | Low-latency and platform options | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0185 | B-0398 | Username / password, 2FA and netrc | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0186 | B-0399 | OAuth login to sites | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0187 | B-0400 | Video password | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0188 | B-0401 | TV-provider (Adobe Pass) login | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0189 | B-0408 | Parse / replace metadata by regex | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0190 | B-0411 | Remove chapters by regex | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0191 | B-0412 | Embed info JSON | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0192 | B-0415 | Internet shortcut files | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0193 | B-0416 | Extended attributes | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0194 | B-0417 | Comments download | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0195 | B-0418 | Container fixups | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0196 | B-0419 | Concatenate playlist into one file | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0197 | B-0423 | Privacy-preserving segment lookup | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0198 | B-0428 | Key-supplied CENC decryption | B3 Media and stream download | T3 | D / Low | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0199 | B-0429 | CDM key extraction / licence-server spoofing / RTMPE | B3 Media and stream download | T3 | D / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-MED-0200 | B-0430 | Licensed offline DRM playback | B3 Media and stream download | T3 | D / Low | IN SCOPE |
| F-MED-0201 | B-0492 | Podcast subscription | B4 Site and content capture | T1 | E / Low | IN SCOPE |
| F-MED-0202 | B-0486 | Social-media profile saver | B4 Site and content capture | T2 | A / Medium | IN SCOPE |
| F-MED-0203 | B-0482 | Image gallery download | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-MED-0204 | B-0483 | Gallery filters and ranges | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-MED-0205 | B-0484 | Ugoira conversion | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-MED-0206 | B-0485 | Version compare of saved files | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-MED-0207 | B-0487 | Incremental profile sync | B4 Site and content capture | T3 | D / Low | IN SCOPE |
| F-MED-0208 | B-0579 | Open with preferred app | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0209 | B-0526 | Remux container | B5 Post-download processing | T1 | A / Medium | IN SCOPE |
| F-MED-0210 | B-0527 | Transcode / convert format | B5 Post-download processing | T1 | A / Medium | IN SCOPE |
| F-MED-0211 | B-0539 | File time from server | B5 Post-download processing | T1 | C / High | IN SCOPE |
| F-MED-0212 | B-0540 | Fix mislabelled files | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0213 | B-0568 | Built-in media player | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0214 | B-0569 | Play while downloading | B5 Post-download processing | T1 | D / High | IN SCOPE |
| F-MED-0215 | B-0570 | Preview before download | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0216 | B-0571 | Picture-in-picture and background play | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0217 | B-0572 | Player gestures | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0218 | B-0573 | Playback speed, loop, zoom, aspect, rotation, lock | B5 Post-download processing | T1 | F / Low | IN SCOPE |
| F-MED-0219 | B-0574 | External subtitles in the player | B5 Post-download processing | T1 | F / Low | IN SCOPE |
| F-MED-0220 | B-0575 | Equalizer and "Go live" | B5 Post-download processing | T1 | F / Low | IN SCOPE |
| F-MED-0221 | B-0576 | Match display refresh rate to video | B5 Post-download processing | T1 | F / Low | IN SCOPE |
| F-MED-0222 | B-0577 | Local playlist manager | B5 Post-download processing | T1 | E / Low | IN SCOPE |
| F-MED-0223 | B-0578 | Offer the offline copy | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0224 | B-0580 | Built-in viewers | B5 Post-download processing | T1 | F / Low | IN SCOPE |
| F-MED-0225 | B-0581 | Stream a remote file | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0226 | B-0582 | Floating video controls | B5 Post-download processing | T1 | D / Low | IN SCOPE |
| F-MED-0227 | B-0583 | Hand-off to an external player or local HTTP | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0228 | FDM-0152 | Destination-exists policy for conversion | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0229 | FDM-0153 | 'Convert failed' dialog with the list of failed files | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0230 | ODM-0127 | Merge files as ... files if audio/video conversion fails | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0231 | ODM-0207 | Overlay Player Actions | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0232 | ODM-0901 | Delete old files | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0233 | ODM-0902 | Delete old links | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0234 | ODM-1194 | ffmpeg-kit post-processing | B5 Post-download processing | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MED-0235 | ODM-1196 | Note: If you enable file conversion external subtitles might get out of sync in  | B5 Post-download processing | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MED-0236 | TDM-0046 | Enable Photo Strip | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0237 | TDM-0179 | Media Library with categories | B5 Post-download processing | T1 | D / Medium | IN SCOPE |
| F-MED-0238 | B-0528 | Converter device presets | B5 Post-download processing | T2 | F / Low | IN SCOPE |
| F-MED-0239 | B-0530 | FFmpeg command templates | B5 Post-download processing | T2 | C / High | IN SCOPE |
| F-MED-0240 | B-0531 | Sound editor add-on | B5 Post-download processing | T2 | F / Low | IN SCOPE |
| F-MED-0241 | B-0534 | Tags per download with OS search | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-MED-0242 | B-0535 | Add tagged downloads to music playlists | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-MED-0243 | B-0584 | Quick Look preview | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-MED-0244 | B-0586 | DLNA / UPnP send and media server | B5 Post-download processing | T2 | D / Low | IN SCOPE |
| F-MED-0245 | X-0013 | In-app FFmpeg installer | B5 Post-download processing | T2 | C / Medium | IN SCOPE |
| F-MED-0246 | B-0529 | Hardware transcode and edit on export | B5 Post-download processing | T3 | D / Low | IN SCOPE |
| F-MED-0247 | B-0533 | Metadata refresh of an existing library | B5 Post-download processing | T3 | D / Low | IN SCOPE |
| F-MED-0248 | B-0537 | Media-server naming presets | B5 Post-download processing | T3 | A / Low | IN SCOPE |
| F-MED-0249 | B-0585 | Cast to Chromecast-class devices | B5 Post-download processing | T3 | E / Low | IN SCOPE |
| F-MED-0250 | S-0014 | Skip duplicate stream manifests in the media sniffer | B3 Media and stream download | T2 | C / Medium | IN SCOPE |
| F-MED-0251 | S-0015 | Minimum media size threshold for sniffed video (XDM default 1024 KB) | B3 Media and stream download | T2 | C / Medium | IN SCOPE |
| F-MED-0252 | S-0016 | Optional external format resolver (yt-dlp) installed on request from its officia | B3 Media and stream download | T2 | C / Medium | IN SCOPE |
| F-MED-0253 | S-0021 | HLS playlist capture by an injected page hook script | B3 Media and stream download | T2 | C / Medium | IN SCOPE |
| F-MED-0254 | S-0042 | Mark as watched on the site | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0255 | S-0043 | Resume from saved metadata | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0256 | S-0044 | Extractor allow / deny list | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0257 | S-0046 | Per-site "currently broken" status | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0258 | S-0048 | In-process embedding API with hooks | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0259 | S-0049 | Pin or roll back the engine version | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0260 | S-0050 | Random playlist order | B3 Media and stream download | T3 | A / Medium | IN SCOPE |
| F-MED-0261 | S-0084 | RTSP stream retrieval through libcurl | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-MED-0262 | S-0089 | Media transcoding of downloaded torrent content (BiglyBT) | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-MED-0263 | S-0090 | DLNA browsing and sending to devices (BiglyBT) | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |

### MSC

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-MSC-0001 | B-0562 | Antivirus scan hook | B5 Post-download processing | T2 | C / Low | DEFERRED (dedicated security research, § |
| F-MSC-0002 | B-0566 | Community opinions on files | B5 Post-download processing | T2 | D / Low | DEFERRED (dedicated security research, § |
| F-MSC-0003 | C-0398 | VirusTotal hash lookup | C6 Security and privacy | T1 | E / Low | DEFERRED (dedicated security research, § |
| F-MSC-0004 | C-0395 | Virus-scan hook after download | C6 Security and privacy | T2 | C / Medium | DEFERRED (dedicated security research, § |
| F-MSC-0005 | C-0396 | Scanner presets | C6 Security and privacy | T2 | D / Low | DEFERRED (dedicated security research, § |
| F-MSC-0006 | C-0397 | Multi-antivirus opinion check | C6 Security and privacy | T2 | F / Low | DEFERRED (dedicated security research, § |
| F-MSC-0007 | C-0399 | Community file opinions | C6 Security and privacy | T2 | D / Low | DEFERRED (dedicated security research, § |
| F-MSC-0008 | ODM-1368 | Firebase Cloud Messaging + Installations + DataTransport | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-MSC-0009 | C-0477 | Banner ad | C9 Monetisation and distribu | T0 | D / Medium | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0010 | C-0478 | Full-screen interstitial ads | C9 Monetisation and distribu | T0 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0011 | C-0479 | Ad networks and SDKs | C9 Monetisation and distribu | T0 | D / Medium | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0012 | C-0481 | Store flags: "Contains ads" and "In-app purchases" | C9 Monetisation and distribu | T0 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0013 | C-0484 | One-time remove-ads purchase | C9 Monetisation and distribu | T0 | D / Medium | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0014 | C-0485 | What ADM Pro gates | C9 Monetisation and distribu | T0 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0015 | C-0495 | Purchase restore across devices | C9 Monetisation and distribu | T0 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0016 | C-0499 | One-time price benchmarks | C9 Monetisation and distribu | T0 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0017 | C-0505 | Store distribution channels | C9 Monetisation and distribu | T0 | D / Low | NOT A FEATURE — NOT A FEATURE (claim or  |
| F-MSC-0018 | C-0508 | Separate legacy build line | C9 Monetisation and distribu | T0 | D / Medium | IN SCOPE |
| F-MSC-0019 | C-0510 | Sibling build outside the store | C9 Monetisation and distribu | T0 | F / Low | NOT A FEATURE — NOT A FEATURE (claim or  |
| F-MSC-0020 | C-0511 | Store-policy exclusions | C9 Monetisation and distribu | T0 | D / Medium | IN SCOPE |
| F-MSC-0021 | C-0512 | Subscription options for ad removal | C9 Monetisation and distribu | T0 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0022 | C-0513 | Billing through Play and Huawei | C9 Monetisation and distribu | T0 | D / Medium | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0023 | C-0514 | Store fallback message | C9 Monetisation and distribu | T0 | D / Medium | IN SCOPE |
| F-MSC-0024 | C-0515 | Rate-this-app link | C9 Monetisation and distribu | T0 | D / Medium | EXCLUDED — EXCLUDED (channel: no Google  |
| F-MSC-0025 | C-0480 | Ad area reused for download info | C9 Monetisation and distribu | T1 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0026 | C-0482 | Ad-free free product | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0027 | C-0483 | Hidden ad fraud and bundled adware | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0028 | C-0486 | Separate paid app package | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0029 | C-0487 | What 1DM+ gates | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0030 | C-0488 | What Loader Droid Pro gates | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0031 | C-0489 | What DAP premium gates | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0032 | C-0491 | Other premium gates on Android | C9 Monetisation and distribu | T1 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0033 | C-0493 | Play licence check | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0034 | C-0494 | Serial-number registration | C9 Monetisation and distribu | T1 | D / Medium | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0035 | C-0496 | Refund window | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0036 | C-0501 | Subscription for a server-side service | C9 Monetisation and distribu | T1 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0037 | C-0504 | Donation / sponsorship option | C9 Monetisation and distribu | T1 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0038 | C-0506 | Off-Play distribution | C9 Monetisation and distribu | T1 | D / Low | IN SCOPE |
| F-MSC-0039 | C-0507 | Open-source licensing | C9 Monetisation and distribu | T1 | D / Medium | IN SCOPE |
| F-MSC-0040 | C-0509 | Lite edition | C9 Monetisation and distribu | T1 | D / Low | IN SCOPE |
| F-MSC-0041 | ODM-0036 | Hide VPN offer | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0042 | ODM-1284 | Are you tired of waiting for ads to finish or maybe you'd like to support develo | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0043 | ODM-1285 | VPN not connected, click here to Install NordVPN and download torrents and other | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0044 | ODM-1286 | You may try a vpn to access the website | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0045 | ODM-1287 | Remote banner system (banner_details table) | C9 Monetisation and distribu | T1 | F / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0046 | ODM-1290 | It would really help me to continue development and support of the app if you to | C9 Monetisation and distribu | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-MSC-0047 | X-0025 | Android edition sharing the desktop engine in one repository | C9 Monetisation and distribu | T1 | A / Low | IN SCOPE |
| F-MSC-0048 | C-0490 | What Folx PRO gates | C9 Monetisation and distribu | T2 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0049 | C-0492 | Feature reserved for registered copies | C9 Monetisation and distribu | T2 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0050 | C-0497 | Time-limited full trial | C9 Monetisation and distribu | T2 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0051 | C-0498 | Licence tiers | C9 Monetisation and distribu | T2 | D / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0052 | C-0500 | Regional resellers and local payment methods | C9 Monetisation and distribu | T2 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0053 | C-0502 | Membership tiers that remove ads and unlock speed | C9 Monetisation and distribu | T2 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0054 | C-0503 | Paid add-on tiers: antivirus, converter, VPN | C9 Monetisation and distribu | T3 | E / Low | OUT OF CURRENT SCOPE (payment, §25) |
| F-MSC-0055 | R-0120 | Managed configurations: administrator-set download policies | NEW: Enterprise and managed- | T4 | D / Low | IN SCOPE |
| F-MSC-0056 | R-0121 | Feedback to the management console through keyed app states | NEW: Enterprise and managed- | T4 | D / Low | IN SCOPE |
| F-MSC-0057 | S-0012 | In-app resource search across sites with recommendations | B4 Site and content capture | T1 | E / Low | IN SCOPE |
| F-MSC-0058 | S-0031 | Release ships a dependency inventory, licence texts and SPDX SBOM | C9 Monetisation and distribu | T2 | A / Medium | IN SCOPE |
| F-MSC-0059 | S-0075 | Site opt-out list | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |

### NET

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-NET-0001 | A-0222 | Wi-Fi-only downloading | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0002 | A-0223 | Wait for Wi-Fi above a file size | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0003 | A-0225 | Per-download allowed network type | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0004 | A-0232 | Switch Wi-Fi on/off from the app | A3 Network | T0 | D / Medium | EXCLUDED — EXCLUDED (infeasible) |
| F-NET-0005 | A-0237 | HTTP/HTTPS proxy with authentication | A3 Network | T0 | C / Low | IN SCOPE |
| F-NET-0006 | A-0246 | Per-download proxy | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0007 | A-0248 | Proxy manager with multiple proxies | A3 Network | T0 | D / Low | IN SCOPE |
| F-NET-0008 | A-0268 | Custom User-Agent for downloads | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0009 | A-0269 | Mobile / desktop User-Agent choice | A3 Network | T0 | C / Medium | IN SCOPE |
| F-NET-0010 | A-0270 | Per-download User-Agent | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0011 | A-0271 | User-Agent presets / switcher | A3 Network | T0 | C / Low | IN SCOPE |
| F-NET-0012 | A-0272 | Custom request headers | A3 Network | T0 | C / Low | IN SCOPE |
| F-NET-0013 | A-0275 | Browser-session cookies for login-required sites | A3 Network | T0 | D / Medium | IN SCOPE |
| F-NET-0014 | A-0226 | Unmetered-only global rule | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0015 | A-0227 | Per-download unmetered-only flag | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0016 | A-0228 | Interrupt on metered networks | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0017 | A-0229 | Cellular prompt (once / always / never) | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0018 | A-0230 | Roaming control | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0019 | A-0231 | Large-file alert on mobile data | A3 Network | T1 | E / Low | IN SCOPE |
| F-NET-0020 | A-0233 | Wi-Fi lock | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0021 | A-0234 | Multi-network boost (Wi-Fi + cellular + Ethernet) | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0022 | A-0235 | Bind to interface or source address | A3 Network | T1 | A / Medium | IN SCOPE |
| F-NET-0023 | A-0236 | Split requests across several interfaces | A3 Network | T1 | E / Low | IN SCOPE |
| F-NET-0024 | A-0238 | SOCKS5 proxy | A3 Network | T1 | C / Medium | IN SCOPE |
| F-NET-0025 | A-0239 | SOCKS4 / SOCKS4a proxy | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0026 | A-0240 | Per-protocol proxy and proxy types | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0027 | A-0241 | PAC script | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0028 | A-0242 | Use system proxy | A3 Network | T1 | C / Medium | IN SCOPE |
| F-NET-0029 | A-0243 | Proxy bypass list | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0030 | A-0244 | Proxy authentication schemes | A3 Network | T1 | A / Medium | IN SCOPE |
| F-NET-0031 | A-0245 | Proxy method (GET or CONNECT tunnel) | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0032 | A-0247 | Scoped proxy (downloads / updates / trackers) | A3 Network | T1 | C / Medium | IN SCOPE |
| F-NET-0033 | A-0250 | Cloud acceleration / compression proxy | A3 Network | T1 | E / Low | IN SCOPE |
| F-NET-0034 | A-0255 | Custom DNS servers | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0035 | A-0256 | DNS-over-HTTPS (DoH) | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0036 | A-0257 | DNS-over-TLS (DoT) | A3 Network | T1 | F / Low | IN SCOPE |
| F-NET-0037 | A-0258 | Asynchronous DNS toggle | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0038 | A-0259 | IPv6 support and dual-stack racing | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0039 | A-0260 | Force IPv4 / disable IPv6 | A3 Network | T1 | C / Medium | IN SCOPE |
| F-NET-0040 | A-0261 | TLS 1.3 and minimum TLS version | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0041 | A-0262 | CA bundle and certificate verification | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0042 | A-0264 | TLS client certificate (mTLS) | A3 Network | T1 | A / Medium | IN SCOPE |
| F-NET-0043 | A-0266 | Browser TLS-fingerprint imitation | A3 Network | T1 | A / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0044 | A-0267 | Own TLS 1.3 stack for old Android | A3 Network | T1 | E / Low | IN SCOPE |
| F-NET-0045 | A-0273 | Referer field | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0046 | A-0274 | Authorization only after challenge | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0047 | A-0277 | Load / save cookie files | A3 Network | T1 | A / Medium | IN SCOPE |
| F-NET-0048 | A-0278 | Cookie import via external-browser login | A3 Network | T1 | F / Low | IN SCOPE |
| F-NET-0049 | A-0280 | Per-site cookie generation via WebView login | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0050 | A-0283 | Saved site logins list | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0051 | A-0284 | Per-download credentials | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0052 | A-0286 | Basic auth without password | A3 Network | T1 | F / Low | IN SCOPE |
| F-NET-0053 | A-0287 | Global HTTP user/password and URI credentials | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0054 | A-0288 | netrc credentials file | A3 Network | T1 | A / Medium | IN SCOPE |
| F-NET-0055 | A-0290 | Auth detection and 401/403 prompt | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0056 | FLD-0050 | Apply proxy now or on restart | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0057 | FLD-0054 | First-run Wi-Fi-only choice | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0058 | ODM-0085 | Proxy provider | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0059 | ODM-0089 | Proxy username | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0060 | ODM-0386 | Use proxy | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0061 | ODM-0650 | Type | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0062 | ODM-1000 | Wifi data | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0063 | ODM-1002 | Count data used by all applications instead of just %s | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0064 | ODM-1003 | Subscriber ID | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0065 | ODM-1004 | Data usage has exceeded the limit in current session. To fix it disable the limi | A3 Network | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-NET-0066 | ODM-1135 | Auto connect custom DNS when browser starts | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0067 | ODM-1136 | Disconnect custom DNS when app closes | A3 Network | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-NET-0068 | ODM-1338 | IDMVpnService | A3 Network | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-NET-0069 | TDM-0008 | Network mode: User Defined | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0070 | TDM-0009 | User Defined Networks chooser | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0071 | TDM-0010 | Enable Wifi and Mobile (system settings shortcut) | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0072 | TDM-0021 | Use Only Wifi on Auto-Retry | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0073 | TDM-0024 | Keep Wifi On during Sleep (system shortcut) | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0074 | TDM-0141 | Prompt to enable multi-network boost | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0075 | TDM-0144 | Disallow cellular background usage | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0076 | TTL-0024 | Wi-Fi SSID whitelist | A3 Network | T1 | D / Medium | IN SCOPE |
| F-NET-0077 | A-0249 | Use the originating browser's proxy | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0078 | A-0253 | Dial-up / VPN connection management | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0079 | A-0254 | Hang up when done | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0080 | A-0276 | Cookies handed over by browser extension | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0081 | A-0279 | Cookie login with pasted browser export | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0082 | A-0285 | HTTP authentication schemes | A3 Network | T2 | A / Low | IN SCOPE |
| F-NET-0083 | A-0289 | Encrypted site-password manager | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0084 | R-0010 | Separate DNS, connect and read timeouts | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0085 | R-0014 | HSTS cache that upgrades http:// to https:// | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0086 | R-0019 | Request compressed responses and decompress on the fly | A3 Network | T2 | D / Low | IN SCOPE |
| F-NET-0087 | R-0027 | Alt-Svc cache for alternative endpoints (HTTP/3 discovery) | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0088 | R-0029 | Bearer token as a first-class credential (per host or per task) | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0089 | R-0030 | Automatic choice of the strongest offered HTTP auth scheme | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0090 | R-0031 | Proxy chaining (SOCKS pre-proxy), bypass list and proxy scheme set | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0091 | R-0032 | Host-to-address pinning and connect-to overrides (edge / CDN node selection) | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0092 | R-0035 | TCP keep-alive time and TCP Fast Open switches | A3 Network | T2 | A / Medium | IN SCOPE |
| F-NET-0093 | A-0252 | Fake X-Forwarded-For header | A3 Network | T3 | A / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0094 | A-0265 | Certificate pinning | A3 Network | T3 | E / Low | IN SCOPE |
| F-NET-0095 | A-0281 | Cookies from an installed browser profile | A3 Network | T3 | A / Medium | IN SCOPE |
| F-NET-0096 | A-0291 | Site login with 2FA | A3 Network | T3 | A / Medium | IN SCOPE |
| F-NET-0097 | R-0051 | Per-source API key / access-token store | A3 Network | T3 | D / Low | IN SCOPE |
| F-NET-0098 | R-0048 | OAuth 2.0 for native apps: external browser, PKCE mandatory, no embedded WebView | A3 Network | T4 | D / Low | IN SCOPE |
| F-NET-0099 | R-0049 | OAuth redirect URI choices: reverse-domain private scheme or claimed https link | A3 Network | T4 | D / Low | IN SCOPE |
| F-NET-0100 | R-0050 | Device authorization grant with polling rules | A3 Network | T4 | D / Low | IN SCOPE |
| F-NET-0101 | R-0052 | Temporary-credential awareness for signed links | A3 Network | T4 | D / Low | IN SCOPE |
| F-NET-0102 | A-0451 | Automatic IP reconnect | A5 Cloud, hosters, debrid, r | T2 | C / High | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0103 | A-0452 | Reconnect timing and retries | A5 Cloud, hosters, debrid, r | T2 | C / High | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0104 | A-0453 | External IP check | A5 Cloud, hosters, debrid, r | T2 | C / Medium | IN SCOPE |
| F-NET-0105 | A-0454 | Reconnect methods and wizard | A5 Cloud, hosters, debrid, r | T2 | C / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0106 | B-0728 | Reconnect wizard | B7 Hoster/account and captch | T2 | C / High | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0107 | B-0730 | Reconnect control from scheduler and API | B7 Hoster/account and captch | T2 | C / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-NET-0108 | FDM-0197 | Default User-Agent imitates Chrome on Android | A3 Network | T1 | D / Low | IN SCOPE |
| F-NET-0109 | S-0051 | Credential helper command | A3 Network | T3 | A / Medium | IN SCOPE |
| F-NET-0110 | S-0080 | Captive-portal network state from the platform (hold downloads until login) | A3 Network | T4 | A / Medium | IN SCOPE |
| F-NET-0111 | S-0107 | User-Agent preset that imitates a specific vendor's own client to obtain its acc | A3 Network | T2 | C / Medium | EXCLUDED — restricted or infeasible (D-0 |

### PLG

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-PLG-0001 | B-0668 | JavaScript extension system | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-PLG-0002 | B-0669 | In-app extension store | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-PLG-0003 | B-0670 | Extension developer mode | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-PLG-0004 | B-0672 | Feature Packs | B6 Scheduling and automation | T1 | D / Low | IN SCOPE |
| F-PLG-0005 | B-0671 | Sandboxed plugin marketplace | B6 Scheduling and automation | T2 | A / Medium | DEFERRED (dedicated security research, § |
| F-PLG-0006 | B-0673 | Site add-ons | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-PLG-0007 | B-0674 | Built-in extension modules | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-PLG-0008 | B-0675 | Addon / plugin frameworks in server-type managers | B6 Scheduling and automation | T2 | D / Low | UMBRELLA HEADER — split into S-0093, S-0 |
| F-PLG-0009 | X-0002 | Info Bar extension | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-PLG-0010 | X-0003 | Chat extension | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-PLG-0011 | X-0004 | Translator extension | B6 Scheduling and automation | T2 | C / High | IN SCOPE |
| F-PLG-0012 | S-0093 | pyLoad addon framework | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-PLG-0013 | S-0094 | Deluge plugin framework (AutoAdd, Blocklist, Execute, Extractor, Label, Notifica | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |
| F-PLG-0014 | S-0095 | BiglyBT plugin framework | B6 Scheduling and automation | T2 | D / Low | IN SCOPE |

### PRO

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-PRO-0001 | A-0149 | HTTP / HTTPS | A2 Protocols and sources | T0 | D / Medium | IN SCOPE |
| F-PRO-0002 | A-0156 | HLS (m3u8) as a download protocol | A2 Protocols and sources | T0 | A / Medium | IN SCOPE |
| F-PRO-0003 | A-0157 | MPEG-DASH (mpd) as a download protocol | A2 Protocols and sources | T0 | A / Medium | IN SCOPE |
| F-PRO-0004 | A-0208 | file: and content: URIs | A2 Protocols and sources | T0 | D / Medium | IN SCOPE |
| F-PRO-0005 | A-0150 | HTTP/1.1 keep-alive | A2 Protocols and sources | T1 | D / Medium | IN SCOPE |
| F-PRO-0006 | A-0151 | HTTP/1.1 pipelining | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0007 | A-0154 | Content decoding gzip / deflate / Brotli | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0008 | A-0155 | No-cache request headers | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0009 | A-0158 | M3U playlists as link sources | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0010 | A-0159 | FTP | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0011 | A-0160 | FTP passive / active mode | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0012 | A-0161 | FTP transfer type binary / ASCII | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0013 | A-0162 | FTP control-connection reuse | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0014 | A-0163 | FTP login / anonymous defaults | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0015 | A-0164 | FTPS (explicit and implicit TLS) | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0016 | A-0166 | SFTP | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0017 | A-0167 | SSH host-key pinning | A2 Protocols and sources | T1 | D / Medium | IN SCOPE |
| F-PRO-0018 | A-0171 | SMB / CIFS | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0019 | A-0178 | Metalink v3 and v4 files | A2 Protocols and sources | T1 | C / Low | IN SCOPE |
| F-PRO-0020 | A-0179 | Auto-follow downloaded Metalink | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0021 | A-0180 | Metalink variant filters | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0022 | A-0181 | Metalink protocol preference | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0023 | A-0182 | Metalink base URI | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0024 | A-0183 | Metalink/HTTP (RFC 6249) | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0025 | A-0184 | Metalink signatures and P2P links | A2 Protocols and sources | T1 | E / Low | UMBRELLA HEADER — split into S-0091, S-0 |
| F-PRO-0026 | A-0185 | ed2k links and transfers | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0027 | A-0202 | Tor / .onion downloads | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0028 | A-0203 | I2P / eepsite downloads | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0029 | A-0206 | data: URLs | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0030 | A-0207 | blob: URLs | A2 Protocols and sources | T1 | F / Low | IN SCOPE |
| F-PRO-0031 | A-0220 | Embedded aria2 engine | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0032 | A-0221 | Embedded libcurl engine | A2 Protocols and sources | T1 | D / Low | IN SCOPE |
| F-PRO-0033 | A-0152 | HTTP/2 | A2 Protocols and sources | T4 | D / Low | IN SCOPE |
| F-PRO-0034 | A-0165 | FTP site browser / recursive folder download | A2 Protocols and sources | T2 | D / Medium | IN SCOPE |
| F-PRO-0035 | A-0175 | MMS | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0036 | A-0176 | RTSP | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0037 | A-0177 | RTMP | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0038 | A-0188 | thunder:// link handler | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0039 | A-0193 | NNTP binary download | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0040 | A-0194 | NZB files | A2 Protocols and sources | T2 | E / Low | IN SCOPE |
| F-PRO-0041 | R-0017 | FTP extras: wildcard globbing, symlink handling, permission preservation, implic | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0042 | R-0021 | Long-tail protocol set of a general transfer library | A2 Protocols and sources | T2 | A / Medium | ALIAS / RETIRED — MERGED INTO A-0174 (D- |
| F-PRO-0043 | R-0033 | Per-task HTTP version forcing with or without fallback | A2 Protocols and sources | T2 | A / Medium | IN SCOPE |
| F-PRO-0044 | R-0037 | Directory mirror between a server and local storage with segmented per-file tran | A2 Protocols and sources | T2 | D / Low | IN SCOPE |
| F-PRO-0045 | A-0153 | HTTP/3 over QUIC | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0046 | A-0168 | SFTP authentication methods | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0047 | A-0169 | SCP | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0048 | A-0170 | WebDAV | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0049 | A-0172 | NFS | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0050 | A-0173 | rsync | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0051 | A-0174 | Long-tail libcurl protocols | A2 Protocols and sources | T3 | D / Low | UMBRELLA HEADER — split into S-0081, S-0 |
| F-PRO-0052 | A-0186 | Kad (eMule Kademlia) | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0053 | A-0187 | ed2k server search | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0054 | A-0189 | Gnutella / Gnutella2 | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0055 | A-0190 | Soulseek | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0056 | A-0191 | Direct Connect (NMDC / ADC) | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0057 | A-0192 | Advanced DC features | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0058 | A-0195 | yEnc / uuencode decoding | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0059 | A-0196 | PAR2 repair and auto-unpack | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0060 | A-0197 | NZB automation (RSS, indexer search) | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0061 | A-0198 | IPFS via HTTP gateway | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0062 | A-0199 | IPFS trustless (verified) retrieval | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0063 | A-0200 | IPFS native node on device | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0064 | A-0201 | IPNS names | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0065 | A-0204 | Gemini | A2 Protocols and sources | T3 | F / Low | IN SCOPE |
| F-PRO-0066 | A-0205 | Gopher | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0067 | A-0209 | Amazon S3 and S3-compatible stores | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0068 | A-0210 | Azure Blob Storage | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0069 | A-0211 | Google Cloud Storage | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0070 | A-0212 | rclone as universal backend | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0071 | A-0213 | Git clone / fetch | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0072 | A-0214 | Git LFS | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0073 | A-0215 | OCI / Docker registry pulls | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0074 | A-0216 | Package registries | A2 Protocols and sources | T3 | F / Low | IN SCOPE |
| F-PRO-0075 | A-0217 | Podcast / RSS enclosures | A2 Protocols and sources | T3 | F / Low | IN SCOPE |
| F-PRO-0076 | A-0218 | Email attachments (IMAP/POP3) | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0077 | A-0219 | DLNA / UPnP media-server pull | A2 Protocols and sources | T3 | E / Low | IN SCOPE |
| F-PRO-0078 | A-0292 | Built-in torrent client | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0079 | A-0293 | Add .torrent file / URL | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0080 | A-0294 | Magnet links with metadata download | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0081 | A-0306 | Mainline DHT (BEP 5) | A4 Torrent/P2P | T0 | A / Low | IN SCOPE |
| F-PRO-0082 | A-0310 | Local Peer Discovery (LSD) | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0083 | A-0316 | Default / auto-added tracker list | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0084 | A-0322 | Manual announce | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0085 | A-0326 | uTP and transport preference | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0086 | A-0327 | Protocol encryption (MSE/PE) | A4 Torrent/P2P | T0 | A / Low | IN SCOPE |
| F-PRO-0087 | A-0328 | UPnP / NAT-PMP / PCP port mapping | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0088 | A-0329 | Listening port control | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0089 | A-0334 | Anonymous mode | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0090 | A-0338 | Connection and slot limits | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0091 | A-0343 | File and folder selection | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0092 | A-0344 | Search and sort inside the file list | A4 Torrent/P2P | T0 | D / High | IN SCOPE |
| F-PRO-0093 | A-0347 | Sequential download | A4 Torrent/P2P | T0 | A / Low | IN SCOPE |
| F-PRO-0094 | A-0352 | Force check (recheck) | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0095 | C-0256 | Separate torrent folder | C4 File management and stora | T0 | D / Medium | IN SCOPE |
| F-PRO-0096 | A-0363 | Watched folders | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0097 | A-0370 | Torrent queueing | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0098 | A-0374 | Global upload / download limits | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0099 | A-0375 | Upload speed for seeding | A4 Torrent/P2P | T0 | D / Low | IN SCOPE |
| F-PRO-0100 | A-0380 | Enable / disable seeding and scope | A4 Torrent/P2P | T0 | C / Medium | IN SCOPE |
| F-PRO-0101 | A-0381 | Share-ratio limit | A4 Torrent/P2P | T0 | A / Low | IN SCOPE |
| F-PRO-0102 | A-0382 | Seeding time limit and limit actions | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0103 | A-0387 | Filters for Torrents and Seeding | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0104 | A-0388 | Settings > Torrent section | A4 Torrent/P2P | T0 | D / Low | IN SCOPE |
| F-PRO-0105 | A-0389 | Left-menu quick torrent options | A4 Torrent/P2P | T0 | D / Low | IN SCOPE |
| F-PRO-0106 | A-0390 | Torrent properties window | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0107 | A-0391 | Site Manager profiles for torrents | A4 Torrent/P2P | T0 | D / Low | IN SCOPE |
| F-PRO-0108 | A-0392 | Torrent statistics and peer views | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0109 | A-0395 | File-type and magnet association switches | A4 Torrent/P2P | T0 | A / Medium | IN SCOPE |
| F-PRO-0110 | ADM-0134 | Properties window: Total size | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0111 | ADM-0140 | Properties window: Upload | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0112 | ADM-0144 | Properties window: Availability | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0113 | ADM-0148 | Properties window: Selected files | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0114 | ADM-0149 | Properties window: Pieces | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0115 | ADM-0150 | Properties window: Piece size | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0116 | ADM-0160 | Properties window: Creation time | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0117 | ADM-0164 | Properties window: Hash sum | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0118 | ADM-0165 | Properties window: Comment | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0119 | ADM-0166 | Properties window: Created in app | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0120 | ADM-0169 | Properties window: trackers | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0121 | ADM-0204 | Settings > Torrent: Download torrents | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0122 | ADM-0216 | Settings > Torrent: Remove added torrents | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0123 | ADM-0226 | Settings > Torrent: Incoming connections | A4 Torrent/P2P | T0 | D / Medium | IN SCOPE |
| F-PRO-0124 | ADM-0236 | Torrent status: checking files | A4 Torrent/P2P | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-PRO-0125 | ADM-0237 | Torrent status: torrent error | A4 Torrent/P2P | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-PRO-0126 | A-0295 | Add by bare info-hash | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0127 | A-0296 | Auto-follow downloaded .torrent | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0128 | A-0297 | Magnet metadata options | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0129 | A-0299 | BitTorrent v2 and hybrid torrents (BEP 52) | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0130 | A-0300 | Private torrents (BEP 27) | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0131 | A-0302 | Web seeding (BEP 19 / BEP 17) | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0132 | A-0303 | WebTorrent (WebRTC peers) | A4 Torrent/P2P | T1 | C / Medium | IN SCOPE |
| F-PRO-0133 | A-0305 | Swarm merging | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0134 | A-0307 | DHT tuning options | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0135 | A-0308 | Vuze DHT (second DHT) | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0136 | A-0309 | Peer Exchange (PEX) toggle | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0137 | A-0313 | Swarm discoveries | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0138 | A-0314 | Multi-tracker tiers and UDP trackers | A4 Torrent/P2P | T1 | A / Low | IN SCOPE |
| F-PRO-0139 | A-0315 | Edit trackers per torrent | A4 Torrent/P2P | T1 | A / Low | IN SCOPE |
| F-PRO-0140 | A-0317 | Fetch tracker list from URL / subscription | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0141 | A-0318 | Always contact all trackers | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0142 | A-0320 | Tracker timing options | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0143 | A-0321 | Report external IP to trackers | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0144 | A-0323 | Tracker status filter | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0145 | A-0331 | Proxy for peers and trackers | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0146 | A-0335 | IP filter / blocklists | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0147 | A-0339 | Peer-request speed threshold | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0148 | A-0341 | QoS / ToS / DSCP marking | A4 Torrent/P2P | T1 | C / Medium | IN SCOPE |
| F-PRO-0149 | A-0342 | Peer ID / client spoofing | A4 Torrent/P2P | T1 | C / Medium | EXCLUDED — restricted or infeasible (D-0 |
| F-PRO-0150 | A-0345 | File and folder priorities | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0151 | A-0346 | Change selection and priority mid-download | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0152 | A-0348 | First and last piece priority | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0153 | A-0349 | Streaming while downloading | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0154 | A-0350 | Rename files inside a torrent | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0155 | A-0351 | Remove unselected files on completion | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0156 | A-0353 | Verification options | A4 Torrent/P2P | T1 | A / Low | IN SCOPE |
| F-PRO-0157 | A-0354 | Fast resume data | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0158 | A-0355 | Disk pre-allocation for torrents | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0159 | A-0356 | Incomplete-download handling | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0160 | A-0357 | Move on completion / move storage | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0161 | A-0359 | SAF / SD-card storage for torrents | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0162 | A-0360 | Categories with save paths | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0163 | A-0361 | Tags / labels | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0164 | A-0364 | Add-torrent dialog options | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0165 | A-0365 | .torrent file archiving | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0166 | A-0366 | Safe torrent removal | A4 Torrent/P2P | T1 | C / Medium | IN SCOPE |
| F-PRO-0167 | A-0367 | Stop torrent at zero speed | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0168 | A-0368 | Max open files | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0169 | A-0371 | Force start | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0170 | A-0372 | Seeding items detached from the download limit | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0171 | A-0373 | Pause / resume whole session | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0172 | A-0377 | Granular limits (torrent / tag / peer / network) | A4 Torrent/P2P | T1 | A / Low | IN SCOPE |
| F-PRO-0173 | A-0379 | Free-tier speed cap (anti-feature) | A4 Torrent/P2P | T1 | E / Low | EXCLUDED — EXCLUDED (non-goal) |
| F-PRO-0174 | A-0384 | Seed mode and share mode | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0175 | A-0386 | Torrent creation | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0176 | A-0398 | RSS auto-download (broadcatching) | A4 Torrent/P2P | T1 | A / Medium | IN SCOPE |
| F-PRO-0177 | A-0399 | In-app torrent search | A4 Torrent/P2P | T1 | A / Medium | EXCLUDED — EXCLUDED (non-goal) |
| F-PRO-0178 | A-0401 | Cloud / video-site search integration | A4 Torrent/P2P | T1 | E / Low | IN SCOPE |
| F-PRO-0179 | A-0408 | Licensed content portal | A4 Torrent/P2P | T1 | E / Low | IN SCOPE |
| F-PRO-0180 | A-0409 | Built-in browser, file manager and Wi-Fi transfer in a torrent app | A4 Torrent/P2P | T1 | F / Low | IN SCOPE |
| F-PRO-0181 | A-0410 | Completion hook after hash check | A4 Torrent/P2P | T1 | D / Low | IN SCOPE |
| F-PRO-0182 | A-0411 | Wi-Fi-only and network/battery rules for torrents | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0184 | FLD-0072 | Per-feed storage path | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0185 | FLD-0075 | Remove old feed items | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0186 | ODM-0091 | Disable torrent support | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0187 | ODM-0093 | Use random port | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0188 | ODM-0094 | Set port number | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0189 | ODM-0099 | Display peer info | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0190 | ODM-0100 | Automatically add trackers to duplicate torrents | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0191 | ODM-0101 | Validate HTTPS tracker certificates | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0192 | ODM-0105 | Enable μTP | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0193 | ODM-0109 | Make folder view the default view for torrent file selection | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0194 | ODM-0114 | Maximum number of connections | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0195 | ODM-0115 | Maximum number of peers | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0196 | ODM-0118 | Separate disk thread | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0197 | ODM-0119 | Verify pieces from memory: largest piece | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0198 | ODM-0120 | Merge disk writes: buffer size | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0199 | ODM-0463 | Remove leftover part files | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0200 | ODM-0708 | Pause | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0201 | ODM-0709 | Sort | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0202 | ODM-0710 | Sort: Default | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0203 | ODM-0711 | Sort: Name desc | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0204 | ODM-0712 | Sort: Name asc | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0205 | ODM-0713 | Sort: Size desc | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0206 | ODM-0714 | Sort: Size asc | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0207 | ODM-0716 | Sort: Progress asc | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0208 | ODM-0720 | Copy magnet link | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0209 | ODM-0721 | Save torrent file | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0210 | ODM-0783 | Torrents | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0211 | ODM-0811 | Pick torrent | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0212 | ODM-0859 | Select files | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0213 | ODM-0982 | Select all | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0214 | ODM-0983 | Search file names | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0215 | ODM-0987 | Files | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0216 | ODM-0990 | Do you want to add trackers to existing download? | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0217 | ODM-0993 | Download finished before your file changes were applied | A4 Torrent/P2P | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-PRO-0218 | TTL-0066 | Export / import feeds | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0219 | A-0301 | SSL torrents | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0220 | A-0304 | I2P torrents | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0221 | A-0311 | Tracker exchange (lt_trackers) | A4 Torrent/P2P | T2 | A / Low | IN SCOPE |
| F-PRO-0222 | A-0312 | NAT hole punching (BEP 55) | A4 Torrent/P2P | T2 | A / Low | IN SCOPE |
| F-PRO-0223 | A-0319 | Tracker health checks / probing | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0224 | A-0324 | Embedded tracker | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0225 | A-0325 | Cookies for tracker / site downloads | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0226 | A-0330 | IPv6 peers, trackers and DHT | A4 Torrent/P2P | T2 | A / Low | IN SCOPE |
| F-PRO-0227 | A-0332 | Network interface / IP binding (VPN binding) | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0228 | A-0333 | VPN detection and integration | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0229 | A-0336 | Peer banning | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0230 | A-0337 | Tor for metadata traffic | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0231 | A-0340 | Tracker / web-seed security options | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0232 | A-0362 | Automatic torrent management | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0233 | A-0369 | Disk I/O tuning | A4 Torrent/P2P | T2 | C / Low | IN SCOPE |
| F-PRO-0234 | A-0376 | Alternative limits and bandwidth scheduler | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0235 | A-0378 | Capacity limits (overall transfer caps) | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0236 | A-0383 | Super-seeding (BEP 16) | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0237 | A-0385 | Upload slot and choking policy | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0238 | A-0393 | Deep swarm diagnostics | A4 Torrent/P2P | T2 | A / Low | IN SCOPE |
| F-PRO-0239 | A-0394 | GeoIP peer flags and hostnames | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0240 | A-0396 | Power management while torrents are active | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0241 | A-0397 | Process memory priority | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0242 | A-0400 | Publishing feeds | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0243 | A-0402 | Decentralized chat, ratings and comments | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0244 | A-0403 | Channels (chat, link sharing, forums) | A4 Torrent/P2P | T2 | E / Low | IN SCOPE |
| F-PRO-0245 | A-0404 | Content replication plugin | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0246 | A-0405 | Media conversion and device casting | A4 Torrent/P2P | T2 | D / Low | UMBRELLA HEADER — split into S-0089, S-0 |
| F-PRO-0247 | A-0406 | Plugin architecture | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0248 | A-0407 | Paid add-ons bundle (anti-feature) | A4 Torrent/P2P | T2 | E / Low | EXCLUDED — EXCLUDED (non-goal) |
| F-PRO-0249 | A-0298 | Magnet file-index selection (BEP 53) | A4 Torrent/P2P | T3 | D / Low | IN SCOPE |
| F-PRO-0250 | R-0122 | Proprietary UDP-based high-speed transfer (Aspera FASP, Signiant) | NEW: Enterprise and managed- | T4 | F / Low | IN SCOPE |
| F-PRO-0251 | R-0123 | Open UDP-based bulk transfer protocols (UDT and successors) | NEW: Enterprise and managed- | T4 | F / Low | IN SCOPE |
| F-PRO-0252 | FDM-0080 | Availability and Last seen complete | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0253 | TTL-0047 | Use custom search app | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0254 | FLD-0071 | Regex filter for feed items | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0255 | FLD-0074 | Feed refresh interval | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0256 | TTL-0062 | RSS refresh interval | A4 Torrent/P2P | T1 | D / Medium | IN SCOPE |
| F-PRO-0257 | S-0052 | Reannounce when IP or port changes | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0258 | S-0053 | Limits against malformed `.torrent` files | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0259 | S-0054 | Custom DHT bootstrap nodes | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0260 | S-0055 | Outgoing connection rate and peer request tuning | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0261 | S-0056 | Start session paused | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0262 | S-0057 | Hashing threads / asynchronous piece hashing | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0263 | S-0058 | Resume-data storage type | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |
| F-PRO-0264 | S-0059 | RSS smart episode filter and repack / proper handling | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0265 | S-0060 | RSS rule cloning and per-feed refresh interval | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0266 | S-0077 | Skip hash check when adding a torrent | A4 Torrent/P2P | T2 | A / Medium | IN SCOPE |
| F-PRO-0267 | S-0078 | Torrent content layout on add (Original / Subfolder / NoSubfolder) | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0268 | S-0079 | Stop condition on add (after metadata received / after files checked) | A4 Torrent/P2P | T2 | D / Low | IN SCOPE |
| F-PRO-0269 | S-0081 | Mail protocols (IMAP/S, POP3/S, SMTP/S) as download sources | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0270 | S-0082 | Directory protocol (LDAP/S) queries as download source | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0271 | S-0083 | MQTT/S topic retrieval | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0272 | S-0085 | TFTP download | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0273 | S-0086 | WebSocket (WS/WSS) transfer | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0274 | S-0087 | Legacy text protocols (DICT, GOPHER/S, TELNET) | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0275 | S-0088 | FILE: URL handling | A2 Protocols and sources | T3 | D / Low | IN SCOPE |
| F-PRO-0276 | S-0091 | Metalink PGP signature verification | A2 Protocols and sources | T1 | E / Low | IN SCOPE |
| F-PRO-0277 | S-0092 | Metalink P2P links (torrent, ed2k, magnet) beside mirrors | A2 Protocols and sources | T1 | E / Low | IN SCOPE |
| F-PRO-0278 | S-0106 | Magnet file-selection window with a timeout; download all files if no choice is  | A4 Torrent/P2P | T2 | C / Medium | IN SCOPE |

### SEC

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-SEC-0001 | C-0368 | No account required | C6 Security and privacy | T0 | D / Low | NOT A FEATURE — NOT A FEATURE (claim or  |
| F-SEC-0002 | C-0369 | Requested permission set | C6 Security and privacy | T0 | D / Medium | IN SCOPE |
| F-SEC-0003 | C-0403 | Storage permission prompt | C6 Security and privacy | T0 | D / Medium | IN SCOPE |
| F-SEC-0004 | C-0404 | Cleartext HTTP allowed | C6 Security and privacy | T0 | D / Medium | IN SCOPE |
| F-SEC-0005 | C-0405 | Advertising identifiers and ad consent | C6 Security and privacy | T0 | D / Medium | EXCLUDED — EXCLUDED (non-goal) |
| F-SEC-0006 | C-0370 | Permission wizard with reasons | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-SEC-0007 | C-0371 | Minimal-permission posture | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-SEC-0008 | C-0372 | Notification permission prompt | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-SEC-0009 | C-0375 | File encryption for private downloads | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-SEC-0010 | C-0376 | Encrypted password vault | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-SEC-0011 | C-0377 | PIN / biometric unlock | C6 Security and privacy | T1 | F / Low | IN SCOPE |
| F-SEC-0012 | C-0378 | Password generator | C6 Security and privacy | T1 | F / Low | IN SCOPE |
| F-SEC-0013 | C-0380 | Encrypted import / export and CSV import | C6 Security and privacy | T1 | F / Low | IN SCOPE |
| F-SEC-0014 | C-0391 | Ignore SSL certificate errors | C6 Security and privacy | T1 | C / Medium | IN SCOPE |
| F-SEC-0015 | C-0392 | Certificate details view | C6 Security and privacy | T1 | D / Medium | IN SCOPE |
| F-SEC-0016 | C-0393 | Custom CA and client certificate | C6 Security and privacy | T1 | D / Low | IN SCOPE |
| F-SEC-0017 | ODM-0257 | Camera access | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0018 | ODM-0258 | Microphone access | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0019 | ODM-0259 | Location Access | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0020 | ODM-0260 | Camera access (Incognito) | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0021 | ODM-0261 | Microphone access (Incognito) | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0022 | ODM-0262 | Location Access (Incognito) | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0023 | ODM-0263 | Allow sites to open new windows | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0024 | ODM-0264 | Allow website to open external apps | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0025 | ODM-0265 | Allow website to open preview dialog | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0026 | ODM-0688 | Search | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0027 | ODM-0689 | Settings | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0028 | ODM-0690 | Delete | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0029 | ODM-0691 | Import | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0030 | ODM-0692 | Export | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0031 | ODM-1045 | Continue without encryption? Passwords and tokens will be in raw format, which i | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-SEC-0032 | ODM-1075 | Lock when Password Manager is paused | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0033 | ODM-1084 | Vault excluded from Android backup | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0034 | ODM-1305 | HIDE_OVERLAY_WINDOWS | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-SEC-0035 | ODM-1307 | MANAGE_EXTERNAL_STORAGE | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-SEC-0036 | ODM-1308 | REQUEST_INSTALL_PACKAGES | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-SEC-0037 | ODM-1311 | READ_PHONE_STATE | C6 Security and privacy | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-SEC-0038 | ODM-1347 | Network security config | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0039 | ODM-1364 | Backup and vault cryptography | C6 Security and privacy | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-SEC-0040 | TDM-0230 | CHANGE_NETWORK_STATE for multi-network use | C6 Security and privacy | T1 | D / Medium | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-SEC-0041 | S-0008 | Archive extraction with entry-path and size / count checks (negative lesson from | B5 Post-download processing | T4 | C / Medium | IN SCOPE |
| F-SEC-0042 | S-0017 | Proxy password kept in memory only, never written to disk | C6 Security and privacy | T2 | C / Medium | IN SCOPE |
| F-SEC-0043 | S-0029 | Remote server HTTPS by default; plain HTTP only by explicit opt-in with warning | C6 Security and privacy | T2 | A / Medium | IN SCOPE |
| F-SEC-0044 | S-0100 | Loopback integration endpoint that refuses web-page origins, non-loopback Host n | C6 Security and privacy | T2 | C / Medium | IN SCOPE |

### SYN

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-SYN-0001 | A-0497 | Export / import an unfinished download | A5 Cloud, hosters, debrid, r | T1 | F / Low | IN SCOPE |
| F-SYN-0002 | A-0499 | Cloud backup and restore of app data | A5 Cloud, hosters, debrid, r | T1 | F / Low | IN SCOPE |
| F-SYN-0003 | A-0500 | Portable session file | A5 Cloud, hosters, debrid, r | T1 | D / Low | IN SCOPE |
| F-SYN-0004 | A-0501 | Cloud-relayed remote control without port forwarding | A5 Cloud, hosters, debrid, r | T1 | C / Medium | IN SCOPE |
| F-SYN-0005 | A-0505 | Upload manager / file sharing | A5 Cloud, hosters, debrid, r | T2 | D / Low | IN SCOPE |
| F-SYN-0006 | A-0502 | LocalSend-compatible LAN transfer | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-SYN-0007 | A-0503 | Nearby Connections transfer | A5 Cloud, hosters, debrid, r | T3 | D / Low | IN SCOPE |
| F-SYN-0008 | A-0504 | Wi-Fi Direct / hotspot HTTP file server | A5 Cloud, hosters, debrid, r | T3 | F / Low | IN SCOPE |
| F-SYN-0009 | X-0024 | Share installed apps offline | A5 Cloud, hosters, debrid, r | T3 | E / Low | IN SCOPE |
| F-SYN-0010 | S-0011 | Multi-device library and task sync (PC, phone, TV, NAS) | A5 Cloud, hosters, debrid, r | T1 | E / Low | IN SCOPE |

### UIX

| Feature ID | our_id | Feature | Category | Tier | Class / conf. | Scope |
|---|---|---|---|---|---|---|
| F-UIX-0001 | ADM-0014 | Main list: List | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0002 | ADM-0016 | Main list: Settings | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0003 | ADM-0042 | Download context menu / action bar: Options | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0004 | ADM-0066 | Options drawer (quick settings): Notifications | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0005 | ADM-0067 | Options drawer (quick settings): Options | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0006 | ADM-0069 | Options drawer (quick settings): Interface | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0007 | ADM-0127 | Properties window: Status | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0008 | ADM-0128 | Properties window: Name | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0009 | ADM-0129 | Properties window: Category | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0010 | ADM-0130 | Properties window: Path | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0011 | ADM-0131 | Properties window: Link | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0012 | ADM-0132 | Properties window: Percent | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0013 | ADM-0133 | Properties window: Size | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0014 | ADM-0135 | Properties window: Downloaded | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0015 | ADM-0136 | Properties window: Remaining | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0016 | ADM-0139 | Properties window: Speed | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0017 | ADM-0141 | Properties window: Download time | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0018 | ADM-0142 | Properties window: Time left | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0019 | ADM-0151 | Properties window: Threads per download | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0020 | ADM-0152 | Properties window: Download speed | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0021 | ADM-0153 | Properties window: Upload speed | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0022 | ADM-0155 | Properties window: Downloading | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0023 | ADM-0156 | Properties window: Scheduler | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0024 | ADM-0157 | Properties window: After finishing | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0025 | ADM-0161 | Properties window: Addition time | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0026 | ADM-0162 | Properties window: Starting time | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0027 | ADM-0163 | Properties window: Finishing time | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0028 | ADM-0167 | Properties window: User-Agent | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0029 | ADM-0168 | Properties window: Proxy | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0030 | C-0001 | Tabbed download list (Queue / Finished) | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0031 | C-0002 | Swipe between tabs | C1 Main interface and downlo | T0 | D / Low | IN SCOPE |
| F-UIX-0032 | C-0005 | Download count on tabs / completed counter | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0033 | C-0010 | Unified list for HTTP and torrent items | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0034 | C-0013 | Row info: speed, size, time | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0035 | C-0015 | Customisable card info | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0036 | C-0018 | Resume-capability indicator | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0037 | C-0019 | Average vs exact speed display | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0038 | C-0020 | Size units style | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0039 | C-0021 | Speed unit: bits or bytes | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0040 | C-0023 | Download status set | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0041 | C-0024 | Waiting-for-network and waiting-for-retry states | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0042 | C-0026 | Sort keys: order, size, name, time, category | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0043 | C-0028 | Apply sorting to queue order | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0044 | C-0032 | Right drawer for filter and sort | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0045 | C-0033 | Filter by file type / category | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0046 | C-0034 | Filter by status | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0047 | C-0036 | Filter by date added | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0048 | C-0041 | Search in download list | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0049 | C-0047 | Tree / folder view of multi-file tasks | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0050 | C-0049 | Multi-select mode | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0051 | C-0050 | Select all | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0052 | C-0052 | Invert selection / select inside | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0053 | C-0054 | Delete all / Remove all | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0054 | C-0058 | Multi-link editor: Start all / Change all | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0055 | C-0060 | Clear finished / purge results | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0056 | C-0062 | Tap to start/stop, tap finished to open | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0057 | C-0063 | Long-press opens context menu | C1 Main interface and downlo | T0 | D / Low | IN SCOPE |
| F-UIX-0058 | C-0067 | Left drawer with quick options | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0059 | C-0068 | Live speed graph in drawer | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0060 | C-0069 | Summary progress of running downloads | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0061 | C-0070 | Bottom toolbar (can be switched off) | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0062 | C-0071 | Floating add button (FAB) with off switch | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0063 | C-0073 | "Buttons in menu" overflow | C1 Main interface and downlo | T0 | D / Low | IN SCOPE |
| F-UIX-0064 | C-0081 | Item context menu | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0065 | C-0082 | Open / Open with / Open folder | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0066 | C-0083 | Share file and share link | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0067 | C-0084 | Copy link | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0068 | C-0085 | Redownload / restart | C1 Main interface and downlo | T0 | C / Low | IN SCOPE |
| F-UIX-0069 | C-0086 | Delete with downloaded file | C1 Main interface and downlo | T0 | C / Medium | IN SCOPE |
| F-UIX-0070 | C-0088 | Edit download | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0071 | C-0090 | Properties window | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0072 | C-0096 | Hashes in properties with clipboard compare | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0073 | C-0097 | Editor: link and file name with Start / Add | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0074 | C-0098 | Editor sections: Scheduler, Checksum, Downloading | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0075 | C-0099 | Per-download threads and speed | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0076 | C-0100 | Per-download folder | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0077 | C-0102 | Free-space display in editor | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0078 | C-0103 | Insert links from clipboard button | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0079 | C-0105 | Header, referer, cookie and User-Agent fields | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0080 | C-0110 | Auto-connect when add dialog opens | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0081 | C-0112 | Segmented progress bar | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0082 | C-0119 | Single list (merge Queue and Finished) | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0083 | C-0120 | Empty-list placeholder | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0084 | C-0121 | Additional statistics in rows | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0085 | C-0122 | Mark finished item whose file is missing | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0086 | C-0123 | Open-or-download-again prompt | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0087 | C-0124 | Stop-or-force prompt for queued items | C1 Main interface and downlo | T0 | C / Medium | IN SCOPE |
| F-UIX-0088 | C-0125 | Move up / down / to top / to bottom | C1 Main interface and downlo | T0 | C / Medium | IN SCOPE |
| F-UIX-0089 | C-0126 | Top bar at bottom | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0090 | C-0127 | Swap side menus | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0091 | C-0128 | Swap Exit and Browser buttons | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0092 | C-0129 | Main menu actions | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0093 | C-0130 | Tools section in drawer | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0094 | C-0131 | Per-download category | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0095 | C-0132 | Per-download flags and after-finishing action | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0096 | C-0133 | Remember these settings / Remember this folder | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0097 | C-0134 | Refresh button in Editor | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0098 | C-0135 | Link badges and name auto-complete | C1 Main interface and downlo | T0 | D / Medium | IN SCOPE |
| F-UIX-0099 | C-0003 | Rearrangeable home tabs | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0100 | C-0004 | "Started" tab | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0101 | C-0006 | Status tabs for the queue screen | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0102 | C-0009 | Queues shown on home next to categories | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0103 | C-0011 | List / grid layout switch | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0104 | C-0012 | Media thumbnails in the list | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0105 | C-0014 | Progress display options | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0106 | C-0022 | Relative or absolute dates | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0107 | C-0025 | Per-part connection state | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0108 | C-0027 | Sort by progress, speed, remaining time, status | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0109 | C-0029 | Natural (alphanumeric) name sort | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0110 | C-0040 | History filters by site, type, status | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0111 | C-0044 | Group list by file type | C1 Main interface and downlo | T1 | E / Low | IN SCOPE |
| F-UIX-0112 | C-0045 | Group list by time | C1 Main interface and downlo | T1 | F / Low | IN SCOPE |
| F-UIX-0113 | C-0046 | Packages (grouped links) | C1 Main interface and downlo | T1 | C / Medium | IN SCOPE |
| F-UIX-0114 | C-0051 | Total size of selection | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0115 | C-0055 | Batch delete with "delete files" option | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0116 | C-0056 | Batch share | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0117 | C-0061 | Move selection to queue or category | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0118 | C-0064 | Swipe actions on rows | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0119 | C-0066 | Drag to reorder in the list | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0120 | C-0072 | Movable floating button | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0121 | C-0076 | Icon labels toggle | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0122 | C-0077 | Configurable quick action button | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0123 | C-0078 | Preferred home screen | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0124 | C-0087 | Delete options: list only, trash, permanent | C1 Main interface and downlo | T1 | C / Medium | IN SCOPE |
| F-UIX-0125 | C-0091 | Details sheet | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0126 | C-0092 | Task detail tabs | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0127 | C-0093 | Servers and peers tabs | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0128 | C-0094 | Description / comment field | C1 Main interface and downlo | T1 | C / Medium | IN SCOPE |
| F-UIX-0129 | C-0095 | Source page link | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0130 | C-0104 | Login and password fields | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0131 | C-0106 | Name / extension split, preview and page URL | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0132 | C-0107 | URL history in add dialog | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0133 | C-0109 | Disable Add button until file info loads | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0134 | C-0111 | Fetch file name button | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0135 | C-0114 | Piece map | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0136 | FDM-0010 | Select menu: All / Downloads only / Uploads only / Completed / Stopped | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0137 | FDM-0029 | Android Back key handling | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0138 | FDM-0033 | Abort (running file operation) | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0139 | ODM-0034 | Disable refresh | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0140 | ODM-0035 | Hide help | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0141 | ODM-0038 | Customize progress bar | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0142 | ODM-0039 | Show download active time in ETA (Estimated Time) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0143 | ODM-0041 | Show floating button at bottom to open browser quickly | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0144 | ODM-0042 | Swap browser floating button and action floating button | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0145 | ODM-0043 | Open browser on back button long press action in home screen | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0146 | ODM-0044 | Download progress bar height (dp) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0147 | ODM-0045 | Select download row instead of expanding/collapsing file name when icon is click | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0148 | ODM-0046 | Show full file name in download progress bar | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0149 | ODM-0047 | Show download progress bar at the bottom | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0150 | ODM-0136 | Select visible tabs | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0151 | ODM-0446 | Search | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0152 | ODM-0447 | Sort | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0153 | ODM-0448 | Sort: Date desc | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0154 | ODM-0449 | Sort: Date asc | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0155 | ODM-0450 | Sort: Name desc | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0156 | ODM-0451 | Sort: Name asc | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0157 | ODM-0452 | Sort: Size desc | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0158 | ODM-0457 | Action | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0159 | ODM-0460 | Select all | C1 Main interface and downlo | T1 | F / Low | ALIAS / RETIRED — MERGED INTO C-0050 (D- |
| F-UIX-0160 | ODM-0465 | Other stuffs | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0161 | ODM-0502 | Select all | C1 Main interface and downlo | T1 | F / Low | ALIAS / RETIRED — MERGED INTO C-0050 (D- |
| F-UIX-0162 | ODM-0524 | Redownload with additional options | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0163 | ODM-0559 | Share link | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0164 | ODM-0569 | Share | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0165 | ODM-0580 | Share | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0166 | ODM-0621 | Share | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0167 | ODM-0625 | Share | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0168 | ODM-0638 | Share | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0169 | ODM-0686 | Share link | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0170 | ODM-0777 | ALL | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0171 | ODM-0778 | DOWNLOADING | C1 Main interface and downlo | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0172 | ODM-0784 | Customize home tabs | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0173 | ODM-0785 | All files | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0174 | ODM-0791 | Photos | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0175 | ODM-0802 | Finished downloads | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0176 | ODM-0803 | Errored downloads | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0177 | ODM-0804 | Scheduled downloads | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0178 | ODM-0812 | Storage: %s free | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0179 | ODM-0815 | Show quick scroll button while scrolling | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0180 | ODM-0816 | Enable expand/collapse | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0181 | ODM-0817 | Hide not writable message | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0182 | ODM-0818 | T:%s F:%s D:%s Q:%s P:%s E:%s | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0183 | ODM-0819 | Total selected: %d / %d | C1 Main interface and downlo | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0184 | ODM-0825 | Pausing | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0185 | ODM-0830 | Allocating space | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0186 | ODM-0831 | Creating file | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0187 | ODM-0833 | Fetching file details | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0188 | ODM-0834 | Fetching parts list | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0189 | ODM-0835 | Merging files (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0190 | ODM-0836 | Merging video file | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0191 | ODM-0837 | Converting file (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0192 | ODM-0838 | Decrypting files (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0193 | ODM-0839 | Decompressing file (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0194 | ODM-0840 | Deleting temp files (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0195 | ODM-0841 | Moving file (%.1f%%) | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0196 | ODM-0844 | Downloading metadata | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0197 | ODM-0845 | Connecting to peers | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0198 | ODM-0846 | Seeding | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0199 | ODM-0847 | No peers connected | C1 Main interface and downlo | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0200 | TDM-0139 | Network icons on each download row | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0201 | TDM-0150 | Total speed in the drawer header | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0202 | TDM-0151 | Navigation drawer | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0203 | TDM-0183 | File-type icon set | C1 Main interface and downlo | T1 | D / Low | IN SCOPE |
| F-UIX-0204 | TTL-0049 | Display download speed first | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0205 | C-0007 | Recycled (trash) status view | C1 Main interface and downlo | T2 | F / Low | IN SCOPE |
| F-UIX-0206 | C-0008 | Category tree with status folders | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0207 | C-0016 | Main list columns | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0208 | C-0017 | Column customisation | C1 Main interface and downlo | T2 | C / Medium | IN SCOPE |
| F-UIX-0209 | C-0030 | Click column header to sort | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0210 | C-0031 | Fast sorting of very large lists | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0211 | C-0037 | Filter by file extension | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0212 | C-0038 | Combined custom filters | C1 Main interface and downlo | T2 | F / Low | IN SCOPE |
| F-UIX-0213 | C-0039 | Saved views and permanent filters | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0214 | C-0042 | Persistent search bar with find-next | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0215 | C-0043 | Regex search | C1 Main interface and downlo | T2 | C / Medium | IN SCOPE |
| F-UIX-0216 | C-0048 | Tags / labels on downloads | C1 Main interface and downlo | T2 | A / Medium | IN SCOPE |
| F-UIX-0217 | C-0057 | Batch change folder | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0218 | C-0065 | Configurable double-click action | C1 Main interface and downlo | T2 | A / Medium | IN SCOPE |
| F-UIX-0219 | C-0074 | Main toolbar button set | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0220 | C-0075 | Toolbar customisation | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0221 | C-0079 | Customisable dashboard | C1 Main interface and downlo | T2 | A / Medium | IN SCOPE |
| F-UIX-0222 | C-0080 | Summary pane / side panel | C1 Main interface and downlo | T2 | C / Medium | IN SCOPE |
| F-UIX-0223 | C-0089 | Drag finished files out of the app | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0224 | C-0108 | Start transfer while dialog is open | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0225 | C-0113 | Per-connection segment chart | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0226 | C-0115 | Per-task speed chart | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0227 | C-0116 | Per-download progress window | C1 Main interface and downlo | T2 | C / Medium | IN SCOPE |
| F-UIX-0228 | C-0117 | Progress window tab chooser | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0229 | C-0118 | Progress window start view | C1 Main interface and downlo | T2 | D / Low | IN SCOPE |
| F-UIX-0230 | C-0136 | Persistent service notification | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0231 | C-0138 | Shutdown / exit action in notification | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0232 | C-0139 | Per-download notifications | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0233 | C-0142 | Notification channels | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0234 | C-0143 | Notification command buttons: Add, Settings, Browser | C2 Notifications, widgets, t | T0 | D / Low | IN SCOPE |
| F-UIX-0235 | C-0144 | Start / stop all from notification | C2 Notifications, widgets, t | T0 | D / Medium | ALIAS / RETIRED — MERGED INTO A-0512 (RT |
| F-UIX-0236 | C-0145 | Notification priority | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0237 | C-0146 | Lock-screen visibility | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0238 | C-0147 | Clear notifications on exit | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0239 | C-0148 | Progress notification toggle | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0240 | C-0151 | Notifications for finished, queued and failed | C2 Notifications, widgets, t | T0 | D / Low | IN SCOPE |
| F-UIX-0241 | C-0161 | Completion sound | C2 Notifications, widgets, t | T0 | C / Medium | IN SCOPE |
| F-UIX-0242 | C-0162 | Custom completion tone | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0243 | C-0164 | Vibration on completion | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0244 | C-0165 | Vibration duration | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0245 | C-0166 | Per-event sounds | C2 Notifications, widgets, t | T0 | C / Medium | IN SCOPE |
| F-UIX-0246 | C-0170 | Home-screen widget | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0247 | C-0171 | Quick Settings tile | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0248 | C-0173 | Launcher app shortcuts | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0249 | C-0174 | Separate launcher icon for the built-in browser | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0250 | C-0175 | Overlay progress bar over all windows | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0251 | C-0176 | Always-on-top window of active downloads | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0252 | C-0184 | Launch file automatically on completion | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0253 | C-0193 | Statistics shown in service notification | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0254 | C-0194 | Show command names | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0255 | C-0195 | Pop-up (toast) message after finishing | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0256 | C-0196 | Silent mode during schedule | C2 Notifications, widgets, t | T0 | D / Low | IN SCOPE |
| F-UIX-0257 | C-0197 | Audio stream for sounds | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0258 | C-0198 | Intercept sound and vibration | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0259 | C-0199 | Widget configuration | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0260 | C-0200 | Configurable tile actions | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0261 | C-0201 | Overlay statistics selection | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0262 | C-0202 | Overlay colours | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0263 | C-0203 | Overlay size and transparency | C2 Notifications, widgets, t | T0 | D / Low | IN SCOPE |
| F-UIX-0264 | C-0204 | Overlay alignment and offsets | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0265 | C-0205 | Confirmation dialogs with "Don't ask again" | C2 Notifications, widgets, t | T0 | D / Medium | IN SCOPE |
| F-UIX-0266 | C-0137 | Foreground service only while needed | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0267 | C-0140 | Action buttons on download notifications | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0268 | C-0141 | Combined notification | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0269 | C-0149 | Finish notification toggle | C2 Notifications, widgets, t | T1 | C / Medium | IN SCOPE |
| F-UIX-0270 | C-0150 | Pending notification toggle | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0271 | C-0152 | Selectable notification event types | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0272 | C-0153 | Hide notification when screen is off | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0273 | C-0154 | Notification update interval | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0274 | C-0155 | Opt-out of event / push notifications | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE |
| F-UIX-0275 | C-0156 | Launcher badge disabled | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0276 | C-0157 | Network-wait and retry-wait shown in notification | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0277 | C-0158 | Open or share from completion notification | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0278 | C-0159 | Promoted ongoing (Live Update) notification | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0279 | C-0160 | Completion snackbar with Open | C2 Notifications, widgets, t | T1 | E / Low | IN SCOPE |
| F-UIX-0280 | C-0163 | Sound picker with search | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE |
| F-UIX-0281 | C-0167 | Sound event list: complete, failed, queue started, queue stopped | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0282 | C-0168 | Visual or sound notification type | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0283 | C-0169 | LED indicator and LED colour | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0284 | C-0172 | Up to four configurable tiles | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE |
| F-UIX-0285 | C-0177 | Overlay settings with combined progress | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE |
| F-UIX-0286 | C-0183 | Completion dialog toggle, global and per download | C2 Notifications, widgets, t | T1 | E / Low | IN SCOPE |
| F-UIX-0287 | C-0185 | Cancellable warning before post-download action | C2 Notifications, widgets, t | T1 | E / Low | IN SCOPE |
| F-UIX-0288 | C-0187 | Download confirmation popup toggle | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0289 | FDM-0238 | Notification action 'SNAIL MODE' / 'DISABLE SNAIL MODE' | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0290 | FDM-0241 | 'Actions required' notice | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0291 | ODM-0027 | Disable download added/started/errored toast message | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0292 | ODM-0057 | Don't show individual download progress notifications if device screen is off | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0293 | ODM-0059 | Close the app when ... is clicked inside the notification | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0294 | ODM-0060 | Show progressbar in notification | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0295 | ODM-0061 | Show action buttons in individual notifications if combined notification mode is | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0296 | ODM-0064 | Show filename as title (combined notification non detailed mode) if single file  | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0297 | ODM-0065 | Disable download added/started toast | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0298 | ODM-0066 | Clear notifications | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0299 | ODM-0067 | Show toast on error | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0300 | ODM-0151 | Apply changes | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0301 | ODM-0156 | Height of the window | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0302 | ODM-0157 | Text size | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0303 | ODM-0469 | Clear inactive notifications | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0304 | ODM-0774 | Text color | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0305 | ODM-1251 | Notification action intents | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0306 | ODM-1252 | If notification is not shown Android may kill the download process when memory i | C2 Notifications, widgets, t | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0307 | ODM-1254 | Media Playback | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0308 | ODM-1255 | Information shown in window | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0309 | ODM-1256 | %s needs overlay permission to show overlay notification. Press %s to continue | C2 Notifications, widgets, t | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0310 | ODM-1258 | Toggle Smart download | C2 Notifications, widgets, t | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0311 | TDM-0038 | Notification Thumbnails | C2 Notifications, widgets, t | T1 | D / Medium | IN SCOPE |
| F-UIX-0314 | TDM-0058 | On Notification Press action | C2 Notifications, widgets, t | T1 | D / Low | IN SCOPE |
| F-UIX-0315 | C-0178 | Floating drop target / basket | C2 Notifications, widgets, t | T2 | D / Low | IN SCOPE |
| F-UIX-0316 | C-0179 | Floating task monitor | C2 Notifications, widgets, t | T2 | D / Low | IN SCOPE |
| F-UIX-0317 | C-0180 | Tray icon and tray menu | C2 Notifications, widgets, t | T2 | C / Medium | IN SCOPE |
| F-UIX-0318 | C-0181 | Taskbar / Dock progress | C2 Notifications, widgets, t | T2 | C / Medium | IN SCOPE |
| F-UIX-0319 | C-0182 | Download-complete dialog | C2 Notifications, widgets, t | T2 | C / Medium | IN SCOPE |
| F-UIX-0320 | C-0186 | Silent mode (no dialogs) | C2 Notifications, widgets, t | T2 | C / Medium | IN SCOPE |
| F-UIX-0321 | C-0188 | In-app notification centre | C2 Notifications, widgets, t | T2 | A / Medium | IN SCOPE |
| F-UIX-0322 | C-0189 | Configurable notification bubbles | C2 Notifications, widgets, t | T2 | D / Low | IN SCOPE |
| F-UIX-0323 | C-0190 | Silent / gaming mode | C2 Notifications, widgets, t | T2 | D / Low | IN SCOPE |
| F-UIX-0324 | C-0192 | Third-party notification relays | C2 Notifications, widgets, t | T2 | E / Low | IN SCOPE |
| F-UIX-0325 | ADM-0347 | Settings > Interface: Show in menu | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0326 | C-0206 | Material design interface | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0327 | C-0207 | Dark theme | C3 Appearance and personalis | T0 | C / Medium | IN SCOPE |
| F-UIX-0328 | C-0208 | Follow system dark mode | C3 Appearance and personalis | T0 | C / Medium | IN SCOPE |
| F-UIX-0329 | C-0209 | Pure black theme | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0330 | C-0210 | Quick dark-theme toggle in drawer | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0331 | C-0212 | Dynamic colour (Material You) | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0332 | C-0219 | Toolbar colours | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0333 | C-0220 | Colour picker with presets and transparency | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0334 | C-0221 | Accent colour choice | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0335 | C-0222 | Adaptive and round icons | C3 Appearance and personalis | T0 | D / Low | IN SCOPE |
| F-UIX-0336 | C-0227 | Edge-to-edge list | C3 Appearance and personalis | T0 | D / Low | IN SCOPE |
| F-UIX-0337 | C-0231 | Multi-language interface | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0338 | C-0235 | Community translation | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0339 | C-0237 | Right-to-left languages | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0340 | C-0239 | Tablet support | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0341 | C-0242 | Multi-window support | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0342 | C-0244 | Individual colour settings | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0343 | C-0245 | Coloured icons in menus and dialogs | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0344 | C-0246 | Permanent side menu on tablets | C3 Appearance and personalis | T0 | D / Medium | IN SCOPE |
| F-UIX-0345 | C-0211 | High-contrast dark theme | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0346 | C-0213 | Named theme set | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0347 | C-0214 | Separate default dark and light themes | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0348 | C-0215 | Custom light / dark themes | C3 Appearance and personalis | T1 | F / Low | IN SCOPE |
| F-UIX-0349 | C-0216 | Theme marketplace | C3 Appearance and personalis | T1 | F / Low | IN SCOPE |
| F-UIX-0350 | C-0223 | App icon choice | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0351 | C-0224 | Custom font | C3 Appearance and personalis | T1 | C / Medium | IN SCOPE |
| F-UIX-0352 | C-0225 | UI scale | C3 Appearance and personalis | T1 | C / Medium | IN SCOPE |
| F-UIX-0353 | C-0232 | In-app language picker | C3 Appearance and personalis | T1 | C / Medium | ALIAS / RETIRED — MERGED INTO C-0231 (RT |
| F-UIX-0354 | C-0234 | First-launch language detection | C3 Appearance and personalis | T1 | D / Low | IN SCOPE |
| F-UIX-0355 | C-0236 | Partial translations shipped | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0356 | C-0240 | Two-pane tablet layout | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0357 | C-0241 | Responsive adaptive layout | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0358 | FDM-0247 | UI style: New / Classic | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0359 | FLD-0027 | Piece map style | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0360 | ODM-0029 | Disable app animations | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0361 | ODM-0312 | Accent color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0362 | ODM-0313 | Add link menu color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0363 | ODM-0314 | Background color (Window) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0364 | ODM-0315 | Background color (Dialog) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0365 | ODM-0316 | Background color (Popup menu) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0366 | ODM-0317 | Browser address bar focus overlay color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0367 | ODM-0318 | Browser address bar inner background color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0368 | ODM-0319 | Browser page loading progress color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0369 | ODM-0320 | Browser current tab selection color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0370 | ODM-0321 | From clipboard menu color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0371 | ODM-0322 | List divider color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0372 | ODM-0323 | EditText color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0373 | ODM-0324 | Floating action button color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0374 | ODM-0325 | Failure text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0375 | ODM-0326 | Icon color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0376 | ODM-0327 | Import from file menu color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0377 | ODM-0328 | Navigation bar color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0378 | ODM-0329 | Floating menu overlay color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0379 | ODM-0330 | Popup menu icon color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0380 | ODM-0331 | Popup menu text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0381 | ODM-0332 | Primary color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0382 | ODM-0333 | Progress view background color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0383 | ODM-0334 | Progress view color (Error) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0384 | ODM-0335 | Progress view color (Finished) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0385 | ODM-0336 | Progress view color (Normal) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0386 | ODM-0337 | Progress view color (Paused/Stopped) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0387 | ODM-0338 | Progress view color (Selection) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0388 | ODM-0339 | Progress view color (Text) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0389 | ODM-0340 | Status bar color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0390 | ODM-0341 | Success text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0391 | ODM-0342 | Tab active color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0392 | ODM-0343 | Tab inactive color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0393 | ODM-0344 | Tab selection color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0394 | ODM-0345 | Text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0395 | ODM-0346 | Toolbar color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0396 | ODM-0347 | Toolbar text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0397 | ODM-0348 | VPN state text color | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0398 | ODM-0587 | Search | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0399 | ODM-0588 | Reset | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0400 | ODM-0589 | Export theme | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0401 | ODM-0590 | Import theme | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0402 | ODM-0592 | Submit theme | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0403 | ODM-0814 | Compact mode | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0404 | ODM-1181 | Apply custom theme in %s | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0405 | ODM-1261 | Submit theme | C3 Appearance and personalis | T1 | F / Low | ALIAS / RETIRED — MERGED INTO ODM-0592 ( |
| F-UIX-0406 | ODM-1262 | Black Theme (AMOLED) | C3 Appearance and personalis | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0407 | TDM-0039 | Icon/Thumbnail Size | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0408 | TDM-0040 | Icon/Thumbnail Quality | C3 Appearance and personalis | T1 | D / Medium | IN SCOPE |
| F-UIX-0409 | X-0008 | Scroll button toggle | C3 Appearance and personalis | T1 | E / Low | IN SCOPE |
| F-UIX-0410 | C-0217 | Skins | C3 Appearance and personalis | T2 | D / Low | IN SCOPE |
| F-UIX-0411 | C-0218 | Desktop style and icon set | C3 Appearance and personalis | T2 | C / Medium | IN SCOPE |
| F-UIX-0412 | C-0226 | High-DPI rendering | C3 Appearance and personalis | T2 | D / Low | IN SCOPE |
| F-UIX-0413 | C-0228 | Show / hide interface parts | C3 Appearance and personalis | T2 | C / Medium | IN SCOPE |
| F-UIX-0414 | C-0229 | Compact menubar-app mode | C3 Appearance and personalis | T2 | D / Low | IN SCOPE |
| F-UIX-0415 | C-0230 | Splash screen toggle | C3 Appearance and personalis | T3 | A / Medium | IN SCOPE |
| F-UIX-0416 | C-0233 | Per-app language via system settings | C3 Appearance and personalis | T3 | E / Low | IN SCOPE |
| F-UIX-0417 | C-0238 | Bidi-safe text and numeral choice | C3 Appearance and personalis | T3 | F / Low | IN SCOPE |
| F-UIX-0418 | C-0243 | Foldable posture support | C3 Appearance and personalis | T3 | F / Low | IN SCOPE |
| F-UIX-0419 | ADM-0420 | Status and error messages: unable to write to file | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0420 | ADM-0421 | Status and error messages: unable to connect to server | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0421 | ADM-0422 | Status and error messages: redirect error | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0422 | ADM-0423 | Status and error messages: client error | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0423 | ADM-0424 | Status and error messages: server error | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0424 | ADM-0425 | Status and error messages: use proxy | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0425 | ADM-0426 | Status and error messages: bad request | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0426 | ADM-0427 | Status and error messages: authentication is required | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0427 | ADM-0428 | Status and error messages: access is denied | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0428 | ADM-0429 | Status and error messages: file not found | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0429 | ADM-0430 | Status and error messages: link is deprecated | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0430 | ADM-0431 | Status and error messages: internal server error | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0431 | ADM-0432 | Status and error messages: bad gateway | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0432 | ADM-0433 | Status and error messages: service is unavailable | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0433 | ADM-0434 | Status and error messages: gateway does not answer | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0434 | ADM-0435 | Status and error messages: server does not support resuming and multi-threading | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0435 | ADM-0436 | Status and error messages: unsupported protocol | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0436 | ADM-0441 | Status and error messages: link has been refreshed | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0437 | ADM-0443 | Status and error messages: downloaded | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0438 | ADM-0445 | Status and error messages: deleting file | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0439 | ADM-0448 | Status and error messages: unknown error | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0440 | ADM-0451 | Status and error messages: system can not open file | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0441 | ADM-0454 | Status and error messages: deleting old file | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0442 | ADM-0455 | Status and error messages: deleting new file | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0443 | ADM-0475 | Status and error messages: connecting to Wi-Fi is not available | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0444 | C-0406 | Finished / history list | C7 Statistics, logs and diag | T0 | D / Medium | IN SCOPE |
| F-UIX-0445 | C-0407 | Statistics on past downloads | C7 Statistics, logs and diag | T4 | F / Low | IN SCOPE |
| F-UIX-0446 | C-0430 | Third-party crash SDK | C7 Statistics, logs and diag | T0 | D / Medium | EXCLUDED — EXCLUDED (non-goal) |
| F-UIX-0447 | C-0432 | Status and error message catalogue | C7 Statistics, logs and diag | T0 | D / Medium | IN SCOPE |
| F-UIX-0448 | C-0433 | Last message in Properties | C7 Statistics, logs and diag | T0 | D / Medium | IN SCOPE |
| F-UIX-0449 | C-0434 | Site-specific help message | C7 Statistics, logs and diag | T0 | D / Medium | IN SCOPE |
| F-UIX-0450 | C-0435 | Crash prompt asking for a video | C7 Statistics, logs and diag | T0 | D / Medium | IN SCOPE |
| F-UIX-0451 | C-0408 | History sort, de-duplicate and redownload | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0452 | C-0409 | History search and multi-delete | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0453 | C-0410 | Clear history / delete downloaded files | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0454 | C-0411 | Database-backed history with stale-record cleanup | C7 Statistics, logs and diag | T1 | A / Medium | IN SCOPE |
| F-UIX-0455 | C-0412 | Per-task statistics tab | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0456 | C-0413 | Global transfer statistics and charts | C7 Statistics, logs and diag | T1 | C / Medium | IN SCOPE |
| F-UIX-0457 | C-0415 | Test-connection button | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0458 | C-0416 | Per-download logs | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0459 | C-0417 | Live task log | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0460 | C-0418 | Diagnostics switch with log sharing | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE |
| F-UIX-0461 | C-0419 | Log directory setting | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0462 | C-0420 | Logger enabled on demand | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0463 | C-0421 | Log window and log levels | C7 Statistics, logs and diag | T1 | C / Medium | IN SCOPE |
| F-UIX-0464 | C-0422 | Peer and DHT event logs | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0465 | C-0423 | Friendly error messages with fixes | C7 Statistics, logs and diag | T1 | D / Low | IN SCOPE |
| F-UIX-0466 | C-0424 | Troubleshooting page | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0467 | C-0426 | Diagnostic ZIP export | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0468 | C-0427 | Database integrity check | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0469 | C-0428 | Crash-report dialog with comment | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0470 | C-0429 | Plugin-defect status and error reports | C7 Statistics, logs and diag | T2 | D / Low | IN SCOPE |
| F-UIX-0471 | C-0431 | Debug and dry-run start flags | C7 Statistics, logs and diag | T3 | D / Low | IN SCOPE |
| F-UIX-0472 | ODM-0484 | Help | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0473 | ODM-0486 | Watch Tutorial | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0474 | ODM-0487 | Scheduler not working | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0475 | ODM-0488 | Fix background downloading issue | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0476 | ODM-0764 | Search | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0477 | ODM-0765 | Delete | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0478 | ODM-0766 | Filter | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0479 | ODM-0767 | Settings | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0480 | ODM-0768 | Newer logs | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0481 | ODM-0769 | Older logs | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0482 | ODM-0926 | Name | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0483 | ODM-0927 | Download page | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0484 | ODM-0928 | Download link | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0485 | ODM-0930 | Wifi only | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0486 | ODM-0932 | Size | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0487 | ODM-0935 | Date added | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0488 | ODM-0936 | Active time | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0489 | ODM-0937 | Date completed | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0490 | ODM-0938 | Additional information | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0491 | ODM-1198 | Access denied by server. Resume after sometime | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0492 | ODM-1200 | Access forbidden by server | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0493 | ODM-1202 | File part(s) not found on server | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0494 | ODM-1203 | Authentication failed | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0495 | ODM-1204 | Invalid login credentials | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0496 | ODM-1205 | Invalid login credentials or missing browser cookies | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0497 | ODM-1207 | Connection timeout(seconds) | C7 Statistics, logs and diag | T1 | F / Low | IN SCOPE — HELD (1DM+ pointer only, D-07 |
| F-UIX-0498 | ODM-1209 | Unable to resolve host name | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0499 | ODM-1212 | Wifi only is enabled for download(s) but wifi is not connected. Do you want to d | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0500 | ODM-1215 | http get inputStream error | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0501 | ODM-1216 | UnSupported response code | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0502 | ODM-1219 | Wrong file size sent from the server | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0503 | ODM-1220 | Invalid file type received from server | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0504 | ODM-1221 | The url returned a web page | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0505 | ODM-1223 | Refresh download link. If you continue to face issue refresh link after few hour | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0506 | ODM-1225 | File doesn't exist, it might have been deleted. Resuming the download will corru | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0507 | ODM-1226 | Download link exists but downloaded file doesn't exist | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0508 | ODM-1227 | Invalid file name. Please rename and resume | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0509 | ODM-1228 | Error creating file | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0510 | ODM-1229 | Error merging file | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0511 | ODM-1230 | Error decrypting file | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0512 | ODM-1231 | Error moving file: %s | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0513 | ODM-1232 | There is not enough space left in download location | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0514 | ODM-1233 | Permission denied on download location | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0515 | ODM-1234 | Download location is read only | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0516 | ODM-1236 | Write access denied to SD card. Using Phone/Emulated storage | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0517 | ODM-1237 | The folder is not writable. Please use %s menu option in home window to provide  | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0518 | ODM-1238 | The download location is not writable. You might have to reinstall the app to fi | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0519 | ODM-1239 | Failed to connect to proxy | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0520 | ODM-1240 | I2P is not running. | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0521 | ODM-1241 | Download stopped because battery level was below %d%% | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0522 | ODM-1242 | Torrent file is invalid | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0523 | ODM-1243 | Failed to add IP Filter. Look like file is corrupted or has an incorrect format | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0524 | ODM-1244 | Can only download "http" or "https" URLs. | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0525 | ODM-1245 | Valid url not found | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0526 | ODM-1246 | Download link already exists! | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0527 | ODM-1248 | Browser has crashed so it's going to be closed | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0528 | ODM-1249 | WebView package not found, Please make sure WebView provider is installed and up | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0529 | ODM-1250 | Connection to this site is not secure: %1$s Proceed anyway? | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0530 | ODM-1339 | LogcatCaptureService | C7 Statistics, logs and diag | T1 | F / Low | NOT A FEATURE — NOT A FEATURE (APK evide |
| F-UIX-0531 | C-0414 | Connection test | C7 Statistics, logs and diag | T2 | F / Low | IN SCOPE |
| F-UIX-0532 | R-0034 | Per-transfer metrics report from a user template | C7 Statistics, logs and diag | T2 | A / Medium | IN SCOPE |
| F-UIX-0533 | X-0005 | Console read-out formatting controls | C7 Statistics, logs and diag | T2 | D / Low | IN SCOPE |
| F-UIX-0534 | X-0006 | Quiet mode, stderr routing and result-summary format | C7 Statistics, logs and diag | T2 | D / Low | IN SCOPE |
| F-UIX-0535 | X-0010 | Log marker addon | C7 Statistics, logs and diag | T2 | E / Low | IN SCOPE |
| F-UIX-0536 | FDM-0004 | 'Missing Files' filter | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0537 | FDM-0012 | Tap behaviour on a row | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0538 | FDM-0018 | Long-operation states | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0539 | TTL-0083 | Sort by | C1 Main interface and downlo | T1 | D / Medium | IN SCOPE |
| F-UIX-0540 | FDM-0039 | Report problem (failed download) | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0541 | TDM-0088 | Debug settings category (empty) | C7 Statistics, logs and diag | T1 | D / Medium | IN SCOPE |
| F-UIX-0542 | ADM-0465 | Status and error messages: vkontakte blocked link | C7 Statistics, logs and diag | T0 | D / Medium | NOT A FEATURE — NOT A FEATURE (UI copy / |
| F-UIX-0543 | S-0003 | Notifications for post-download failures (file move failed, checksum mismatch, e | C2 Notifications, widgets, t | T1 | A / Medium | IN SCOPE |
| F-UIX-0544 | S-0007 | Add dialog remembers its last options | B1 Link capture and adding d | T1 | A / Medium | IN SCOPE |
| F-UIX-0545 | S-0027 | Show engine config, session and log file locations in settings | C7 Statistics, logs and diag | T2 | C / Medium | IN SCOPE |
| F-UIX-0546 | S-0028 | Manual interface recovery without stopping downloads | C1 Main interface and downlo | T2 | A / Medium | IN SCOPE |
| F-UIX-0547 | S-0035 | Notification sound volume setting | C2 Notifications, widgets, t | T2 | C / Medium | IN SCOPE |
| F-UIX-0548 | S-0037 | User-remappable keyboard shortcuts with key capture | C8 Platform integration and  | T2 | C / Medium | IN SCOPE |
| F-UIX-0549 | S-0045 | Request and page dump for diagnostics | C7 Statistics, logs and diag | T3 | A / Medium | IN SCOPE |
| F-UIX-0550 | S-0105 | Network diagnostics: NAT-type detection by STUN and incoming-port reachability c | C7 Statistics, logs and diag | T2 | C / Medium | IN SCOPE |

## Creation note

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Template replaced by the regenerated view of the consolidated registry | IR4-01 (Final_Independent_Review_Phases_1_10.md); Research_Standards §2, §3, §4, §11, §27; D-079…D-087 |

## Correction log — Board ruling D-088 (Consolidation team with the PR owner, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after D-088; regenerated after D-091: 2,845 master rows, no staging rows | D-088 (1)–(6); scripts /home/claude/work/d088/ (step1_accept.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-091 (PR with the consolidation team, 2026-11-18)

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Regenerated after Board ruling D-091: 8 dossier proposals accepted as master rows S-0100…S-0107 (S-0107 class (a), EXCLUDED); 22 found_in additions, 7 found_in removals or relabels, 9 rewordings from the corrected dossiers DSK-004, DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 (VR-B2, VR-C2); ODM-0859 T1 → T2; 11 statuses re-derived; dossier tables re-parsed (6-column result tables); counts re-computed on 2,845 master rows; comparison columns now show the state before D-091 | D-091 (1)–(4); scripts /home/claude/work/d091/ (step1.py, build_registry.py, derive_status.py, write_docs.py) |

## Correction log — Board ruling D-090 / IR7-01 (Verifier team, 2026-11-19)

| Date | Change | Basis |
|---|---|---|
| 2026-11-19 | Board ruling D-090 applied (IR7-01, Verifier team): class A or C now needs a verbatim read. Of the 498 class A/C records in Tier1_Evidence_Verification.csv, 126 cite GitHub source files and were re-read verbatim on 2026-11-19 (curl of raw files pinned to mirror/jdownloader f274b298 and aniyomiorg/aniyomi 97414446): 119 held (11 of them NOT FOUND results that the verbatim read confirms; 5 class A records become C because only the source code was read verbatim; 10 mixed records keep C for the source part only, confidence capped Medium), 7 failed: 6 NOT FOUND results were wrong and are corrected (A-0136, C-0043, B-0547, C-0282 CONFIRMED; B-0087, B-0499 PARTIAL), and A-0531 does not hold in the verbatim source (becomes D Low). The other 372 records (IDM, 1DM, ADM and JDownloader vendor pages) cannot be reached here (the proxy refuses those hosts, 403) and become class D, confidence Low, note "summarised read, D-090". Of the 104 class A import records (IMPORT_PRE_PHASE1 Feature_Traceability_import.csv), 21 curl.se / rclone.org records were re-read verbatim from read-only sparse clones of the official documentation sources (curl/curl 0a108352 docs/cmdline-opts; rclone/rclone a6779f3d docs/content; nothing built or run): all 21 hold, EV-00321 with one detail corrected (MQTT, not MQTT(S)); the other 83 become class D, confidence Low. Registry classes re-derived by the unchanged §2 rules: A 670 → 279, C 200 → 255, D 950 → 1,289, E 107, F 918 → 915 (395 rows changed class: A→D 340, A→C 51, F→C 3, D→C 1; 79 of them P0: A→D 61, A→C 18). Draft baseline 1,267 → 1,271: B-0499, B-0547, C-0043 and C-0282 enter (corrected results); no row leaves. 9 master statuses re-derived by override (reason "IR7-01 status re-derived"). The rebuild also picked up dossier edits made after 01:43 (116 evidence_basis line references; A-0271 confidence Medium → Low and status likely, DSK-005 l.122 now PARTIAL; 32 Unverified_Findings source texts). As of the IR7-01 rebuild (before about 02:20, 2026-11-19) the live PROJECT_CONTROL/FEATURE_REGISTRY.csv was NOT rewritten (another team was editing it): the re-derived registry was PROJECT_CONTROL/FEATURE_REGISTRY_IR701_D090_staging.csv; the classes in this document and in the 04_ CSVs followed the staging file until the registry owner adopted it [superseded: adopted at about 02:20, see the IR-08 log line]. Application and technology counts are read from the live registries as found at 02:3x (IR7-04 work in progress by another team). No independent re-check yet (§15). Class / confidence column regenerated for the 418 rows whose class or confidence changed. | IR7-01 (Final_Independent_Review_2.md); Board ruling D-090; scripts /home/claude/work/ir701/ (census.py, match.py, relabel_d090.py, build_registry_ir701.py = d091/build_registry.py with outputs redirected, write_docs_ir701.py = d091/write_docs.py with the 1DM+ count computed) |
| 2026-11-19 | IR8-01 (PM-1): the registry lead adopted the re-derived registry at about 02:20 — live `PROJECT_CONTROL/FEATURE_REGISTRY.csv` is now byte-identical to `FEATURE_REGISTRY_IR701_D090_staging.csv` (SHA-256 1381832460194cd636875047959359356ddd2f34aef43810d8ec23862aa168c4, 2,122,278 bytes, 2,845 rows; checked with sha256sum); previous live file kept as `PROJECT_CONTROL/FEATURE_REGISTRY_backup_before_IR701_2026-11-19.csv` (SHA-256 5d59c3ba…eb4f8a). The D-090 log line above saying the live registry "is NOT rewritten" is marked as of its time. `Registry_Source_Manifest.csv` row updated. Classes in the live registry: A 279 / C 255 / D 1,289 / E 107 / F 915 | Final_Independent_Review_3.md IR8-01 |
