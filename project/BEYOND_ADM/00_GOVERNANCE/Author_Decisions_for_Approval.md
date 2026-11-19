# Author's Decisions for Approval

Every decision in this project that I made myself, rather than you, is listed here as a separate item. **None is approved.** Each stays an "Author's call" in `Decision_Log.md` until you rule on it. A ruling sheet is at the end.

Section A covers the six decisions you named (D-004, D-006, D-018, D-020, D-021, D-022) in full. Section B splits D-032 and D-034 into their separate changes. Section C covers the remaining decisions of mine, including those made in this round to carry out your instructions of 07:52 and 07:53, and those made after the third review.

Origin key: **Mine** — my own design. **Mine, carrying out yours** — your instruction required something; how it was done is my choice. **Your wording** — your text, placed by me.

---

## A. The six decisions you asked to review

### D-004 — Identifier schemes

- **What I decided.** Permanent IDs for every kind of record: applications `AND-`, `DSK-`, `BRW-`, `ADJ-`; technologies `TEC-`; features `F-<domain>-####`; evidence `EV-`; sources `SRC-`; decisions `D-`; tasks `T-`; formats `FMT-`; protocols `PRT-`; platform classes `WEB-`; test cases `TC-`; plus the agent, Board, open-item and requirement schemes (now Research_Standards §4, as changed by D-034.4 and D-047).
- **Why.** Your directives require "a unique, permanent Feature ID" and "a unique research ID" for each application (Part 2 §19–20). IDs must exist before the first record is written, or records get renumbered later.
- **Alternatives considered.** (1) Plain running numbers for everything — shorter, but an ID would not tell you what kind of record it is. (2) IDs derived from names (for example `ADM-01`) — readable, but they break when products are renamed. (3) Assign IDs only in Phase 3 — avoids early commitment, but Phase 1 and 2 records would have no stable reference.
- **If you accept.** IDs are fixed from the first Phase 1 record; nothing is renumbered.
- **If you reject.** I need your preferred scheme before Phase 1; nothing has an ID yet except the 26 seed applications, so changing now costs nothing.
- **Recommendation.** Accept.

### D-006 — One registry entry and one dossier per platform

- **What I decided.** A product that exists on more than one platform (for example FDM on Android and desktop, Chrome on Android and desktop) gets a separate registry entry and a separate dossier per platform.
- **Why.** The Android and desktop versions of the same product usually differ in features, settings and limits. One merged dossier would hide which features exist where, and you asked for desktop-only and Android-only capabilities to be separated (Part 2 §21 condition 7).
- **Alternatives considered.** (1) One entry per product, with a platform column on each feature — fewer files, but every checklist line would need a split per platform. (2) One entry per product and per-platform dossiers — mixes two ID levels.
- **If you accept.** More dossiers (the seed list already has 10 browser entries instead of 5); clean Android-versus-desktop comparison.
- **If you reject.** I merge the browser rows back to 5 and audit each product once, marking each feature's platform.
- **Recommendation.** Accept.

### D-018 — Longer evidence-record field list, ten innovation fields, Part 3 phase names

- **What I decided.** Where your directives list the same thing twice with differences, use the more complete version: the evidence record uses Part 2's longer field list; innovation proposals use Part 3's ten fields (Part 1 had nine); phase names follow Part 3.
- **Why.** You said not to discard or simplify any earlier requirement (Part 3 preamble). Taking the larger list never drops a field you asked for.
- **Alternatives considered.** (1) Use the latest directive's list only (Part 3) — would drop fields Part 2 required. (2) Ask you each time — slower, and the answer seemed clear.
- **If you accept.** Records carry every field any directive asked for.
- **If you reject.** Tell me which list to follow; no records exist yet.
- **Recommendation.** Accept.

### D-020 — Tiers set order, never depth; tier criteria; Phase 1 inclusion and review rules

- **What I decided.** Candidates found in Phase 1 are put in Tier 1, 2 or 3 (criteria in Research_Standards §23). Tier 1 and Tier 2 both get the full-depth audit; the tier only decides the order. Tier 3 (abandoned clones, marginal relevance) gets a registry entry only and is never counted as audited. Every relevant candidate is registered, including abandoned and regional ones, and tools whose use may conflict with a service's terms (with their legal status recorded). In Phase 1 a fresh Verifier re-checks every Tier 1 candidate and at least one row in five of the rest.
- **Why.** The first reviewer warned that a "standard audit" tier would quietly relax your depth rule. Making tiers about order only keeps every audit at full depth. The one-in-five sample keeps verification cost bounded without leaving any batch unchecked.
- **Alternatives considered.** (1) No tiers — audit everything in discovery order; ADM and IDM could wait behind marginal apps. (2) A lighter "standard" audit for Tier 2 — faster, but conflicts with your no-superficial-audit rule. (3) Verify every row in Phase 1 — strongest, roughly doubles Phase 1 cost.
- **If you accept.** Order is set by tier; depth is the same for every audited product; Tier 3 products are listed but not audited.
- **If you reject.** Tell me whether you want every discovered product audited (no Tier 3), a different sampling rate, or a different ordering rule.
- **Recommendation.** Accept.

