# Directive Gap Analysis — Universal Acquisition Master Directive and Additional Requirements (D-105 (c))

| Field | Value |
|---|---|
| Inputs | `00_GOVERNANCE/Directives/Universal_Acquisition_Master_Directive_2026-11-19.txt` and `Universal_Acquisition_Additional_Requirements_2026-11-19.md` (read verbatim); `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv` (2,970 rows); `Functional_Requirements.md` (FR index parsed with `tools/frparse.py`); `Test_Case_Inventory_staging.csv` (1,151 cases); `Non_Functional_Requirements.md`; the MASTER registries |
| Method | `tools/directive_items.py` numbers every bullet, numbered item, list entry and rule sentence of the Directive (`§<section>-NN`, rules `§<section>-Rn`) and the ten additional requirements (`AR-01`…`AR-10`, closing rule `AR-11`); `tools/gap_map.py` maps each item to feature rows, NFRs or deliverables; list items (§3, §4, §5, §7) are mapped through the registries; `tools/build_gap.py` assigns the verdict |
| Date | 2026-11-19 |
| Status | DRAFT — NOT INDEPENDENTLY VERIFIED; mapping by curated patterns, a reviewer should sample-check rows |

**ملخص عربي.** رُقِّم كل متطلب في التوجيه الرئيسي والمتطلبات العشرة الإضافية (1343 بنداً) وقُورن بقاعدة الميزات (2,970 صفاً) والمتطلبات الوظيفية والاختبارات. النتيجة: مغطّى 514، مغطّى جزئياً 632، جديد 197. البنود الجديدة لها 64 صفاً مقترحاً (S-0108…S-0171) و82 حالة اختبار مقترحة (TC-01152…TC-01233)، ولم يُشغَّل خط الدمج (يقوم به القائد).

## 1. Verdict rules

| Verdict | Rule |
|---|---|
| COVERED | Product capability: at least one active feature row specifically for it, with an FR and an active test case, and no D-105 change needed. Rule/process: an NFR, X-rule or governance file states it. Research deliverable: the named file exists |
| PARTIAL | Only generic rows cover it (e.g. R-0083 layered detection for one format), or the row lacks an FR/test, is held, unscheduled or in legal review, or D-105 needs it earlier or wider (a proposal is attached) |
| NEW | No row, rule or deliverable covers it; a proposed row (and, for §19, a proposed test case) is attached |

## 2. Totals

| Verdict | Items |
|---|---|
| COVERED | 514 |
| PARTIAL | 632 |
| NEW | 197 |
| **Total** | **1343** |

| Requirement type | COVERED | PARTIAL | NEW |
|---|---|---|---|
| FEAT | 225 | 202 | 148 |
| LIST | 0 | 360 | 0 |
| RULE | 53 | 14 | 8 |
| RES | 144 | 1 | 25 |
| PROC | 86 | 2 | 0 |
| TEST | 0 | 53 | 16 |
| CTX | 6 | 0 | 0 |

Types: FEAT product capability; LIST an entry of a §3 format/codec list; RULE constraint; RES research or registry deliverable; PROC process; TEST §19 test requirement; CTX context sentence.

## 3. By Directive section

