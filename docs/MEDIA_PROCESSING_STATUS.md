# Media processing status — `:media-core` and `:media` (Directive §10, D-109)

Date: 2026-11-25. Branch `feat-media`. Statuses use the exact names of Directive §22 and the rule
of D-107: JVM tests in CI cap a capability at «Partially Supported»; «Fully Supported» needs a
passing emulator or device run; a capability with no test evidence is not claimed as working.

Rules built into the code, not only written here:

- Original quality is kept. Every operation copies samples; transcoding runs only when the user
  explicitly asks (`userRequested = true`, a tick box in the dialog) and a device codec exists.
- The output container is chosen from the codecs. MP4 is never assumed.
- No DRM removal of any kind. Encryption signalling (`sinf`/`schm`/`tenc`, `pssh` system ids, TS
  scrambling bits and CA descriptors, Matroska ContentEncryption) is reported; a protected file is
  refused by every operation, including thumbnails. Nothing is decrypted and no key is read.
- No FFmpeg (ADR-011: Media3 first; FFmpeg only later as an optional, separately signed LGPL module).

## Modules

| Module | Kind | Contents |
|---|---|---|
| `:media-core` | pure Kotlin/JVM (no Android classes, Kotlin stdlib only; uses `:discovery` for the adapter contract) | `MediaInspector` and container readers, `MediaInfo` model, subtitle conversion, `CharsetDetector`, `MediaPlanner`, `MediaProcessingAdapters` |
| `:media` | Android library | `MediaApi` / `Media.api(context, host)`, Media3 Transformer runner, platform sample copier, platform fallback inspector, thumbnails, `MediaWorkHost` + `MediaForeground` hooks, Compose `MediaInfoSheet`, `ConvertDialog`, `ConvertFailedDialog`, strings (Arabic default, `values-ar`, `values-en`) |

## Test evidence

CI job "Media processing (:media-core, :media — Directive §10, D-109)":
`./gradlew :media-core:test` — **52 tests** (JUnit 5), all fixtures are synthetic bytes built in code.
Last CI evidence: 48/48 on run 45537531244 (commit `ebe7b63`). The 4 MicroDVD/SAMI tests were added while GitHub
Actions started no jobs (billing block, 2026-11-25 from ~03:12Z); they passed in a local run (Kotlin 2.0.21 compiler, JUnit shim)
and are **CI not run** until the lead re-runs the branch.

| Test class | Tests | What it proves |
|---|---|---|
| BmffInspectorTest | 11 | MP4/MOV/fMP4: brands, tracks, avc1/hvc1/hev1/av01/vp09/mp4a (AAC-LC, HE-AAC)/ac-3/ec-3/Opus/fLaC/wvtt, RFC 6381 codec strings, profile and level, dimensions, frame rate from `stts` and `trex`, bitrate from `esds`/`btrt`/`stsz`, language, duration from `mvhd`/`mehd`/last fragment, iTunes tags, `sinf`/`schm`/`tenc`/`pssh` reporting, moov at end, moov missing, truncation, duration mismatch, media segment without init segment, 64-bit box sizes |
| ContainerInspectorsTest | 17 | Matroska/WebM (tracks, codecs, languages, default/forced, chapters and tags through SeekHead, encryption, missing duration, truncation), MPEG-TS (PAT/PMT, stream types and descriptors, PMT across packets, PCR duration, 192-byte packets, scrambling, CA descriptor, truncation), Ogg (Opus, Vorbis, Theora, comments, packet across pages, missing end page), WAV (PCM, extensible, INFO, truncation), AVI (streams, frame rate, missing index, truncation), FLAC (STREAMINFO, comments, ID3 prefix), MP3 (frame header, Xing/Info/VBRI, ID3v2, CBR estimate, truncation), ADTS, unknown input, file source = memory source, and 9,000+ truncated or corrupted inputs that must not throw |
| SubtitlesTest | 12 | SRT ↔ WebVTT, ASS and SSA → SRT, TTML (clock, offset, frame and tick times; nested `div` offsets; no entity resolution) → SRT/WebVTT, LRC and SBV both ways, shift and rescale, tolerant SRT, format detection, BOMs, UTF-8/UTF-16 without BOM, Windows-1256/1251/1253/1255/1252/1254/1250, Windows-1256 Arabic SRT → UTF-8 WebVTT end to end |
| FrameAndSamiTest | 4 | MicroDVD (stated, given and assumed frame rate; line and style codes; open end), SAMI (SYNC timing, clearing `&nbsp;`, language classes, entities, line breaks), detection — CI not run (billing block) |
| MediaPlannerTest | 8 | container by codec (never MP4 by default), API-level differences, audio/video extraction, merge, trim ranges, transcode only on request and only with device codecs, refusal of protected and unreadable input for every operation, adapter registration and statuses |