### D-021 — Technology registry

- **What I decided.** A separate `PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv` for engines, libraries, SDKs, protocols, format-identification tools and platform classes, with the licence facts you required in S-2.
- **Why.** Your structure has an application registry but nowhere to register non-application discoveries, and S-2 requires licence facts for every engine, library and SDK.
- **Alternatives considered.** (1) Put technologies in the application registry — mixes two kinds of record with different fields. (2) Record technologies only in the Universal Acquisition matrices — those are filled in Phase 2, so Phase 1 discoveries would have no home.
- **If you accept.** Phase 1 registers technologies here with `TEC-` IDs; matrix rows in Phase 2 point back to them.
- **If you reject.** Tell me where technologies should be registered.
- **Recommendation.** Accept.

### D-022 — Teams for Phases 7–10; draft baseline until the Red Team has finished

- **What I decided.** (a) Four teams formed when their phase starts: Feasibility (FS, Phase 7), Product Requirements (PR, Phase 8), Architecture (AR, Phase 9), Roadmap and Quality (RD, Phase 10). (b) Phase 4 produces a **draft** baseline; the Board approves it formally only after the Phase 5 Red Team review.
- **Why.** (a) Your directives define the work of Phases 7–10 but no team to do it. (b) Your completeness gate (Part 2 §21) requires the Red Team's gap analysis before the baseline can be approved, but the Red Team phase comes after the baseline phase. A draft-then-approve sequence resolves the circle without changing either rule.
- **Alternatives considered.** (a) Give Phases 7–10 to existing Board seats directly — fewer roles, but seats would author and approve the same work. (b) Move the Red Team before Phase 4 — changes your phase order.
- **If you accept.** Phases 7–10 have owners; the baseline becomes final only after the Red Team.
- **If you reject (a).** Tell me who should carry Phases 7–10. **If you reject (b).** Tell me whether the Red Team should run before Phase 4 or the completeness gate should be relaxed.
- **Recommendation.** Accept both parts. You can rule on (a) and (b) separately.

---

## B. The separate changes inside D-032 and D-034

Each line is one change. Columns: what I decided · why · alternatives · consequence if rejected · recommendation.

### D-032 (after the traceability matrix drafter's gap report)

| ID | Origin | What I decided | Why | Alternatives | If you reject | Recommendation |
|---|---|---|---|---|---|---|
| D-032.1 | Mine | **Team R** (power-user configuration, network tools, extensibility), agents R-T1 to R-T5, batch 1D, Wave 4 | Three of your fourteen strategic domains (network and protocol tools, power-user configuration, plugin ecosystem) had no owner | Give the three domains to Teams D and G; no new team | Domains 7, 12 and 14 move to D (network tools) and G (configuration, plugins); Team R is removed | Accept |
| D-032.2 | Mine | Ownership table for the fourteen strategic domains | Ownership was implicit; the gap showed in the matrix | Leave implicit | Table removed; ownership read from team scopes | Accept |
| D-032.3 | Your wording | Your P0–P4 and implementation classes written into the standards, priority assigned in Phase 8 | They were written nowhere | — | They stay only in the directive text | Accept |
| D-032.4 | Your wording | Your quality-standards list written into the standards; owner CQO; file in `12_TESTING/` | It had no owner or location | Owner Team K | Choose another owner | Accept |
| D-032.5 | Mine | Locations for Performance Standards and Quality Standards (Security Architecture: now deferred) | Part 3 §15 deliverables had no location | — | Choose other locations | Accept |

### D-034 (after the second verification)