| Section | Title | Items | COVERED | PARTIAL | NEW |
|---|---|---|---|---|---|
| 0 | PRIMARY OBJECTIVE | 19 | 14 | 5 | 0 |
| 1 | NON-NEGOTIABLE DEVELOPMENT RULES | 22 | 20 | 2 | 0 |
| 2 | UNIVERSAL RESOURCE DISCOVERY ENGINE | 2 | 0 | 2 | 0 |
| 2.1 | Detection methods | 17 | 7 | 9 | 1 |
| 2.2 | Unknown resource identification | 11 | 0 | 7 | 4 |
| 2.3 | Universal URL Resolver | 13 | 11 | 2 | 0 |
| 3 | COMPLETE FILE FORMAT AND EXTENSION DISCOVERY | 2 | 2 | 0 | 0 |
| 3.1 | Video Containers | 36 | 0 | 36 | 0 |
| 3.2 | Audio Formats | 34 | 0 | 34 | 0 |
| 3.3 | Video Codecs | 19 | 0 | 19 | 0 |
| 3.4 | Audio Codecs | 19 | 0 | 19 | 0 |
| 3.5 | Streaming Playlists and Manifests | 15 | 0 | 15 | 0 |
| 3.6 | Media Segments and Fragments | 24 | 1 | 23 | 0 |
| 3.7 | Subtitles and Captions | 21 | 2 | 15 | 4 |
| 3.8 | Image Formats | 23 | 0 | 23 | 0 |
| 3.9 | Camera RAW and Photography | 18 | 0 | 18 | 0 |
| 3.10 | Documents and Office Files | 27 | 0 | 27 | 0 |
| 3.11 | Ebooks and Digital Publications | 19 | 0 | 19 | 0 |
| 3.12 | Archives and Compression | 28 | 1 | 27 | 0 |
| 3.13 | Installers and Application Packages | 22 | 1 | 21 | 0 |
| 3.14 | Disk Images and Virtualization | 15 | 0 | 15 | 0 |
| 3.15 | 3D, CAD, and Design Files | 24 | 0 | 24 | 0 |
| 3.16 | Scientific and Research Formats | 20 | 0 | 18 | 2 |
| 3.17 | Game and Multimedia Assets | 13 | 0 | 13 | 0 |
| 3.18 | Other Specialized Files | 15 | 1 | 12 | 2 |
| 4 | UNIVERSAL FILE TRANSFER PROTOCOL ENGINE | 1 | 1 | 0 | 0 |
| 4.1 | Web Protocols | 7 | 7 | 0 | 0 |
| 4.2 | File Transfer | 9 | 6 | 2 | 1 |
| 4.3 | Peer-to-Peer | 11 | 9 | 2 | 0 |
| 4.4 | Other Distribution Systems | 6 | 3 | 2 | 1 |
| 4.5 | Protocol Requirements | 13 | 12 | 1 | 0 |
| 5 | UNIVERSAL STREAMING TECHNOLOGY ENGINE | 2 | 2 | 0 | 0 |
| 5.1 | Adaptive Streaming | 9 | 2 | 7 | 0 |
| 5.2 | Real-Time Streaming | 13 | 0 | 7 | 6 |
| 5.3 | Streaming Manifest Analysis | 16 | 4 | 10 | 2 |
| 5.4 | Adaptive Quality Selection | 9 | 1 | 7 | 1 |
| 5.5 | Segment Management | 12 | 10 | 1 | 1 |
| 6 | UNIVERSAL BROWSER MEDIA DISCOVERY ENGINE | 2 | 1 | 1 | 0 |
| 6.1 | Browser Media Detection | 22 | 11 | 9 | 2 |
| 6.2 | Dynamic Media Discovery | 12 | 4 | 6 | 2 |
| 6.3 | Media Source Correlation | 7 | 0 | 5 | 2 |
| 6.4 | Browser Features | 13 | 12 | 0 | 1 |
| 6.5 | Media Discovery Interface | 25 | 0 | 14 | 11 |
| 7 | DRM DETECTION, RESEARCH AND TESTING LABORATORY | 2 | 0 | 1 | 1 |
| 7.1 | DRM Systems | 7 | 0 | 7 | 0 |
| 7.2 | Encryption Schemes | 10 | 1 | 9 | 0 |
| 7.3 | DRM Metadata Analysis | 12 | 1 | 3 | 8 |
| 7.4 | Authorized DRM Testing Laboratory | 14 | 1 | 0 | 13 |
| 7.5 | DRM Classification | 9 | 0 | 5 | 4 |
| 8 | TORRENT ENGINE | 1 | 1 | 0 | 0 |
| 8.1 | Torrent Formats | 6 | 6 | 0 | 0 |
| 8.2 | Discovery and Connectivity | 8 | 8 | 0 | 0 |
| 8.3 | Torrent Management | 15 | 15 | 0 | 0 |
| 8.4 | Privacy and Network Security | 8 | 5 | 3 | 0 |
| 9 | ADVANCED DOWNLOAD ENGINE | 1 | 1 | 0 | 0 |
| 9.1 | Core Capabilities | 20 | 20 | 0 | 0 |
| 9.2 | Advanced Features | 14 | 13 | 1 | 0 |
| 9.3 | Network Behavior | 12 | 11 | 1 | 0 |
| 10 | MEDIA PROCESSING ENGINE | 24 | 10 | 11 | 3 |
| 11 | ADDITIONAL RESOURCE CATEGORIES | 1 | 1 | 0 | 0 |
| 11.1 | Photography and Graphics | 5 | 0 | 3 | 2 |
| 11.2 | Scientific and Medical Data | 7 | 0 | 5 | 2 |
| 11.3 | Game Assets | 4 | 0 | 2 | 2 |
| 11.4 | Educational Content | 7 | 0 | 4 | 3 |
| 11.5 | Network Storage | 5 | 3 | 2 | 0 |
| 11.6 | Surveillance and Professional Video | 7 | 1 | 1 | 5 |
| 12 | UNIVERSAL FORMAT REGISTRY AND PLUGIN ARCHITECTURE | 3 | 1 | 2 | 0 |
| 12.1 | Required Registries | 18 | 18 | 0 | 0 |
| 12.2 | Adapter Interface | 17 | 0 | 0 | 17 |
| 12.3 | Plugin Architecture | 11 | 2 | 1 | 8 |
| 13 | UNIVERSAL DISCOVERY WORKFLOW | 21 | 5 | 8 | 8 |
| 14 | UNIFIED USER INTERFACE | 2 | 1 | 0 | 1 |
| 14.1 | Main Areas | 13 | 8 | 4 | 1 |
| 14.2 | Media Discovery Interface | 11 | 0 | 6 | 5 |
| 14.3 | Download Details | 15 | 10 | 0 | 5 |
| 15 | ANDROID ENGINEERING REQUIREMENTS | 24 | 23 | 0 | 1 |
| 16 | SECURITY, PRIVACY AND RELIABILITY | 23 | 12 | 9 | 2 |
| 17 | RESEARCH AND TECHNICAL DISCOVERY | 41 | 41 | 0 | 0 |
| 18 | UNKNOWN AND EMERGING TECHNOLOGY DISCOVERY | 23 | 0 | 3 | 20 |
| 19 | REQUIRED TESTING INFRASTRUCTURE | 2 | 1 | 0 | 1 |
| 19.1 | File Format Tests | 11 | 0 | 11 | 0 |
| 19.2 | Protocol Tests | 10 | 2 | 5 | 3 |
| 19.3 | Streaming Tests | 15 | 1 | 11 | 3 |
| 19.4 | Browser Tests | 12 | 1 | 8 | 3 |
| 19.5 | Torrent Tests | 12 | 4 | 6 | 2 |
| 19.6 | DRM Tests | 7 | 0 | 3 | 4 |
| 19.7 | Stress and Regression Tests | 11 | 1 | 9 | 1 |
| 20 | REQUIRED DELIVERABLES | 1 | 1 | 0 | 0 |
| 20.1 | Master Registries | 17 | 17 | 0 | 0 |
| 20.2 | Compatibility and Testing Reports | 10 | 7 | 0 | 3 |
| 20.3 | Technical Documentation | 15 | 2 | 0 | 13 |
| 21 | REGISTRY DATA STRUCTURE | 27 | 20 | 0 | 7 |
| 22 | SUPPORT STATUS DEFINITIONS | 11 | 11 | 0 | 0 |
| 23 | IMPLEMENTATION PRIORITIZATION | 18 | 18 | 0 | 0 |
| 24 | FINAL ACCEPTANCE CRITERIA | 26 | 24 | 1 | 1 |
| 25 | EXECUTION AND COMMUNICATION REQUIREMENTS | 29 | 28 | 0 | 1 |
| F | FINAL DIRECTIVE | 10 | 10 | 0 | 0 |
| AR | Additional Requirements (2026-11-19 07:30) | 11 | 2 | 8 | 1 |

