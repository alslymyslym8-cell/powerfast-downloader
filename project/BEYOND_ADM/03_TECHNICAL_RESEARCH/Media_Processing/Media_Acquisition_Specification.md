# Media Acquisition Specification — Download module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | UA-6 (Universal Acquisition README deliverable 7) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/research/team6_media_capture.md` (T6, row IDs A01…E46, §4 library table, §6 legal notes); `board_B_review.md` §2.3, §3 items 20–25, §5 (BB, BB-L); `board_C_review.md` V44–V49, C2, C8, C11, M5, M18, M19 (BC); `team7_platform_tech.md` §5 (T7); ADR-005, ADR-008, ADR-009, ADR-010, ADR-011, ADR-019; `System_Architecture.md` §4 module 5, §8.4 (SA); `API_Specifications.md` §3 (Extractor Pack contract); `Database_Design.md` entity `stream_job`; FR-023, FR-025, FR-144–FR-155, FR-361; baseline rows B-0273…B-0430, A-0156, A-0157; `Android_APIs/Background_Execution.md` |
| Limits | No extraction, parsing or muxing was run. HLS (RFC 8216) and DASH specifications were not re-fetched; protocol details are as recorded by Team 6. The DRM signal list is UNVERIFIED (T6 B21) and must be compiled and tested (S5). Legal statements are not legal advice. No code. |

**ملخص عربي.** هذه المواصفة تحدد كيف تحصل وحدة التنزيل على الوسائط. القاعدة: النواة المغلقة تتعامل بنفسها مع البث العام — ملف مباشر (progressive)، و HLS، و DASH، و Smooth Streaming — فتقرأ قائمة التشغيل، وتعرض الجودات، وتنزّل المقاطع بمحرك التنزيل نفسه (استئناف، حد سرعة، بروكسي)، ثم تدمج الصوت والصورة بـ Media3 أولاً، ثم FFmpeg مبني بترخيص LGPL كوحدة اختيارية. الاستخراج الخاص بالمواقع (yt-dlp) لا يدخل النواة؛ يعيش في «حزمة الاستخراج» المنفصلة (GPL) ويُرجع روابط وصيغاً فقط، والنواة هي التي تنزّل البايتات. أي محتوى محمي بـ DRM (Widevine أو PlayReady أو FairPlay) يُكتشف ويُرفض برسالة واضحة، ولا نبني أي فك تشفير له. تشفير AES-128 العادي في HLS ليس DRM ويُدعم. نقترح تقييد ميزة «مفتاح يدخله المستخدم» في HLS بحيث تُرفض إذا ظهرت إشارة DRM.

---

## 1. Scope and boundaries

| In the closed core (`media` module) | In the GPL Extractor Pack (ADR-009) | Never built |
|---|---|---|
| Progressive files, HLS, DASH, Smooth Streaming detection, parsing, variant choice, segment download, AES-128 clear-key decryption, merge, subtitle tracks from manifests, live recording of HLS/DASH, DRM detection and refusal | Site-specific extraction with yt-dlp (about 1,900 extractors, T6 A01), playlists and channels of sites, site subtitles, sign-in-dependent sites, `refresh` of expiring URLs, optional GPL FFmpeg mux on user request | DRM decryption, key-supplied CENC decryption (B-0428), CDM key extraction or licence-server spoofing (B-0429), PO-token generation and JavaScript challenge solving anywhere in the product, core or pack (B-0278, B-0279 EXCLUDED 2026-11-18) |

Module boundaries come from SA §4 (module 5 `media`: "Generic HLS/DASH/Smooth parsing; quality choice; segment download through `engine-core`; DRM detection and refusal; mux through Media3"; must not do site-specific extraction) and ADR-009 rule 3 (generic sniffing stays in the core; the core works fully without the pack).

## 2. Delivery formats

