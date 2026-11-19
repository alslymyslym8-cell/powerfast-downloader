# Agent Assignments

Agents are roles carried out as separate research runs. None has performed any work yet. Every agent's status is NOT STARTED unless marked DEFERRED.

Identifier convention (Research_Standards §4): Board seats `BD-nn`, independent reviewers `IR-nn`, open items `OI-n`; team agents `<team letter>-T<n>` (for example `A-T1`, `R-T1`), division agents `UA-n.m`. The `T` keeps team agents apart from decisions (`D-###`), historical questions (`Q-###`), limitations (`LIM-n`) and open items (`OI-n`); no team uses the prefixes `BD-`, `IR-`, `OI-` or `LIM-`. Checked by script for exact and near collisions.

Evaluation (Research_Standards §26): each agent is evaluated by the owner in the "Evaluated by" column against the listed criteria at the end of every batch it works in, and the result goes into the batch report. Product names in focus lines are unverified scope pointers (Research_Standards §21).

## 1. Standard roles in every active research team

Each active team has a Lead Analyst, a Source Researcher and a Verifier. IDs: lettered teams `X-T1`, `X-T2`, `X-T3`; Team R `R-T1`, `R-T2`, `R-T3`; division teams `UA-n.1`, `UA-n.2`, `UA-n.3`. Where a division team is staffed by a lettered team, the division agent and the lettered agent are the same role carried out for that division deliverable.

| Role | Responsibility | Deliverable each batch | Reports to | Evaluated by | Evaluation criteria (all must hold for MEETS STANDARD) |
|---|---|---|---|---|---|
| Lead Analyst (`X-T1`) | Plans the team's batch work from the written brief; writes the dossier, registry rows or technical paper; assigns evidence classes; lists NOT INVESTIGATED areas | The team's deliverable for the batch as named in the brief, with its inspected-areas checklist | CRO (BD-04); for division teams, UA-0 and then CRO | CRO (BD-04), using the Verifier's log and the independent reviewer's outcome | (1) every claim has an evidence record; (2) every checklist line is marked; (3) no class E or F item counted as verified; (4) the independent reviewer accepts the deliverable, with or without listed corrections |
| Source Researcher (`X-T2`) | Finds and reads primary sources; records them | Source registry rows; extracted findings with exact locations; evidence-store captures (`PROJECT_CONTROL/EVIDENCE_STORE/`) | Lead Analyst | The team's Verifier (`X-T3`), reported to the CRO | (1) every source has URL, source type, publication date, application version where relevant, and access date; (2) every capture is in the evidence manifest with its hash; (3) the share of claims resting on tier-1 sources (Research_Standards §7) is reported |
| Verifier (`X-T3`) | A freshly started agent given only the draft and its sources; re-opens each source and confirms it supports the claim; records conflicts | Verification log: claims checked, passed, failed, with reasons | CRO (BD-04), never the Lead Analyst | IR-02, by re-checking a sample of the claims the Verifier passed | (1) checked every Tier 1 claim and at least one claim in five of the rest; (2) IR-02's sample finds no passed claim that its source does not support |

