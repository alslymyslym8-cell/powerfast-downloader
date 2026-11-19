# Non-Functional Requirements Specification — Download Module (fast track)

| Field | Value |
|---|---|
| Phase | 8 Product Requirements (fast track D-075, download module only) |
| Owner role | PR with the Chief Architect (Deliverables_Map.md item 11); essential safety section collected per Research_Standards §24 |
| Date | 2026-11-18 |
| Status | DRAFT — Board ruling D-093 (2026-11-19): BD-06 §24 coverage check done (`07_FEASIBILITY/BD06_Safety_Coverage_Check.md`, COVERED WITH GAPS); fixes applied to NFR-SAF-01…06, NFR-COMP-06 and the §12 notes (see the correction log at the end); NFR set unchanged (80 IDs). Earlier: Board ruling D-091 (2026-11-18): count block added; no NFR changed (S-0100, S-0101, S-0102, S-0105 fall under the existing NFR-SAF-02/-04/-05 items). Earlier: correction round 3 (PR, 2026-11-18): D-077 carried into NFR-COMP-06 and new NFR-COMP-09; NFR-REL-11 (visible fallback for platform refusals, RT-OBJ-013); NFR-PRIV-04 and NFR-PRIV-06 aligned with RT-OBJ-002/007; overnight-decision markers final per D-078 (see the correction log at the end). Earlier: circumvention correction 2026-11-18 (Team P with the Chief Architect: NFR-LEG-03 added; see the correction log at the end). Aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: NFR-DATA-03 per OD-1, NFR-SAF-01 single rule CR-1 per OD-7, NFR-COMP-06 per OD-4). Revised after independent review (correction round 1). NOT INDEPENDENTLY VERIFIED after revision (Research_Standards §15). The Chief Architect's §24 coverage check (BD-06) had not taken place at that time; it was done on 2026-11-19 (D-093). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) carried the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced (marker resolved in correction round 3: the sponsor approved OD-1…OD-4 and OD-6…OD-8 in D-078; OD-5 stays open); requirement substance unchanged. |
| Entry condition | Phase 7 is not complete: entry condition not met (D-075, pending sponsor review) |
| Inputs used | `/home/claude/out/build_plan.md` §1.3, §3.6–§3.9, §7.1–§7.4, §8.2, §9.5; `team8_user_needs.md` §1, §2, §5.2, §5.3; Research_Standards §18, §24, §25; Decision_Log D-012, D-076; `Feature_Prioritization.csv` (§24 tags from the registry import); `Performance_Standards.md` (this phase); `/home/claude/project/SPIKES/SUMMARY.md` and RESULT.md files of S2, S16, X2–X6 (workspace measurements on a Linux VM, not Android); `PROJECT_CONTROL/BATCH_REPORTS/Phase_8_9_Independent_Review.md` |
| Not available | Board ruling D-093 (2026-11-19): of the §24 owner reports, the UA-4 Authentication and Encryption Report, the Team I Android Feasibility Report (§8) and the UA-7 Download Engine Specification (ES-06) now exist; the UA-3 Protocol and Transfer Matrix content is in `_staging` (78 rows; the live CSV is header-only); the Team Q archive papers and the UA-1 compatibility matrix rows do not exist. *(Earlier text, history: none of these reports existed and `03_TECHNICAL_RESEARCH/` was empty apart from header-only CSVs.)* |
| Limits | Platform behaviour marked [U] is unverified in the build plan and needs the named spike. No number here is a measurement; numeric thresholds are either absolute correctness targets (0 or 100%) or build-plan proposals, labelled |


> **Current counts — Board ruling D-093 (2026-11-19):** as D-091 below, except test cases: 1,151 (798 active, 49 held, 304 retired; 13 new cases TC-01139…TC-01151, TC-00266 and TC-00275 retired).

> **Current counts — Board ruling D-091 (2026-11-18); master SHA-256 and test counts updated 2026-11-19 by PM-1 for IR7-01 and D-093 (IR-08 IR8-04)** (Python, from `Feature_Prioritization.csv`, `Functional_Requirements.md` and `Test_Case_Inventory_staging.csv`; master 2,845 rows, SHA-256 `ba17d035…1a6889cb` after the IR7-01 rebuild; evidence classes A 279 / C 255 / D 1,289 / E 107 / F 915; draft baseline 1,271): 2,690 prioritised of 2,970 CSV rows — P0 438, P1 1,447, P2 610, P3 98, P4 97; 665 held pending DT-002 (D-079); 18 not scheduled until legal review; R1a 343, R1b 100, R2 669 (R2a 439, R2b 230), R3 537, R4 173, R5 25, R5+ 63, unscheduled 97; 383 active FRs (FR-001…FR-387); 1,151 test cases (798 active, 49 held, 304 retired; D-093). Figures elsewhere in this file that differ are history (the round or ruling named beside them).

## ملخص عربي

هذه متطلبات الجودة التي لا تخص ميزة بعينها بل التطبيق كله: الموثوقية (لا يضيع بايت، والاستئناف بعد القتل وانقطاع الكهرباء مطابق 100%)، والأداء (طرق قياس، والأرقام تُثبَّت بعد قياس ADM و 1DM على الجهاز نفسه)، والبطارية، وكلفة البيانات (صفر بايت على شبكة ممنوعة)، والتخزين، وإمكانية الوصول مع TalkBack، والعربية واتجاه RTL، والترجمة، والخصوصية (بلا إعلانات وبلا تتبع)، والتوافق (minSdk 26 و targetSdk 36)، ثم قسم السلامة الأساسية بالبنود الستة: تخزين بيانات الدخول بأمان، واتصالات آمنة بشهادات مُتحقَّق منها، وتوافق طرق المصادقة، وحماية البيانات الأساسية، والتحقق من سلامة الملفات، والاستخراج الآمن للأرشيفات.

