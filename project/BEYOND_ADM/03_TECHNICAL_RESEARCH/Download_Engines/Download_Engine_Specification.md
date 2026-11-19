# Download Engine Specification — Universal Acquisition (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 Technical Research (Wave 1, download module), research layer under Phase 9 (`09_SYSTEM_ARCHITECTURE/`, ADR-002 to ADR-007, ADR-017, ADR-019) |
| Owner role | UA-7 (Deliverables_Map item 6), with Team K for numeric defaults |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Entry condition | Phase 2 needs an approved Tier 1 list; not met (fast track D-075, sponsor review pending) |
| Inputs used | `/home/claude/out/baseline_master.csv` (2,727 rows; this document covers all 396 rows of A1, A2, A3, A6, including the R- requirements additions); `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` and `Feature_Prioritization.csv` (row → FR map); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §7, §8.2, §10.3 (SR-1…SR-14), `API_Specifications.md` §2.1, §2.1b; ADR-002, -003, -004, -005, -006, -007, -017, -019; `/home/claude/project/SPIKES/SUMMARY.md` and RESULT.md of S2, S16, X2–X6; research reports `team1_adm_android.md` (T1), `team2_idm_1dm.md` (T2), `team3_desktop.md` (T3), `team5_protocols.md` (T5), `team7_platform_tech.md` (T7); APK readings `onedm_android_apk.md` (ODM), `turbodm_android_apk.md` (TDM), `fdm_android_apk.md` (FDM), `torrent_apps_apk.md`; `board_B_review.md`, `board_C_review.md` (BC) |
| Limits | Competitor values are settings and defaults **read** from documentation or static APK readings, never measured; they are not performance claims (Research_Standards §9c). The 1DM+ 20.0 reading is a third-party repackaged copy (ODM line 6). ADM slider maxima are inferred from constants (T1 §2A). All spike numbers are from a Linux VM with JDK clients, not Android, not OkHttp (SUMMARY.md). No product code exists; nothing here was run |

## ملخص عربي

هذه الوثيقة تحدد ما يجب أن يفعله محرك التنزيل، مشتقة من كل صفوف خط الأساس في فئات المحرك (A1) والبروتوكولات (A2) والشبكة (A3) والطوابير (A6)، وعددها 396 صفاً، ومربوطة بأرقام المتطلبات الوظيفية FR وبقرارات المعمارية ADR. لكل متطلب نذكر ما رأيناه عند المنافسين: IDM يقسّم الملف ديناميكياً حتى 32 اتصالاً، و ADM يستخدم افتراضياً 4 أجزاء على بيانات الهاتف و 6 على Wi-Fi (الحد الأقصى 16 مستنتج) مع 128 خطأ وانتظار 16 ثانية بعد كل خطأ، و 1DM+ حتى 32 جزءاً وإعادة محاولة شبه لا نهائية كل 5 ثوانٍ، و Turbo حتى 9 اتصالات، و aria2 بخياراته الموثقة. أهم النتائج: (1) سلوك «التحميل الذكي» في ADM غير معروف، ونص ADM نفسه يوحي بأنه وضع توافق للخوادم التي تقيد التعدد، لا تقسيم ديناميكي، فمعيار القبول الحالي يفترض ما لم يثبت؛ (2) ميزانية إعادة المحاولة الافتراضية يجب ألا تستسلم أسرع من ADM (128 خطأ × 16 ثانية ≈ 34 دقيقة على الأقل)، وإلا خسرنا التكافؤ على الشبكات الضعيفة؛ (3) سقفنا الافتراضي 4 اتصالات أقل من كل المنافسين ما عدا Turbo، وهذا صحيح كبداية حذرة لكن يجب أن يُحسم بقياس S18. التغييرات المقترحة على المراحل 8–10 في القسم 5، ولم نعدّل ملفاتها.

## 1. How to read this document

- **ES IDs.** Each engine requirement has an ID `ES-nn.m`. "Shall" statements describe behaviour, not code. Where Phase 9 already decides the behaviour, the ES row cites the decision (ADR, SR rule, API section) and adds only what the research layer contributes: the baseline rows it satisfies, the competitor envelope, and the test cases that check it.
- **Rows and FRs.** Every ES row names the baseline rows it covers and their FR. Annex A maps all 396 rows of A1, A2, A3 and A6 to an ES section (generated from `baseline_master.csv` joined with `Feature_Prioritization.csv` on 2026-11-18).
- **Competitor envelope.** "Observed" values are defaults and ranges read from settings files, strings or manuals. They tell us what users of those apps are used to. They do not say the setting is good.
- **Tests.** Tests are referenced by TC- ID from `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv`. No new test cases are written here.
- **Status words.** "Confirmed" in our files means read, never tested. Spike results are VM measurements of the method, not device thresholds.

## 2. Competitor engine envelope (observed settings)

| Behaviour | IDM (DSK-001) | ADM 14.0.38 (AND-001) | 1DM+ 20.0 (AND-002, repackaged copy) | Turbo DM 8.05 (AND-005) | FDM Android 6.36.0 (AND-006) | aria2 (DSK-008) | This product (Phase 9 decision) |
|---|---|---|---|---|---|---|---|
| Splitting method | Dynamic: a free connection takes the largest remaining segment from its midpoint; minimum segment guard; connection reuse (T2 I-001…I-003; T7 §3.1 [V]) | "Multi-Threading: Classic / Smart" and a separate "Smart download" toggle; inner logic UNKNOWN (T1 A198, A064, open item 6) | Fixed parts plus "advanced download method" (extra queued parts); dynamic re-split not documented (T2 line 712; ODM-0911) | Chunks in table `download_chunks`; "Maximize All Open Connections" (TDM-0104, TDM-0011) | Sections with Range requests; per-mode connection caps (FDM-0186, FDM-0178) | Fixed split `--split` with `--min-split-size`; selectors `default/inorder/random/geom` (T3 lines 54–57) | Dynamic IDM-style with split-cost rule (ADR-003, SR-11) |
| Connections per download: default / max | 8 / 32 (T2 I-005) | 4 mobile, 6 Wi-Fi, 5 combined / 16 inferred (T1 A193) | 8 / 32 (ODM-0144, ODM-1353) | 3 / 9 (TDM-0001) | Not recovered (FDM line 27) | `-s` 5; `-x` 1 per server, compiled ceiling 16 (T3 lines 50, 55) | Start 1, ceiling 4, user up to 16, expert 32 (ADR-003 Decision 4) |
| Minimum segment | Exists, value not stated (T2 I-003) | 256 / 1024 / 512 KiB per profile (T1 A195) | NOT INVESTIGATED | NOT INVESTIGATED | NOT INVESTIGATED | 20 MiB default, 1–1024 MiB (T3 line 54) | 1 MiB initial (ADR-003; S16) |
| Retry | Not stated | Max errors 128; pause after error 16 s; "too many errors" (T1 A196, A197) | Retry on; count 999999 (0 = unlimited); interval 5 s; "always retry even if unrecoverable" off (ODM-0079…0082, ODM-1354) | Max auto-retry trials 1–20, default 5; hidden retry interval 5 s–5 min; queue retry every 2–60 min, default 5 (TDM-0022, TDM-0101, TDM-0020) | Auto-retry toggle; per-error-class override (FDM-0192, FDM-0040) | `--max-tries` 5; `--retry-wait` 0; `--max-file-not-found` (T3 lines 51–53) | Retry budget with per-class jittered back-off (FR-003, FR-010; System_Architecture §7) |
| Timeouts | Selectable, values not given (T2 I-026) | Not recovered | Connection timeout 60 s (ODM-0141) | Read timeout 20–60 s, default 20 s (TDM-0014) | NOT INVESTIGATED | `--connect-timeout` 60, `--timeout` 60 (T3 lines 46–47) | Silence 30 s proposed; trickle 120 s (API §2.1b) |
| Low-speed abort | Not stated | Not found | Not found | Hidden "stop idle downloads" (TDM-0099) | Not found | `--lowest-speed-limit`, 0 = off (T3 line 49) | Speed floor 4 KiB/s over 10 s proposed; OD-5 open (API §2.1b) |
| Progress persistence | "Several times a minute" (T7 §3.1 [V]) | NOT INVESTIGATED | NOT INVESTIGATED | Per-chunk rows in SQLite (TDM-0104) | NOT INVESTIGATED | `--auto-save-interval` 60 s default, 0–600 (T3 line 165) | Every ~2 s plus every state change, data first then journal (ADR-004) |
| Simultaneous downloads: default / max | Queue-based | 2 on Wi-Fi / 5 inferred (T1 A192) | 30 in Plus (ODM-1283 context, ODM line 2268) | 1 / 4 (TDM line 8) | Per traffic mode (FDM-0178) | `-j` 5 (T3 line 31) | Phase 10 value; FR-073 |
| HTTP stack | Own (HTTP/2 improved in 6.43, T2 I-029) | NOT INVESTIGATED (Cronet present only inside the AdMob SDK, T1 A533) | OkHttp 5.3.2 or HttpURLConnection, switch default OkHttp (ODM-0133, ODM-1355) | Own socket client over `HttpURLConnection` subclass; no OkHttp classes (TDM-0092) | libcurl 8.7.1 + OpenSSL 3 (FDM-0188) | Own (C++) | Own engine on OkHttp 5 (ADR-002) |

