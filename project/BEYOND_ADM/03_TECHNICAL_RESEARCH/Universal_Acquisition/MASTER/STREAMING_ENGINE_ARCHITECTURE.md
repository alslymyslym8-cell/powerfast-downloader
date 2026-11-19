# Streaming Engine Architecture — adaptive, real-time and live acquisition

| Field | Value |
|---|---|
| Directive | §5.1–§5.5, §3.5–§3.7, §10, §19.3, §20.3 item 33, §24 items 5, 6, 9, 10, 14 |
| Decision | D-105 (b): R1b adopts §5.3–§5.4 manifest analysis, Smooth Streaming/HDS detection, the seven-class DRM classification and the output container chosen by codec; D-105 (d): real-time streaming adapters R2–R4 through the backlog |
| Builds on | `System_Architecture.md` §4 module 5 `media` ("segment download through engine-core; DRM detection and refusal; mux through Media3"), ADR-011 (Media3 first, LGPL FFmpeg optional), ADR-004 (journal), ADR-005 (hosts), ADR-003 (no shared HTTP/2 client), `Media_Acquisition_Specification.md` (MAS) §2–§8 |
| Code | `:streams-core` and `:streams` on branch `r1b-streams` (CI run 44461465980, a92a856, green); `:discovery` ManifestInspector (92ad0de); `:browser` correlation (131d009) |
| Registries | `MASTER_STREAMING_TECHNOLOGY_REGISTRY.csv` (38), `MASTER_MANIFEST_REGISTRY.csv` (28), `MASTER_MEDIA_SEGMENT_REGISTRY.csv` (38), `MASTER_MEDIA_CONTAINER_REGISTRY.csv` (30), codec registries (71 + 56) |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED. *Implemented* = JVM-tested on a branch; device behaviour, Media3 remux on device and live recording are not tested |

**ملخص عربي.** محرك البث يعامل HLS وDASH وSmooth وHDS وCMAF كتنزيل ملفات (مقاطع تُنزَّل بمحرك التنزيل نفسه مع الاستئناف والبروكسي)، ويعامل RTMP وRTSP وSRT وRIST وIcecast كمسار «تسجيل» منفصل لا كتنزيل ملف (§4.5). التحليل (المتغيرات، الترميزات، اللغات، الترجمات، التهيئة، التشفير، مباشر/عند الطلب) والتصنيف في سبع فئات يسبقان أي تنزيل. حاوية الإخراج تُختار حسب الترميزات ولا تُفرض MP4. حالياً تحليل HLS/DASH وتنزيل المقاطع وفك AES-128 من رابط المفتاح نفسه مختبرة باختبارات JVM فقط.

## 1. Two acquisition workflows (Directive §4.5 last rule)

| Workflow | Technologies (registry) | Engine | Resume | Output |
|---|---|---|---|---|
| File retrieval of segmented HTTP media | HLS (STR-001), MPEG-DASH (STR-002), Smooth (STR-003), HDS (STR-004), CMAF (STR-005), LL-HLS/LL-DASH VOD parts, progressive (STR-010) | `:streams-core` StreamDownloader over the core HTTP transport | segment journal (`SegmentJournal`; ADR-004 rules) | container chosen by codec (§4) |
| Recording of real-time or endless streams | RTMP/RTMPS (STR-011/012), RTSP/RTP (STR-014/015), SRT (STR-017), RIST (STR-018), Icecast/SHOUTcast (STR-022/023), HTTP-FLV, live HLS/DASH | recorder adapters (R2a live HLS/DASH; R3 Icecast; R4 RTSP/RTMP/SRT/RIST) | none for real-time (a gap is lost); live HLS keeps a sliding-window journal | MPEG-TS while recording so a cut file stays playable (MAS LV-2), remux after stop |
| Not acquirable | WebRTC third-party sessions (STR-019), RTMPE (STR-013, EXCLUDED), Zixi/NDI (vendor SDK), SMPTE ST 2110 (hardware), MoQ/HESP (emerging) | — | — | detection and an explicit §22 status only (`UNSUPPORTED_CAPABILITIES_REPORT.md`) |

## 2. Pipeline for adaptive streams

