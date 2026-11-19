# Team Registry

Status of each team: **Active** (mandated or approved by the sponsor), **Author's call** (created by the research agent; awaits the sponsor's ruling in `Author_Decisions_for_Approval.md`), or **DEFERRED** (postponed by the sponsor, Directive Part 6). No team has performed any work yet.

All teams report to the Chief Research Officer (BD-04) unless stated. Every scope below is a summary. The sponsor's full lists in Directive Part 1 §4, Part 3 §3 and Part 4 Parts 2–3 are part of each team's scope by reference, item for item, and are themselves starting lists, never closed ones — except where Directive Part 6 defers or excludes an area (Research_Standards §25).

Every team has: a mission, three standard agent roles plus specialists (`Agent_Assignments.md`), assigned applications or domains, evidence requirements (`Research_Standards.md`), deliverables (file locations in `Deliverables_Map.md`), a cross-review team, and acceptance criteria (section "Acceptance criteria by team" below).

**Sponsor's priority (Directive Part 6):** Universal Acquisition, download engines, website compatibility, file formats, protocols, browser integration, media acquisition, file management, document processing, automation, AI, and desktop-class Android capabilities.

## Application Audit Division — what existing products do

| Team | Status | Mission | Starting scope | Board sponsor | Reviewed by |
|---|---|---|---|---|---|
| A Android download managers | Active | Audit every relevant Android download manager to full depth | ADM, 1DM / 1DM+, Download Navi, Download Accelerator Plus, Turbo Download Manager, FDM (Android), Loader Droid, others discovered | CPO | Team B |
| B Desktop download managers | Active | Audit desktop download managers and engines | IDM, JDownloader 2, FDM, XDM, Motrix, Persepolis, uGet, aria2, EagleGet, others discovered | CTO | Team K |
| C Browsers | Active | Audit browser download handling and extension models | Chrome, Firefox, Edge, Brave, Opera, others | Chief Architect | UA-1 |
| D Network and download technologies | Active | Audit protocol clients and network tools; carry the protocol and authentication-compatibility research | Clients and libraries for HTTP(S), FTP(S), SFTP, WebDAV, SMB, BitTorrent, streaming protocols; proxy, VPN, cookie and TLS handling | CTO | Team K |
| E Media download and streaming | Active | Audit media acquisition and processing tools within legal limits | Video and audio downloaders, stream handlers, subtitle, metadata, thumbnail and playlist tools, media converters | CPO | Team P |
| F File managers | Active | Audit file managers and file-intelligence tools | Categorization, search, indexing, duplicates, hashing, metadata, preview, storage management, cloud sync, large-file handling, file splitting and merging, file integrity verification, file organization | CPO | Team L |
| G Automation | Active | Audit scheduling, rules, triggers, watch folders, URL monitoring, clipboard, QR, remote control, scripting and workflow tools | Scheduling, automated queues, conditional downloads, watch folders, URL monitoring, batch URL processing, clipboard monitoring, QR initiation, browser-to-app transfer, rules and triggers, custom scripts, remote control, notifications, background processing, failure recovery | CINO | Team L |
| H Interface and UX | Active | Catalogue the best interface patterns for beginners and professionals; accessibility; localization and right-to-left layouts; audience needs | Navigation, dashboards, queues, detail views, speed indicators, progress, file previews, search, filter, sort, bulk actions, context menus, floating controls, themes, multi-window, tablet and landscape layouts, customizable toolbars, advanced settings | CPO | Team M |
| L Cloud and remote | Active | Audit cloud download, remote management, NAS, LAN transfer, sync, self-hosted options | Cloud processing, remote management, NAS, local network transfer, remote device control, cloud storage, cross-device and download-history synchronization, remote queues, secure APIs, self-hosted options | Chief Architect | Team O |
| N Cross-industry discovery | Active (D-014) | Find capabilities worth adopting from outside downloading | Digital asset management, enterprise content management, developer tools, productivity software, operating systems. (Cybersecurity tools: DEFERRED, Directive Part 6) | CINO | Team M |
| Q Documents, conversion and archives | Active (D-014) | Audit document viewers and editors, PDF tools, office-format handling, converters, archive managers; includes safe archive extraction limits (Research_Standards §24) | PDF, office formats, e-books, ZIP, RAR, 7Z, TAR, GZIP and others, split and merge | CPO | Team F |

## Universal Acquisition Research Division — how acquisition works and what is feasible

Led by a Division Director (UA-0) reporting to the CRO. "Staffed by" shows the lettered team that carries the work, so nothing is researched twice. Highest initial priority (decision D-016).