قرار المجلس D-093 ‏(19-11-2026): تمّ فحص كبير المعماريين لبنود السلامة الستة (مغطّاة مع ثغرات) وطُبّقت إصلاحاته: قاعدة واحدة لأخطاء الشهادات (في R1a السماح مرة واحدة لتنزيل واحد، وفي R2 استثناء لكل موقع باختيار صريح يُظهر البصمة)، واحتواء أسماء الملفات الواردة متطلب مانع للإصدار من R1a، وحدود افتراضية لاستخراج الأرشيفات، وسجل حالة السلامة على المهمة من R1a ثم في سجل المصدر عند وجوده.

تصحيح الجولة الثالثة (18-11-2026): أضفنا متطلب التوزيع دون التسجيل لدى Google ‏(NFR-COMP-09، قرار D-077) مع المخاطر وتواريخها، ومتطلب إظهار بديل واضح للمستخدم كلما رفض Android شيئاً (NFR-REL-11)، وقيّدنا الأذونات بقائمة معتمدة لكل إذن فيها متطلب وظيفي يبرره. صارت قرارات الليل نهائية (D-078).

## 1. Reliability (NFR-REL)

Research_Standards §18 items covered: reliable download resumption, stable large-file downloads, correct handling of interrupted connections, predictable background behaviour, no silent data corruption, robust error reporting.

| ID | Requirement | Measure and threshold | Source |
|---|---|---|---|
| NFR-REL-01 | No silent data corruption. A file is shown as complete only if every byte was written under a committed journal offset and, where a validator or checksum exists, verified | Kill/resume suite PS-06: 100% SHA-256 match in 10,000 random cycles (absolute). Power-cut suite: 0 silently corrupted files in 200 cuts on 3 devices (build-plan proposal, §5.3 exit 3) | build plan §1.3.1, §3.6, §7.3 |
| NFR-REL-02 | Crash-safe journal: data written, then synced, then the offset recorded; a recorded offset never precedes synced data | Code review checklist plus property-based tests (any interleaving of pause/kill/resume yields an identical file) | build plan §3.6 items 1, 8 |
| NFR-REL-03 | Bounded loss on hard kill | Re-downloaded data after a hard kill per segment within PS-07 (build-plan proposal ≤ 2 s of data per segment). Workspace evidence: spike S2 with a 2 s checkpoint re-fetched a median of 0.80 s and p90 of 1.80 s of transfer per kill, with no measurable throughput cost on the VM; the device threshold is still fixed on device flash | build plan §3.6 item 2; SPIKES/S2/RESULT.md |
| NFR-REL-04 | Resume validation: every resumed range uses If-Range; before any validator logic, a 200 reply with an HTML type or HTML magic bytes for a non-HTML resource is classified as a captive-portal suspect (nothing written, nothing restarted); otherwise a 200 means the resource changed and the task restarts or asks; a length or total mismatch triggers one re-probe, never an endless retry; a weak validator triggers an overlap check | 100% of the validator matrix cases in the rig behave as specified, including the captive-portal and length-change cases (spike X5: 22 injected portal pages, 10 of 10 files intact; spike S2 defects 2 and 6) | build plan §3.6 item 4–5, §7.1; SPIKES/X5, S2 |
| NFR-REL-05 | Robust error reporting: every failure has a reason code, an Arabic and English plain-language message and one suggested action | 100% of error codes in the catalogue have both texts and an action; review per release | build plan §1.3.7; Research_Standards §18 |
| NFR-REL-06 | Interrupted connections: mid-body cut, stall, slow-loris trickle, throttling, 429/503 with Retry-After, GOAWAY, redirect loops, captive-portal HTML are each handled without restarting a segment from zero. Stalls are detected by a minimum-speed watchdog over a window, not by a silence timeout; every body read has an engine-level timeout; the size probe streams and stops after the headers; no thread that writes the file is ever interrupted | 100% of the fault-injection cases of build plan §7.1 reach the expected state, including the slow-loris case (1 byte every 2 s) dropped within the watchdog window | build plan §7.1; Team 8 need 9; SPIKES/S2 defects 1, 3, 4, 5 |
| NFR-REL-07 | Predictable background behaviour: user-started downloads run as user-initiated data transfer jobs (Android 14+) or foreground services (Android 8–13), per the host matrix; at the six-hour dataSync limit the app checkpoints, stops within one second and posts a one-tap "continue" notification | S6, S7, S8 pass criteria; every system stop is detected at next launch (ApplicationExitInfo) and explained | build plan §3.7 (host matrix, rules 1–4) |
| NFR-REL-08 | Stable large files: files > 4 GiB on capable filesystems; torrents with 100,000 files | 20 GB screen-off download completes on 4 manufacturers (S6, build-plan proposal); storage-matrix tests with > 4 GiB files pass | build plan §6 S6, §7.1 |
| NFR-REL-09 | Soak: no lost download in a 72-hour queue soak with random kills on each reference manufacturer | 0 lost tasks; every kill detected and explained (build plan §5.3 exit 4) | build plan §5.3 |
| NFR-REL-10 | Network change recovery: on Wi-Fi ↔ cellular switch, all segments resume without user action, under the active network rules | Time to resume within PS-13 | build plan §7.3 |
| NFR-REL-11 | Visible fallback for every platform refusal (RT-OBJ-013; correction round 3): when Android denies or limits something a feature relies on, the user sees what happened and one action — exact alarm not granted (scheduler cannot start on time: explain and open the setting); six-hour data-sync limit reached (NFR-REL-07); overlay blocked as a restricted setting for a sideloaded app (fall back to the notification); app force-stopped or swiped away on a skin that treats it as force-stop (explain at next launch, Android 15 delays BOOT_COMPLETED); clipboard not readable in the background (offer the copied link when the app opens, B-0029); update refused (NFR-COMP-09) | Fixture per refusal on the device matrix: 100% of refusals produce the explanation and the action in Arabic and English; 0 silent failures (S6, S7, S8 device runs) | Red_Team_Report RT-OBJ-013; `03_TECHNICAL_RESEARCH/Android_APIs/Background_Execution.md` BE-1, BE-4, BE-13, BE-33, BE-34 |

