# Universal Acquisition Architecture — Discovery Engine core (`:discovery`)

Scope: Directive D-105 (Universal Acquisition Master Directive, 2026-11-19), placement R1a (a):
the Universal Resource Discovery Engine core — §2 (discovery, unknown resources, URL resolver),
§12 (registries, adapter interface, plug-in architecture), §13 (discovery workflow), §18 (unknown
and emerging technologies), §21 (registry fields) and §22 (support statuses).

This document describes what exists in the repository. What does not exist yet is listed as such
in [IMPLEMENTATION_STATUS_REPORT.md](IMPLEMENTATION_STATUS_REPORT.md).

## 1. Module and boundaries

| Item | Value |
|---|---|
| Gradle module | `:discovery` (pure Kotlin/JVM, JVM 17 bytecode, ADR-001 style) |
| Runtime dependencies | none besides the Kotlin standard library |
| Project dependencies | none (it does not depend on `:core`; it *describes* the `:core` engine as an adapter) |
| I/O | none: the caller collects evidence; the module never opens sockets or files |
| Android | no Android classes; runs unchanged on Android and on the JVM |
| Entry point | `com.powerfast.discovery.DiscoveryEngine` |

```
           caller (:downloads probe, browser module, file import)
                         │  ResourceEvidence (URL, redirects, status, headers, head/tail bytes, ZIP entries)
                         ▼
 ┌─────────────────────────── DiscoveryEngine ───────────────────────────┐
 │ AdapterRegistry.runDetectors ──► extra findings (untrusted: redacted)  │
 │ ResourceIdentifier.identify                                            │
 │   ├─ UrlResolver.classify      (scheme, protocol, signed/CDN/magnet…)  │
 │   ├─ declared metadata         (Content-Type, Content-Disposition, ext)│
 │   ├─ content detectors         (signatures, ZIP packages, binary       │
 │   │                              structure, text sniffing)             │
 │   ├─ scoring + refinement      (noisy-OR, parent refinement, ranking)  │
 │   ├─ conflicts                 (ext/MIME lies, HTML instead of file…)  │
 │   ├─ ManifestInspector         (HLS/DASH/Smooth/HDS first look)        │
 │   └─ ProtectionAssessor        (7 classes of §7.5)                     │
 │ AdapterRegistry.capabilities / select   (§13 steps 8–9)               │
 │ DiagnosticReport.build                  (§2.2, §18; redacted JSON)     │
 └────────────────────────────────────────────────────────────────────────┘
                         ▼
                 DiscoveryResult(identification, capabilities, download selection, report)
```

## 2. Discovery workflow mapping (Directive §13)

| §13 step | Where |
|---|---|
| 1 Resource discovery | caller; `ResourceEvidence.source` records the origin |
| 2 Resource identification | `ResourceIdentifier.identify` |
| 3 Format identification | content detectors + declared metadata → ranked `Candidate`s, `Verdict` |
| 4 Protocol identification | `UrlResolver` + `protocols.csv` → `ResourceIdentification.protocol` |
| 5 Metadata extraction | `DeclaredMetadata`, `ManifestInfo`, ZIP listing, PE/Mach-O facts in evidence details |
| 6 Authentication assessment | HTTP 401/403/407, `WWW-Authenticate`, credentials/session/token URL kinds |
| 7 Encryption and DRM assessment | `ProtectionAssessor` (7 classes), `BinaryProtectionScanner`, manifest signals |
| 8 Capability assessment | `AdapterRegistry.capabilities` — one status per capability, kept separate |
| 9 Engine selection | `AdapterRegistry.select` → `Selected` / `NotAvailable` / `Refused` |
| 10 User permission verification | caller (UI); `Refused` results must not be overridden |
| 11–15 Acquisition, integrity, processing, storage, metadata | other modules (`:core`, `:downloads`, R1b+) |
| 16 Diagnostic logging | `DiagnosticReport` (always redacted) |

## 3. Detection pipeline (Directive §2.1)

Evidence → findings → candidates → verdict.

