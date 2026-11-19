# -*- coding: utf-8 -*-
"""Media containers, video codecs, audio codecs (D-105 registries 5, 6, 7).
Source keys used in cells:
  MP4RA = SRC-01003 (data/sample-entries.csv, verbatim, class A)
  M3X   = SRC-01004 (androidx/media MatroskaExtractor / MimeTypes / FileTypes / DefaultExtractorsFactory, verbatim, class C)
  AND   = SRC-01007 (Android 'Supported media formats' page, summarising fetch, class D Low)
  EXO   = SRC-01008 (Media3 ExoPlayer 'Supported formats' page, summarising fetch, class D Low)
  [K]   = model knowledge, not verified (class F)
"""

# Containers: name | format name in data_formats (exact) | Media3 extractor (M3X FileTypes) | Android MediaExtractor/MediaMuxer (AND) | typical codecs | remux targets without transcoding | note
CONTAINERS = r"""
ISO BMFF / MP4|MPEG-4 Part 14|Mp4Extractor + FragmentedMp4Extractor (FileTypes.MP4)|Extractor yes; MediaMuxer MP4 yes (AND)|H.264, HEVC, AV1, VP9, AAC, AC-3, E-AC-3, Opus, FLAC, ALAC|MKV, MOV, TS (codec permitting)|Base of CMAF, 3GP, M4A, F4V, HEIF, CR3 (ftyp brands)
Fragmented MP4 / CMAF|ISO BMFF media segment|FragmentedMp4Extractor (FileTypes.MP4)|Extractor yes (fMP4 via Media3); MediaMuxer fragmented output not stated (AND)|as MP4|MP4 (defragment), MKV|init segment + moof/mdat fragments; DASH, LL-HLS, Smooth
QuickTime MOV|QuickTime movie|Mp4Extractor (QuickTime brands)|Extractor via MP4 [K]|H.264, HEVC, ProRes, PCM, AAC|MP4 (codec permitting), MKV|ProRes and PCM need MKV/MOV, not MP4-safe on all players
3GPP / 3GPP2|3GPP|Mp4Extractor|Extractor yes; MediaMuxer 3GP yes (AND)|H.263, H.264, AMR-NB, AMR-WB, AAC|MP4|Mobile legacy
Matroska|Matroska video|MatroskaExtractor (FileTypes.MATROSKA)|Extractor yes (AND lists .mkv)|almost any (V_*, A_*, S_* CodecIDs M3X)|MP4 (codec permitting), WebM (VP8/VP9/AV1+Opus/Vorbis only)|Chapters, attachments, multiple subtitle tracks; preferred safe target when MP4 cannot hold the codecs
WebM|WebM|MatroskaExtractor|Extractor yes; MediaMuxer WebM yes (AND)|VP8, VP9, AV1, Opus, Vorbis; WebVTT|MKV, MP4 (VP9/AV1/Opus)|Restricted Matroska profile
MPEG-TS|MPEG transport stream|TsExtractor (FileTypes.TS)|Extractor yes, not seekable (AND)|H.264, HEVC, MPEG-2, AAC, AC-3, E-AC-3, MP3, DVB/Teletext subs|MP4, MKV|HLS legacy segments; live recording target that stays playable when cut
BDAV M2TS|BDAV MPEG-2 transport stream|TsExtractor (192-byte packets) [K]|via TS [K]|H.264, HEVC, AC-3, DTS, TrueHD, PGS|MKV|Blu-ray/AVCHD
MPEG-PS|MPEG program stream|PsExtractor (FileTypes.PS)|not listed (AND)|MPEG-1/2 video, MPEG audio, AC-3, LPCM|MKV, MP4 (codec permitting)|VOB is MPEG-PS + DVD navigation
Ogg|Ogg video|OggExtractor (FileTypes.OGG)|Extractor yes (Vorbis/Opus), MediaMuxer Ogg (Opus) (AND)|Vorbis, Opus, FLAC, Theora, Speex|MKV, WebM (Opus/Vorbis)|EXO: Ogg containing Vorbis, Opus and FLAC
AVI|Audio Video Interleave|AviExtractor (FileTypes.AVI)|not listed (AND)|MPEG-4 Part 2, H.264, MJPEG, MP3, PCM|MKV|Legacy; index (idx1) may be missing
FLV|Flash Video|FlvExtractor (FileTypes.FLV)|not listed (AND)|H.264, AAC, MP3, Sorenson H.263 (legacy)|MP4, MKV|EXO: not seekable
ASF / WMV|Advanced Systems Format|none in Media3 (M3X DefaultExtractorsFactory has no ASF extractor)|not listed (AND)|WMV/VC-1, WMA|MKV|Needs FFmpeg (LGPL build) for demux
MXF|Material Exchange Format|none in Media3|not listed (AND)|MPEG-2, AVC-Intra, DNxHD, JPEG 2000, PCM|MOV, MKV|Broadcast; needs FFmpeg or specialist library
WAV / RIFF|WAVE|WavExtractor (FileTypes.WAV)|Extractor yes (AND)|PCM, ADPCM, A-law, mu-law|FLAC (lossless transcode) or as-is|RF64 for >4 GiB
FLAC native|FLAC|FlacExtractor (FileTypes.FLAC)|Extractor yes (AND)|FLAC|MKV, MP4 (Android 10+ AND)|—
MP3 elementary|MPEG audio layer III|Mp3Extractor (FileTypes.MP3)|Extractor yes (AND)|MP3|MKV, MP4|EXO: CBR seeking only on some streams
ADTS AAC elementary|ADTS AAC|AdtsExtractor (FileTypes.ADTS)|Extractor yes, ADIF not supported (AND)|AAC|M4A/MP4|HLS packed audio
AC-3 / E-AC-3 elementary|Dolby Digital AC-3 elementary|Ac3Extractor (FileTypes.AC3)|not listed (AND)|AC-3, E-AC-3|MKV, MP4|—
AC-4 elementary|Dolby AC-4 elementary|Ac4Extractor (FileTypes.AC4)|not listed (AND)|AC-4|MP4|—
AMR|Adaptive Multi-Rate|AmrExtractor (FileTypes.AMR)|Extractor and MediaMuxer .amr (AND)|AMR-NB, AMR-WB|3GP|—
MIDI|Standard MIDI file|MIDI extension (FileTypes.MIDI)|Decoder yes (AND)|MIDI events (not audio samples)|n/a (rendering needs a synthesiser)|—
WebVTT file|WebVTT|WebVTT extractor (FileTypes.WEBVTT)|n/a|WebVTT cues|SRT (text conversion), MKV S_TEXT/WEBVTT|—
CAF|Core Audio Format|none in Media3|not listed (AND)|ALAC, AAC, PCM|M4A (ALAC/AAC)|Needs FFmpeg
AIFF|Audio Interchange File Format|none in Media3 [K]|not listed (AND)|PCM big-endian|WAV/FLAC|Needs FFmpeg
Monkey's Audio / WavPack / TTA / TAK|Monkey's Audio|none in Media3|not listed (AND)|APE, WavPack, TTA, TAK|FLAC (lossless transcode)|Needs FFmpeg (LGPL decoders)
IVF|IVF (VP8/VP9/AV1 frames)|none in Media3 [K]|not listed (AND)|VP8, VP9, AV1|WebM, MKV, MP4|Test-vector container
RealMedia|RealMedia|none in Media3|not listed (AND)|RealVideo, RealAudio, Cook|MKV|Legacy; FFmpeg
NUT / DV / GXF / NSV / WTV|DV video|none in Media3|not listed (AND)|DV, MPEG-2, various|MKV|Legacy/broadcast; FFmpeg
HEIF / AVIF image container|HEIF|HeifExtractor / AvifExtractor (FileTypes.HEIF / AVIF)|ImageDecoder HEIF 9+, AVIF 12+ (AND)|HEVC / AV1 stills|n/a|—
"""

