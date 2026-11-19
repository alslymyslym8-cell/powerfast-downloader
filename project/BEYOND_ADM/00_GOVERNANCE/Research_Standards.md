# Research Standards

Binding on every agent. A submission that breaks these rules is rejected.

**Basis of each section.** Sections that rest on the sponsor's instructions are in force. Sections that rest on my own decisions (author's calls) apply provisionally, so that the documents are complete, but they are **not approved** until the sponsor rules on them in `Author_Decisions_for_Approval.md`.

| Section | Basis |
|---|---|
| §1 rules 1–9; §2; §3; §5 lines 1–16; §6; §7; §8; §9 (ten-step protocol); §11 | Sponsor's directives |
| §1 rules 10–11 | Sponsor's wording placed by me (D-034.5) |
| §4 | Author's call (D-004, D-034.4, D-047, D-067) |
| §10 except its last criterion | Sponsor's directives (Part 1 §3, Part 2 §17–18) |
| §5 lines 17–18; §10 last criterion | Author's call (D-034.6) |
| §9a | Sponsor's S-7 (D-017) |
| §9b | Sponsor's text; ten fields by D-018 |
| §9c | Sponsor's text (Part 3 §3 F) |
| §12 | Sponsor's S-1 (D-012); last sentence D-034.9 |
| §13 | Sponsor's S-2 (D-024); "security status" reading D-063; business-model note OI-12 |
| §14 | Sponsor's S-4 (D-025) |
| §15 | Sponsor's Part 4 (D-028) |
| §16 | Sponsor's Part 4 Part 5 and Part 6 status names; definitions D-052 |
| §17 | Sponsor's Part 1 §9 classes; timing D-032.3, D-034.8 |
| §18 | Sponsor's Part 1 §12 list; owner D-032.4 |
| §19 | Sponsor's Part 3 final principles (D-034.7) |
| §20, §21 | Author's call (D-034.7) |
| §22, §23 | Author's call (D-020, D-053, D-066) |
| §24 | Sponsor's Part 6; the list and owners D-042 |
| §25 | Sponsor's Part 6 (D-039, D-040); applied by D-043 to D-046, D-061 |
| §26 | Author's call (D-049, D-068) |
| §27 | Phase names from the sponsor's Part 3 §17; content D-022, D-053, D-066 |

## 1. Core rules

1. No coding. Templates and documents only.
2. No memory-based claims. Pretrained knowledge may suggest where to look; it is never evidence.
3. No invented citations, screenshots, tests, benchmarks or verification results.
4. Absence of documentation is not proof of absence. Mark UNKNOWN and open an investigation task.
5. Uninspected areas are marked NOT INVESTIGATED, never assumed empty.
6. Primary sources first. Record URL, publication date, application version and access date.
7. When sources conflict, record both, open a conflict note, and investigate.
8. Technically different features are never merged because their names look alike.
9. A batch is complete only after its files are saved and checked.
10. No requirement is skipped, simplified or relaxed silently to save time or effort. A requirement that cannot be met is reported as unmet, with the reason.
11. Research completeness, technical accuracy and product quality take precedence over speed.

## 2. Evidence classes

| Class | Meaning | Counts toward verified baseline? |
|---|---|---|
| A | Officially documented and verified | Yes |
| B | Directly observed through application testing | Yes (currently only via sponsor-supplied testing) |
| C | Verified through accessible source code | Yes |
| D | Supported by credible independent technical evidence | Yes, with confidence noted |
| E | Advertised but not independently verified | No — listed as unverified |
| F | Unconfirmed or unknown | No |

Feature status vocabulary: Verified and implemented · Officially documented, not independently verified · Advertised but unclear · Experimental · Unavailable · Unknown.

## 3. Evidence record (one per feature claim)

Feature ID · Application name · Application version · Platform and OS · Exact feature description · Evidence class · Source URL · Source type · Access date · Documentation section or screenshot reference · Verification status · Confidence (High / Medium / Low) · Notes and limitations.

Stored in `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv`.

## 4. Identifier schemes (permanent, never reused)

