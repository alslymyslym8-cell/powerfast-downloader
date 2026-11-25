# Implementation Status Report — `:discovery` (D-105 R1a placement (a))

Date: 2026-11-25 (first issue 2026-11-19). Branch `discovery-fix`. Scope: Universal Resource
Discovery Engine core (Directive §2, §12, §13, §18, §21, §22). This report covers this module only.

## Status rule (Decision D-107 (2))

* **Fully Supported** needs the capability's functional tests to pass on an emulator or a device.
  No emulator or device run exists for this module. **Nothing in this report, in the registries or
  in the built-in adapters is Fully Supported.**
* JVM unit tests in CI cap a capability at **Partially Supported**, and only where a test exercises
  the item itself.
* An identification needs a source as well as a test. A signature rule with no primary source is
  unverified (evidence class F); the test of such a rule proves the matcher, not the rule.

The 2026-11-19 issue of this report did not follow this rule. It is corrected here after the
independent review of the D-105 deliverables (findings H-1, H-2 and M-4) and its fix log.

## Test evidence

CI (GitHub Actions, step "Discovery engine tests (:discovery, D-105)", `./gradlew :discovery:test`):
**1197 tests run, 1197 passed, 0 failed, 0 skipped** on branch `discovery-fix`. The 1186 tests of
the first issue (run https://github.com/alslymyslym8-cell/powerfast-downloader/actions/runs/44464971173,
commit 92ad0de) all still pass; 11 were added. These are JVM tests only: no emulator, no device.

| Test class | Tests | What it proves |
|---|---|---|
| SignatureCoverageTest | 939 | the matcher: each of the 470 signature rules matches bytes synthesised from it and yields a content-verified candidate (470); each rule refuses truncated input and says NO_MATCH on a complete short file (464 rules with head clauses); masks, search windows, tail rules, zero input, partial PNG prefix. The bytes come from the rule itself, so this does not prove that a rule is right for its format; the `source` column does that |
| TextSniffTest | 65 | 59 text samples (manifests, playlists, subtitles, markup, JSON family, line formats), BOM/UTF-16, binary rejection, truncated UTF-8, root-element and JSON prefix parsing |
| StructuralDetectionTest | 52 | real ZIPs built with java.util.zip: OOXML (docx/xlsx/pptx/3mf/vsix/xps/opc), ODF (odt/ods/odp/odg/other), EPUB, ORA, KRA, APK, AAB, APKS, XAPK, APKM, IPA, MSIX, MSIX bundle, JAR, WAR, EAR, CBZ, NPZ, KMZ, USDZ, SCORM, IMS, IMSCC, plain ZIP; APK vs ZIP vs DOCX; central directory from tail bytes; caller entry lists; UTF-8 names; corrupt central directory; PE EXE/DLL/MS-DOS; Java class vs Mach-O fat; binary STL; H.264/H.265 Annex B; AV1; TAR; ISO 9660 |
| ContentDispositionTest | 31 | RFC 6266/8187: types, tokens, quoted escapes, `filename*` UTF-8/Latin-1/language, precedence, broken encodings, missing type, duplicates, unterminated quotes, raw UTF-8, path traversal, sanitising, extensions, media types |
| IdentificationPipelineTest | 21 | extensionless files, wrong extension, MIME lies, compatible ISOBMFF brands, HTML instead of MP4 (captive portal), landing/404/403 pages, unknown bytes, declared-only, disagreeing metadata, unconfirmed declarations, extension-only formats, TIFF→NEF and RAR→CBR refinement, complete ZIP listing disproving `.docx`, truncated input, failing detector |
| UrlResolverTest | 19 | AWS V4/V2, CloudFront (Expires and Policy), Azure SAS, GCS V4/V2, Akamai, Google Video, nginx, generic tokens, expiry with a fixed clock, session/credential URLs, CDN hosts, manifest patterns, magnet v1/v2/hybrid/invalid, ed2k, data, blob, IPFS, real-time schemes |
| RegistryConsistencyTest | 19 | registry versions, sizes, Directive §3.1–3.18 coverage, honest statuses, detection methods = code, mirrors, parent chains, DRM IDs = DASH-IF values, parser and loader error handling, exact §22/§7.5 labels. New: every signature rule records its source; class F rules are never strong; a format's detection status follows its sourced basis; nothing claims Fully Supported; a protocol or encryption detection claim needs a test that names it |
| UnverifiedRuleTest | 6 | an unverified rule alone gives Probable, never Identified; an independent signal lifts the cap; a verified rule for the same format corroborates; an unverified child does not displace a verified parent; unverified content raises no extension or MIME conflict; verified rules keep their strength |
| ManifestInspectionTest | 11 | HLS master/media/live/VOD/truncated/LL-HLS/byte ranges/mixed tags/attribute lists, DASH static/dynamic/low-latency/ContentProtection, Smooth Streaming, HDS, URL-only manifest |
| AdapterRegistryTest | 10 | built-ins honest, all rejection rules, dependency downgrade, graceful failure, untrusted redaction, engine selection, refusals (DRM, 401, Clear Key, expired signature), separate capabilities |
| ProtectionTest | 9 | each of the seven §7.5 classes, priority and coexistence, metadata-only scanning |
| DiagnosticReportTest | 9 | every report field, container guesses, identified/manifest/HTML/protocol reports, ISO needing more bytes, JSON writer/parser, byte helpers |
| RedactionTest | 6 | sensitive headers and parameters, URL/free-text redaction, no secret anywhere in a full report |