| Team | Status | Mission | Staffed by | Reviewed by |
|---|---|---|---|---|
| UA-1 Website and Platform Compatibility | Active | Delivery mechanisms, link discovery, authentication and session handling, and permitted use, for each class of site and service (direct download, file hosting, cloud storage, educational, software and open-source repositories, research databases, document libraries, image, video, audio and social platforms, marketplaces, file sharing, authenticated private sites, enterprise content systems, APIs, temporary links, CDN-hosted resources) | New | UA-4 |
| UA-2 File Formats and Signatures | Active | Format families (documents, e-books, office, images, audio, video, archives, application packages, executables, disk images, source code, scientific, databases, CAD, fonts, 3D, backups, encrypted containers, unknown and extensionless); MIME, magic bytes, mismatches, Content-Disposition, corrupt, multipart and large files; content-based identification design | New | Team Q |
| UA-3 Protocols and Transfer Methods | Active | HTTP/1.1, HTTP/2, HTTP/3, FTP, FTPS, SFTP, WebDAV, SMB, BitTorrent, magnet, HLS, DASH, RTSP, WebSocket transfers, cloud APIs, peer-to-peer, CDN delivery, direct and indirect mechanisms, multipart and segmented transfer; safe network connections (TLS) as an essential consideration | Team D | UA-7 |
| UA-4 Authentication and Encryption Compatibility | Active; scope narrowed and restaffed by decision D-041 | How resources are protected and how authorized users reach them: TLS and certificate validation, Basic and Digest, bearer tokens, OAuth 2.0, API keys, cookies and sessions, signed and expiring URLs, temporary tokens, client certificates, password-protected archives, encrypted containers and encrypted cloud storage (compatibility only), secure credential storage and the key management it needs. Keeps four things separate: encrypted connections, authenticated resources, encrypted files, DRM. Not a security research workstream | Team D | UA-5 |
| UA-5 Browser Integration and Content Detection | Active | Direct and indirect links, media and document detection, multiple resources per page, metadata, size, quality, playlists and manifests, redirects, expired URLs, extensions, share intents, clipboard, WebView, documented APIs | Team C | UA-1 |
| UA-6 Video, Audio and Streaming Acquisition | Active | Video, audio, playlists, subtitles, multiple tracks, separate streams, resolutions; containers and codecs; merging, conversion, metadata. DRM, copyright and access controls are boundaries | Team E | Team P |
| UA-7 Acceleration and Segmentation | Active | Multi-connection, segmented, parallel, dynamic segmentation, adaptive concurrency, retry, resume, pooling, bandwidth control, priority queues, mirror selection, integrity verification, large files, storage optimization. Must establish when parallelism does not help | Team K | UA-9 |
| UA-8 Cloud Storage and Remote Acquisition | Active | Cloud storage APIs, server-side and remote downloading, NAS and LAN sources | Team L | UA-4 |
| UA-9 Error Recovery and Reliability | Active | Interrupted transfers, invalid credentials, expired URLs, rate limits, network changes, storage exhaustion, corrupt segments, incomplete files, incompatible resume; recovery and diagnosis design | New | UA-10 |
| UA-10 Android Compatibility and Background Execution | Active | Platform rules for long transfers, storage, networking and background work across Android versions and manufacturers; basic data protection as an essential consideration | Team I | UA-3 |

Division-wide deliverables: Implementation Dependencies; Comprehensive Test Case Inventory. Teams D and E carry their technology work through UA-3, UA-4 and UA-6; their application audits follow the standard dossier.

## Platform and Engineering Division

| Team | Status | Mission | Starting scope | Board sponsor | Reviewed by |
|---|---|---|---|---|---|
| I Android OS | Active | Establish what Android permits and restricts | Storage Access Framework, MediaStore, DownloadManager API, foreground services, WorkManager, notifications, background limits, Doze, scoped storage, Android 13–17 and newer, permissions, SD cards, split APKs, large files, network changes, Wi-Fi and mobile data, battery optimization, external storage, lifecycle, multitasking, manufacturer restrictions | Chief Android Engineer | Team K |
| K Performance and engine | Active | How the best engines achieve throughput and stability | Throughput, connection efficiency, segmentation, memory, CPU, battery, recovery, resume, queues, large files, storage writes | Chief Performance Engineer | UA-9 |
| M Workstation and desktop-class computing | Active (D-014) | Establish how far Android can replace a computer | Samsung DeX, external monitors, keyboard and mouse, multi-window, large screens, tablets, file-system operations, local and cloud computing; inventory of tasks that still need a computer | Chief Android Engineer | Team I |
| O AI, search and indexing | Active (D-014) | Establish feasible AI and search capabilities | On-device models, OCR, classification, semantic search, content indexing, summarization, natural-language commands; on-device versus cloud cost | CINO | Team F |
| R Power-user configuration, network tools and extensibility | **Author's call** (D-032.1) | Audit professional controls, diagnostic tools and extension mechanisms | Engine profiles, custom headers, proxy configuration, per-domain policies, bandwidth allocation, network diagnostics and download testing tools, public APIs, plugin and scripting systems of existing products | Chief Architect | Team G |
| J Security and privacy | **DEFERRED** (Directive Part 6; D-043) | Dedicated security research is deferred. Former scope kept on record: malware scanning, signatures, encryption at rest, sandboxing, privacy controls, secure deletion, malicious-URL detection, phishing protection, resource exhaustion, supply chain. The essential considerations that remain are owned by UA-3, UA-4, UA-7, F, I, UA-10 and Q (Research_Standards §24) | — | — | — |

