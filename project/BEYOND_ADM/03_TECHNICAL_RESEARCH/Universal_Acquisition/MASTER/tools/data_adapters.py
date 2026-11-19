# -*- coding: utf-8 -*-
"""Adapters, download engines, processing engines (registry 17, which also carries §12.1 items 17 'Download engines'
and 18 'Processing engines', because §20.1 lists 17 files for 18 registries); archive extraction details (registry 15);
specialized categories (registry 16)."""

# Adapters: name | engine_type | module (System_Architecture §4 / repo) | supported identifiers | detection methods | dependencies (licence) | Android | capabilities d/a/dl/r/p/v (Y planned, - n/a) | security requirements | limitations | ADR / doc | release | fdb ids | code state
ADAPTERS = r"""
Discovery: extension detector|Detector|:discovery (pf-r1a-discovery, in development) / engine-core|file name and URL path extension|extension table from registry|own code|pure JVM|Y/-/-/-/-/-|never trust extension alone (§2.2)|extensions collide (see EXTENSION registry)|D-105 (a); Directive §2.1|R1a|R-0083, ADM-0551|in development (other agent)
Discovery: MIME / Content-Type detector|Detector|:discovery|HTTP Content-Type, declared MIME|MIME registry lookup; generic types (octet-stream) ignored|own code|pure JVM|Y/-/-/-/-/-|declared type is a hint only|servers send wrong types (R-0018)|D-105 (a)|R1a|R-0083, R-0018, S-0004|in development
Discovery: magic-byte / signature detector|Detector|:discovery|leading bytes at offsets (signature registry)|ordered signature rules, AND-chains, offsets up to 64 KiB|own code; rule data from Tika (Apache-2.0) / libmagic (BSD-2) under their licences|pure JVM|Y/Y/-/-/-/-|bounded read (no full-file buffering); no execution|headerless formats (YUV, CSV, Brotli) cannot be identified|D-105 (a); R-0082|R1a|R-0082, R-0083, R-0086, R-0090|in development
Discovery: Content-Disposition parser|Detector|engine-core util FileNames (pf-r1a-engine)|Content-Disposition filename / filename* (RFC 6266 / RFC 8187)|header parse|own code|pure JVM|Y/-/-/-/-/-|sanitise names, contain paths (D-093 (2))|—|SA §9.5|R1a|R-0015, ADM-0551|implemented, JVM-tested (FileNamesTest)
Discovery: manifest identifier|Detector|:discovery + :streams-core|#EXTM3U, <MPD, <SmoothStreamingMedia, <manifest (F4M), <playlist, [playlist], <ASX|first-bytes sniff (BCD SN-3) + MIME|own code|pure JVM|Y/Y/-/-/-/-|bounded parse; XML without external entities|—|D-105 (a)/(b)|R1a|A-0156, A-0157, B-0363, B-0388|in development
Discovery: protocol identifier|Detector|:discovery|URI schemes (http, https, ftp, sftp, magnet, ipfs, rtsp, rtmp, srt, …)|scheme + port + ALPN|own code|pure JVM|Y/-/-/-/-/-|unknown schemes → UNSUPPORTED_SCHEME (API §4.5), never silently dropped|—|D-105 (a)|R1a|C-0440, B-0006|in development
Discovery: unknown-resource reporter|Detector|:discovery|anything unidentified|collect headers, first 4 KiB hex, entropy, container guesses, confidence|own code|pure JVM|Y/Y/-/-/-/-|redact cookies/tokens from the report (§16)|report only; no identification is fabricated (§2.2)|D-105 (a); MASTER_UNKNOWN_FORMATS_REPORT|R1a|—|in development
Discovery: capability assessor|Detector|:discovery|resource identity + adapters|maps to §22 status per capability detect/analyse/download/process/play/export|own code|pure JVM|Y/Y/-/-/-/-|—|must use evidence, not registry presence|D-105 (a); Directive §13|R1a|—|in development
Segmented HTTP(S) download engine|Download engine|engine-core + protocol-http (pf-r1a-engine core)|http, https|probe classification (SA §8.2)|OkHttp 5 (Apache-2.0, LICENSE read)|pure JVM core; Android host via UIDT/FGS (ADR-005)|-/-/Y/Y/-/Y|TLS validation; If-Range strong validator; captive-portal guard; header-injection guard|HTTP/2 multiplexing defeats naive segmentation (ADR-003)|ADR-002, ADR-003, ADR-004|R1a|A-0001, A-0149, A-0048, A-0094|implemented, JVM-tested in CI (EngineTest, KillResumeTest, ReviewFixesTest, OT1-OT6)
Single-stream HTTP engine (no Range)|Download engine|engine-core|http, https|probe 200 without ranges|OkHttp 5|pure JVM|-/-/Y/-/-/Y|as above|no resume (UI says so before start, SA §8.2)|ADR-002|R1a|A-0031|implemented, JVM-tested (SingleStreamTest, rangeIgnoringServerIsAdoptedAsSingleStream)
HLS/DASH segment download engine|Download engine|:streams-core (pf-r1b-streams)|m3u8, mpd segments|manifest parse|own parsers; Media3 parsers optional (Apache-2.0)|pure JVM|-/Y/Y/Y/-/Y|DRM classifier before any fetch (7-class)|no DRM decryption ever|ADR-011; MAS §3|R1b|A-0156, A-0157|in development (WIP, no passing stream tests read)
Smooth Streaming fragment engine|Download engine|:streams-core|ism/ismc|manifest parse|own or Media3 SsManifestParser|pure JVM|Y/Y/Y/Y/-/-|PlayReady signal → refuse|—|MAS MF-8|R3|B-0363|not started
HDS (F4F) assembly engine|Download engine|:streams-core|f4m/f4f|manifest + bootstrap parse|own code|pure JVM|Y/Y/Y/-/-/-|Adobe Access signal → refuse|legacy, low value|MAS MF-9|Unscheduled|B-0388|not started
Live recording engine (HLS/DASH live)|Download engine|:streams + scheduler|live playlists|playlist refresh at target duration|own code|UIDT/FGS budget limits (MAS LV-4)|-/Y/Y/Y/Y/Y|—|6 h FGS budget per 24 h at target 35+ (SA AD1)|MAS §7|R2a|B-0389, B-0391|not started
Torrent session engine|Download engine|:torrent (pf-r1b-torrent)|magnet, .torrent, v1/v2/hybrid|bencode, info hash|libtorrent BSD-3 via jlibtorrent MIT or libtorrent4j MIT (LICENSE read)|native .so, 16 KB alignment duty (SA AD10)|Y/Y/Y/Y/-/Y|file-name containment for torrent lists (TC-01148); proxy fail-closed|wrapper choice pending spike S3|ADR-007|R1b|A-0293, A-0294, A-0299, A-0306, A-0310, A-0347|skeleton (TorrentApi contract, WIP)
FTP/FTPS adapter|Download engine|protocol-ftp|ftp, ftps|URL scheme|Apache Commons Net (Apache-2.0, LICENSE read)|pure JVM|-/-/Y/Y/-/Y|explicit/implicit TLS; no cleartext password logging|active mode behind NAT|ADR-002|R2a|A-0159, A-0164|not started
SFTP/SCP adapter|Download engine|protocol-sftp|sftp, scp|URL scheme|sshj (Apache-2.0, LICENSE read)|pure JVM|-/-/Y/Y/-/Y|host-key pinning (A-0167)|—|ADR-002|R2a|A-0166, A-0169|not started
SMB adapter|Download engine|protocol-smb|smb://|URL scheme|smbj (Apache-2.0 per LICENSE_HEADER) or jcifs-ng (LGPL-2.1, LICENSE read)|pure JVM; ACCESS_LOCAL_NETWORK at target 37|-/-/Y/Y/-/-|SMB2/3 only; signing|LGPL option needs dynamic-linking compliance|ADR-002|R3|A-0171|not started
WebDAV adapter|Download engine|protocol-webdav|http(s) + PROPFIND|OPTIONS/PROPFIND|sardine-android (Apache-2.0, LICENSE read)|JVM on OkHttp|Y/Y/Y/Y/-/-|TLS as HTTP|repository last commit 2024-02-14 (maintenance risk)|SA §3|R3|A-0170|not started
NFS adapter|Download engine|protocol-nfs|nfs://|URL scheme|nfs-client Apache-2.0 / libnfs LGPL (STG PRT-020)|restricted (STG)|-/-/Y/?/-/-|LAN only|no maintained Android client verified|STG PRT-020|Unscheduled|A-0172|not started
Metalink / multi-source engine|Download engine|engine-core mirror scheduler|meta4, metalink, RFC 6249 Link headers|XML parse|own code|pure JVM|Y/Y/Y/Y/-/Y|file-name containment (TC-01149)|—|SA §4 module 2|R3|A-0178, A-0183, A-0102|not started
IPFS gateway adapter|Download engine|protocol-http profile|ipfs://, ipns://, /ipfs/ paths, CIDs|CID parse|OkHttp|pure JVM|Y/Y/Y/Y/-/Y (trustless CAR verify later)|gateway sees requests|no native node (STG PRT-037)|STG PRT-035/036|R4|A-0198, A-0199|not started
NNTP / Usenet adapter|Download engine|protocol-nntp|nntp(s)://, NZB|NZB parse|Apache Commons Net (Apache-2.0); PAR2 repair GPL tool excluded (STG PRT-034)|pure JVM|Y/Y/Y/Y/Y/Y|TLS; credentials in vault|yEnc decode own code; PAR2 repair unresolved licence|STG PRT-034|R4|A-0193, A-0194|not started
Cloud adapter: Google Drive|Download engine|cloud (sync/hosters, AR-02)|drive.google.com links, Drive API ids|URL pattern|AppAuth-Android (Apache-2.0, LICENSE read) + REST|Android (Custom Tabs for OAuth)|Y/Y/Y/Y/-/Y|OAuth PKCE; tokens in Keystore vault (CR-1)|app registration needed (Implementation_Dependencies §5)|STG PRT-055|R4|A-0412, A-0413|not started
Cloud adapter: OneDrive / SharePoint|Download engine|cloud|1drv.ms, Graph item ids|URL pattern|AppAuth-Android|Android|Y/Y/Y/Y/-/Y|as above|MSAL unverified (STG)|STG PRT-056|R4|A-0415|not started
Cloud adapter: Dropbox|Download engine|cloud|dropbox.com links|URL pattern|Dropbox Java SDK MIT (STG, BB-L)|Android|Y/Y/Y/Y/-/Y|as above|—|STG PRT-057|R4|A-0416|not started
Cloud adapter: WebDAV-compatible storage (Nextcloud, ownCloud, others)|Download engine|cloud + protocol-webdav|WebDAV endpoints|PROPFIND|sardine-android|Android|Y/Y/Y/Y/-/Y|app passwords in vault|—|AR-02|R3|A-0170|not started
Cloud adapter: S3-compatible / presigned URLs|Download engine|protocol-http profile|X-Amz-* signatures|URL pattern (R-0053)|OkHttp (SigV4 own code)|pure JVM|Y/Y/Y/Y/-/Y|never log signatures|expiry|STG PRT-045|R3|A-0209, R-0053|not started
Cloud adapter: MEGA|Download engine|cloud|mega.nz links|URL pattern|MEGA SDK BSD-2 (STG, BB-L)|native|Y/Y/Y/Y/Y/Y|link key in fragment only|transfer quota|STG PRT-058|R4|A-0417, A-0418|not started
Cloud adapter: pCloud|Download engine|cloud|pcloud links|URL pattern|pCloud Java SDK Apache-2.0 (STG)|Android|Y/Y/Y/Y/-/Y|OAuth|—|STG PRT-060|R4|A-0420|not started
RTSP / ONVIF recorder|Download engine|:media recorder (future)|rtsp://, ONVIF WS-Discovery|SDP|Media3 RTSP (Apache-2.0) [EXO RTSP support]|Android; LAN permission at target 37|Y/Y/Y/-/Y/-|camera credentials in vault|recording workflow, not file retrieval (§4.5)|Directive §5.2, §11.6|R4|A-0176, S-0084|not started
Icecast / SHOUTcast recorder|Download engine|:streams (future)|pls/m3u radio streams, ICY|ICY headers|own code on OkHttp|pure JVM|Y/Y/Y/-/-/-|—|endless body: needs duration or size limit|Directive §5.2|R3|A-0217|not started
RTMP / SRT / RIST recorder|Download engine|:media (future)|rtmp(s)://, srt://, rist://|URL scheme|LGPL FFmpeg build (ADR-011) / libsrt MPL-2.0 / librist (licence not read)|native|Y/-/Y/-/-/-|RTMPE excluded (B-0429)|real-time only|Directive §5.2|R4|A-0177|not started
Extractor Pack bridge (yt-dlp)|Extractor plug-in host|plugin-host + separate GPL pack APK|page URLs of supported sites|pack 'extract' contract (API §3)|yt-dlp Unlicense (LICENSE read); Chaquopy MIT (LICENSE read)|separate APK, own UID (ADR-009)|Y/Y/-/-/-/-|signing-certificate check before binding; cookies per origin with consent; no challenge solvers (B-0278/B-0279 EXCLUDED)|held for counsel (ADR-010)|ADR-009, ADR-010; AR-01|R4|B-0273, B-0274, B-0283|not started
Plug-in sandbox (T2 JS plug-ins)|Extractor plug-in host|plugin-host + :sandbox isolatedProcess|plug-in declared identifiers|capability registration|QuickJS-NG MIT (LICENSE read)|isolatedProcess|Y/Y/-/-/-/-|no network/file access of its own; per-call time/memory limits (ADR-012)|third-party plug-ins must not add circumvention (Circumvention_Exclusions §4 document-level)|ADR-012; Directive §12.3|R4|A-0406, B-0283|not started
Browser media sniffer|Browser resource adapter|:browser (pf-r1b-browser)|browser resource types (BRR registry)|MIME-then-extension classification; manifest grouping|own code; WebView|process :browser|Y/Y/-/-/-/-|cookies cross only per origin with consent|service-worker coverage unknown (S5)|ADR-008; BCD|R1b|B-0197, B-0198|in development (MediaClassifier, Sniffer, ManifestInspector; JVM tests in branch)
DRM / protection classifier (7-class)|Detector|:browser logic + :streams-core drm|EME key systems, ContentProtection, EXT-X-KEY|signal table (DRM, ENCRYPTION registries)|own code|pure JVM|Y/Y/-/-/-/-|refusal by default (NFR-LEG-01)|signal list UNVERIFIED until S5|D-105 (b); MAS §8|R1b|B-0425, B-0427|in development (DrmClassificationTest, ProtectionClassifier)
Storage backend: direct file / MediaStore / SAF|Storage adapter|storage (ADR-006)|destinations|—|platform|Android 8+ (API 26)|-/-/Y/-/-/-|path containment; IS_PENDING until verified|SAF cannot grant Download root (SA AD13)|ADR-006|R1a|C-0271, R-0109|in development (r1a-engine Publisher)
Processing: Media3 Muxer / Transformer|Processing engine|:media (ADR-011)|MP4 output from supported codecs|container inspection|Media3 Apache-2.0 (LICENSE read)|Android; MediaCodec hardware|-/Y/-/-/Y/Y|runs in :media process with mediaProcessing FGS|MP4 breadth UNVERIFIED (S11)|ADR-011; MAS §5|R2a|B-0526, B-0376|not started
Processing: MediaExtractor / MediaCodec (platform)|Processing engine|:media|platform-supported containers/codecs (AND)|MediaExtractor track formats|platform|Android API 26+|Y/Y/-/-/Y/-|—|device-dependent codec set|AND|R2a|B-0200|not started
Processing: LGPL FFmpeg build (optional module)|Processing engine|:media optional split APK|MKV/TS/WebM remux, subtitle mux, audio extraction|libavformat probe|FFmpeg LGPL-2.1+ (LICENSE.md read; GPL parts excluded)|native, 16 KB alignment, signed split APK|Y/Y/-/-/Y/Y|native code on untrusted input in :media only|never --enable-gpl / --enable-nonfree (ADR-011)|ADR-011|R2a|B-0368, B-0526, X-0013|not started
Processing: GStreamer (evaluated, not chosen)|Processing engine|—|—|—|GStreamer LGPL-2.1 (LICENSE read)|native, large|-/-/-/-/-/-|—|not chosen: ADR-011 picks Media3 + LGPL FFmpeg; kept for §10 evaluation record|ADR-011|Unscheduled|—|evaluated only
Processing: archive extraction|Processing engine|pipeline (:media process)|ZIP, 7z, RAR, TAR, GZ, BZ2, XZ, ZST, LZ4, CAB, ISO (per ARCHIVE registry)|archive signatures|Apache Commons Compress (Apache-2.0, LICENSE read); libarchive (BSD-2 most files, COPYING read); 7-Zip-JBinding (LGPL-2.1 + unRAR restriction, License.txt read); junrar (UnRAR licence: decode only, LICENSE read)|pure JVM (Commons Compress) or native (libarchive/7-Zip-JBinding)|Y/Y/-/-/Y/Y|path containment, size/count/ratio limits (SA §9.3, D-093 (2) defaults)|RAR5 decode library choice open (SA §11 L-18)|SA §9.3|R3|B-0520, B-0108, B-0086|not started
Processing: hash / integrity verifier|Processing engine|engine-core|MD5, SHA-1, SHA-256, SHA-512, CRC32; Metalink pieces|—|platform MessageDigest|pure JVM|-/-/-/-/-/Y|constant-time compare not needed (public hashes)|—|SA §9.4|R1a|A-0094, A-0093, B-0496|implemented, JVM-tested (checksums test in r1a-engine LogicTest)
Processing: subtitle converter|Processing engine|pipeline|SRT, WebVTT, TTML, SSA/ASS, SBV, LRC|text parse|own code (MAS SB-2)|pure JVM|Y/Y/-/-/Y/Y|text only|bitmap subtitles (PGS/VobSub/DVB) need OCR: not planned|MAS §6|R4 (proposed R2a for listing)|B-0353, B-0349|not started
Processing: thumbnail generator|Processing engine|:media|video/image files|MediaMetadataRetriever / ImageDecoder|platform|Android|-/-/-/-/Y/-|decode untrusted media in :media process|codec-dependent|AND|R2b|C-0012|not started
Processing: metadata extractor|Processing engine|:media / discovery|EXIF, ID3, MP4 tags, PDF info|container parse|metadata-extractor (Apache-2.0, LICENSE read); platform MediaMetadataRetriever|JVM / Android|Y/Y/-/-/-/-|privacy: EXIF GPS shown, never uploaded|—|R-0102|R3|R-0102, B-0406|not started
DRM test lab: Clear Key content generator|DRM lab|test infrastructure (CI, never in the product APK)|own test media|—|Shaka Packager (BSD-3, LICENSE read) run in CI to create CENC/cbcs Clear Key test streams with project keys|CI only|-/-/-/-/-/Y|keys generated per test run, never shipped|lab only; no third-party content|DRM_RESEARCH_ARCHITECTURE|R4|—|not started
DRM test lab: licence-server simulator|DRM lab|test infrastructure (local JVM server)|Clear Key licence requests (JSON kids/keys) [K]|—|own code (W3C Clear Key JSON format) + MockWebServer (OkHttp, Apache-2.0)|JVM / emulator|-/Y/-/-/-/Y|serves only project test keys; refuses unknown KIDs|renewal/expiry simulation only|DRM_RESEARCH_ARCHITECTURE|R4|—|not started
DRM test lab: vendor developer environment connector|DRM lab|test harness|Widevine/PlayReady licensed test channels|—|vendor agreements required|device|-/Y/-/-/-/Y|only through vendors' legitimate developer programmes; no key access|Requires Authorized Authentication (vendor)|Directive §7.4|Unscheduled|—|not started
"""