`:media` has **no executed tests yet**. `MediaApiInstrumentedTest` (7 tests: inspect, remux and
destination-exists policy, merge + extract audio/video, key-frame trim, transcode gating, thumbnail,
protected-file refusal) is compiled by CI into `powerfast-media-androidTest.apk` and must be run by
the emulator workflow (D-103).

## Capability table

| Capability (Directive §10) | Status | Where | Evidence / limits |
|---|---|---|---|
| Media inspection, container identification: MP4, MOV, M4A, 3GP, fMP4/CMAF segments | Partially Supported | `:media-core` | BmffInspectorTest; synthetic fixtures only |
| … Matroska, WebM | Partially Supported | `:media-core` | ContainerInspectorsTest; no per-track bitrate |
| … MPEG-TS, M2TS | Partially Supported | `:media-core` | ContainerInspectorsTest; no resolution, sample rate or channels from the structure (filled from the platform extractor on a device, untested); duration is a PCR estimate |
| … Ogg (Opus, Vorbis, Theora, FLAC, Speex), WAV/RF64, FLAC, MP3, AAC ADTS, AVI (basic) | Partially Supported | `:media-core` | ContainerInspectorsTest |
| … other containers (ASF/WMV, FLV, AMR, MIDI, MPEG-PS…) | Unsupported in `:media-core`; platform fallback implemented, not device-verified | `:media` `PlatformInspector` | reports only what MediaExtractor / MediaMetadataRetriever expose |
| Codec identification (video: H.264, HEVC, VVC, AV1, VP8, VP9, MPEG-1/2/4, H.263, Theora, MJPEG, ProRes, VC-1, DV; audio: AAC, MP3, MP2, AC-3, E-AC-3, AC-4, DTS, TrueHD, Opus, Vorbis, FLAC, ALAC, PCM, AMR, WMA, Speex) | Partially Supported | `:media-core` | from container signalling; profile and level for H.264, HEVC, AV1, VP9, AAC only |
| Metadata, duration, resolution, frame rate, bitrate, language, default/forced, chapters | Partially Supported | `:media-core` | tests above; chapters for Matroska and Nero `chpl` only; tags: iTunes `ilst`, QuickTime `udta`, Matroska simple tags, Vorbis comments, ID3v2 text frames, RIFF INFO |
| Subtitle track inspection inside containers | Analysis Only | `:media-core` | tracks are listed (codec, language, flags); their content is not extracted |
| Protection status reporting | Partially Supported | `:media-core` | reported, never removed |
| Media integrity validation | Partially Supported | `:media-core` | structural: truncation, missing `moov`, duration disagreement, missing index or end marker; sample data is not verified |
| Subtitle conversion: SRT ↔ WebVTT, ASS/SSA → SRT/WebVTT, TTML → SRT/WebVTT, LRC, SBV; timing shift; encoding detection | Partially Supported | `:media-core` | SubtitlesTest; ASS/SSA/TTML are read-only; styling beyond italic/bold/underline is dropped and reported; East Asian multi-byte code pages are not detected |
| Subtitle conversion from MicroDVD (.sub) and SAMI (.smi) → SRT/WebVTT/LRC/SBV | Partially Supported (CI not run, billing block) | `:media-core` | FrameAndSamiTest, local run only; read-only formats |
| Subtitle formats SCC, EBU STL, VobSub, PGS | Unsupported | — | SCC/STL are binary-coded caption formats (future work); bitmap formats need OCR |
| Subtitle extraction from containers | Unsupported | — | needs a sample reader per container, or FFmpeg |
| Operation planning (which container, what is dropped, why refused) | Partially Supported | `:media-core` `MediaPlanner` | MediaPlannerTest |
| Thumbnail generation | Unsupported — implemented, not device-verified | `:media` | MediaMetadataRetriever frame or embedded cover |
| Remux without re-encoding to MP4/M4A | Unsupported — implemented, not device-verified | `:media` | Media3 Transformer transmux, then MediaExtractor + MediaMuxer |
| Remux to WebM (VP8/VP9 + Vorbis/Opus) | Unsupported — implemented, not device-verified | `:media` | MediaMuxer WebM |
| Remux to Matroska (MKV/MKA) | Requires External Dependency | — | no Matroska muxer in Android or Media3; needs the FFmpeg module |
| Audio extraction: AAC → .m4a; Opus → .ogg (API 29+) or WebM audio (.mka); Vorbis → WebM audio (.mka); MP3 → .mp3 | Unsupported — implemented, not device-verified | `:media` | stream copy |
| Audio extraction of FLAC, AC-3, E-AC-3, DTS, TrueHD, ALAC, PCM, WMA | Requires External Dependency | — | no device container for a copy; the dialog offers transcoding to AAC on request when the device can decode the codec |
| Video-only extraction | Unsupported — implemented, not device-verified | `:media` | MP4 or WebM by codec |
| Merge separate audio + video | Unsupported — implemented, not device-verified | `:media` | H.264/HEVC/AV1(API 34+) + AAC → MP4; VP8/VP9 + Opus/Vorbis → WebM; other pairs: Requires External Dependency |
| Trim on key frames | Unsupported — implemented, not device-verified | `:media` | sample copy from the previous sync sample; no frame-accurate cut without re-encoding |
| Transcoding (supported format conversion) | Unsupported — implemented, not device-verified | `:media` | Media3 Transformer with device MediaCodec, only on explicit request; output MP4 (H.264/HEVC + AAC as the device allows) |
| Transcoding when the device lacks a decoder or encoder | Requires External Dependency | — | reported before any work starts |
| Authorized unencrypted segment merging (HLS/DASH) | — | `:streams` | owned by `:streams` (`Media3Processor`); it can delegate to `MediaApi.remux` / `merge` later |
| Foreground execution (`mediaProcessing` on Android 15+) | Unsupported — hook exposed, not wired | `:media` `MediaWorkHost`, `MediaForeground` | the app passes a host; `:media` declares no service |
| Processing DRM-protected or encrypted media | Protected / Not Downloadable | — | refused by design, permanently |

