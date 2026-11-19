# UI/UX Specification — Download Module (fast track)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | PR with Teams H and M (Deliverables_Map.md item 18) |
| Date | 2026-11-18 |
| Status | DRAFT — correction round 3 (Chief Architect, 2026-11-18): R1 split into R1a/R1b in the screen table; D-077 surfaces (refused update, install help, no rate link); RT-OBJ-013 fallbacks; D-078 markers (see Correction log — correction round 3). Earlier: aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: credential rule CR-1). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, approved by sponsor ruling D-078) |
| Inputs used | Competitor screen inventories read from APKs (static reading, nothing executed): ADM 14.0.38 in `/home/claude/research/team1_adm_android.md` §2A; 1DM+ 20.0 (third-party repackaged copy) in `onedm_android_apk.md` §3; FDM Android 6.36.0 in `fdm_android_apk.md` §4; Turbo DM 8.05 in `turbodm_android_apk.md` §3; Flud 1.8.3.1 and tTorrent Lite 1.8.3 in `torrent_apps_apk.md` §3.3, §4.3. Also `team8_user_needs.md` §1 (needs 1, 19, 20, 26), §5.2, §5.3; `innovations.csv` / `innovations_summary.md` §1; `/home/claude/out/build_plan.md` §3.7, §7.4; `Functional_Requirements.md`, `Non_Functional_Requirements.md` (this phase, correction round 1); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` |
| Not available | `11_UI_UX/Interface_Pattern_Catalogue.md` and `Audience_Needs.md` (Team H) do not exist yet. No user research, no usability test, no device screenshots: competitor layouts are inferred from resource and string names, not seen |
| Limits | This is a structural specification (what screens exist, what each holds, what is shown in simple vs expert mode, rules for Arabic, RTL and TalkBack). It contains no visual design, no mock-ups and no code. Every design decision marked "PR decision" is a proposal for review |

## ملخص عربي

هذه مواصفة الواجهة لوحدة التنزيل: خريطة الشاشات، وما تعرضه كل شاشة، والفرق بين الوضع البسيط (الافتراضي) والوضع المتقدم، وقواعد العربية واتجاه RTL وقارئ الشاشة، وشاشات الابتكارات المميزة مثل «بطاقة القرار» قبل التنزيل ولوحة «لماذا؟» التي تشرح كل انتظار وكل قرار آلي. بنينا الخريطة من جرد شاشات ADM و 1DM+ و FDM و Turbo DM و Flud المقروء من ملفات التطبيقات، وأبقينا ما يتوقعه مستخدم ADM في مكانه حتى لا يضيع، مع تبسيط ما اشتكى منه المستخدمون (كثرة الخيارات في 1DM). الواجهة عربية أولاً: كل شيء يُختبر بالعربية ومع TalkBack قبل الإنجليزية، والحالة لا تُعرض باللون وحده أبداً.

## 1. Design principles

| # | Principle | Source |
|---|---|---|
| 1 | Arabic first: every screen is designed, reviewed and tested in Arabic RTL before English | build plan §1.3.3; NFR-RTL |
| 2 | Simple by default, expert one switch away; no feature removed from expert mode to simplify the default | Team 8 need 26 (1DM+ "too many options"; Loader Droid "steep learning curve"); N-086 |
| 3 | One queue for everything (HTTP, torrent, media), one place to see cost and state | Team 8 need 5; FR X-2 |
| 4 | Every waiting state and automatic decision answers "why?" in one tap | N-087 |
| 5 | Cost before spending: size, time and data cost are visible before a download starts | N-013; Team 8 need 6 |
| 6 | State is never shown by colour alone: icon + text + colour | NFR-A11Y-04; Team 8 §5.2 (CHI 2026 study) |
| 7 | Keep ADM's places: an ADM user finds Queue / Finished, Start all / Stop all, Add, Browser and Settings where ADM put them | ADM 14.0.38 main list A001–A018 (team1 §2A); FR universal criterion U4 |
| 8 | No ads, no upsell surfaces; the space ADM uses for ads is not reserved | NFR-PRIV-01; C-0484 out of scope |

## 2. What competitors' screens tell us

Read from the APK inventories (string and layout names; not seen on a device).

| Element | ADM 14.0.38 | 1DM+ 20.0 | FDM 6.36.0 | Turbo DM 8.05 | Flud / tTorrent | Decision for our app |
|---|---|---|---|---|---|---|
| Main list structure | Tabs Queue, Finished, (Torrents, All); tabs can merge into a single list (A001–A004) | Main screen toolbar / overflow menu with 52 items (§3 "Main screen toolbar") | Bottom bar in new UI: Downloads, Search, centre "+", Settings, Menu (FDM-0022); classic UI: drawer + floating "+" (FDM-0023) | Queue screen with drawer: Browser, Downloads, History, Media Library, Settings (TDM-0151) | Tabs All, Queued, Finished (Flud `main_navigation_menu`) | Tabs Queue / Finished / All, with a "single list" option (ADM parity); bottom navigation as FDM's new UI |
| Add download | Editor with link, name, advanced options; FAB or bar button (A005, A032) | Add from clipboard / file menu items | Centre "+" button; paste URLs from clipboard or file (FDM-0025, FDM-0026) | Add dialog: URL, Save As, directory, size, threads (TDM-0152) | Add magnet in toolbar | Centre "+" opens the add sheet; the sheet is the commit card in R5 |
| Row actions | Start, Stop, Restart, Delete (with file / torrent), Properties, Edit, Send, Open, Up/Down/Top/Bottom, Force recheck, Force announce, Seed (A024–A042) | Download row context menu, 33 items | Download context menu (§4) | Open, Open With, Rename, Move To, Share, Copy, Restart, Remove and delete (TDM-0161–0171) | Pause/resume, recheck, reannounce, share magnet, save torrent, remove | Long-press menu with ADM's full set in expert mode; simple mode shows Pause/Resume, Open, Share, Delete, More |
| Quick options | Options drawer and filter drawer (team1 §2A "Options drawer", "Filter drawer") | — | — | — | — | Filter sheet from the list header; quick options in a top sheet (expert) |
| Properties / details | Properties window (team1 §2A) | — | Download details (§4) | Properties dialog: name, dir, URL, referer, size, date, limits (TDM-0166) | Torrent tabs: Details, Status, Files, Peers, Trackers, Pieces | One details screen with tabs; torrent tabs as Flud; adds Why, Cost and Provenance tabs |
| Per-site settings | Site manager (per-site profile) | Hosts management menus | — | — | — | Site profiles in Settings > Sites, reachable from the details screen |
| Settings tree | Downloading, Torrent, Notifications, Automation, Cataloging, Scheduler, Top window, Interface, Browser, Data (team1 §2A) | Downloader settings 9 sections; Browser settings 11 sections (§3) | BitTorrent, Traffic limits, Advanced, Traffic mode (§4) | Downloads, Keep Alive, Retry, Background, Storage, Thumbnails, Notifications, UI, Web Browser (§3) | Preference XML census (§3.1, §4.1) | See §5: ADM's top-level groups kept; 1DM-style depth only in expert mode |
| Self-test | — | — | "Self Test" menu item present but not registered in that build (FDM-0264) | — | — | Readiness check and survival self-test are first-class (S-16) |

## 3. Information architecture

### 3.1 Navigation

Bottom navigation, mirrored in RTL (first item on the right in Arabic):

1. **التنزيلات / Downloads** — the queue (tabs: Queue, Finished, All; option "single list").
2. **المتصفح / Browser** — built-in browser (WebView, D-076).
3. **＋ إضافة / Add** — centre action; opens the add sheet (commit card from R5).
4. **البيانات / Data** — R1: statistics and per-day bytes (C7); R5: bundle ledger, spend history, planner (N-014, N-015, N-016).
5. **المزيد / More** — Settings, Sites, Help (bundled Arabic), Readiness check, About and updates.

Entry points that bypass the app's own navigation: share sheet / VIEW intent → add sheet (S-04); notification actions; widget; Quick Settings tile; app shortcuts (Add, Browser, Start all, Stop all); intent API.

### 3.2 Screen list

| ID | Screen | Purpose and main elements | Simple mode | Expert additions | Release | FR / innovation |
|---|---|---|---|---|---|---|
| S-01 | Downloads list | Rows: type icon, name (bidi-isolated), progress with text percent, speed, ETA, state chip (icon + text), network badge; header: total speed, Start all, Stop all, filter, search | Yes | Multi-select, interval select, sort options, quick options sheet, per-row segment map | R1 | C1, A6 FRs |
| S-02 | Filter and sort sheet | By state, type, category, site, date; sort by date, name, size, type | Basic filters | All filters, saved filters | R1 | C1 FRs |
| S-03 | Download details | Tabs: Overview, Why (decision trace), Cost (R5), Files (multi-file / torrent), Peers, Trackers, Pieces (torrent), Log, Provenance (R5) | Overview, Why | All tabs | R1 (Cost, Provenance R5) | A1, A4, C7 FRs; N-087, N-061 |
| S-04 | Add sheet / commit card | URL, name, folder, size probe; network rule (Wi-Fi only above size); start now / schedule. R5: cost in user currency, share of bundle, time at measured speed, choices "now / cheapest window / smaller variant" | Yes | Segments, headers, cookies, referer, user agent, proxy, checksum, mirrors, per-download speed limit | R1 (commit card R5) | B1, A1, A3 FRs; N-013 |
| S-05 | Batch add / import | Paste many links, import text file, pattern URLs; shows invalid lines | Paste many | Patterns, containers, link-grabber rules (R3) | R1 / R3 | B1 FRs |
| S-06 | Media choice sheet | Formats and qualities found by the sniffer or extractor, size per variant, "smaller variant" advice | Recommended + list | Format codes, audio/video separate, subtitles | R1b sniffer / R4 extractor | B3 FRs; N-027 |
| S-07 | Torrent add | Info, Files (select), save path, sequential, start paused | Files and Start | Trackers, limits, seeding rules | R1b | A4 FRs |
| S-08 | Browser | Tabs, address bar, incognito, captured-media badge, download intercept | Yes | User scripts, ad-block, desktop mode, site permissions (R2) | R1b | B2 FRs |
| S-09 | Queue manager | Queues, concurrency, order, schedule per queue | Single queue | Named queues, post-actions (R3) | R1 / R2 / R3 | A6, B6 FRs |
| S-10 | Scheduler | Start/stop time, days, conditions (Wi-Fi, charging, battery), per-download schedule | Night-time preset | All conditions, tariff windows (R5) | R1 | B6 FRs; N-018 |
| S-11 | Data / statistics | Bytes per day, per network, per site; R5: bundles with expiry, spend history, "use it before it expires" | Totals | Per-site, per-SIM, export | R1 / R5 | C7, A3 FRs; N-014–N-016 |
| S-12 | Settings | Groups: Downloading (including the checkpoint interval of FR-348 in expert mode), Network, Torrent, Browser, Notifications, Storage, Scheduler, Interface (language, numerals, theme), Data, Backup (backups exclude credentials unless the user opts in with an export password, which encrypts them; never in Android backup; rule CR-1, NFR-SAF-01) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export), Advanced | Short list per group | Full list per group (1DM-depth) | R1 | C5 FRs |
| S-13 | Site profiles | Per-site headers, cookies, credentials (vault), proxy, connection limits | — (hidden) | Yes | R1 | C5, A3 FRs; NFR-SAF-01 |
| S-14 | Credential vault | Stored logins, lock (PIN/biometric); export includes passwords only when the user ticks "include passwords" and sets an export password (the file is then encrypted); credentials never go into Android backup or device transfer; no plain CSV export (single rule CR-1, NFR-SAF-01) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export) | Only when used | Yes | R2 | C6 FRs; NFR-SAF-01 |
| S-15 | Error explainer | Plain-language cause, what the app already tried, one suggested action, "copy details"; a captive-portal suspect says "this network shows a login page instead of the file — log in, then resume" (spike X5) | Yes | Raw HTTP status and log | R1 (basic) / R2 (full) | C7 FRs; NFR-REL-04, NFR-REL-05 |
| S-16 | Readiness check and survival self-test | Notification permission, battery optimisation, exact alarms, manufacturer steps, short screen-off test with pass/fail | Yes (onboarding) | Detailed report | R1 | C8 FRs; C-0471; N-008 |
| S-17 | Onboarding | Language (Arabic default when the system is Arabic), simple/expert, life-situation preset (N-088), readiness check | Yes | — | R1 | C3, C8 FRs |
| S-18 | Help | Bundled Arabic/English help, searchable offline; an "Installing and updating" page covers unknown sources, Play Protect prompts, the advanced flow and ADB (Release_Strategy V6; D-077) | Yes | — | R1 | NFR-L10N-04; N-086 |
| S-19 | Updates and about | Version, update check (user-controlled), change list; when Android refuses an update: reason, "open download page", advanced-flow steps and ADB steps (ADR-015 item 9; D-077). No "Rate this app" link in the direct-APK build (no store listing, C-0515, FR-302). The signing-certificate fingerprint / authenticity screen is not shown (anti-tampering DEFERRED, System_Architecture §9.7; N-111 R5) | Yes | Update channel (R2) | R1 | C8, C9 FRs; N-111 |
| S-20 | Site grabber | Start URL, depth, filters, estimate before fetch | — | Yes | R3 | B4 FRs |
| S-21 | Remote control | Local API / web UI on/off, address, token, connected clients | — | Yes | R2 (REST) / R3 (RPC, web UI) | A5 FRs; NFR-SAF-02 |
| S-22 | Accounts and cloud | Hoster, debrid and cloud accounts | — | Yes | R4 | A5, B7 FRs |
| S-23 | Plugins and Extractor Pack | Install, update, roll back the pack; permissions per plugin | Pack status only | Yes | R4 | B3, A5 FRs; D-076 |
| S-24 | Visit mode sheet | "How long will you stay?" → list of what will finish, in order | Yes | — | R5 | N-021 |
| S-25 | Offline share | Pick files → QR → progress, verification result on both phones | Yes | — | R5 | N-028 |
| S-26 | Sneakernet list | Export request list; import returned files; verification and closing | Yes | — | R5 | N-029 |
| S-27 | Family profiles | Child profile: allowed sources, quota; parent approval queue | Yes | — | R5+ | N-064 |
| S-28 | Phone-to-phone update | Receive update; signature and version check result | Yes | — | R5 | N-106, N-111 |

### 3.3 System surfaces

| Surface | Content | Rules | FRs |
|---|---|---|---|
| Progress notification | Name, percent, speed, ETA; actions Pause/Resume, Stop, Open on completion | One summary notification for many tasks; mandatory for UIDT/FGS (build plan §3.7); RTL-correct (NFR-RTL-09); promoted Live Update only for the main active download, silent fallback | C2 FRs |
| Completion / failure notification | Result, "why" for failures, one action | Spoken by TalkBack; optional sound/vibration | C2 FRs; NFR-A11Y-03 |
| Six-hour limit notification | "Downloads paused by Android's time limit — tap to continue" | One tap resumes (build plan §3.7 rule 1); written and tested before the R1a freeze (RT-OBJ-013) | NFR-REL-07 |
| Low-space pause notice | "Storage almost full — downloads paused; they resume when space is freed" with "free space" action | Task PAUSED with reason LOW_SPACE, resumes by itself (API §2.2; ADR-006) | C4 FRs |
| Copied-link offer | When the app comes to the foreground and the clipboard holds a link: "Download the copied link?" | Android 10+ lets only the focused app read the clipboard, so there is no background clipboard monitoring; B-0029 is offered this way and not counted as ADM parity (RT-OBJ-013) | B1 FRs |
| Update refused notice | "Android did not install the update" with the reason and the actions of S-19 | No silent retry (ADR-015 item 9) | FR-294 |
| Resumed-after-stop notice | After the process was killed or the phone lost power: "Downloads resumed after the app was stopped" with the cause when known (ApplicationExitInfo) and the tasks affected | Shown once at next start; no action needed; TalkBack reads it (R1, correction round 1, finding F-11) | FR-348; N-008 |
| Proxy failure notice | "Proxy not reachable — downloads paused" with "change proxy" | Never falls back to a direct connection silently (NFR-PRIV-08) | FR-032, FR-037 |
| Widget | Active count, total speed, Start all / Stop all, Add | Reflects true state | C2 FRs |
| Quick Settings tiles | Start/stop all; R2: up to four configurable tiles | — | C2 FRs |
| Overlay window | ADM's top window and overlay progress | Optional: overlay is a restricted setting for sideloaded apps (C-0175 notes; the restriction is to be verified against platform documentation before the R1b freeze, RT-OBJ-013); the app works fully without it | C2 FRs |

## 4. Simple and expert mode

| Aspect | Simple mode (default) | Expert mode |
|---|---|---|
| Who | U1, U2, U3, U5 | U4, U6 |
| Add sheet | URL, name, folder, network rule, start now / schedule | Plus segments, headers, cookies, proxy, checksum, mirrors, limits |
| Row menu | Pause/Resume, Open, Share, Delete, More | ADM's full row menu (A024–A042) and more |
| Settings | About 25 settings across the groups, each with a one-line effect on data and battery (N-087 principle) | Everything, grouped as in §3.2 S-12; search across settings |
| Errors | Plain text and one action | Plus HTTP status, headers, log excerpt |
| Switch | Settings > Interface and onboarding; per-screen "show advanced" link | Same switch returns to simple |
| Rule | Simple mode never hides a safety prompt or a cost warning; expert mode never removes simple-mode explanations | — |

The exact simple-mode settings list is written in Phase 10 with the test plan; it must include every setting needed by the R1 parity list's T0 rows that ADM shows on its first settings level.

## 5. Signature innovation screens

| Innovation | Where it appears | Content | Interaction rules |
|---|---|---|---|
| Commit card (N-013) | S-04 before start, for downloads above a user threshold | Size; estimated cost in the user's currency from their tariff or N-109; share of remaining bundle; time at measured speed; risk line (link expiry, storage) | Three buttons: Now, Cheapest window, Smaller variant (when one exists). "Don't show below X MB" setting. Never more than one extra tap |
| Why-panel (N-087) | S-03 "Why" tab; tap on any state chip; "why?" link on every waiting row | Rule that applies; its effect ("waits for the night bundle; saves about N"); what would change it; link to the rule | Every state of the state machine has a why-text (FR X-1). TalkBack reads the chip as "state, reason" |
| Link-expiry chip (N-001) | Row and S-03 | Countdown when expiry is visible; "expiry unknown" otherwise | Warning before start when the link expires before estimated completion |
| Bundle ledger and spend history (N-015, N-014) | Data tab | Bundles per SIM with size, price, expiry; remaining; per file, site and day spend | Entering a bundle takes one screen; operator message paste (N-017) fills fields |
| Use-it-before-it-expires planner (N-016) | Data tab banner near bundle expiry | Proposed items that fit the remaining balance | One approval starts them; nothing starts without approval |
| Visit mode (N-021) | Prompt when a new good network appears (opt-in) and from the Data tab | Duration input; list of tasks that will finish | Only tasks predicted to finish are started |
| Survival self-test (N-008) | S-16 | Pass/fail for this phone; manufacturer steps; next-launch "why the app was stopped" card | Plain Arabic; one action per problem |
| Provenance (N-061) | S-03 Provenance tab; share sheet attaches it | Source, redirects, time, hash, verification result | Read-only; travels with shares |
| Offline share, sneakernet, phone-to-phone update (N-028, N-029, N-106) | S-25, S-26, S-28 | QR pairing; verification result shown on both sides | Permission asked only at start with reason (sponsor question Q5) |

## 6. Arabic-first and RTL rules

All of NFR-RTL-01..09 apply. Screen-level rules:

1. **Mirroring.** Layout follows the locale direction. Navigation, back arrows, list chevrons mirror. Media play/pause icons do not mirror. **PR decision (for review):** progress bars fill from the start side (right in Arabic), matching reading direction; percent text sits at the end side.
2. **Mixed text.** File names, URLs, paths, sizes and speeds are bidi-isolated inside Arabic sentences; URLs and paths render LTR; a file name's extension never jumps to the wrong side (Team 8 §5.3).
3. **Numerals.** One setting controls all numbers (Western or Arabic-Indic); default pending sponsor question Q1. Sizes keep unit symbols in the chosen script consistently.
4. **Plurals and units.** Six Arabic plural forms; no concatenated strings; time and size units localised.
5. **Truncation.** Middle ellipsis for long file names so the extension stays visible; tested at 200% font scale (S9).
6. **Search.** Arabic search ignores diacritics and normalises letter variants where the user would expect a match (NFR-RTL-05).
7. **Arabic help and errors** are written in Modern Standard Arabic, short sentences, reviewed by a native speaker each release (NFR-L10N-03). Dialect use is a sponsor decision, not made here.

## 7. Accessibility rules per pattern

| Pattern | Rule | NFR |
|---|---|---|
| Download row | One focusable item; reads "name, state, percent, speed, time left"; custom actions for Pause/Resume, Open, Share, Delete | NFR-A11Y-01, -02 |
| Progress | Range info; live-region updates at user-chosen steps (default every 10% — PR proposal) and on state change | NFR-A11Y-02 |
| Icon buttons | Text label in both languages; tooltip on long-press | NFR-A11Y-01 |
| State chips | Icon + text; colour secondary | NFR-A11Y-04 |
| Actions | Spoken confirmation ("download paused") and optional haptic | NFR-A11Y-03 |
| Dialogs and sheets | Focus moves to the title; Back closes; destructive actions need a second confirmation that TalkBack reads fully | NFR-A11Y-03 |
| Commit card | Reads size, cost, time, then the three choices; no timed auto-start | NFR-A11Y-03 |
| Keyboard / D-pad / switch | Every screen operable; visible focus; shortcuts on large screens (R3) | NFR-A11Y-06 |
| Font scale | Layouts reflow to 200%; no fixed-height text rows | NFR-A11Y-05 |

## 8. Large screens, DeX and TV

- **R3:** two-pane layout on tablets, foldables, Chromebooks and DeX (list + details); resizable windows; keyboard shortcuts; right-click menus; drag and drop of links and files (R-0111 to R-0118; Directive Part 4 Part 2 §1).
- **R4:** Android TV interface with D-pad focus and "send a link from the phone" (C-0463; build plan §5.6).

## 9. Usability validation

- Before each release: task-based tests with target users. For each R5 innovation: at least 10 Yemeni users (build plan §5.7). The task set and pass rate are written in Phase 10 (Quality_Acceptance_Standards.md, class UX).
- Before R1a: an Arabic TalkBack user completes add, pause, resume, open and delete without sighted help (NFR-A11Y-07).
- Competitor layouts in §2 are inferred from resources; a device walk-through of ADM (build plan R0 inventory) must confirm placements before the R1a layout freezes.

## 10. Open design questions

| # | Question | Owner |
|---|---|---|
| UX-1 | Numerals default (Q1) | Sponsor |
| UX-2 | Progress bar direction in RTL — confirm the PR decision in §6 with users | Team H |
| UX-3 | Bottom navigation vs ADM-style drawer for ADM users switching — test both in the R1a closed test | Team H, Team M |
| UX-4 | Default live-region step for progress announcements | Team H with TalkBack users |
| UX-5 | Commit card threshold default (size above which it appears) | PR after beta data |

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| RT-OBJ-012 | Release column: torrent add (S-07), browser (S-08) and the media sniffer (S-06) move to R1b; everything else in R1 is R1a | Development_Roadmap §2 |
| C-1, C-6, D-077 | S-19: refused-update actions (download page, advanced flow, ADB); no "Rate this app" link without a store listing (C-0515, FR-302); S-18 install help | ADR-015 item 9; Release_Strategy §4 |
| §9.7 consistency | S-19 no longer shows a signing-certificate fingerprint (anti-tampering removed in correction round 1; N-111 is R5) | System_Architecture §9.7 |
| RT-OBJ-013 | Six-hour notice tied to the R1a freeze; copied-link offer replaces background clipboard monitoring (B-0029); overlay restriction to be verified before R1b | Red_Team_Report |
| R-P2 | Low-space pause notice | ADR-006; API §2.2 |
| D-078 | OD-7 markers replaced by "approved by sponsor ruling D-078" (CR-1 unchanged) | D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
