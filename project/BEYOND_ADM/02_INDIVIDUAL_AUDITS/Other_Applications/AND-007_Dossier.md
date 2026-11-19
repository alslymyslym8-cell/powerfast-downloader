# Application Dossier — Loader Droid (Android)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); **short form**, every section present |
| Owner role | Team A, Android download managers (Deliverables Map row 3). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-06 / N-12 / N-16 applied by VR-C2 (correction log). **Documentation-only dossier (D-086 / D-087)** — excluded from audited-application counts. Tier 1 by D-081; **historical reference** (discontinued: last version 1.0.1, builds 2018, vendor website gone) |
| Inputs used | CafeBazaar listing (WebFetch); ghacks review 2013 (WebFetch); AlternativeTo page (WebFetch); Malavida page (WebFetch); DroidViews roundup 2017 (WebFetch); one web search; `team4_android.md` §3 (27 rows), lines 1308, 1336, 1338, 1357, 1409; `board_A_review.md` §2.3 row 24; `board_C_review.md` C18; `team8_user_needs.md` rows 7, 26; `baseline_master.csv` (34 rows cite Loader Droid) |
| Limits | No APK, no install (D-079); no vendor documentation exists any more (website gone, S3). Google Play listing was not readable for team4 and was not retried. Every feature here rests on a store listing (E) or third-party reviews (D) from 2013–2019; none is verified. The reviews predate the last build, so the last build may differ. This is a **Documentation-only dossier** (D-082(3) as amended by D-086 and D-087; definition in `_Dossier_Template.md`): no access to the product; lines are PARTIAL only where vendor documentation (A), a store listing (E) or credible third-party evidence (D) covers them, never INSPECTED; every other line NOT INVESTIGATED; **excluded from audited-application counts**. D-086 names AND-007 expressly, and D-087 allows its PARTIAL lines to rest on the third-party reviews (class D) and the store listing (E); the question the first draft put to the Board is answered |

**ملخص عربي.** ملف مختصر لتطبيق Loader Droid (الحزمة org.zloy.android.downloader، المطوّر Dmitry Voronkevich). التطبيق متوقف (آخر إصدار 1.0.1، وموقع المطوّر لم يعد موجوداً)، لذلك هو مرجع تاريخي فقط. لم نصل إلى التطبيق نفسه ولا إلى أي توثيق رسمي؛ كل ما هنا مأخوذ من صفحة المتجر CafeBazaar (فئة E) ومراجعات خارجية (فئة D) بين 2013 و2019، ولا شيء منه مُتحقَّق. أبرز ما يُذكر عنه: تحديد نوع الشبكة المسموح لكل تحميل على حدة (واي فاي افتراضياً، مع إمكانية إضافة بيانات الجوال والتجوال)، واستبدال رابط منتهٍ برابط مرآة مع الاحتفاظ بالتقدم، و«وضع الصفحة الخاصة» حين تُشارَك صفحة ويب بدل الملف، ومنع تنزيل صفحات HTML افتراضياً، وتطبيق مرافق لاعتراض الروابط. ثلاثة أجزاء لكل ملف، وجدولة ضمن نافذة زمنية، وثيمان فاتح وداكن.