| Step | Component | State |
|---|---|---|
| 1 Identify manifest (first bytes `#EXTM3U`, `<MPD`, `<SmoothStreamingMedia`, F4M `<manifest`), MIME, extension | `:discovery` ManifestInspector; `:browser` MediaClassifier | *implemented* (ManifestInspectionTest; MediaClassifierTest) |
| 2 Parse: variants (BANDWIDTH, RESOLUTION, FRAME-RATE, CODECS), renditions (audio, subtitles, CC, LANGUAGE), segments, init (`EXT-X-MAP`, Initialization), byte ranges, keys, live/VOD (`EXT-X-ENDLIST`, `EXT-X-PLAYLIST-TYPE`, `MPD@type`), DVR (`timeShiftBufferDepth`, PROGRAM-DATE-TIME), LL tags (`EXT-X-PART`, `PRELOAD-HINT`, `SERVER-CONTROL`), Content Steering | `:streams-core` HlsPlaylists / DashMpd | *implemented* (HlsParserTest: masterVariantsAndRenditions, mediaPlaylistMapRangesDiscontinuityGapEndlist, liveWithoutEndlistAndEventType, keysAndIv, variableSubstitution; DashParserTest: templates, timelines, SegmentList/Base, sidx, multi-period) |
| 3 Validate manifest consistency (§5.3) | Selection / validation findings | *implemented* (manifestValidationFindings) |
| 4 Classify protection (7 classes) before any media request | ProtectionClassifier | *implemented* (ProtectionTest: mpdContentProtectionParsedAndProbeRefusesBeforeAnyMedia, hlsSampleAesRefusedWithoutFetchingKey, initSegmentProtectionBoxes) |
| 5 Select quality (§5.4): automatic, highest, lowest, by resolution, by bitrate, audio track, subtitles | Selection | *implemented* (qualityModes, audioAndSubtitleSelection) |
| 6 Download segments: parallel under the per-host limit with separate connections (ADR-003), headers/cookies/referer of the manifest request, proxy route fail-closed, retry, missing-part policy | StreamDownloader | *implemented* (transientErrorsRetriedAndMissingPartFailsNotSkipped, pauseThenResumeFetchesOnlyMissingParts, resumeAfterCrashWithTornJournalAndDamagedLoosePart) |
| 7 Expired segment URLs (403/410) → re-read the manifest; never resume with an invalid URL (§9.3) | resolver | design (TC-01184) |
| 8 AES-128 clear-key segments: key only from the playlist's key URI in the same session, no DRM signal (B-0357 boundary; counsel FR-149) | StreamDownloader | *implemented* (clearKeyAes128DecryptsWithKeyFromPlaylistKeyUri) |
| 9 Merge / remux: TS segments joined in order and kept as TS without a muxer; fMP4 init + fragments; separate A/V muxed by Media3 (Muxer/Transformer) first, LGPL FFmpeg module for what Media3 cannot do (ADR-011) | finisher; `:streams` Media3 remux with platform fallback | TS join *implemented* (hlsTsSegmentsJoinedInOrderAndKeptAsTsWithoutAMuxer); Media3 path coded in `:streams`, no test read |
| 10 Subtitles: segmented WebVTT joined with X-TIMESTAMP-MAP; side file `name.lang.vtt` | finisher | *implemented* (hlsSubtitleSideFileJoined) |
| 11 Integrity: per-segment validation, final duration check, structure validation of the output | — | partial; proposed S-0128, TC-01186 |

## 3. Segment representations handled

Initialization segments, fMP4 (styp/moof/mdat), CMAF chunks, LL-HLS parts, MPEG-TS, byte-range segments (`EXT-X-BYTERANGE`, `SegmentBase@indexRange` + sidx), DASH `SegmentTemplate` ($Number$/$Time$), `SegmentList`, packed audio (ADTS/MP3/AC-3), WebVTT segments, TTML/WebVTT in fMP4 (`stpp`, `wvtt` — MP4RA), CEA-608/708 in SEI, Smooth fragments, HDS fragments, emsg/ID3, discontinuities, AES-128 and sample-encrypted segments — each with its handling rule in `MASTER_MEDIA_SEGMENT_REGISTRY.csv`. Never byte-join across a discontinuity with different codecs (`changingMapIsRefusedNotMisjoined`).

## 4. Output container by codec (Directive §5.5 last rule; D-105 (b))

| Codecs (from CODECS / sample entries) | Output | Why |
|---|---|---|
| H.264/HEVC/AV1/VVC/MPEG-4 + AAC/AC-3/E-AC-3/Opus/FLAC/ALAC/MP3 | MP4 | ISO BMFF carries them (MP4RA codes `avc1`, `hvc1`, `av01`, `vvc1`, `mp4a`, `ac-3`, `ec-3`, `Opus`, `fLaC`, `alac`) |
| VP8/VP9/AV1 + Opus/Vorbis | WebM | WebM profile of Matroska |
| AC-3/E-AC-3/DTS in TS-only form, or unknown audio | MPEG-TS or MKV | keep without transcoding |
| Mixed or unsupported combination | MKV | Matroska carries almost any CodecID (Media3 `MatroskaExtractor` V_/A_/S_ list, SRC-01004) |

*Implemented* as a rule in `:streams-core` (`outputContainerFollowsCodecs`, lists `MP4_VIDEO`, `MP4_AUDIO`, `WEBM_CODECS`, `TS_ONLY_AUDIO`). Transcoding happens only on explicit request and only where a decoder and encoder exist (Directive §10; codec registry `processing_rule`).

## 5. Media3 support facts used (EXO page, SRC-01008, class D Low)

DASH: FMP4, WebM, Matroska yes, MPEG-TS no; TTML, WebVTT, CEA-608/708; Widevine (cenc API 19+, cbcs API 25+), PlayReady SL2000 (Android TV), ClearKey (API 21+, cenc). HLS: MPEG-TS, FMP4/CMAF, ADTS, MP3; AES-128 yes, SAMPLE-AES no; LL-HLS (Apple) yes, community LL-HLS no; SCTE-35 no. SmoothStreaming: FMP4, TTML, PlayReady (TV). RTSP: H.264/AAC/AC-3, RTP over UDP unicast or interleaved TCP. These are playback facts; acquisition uses Media3 only for parsing and muxing (MAS §2 "why the core downloads segments itself").

## 6. Android constraints

Long live recordings hit the FGS 6 h / 24 h budget at target 35+ and UIDT "ran longer than necessary" stops (SA AD1, AD3; MAS LV-4); merge runs as `mediaProcessing` FGS in `:media` (ADR-005, SA §6); FFmpeg is an optional signed split APK with 16 KB-aligned libraries (AD10, ADR-011).

## 7. Open work (backlog)

S-0124…S-0128 (manifest analysis, validation, quality selection, output container, segment validation — code exists, database rows missing), S-0147 recording workflow, S-0135 subtitle tracks, S-0136 CEA-608/708, live recording tests TC-01174/TC-01176/TC-01177, device remux check S11, counsel on FR-149.
