# Deliverables Map

Every deliverable the directives require, with its owner, the phase that produces it, its status, and the exact file where it will be filed. None exists yet except the Phase 0 items. Status: **PLANNED** (owner and location set, no content), **DEFERRED** (Directive Part 6, dedicated security), **OUT OF CURRENT SCOPE** (Directive Part 6, payment), **EXISTS** (Phase 0 items).

Folder conventions: dossiers `02_INDIVIDUAL_AUDITS/<folder>/<application ID>_Dossier.md`, where `<folder>` is `ADM`, `IDM`, `JDownloader`, `FDM` or `1DM` for those products and `Other_Applications` for all others; discovery notes and coverage reports go in `01_COMPETITOR_DISCOVERY/Android_Apps/`, `Desktop_Apps/` or `Browsers/` by platform, and in `Emerging_Technologies/` for technologies, libraries, protocols, formats and platform classes.

## Final deliverables (Directive Part 1 §13)

| # | Deliverable | Owner | Phase | Status | Location |
|---|---|---|---|---|---|
| 1 | Executive Research Report | CRO | 4, final at 11 | PLANNED | `14_FINAL_BOARD_APPROVAL/Executive_Research_Report.md` |
| 2 | Complete Competitor Directory | PM-1 | 1 | PLANNED | `PROJECT_CONTROL/APPLICATION_REGISTRY.csv`; `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv`; `01_COMPETITOR_DISCOVERY/Competitor_Directory.md` |
| 3 | Individual Application Audit Reports | Audit teams | 2 | PLANNED | `02_INDIVIDUAL_AUDITS/<folder>/<application ID>_Dossier.md` |
| 4 | Master Feature Inventory | CB | 3 | PLANNED | `PROJECT_CONTROL/FEATURE_REGISTRY.csv`; `04_MASTER_FEATURE_DATABASE/All_Features.md` |
| 5 | Competitive Feature Comparison Matrix | CB | 3–4 | PLANNED | `04_MASTER_FEATURE_DATABASE/Feature_Matrix.csv` |
| 6 | Verified Minimum Feature Baseline | CB, CQO | 4, approved after 5 | PLANNED | `04_MASTER_FEATURE_DATABASE/Minimum_Baseline.md` |
| 7 | Android Feasibility Report | UA-10, Team I | 2, final at 7 | PLANNED | `07_FEASIBILITY/Android_Feasibility_Report.md` |
| 8 | Global Innovation Proposal | IN | 6 | PLANNED | `06_INNOVATION/Global_Innovation_Proposal.md` |
| 9 | Product Requirements Document | PR | 8 | PLANNED | `08_PRODUCT_REQUIREMENTS/PRD.md` |
| 10 | Functional Requirements Specification | PR | 8 | PLANNED | `08_PRODUCT_REQUIREMENTS/Functional_Requirements.md` |
| 11 | Non-Functional Requirements Specification (includes the essential safety section, Research_Standards §24) | PR, Chief Architect | 8 | PLANNED | `08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md` |
| 12 | Complete System Architecture | AR | 9 | PLANNED | `09_SYSTEM_ARCHITECTURE/System_Architecture.md` |
| 13 | Architecture Decision Records | AR | 9 | PLANNED | `09_SYSTEM_ARCHITECTURE/ADR/ADR-###_<title>.md` |
| 14 | Database Design | AR | 9 | PLANNED | `09_SYSTEM_ARCHITECTURE/Database_Design.md` |
| 15 | API Specifications | AR | 9 | PLANNED | `09_SYSTEM_ARCHITECTURE/API_Specifications.md` |
| 16 | Security and Threat Model | — | — | **DEFERRED** | (was `10_SECURITY/Threat_Model.md`) |
| 17 | Performance Engineering Plan | Team K | 9–10 | PLANNED | `09_SYSTEM_ARCHITECTURE/Performance_Engineering_Plan.md` |
| 18 | UI/UX Specification | PR, with Teams H and M | 8 | PLANNED | `11_UI_UX/UI_UX_Specification.md` |
| 19 | Testing and Quality Assurance Plan | RD, CQO | 10 | PLANNED | `12_TESTING/Testing_QA_Plan.md` |
| 20 | Development Roadmap | RD | 10 | PLANNED | `13_ROADMAP/Development_Roadmap.md` |
| 21 | Risk Register | Red Team opens it at Phase 5; FS owns it from Phase 7 | 5, final at 7 | PLANNED | `07_FEASIBILITY/Risk_Register.md` |
| 22 | Cost and Infrastructure Assessment | FS | 7 | PLANNED | `07_FEASIBILITY/Cost_Infrastructure_Assessment.md` |
| 23 | Final Board Approval Report | Board | 11 | PLANNED | `14_FINAL_BOARD_APPROVAL/Final_Board_Approval_Report.md` |