| Object | Format | Example |
|---|---|---|
| Application | `AND-###` Android, `DSK-###` desktop, `BRW-###` browser, `ADJ-###` adjacent tool or service | AND-001 |
| Technology or library | `TEC-###` | TEC-001 |
| Website or platform class | `WEB-###` | WEB-001 |
| File format | `FMT-####` (assigned when the Phase 2 registry row is created) | FMT-0001 |
| Protocol or transfer method | `PRT-###` | PRT-001 |
| Test case | `TC-#####` | TC-00001 |
| Board seat | `BD-nn` (two digits); independent reviewers `IR-nn`; advisory `ADV-n` | BD-04, IR-02 |
| Team agent | `<team letter>-T<n>` (one digit after the `T`), for every lettered team including R; division teams `UA-n.m`; Division Director `UA-0`; cross-cutting and later-phase agents `CB-n`, `RT-n`, `IN-n`, `FS-n`, `PR-n`, `AR-n`, `RD-n`, `PM-n`. The `T` keeps team agents apart from decisions `D-###`, historical questions `Q-###` and limitations `LIM-n` | A-T1, D-T1, UA-1.4, R-T1, PM-1 |
| Limitation | `LIM-n` | LIM-1 |
| Open sponsor item | `OI-n` | OI-1 |
| Sponsor decision question | `S-n` | S-1 |
| Requirement (traceability matrix) | `RTM-<source>-<section>-<nn>` | RTM-P1-05-03 |
| Device testing request | `DT-###` | DT-001 |
| Batch | phase number plus a letter; `X` is reserved for the independent search | 1A, 1X |
| Feature | `F-<DOMAIN>-####` | F-ENG-0001 |
| Evidence record | `EV-#####` | EV-00001 |
| Source | `SRC-#####` | SRC-00001 |
| Decision | `D-###` | D-001 |
| Task | `T-###` | T-001 |
| Question (historical; replaced by open items `OI-n`) | `Q-###` | Q-001 |

Feature domain codes: ENG engine · PRO protocols · BRW browser integration · MED media · FIL file management · DOC documents · ARC archives · NET network tools · AUT automation · CLD cloud and remote · AIX AI · SEC essential safety only (dedicated security research deferred, §25) · CFG configuration · SYN sync · PLG plugins · UIX interface · AOS Android platform · MSC other.

## 5. Audit depth checklist (per application)

Each line is marked INSPECTED (with evidence class), PARTIAL, or NOT INVESTIGATED.

1. Main interface and all visible features
2. Every settings screen and submenu
3. Advanced and expert settings
4. Hidden, contextual and long-press actions
5. Download task details and context menus
6. Queue management and scheduling
7. Browser integrations and extensions
8. Supported protocols and file formats
9. Import and export
10. Notifications and background behavior
11. Error handling and recovery
12. Advanced configuration
13. Accessibility and customization
14. Developer APIs and integrations
15. Features documented only in release notes
16. Features found through documentation, source code or controlled testing
17. Release history (all available release notes and changelogs, not only the latest)
18. Developer documentation

## 6. Application dossier (24 sections)

1 Identity and developer · 2 Platforms · 3 Current version and research date · 4 Official documentation and sources · 5 Complete feature inventory · 6 Advanced features · 7 Small features and settings · 8 Hidden or less obvious capabilities · 9 Download engine technologies · 10 Protocols and file types · 11 Browser integrations · 12 Automation · 13 Interface and customization · 14 Performance characteristics · 15 Security and privacy · 16 Offline capabilities · 17 Limitations · 18 Missing features · 19 Pricing and licensing · 20 Strengths and weaknesses · 21 Features worth adopting · 22 Features worth improving · 23 Features not worth implementing · 24 Technical feasibility on Android.

Template: `02_INDIVIDUAL_AUDITS/_Dossier_Template.md`.

## 7. Source hierarchy

1. Official site, official documentation, official repository, source code, release notes, store listing
2. Platform documentation and protocol specifications (Android developer docs, RFCs, standards bodies)
3. Independent technical analysis, reproducible benchmarks, security research
4. Developer discussions, forums, user reviews (leads and class D support only, never sole evidence for class A)

## 8. Legal and ethical boundaries