All fixtures are synthetic bytes built in code; no third-party or copyrighted media is used.

## Signature sourcing (review D105 H-1)

Each of the 470 rules in `signatures.csv` now has `verified`, `evidence_class` and `source`. The
rules were checked against Apache Tika `tika-mimetypes.xml` (@6ef8f50), libmagic `magic/Magdir`
(file/file @bbffb78) and primary sources read verbatim. A source counts only when one source entry
carries every clause of the rule.

| Evidence class | Rules | Meaning |
|---|---|---|
| A | 23 | primary specification or official registry: MP4RA brand and box registry (19), RFC 1952 (1), AppImage specification (2), Parquet format specification (1) |
| C | 394 | Apache Tika, libmagic, or the format owner's own code (Apache Arrow, Godot), read verbatim. 28 of them add bytes to a sourced rule for the same format (`narrows <ref>`) |
| F | 53 | no primary source found: `verified = false` |

The D-105 sourcing list (`DISCOVERY_SIGNATURE_SOURCING_D105.csv`, as re-run on 2026-11-25) marks 143
rules as unsourced or partly sourced. 90 of them now have a source; 53 stay unverified:

`ftyp-hvc1 ftyp-aax ftyp-f4v ftyp-f4p ftyp-f4a ftyp-f4b riff-avix riff-qlcm bw64-wave gxf nsv-sync
y4m dts-core dts-core-le dts-14bit dtshd dtshd-substream truehd mlp tak shorten optimfrog bmp cur
rgbe pcx cfb-beta vhd-footer-tail vmdk-descriptor nrg-v2 nrg-v1 mds gpt ntfs odex nsis-marker ifc
dxf-ascii ply-crlf maya-binary maya-binary-8 netcdf-cdf5 sas7bdat dbase3 wad2 wad3 ba2 unityfs
unityweb unityraw ea-bigf ea-big4 torrent-url-list`

An unverified rule is weak evidence: weight at most 0.70; a candidate supported only by such rules
is capped at 0.79, so it is Probable at most and never Identified, until an independent signal
confirms it. The sourcing was done by the module owner and has not been re-checked by a second
reader (Research_Standards §15).

## Status by capability (Directive §22 names)

