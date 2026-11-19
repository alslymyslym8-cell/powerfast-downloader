# Product Requirements Document — Download Module (fast track, Wave 1)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | PR (Deliverables_Map.md item 9) |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19): count block updated for the BD-06 §24 fixes (tests 1,151, 798 active; FRs unchanged at 383); see the last correction log. Earlier: Board ruling D-091 (2026-11-18): §4 minimum line, §7 R2, R3 and unscheduled rows, §10 held count and §11 FR line re-synced (2,690 prioritised; 8 dossier proposals S-0100…S-0107 accepted, S-0107 excluded). Earlier: Board ruling D-088 (2026-11-18) applied (§7 release rows, §4 minimum line, §10 held count, §11 FR range; see the last correction log). Earlier: Board ruling D-084 applied (2026-11-18; §6 non-goal row, §7 R1a, R2, R5 rows; see the last correction log). Correction round 3 (PR, 2026-11-18): D-077 carried into §1, §7, §10; R1 split into R1a and R1b with counts from the re-synced CSV; D-079 holds; overnight decisions final per D-078 (see the correction log at the end). Earlier: circumvention correction 2026-11-18 (Team P with the Chief Architect; §6 non-goal row and R4 row; see the correction log at the end). Aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: risk 13 wording per OD-4). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) carried the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced (marker resolved in correction round 3: the sponsor approved OD-1…OD-4 and OD-6…OD-8 in D-078; OD-5 stays open); requirement substance unchanged. |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Inputs used | Directive Part 3 (lines 47–87), Part 4 Part 2 §1 (users), Part 6 (scope); Decision_Log D-075, D-076; `/home/claude/out/build_plan.md` §1, §2.7, §3.7, §5, §7; `/home/claude/research/team8_user_needs.md` §1, §2, §5, §7, §8; `innovations_summary.md`; `requirements_report.md`; `Feature_Prioritization.md/.csv` (this phase, re-synced with the 2,727-row baseline of 10:39; re-synced again in correction round 3 with the 2,738-row baseline of 18:34); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md`; `/home/claude/project/SPIKES/SUMMARY.md`; Android for Cars developer page https://developer.android.com/training/cars (read 2026-11-18, for the Android Auto non-goal) |
| Limits | Written before Phases 5–7 (no Red Team, innovation or feasibility sign-off existed). User evidence is thin: Team 8 could not read Reddit, XDA, 4PDA or Arabic forums, and Board C called its priorities hypotheses, not findings (build plan §1.2). No user interview has taken place. Every number below is either a build-plan proposal marked as such or a method with the threshold left open |


> **Current counts — Board ruling D-093 (2026-11-19):** as D-091 below, except test cases: 1,151 (798 active, 49 held, 304 retired; 13 new cases TC-01139…TC-01151 for the §24 items split per release and for file-name containment; TC-00266 and TC-00275 retired). FRs 383 active, unchanged.

> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

هذه الوثيقة تعرّف وحدة التنزيل في منصة BEYOND ADM: ما هي، ولمن، وما الذي يجب أن تحققه، وما الذي لن تفعله، وماذا يدخل في كل إصدار. المستخدم الأول شخص اتصاله ضعيف ومتقطع وغالٍ (باقات صغيرة محدودة المدة، انقطاع كهرباء طويل)، يستعمل العربية أولاً، وكثيراً ما لا يملك حاسوباً فيكون الهاتف جهازه الوحيد. لذلك الأهداف بالترتيب: لا يضيع بايت دُفع ثمنه، ويستمر التنزيل في الخلفية، ويعرف المستخدم الكلفة قبل أن يصرفها، وتعمل الواجهة بالعربية ومع قارئ الشاشة من اليوم الأول، بلا إعلانات وبلا تتبع. الإصدار الأول (R1) هو تكافؤ ADM كاملاً تقريباً (491 ميزة P0) مع موثوقية أعلى، ويشمل بعد التصحيح الاستئناف بعد موت العملية وانقطاع الكهرباء. معايير الخروج لكل إصدار مكتوبة صراحةً، وأُزيلت منها بنود الدفع والاختبارات الأمنية المتخصصة لأنها خارج النطاق الحالي. الإصدارات التالية: تكافؤ تطبيقات Android الأخرى، ثم أدوات سطح المكتب، ثم المصادر الشاملة والإضافات، ثم الابتكارات المميزة مثل بطاقة القرار وسجل الصرف والمشاركة بلا إنترنت. كل مقياس نجاح هنا طريقة قياس واضحة، والأرقام النهائية تُثبَّت بعد قياس ADM و 1DM على الجهاز نفسه.