- Never assume encrypted, DRM-protected or access-controlled content can be legally or technically downloaded.
- Keep four things separate in every record: encrypted connections, authenticated resources, encrypted files, and DRM-protected content.
- Authorized access means legitimate credentials and documented integrations. Unauthorized access and DRM circumvention are never researched as product functionality.
- The Website and Platform Compatibility Matrix records delivery mechanism, authentication model and what the service's terms and documented APIs permit. It does not record ways around access controls.
- Source code is used only where legally accessible; licences are recorded for anything that might be reused.
- Store policies and service terms are researched from their primary text and recorded as constraints.

## 9. Batch protocol

For every batch, in order:

Execute the assigned investigations, then:

1. Save the results.
2. Update the Master Feature Database.
3. Update the source registry.
4. Update the application registry (and the technology registry).
5. Update the progress dashboard and project status.
6. Record unresolved questions.
7. Record newly discovered requirements.
8. Verify that no previous findings were lost (row counts before and after).
9. Create the complete ZIP backup and verify its contents (archive test plus file count against the working folder), then deliver it.
10. Record the exact next task in `SESSION_HANDOFF.md`.

The ZIP is a backup. The project of record is the Claude Project named in decision D-026 once it exists.

Then report to the Board. Every batch report ends with a mandatory section titled **WHAT HAVE WE MISSED?** covering new applications, features, technologies, formats, protocols, use cases, integrations, dependencies, entire product domains and unanswered questions. Requirements found during research that the directives did not state are entered in `PROJECT_CONTROL/NEW_REQUIREMENTS_REGISTER.md`. Original evidence is preserved in `PROJECT_CONTROL/EVIDENCE_STORE/` as described in its README. Each new item gets a unique ID, an evidence record, a database or registry entry, a responsible team, a feasibility note and a backlog entry.

A batch is called complete only after its files exist and a check has been run on them in the same session. An agent's own report of success is not proof.

## 9a. Open-ended discovery and its stopping rules

Every list in the directives is a starting point. Teams continuously ask what applications, technologies, features, formats, transfer mechanisms, Android capabilities, computer-only tasks, automations, combinations and product domains have been missed.

Discovery of a category pauses when all three hold: (1) two successive discovery passes add no new candidate meeting the Tier 1 or Tier 2 criteria, where the two passes use genuinely different sources and methods (for example, store listings versus code-hosting dependency tracing), not the same search reworded; (2) an independent reviewer's separate discovery search, designed without seeing the first two, adds none; (3) the coverage report for the category is filed, stating methods, counts per pass, gaps and the reason for pausing.

Any newly discovered significant competitor or technology reopens the relevant investigation. No category is declared fully researched because the initial list has been completed; the strongest permitted statement is "discovery paused, coverage as reported". Worldwide exhaustiveness is never claimed.

## 9b. Innovation proposals (ten fields)

Problem solved · Existing market alternatives · What is missing from existing solutions · Technical concept · Android feasibility · Required infrastructure · Security and privacy implications · Development complexity · User value · Acceptance criteria. No idea is called unprecedented without a documented prior-art search.

## 9c. Performance claims

Never assume that more parallel connections improve performance. Any performance statement needs a stated measurement method and server-compatibility conditions. Measurements that cannot be run in the research environment are recorded as required tests, not as results.

## 10. Rejection criteria

A submission is rejected if any of these hold: a claim without an evidence record; class E or F presented as verified; a source that does not support its claim; missing version or access date; audit checklist absent; fewer areas marked NOT INVESTIGATED than the evidence can justify; dossier built from the homepage or marketing page alone; screen and setting inventory absent or left blank where sources existed.

## 11. Honest coverage reporting

Every report states: applications audited vs. registered, checklist lines inspected vs. not investigated, share of features by evidence class, and open questions. 100% of discovered features is never described as 100% of features that exist.

## 12. Distribution channels and the baseline

Direct APK is the initial working assumption (decision D-012). Direct APK, Google Play, F-Droid, alternative Android stores and other methods are each assessed for technical restrictions, policies, signing, updates, security, licensing, maintenance and user experience. The strategy is fixed no earlier than Phase 7.

A technically valuable feature is never removed from the research baseline because one channel restricts it. Restrictions are recorded per feature in the `channel_restrictions` field of the feature registry, naming the channel and the policy source. A Board reviewer may reject a submission for failing to record a channel restriction, never for the restriction itself.

## 13. Licence record for every engine, library, SDK and dependency