Application ID: AND-007 · Team: A · Lead Analyst: A-T1 (Phase 2 audit team A agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2A (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule

D-079: store listing → **E**; independent reviews and directories (ghacks, Malavida, DroidViews, AlternativeTo) → **D**, confidence Low (old, non-technical, no version stated in two of them). No vendor documentation (A), no source (C), no APK reading (D-static), no testing (B).

## Sources

| Label | Source | Version | Access date | SRC ID |
|---|---|---|---|---|
| S1 | CafeBazaar https://cafebazaar.ir/app/org.zloy.android.downloader?l=en | 1.0.1; 5K+ installs; 5 MB | 2026-11-18 | SRC-00130 |
| S2 | ghacks, M. Brinkmann, 19 May 2013 https://www.ghacks.net/2013/05/19/loader-droid-impressive-android-download-manager-with-resume-capabilities/ | not stated | 2026-11-18 | SRC-00589 |
| S3 | AlternativeTo https://alternativeto.net/software/loader-droid/about ("Discontinued — Website is no longer available") | — | 2026-11-18 | SRC-00095 |
| S4 | Malavida https://malavida.com/en/soft/loader-droid/android (review 11 Jun 2019; Android 2.3+; in-app purchases) | 1.0.1 | 2026-11-18 | not registered |
| S5 | DroidViews roundup https://www.droidviews.com/?p=85071 (28 Apr 2017) | not stated | 2026-11-18 | not registered |
| S6 | `team4_android.md` §3 and lines 1308–1409 (IzzyOnDroid SDK flags, GeekChamp 2026 list) | — | 2026-11-18 | — |
| S7 | `baseline_master.csv` (34 rows citing Loader Droid) | — | 2026-11-18 | — |

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | PARTIAL: list grouped by file type, notification progress, built-in browser named; no screenshot read | D, E | S1, S2 |
| 2 | Every settings screen and submenu | PARTIAL: individual settings named in a review (auto-add, sound, network types, speed limit, media rescan); no settings tree | D | S2 |
| 3 | Advanced and expert settings | NOT INVESTIGATED: no source describes them | — | — |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED: no source | — | — |
| 5 | Task details and context menus | PARTIAL: "loading menu" before start, link replacement per item; fields unknown | D | S2, S1 |
| 6 | Queue management and scheduling | PARTIAL: scheduling within a time window; queue rules and concurrency UNKNOWN | D, E | S2, S1 |
| 7 | Browser integrations and extensions | PARTIAL: interception from browser and apps, share menu, companion "LD Ultimate Link Interceptor", built-in browser | D, E | S2, S1, S5 |
| 8 | Protocols and file formats | NOT INVESTIGATED: no source states protocols (HTTP assumed by nobody; UNKNOWN) | — | — |
| 9 | Import and export | NOT INVESTIGATED: no source | — | — |
| 10 | Notifications and background behavior | PARTIAL: notification progress; completion sound; scheduled jobs fail unless whitelisted (GeekChamp via team4) | D, E | S1, S2, S6 line 1357 |
| 11 | Error handling and recovery | PARTIAL: auto pause on connection loss, auto resume, resume after pause, link replacement | D, E | S1, S2, S4 |
| 12 | Advanced configuration | NOT INVESTIGATED: thread count (3) stated as fixed behaviour, not as a setting; no other source | — | S2 |
| 13 | Accessibility and customization | PARTIAL: light and dark themes; languages and accessibility UNKNOWN | E | S1 |
| 14 | Developer APIs and integrations | NOT INVESTIGATED: no source (companion interceptor app suggests an intent contract; UNKNOWN) | — | — |
| 15 | Release-note-only features | NOT INVESTIGATED: no release notes found (S4 has none; vendor site gone) | — | S3, S4 |
| 16 | Documentation, source code or testing discoveries | NOT INVESTIGATED: no documentation, source or APK available | — | — |
| 17 | Release history | NOT INVESTIGATED: only "1.0.1" and team4's "last builds 2018, last store update 30 Jan 2019"; no changelog | — | S1, S4, S6 |
| 18 | Developer documentation | NOT INVESTIGATED: none exists that we could find; website gone | — | S3 |

## Screen and setting inventory

| Screen or menu | Path | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Download list | Launcher | Grouped by file type; progress | PARTIAL | D | S2 |
| Readme / tutorial pages | First run; reopenable | Series of pages, skippable | PARTIAL | D | S2 |
| Loading menu (add dialog) | Intercept, share or + | Change settings before start; skipped if "add loadings automatically" is on; fields UNKNOWN | PARTIAL | D | S2 |
| Built-in browser | UNKNOWN path | Detects downloadable links; finds audio / video on pages; special page mode | PARTIAL | D, E | S1, S2 |
| Settings | UNKNOWN path | Add loadings automatically; completion sound; allowed networks (Wi-Fi default, mobile, roaming); speed limit; media rescan; theme light / dark; schedule window | PARTIAL (names only, from a review and a listing) | D, E | S1, S2 |
| Per-download network rule | UNKNOWN | Allowed connection types per link | PARTIAL | E | S1, S3 |
| Notification | Status bar | Progress | PARTIAL | E | S1 |
| Pro / licence key screen | UNKNOWN | Buy key: removes ads; ad area can show download info | PARTIAL | D, E | S1, S2 |
| Context menus, details, about | — | — | NOT INVESTIGATED | — | — |

## Sections

1. **Identity and developer.** Loader Droid, package `org.zloy.android.downloader`, Dmitry Voronkevich (S3, S4); UI and art by Dmitry Il'chenko (S1). Proprietary, free with ads (S3, S1).
2. **Platforms.** Android only; Android 2.3+ (S4, D). Target SDK UNKNOWN.
3. **Version and research date.** 1.0.1 (S1, S4); last builds 2018, last store update 30 Jan 2019 per team4 (S6, not re-read). Research date 2026-11-18. **Historical reference.**
4. **Official documentation.** None available: website gone (S3); in-app readme pages exist per S2 but were not seen.
5. **Complete feature inventory.** Team4 §3 holds 27 rows (S6; Board A row 24: 5 points V on CafeBazaar). This audit re-read S1–S5:

   | Local ID | Feature | Status | Class | Source |
   |---|---|---|---|---|
   | LD-01 | Downloads in three parts per file | Advertised / reviewed | D, E | S2, S1 |
   | LD-02 | Resume after interruption or pause | Advertised | D, E | S1, S2, S4 |
   | LD-03 | Auto pause on connection loss, auto resume | Advertised | D, E | S1, S3, S4 |
   | LD-04 | Interception of downloads from browser and other apps, no setup | Advertised | D, E | S1, S2 |
   | LD-05 | Companion app "LD Ultimate Link Interceptor" | Reviewed | D | S2 |
   | LD-06 | Share-menu entry; manual add | Reviewed | D | S2 |
   | LD-07 | Loading menu before start; "add loadings automatically" skips it | Reviewed | D | S2 |
   | LD-08 | Per-link allowed network types; Wi-Fi only by default; mobile and roaming optional | Advertised / reviewed | D, E | S1, S2, S3 |
   | LD-09 | Scheduling within a time window | Advertised / reviewed | D, E | S1, S2 |
   | LD-10 | Speed limit | Reviewed | D | S2 |
   | LD-11 | Link replacement (mirror or new link, keep progress) | Advertised / reviewed | D, E | S1, S2 |
   | LD-12 | Built-in browser detecting downloadable links | Advertised | D, E | S1, S5 |
   | LD-13 | Media discovery on web pages | Reviewed | D | S2 |
   | LD-14 | HTML pages blocked by default; special page mode to point at the media link | Reviewed | D | S2 |
   | LD-15 | Grouping by file type | Reviewed | D | S2 |
   | LD-16 | Media rescan after download | Reviewed | D | S2 |
   | LD-17 | Completion sound (can be switched off) | Reviewed | D | S2 |
   | LD-18 | Notification progress | Advertised | E | S1 |
   | LD-19 | Light and dark themes | Advertised | E | S1 |
   | LD-20 | Readme tutorial pages, skippable and reopenable | Reviewed | D | S2 |
   | LD-21 | Ad-supported; a licence key (bought as a separate "activator" app on Google Play) removes ads and adds pro features (S1); a pro version removes ads (S2). "Ad space shows download info" is in neither source — UNKNOWN | Advertised / reviewed | E, D | S1 (re-read 2026-11-18, WebFetch: "This application is ad-supported", "please buy a license key at …com.zloy.android.downloader.activator"); S2 |
   | LD-22 | "Music Library" | Directory tag only | F | S3 |
6. **Advanced features.** Per-link network policy (LD-08); link replacement (LD-11); special page mode (LD-14); companion interceptor (LD-05).
7. **Small features and settings.** Auto-add switch (LD-07); media rescan (LD-16); completion sound (LD-17); reopenable tutorial (LD-20).
8. **Hidden or less obvious capabilities.** NOT INVESTIGATED (no product access).
9. **Download engine technologies.** UNKNOWN beyond "three parts per file" (S2).
10. **Protocols and file types.** UNKNOWN. "Any file type" (S1, S4) refers to content, not protocols.
11. **Browser integrations.** LD-04, LD-05, LD-06, LD-12.
12. **Automation capabilities.** Time-window schedule; network- and connectivity-driven pause / resume (LD-03, LD-08, LD-09). Charging condition: only a 2026 list claims it (S6, unverified) — UNKNOWN.
13. **Interface and customization.** Two themes; reviews call it dense with a steep learning curve (team8 row 26, S6 line 1363).
14. **Performance characteristics.** No measurements. Malavida's "about three times faster" is a reviewer claim, not a benchmark (S4, §9c).
15. **Security and privacy (§24).** Credential storage, safe connections, authentication, data protection, file integrity, archive extraction: all **UNKNOWN** — no source addresses them. Team4 reports AdMob and Google Analytics from IzzyOnDroid (S6, not re-read here).
16. **Offline capabilities.** UNKNOWN beyond pausing while offline.
17. **Limitations.** Discontinued; Android 2.3-era app; no vendor documentation; reviews are old.
18. **Missing features.** UNKNOWN as a whole; no source mentions torrent, FTP, media extraction, proxy or export.
19. **Pricing and licensing.** Free with ads; licence key (in-app purchase) removes ads and "unlocks pro features" (unnamed) (S1, S4). Proprietary. Payment infrastructure out of scope.
20. **Strengths and weaknesses.** Strengths (as described): per-link network rules, link replacement, page-mode handling. Weaknesses: abandoned, dense UI, ads.
21. **Features worth adopting.** Per-link allowed networks with roaming as a separate choice; "block HTML page downloads" default with a guided fallback to pick the real media link; mirror / new-link replacement keeping progress (already master A-0143).
22. **Features worth improving.** Schedule as a window plus per-download start time; companion interceptor replaced by standard intent filters and share target.
23. **Features not worth implementing.** A separate interceptor app (Android intent filters cover this); reusing an ad area for stats (we ship no ads).
24. **Technical feasibility on Android.** All described features are feasible on minSdk 26 (network constraints, WorkManager windows, share and VIEW intents). Nothing depends on old-Android behaviour except possibly the "intercept any download" claim, whose mechanism is UNKNOWN.

## Master list cross-check (S7)

34 rows cite Loader Droid. 30 are consistent with the sources read here (D / E, none verified). **Not confirmed (4):**

| Master row | Claim | Finding |
|---|---|---|
| B-0022 Non-direct link opens in built-in browser | Loader Droid cited | No source read says this; nearest is "special page mode" (B-0023) |
| C-0097 Editor: link and file name with Start / Add | Loader Droid cited | Loading menu exists (S2) but its fields and buttons are not described |
| C-0479 Ad networks and SDKs | Loader Droid: AdMob, Google Analytics | Rests on IzzyOnDroid via team4; not re-read; S1–S5 say only "ad-supported" |
| C-0488 What Loader Droid Pro gates | Pro feature list | Only ad removal is named (S2); "unlock pro features" unnamed (S1); list UNKNOWN |

Note on A-0112 (global speed limit, "changeable live"): a speed limit is confirmed (S2); "changeable live" is not.

## Proposed new master rows

None. Every capability found in S1–S5 already has a master row (A-0143, A-0225, A-0230, B-0020…B-0025, B-0067, C-0044, C-0304, C-0325, C-0480).

## Conflicts between sources

| # | Topic | Claim A | Claim B | Resolution |
|---|---|---|---|---|
| C1 | Status | "possibly delisted, unverified" (team8) | Discontinued, website gone (S3; board_C C18) | Discontinued |
| C2 | Charging condition, higher Pro limits | GeekChamp 2026 list (S6) | No other source | Unverified; GeekChamp judged low reliability (S6 line 1416) |
| C3 | Minimum Android | Android 2.3+ (S4) | Not stated elsewhere | Single source, D Low |

## Unknowns and investigation tasks

| Task | Question | How |
|---|---|---|
| T-A7-01 | Protocols, engine, settings tree | Only a genuine APK (static reading) could answer; not requested — historical product, low value |
| T-A7-02 | Interception mechanism | Same |
| T-A7-03 | Pro feature list | Same |

## Coverage statement

Documentation-only dossier (D-082(3), D-086, D-087; excluded from audited-application counts). `Tier1_Evidence_Verification.csv`: no rows for AND-007 (NOT CHECKED). Checklist: INSPECTED 0 / PARTIAL 8 (1, 2, 5, 6, 7, 10, 11, 13) / NOT INVESTIGATED 10 (3, 4, 8, 9, 12, 14, 15, 16, 17, 18) · Features by evidence class (22 rows, dual where two sources): A 0 / B 0 / C 0 / D 19 / E 11 / F 1 — none verified · Master: 34 rows cite Loader Droid, 30 consistent, 4 not confirmed · Proposed new rows: 0 · Open questions: 3 · Conflicts: 3

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | No product access; all evidence D / E |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (documentation-only) | N-06 (label question answered by D-086 / D-087), N-12 (LD-21), N-16, N-05 |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Conditions applied (log below) | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source |
|---|---|---|---|
| 1 | N-06 label | Board question removed; labelled documentation-only dossier per D-086 / D-087 in Status, Limits and Coverage | Decision_Log D-082(3), D-086, D-087 |
| 2 | N-12 LD-21 | Rewritten: licence key / pro removes ads (S1, S2); "ad space shows download info" marked UNKNOWN (in neither source) | S1 CafeBazaar re-read by WebFetch (class E listing; summarising tool, quotes checked for the two sentences used) |
| 3 | N-16 Tier 1 file | Coverage states no AND-007 rows in `Tier1_Evidence_Verification.csv` (NOT CHECKED) | IR-05 N-16 |
| 4 | N-05 Verifier | Verifier named: VR-C2 | D-090 |
