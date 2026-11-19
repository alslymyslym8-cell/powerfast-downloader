# Implementation Dependencies — Download module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | UA-0 (Universal Acquisition README deliverable 11), prepared by Team I / UA-10 with UA-3, UA-4, UA-5, UA-6 inputs |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | The Phase 2 papers written today: `Android_APIs/Storage.md`, `Background_Execution.md`, `Version_Changes.md`; `Media_Processing/Media_Acquisition_Specification.md`; `Universal_Acquisition/Browser_Content_Detection_Architecture.md`, `Authentication_Encryption_Report.md`, `Protocol_Transfer_Matrix_staging.csv` (78 rows); `07_FEASIBILITY/Android_Feasibility_Report.md`; `board_B_review.md` §5 (BB-L, verified licence table); `board_C_review.md` V39–V44 (BC); `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §4–§6 (SA), ADR-001…019; `SPIKES/SUMMARY.md`, `DEVICE_SPIKE_REQUESTS.md`; `13_ROADMAP/Dependency_Map.md` (read for consistency) |
| Limits | No dependency was fetched, built or run (Maven Central was refused in the spike workspace). Versions are "newest seen" on the date given, not pinned. Licences marked "BB-L" were read from LICENSE files by Board B; others are marked with their basis. The live `TECHNOLOGY_REGISTRY.csv` holds no rows yet and was not edited (brief rule 2); `SOURCE_REGISTRY.csv` holds 7 governance rows, so `source_ids` in the staging matrix carry `PENDING-SRC:` references to files and sections until registry intake. No code. |

**ملخص عربي.** هذه قائمة بكل ما يحتاجه تنفيذ وحدة التنزيل من مكتبات وأدوات وصلاحيات وخدمات خارجية، مع ترخيص كل مكتبة ومصدر التحقق منه، وهل فيها كود أصلي يحتاج محاذاة 16 KB، وفي أي إصدار تلزم، وما الاختبار الذي يقرر اعتمادها. النواة المغلقة لا تحتوي أي مكتبة GPL. المكتبات الأصلية محصورة في: libtorrent، و FFmpeg الاختياري، و Cronet الاختياري، ومحرك حجب الإعلانات في الإصدار الثاني، ثم ما بداخل حزمة الاستخراج المنفصلة. أغلب القرارات معلّقة على اختبارات أجهزة لم تُنفذ بعد (S1 و S3 و S4 و S5 و S6 و S11 و S16). قرار D-077 يلغي «التسجيل لدى Google» كاعتماد، لكن حفظ مفتاح التوقيع يبقى اعتماداً إلزامياً.

---

## 1. Libraries in the closed core

