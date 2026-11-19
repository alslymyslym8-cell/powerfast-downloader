# Research Execution Plan

Covers how Phase 1 will be run once authorized, and how every later batch follows the same pattern. **Phase 1 is not authorized.** Nothing in this plan has been executed.

## 1. Preconditions for starting Phase 1

| # | Precondition | State |
|---|---|---|
| 1 | Sponsor explicitly approves the completed Phase 0 package (OI-4) and then authorizes Phase 1 (OI-5) | Not yet |
| 2 | Sponsor rules on the author's decisions listed in `Author_Decisions_for_Approval.md` (OI-2, OI-3, OI-6, OI-7, OI-10, OI-11, OI-12) and on how Superpowers is used (OI-8) | Not yet |
| 3 | New Claude Project exists and holds the control files (OI-1) | Blocked on sponsor (T-028) |
| 4 | Independent reviews complete; what remains unverified is disclosed | Second review: `Second_Independent_Verification_Report.md`. Third review of the final changes: `Final_Change_Verification_Report.md` |

Precondition 3 is the sponsor's own decision S-5. The research agent will not treat it as met, or set it aside, on its own. Proceeding without the project would be a change to S-5 that only the sponsor can make, and it would leave the ZIP as the only durable copy.

## 2. Moving into the new project (sponsor steps)

1. Create a Claude Project named **BEYOND ADM — Universal Digital Platform**.
2. Start a new conversation inside that project and attach the latest `BEYOND_ADM.zip`.
3. Tell me to resume. I will follow `PROJECT_CONTROL/PROJECT_TRANSFER_MANIFEST.md`: check every file's hash, write the documents to the project, read each back and compare, and report the result. Then I continue from `SESSION_HANDOFF.md`.

What the project will hold: every text file in the archive (governance, control files, registries, reports, evidence excerpts and the evidence manifest). Media evidence (screenshots, recordings) cannot be stored as project documents; for those, your originals and the ZIP are the two copies (`PROJECT_CONTROL/EVIDENCE_STORE/README.md`). Limit: I can store and read text documents in a project; I cannot create, rename or delete projects.

## 3. Phase 1 batches

Discovery only. Registry entries with sources; no feature audits. Every team has a batch.

| Batch | Scope | Teams | Pass 1 (method) | Pass 2 (genuinely different method) |
|---|---|---|---|---|
| 1A | Android download managers | A | Store and catalogue listings by category and search term | Code-hosting topic and dependency search; community threads as leads |
| 1B | Desktop download managers and download engines | B, K | Official sites and desktop package repositories | Code-hosting search; tracing which engine each product embeds, from repositories |
| 1C | Browsers; download handling, extension and content-detection models | C, UA-5 | Official browser documentation | Engine-level source documentation; extension-store categories |
| 1D | Media tools; file managers; document, conversion and archive tools; automation tools; cloud, remote and sync tools; network and diagnostic tools; products with plugin or scripting systems | E, UA-6, F, Q, G, L, UA-8, R | Store and catalogue listings per category | Code-hosting search and alternative-listing sites |
| 1E | Protocol clients and libraries; authentication and encryption compatibility (methods and libraries); transfer and segmentation engines; format-identification tools; recovery and resume mechanisms | D, UA-2, UA-3, UA-4, UA-7, UA-9 | Standards bodies and official library sites | Dependency manifests of open-source products found in 1A–1D |
| 1F | Website and platform classes for the compatibility matrix | UA-1 | Official developer and API documentation per class | Supported-site lists published by open-source acquisition tools (as leads to classes, not as targets) |
| 1G | Workstation use; AI, OCR and search; interface, accessibility and localization references; cross-industry products | M, O, H, N | Official platform and vendor documentation and design guidelines | Category leaders outside downloading, via industry catalogues |
| 1H | Android platform capabilities and restrictions; distribution channels; current sideloading rules; business-model precedents (on hold until your ruling on OI-12) | I, UA-10, P | Official platform, store and policy pages | Developer-facing announcements and release notes |
| 1I | **DEFERRED** (Directive Part 6). Was: security, privacy and file-verification tools. Authentication and encryption libraries moved to 1E; hash and integrity tools to 1E (UA-7) and 1D (F) | — | — | — |
| 1X | Independent missing-candidate search across all categories | Independent reviewer (fresh agent) | Its own search, designed without seeing how 1A–1H searched | — |