## Further deliverables named in Part 2 §23 and Part 3 §15

| Deliverable | Owner | Phase | Status | Location |
|---|---|---|---|---|
| Evidence coverage report | CB-3, CQO | 4 | PLANNED | `04_MASTER_FEATURE_DATABASE/Evidence_Coverage_Report.md` |
| Unverified and unresolved findings | CB | 4 | PLANNED | `04_MASTER_FEATURE_DATABASE/Unverified_Findings.md` |
| Legal and licensing review | Team P | 7 | PLANNED | `07_FEASIBILITY/Legal_Licensing_Review.md` |
| Security review | — | — | **DEFERRED** | (was `10_SECURITY/Security_Review.md`) |
| Independent Red Team report | RT | 5 | PLANNED | `05_RED_TEAM/Red_Team_Report.md` |
| Distribution options report | Team P | 7 | PLANNED | `07_FEASIBILITY/Distribution_Options.md` |
| Feature prioritization and dependencies | PR | 8 | PLANNED | `08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md` |
| Maintenance strategy | RD | 10 | PLANNED | `13_ROADMAP/Maintenance_Strategy.md` |
| Release strategy | RD | 10 | PLANNED | `13_ROADMAP/Release_Strategy.md` |
| Security Architecture (Part 3 §15) | — | — | **DEFERRED** | (was `10_SECURITY/Security_Architecture.md`). The essential safety section of the non-functional requirements and of the architecture covers what remains |
| Performance Standards (Part 3 §15) | Team K, CQO | 8 | PLANNED | `08_PRODUCT_REQUIREMENTS/Performance_Standards.md` |
| Quality and Acceptance Standards (Part 1 §12) | CQO with Team K and the owning technical teams | 8, tests at 10 | PLANNED | `12_TESTING/Quality_Acceptance_Standards.md` |
| Technical Architecture (Part 3 §15) | AR | 9 | PLANNED | `09_SYSTEM_ARCHITECTURE/System_Architecture.md` (same document as item 12) |
| Business Model Options | Team P | 7 | **On hold** — may be OUT OF CURRENT SCOPE; awaits the sponsor (OI-12) | `07_FEASIBILITY/Business_Model_Options.md` |

## Universal Acquisition deliverables (Directive Part 3 §3)