| # | Dependency | Purpose / module | Licence (basis) | Native `.so` (16 KB duty) | Release | Decided by | Status |
|---|---|---|---|---|---|---|---|
| L-1 | OkHttp 5 (5.5.1 newest seen) | `protocol-http` transport | Apache-2.0 (BC V39; BB-L) | No | R1 | ADR-002; OT-1…OT-6, S16 device part | Proposed; OkHttp never ran in spikes |
| L-2 | Kotlin coroutines / Flow, Room, SQLite, DataStore | Core, data | Apache-2.0 / public domain [K: T7 §5.2] | No | R1 | ADR-001, ADR-004 | Licences not in BB-L — verify at intake |
| L-3 | AndroidX Media3 (HLS, DASH, SmoothStreaming parsers; Muxer/Transformer) | `media` parsing and mux | Apache-2.0 (BB §2.3 row 25) | No (uses platform MediaCodec) | R1 (HLS/DASH, FR-023) | ADR-011; S11 | Proposed |
| L-4 | libtorrent 2.0 line via jlibtorrent (primary) or libtorrent4j (fallback) | `torrent` | libtorrent BSD-3; jlibtorrent MIT; libtorrent4j MIT (BB-L; BC V42, V43) | **Yes** — jlibtorrent states 16 KB support, natives API 26+; libtorrent4j status UNKNOWN | R1 (torrent T0 rows) | ADR-007; S3 | Proposed |
| L-5 | Apache Commons Net 3.13.0 | `protocol-ftp` (FTP, FTPS); NNTP/IMAP primitives | Apache-2.0 (repository page read 2026-11-18; not in BB-L) | No | R2 (FR-026) | ADR-002 | Proposed |
| L-6 | sshj 0.40.0 (≥ 0.38.0 Terrapin fix) | `protocol-sftp` | Apache-2.0 (BB §2.2 row 14) | No | R2 | ADR-002 | Proposed |
| L-7 | smbj 0.13.0 | `protocol-smb` | Apache-2.0 (licence header only; confirm in POM, BB-L) | No | Later (A-0171 T1) | ADR-002; "FTP/SFTP/SMB library confirmation before R2" (SA §11) | Open |
| L-8 | sardine-android | `protocol-webdav` (later) | Apache-2.0 (BB-L) | No | Later | — | Candidate |
| L-9 | Own SOCKS4/4a/5 handshake | `net` | Own code | No | R2 (FR-037) | ADR-019; OT-2, OT-3 | Proposed |
| L-10 | Own hosts-list matcher | `browser` ad blocking | Own code | No | R1 (FR-108) | ADR-018 | Proposed (OD-6 approved, D-078) |
| L-11 | adblock-rust + own JNI wrapper | `browser` filter engine | MPL-2.0 (BB-L) — publish modified files | **Yes** | R2 (FR-116) | ADR-018 | Proposed |
| L-12 | Own LGPL-only FFmpeg build (no `--enable-gpl`, no `--enable-nonfree`, dynamic) | `:media` optional module | LGPL-2.1-or-later (BB-L) + FFmpeg checklist (BC C8) | **Yes** | R2 (FR-149 mux/MKV) | ADR-011; S11 | Proposed |
| L-13 | Cronet (embedded) or platform `HttpEngine` | `protocol-h3` optional | BSD-3 (BC V40) | **Yes** if embedded | Later | ADR-002; S20 | Candidate |
| L-14 | AppAuth-Android | OAuth 2.0 PKCE / device flow | Apache-2.0 (BB-L) | No | R2 (FR-041) / R4 (FR-066) | Authentication_Encryption_Report §5 | Candidate (no ADR) |
| L-15 | ZXing | QR intake | Apache-2.0 (BB-L) | No | Per FR | — | Candidate |
| L-16 | Conscrypt | "Own TLS 1.3 for old Android" (FR-039) | Apache-2.0 (repository page read 2026-11-18) | **Yes** | R2 if built | Authentication_Encryption_Report TL-7 | Undecided; need not shown |
| L-17 | tus-java-client | Resumable upload (R-0061) | MIT (repository page read 2026-11-18) | No | Not scheduled | — | Candidate |
| L-18 | Archive library (libarchive-android Apache-2.0 vs 7-Zip-JBinding LGPL-2.1) | `pipeline` extraction | BB-L | **Yes** | R3 (FR-168) | "before R3" (SA §11) | Open |
| L-19 | DI framework (Koin vs Hilt) | App | Apache-2.0 [K] | No | R1 | "before Phase 11" (SA §11) | Open |

**Excluded from the closed core** (licence, BB-L): youtubedl-android (GPL-3.0) and its GPL FFmpeg; NewPipe Extractor (GPL-3.0-or-later); aria2 (GPL-2.0-or-later); rsync / yajsync (GPL-3.0); par2cmdline (GPL-2.0); ffmpeg-kit (retired; do not adopt); AdblockAndroid (LGPL-2.1, rejected in ADR-018); GeckoView (rejected for the base APK in ADR-008; licence unverified, BC V50). The CI licence scan that fails on any GPL/AGPL dependency in a closed module is dependency rule DR7 (SA §5).

## 2. Extractor Pack (separate GPL APK, ADR-009 / ADR-010)