Reading of the envelope: every Android competitor exposes connections, retries and timeouts as user settings, so these must be settings here too (A-0002, A-0003, A-0065, A-0076, A-0077). Only IDM documents dynamic splitting; none of the Android apps does. Only aria2 documents a low-speed abort.

## 3. Requirements

### ES-01 Probe, request and response classification

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-01.1 | Probe every new task with one streamed request (`Range: bytes=0-`, `Accept-Encoding: identity`) that returns after the headers; the open body is adopted as the first segment or closed. Size and cleaned name are shown before the user confirms | A-0035 → FR-002; A-0037 (HEAD first, fall back to GET on 405/501), A-0036 (dry run) → FR-008 | ADM "get size and name" (T1 #15); aria2 `--use-head`, `--dry-run` (T3 lines 48, 83) | §8.2 steps 1–2; SR-5; S2 defect 5 | TC-00606, TC-00622, TC-00642 |
| ES-01.2 | Classify every response (probe and ranged) in the fixed order of System_Architecture §8.2 step 3: transport error → captive-portal suspect → wrong start → length change → 200 to If-Range → 200 without validator → 416 → 429/503 → 401/403/410 → accept | A-0132 (block HTML downloads), TDM-0154 → FR-018, FR-020 | ADM opens a link that returns a page in its browser (T1 #23); Turbo offers "download HTML / open / get files" (TDM-0154) | SR-2, SR-8; X5 | TC-00505, TC-00617, TC-00650 |
| ES-01.3 | Follow 301/302/303/307/308 with the right method; stop loops at a limit; flag HTTPS→HTTP; record the chain; derive the name from the final URL or `Content-Disposition` as the user selects | A-0134 → FR-005; R-0015 → FR-020; R-0016 → FR-021; A-0138 → FR-018 | curl and Wget chain limits (R-0016 source) | NFR-SAF-02 | TC-00629, TC-00650 |
| ES-01.4 | Without range support or without a length, fetch with one connection and tell the user before start that resume is impossible | A-0031 → FR-008 | Turbo message "Server doesn't support Multithreaded Connections or Resume" (TDM-0106) | §8.2 last paragraph | TC-00642 |
| ES-01.5 | Support start-at-offset and arbitrary range fetch forms as advanced options; link checker before download | R-0011, R-0022, A-0139 → FR-021 | Wget, curl (row sources) | — | P2, provisional criteria |

### ES-02 Segmentation and splitting

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-02.1 | Split dynamically: start with one connection; each new or freed connection takes the largest remaining segment from its midpoint, at a block boundary, never below the minimum segment size, and only if the remaining time exceeds about 2 × RTT plus connection set-up | A-0001, A-0016 → FR-001; A-0004, A-0021 → FR-007; A-0022, A-0023 → FR-021 | IDM method (T7 §3.1 [V]); aria2 has no dynamic split [K] (T7 §3.2) | ADR-003 Decision 2; SR-11; S16: dynamic 8 = 7.15 s vs fixed 8 = 26.44 s on very mixed links; +1.2–6.5 % on uniform links | TC-00001, TC-00619, TC-00641 |
| ES-02.2 | Offer "Classic" (fixed equal split) and "Smart" as a per-download and global choice, with ADM's labels (ADM parity). What ADM's Smart does is UNKNOWN; see §5 P-1 | ADM-0196 → FR-006; A-0016 → FR-001 | ADM tip: "If the server limits multi-threading, or does not support resuming, try … Smart download" (T1 A202) | — | TC-00638, TC-00619 |
| ES-02.3 | Honour a global maximum and a per-download count of segments; count is changeable live without restarting segments | A-0002, A-0003 → FR-001; A-0030 → FR-008; ODM-0874 → FR-020 | IDM 8/32; ADM 4/6/5 per profile, 16 inferred; 1DM+ 8/32; Turbo 3/9 (§2) | ADR-003 Decision 4 | TC-00002, TC-01089, TC-00642 |
| ES-02.4 | Apply a minimum segment size; a file below twice the minimum uses one connection | A-0006 → FR-001; A-0008 (piece-length boundary) → FR-007 | ADM 256/1024/512 KiB; aria2 20 MiB default | ADR-003 (1 MiB initial) | TC-00618 |
| ES-02.5 | Write each segment in place in the final file (no merge step) where the storage back-end supports positional writes; otherwise write parts to app storage and join with a hash check | A-0011, A-0013 → FR-007; A-0012 → FR-001 | IDM writes parts to a temporary folder then moves (T2 I-004, I-024); 1DM "merge parts on phone storage" (ODM); aria2 writes in place (T3 line 849) | ADR-006; X3 | TC-00001, TC-00641 |
| ES-02.6 | Sequential (in-order) piece selection within a read-ahead window for preview; selectable segment-selection policy | A-0009, A-0010 → FR-007 | aria2 `--stream-piece-selector inorder` (T3 line 57) | — | TC-00641 |
| ES-02.7 | Profile per network type (mobile 2G/3G/4G vs Wi-Fi): own segment count, minimum segment and timeouts; switch profiles on network change without restarting segments | A-0018 → FR-001 | ADM keeps three profiles (mobile, Wi-Fi, combined) for threads, minimum size, errors, pause, speed and User-Agent (T1 A191–A200) | ADR-005 (network policy per job) | TC-00620 |
| ES-02.8 | "Turbo" and "extra queued parts" modes map to documented behaviour only: Turbo = use the user's maximum connection count (Turbo DM's only meaning, TDM-0011); extra parts = queue more segments than connections | A-0015, A-0017 → FR-007; A-0020 → FR-021 | Turbo DM; 1DM advanced method | — | TC-00641 |
| ES-02.9 | The accelerator claim of A-0019 is not built unless a concrete ADM behaviour is found | A-0019 → FR-001 | Evidence "likely" only | FR-001 criterion | TC-00621 |

### ES-03 Connections and per-host rules

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-03.1 | Give every segment its own TCP connection: HTTP/1.1 by default; a separate connection pool per segment for HTTP/2-only origins; never one shared HTTP/2 client | A-0001 → FR-001; A-0005 → FR-021 | — | ADR-003 Decision 1; SR-10; S16: shared client 1 connection 3.85 MB/s vs pool per segment 5 connections 13.08 MB/s (JDK) | TC-00002, TC-00025 |
| ES-03.2 | Per-host rule table (wildcard host → threads, speed cap, credentials, User-Agent, maximum connections), applied automatically to new tasks; import/export and delete-all | A-0026, A-0027 → FR-002; A-0025 → FR-008; ODM-0595…0597 → FR-079 | IDM exceptions table (T2 I-008); 1DM per-domain parts limit (ODM-0994); aria2 `-x` | — | TC-00008, TC-00622, TC-00723 |
| ES-03.3 | Reduce the per-host connection count automatically after resets, 429 or 503; a "defensive connection" option starts conservatively for servers that refuse many connections | TDM-0016, TDM-0094, R-0042 → FR-020 | Turbo "Defensive Connection" default on (TDM-0016) | ADR-003 Decision 3; T7 §3.4 | TC-00652 |
| ES-03.4 | Fixed-size chunk requests against throttling hosts; throttle detection triggers one re-extraction (media sources) | A-0033, A-0034 → FR-008 | yt-dlp `--http-chunk-size` (row source) | ADR-010 (pack refresh) | TC-00642 |
| ES-03.5 | HTTP client is a build decision, not a user setting; the "HTTP client selector" row is satisfied by the transport interface (ADR-002), exposed only as a diagnostic | TDM-0092 → FR-020 | Turbo hidden selector Native/OkHttp/Custom (TDM-0092); 1DM switch "Use real OkHttp provider" (ODM-0133) | ADR-002 | TC-00652 |
| ES-03.6 | Connection type / line speed setting is replaced by measured profiles (ES-02.7) | A-0029 → FR-021 | IDM (T2 I-007) | — | P2 |

### ES-04 Resume, journal and task life cycle

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-04.1 | Persist state at every transition; order: data written → fdatasync → one batched transaction with all committed offsets, block checksums and byte-ledger deltas; tick about every 2 s and on every state change | A-0048, A-0049, A-0050, A-0061 → FR-348 | IDM "several times a minute" (T7 §3.1); aria2 control file every 60 s (T3 line 165) | ADR-004; S2: 1,306 kills, 55/55 SHA-256 match; X2: WAL FULL 0.53 ms p95 | TC-01062–TC-01066, TC-00503, TC-00504 |
| ES-04.2 | `If-Range` with a strong validator on every ranged request; 200 → resource changed or range ignored, never written | A-0056 → FR-348; A-0055 → FR-021 | AB DM and FDM validate on resume (row sources); IDM "ignore modification time" option (T2 I-011) | SR-6; S2 negative control | TC-00505, TC-00607 |
| ES-04.3 | Pause stops all segments within 1 s without thread interrupts; resume continues from journalled offsets; restart deletes partial data after confirmation | A-0046 → FR-006 | All managers | SR-1; S2 defect 1 | TC-00602, TC-01091 |
| ES-04.4 | Continue a partial file made by another tool only after validation (validator or overlap check); always-resume and maximum resume-failure tries; overwrite or remove control state; allow piece-length change; conditional GET; "check for update"; session list backups; automatic restart of non-resumable links only when the user enabled it | A-0051…A-0054, A-0057, A-0058, A-0062, ODM-0140 → FR-009; R-0008, R-0028, A-0063 → FR-021 | aria2 `--continue`, `--always-resume`, `--max-resume-failure-tries`, `--allow-piece-length-change`, `--conditional-get` (T3 lines 33, 85, 162–163) | FR-327 (N-003) | TC-00643, TC-00611 |
| ES-04.5 | Downloads run under an execution host lease (UIDT on Android 14+, `dataSync` FGS on 8–13, alarm-started FGS within the 6 h budget); a lost lease never becomes FAILED | A-0040 → FR-006 | ADM uses one `dataSync` FGS (T1 A525) | ADR-005; §7 | TC-00634, TC-00508 |
| ES-04.6 | Detailed recovery behaviour | — | — | `Reliability_Recovery_Specification.md` (UA-9) | — |

### ES-05 Retry, timeouts and watchdog

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-05.1 | Retry automatically on transient errors (cut, reset, 429/503, wrong length, spurious 416); `Retry-After` overrides the computed wait | A-0064 → FR-003; A-0068 → FR-010; R-0023 → FR-021 | aria2 retries 503 only when `--retry-wait` > 0 (T3 line 53) | §8.2 rows 3–8 | TC-00012, TC-00624 |
| ES-05.2 | Maximum-retries setting honoured exactly (0 = none); "too many errors" stops the task with the last cause; the default budget must not give up sooner than ADM's (see §4 D-4) | A-0065, A-0075 → FR-003 | ADM 128 errors × 16 s pause; 1DM+ 999999 × 5 s; Turbo 5 trials; aria2 5 tries | System_Architecture §7 (retry budget) | TC-00625, TC-00626, TC-01090 |
| ES-05.3 | Per-error-class counters, waits and back-off functions (linear with cap, exponential with full or decorrelated jitter), per-download retry flag, "retry all failed", "always retry" that still never loops on a length change | A-0066, A-0067, A-0069, A-0070, A-0072, A-0073, A-0074, R-0009, R-0041 → FR-010; R-0039 → FR-021; A-0071 → FR-349 | FDM per-error-class override (FDM-0040); 1DM "always retry" warns of data and battery waste (ODM-0079) | SR-2; S2 defect 2 | TC-00603 |
| ES-05.4 | Connection timeout and I/O timeout as settings; every transport has a body read timeout; stop-after-N-seconds | A-0076, A-0077, A-0079 → FR-011; R-0010 → FR-044 | 1DM+ 60 s; Turbo 20 s (20–60); aria2 60/60 | SR-4; S2 defect 4 | TC-00605 |
| ES-05.5 | Minimum-speed watchdog per connection in addition to the silence timeout; on trigger, checkpoint, close the stream (no interrupt), return the range to the scheduler | A-0078 → FR-006; A-0024 → FR-021 | aria2 `--lowest-speed-limit`, off by default; Turbo hidden "stop idle downloads" | SR-3; S2 defect 3 (41 s vs ~6 s); API §2.1b; OD-5 open | TC-00604 |
| ES-05.6 | Auto-resume after network loss within PS-13 of a validated network; optional "use only Wi-Fi on auto-retry" | A-0047 → FR-006; TDM-0021 → FR-043 | Turbo "Auto Retry upon Internet Available", "Use Only Wifi on Auto-Retry" (TDM-0018, TDM-0021) | ADR-005 | TC-00635, TC-00675 |

### ES-06 Integrity

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-06.1 | MD5, SHA-1, SHA-256 of a finished file; expected-hash field per download; a mismatch is "failed verification", never "completed" | A-0093, A-0094, A-0095 → FR-004; A-0096 → FR-021 | ADM checksum field with MD5/SHA-1/SHA-256 (T1 #18) | §9.4; NFR-SAF-05 | TC-00016, TC-00627, TC-00628 |
| ES-06.2 | Piece-level and real-time chunk checks where the source supplies hashes (Metalink pieces, `Digest`); re-fetch only the bad chunk; hash-check-only mode; control of `Want-Digest` | A-0097…A-0101 → FR-014 | aria2 `--check-integrity`, `--realtime-chunk-checksum` (T3 lines 32, 137) | FR-318 block ledger | TC-00646, TC-00609 |

### ES-07 Storage I/O and allocation

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-07.1 | Files over 4 GiB on capable filesystems; refuse a > 4 GiB file to FAT32 before the first byte | A-0039, A-0091 → FR-006 | ADM message: > 4 GB needs exFAT/NTFS (T1 A204) | ADR-006 | TC-00632, TC-00633 |
| ES-07.2 | Reserve real space where the back-end allows it; otherwise sparse plus a free-space check with a margin; never zero-fill; allocation modes none/prealloc/full | A-0085 → FR-006; A-0086, A-0087 → FR-013 | ADM "create empty file", with a tip to turn it off if large files hang (T1 A203); aria2 `--file-allocation` (T3 line 167) | SR-14; X3: fallocate 4 GiB 0.009 s, zero-fill 6.195 s | TC-00636, TC-00645 |
| ES-07.3 | Disk full or missing folder pauses with a reason and resumes with a hash match | A-0092 → FR-013 | XDM, 1DM, Turbo (row sources) | Reliability spec §6 | TC-00645, TC-00532 |
| ES-07.4 | Write buffer, disk cache, socket receive buffer as bounded settings; memory-mapped I/O only on back-ends that support it; no buffered byte journalled before it is synced | A-0080…A-0083 → FR-012; A-0084 → FR-021 | Turbo buffer 512 B–128 KiB, default 32 KiB (TDM line 8); aria2 disk cache 16 MiB (T3 line 168) | ADR-004 | TC-00644 |
| ES-07.5 | Set the server file time on the local file as an option; store source URL and referrer as metadata (P4) | A-0137 → FR-018; R-0020 → FR-022 | IDM, aria2 `--remote-time` | — | TC-00650 |

### ES-08 Mirrors and multi-source

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-08.1 | Several URLs per file; adaptive mirror choice (measured speed, demotion after failures, switch at once on 429/503); learn whether a mirror limits per connection or per host; per-mirror validators before mixing bytes | A-0102, A-0104, A-0105, A-0106, A-0111 → FR-015; A-0107, A-0109 → FR-021 | aria2 `--uri-selector feedback/adaptive`, server-stat file with 24 h expiry (T3 lines 58–59); ADM: no mirror strings (T1 #25) | SR-13; X6: first-only 12.82 s, round-robin 6.89 s, adaptive 6.29 s | TC-00647 |
| ES-08.2 | Mixed HTTP + BitTorrent for one file and automatic mirror search stay unscheduled; P2SP excluded | A-0103 → FR-021; A-0108 → FR-022; A-0110 EXCLUDED | aria2 only (T3 line 814) | ADR-007 | — |

### ES-09 Rate limiting, quotas and data budgets

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-09.1 | Hierarchical token bucket (global → network → queue → download → connection) with a burst of about 0.1 s per node; live changes within 1 s; one budget for HTTP and torrent | A-0112, A-0114 → FR-006; A-0115, A-0118, ODM-0147 → FR-016, FR-020; A-0116, A-0124 → FR-021 | IDM limiter is per download, so total = limit × downloads (T2 I-015); ADM per-profile speed slider (T1 A194) | ADR-017; X4: 0.1 s PASS, 1 s FAIL (+9.4 %) | TC-00637, TC-00648, TC-00591 |
| ES-09.2 | Presets, one-click temporary throttle, schedule by weekday, pause-as-trickle, idle-bandwidth mode | A-0113, A-0123 → FR-016; A-0117, A-0119, A-0121, A-0122, A-0125, R-0043 → FR-021 | FDM traffic modes (FDM-0178) | ADR-017 | TC-00648 |
| ES-09.3 | Daily and scheduler data limits, auto-cancel above a size on mobile data, session data-usage limit with "count all apps" option, rolling quota | A-0127, A-0128, A-0130 → FR-017; A-0129 → FR-006; ODM-1000, ODM-1002, ODM-1004 → FR-042; A-0126, R-0012 → FR-021; ODM-1003 → FR-044 | IDM "N MB per M hours" (T2 I-018); 1DM data-usage limit (ODM) | NFR-DATA-03; OD-1 (bounded byte ledger) | TC-00639, TC-00649, TC-00674 |

### ES-10 Link refresh and expiry

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-10.1 | Refresh through the browser or by entering a new URL; keep downloaded bytes only if the new link serves the same resource (length + validator, else overlap check) | A-0142, A-0143 → FR-006 | IDM refresh flow (T2 I-012); ADM "link is outdated - need to refresh it" (T1 #24) | FR-327 (N-003) | TC-00640 |
| ES-10.2 | Listen for a URL update, refresh expired links automatically where a recipe exists, change URL/headers/proxy mid-download, retry an expired redirect URL | A-0144, A-0145, A-0146 → FR-019; A-0135 → FR-018; A-0147 → FR-021 | 1DM+ and EagleGet automatic refresh ("likely"); Gopeed listener | FR-332 (N-002); ADR-010 pack `refresh` | TC-00651, TC-00616 |

### ES-11 Error handling, states and diagnostics

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-11.1 | Every failure has a reason code and a plain-language Arabic and English message; distinct exit codes; per-task log | A-0140, A-0141 → FR-018 | Turbo status set includes "Allocating Space", "Retrying" (TDM-0118); FDM HTTP error catalogue (FDM-0199) | NFR-REL-05; §7 states | TC-00506, TC-00650 |
| ES-11.2 | Duplicate-link and file-exists policies | A-0136, A-0148 → FR-005 | IDM duplicate dialog (T2 I-019) | — | TC-00630, TC-00631 |
| ES-11.3 | Hand-off to the Android system downloader, parallel post-processing, "save and complete", remove, cancel, change settings in bulk | A-0042, A-0044, FDM-0032, ODM-0499, ODM-0522, ODM-0832 → FR-020; A-0045 → FR-021 | 1DM bulk "Change settings" (ODM-0912) | §7 | TC-00652 |
| ES-11.4 | External aria2c engine is not offered in the core | A-0043 BLOCKED | Seal, YTDLnis optional aria2c (team4 lines 907, 1037) | ADR-002 Option D | — |

### ES-12 Queues and concurrency (A6)

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-12.1 | Maximum simultaneous downloads (global, per host, separate cap on mobile data), implicit waiting queue, add-to-queue vs start now, start/stop/pause all, force start | A-0509…A-0514, A-0518 → FR-073 | ADM 2 on Wi-Fi, 5 inferred max (T1 A192); Turbo 1 (1–4); aria2 `-j` 5 | §7 QUEUED → WAITING_HOST | TC-00132, TC-00715–TC-00718 |
| ES-12.2 | Manual reorder, move to top/bottom, position on add, per-download priority, pause after metadata, kept-results purge | A-0543, A-0544 → FR-074; A-0545, A-0547, A-0551, A-0552 → FR-078 | ADM, aria2 | — | TC-00137, TC-00139, TC-00722 |
| ES-12.3 | Independent limits for tasks, stream connections and peers; auto-tune concurrency from bandwidth; one-at-a-time; random delay; pause slow downloads | A-0515…A-0517, A-0519…A-0521 → FR-075 | aria2 `--optimize-concurrent-downloads` (T3 line 171); FDM | ADR-017 | TC-00719 |
| ES-12.4 | Named queues with schedules, per-queue simultaneous files, stop when empty, start/stop controls; dependencies and priority classes with pre-emption | A-0522, A-0525, A-0527, A-0528, A-0530 → FR-076; A-0532, A-0534, A-0537, A-0540, A-0541 → FR-077; TDM-0163, R-0044…R-0046 → FR-080 | IDM, AB DM | ADR-005 (scheduled start) | TC-00720, TC-00721, TC-00724 |
| ES-12.5 | The queue survives process death: order, states, settings, paused tasks stay paused | A-0061 → FR-348 | — | ADR-004 | TC-01065, TC-00137 |

### ES-13 Network policy and multi-network

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-13.1 | Wi-Fi only, unmetered only (global and per download), wait for Wi-Fi above a size, allowed network type per download, interrupt on metered | A-0222, A-0223, A-0225…A-0228 → FR-031 | ADM per-profile; Flud interrupt on metered | ADR-005: network policy is a job property; one job per policy | TC-00051, TC-00054, TC-00659–TC-00661 |
| ES-13.2 | Cellular prompt, roaming control, large-file alert, Wi-Fi lock, first-run choice, SSID whitelist, disallow cellular background use | A-0229…A-0231, A-0233 → FR-035; FLD-0054, TDM-0144, TTL-0024 → FR-043 | Turbo Wi-Fi lock default on (TDM-0013); tTorrent: no SSID whitelist from Android 10 (torrent_apps_apk line 403) | NFR-DATA-02 | TC-00670, TC-00675 |
| ES-13.3 | Multi-network: bind sockets and DNS of each connection to a chosen `Network`; split segments across Wi-Fi and cellular only with consent | A-0234…A-0236, TDM-0008…TDM-0010, TDM-0141 → FR-036 | Turbo Wi-Fi + mobile + Ethernet for one file (V65); aria2 `--multiple-interface` | ADR-005 (bonding is a later decision, S10); S20 for Cronet | TC-00671 |
| ES-13.4 | Switching Wi-Fi on/off from the app and dial-up/VPN management are not built (platform-blocked) | A-0232, A-0253, A-0254 BLOCKED | ADM, 1DM, IDM | — | — |

### ES-14 Proxy, DNS and TLS

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-14.1 | HTTP/HTTPS proxy with authentication, per download, proxy manager; SOCKS4/4a/5, PAC, system proxy, bypass list, schemes, CONNECT vs GET, scoped proxies; **fail closed**: a transport that cannot honour the proxy refuses | A-0237, A-0246, A-0248 → FR-032; A-0238…A-0245, A-0247, FLD-0050, ODM-0085, ODM-0089, ODM-0386 → FR-037; R-0031, A-0250 → FR-044 (A-0252 fake X-Forwarded-For EXCLUDED 2026-11-18) | jlibtorrent proxy types in ADM (T1 A531) | ADR-019; SR-7; S16: JDK HttpClient bypassed a SOCKS proxy silently | TC-00055–TC-00057, TC-00067, TC-00608, TC-01092 |
| ES-14.2 | Custom DNS, DoH, DoT, IPv6 with dual-stack racing, force IPv4; DNS resolved on the bound network | A-0255…A-0260 → FR-038; ODM-1135, ODM-1136, ODM-1338 → FR-043; R-0032 → FR-044 | 1DM DoH/DoT and a VPN-service DNS (ODM-1338) | T7 §3.3 items 8, 10 | TC-00068, TC-00675 |
| ES-14.3 | TLS 1.3 and minimum version; system trust store; per-task explicit bypass only; mTLS; old-Android TLS stack | A-0261, A-0262 → FR-034; A-0264, A-0267 → FR-039 (A-0266 TLS-fingerprint imitation EXCLUDED 2026-11-18); R-0014, A-0265 → FR-044 | IDM TLS 1.3 since 6.37 (T2 I-028) | §9.2; BC V19 (TLS 1.0/1.1 disallowed at target 35) | TC-00069, TC-00668, TC-00669, TC-00672 |
| ES-14.4 | Compressed responses only on non-ranged requests; ranged transfers request identity; Alt-Svc cache when HTTP/3 lands; TCP keep-alive tuning (P4) | R-0019, R-0027 → FR-044; R-0035 → FR-045 | aria2 `--http-accept-gzip` off by default | §8.2 step 1 | P2/P4 |

### ES-15 Request identity: User-Agent, headers, cookies, authentication

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-15.1 | Custom, preset, mobile/desktop and per-download User-Agent; custom headers; referer; browser-session cookies handed to the engine | A-0268…A-0272, A-0275 → FR-033, FR-034; A-0273, A-0274, ODM-0650 → FR-043 | ADM UA presets incl. Android WebView Chrome 121 default (T1 A200) | §9.6 | TC-00061, TC-00064, TC-00664–TC-00667 |
| ES-15.2 | Cookie files, external-browser and WebView login cookies; saved logins, per-download credentials, netrc, 401/403 prompt, OAuth for native apps (PKCE, external browser), device grant, signed-link expiry awareness | A-0277, A-0278, A-0280 → FR-040; A-0283, A-0284, A-0286…A-0288, A-0290, R-0048…R-0050, R-0052 → FR-041; A-0279, A-0285, A-0289, A-0291, R-0029, R-0030, R-0051 → FR-044; A-0249, A-0276 → FR-045 | yt-dlp, aria2 | NFR-SAF-01, -03 | TC-00071, TC-00673 |

### ES-16 Protocol transports (A2)

| ID | Shall | Rows → FR | Competitor observed | Anchor | Tests |
|---|---|---|---|---|---|
| ES-16.1 | HTTP/HTTPS; HLS and DASH as download protocols (segment lists fetched by the same engine with the same journal); `file:` and `content:` sources | A-0149, A-0156, A-0157 → FR-023; A-0208 → FR-024 | ADM converts TS without FFmpeg (T1 A532); FDM HLS module (FDM-0140) | ADR-011 for muxing | TC-00042, TC-00653–TC-00656 |
| ES-16.2 | Keep-alive, content decoding, no-cache headers, M3U lists | A-0150, A-0154, A-0155, A-0158 → FR-025 | aria2 keep-alive default on | — | TC-00657 |
| ES-16.3 | FTP/FTPS (passive/active, type, control reuse, anonymous defaults); SFTP with host-key pinning; SMB — all behind the same transport interface with the same journal and watchdog | A-0159…A-0164 → FR-026; A-0166, A-0167, A-0171 → FR-028 | FDM: libcurl with libssh2 (FDM-0188) | ADR-002 (Commons Net, sshj, smbj) | TC-00048, TC-00658 |
| ES-16.4 | Metalink v3/v4 and Metalink/HTTP feed ES-08 (mirrors) and ES-06 (piece hashes) | A-0178…A-0184 → FR-027 | aria2 only (T3 line 813) | SR-13 | TC-00049 |
| ES-16.5 | `data:` and `blob:` URLs saved with the right bytes; "embedded libcurl engine" not built in R2 (see §5 P-4) | A-0206, A-0207, A-0221 → FR-350 | FDM embeds libcurl 8.7.1 (FDM-0188) | ADR-002 Option C rejected | TC-01067 |
| ES-16.6 | Long-tail sources (ed2k, Tor, I2P, Usenet, IPFS, object stores, Git, OCI, feeds, DLNA, HTTP/2 and HTTP/3 options, version forcing) keep their FR grouping; each must reuse the journal, watchdog, limiter and proxy rules of this specification when scheduled | FR-029, FR-030, FR-351, FR-352 rows (Annex A) | Gopeed ed2k (team4 line 367) | ADR-002 (`protocol-h3` later) | P2/P4 provisional |
| ES-16.7 | Embedded aria2 engine is not part of the product | A-0220 BLOCKED; A-0173 rsync BLOCKED | Aria2App embeds aria2 (team4 line 623) | ADR-002 Option D; BB-L: GPL-2.0-or-later | — |

## 4. Defaults: evidence for Phase 10 tuning (not decisions)

| # | Parameter | Phase 9 value | Competitor range read | Research reading |
|---|---|---|---|---|
| D-1 | Connections per download (ceiling) | 4; user 16; expert 32 (ADR-003) | 3 (Turbo) to 8 (IDM, 1DM+); ADM 4 mobile / 6 Wi-Fi | Conservative start is justified by §9c and T7 §3.4, but it is below ADM's Wi-Fi default. U4 (ADM parity) suggests per-network defaults; decide after S18/DT-004 |
| D-2 | Minimum segment | 1 MiB | ADM 256 KiB–1 MiB; aria2 20 MiB | Keep 1 MiB; consider ADM's lower 256 KiB only on mobile profile if S18 shows gain |
| D-3 | Silence timeout | 30 s (API §2.1b proposal) | 20 s (Turbo) to 60 s (1DM+, aria2) | Inside the observed range |
| D-4 | Retry budget | Count-based, Phase 10 value | ADM 128 × 16 s ≈ 34 min of persistence; 1DM+ effectively unlimited at 5 s; Turbo 5; aria2 5 | A budget that gives up in a few minutes would lose ADM parity on intermittent links (Team 8 weak-link profile N5). Express the default budget as both a count and a minimum persistence time ≥ ADM's |
| D-5 | Speed floor | 4 KiB/s over 10 s; trickle 256 B/s over 60 s | aria2 off by default; others none found | No competitor default exists to copy; OD-5 stays with Team K after RT-8 on shaped links |
| D-6 | Checkpoint cadence | ~2 s | IDM several per minute; aria2 60 s | Ours is stricter than both; S2 shows no measurable cost on the VM |
| D-7 | Simultaneous downloads | Phase 10 value | ADM 2 (Wi-Fi); Turbo 1; aria2 5 | Default 2 matches ADM; cap at 5 parity, more in expert mode |

## 5. Disagreements with Phases 8–10 and proposed changes (not applied)

| ID | Target file | Proposed change | Evidence |
|---|---|---|---|
| P-1 | `Functional_Requirements.md` FR-001 criterion [A-0016] and FR-006 criterion [ADM-0196] | Both criteria assume ADM's "Smart" means dynamic splitting. ADM's own tip recommends Smart download for servers that limit multi-threading or refuse resume, which reads like a compatibility mode. Reword: "Classic/Smart reproduce ADM's behaviour as observed in DT-001", keep our dynamic split as the engine behaviour behind both, and add the DT-001 check | T1 A202, A064, open item 6 |
| P-2 | ADR-003 Decision 4 | Default ceiling per network profile (mobile vs Wi-Fi), as ADM does, rather than one value; values set after S18 | T1 A191–A195 |
| P-3 | FR-003 / API §2.1 retry budget | Add a minimum persistence time to the default retry budget so the product never gives up sooner than ADM (≈ 34 min) on intermittent links; upgrade A-0064 and A-0075 evidence from "likely" to "confirmed from APK" (pref keys DOWN_ERRORS_*, DOWN_TIMEOUT_*) | T1 #21, A196, A197 |
| P-4 | `Feature_Prioritization.csv` A-0221, FR-350 | A-0221 "Embedded libcurl engine" is P1/R2 while ADR-002 rejects libcurl for the core. Mark A-0221 as satisfied-by-alternative or move it to P2 with reason "ADR-002 Option C" | ADR-002 Options table |
| P-5 | ADR-007 Context | Add 1DM+ 20.0 to the competitor engine list: it also ships jlibtorrent (unversioned `libjlibtorrent.so`) | ODM-1362 |
| P-6 | `Performance_Engineering_Plan.md` §4.2 item 6 | Sweep 1, 2, 4, 8, 16 **and 32**, to match PS-01 (1/4/8/16/32) and the 32-part ceiling of IDM and 1DM+ | PS-01; T2 I-005; ODM-1353 |

## 6. Not investigated / unknown

- Real HTTP stacks of ADM, IDM, Download Navi and Loader Droid (static readings did not identify them; ADM's only Cronet is inside the ad SDK).
- FDM's per-download segment maximum (FDM line 27).
- What ADM's Classic and Smart algorithms do at runtime (DT-001).
- OkHttp behaviour for every ES-03 and ES-14 rule: no OkHttp code ran (ADR-002 OT-1…OT-6).

## Annex A — Coverage of all A1, A2, A3, A6 rows (396)

Generated 2026-11-18 from `baseline_master.csv` joined with `Feature_Prioritization.csv` (`our_id` → `priority`, `fr_id`). BLOCKED = "NOT PRIORITISED (BLOCKED)"; EXCLUDED = "EXCLUDED (non-goal)".

| ES | Section | Rows | Row ID (priority, FR) |
|---|---|---|---|
| ES-01 | Probe, request and response classification | 13 | A-0035 (P0, FR-002); A-0134 (P0, FR-005); A-0031 (P1, FR-008); A-0036 (P1, FR-008); A-0037 (P1, FR-008); A-0132 (P1, FR-018); A-0138 (P1, FR-018); R-0015 (P1, FR-020); TDM-0154 (P1, FR-020); A-0139 (P2, FR-021); R-0011 (P2, FR-021); R-0016 (P2, FR-021); R-0022 (P2, FR-021) |
| ES-02 | Segmentation and splitting | 23 | A-0001 (P0, FR-001); A-0002 (P0, FR-001); A-0003 (P0, FR-001); A-0006 (P0, FR-001); A-0012 (P0, FR-001); A-0016 (P0, FR-001); A-0018 (P0, FR-001); A-0019 (P0, FR-001); ADM-0196 (P0, FR-006); A-0004 (P1, FR-007); A-0007 (P1, FR-007); A-0008 (P1, FR-007); A-0009 (P1, FR-007); A-0010 (P1, FR-007); A-0011 (P1, FR-007); A-0013 (P1, FR-007); A-0015 (P1, FR-007); A-0017 (P1, FR-007); A-0021 (P1, FR-007); ODM-0874 (P1, FR-020); A-0020 (P2, FR-021); A-0022 (P2, FR-021); A-0023 (P2, FR-021) |
| ES-03 | Connections and per-host rules | 14 | A-0026 (P0, FR-002); A-0027 (P0, FR-002); A-0028 (P0, FR-002); A-0025 (P1, FR-008); A-0030 (P1, FR-008); A-0033 (P1, FR-008); A-0034 (P1, FR-008); TDM-0016 (P1, FR-020); TDM-0092 (P1, FR-020); TDM-0094 (P1, FR-020); A-0005 (P2, FR-021); A-0029 (P2, FR-021); A-0038 (P2, FR-021); R-0042 (P1, FR-020) |
| ES-04 | Resume, journal and task life cycle | 19 | A-0040 (P0, FR-006); A-0046 (P0, FR-006); A-0048 (P0, FR-348); A-0049 (P0, FR-348); A-0050 (P0, FR-348); A-0051 (P1, FR-009); A-0052 (P1, FR-009); A-0053 (P1, FR-009); A-0054 (P1, FR-009); A-0056 (P0, FR-348); A-0057 (P1, FR-009); A-0058 (P1, FR-009); A-0061 (P0, FR-348); A-0062 (P1, FR-009); ODM-0140 (P1, FR-009); A-0055 (P2, FR-021); A-0063 (P2, FR-021); R-0008 (P2, FR-021); R-0028 (P2, FR-021) |
| ES-05 | Retry, timeouts and watchdog | 24 | A-0047 (P0, FR-006); A-0064 (P0, FR-003); A-0065 (P0, FR-003); A-0075 (P0, FR-003); A-0066 (P1, FR-010); A-0067 (P1, FR-010); A-0068 (P1, FR-010); A-0069 (P1, FR-010); A-0070 (P1, FR-010); A-0072 (P1, FR-010); A-0073 (P1, FR-010); A-0074 (P1, FR-010); A-0076 (P1, FR-011); A-0077 (P1, FR-011); A-0078 (P0, FR-006); A-0079 (P1, FR-011); R-0009 (P1, FR-010); A-0024 (P2, FR-021); A-0071 (P2, FR-349); R-0023 (P2, FR-021); R-0039 (P2, FR-021); R-0041 (P1, FR-010); TDM-0021 (P1, FR-043); R-0010 (P2, FR-044) |
| ES-06 | Integrity | 9 | A-0093 (P0, FR-004); A-0094 (P0, FR-004); A-0095 (P0, FR-004); A-0097 (P1, FR-014); A-0098 (P1, FR-014); A-0099 (P1, FR-014); A-0100 (P1, FR-014); A-0101 (P1, FR-014); A-0096 (P2, FR-021) |
| ES-07 | Storage I/O and allocation | 13 | A-0039 (P0, FR-006); A-0085 (P0, FR-006); A-0091 (P0, FR-006); A-0080 (P1, FR-012); A-0081 (P1, FR-012); A-0082 (P1, FR-012); A-0083 (P1, FR-012); A-0084 (P2, FR-021); A-0086 (P1, FR-013); A-0087 (P1, FR-013); A-0092 (P1, FR-013); A-0137 (P1, FR-018); R-0020 (P4, FR-022) |
| ES-08 | Mirrors and multi-source | 10 | A-0102 (P1, FR-015); A-0103 (P2, FR-021); A-0104 (P1, FR-015); A-0105 (P1, FR-015); A-0106 (P1, FR-015); A-0111 (P1, FR-015); A-0107 (P2, FR-021); A-0108 (P4, FR-022); A-0109 (P2, FR-021); A-0110 (EXCLUDED, —) |
| ES-09 | Rate limiting, quotas and data budgets | 25 | A-0112 (P0, FR-006); A-0114 (P0, FR-006); A-0129 (P0, FR-006); A-0113 (P1, FR-016); A-0115 (P1, FR-016); A-0118 (P1, FR-016); A-0123 (P1, FR-016); A-0127 (P1, FR-017); A-0128 (P1, FR-017); A-0130 (P1, FR-017); ODM-0147 (P1, FR-020); A-0116 (P2, FR-021); A-0117 (P2, FR-021); A-0119 (P2, FR-021); A-0121 (P2, FR-021); A-0122 (P2, FR-021); A-0124 (P2, FR-021); A-0126 (P2, FR-021); R-0012 (P2, FR-021); A-0125 (P2, FR-021); R-0043 (P2, FR-021); ODM-1000 (P1, FR-042); ODM-1002 (P1, FR-042); ODM-1003 (P2, FR-044); ODM-1004 (P1, FR-042) |
| ES-10 | Link refresh and expiry | 7 | A-0142 (P0, FR-006); A-0143 (P0, FR-006); A-0135 (P1, FR-018); A-0144 (P1, FR-019); A-0145 (P1, FR-019); A-0146 (P1, FR-019); A-0147 (P2, FR-021) |
| ES-11 | Error handling, states and diagnostics | 12 | A-0136 (P0, FR-005); A-0148 (P0, FR-005); A-0042 (P1, FR-020); A-0044 (P1, FR-020); A-0140 (P1, FR-018); A-0141 (P1, FR-018); FDM-0032 (P1, FR-020); ODM-0499 (P1, FR-020); ODM-0522 (P1, FR-020); ODM-0832 (P1, FR-020); A-0045 (P2, FR-021); X-0012 (P2, FR-349) |
| ES-12 | Queues and concurrency | 54 | A-0509 (P0, FR-073); A-0510 (P0, FR-073); A-0511 (P0, FR-073); A-0512 (P0, FR-073); A-0513 (P0, FR-073); A-0514 (P0, FR-073); A-0518 (P0, FR-073); A-0543 (P0, FR-074); A-0544 (P0, FR-074); A-0515 (P1, FR-075); A-0516 (P1, FR-075); A-0517 (P1, FR-075); A-0519 (P1, FR-075); A-0520 (P1, FR-075); A-0521 (P1, FR-075); A-0522 (P1, FR-076); A-0525 (P1, FR-076); A-0527 (P1, FR-076); A-0528 (P1, FR-076); A-0530 (P1, FR-076); A-0532 (P1, FR-077); A-0534 (P1, FR-077); A-0537 (P1, FR-077); A-0540 (P1, FR-077); A-0541 (P1, FR-077); A-0545 (P1, FR-078); A-0547 (P1, FR-078); A-0551 (P1, FR-078); A-0552 (P1, FR-078); ODM-0595 (P1, FR-079); ODM-0596 (P1, FR-079); ODM-0597 (P1, FR-079); TDM-0163 (P1, FR-080); A-0523 (P2, FR-081); A-0524 (P2, FR-081); A-0526 (P2, FR-081); A-0529 (P2, FR-081); A-0531 (P2, FR-081); A-0533 (P2, FR-081); A-0535 (P2, FR-081); A-0536 (BLOCKED, —); A-0538 (P2, FR-081); A-0539 (P2, FR-081); A-0542 (P2, FR-081); A-0548 (P2, FR-081); A-0549 (P2, FR-081); A-0550 (P2, FR-081); R-0024 (P2, FR-081); R-0026 (P2, FR-081); R-0040 (P2, FR-081); R-0047 (P2, FR-081); R-0044 (P1, FR-080); R-0045 (P1, FR-080); R-0046 (P1, FR-080) |
| ES-13 | Network policy and multi-network | 24 | A-0222 (P0, FR-031); A-0223 (P0, FR-031); A-0225 (P0, FR-031); A-0232 (BLOCKED, —); A-0226 (P0, FR-031); A-0227 (P0, FR-031); A-0228 (P0, FR-031); A-0229 (P1, FR-035); A-0230 (P1, FR-035); A-0231 (P1, FR-035); A-0233 (P1, FR-035); A-0234 (P1, FR-036); A-0235 (P1, FR-036); A-0236 (P1, FR-036); FLD-0054 (P1, FR-043); TDM-0008 (P1, FR-036); TDM-0009 (P1, FR-036); TDM-0010 (P1, FR-036); TDM-0024 (P2, FR-044); TDM-0141 (P1, FR-036); TDM-0144 (P1, FR-043); TTL-0024 (P1, FR-043); A-0253 (BLOCKED, —); A-0254 (BLOCKED, —) |
| ES-14 | Proxy, DNS and TLS | 40 | A-0237 (P0, FR-032); A-0246 (P0, FR-032); A-0248 (P0, FR-032); A-0238 (P1, FR-037); A-0239 (P1, FR-037); A-0240 (P1, FR-037); A-0241 (P1, FR-037); A-0242 (P1, FR-037); A-0243 (P1, FR-037); A-0244 (P1, FR-037); A-0245 (P1, FR-037); A-0247 (P1, FR-037); A-0250 (P2, FR-044); A-0255 (P1, FR-038); A-0256 (P1, FR-038); A-0257 (P1, FR-038); A-0258 (P1, FR-038); A-0259 (P1, FR-038); A-0260 (P1, FR-038); A-0261 (P0, FR-034); A-0262 (P0, FR-034); A-0264 (P1, FR-039); A-0266 (EXCLUDED, —); A-0267 (P1, FR-039); FLD-0050 (P1, FR-037); ODM-0085 (P1, FR-037); ODM-0089 (P1, FR-037); ODM-0386 (P1, FR-037); ODM-1135 (P1, FR-043); ODM-1136 (P1, FR-043); ODM-1338 (P1, FR-043); A-0249 (P4, FR-045); R-0014 (P2, FR-044); R-0019 (P2, FR-044); R-0027 (P2, FR-044); R-0031 (P2, FR-044); R-0032 (P2, FR-044); R-0035 (P4, FR-045); A-0252 (EXCLUDED, —); A-0265 (P2, FR-044) |
| ES-15 | Request identity: User-Agent, headers, cookies, authentication | 31 | A-0268 (P0, FR-033); A-0269 (P0, FR-033); A-0270 (P0, FR-033); A-0271 (P0, FR-033); A-0272 (P0, FR-034); A-0275 (P0, FR-034); A-0273 (P1, FR-043); A-0274 (P1, FR-043); A-0277 (P1, FR-040); A-0278 (P1, FR-040); A-0280 (P1, FR-040); A-0283 (P1, FR-041); A-0284 (P1, FR-041); A-0286 (P1, FR-041); A-0287 (P1, FR-041); A-0288 (P1, FR-041); A-0290 (P1, FR-041); ODM-0650 (P1, FR-043); A-0276 (P4, FR-045); A-0279 (P2, FR-044); A-0285 (P2, FR-044); A-0289 (P2, FR-044); R-0029 (P2, FR-044); R-0030 (P2, FR-044); A-0281 (BLOCKED, —); A-0291 (P2, FR-044); R-0051 (P2, FR-044); R-0048 (P1, FR-041); R-0049 (P1, FR-041); R-0050 (P1, FR-041); R-0052 (P1, FR-041) |
| ES-16 | Protocol transports (A2) | 78 | A-0043 (BLOCKED, —); A-0149 (P0, FR-023); A-0156 (P0, FR-023); A-0157 (P0, FR-023); A-0208 (P0, FR-024); A-0150 (P1, FR-025); A-0151 (P2, FR-029); A-0154 (P1, FR-025); A-0155 (P1, FR-025); A-0158 (P1, FR-025); A-0159 (P1, FR-026); A-0160 (P1, FR-026); A-0161 (P1, FR-026); A-0162 (P1, FR-026); A-0163 (P1, FR-026); A-0164 (P1, FR-026); A-0166 (P1, FR-028); A-0167 (P1, FR-028); A-0171 (P1, FR-028); A-0178 (P1, FR-027); A-0179 (P1, FR-027); A-0180 (P1, FR-027); A-0181 (P1, FR-027); A-0182 (P1, FR-027); A-0183 (P1, FR-027); A-0184 (P1, FR-027); A-0185 (P1, FR-351); A-0202 (P1, FR-351); A-0203 (P2, FR-352); A-0206 (P1, FR-350); A-0207 (P1, FR-350); A-0220 (BLOCKED, —); A-0221 (P1, FR-350); A-0152 (P2, FR-029); A-0165 (P2, FR-029); A-0175 (P4, FR-030); A-0176 (P4, FR-030); A-0177 (P4, FR-030); A-0188 (P2, FR-352); A-0193 (P2, FR-352); A-0194 (P2, FR-352); R-0017 (P2, FR-029); R-0021 (P2, FR-029); R-0033 (P2, FR-029); R-0037 (P2, FR-029); A-0153 (P2, FR-029); A-0168 (P2, FR-029); A-0169 (P2, FR-029); A-0170 (P2, FR-029); A-0172 (P4, FR-030); A-0173 (BLOCKED, —); A-0174 (P2, FR-029); A-0186 (P4, FR-030); A-0187 (P4, FR-030); A-0189 (P4, FR-030); A-0190 (P4, FR-030); A-0191 (P4, FR-030); A-0192 (P4, FR-030); A-0195 (P2, FR-352); A-0196 (P4, FR-030); A-0197 (P2, FR-352); A-0198 (P2, FR-352); A-0199 (P2, FR-352); A-0200 (P4, FR-030); A-0201 (P2, FR-352); A-0204 (P2, FR-352); A-0205 (P2, FR-352); A-0209 (P2, FR-029); A-0210 (P2, FR-029); A-0211 (P2, FR-029); A-0212 (P2, FR-029); A-0213 (P2, FR-029); A-0214 (P2, FR-029); A-0215 (P2, FR-029); A-0216 (P2, FR-029); A-0217 (P2, FR-029); A-0218 (P2, FR-029); A-0219 (P2, FR-029) |
| — | Total | 396 | A1 164 + A2 77 + A3 101 + A6 54 |

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- ES-14.1, ES-14.3 and the ES-14 row list: A-0252 and A-0266 marked EXCLUDED (access-control circumvention); register `07_FEASIBILITY/Circumvention_Exclusions.md`.