* **Magic bytes / binary signatures** — `SignatureMatcher` evaluates the 470 rules of
  `signatures.csv`. A rule is a conjunction of clauses `OFFSET:HEX[/MASK]`; OFFSET is a fixed offset,
  a search window `a-b`, or `-n` from the end (needs tail bytes). `??` is a wildcard byte. Results
  are MATCH, NO_MATCH, NEEDS_MORE_BYTES (input too short to decide) or PARTIAL_PREFIX (truncated input
  that matches so far). Truncated input is never a match. Every rule records its source
  (`verified`, `evidence_class`, `source`): 417 rules are verified against a primary specification,
  Apache Tika or libmagic; 53 have no primary source (class F) and count only as weak evidence (see
  Scoring).
* **Container inspection** — `ZipInspector` reads entry names from local headers (head bytes) and the
  central directory (tail bytes), never decompressing. `ZipPackageDetector` distinguishes OOXML
  (`[Content_Types].xml` + `word/`/`xl/`/`ppt/`), ODF/EPUB/OpenRaster/Krita (stored `mimetype` first
  entry), APK (`AndroidManifest.xml` + `classes.dex`/`resources.arsc`/`META-INF`), AAB
  (`BundleConfig.pb`), APKS (`toc.pb`), XAPK (`manifest.json` + `.apk`), APKM (`info.json` + `.apk`),
  IPA, MSIX/APPX(bundle), JAR/WAR/EAR, 3MF, VSIX, XPS, CBZ, NPZ, KMZ, USDZ, SCORM and IMS packages.
* **Structure checks** — `BinaryStructureDetector`: PE header at `e_lfanew` (EXE vs DLL vs MS-DOS,
  machine, PE32/PE32+), `CAFEBABE` (Java class vs Mach-O universal), binary STL size equation,
  H.264/H.265 Annex B NAL headers, AV1 temporal-delimiter OBU.
* **Text sniffing** — `TextSniffer` decodes UTF-8/UTF-16 (BOM or BOM-less) and recognises 57 text
  formats: HLS vs plain M3U, MPD, ISMC, ISM, F4M, PLS, XSPF, ASX, SMIL, QTL, subtitles (SRT, WebVTT,
  ASS/SSA, TTML, SCC, MicroDVD, VobSub IDX, SBV, LRC, SAMI), markup roots (HTML, SVG, RSS, Atom, KML,
  GPX, COLLADA, X3D, OVF, Metalink, NZB, FB2, plist …), JSON family (glTF, Jupyter, HAR, GeoJSON),
  line formats (ASCII STL, OBJ, IGES, CUE, Intel HEX, YAML, CSV/TSV, e-mail, MHTML, mbox).
* **HTTP Content-Type / Content-Disposition / headers** — `MediaType`, `ContentDisposition`
  (RFC 6266 with RFC 8187 `filename*`, precedence, quoted-string escapes, raw UTF-8 repair, path
  stripping), `Content-Encoding` note, authentication challenges.
* **URL and redirect inspection** — extension of the final URL, redirect count, cross-host and
  https→http downgrade notes, manifest URL patterns.
* **Manifest identification** — see §5.
* **Protocol identification** — URI scheme → `protocols.csv`.
* **Not in this module** — browser resource instrumentation, network request correlation,
  dynamic resource discovery and resource dependency analysis need a browser (R1b) or network layer;
  they feed this module through `ResourceEvidence` and the adapter hook.

### Scoring

Each finding carries its own confidence (from the registry rule or detector). Declared metadata adds
evidence with fixed weights: Content-Type 0.40 (generic types such as `application/zip` 0.25 and only
for their most general format; `application/octet-stream` and similar claim nothing),
Content-Disposition extension 0.35, URL extension 0.30 (0.20 when a Content-Disposition name
exists); ambiguous mappings are multiplied by 0.8. A candidate's confidence is the noisy-OR of its
evidence, capped at 0.99; candidates without content evidence are capped at 0.60.

**Unverified signature rules** (evidence class F, review D105 H-1): a match contributes at most
0.70 and is marked `verified = false`. A candidate supported only by such matches is capped at 0.79
and flagged `weakEvidenceOnly`. An independent signal lifts the cap: a verified rule for the same
format, a structural or text detector, or declared metadata (Content-Type, Content-Disposition, URL
extension) that names the format. A `weakEvidenceOnly` candidate is not ranked above a verified
parent format and does not raise an extension or MIME mismatch.