## 2. Performance (NFR-PERF)

All performance thresholds are defined in `Performance_Standards.md`. Rule (Research_Standards §9c, build plan §7.3): never assume more connections are faster; every performance statement has a method and server conditions; where no verified benchmark exists, the threshold is set after measuring ADM and 1DM (and FDM, Chrome where relevant) on the same device, network and files.

| ID | Requirement | Standard |
|---|---|---|
| NFR-PERF-01 | Throughput not below the best competitor measured on the same device and server; reported as a ratio to curl | PS-01 |
| NFR-PERF-02 | Weak-link completion (1 Mbps, 5% loss profile) not worse than ADM / 1DM | PS-02 |
| NFR-PERF-03 | Engine CPU and memory bounded and without growth over time | PS-03, PS-04, PS-21 |
| NFR-PERF-04 | Responsive UI: cold start not worse than ADM on the same device; list scrolling without jank at 10,000 history rows; no ANR from engine work on the main thread | PS-05, PS-09, PS-16; PS-11 (ANR) |
| NFR-PERF-05 | Efficient resource consumption: checkpoint overhead and rate-limiter accuracy within their standards; limiter burst about 0.1 s of rate per node (spike X4 failed its own ±2% criterion with a 1 s burst: one download 9.4% over its cap) | PS-08, PS-14 |
| NFR-PERF-06 | APK size per ABI (base, without optional engines) within the target fixed after the first full build (build-plan proposal < 25 MB) | PS-12 |

## 3. Battery and thermal (NFR-BAT)

| ID | Requirement | Measure |
|---|---|---|
| NFR-BAT-01 | Energy per downloaded GB on Wi-Fi not worse than Chrome downloading the same file on the same device (build-plan proposal: within 10% of Chrome) | PS-10 |
| NFR-BAT-02 | No wake lock or job held while no transfer, merge or extraction is active | Battery Historian / dumpsys check in the soak: 0 wake locks outside active work |
| NFR-BAT-03 | Thermal back-off: when the device reports thermal pressure, the app lowers connections and heavy work before the system stops it (innovation N-101) | PS-22 |
| NFR-BAT-04 | Battery and charging conditions (start only when charging, stop below a level) are respected | 100% of scripted cases (B6 FRs) |

## 4. Data cost (NFR-DATA)

| ID | Requirement | Measure |
|---|---|---|
| NFR-DATA-01 | No unrequested data use. With a Wi-Fi-only or unmetered-only rule active, no task byte goes over a metered network | 0 bytes over cellular in a 30-minute test with Wi-Fi off (device traffic counter) |
| NFR-DATA-02 | Metered networks are treated as costly by default: new installs default to asking before downloads above a size threshold on mobile data; the system's recommended mobile size limit (R-0108) is shown as advice | Default-settings inspection; Team 8 need 6 |
| NFR-DATA-03 | Byte accounting: bytes counted per task, per network, per day and per SIM equal bytes on the wire within PS-15. Counters are committed with the same checkpoint as segment offsets, so a hard kill or power cut loses at most the bytes received after the last checkpoint (one checkpoint interval of transfer per active connection) and never counts a byte twice; accounting is not claimed to be exact across a hard kill (Functional_Requirements.md X-7; System_Architecture §13.3; alignment decision OD-1) (overnight decision OD-1, approved by the sponsor in D-078; it replaced "exact" byte accounting) | PS-15; kill suite: counted bytes after 1,000 kills within one checkpoint interval per kill of the interface counter |
| NFR-DATA-04 | Re-download is minimised: verified bytes are never discarded on resume, refresh or mirror change | PS-07; X-4 in Functional_Requirements.md |
| NFR-DATA-05 | The app's own traffic (update check, catalogue packs) is off or user-scheduled, shown in the spend history and never on a metered network without consent | Network capture of an idle app: 0 connections except the user-enabled update check |
| NFR-DATA-06 | Torrent upload counts against the same budget as downloads (innovation N-030, R5); before R5, upload is capped and shown | Seeding limit tests (A4 FRs) |

## 5. Storage (NFR-STO)