تصحيح الجولة الثالثة (18-11-2026): قرار صاحب المشروع D-077 (عدم التسجيل كمطوّر لدى Google) صار جزءاً من هذه الوثيقة: التوزيع بملف APK مباشر، ومخاطر التحقق من المطوّرين مسجلة بتواريخها، والمُحدِّث يتصرف بوضوح إذا رفض النظام التحديث. قسمنا الإصدار الأول إلى R1a ‏(350 ميزة) و R1b ‏(101 ميزة)، وعلّقنا 680 صفاً مصدرها الوحيد نسخة 1DM+ المعاد تغليفها (D-079). صارت قرارات الليل نهائية (D-078).

## 1. Product definition

The download module is the acquisition core of the BEYOND ADM platform. It brings files, streams and torrents into one queue, one scheduler and one data budget on an Android phone, and keeps working on a weak, intermittent and costly connection (build plan §1.1; Team 8 §7 priorities 1–3).

- **Scope of this PRD.** Wave 1 of the six-wave plan only: download managers, download engines, media and stream acquisition, torrent/P2P, browser capture, cloud and remote download (D-075). File management beyond what downloads need, documents, AI and the wider platform belong to later waves; Phases 5 onward will be re-run for them.
- **Minimum.** Everything ADM does is the floor (Board ruling D-088 (2026-11-18): T0 tier 467 of the 2,837 master rows (Board ruling D-091: 467 of 2,845), of which 407 are P0 and 13 are recorded exceptions provisional until DT-001; the draft baseline floor has 406 rows. History: T0 tier 479 of the 2,738 baseline rows of 18:34, of which 420 are in-scope features after correction round 3 and 59 are recorded only — messages, payment, duplicates, claims, excluded rows; RT-OBJ-020), except what Android blocks, what is an anti-feature, and payment (Feature_Prioritization.md §4).
- **Order of ambition.** ADM parity → other Android managers → desktop tools (IDM, JDownloader, aria2, torrent clients, yt-dlp-class capture) → original features (build plan §1.1, §5).
- **Working decisions in force (D-076, sponsor instruction 09:33, applied by PM-1):** licence strategy (b) — closed core with permissive libraries plus an optional, separately distributed GPL "Extractor Pack", subject to a lawyer's review; built-in browser on Android System WebView; Android first with a pure Kotlin/JVM core; minSdk 26, targetSdk 36. **No Google developer registration for now (D-077, sponsor 17:46, changing D-076 (a))**; the decision can be revisited before release, and its consequences are recorded as risks (§10, NFR-COMP-09).
- **Distribution (D-077):** direct APK from the project's own website and mirrors (channels in `13_ROADMAP/Release_Strategy.md`). Google Play and the F-Droid main repository are not available to the product (no developer account; closed core). The earlier working assumption D-012 (direct APK) now follows from D-077 rather than from an open channel strategy.

## 2. Users

### 2.1 Who the sponsor named

The sponsor's directives say the platform must serve everyone from ordinary smartphone users to advanced technical users, explicitly including "People who do not own a computer" (Directive Part 4, Part 2 §1) and "People who do not own a computer and want their smartphone to function as their primary digital workstation" (Directive Part 3, line 60). "The experience must be simple for beginners and exceptionally powerful for professionals" (Part 4, Part 2 §1).

### 2.2 Personas for the download module

| ID | Persona | First need | Evidence |
|---|---|---|---|
| U1 | Yemeni user on a small, time-limited mobile bundle; long power cuts; often no computer | Guaranteed resume; control of data spending; smart scheduling | Team 8 §2.1: bundles of 3–25 GB with expiry (barran.press); ~1.3 Mbps average reported by Al-Ain vs ~8.5 Mbps mobile in Internet Society Pulse (small sample) — speed varies widely; power cycles such as 8 h off / 2 h on (Al Jazeera, June 2026) |
| U2 | Owner of a weak phone (around 2 GB RAM, small storage, SD card) | Low memory use; correct writes to SD; storage pre-checks | Team 8 needs 10 and 11 |
| U3 | Current ADM / 1DM user | Same features without ads and without background stops | Team 8 needs 1 and 12; build plan §1.2 |
| U4 | Power user (protocols, automation, remote control, API) | Proxies, per-site profiles, aria2-compatible API, rules | Team 8 needs 16 and 18 |
| U5 | Screen-reader user, Arabic | Complete TalkBack experience in Arabic | Team 8 §5.2 (CHI 2026 study of 20 blind TalkBack users); Board C: innovation 49 "not found as a designed feature" (build plan §1.2) |
| U6 | Phone-only student or professional ("no computer") | Desktop-class downloads on the phone: site grabbing, archives, large files, external screen when available | Directive Part 3 line 60; Part 4 Part 2 §1 (DeX, keyboards, large screens); R-0111 to R-0118 |