"Unsupported — implemented, not device-verified" means: the code exists and compiles in CI, but it
has not run on an emulator or device, so §22 does not allow a working status. After
`MediaApiInstrumentedTest` passes on the emulator workflow these rows become «Partially Supported»
(emulator only, generated media only), and `MediaProcessingAdapters.all(deviceVerified = true)` is
what the app registers.

## What needs FFmpeg (ADR-011 optional module, not built)

| Need | Why Media3 and the platform cannot do it |
|---|---|
| Matroska output (MKV/MKA), and so any copy of H.264/HEVC + Opus/FLAC/AC-3/DTS, or of several codecs no device container holds together | MediaMuxer writes MP4, WebM, 3GP and Ogg only; Media3 has MP4 muxers only |
| Copying FLAC, AC-3, E-AC-3, DTS, TrueHD, ALAC or PCM audio out of a container | no device muxer for these (FLAC, AC-3 and WAV writers could also be written in Kotlin later) |
| Carrying subtitle tracks into the output, extracting subtitles from MKV/MP4/TS | device muxers have no subtitle track support |
| Decoding codecs the device has no decoder for (MPEG-2 on many phones, MS-MPEG4, WMV, VC-1, DTS, TrueHD, ProRes, Theora) | MediaCodec only |
| Encoding to anything but the device's encoders (usually H.264, HEVC, AAC; sometimes VP8/VP9/AV1/Opus) — MP3, Vorbis, FLAC output | no such encoders on the device |
| Frame-accurate cuts, crop, scale presets, filters (ConvertDialog rows B-0375, B-0528, B-0529, B-0530 — R3) | out of scope for a stream copy; Media3 effects could cover part of it with re-encoding |
| Reading containers the platform extractor cannot open (AVI on many devices, FLV, ASF, MPEG-PS, RealMedia) | extractor coverage differs by device |
| Repairing files (missing `moov`, broken index) | no tool on the device |

