# Android Feasibility Report — Download module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 (final at Phase 7) — fast track D-075, download module only |
| Owner role | UA-10, Team I (Deliverables_Map final deliverable 7) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed — **Sync-pass note (2026-11-18, evening): counts in this report are for the 2,727-row master of 10:39. The current master has 2,738 rows (18:34) and, by D-082 (2), the 16 class (a) circumvention rows now read "restricted or infeasible (access-control circumvention, §23; D-082)" in `android_feasibility`; a re-count is due at the full-baseline re-run** |
| Inputs used | `/home/claude/out/baseline_master.csv` (2,727 rows, rebuilt 10:39; column `android_feasibility`, counted with Python on 2026-11-18); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (status of blocked rows); the three Android API papers in `03_TECHNICAL_RESEARCH/Android_APIs/` (Storage, Background_Execution, Version_Changes); `team7_platform_tech.md` (T7); `board_C_review.md` (BC); `board_B_review.md` §5 (BB-L, verified licence table); `09_SYSTEM_ARCHITECTURE/` (SA, ADR-001…019); `SPIKES/SUMMARY.md`; Decision_Log D-076, D-077, D-078; Research_Standards §12, §24, §25 |
| Limits | The four feasibility classes are a **mapping of the baseline column**, whose values (high / medium / low / blocked) were set before Phase 1 and were not re-judged row by row (`/home/claude/research/baseline_audit.md` line 363). Nothing was tested on a device; "native" means "public APIs and permissive libraries exist", not "measured". The reason analysis of restricted rows is keyword-based and indicative only. No code. |

**ملخص عربي.** صنّفنا كل صفوف خط الأساس (2,727 ميزة) إلى أربع فئات حسب عمود الجدوى: «أصلي» (واجهات Android عامة ومكتبات متساهلة) 2,134 ميزة (78.3%)؛ «بحل التفافي» 441 (16.2%)؛ «مقيّد» 129 (4.7%)؛ «غير ممكن» 23 (0.8%). أهم ما في الأرقام: أربع ميزات من ميزات ADM نفسها (T0) غير ممكنة على Android الحديث، ثلاث منها تشغيل/إطفاء الـ Wi-Fi من التطبيق (ممنوع منذ Android 10) والرابعة الدفع عبر Play و Huawei (خارج النطاق الحالي ولا يعمل لتطبيق خارج المتجر). و38 ميزة أخرى من ADM تحتاج حلاً التفافياً، أغلبها بسبب حد الست ساعات للخدمة الأمامية، ومنع تشغيلها عند الإقلاع، وتقييد صلاحية العرض فوق التطبيقات للتطبيقات المثبتة من خارج المتجر. قرار D-077 (عدم التسجيل كمطوّر) لا يجعل أي ميزة مستحيلة تقنياً، لكنه يجعل التثبيت والتحديث أصعب كثيراً بعد التطبيق العالمي في 2027.

---