**Parent refinement**: when content proves a container (TIFF, ZIP, RAR, OLE2 …) and a declared source
names a more specific child (NEF, CBZ, CBR, DOC …), the child receives refinement evidence at 0.95 of
the parent's confidence — unless the declared source also names the proven format itself, the
child's own signature was checked and absent, or the complete ZIP entry list would have shown the
child. A content-verified child is ranked directly before its proven ancestor.

**Verdict** (`Verdict`): IDENTIFIED = content-verified, ≥ 0.8 and not `weakEvidenceOnly`; PROBABLE = content-verified ≥ 0.5,
or declared-only ≥ 0.2 when no bytes were inspected, the bytes were too few, the format has no
content signature, or its rules could not be evaluated; otherwise UNKNOWN (`best` = null, candidates
kept). A weak rule alone (confidence < 0.5, e.g. bare MP3 frame sync) never yields IDENTIFIED, and
neither does an unverified rule alone, whatever its confidence.

### Conflicts (`ConflictType`)

EXTENSION_MISMATCH, CONTENT_DISPOSITION_MISMATCH, MIME_MISMATCH (declared format incompatible with the
content); HTML_INSTEAD_OF_FILE with a likely cause (authentication, access denied/expired signature,
error page, login page or captive portal, landing page); DECLARED_METADATA_DISAGREE (no content);
CONTENT_DOES_NOT_CONFIRM_DECLARED; ERROR_STATUS; MANIFEST_INCONSISTENT (HLS mixing master and media
tags). Compatibility = same format, ancestor/descendant, or same *narrow* family (ISOBMFF brands,
Ogg, EBML …); broad families (text, XML, ZIP, OLE2, TIFF, RIFF …) never make two formats compatible.

## 4. URL resolver classification (Directive §2.3)

`UrlResolver.classify(url, redirectChain)` returns `UrlClassification` with `UrlKind`s:
DIRECT, REDIRECTED, CROSS_HOST_REDIRECT, SIGNED, EXPIRING, TEMPORARY, CDN, CLOUD_STORAGE, MANIFEST,
MAGNET, ED2K, DATA, BLOB, IPFS, IPNS, REAL_TIME_STREAM, PROTOCOL_SPECIFIC, LOCAL,
AUTHENTICATION_DEPENDENT, SESSION_DEPENDENT, UNKNOWN_SCHEME, INVALID.

* Signed URLs: AWS SigV4 (`X-Amz-Signature`, expiry = `X-Amz-Date` + `X-Amz-Expires`), AWS SigV2,
  CloudFront (`Signature` + `Key-Pair-Id`, `Expires` or the custom `Policy` DateLessThan), GCS V4/V2,
  Azure SAS (`sig` + `se`), Akamai (`hdnts`/`__token__`/`hdnea` `exp=`), Google Video (`expire`),
  nginx secure_link (`md5` + `expires`), Wowza, generic token/signature parameters. Expiry is computed
  against an injectable clock. Only parameter **names** are kept; values are redacted.
* CDN/cloud-storage host recognition by suffix (56 host suffixes); manifest URL patterns (`.m3u8`,
  `.mpd`, `.ism/Manifest`, Azure `manifest(format=m3u8|mpd…)`, `.f4m`, `.pls`, `.xspf`, `.asx`).
* Magnet (BEP 9/53, magnet-uri draft): `xt` btih (hex or base32 → hex), btmh (BEP 52 `1220`+SHA-256),
  other URNs, numbered keys, `dn`, `tr`, `ws`, `xl`, `xs`, `as`, `kt`, `so`, `x.pe`; issues listed.
* ed2k file/server/serverlist links; `data:` (media type, base64, payload size); `blob:` (origin; only
  resolvable in the page); IPFS (`ipfs://`, `/ipfs/<cid>` gateways, `<cid>.ipfs.<gw>` subdomains, CID
  version); credentials in user-info; session parameters.
* **Never** re-signs, extends, strips or bypasses a signature or authentication. An expired signed URL
  makes engine selection refuse with "obtain a fresh URL from the authorized source".

## 5. Manifest first look and protection (Directive §2.1, §7.5)

`ManifestInspector` (R1a part; full §5.3 analysis is R1b):

* HLS: master vs media vs ambiguous (mixing is reported), variants, renditions, segments, live/VOD
  (`#EXT-X-ENDLIST`, `PLAYLIST-TYPE`; **null when truncated text cannot decide**), LL-HLS, byte ranges,
  fMP4 (`#EXT-X-MAP`), `#EXT-X-KEY`/`SESSION-KEY` signals (METHOD, KEYFORMAT; key URIs are not kept).
