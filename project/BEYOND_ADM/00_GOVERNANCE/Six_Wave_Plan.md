# Six-Wave Dependency and Prioritization Plan

Approved approach (decision D-016): one broad discovery sweep over every domain in Phase 1, then detailed audits in six waves. This plan has not been executed.

Scope adjustment (Directive Part 6, decisions D-039 and D-040): the dedicated security track is DEFERRED and payment is OUT OF CURRENT SCOPE. Only the six essential safety considerations in Research_Standards §24 remain, inside the waves of the domains that own them. Sponsor's priority: Universal Acquisition, download engines, website compatibility, file formats, protocols, browser integration, media acquisition, file management, document processing, automation, AI, and desktop-class Android capabilities.

The wave contents (section 1) were approved with approach C. The tracks, safeguards and gates in sections 2, 5 and 6 are my own additions and await your ruling (D-054).

## 1. Waves

| Wave | Domains | Lead teams | Main outputs |
|---|---|---|---|
| 1 | Download managers on Android and desktop; download engines; protocols and transfer; acceleration and segmentation; reliability and recovery; Android background execution and storage | A, B, D, K, UA-3, UA-7, UA-9, UA-10 | Dossiers for ADM, IDM and the other Tier 1 managers; Protocol and Transfer Matrix; Download Engine Specification (research draft); Reliability and Recovery Specification; first Android Feasibility findings |
| 2 | Browser integration and content detection; media acquisition; file formats and identification; authentication and encryption compatibility; website and platform compatibility | C, E, UA-1, UA-2, UA-4, UA-5, UA-6 | Browser dossiers; compatibility matrix; File Format Registry; Authentication and Encryption Report; Media Acquisition Specification |
| 3 | File managers; archives; document processing; PDF and office handling; conversion | F, Q | Dossiers; format-handling papers |
| 4 | Automation and workflows; cloud and remote; cross-device sync; network diagnostics and tools; power-user configuration; plugin, scripting and public-API models | G, L, R, UA-8 | Automation inventory; cloud integration paper; native-versus-server paper; network-tools inventory; plugin-model comparison |
| 5 | Workstation use (DeX, monitors, input devices, large screens); AI, OCR, search and indexing | M, O, H | Workstation feasibility paper; "still needs a computer" inventory; AI feasibility paper; interface pattern catalogue |
| 6 | Cross-industry: digital asset management, enterprise content management, developer tools, productivity software, operating systems (cybersecurity tools: DEFERRED) | N | Opportunity notes feeding innovation research |

## 2. Tracks that run through every wave

| Track | Team | What it delivers each wave |
|---|---|---|
| Android OS | I, UA-10 | Platform constraints for that wave's domains, added to the Android Feasibility Report |
| Security and privacy | — | **DEFERRED** (Directive Part 6). Essential safety considerations are covered inside each wave by the owning team (Research_Standards §24), and the Chief Architect checks them at each wave close |
| Legal, licensing and distribution | P | Licence facts for every engine and library met in the wave; channel restrictions per feature |
| Interface and UX | H | Interface patterns from every application audited in the wave |

## 3. Dependencies

| Wave | Needs from earlier work | Why |
|---|---|---|
| 1 | Phase 1 registries; Tier 1 list approved | Audits need a reviewed candidate list |
| 2 | Wave 1 protocol and engine findings | Content detection and media acquisition sit on top of transfer methods |
| 3 | Wave 2 File Format Registry | File, archive and document tools are compared format by format |
| 4 | Waves 1–3 feature inventory | Automation and remote control act on engine and file operations that must be known first |
| 5 | Waves 1–4 | Workstation layouts and AI features operate over everything earlier |
| 6 | Phase 1 cross-industry registry; benefits from Waves 1–5 | Outside ideas are judged against what is already in the database |

Dependencies are on findings, not on calendar. Where a later wave's team is idle and its inputs are not needed, it may start; this is logged.

## 4. Prioritization rules

1. Universal Acquisition has the highest initial priority (Waves 1 and 2).
2. Within a wave, Tier 1 applications are audited before Tier 2. Tiers change order, never depth.
3. Android OS findings that invalidate a feature are raised immediately, not held for a wave boundary. (Security findings: the dedicated track is deferred; an essential-safety gap found in any wave is raised the same way.)
4. Deferred and out-of-scope areas (Research_Standards §25) never hold a wave open.
5. A wave closes only when its dossiers are verified, cross-reviewed and filed, its features are in the Master Feature Database, and its report with WHAT HAVE WE MISSED? is delivered.

## 5. Safeguards against neglecting a domain

1. Phase 1 discovery covers all domains before any wave starts, so every domain has a registry and an owner from the beginning.
2. Every wave report carries a table of all domains with: applications registered, audited, features recorded, coverage, and date last touched.
3. A domain with no activity for two consecutive waves is raised to the Board with a reason or a schedule.
4. Items from any wave's WHAT HAVE WE MISSED? section that belong to a later wave are added to that wave's backlog immediately, with an owner.
5. Phases 3 and 4 (consolidation, draft baseline) run after every wave; the Phase 4 completeness gate applies to the full baseline after Wave 6, so no domain can be skipped on the way to the baseline.

## 6. Gates

| Gate | Decision by |
|---|---|
| Tier 1 list for each wave | Board, then sponsor |
| Each dossier | Verifier, cross-review team, independent reviewer |
| Wave close | Board, then sponsor |
| Draft baseline after each wave | Board |
| Formal baseline (after Wave 6 and the Red Team) | Board, then sponsor |

## 7. Honest limits

Wave contents will change as discovery adds applications, technologies and whole domains; new domains get a team and are placed in a wave or given a wave of their own, with the change logged. The number of sessions each wave needs is unknown until the first batches are measured; no timeline is given.