**Unverified and needed from the sponsor:** phone models and Android versions in use in Yemen; neighbourhood Wi-Fi voucher ("card") networks and night bundles; operator message formats (Team 8 §2.1 last bullet, §8; build plan §1.2). They change defaults (numeral style, low-end profile, tariff windows), not the requirement set.

## 3. Problems to solve (ranked)

From Team 8 §1 and §7. Strength labels are Team 8's own; Board C treats them as hypotheses.

| Rank | Problem | Strength (Team 8) | Answer in this product |
|---|---|---|---|
| 1 | Downloads die in the background (OEM killers, Android 15 six-hour cap on dataSync services) | Very high | User-initiated data transfer jobs with foreground-service fallback (build plan §3.7); readiness check and survival self-test (C-0471, N-008); crash-safe journal so a kill costs seconds; automatic resume after process death and power cuts in R1 (FR-348) |
| 2 | Expired links force a restart | High | Link refresh with validation (A1 link-refresh rows), expiry clock (N-001), automatic re-capture (N-002) |
| 3 | Video / stream capture inside a general manager | High | HLS/DASH merge in R1; Extractor Pack in R4 |
| 4 | Extractors break constantly | Very high (volume) | Engine updates independent of app updates (B-0275), with rollback; ≤ 72 h fix delivery target (build plan §5.6) |
| 5 | One app for everything | High | One queue, scheduler and budget across HTTP, torrent, media, cloud |
| 6 | Data-cap control | High; qBittorrent request open since 2020 | Wi-Fi-only by size, metered rules (P0); bundle ledger, commit card, spend history (R5) |
| 9 | Stalls and endless "downloading" | High | Minimum-speed stall watchdog (A-0078, P0; a silence-only timeout is defeated by slow-loris, spike S2 defect 3), per-error retry policy, never restart a segment from zero |
| 10 | Storage problems (SD, FAT32 4 GB, wrong free space) | High on low-end phones | Pre-flight check with temp overhead and filesystem limits (NFR-STO) |
| 12 | Ads and paywalled basics | High | No ads, no tracking SDKs (NFR-PRIV-01/02) |
| 13 | Abandonment, fake clones | High | Signed releases; in-app updater with hash check, Android's own APK signature check on install (C-0473, P0; OD-4) (overnight decision OD-4, approved by the sponsor in D-078; it replaced a signed update manifest with pinned keys), genuine-copy check (N-111) |
| 19, 20 | Arabic names mangled; no screen-reader support | Low votes, high relevance | Arabic-first and TalkBack as acceptance conditions from R1 (NFR-RTL, NFR-A11Y) |
| 26 | Too many options | Medium | Simple mode by default, expert mode one switch away (N-086) |

## 4. Principles

Taken from build plan §1.3, unchanged in meaning:

1. **Reliability first.** No confirmed byte is lost. Every download resumes after process death or a power cut. A feature that threatens resume waits.
2. **Weak connectivity first.** Test on a slow, lossy link before fast Wi-Fi. Every default respects metered networks.
3. **Arabic first.** Arabic and English at launch. RTL and Arabic TalkBack are acceptance conditions, not later improvements.
4. **No ads, no tracking.** No advertising SDK and no analytics SDK in the build.
5. **Least permissions.** Sensitive permissions are optional and asked in context.
6. **Own engine.** Segmentation, resume and scheduling logic do not depend on a GPL component.
7. **Honesty with the user.** Plain-language errors with a suggested fix; no speed claim without a published measurement.
8. **Reliability and data saving are never paywalled** (innovation N-117, recorded here as a principle; the business model itself is out of current scope).
9. **Simple for beginners, powerful for professionals** (Directive Part 4, Part 2 §1; Research_Standards §19.9).

