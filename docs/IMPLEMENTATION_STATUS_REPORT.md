# Implementation Status Report — `:discovery` (D-105 R1a placement (a))

Date: 2026-11-19. Branch `r1a-discovery`. Scope: Universal Resource Discovery Engine core
(Directive §2, §12, §13, §18, §21, §22). This report covers this module only.

## Test evidence

CI (GitHub Actions, step "Discovery engine tests (:discovery, D-105)", `./gradlew :discovery:test`):
**1186 tests run, 1186 passed, 0 failed, 0 skipped**. The first green run with the complete
suite is https://github.com/alslymyslym8-cell/powerfast-downloader/actions/runs/44464971173 (commit
92ad0de); later commits on the branch run the same step.

| Test class | Tests | What it proves |
|---|---|---|
| SignatureCoverageTest | 939 | each of the 470 signature rules matches bytes synthesised from it and yields a content-verified candidate (470); each rule refuses truncated input and says NO_MATCH on a complete short file (464 rules with head clauses); masks, search windows, tail rules, zero input, partial PNG prefix |
| TextSniffTest | 65 | 59 text samples (manifests, playlists, subtitles, markup, JSON family, line formats), BOM/UTF-16, binary rejection, truncated UTF-8, root-element and JSON prefix parsing |
| StructuralDetectionTest | 52 | real ZIPs built with java.util.zip: OOXML (docx/xlsx/pptx/3mf/vsix/xps/opc), ODF (odt/ods/odp/odg/other), EPUB, ORA, KRA, APK, AAB, APKS, XAPK, APKM, IPA, MSIX, MSIX bundle, JAR, WAR, EAR, CBZ, NPZ, KMZ, USDZ, SCORM, IMS, IMSCC, plain ZIP; APK vs ZIP vs DOCX; central directory from tail bytes; caller entry lists; UTF-8 names; corrupt central directory; PE EXE/DLL/MS-DOS; Java class vs Mach-O fat; binary STL; H.264/H.265 Annex B; AV1; TAR; ISO 9660 |
| ContentDispositionTest | 31 | RFC 6266/8187: types, tokens, quoted escapes, `filename*` UTF-8/Latin-1/language, precedence, broken encodings, missing type, duplicates, unterminated quotes, raw UTF-8, path traversal, sanitising, extensions, media types |
| IdentificationPipelineTest | 21 | extensionless files, wrong extension, MIME lies, compatible ISOBMFF brands, HTML instead of MP4 (captive portal), landing/404/403 pages, unknown bytes, declared-only, disagreeing metadata, unconfirmed declarations, extension-only formats, TIFF→NEF and RAR→CBR refinement, complete ZIP listing disproving `.docx`, truncated input, failing detector |
| UrlResolverTest | 19 | AWS V4/V2, CloudFront (Expires and Policy), Azure SAS, GCS V4/V2, Akamai, Google Video, nginx, generic tokens, expiry with a fixed clock, session/credential URLs, CDN hosts, manifest patterns, magnet v1/v2/hybrid/invalid, ed2k, data, blob, IPFS, real-time schemes |
| RegistryConsistencyTest | 14 | registry versions, sizes, Directive §3.1–3.18 coverage, honest statuses, detection methods = code, mirrors, parent chains, DRM IDs = DASH-IF values, parser and loader error handling, exact §22/§7.5 labels |
| ManifestInspectionTest | 11 | HLS master/media/live/VOD/truncated/LL-HLS/byte ranges/mixed tags/attribute lists, DASH static/dynamic/low-latency/ContentProtection, Smooth Streaming, HDS, URL-only manifest |
| AdapterRegistryTest | 10 | built-ins honest, all rejection rules, dependency downgrade, graceful failure, untrusted redaction, engine selection, refusals (DRM, 401, Clear Key, expired signature), separate capabilities |
| ProtectionTest | 9 | each of the seven §7.5 classes, priority and coexistence, metadata-only scanning |
| DiagnosticReportTest | 9 | every report field, container guesses, identified/manifest/HTML/protocol reports, ISO needing more bytes, JSON writer/parser, byte helpers |
| RedactionTest | 6 | sensitive headers and parameters, URL/free-text redaction, no secret anywhere in a full report |

All fixtures are synthetic bytes built in code; no third-party or copyrighted media is used.

## Status by capability (Directive §22 names)

| Capability | Status | Evidence / reason |
|---|---|---|
| Format detection from content (470 signatures, ZIP packages, binary structure, 57 text formats) | Partially Supported | tests above; verified with synthetic fixtures only, no real-world sample corpus yet |
| Format detection from extension/MIME only (formats without content signature, e.g. YUV, KFX, Markdown) | Detection Only (confidence capped, verdict at most PROBABLE) | IdentificationPipelineTest |
| Unknown-resource classification and diagnostic report | Partially Supported | DiagnosticReportTest, IdentificationPipelineTest |
| Content-Disposition parsing and safe file names | Partially Supported | ContentDispositionTest |
| URL classification (signed/expiring/CDN/manifest/session/credentials) | Partially Supported | UrlResolverTest |
| Magnet / ed2k / data / IPFS link parsing | Analysis Only (parsed; no acquisition) | UrlResolverTest |
| HLS / DASH / Smooth / HDS first-look analysis | Partially Supported (kind, live/VOD, low latency, counts, encryption signalling) | ManifestInspectionTest |
| Encryption/DRM classification (7 classes) | Partially Supported (signalling in the inspected bytes/text only) | ProtectionTest |
| Adapter registry, capability separation, engine selection | Partially Supported | AdapterRegistryTest |
| Download / resume over http(s) | Fully Supported by `:core` (not by this module) | `:core` EngineTest, KillResumeTest, OT-1…OT-6; described as adapter `core.http-segmented` |
| Format-specific download, processing, validation, playback, export | Unsupported | no implementation exists |
| Every non-HTTP protocol (FTP, SFTP, SMB, BitTorrent, RTMP, RTSP, SRT, …) | Detection Only (scheme recognition) | protocols.csv; scheduled R2–R4 |
| Commercial DRM systems (29 system IDs) | Protected / Not Downloadable | detection only; no circumvention (Directive §7.3) |
| Clear Key / W3C common PSSH | Detection Only | authorized test laboratory scheduled R4 |
| Decryption of any scheme | Unsupported | intentionally absent |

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
not yet exercised on a device.
