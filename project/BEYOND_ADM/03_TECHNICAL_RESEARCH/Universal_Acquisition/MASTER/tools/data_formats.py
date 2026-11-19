# -*- coding: utf-8 -*-
"""Curated format list for MASTER_FORMAT_REGISTRY (D-105).
One line per format:  name | category | subcategory | extensions | MIME types | fallback signature | note
- MIME and signature values are first taken from Apache Tika (SRC-01001) and mime-db (SRC-01002) by the builder;
  the fallback signature is used only where Tika has no magic rule and is then evidence class F (model knowledge [K]).
- 'DIR' in the note marks an item named in the Directive lists (§3.x); others are additions under §17-§18.
"""
RAW = r"""
# ---------------- 3.1 Video containers ----------------
MPEG-4 Part 14|VC|ISO BMFF|mp4 mp4v mpg4|video/mp4|ftyp box at offset 4|DIR §3.1
MPEG-4 video (Apple M4V)|VC|ISO BMFF|m4v|video/x-m4v|ftypM4V at offset 4|DIR §3.1/§3.6 (also used for DASH video segments)
Matroska video|VC|Matroska/EBML|mkv|video/x-matroska|1A 45 DF A3 EBML + DocType matroska|DIR §3.1
Matroska audio|VC|Matroska/EBML|mka|audio/x-matroska|1A 45 DF A3 EBML|Addition (§17): Matroska audio-only
Matroska 3D video|VC|Matroska/EBML|mk3d|video/x-matroska-3d|1A 45 DF A3|Addition (§17)
WebM|VC|Matroska/EBML|webm weba|video/webm,audio/webm|1A 45 DF A3 + DocType webm|DIR §3.1
Audio Video Interleave|VC|RIFF|avi|video/x-msvideo|RIFF....AVI |DIR §3.1
QuickTime movie|VC|ISO BMFF (QuickTime)|mov qt|video/quicktime|ftypqt / moov / mdat at offset 4|DIR §3.1
Windows Media Video (ASF)|VC|ASF|wmv|video/x-ms-wmv|30 26 B2 75 8E 66 CF 11 (ASF header GUID)|DIR §3.1
Advanced Systems Format|VC|ASF|asf|video/x-ms-asf|30 26 B2 75 8E 66 CF 11|DIR §3.1
Flash Video|VC|FLV|flv|video/x-flv|FLV 01|DIR §3.1 (also HTTP-FLV live)
F4V (Flash MP4)|VC|ISO BMFF|f4v|video/x-f4v|ftypf4v at offset 4|DIR §3.1
MPEG program stream|VC|MPEG-PS|mpeg mpg mpe m1v m2v|video/mpeg|00 00 01 BA (pack) or 00 00 01 B3 (sequence)|DIR §3.1 (m1v/m2v are elementary streams)
DVD Video Object|VC|MPEG-PS|vob|video/dvd|00 00 01 BA|DIR §3.1; often CSS-scrambled on retail discs (see DRM registry)
MPEG transport stream|VC|MPEG-TS|ts m2t|video/mp2t|47 every 188 bytes|DIR §3.1/§3.6; .ts collides with TypeScript source
BDAV MPEG-2 transport stream|VC|MPEG-TS (192-byte)|mts m2ts|video/mp2t|47 at offset 4 every 192 bytes|DIR §3.1 (AVCHD / Blu-ray)
3GPP|VC|ISO BMFF|3gp|video/3gpp|ftyp3gp at offset 4|DIR §3.1
3GPP2|VC|ISO BMFF|3g2|video/3gpp2|ftyp3g2 at offset 4|DIR §3.1
Ogg video|VC|Ogg|ogv|video/ogg|OggS|DIR §3.1
Ogg media (OGM)|VC|Ogg|ogm|video/x-ogm|OggS + 01 video header|DIR §3.1
Material Exchange Format|VC|MXF|mxf|application/mxf|06 0E 2B 34 02 05 01 01 (KLV partition key)|DIR §3.1 (broadcast)
General eXchange Format|VC|GXF|gxf|application/gxf|00 00 00 00 01 BC (packet leader) [K]|DIR §3.1 (SMPTE 360M)
DV video|VC|DV|dv dif|video/x-dv|1F 07 00 3F (DIF header) [K]|DIR §3.1
JVC/Panasonic MOD (camcorder)|VC|MPEG-PS|mod|video/mpeg|00 00 01 BA|DIR §3.1; .mod collides with tracker-music MOD
JVC TOD (camcorder)|VC|MPEG-TS|tod|video/mp2t|47 every 192 bytes [K]|DIR §3.1
Nullsoft Streaming Video|VC|NSV|nsv|video/x-nsv|NSVf or NSVs [K]|DIR §3.1 (legacy)
Windows Recorded TV Show|VC|ASF-like|wtv|video/x-wtv|B7 D8 00 20 37 49 DA 11 (WTV GUID) [K]|DIR §3.1
DVR-MS (Media Center)|VC|ASF|dvr-ms|video/x-ms-dvr|30 26 B2 75 8E 66 CF 11|DIR §3.1
Enhanced VOB (HD DVD)|VC|MPEG-PS|evo|video/x-evo|00 00 01 BA [K]|DIR §3.1 (legacy)
Raw YUV video|VC|Raw frames|yuv|video/x-raw-yuv|none (headerless; size heuristics only)|DIR §3.1; cannot be identified by signature
Y4M (YUV4MPEG2)|VC|Raw frames|y4m|video/x-yuv4mpeg|YUV4MPEG2 |Addition (§17): headered raw YUV
IVF (VP8/VP9/AV1 frames)|VC|IVF|ivf|video/x-ivf|DKIF|DIR §3.1/§3.6
RealMedia|VC|RealMedia|rm rmvb|application/vnd.rn-realmedia|.RMF|DIR §3.2 (rm) legacy
Bink video|VC|Bink|bik bk2|video/vnd.radgametools.bink|BIK or KB2 [K]|Addition (§17): game video
Smacker video|VC|Smacker|smk|video/vnd.radgametools.smacker|SMK2 or SMK4 [K]|Addition (§17): game video
HEIF image sequence|VC|ISO BMFF|heics heifs|image/heic-sequence,image/heif-sequence|ftypmsf1 / hevc at 4|Addition (§17)
AVIF image sequence|VC|ISO BMFF|avifs|image/avif-sequence|ftypavis at 4|Addition (§17)
Motion JPEG 2000|VC|ISO BMFF|mj2 mjp2|video/mj2|00 00 00 0C 6A 50 20 20 then ftypmjp2|Addition (§17)
Animated PNG|VC|PNG|apng|image/apng|89 50 4E 47 + acTL chunk|Addition (§17)
SWF (Flash)|VC|SWF|swf|application/x-shockwave-flash|FWS / CWS / ZWS|Addition (§17): legacy embedded media, detection only
# ---------------- 3.2 Audio formats ----------------
MPEG audio layer III|AF|MPEG audio|mp3|audio/mpeg|ID3 or FF Fx frame sync|DIR §3.2
MPEG-4 audio (M4A)|AF|ISO BMFF|m4a|audio/mp4|ftypM4A at offset 4|DIR §3.2/§3.6
MPEG-4 audio book|AF|ISO BMFF|m4b|audio/mp4|ftypM4B at 4|Addition (§17)
Audible AAX (protected audiobook)|AF|ISO BMFF|aax aa|audio/vnd.audible.aax|ftypaax at 4 [K]|Addition (§17): DRM-protected (see DRM registry)
ADTS AAC|AF|ADTS|aac adts|audio/aac,audio/x-aac|FF F1 / FF F9 sync|DIR §3.2/§3.6
FLAC|AF|FLAC|flac|audio/flac,audio/x-flac|fLaC|DIR §3.2
WAVE|AF|RIFF|wav wave|audio/wav,audio/vnd.wave,audio/x-wav|RIFF....WAVE|DIR §3.2
Broadcast WAVE / RF64|AF|RIFF|bwf rf64|audio/vnd.wave|RF64 or RIFF + bext chunk [K]|Addition (§17)
Windows Media Audio|AF|ASF|wma|audio/x-ms-wma|30 26 B2 75 8E 66 CF 11|DIR §3.2
Ogg Vorbis|AF|Ogg|ogg|audio/ogg,audio/vorbis|OggS + 01vorbis|DIR §3.2
Ogg Opus|AF|Ogg|opus|audio/ogg; codecs=opus,audio/opus|OggS + OpusHead|DIR §3.2
Ogg audio (generic)|AF|Ogg|oga|audio/ogg|OggS|DIR §3.2
Speex|AF|Ogg|spx|audio/speex,audio/ogg|OggS + Speex   |DIR §3.2
Dolby Digital AC-3 elementary|AF|Elementary|ac3|audio/ac3|0B 77|DIR §3.2/§3.6
Dolby Digital Plus E-AC-3 elementary|AF|Elementary|eac3 ec3|audio/eac3|0B 77 (bsid 16)|DIR §3.2
Dolby AC-4 elementary|AF|Elementary|ac4|audio/ac4|AC 40 / AC 41 sync [K]|Addition (§17)
Dolby TrueHD / MLP|AF|Elementary|thd mlp|audio/vnd.dolby.mlp|F8 72 6F BA (major sync) [K]|Addition (§17)
DTS elementary|AF|Elementary|dts|audio/vnd.dts|7F FE 80 01|DIR §3.2
DTS-HD elementary|AF|Elementary|dtshd|audio/vnd.dts.hd|DTSHDHDR (container) [K]|DIR §3.2
Audio Interchange File Format|AF|IFF|aiff aif aifc|audio/x-aiff,audio/aiff|FORM....AIFF / AIFC|DIR §3.2
Apple Lossless (ALAC in MP4/CAF)|AF|ISO BMFF|alac|audio/mp4|ftyp + alac sample entry (MP4RA)|DIR §3.2; .alac is rare, ALAC normally in .m4a
Monkey's Audio|AF|APE|ape|audio/x-ape,audio/ape|MAC |DIR §3.2
WavPack|AF|WavPack|wv wvc|audio/x-wavpack|wvpk [K]|DIR §3.2
True Audio|AF|TTA|tta|audio/x-tta|TTA1 [K]|DIR §3.2
Tom's lossless Audio Kompressor|AF|TAK|tak|audio/x-tak|tBaK [K]|DIR §3.2
Adaptive Multi-Rate|AF|AMR|amr awb|audio/amr,audio/amr-wb|#!AMR or #!AMR-WB|DIR §3.2
Sun/NeXT audio|AF|AU|au snd|audio/basic|.snd (2E 73 6E 64)|DIR §3.2
Core Audio Format|AF|CAF|caf|audio/x-caf|caff|DIR §3.2
Standard MIDI file|AF|MIDI|mid midi kar|audio/midi,audio/x-midi|MThd|DIR §3.2
RealAudio|AF|RealMedia|ra|audio/x-pn-realaudio|.ra FD or .RMF|DIR §3.2
Creative Voice|AF|VOC|voc|audio/x-voc|Creative Voice File [K]|DIR §3.2
Musepack|AF|Musepack|mpc mp+|audio/x-musepack|MPCK or MP+ [K]|DIR §3.2
DSD Stream File|AF|DSD|dsf|audio/x-dsf|DSD  [K]|DIR §3.2
DSD Interchange File Format|AF|DSD|dff|audio/x-dff|FRM8 ... DSD  [K]|DIR §3.2
Tracker module (MOD/XM/S3M/IT)|AF|Tracker|mod xm s3m it|audio/x-mod,audio/x-xm,audio/x-s3m,audio/x-it|M.K. at 1080 (MOD) / Extended Module: (XM) / SCRM at 44 (S3M) / IMPM (IT)|Addition (§17); .mod collides with camcorder MOD
MPEG-H 3D Audio stream|AF|MHAS|mhas mpegh|audio/mhas|C0 01 A5 (MHAS sync) [K]|Addition (§17, sponsor brief: MPEG-H)
LC3 / LC3plus audio|AF|Raw/BT LE Audio|lc3|audio/lc3|1C CC (LC3 file header, ETSI test tool) [K]|Addition (§17, sponsor brief: LC3)
IAMF immersive audio|AF|IAMF|iamf|audio/iamf|ftypiamf or IA sequence header [K]|Addition (§17): AOM IAMF (MP4RA 'iamf')
Opus raw/WebM|AF|WebM|weba|audio/webm|1A 45 DF A3|Addition: WebM audio
Shorten|AF|Shorten|shn|audio/x-shorten|ajkg [K]|Addition (§17) legacy lossless
OptimFROG|AF|OptimFROG|ofr|audio/x-optimfrog|OFR  [K]|Addition (§17)
ATRAC (OMA/AA3)|AF|OMA|oma aa3 at3|audio/x-oma|ea3 03 [K]|Addition: container of ATRAC codec (§3.4)
# ---------------- 3.5 Playlists and manifests (also file formats) ----------------
M3U playlist|MAN|Playlist|m3u|audio/x-mpegurl,audio/mpegurl|#EXTM3U (optional)|DIR §3.5
M3U8 / HLS playlist|MAN|HLS|m3u8|application/vnd.apple.mpegurl,application/x-mpegurl|#EXTM3U + #EXT-X-|DIR §3.5
DASH MPD|MAN|DASH|mpd|application/dash+xml|<MPD (XML)|DIR §3.5
DASH MPD Patch|MAN|DASH|mpp|application/dash-patch+xml|<Patch (XML)|Addition (§17, sponsor brief: DASH patches)
Smooth Streaming server manifest|MAN|Smooth|ism|application/vnd.ms-sstr+xml|<smil (XML) [K]|DIR §3.5
Smooth Streaming client manifest|MAN|Smooth|ismc|application/vnd.ms-sstr+xml|<SmoothStreamingMedia (XML)|DIR §3.5
Advanced Stream Redirector|MAN|Windows Media|asx|video/x-ms-asf|<ASX (XML)|DIR §3.5
Windows Media audio redirector|MAN|Windows Media|wax|audio/x-ms-wax|<ASX|DIR §3.5
Windows Media video redirector|MAN|Windows Media|wvx|video/x-ms-wvx|<ASX|DIR §3.5
Windows Media Player playlist|MAN|Windows Media|wpl|application/vnd.ms-wpl|<?wpl|Addition (§17)
PLS playlist|MAN|Playlist|pls|audio/x-scpls|[playlist]|DIR §3.5
XSPF playlist|MAN|Playlist|xspf|application/xspf+xml|<playlist xmlns="http://xspf.org/ns/0/"|DIR §3.5
JSPF playlist|MAN|Playlist|jspf|application/json|{"playlist" [K]|Addition (§17): JSON XSPF
SMIL presentation|MAN|SMIL|smil smi|application/smil+xml|<smil|DIR §3.5; .smi collides with SAMI subtitles
RealAudio metadata|MAN|RealMedia|ram|audio/x-pn-realaudio|text URL list (rtsp:// / pnm://)|DIR §3.5
RealPlayer plug-in metadata|MAN|RealMedia|rpm|audio/x-pn-realaudio-plugin|text URL list [K]|DIR §3.5; .rpm collides with RPM packages
QuickTime link (QTL)|MAN|QuickTime|qtl|application/x-quicktimeplayer|<?quicktime type="application/x-quicktime-media-link" [K]|DIR §3.5
Adobe HDS manifest (F4M)|MAN|HDS|f4m|application/f4m+xml|<manifest xmlns="http://ns.adobe.com/f4m/|DIR §3.5
HLS Content Steering manifest|MAN|HLS|json|application/json|{"VERSION":1,"TTL" [K]|Addition (§17, sponsor brief: HLS Content Steering)
CUE sheet|MAN|Disc layout|cue|application/x-cue|FILE "..." / TRACK nn|DIR §3.14 (cue) — also a track manifest
Session Description Protocol|MAN|RTSP/SDP|sdp|application/sdp|v=0|Addition (§17): RTSP/RTP/WebRTC session description
Kodi STRM link|MAN|Link file|strm|text/plain|single URL line [K]|Addition (§17)
Metalink 4|MAN|Download metadata|meta4|application/metalink4+xml|<metalink xmlns="urn:ietf:params:xml:ns:metalink"|Addition (§4.4 Metalink)
Metalink 3|MAN|Download metadata|metalink|application/metalink+xml|<metalink version="3.0"|Addition (§4.4 Metalink)
NZB file|MAN|Usenet|nzb|application/x-nzb|<nzb xmlns|DIR §4.4 (NZB)
BitTorrent metainfo|MAN|BitTorrent|torrent|application/x-bittorrent|d8:announce or d4:info (bencode)|DIR §8.1 (.torrent)
ed2k collection|MAN|eDonkey|emulecollection|application/x-emule-collection|ed2k:// lines or binary header [K]|Addition (§4.3 eD2k)
Internet shortcut|MAN|Link file|url webloc desktop|application/x-mswinurl|[InternetShortcut] / plist / [Desktop Entry]|Addition (§17): link files arriving as downloads
# ---------------- 3.6 Segments / elementary streams (formats) ----------------
ISO BMFF media segment|SEG|fMP4|m4s|video/iso.segment|styp or moof box|DIR §3.6
CMAF video track file/segment|SEG|CMAF|cmfv|video/mp4|ftypcmfc / styp cmfs [K]|DIR §3.6
CMAF audio track file/segment|SEG|CMAF|cmfa|audio/mp4|ftypcmfc [K]|DIR §3.6
CMAF text track|SEG|CMAF|cmft|application/mp4|ftypcmfc [K]|Addition (§17)
CMAF metadata track|SEG|CMAF|cmfm|application/mp4|ftypcmfc [K]|Addition (§17)
Fragment (generic MP4 fragment)|SEG|fMP4|m4f|video/mp4|moof box [K]|DIR §3.6
H.264 Annex B elementary stream|SEG|Elementary|264 h264 avc 26l|video/h264|00 00 00 01 / 00 00 01 start codes|DIR §3.6
H.265 Annex B elementary stream|SEG|Elementary|265 h265 hevc|video/h265|00 00 00 01 + HEVC NAL types|DIR §3.6
H.266 Annex B elementary stream|SEG|Elementary|vvc 266 h266|video/h266|00 00 00 01 + VVC NAL types [K]|DIR §3.6
AV1 low-overhead bitstream|SEG|Elementary|obu|video/av1|OBU_TEMPORAL_DELIMITER 0x12 0x00 [K]|DIR §3.6
MPEG-4 Visual elementary|SEG|Elementary|m4ve cmp|video/mp4v-es|00 00 01 B0 / 00 00 01 20 [K]|DIR §3.6 (mp4v listed; .mp4v is also used for MP4 files, see FMT MP4)
Adobe HDS fragment (F4F)|SEG|HDS|f4f|video/f4f|abst/afra/moof boxes [K]|Addition (§17): HDS SegN-FragM
WebVTT segment|SEG|Text|webvtt|text/vtt|WEBVTT|Addition (§17): segmented WebVTT in HLS
# ---------------- 3.7 Subtitles and captions ----------------
SubRip|SUB|Text|srt|application/x-subrip,text/srt|digits + "-->" timing line [K]|DIR §3.7
WebVTT|SUB|Text|vtt|text/vtt|WEBVTT|DIR §3.7
Advanced SubStation Alpha|SUB|Text|ass|text/x-ssa|[Script Info] + ScriptType: v4.00+|DIR §3.7
SubStation Alpha|SUB|Text|ssa|text/x-ssa|[Script Info] + ScriptType: v4.00|DIR §3.7
TTML|SUB|XML|ttml|application/ttml+xml|<tt xmlns="http://www.w3.org/ns/ttml"|DIR §3.7
DFXP (TTML profile)|SUB|XML|dfxp|application/ttaf+xml|<tt xmlns="http://www.w3.org/2006/04/ttaf1 or 2006/10/ttaf1" [K]|DIR §3.7
IMSC1 (TTML profile)|SUB|XML|ttml imsc|application/ttml+xml|<tt ... ttp:profile="http://www.w3.org/ns/ttml/profile/imsc1 [K]|Addition (§17, sponsor brief: IMSC)
SMPTE-TT|SUB|XML|xml|application/ttml+xml|<tt ... smpte-tt namespace [K]|Addition (§17)
Scenarist Closed Captions|SUB|Text (CEA-608 hex)|scc|text/x-scc|Scenarist_SCC V1.0|DIR §3.7
EBU STL subtitles|SUB|Binary|stl|application/x-ebu-stl|GSI block: code page digits + "STL25.01" / "STL30.01" at 3 [K]|DIR §3.7; .stl collides with 3D STL
Spruce STL subtitles|SUB|Text|stl|text/plain|$FontName / timecode lines [K]|DIR §3.7 (second STL dialect)
MicroDVD subtitles|SUB|Text|sub|text/x-microdvd|{start}{end}text lines [K]|DIR §3.7; .sub also VobSub
VobSub (SUB+IDX)|SUB|Bitmap|sub idx|application/x-vobsub|IDX: "# VobSub index file"; SUB: 00 00 01 BA|DIR §3.7
YouTube SBV|SUB|Text|sbv|text/plain|h:mm:ss.mmm,h:mm:ss.mmm lines [K]|DIR §3.7
LRC lyrics|SUB|Text|lrc|application/x-lrc|[mm:ss.xx] lines|DIR §3.7
SAMI|SUB|HTML-like|smi sami|application/x-sami|<SAMI>|DIR §3.7
PGS (Blu-ray bitmap subtitles)|SUB|Bitmap|sup|application/x-pgs|PG (50 47) segment header [K]|Addition (§17)
DVB subtitles|SUB|Bitmap (in TS)|~|application/x-dvbsubs|PES stream_id 0xBD data_identifier 0x20 [K]|Addition (§17): in-stream only
CEA-608 captions|SUB|In-band (SEI/line 21)|~|text/x-cea-608|SEI user_data_registered_itu_t_t35 (GA94) [K]|Addition (§17, sponsor brief: CEA-608)
CEA-708 captions|SUB|In-band (SEI)|~|text/x-cea-708|SEI GA94 cc_data DTVCC [K]|Addition (§17, sponsor brief: CEA-708)
3GPP Timed Text|SUB|In MP4|~|text/3gpp-tt|MP4RA sample entry tx3g|Addition (§17)
Teletext subtitles|SUB|In TS|~|application/x-teletext|PES data_identifier 0x10-0x1F [K]|Addition (§17)
# ---------------- 3.8 Images ----------------
JPEG|IMG|Raster|jpg jpeg jpe jfif|image/jpeg|FF D8 FF|DIR §3.8
PNG|IMG|Raster|png|image/png|89 50 4E 47 0D 0A 1A 0A|DIR §3.8
GIF|IMG|Raster|gif|image/gif|GIF87a / GIF89a|DIR §3.8
WebP|IMG|RIFF|webp|image/webp|RIFF....WEBP|DIR §3.8
AVIF|IMG|ISO BMFF (HEIF)|avif|image/avif|ftypavif at 4|DIR §3.8
SVG|IMG|Vector XML|svg svgz|image/svg+xml|<svg|DIR §3.8 / §11.1 (svg is script-capable: render sandboxed)
BMP|IMG|Raster|bmp dib|image/bmp|BM|DIR §3.8
TIFF|IMG|Raster|tiff tif|image/tiff|II*. or MM.*|DIR §3.8
HEIC|IMG|ISO BMFF (HEIF)|heic|image/heic|ftypheic at 4|DIR §3.8
HEIF|IMG|ISO BMFF (HEIF)|heif|image/heif|ftypmif1 at 4|DIR §3.8
ICO|IMG|Icon|ico cur|image/vnd.microsoft.icon|00 00 01 00|DIR §3.8
ICNS|IMG|Icon|icns|image/icns|icns|DIR §3.8
Photoshop document|IMG|Layered|psd|image/vnd.adobe.photoshop|8BPS 00 01|DIR §3.8 / §11.1
Photoshop large document|IMG|Layered|psb|image/vnd.adobe.photoshop|8BPS 00 02|DIR §3.8
Truevision TGA|IMG|Raster|tga|image/x-tga|TRUEVISION-XFILE footer (v2) / none (v1)|DIR §3.8; v1 has no signature
DirectDraw Surface|IMG|Texture|dds|image/vnd.ms-dds|DDS |DIR §3.8
OpenEXR|IMG|HDR|exr|image/x-exr|76 2F 31 01|DIR §3.8
Radiance HDR|IMG|HDR|hdr pic|image/vnd.radiance|#?RADIANCE / #?RGBE|DIR §3.8; .hdr collides with ENVI/Analyze headers
JPEG 2000|IMG|JP2|jp2 j2k jpf jpx jpm|image/jp2,image/jpx|00 00 00 0C 6A 50 20 20 0D 0A 87 0A|DIR §3.8
JPEG XL|IMG|JXL|jxl|image/jxl|FF 0A or 00 00 00 0C 4A 58 4C 20|DIR §3.8
JPEG XR|IMG|JXR|jxr wdp hdp|image/jxr,image/vnd.ms-photo|II BC|Addition (§17)
QOI image|IMG|Raster|qoi|image/qoi|qoif [K]|Addition (§17)
PCX|IMG|Raster|pcx|image/vnd.zbrush.pcx|0A 0x 01|Addition (§17)
Netpbm (PBM/PGM/PPM/PAM)|IMG|Raster|pbm pgm ppm pnm pam|image/x-portable-anymap|P1..P7|Addition (§17)
Encapsulated PostScript|IMG|Vector|eps|application/postscript|%!PS-Adobe-x.x EPSF|Addition (§11.1 vector)
Adobe Illustrator|IMG|Vector|ai|application/illustrator|%PDF or %!PS-Adobe|Addition (§11.1 design files)
Windows Metafile / EMF|IMG|Vector|wmf emf|image/wmf,image/emf|D7 CD C6 9A / 01 00 00 00 ... EMF|Addition (§11.1)
Generic camera RAW (category)|RAW|RAW|raw|image/x-raw-panasonic|varies by vendor (most are TIFF-based)|DIR §3.8 'RAW' (umbrella; ext collides across vendors)
# ---------------- 3.9 Camera RAW ----------------
Canon CR2|RAW|TIFF-based|cr2|image/x-canon-cr2|II*. + CR 02 at 8|DIR §3.9
Canon CR3|RAW|ISO BMFF|cr3|image/x-canon-cr3|ftypcrx at 4|DIR §3.9
Canon CRW|RAW|CIFF|crw|image/x-canon-crw|II 1A 00 00 00 HEAPCCDR|Addition (§17)
Nikon NEF|RAW|TIFF-based|nef|image/x-nikon-nef|II*. / MM.* (TIFF)|DIR §3.9
Nikon NRW|RAW|TIFF-based|nrw|image/x-nikon-nrw|II*. (TIFF)|DIR §3.9
Sony ARW|RAW|TIFF-based|arw|image/x-sony-arw|II*. (TIFF)|DIR §3.9
Sony SRF|RAW|TIFF-based|srf|image/x-sony-srf|II*. (TIFF)|DIR §3.9
Sony SR2|RAW|TIFF-based|sr2|image/x-sony-sr2|II*. (TIFF)|DIR §3.9
Adobe DNG|RAW|TIFF-based|dng|image/x-adobe-dng|II*. + DNGVersion tag|DIR §3.9
Fujifilm RAF|RAW|Proprietary|raf|image/x-fuji-raf|FUJIFILMCCD-RAW |DIR §3.9
Olympus ORF|RAW|TIFF variant|orf|image/x-olympus-orf|IIRO / IIRS / MMOR|DIR §3.9
Panasonic RW2|RAW|TIFF variant|rw2|image/x-panasonic-rw2|II U 00|DIR §3.9
Pentax PEF|RAW|TIFF-based|pef|image/x-pentax-pef|II*. / MM.*|DIR §3.9
Hasselblad 3FR|RAW|TIFF-based|3fr|image/x-hasselblad-3fr|II*. (TIFF) [K]|DIR §3.9
Hasselblad FFF|RAW|TIFF-based|fff|image/x-hasselblad-fff|II*. (TIFF) [K]|DIR §3.9
Phase One IIQ|RAW|TIFF-based|iiq|image/x-phaseone-iiq|II*. (TIFF) [K]|DIR §3.9
Leica RWL|RAW|TIFF variant|rwl|image/x-leica-rwl|II U 00 (RW2-like) [K]|DIR §3.9
Kodak KDC|RAW|TIFF-based|kdc|image/x-kodak-kdc|II*. [K]|DIR §3.9
Leaf MOS|RAW|TIFF-based|mos|image/x-leaf-mos|II*. / MM.* [K]|DIR §3.9
Sigma X3F|RAW|Proprietary|x3f|image/x-sigma-x3f|FOVb|Addition (§17)
Minolta MRW|RAW|Proprietary|mrw|image/x-minolta-mrw|00 4D 52 4D|Addition (§17)
# ---------------- 3.10 Documents and office ----------------
PDF|DOC|PDF|pdf|application/pdf|%PDF-|DIR §3.10
PDF/A (archival)|DOC|PDF|pdf|application/pdf|%PDF- + PDF/A XMP identification|Addition (§3.18 digital preservation)
Word 97-2003|DOC|OLE2|doc|application/msword|D0 CF 11 E0 A1 B1 1A E1|DIR §3.10
Word template 97-2003|DOC|OLE2|dot|application/msword|D0 CF 11 E0 A1 B1 1A E1|DIR §3.10
Word OOXML|DOC|OOXML (ZIP)|docx|application/vnd.openxmlformats-officedocument.wordprocessingml.document|PK 03 04 + [Content_Types].xml|DIR §3.10
Word OOXML template|DOC|OOXML (ZIP)|dotx|application/vnd.openxmlformats-officedocument.wordprocessingml.template|PK 03 04|DIR §3.10
Word OOXML macro-enabled|DOC|OOXML (ZIP)|docm|application/vnd.ms-word.document.macroenabled.12|PK 03 04|Addition (§16 malicious-file precautions: macros)
Rich Text Format|DOC|Text|rtf|application/rtf|{\rtf|DIR §3.10
OpenDocument text|DOC|ODF (ZIP)|odt|application/vnd.oasis.opendocument.text|PK + mimetype at 30|DIR §3.10
OpenDocument text template|DOC|ODF (ZIP)|ott|application/vnd.oasis.opendocument.text-template|PK + mimetype at 30|DIR §3.10
Excel 97-2003|DOC|OLE2|xls|application/vnd.ms-excel|D0 CF 11 E0 A1 B1 1A E1|DIR §3.10
Excel OOXML|DOC|OOXML (ZIP)|xlsx|application/vnd.openxmlformats-officedocument.spreadsheetml.sheet|PK 03 04|DIR §3.10
Excel macro-enabled|DOC|OOXML (ZIP)|xlsm|application/vnd.ms-excel.sheet.macroenabled.12|PK 03 04|DIR §3.10 (macros)
Excel binary workbook|DOC|OOXML (ZIP, binary parts)|xlsb|application/vnd.ms-excel.sheet.binary.macroenabled.12|PK 03 04|DIR §3.10
OpenDocument spreadsheet|DOC|ODF (ZIP)|ods|application/vnd.oasis.opendocument.spreadsheet|PK + mimetype|DIR §3.10
Comma-separated values|DOC|Text|csv|text/csv|none (text heuristics)|DIR §3.10
Tab-separated values|DOC|Text|tsv tab|text/tab-separated-values|none (text heuristics)|DIR §3.10
PowerPoint 97-2003|DOC|OLE2|ppt pps|application/vnd.ms-powerpoint|D0 CF 11 E0 A1 B1 1A E1|DIR §3.10
PowerPoint OOXML|DOC|OOXML (ZIP)|pptx|application/vnd.openxmlformats-officedocument.presentationml.presentation|PK 03 04|DIR §3.10
PowerPoint OOXML show|DOC|OOXML (ZIP)|ppsx|application/vnd.openxmlformats-officedocument.presentationml.slideshow|PK 03 04|DIR §3.10
OpenDocument presentation|DOC|ODF (ZIP)|odp|application/vnd.oasis.opendocument.presentation|PK + mimetype|DIR §3.10
Plain text|DOC|Text|txt text|text/plain|none (charset/BOM heuristics)|DIR §3.10
Markdown|DOC|Text|md markdown|text/markdown,text/x-web-markdown|none (text heuristics)|DIR §3.10
HTML|DOC|Markup|html htm xhtml|text/html,application/xhtml+xml|<!DOCTYPE html / <html|DIR §3.10 (also: HTML-instead-of-file, NFR captive portal)
XML|DOC|Markup|xml|application/xml,text/xml|<?xml|DIR §3.10
JSON|DOC|Data|json|application/json|{ or [ (text heuristics)|DIR §3.10
YAML|DOC|Data|yaml yml|application/x-yaml,application/yaml|none (text heuristics; %YAML optional)|DIR §3.10
TOML / INI configuration|DOC|Config|toml ini cfg conf|application/toml,text/x-ini|none (text heuristics)|DIR §3.18 configuration files
Log file|DOC|Text|log|text/x-log|none (text heuristics)|DIR §3.18 log files
MHTML web archive|DOC|MIME multipart|mht mhtml|multipart/related,message/rfc822|MIME-Version: / Content-Type: multipart/related|Addition (§17)
WARC web archive|DOC|Web archive|warc warc.gz|application/warc|WARC/1.0 or WARC/1.1|Addition (§17, sponsor brief: WARC)
Email message|DOC|MIME|eml msg|message/rfc822,application/vnd.ms-outlook|Received:/From: headers or OLE2 (msg)|Addition (§17)
iCalendar / vCard|DOC|Text|ics vcf|text/calendar,text/vcard|BEGIN:VCALENDAR / BEGIN:VCARD|Addition (§17)
PostScript|DOC|PostScript|ps|application/postscript|%!PS|Addition (§17)
XPS / OpenXPS|DOC|ZIP|xps oxps|application/vnd.ms-xpsdocument,application/oxps|PK 03 04|Addition (§17)
Apple iWork (Pages/Numbers/Keynote)|DOC|ZIP package|pages numbers key|application/vnd.apple.pages,application/vnd.apple.numbers,application/vnd.apple.keynote|PK 03 04 (IWA)|Addition (§17)
# ---------------- 3.11 Ebooks ----------------
EPUB|EBK|ZIP (OCF)|epub|application/epub+zip|PK + mimetype application/epub+zip at 30|DIR §3.11 / §11.4
Mobipocket|EBK|PDB|mobi|application/x-mobipocket-ebook|BOOKMOBI at 60|DIR §3.11
Kindle AZW|EBK|PDB|azw|application/vnd.amazon.ebook|BOOKMOBI at 60|DIR §3.11; usually DRM-protected
Kindle AZW3 (KF8)|EBK|PDB|azw3|application/vnd.amazon.mobi8-ebook|BOOKMOBI at 60|DIR §3.11
Kindle AZW4 (Print Replica)|EBK|PDB (PDF inside)|azw4|application/x-azw4|TPZ / BOOKMOBI [K]|DIR §3.11
Kindle KFX|EBK|KFX container|kfx|application/x-kfx-ebook|CONT (ION container) [K]|DIR §3.11; usually DRM-protected
DjVu|EBK|IFF85|djvu djv|image/vnd.djvu|AT&TFORM....DJVU / DJVM|DIR §3.11
FictionBook 2|EBK|XML|fb2|application/x-fictionbook+xml|<FictionBook|DIR §3.11
FictionBook 3|EBK|ZIP|fb3|application/x-fictionbook3|PK 03 04 [K]|DIR §3.11
Microsoft Reader LIT|EBK|ITOLITLS|lit|application/x-ms-reader|ITOLITLS|DIR §3.11
Sony BBeB LRF|EBK|BBeB|lrf lrx|application/x-sony-bbeb|L\0R\0F\0 [K]|DIR §3.11
Palm database|EBK|PDB|pdb|application/vnd.palm|type/creator at 60 (e.g. TEXtREAd)|DIR §3.11; .pdb collides with Protein Data Bank and MS debug symbols
Palm resource / Mobipocket PRC|EBK|PDB|prc|application/x-mobipocket-ebook|BOOKMOBI at 60|DIR §3.11
Comic book ZIP|EBK|ZIP|cbz|application/vnd.comicbook+zip|PK 03 04|DIR §3.11
Comic book RAR|EBK|RAR|cbr|application/vnd.comicbook-rar|Rar! 1A 07|DIR §3.11
Comic book TAR|EBK|TAR|cbt|application/x-cbt|ustar at 257|DIR §3.11
Comic book 7z|EBK|7z|cb7|application/x-cb7|37 7A BC AF 27 1C|DIR §3.11
ACV comic (Droid Comic Viewer)|EBK|ZIP|acv|application/x-acv|PK 03 04 [K]|DIR §3.11
Readium LCP protected publication|EBK|ZIP (EPUB/PDF)|lcpl lcpdf|application/vnd.readium.lcp.license.v1.0+json|license.lcpl inside ZIP [K]|Addition (§17): protected ebook (DRM registry)
# ---------------- 3.12 Archives ----------------
ZIP|ARC|ZIP|zip|application/zip|PK 03 04|DIR §3.12
ZIPX|ARC|ZIP|zipx|application/zip|PK 03 04|DIR §3.12 (extended methods: LZMA, PPMd, XZ, Zstd)
RAR|ARC|RAR|rar|application/x-rar-compressed,application/vnd.rar|Rar! 1A 07 00 (v4) / Rar! 1A 07 01 00 (v5)|DIR §3.12
7-Zip|ARC|7z|7z|application/x-7z-compressed|37 7A BC AF 27 1C|DIR §3.12
TAR|ARC|TAR|tar|application/x-tar|ustar at 257|DIR §3.12
GZIP|ARC|Compressed stream|gz gzip|application/gzip|1F 8B|DIR §3.12
TAR+GZIP|ARC|Compressed TAR|tgz|application/gzip|1F 8B|DIR §3.12
BZIP2|ARC|Compressed stream|bz2|application/x-bzip2|BZh|DIR §3.12
TAR+BZIP2|ARC|Compressed TAR|tbz2 tbz|application/x-bzip2|BZh|DIR §3.12
XZ|ARC|Compressed stream|xz|application/x-xz|FD 37 7A 58 5A 00|DIR §3.12
TAR+XZ|ARC|Compressed TAR|txz|application/x-xz|FD 37 7A 58 5A 00|DIR §3.12
Zstandard|ARC|Compressed stream|zst zstd|application/zstd|28 B5 2F FD|DIR §3.12
Unix compress|ARC|Compressed stream|z|application/x-compress|1F 9D|DIR §3.12
Lzip|ARC|Compressed stream|lz|application/x-lzip|LZIP|DIR §3.12
LZMA alone|ARC|Compressed stream|lzma|application/x-lzma|5D 00 00 (properties byte) [K]|DIR §3.12
LZMA2 (raw)|ARC|Compression method|lzma2|application/x-lzma|none — method inside xz/7z only|DIR §3.12; not a standalone container
LZO (lzop)|ARC|Compressed stream|lzo|application/x-lzop|89 4C 5A 4F 00 0D 0A 1A 0A|DIR §3.12
LZ4 frame|ARC|Compressed stream|lz4|application/x-lz4|04 22 4D 18|DIR §3.12
Microsoft Cabinet|ARC|CAB|cab|application/vnd.ms-cab-compressed|MSCF|DIR §3.12
ARJ|ARC|ARJ|arj|application/x-arj|60 EA|DIR §3.12
ACE|ARC|ACE|ace|application/x-ace-compressed|**ACE** at 7|DIR §3.12 (legacy; historic unacev2 vulnerability CVE-2018-20250)
ARC (SEA)|ARC|ARC|arc|application/x-arc|1A 0x|DIR §3.12; .arc collides with Internet Archive ARC
CPIO|ARC|CPIO|cpio|application/x-cpio|070707 / 070701 / C7 71|DIR §3.12
Unix ar|ARC|ar|ar a|application/x-archive|!<arch>|DIR §3.12
ISO 9660 image|ARC|Disc image|iso|application/x-iso9660-image|CD001 at 32769|DIR §3.12 / §3.14
UDF image|ARC|Disc image|udf|application/x-udf|BEA01 / NSR02 / NSR03 at 32769 [K]|DIR §3.12
Compiled HTML Help|ARC|ITSF|chm|application/vnd.ms-htmlhelp|ITSF|DIR §3.12
Brotli stream|ARC|Compressed stream|br|application/x-brotli|none (no magic)|Addition (§17)
LHA / LZH|ARC|LHA|lzh lha|application/x-lzh-compressed|-lh?- at 2|Addition (§17)
StuffIt|ARC|StuffIt|sit sitx|application/x-stuffit|SIT! / StuffIt|Addition (§17)
XAR|ARC|XAR|xar|application/x-xar|xar!|Addition (§17) (also macOS .pkg)
Windows Imaging (WIM)|ARC|WIM|wim esd|application/x-ms-wim|MSWIM 00 00 00|Addition (§17)
SquashFS|ARC|Filesystem image|squashfs sfs|application/x-squashfs|hsqs / sqsh|Addition (§17) (also Snap)
ALZip / EGG|ARC|ALZ|alz egg|application/x-alz-compressed|ALZ 01 / EGGA [K]|Addition (§17) regional (Korea)
Zoo|ARC|Zoo|zoo|application/x-zoo|ZOO  at 0, DC A7 C4 FD at 20 [K]|Addition (§17) legacy
PAR2 recovery set|ARC|Recovery|par2|application/x-par2|PAR2 00 PKT|Addition (§4.4 Usenet)
Split / multi-volume archive parts|ARC|Volumes|001 z01 r00 part1.rar|application/octet-stream|first volume carries the container signature; later parts none|Addition (§17)
Self-extracting archive|ARC|PE + archive|exe|application/x-dosexec|MZ + embedded PK/Rar!/7z signature|Addition (§17; never executed, §16)
# ---------------- 3.13 Installers / packages ----------------
Android package APK|PKG|ZIP (APK)|apk|application/vnd.android.package-archive|PK 03 04 + AndroidManifest.xml (+ APK Signing Block)|DIR §3.13
Android App Bundle|PKG|ZIP|aab|application/x-authorware-bin|PK 03 04 + BundleConfig.pb|DIR §3.13 (not installable on device)
Split APK set (APKS)|PKG|ZIP of APKs|apks|application/zip|PK 03 04 + toc.pb [K]|DIR §3.13
XAPK|PKG|ZIP of APK + OBB|xapk|application/zip|PK 03 04 + manifest.json [K]|DIR §3.13
APKM (APKMirror bundle)|PKG|ZIP of APKs|apkm|application/zip|PK 03 04 + info.json [K]|DIR §3.13
Android OBB expansion|PKG|Data|obb|application/octet-stream|none fixed (often ZIP)|Addition (§17)
iOS app archive|PKG|ZIP|ipa|application/x-ios-app|PK 03 04 + Payload/|DIR §3.13
macOS installer package|PKG|XAR|pkg|application/x-newton-compatible-pkg|xar!|DIR §3.13; .pkg collides with other PKG formats
Apple disk image|PKG|UDIF|dmg|application/x-apple-diskimage|koly trailer at end-512|DIR §3.13 / §3.14
Windows PE executable|PKG|PE|exe dll scr|application/x-dosexec,application/vnd.microsoft.portable-executable|MZ ... PE 00 00|DIR §3.13
Windows Installer|PKG|OLE2|msi msp|application/x-ms-installer,application/x-msi|D0 CF 11 E0 A1 B1 1A E1|DIR §3.13
MSIX / APPX|PKG|ZIP|msix appx|application/msix,application/appx|PK 03 04 + AppxManifest.xml|DIR §3.13
MSIX / APPX bundle|PKG|ZIP|msixbundle appxbundle|application/msixbundle,application/appxbundle|PK 03 04 + AppxMetadata/AppxBundleManifest.xml|DIR §3.13
Debian package|PKG|ar|deb udeb|application/vnd.debian.binary-package|!<arch> + debian-binary|DIR §3.13
RPM package|PKG|RPM|rpm|application/x-rpm|ED AB EE DB|DIR §3.13
AppImage|PKG|ELF + SquashFS|appimage|application/vnd.appimage|ELF + AI 02 at 8|DIR §3.13
Flatpak bundle / ref|PKG|OSTree|flatpak flatpakref flatpakrepo|application/vnd.flatpak,application/vnd.flatpak.ref|binary bundle / [Flatpak Ref] text|DIR §3.13
Snap package|PKG|SquashFS|snap|application/vnd.snap|hsqs|DIR §3.13
Java archive|PKG|ZIP|jar|application/java-archive|PK 03 04 + META-INF/MANIFEST.MF|DIR §3.13
Web application archive|PKG|ZIP|war|application/x-tika-java-web-archive|PK 03 04 + WEB-INF/|DIR §3.13
Enterprise application archive|PKG|ZIP|ear|application/x-tika-java-enterprise-archive|PK 03 04 + META-INF/application.xml|DIR §3.13
ELF executable|PKG|ELF|elf so bin|application/x-executable,application/x-sharedlib|7F 45 4C 46|Addition (§17)
Mach-O executable|PKG|Mach-O|~|application/x-mach-o-executable|FE ED FA CE / CF FA ED FE / CA FE BA BE|Addition (§17)
Dalvik executable|PKG|DEX|dex|application/x-dex|dex 0A 03 5x 00|Addition (§17)
Chrome extension|PKG|CRX|crx|application/x-chrome-extension|Cr24|Addition (§17)
Browser extension XPI|PKG|ZIP|xpi|application/x-xpinstall|PK 03 04|Addition (§17)
Python wheel|PKG|ZIP|whl|application/zip|PK 03 04 + *.dist-info/|Addition (§17)
NuGet package|PKG|ZIP|nupkg|application/zip|PK 03 04 + .nuspec|Addition (§17)
Arch Linux package|PKG|tar.zst|pkg.tar.zst|application/zstd|28 B5 2F FD|Addition (§17)
# ---------------- 3.14 Disk images / virtualization ----------------
Raw disk image|DSK|Raw|img ima|application/x-raw-disk-image|none fixed (MBR 55 AA at 510 / GPT EFI PART at 512 heuristics)|DIR §3.14
CD BIN image|DSK|Raw sectors|bin|application/x-cdrom-bin|none fixed (sync 00 FF*10 00 per raw sector)|DIR §3.14; .bin collides with firmware/binary data
Nero image|DSK|NRG|nrg|application/x-nrg|NER5 / NERO trailer|DIR §3.14
Alcohol MDF/MDS|DSK|MDF+MDS|mdf mds|application/x-mdf|MDS: MEDIA DESCRIPTOR [K]|DIR §3.14
Virtual Hard Disk|DSK|VHD|vhd|application/x-vhd|conectix footer|DIR §3.14
Virtual Hard Disk v2|DSK|VHDX|vhdx|application/x-vhdx|vhdxfile|DIR §3.14
VMware disk|DSK|VMDK|vmdk|application/x-vmdk|KDMV / # Disk DescriptorFile|DIR §3.14
QEMU copy-on-write v1|DSK|QCOW|qcow|application/x-qemu-disk|QFI FB 00 00 00 01|DIR §3.14
QEMU copy-on-write v2/3|DSK|QCOW2|qcow2|application/x-qemu-disk|QFI FB 00 00 00 02/03|DIR §3.14
VirtualBox disk|DSK|VDI|vdi|application/x-virtualbox-vdi|<<< Oracle VM VirtualBox Disk Image >>> [K]|DIR §3.14
Open Virtual Appliance|DSK|TAR|ova|application/x-virtualbox-ova|ustar at 257|DIR §3.14
Open Virtualization Format descriptor|DSK|XML|ovf|application/x-virtualbox-ovf|<Envelope xmlns=".../ovf/envelope|DIR §3.14
Expert Witness (E01) forensic image|DSK|EWF|e01|application/x-ewf|EVF 09 0D 0A FF 00|Addition (§17)
Android sparse image|DSK|Sparse|img|application/x-android-sparse|3A FF 26 ED|Addition (§3.18 firmware)
# ---------------- 3.15 3D / CAD ----------------
STL (stereolithography)|3D|Mesh|stl|model/stl,model/x.stl-binary,model/x.stl-ascii|"solid " (ASCII) or 80-byte header + count (binary)|DIR §3.15; collides with EBU STL subtitles
Wavefront OBJ|3D|Mesh|obj|model/obj|text: v / vn / f lines [K]|DIR §3.15; .obj collides with COFF object files
Autodesk FBX|3D|Scene|fbx|application/vnd.autodesk.fbx|Kaydara FBX Binary  00|DIR §3.15
glTF binary|3D|Scene|glb|model/gltf-binary|glTF|DIR §3.15
glTF JSON|3D|Scene|gltf|model/gltf+json|{"asset" JSON [K]|DIR §3.15
Blender|3D|Scene|blend|application/x-blender|BLENDER|DIR §3.15
3D Manufacturing Format|3D|ZIP (OPC)|3mf|model/3mf|PK 03 04 + 3D/3dmodel.model|DIR §3.15
STEP|3D|CAD exchange|step stp p21|model/step|ISO-10303-21;|DIR §3.15
IGES|3D|CAD exchange|iges igs|model/iges|fixed 80-column records, S in col 73 [K]|DIR §3.15
Industry Foundation Classes|3D|BIM (STEP)|ifc ifczip ifcxml|application/x-step,model/ifc|ISO-10303-21; + FILE_SCHEMA(('IFC|DIR §3.15
AutoCAD DWG|3D|CAD|dwg|image/vnd.dwg|AC10xx|DIR §3.15
AutoCAD DXF|3D|CAD exchange|dxf|image/vnd.dxf|0 / SECTION (ASCII) or AutoCAD Binary DXF|DIR §3.15
COLLADA|3D|Scene XML|dae|model/vnd.collada+xml|<COLLADA|DIR §3.15
Universal Scene Description|3D|Scene|usd usda usdc|model/vnd.usd|PXR-USDC (binary) / #usda (text) [K]|DIR §3.15
USDZ|3D|ZIP (uncompressed)|usdz|model/vnd.usdz+zip|PK 03 04 (stored)|DIR §3.15
Polygon File Format|3D|Mesh|ply|model/x-ply|ply|DIR §3.15
Additive Manufacturing File|3D|XML|amf|application/x-amf|<amf|DIR §3.15
SketchUp|3D|Proprietary|skp|application/vnd.sketchup.skp|FF FE FF 0E S\0k\0e\0t\0c\0h\0U\0p [K]|DIR §3.15
3D Studio|3D|Chunked|3ds|application/x-3ds|4D 4D (main chunk)|DIR §3.15
3ds Max scene|3D|OLE2|max|application/x-3dsmax|D0 CF 11 E0 A1 B1 1A E1 [K]|DIR §3.15
Maya ASCII|3D|Text|ma|application/x-maya-ascii|//Maya ASCII [K]|DIR §3.15
Maya binary|3D|IFF|mb|application/x-maya-binary|FOR4 / FOR8 + Maya [K]|DIR §3.15
Alembic|3D|Ogawa/HDF5|abc|application/x-alembic|Ogawa header [K]|Addition (§17)
# ---------------- 3.16 Scientific ----------------
HDF5|SCI|HDF5|hdf5 h5 he5|application/x-hdf5|89 48 44 46 0D 0A 1A 0A at 0/512/1024/...|DIR §3.16
HDF4|SCI|HDF4|hdf h4|application/x-hdf|0E 03 13 01|Addition (§17)
NetCDF classic|SCI|NetCDF|nc cdf|application/x-netcdf|CDF 01 / CDF 02 / CDF 05|DIR §3.16 (netCDF-4 is HDF5)
FITS|SCI|FITS|fits fts fit|application/fits|SIMPLE  =|DIR §3.16
DICOM|SCI|Medical|dcm dicom|application/dicom|DICM at 128|DIR §3.16 / §11.2
NIfTI|SCI|Medical|nii nii.gz|application/x-nifti|n+1 00 at 344 (single file) / ni1 (pair)|DIR §3.16
NRRD|SCI|Medical|nrrd nhdr|application/x-nrrd|NRRD000x|DIR §3.16
Analyze 7.5|SCI|Medical|hdr img|application/x-analyze|header size 348 at 0 [K]|Addition (§17)
MINC|SCI|Medical|mnc|application/x-minc|HDF5 or NetCDF signature|Addition (§17)
NumPy array|SCI|Array|npy|application/x-npy|93 NUMPY|DIR §3.16
NumPy archive|SCI|ZIP|npz|application/zip|PK 03 04 + *.npy members|DIR §3.16
Apache Parquet|SCI|Columnar|parquet|application/vnd.apache.parquet|PAR1 at start and end|DIR §3.16
Feather / Arrow IPC file|SCI|Columnar|feather arrow|application/vnd.apache.arrow.file|ARROW1|DIR §3.16
Arrow IPC stream|SCI|Columnar|arrows|application/vnd.apache.arrow.stream|continuation FF FF FF FF [K]|Addition (§17)
MATLAB MAT|SCI|MAT|mat|application/x-matlab-data|MATLAB 5.0 MAT-file (v5) / HDF5 (v7.3)|DIR §3.16
SPSS data|SCI|Statistics|sav zsav|application/x-spss-sav|$FL2 / $FL3|DIR §3.16
SAS dataset|SCI|Statistics|sas7bdat|application/x-sas-data|00 00 00 00 00 00 00 00 00 00 00 00 C2 EA 81 60 B3 14 11 CF BD 92 08 00 09 C7 31 8C 18 1F 10 11 [K]|DIR §3.16
R serialized data|SCI|Statistics|rds rda rdata|application/x-r-data|gzip (1F 8B) wrapping X / RDX2 [K]|DIR §3.16
Stata data|SCI|Statistics|dta|application/x-stata-dta|<stata_dta> (v117+) [K]|Addition (§17)
GRIB weather data|SCI|Meteorology|grib grb grb2|application/x-grib|GRIB|Addition (§17)
Zarr store|SCI|Chunked arrays|zarr|application/x-zarr|.zarray / zarr.json metadata [K]|Addition (§17)
ROOT data (CERN)|SCI|ROOT|root|application/x-root|root|Addition (§17)
FASTA / FASTQ|SCI|Bioinformatics|fasta fa fastq fq|text/x-fasta|> header (FASTA) / @ header (FASTQ) [K]|Addition (§17)
BAM / CRAM|SCI|Bioinformatics|bam cram|application/x-bam|BGZF (1F 8B + BC) / CRAM|Addition (§17)
# ---------------- 3.17 Game and multimedia assets ----------------
Quake/Generic PAK|GAM|PAK|pak|application/x-pak|PACK|DIR §3.17; many incompatible PAK variants
Godot PCK|GAM|PCK|pck|application/x-godot-pck|GDPC [K]|DIR §3.17
Valve VPK|GAM|VPK|vpk|application/x-vpk|34 12 AA 55 [K]|DIR §3.17
Doom WAD|GAM|WAD|wad|application/x-doom|IWAD / PWAD|DIR §3.17
Bethesda BSA|GAM|BSA|bsa|application/x-bsa|BSA 00 [K]|DIR §3.17
Bethesda BA2|GAM|BA2|ba2|application/x-ba2|BTDX [K]|DIR §3.17
Unreal asset|GAM|UAsset|uasset umap|application/x-unreal-asset|C1 83 2A 9E (package tag) [K]|DIR §3.17
Unreal pak (UPAK)|GAM|Unreal pak|upak pak|application/x-unreal-pak|footer magic E1 12 6F 5A [K]|DIR §3.17
EA BIG archive|GAM|BIG|big|application/x-ea-big|BIGF / BIG4 [K]|DIR §3.17
Generic data file (DAT)|GAM|Unknown|dat|application/octet-stream|none (meaning varies per producer)|DIR §3.17; classified by signature only
Resource file (RES)|GAM|Varies|res|application/octet-stream|none fixed (Win32 .res: 00 00 00 00 20 00 00 00) [K]|DIR §3.17
Unity resource|GAM|Unity|resource ress|application/octet-stream|none fixed [K]|DIR §3.17
Unity AssetBundle|GAM|Unity|assetbundle unity3d bundle|application/x-unity-assetbundle|UnityFS / UnityWeb / UnityRaw|DIR §3.17
Ren'Py archive|GAM|RPA|rpa|application/x-renpy-archive|RPA-3.0 [K]|Addition (§17)
# ---------------- 3.18 Other specialized ----------------
SQLite database|DB|SQLite|sqlite sqlite3 db db3|application/vnd.sqlite3,application/x-sqlite3|SQLite format 3 00|DIR §3.18 database files
Microsoft Access|DB|Jet/ACE|mdb accdb|application/x-msaccess|00 01 00 00 Standard Jet DB / Standard ACE DB|DIR §3.18
dBase|DB|DBF|dbf|application/x-dbf|03 / 83 / 8B first byte [K]|DIR §3.18
SQL dump|DB|Text|sql|application/sql|none (text heuristics)|DIR §3.18 backup files
Android backup|DB|Backup|ab|application/x-android-backup|ANDROID BACKUP 0A|DIR §3.18 backup files
iTunes/Generic backup archive|DB|Backup|bak|application/octet-stream|none (meaning varies)|DIR §3.18 backup files
TrueType font|FNT|SFNT|ttf|font/ttf|00 01 00 00|DIR §3.18 font files
OpenType font|FNT|SFNT|otf|font/otf|OTTO|DIR §3.18
TrueType collection|FNT|SFNT|ttc|font/collection|ttcf|DIR §3.18
WOFF|FNT|WOFF|woff|font/woff|wOFF|DIR §3.18
WOFF2|FNT|WOFF2|woff2|font/woff2|wOF2|DIR §3.18
Embedded OpenType|FNT|EOT|eot|application/vnd.ms-fontobject|LP at 34|DIR §3.18
Firmware image (generic)|FW|Firmware|bin fw img|application/octet-stream|vendor-specific (uImage 27 05 19 56, Android boot ANDROID!)|DIR §3.18 firmware packages
Android OTA package|FW|ZIP|zip|application/zip|PK 03 04 + META-INF/com/android/metadata|DIR §3.18 firmware
Intel HEX / S-record firmware|FW|Text|hex ihx srec s19|text/x-hex|: records / S0-S9 records [K]|Addition (§3.18 firmware)
SCORM package|ELN|ZIP|zip|application/zip|PK 03 04 + imsmanifest.xml (ADL SCORM schema)|DIR §3.18 / §11.4
IMS Common Cartridge|ELN|ZIP|imscc|application/zip|PK 03 04 + imsmanifest.xml (imscc namespace)|DIR §3.18 / §11.4
xAPI / cmi5 package|ELN|ZIP|zip|application/zip|PK 03 04 + cmi5.xml|Addition (§17, e-learning)
H5P package|ELN|ZIP|h5p|application/zip|PK 03 04 + h5p.json|Addition (§17, e-learning)
Shapefile|GIS|ESRI|shp shx dbf prj|application/x-esri-shape|00 00 27 0A (file code 9994)|DIR §3.18 GIS
GeoJSON|GIS|JSON|geojson|application/geo+json|{"type":"FeatureCollection" (text) [K]|DIR §3.18 GIS
KML / KMZ|GIS|XML / ZIP|kml kmz|application/vnd.google-earth.kml+xml,application/vnd.google-earth.kmz|<kml / PK 03 04 + doc.kml|DIR §3.18 GIS
GPX|GIS|XML|gpx|application/gpx+xml|<gpx|DIR §3.18 GIS
GeoPackage|GIS|SQLite|gpkg|application/geopackage+sqlite3|SQLite format 3 + application_id GPKG|DIR §3.18 GIS
GeoTIFF|GIS|TIFF|tif tiff|image/tiff|II*. + GeoKeyDirectory tag|DIR §3.18 GIS
Cloud-Optimized GeoTIFF|GIS|TIFF|tif|image/tiff; application=geotiff; profile=cloud-optimized|II*. + tiled layout (range-readable)|Addition (§17; Range-request friendly)
OpenStreetMap PBF|GIS|Protobuf|osm.pbf pbf|application/x-protobuf|OSMHeader blob [K]|Addition (§17)
MBTiles|GIS|SQLite|mbtiles|application/vnd.mapbox-vector-tile|SQLite format 3|Addition (§17)
PMTiles|GIS|Archive|pmtiles|application/vnd.pmtiles|PMTiles (v3 header) [K]|Addition (§17; Range-request friendly)
LAS / LAZ point cloud|GIS|LiDAR|las laz|application/vnd.las|LASF|Addition (§17)
DICOMDIR / DICOM media|MED|DICOM|dicomdir|application/dicom|DICM at 128|DIR §3.18 medical imaging
HL7 / FHIR bundle|MED|Text/JSON|hl7 fhir.json|application/fhir+json|MSH segment (HL7 v2) / "resourceType" (FHIR) [K]|Addition (§17) — health data, privacy-sensitive
BagIt bag|PRS|Directory/ZIP|zip|application/zip|bagit.txt (BagIt-Version)|DIR §3.18 digital preservation
Matroska (FFV1) preservation master|PRS|Matroska|mkv|video/x-matroska|1A 45 DF A3|DIR §3.18 digital preservation (FFV1 in Matroska)
ARC (Internet Archive)|PRS|Web archive|arc arc.gz|application/x-internet-archive|filedesc://|Addition (§17)
OCFL object|PRS|Directory|~|inode/directory|0=ocfl_object_1.0 file [K]|Addition (§17)
CAR (IPFS content archive)|PRS|CARv1/CARv2|car|application/vnd.ipld.car|CARv2: 0A A1 67 76 65 72 73 69 6F 6E 02 [K]|Addition (§17, sponsor brief: CAR)
Content-addressed raw block (IPFS)|PRS|IPLD|~|application/vnd.ipld.raw|none (verified by CID hash)|Addition (§17)
DAV recording (Dahua NVR)|NVR|Proprietary|dav|video/x-dav|DHAV [K]|DIR §11.6 DAV recordings
Hikvision recording|NVR|Proprietary (PS-based)|mp4 hik|video/x-hikvision|IMKH header [K]|DIR §11.6 proprietary camera formats
Image sequence (numbered frames)|IMG|Sequence|png jpg dpx exr tif|image/*|per frame (pattern name_%04d)|DIR §11.1 image sequences
DPX (film scanning)|IMG|Raster|dpx|image/x-dpx|SDPX / XPDS|Addition (§11.6 professional)
Cineon|IMG|Raster|cin|image/cineon|80 2A 5F D7|Addition (§11.6 professional)
Apple ProRes in MOV (professional)|VC|ISO BMFF|mov|video/quicktime|ftypqt + apch/apcn/apcs/apco/ap4h sample entry|Addition (§11.6 professional broadcasting)
"""

def parse():
    rows = []
    for line in RAW.strip().splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        parts = line.split('|')
        if len(parts) != 7:
            raise ValueError('bad line: ' + line)
        name, cat, sub, exts, mimes, sig, note = [p.strip() for p in parts]
        rows.append({'name': name, 'cat': cat, 'sub': sub,
                     'exts': [] if exts == '~' else exts.split(),
                     'mimes': [] if mimes == '~' else [m.strip() for m in mimes.split(',')],
                     'sig': '' if sig == '~' else sig, 'note': note})
    return rows

if __name__ == '__main__':
    r = parse(); import collections
    print(len(r), collections.Counter(x['cat'] for x in r))