# Archive extraction details: format name (data_formats) | encryption | multi-volume | library candidates | extraction release | limits note
ARCHIVES = r"""
ZIP|ZipCrypto, WinZip AES|split .z01/.zip|Commons Compress; libarchive; 7-Zip-JBinding|R3|ZIP64 sizes; central-directory vs local-header mismatch; bomb ratio limit
ZIPX|WinZip AES|yes|7-Zip-JBinding (methods LZMA, PPMd, XZ, Zstd) [K]|R3|methods beyond Deflate need native code [K]
RAR|RAR3 AES-128, RAR5 AES-256 (header encryption possible)|.partN.rar / .r00|junrar (RAR4 decode only, UnRAR licence); 7-Zip-JBinding (RAR5, unRAR restriction)|R3|UnRAR licence forbids re-creating RAR compression (LICENSE read)
7-Zip|AES-256 (optional header encryption)|.7z.001|Commons Compress (7z support); 7-Zip-JBinding|R3|solid archives need sequential decode (memory)
TAR|none|no|Commons Compress; libarchive|R3|symlink and hardlink entries: refuse links leaving the folder
GZIP|none|no|platform java.util.zip|R2a|single stream; no names in payload (name from header field FNAME)
TAR+GZIP|none|no|Commons Compress|R3|as TAR
BZIP2|none|no|Commons Compress|R3|—
TAR+BZIP2|none|no|Commons Compress|R3|as TAR
XZ|none|no|xz-java (0BSD-style permission, COPYING read)|R3|memory limit per decoder
TAR+XZ|none|no|xz-java + Commons Compress|R3|as TAR
Zstandard|none|no|zstd-jni (BSD-2, LICENSE read) native; Commons Compress wrapper|R3|window size limit
Unix compress|none|no|Commons Compress (Z)|R3|—
Lzip|none|no|libarchive [K]|Unscheduled|no pure-Java decoder verified
LZMA alone|none|no|xz-java (LZMA)|R3|—
LZMA2 (raw)|n/a|n/a|inside xz/7z only|R3|not a standalone container
LZO (lzop)|none|no|libarchive [K]|Unscheduled|—
LZ4 frame|none|no|Commons Compress (lz4 framed)|R3|—
Microsoft Cabinet|none|multi-cabinet|libarchive; 7-Zip-JBinding|R3|—
ARJ|ARJ garble|yes|Commons Compress (read-only ARJ); 7-Zip-JBinding|Unscheduled|legacy
ACE|ACE encryption|yes|none safe: unacev2 CVE-2018-20250 [K]|Not scheduled|identification only; no extraction (security)
ARC (SEA)|none|no|none verified|Unscheduled|identification only
CPIO|none|no|Commons Compress|R3|device files refused
Unix ar|none|no|Commons Compress|R3|—
ISO 9660 image|none|no|libarchive; 7-Zip-JBinding|R3|Joliet / Rock Ridge names
UDF image|none|no|7-Zip-JBinding [K]|Unscheduled|—
Compiled HTML Help|none|no|7-Zip-JBinding (CHM) [K]|Unscheduled|contains HTML/JS: never rendered unsandboxed
Brotli stream|none|no|Brotli decoder (MIT) [K]|R2a (HTTP content decoding, STG PRT-005)|no signature: only by Content-Encoding
LHA / LZH|none|no|Commons Compress? (not verified) / 7-Zip-JBinding|Unscheduled|—
StuffIt|none|yes|none verified|Unscheduled|identification only
XAR|none|no|libarchive|Unscheduled|—
Windows Imaging (WIM)|none|split .swm|7-Zip-JBinding; libarchive [K]|Unscheduled|—
SquashFS|none|no|libarchive? (not verified) / 7-Zip-JBinding [K]|Unscheduled|—
ALZip / EGG|ALZ/EGG encryption|yes|none verified|Unscheduled|regional format
Zoo|none|no|none verified|Unscheduled|legacy
PAR2 recovery set|n/a (repair data)|n/a|par2cmdline GPL-2.0 excluded from core (STG PRT-034)|Unscheduled|repair needs a non-GPL implementation
Split / multi-volume archive parts|per container|yes|per container library|R3|all parts must be present; order by name pattern
Self-extracting archive|per container|per container|per embedded container|R3|never execute; extract embedded payload only
"""