| ID | Requirement | Measure | Source |
|---|---|---|---|
| NFR-STO-01 | Pre-flight check: free space including temporary and merge overhead; refuse or ask before start; pause (not fail) when space falls below the threshold during download | 0 mid-download failures for lack of space in the storage suite | build plan §3.8; Team 8 need 10 |
| NFR-STO-02 | Back-ends: MediaStore Downloads (default, no permission), app-specific storage, SAF tree, optional all-files access; SD (FAT32, exFAT) and USB-OTG | Storage matrix of build plan §7.1 passes with SHA-256 match | build plan §3.8, §7.1; S1, S19 |
| NFR-STO-03 | Filesystem limits: 4 GiB on FAT32, reserved characters, 255-byte names, case collisions handled before start | 100% of limit fixtures refused or renamed with explanation | build plan §3.8 |
| NFR-STO-04 | Write strategy chosen by target: in-place segments on ext4/f2fs; safe temporary-then-join on FAT/exFAT or non-seekable providers until S1 decides otherwise | S1 result recorded in the architecture | build plan §3.8 |
| NFR-STO-05 | Removable media removed mid-write is a resumable error | Storage-matrix "remove SD/OTG" case resumes with SHA-256 match | build plan §7.1 |
| NFR-STO-06 | Share and open use explicit URI grants (FLAG_GRANT_READ_URI_PERMISSION) | Share fixture works on Android 8–17 | build plan §3.8 |

## 6. Accessibility (NFR-A11Y)

From build plan §7.4 and Team 8 §5.2 (CHI 2026 study: unlabeled icon buttons, silent state changes, colour-only state, no confirmation).

| ID | Requirement | Measure |
|---|---|---|
| NFR-A11Y-01 | Every control has a TalkBack label and a state description; no unlabeled icon buttons | Accessibility Scanner and Compose semantics tests in CI: 0 findings of these types |
| NFR-A11Y-02 | Progress is exposed as range information; announcements via throttled live regions at user-chosen steps, not every percent; `announceForAccessibility` is not used (deprecated in Android 16) | Code check; manual TalkBack pass |
| NFR-A11Y-03 | Every action has a spoken confirmation; completion and failure are announced and optionally vibrated | Manual TalkBack pass per release, Arabic and English |
| NFR-A11Y-04 | Touch targets ≥ 48 dp; text contrast ≥ 4.5:1; colour is never the only signal of state | Accessibility Scanner; design review |
| NFR-A11Y-05 | Font scale up to 200% without clipping; reduce-motion respected | S9 screen set at 100/150/200%: 0 clipped text |
| NFR-A11Y-06 | Full operation by keyboard, D-pad and switch access with visible focus | Manual pass per release |
| NFR-A11Y-07 | Manual TalkBack pass on every screen in Arabic and English before each release | 0 blocking issues (build plan §5.3 exit 5) |

## 7. Arabic and RTL (NFR-RTL)

From build plan §7.4 and Team 8 §5.3.

