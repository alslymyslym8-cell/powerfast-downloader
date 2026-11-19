# Android Compatibility Guide — Universal Acquisition adapters and dependencies

| Field | Value |
|---|---|
| Directive | §15 (19 evaluation items + 4 rules), §1 rule 14, §11.6 last rule, §17 evaluation list, §20.3 item 38, §24 item 17 |
| Builds on | `System_Architecture.md` §2 drivers AD1–AD16, §5 DR5/DR10, §6 process model; ADR-001 (pure Kotlin/JVM core), ADR-005 (execution hosts), ADR-006 (storage), ADR-011 (Media3 + LGPL FFmpeg), ADR-016 (single-writer database); `03_TECHNICAL_RESEARCH/Android_APIs/Background_Execution.md`, `Storage.md`, `Version_Changes.md`; `Implementation_Dependencies.md` §3–§4; Android supported-formats page (SRC-01007, class D Low) |
| Companion data | `MASTER_ANDROID_COMPATIBILITY.xlsx` (platform constraints, §15 checklist, libraries on Android, platform codecs); `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx` |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED; constraints are design facts from the sources cited, not device results |

**ملخص عربي.** هذا الدليل يحدد ما يجب على كل محوّل أو مكتبة جديدة إثباته قبل اعتمادها على أندرويد: الحد الأدنى API 26 والهدف 36، معماريات المعالج والمكتبات الأصلية مع محاذاة 16 KB، الذاكرة والبطارية، قيود العمل في الخلفية (UIDT وخدمات المقدمة وحد 6 ساعات)، التخزين (MediaStore وSAF)، الأذونات، الإشعارات، Doze، دورة حياة التطبيق والاسترجاع بعد القتل، تغيّر الشبكة والملفات الكبيرة. القاعدة: لا نفترض أن مكتبة سطح المكتب تعمل على أندرويد، ولا نضيف كوداً أصلياً بلا حاجة.

## 1. Acceptance checklist for any new adapter or dependency (§15)

| # | Check | Pass condition | Source |
|---|---|---|---|
| 1 | API level | builds and runs at minSdk 26, targetSdk 36 | NFR-COMP-01; D-076 |
| 2 | Pure JVM first | detection/analysis code has no `android.*` type (DR5) | ADR-001; `:discovery` has no Android classes |
| 3 | Native code | justified in the ADR; 16 KB-aligned `.so` for arm64-v8a and x86_64 (checked in CI); NDK r28+ | AD10, DR10; S3 measured libtorrent4j |
| 4 | CPU architecture | arm64-v8a, armeabi-v7a, x86_64 artifacts where native | ADR-007 requirements |
| 5 | Memory | runs in the process assigned by SA §6 (`:media`, `:browser`, `:sandbox`) within the PEP §3 budget; bounded reads | AD8 |
| 6 | Battery | no wake lock without active work; thermal back-off | NFR-BAT-02, NFR-BAT-03 |
| 7 | Background | work runs only inside a host lease (UIDT on 14+, FGS `dataSync`/`mediaProcessing`, visible app); implements `onTimeout`; never job + FGS for the same work | ADR-005; AD1–AD7 |
| 8 | Storage | writes through `StorageBackend` (MediaStore default, SAF tree, direct path opt-in); no bare paths as identity | ADR-006; AD13 |
| 9 | Permissions | no new dangerous permission without an FR; `ACCESS_LOCAL_NETWORK` only for LAN protocols at target 37 | Implementation_Dependencies §3 |
| 10 | Notifications | user-visible progress for user-started work (UIDT requirement) | SA §8.1 step 9 |
| 11 | Doze / lifecycle | network requests only inside a valid lifecycle (Android 15) | AD5 |
| 12 | Process death | state in the database; resume from the journal | ADR-004; AD4 |
| 13 | Network changes | resume on Wi-Fi ↔ cellular without user action; per-network policy | NFR-REL-10 |
| 14 | Large files | > 4 GiB on capable filesystems; FAT32 refusal before start | NFR-REL-08; A-0091 |
| 15 | Licence | permissive in the closed core; GPL only in the separate pack | DR7; NFR-COMP-08 |
| 16 | Maintenance | last commit < 24 months or a named replacement | AR-06; dependency report |
| 17 | Tests | JVM tests + an emulator case (API 30/34/35) before any status above Unsupported | D-100; Directive §22 |

## 2. Integration options evaluated (§15 last rules)

| Option | Use | Notes |
|---|---|---|
| Kotlin/Java library on the JVM | default (OkHttp, Media3, Commons Net, sshj, smbj, Commons Compress, xz-java, metadata-extractor, jHDF, netcdf-java) | DR5; no JNI |
| JNI to a native library | only where no JVM option exists (libtorrent via libtorrent4j, LGPL FFmpeg, adblock-rust, zstd-jni, libarchive/7-Zip-JBinding, libsrt) | 16 KB alignment; crash containment in `:media` for native code on untrusted input |
| Separate APK over IPC | GPL or Python components (Extractor Pack: yt-dlp + Chaquopy) | ADR-009/010; signing-certificate check |
| Flutter integration | not applicable — the product is Kotlin/Compose (ADR-001) | recorded because §15 asks for it |
| Desktop-only tools | research references only (aria2, Bento4, MKVToolNix, GStreamer desktop, Streamlink) | not run on Android |

## 3. Platform codec facts (Android supported-formats page, SRC-01007)

Decoders on all devices unless a version is given: AAC LC/HE-AAC v1/v2, AMR-NB/WB, MP3, Vorbis, PCM/WAVE, MIDI; FLAC (3.1+), Opus (5.0+), xHE-AAC (9+); H.263, H.264 (Baseline, Main), MPEG-4 SP, VP8 (2.3.3+), VP9 (4.4+), H.265 (5.0+), AV1 (10+), APV (16+). Encoders include AAC, AMR, H.264 (BP 3.0+, MP 6.0+), VP8 (4.3+), Opus (10+), AV1 (14+). Images: JPEG, PNG, GIF, BMP, WebP (4.0+), HEIF (9+, device-optional), AVIF (12+ decode). Not on the page (so device-dependent or absent): VVC, ProRes, DNxHD/HR, VC-1, AC-3/E-AC-3/DTS decode, TrueHD — conversion of these needs the optional LGPL FFmpeg module; download and remux do not (codec registries `processing_rule`).

## 4. Known Android limits per acquisition area

| Area | Limit | Handling |
|---|---|---|
| Live recording | 6 h / 24 h FGS budget per type (AD1); UIDT may stop long jobs | split recordings at budget; "Continue" notification |
| Browser | WebView exposes no request bodies, blob/MSE not URLs, service-worker coverage unknown | BROWSER_MEDIA_INSTRUMENTATION.md |
| Torrent | LSD needs LAN permission at target 37; DHT/uTP/UPnP off behind a proxy | TORRENT_ENGINE_ARCHITECTURE.md |
| Real-time broadcast | SMPTE ST 2110 needs PTP and high-rate NICs | Requires Specialized Hardware |
| Plug-ins | dynamically loaded code must be read-only (AD9) | ADR-012 |