| # | Dependency | Licence (basis) | Native | Decided by |
|---|---|---|---|---|
| P-1 | yt-dlp source / wheel (not PyInstaller binaries) | Unlicense (BB-L); binaries GPLv3+ (BC C11) | No | ADR-010 |
| P-2 | yt-dlp-ejs | Unlicense with MIT/ISC parts (BB-L) | No | ADR-010 — **not shipped** (JavaScript challenge solver, B-0278 EXCLUDED as access-control circumvention, 2026-11-18) |
| P-3 | Chaquopy (target runtime) | MIT (BB-L) | **Yes** (Python) | S4 |
| P-4 | JS runtime for challenge solving (QuickJS-NG / Deno) | MIT / MIT (BB-L) | **Yes** | **Not shipped, not planned** (Board ruling D-091 (2): challenge solving for yt-dlp is class (a), excluded; ADR-010 refusal rule). History: until 2026-11-19 this row read "QuickJS-NG (default JS runtime); Deno optional add-on", decided by S4 (solve ≤ 10 s on 2 GB device) |
| P-5 | youtubedl-android (fallback runtime) | GPL-3.0 (BB-L); needs `extractNativeLibs=true` | **Yes**; 16 KB since 0.18.0 | S4 |
| P-6 | Pack's GPL FFmpeg (user-chosen mux only) | GPL-3.0 build (BB §2.3 row 22) | **Yes** | ADR-011 |
| P-7 | Published IPC contract (API_Specifications §3) | Own document | — | ADR-009; S12 (counsel) |

Rule DR8: no shared code between the core and the pack; only the contract document is shared.

## 3. Platform APIs and permissions the implementation depends on

| Dependency | Needed for | Constraint | Source paper |
|---|---|---|---|
| JobScheduler UIDT (`RUN_USER_INITIATED_JOBS`, `ACCESS_NETWORK_STATE`) | User-started downloads on 14+ | Visible app only; network constraint mandatory | Background_Execution §3 |
| Foreground services `dataSync`, `mediaProcessing` (+ optional `specialUse`) | Alarm-started, < 14, mux | 6 h / 24 h per type at target 35+ | Background_Execution §1 |
| AlarmManager exact alarms | Scheduler | User-granted at target 33+ | Background_Execution §5 |
| MediaStore, SAF, `MANAGE_EXTERNAL_STORAGE` | Storage back-ends | SAF cannot grant `Download` or roots | Storage §1 |
| `ConnectivityManager` / `Network` binding | Network policy, multi-network (later) | One job per network policy | Background_Execution §3; S10 |
| System WebView (`shouldInterceptRequest`, `DownloadListener`, `CookieManager`) | Browser capture | No request bodies; blob/MSE | Browser_Content_Detection §2 |
| Android Keystore | Credential vault (CR-1) | 50,000 keys per app at target 37 | Authentication_Encryption_Report §7 |
| `PackageInstaller` sessions, `REQUEST_INSTALL_PACKAGES` | Self-updater | Silent-update conditions UNKNOWN (S15); D-077 update failure case | Version_Changes §4.2 |
| `ApplicationExitInfo` | Kill forensics, reliability check-up | — | Background_Execution §8 |
| `ACCESS_LOCAL_NETWORK` | LAN protocols, LSD/UPnP, local RPC | Only from target 37 | Version_Changes §1 |

## 4. Build toolchain

| Item | Requirement | Source |
|---|---|---|
| NDK | r28+ (16 KB alignment by default) for every own native build (FFmpeg, adblock-rust wrapper) | BC V21; ADR-011 |
| AGP | 8.5.1+ | BC V21 |
| Alignment check | Release gate for every `.so` | SA AD10, DR10 |
| Licence scan and SBOM | Fails the build on GPL/AGPL in closed modules; generates the notices screen | SA DR7 |
| Module-graph check | Enforces DR1–DR11 | SA §5 |
| Reproducible FFmpeg build | Published configure line and source (LGPL duty) | BC C8 |

## 5. External services and accounts