| ID | Requirement | Measure |
|---|---|---|
| NFR-RTL-01 | `supportsRtl` on; start/end everywhere; direction icons mirrored; written decision for progress bar direction and play controls | Forced-RTL CI run: 0 layout defects of first class |
| NFR-RTL-02 | Bidi isolation around URLs, file names, paths, speeds and sizes inside Arabic sentences; URLs and paths stay LTR | Fixture strings render in the correct order on screenshots (S9 set) |
| NFR-RTL-03 | Numerals: locale default plus a user choice (Western or Arabic-Indic); default for the target audience is sponsor question Q1 | Setting exists; all numbers follow it |
| NFR-RTL-04 | All six Arabic plural forms in resources; no string concatenation | Lint and resource review: 0 concatenated user strings |
| NFR-RTL-05 | Arabic search and sort: search ignores diacritics and letter-form variants where the user expects it; sort is locale-aware | Fixture list of Arabic names returns expected results |
| NFR-RTL-06 | A font with good Arabic coverage; line height and truncation tested at targetSdk 36 | S9 pass: no clipped diacritics or letters on 30 screens up to 200% scale |
| NFR-RTL-07 | Arabic file names saved exactly as received (no transliteration); Content-Disposition `filename*` decoded correctly | Fixture downloads keep byte-identical UTF-8 names (AB DM #267 regression) |
| NFR-RTL-08 | The name sanitiser neutralises RTL-override characters that hide an extension (N-062) | 100% of spoof fixtures shown with the true extension |
| NFR-RTL-09 | Notifications, widgets and tiles render correctly in RTL | Screenshot review in Arabic locale |

## 8. Localisation (NFR-L10N)

| ID | Requirement | Measure |
|---|---|---|
| NFR-L10N-01 | Arabic and English are launch languages with 100% string coverage | 0 untranslated strings in release builds |
| NFR-L10N-02 | Per-app language (`localeConfig`, [U] in build plan) and an in-app picker; first-launch language follows the system | Picker present; behaviour on Android 13+ and older verified |
| NFR-L10N-03 | Native-speaker review of Arabic text each release; pseudo-locale run in CI | Review record per release |
| NFR-L10N-04 | Arabic help content, searchable offline (bundled or downloaded: sponsor question Q2) | Help reachable with no network |
| NFR-L10N-05 | Further languages added through a community workflow without code changes (C-0235) | Process documented before R2 |

## 9. Privacy (NFR-PRIV)

| ID | Requirement | Measure | Source |
|---|---|---|---|
| NFR-PRIV-01 | No advertising: no ad SDK, no advertising identifier, no ad consent dialogs | APK class scan and manifest check: 0 ad SDKs, no AD_ID permission | build plan §1.3.4; C-0405 excluded |
| NFR-PRIV-02 | No tracking: no analytics SDK, no third-party crash SDK, no device identifiers sent | Tracker scan 0; network capture of a full test session: no third-party endpoints except those the user's own downloads contact | build plan §1.3.4; C-0388 P0; C-0430 excluded |
| NFR-PRIV-03 | Crash reports are opt-in, go to an endpoint the project controls, carry no device IDs, redact URLs, names and paths, and are shown to the user before sending; offline export as a file | Review of the crash pipeline against these five points | build plan §9.5 |
| NFR-PRIV-04 | No account required for any download function (product principle; C-0368 is recorded as a principle, not a feature row, since correction round 3, RT-OBJ-007) | Review of every download flow without an account: 100% work with no sign-in | baseline C-0368 |
| NFR-PRIV-05 | Download history, cookies and credentials stay on the device. Credential rule (one rule for all documents, NFR-SAF-01): credentials and cookies never enter Android auto-backup or device-to-device transfer; a user export includes them only when the user ticks "include passwords" and sets an export password (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export) | Backup inspection (see NFR-SAF-01, NFR-SAF-04) | build plan §3.5 |
| NFR-PRIV-06. Every permission on the approved list is justified by a named FR; permission and component names read from the third-party repackaged 1DM+ APK (APK evidence annex, RT-OBJ-002) are never adopted on that evidence alone | Minimum permissions: the manifest holds only the approved list; each sensitive permission is optional and requested in context with a reason; no SMS, Accessibility service, notification listener or Device Admin | Manifest diff against the approved list in CI | build plan §1.3.5, §1.4 |
| NFR-PRIV-07 | Incognito browsing and downloads leave no history, cookies or thumbnails | Storage inspection after an incognito session | C-0383, B2 FRs |
| NFR-PRIV-08 | A configured proxy is never bypassed: every transport (HTTP engine, WebView capture, torrent where proxied, Extractor Pack) uses the proxy or refuses to connect; no silent direct fallback | Proxy-leak test per transport: connections counted at the proxy and at the origin, 0 direct connections (spike S16 found one HTTP client stack that ignored a SOCKS proxy without an error) | SPIKES/S16 defect 7; FR-032, FR-037 |

## 10. Compatibility (NFR-COMP)

| ID | Requirement | Measure | Source |
|---|---|---|---|
| NFR-COMP-01 | minSdk 26 (Android 8.0), targetSdk 36 | Build configuration review | D-076 |
| NFR-COMP-02 | Behaviour correct on every Android version from 8 to 17 for the host matrix (FGS on 8–13, UIDT on 14+, six-hour rule on 15+) | Device matrix of build plan §7.2 | build plan §3.7, §7.2 |
| NFR-COMP-03 | 16 KB page-size compatibility of every native library (torrent, FFmpeg) | Alignment check in CI; S3 and S11 pass | build plan §6 S3, S11 |
| NFR-COMP-04 | Built-in browser uses Android System WebView; the app detects a missing or disabled WebView provider and explains it | Fixture with WebView disabled shows the explanation | D-076; ODM-1249 |
| NFR-COMP-05 | Manufacturer matrix: Pixel (AOSP), Samsung One UI, Xiaomi HyperOS, Huawei without GMS (pending Q7), Oppo/realme ColorOS, plus one cheap device class (Tecno/Infinix or Android Go) | Release gate soak per manufacturer | build plan §7.2; SPIKES/DEVICE_SPIKE_REQUESTS.md |
| NFR-COMP-06 | Releases are signed with the release key; the in-app updater downloads over TLS, checks the SHA-256 of the APK against the update manifest (NFR-SAF-05) and hands the APK to Android's package installer, which itself refuses an update not signed with the installed app's certificate (APK signature verification by Android, not dedicated security work); before opening the installer the updater itself checks that the update is signed with the same key as the installed copy (RTF-0006 in the D-085 form, Board ruling D-093 (2026-11-19), BD-06 F-9: no check of other apps and no judgement of other software); no signed-manifest chain, key pinning or detached-signature scheme (DEFERRED, §25; alignment decision OD-4) (overnight decision OD-4, approved by the sponsor in D-078; it replaced a signed update manifest with pinned keys). No Google developer registration (D-077, sponsor 17:46, changing D-076 (a)); distribution per NFR-COMP-09. When Android refuses an update (for example an unregistered app with the advanced flow off), the updater keeps the installed version working and posts one notification with install help; no silent failure, no retry loop (FR-294, TC-01102) | A foreign-signed APK offered through the updater is refused, first by the updater's same-key check (RTF-0006) and independently by Android's installer (overnight decision OD-4, approved by the sponsor in D-078; it replaced a signed update manifest with pinned keys) and the user sees why; downgrades are refused; a hash mismatch is refused before install (C8/C9 FRs); an installer refusal ends in the fallback above | D-012, D-076, D-077 |
| NFR-COMP-07 | ADM intent-API compatibility for callers that send downloads to ADM | Fixture calls produce identical tasks (C8 FRs) | baseline C-0453 and related |
| NFR-COMP-08 | Licence compliance under strategy (b): closed core with permissive libraries; GPL components only in the separately distributed Extractor Pack; licence scan in CI | Licence report per build | D-076; build plan §3.12, §8.3 |
| NFR-COMP-09 | Distribution without Google developer registration (D-077; correction round 3). The APK is distributed directly (project website and mirrors, channels per `13_ROADMAP/Release_Strategy.md`); it needs no Google account or Play services to install, update or run. Recorded risks with their dates: (1) Google's developer verification is enforced on certified devices in named countries from 30 Sep 2026 (Google's page names Indonesia, Singapore and Thailand; team7 §4 and Release_Strategy also name Brazil — unresolved conflict, RT-OBJ-019); (2) the global phase is announced for "2027 and beyond" with no date: then each new user on a certified device needs ADB or the one-day "advanced flow", and updates fail while that flow is off; (3) free limited distribution reaches at most 20 test devices; (4) Google Play and the F-Droid main repository are not available to the product (no developer account; closed core). D-077 can be revisited before the first public release | Install-help page in Arabic and English covers unknown sources, Play Protect prompts, the advanced flow and ADB, and warns that a 7-day allowance makes later updates fail (review per release); updater refusal fallback passes (TC-01102); install and update tested on a certified device under the advanced flow once Google's flow exists in the test region (device-test request); no market:// or Play link in the build (TC-01103) | D-077; `07_FEASIBILITY/Distribution_Options.md` F1, F5, F7; Red_Team_Report RT-OBJ-009, RT-OBJ-019; https://support.google.com/android-developer-console/answer/16561738 (as fetched by the Red Team, 2026-11-18) |