# Video codecs: name | identifiers (MP4RA 4CC / RFC6381 prefix) | Matroska CodecID (M3X) | Media3 MIME (M3X) | Android decoder / encoder (AND) | spec | note
VIDEO_CODECS = r"""
H.264 / AVC|avc1, avc3 (MP4RA avc1)|V_MPEG4/ISO/AVC|video/avc|Decoder YES (Baseline/Main); encoder Android 3.0+ BP, 6.0+ MP|ITU-T H.264 / ISO/IEC 14496-10|DIR §3.3; Annex B in TS, AVCC in MP4
H.265 / HEVC|hvc1, hev1 (MP4RA)|V_MPEGH/ISO/HEVC|video/hevc|Decoder Android 5.0+; encoder not stated|ITU-T H.265 / ISO/IEC 23008-2|DIR §3.3; patent pools [K]
H.266 / VVC|vvc1, vvi1 (MP4RA)|— (none in M3X)|video/vvc|Not listed on AND page (no platform decoder stated)|ITU-T H.266 / ISO/IEC 23090-3|DIR §3.3; detection/remux only unless a decoder exists
AV1|av01 (MP4RA)|V_AV1|video/av01|Decoder Android 10+; encoder Android 14+ (mandatory from 14)|AOMedia AV1|DIR §3.3; Media3 AV1 extension (EXO)
VP8|vp08 (MP4RA)|V_VP8|video/x-vnd.on2.vp8|Decoder 2.3.3+; encoder 4.3+|RFC 6386|DIR §3.3
VP9|vp09 (MP4RA)|V_VP9|video/x-vnd.on2.vp9|Decoder 4.4+|VP9 bitstream spec (WebM project)|DIR §3.3; Media3 VP9 extension (EXO)
MPEG-1 video|mp1v / (MPEG-PS sequence 00 00 01 B3)|V_MPEG1 [K]|video/mpeg|Not listed on AND page|ISO/IEC 11172-2|DIR §3.3
MPEG-2 video|mp2v / (MPEG-2 in TS stream_type 0x02)|V_MPEG2|video/mpeg2|Not listed on AND page (device-dependent)|ITU-T H.262 / ISO/IEC 13818-2|DIR §3.3
MPEG-4 Part 2 (Visual)|mp4v (MP4RA)|V_MPEG4/ISO/SP, /ASP, /AP|video/mp4v-es|Decoder YES (SP); encoder not stated|ISO/IEC 14496-2|DIR §3.3; DivX/Xvid are profiles of it
H.263|s263 (MP4RA)|— |video/3gpp|Decoder and encoder YES (optional from 7.0)|ITU-T H.263|Addition (§17)
VC-1 / WMV9|vc-1 [K]|V_MS/VFW/FOURCC (WVC1)|video/wvc1|Not listed on AND page|SMPTE 421M|DIR §3.3
Theora|— (Ogg)|V_THEORA|video/x-theora [K]|Not listed on AND page|Xiph Theora spec|DIR §3.3
Apple ProRes|apcn, apch, apcs, apco, ap4h, ap4x [K]|V_PRORES [K]|—|Not listed on AND page|SMPTE RDD 36|DIR §3.3 (professional)
Avid DNxHD|AVdn [K]|—|—|Not listed|SMPTE VC-3 (ST 2019-1)|DIR §3.3
Avid DNxHR|AVdh [K]|—|—|Not listed|SMPTE VC-3 extension|DIR §3.3
Motion JPEG|mjpa/mjpb/jpeg (QuickTime) [K]; MP4RA mjpg (image sequences)|V_MJPEG [K]|video/mjpeg|Not listed (JPEG still decoder exists)|ISO/IEC 10918 frames|DIR §3.3
FFV1|FFV1 (fourcc) [K]|V_FFV1 [K]|—|Not listed|RFC 9043|DIR §3.3; preservation (§3.18)
HuffYUV|HFYU (fourcc) [K]|—|—|Not listed|HuffYUV (Ben Rudiak-Gould)|DIR §3.3
CineForm|CFHD (fourcc) [K]|—|—|Not listed|SMPTE ST 2073 (VC-5)|DIR §3.3
JPEG 2000 (motion)|mjp2, j2ki (MP4RA)|V_MJPEG2000 [K]|—|Not listed|ISO/IEC 15444|DIR §3.3; DCP cinema, MXF
APV (Advanced Professional Video)|apv1 [K]|—|video/apv|Decoder and encoder Android 16+ (mandatory from 16) (AND)|Samsung APV (IETF draft) [K]|Addition (§17): new codec found on the AND page
MV-HEVC (multiview, spatial video)|hvc1 + lhvC config [K]|—|video/mv-hevc|Not listed|ITU-T H.265 Annex G|Addition (§17)
Dolby Vision (signalling over HEVC/AVC/AV1)|dvh1, dvhe (MP4RA), dva1, dvav, dav1|— (BlockAdditionMapping) [K]|video/dolby-vision|Display-dependent; EXO: extracts Dolby Vision in MP4|Dolby Vision bitstream spec|Addition (§17, sponsor brief: Dolby Vision signalling)
HDR10 / HDR10+ (metadata signalling)|SEI / ST 2094-40 in HEVC, AV1 metadata OBU [K]|BlockAdditional (HDR10+ in Matroska) [K]|—|Display-dependent; EXO: HDR10+ in Matroska/WebM|SMPTE ST 2086, ST 2094-40|Addition (§17, sponsor brief: HDR10+ signalling)
EVC (Essential Video Coding)|evc1 (MP4RA)|—|—|Not listed|ISO/IEC 23094-1|Addition (§17)
AVS3|avs3 (MP4RA)|—|—|Not listed|AVS3 (China)|Addition (§17)
LCEVC (enhancement layer)|lvc1 [K]|—|—|Not listed|ISO/IEC 23094-2|Addition (§17)
Sorenson Spark / On2 VP6 (Flash legacy)|FLV codec id 2 / 4 [K]|—|—|Not listed|proprietary|Addition (§17) legacy FLV
RealVideo|RV40 etc. [K]|V_REAL/RV40 [K]|—|Not listed|proprietary|Addition (§17) legacy
"""

