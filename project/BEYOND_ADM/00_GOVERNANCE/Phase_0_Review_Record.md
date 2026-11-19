# Phase 0 Independent Review Record

Date: 2026-11-18 · Task: T-015 · Reviewer: a fresh agent given the three directive files and the Phase 0 files, with no access to the author's reasoning. It was asked to check coverage of Directive Part 3 §18, find dropped or contradicted requirements, and list what a planner of Phase 1 would still have to guess.

## Coverage of the 15 required items

13 covered, 2 partial (item 3 teams, item 4 agent responsibilities) at the time of review. Both partials are addressed below.

## Findings and disposition

| # | Finding | Disposition |
|---|---|---|
| 1 | Specialist and cross-cutting agents lacked deliverables, reporting line and evaluation criteria | Fixed in `Agent_Assignments.md` |
| 2 | Teams D, E, CB, RT, IN lacked full registry rows; no team owned Phases 7–10 | Fixed in `Team_Registry.md`; four teams added for Phases 7–10 |
| 3 | Team N was reviewed by the Red Team, which does not exist until Phase 5; Team P had no cross-team reviewer | Fixed: N reviewed by Team M, P by Team J |
| 4 | Agents F-4 and F-5 duplicated Team Q | Fixed: removed from Team F |
| 5 | Browser rows combined desktop and Android, against decision D-006 | Fixed: one row per platform; seed registry now 26 rows |
| 6 | `BATCH_PROGRESS.md` stale and its checklist had six steps instead of nine | Fixed |
| 7 | Directive Part 3 missing from source registry and research index; index incomplete | Fixed |
| 8 | Board file said the CRO owns "teams A–L" | Fixed: all research teams |
| 9 | Three gate outcomes defined only for Phase 11; no deliverables per phase | Fixed in `Board_of_Directors.md`, report §12, `Deliverables_Map.md` |
| 10 | The 23 final deliverables and the approval package had no owner or folder map | Fixed: `Deliverables_Map.md` |
| 11 | Dossier template had no per-screen checklist; "Tier 2 standard audit" could relax depth | Fixed: screen and setting inventory added to template; tiers now set order only, never depth |
| 12 | Phase 4 exit required Red Team completion although Phase 5 follows it | Fixed: Phase 4 issues a draft baseline; formal approval follows Phase 5 |
| 13 | Task T-012 dependency range included itself and a blocked task | Fixed |
| 14 | Feature matrix had no browser columns | Fixed |
| 15 | Decision D-009 shown as in force against Part 3 §15 | Fixed at the time by marking it under revision; since superseded by D-012 after the sponsor's ruling on S-1 |
| 16 | T-015 marked complete without a review record | Fixed: this file |

## Planner's questions and how they were settled

| Question | Settled by | Answer |
|---|---|---|
| Tier criteria and what Tier 2 omits | Author's call | Report §7.5 |
| Where non-application discoveries go | Author's call | `TECHNOLOGY_REGISTRY.csv`; matrices filled in Phase 2 |
| Inclusion bar for candidates | Author's call, following the directives' legal limits | Report §7.5 |
| Review depth in Phase 1 | Author's call | Report §7.5 |
| What applies if Phase 1 is approved without answers to S-1 to S-7 | Stated for sponsor | Proposals apply by default and are logged |
| One row or several for cross-platform products | Existing decision D-006 | One per platform |

Items marked "author's call" are proposals the sponsor can overturn.

## Limits of this review

One reviewer, one pass, same underlying model as the author. It did not check the archive file or the Superpowers repository. The fixes above were made by the author and, at the time this record was written, re-checked only by the author.

At the sponsor's instruction (Directive Part 4, Part 4) a second, fresh reviewer then checked each of the 16 findings and each claimed correction against the archive. Its result: 13 corrections verified, 3 partially verified (findings 1, 2 and 4), none unverified. Details are in `Second_Independent_Verification_Report.md`. Where that report and the "Disposition" column above disagree, the second report governs. An earlier wording of this paragraph stated the second review's outcome before it had happened; the second reviewer caught that, and it is corrected here.

## Appendix: the first reviewer's findings, verbatim

1. Part 1 §2: per-agent deliverables, reporting line and evaluation criteria are missing for specialists in Agent_Assignments.md.
2. Part 3 §5: Teams D, E, CB, RT and IN lack deliverables and review criteria in Team_Registry.md. No architecture specialist team exists, and no team owns Phases 7–10.
3. Team N is "reviewed by Red Team", which only forms at Phase 5, yet N runs in Phase 1 (T-019). Team P has no cross-team reviewer.
4. F-4 and F-5 (archives, documents, conversion) duplicate Q-1, Q-4 and Q-5, and Teams F and Q review each other.
5. D-006 requires one registry entry per platform, but BRW-001 to BRW-005 are single "Desktop + Android" rows in APPLICATION_REGISTRY.csv.
6. BATCH_PROGRESS.md is stale. It lists batches 1A–1D and 1R with 1D as "E, F, L"; PENDING_TASKS has 1A–1H with 1D as E, F, Q, G, L. Its checklist has six steps against nine in Standards §9 (Part 3 §8), omitting source registry, unresolved questions, new requirements and WHAT HAVE WE MISSED.
7. Directive Part 3 is missing from SOURCE_REGISTRY.csv and MASTER_RESEARCH_INDEX.md. The index also omits the UA and 04 templates, and marks governance files "Final" while D-012 to D-017 are only proposed.
8. Board_of_Directors.md says the CRO owns "teams A–L"; Team_Registry says all teams.
9. Part 3 §17: the three gate outcomes are defined only for Phase 11 in Board_of_Directors.md. Report §12 gives exit gates but no deliverables per phase.
10. Part 1 §13 (23 final deliverables) and Part 2 §23 (gate package) have no owner or folder map anywhere; the Risk Register and Executive Report have no home.
11. Part 2 §17: the dossier template has the 16 levels but no per-screen or per-setting checklist. The "Tier 2 standard audit" depth is undefined and risks relaxing the depth rule.
12. Report §12: the Phase 4 exit requires Red Team completion (§21 condition 9), but Phase 5 starts after Phase 4.
13. T-012 depends on "T-007 to T-020", a range that includes blocked T-010 and T-012 itself.
14. Feature_Matrix.csv has no BRW columns.
15. D-009 is "In force" stating Play policy is not binding, against Part 3 §15; this is flagged as S-1.
16. T-015 (independent review) is marked completed, but no review record exists in the files.