§21 registry fields: every MASTER registry carries the §21 fields that apply (ID, name, category, subcategory, extensions, MIME types, signatures, specification, detection method, dependencies, Android compatibility, authentication, encryption, six capability statuses, test status and evidence, limitations, references, priority, last verification date) plus release, feature_db_ids, fr_ids, test_case_ids, android_notes, licence_of_candidate_library, evidence_class and source_ids. Irrelevant fields are left out per registry (§21 last rule) and the token N/A marks a status that does not apply. §12.1 lists 18 registries while §20.1 lists 17 files: download engines (item 17) and processing engines (item 18) are rows of `MASTER_ADAPTER_REGISTRY.csv` with `engine_type` = Download engine / Processing engine.

## 4. Additional requirements AR-01…AR-11

| ID | Verdict | Rows / deliverables | Proposal |
|---|---|---|---|
| AR-01 | PARTIAL | B-0273; B-0274; B-0283 | S-0163 |
| AR-02 | PARTIAL | A-0170; A-0412; A-0415; A-0416 | S-0143 |
| AR-03 | NEW |  | S-0164 |
| AR-04 | PARTIAL | NFR-PERF-01; NFR-BAT-01 | S-0165 |
| AR-05 | PARTIAL | PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv | S-0166 |
| AR-06 | PARTIAL | SA DR7; MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx | S-0167 |
| AR-07 | PARTIAL | C-0231; C-0237; C-0467 | S-0168 |
| AR-08 | PARTIAL | A-0293; A-0497; B-0117; B-0120 | S-0169 |
| AR-09 | PARTIAL | C-0418; C-0426; C-0428 | S-0171 |
| AR-10 | COVERED | A-0061; C-0345; C-0366 |  |
| AR-11 | COVERED | this gap analysis (1,3xx numbered items) |  |