| # | Deliverable | Owner | Status | Location |
|---|---|---|---|---|
| 1 | Website and Platform Compatibility Matrix | UA-1 | Template exists | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Website_Platform_Compatibility_Matrix.csv` |
| 2 | File Format Registry | UA-2 | Template exists | `03_TECHNICAL_RESEARCH/Universal_Acquisition/File_Format_Registry.csv` |
| 3 | Protocol and Transfer Matrix | UA-3, UA-8 | Template exists | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Protocol_Transfer_Matrix.csv` |
| 4 | Authentication and Encryption Report (compatibility; includes secure credential storage and TLS validation) | UA-4 | PLANNED | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Authentication_Encryption_Report.md` |
| 5 | Browser and Content Detection Architecture | UA-5 | PLANNED | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Browser_Content_Detection_Architecture.md` |
| 6 | Download Engine Specification | UA-7 | PLANNED | `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` |
| 7 | Media Acquisition Specification | UA-6 | PLANNED | `03_TECHNICAL_RESEARCH/Media_Processing/Media_Acquisition_Specification.md` |
| 8 | Reliability and Recovery Specification | UA-9 | PLANNED | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Reliability_Recovery_Specification.md` |
| 9 | Android Feasibility Report | UA-10 | PLANNED | `07_FEASIBILITY/Android_Feasibility_Report.md` |
| 10 | Security and Legal Restrictions Report → split: **Legal Restrictions Report** (Team P, PLANNED); security part **DEFERRED** | Team P | PLANNED (legal part) | `07_FEASIBILITY/Legal_Restrictions_Report.md` |
| 11 | Implementation Dependencies | UA-0 | PLANNED | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Implementation_Dependencies.md` |
| 12 | Comprehensive Test Case Inventory | UA-0, all | Template exists | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory.csv` |

## Team deliverables

| Deliverable | Owner | Phase | Status | Location |
|---|---|---|---|---|
| Competitor directory (readable view of the registries) | PM-1 | 1 | PLANNED | `01_COMPETITOR_DISCOVERY/Competitor_Directory.md` |
| Coverage report per category | Discovering team | 1 onward | PLANNED | `01_COMPETITOR_DISCOVERY/<platform folder>/Coverage_<category>.md` (template `01_COMPETITOR_DISCOVERY/_Coverage_Report_Template.md`) |
| Discovery notes per batch | Discovering team | 1 | PLANNED | `01_COMPETITOR_DISCOVERY/<platform folder>/Discovery_<batch>.md` |
| Protocol client and network tool dossiers | Team D | 2 | PLANNED | `02_INDIVIDUAL_AUDITS/Other_Applications/<application ID>_Dossier.md` |
| Engine design studies | Team K | 2 (Wave 1) | PLANNED | `03_TECHNICAL_RESEARCH/Download_Engines/Engine_Design_Studies.md` |
| Benchmark method | Team K | 2 (Wave 1) | PLANNED | `03_TECHNICAL_RESEARCH/Download_Engines/Benchmark_Method.md` |
| Android API papers | Team I | every wave | PLANNED | `03_TECHNICAL_RESEARCH/Android_APIs/<topic>.md` (one per topic; storage, background execution, version changes as first three) |
| File-identification system design | UA-2 | 2 (Wave 2), final at 9 | PLANNED | `03_TECHNICAL_RESEARCH/File_Processing/File_Identification_Design.md` |
| Legal-boundary paper (media acquisition) | Team E with Team P | 2 (Wave 2) | PLANNED | `07_FEASIBILITY/Legal_Boundary_Paper.md` |
| Format-handling papers (documents, archives, conversion) | Team Q | 2 (Wave 3) | PLANNED | `03_TECHNICAL_RESEARCH/File_Processing/Format_Handling_<family>.md` |
| Automation inventory | Team G | 2 (Wave 4) | PLANNED | `03_TECHNICAL_RESEARCH/Automation_Workflows/Automation_Inventory.md` |
| Workflow model paper | Team G | 2 (Wave 4) | PLANNED | `03_TECHNICAL_RESEARCH/Automation_Workflows/Workflow_Model.md` |
| Native-versus-server paper | Team L | 2 (Wave 4) | PLANNED | `03_TECHNICAL_RESEARCH/Cloud_Remote/Native_vs_Server.md` |
| Cloud integration paper | Team L, UA-8 | 2 (Wave 4) | PLANNED | `03_TECHNICAL_RESEARCH/Cloud_Remote/Cloud_Integration.md` |
| Network-tools inventory | Team R | 2 (Wave 4) | PLANNED (author's call) | `03_TECHNICAL_RESEARCH/Power_User_Extensibility/Network_Tools_Inventory.md` |
| Plugin-model comparison | Team R | 2 (Wave 4) | PLANNED (author's call) | `03_TECHNICAL_RESEARCH/Power_User_Extensibility/Plugin_Model_Comparison.md` |
| Workstation feasibility paper | Team M | 2 (Wave 5) | PLANNED | `03_TECHNICAL_RESEARCH/Workstation_Computing/Workstation_Feasibility.md` |
| "Still needs a computer" inventory | Team M | 2 (Wave 5) | PLANNED | `03_TECHNICAL_RESEARCH/Workstation_Computing/Still_Needs_A_Computer.md` |
| AI feasibility paper | Team O | 2 (Wave 5) | PLANNED | `03_TECHNICAL_RESEARCH/AI_Search_Indexing/AI_Feasibility.md` |
| Indexing technology comparison | Team O | 2 (Wave 5) | PLANNED | `03_TECHNICAL_RESEARCH/AI_Search_Indexing/Indexing_Comparison.md` |
| Interface pattern catalogue | Team H | every wave | PLANNED | `11_UI_UX/Interface_Pattern_Catalogue.md` |
| Audience needs paper | Team H (H-T6) | 2 (Wave 5) | PLANNED | `11_UI_UX/Audience_Needs.md` |
| Cross-industry opportunity notes | Team N | 2 (Wave 6) | PLANNED | `06_INNOVATION/Cross_Industry_Opportunities.md` |
| Database quality-control record | CB-3, CQO | 3 | PLANNED | `04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md` |
| Written answers to Red Team objections | Board, owning teams | 5 | PLANNED | `05_RED_TEAM/Objection_Responses.md` |
| Prior-art search records | IN-2 | 6 | PLANNED | `06_INNOVATION/Prior_Art_Searches.md` |
| Wave reports and batch reports | PM-1 | every batch | PLANNED | `PROJECT_CONTROL/BATCH_REPORTS/Batch_<batch>.md` |
| Dependency map (Part 1 §11) | RD | 10 | PLANNED | `13_ROADMAP/Dependency_Map.md` |
| Verification logs (team Verifiers) | Each team's Verifier | every batch | PLANNED | `PROJECT_CONTROL/BATCH_REPORTS/Batch_<batch>_Verification_<team>.md` |
| Legal notes on submissions | ADV-1 | every batch where relevant | PLANNED | `07_FEASIBILITY/Legal_Notes_<batch>.md` |
| Feature category scheme | CB-2 | 3 | PLANNED | `04_MASTER_FEATURE_DATABASE/Category_Scheme.md` |
| Engine-embedding table (which products embed which engine) | B-T5 | 2 (Wave 1) | PLANNED | `03_TECHNICAL_RESEARCH/Download_Engines/Engine_Embedding_Table.md` |
| Browser-integration notes for UA-5 | B-T1, C-T1 | 2 (Waves 1–2) | PLANNED | `03_TECHNICAL_RESEARCH/Universal_Acquisition/Browser_Integration_Notes.md` |
| Plugin-model notes for Team R | B-T4 | 2 (Wave 1) | PLANNED | `03_TECHNICAL_RESEARCH/Power_User_Extensibility/Plugin_Model_Notes.md` |
| Original evidence | PM-1 | every batch | Folder and manifest exist, empty | `PROJECT_CONTROL/EVIDENCE_STORE/` with `Evidence_Manifest.csv` |
| New requirements found during research | PM-1 | every batch | Register exists, empty | `PROJECT_CONTROL/NEW_REQUIREMENTS_REGISTER.md` |
| Device testing requests | Raising team | 2 onward | PLANNED | `PROJECT_CONTROL/DEVICE_TESTS/DT-###.md`; tracked in `PROJECT_CONTROL/PENDING_TASKS.md` |