## 11. Legal behaviour (NFR-LEG)

| ID | Requirement | Measure |
|---|---|---|
| NFR-LEG-01 | DRM-protected content is detected and refused with an explanation; no decryption, key import or licence-server emulation exists in the product | 100% of the S5 DRM reference pages refused; code review: no CENC/CDM paths |
| NFR-LEG-02 | No built-in content search or index of third-party content | Feature list review against Feature_Prioritization.md §4.1 |
| NFR-LEG-03 | No access-control circumvention (circumvention correction 2026-11-18; Research_Standards §8, §23; client_requirements §3, §7): the product and its packs never fabricate client-address headers, imitate another client's TLS fingerprint or peer ID, solve or outsource captchas or JavaScript anti-bot challenges, provision PO tokens, unlock hoster links through debrid services, decrypt protected link containers, fetch variants a service withholds, or reset usage limits by changing IP address without counsel's release; the boundary for kept rows is FR §4 X-8 | Feature list review: 0 rows in `Feature_Prioritization.csv` outside scope_status EXCLUDED that `07_FEASIBILITY/Circumvention_Exclusions.md` classes (a); code review of the core and the Extractor Pack at each release: no such path (TC-00570 extended) |

## 12. Essential safety considerations (Research_Standards §24)

Collected here as §24 requires. Each item is owned by its technical domain; this section states what the product must do and how acceptance is measured. Dedicated security research and testing (threat model, penetration testing, sandbox-escape testing, fuzzing, malware scanning, reputation, sandboxing, secure deletion) is DEFERRED (§25) and is not part of these requirements or of any release gate (correction round 1, findings F-8 and F-9).