| ID | Origin | What I decided | Why | Alternatives | If you reject | Recommendation |
|---|---|---|---|---|---|---|
| D-034.1 | Mine, carrying out yours | **Batch restructure**: every team placed in a Phase 1 batch (K→1B, UA-5→1C, E/UA-6/UA-8/R→1D, D/UA-9→1E, H→1G, UA-10→1H). The new security batch 1I is now deferred (D-044) | S-3 requires the sweep to cover all domains; reviewer found teams with no batch | One batch per team (about 28 batches) | Tell me the batch layout you want | Accept |
| D-034.2 | Mine | Independent search batch named 1X (was 1R) | Avoids confusion with Team R | Keep 1R | Name reverts | Accept |
| D-034.3 | Mine, carrying out yours | **Execution process**: provisional tiers during discovery; extra passes until two successive passes add nothing; "category" defined; coverage report template | Your S-7 rule could not be met with exactly two passes | Fixed two passes, stopping rule applied loosely | Plan returns to two fixed passes; S-7 condition 1 may not hold | Accept |
| D-034.4 | Mine | Open items named OI-n; ID schemes for agents, requirements, device tests, batches | Identifier collisions | Keep O-n | Collision with Team O agents returns | Accept |
| D-034.5 | Your wording | Your "no silent relaxation" and "completeness over speed" as standards rules | They were written nowhere | — | Stay only in directive text | Accept |
| D-034.6 | Mine, carrying out yours | Audit checklist 16→18 lines (release history, developer documentation); missing screen inventory is a rejection reason | Part 4 Part 3 A names both | Keep 16 lines | Release history and developer docs covered only inside other lines | Accept |
| D-034.7 | Mine (§20, §21); your wording (§19) | §19 your final principles; §20 Phase 1 uses `TEC-` IDs; §21 product names in governance files are unverified | Gaps found by reviewer | — | Each section can be removed separately | Accept |
| D-034.8 | Mine | Implementation class recorded provisionally from Phase 3 | Phase 4 baseline rule needs it | Keep "Phase 8, never earlier" | Phase 4 baseline cannot apply its feasibility test | Accept |
| D-034.9 | Mine, carrying out yours | Store policy is recorded as a channel restriction, never a reason to reject | Conflict with your S-1 condition | — | Conflict with S-1 returns | Accept |
| D-034.10 | Mine, carrying out yours | Your full scope lists made part of each team's scope; omitted items restored | Scopes had been shortened, against "do not simplify" | — | Shortened scopes return | Accept |
| D-034.11 | Mine | Ownership table for the seventeen industries (cybersecurity now deferred) | Industries had no owner | Leave to Team N | Team N owns all outside industries | Accept |
| D-034.12 | Mine | **Audience research** owned by Team H with new agent **H-T6**; per-group inventory by Team M | No team owned your audience list | Give it to the requirements team in Phase 8 | Audience research waits until Phase 8 | Accept |
| D-034.13 | Mine | Acceptance criteria by kind of deliverable (now per team, D-049) | Teams lacked criteria | — | Superseded anyway by D-049 | Accept |
| D-034.14 | Mine | **Agent P-T6 and a Business Model Options report** | S-2 lists seven business models | — | P-T6 and the report removed | See OI-12: rule there first |
| D-034.15 | Mine | **New files and folders**: evidence store, new-requirements register, chat clarifications file, coverage template | Requirements with no home | Keep these in existing files | Their content moves into the batch reports | Accept |
| D-034.16 | Mine | **Registry change**: `maintenance_status` and `relevance_note` columns in the application registry; unverified seed details marked | The discovery record needs both | Put them in notes | Columns removed | Accept |
| D-034.17 | Mine | Part 2 §23 package received in two steps (baseline items after Phase 5; complete at Phase 11) | The package includes items that exist only after Phase 10 | Receive everything at Phase 11 only | Baseline approval waits until Phase 11 | Accept |
| D-034.18 | Mine | Owner changes: Red Team opens the Risk Register; requirements team owns UI/UX with H and M | Owner conflicts | — | Name the owners you prefer | Accept |
| D-034.19 | Mine | Team F reviewed by L | F and Q reviewed each other | — | Already replaced by D-048 | No ruling needed (superseded) |
| D-034.20 | Mine | Baseline file wording follows D-022 | Consistency | — | Follows your ruling on D-022(b) | Follows D-022 |

---

## C. My other decisions

Lettered parts, for example (a)–(d), can be ruled on separately.

