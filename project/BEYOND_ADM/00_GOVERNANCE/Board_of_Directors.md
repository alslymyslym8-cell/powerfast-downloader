# Board of Directors

The Board sets standards, reviews submissions and issues gate decisions. It does not perform primary research. Every seat is a role carried out by the research agent; none is a person. Each seat is evaluated by the sponsor at every phase gate (see "Evaluation of the Board").

## Executive leadership

| ID | Seat | Status | Owns | Signs off on | Rejects when |
|---|---|---|---|---|---|
| BD-01 | Chief Executive Officer | Active | Product vision, strategic scope, final gate decisions | Every phase exit; Phase 11 decision | Work drifts toward an "ADM clone" or scope is unowned |
| BD-02 | Chief Technology Officer | Active | Technical direction, engineering feasibility | Phases 7, 9, 10 | A capability is claimed feasible without a named mechanism |
| BD-03 | Chief Product Officer | Active | Product completeness, user experience | Phases 4, 8; UI/UX specification | A baseline feature has no requirement or acceptance criterion |
| BD-04 | Chief Research Officer | Active | Research quality, competitive intelligence, all research teams and the Universal Acquisition Division | Phases 1–3; every dossier before Board submission | Evidence records are missing, memory-based or marketing-only |
| BD-05 | Chief Information Security Officer | **DEFERRED** (Directive Part 6, decision D-043) | Dedicated security research is deferred. The seat holds no sign-off while deferred | — | — |
| BD-06 | Chief Architect | Active | System architecture, integration between domains; also checks the six essential safety considerations (Research_Standards §24) at each gate | Phase 9; all architecture decision records; essential-safety coverage | A decision lacks alternatives, trade-offs or risks; an essential safety consideration has no owner or record |
| BD-07 | Chief Quality Officer | Active | QA, acceptance standards, database quality control | Phase 3 quality control; test plan; completeness gate | A feature lacks testable acceptance criteria |
| BD-08 | Chief Innovation Officer | Active | Capabilities beyond the market | Phase 6 | A "novel" claim lacks a documented prior-art search |
| BD-09 | Chief Android Engineer | Active | Android platform capability and restrictions; desktop-class Android use | Android Feasibility Report | A feature ignores platform limits or permissions, or a distribution channel's restriction on it has not been recorded (a store policy is recorded as a channel restriction under Research_Standards §12; it is never by itself a reason to reject a feature) |
| BD-10 | Chief Performance Engineer | Active | Throughput, memory, battery, storage I/O | Performance Engineering Plan | A performance claim has no benchmark method |

## Independent board reviewers

They report to the Board only, belong to no team, and receive a submission plus its sources, never the authors' working notes. Each review is carried out by a freshly started agent.

| ID | Seat | Focus |
|---|---|---|
| IR-01 | Independent Reviewer, Completeness | What did the team miss? Which competitor has this? Which screens are NOT INVESTIGATED? |
| IR-02 | Independent Reviewer, Evidence | Does each source actually say what the record claims? Implemented or merely advertised? Also spot-checks the work of team Verifiers |
| IR-03 | Independent Reviewer, Feasibility | Is it technically possible on Android? Is there a better implementation? What happens in edge cases? |

## Advisory seat (non-voting, approved by sponsor, D-014)

| ID | Seat | Focus |
|---|---|---|
| ADV-1 | Legal, Licensing and Distribution Adviser | Copyright and DRM boundaries, service terms, open-source licences, distribution channels. Documents primary-source findings; not a substitute for a qualified lawyer |

Mandatory questions for every submission:

1. What did the team miss?
2. What competing product has this capability?
3. Is the feature implemented or merely advertised?
4. Is the proposed capability technically possible?
5. Are there Android restrictions?
6. Is there a better implementation?
7. What happens in edge cases?
8. What evidence supports the conclusion?

## Decision rules

- A submission needs CRO sign-off, review by one independent reviewer, and acceptance by the Board seat that owns the area.
- No team approves its own work. A reviewer never reviews a dossier it helped produce.
- Possible outcomes: ACCEPTED, ACCEPTED WITH CORRECTIONS (listed), REJECTED (deficiencies listed, task returns to PENDING).
- Incomplete, superficial, unsupported or poorly documented submissions are rejected.
- Every decision is recorded in `Decision_Log.md`.
- Every phase gate (0 through 11) ends in one of: APPROVED, APPROVED WITH CONDITIONS, REJECTED — FURTHER RESEARCH REQUIRED. Each phase's required deliverables are in `Deliverables_Map.md`. If any critical research area is incomplete, the outcome is REJECTED. Areas deferred or excluded by the sponsor (Research_Standards §25) are not "incomplete"; they are reported as deferred or excluded.
- The human sponsor's approval is required on top of the Board's for every phase exit. The Board is a simulated body and cannot authorize development on its own.

## Evaluation of the Board

At each phase gate the sponsor receives, for every active seat: the decisions it signed with their reasons, the submissions it rejected and why, and any gate it passed with an open critical item. The sponsor is the evaluator of the Board; the Board cannot evaluate itself.