Active teams: A, B, C, D, E, F, G, H, I, K, L, M, N, O, P, Q, R (author's call), UA-1 to UA-10. Deferred: J (section 4).

## 2. Specialist agents

Specialists work inside their team. Each reports to its team's Lead Analyst (or to the CRO where it is itself the Lead Analyst). Evaluation of every specialist: its evidence is checked by its team's Verifier, and its coverage of its focus is evaluated by the CRO (BD-04), never by its own Lead Analyst (Research_Standards §26); the three common criteria are (1) every claim in its deliverable has an evidence record, (2) every area of its focus is marked INSPECTED, PARTIAL or NOT INVESTIGATED, and (3) the Verifier rejected no claim for lack of support, or the rejected claims were corrected. Each specialist also has the specific check shown in its row.

| ID | Team | Focus | Deliverable | Specific check (in addition to the three common criteria) | Basis |
|---|---|---|---|---|---|
| A-T1 | A | Lead Analyst; ADM and 1DM / 1DM+ (highest-priority Android audits) | Dossiers for ADM and 1DM / 1DM+ | Both dossiers meet the dossier criteria; a device-testing request raised for every settings screen no source could show | Sponsor |
| A-T4 | A | Open-source Android downloaders: source-code evidence | Class C evidence records (repository, commit, path) for each open-source Android downloader audited | Every class C record names repository, commit and path; no class C claim without them | Sponsor |
| B-T1 | B | Lead Analyst; IDM and its browser-integration model | IDM dossier; browser-integration notes for UA-5 | IDM dossier meets the dossier criteria; browser-integration notes cite IDM's own documentation | Sponsor |
| B-T4 | B | JDownloader 2 plugin and link-crawler system | JDownloader 2 dossier; plugin-model notes for Team R | Plugin and link-crawler behavior tied to documentation or source; plugin notes delivered to Team R | Sponsor |
| B-T5 | B | aria2 and engines embedded by other products | aria2 dossier; table of which products embed which engine, with sources | Every "embeds engine X" statement cites the product's repository or documentation | Sponsor |
| C-T1 | C | Lead Analyst; Chromium-family download pipeline and extension download interfaces | Chromium-family browser dossiers; extension-interface notes for UA-5 | Every extension-interface statement cites the browser's developer documentation for the version | Sponsor |
| C-T4 | C | Firefox download handling, desktop and Android | Firefox dossiers (desktop, Android) | Desktop and Android behavior recorded separately, each with its own source | Sponsor |
| D-T1 | D | Lead Analyst; HTTP semantics: range requests, validators, redirects, resumability | HTTP rows of the Protocol and Transfer Matrix | Each HTTP behavior cites the RFC section it relies on | Sponsor |
| D-T4 | D | FTP, FTPS, SFTP, WebDAV, SMB | Rows of the Protocol and Transfer Matrix for these protocols | Each protocol row states Android implementation options with sources, and resume support with evidence | Sponsor |
| D-T5 | D | BitTorrent, magnet links, DHT | Peer-to-peer rows of the Protocol and Transfer Matrix | Peer-to-peer rows cite the protocol specification; legal status noted where relevant | Sponsor |
| D-T6 | D | HLS and DASH transport | Streaming-transport rows of the Protocol and Transfer Matrix (with UA-6) | Streaming-transport rows cite the specification; DRM kept separate from transport | Sponsor |
| D-T7 | D | Proxy, VPN compatibility, authentication methods, cookies, TLS (for UA-4) | Authentication and Encryption Report sections | Each authentication method cites its specification; proxy and VPN statements cite Android documentation | Sponsor; narrowed by D-041 |
| E-T1 | E | Lead Analyst; stream detection and manifest handling | Media tool dossiers; manifest-handling sections of the Media Acquisition Specification | Each manifest-handling statement cites the format specification or tool documentation | Sponsor |
| E-T4 | E | Legal boundary for media: copyright, DRM, platform terms (with Team P) | Legal-boundary paper | Every legal statement cites its primary text and date; nothing describes defeating DRM | Sponsor |
| F-T1 | F | Lead Analyst; file managers and indexing | File-manager dossiers | File-manager dossiers meet the dossier criteria; indexing claims tied to documentation | Sponsor |
| G-T1 | G | Lead Analyst; scheduling, queues, rules and triggers | Automation dossiers; automation inventory | Every trigger and rule type in the inventory is tied to a named application and source | Sponsor |
| G-T4 | G | Remote control and inter-app automation | Workflow model paper | Workflow model cites each inter-app mechanism's Android documentation | Sponsor |
| H-T1 | H | Lead Analyst; interface pattern catalogue | Interface pattern catalogue | Every catalogue pattern names the application and source | Sponsor |
| H-T4 | H | Accessibility, tablets, foldables, multi-window | Accessibility and large-screen sections of the catalogue | Accessibility statements cite Android accessibility documentation or the application's own | Sponsor |
| H-T5 | H | Localization and right-to-left layouts | Localization section of the catalogue | Right-to-left and localization behavior recorded per pattern with its source | Sponsor (D-014) |
| H-T6 | H | Audience needs per user group | Audience needs paper | Each audience need is sourced or marked as an assumption | Author's call (D-034.12) |
| I-T1 | I | Lead Analyst; storage: SAF, MediaStore, scoped storage, SD cards | Storage sections of the Android Feasibility Report | Each storage rule cites Android documentation and the versions it applies to | Sponsor |
| I-T4 | I | Background execution: foreground services, WorkManager, Doze, manufacturer restrictions | Background-execution sections of the Android Feasibility Report | Manufacturer-specific behavior marked as such and sourced | Sponsor |
| I-T5 | I | Android version changes 13 through 17 and newer; store and sideloading rules (with Team P) | Version-change sections of the Android Feasibility Report | Each version change cites the official release notes or behavior-change page | Sponsor |
| K-T1 | K | Lead Analyst; segmentation strategy and connection management in leading engines | Engine design studies | Each engine claim tied to source code or documentation | Sponsor |
| K-T4 | K | Storage I/O, memory and battery measurement method | Benchmark method | Benchmark method states what is measured, how, and on what; no invented results | Sponsor |
| L-T1 | L | Lead Analyst; remote and cloud download services, self-hosted options | Cloud and remote dossiers; native-versus-server paper | Each service's native-versus-server split stated with its source | Sponsor |
| L-T4 | L | Cross-device sync models and NAS integration | Cloud integration paper (with UA-8) | Sync models cite official documentation of each product or protocol | Sponsor |
| M-T1 | M | Lead Analyst; Samsung DeX, external displays, desktop modes | Workstation feasibility paper | Each desktop-mode capability cites platform or vendor documentation and the devices it applies to | Sponsor (D-014) |
| M-T4 | M | Keyboard, mouse, multi-window, tablets and foldables | Input and large-screen sections of the workstation paper | Input and large-screen statements cite Android or vendor documentation | Sponsor (D-014) |
| M-T5 | M | Tasks that still require a computer | "Still needs a computer" inventory | Each item names the task, the user group and why Android cannot do it today, with a source | Sponsor (D-014) |
| N-T1 | N | Lead Analyst; digital asset management and enterprise content management | Cross-industry opportunity notes | Each opportunity names the source product, capability, evidence and receiving domain | Sponsor (D-014) |
| N-T4 | N | Developer tools and operating-system capabilities | Cross-industry opportunity notes | As N-T1 | Sponsor (D-014) |
| N-T5 | N | Productivity software | Cross-industry opportunity notes | As N-T1 | Sponsor (D-014) |
| O-T1 | O | Lead Analyst; on-device models, OCR, classification | AI feasibility paper | Each model or OCR option states on-device or cloud, licence and device requirements, with sources | Sponsor (D-014) |
| O-T4 | O | Search and indexing technology | Indexing technology comparison | Each indexing technology states licence, Android support and source | Sponsor (D-014) |
| O-T5 | O | On-device versus cloud cost and privacy | Cost and privacy section of the AI feasibility paper | Costs cite published pricing or measurements stated as required tests; no invented figures | Sponsor (D-014) |
| P-T1 | P | Lead Analyst; open-source licence facts for candidate engines and libraries (absorbs the licensing part of former J-T5) | Licence columns of the technology registry; Legal and Licensing Review | All licence columns filled with a source per fact for each technology registered | Sponsor (D-014) |
| P-T4 | P | Distribution channels: direct APK, Google Play, F-Droid, alternative stores, other methods | Distribution Options report | Each channel assessed on every criterion of decision D-012, with the policy text and date | Sponsor (D-014) |
| P-T5 | P | Copyright, DRM and service-terms boundaries | Legal Restrictions Report | Every boundary cites its primary legal or terms text and date | Sponsor (D-014) |
| P-T6 | P | Business-model options and the licence constraints on each | Business Model Options report — **on hold**: may fall inside the payment exclusion; awaits the sponsor (OI-12) | Not active (on hold, OI-12) | Author's call (D-034.14) |
| Q-T1 | Q | Lead Analyst; PDF and office-document tools | Document-tool dossiers | Document-tool dossiers meet the dossier criteria | Sponsor (D-014) |
| Q-T4 | Q | Converters | Converter dossiers; format-handling papers | Each conversion pair states the tool, its licence and the source | Sponsor (D-014) |
| Q-T5 | Q | Archive managers and archive formats; safe archive extraction limits (absorbs the archive part of former J-T4) | Archive dossiers; archive format paper | Archive format rows cite their specification; extraction limits recorded per tool | Sponsor (D-014); safe-extraction duty by D-043 |
| R-T1 | R | Lead Analyst; power-user configuration and engine profiles | Configuration and extensibility dossier sections | Each configuration option tied to a named application and source | Author's call (D-032.1) |
| R-T4 | R | Network diagnostics and download-testing tools | Network-tools inventory | Each tool's diagnostic capability tied to its documentation | Author's call (D-032.1) |
| R-T5 | R | Plugin, scripting and public-API models | Plugin-model comparison | Each plugin or scripting model cites the product's developer documentation | Author's call (D-032.1) |
| UA-1.4 | UA-1 | File hosting, cloud storage and file-sharing delivery models | Compatibility matrix rows for these classes | Each platform class row records delivery, authentication and permitted use from the service's own terms or API | Sponsor (D-013) |
| UA-1.5 | UA-1 | Repositories, research databases, document libraries, educational platforms | Compatibility matrix rows for these classes | As UA-1.4 | Sponsor (D-013) |
| UA-1.6 | UA-1 | Media and social platforms: delivery mechanism and terms of use only | Compatibility matrix rows for these classes | As UA-1.4; nothing describes defeating access controls | Sponsor (D-013) |
| UA-1.7 | UA-1 | Authenticated private sites, enterprise content systems, APIs, temporary and CDN links | Compatibility matrix rows for these classes | As UA-1.4 | Sponsor (D-013) |
| UA-2.4 | UA-2 | Signature and MIME identification methods and existing identification libraries | File-identification design paper | Each identification method cites a specification or library documentation | Sponsor (D-013) |
| UA-2.5 | UA-2 | Professional, scientific, legacy and proprietary format families | File Format Registry rows for these families | Each format row cites its specification or a credible signature reference | Sponsor (D-013) |
| UA-9.4 | UA-9 | Failure taxonomy and diagnosis | Failure taxonomy section of the Reliability and Recovery Specification | Every failure maps to a detection signal and a recovery action, each sourced | Sponsor (D-013) |

The Lead Analyst of a division team staffed by a lettered team is that team's Lead Analyst (for example UA-3.1 is D-T1's role for the Protocol and Transfer Matrix). Division teams staffed as "New" (UA-1, UA-2, UA-9) have their own UA-n.1 to UA-n.3.