| ID | Origin | What I decided | Why | Alternative considered | If you reject | Recommendation |
|---|---|---|---|---|---|---|
| D-003 | Mine | Your directive texts filed in `00_GOVERNANCE/` as the charter | Later sessions need the original wording | Keep them only in the conversation | Later sessions lose the original wording | Accept |
| D-005 | Mine | Evidence class B (direct observation) comes only from your device tests | I have no device or emulator | Treat no evidence as class B | Your screenshots would be ranked lower than they deserve | Accept |
| D-007 | Mine | Every phase exit needs your approval on top of the Board's | The Board is simulated; matches your later instructions | Board alone closes phases 2–10 | Phases could close without you | Accept |
| D-008 (method) | Mine | Superpowers followed by hand, not installed | It could not be installed from the conversation | Enable the plugin yourself in the new project (OI-8) | Nothing changes until you enable it | Accept, or enable the plugin |
| D-010.1 | Mine | Where directives differ, keep the larger set; where they conflict, the later instruction governs | You said "do not discard" but gave no conflict rule | Ask you on every conflict | Each conflict waits for you | Accept |
| D-031 | Mine | Chat clarifications are part of the mandate | Some instructions came only in chat | Only attached files count | "Direct apk" and the Superpowers instructions lose force | Accept |
| D-041 | Mine, carrying out yours | **UA-4 kept**, renamed "Authentication and Encryption Compatibility", staffed by Team D only | Part 6 keeps authentication compatibility and credential handling in their domain | Merge UA-4 into UA-3 | UA-3 takes the work; UA-4 removed | Accept |
| D-042 (a–d) | Mine, carrying out yours | **Six essential safety considerations**: (a) the list; (b) one owning team each; (c) Chief Architect check at each gate; (d) safe archive extraction included (my addition) | Part 6 names the essentials | Keep only the items you named | Rule on (d) separately if you want it removed | Accept (a)–(d) |
| D-043 | Mine, carrying out yours | **Team J, its agents and the CISO seat deferred**; essential parts moved to UA-4, Q-T5, P-T1 | Carries out your deferral | Delete them | The record of their scope would be lost | Accept |
| D-044 | Mine, carrying out yours | **Batch 1I deferred**; its in-scope parts moved to 1E and 1D | Carries out your deferral | Keep 1I with a reduced scope | A security batch would remain | Accept |
| D-045 (a–h) | Mine, carrying out yours | **Deferred**: (a) threat model; (b) security architecture; (c) security review; (d) security part of the Security and Legal Restrictions Report; (e) security sign-off at Phase 7; (f) Red Team security search; (g) cybersecurity industry. (h) Legal part kept as Legal Restrictions Report | Carries out your deferral | Keep any of (a)–(g) | Name the item to keep | Accept (a)–(h) |
| D-046 | Mine, carrying out yours | **Registry change**: `scope_status` column in the feature registry | Excluded features recorded, not discarded | Note in free text | Harder to filter | Accept |
| D-047 | Mine | **Board seats `BD-nn`, reviewers `IR-nn`** | Removes the B-1 / B-01 collision | Keep B-0n and document it | Near-collision returns | Accept |
| D-048 | Mine | **Review map** with no mutual pairs | Reviewer found five mutual pairs | Keep pairs, rely on independent reviewers | Pairs return | Accept |
| D-049 (a–d) | Mine | (a) **Per-agent deliverables, evaluators and criteria**; (b) evaluation at every batch with an Agent evaluation table; (c) per-team acceptance criteria; (d) criteria for Team G's and Team L's papers, added after the third review | First-review finding 1 | Generic role descriptions | Finding 1 reopens | Accept (a)–(d) |
| D-050 (a–b) | Mine | (a) **Exact file names** for every deliverable; (b) **five research subfolders** | Locations were vague | Use existing folders only | Deliverables go to the nearest existing folder | Accept (a)–(b) |
| D-051 | Mine | **Evidence preservation method** (hashes, excerpts, archive links, commit hashes, you keep media originals) | Evidence would exist only in the ZIP | Keep full page copies | Copyright risk; I recommend against | Accept |
| D-052 | Mine (definitions); your terms | Matrix statuses DEFERRED and OUT OF CURRENT SCOPE; exact meaning of INDEPENDENTLY VERIFIED | Part 5 item 4; Part 6 §4 | Leave undefined | Labels stay ambiguous | Accept |
| D-053 | Mine | Phase_0_Report.md frozen as historical; consolidated report is the report of record | Two documents defining the same rules drift apart | Keep updating Phase_0_Report.md | Both documents must be maintained | Accept |
| D-054 (a–g) | Mine | **Wave and execution plan details**: (a) cross-wave tracks; (b) safeguards against neglecting a domain; (c) gates; (d) pass methods per batch; (e) one-in-five sampling; (f) first-batch width measurement; (g) 1D sub-briefs | Needed to make approach C executable | Your own design for any part | Name the part to change | Accept (a)–(g) |
| D-055 | Mine | "Record" status; my earlier decisions relabelled "Author's call" | Part 5 item 1 | Keep the old labels | My decisions would look approved | Accept |
| D-056 | Mine | **Transfer method** to the new project: write, read back, compare by hash | Part 5 item 6 | Copy without checking | Transfer unverified | Accept |
| D-059 | Mine | You evaluate every Board seat at each gate; each independent review is a freshly started agent; IR-02 spot-checks Verifiers | Evaluation ownership (Part 5 item 4) | Board evaluates itself | No one evaluates the Board | Accept |
| D-061 | Mine, reading yours | Deferred or excluded areas are not "incomplete" at a gate and never hold a gate or wave open | Part 6: security must not delay the project | Treat them as incomplete | Every gate would be REJECTED while security is deferred | Accept |
| D-062 | Mine, carrying out yours | Dossier section 15 and the `security_implications` field limited to the six essential considerations | Part 6: no extensive cybersecurity audits | Full security section in every dossier | Conflicts with Part 6 | Accept |
| D-063 | Mine | S-2 "security status" means the maintainer's published status, not a security audit | Reconciles S-2 with Part 6 | Drop the field | S-2 condition not met | Accept |
| D-064 | Mine | Folders `09_SYSTEM_ARCHITECTURE/ADR/`, `PROJECT_CONTROL/BATCH_REPORTS/`, `PROJECT_CONTROL/DEVICE_TESTS/`; notice `10_SECURITY/README.md` | Parent folders for planned files; explains the deferred folder | Create folders when first used | Planned paths point to missing folders | Accept |
| D-065 | Mine | Chief Android Engineer also owns desktop-class Android use | Your priority list names it; no seat owned it | Give it to the CPO | Name the owner you prefer | Accept |
| D-066 | Mine | Moved rules changed content: discovery record gains "provisional tier and its reason"; Phase 1 exit adds coverage reports; Phase 8 exit adds the essential safety section | Consistency with D-034.3 and D-042 | Move the rules unchanged | Rules stop matching the plan | Accept |
| D-067 | Mine | Team agent IDs `<team letter>-T<n>`; limitations `LIM-n` | Third review: ID collisions | Keep old IDs and document them | Collision L-1 returns | Accept |
| D-068 | Mine | Specialists' coverage evaluated by the CRO; Red Team agents report to the CEO and are reviewed by IR-01 | Third review: rule contradiction; no named seat | Allow Lead Analysts to evaluate their own team | Standards §26 must change | Accept |
| D-069 | Mine | File locations for the dependency map, Verifier logs, legal notes, category scheme, engine-embedding table and two sets of notes | Third review: deliverables without a file | Leave them to the batch briefs | Deliverables without a home | Accept |