# Audio codecs: name | identifiers (MP4RA / RFC6381) | Matroska CodecID (M3X) | Media3 MIME (M3X) | Android decoder/encoder (AND) / Media3 FFmpeg ext (EXO) | spec | note
AUDIO_CODECS = r"""
AAC-LC|mp4a.40.2 (MP4RA mp4a)|A_AAC|audio/mp4a-latm|Decoder and encoder YES (AND); FFmpeg ext aac (EXO)|ISO/IEC 14496-3|DIR §3.4
HE-AAC v1 (AAC+)|mp4a.40.5|A_AAC|audio/mp4a-latm|Decoder YES; encoder 4.1+ (AND)|ISO/IEC 14496-3 SBR|DIR §3.4
HE-AAC v2|mp4a.40.29|A_AAC|audio/mp4a-latm|Decoder YES (AND)|ISO/IEC 14496-3 PS|DIR §3.4
xHE-AAC (USAC)|mp4a.40.42|A_AAC|audio/mp4a-latm|Decoder Android 9+ (AND)|ISO/IEC 23003-3|Addition (§17)
AAC-ELD|mp4a.40.39|A_AAC|audio/mp4a-latm|Decoder and encoder 4.1+ (AND)|ISO/IEC 14496-3|Addition (§17)
MP3 (MPEG-1/2 Layer III)|mp4a.6B / mp4a.40.34; .mp3|A_MPEG/L3|audio/mpeg|Decoder YES (AND); FFmpeg ext mp3 (EXO)|ISO/IEC 11172-3 / 13818-3|DIR §3.4
MP2 (Layer II)|mp4a.69 [K]|A_MPEG/L2|audio/mpeg-L2|Not listed (AND); FFmpeg ext mp3 decoder covers MP1/MP2 (EXO)|ISO/IEC 11172-3|Addition (§17)
Opus|Opus (MP4RA)|A_OPUS|audio/opus|Decoder 5.0+; encoder 10+ (AND); FFmpeg ext opus (EXO)|RFC 6716|DIR §3.4
Vorbis|— (Ogg/WebM)|A_VORBIS|audio/vorbis|Decoder YES (AND); FFmpeg ext vorbis (EXO)|Xiph Vorbis I|DIR §3.4
FLAC|fLaC (MP4RA)|A_FLAC|audio/flac|Decoder 3.1+; encoder 4.1+ (AND); FFmpeg ext flac (EXO)|RFC 9639 [K]|DIR §3.4
ALAC|alac (MP4RA)|A_ALAC|audio/alac|Not listed (AND); FFmpeg ext alac (EXO)|Apple ALAC (open source)|DIR §3.4
PCM (linear)|lpcm, sowt, twos, ipcm, fpcm [K]|A_PCM/INT/LIT, A_PCM/INT/BIG, A_PCM/FLOAT/IEEE|audio/raw|Decoder YES (WAVE) (AND)|—|DIR §3.4
G.711 A-law / mu-law|alaw, ulaw [K]|A_MS/ACM|audio/g711-alaw, audio/g711-mlaw|FFmpeg ext pcm_alaw / pcm_mulaw (EXO)|ITU-T G.711|Addition (§17)
AC-3 (Dolby Digital)|ac-3 (MP4RA)|A_AC3|audio/ac3|Not listed (AND; device passthrough varies); FFmpeg ext ac3 (EXO)|ETSI TS 102 366|DIR §3.4
E-AC-3 (Dolby Digital Plus)|ec-3 (MP4RA); ec+3 = JOC/Atmos (M3X CODEC_E_AC3_JOC)|A_EAC3|audio/eac3, audio/eac3-joc|FFmpeg ext eac3 (EXO)|ETSI TS 102 366 Annex E|DIR §3.4
AC-4|ac-4 (MP4RA)|—|audio/ac4|Not listed (AND)|ETSI TS 103 190|Addition (§17)
Dolby TrueHD|mlpa [K]|A_TRUEHD|audio/true-hd|FFmpeg ext mlp/truehd (EXO)|Dolby MLP|DIR §3.4
DTS (Coherent Acoustics)|dtsc (MP4RA)|A_DTS|audio/vnd.dts|FFmpeg ext dca (EXO)|ETSI TS 102 114|DIR §3.4
DTS-HD (MA / HRA / Express)|dtsh, dtsl, dtse [K]|A_DTS/LOSSLESS, A_DTS/EXPRESS|audio/vnd.dts.hd|FFmpeg ext dca (EXO)|ETSI TS 102 114|DIR §3.4
DTS:X / DTS-UHD|dtsx (MP4RA 'DTS-UHD profile 2')|—|audio/vnd.dts.uhd;profile=p2|Not listed|ETSI TS 103 491|Addition (§17)
AMR-NB|samr (MP4RA)|—|audio/3gpp|Decoder and encoder YES (AND); FFmpeg ext amrnb (EXO)|3GPP TS 26.071|DIR §3.4
AMR-WB|sawb (MP4RA)|—|audio/amr-wb|Decoder and encoder YES (AND); FFmpeg ext amrwb (EXO)|3GPP TS 26.171|DIR §3.4
AMR-WB+|sawp [K]|—|—|Not listed|3GPP TS 26.290|Addition (§17)
WMA (v1/v2/Pro/Lossless)|— (ASF)|A_MS/ACM|—|Not listed (AND)|Microsoft proprietary|DIR §3.4; FFmpeg has decoders [K]
ATRAC / ATRAC3 / ATRAC9|— (OMA, RealMedia, game containers)|A_REAL/ATRC [K]|—|Not listed|Sony proprietary|DIR §3.4
aptX / aptX HD|— (Bluetooth A2DP codec, not a file codec)|—|—|Bluetooth stack (device-dependent) [K]|Qualcomm proprietary|DIR §3.4 — transport codec, never in downloaded files: record and mark N/A for acquisition
LDAC|— (Bluetooth A2DP codec)|—|—|AOSP Bluetooth LDAC encoder since Android 8 [K]|Sony|DIR §3.4 — transport codec, N/A for acquisition
LC3 / LC3plus|lc3 [K]|—|—|Bluetooth LE Audio (Android 13+) [K]|ETSI TS 103 634 / Bluetooth SIG|Addition (§17, sponsor brief: LC3)
MPEG-H 3D Audio|mha1, mhm1 (MP4RA mha1)|—|audio/mha1, audio/mhm1|Media3 MPEG-H extension (EXO)|ISO/IEC 23008-3|Addition (§17, sponsor brief: MPEG-H)
IAMF|iamf (MP4RA)|—|audio/iamf|Media3 IAMF extension (EXO)|AOMedia IAMF|Addition (§17)
Speex|— (Ogg)|—|—|Not listed|Xiph Speex|Addition (§3.2 .spx)
Musepack|— (MPC)|—|—|Not listed|Musepack SV7/SV8|Addition (§3.2 .mpc)
GSM 06.10|— (WAV/MS-GSM)|—|audio/gsm|Not listed|ETSI GSM 06.10|Addition (§17)
Cook / RealAudio|cook [K]|A_REAL/COOK [K]|—|Not listed|Real proprietary|Addition (§17) legacy
DSD (1-bit)|— (DSF/DFF)|—|audio/dsd|Not listed|Sony/Philips SACD|Addition (§3.2 dsf/dff)
"""

def table(raw, n):
    out = []
    for line in raw.strip().splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        p = [x.strip() for x in line.split('|')]
        if len(p) != n:
            raise ValueError(line)
        out.append(p)
    return out

if __name__ == '__main__':
    print(len(table(CONTAINERS, 7)), len(table(VIDEO_CODECS, 7)), len(table(AUDIO_CODECS, 7)))