## 5. Proposed new feature rows (staging format, not merged)

`proposed_staging_rows_D105.csv` — 64 rows, IDs S-0108…S-0171, feature IDs continuing each domain counter (from Feature_Prioritization.csv, FEATURE_REGISTRY.csv and accepted_staging_rows.csv). Tier T4 (sponsor-requirement gap), evidence class F (requirement, not competitor evidence), status "proposed". The lead runs the merge after a Board ruling.

| ID | Feature ID | Feature | Priority | Release | Gap items |
|---|---|---|---|---|---|
| S-0108 | F-FIL-0156 | Universal Resource Discovery Engine: one pipeline that identifies every resource from signature, MIME, Content | P0 | R1a | 2 |
| S-0109 | F-FIL-0157 | Core signature table generated from MASTER_FILE_SIGNATURE_REGISTRY (Tika-sourced rules for video, audio, image | P0 | R1a | 207 |
| S-0110 | F-FIL-0158 | Specialised signature rule packs (RAW camera, 3D/CAD, scientific, game assets, disk images, firmware, GIS, pre | P2 | R3 | 127 |
| S-0111 | F-FIL-0159 | Unknown-resource diagnostic report: keep the resource, record headers, first bytes (hex), entropy, container a | P0 | R1a | 22 |
| S-0112 | F-FIL-0160 | Identification confidence and evidence record per resource (High/Medium/Low with the rules that matched); no i | P0 | R1a | 3 |
| S-0113 | F-FIL-0161 | Capability separation per resource: detect / analyse / download / process / play / export shown separately wit | P0 | R1a | 7 |
| S-0114 | F-PLG-0015 | Versioned adapter interface and capability registry (ID, version, identifiers, detection methods, dependencies | P0 | R1a | 36 |
| S-0115 | F-FIL-0162 | Registry-driven detection data (formats, extensions, MIME, signatures, codecs, manifests) updated by signed da | P1 | R2a | 6 |
| S-0116 | F-FIL-0163 | Protocol identification from URI scheme, port and ALPN with an explicit UNSUPPORTED_SCHEME diagnostic for ever | P0 | R1a | 1 |
| S-0117 | F-FIL-0164 | HTTP response header analysis record (Content-Type, Content-Length, Content-Range, Accept-Ranges, ETag, Last-M | P1 | R1a | 1 |
| S-0118 | F-BRW-0705 | Media-source correlation: group requests by media identity (same video, same stream, matching audio track, thu | P0 | R1b | 14 |
| S-0119 | F-BRW-0706 | Document-start script instrumentation of media APIs (video/audio elements, fetch/XHR, MediaSource and SourceBu | P1 | R1b | 13 |
| S-0120 | F-BRW-0707 | Embedded-player configuration detection (hls.js, dash.js, Shaka, video.js, JW Player configs) to find manifest | P2 | R2b | 3 |
| S-0121 | F-BRW-0708 | Service-worker request observation through ServiceWorkerClient with an explicit "not visible" diagnostic when  | P2 | R2b | 1 |
| S-0122 | F-FIL-0165 | CDN source identification and multi-CDN grouping (one media identity across hosts; Content Steering pathways) | P2 | R2b | 4 |
| S-0123 | F-FIL-0166 | Resource dependency analysis: list what a resource needs (init segment, key URI, subtitles, audio rendition, c | P1 | R2a | 1 |
| S-0124 | F-MED-0264 | Manifest analysis report for HLS/DASH: variants, bandwidth, resolution, frame rate, codecs, audio and subtitle | P0 | R1b | 48 |
| S-0125 | F-MED-0265 | Manifest consistency validation (resolvable variants, parseable CODECS, target duration vs segment durations,  | P1 | R1b | 1 |
| S-0126 | F-MED-0266 | Adaptive quality selection modes for stream downloads: automatic, highest, lowest, by resolution, by bitrate,  | P0 | R1b | 6 |
| S-0127 | F-MED-0267 | Output container chosen from codec compatibility (MP4, MKV, WebM, TS, M4A …) with a track-compatibility check; | P0 | R1b | 2 |
| S-0128 | F-MED-0268 | Per-segment validation (expected type by signature, size vs byte range, fMP4 sequence continuity, TS sync) bef | P0 | R1b | 1 |
| S-0129 | F-MED-0269 | Seven-class protection classification of every media source (unencrypted, encrypted with authorized key access | P0 | R1b | 16 |
| S-0130 | F-MED-0270 | DRM system identification table (Widevine, PlayReady, FairPlay, Marlin, Primetime, Common PSSH, Clear Key and  | P0 | R1b | 8 |
| S-0131 | F-MED-0271 | Encryption-scheme identification (AES-128, SAMPLE-AES, cenc, cens, cbc1, cbcs, pattern and subsample encryptio | P1 | R1b | 10 |
| S-0132 | F-MED-0272 | DRM metadata inspection report (PSSH boxes, KIDs, initialization data, licence-server URL as recorded text, ke | P2 | R3 | 5 |
| S-0133 | F-UIX-0551 | Authorized DRM test laboratory (debug/lab builds and CI only): self-generated Clear Key content with project k | P2 | R4 | 20 |
| S-0134 | F-UIX-0552 | Widevine / PlayReady / FairPlay testing only through the vendors' legitimate developer and test programmes (ag | P4 | Unscheduled | 1 |
| S-0135 | F-MED-0273 | Subtitle and caption track listing from manifests with language, forced and default flags, and per-track selec | P1 | R2a | 4 |
| S-0136 | F-MED-0274 | CEA-608/708 closed-caption detection (DASH Accessibility descriptors, HLS CLOSED-CAPTIONS) and extraction to s | P2 | R3 | 1 |
| S-0137 | F-MED-0275 | Subtitle synchronisation (offset and frame-rate correction, X-TIMESTAMP-MAP handling) | P2 | R4 | 1 |
| S-0138 | F-CLD-0142 | e-learning package identification (SCORM, IMS Common Cartridge, cmi5, H5P) with course-structure listing; neve | P2 | R3 | 5 |
| S-0139 | F-CLD-0143 | GIS and geo-spatial data identification with Range-friendly partial fetch (COG, PMTiles) and companion-file gr | P2 | R3 | 2 |
| S-0140 | F-CLD-0144 | Medical imaging identification (DICOM, NIfTI, NRRD) with privacy rule: header data never uploaded or logged | P2 | R3 | 7 |
| S-0141 | F-CLD-0145 | Digital-preservation package fixity checks (BagIt manifests, WARC record digests, CAR/CID verification) | P2 | R3 | 1 |
| S-0142 | F-CLD-0146 | Authorised online-course resource acquisition (attachments, captions, transcripts) through the user's own sess | P3 | R4 | 4 |
| S-0143 | F-CLD-0147 | WebDAV-compatible cloud storage (Nextcloud, ownCloud, others) with app passwords in the credential vault, plus | P1 | R3 | 2 |
| S-0144 | F-PRO-0279 | ONVIF camera discovery and RTSP camera-feed recording (user's own cameras, credentials in vault) | P3 | R4 | 2 |
| S-0145 | F-FIL-0167 | NVR export and proprietary camera-format identification (DAV, Hikvision) with remux where a public demuxer exi | P3 | R3 | 3 |
| S-0146 | F-FIL-0168 | Professional broadcasting format identification (MXF, GXF, ProRes/DNxHD in MOV/MXF, DPX, Cineon) and safe remu | P3 | R3 | 1 |
| S-0147 | F-MED-0276 | Separate recording workflow for real-time protocols (RTSP, RTMP, SRT, RIST, Icecast) shown as "record", never  | P2 | R4 | 13 |
| S-0148 | F-NET-0112 | Explicit routing policy with DNS-leak prevention for every transport (remote DNS through SOCKS5/HTTP proxy; no | P1 | R2a | 2 |
| S-0149 | F-PRO-0280 | Conservative default seeding policy: no seeding on mobile data and a low ratio by default; explicit opt-in to  | P0 | R1b | 1 |
| S-0150 | F-MED-0277 | Metadata preservation: keep server timestamps, source URL, referrer, checksums and container tags with the fil | P1 | R2a | 1 |
| S-0151 | F-ENG-0240 | Session-expiry handling: detect expired authorised sessions, pause with NEEDS_USER and ask the user to sign in | P1 | R2a | 1 |
| S-0152 | F-MED-0278 | Media inspection of downloaded files: container, codecs, duration, resolution, frame rate, bitrate, audio/vide | P1 | R2a | 8 |
| S-0153 | F-MED-0279 | Quality-preservation rule: remux by default, transcode only on explicit request and only with an available dec | P1 | R2a | 4 |
| S-0154 | F-SEC-0045 | SSRF guard: links received from other apps, pages or plug-ins cannot reach loopback, link-local or private add | P1 | R1a | 1 |
| S-0155 | F-SEC-0046 | Malicious-file precautions without a scanner: warn on executable or macro types and double extensions, never a | P1 | R2a | 1 |
| S-0156 | F-UIX-0553 | Sensitive-data redaction in logs, diagnostics and reports (cookies, Authorization, tokens, signed URL paramete | P0 | R1a | 1 |
| S-0157 | F-ENG-0241 | Memory and parser limits for every detector and parser (bounded reads, maximum manifest size, XML without exte | P1 | R1a | 1 |
| S-0158 | F-FIL-0169 | Structured 16-step acquisition pipeline with a persisted step record per resource (discovery → identification  | P0 | R1a | 11 |
| S-0159 | F-UIX-0554 | Workspaces for Media Discovery, Streaming Manager and Media Processing in the main navigation | P2 | R2b | 5 |
| S-0160 | F-BRW-0709 | Media discovery panel and screen with the §6.5 fields (detection method, protocol, container, codec, bitrate,  | P0 | R1b | 36 |
| S-0161 | F-BRW-0710 | Download source inspection: show the request chain, headers and origin behind a captured download | P2 | R2b | 1 |
| S-0162 | F-UIX-0555 | Download details: resource type, connection status, retry status and integrity status fields | P0 | R1a | 4 |
| S-0163 | F-BRW-0711 | Platform extractor adapters limited to public, documented interfaces (oEmbed, official APIs) beside the generi | P2 | R4 | 1 |
| S-0164 | F-BRW-0712 | Advanced browser network diagnostics: request inspector, resource timing, redirect analysis, response metadata | P2 | R2b | 1 |
| S-0165 | F-UIX-0556 | Download-engine benchmark suite: throughput, concurrent connections, CPU, RAM, battery, recovery reliability a | P1 | R2a | 1 |
| S-0166 | F-PLG-0016 | Technology registry update process: candidate intake, evidence class, verification, review, signed data-pack r | P1 | R2a | 1 |
| S-0167 | F-MSC-0060 | External dependency governance: pinned versions, licence check, published advisories watch, compatibility and  | P1 | R1a | 1 |
| S-0168 | F-AOS-0075 | Localisation of file metadata and multilingual media-track names (language codes shown as Arabic/English names | P1 | R1b | 1 |
| S-0169 | F-BRW-0713 | Import of download lists and metadata from other download managers where the format is documented (aria2 input | P2 | R3 | 1 |
| S-0170 | F-PRO-0281 | Identification and diagnostics for specialised or proprietary transports (Zixi, NDI, SMPTE ST 2110, RTCP insid | P4 | Unscheduled | 7 |
| S-0171 | F-UIX-0557 | Structured local logs and performance metrics with reproducible bug-report bundles (redacted), on device only  | P1 | R2a | 1 |

## 6. Proposed release changes of existing rows

`proposed_release_changes_D105.csv` — 16 rows where D-105 places a capability earlier than its current release.

| Row | Feature | Current | Proposed | Reason |
|---|---|---|---|---|
| R-0083 | Layered detection order: magic first, then file name, then d | R2 | R1a | D-105 (a): identification independent of extension in R1a |
| R-0082 | Magic-byte rule engine (offset / type / test, nested and ind | R3 | R1a | D-105 (a): magic-byte engine core in R1a (long-tail rule packs stay R3 via proposal) |
| R-0086 | Browser-grade MIME sniffing on the first 1445 bytes | R3 | R1a | D-105 (a): MIME sniffing on first bytes is part of the R1a core |
| R-0090 | Container sniffing algorithms for MP4, WebM and MP3 plus ima | R3 | R1a | D-105 (a): MP4/WebM/MP3 container sniffing is part of the R1a core |
| R-0087 | Detect an HTML or XML page delivered in place of the expecte | R2 | R1a | D-105 (a); the R1a engine already has the HTML/captive-portal guard (JVM-tested) |
| R-0018 | Adjust extension from the declared content type | R3 | R1a | D-105 (a): Content-Type analysis in R1a |
| R-0015 | File naming after redirects and from Content-Disposition as  | R2 | R1a | D-105 (a): Content-Disposition parsing in R1a (implemented and JVM-tested in r1a-engine) |
| B-0425 | DRM detection and refusal | R3 | R1b | D-105 (b): 7-class DRM classification in R1b |
| B-0301 | Quality picker for sniffed streams | R4 | R1b | D-105 (b): §5.3–§5.4 manifest analysis and quality selection in R1b |
| B-0300 | Quality / codec / container presets | R4 | R1b | D-105 (b): quality / codec / container presets for stream capture |
| B-0363 | Smooth Streaming (ISM) | R3 | R1b | D-105 (b): Smooth Streaming detection in R1b (retrieval stays R3) |
| B-0388 | Adobe HDS | Unscheduled | R1b | D-105 (b): HDS detection in R1b (retrieval stays unscheduled) |
| B-0304 | Merge output container choice | R4 | R1b | D-105 (b): output container chosen by codec |
| B-0349 | Subtitle capture in the sniffer | R4 | R2a | Media_Acquisition_Specification P-3: subtitle listing once HLS/DASH parsing exists |
| B-0350 | Subtitle download with language list | R4 | R2a | MAS P-3; Directive §3.7 language identification |
| FDM-0155 | Hash algorithms: MD5 / SHA-1 / SHA-256 / SHA-512 | R2 | R1a | SHA-512 already implemented in r1a-engine Checksums.kt (JVM-tested) |

## 7. Proposed test cases

`proposed_test_cases_D105.csv` — 82 cases TC-01152…TC-01233 covering §19.1 (11), §19.2 (10), §19.3 (15), §19.4 (12), §19.5 (12), §19.6 (7), §19.7 (10 + regression gate) and AR-04, AR-09, AR-10, §16 SSRF; format of Test_Case_Inventory_staging.csv; status PLANNED; notes name the existing cases each one complements.

## 8. NEW items whose capability already has code on a branch

90 items are NEW against the feature database but have JVM-tested code on a branch (column `code_state_on_branches`); accepting the proposed rows closes the database gap, the TCs close the test gap.
