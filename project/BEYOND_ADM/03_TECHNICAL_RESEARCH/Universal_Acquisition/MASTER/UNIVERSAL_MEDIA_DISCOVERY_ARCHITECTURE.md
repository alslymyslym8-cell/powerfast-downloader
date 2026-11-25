# Universal Media Discovery Architecture — registries, identification, unknown resources, registry updates and dependency governance

| Field | Value |
|---|---|
| Directive | §2, §12, §13, §18, §20.3 item 29, §21, §22, §24 items 1–3, 16, 23; AR-05 (technology registry updates), AR-06 (external dependency governance) |
| Decision | D-105 (a) discovery engine core in R1a; D-105 (c) registries now |
| Builds on | `System_Architecture.md` §3–§6, §8.1–§8.2; ADR-001, ADR-008, ADR-009, ADR-012; `Browser_Content_Detection_Architecture.md`; `Media_Acquisition_Specification.md`; feature rows R-0082…R-0102 (NEW: Content detection and file identification) |
| Code-level documents (other agent, branch `r1a-discovery`) | `docs/UNIVERSAL_ACQUISITION_ARCHITECTURE.md` (module `:discovery`: detection pipeline, scoring, conflicts, URL resolver, manifest first look, protection, registries, adapters), `docs/FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md`, `docs/UNKNOWN_RESOURCE_ANALYSIS_GUIDE.md`, `docs/IMPLEMENTATION_STATUS_REPORT.md` — Directive §20.3 items 28, 35, 36 are owned there and not duplicated here |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED |

**ملخص عربي.** هذه الوثيقة تربط ثلاث طبقات: (1) **السجلات البحثية** السبعة عشر في هذا المجلد (المشهد الكامل: 435 صيغة، 1,958 امتداداً، 3,327 نوع MIME، 1,757 توقيعاً، 100 بروتوكول، 38 تقنية بث، 33 نظام DRM…)، (2) **سجلات الكود** التي تشحنها وحدة :discovery (420 صيغة و470 قاعدة توقيع مختبرة باختبارات اصطناعية، منها 327 لها مصدر أولي)، (3) **مسار الاكتشاف** من 16 خطوة الذي يمر به كل مورد. وتحدد عملية تحديث سجل التقنيات (AR-05) من الاكتشاف إلى المراجعة إلى حزمة بيانات موقّعة، وحوكمة الاعتماديات الخارجية (AR-06).

## 1. Layers

| Layer | What | Where | Role |
|---|---|---|---|
| L0 Research registries (landscape) | 17 CSV registries with §21 fields, evidence class and source IDs per row | this folder (`MASTER_*.csv`) | source of truth for *what exists* and its honest status; feeds gap analysis, backlog, matrices |
| L1 Shipped registries (implementation) | `formats.csv` (420), `signatures.csv` (470 rules; 327 source-checked, DISCOVERY_SIGNATURE_SOURCING_D105.csv), `extensions.csv`, `mime_types.csv`, `protocols.csv` (41), `drm_systems.csv` (29), `encryption_schemes.csv` (17), `manifests.csv` (16), `containers.csv` (20) — versioned, loaded and validated at start (`RegistryConsistencyTest`) | `:discovery` resources (branch `r1a-discovery`, 92ad0de) | what the app actually identifies |
| L2 Detectors and pipeline | signature matcher, ZIP/OPC/ODF inspector, structural and text detectors, URL resolver, manifest inspector, protection assessor, scoring/conflicts, capability assessment, engine selection, diagnostic report | `:discovery` `DiscoveryEngine` | runs the §13 steps 2–9 and 16 |
| L3 Engines and adapters | HTTP, streams, torrent, browser sniffer, later protocols and cloud | other modules (`MASTER_ADAPTER_REGISTRY.csv`) | §13 steps 11–15 |

L0 → L1 flow: a registry row becomes shippable only with class A/C evidence for its identification data (class F fallback signatures — 202 format rows today — must be verified first, §2.2 "do not fabricate"). The status of an L0 row is set from L1/L2 test evidence through `tools/align.py`, never the other way round.

## 2. Identification independent of extension (§2.1, §2.2)