| # | Format | What the core does | Library | Release (FR) | Evidence |
|---|---|---|---|---|---|
| MF-1 | **Progressive** (MP4, WebM, MP3 and other single files) | Ordinary HTTP task: probe, segmented ranged download, `If-Range` resume (SA §8.2) | OkHttp 5 (Apache-2.0) via `protocol-http` | R1 (FR-023 HTTP) | T6 B01; ADR-002 |
| MF-2 | **HLS** master and media playlists (`.m3u8`) | Parse master playlist into variants (bandwidth, resolution, codecs, audio/subtitle groups); parse media playlist into an ordered segment list; download segments through `engine-core`; concatenate (TS) or remux (fMP4) | Media3 HLS playlist parser, or own parser | R1 (FR-023 "HLS as a download protocol", P0) | T6 B02; A-0156 |
| MF-3 | HLS **AES-128 clear-key** | Fetch the key from the playlist's key URI with the same cookies/headers as the segments; decrypt each segment (AES-CBC); this is not DRM: the key is served to any authorised client | Platform `javax.crypto` | R2 (FR-149, P1) | T6 B03; B-0357 |
| MF-4 | HLS **fMP4 / CMAF** | Init segment plus fragments; concatenate init + fragments, then remux | Media3 / FFmpeg | R2 (B-0359, T3) | T6 B04 |
| MF-5 | HLS discontinuities and ad segments | Split at discontinuity tags or keep one file; optional ad-segment filter by keyword | Own logic | B-0360 (T3) | T6 B05 |
| MF-6 | **MPEG-DASH** (`.mpd`) | Periods, adaptation sets, representations, `SegmentTemplate` / `SegmentTimeline` / `SegmentBase`; static MPD for VOD | Media3 DASH manifest parser, or own parser | R1 (FR-023 "DASH as a download protocol", P0) | T6 B09; A-0157 |
| MF-7 | DASH live (dynamic MPD) | Manifest reload; harder than HLS live | Media3 parser + own scheduler | B-0362 (T3) | T6 B10 |
| MF-8 | **Smooth Streaming** (ISM) | Manifest parse, fragment download | Media3 smoothstreaming module | FR-361/FR-149 group (B-0363, T3) | T6 B11 |
| MF-9 | Legacy RTMP / RTSP / MMS / Adobe HDS | Not in the core; restricted rows (B-0387, B-0388, A-0175–A-0177) | Only via FFmpeg if ever demanded | Not planned | T6 B24 |
| MF-10 | M3U/M3U8 lists as link sources and IPTV channel lists | Parse list; each entry becomes a candidate link | Own parser | R2 (FR-025, A-0158) | T6 A87 |
| MF-11 | `blob:` / MSE playback | Not downloadable as a URL; capture the manifest or segment requests instead (Browser_Content_Detection_Architecture §3) | WebView interception + JS hooks | R2 (FR-149 "blob:/MSE playback detection") | T6 B20; ADR-008 |

Media3 is Apache-2.0 (verified by Board B from `androidx/media` LICENSE, BB §2.3 row 25; Board C could not fetch it, BC V49). Media3 1.10 was released on 30 Mar 2026 (BB §2.3 row 18).

**Why the core downloads segments itself rather than through Media3 `DownloadManager`.** Media3's download service writes into a cache index, not a portable file, and needs an export step (T6 B19). It also has its own scheduler, requirements and parallel limits that would bypass the product's journal, rate limiter, proxy resolver and execution hosts (ADR-004, ADR-017, ADR-019, ADR-005). The core therefore uses Media3 for **parsing and muxing only**. This matches SA §4 module 5 ("segment download through `engine-core`").

## 3. Segment download rules (HLS, DASH, Smooth)