Recorded in `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` from the first batch: licence · commercial-use permissions · redistribution conditions · modification rights · attribution requirements · copyleft obligations · compatibility with each candidate business model (proprietary commercial, free, open source, freemium, paid, subscription, hybrid) · maintenance status · security status. Each fact carries a source ID. No technology is excluded on licence grounds before Phase 7; incompatibilities are recorded, not acted on. "Security status" means the maintainer's published status (for example, supported versions and published advisories), recorded as a fact; it is not a security audit (§25). A comparative Business Model Options report is deferred: whether it falls inside the payment exclusion of Directive Part 6 awaits the sponsor (open item OI-12). Recording licence compatibility with each model continues, because it is a licence fact, not payment research.

## 14. Device testing by the sponsor

The research environment cannot run applications. When evidence can only come from a device, the team raises a request on `Device_Testing_Request_Template.md` stating: application name; version if known; exact feature or screen; steps to perform; the screenshots or information required; the research question the evidence resolves. Returned evidence is class B, attributed to the sponsor's test with date and version. Direct verification is never claimed where no test took place.

## 15. Independent verification

Every major research deliverable is reviewed by a different agent from its author. The author never approves its own findings. A reviewer is a freshly started agent that receives the deliverable and its sources, not the author's reasoning. Corrections made after a review are re-checked by a reviewer, not by the person who made them.

If a fresh reviewer cannot be started, the deliverable is marked NOT INDEPENDENTLY VERIFIED and the limitation is reported. Independence is never simulated by giving the same agent a different role name. Standing disclosure: all agents run on the same underlying model, and the project controller writes their briefs.

## 16. Requirement traceability

`PROJECT_CONTROL/REQUIREMENT_TRACEABILITY_MATRIX.csv` lists every requirement in the directives and clarifications with its owner, deliverable, location, current status and verification status. An empty folder or template is never recorded as a completed requirement. The matrix is updated at every phase gate.

Current status, one per row:

| Status | Meaning |
|---|---|
| DOCUMENTED | The governance content the requirement asks for exists in a file now. It does not mean every part of the requirement is met; any part not met is stated in `remaining_gaps` |
| PROCESS ESTABLISHED | A standing rule or procedure is written into the standards or plans but has not yet been used in real research |
| PLANNED | A future deliverable with an owner, phase and file location, but no content |
| NOT STARTED | Required, and nothing exists for it yet |
| BLOCKED | Cannot proceed without something outside the research agent's control; the blocker is named |
| DEFERRED | Postponed by the sponsor's scope adjustment of Directive Part 6 (dedicated security research). The requirement is kept and can be reinstated |
| OUT OF CURRENT SCOPE | Excluded by Directive Part 6 (payment, billing, subscription and monetization infrastructure). The requirement is kept on record, not deleted |

Verification status, one per row:

| Value | Exactly what it means |
|---|---|
| INDEPENDENTLY VERIFIED | A reviewer agent that did not write the row opened the file it cites and confirmed that the row's **current status** and **file location** are correct, and neither has changed since that check. It does **not** certify the wording of `remaining_gaps`, and it does not certify that the requirement is met |
| NOT INDEPENDENTLY VERIFIED | No reviewer has confirmed the row, or the row's status or location changed after the reviewer's check |

The verification label is set by script from the reviewers' row-by-row result files, never by hand.

## 17. Feature priority and implementation classes (Directive Part 1 §9)

Priority (P0–P4) is assigned in Phase 8, never earlier. The implementation class is recorded provisionally from Phase 3, used by the Phase 4 baseline rule, and confirmed by the Feasibility team in Phase 7.

| Priority | Meaning |
|---|---|
| P0 | Essential competitive baseline |
| P1 | Important advanced capabilities |
| P2 | Professional and power-user capabilities |
| P3 | Innovative differentiators |
| P4 | Experimental and future capabilities |

Implementation class, one per feature: Android-native · Requires native Android integration · Requires backend infrastructure · Requires third-party service · Requires external application · Restricted or infeasible.

## 18. Quality and acceptance standards (Directive Part 1 §12)