## Governance and Legal

| Team | Status | Mission | Scope | Reports to | Reviewed by |
|---|---|---|---|---|---|
| P Legal, licensing and distribution | Active (D-014) | Record legal and policy constraints from primary sources | Copyright and DRM boundaries, service terms, open-source licences of candidate engines and libraries, distribution channels (direct APK, Google Play, F-Droid, alternative Android stores, other methods) assessed for technical restrictions, policies, signing, updates, security, licensing, maintenance and user experience; the licence facts for every engine, library, SDK and dependency (Research_Standards §13). Business-model comparison: awaiting the sponsor (OI-12). Payment and monetization infrastructure: OUT OF CURRENT SCOPE | ADV-1, CEO | Team I |

## Formed at later phases

| Team | Status | Phase | Mission | Reports to | Reviewed by |
|---|---|---|---|---|---|
| CB Competitive Benchmarking and Consolidation | Active (mandated) | 3–4 | Collect every feature; normalize definitions; reconcile duplicates without losing technical distinctions; compare Android and desktop; identify industry-standard, unique, service-dependent, restricted and missing capabilities | CQO | IR-02 |
| RT Red Team | Active (mandated); reports to CEO (BD-01), reviewed by IR-01 | 5 | Independent discovery of missing competitors, features, protocols, formats, technologies and use cases; wrong assumptions; Android restrictions; licensing problems; bottlenecks; battery cost; infrastructure cost; unnecessary complexity. Challenges the product vision itself. Security-vulnerability search: DEFERRED; gaps in the six essential safety considerations are still raised | CEO (BD-01) | IR-01, then the sponsor |
| IN Advanced Innovation | Active (mandated) | 6 | Capabilities the market does not adequately provide | CINO | RT, IR-03 |
| FS Feasibility | **Author's call** (D-022) | 7 | Technical, legal and financial feasibility of every baseline and innovation feature (security feasibility: DEFERRED) | CTO | IR-03 |
| PR Product Requirements | **Author's call** (D-022) | 8 | Turn the approved baseline and innovations into requirements | CPO | CQO, IR-01 |
| AR Architecture | **Author's call** (D-022) | 9 | Design the complete system; compare technologies objectively | Chief Architect | CTO, IR-03 |
| RD Roadmap and Quality | **Author's call** (D-022) | 10 | Plan development, testing, release and maintenance | CQO | CEO, IR-01 |

## Cross-review independence