## 5. Goals and success measures

Every measure has a method. Where no verified benchmark exists, the threshold is set after measuring ADM and 1DM on the same device, network and files (Performance_Standards.md; build plan §7.3, spike S18). Numbers marked "build-plan proposal" are proposals from `build_plan.md`, not measured facts.

| ID | Goal | Measure (method) | Threshold |
|---|---|---|---|
| G1 | No silent data loss | Byte-identical result (SHA-256) after random kill/resume cycles on the fault-injection rig (PS-06) | 100% in 10,000 cycles — build-plan proposal treated as absolute (build plan §7.3) |
| G2 | Downloads survive the background | Share of long downloads (≥ 20 GB, screen off) that complete on the S6 manufacturer set after the readiness check | Build-plan proposal: completes on 4 manufacturers (S6). Field rate set after beta |
| G3 | No unrequested data spending | Bytes on a forbidden network during Wi-Fi-only / metered-only tests (device traffic counter) | 0 bytes |
| G4 | Users know the cost before spending | Commit-card estimate vs user-entered tariff calculation (R5) | ±10% — build-plan example metric (§5.7) |
| G5 | At least as fast as the best competitor on the same phone | Throughput ratio to curl and to ADM / 1DM / FDM on the same device and server (PS-01, PS-02) | Set after S18 measurement; never below the best competitor measured |
| G6 | Arabic-first, accessible | Manual Arabic TalkBack pass per screen per release; Accessibility Scanner; RTL defect count | 0 blocking TalkBack issues; 0 unlabeled controls; 0 first-class RTL defects (build plan §5.3 exit 5) |
| G7 | Stable on weak phones | Crash-free sessions and ANR rate from opt-in reports; engine memory on a 2 GB device (PS-04, PS-11) | Build-plan proposals: crash-free ≥ 99.5% and ANR < 0.2% at R1 beta; ≥ 99.8% and < 0.1% at 1.0. Memory threshold after S18 |
| G8 | Replace ADM for its users | Share of the ADM parity list (P0) passing acceptance at R1 | ≥ 95%, the rest in the exceptions register (build plan §5.3 exit 1) |
| G9 | Clean privacy | Tracker scan of the APK (e.g. Exodus-style class scan) and network capture of an idle app | 0 tracker SDKs; 0 connections not caused by a user action or the update check the user enabled |

## 6. Non-goals