* DASH: `MPD@type` static/dynamic (absent = static), periods, adaptation sets, representations,
  media types, low-latency hints, `ContentProtection` (mp4protection scheme, `urn:uuid:` system IDs,
  `cenc:pssh`, license URL presence).
* Smooth Streaming client manifest (IsLive, StreamIndex, QualityLevel, ProtectionHeader SystemID);
  Adobe HDS F4M (streamType, media count, drmAdditionalHeader).

`ProtectionAssessor` maps signals to the seven classes, with a priority for the decisive class:
Authentication required > DRM protected > Requires license > Unsupported encryption > Unknown
protection mechanism > Encrypted with authorized key access > Unencrypted. Commercial DRM system IDs
(Widevine, PlayReady, FairPlay, Marlin, Primetime and 24 more from the DASH-IF list) → DRM protected;
Clear Key / W3C common PSSH → Requires license; HLS AES-128/SAMPLE-AES with identity key format,
password-protected ZIP/PDF, LUKS → Encrypted with authorized key access; unknown METHOD → Unsupported
encryption; CENC without a system ID, unregistered system IDs, unidentified high-entropy data →
Unknown protection mechanism. "Unencrypted" from partial data is marked `verified = false`.
Nothing is decrypted, no key or license is requested, no PSSH payload is stored (Directive §7.3).

## 6. Registries (Directive §12.1, §21, §22)

Versioned CSV files in `discovery/src/main/resources/com/powerfast/discovery/registry/`, each starting
with `# registry=<name>; version=<n>; schema=<n>; updated=<date>; <note>`:

| File | Rows | Content |
|---|---|---|
| `formats.csv` | 420 | §21 fields: id, name, category, subcategory, family, parent, extensions, MIME types, specification, detection methods, dependencies, Android compatibility, authentication, encryption, §22 status overall and per capability, test status/evidence, detection basis and its evidence class, limitations, documentation, priority, last verification |
| `signatures.csv` | 470 | magic-byte rules (offset, window, tail, mask, wildcard, multi-clause), each with `verified`, `evidence_class` (A, C or F) and `source` |
| `extensions.csv` | 622 | extension → format ids (generated from formats.csv) and whether Apache Tika or mime-db lists the extension (431 do) |
| `mime_types.csv` | 409 | MIME type → format ids, generic flag (generated) |
| `protocols.csv` | 40 | URI schemes, category, detection/download/resume status, adapter, limitations |
| `manifests.csv` | 16 | manifest technologies and their analysis status |
| `containers.csv` | 19 | media containers, carried codecs, fragmentation, delivery |
| `drm_systems.csv` | 29 | DRM system IDs (verified against the DASH-IF list 2026-11-19), HLS key formats, class |
| `encryption_schemes.csv` | 17 | encryption schemes, signalling, default class; decryption always Unsupported |

The loader (`Registries.load`) validates everything: §22 labels, §7.5 labels, references between
tables, parent chains, unique ids, signature syntax (mask vs pattern bits, offsets), that a rule's
`verified` flag agrees with its evidence class, and that no format claims detection without a
sourced basis.
`discovery/tools/registry-gen/` holds the generator that builds the files (`gen.py`), the sourcing
record of the signature rules (`sig_sources.py`) and the scripts that check it against the Tika,
libmagic and mime-db snapshots. `RegistryConsistencyTest` keeps the files consistent with the code.

**Status rule (Decision D-107 (2)).** `Fully Supported` needs functional tests on an emulator or a
device; JVM tests in CI cap a capability at `Partially Supported`. No registry row and no built-in
adapter claims `Fully Supported` today. A status is claimed only where a test exercises the item:

| Registry | What the statuses say today |
|---|---|
| `formats.csv` | 382 formats: detection `Partially Supported`, overall `Detection Only`. 38 formats: `Unsupported`, because their only signature rules are unverified or their extension is in neither Tika nor mime-db |
| `protocols.csv` | detection `Partially Supported` for 25 protocols (a test names a scheme, or a tested content rule detects the file); `Unsupported` for 15: scp, nfs, tftp, rsync, afp, rtp, ws, zixi, ndi, gopher, s3, gs, http3, icecast (no test) and webrtc (no URI scheme). Download and resume `Partially Supported` for http and https only |
| `encryption_schemes.csv` | detection `Partially Supported` for 8 schemes that ProtectionTest or ManifestInspectionTest exercises; `Unsupported` for the other 9, among them cens, cbc1 and zip-aes, which only the registry listed. Decryption `Unsupported` for all |