Measurable standards are written in Phase 8 (requirements) and Phase 10 (test plan) by the CQO with Team K and the owning technical teams, in `12_TESTING/Quality_Acceptance_Standards.md`. They are not yet written. The sponsor's starting list, each of which must receive a measurable threshold and a test method: reliable download resumption · accurate file integrity verification · stable large-file downloads · correct handling of interrupted connections · efficient resource consumption · predictable background behavior · no silent data corruption · secure credential management · robust error reporting · comprehensive format handling · accessibility · responsive UI · automated regression testing. Every feature must have explicit acceptance criteria and test cases before the Phase 8 gate.

## 19. Final principles (Directive Part 3)

1. Research before implementation.
2. Evidence before claims.
3. Depth before speed.
4. Completeness before approval.
5. Independent review before acceptance.
6. Technical feasibility before promises.
7. Open-ended discovery rather than closed requirements.
8. Persistent documentation rather than relying on conversation memory.
9. User simplicity combined with professional power.
10. Android-first engineering with a computer-replacement ambition.

Standing question for every team and every batch: "What are we missing that we haven't even thought to ask about yet?"

## 20. Identifiers in Phase 1 and Phase 2

In Phase 1 every engine, library, protocol, format-identification tool and platform class is registered in `TECHNOLOGY_REGISTRY.csv` with a `TEC-` ID. The `PRT-`, `FMT-` and `WEB-` IDs belong to the Universal Acquisition matrices and are assigned in Phase 2 when a matrix row is created; the row's notes field carries the `TEC-` ID it came from.

## 21. Unverified scope pointers

Product and technology names that appear in governance files (team scopes, agent focus lines, recommendations, seed registry rows) are pointers to where research should look. They come from the sponsor's lists or from general knowledge, and none is a finding. Any description attached to such a name is unverified until an evidence record exists.

## 22. Discovery record (Phase 1)

Each Phase 1 entry records: ID · name · developer or maintainer · platforms · category · current version and date · official URL · licence · pricing · maintenance status · relevance note · provisional tier and its reason · source IDs. Technologies also record the licence facts in §13. No feature auditing happens in Phase 1.

## 23. Tier criteria and inclusion rules

| Tier | Criteria | Treatment |
|---|---|---|
| 1 | Named in the directives; or sourced evidence that it leads its category; or sourced evidence of a capability no other candidate has | Full-depth audit, first |
| 2 | Actively maintained, relevant, with features of its own | Full-depth audit, after Tier 1 |
| 3 | Abandoned with no unique capability, a clone of an audited product, or marginal relevance | Registry entry only. Not counted as audited; nothing is concluded about its features. Promoted if later evidence shows a unique capability |

Tiers set the order of audits, never their depth. During discovery tiers are provisional; the Board confirms them after the independent search (task T-013) and the sponsor approves the Tier 1 list.

Inclusion: every relevant candidate is registered, including abandoned products (flagged) and regional ones. Tools whose main use may conflict with a service's terms are registered and studied for how they work, with their legal status recorded; any capability that depends on defeating DRM or access controls is classified "restricted or infeasible" and never enters the baseline.

Phase 1 review: every field carries a source ID, including the provisional tier and its reason (added to the discovery record by D-066); a fresh Verifier re-checks every provisional Tier 1 candidate and at least one row in five of the rest; then the independent search (batch 1X) runs.

## 24. Essential safety considerations (Directive Part 6)

There is no dedicated security research workstream (§25). Only the safety properties the application needs in order to work safely are researched, and each is researched **inside the technical domain that owns it**, as part of that domain's normal work:

| Consideration | Researched by | Recorded in |
|---|---|---|
| Secure credential storage (passwords, tokens, cookies kept in platform-protected storage, never in plain text) | UA-4 | Authentication and Encryption Report |
| Safe network connections (TLS with certificate validation on by default; no silent bypass) | UA-3, UA-4 | Protocol and Transfer Matrix; Authentication and Encryption Report |
| Authentication compatibility (the login and token methods sites actually use) | UA-4, UA-1 | Authentication and Encryption Report; compatibility matrix |
| Basic data protection (sensitive data kept in app-private storage; minimum permissions) | Team I, UA-10 | Android Feasibility Report |
| File integrity verification (checksums and hashes where sources publish them) | UA-7, Team F | Download Engine Specification; file-manager dossiers |
| Safe archive extraction (limits on size, file count and paths, so an archive cannot overwrite other files or fill storage) | Team Q | archive dossiers and format papers |