| Item | Reason / source |
|---|---|
| DRM circumvention (Widevine, PlayReady, FairPlay), key-supplied decryption | Illegal (17 U.S.C. §1201 and equivalents); detect and refuse (build plan §1.4; rows B-0428, B-0429 EXCLUDED since 2026-11-18, before that blocked) |
| Access-control circumvention: fabricated X-Forwarded-For / geo workarounds, browser TLS-fingerprint imitation, peer-ID spoofing, JavaScript challenge solvers and PO tokens, paid or automated captcha solving, debrid hoster-link unlocking and container decryption, watermark-free variants a service withholds, IP reconnect to reset a hoster's per-IP limits (D-084 (1); a plain reconnect after network loss stays a feature); a built-in DPI-circumvention transport pending a sponsor decision | client_requirements §3, §7; Research_Standards §8, §23 ("restricted or infeasible"); NFR-LEG-03; 14 rows EXCLUDED 2026-11-18, 5 more by D-084 (1): 19 (`07_FEASIBILITY/Circumvention_Exclusions.md`) |
| Content indexing, "most downloaded" lists, built-in torrent search | Contributory-liability risk (Team 5 §6, Team 7 §7.3; A-0399 excluded) |
| SMS / USSD reading, Accessibility service, notification listener, Device Admin | Play Protect blocks sideloaded APKs requesting them in some markets (Board C V37, build plan §1.4) |
| Ads, bundled toolbars, mining | Principle 4 |
| Third-party service names or logos in the app name or marketing | Legal posture of a general download manager (build plan §1.4) |
| Vendor P2SP network or vendor cloud download (Xunlei style) | Needs servers and recurring cost (build plan §1.4; A-0110, A-0424, A-0425 excluded) |
| Android Auto / Automotive, iOS | Android Auto: download managers are not among the supported app categories (Android for Cars developer page, https://developer.android.com/training/cars, read 2026-11-18: media, communication, navigation, POI, IoT, weather; parked-only video, games, browsers (labs)). The earlier wording rested on a memory-tagged note (Team 7 [K]) and is now checked against the primary source. iOS: not in the contract (build plan §1.4) |
| Payment, billing, subscriptions, licence codes | OUT OF CURRENT SCOPE (Directive Part 6) |
| Dedicated security features (antivirus hooks, reputation, sandboxed viewers, secure deletion) | DEFERRED (Directive Part 6). The six essential safety considerations remain (NFR-SAF) |
| Wider platform functions (document tools, AI, general file manager) | Later waves (D-075) |

## 7. Release scope

Counts come from `Feature_Prioritization.csv` (Board ruling D-091 (2026-11-18): 2,970 rows, 2,690 prioritised; Board ruling D-088: 2,962 rows, 2,683 prioritised; earlier: correction round 3, re-synced with the 2,738-row master of 18:34; details in Feature_Prioritization.md §12). Exit criteria are taken from the build plan (§5.2–§5.7) and listed here in full for each release; numbers there are build-plan proposals. Build-plan exit items that fall under excluded scope are **not** release criteria here: R1 item 8 "internal security review against the §7.5 checklist" and R2 "external penetration test of WebView, intents and file handling" (dedicated security work, DEFERRED, Directive Part 6 and §25; the six §24 essential items are covered by NFR-SAF and gate every release); R2 "first real sale with a licence key" (payment, OUT OF CURRENT SCOPE); R4 "sandbox-escape test" (DEFERRED). The same list is in Quality_Acceptance_Standards.md §3.

| Release | Purpose | Rows | Main content | Exit criteria (build plan) |
|---|---|---|---|---|
| R0 (build plan Phase 0) | Decisions, spikes, project skeleton, ADM device inventory, ADM/1DM baseline measurement | 0 features | Spikes S1–S20; S18 measurement for Performance_Standards; ADM 14.0.x device inventory | A written verdict per spike; signed ADM parity list; package name and signing key handled (D-076); no Google developer registration step (D-077) |
| R1a MVP core (correction round 3, RT-OBJ-012) | Replace ADM for a Yemeni user from day one for links added by share, clipboard or intent; no ads; more reliable | 343 (Board ruling D-088 (2026-11-18): B-0579, C-0062, C-0206 moved to R2 as P1; was 346: 339 P0 + N-003, N-006, N-008 (P1) + N-004, N-084, N-085, N-086 (P3)) | Segmented HTTP engine with verified resume and journal; automatic resume after process death and power cuts with session restore (FR-348); minimum-speed watchdog; retry, checksum; HTTP(S) with headers/cookies/auth; Wi-Fi-only, metered rules, speed limits, basic proxy; one queue; share/VIEW capture, clipboard offer on return, intent API; scheduling; Arabic/English UI, TalkBack, RTL; notifications, widget, tile; in-app updater with the D-077 refusal fallback | ≥ 95% of the in-scope ADM list for R1a; 10,000 kill/resume cycles 100% byte match; 200 power cuts on 3 devices with no silent corruption; 72 h soak on the reference manufacturers the sponsor can provide (device list to be confirmed); Arabic TalkBack pass on every screen; crash-free ≥ 99.5%, ANR < 0.2% in a beta whose size is stated with the figure (the build plan's "≥ 200 testers" is not assumed: under D-077 limited distribution reaches 20 devices once verification applies; a direct-APK beta is possible before that; review C-2); APK size within the target fixed after R0. Entry to the R1a freeze: velocity measured in R0, S6/S7 and DT-001 device results, re-check of the R1a/R1b weak-evidence rows — 45 rows (R1a 40, R1b 5) built from every evidence column (status, Tier 1 NOT FOUND/CONTRADICTED, stale links, T0 without admissible ADM evidence; Feature_Prioritization.md §17.3; correction round 4, IR4-04); earlier 17 rows from `evidence_status` only (D-084 (4)) (build plan §5.3 exits 1–7 adapted; exit 8, internal security review, not adopted: DEFERRED) |
| R1b MVP completion (correction round 3) | Complete ADM parity: torrent, built-in browser with sniffer, stream capture, overlays | 100 P0 (unchanged by D-088; correction round 4: A-0392 peer views → R2) | Basic torrent (A4); built-in browser on Android System WebView with sniffer and hosts-list ad block (B2); HLS/DASH merge and DRM refusal (B3, FR-384); overlay controls with the restricted-setting fallback (FR-221) | ≥ 95% of the in-scope ADM list overall (R1a + R1b); the R1a reliability suites still pass with torrent and browser running; Arabic TalkBack pass on the new screens; overlay and clipboard fallbacks shown as NFR-REL-11 requires |
| R2 Android-market parity | No reason to stay on 1DM, FDM, AB DM, Download Navi, Turbo DM, Gopeed | 669 (Board ruling D-091 (2026-11-18): R2a 439, R2b 230; + S-0102 per-site certificate exception. Board ruling D-088: 668, R2a 439, R2b 229; + 15 accepted staging rows (P1) and B-0579, C-0062, C-0206; − A-0145, A-0239, A-0371 (now P2, R3) and C-0407 (P2, R3); was 654). Held pending DT-002 (D-079): 655 more rows proposed for R2 (669 before the 14 aliases left); they join R2 only if the genuine app confirms them | Up to 32 parts and 30 concurrent downloads; per-host rules; SOCKS5 and authenticated proxy; custom DNS; multi-network; daily data limit; FTP/FTPS; torrent trackers, PeX, IP filter, sequential; browser ad block, userscripts, password manager; multiple queues, weekday schedules; hashes; encrypted backup; import of ADM/1DM lists; REST API and webhooks (FR-369: event set, payload, retry); permission wizard; full error explainer | ≥ 90% of the unified Android list; crash-free ≥ 99.5% in public beta; published performance comparison with ADM, 1DM, FDM on the same device (build plan §5.4 without the penetration test and the licence-key sale, both out of current scope) |
| R3 Desktop parity | Bring over what transfers from IDM, JDownloader, aria2, torrent clients | 537 (Board ruling D-091 (2026-11-18): + S-0100, S-0101, S-0103, S-0105, S-0106 and ODM-0859, − S-0014 and S-0021 to legal review. Board ruling D-088: 533; + 51 accepted rows, + A-0145, A-0239, A-0371 and C-0407 from R2, − A-0174 and A-0184 (umbrella headers) and R-0021 (alias); was 481: 423 P2 + 57 P1 + N-107) | Named queues with post-actions; site grabber; LinkGrabber/Packagizer-style rules; archive extraction (safe, NFR-SAF-06); Metalink and mirrors; SFTP, SMB, WebDAV; aria2-compatible JSON-RPC and web UI; RSS torrent rules; large screens, DeX, keyboard and mouse | ≥ 85% of the portable list; AriaNg drives the app unmodified; 50 reference sites for the grabber; 72 h soak with API server running |
| R4 Universal sources and plugins | One app for everything through a sustainable plugin system | 173 (Board ruling D-088 (2026-11-18): + 12 accepted rows (yt-dlp pack, plugin rows), − A-0203 (now P4); A-0202, A-0416, A-0418, B-0288 stay in R4 as P2, R-0078 as P1; was 162); 16 rows not scheduled until legal review | Extractor Pack (without JS challenge solver or PO tokens); plugin SDK; debrid accounts only after lawyer review, never hoster-link unlocking; cloud drives; Usenet/NZB, ed2k, IPFS; gallery and e-book capture; TV interface | Extractor fix delivered ≤ 72 h after upstream release; three third-party plugins working with the SDK alone; pack size and extraction time within the S4 limits (build plan §5.6 without the sandbox-escape test, DEFERRED) |
| R5 Signature innovations | Data economy, offline sharing, usability | 25 P3 (+63 P3 in R5+; N-111 moved to R2 in the sync pass; N-013 moved to R2 and N-052 DEFERRED by D-084) | Tariff pack for the commit card (the card itself is in R2a, D-084 (3)), spend history, bundle ledger, use-it-before-it-expires planner, deadline planner, visit mode, offline sharing, sneakernet list, phone-to-phone updates, provenance record, decision trace, family profiles | Each innovation has a predefined success measure measured in beta; usability test with ≥ 10 Yemeni users per feature |
| Unscheduled | P4 experimental | 97 (Board ruling D-091 (2026-11-18): + S-0104; Board ruling D-088: 96; was 83) | Low-feasibility and enterprise rows | Revisit after Phase 7 feasibility |

## 8. Requirements documents

| Document | Content |
|---|---|
| `Feature_Prioritization.md` / `.csv` | Priority, class, release, dependencies, rationale for every row |
| `Functional_Requirements.md` | FR-001 … FR-387 (383 active after Board ruling D-091 (2026-11-18), no new FR; 383 after Board ruling D-088; earlier FR-001 … FR-381) with source rows, acceptance criteria specific to each requirement (P0 per row, P1 per behaviour), staging test-case references |
| `Non_Functional_Requirements.md` | Reliability, performance, battery, data cost, storage, accessibility, Arabic/RTL, localisation, privacy, compatibility, essential safety (§24) |
| `Performance_Standards.md` | PS-01 … PS-24: methods and how each threshold is fixed |
| `../11_UI_UX/UI_UX_Specification.md` | Information architecture, screens, simple/expert mode, RTL, signature screens, accessibility |
| `../12_TESTING/Quality_Acceptance_Standards.md` | Acceptance standards per requirement class (Research_Standards §18 list) |

## 9. Open questions for the sponsor

| # | Question | Why it matters | Source |
|---|---|---|---|
| Q1 | Default numerals: Western (0–9) or Arabic-Indic (٠–٩)? | Default for all counters, sizes and speeds | build plan §7.4 RTL item 3 |
| Q2 | Is Arabic help content bundled in the APK or downloaded? | APK size vs offline help | build plan §7.4 RTL item 9 |
| Q3 | Target phone models and Android versions in Yemen | Device matrix, low-end profile defaults | Team 8 §8; build plan §7.2 |
| Q4 | Do Wi-Fi voucher networks and night bundles exist for target users? | N-007, N-018, N-109 value | Team 8 §2.1 |
| Q5 | Accept location / nearby-devices permission for offline sharing (Android 12 and lower need location)? | N-028 feasibility | innovations_summary.md §1 item 8 |
| Q6 | Lawyer review of licence strategy (b), the Extractor Pack and debrid integration — who and when? | R4 scope | D-076; build plan §5.6 |
| Q7 | Confirm Huawei (no GMS) is in the device matrix | Background and update behaviour | build plan §7.2 |

## 10. Risks to the requirements

| Risk | Effect | Mitigation in these requirements |
|---|---|---|
| Phase 5–7 outputs did not exist when this was written | Priorities may change after Red Team and feasibility | Fast-track status; re-run Phase 8 on the full baseline (D-075) |
| The baseline is rebuilt again after this version | Priorities drift from the baseline (review finding F-1) | Baseline hash frozen in Feature_Prioritization.md header; any rebuild triggers a re-sync |
| Thin demand evidence | Wrong order of innovations | Usability tests with ≥ 10 target users per innovation before calling it done (build plan §5.7) |
| ADM inventory came from static APK reading (14.0.38), not a device | Parity list may miss settings | R0 device inventory of ADM before freezing R1 (build plan §5.2) |
| 1DM+ rows come from a third-party repackaged APK copy | Some rows may not exist in the genuine app, and some may be the repackager's additions | D-079: 665 rows that rest only on it are held (Board ruling D-091 (2026-11-18): ODM-0859 left the hold — XDM desktop evidence; Board ruling D-088: 666; 680 before 14 of them became aliases) (not scheduled) until DT-002 or a genuine APK; permission and component names are an evidence annex, not features; ODM-1338, ODM-1339, ODM-1287 struck (RT-OBJ-002) |
| No Google developer registration (D-077) | From 30 Sep 2026 unregistered apps cannot be newly installed on certified devices in the enforcement countries (Google names Indonesia, Singapore, Thailand; our files also name Brazil — conflict RT-OBJ-019); after the global phase ("2027 and beyond", no date) every new user needs ADB or the one-day advanced flow, and updates fail while the flow is off; testers through limited distribution are capped at 20 devices; R1 may land inside the global window (Red Team RT-OBJ-009) | Install-help page and updater refusal fallback (FR-294, FR-302, NFR-COMP-09, NFR-REL-11); beta size stated with every stability figure; dated revisit of D-077 before the first public release (sponsor) |
| R1 scope too large for one developer | Late or partial MVP (RT-OBJ-012) | R1 split into R1a (350) and R1b (101); velocity measured in R0 before the R1a freeze |
| Background limits differ by OEM | Goal G2 at risk | Spikes S6–S8; OEM-specific fallbacks; survival self-test |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- §6 non-goals: access-control circumvention row added; B-0428/B-0429 now EXCLUDED. §7 R4 row: excluded and held rows noted. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.


## Correction log — correction round 3 (PR, 2026-11-18)

| Change | Where |
|---|---|
| D-077: "Google developer verification as a sponsor action" removed; distribution stated as direct APK without registration; consequences recorded as a risk with dates; R0 exit notes no registration step (RT-OBJ-009, review C-1) | §1, §7 R0, §10 |
| Review C-2: R1 beta criterion no longer assumes ≥ 200 testers; beta size stated with every stability figure | §7 R1a |
| RT-OBJ-012: R1 split into R1a (350) and R1b (101) with purpose, content and exit criteria; release counts re-synced (R2 647 + 680 held, R3 481, R4 162, R5 27, R5+ 64, Unscheduled 83) | §7 |
| RT-OBJ-020: T0 reported as 420 in-scope and 59 recorded only | §1 |
| D-079 and RT-OBJ-002: 1DM+ risk row rewritten | §10 |
| D-078: OD-4 marker in risk 13 now reads "approved by the sponsor in D-078" | §3 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| D-083 (1): N-111 (genuine-copy verifier, hash and signing-certificate check only) moved P3 R5 → P1 R2; R2 648, R5 26 | §7 |
| Inputs line: 2,738-row baseline of 18:34 named | Header |

## Correction log — Board ruling D-084 (PR with the PM, 2026-11-18)

| Change | Where |
|---|---|
| D-084 (1): IP reconnect to reset per-IP hoster limits added to the access-control non-goal; 19 rows EXCLUDED in all (5 by this ruling) | §6 |
| D-084 (3): N-013 commit card in R2 (roadmap R2a), user-entered tariff only; R2 649. D-084 (2): N-052 DEFERRED (§25); R5 25, R5+ 63. Prioritised rows 2,609 | §7 R2, R5 |
| D-084 (4): R1a freeze re-checks 17 weak-evidence rows (CSV `evidence_status`), not 24 | §7 R1a |

## Correction log — Correction round 4 (Verifier with PR, 2026-11-18)

| Change | Where |
|---|---|
| IR4-04: A-0225, B-0625, A-0392, C-0209, C-0112 are not in ADM 14.0.38 on the evidence (T0 → T1) and move P0 → P1 R2; A-0012 T0 → T2, stays P0 (rule 8). R1a 350 → 346, R1b 101 → 100, R2 649 → 654; P0 446 → 441; prioritised 2,609 unchanged. R1a freeze re-checks 45 weak-evidence rows (Feature_Prioritization.md §17.3), not 17 | §7 R1a, R1b, R2 |
| IR4-03: the 775 rows resting only on the repackaged 1DM+ APK are "unverified (repackaged source, D-082)" in the Phase 8 CSV and the master; already held, so no release count changes | — |

## Correction log — Board ruling D-088 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Release rows re-synced with `Feature_Prioritization.csv` after D-088: R1a 343, R1b 100, R2 668 (R2a 439, R2b 229), R3 533, R4 173, R5 25, R5+ 63, Unscheduled 96, held 666, legal review 16; prioritised 2,683 (P0 438, P1 1,447, P2 604, P3 98, P4 96) | §7 |
| R1a freeze re-check list: 51 rows (R1a 43, R1b 8), the 13 recorded T0 exceptions of D-088 (1) included (Feature_Prioritization.md §18.3) | §7 R1a (by reference) |
| Minimum line: T0 467 rows (C-0407 → T4; 8 recorded-only rows outside the floor; 13 recorded exceptions); draft floor 406 rows | §4 |
| FR range FR-001…FR-387 (383 active; FR-385…FR-387 new, FR-211 emptied); held rows 666 | §10, §11 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| §7 rows re-synced: R2 669, R3 537, unscheduled 97; R1a 343, R1b 100, R4 173 unchanged; counts line 2,690 of 2,970 | §7 |
| §10 held count 665 (ODM-0859 no longer rests only on the repackaged APK); §11 FR line (383 active, no new FR); §4 T0 line | §4, §10, §11 |
| §6 non-goals: the D-091 (2) classes (S-0107 vendor-client User-Agent preset, class (a)) are covered by the existing access-control circumvention non-goal row; S-0014, S-0021 held for counsel | §6 (no text change) |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where |
|---|---|
| Count block: tests 1,151 (798 active, 49 HELD, 304 retired); FRs unchanged (383); no prioritisation change. The BD-06 §24 fixes themselves are in Functional_Requirements, Non_Functional_Requirements §12, System_Architecture §9 and Testing_QA_Plan §6.5 | header |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