### Parts of D-034 that bundle several changes

Rule on each part separately if you wish; the main table above in section B gives the reasons.

| ID | Parts |
|---|---|
| D-034.3 | (a) provisional tiers during discovery; (b) extra passes until two successive passes add nothing; (c) definition of "category"; (d) coverage report template |
| D-034.6 | (a) checklist line 17, release history; (b) line 18, developer documentation; (c) missing screen inventory as a rejection reason |
| D-034.7 | (a) §19 final principles; (b) §20 `TEC-` IDs first; (c) §21 unverified scope pointers |
| D-034.15 | (a) evidence store folder; (b) new-requirements register; (c) chat clarifications file; (d) coverage template |
| D-034.18 | (a) Red Team opens the Risk Register; (b) requirements team owns UI/UX with H and M; (c) locations for team deliverables, quality-control record, legal-boundary paper |

Already reverted after the third review, so nothing to rule on (D-070): Phase 7 keeps your name for it; "key management" restored to UA-4; criteria for technology papers restored.

---

## D. Ruling sheet

You can answer in one line, for example: "Approve all recommended; reject D-032.1; OI-12: exclude business models." Anything you do not mention stays an Author's call and is not treated as approved.

| Decision | Your ruling |
|---|---|
| D-003, D-004, D-005, D-006, D-007, D-008 (method), D-010.1, D-018, D-020, D-021, D-022 (a), D-022 (b), D-031 | |
| D-032.1, D-032.2, D-032.3, D-032.4, D-032.5 | |
| D-034.1 to D-034.13 (with parts of .3, .6, .7), D-034.15 (parts a–d), D-034.16 to D-034.18 (parts of .18), D-034.20 | |
| D-034.14 together with OI-12 (business models) | |
| D-041 to D-056 (with parts of D-042, D-045, D-049, D-050, D-054) | |
| D-059, D-061 to D-069 (D-060 is unused) | |