| ID | §24 consideration | Requirement | Acceptance (measurable) | Owning domain / pending report | Rows tagged in the registry import |
|---|---|---|---|---|---|
| NFR-SAF-01 | Secure credential storage | Passwords, tokens and cookies are kept in platform-protected storage: values encrypted with a key held in Android Keystore; never in plain text in preferences, databases, logs, exports or crash reports; never in Android auto-backup or device-to-device transfer; included in a user export only when the user opts in and sets an export password, which encrypts the file (single rule CR-1 (alignment decision OD-7) (overnight decision OD-7, approved by the sponsor in D-078; it replaced excluding credentials from every backup and export): credentials (passwords, tokens, cookies) never enter Android auto-backup or device-to-device transfer and never appear in plain text in any export; a user-initiated export includes them only when the user opts in ("include passwords") and sets an export password, which encrypts them (key derived from that password; restoring asks for it); restoring any other backup marks credentials "needs re-entry"; the same text is used in System_Architecture §9.1, Database_Design §4.6 and §8, UI_UX_Specification S-12 and S-14, Quality_Acceptance_Standards §2 item 8 and the FRs; review finding F-16); a vault can be locked (PIN/biometric) | Storage inspection on a debug build: 0 plain-text secrets in app files; automated log/export/crash-report scan: 0 secrets; Android backup and device transfer contain 0 secrets; an export without the opt-in contains 0 secrets; an opted-in export holds secrets only encrypted and restoring it asks for the export password; restoring any other backup marks credentials "needs re-entry" (ODM-1045, ODM-1084 behaviour). Per release (D-093 (3)): R1a TC-00572, TC-00559, TC-00987; R2 vault TC-01150 | UA-4 Authentication and Encryption Report (`03_TECHNICAL_RESEARCH/Universal_Acquisition/Authentication_Encryption_Report.md`, exists; proposals A-2, A-3 applied to FR-040, FR-041 by D-093) | 75 rows tagged "Secure credential storage" (e.g. A-0284, A-0287, C-0376, C-0380, ODM-1364) |
| NFR-SAF-02 | Safe network connections | TLS with certificate validation on by default using the system trust store and Network Security Config; TLS 1.0/1.1 not offered; cleartext HTTP only for http:// URLs the user chose, never as a silent downgrade from HTTPS; certificate errors (single rule, Board ruling D-093 (1)): from R1a only "allow this server once" for one download, explicit, with a warning naming the problem and a record on the Source row; from R2 also the per-site exception S-0102 (FR-141), only as an explicit opt-in that shows the SHA-256 fingerprint before it is stored, bound to host and fingerprint, listed and removable in Settings; never a global switch; HTTPS trackers validated; served APIs (RPC, web UI) off by default, authenticated, LAN-bound; WebView hardened (file access off, mixed content blocked) | 100% of the invalid-certificate fixture set refused by default; HTTPS→HTTP redirect fixture is flagged, not followed silently; MITM-proxy run without user CA shows 0 accepted connections; no ClientHello offers TLS 1.0 or 1.1; an HTTPS tracker with an invalid certificate is refused; served API without credentials returns 401 in 100% of calls. Per release (D-093 (3)): R1a TC-00573 (rig), TC-01139 (device), TC-01017; R1b TC-01084 (WebView), TC-01140 (trackers); R2 TC-01138, TC-01021; R3 TC-01141 (served API) | UA-4 Authentication and Encryption Report (exists); UA-3 Protocol and Transfer Matrix (content in `Protocol_Transfer_Matrix_staging.csv`, live CSV header-only) | 26 rows tagged "Safe network connections" (A-0261, A-0262 promoted to P0; ODM-0101, A-0479, C-0391) |
| NFR-SAF-03 | Authentication compatibility | Support the login and token methods sites actually use: Basic, Digest, Bearer, cookies imported from the built-in browser, per-site profiles, OAuth 2.0 for native apps with PKCE and external browser, device authorization grant, temporary signed links (presigned URLs) without breaking their signatures on Range requests | Each method passes against a reference endpoint; presigned-URL fixtures (R-0054) resume without signature errors; 401/403 always leads to a prompt. Per release (D-093 (3)): R1a TC-00574 (intents, add dialog, per-host credentials); R1b TC-01142 (browser cookies); R2 TC-01143 (methods, OAuth, device grant, presigned URLs); R4 TC-01144 (cloud OAuth) | UA-4 (exists); UA-1 compatibility matrix (header only, not filled) | 76 rows tagged "Authentication compatibility" (e.g. A-0284, R-0048 to R-0052) |
| NFR-SAF-04 | Basic data protection | Sensitive data (history, cookies, credentials, logs) in app-private storage; only the approved permissions; sensitive permissions requested in context; exported components protected; intents from other apps cannot start downloads silently (visible confirmation, build plan §3.7 host matrix); private downloads kept out of the gallery when the user asks | Manifest review: every exported component justified; scripted intent tests send each documented intent of every exported component, with and without extras: 0 downloads start without the visible confirmation (unless the user allowed that caller); Private Space warning (C-0402) works. Fuzzing of exported components was removed in correction round 1 (dedicated security testing, DEFERRED). Location check: after a full session, history, cookies, credentials, logs and journal exist only under app-private paths; files in a private folder appear in 0 MediaStore queries. Per release (D-093 (3)): R1a TC-01083, TC-01145; R2 TC-01146 (private folders); R3 TC-01151 (Private Space warning) | Team I, UA-10 (`07_FEASIBILITY/Android_Feasibility_Report.md` §8, exists) | 50 rows tagged "Basic data protection" (e.g. C-0370, C-0371) |
| NFR-SAF-05 | File integrity verification | Checksums and hashes where sources publish them: MD5, SHA-1, SHA-256 (others as listed in B5 rows); verify on completion when a hash is supplied, published next to the file, carried by Metalink or by torrent pieces; a mismatch marks the file "failed verification", never "complete"; integrity status (algorithm, hash source, result) recorded on the task from R1a, and in the provenance record once N-061 (FR-325, R5) exists (Board ruling D-093, BD-06 F-10) | Hash outputs equal a reference tool on 100% of test files (including > 4 GiB); 100% of corrupted fixtures detected when a hash is available (TC-00576, TC-00845, R1a); update signer check per NFR-COMP-06 (TC-00567, R1a) | UA-7 (`03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` ES-06, exists); Team F | 56 rows tagged "File integrity verification" (e.g. A-0098, B-0503) |
| NFR-SAF-06 | Safe archive extraction | Limits on total extracted size, file count, compression ratio, nesting depth and path depth, with the default values of System_Architecture §9.3 (Board ruling D-093 (2)); entries with absolute paths, `..` components, or symlinks pointing outside the target are refused; extraction never overwrites files outside the chosen folder; free-space check before extraction; password lists stored per NFR-SAF-01. **Containment of inbound file names (D-093 (2), P0 from R1a):** names from Content-Disposition, the URL path, redirects, intents, torrent file lists and Metalink never place a file outside the target folder (one sanitiser, System_Architecture §9.5; FR-246 [C-0283]) | Extraction suite (path traversal, absolute paths, symlink escape, zip bomb, quine, file-count bomb, Unicode and RTL-override names): 0 escapes, 0 overwrites outside target, extraction stopped at the default limits with an explanation (TC-00577, fixtures AX-01…AX-14, Testing_QA_Plan §6.5.1; R3). Inbound names: 0 writes outside the target for fixtures AN-01…AN-12 — TC-01147 (R1a, release blocker), TC-01148 (R1b, torrent), TC-01149 (R3, Metalink), TC-00852 (R2, templates) | Team Q (archive dossiers and format papers, NOT written; commission open, BD-06 F-11) | 1 row tagged (B-0543); applies to every B5 extraction row (R3) |