# Specialized categories: name | directive | member formats (data_formats category codes or names) | why a specialised adapter | Android/library notes | value | release | fdb ids
SPECIALIZED = r"""
Android packages (APK/AAB/APKS/XAPK/APKM/OBB)|§3.13|PKG: Android rows|identify, show package name/version/signature, verify APK Signing Block, never auto-install|PackageManager.getPackageArchiveInfo for APK [K]; split sets need PackageInstaller sessions|High|R2a (identify), R1a (B-0587 install with user confirmation exists)|B-0587, B-0588, B-0589, R-0098
Apple packages (IPA/PKG/DMG)|§3.13|PKG: Apple rows|identify and preserve; cannot install on Android|ZIP/XAR/UDIF parsing|Low|R3|R-0098
Windows packages (EXE/MSI/MSIX/APPX/bundles)|§3.13|PKG: Windows rows|identify, read version resources/manifests, never execute|PE parsing own code [K]|Medium (users fetch installers for PCs)|R3|R-0098
Linux packages (DEB/RPM/AppImage/Flatpak/Snap)|§3.13|PKG: Linux rows|identify, read control/spec metadata|ar/cpio/SquashFS parsing|Low|R3|R-0098
Java archives (JAR/WAR/EAR)|§3.13|PKG: Java rows|identify via manifest|ZIP|Low|R3|R-0098
Disk images and virtualization|§3.14|DSK rows, ISO, UDF, DMG|identify; large-file handling (FAT32 4 GiB limit, SA §8.2 step 5); optional listing|libarchive / 7-Zip-JBinding for ISO listing|Medium|R3|R-0100
3D, CAD and design files|§3.15, §11.1|3D rows|identify; preview only with a safe viewer (none planned)|no Android CAD libraries chosen|Low|R3|R-0094
Scientific and research formats|§3.16, §11.2|SCI rows|identify; header peek by Range (Parquet footer, HDF5 superblock) to show dataset summary before download|jHDF MIT (LICENSE read), netcdf-java BSD-3 (LICENSE read), nom-tam-fits public domain (LICENSE read)|Medium (research users; NEW category 'Research, education and open-data sources' exists)|R3|R-0091, R-0092, R-0093
Medical imaging (DICOM/NIfTI/NRRD)|§3.18, §11.2|SCI medical rows, MED rows|identify; privacy-sensitive (patient data in headers): never upload metadata|dcm4che MPL-1.1/GPL/LGPL tri-licence (LICENSE.txt read: MPL 1.1 text)|Low-Medium|R3|R-0093
Game and multimedia assets|§3.17, §11.3|GAM rows|identify container family; no unpacking of proprietary game archives by default|no libraries chosen|Low|R3|R-0100
Database files|§3.18|DB rows|identify; never open writable; SQLite header page size and app id|platform SQLite (read-only open in :media)|Low|R3|R-0095
Backup files|§3.18|DB backup rows|identify (Android backup header)|—|Low|R3|R-0100
Configuration and log files|§3.18|DOC config/log rows|identify as text; charset detection|juniversalchardet (MPL-1.1/GPL/LGPL tri-licence, LICENSE read) or ICU4J (Unicode licence, LICENSE read)|Low|R3|R-0099
Font files|§3.18|FNT rows|identify; optional preview|platform Typeface (sandboxed :media)|Low|R3|R-0088
Firmware packages|§3.18|FW rows, Android OTA|identify; integrity check against vendor hash; never flash|—|Medium (power users)|R3|R-0100
e-learning packages (SCORM, IMS CC, cmi5, H5P)|§3.18, §11.4|ELN rows|identify by imsmanifest.xml inside ZIP; list course structure; open locally only in a sandbox (not planned)|ZIP + XML|Medium (education)|R3|R-0084
Geo-spatial and GIS data|§3.18|GIS rows|identify; Range-friendly formats (COG, PMTiles) allow partial fetch|—|Medium|R3|R-0100
CAD interchange formats (STEP/IGES/DXF/IFC)|§3.18|3D CAD rows|as 3D|—|Low|R3|R-0094
Digital preservation formats (PDF/A, FFV1/MKV, BagIt, WARC, ARC, OCFL, CAR)|§3.18|PRS rows, PDF/A, WARC|identify; verify fixity (BagIt manifests, WARC digests, CAR CIDs)|own code|Medium (archivists)|R3|R-0101
Surveillance and professional video (ONVIF, RTSP, NVR exports, DAV, broadcast formats)|§11.6|NVR rows, MXF, GXF, ProRes, DPX|recording workflow (RTSP), identification of NVR exports|Media3 RTSP; ONVIF needs SOAP client (none chosen)|Medium|R4|A-0176, S-0084
Photography and graphics (RAW, vector, design, image sequences)|§11.1|RAW, IMG rows|identify; EXIF; thumbnails from embedded JPEG previews|metadata-extractor Apache-2.0 (LICENSE read)|Medium|R3|R-0102, B-0457
Educational content (courses, attachments, captions, transcripts)|§11.4|ELN, EBK, SUB rows|course-resource acquisition via authorised sessions only|Extractor Pack for supported sites (R4)|Medium|R4|B-0349, B-0350
Network storage (WebDAV, SMB, SFTP, NFS, cloud)|§11.5|protocol rows|protocol adapters (ADAPTER registry)|see PROTOCOL registry|High|R2a–R4|A-0166, A-0170, A-0171, A-0172
"""

def table(raw, n):
    out = []
    for line in raw.strip().splitlines():
        if not line.strip() or line.startswith('#'):
            continue
        p = [x.strip() for x in line.split('|')]
        if len(p) != n:
            raise ValueError('%d!=%d %s' % (len(p), n, line))
        out.append(p)
    return out

if __name__ == '__main__':
    print(len(table(ADAPTERS, 14)), len(table(ARCHIVES, 6)), len(table(SPECIALIZED, 8)))