Order (R-0083, Apache Tika behaviour recorded in the feature DB): signature and structure first, then file name, then the declared type; generic MIME types (octet-stream, binary/octet-stream, force-download, text/plain for binaries) are ignored. Evidence collected per resource: URL and redirect chain, status, response headers, Content-Disposition (RFC 6266/8187), head bytes and tail bytes, ZIP central directory, manifest first look. Conflicts are recorded, not hidden (extension or MIME that lies; HTML page delivered instead of the file — R-0087, the R1a engine's captive-portal guard). Confidence and the matching rules are part of the result (proposed S-0112). Extensions are hints: 1,958 extensions in the L0 registry, those that map to more than one format are flagged `collision` (e.g. `.ts` MPEG-TS/TypeScript, `.sub` MicroDVD/VobSub, `.stl` 3D/EBU subtitles, `.pdb` Palm/protein/debug symbols, `.mod` tracker music/camcorder, `.rpm` RedHat/RealPlayer, `.dat`, `.bin`, `.img`, `.hdr`).

## 3. Unknown and emerging technologies (§2.2, §18 — must never be omitted)

Procedure and report fields: `MASTER_UNKNOWN_FORMATS_REPORT.xlsx` (11 steps mapped to §2.2-01…10 and §18-01…10; 26 report fields). Implementation: `:discovery` `DiagnosticReport` (DiagnosticReportTest) — redacted JSON with evidence and confidence; classification "Unknown" (§22) when inconclusive. Items already known to be weak in L0: 202 formats whose signature is only class F, 12 formats without any possible signature (headerless: raw YUV, Brotli, CSV/TSV, YAML…), and the ambiguous extensions sheet. Reports feed the registry update process (§5).

## 4. Discovery workflow (§13) and capability separation

The 16 §13 steps map to `:discovery` as in its architecture document §2 (steps 1–9 and 16 in `:discovery`; 10 user permission in the UI; 11–15 in engines). Capability statuses are kept separate per resource — detect, analyse, download, resume, process, validate (and play/export in the UI) — using the §22 names (`capabilityAssessmentKeepsCapabilitiesSeparate`; registries have one column per capability). "A resource may be detectable without being downloadable…" is enforced by `AdapterRegistry.select` returning `NotAvailable` or `Refused` (protected or unauthorised sources).

## 5. Technology Registry Update process (AR-05; proposed S-0166)

| Step | Who | What | Output |
|---|---|---|---|
| 1 Intake | any team, unknown-resource reports, upstream changes (IANA via mime-db, Tika, MP4RA, DASH-IF, Media3 releases) | candidate row with source URL and access date | candidate in `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` (TEC-###) or a MASTER registry staging row |
| 2 Evidence | researcher | read the primary source verbatim (D-090); assign class A–F; class F rows are marked and never shipped | `source_ids` (SRC-#####) and evidence class |
| 3 Duplicate and conflict check | researcher | same technology under another name; conflicting sources recorded both ways (Research_Standards §1 rule 7; example: `3d5e6d35-…` ChinaDRM vs WisePlay) | conflict note |
| 4 Feasibility | Android / licence | §15 checklist (ANDROID_COMPATIBILITY_GUIDE §1), licence compatibility (DR7) | android_notes, licence_of_candidate_library |
| 5 Independent review | a reviewer who did not write the row (Research_Standards §15) | sample or full check | review record |
| 6 Data pack build | CI | generate L1 CSVs from verified rows; run `RegistryConsistencyTest` and signature synthesis tests; version + changelog | signed data pack (hash in the update manifest, ADR-015 channel) |
| 7 Release and rollback | release owner | forward-only versions; previous pack kept for rollback | registry version in diagnostics |
| 8 Status update | after tests | only test evidence changes a §22 status (`tools/evidence.py`) | registries regenerated |

Cadence: on every upstream release of the data sources and at least once per product release; adapters for new technologies follow the `FORMAT_ADAPTER_DEVELOPMENT_GUIDE.md` of `:discovery`.

## 6. External Dependency Governance (AR-06; proposed S-0167)

| Topic | Rule | Evidence today |
|---|---|---|
| Versions | exact pins in the Gradle version catalog; dependency lists exported by CI (`dependencies-*.txt`) | CI workflow on `r1a-engine` |
| Licensing | licence file read verbatim and recorded (56 libraries in `MASTER_DEPENDENCY_AND_LICENSE_REPORT.xlsx`, SRC-01020…SRC-01075); CI licence scan fails GPL/AGPL in closed modules (DR7); MPL/LGPL need a recorded decision; data reuse (Tika, mime-db, libmagic) keeps attribution | `checkLicense` / `generateLicenseReport` steps |
| Security advisories | watch the maintainers' published advisories for pinned versions; record as "security status" (Research_Standards §13 meaning); dedicated security research stays DEFERRED (§25) | not yet done — gap |
| Compatibility | §15 checklist; 16 KB alignment gate for native libraries | S3 measured libtorrent4j |
| Maintenance status | last commit date per library; > 24 months = inactive → replacement plan (today: sardine-android 2024-02, mp4parser 2022-04, nanohttpd 2019-07) | dependency report |
| Replacement strategy | every dependency behind an interface (DR4) with a named fallback | dependency report column `replacement_strategy` |

## 7. Future compatibility (§18)

New codecs, containers, manifests, protocols, browser APIs, DRM systems, archive formats and delivery methods enter as registry rows (data) and, where code is needed, as adapters registered with versioned capability declarations (proposed S-0114; `:discovery` AdapterRegistryTest: registration checks, missing dependency downgrades the status, graceful failure and disable). Emerging items already registered: VVC, APV, LCEVC, EVC, AVS3, IAMF, LC3, MPEG-H, Media over QUIC, HESP, WHIP/WHEP, WebCodecs, WebTransport, CAR (IPFS), WARC, HLS Content Steering, DASH Patch, CMCD.
