# -*- coding: utf-8 -*-
"""Candidate-library facts for MASTER_DEPENDENCY_AND_LICENSE_REPORT (AR-06 dependency governance).
licence_spdx is the reading of the LICENSE text fetched verbatim (lic_results.txt); last-commit date from a blobless git clone (meta_results.txt).
Columns: key | role in PowerFast | licence (SPDX reading of the verbatim file) | copyleft / obligation | closed-core use (SA DR7, D-076) | Android support | native code | size note | decision state | replacement strategy"""
LIBS = r"""
okhttp|HTTP/1.1, HTTP/2 transport (protocol-http)|Apache-2.0|attribution + NOTICE|Yes|JVM/Android (used in r1a-engine; JVM-tested)|No|not measured|In use on branches (ADR-002)|Platform HttpURLConnection / Cronet
media3|HLS/DASH/SS parsing, extractors, Muxer/Transformer|Apache-2.0|attribution|Yes|Android library (minSdk per release [K])|No (MediaCodec)|not measured|Proposed (ADR-011; S11)|own parsers + LGPL FFmpeg
libtorrent|BitTorrent engine|BSD-3-Clause|attribution|Yes|native via wrapper|Yes (16 KB alignment duty)|not measured|Proposed (ADR-007; S3)|—
jlibtorrent|Java/JNI wrapper of libtorrent|MIT|attribution|Yes|Android natives (BB-L: API 26+, 16 KB support stated)|Yes|not measured|Primary candidate (S3)|libtorrent4j
libtorrent4j|Java/JNI wrapper of libtorrent|MIT|attribution|Yes|Android natives (16 KB status UNKNOWN)|Yes|not measured|Fallback (S3)|jlibtorrent
ffmpeg|Remux/demux/decode for containers Media3 lacks|LGPL-2.1-or-later (GPL parts optional)|LGPL: dynamic linking, publish source + configure line; never --enable-gpl / --enable-nonfree|Yes, LGPL build only (ADR-011)|native, own build (NDK r28+)|Yes|large per ABI [K]|Proposed optional module (R2a)|Media3 only (reduced coverage)
commons-net|FTP/FTPS, NNTP primitives|Apache-2.0|attribution + NOTICE|Yes|pure Java|No|small [K]|Proposed (R2a)|own FTP client
sshj|SFTP/SCP|Apache-2.0|attribution + NOTICE|Yes|pure Java (needs BouncyCastle [K])|No|medium [K]|Proposed (R2a, ≥ 0.38.0 Terrapin fix per STG)|JSch forks [K]
smbj|SMB2/3|Apache-2.0 (LICENSE_HEADER read; no LICENSE file at repo root; POM licence not checked)|attribution|Yes (confirm POM licence, Implementation_Dependencies L-7)|pure Java|No|small [K]|Open (R3)|jcifs-ng (LGPL)
jcifs-ng|SMB alternative|LGPL-2.1|LGPL obligations (replaceable library)|Conditional (dynamic linking / replaceability on Android is a counsel question)|pure Java|No|small [K]|Alternative only|smbj
sardine-android|WebDAV client|Apache-2.0|attribution|Yes|Android (OkHttp-based)|No|small|Candidate (R3) — last commit 2024-02-14: maintenance risk|own PROPFIND client on OkHttp
adblock-rust|Filter-list ad blocking (R2)|MPL-2.0|file-level copyleft: publish modified files|Yes (ADR-018)|native via own JNI wrapper|Yes|medium [K]|Proposed (R2)|own hosts matcher (R1)
appauth|OAuth 2.0 PKCE for cloud adapters|Apache-2.0|attribution|Yes|Android (Custom Tabs)|No|small|Candidate (R4)|own OAuth code
zxing|QR intake|Apache-2.0|attribution|Yes|pure Java|No|small|Candidate|ML Kit (proprietary, Play services)
conscrypt|TLS provider for old Android (FR-039)|Apache-2.0|attribution|Yes|native|Yes|medium [K]|Undecided (need not shown)|platform TLS
tus-java-client|Resumable upload (R-0061)|MIT|attribution|Yes|pure Java (Android per README, STG)|No|small|Not scheduled|own tus client
commons-compress|ZIP/7z/TAR/GZ/BZ2/XZ/LZ4/ARJ/CPIO/ar extraction|Apache-2.0|attribution + NOTICE|Yes|pure Java (some codecs need xz-java / zstd-jni)|No|medium [K]|Candidate (R3 archive library decision, SA §11 L-18)|libarchive
xz-java|XZ/LZMA decoding|0BSD-style permission (COPYING read)|none beyond the notice|Yes|pure Java|No|small|Candidate (R3)|libarchive
zstd-jni|Zstandard|BSD-2-Clause|attribution|Yes|native (JNI)|Yes|small|Candidate (R3)|aircompressor (pure Java) [K]
junrar|RAR (v4) decoding|UnRAR licence (freeware; cannot be used to re-create RAR compression)|keep UnRAR notice; no RAR encoder|Yes for decoding (licence read)|pure Java|No|small|Candidate (R3)|7-Zip-JBinding (RAR5)
7zipjbinding|7z/RAR5/many formats via 7-Zip|LGPL-2.1-or-later + unRAR restriction (License.txt read)|LGPL obligations; unRAR restriction|Conditional (LGPL native; counsel)|native per ABI|Yes|large [K]|Candidate (R3)|Commons Compress + junrar
libarchive|Archive reading (many formats)|BSD-2-Clause for most files; some files CC0/OpenSSL/Apache-2.0 (COPYING read)|attribution|Yes|native (Android build needed)|Yes|medium [K]|Candidate (R3)|Commons Compress
tika|Detection data source (MIME/globs/magic rules)|Apache-2.0|attribution + NOTICE for reused data|Yes (data only; the Tika runtime is not used on Android)|data file only|No|n/a (data)|Used as research source (SRC-01001)|libmagic data
mime-db|MIME/extension data source|MIT|attribution|Yes (data)|data file only|No|n/a|Used as research source (SRC-01002)|IANA registry direct
file|libmagic rule data (long tail)|BSD-2-Clause-style (COPYING read)|attribution|Yes (data; converted subset)|data only|No|n/a|Candidate for R3 rule packs (R-0100)|Tika data
metadata-extractor|EXIF/XMP/ID3 metadata|Apache-2.0|attribution|Yes|pure Java|No|medium|Candidate (R3)|platform ExifInterface
juniversalchardet|Charset detection for text formats|MPL-1.1 OR GPL-2.0-or-later OR LGPL-2.1-or-later|choose MPL-1.1 (file-level copyleft)|Yes under MPL-1.1|pure Java|No|small|Candidate (R3)|ICU4J
jsoup|HTML parsing (page scans, JSON-LD/OpenGraph)|MIT|attribution|Yes|pure Java|No|small|Candidate (R2b)|platform XmlPullParser
yt-dlp|Site extraction in the separate Extractor Pack|Unlicense (public domain dedication)|none (binaries GPLv3+ per BC C11)|Separate pack only (ADR-009)|via Chaquopy (Python)|via Python runtime|large (pack)|Proposed (R4; counsel S12)|—
streamlink|Research reference for stream plugins|BSD-2-Clause|attribution|Reference only (Python)|not on Android|n/a|n/a|Reference (Directive §17)|—
aria2|Research reference (multi-source/Metalink)|GPL-2.0-or-later (+ OpenSSL exception file)|strong copyleft|No (closed core, DR7)|native|Yes|n/a|Reference only|own engine
bento4|Research reference (MP4/DASH tools)|GPL-2.0 or non-GPL commercial licence from Axiomatic Systems (Documents/LICENSE.txt read at re-check; full text stored)|strong copyleft unless commercial licence|No (closed core) unless licensed|native|Yes|n/a|Reference only|Shaka Packager (BSD-3) for test content
gpac|Research reference (MP4Box)|LGPL-2.1|LGPL obligations|Conditional|native|Yes|large|Reference only|Media3 + FFmpeg
mkvtoolnix|Research reference (Matroska)|GPL-2.0 [K] (repository moved off GitHub; licence not read)|strong copyleft [K]|No|desktop|Yes|n/a|Reference only|Media3 Matroska extractor; FFmpeg
mediainfolib|Media inspection reference / candidate|BSD-2-Clause|attribution|Yes|native (Android build exists [K])|Yes|medium [K]|Candidate for inspection (R2a, S11 comparison)|MediaExtractor + Media3
gstreamer|Processing framework (evaluated)|LGPL-2.1|LGPL obligations|Conditional|native (Android SDK exists [K])|Yes|very large [K]|Not chosen (ADR-011)|Media3 + LGPL FFmpeg
curl|Long-tail protocols (libcurl)|curl licence (MIT/X-style)|attribution|Yes|native|Yes|medium|Candidate (STG PRT-022/023)|own adapters
rclone|Universal cloud backend (reference / external)|MIT|attribution|Yes|Go binary (gomobile) [K]|Yes|large [K]|Reference / external app (STG PRT-048)|official cloud APIs
shaka-player|Research reference for DRM/key-system handling (JS)|Apache-2.0|attribution|Reference only|n/a (browser JS)|n/a|n/a|Reference (SRC-01005)|—
shaka-packager|Creates Clear Key/CENC test content for the DRM lab (CI only)|BSD-3-Clause|attribution|Yes (CI tool, not shipped)|not on device|n/a|n/a|Proposed for lab CI (R4)|Bento4 (GPL; excluded)
libsrt|SRT protocol|MPL-2.0|file-level copyleft|Yes (MPL)|native|Yes|small [K]|Candidate (R4)|FFmpeg's libsrt binding
librist|RIST protocol|BSD-2-Clause [K] (hosted on code.videolan.org; licence not read)|attribution [K]|Probably yes [K]|native|Yes|small [K]|Candidate (R4) — licence to be read|FFmpeg librist binding
mp4parser|MP4 box parsing (Java)|Apache-2.0|attribution|Yes|pure Java|No|small|Candidate for MP4 inspection — last commit 2022-04-26: maintenance risk|Media3 container parsing
jvm-libp2p|IPFS/libp2p (native node research)|MIT or Apache-2.0 (dual; LICENSE-MIT and LICENSE-APACHE present)|attribution|Yes|JVM (Android feasibility NOT INVESTIGATED)|No|large [K]|Research (R4+; STG PRT-037 native node restricted)|HTTP gateways + CAR verification
dcm4che|DICOM toolkit|MPL-1.1 (LICENSE.txt read: MPL-1.1 text with an unfilled 'Alternatively…' template; the MPL/GPL/LGPL tri-licence is [K], not in the file)|file-level copyleft (MPL-1.1)|Yes under MPL-1.1 (confirm)|pure Java (large)|No|large [K]|Candidate (R3) — header peek can be own code instead|own DICM header reader
commons-imaging|Image metadata/format reading|Apache-2.0|attribution|Yes|pure Java (uses java.awt in places [K])|No|medium|Candidate (R3)|metadata-extractor
pdfbox|PDF structure validation|Apache-2.0|attribution|Yes|Android port exists (PdfBox-Android) [K]|No|large|Candidate (R3) for PDF trailer/structure check only|own %PDF/xref check
quickjs-ng|JS engine for T2 plug-ins (sandbox)|MIT|attribution|Yes|native|Yes|small|Proposed (ADR-012, R4)|—
chaquopy|Python runtime for the Extractor Pack|MIT|attribution|Pack only|Android (Gradle plugin)|Yes|large|Target runtime (S4)|youtubedl-android (GPL)
nanohttpd|Local test servers (rig)|BSD-3-Clause|attribution|Test only|pure Java|No|small|Test infra option — last commit 2019-07-03: unmaintained|MockWebServer
mockwebserver|Local test servers (rig, DRM licence simulator)|Apache-2.0|attribution|Test only|JVM|No|small|In use in tests (OkHttp project)|—
jhdf|HDF5 header peek|MIT|attribution|Yes|pure Java|No|small|Candidate (R3)|own superblock reader
netcdf-java|NetCDF/GRIB reading|BSD-3-Clause|attribution|Yes|pure Java (large)|No|large|Candidate (R3)|own CDF header reader
nom-tam-fits|FITS header reading|Unlicense (public domain dedication)|none|Yes|pure Java|No|small|Candidate (R3)|own header reader
webrtc-android|WebRTC stack (own sessions only)|Apache-2.0|attribution (+ upstream libwebrtc BSD [K])|Yes|native|Yes|large|Research (Unscheduled)|—
icu4j|Charset detection, locale names for track languages (AR-07)|Unicode License v3|attribution|Yes|pure Java (platform android.icu exists from API 24 [K])|No|large|Prefer platform android.icu (no dependency)|platform android.icu
"""

def table():
    out = []
    for line in LIBS.strip().splitlines():
        p = [x.strip() for x in line.split('|')]
        if len(p) != 10:
            raise ValueError(line)
        out.append(p)
    return out