## Adapters (Directive §12)

| Adapter id | Category | Capabilities |
|---|---|---|
| `media.inspector` | VALIDATOR | ANALYSE, VALIDATE: Partially Supported |
| `media.subtitles` | PROCESSING_ENGINE | ANALYSE, PROCESS: Partially Supported |
| `media.android-processor` | PROCESSING_ENGINE | PROCESS, EXPORT: Unsupported until `deviceVerified = true`, then Partially Supported |

They are defined in `com.powerfast.media.core.MediaProcessingAdapters` and are **not registered by
`:discovery` itself** (that module must not depend on others): the app registers them, see below.

## Wiring steps for the lead (nothing outside the two new modules was changed)

1. `:app` → `implementation(project(":media"))`.
2. Registry: `MediaProcessingAdapters.all(deviceVerified = false).forEach { registry.register(it) }`
   next to `AdapterRegistry.withBuiltIns()`.
3. API: `val media = Media.api(context, host)`. `host` is a `MediaWorkHost` that keeps the app's
   foreground service alive for the duration of `run` — the service needs
   `android:foregroundServiceType="mediaProcessing"`, the permission
   `MediaForeground.PERMISSION_MEDIA_PROCESSING`, `MediaForeground.serviceType()` in
   `startForeground`, and `onTimeout` handling (6 h per 24 h on Android 15). `ForegroundMergeHost`
   in `:streams` is the model. Without a host, `InlineMediaWorkHost` runs the work in the caller's scope.
4. UI: from a finished download, `media.inspect(file)` → `MediaInfoSheet(info, name, onDismiss, onConvert)`;
   `ConvertDialog(info, media.planner, onStart, onDismiss)` returns a `ConvertRequest`; call the
   matching `MediaApi` function with `OutputTarget(dir, baseName, request.existsPolicy)`; show
   `ConvertFailedDialog` for `MediaResult.Failed` / `Refused`. Outputs are written as files in a
   directory the app can write; exporting to a SAF tree is the app's storage layer.
5. Subtitles: `Subtitles.convert(bytes, SubtitleFormat.SRT, shiftMs = …)` is pure JVM and can be
   called from anywhere.
6. `:streams`: `Media3Processor` is untouched. It can later implement `MediaProcessor.remux` /
   `merge` by calling `MediaApi.remux` / `MediaApi.merge` and mapping `MediaResult.Done` to `true`.
7. Emulator workflow: install and run `powerfast-media-androidTest.apk` (artifact
   `media-androidtest-apk`, runner `androidx.test.runner.AndroidJUnitRunner`, package
   `com.powerfast.media.test`); when it passes, switch step 2 to `deviceVerified = true` and update
   the table above.
