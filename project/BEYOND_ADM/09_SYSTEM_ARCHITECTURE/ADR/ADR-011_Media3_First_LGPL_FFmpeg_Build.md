# ADR-011 — Media processing: Media3 first; own LGPL-only FFmpeg build as an optional module

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, pending S11; codec patents for counsel
Inputs: BP §3.11, §4, §6 S11; T6 line 20; T7 §5.1, §5.3 item 7; BC V48, V52, C8, M18; BB-L §5. Limits: Media3 licence is Apache-2.0 per Board B's table but Board C could not fetch it (V49); FFmpegKitNext licence UNKNOWN; no build attempted.

**ملخص عربي.** لدمج الصوت والفيديو نستخدم Media3 أولاً (Apache-2.0، يستعمل codecs العتاد). لما لا يغطيه Media3 نبني FFmpeg بأنفسنا بترخيص LGPL فقط، بربط ديناميكي، بلا x264 و x265، ومحاذى لصفحات 16 KB، كموديول اختياري يعمل في عملية `:media`. لا نعتمد على ffmpeg-kit المتقاعد. براءات الـ codecs سؤال للمحامي.

## Context

- ffmpeg-kit retired: binaries pulled April 2025, repo archived July 2026; FFmpegKitNext is source-only (T6 line 20).
- FFmpeg is LGPL-2.1-or-later by default, GPL when GPL parts are enabled; closed use needs dynamic linking, relinkability, notices, distributing exact source and configure line, no `--enable-nonfree`, no reverse-engineering ban in the EULA; patent warning (BC V48, C8, M18).
- youtubedl-android's FFmpeg is a GPL-3.0 build with x264 and x265 (BB-L): usable only inside the GPL pack.
- Media3 covers HLS/DASH parsing, MP4 muxing and transcoding with platform codecs; no broad format conversion (T7 §5.2).

## Options

| Option | For | Against |
|---|---|---|
| **A. Media3 for mux/HLS/DASH; own LGPL FFmpeg as optional module** | Permissive default path; FFmpeg only when needed; we own the build script (durable) | Build maintenance; LGPL duties; 16 KB alignment |
| B. Community FFmpegKit fork | Fast start | Maintenance uneven (T7 §5.1); licence of some forks LGPL-3.0 or GPL |
| C. Use the pack's GPL FFmpeg for all muxing | No FFmpeg in core | Core feature depends on optional GPL pack; IPC file hand-off |
| D. Media3 only | Smallest, simplest | No remux to MKV, no broad conversion |

## Decision

Option A. Pipeline order for "merge audio and video" and "HLS/DASH to file": Media3 Muxer/Transformer first. FFmpeg module (optional, downloaded or installed on demand as a signed split APK or companion; never loaded as an unsigned `.so`, R1) for remux and conversions Media3 cannot do. Build: LGPL only, no `--enable-gpl`, no `--enable-nonfree`, dynamic linking, NDK r28+, 16 KB aligned, configure line and source published. Runs in `:media` under `mediaProcessing` FGS on Android 15+ (ADR-005). The user may route a mux to the pack's FFmpeg explicitly (System_Architecture §8.4 step 8).

## Consequences

- Licence notices, about-box credit and source offer for FFmpeg ship with the module.
- Codec selection excludes GPL encoders; H.264/HEVC encoding uses hardware codecs through Media3.

## Risks

| Risk | Mitigation |
|---|---|
| Codec patent claims on commercial distribution | Counsel (BC M18); prefer hardware codecs |
| Own build breaks with NDK updates | Pinned toolchain; CI build |
| **Library unavailable** (RT-OBJ-014): the own LGPL FFmpeg build cannot be produced or maintained (ffmpeg-kit retired; standing maintenance load) | Media3 only: HLS/DASH merge to MP4 with platform muxers; remux to MKV/WebM, TS→MP4 conversion beyond Media3 and audio extraction to other formats are deferred and shown as "not available in this build". S11 gates the R1b freeze |
| Media3 output in cache needs export (BP §4) | Pipeline step writes through `StorageBackend` |

## Evidence

T6 line 20; T7 §5.1, §5.2, §5.3 item 7; BC V48, V52, C8, M18; BB-L §5 (FFmpeg upstream LGPL-2.1-or-later; ffmpeg-kit "do not adopt"; youtubedl-android FFmpeg GPL).

## Revisit when

S11 result (pass: HLS→MP4 and DASH→MP4/MKV for ten samples; alignment check; documented configure line).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| RT-OBJ-014 | "Library unavailable" fallback row; S11 gates R1b | Red_Team_Report |
| D-078 | "pending sponsor review" on D-075 replaced | D-078 |