## 3. Division Director, advisory seat and later-phase agents

| ID | Role | Phase | Deliverable | Reports to | Evaluated by | Evaluation criteria | Basis |
|---|---|---|---|---|---|---|---|
| UA-0 | Director, Universal Acquisition Research Division: sequences UA-1 to UA-10; owns the division deliverables | 1 onward | The twelve division deliverables (`03_TECHNICAL_RESEARCH/Universal_Acquisition/README.md`), each with an owner and state | CRO (BD-04) | CRO (BD-04) | Every division deliverable has a named owner, a file location and a current state; no division team without a batch; division reports filed on time for each wave | Sponsor (D-013) |
| ADV-1 | Legal, Licensing and Distribution Adviser (non-voting) | all | Legal notes on submissions that touch copyright, DRM, service terms, licences or distribution | CEO (BD-01) | CEO (BD-01) | Every legal statement cites its primary text and date; "not legal advice" stated; no recommendation to defeat access controls | Sponsor (D-014) |
| CB-1 | Consolidation Lead: merges team inventories into the Master Feature Database | 3 | Consolidated feature registry | CQO (BD-07) | CQO (BD-07) | Row counts before and after merge reconcile; no dossier finding lost | Sponsor (Part 1 §6) |
| CB-2 | Taxonomy Editor: standardized names, categories, duplicate and overlap links | 3 | Category scheme; overlap links with the technical distinction stated | CQO (BD-07) | CQO (BD-07) | No two technically different features merged; every overlap link states the distinction | Sponsor (Part 1 §6) |
| CB-3 | Database quality control: traceability and loss checks | 3–4 | Quality-control record; evidence coverage report | CQO (BD-07) | IR-02 | Every feature resolves to an evidence record; coverage report states counts by evidence class | Sponsor (Part 1 §6) |
| RT-1 | Red Team Lead | 5 | Red Team report; opens the Risk Register | CEO (BD-01) | IR-01, then the sponsor | Objections specific, evidenced and ranked; its own discovery documented | Sponsor (Part 1 §8) |
| RT-2 | Missing-competitor, feature, protocol, format and use-case hunter | 5 | Additions to registries from its own discovery | CEO (BD-01) | IR-01 | New candidates came from searches it designed itself | Sponsor (Part 1 §8) |
| RT-3 | Android and legal impossibility challenger | 5 | Infeasibility objections with sources | CEO (BD-01) | IR-03 | Each objection cites platform or legal text | Sponsor (Part 1 §8) |
| RT-4 | Cost, battery, maintenance and complexity challenger | 5 | Failure-mode and cost objections | CEO (BD-01) | IR-03 | Each objection states the mechanism of failure | Sponsor (Part 1 §8) |
| IN-1 | Innovation Lead | 6 | Innovation proposals, ten fields each | CINO (BD-08) | CINO (BD-08) | All ten fields complete in every proposal | Sponsor (Part 1 §7) |
| IN-2 | Prior-art investigator | 6 | Prior-art search record per proposal | CINO (BD-08) | IR-01 | Search methods and sources documented; no novelty claim without one | Sponsor (Part 1 §7) |
| FS-1 | Feasibility Lead | 7 | Feasibility classification of every feature; Risk Register; cost and infrastructure assessment | CTO (BD-02) | IR-03 | Every restriction sourced; every feature has an implementation class | Author's call (D-022) |
| PR-1 | Requirements Lead | 8 | PRD; functional and non-functional requirements; prioritization | CPO (BD-03) | CQO (BD-07) | Every feature has ID, priority, acceptance criteria and tests | Author's call (D-022) |
| AR-1 | Architecture Lead | 9 | Architecture set; decision records; database design; API specifications | Chief Architect (BD-06) | CTO (BD-02) | Alternatives, trade-offs, rationale and risks for every major decision | Author's call (D-022) |
| RD-1 | Roadmap and Quality Lead | 10 | Roadmap; dependency map; testing plan; maintenance and release strategies | CQO (BD-07) | CEO (BD-01) | No unsupported timelines; every dependency explicit | Author's call (D-022) |
| PM-1 | Project Controller: status, batches, hand-off, registries, archive | all | Control files current after every batch; verified ZIP; transfer to the Claude Project | CEO (BD-01) | Sponsor, using the independent reviewers' findings | No lost findings; next task always recorded; no completion claim without a check in the same session | Sponsor (Part 2 §19) |

The independent reviewers IR-01 to IR-03 and the Board seats are evaluated by the sponsor (`Board_of_Directors.md`).

## 4. Deferred agents (Directive Part 6)

Kept on record, not deleted. They do no work while deferred.

| ID | Former focus | Where the essential part went |
|---|---|---|
| J-T1, J-T2, J-T3 | Team J Lead Analyst, Source Researcher, Verifier | — |
| J-T1 (specialist focus) | Threat model and credential handling | Secure credential storage: UA-4 (Research_Standards §24) |
| J-T4 | Untrusted-file risks: archives, decompression bombs, malware scanning | Safe archive extraction: Q-T5. Malware scanning: deferred |
| J-T5 | Supply chain and dependency licensing | Licence facts: P-T1. Supply-chain security: deferred |

## 5. Parallel execution rule

Agents run in parallel only on independent tasks (different applications or different domains). Consolidation, review and registry updates are serial, performed by PM-1, so two agents never write the same registry at once.