| Service | Needed for | Status |
|---|---|---|
| Own update domain and mirrors (manifest over TLS) | Self-updater (ADR-015) | Needed for R1 beta |
| Filter-list sources (hosts lists) | Ad blocking R1 | Several defaults plus bundled fallback (ADR-018) |
| Provider app registrations (Google Cloud project, Microsoft, Dropbox, pCloud) | OAuth cloud downloads (FR-066, R4) | Not started; outside Wave 1 depth |
| Debrid provider accounts (user-owned) | A-0429, A-0430, A-0432…A-0438 | Deferred (`hosters`, OD-8); legal review required before scheduling. Hoster-link unlocking (A-0428, A-0431, A-0439, B-0709) EXCLUDED 2026-11-18 |
| Google developer verification | — | **Not a dependency under D-077**; signing-key custody remains one (Version_Changes D77-8) |
| Counsel | GPL separation (S12); user-key HLS feature (Media P-1); codec patents (BC M18); export control (BC M14) | Open |

## 6. Gating tests (dependency decisions waiting on evidence)

| Test | Decides | Blocks |
|---|---|---|
| OT-1…OT-6 (JVM, then S16 device part) | OkHttp as transport (L-1) | Whole R1 engine |
| S1, S19 | Storage write strategy per back-end | ADR-006 write rules |
| S3 | jlibtorrent vs libtorrent4j (L-4) | Torrent R1 |
| S4 | Chaquopy vs youtubedl-android; pack size (the former "QuickJS-NG vs Deno" comparison is dropped: no challenge-solving runtime ships, D-091 (2)) | Extractor Pack (R4) |
| S5 | WebView capture rate, DRM signals, incognito profile | FR-107 (R1, P0), ADR-008 |
| S6, S7, S8 | Execution hosts per OEM | ADR-005; reliability check-up |
| S11 | Media3 coverage vs FFmpeg module | ADR-011; FR-149 |
| S12 | Counsel on pack separation | ADR-009 |
| S15 | Self-update conditions, including unregistered app (D-077) | ADR-015 |
| S17 | Memory limiter | Process model (ADR-016) |
| S20 | Cronet network binding | `protocol-h3` with multi-network |

## 7. Order of work implied by the dependencies

1. Engine core and journal on a plain JVM (no Android dependency; DR5) — L-2, own code.
2. OkHttp transport after OT-1…OT-6 pass — L-1.
3. Storage back-ends after S1/S19 — platform only.
4. Execution hosts after S6–S8 — platform only.
5. HLS/DASH parsing and mux with Media3 (L-3); FFmpeg module after S11 (L-12).
6. Browser capture after S5; hosts-list ad blocking (L-10).
7. Torrent after S3 (L-4).
8. FTP/FTPS/SFTP (L-5, L-6) for R2; SOCKS (L-9) for R2; adblock-rust (L-11) for R2.
9. Extractor Pack after S4 and S12 (§2).
10. OAuth cloud downloads (L-14) at R4.

This order is consistent with `13_ROADMAP/Dependency_Map.md` except for the registration items listed in §8.

## 8. Proposed changes (for Phases 8–10; not edited here)

- **ID-1** `13_ROADMAP/Dependency_Map.md` S13, SP-4, CP-4 and `Release_Strategy.md` RS-D3: drop "developer registration" as a dependency under D-077; keep package-name freeze (SP-2) and key generation/backup (SP-3) as dependencies (Version_Changes §5).
- **ID-2** `SA §11`: add Conscrypt (L-16) and AppAuth-Android (L-14) to "decisions still without an ADR", with the release that needs them.
- **ID-3** TECHNOLOGY_REGISTRY intake: create `TEC-###` rows for L-1…L-19 and P-1…P-7 from this table (staging file not written here because no registry staging format was given), with Commons Net, Conscrypt and tus-java-client marked "licence read from repository page, LICENSE file not opened".
- **ID-4** SOURCE_REGISTRY intake: assign `SRC-#####` IDs to the files and URLs cited in `Protocol_Transfer_Matrix_staging.csv` (`PENDING-SRC:` entries) before the staging file replaces the template.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- P-2 yt-dlp-ejs marked not shipped; debrid dependency row narrowed to rows held for legal review. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| P-4: the planned challenge-solving JS runtime (QuickJS-NG default, Deno add-on) marked not shipped and not planned (D-091 (2)), old wording kept as history in the row; S4: "QuickJS-NG vs Deno" removed. Final_Independent_Review_3.md IR8-02 | § pack dependencies P-4; § tests S4 |