## Phase 0 package (Directive Part 4 Part 7 and Part 5 item 7)

| # | Item | Location | Author | Reviewed by |
|---|---|---|---|---|
| 1 | Final consolidated report | `00_GOVERNANCE/Phase_0_Final_Consolidated_Report.md` | PM-1 | Third reviewer (final changes) |
| 2 | Phase 0 Report, Version 3 (historical, as submitted) | `00_GOVERNANCE/Phase_0_Report.md` | PM-1 | Second reviewer |
| 3 | Decision Log | `00_GOVERNANCE/Decision_Log.md` | PM-1 | Third reviewer |
| 4 | Author's decisions for approval | `00_GOVERNANCE/Author_Decisions_for_Approval.md` | PM-1 | Third reviewer |
| 5 | Phase 0 Review Record (first review) | `00_GOVERNANCE/Phase_0_Review_Record.md` | PM-1, from the first reviewer's findings | Second reviewer |
| 6 | Second Independent Verification Report | `00_GOVERNANCE/Second_Independent_Verification_Report.md` | Second reviewer | Sponsor |
| 7 | Final Change Verification Report | `00_GOVERNANCE/Final_Change_Verification_Report.md` | Third reviewer | Sponsor |
| 8 | Requirement Traceability Matrix and summary | `PROJECT_CONTROL/REQUIREMENT_TRACEABILITY_MATRIX.csv`; `00_GOVERNANCE/Requirement_Traceability_Matrix.md` | Separate drafting agent; summary by script | Second and third reviewers |
| 9 | Board, Team Registry, Agent Assignments | `00_GOVERNANCE/Board_of_Directors.md`; `00_GOVERNANCE/Team_Registry.md`; `00_GOVERNANCE/Agent_Assignments.md` | PM-1 | Third reviewer |
| 10 | Research Standards | `00_GOVERNANCE/Research_Standards.md` | PM-1 | Third reviewer |
| 11 | Deliverables Map | this file | PM-1 | Third reviewer |
| 12 | Project Structure Verification Report; Documentation Inventory | `00_GOVERNANCE/Project_Structure_Verification_Report.md`; `00_GOVERNANCE/Documentation_Inventory.md` | Generated by script from the folder | Third reviewer inspects the archive independently |
| 13 | Research Execution Plan; Six-Wave Plan | `00_GOVERNANCE/Research_Execution_Plan.md`; `00_GOVERNANCE/Six_Wave_Plan.md` | PM-1 | Third reviewer |
| 14 | Master project control files; transfer manifest | `PROJECT_CONTROL/`; `PROJECT_CONTROL/PROJECT_TRANSFER_MANIFEST.md` | PM-1 | Third reviewer |
| 15 | ZIP archive | `BEYOND_ADM.zip`, built after every other item, tested and compared with the folder | PM-1 | Archive test and file-by-file comparison |