**Coverage check for the Chief Architect (BD-06) — done 2026-11-19:** `07_FEASIBILITY/BD06_Safety_Coverage_Check.md`, verdict COVERED WITH GAPS for all six items; Board ruling D-093 had fixes F-1…F-14 applied the same day (see the correction log below and the check's status column). Domain research now exists for items 1–5 (UA-4 report, Android_Feasibility_Report §8, Download_Engine_Specification ES-06; UA-3 content in staging); it is missing for item 6 (Team Q archive papers) and for the UA-1 compatibility matrix. *(Earlier note, history: "none of the owning domain reports exists … covered in requirements, not yet backed by domain research".)*

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- NFR-LEG-03 "No access-control circumvention" added to §11, verified through TC-00570 (extended) and a feature-list review; register `07_FEASIBILITY/Circumvention_Exclusions.md`. One NFR added; NFR totals quoted in other files (e.g. Development_Roadmap "77 of 77") need +1 at their next sync.


## Correction log — correction round 3 (PR, 2026-11-18)

| Change | Where |
|---|---|
| D-077 (no Google developer registration): "developer verification registration per D-076" removed from NFR-COMP-06; updater refusal fallback added; new NFR-COMP-09 states the distribution model and records the verification dates and consequences as risks (RT-OBJ-009, review C-1) | NFR-COMP-06, NFR-COMP-09 |
| RT-OBJ-013: new NFR-REL-11, a visible fallback for every platform refusal | §1 |
| RT-OBJ-002: NFR-PRIV-06 — every approved permission justified by a named FR; nothing adopted from the repackaged 1DM+ APK alone | §9 |
| RT-OBJ-007: NFR-PRIV-04 no longer cites C-0368 as a P0 feature; it is a principle with its own check | §9 |
| D-078: 5 "provisional — overnight decision … awaiting the sponsor" markers now read "overnight decision OD-n, approved by the sponsor in D-078"; OD-5 stays open. Log lines that quote the old marker are history | NFR-DATA-03, NFR-PRIV-05, NFR-COMP-06, NFR-SAF-01 |
| Count: 79 NFR rows (two added: NFR-REL-11, NFR-COMP-09) — *corrected in the sync pass below: 80* | whole file |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Count corrected: the file defines **80** NFR IDs (Python count of table rows, all distinct): 77 before the circumvention correction, + NFR-LEG-03 (circumvention correction), + NFR-REL-11 and NFR-COMP-09 (round 3). The round-3 line "79" did not count NFR-LEG-03. No requirement text changed | count only |

## Correction log — correction round 4 (Verifier with PR, 2026-11-18)

| Change | IDs |
|---|---|
| IR4-06, D-077: the test of NFR-COMP-06, TC-00567 (P0, release blocker), no longer says "developer verification registration per D-076" and no longer checks the package's developer-verification status. It now tests foreign-key and downgrade refusal and the refused-update fallback for an unverified app (ADR-015 item 9; FR-294 [C-0473, C-0475]). NFR text unchanged (already cleaned in correction round 3) | NFR-COMP-06; TC-00567 |

## Correction log — Board ruling D-091 (2026-11-18) (PR with the consolidation team)

| Change | Where |
|---|---|
| Current-count block added after the header; NFR set unchanged (80 IDs): the new rows map to NFR-SAF-02 (S-0102), NFR-SAF-04 (S-0100, S-0105), NFR-SAF-05 (S-0101) | header |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where | BD-06 fix |
|---|---|---|
| Certificate errors: one rule — R1a "allow this server once" per download; R2 per-site exception S-0102 only as an explicit opt-in that shows the fingerprint, removable (D-093 (1)) | NFR-SAF-02 | F-3 |
| Acceptance gains "no TLS 1.0/1.1 offered" and "HTTPS tracker refused"; per-release test lists for NFR-SAF-01…06 (D-093 (3)) | NFR-SAF-01…06 | F-1, F-5, F-6, F-8 |
| Containment of inbound file names stated as a P0 requirement from R1a (D-093 (2)); default extraction limits referenced | NFR-SAF-06 | F-11, F-12 |
| Integrity status recorded on the task from R1a; provenance record only once N-061 (R5) exists | NFR-SAF-05 | F-10 |
| RTF-0006 (D-085 form): the updater's own same-key check before the installer | NFR-COMP-06 | F-9 |
| Stale "not yet written" notes replaced: UA-4 report, Android_Feasibility_Report §8, ES-06 exist; UA-3 in staging; Team Q and UA-1 still missing; BD-06 coverage note now records the check as done | header "Not available", §12 owning-domain column, coverage note | F-2 |
| NFR set unchanged (80 IDs) | — | — |


## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Current-count block: master SHA-256 `bc829411…996a7a00` (current as of 2026-11-18, D-091) → `ba17d035…1a6889cb` (IR7-01 rebuild, 2026-11-19); classes and baseline 1,271 added; test cases 1,138 (787 / 49 / 302) → 1,151 (798 active, 49 held, 304 retired; D-093). Final_Independent_Review_3.md IR8-04 | count block at top |