> **Count note — Board ruling D-091 (2026-11-18), final sync; current counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04):** figures in this file are as of its own date and are kept as written (dated record). Current counts: master 2,845 rows (2,738 + S-0001…S-0107; SHA-256 `ba17d035…1a6889cb`; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915 after the D-090 relabel); draft baseline 1,271; prioritised 2,690 of 2,970 CSV rows (P0 438, P1 1,447, P2 610, P3 98, P4 97); R1a 343, R1b 100, R2 669 (R2a 439 / R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; held 665; legal review 18; 383 active FRs; 1,151 test cases (798 active, 49 held, 304 retired; D-093). Sources: `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` §19, `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md`.

## 1. Classes and how they map to the baseline

| Class | Baseline value | Meaning used here |
|---|---|---|
| **Native** | `high` | Public Android APIs or permissive libraries cover it; no special permission beyond the baseline set (SA §9.5) |
| **Workaround** | `medium` | Feasible with a documented workaround, an opt-in permission, a platform time limit, a changed host, or a module that is optional or separately distributed |
| **Restricted** | `low` | Only a partial or degraded form is possible: platform limit, missing maintained library, licence or legal exposure, vendor service needed, or low value |
| **Infeasible** | `blocked` | Not possible for this product as defined (closed core, sideloaded, unrooted Android 8–17), or prohibited (DRM circumvention) |

## 2. Totals

| Class | Rows | Share |
|---|---|---|
| Native | 2,134 | 78.3 % |
| Workaround | 441 | 16.2 % |
| Restricted | 129 | 4.7 % |
| Infeasible | 23 | 0.8 % |
| **Total** | **2,727** | 100 % |

By tier (T0 = in ADM, the minimum):

| Tier | Native | Workaround | Restricted | Infeasible | Total |
|---|---|---|---|---|---|
| T0 | 435 | 38 | 2 | 4 | 479 |
| T1 | 1,374 | 183 | 31 | 4 | 1,592 |
| T2 | 216 | 114 | 72 | 10 | 412 |
| T3 | 67 | 92 | 21 | 5 | 185 |
| T4 | 42 | 14 | 3 | 0 | 59 |

## 3. Per baseline category

| Category | Rows | Native | Workaround | Restricted | Infeasible | Main platform constraint |
|---|---|---|---|---|---|---|
| A1 Download engine | 164 | 144 | 14 | 5 | 1 | 6 h `dataSync` cap → UIDT host (A-0040); GPL aria2 |
| A2 Protocols and sources | 77 | 34 | 27 | 14 | 2 | Library maturity per protocol (see Protocol_Transfer_Matrix_staging.csv); GPL rsync/aria2 |
| A3 Network | 101 | 65 | 26 | 6 | 4 | Wi-Fi toggling and dial-up impossible; app sandbox; multi-network per job (BC C1) |
| A4 Torrent/P2P | 172 | 142 | 15 | 13 | 2 | Seeding under 6 h cap; LSD/UPnP need `ACCESS_LOCAL_NETWORK` at target 37 |
| A5 Cloud, hosters, debrid, remote control and sync | 95 | 36 | 45 | 13 | 1 | Provider APIs and OAuth app registration; hosted relays |
| A6 Queues and concurrency | 54 | 50 | 3 | 0 | 1 | Post-queue shutdown needs root |
| B1 Link capture and adding downloads | 185 | 145 | 30 | 10 | 0 | No global browser hook; clipboard only in foreground (Android 10+) |
| B2 Built-in browser | 421 | 407 | 12 | 2 | 0 | WebView: no extensions, no request bodies (ADR-008) |
| B3 Media and stream download | 200 | 83 | 95 | 19 | 3 | Site extraction only in the GPL Extractor Pack (ADR-009); DRM refused |
| B4 Site and content capture | 91 | 67 | 18 | 6 | 0 | JS-heavy pages need WebView rendering; AGPL SingleFile |
| B5 Post-download processing | 97 | 68 | 24 | 5 | 0 | FFmpeg only as own LGPL build; `mediaProcessing` cap |
| B6 Scheduling and automation | 92 | 39 | 39 | 12 | 2 | Exact alarms user-granted; alarm cannot start UIDT; no Wi-Fi toggling |
| B7 Hoster/account and captcha features | 28 | 15 | 8 | 5 | 0 | Router reconnect impossible from a phone |
| C1 Main interface and download list | 233 | 222 | 11 | 0 | 0 | — |
| C2 Notifications, widgets, tiles, overlays and dialogs | 93 | 73 | 16 | 2 | 2 | Overlay is a restricted setting for sideloaded apps |
| C3 Appearance and personalisation | 94 | 89 | 4 | 1 | 0 | Target 36 edge-to-edge and Arabic font (S9) |
| C4 File management and storage | 95 | 86 | 7 | 2 | 0 | SAF/MediaStore/all-files (Storage paper) |
| C5 Settings and profiles | 80 | 76 | 3 | 0 | 1 | — |
| C6 Security and privacy | 66 | 50 | 11 | 4 | 1 | Deferred items (§25) |
| C7 Statistics, logs and diagnostics | 120 | 115 | 3 | 2 | 0 | — |
| C8 Platform integration and accessibility | 69 | 58 | 8 | 2 | 1 | Android Auto category; TV needs D-pad UI |
| C9 Monetisation and distribution | 46 | 36 | 6 | 2 | 2 | Payment OUT OF CURRENT SCOPE; D-077 distribution |
| NEW: Content detection and file identification | 22 | 16 | 6 | 0 | 0 | — |
| NEW: Enterprise and managed-device transfer | 6 | 1 | 3 | 2 | 0 | Proprietary/UDP transfer protocols |
| NEW: Research, education and open-data sources | 17 | 13 | 3 | 1 | 0 | — |
| NEW: Transfer modes and resumable upload | 9 | 4 | 4 | 1 | 0 | FXP rarely allowed |
| **Total** | **2,727** | **2,134** | **441** | **129** | **23** | |

## 4. Every infeasible (blocked) row

Phase 8 status is from `Feature_Prioritization.csv` (joined on `our_id`).

| # | Row | Tier | Category | Feature | Reason (baseline note, re-checked against sources) | Substitute | Phase 8 status |
|---|---|---|---|---|---|---|---|
| 1 | A-0043 | T1 | A1 | External downloader engine (aria2c) | aria2 is GPL-2.0-or-later with OpenSSL exception (BB-L); cannot be linked into the closed core | Own engine (ADR-002); aria2 only as a separately installed companion (ADR-002 Decision) | NOT PRIORITISED (BLOCKED) |
| 2 | A-0220 | T1 | A2 | Embedded aria2 engine | Same licence (BB-L) | Same | NOT PRIORITISED (BLOCKED) |
| 3 | A-0173 | T3 | A2 | rsync | rsync GPL-3.0 and yajsync GPL-3.0 (BB-L); yajsync unstable (T5 row 122) | None in core; SFTP mirror (R-0037) as partial substitute | NOT PRIORITISED (BLOCKED) |
| 4 | A-0232 | **T0** | A3 | Switch Wi-Fi on/off from the app | Apps cannot toggle Wi-Fi since Android 10; only a settings panel can be opened (baseline note; platform page not re-read here [K]) | Open the Wi-Fi settings panel; per-download network policy | NOT PRIORITISED (BLOCKED) |
| 5 | A-0253 | T2 | A3 | Dial-up / VPN connection management | No dial-up model on Android; VPN managed by the system | Detect VPN (`TRANSPORT_VPN`) and warn (T7 §3.3 item 7) | NOT PRIORITISED (BLOCKED) |
| 6 | A-0254 | T2 | A3 | Hang up when done | Not applicable on Android | — | NOT PRIORITISED (BLOCKED) |
| 7 | A-0281 | T3 | A3 | Cookies from an installed browser profile | App sandbox blocks reading other browsers' data (T6 A45) | In-app WebView login and cookie hand-over (ADR-008); Netscape cookie-file import (FR-040) | NOT PRIORITISED (BLOCKED) |
| 8 | A-0397 | T2 | A4 | Process memory priority | An app cannot set its own memory priority | Process split (SA §6) | NOT PRIORITISED (BLOCKED) |
| 9 | A-0403 | T2 | A4 | Channels (Tixati chat, link sharing) | Proprietary protocol, not reusable | — | NOT PRIORITISED (BLOCKED) |
| 10 | A-0496 | T2 | A5 | COM / SDK API for third-party programs | COM does not exist on Android | Intent API (API_Specifications §4) and local RPC (ADR-013) | NOT PRIORITISED (BLOCKED) |
| 11 | A-0536 | T2 | A6 | Post-queue actions (shutdown/sleep) | Shutdown/sleep need root or Shizuku | Exit app, sound, broadcast intent | NOT PRIORITISED (BLOCKED) |
| 12 | B-0276 | T1 | B3 | Native in-process extractor (no Python) | NewPipe Extractor is GPL-3.0-or-later (BB-L) | Possible **inside the GPL Extractor Pack** (ADR-009) — see §7 proposal | NOT PRIORITISED (BLOCKED) |
| 13 | B-0428 | T3 | B3 | Key-supplied CENC decryption | DRM circumvention; 17 U.S.C. §1201 (T6 §6 note 1; Research_Standards §8) | Detect and refuse (Media Acquisition Specification §8) | EXCLUDED (DRM circumvention, 2026-11-18; was NOT PRIORITISED (BLOCKED)) |
| 14 | B-0429 | T3 | B3 | CDM key extraction / licence-server spoofing / RTMPE | DRM circumvention | Detect and refuse | EXCLUDED (DRM circumvention, 2026-11-18; was NOT PRIORITISED (BLOCKED)) |
| 15 | B-0592 | **T0** | B6 | Scheduler switches Wi-Fi on and off | Wi-Fi toggling blocked since Android 10 | Scheduler waits for the chosen network; settings-panel shortcut | NOT PRIORITISED (BLOCKED) |
| 16 | B-0641 | **T0** | B6 | Turn Wi-Fi off after downloads | Same | Notification "downloads finished — turn off Wi-Fi?" opening the panel | NOT PRIORITISED (BLOCKED) |
| 17 | C-0180 | T2 | C2 | Tray icon and tray menu | No system tray | Ongoing notification and Quick Settings tile | NOT PRIORITISED (BLOCKED) |
| 18 | C-0181 | T2 | C2 | Taskbar / Dock progress | No launcher-icon progress API | Notification progress; Live Update for one task (Background_Execution §7) | NOT PRIORITISED (BLOCKED) |
| 19 | C-0332 | T2 | C5 | Desktop window behaviour toggles | No tray or window chrome on phones | "Keep running after closing the UI" within host rules | NOT PRIORITISED (BLOCKED) |
| 20 | C-0400 | T2 | C6 | Mark-of-the-Web / quarantine flag | No equivalent file flag on Android | — | DEFERRED (security, §25) |
| 21 | C-0466 | T3 | C8 | Android Auto | Download managers not an allowed Android Auto category — **Team 7 recollection [K], not verified** | — | NOT PRIORITISED (BLOCKED) |
| 22 | C-0513 | **T0** | C9 | Billing through Play and Huawei | Store billing unavailable to an off-store APK (ADM 14.0.38 APK reading) | — | OUT OF CURRENT SCOPE (payment) |
| 23 | C-0493 | T1 | C9 | Play licence check | Play licensing unavailable off-Play | — | OUT OF CURRENT SCOPE (payment) |

Four T0 rows are infeasible: three Wi-Fi toggling rows (A-0232, B-0592, B-0641) and one billing row (C-0513). ADM 14.0.38 still ships the Wi-Fi strings (baseline C summary item 17); parity for these rows is impossible on Android 10+ for any normal app.

## 5. ADM parity rows (T0) that need a workaround (38) or are restricted (2)

| Constraint | Rows | Workaround | Evidence |
|---|---|---|---|
| 6 h `dataSync` cap; UIDT host | A-0040 | Host matrix (ADR-005) | BC V1, V8 |
| Boot autostart | C-0322 | Persisted job or one-tap notification | BC V4, C16 |
| Background FGS start from untrusted intents | C-0459 | Visible confirmation; trusted-caller rule | BC V6; NFR-SAF-04 |
| Exact-alarm scheduler | B-0590, B-0591, B-0593, B-0595, B-0596 | User grants `SCHEDULE_EXACT_ALARM`; inexact fallback; alarm → FGS, not UIDT | T7 §1.1 |
| Wi-Fi / mobile-data switching inside other options | ADM-0067, ADM-0299, ADM-0303, ADM-0305, C-0132 | Options kept without the switching part | baseline notes |
| Overlay (top window, overlay bar) | ADM-0066, C-0175, C-0176, C-0201–C-0204 | Optional; restricted setting for sideloaded apps | T7 §4.1; BC X15 |
| Silent mode during schedule | C-0196 | Needs notification-policy access; unverified | baseline note |
| Storage (SD card, cataloguing, MIME map, permission prompt) | C-0269, ADM-0113, ADM-0551, C-0403 | MediaStore / SAF / all-files back-ends | Storage paper; ADR-006 |
| Local-network features (LSD, UPnP/NAT-PMP) | A-0310, A-0328 | `ACCESS_LOCAL_NETWORK` at target 37; multicast lock | BC V17 |
| Watched folders | A-0363 | SAF polling within job quotas | baseline note |
| Clipboard | B-0029 (restricted), ADM-0552 | Check on foreground | BB §2.3 row 26 (verified) |
| Ad blocker | B-0223 | Hosts list R1, filter engine R2 (ADR-018, OD-6 approved D-078) | ADR-018 |
| TS→MP4, notification priority, launch on completion, per-download completion options | B-0366, C-0145, C-0184, B-0653 | Media3/FFmpeg; channel importance; never auto-open APKs | ADR-011; baseline notes |
| Distribution and store features | C-0505, C-0512, C-0369, C-0515 (restricted), C-0463 (TV) | Off-Play channels (D-077 limits, §6); payment out of scope | Version_Changes §4 |

## 6. Effect of sponsor decision D-077 (no developer registration)

No baseline feature becomes technically infeasible because of D-077. The effect is on reach, installation and updates (full list in `Version_Changes.md` §4.2):

| Area | Effect | When |
|---|---|---|
| First install | ADB or the advanced flow (developer mode, one-day wait, biometric/PIN) on certified phones and tablets | Global phase, "2027 and beyond" (BC V27, V33) |
| Updates (self-updater FR-302, Extractor Pack, offline hand-over FR-323) | Fail when the user has not left the advanced flow on | Same |
| Participating stores (Galaxy Store, GetApps, OPPO, vivo, HONOR, Transsion) | Unusable without registration in the four enforcement countries now and everywhere later; affects C-0505 "store distribution channels" | Now / later |
| Package name | A third party could register our package name (priority to most installs, else first) | Now |
| Not affected | ADB installs; non-certified devices; TV and other non-phone form factors off-Play | — |

Research_Standards §12: a feature is never removed because a channel restricts it; channel restrictions are recorded per feature. Rows touched by D-077: C-0505, C-0515 and every self-update row under FR-302/FR-303.

## 7. Restricted rows (129): reasons

Keyword classification of the `notes` text, first match wins (indicative only):

| Reason | Rows | Examples |
|---|---|---|
| Platform limit (no Android equivalent or API) | 49 | B-0029 background clipboard; B-0040 take over other browsers' downloads; B-0041 network-level capture (would need VpnService or accessibility); A-0451 router reconnect; B-0646 shutdown |
| Legal or terms-of-service exposure | 14 | B-0277 YouTube downloading; B-0488 manga chapters; A-0399 in-app torrent search |
| Needs a vendor or hosted service | 13 | A-0501 cloud relay; A-0425 offline cloud download |
| No maintained library or heavy native work | 10 | B-0278 JS challenge solving and B-0279 PO tokens (both now EXCLUDED as access-control circumvention, 2026-11-18 — a legal, not a technical, reason); A-0186 Kad |
| Obsolete or low value | 9 | A-0175 MMS; B-0388 Adobe HDS |
| Licence (GPL/AGPL code not linkable) | 8 | A-0196 PAR2; A-0305 swarm merging; A-0308 Vuze DHT |
| Reason not stated in the row | 26 | ODM-1311 `READ_PHONE_STATE`; ODM-0186 Flash; B-0699 hoster on NAS |

The 26 rows without a stated reason should get one at the full-baseline re-run (§9).

## 8. Basic data protection (Research_Standards §24 item 4, owner Team I / UA-10)

**Sensitive data in app-private storage.** Database, journal, settings, cookies, browser data and the credential vault stay in app-private storage; only finished files go to shared storage; MediaStore entries stay `IS_PENDING` until verified; credentials follow rule CR-1 (NFR-SAF-01; approved as OD-7 by D-078). Details: `Android_APIs/Storage.md` §6; SA §9.1, §9.5.

**Minimum permissions** (consistent with SA §9.5 and T7 §6.3):

| Permission | When | Why |
|---|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Install | Downloads; `ACCESS_NETWORK_STATE` is mandatory to schedule UIDT jobs with a network constraint (BC V10) |
| `POST_NOTIFICATIONS` | First download | Progress; mandatory UIDT notification |
| `FOREGROUND_SERVICE_DATA_SYNC`, `FOREGROUND_SERVICE_MEDIA_PROCESSING` | Install | Host matrix (ADR-005) |
| `RUN_USER_INITIATED_JOBS`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK` | Install | UIDT; rebuild jobs and alarms; transfers |
| `SCHEDULE_EXACT_ALARM` | In context (scheduler) | User-granted at target 33+ |
| Battery-optimisation exemption | In context (reliability check-up) | Network in Doze (Background_Execution BE-31) |
| `MANAGE_EXTERNAL_STORAGE` | Opt-in (power storage mode) | ADR-006 |
| `CHANGE_NETWORK_STATE` | Opt-in (multi-network, later decision S10) | — |
| `REQUEST_INSTALL_PACKAGES` | In context (self-update, user-confirmed APK installs) | ADR-015 |
| `ACCESS_LOCAL_NETWORK` | Only after moving to target 37 | LAN protocols, LSD, local RPC |
| `FOREGROUND_SERVICE_SPECIAL_USE` | Only if S7 supports an opt-in long-seeding mode | ADR-005 |
| Overlay (`SYSTEM_ALERT_WINDOW`) | Optional feature only | Restricted setting for sideloaded apps |
| **Never** | — | SMS, contacts, location, accessibility, device admin, notification listener (Play Protect blocks some on sideloaded installs, BC V37, M8) |

The baseline includes rows that would need never-requested permissions (ODM-1311 `READ_PHONE_STATE`, restricted; B-0041 accessibility/VPN capture, restricted). They stay recorded as findings, not planned.

## 9. Proposed changes (for Phases 8–10; not edited here)

1. **B-0276 and A-0043/A-0220 are infeasible only for the closed core.** Under ADR-009 the GPL Extractor Pack could host NewPipe Extractor, and a separately installed companion could host aria2 (ADR-002 already says so). Proposal: re-label them "Restricted — pack/companion only" at the full-baseline re-run instead of "blocked".
2. **C-0466 Android Auto** rests on Team 7 recollection only; verify against the Android for Cars app-category page before the row is closed.
3. **Wi-Fi rows (A-0232, B-0592, B-0641)**: cite the Android 10 platform page directly (not re-read in our sources).
4. **26 restricted rows lack a reason** (§7): add one at the re-run.
5. **D-077** changes distribution assumptions in `13_ROADMAP/Release_Strategy.md`, `Dependency_Map.md` and ADR-015 (see `Version_Changes.md` §5).
6. The `android_feasibility` column should be re-judged with the four class names of this report at the full-baseline re-run (Research_Standards §27), so that "medium" rows that are really "restricted setting required" (overlay rows) are separated from those that only need a workaround.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- B-0428, B-0429 shown as EXCLUDED; B-0278, B-0279 annotated as excluded for a legal reason. The `blocked` class still means "not possible for this product as defined, or prohibited"; access-control circumvention rows now carry implementation class "Restricted or infeasible" and scope EXCLUDED in Feature_Prioritization.csv. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header note: counts belong to the 2,727-row master; current master 2,738 rows with 16 circumvention rows re-labelled (D-082 (2)) | Header |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Count note brought to current values (Final_Independent_Review_3.md §3, IR8-04): draft baseline 1,267 → 1,271 (IR7-01); test cases 1,138 (787 active) → 1,151 (798 active, 49 held, 304 retired; D-093); master SHA-256 `ba17d035…1a6889cb` and classes A 279 / C 255 / D 1,289 / E 107 / F 915 added. Old values were current as of 2026-11-18 (D-091) | count note at top |