Team-to-batch coverage: A 1A · B 1B · C 1C · D 1E · E 1D · F 1D · G 1D · H 1G · I 1H · K 1B · L 1D · M 1G · N 1G · O 1G · P 1H · Q 1D · R 1D · UA-1 1F · UA-2 1E · UA-3 1E · UA-4 1E · UA-5 1C · UA-6 1D · UA-7 1E · UA-8 1D · UA-9 1E · UA-10 1H. Team J: DEFERRED, no batch.

Batch 1D is the largest (eight teams, seven product categories). It is dispatched as one sub-brief per category, each with its own coverage report, so its size does not reduce depth.

Payment-related products and features are not searched for (OUT OF CURRENT SCOPE). If a candidate's pricing or in-app purchases appear, they are recorded as facts in its registry row, not researched further.

Each batch records, per entry, the fields in Research_Standards §22, plus licence facts for technologies (Research_Standards §13). Field list: Research_Standards §22; tier criteria: §23.

## 4. How a batch runs

1. **Brief.** PM-1 writes one self-contained brief per agent: scope, the exact record fields, the standards file to read, what not to do (no feature auditing, no memory-based entries, no edits to shared registries), and the return format (rows plus sources plus "what have we missed").
2. **Dispatch.** Independent briefs go out in parallel. The first batch runs at a small width to measure how many agents can run well at once; the measured number is recorded and used afterwards.
3. **Return.** Agents return rows and sources, and give each candidate a **provisional tier** using the criteria in Research_Standards §23. They do not write to shared registries.
4. **Further passes.** Passes 1 and 2 are the minimum. If either of the last two passes added a candidate with provisional Tier 1 or Tier 2, another pass runs with a method not yet used for that category. Passes continue until two successive passes add none (Research_Standards §9a).
5. **Verify.** A fresh Verifier agent re-opens sources: every provisional Tier 1 candidate and at least one row in five of the rest. Rows that fail go back.
6. **File.** PM-1 merges accepted rows into the registries.
7. **Post-batch protocol.** The ten steps in Research_Standards §9, ending with a verified ZIP.
8. **Report.** Batch report to the Board and sponsor: results, the Agent evaluation table (Research_Standards §26), a coverage report per category, the list of unknowns, and WHAT HAVE WE MISSED?.

Tiers stay provisional until the Board ranks them (T-013) and the sponsor approves the Tier 1 list.

A batch is called complete only when its files exist and have been checked in the same session.

## 5. Coverage and stopping

A **category** is one row of scope in the batch table split by platform where that applies (for example "Android download managers", "archive tools", "BitTorrent clients and libraries"). The list of categories is fixed at the start of each batch and extended whenever a new one is found.

One coverage report per category, on `01_COMPETITOR_DISCOVERY/_Coverage_Report_Template.md`, filed beside the discovery notes. It states: search methods used in each pass, candidates found per pass, number new in each pass, number added by the independent search, candidates by provisional tier, known gaps, and the reason discovery is paused.

Discovery of a category pauses only when the three conditions of Research_Standards §9a hold. The rule is a saturation rule with counts; it sets no numeric coverage percentage, because the size of the real market is unknown. Any significant new competitor or technology found later reopens the category. No category is ever labelled fully researched.

## 6. Device testing

When a dossier in Phase 2 reaches an area no source can settle, the team raises a request using `Device_Testing_Request_Template.md`. Requests are batched so the sponsor receives one consolidated list per application.

## 7. Independent review of deliverables

| Deliverable | Reviewed by |
|---|---|
| Discovery registry rows | Verifier agent, then independent missing-candidate search |
| Application dossier | Verifier agent, the cross-review team named in the Team Registry, then an independent reviewer |
| Technology paper or matrix | Verifier agent, cross-review team, then an independent reviewer |
| Consolidated database, baseline | Database QC, independent reviewer IR-02, then the Red Team |
| Governance documents (this package) | Fresh reviewer agent with no access to the author's reasoning |

If a fresh reviewer cannot be started in a session, the deliverable is marked NOT INDEPENDENTLY VERIFIED and the limitation is reported.

## 8. Limits that shape the plan

No app testing in the research environment; no performance measurement; pages behind logins unreachable; some sites refuse automated reading; no memory between conversations; reviewers share the author's underlying model. Each is restated in every batch report where it affected the result.

## 9. Details that are my own decisions

The pass methods per batch, the sampling rate for verification (every provisional Tier 1 candidate and one row in five of the rest), the first-batch width measurement, the sub-briefs for batch 1D and the extra-pass rule are my own design, not your instruction. They await your ruling (D-054).

## 10. After Phase 1

Phase 2 follows `Six_Wave_Plan.md`. The Tier 1 list for Wave 1 needs sponsor approval before any audit begins.