The Chief Architect (BD-06) checks at each phase gate that these six considerations are covered and collects them into one section of the non-functional requirements in Phase 8. They are not a separate phase, team, deliverable or dependency, and they do not delay any other work.

## 25. Scope exclusions (Directive Part 6)

| Area | Status | What it covers | What stays in scope |
|---|---|---|---|
| Dedicated security research | DEFERRED | Team J; the CISO seat; cybersecurity competitor audits; malware scanning, phishing and malicious-URL protection, sandboxing, secure deletion, supply-chain security; threat model; security architecture; security review and security sign-off; the Red Team's security-vulnerability search; batch 1I; the cybersecurity industry in cross-industry research | The six essential considerations in §24, inside their technical domains |
| Payment | OUT OF CURRENT SCOPE | Payment systems and gateways, billing infrastructure, subscriptions, in-app purchases, payment processing, payment integrations, monetization infrastructure; no payment team or payment deliverable | Recording competitors' pricing and licensing as facts in dossiers (dossier section 19); recording licence compatibility per technology (§13) |

Rules: deferred and excluded requirements stay in the traceability matrix with the status above, never deleted. A feature found during audits that belongs to an excluded area (for example a competitor's in-app purchase or a malware scanner) is still recorded in the feature registry, with `scope_status` set to DEFERRED or OUT OF CURRENT SCOPE, so no finding is discarded. Reinstating an area needs the sponsor's instruction.

## 26. Agent evaluation

Every agent is evaluated by the owner named in `Agent_Assignments.md`, against the criteria named there, at the end of every batch it works in. The batch report carries an **Agent evaluation** table: agent ID · evaluator · each criterion with its measured value · outcome (MEETS STANDARD / BELOW STANDARD) · action. An agent BELOW STANDARD has its output returned and re-checked before filing. No agent evaluates itself, and no agent evaluates an agent in its own team except the team Verifier checking evidence.

## 27. Phases, entry conditions and exit gates

Moved here from the frozen `Phase_0_Report.md` §12 (decision D-053) and updated for Directive Part 6. Every gate ends in a Board decision (APPROVED, APPROVED WITH CONDITIONS, REJECTED — FURTHER RESEARCH REQUIRED) followed by the sponsor's own decision. Required deliverables per phase: `Deliverables_Map.md`.

| Phase | Needs before it can start | Exit gate |
|---|---|---|
| 0 Organization and Research Governance | — | Sponsor approves the Phase 0 package |
| 1 Competitor and Technology Discovery | Phase 0 approved; sponsor's explicit authorization | Registries verified; independent search done; coverage report per category; sponsor approves the Tier 1 list |
| 2 Individual Application and Technology Audits | Tier 1 list approved | Every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted |
| 3 Research Consolidation | Phase 2 dossiers for the wave | Database quality control passed; every feature traces to evidence |
| 4 Competitive Baseline | Phase 3 | Draft baseline issued; completeness conditions 1–8 and 10 (Part 2 §21) met |
| 5 Independent Red Team Review | Phase 4 draft baseline | Every major objection answered in writing; condition 9 met; baseline formally approved |
| 6 Innovation Research | Phase 4; informed by Phase 5 | Each proposal has the ten fields and a prior-art search |
| 7 Technical, Legal, Security and Financial Feasibility (security part DEFERRED) | Phases 4–6 | Technical, legal and financial sign-offs (security sign-off: DEFERRED); essential-safety coverage checked by the Chief Architect; distribution and licence decisions made |
| 8 Product Requirements | Phase 7 | Every feature has ID, priority, acceptance criteria and tests; essential safety section in the non-functional requirements |
| 9 Complete System Architecture | Phase 8 | Alternatives, trade-offs and risks documented for every major decision |
| 10 Development and Testing Roadmap | Phase 9 | Dependency map complete; no unsupported timelines |
| 11 Final Board Approval | All above | APPROVED / APPROVED WITH CONDITIONS / REJECTED, then the sponsor's decision. No coding before this |

Phases 2–4 repeat per wave (`Six_Wave_Plan.md`); Phases 5 onward run once, on the full draft baseline. Deferred and out-of-scope areas (§25) never hold a gate open.