## Which gate receives the Part 2 §23 package

Part 2 §23 lists fifteen items and calls the gate "Competitive Baseline Approval", but the list includes product requirements, system architecture and the roadmap, which do not exist until Phases 8–10. My reading (decision D-034.17, awaiting your ruling): the baseline items (competitor registry, audits, feature database, matrix, minimum baseline, evidence coverage, unverified findings, Red Team report) are received at the baseline approval after Phase 5; the complete package is received at the Phase 11 final review, and development authorization depends on that. The "security review" item of the package is DEFERRED (Directive Part 6).

## Deliverables by phase

| Phase | Must produce before its gate |
|---|---|
| 0 | Governance files, standards, registries, templates, this map, the Phase 0 package |
| 1 | Application and technology registries with sources; discovery notes; coverage report per category; provisional tiers; WHAT HAVE WE MISSED? |
| 2 | Verified dossier per Tier 1 and Tier 2 application; technology papers; Universal Acquisition matrices |
| 3 | Consolidated Master Feature Database; traceability file; quality-control record |
| 4 | Draft baseline; feature matrix; evidence coverage report; unverified findings list |
| 5 | Red Team report; written answers to every major objection; Risk Register opened |
| 6 | Innovation proposals, ten fields each, with prior-art search |
| 7 | Android feasibility, legal and licensing, legal restrictions, cost and infrastructure, distribution options, Risk Register (security feasibility: DEFERRED) |
| 8 | PRD, functional and non-functional requirements (with the essential safety section), prioritization, performance standards, quality and acceptance standards, UI/UX specification |
| 9 | Architecture, decision records, database design, API specifications, performance plan (threat model: DEFERRED) |
| 10 | Roadmap, dependency map, testing plan, maintenance and release strategies |
| 11 | Executive Research Report; Final Board Approval Report |