Rule: no two teams review each other, directly or through the division teams they staff. Every cross-review is followed by an independent reviewer (IR-01 to IR-03) who belongs to no team, so a cross-review is never the final acceptance. Decision D-048 (author's call) set the map below; it was checked by script for mutual pairs, counting each division team as the team that staffs it.

| Author team | Cross-reviewed by | | Author team | Cross-reviewed by |
|---|---|---|---|---|
| A | B | | Q | F |
| B | K | | R | G |
| C | UA-1 | | UA-1 | UA-4 (staffed by D) |
| D | K | | UA-2 | Q |
| E | P | | UA-3 (D) | UA-7 (staffed by K) |
| F | L | | UA-4 (D) | UA-5 (staffed by C) |
| G | L | | UA-5 (C) | UA-1 |
| H | M | | UA-6 (E) | P |
| I | K | | UA-7 (K) | UA-9 |
| K | UA-9 | | UA-8 (L) | UA-4 (D) |
| L | O | | UA-9 | UA-10 (staffed by I) |
| M | I | | UA-10 (I) | UA-3 (D) |
| N | M | | P | I |
| O | F | | | |

Remaining weakness, disclosed: every team and reviewer is a role run by the same underlying model, so cross-review is a check on process, not proof of independent judgement.

## Ownership of the fourteen strategic domains (Directive Part 2 §22)

| # | Domain | Owning teams |
|---|---|---|
| 1 | Advanced download engine | A, B, K, UA-7, UA-9 |
| 2 | Browser integration and web acquisition | C, UA-5, UA-1 |
| 3 | Media acquisition and stream processing | E, UA-6 |
| 4 | Universal file manager | F |
| 5 | Document intelligence and processing | Q, O |
| 6 | Archive management | Q |
| 7 | Network and protocol tools | D, UA-3, R |
| 8 | Download automation and workflow engine | G |
| 9 | Cloud and remote download management | L, UA-8 |
| 10 | AI-assisted file intelligence | O |
| 11 | Security and file verification | File verification: F, UA-7, UA-2. Essential safety: Research_Standards §24. Dedicated security: DEFERRED |
| 12 | Advanced power-user configuration | R (author's call) |
| 13 | Cross-device synchronization | L |
| 14 | Extensible plugin and integration ecosystem | R (author's call), G |

Additional domains from Directive Part 3: workstation and computer replacement (M); file formats and identification (UA-2); website and platform compatibility (UA-1); interface for beginners and professionals (H); cross-industry capabilities (N); legal, licensing and distribution (P); Android platform (I, UA-10).

## Ownership of the industries to be researched (Directive Part 3 §4)

| Industry | Owning teams |
|---|---|
| Download managers | A, B |
| Browser technology | C, UA-5 |
| File managers | F |
| Archive management | Q |
| Document processing | Q, O |
| Media processing | E, UA-6 |
| Network engineering | D, UA-3, K |
| Cloud computing | L, UA-8 |
| Automation | G |
| AI and machine learning | O |
| Search and indexing | O, F |
| Cybersecurity | DEFERRED (Directive Part 6) |
| Digital asset management | N |
| Developer tools | N, R |
| Enterprise content management | N |
| Productivity software | N, M |
| Operating systems | N, I, M |

## Ownership of audience research (Directive Part 3 §2)

Team H owns research into what each audience group needs (everyday users; students, teachers, academics and researchers; developers and IT professionals; engineers, designers and technical specialists; business owners, entrepreneurs and employees; freelancers and remote workers; content creators and media professionals; people working with documents, databases, archives and large files; advanced users; people with no computer; people who prefer the phone). Team M owns the "tasks that still need a computer" inventory per group. The Product Requirements team turns both into reference users in Phase 8.

## Acceptance criteria by team

Research_Standards §10 applies to every team. In addition:

| Team | Accepted only if |
|---|---|
| A, B, C, E, F, G, L, Q, R | Each dossier has all 24 sections, all 18 checklist lines marked, a screen and setting inventory, an evidence record per feature, and NOT INVESTIGATED areas listed |
| Every team producing a technology paper or matrix | Every row sourced; Android position stated as native, needs a service, or restricted; licence facts recorded (restored from the earlier per-kind criteria) |
| G (automation inventory, workflow model) | Every trigger, rule or workflow mechanism tied to a named application or Android interface and a source |
| L (native-versus-server paper, cloud integration paper) | Each capability classified as native on the phone or needing a server, with the source for that classification |
| D | Each protocol client dossier as above; each protocol row states the Android implementation options with sources |
| H | Every interface pattern tied to a named application and a source; accessibility and right-to-left handling recorded per pattern; audience needs sourced or marked as assumption |
| I | Every platform rule cites Android documentation for the version it applies to; manufacturer-specific behavior marked as such with its source |
| K | Every engine claim tied to source code or documentation; the benchmark method states what would be measured, how, and on what; no measured result is invented |
| M | Each workstation capability cites platform or vendor documentation; each "still needs a computer" item names the task, the user group and why Android cannot do it today |
| N | Each opportunity note names the source product, the capability, its evidence, and which domain it would feed |
| O | Each AI or search capability states on-device versus cloud, the model or library, its licence, and device requirements, with sources |
| P | Every legal or policy statement cites the primary text and its date; "not legal advice" stated |
| UA-1 | Each platform class records delivery mechanism, authentication model and permitted use from the service's own terms or documented API; nothing describes defeating access controls |
| UA-2 | Each format row cites its specification or a credible signature reference; identification method stated |
| UA-3, UA-8 | Each protocol or cloud row cites its specification or official API documentation; resume and parallel support stated with evidence |
| UA-4 | Each authentication method cites its specification; secure credential storage options cite Android documentation; DRM kept separate from encryption |
| UA-5 | Each detection method tied to a browser, extension or Android API source |
| UA-6 | Each media capability cites its format or protocol specification; DRM and terms boundaries stated per platform class |
| UA-7, UA-9 | Each engine or recovery behavior tied to a source; failure taxonomy maps each failure to a detection signal and a recovery action |
| UA-10 | As Team I |
| CB, RT, IN, FS, PR, AR, RD | The criteria in `Agent_Assignments.md` for their agents |

## Rules

- Cross-platform products get one registry entry and one dossier per platform (decision D-006, author's call).
- New teams are created when a batch's "WHAT HAVE WE MISSED?" section shows an unowned domain; each creation is logged in the Decision Log and put to the sponsor.
- A deferred team is not deleted. Its scope stays on record and can be reinstated by the sponsor.