## 7. Adapters and plug-ins (Directive §12.2, §12.3)

`AdapterDescriptor` declares every §12.2 field: id, name, version (semver), interface version
(`ADAPTER_INTERFACE_VERSION = 1`), category, supported formats/protocols (`*` allowed), unsuitable
categories, detection methods, required dependencies (name, version, licence, bundled), Android
compatibility, capability map with **separate** detect/analyse/download/resume/process/validate/
play/export statuses, security requirements, known limitations, test coverage, trust level.

`AdapterRegistry`:
* **versioned interface** — a different interface version is rejected;
* **claim validation** — a working status (Fully/Partially Supported) without test coverage is rejected.
  JVM test coverage supports `Partially Supported` at most (D-107 (2)); the built-in `core.http-segmented`
  adapter therefore reports download and resume as `Partially Supported`;
* **compatibility checks** — unknown format/protocol ids, Android-incompatible adapters rejected; missing
  external dependencies downgrade working capabilities to "Requires External Dependency" (state DEGRADED);
* **isolation** — THIRD_PARTY adapters may only detect/analyse and receive redacted evidence (no
  cookies, credentials, signed-URL secrets); built-ins see the original evidence;
* **graceful failure** — an adapter that throws is recorded (message redacted) and disabled after three
  failures; identification continues;
* **diagnostics** — `diagnostics()` lists state, effective capabilities, failures, warnings;
* **engine selection** — `select(identification, capability)` refuses DRM-protected, license-requiring,
  authentication-requiring and expired-signature resources for acquisition capabilities, then ranks
  usable adapters by status, specificity (exact format > ancestor > `*`) and trust.

Built-in adapters (`BuiltInAdapters`), and only these: `core.http-segmented` (download + resume over
http/https, unsuitable for streaming manifests), `discovery.identifier` (detect), `discovery.manifest-
inspector` (detect + analyse for HLS/DASH/Smooth/HDS), `discovery.url-resolver` (detect + analyse for
magnet/ed2k/data/blob/IPFS/IPNS). Everything else is Detection Only.

## 8. Integration point for the R1a probe (`:downloads`)

`:downloads` adds `implementation(project(":discovery"))` and, after the `:core` `Probe`:

1. Keep the probe's response headers (all of them) and status; read the first
   `ResourceEvidence.DEFAULT_HEAD_BYTES` (4096) bytes of the body of the first segment as it arrives
   (the probe itself closes the body unread — read the head from segment 0 instead, or issue
   `Range: bytes=0-4095`). Optionally fetch the last 64 KiB with a suffix range for ZIP/DMG/VHD/TGA/
   Parquet trailers when `rangeSupported`.
2. Build `ResourceEvidence(url, redirectChain, httpStatus, httpProtocol = ProbeResult.protocol, headers,
   headBytes, tailBytes, totalSize = ProbeResult.totalSize, source = "probe")`.
3. Call `DiscoveryEngine().discover(evidence)` once per task (construct the engine once per process;
   it is immutable and thread-safe).
4. Use `result.download`: `Selected("core.http-segmented")` → proceed; `Refused` → show the reason, do
   not download; `NotAvailable` → show the §22 status (e.g. "Detection Only" for HLS until R1b).
5. Show `identification.conflicts` (e.g. HTML_INSTEAD_OF_FILE = login page/captive portal) before
   writing a file the user did not ask for; use `identification.suggestedFileName` (already sanitised).
6. Store `result.report.toJson()` with the task diagnostics (it is redacted and safe to export).

The bytes must be the decoded entity (OkHttp decodes gzip transparently when it set
`Accept-Encoding` itself).

## 9. Security and privacy

`Redactor` removes cookies, authorization credentials, sensitive headers, sensitive query/fragment
parameters, user-info, JWTs, bearer tokens, `key=value` secrets and long opaque tokens from every
report field and adapter failure message. Content is never executed, rendered or unpacked; ZIP
parsing reads headers only and caps the entry count at 10 000.