| # | Rule | Reason |
|---|---|---|
| SG-1 | Each media segment is an engine unit with its own committed offset in the journal; a large segment may use ranged resume, a small one is re-fetched whole. | Resume after process death (ADR-004) |
| SG-2 | Concurrent fragment downloads (FR-149 "Concurrent fragment downloads") use separate connections under the per-host limit; never one shared HTTP/2 client for all segments (SR-10). | S16 HTTP/2 result (SA AD12) |
| SG-3 | Segment URLs are fetched with the headers, cookies and referer of the manifest request (and of the pack's `required headers`). | Token-bound CDNs (T6 §7) |
| SG-4 | Every segment request takes its route from `ProxyResolver`; fail closed (ADR-019). | SR-7 |
| SG-5 | Missing segment policy: fatal by default; "force merge with missing parts" (FR-149) produces a file and reports which parts are missing. | T6 A29; FR-149 criterion |
| SG-6 | Expired segment URLs (403/410) trigger re-reading the manifest; for pack-sourced streams the pack's `refresh` operation (API §3.3) is called with the original page URL. | SA §8.4 step 9; FR-019, FR-332 |
| SG-7 | "Keep fragments" (FR-149) keeps raw segments in app-private storage after merge, counted against free space. | T6 A30 |
| SG-8 | Progress is reported as segments done of segment count plus bytes; `stream_job.segmentCount` / `segmentsDone` hold it (Database_Design). | Data model |
| SG-9 | The stall watchdog (minimum speed, SR-3) applies per segment connection. | S2 defect 3 |

## 4. Quality and track selection

| # | Rule | Evidence |
|---|---|---|
| QS-1 | The picker lists every variant with resolution, frame rate, codec, bitrate, container, audio language and, when known, size (HLS `BANDWIDTH` × duration is an **estimate** and is labelled so). | T6 A04, C04; FR-145 |
| QS-2 | Presets: maximum resolution, codec family (AV1 / VP9 / H.264 / HEVC), HDR on/off, container, audio-only. Defaults favour a size the user's data plan can afford (smaller-variant advice, BC §5 innovation 22). | T6 A07; FR-145 |
| QS-3 | Device capability check before offering HDR or a codec the device cannot decode (for playback only; the download itself is codec-agnostic). `Display.HdrCapabilities` use is UNVERIFIED. | T6 B16 |
| QS-4 | Separate audio and video renditions are selected as a pair; the picker shows the combined size. Dubbed audio and preferred language choose the audio group (FR-145). | T6 B12, A76 |
| QS-5 | Track filters (language, codec, resolution, channels, role) as in N_m3u8DL-RE's select/drop language are an advanced feature, not R1. | T6 B13 |
| QS-6 | For pack results, the pack returns variants; the core applies the same picker. yt-dlp's format-selection and sort expressions (`-f`, `-S`) are exposed only as an "advanced" text field passed to the pack (FR-145 "Format sorting string"). | T6 A05, A06; API §3.3 `extract` preferred formats |
| QS-7 | "Hide unsupported streams" (FR-145) hides DRM-flagged variants and variants the mux path cannot produce. | §8 below |

## 5. Merging, remuxing and conversion (consistent with ADR-011)

Pipeline order for "merge audio and video" and "stream to file" (ADR-011 Decision; SA §8.4 step 8):

| Step | Engine | Covers | Process / host | Licence |
|---|---|---|---|---|
| 1 | **Media3** Muxer / Transformer | MP4 output from H.264/HEVC/AAC and other codecs Media3 supports; hardware transcoding through MediaCodec | `:media`, FGS `mediaProcessing` on Android 15+ | Apache-2.0 (BB §2.3 row 25) |
| 2 | **Own LGPL-only FFmpeg build** (optional module) | Remux to MKV, TS→MP4 (B-0366, ADM T0), WebM, subtitle muxing into MKV, concatenation, sections/cuts, audio extraction to other formats | `:media`; installed on demand as a signed split APK or companion, never an unsigned `.so` (ADR-011) | LGPL-2.1-or-later; no `--enable-gpl`, no `--enable-nonfree`, dynamic linking, configure line and source published (BC V48, C8) |
| 3 | Pack's GPL FFmpeg (user choice only) | Anything the user routes there explicitly, via the pack's `mux` operation with file descriptors | Pack process | GPL-3.0 build with x264/x265 (BB §2.3 row 22) |

Rules: ffmpeg-kit is not adopted (retired; BB-L "Do not adopt"); FFmpegKitNext's licence is UNKNOWN (T6 §4). H.264/HEVC **encoding** uses hardware codecs through Media3 because software encoders raise patent questions (BC M18) and are slow on phones (B-0352, B-0375 restricted). Media3 MP4 breadth is UNVERIFIED (T6 B12) and is decided by S11 (pass: HLS→MP4 and DASH→MP4/MKV for ten samples; list what Media3 covers alone).

Output is written through `StorageBackend` (ADR-006); the MediaStore entry stays `IS_PENDING` until mux and verification finish (SA §9.4).

## 6. Subtitles

| # | Rule | Release | Evidence |
|---|---|---|---|
| SB-1 | Subtitle tracks found in HLS (`EXT-X-MEDIA TYPE=SUBTITLES`, WebVTT segments) and DASH (text adaptation sets, WebVTT or TTML) are listed in the picker with language. | R2 sniffer part (FR-148 "Subtitle capture in the sniffer" is R4 in the FR; see proposal P-3) | T6 B13, B15 |
| SB-2 | Segmented WebVTT is joined into one `.vtt`; conversion WebVTT/TTML → SRT is native text processing (no FFmpeg). | R4 (FR-148) | T6 B15 |
| SB-3 | Embedding into MP4/MKV needs a mux (§5); MKV needs FFmpeg. "Download subtitles inside Videos folder" saves sidecar files `name.lang.srt`. | R4 (FR-148) | T6 E05, E38 |
| SB-4 | Site subtitles (manual and auto-generated) come from the pack's `subtitles` capability (API §3.3 `hello` capabilities). | R4 | T6 E07 |
| SB-5 | Burn-in is restricted (software re-encode, B-0352); not planned. | — | baseline |
| SB-6 | External subtitle search (OpenSubtitles: 5/day anonymous, 20/day with a free account) is an API-terms question; not in Wave 1. | — | BB §2.3 row 17 |

## 7. Playlists, channels and live streams

**Playlists and channels.** Site playlists and channels are resolved by the pack (`extract` with playlist mode single / all / range, API §3.3) and become one task per item in the core. Per-item editing, bulk edit, subscriptions ("observe sources", YTDLnis and 4K Video Downloader Plus, BB §3 item 20), future-uploads-only and a download archive that prevents re-fetching are FR-146 (P1, R4). Periodic checks of subscribed sources are deferrable jobs and therefore quota-bound (BC §5 innovation 43; Background_Execution §4).

**Live recording** (FR-150, P1, R2):

| # | Rule | Evidence |
|---|---|---|
| LV-1 | HLS live: poll the media playlist at the target duration interval; start at the live edge by default; "live from start" (DVR window) where the playlist allows it; record limit and idle timeout. | T6 B06, A35 |
| LV-2 | Write MPEG-TS while recording so a partial recording stays playable (B-0369); remux to MP4 after the end. | T6 A37 |
| LV-3 | DASH live: periodic MPD reload; more complex than HLS (T6 B10). | T6 B10 |
| LV-4 | Host: a user-started recording on Android 14+ runs as a UIDT job; its byte estimate is unknown, so the system's "ran longer than necessary" stop is a risk (Background_Execution §9). A scheduled recording ("wait for scheduled video", FR-150) starts from an alarm under FGS `dataSync` and shares the 6 h budget on Android 15+. A recording longer than the remaining budget is stopped by `onTimeout` and continues only after the user taps "Continue". | BC V1–V3, V8–V12; ADR-005 |
| LV-5 | Real-time merge while recording through FFmpeg pipes is restricted (B-0394); TS append is used instead. | T6 B07 |
| LV-6 | **Device test needed:** a 3-hour HLS live recording under UIDT, screen off (proposed addition to S6). | — |

## 8. DRM: detect and refuse

Legal boundary: Research_Standards §8 (DRM circumvention is never researched as product functionality); 17 U.S.C. §1201 and equivalents (T6 §6 note 1, source S60). Reference behaviour: yt-dlp declines DRM-only services; IDM refuses protected streams with a legal-restrictions message; cobalt limits itself to free public content (T6 §6). Board C: "Never touch DRM (Widevine, PlayReady, FairPlay); detect it and say 'protected content cannot be downloaded'" (T7 §7.3 item 1).

**Keep four things apart** (Research_Standards §8):

| Thing | Example | Product behaviour |
|---|---|---|
| Encrypted connection | HTTPS segments | Normal; TLS validated (Authentication_Encryption_Report §6) |
| Authenticated resource | Segments needing cookies or a token | Supported with the user's own session (consent per site) |
| Encrypted file, key served openly | HLS `METHOD=AES-128` with a key URI | Supported (MF-3) |
| DRM-protected content | Widevine / PlayReady / FairPlay | Detected and refused |

**Detection signals** (categories from T6 B21; the concrete signal list is UNVERIFIED and is compiled and tested in S5, pass 100 % detection on 10 DRM pages):

| Where | Signal category | Source of category |
|---|---|---|
| DASH manifest | `ContentProtection` elements naming a DRM system (scheme UUID) | T6 B21 |
| HLS playlist | `EXT-X-KEY` / `EXT-X-SESSION-KEY` with `METHOD=SAMPLE-AES` (or SAMPLE-AES-CTR) and a key-system `KEYFORMAT` / key URI scheme | T6 B21 |
| Browser page | Encrypted Media Extensions licence requests (EME) observed by the injected script | T6 B21; ADR-008 |
| Extractor Pack | `DRM flag` in the `extract` result; error `DRM_PROTECTED` | API §3.3 |

**Refusal behaviour:**

1. Any DRM signal on a variant marks it `drmDetected` (`stream_job`, Database_Design) and hides it (QS-7). If every variant is protected, the task is refused with "protected content cannot be downloaded" (SA §8.4 last paragraph).
2. IDM's pattern of offering an unprotected variant of the same stream before refusing (T6 §5 IDM row) is allowed only if that variant has no DRM signal.
3. No CDM is called, no licence request is sent by the downloader, no key is accepted from the user for a DRM-signalled stream.

**Proposal P-1 (FR-149 "HLS key and IV supplied by the user", B-0358).** A user-supplied key is lawful for clear-key AES-128 streams the user is entitled to, but the same input would let a user feed DRM keys. Add an acceptance criterion to FR-149: the user-key path accepts only `METHOD=AES-128` playlists with no DRM signal, and is refused whenever a DRM `KEYFORMAT`, `SAMPLE-AES` or a DASH `ContentProtection` is present. Refer the feature to counsel before R2 (Research_Standards §8).

## 9. Site extraction: yt-dlp in the Extractor Pack (consistent with ADR-009 and ADR-010)

| # | Item | Decision / fact | Evidence |
|---|---|---|---|
| YT-1 | Where | Separate, optional GPL-3.0 Extractor Pack APK; versioned public IPC contract (`hello`, `extract`, `refresh`, `cancel`, optional `mux`, `updateStatus`); the core verifies the pack's signing certificate before binding because cookies may be handed over | ADR-009; API §3 |
| YT-2 | Who downloads bytes | The core engine, never the pack | ADR-009 rule 4; SA §8.4 step 7 |
| YT-3 | Python | yt-dlp needs Python 3.11+ (youtubedl-android README's "3.8" is stale; its release notes record 3.11.10 since 0.17.1) | BC V45, C2; BB §2.3 rows 2, 6 |
| YT-4 | Runtime choice | Target: Chaquopy (MIT) + yt-dlp source/wheel (Unlicense) + QuickJS-NG (MIT). Fallback: youtubedl-android (GPL-3.0; proven in Seal and YTDLnis; 16 KB since 0.18.0; QuickJS in 0.18.1; needs `extractNativeLibs=true`). Decided by S4 | ADR-010; BB-L |
| YT-5 | YouTube | Research fact (kept as record): yt-dlp needs yt-dlp-ejs plus a JavaScript runtime (Deno ≥ 2.3, Node ≥ 22, QuickJS / any QuickJS-NG build) to solve YouTube's JavaScript challenge, and PO tokens for several clients. **Decision (circumvention correction 2026-11-18):** solving the challenge and provisioning PO tokens defeat YouTube's access control (Legal_Restrictions_Report §1: "solves a site's protection", High), so both are **restricted or infeasible** (Research_Standards §23) and are not pack requirements: the pack ships without yt-dlp-ejs and without any PO-token provider (B-0278, B-0279 EXCLUDED). YouTube downloading (B-0277) is held for legal review and may not be feasible without them | BB §2.3 row 3; T6 A51, A52; T6 §6 note 2 |
| YT-6 | Licence of binaries | yt-dlp PyInstaller binaries are GPLv3+; use source/wheel only | BC C11 |
| YT-7 | Updates | yt-dlp Python source files updated inside the pack only, fetched over TLS, checked by hash against the update manifest, forward-only, stored read-only, with rollback; native code changes only by a new pack APK. Target 37 behaviour for runtime-updated Python files is UNKNOWN (S4) | ADR-010; BC M5 |
| YT-8 | Update cadence | Within 72 h of a stable upstream yt-dlp release after automated tests [estimate] | ADR-010 |
| YT-9 | Size | Python + JS runtime + FFmpeg per ABI is large; incompatible with a 25 MB base APK unless optional (BC X16, M19); pack size is measured in S4 | BC M19 |
| YT-10 | Hidden-browser assisted extraction | Sign-in cookies come from the core's WebView with per-site consent (ADR-008); the pack gets cookies only for the requested origin | T6 A82, C12; ADR-008 |
| YT-11 | Proxy | The `extract` request carries the proxy route; the pack must use it or answer `PROXY_UNSUPPORTED` | ADR-019; API §3.3 |
| YT-12 | Distribution under D-077 | The pack is a second unregistered package: after the global verification phase it needs the advanced flow too, and its updates fail when that flow is off | Android_APIs/Version_Changes.md §4.2 D77-5 |
| YT-13 | Legal | Site-specific extraction outside the core because of the Hamburg youtube-dl/Uberspace rulings and the pending Yout v. RIAA appeal; the separation's GPL sufficiency is a question for counsel (S12) | T6 §6 note 2; BC V60, V61; ADR-009 |

## 10. Post-download media steps (input to `pipeline`)

Audio extraction (E01), remux (E02), thumbnails and tags (E09, E10), chapters (E12), SponsorBlock (E15, E16; database licence not confirmed, BB §2.3 "still unconfirmed"), checksums (E24, E25). All run as idempotent, journalled `pipeline` steps in `:media` (SA §4 module 8; ADR-011).

## 11. Open items and device tests

| Item | Settles |
|---|---|
| Media3 coverage versus FFmpeg for the ten sample streams | S11 |
| Chaquopy versus youtubedl-android; pack size (EJS solve time retired 2026-11-18: no challenge solver ships) | S4 |
| WebView manifest capture rate; DRM signal reliability | S5 |
| Live recording under UIDT for hours | Proposed addition to S6 |
| Counsel on pack separation, on clear-key HLS decryption (B-0357, FR-149) and on the user-key HLS feature (P-1, B-0358, held for legal review) | S12; counsel |

## 12. Proposed changes (for Phases 8–10; not edited here)

- **P-1** FR-149: restrict "HLS key and IV supplied by the user" as in §8. Applied 2026-11-18 (circumvention correction): FR-149 now carries the DRM-signal refusal rule, and B-0358 is not scheduled until counsel's written opinion.
- **P-2** S6: add a multi-hour live-recording case under UIDT (LV-6).
- **P-3** FR-148 "Subtitle capture in the sniffer" sits in R4 while the sniffer (FR-107, R1; FR-114, R2) and stream protocols (FR-149, R2) come earlier; listing manifest subtitle tracks (SB-1) is cheap once HLS/DASH parsing exists. Consider moving that one row to R2.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- §9 YT-5 rewritten: the JavaScript challenge solver (yt-dlp-ejs) and PO-token provisioning are classed restricted or infeasible (access-control circumvention, Research_Standards §8, §23) and removed from the pack requirements; the facts stay as research record (F-05; RT-OBJ-010).
- §2 scope row, §11 open items and §12 P-1 aligned (EJS solve-time measurement retired; P-1 applied in FR-149). §8 already kept the four categories apart and is unchanged. Register: `07_FEASIBILITY/Circumvention_Exclusions.md`.