| Capability | Status | Evidence / reason |
|---|---|---|
| Format detection from content, sourced rules and detectors (417 verified signature rules, ZIP packages, binary structure, 57 text formats) | Partially Supported | tests above; JVM only; verified with synthetic fixtures only, no real-world sample corpus yet |
| Format detection resting on the 53 unverified signature rules | Unsupported as a claim. The engine reports such a match as Probable at most | no primary source (class F); UnverifiedRuleTest proves the cap, not the rules |
| Format detection from extension/MIME only (formats without content signature, e.g. Markdown) | Detection Only (confidence capped, verdict at most PROBABLE) where Apache Tika or mime-db lists the extension; Unsupported where neither does (e.g. YUV, KFX) | IdentificationPipelineTest; `extensions.csv` column `source` |
| Unknown-resource classification and diagnostic report | Partially Supported | DiagnosticReportTest, IdentificationPipelineTest |
| Content-Disposition parsing and safe file names | Partially Supported | ContentDispositionTest |
| URL classification (signed/expiring/CDN/manifest/session/credentials) | Partially Supported | UrlResolverTest |
| Magnet / ed2k / data / IPFS link parsing | Analysis Only (parsed; no acquisition) | UrlResolverTest |
| HLS / DASH / Smooth / HDS first-look analysis | Partially Supported (kind, live/VOD, low latency, counts, encryption signalling) | ManifestInspectionTest |
| Encryption/DRM classification (7 classes) | Partially Supported (signalling in the inspected bytes/text only) | ProtectionTest |
| Encryption signalling `cens`, `cbc1`, WinZip AES | Unsupported | listed in the registry; no test exercises them |
| Adapter registry, capability separation, engine selection | Partially Supported | AdapterRegistryTest |
| Download / resume over http(s) | Partially Supported by `:core` (not by this module) | `:core` EngineTest, KillResumeTest, OT-1…OT-6 are JVM tests; no emulator or device run. Resume is exercised over plain http; over TLS only the download path is. Described as adapter `core.http-segmented` |
| Format-specific download, processing, validation, playback, export | Unsupported | no implementation exists |
| Scheme recognition for FTP, FTPS, SFTP, SMB, WebDAV, file, content, magnet, ed2k, IPFS, IPNS, RTMP, RTMPS, RTSP, SRT, RIST, UDP MPEG-TS, MMS, data, blob, NNTP | Detection Only overall (detection Partially Supported; magnet, ed2k, IPFS and data are Analysis Only) | a test names the scheme (UrlResolverTest, RegistryConsistencyTest) |
| Scheme recognition for SCP, NFS, TFTP, rsync, AFP, RTP, WebSocket, Zixi, NDI, Gopher, s3, gs, icy (Icecast); HTTP/3 | Unsupported (Zixi and NDI: Requires External Dependency) | the schemes are in `protocols.csv` and the code recognises them, but no test names them |
| Commercial DRM systems (29 system IDs) | Protected / Not Downloadable | detection only; no circumvention (Directive §7.3) |
| Clear Key / W3C common PSSH | Detection Only | authorized test laboratory scheduled R4 |
| Decryption of any scheme | Unsupported | intentionally absent |

## Status changes in this issue

| Registry | Change | Count |
|---|---|---|
| `protocols.csv` detection | Fully Supported → Partially Supported | 23 |
| | Fully Supported → Unsupported (scp, nfs, tftp, rsync, afp, rtp, ws, zixi, ndi, gopher, s3, gs) | 12 |
| | Partially Supported → Unsupported (http3, icecast) | 2 |
| `protocols.csv` download and resume (http, https) | Fully Supported → Partially Supported | 4 cells |
| `protocols.csv` overall | → Unsupported (scp, nfs, tftp, rsync, afp, rtp, icecast, ws, gopher, s3, gs, http3); → Requires External Dependency (zixi, ndi) | 14 |
| `encryption_schemes.csv` detection | Fully Supported → Partially Supported | 7 |
| | Fully Supported → Unsupported (cens, cbc1, zip-aes) | 3 |
| `formats.csv` detection and overall | Partially Supported / Detection Only → Unsupported / Unsupported | 38 |
| Built-in adapter `core.http-segmented` | download and resume Fully Supported → Partially Supported | 2 |

The 38 formats: `f4v dvr-ms gxf y4m yuv aax dts dtshd truehd tak alac shorten optimfrog qcp h266-es
bmp cur pcx kfx acv flatpak snap nsis gpt nrg mdf ntfs ifc maya-binary sas7bdat ba2 unreal-pak
unity-bundle big mbtiles dbase backup-generic tiff-geotiff`.

One point differs from `STATUS_RECONCILIATION_D105.csv`: that file puts http resume at Unsupported
and https resume at Partially Supported. The `:core` tests exercise resume over plain http
(KillResumeTest) and TLS only on the download path (OT-1), so both rows are Partially Supported here
and the https row states the limit.

## Incomplete / not in this module

* Codec identification inside containers (sample entries, EBML tracks), resolution/frame-rate/bitrate
  parsing, segment URL extraction — R1b (§5.3–5.4).
* Browser resource instrumentation, network request correlation, dynamic and dependency discovery — R1b.
* OLE2 directory parsing (DOC vs XLS vs PPT vs MSI from content), DNG/vendor RAW tag parsing, ZIP64
  central directories, PIFF `uuid` and WebM `ContentEncryption` scanning.
* Integration into `:downloads` (see the architecture document §8 for the call sequence).
* The Directive §20 master registries in their final CSV/XLSX names and the support matrices are a
  separate research deliverable (D-105 (c)); this module's CSVs are their machine-readable seed.

## Dependencies and compatibility

No new dependency (Kotlin stdlib at runtime; JUnit 5 BOM already in the catalogue for tests). Pure JVM:
no Android API, no native code, no reflection, so no Android compatibility issue is expected;
not yet exercised on an emulator or a device, which is why no status above exceeds Partially Supported.
