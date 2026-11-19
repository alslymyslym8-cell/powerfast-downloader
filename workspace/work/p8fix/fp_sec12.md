

## 12. Correction round 3 (PR, 2026-11-18)

Inputs: the 18:34 master (2,738 rows), D-077, D-078, D-079, the Red Team report (21 objections), the Phases 1–7 independent review (C-1…C-18), the Phase 8–10 final check (open items), the Phase 6 prior-art round (GIP §7 C-1…C-10 and §9 C-11…C-17), `07_FEASIBILITY/Circumvention_Exclusions.md` (already applied; kept unchanged). Every count below was produced with Python over the CSVs; the CSVs were parsed with the `csv` module after the change (same 16-column and 13-column headers, IDs unique).

### 12.1 Re-sync with the 18:34 master

| Change | Rows | Detail |
|---|---|---|
| Added | 16 | 13 prioritised: A-0120 (P2, R3; survivor of C-0341), FDM-0197 (P1, R2; standard-UA boundary), FLD-0071, FLD-0074, TTL-0062 (P1, R2, RSS), FDM-0276, TTL-0056 (P1, R3, remote control), A-0447 (P2, R4; survivor of B-0707), B-0027 (P1, R2; survivor of A-0498), B-0613 (P1, R2; survivor of A-0537), FDM-0183, FDM-0211 (P1, R2), TDM-0127 (P1, R2). 3 not features: ADM-0465 and TDM-0143 (UI copy), TDM-0230 (permission, APK annex). Sources: `research/merge_review2_summary.md`, `adm_merge_review2_summary.md` |
| Retired (marked, not deleted) | 5 | A-0498 → B-0027; A-0537 → B-0613; B-0707 → A-0447; C-0341 → A-0120 (each survivor's notes say "merged duplicate …"); ADM-0299 → A-0232, B-0592 (`adm_merge_review2.csv`: MISSED MATCH). Each keeps a marker row: priority "RETIRED (ID no longer in the baseline)" |
| Re-tiered by the master | 3 | A-0070 and A-0373 T1 → T2 (their only Android citation, FDM-0040 / FDM-0064, was WRONG in merge review 2): P1 R2 → P2 R3. B-0387 T1 → T2 with low feasibility: P2 R3 → P4 Unscheduled |
| Evidence status changed by the master | 0 | — |

### 12.2 R1 reduced to a shippable size (RT-OBJ-012)

R1 held 498 rows (491 P0 + 7 innovations), including 48 torrent rows, 47 built-in-browser rows, about 30 message strings and claims without behaviour. It is now two releases:

| Step | Effect on R1 | Rule |
|---|---|---|
| 1. Messages and labels out (RT-OBJ-003) | −29 rows (ADM status and error strings, ADM-0305, ADM-0399) | They stay as UI copy of FR-280 / FR-281 and other parents: both languages, reason code and suggested action are still acceptance criteria |
| 2. Duplicates merged (RT-OBJ-004) | −8 rows | Survivors keep the behaviour and both entry points |
| 3. P0-by-rule exceptions (RT-OBJ-007, C-6) | −8 rows | A-0018, A-0019, C-0368, C-0505, C-0510 not features; C-0515 excluded (no Play listing, D-077); C-0407 → P1 R2; A-0395 → P2 R3 |
| 4. D-079 hold | −1 row | ODM-1347 (the safety property stays required by NFR-SAF-02) |
| 5. Split | R1a 350, R1b 101 | **R1a — MVP core**: engine, journal, resume after process death and power cuts, capture by share / clipboard-on-return / intent, queue, scheduler, notifications, storage, list and settings, Arabic-first, accessibility, updater. **R1b — MVP completion**: all torrent rows (A4), built-in browser (B2), stream capture and HLS/DASH (B3, A-0156, A-0157 in new FR-384), overlay rows (FR-221). No FR spans both |

R1a + R1b = 451 rows (444 P0 + N-003, N-006, N-008 at P1 + N-004, N-084, N-085, N-086 at P3). R1a alone is 350 rows in 73 FRs; most of its rows are single settings or list behaviours of ADM's own screens (C1: 98 rows). It is shippable without torrent and browser because ADM users can add links by share, clipboard and intent from any browser.

Conditions on the R1a freeze (proposed to the Phase 10 roadmap, not edited here): (a) velocity measured in R0 and the estimate re-done from it (Development_Roadmap §5.3 method); (b) device results of S6 and S7 (background survival, six-hour limit) and DT-001 (ADM device inventory) in hand; (c) the 24 R1a rows still "likely" or "unverified" re-checked; (d) a beta criterion reachable without Google registration (D-077: limited distribution covers 20 devices; direct APK works until the global verification phase).

### 12.3 D-079 holds

680 prioritised rows rest only on the third-party repackaged 1DM+ 20.0 APK (`found_in` = "1DM+ 20.0" alone in the master). Their release is "Held pending DT-002 (D-079; proposed Rn)"; scope "IN SCOPE — HELD PENDING DT-002"; priority shows the proposal (P1 676, P2 3, P0 1); they stay in their FRs, marked "Held rows (D-079)". By proposed release: R2 669, R3 7, R4 3, R1 1. Largest groups: B2 browser 297, C1 59, C3 47, B3 45, B1 35, A4 30. D-079 speaks of 759 held R2 rows: the difference is the 89 1DM+-only rows that this round classified as UI copy (68) or APK annex (21), which are not features at all, plus 2 rows already classed otherwise. 49 test cases whose every row is held now have status HELD. Tier and evidence status are copied from the master unchanged; the master owner applies the D-079 re-labelling (class D, Low, "repackaged source").

### 12.4 Not features: UI copy and APK evidence annex (RT-OBJ-002, RT-OBJ-003)

- **UI copy and messages — 99 rows** (30 ADM, 68 1DM+, 1 Turbo DM; 29 of them were P0 in R1). Screen used: subcategory "Status/Error…", "Errors", "Status" for strings; sentence strings ending in "?" or "." or holding `%s`; one-word labels such as "DOWNLOADING" and "Sign In"; then checked by hand. False positives kept as features: protocol rows (A-0149, A-0166, A-0176, A-0177), option rows read from strings (ODM-1173…ODM-1179), state machines (C-0023, C-0024, C-0025, FDM-0018), the message catalogue itself (C-0432, C-0433, C-0434, C-0423, C-0424), settings phrased as sentences (ODM-1207, ODM-1002, ODM-0375, ODM-1053, ODM-0880, ODM-0288, ODM-1181), indicators (ODM-0812, ODM-0818, ODM-1161) and ODM-0990 (survivor of FDM-0172). Each UI-copy row names its parent FR in `scope_status`; the parent FR has one criterion for the attached messages.
- **APK evidence annex — 22 rows**: 1DM+ permission names (ODM-1299, ODM-1305, ODM-1307…ODM-1315, ODM-1317, ODM-1318), components (ODM-1335…ODM-1337, ODM-1340, ODM-1341, ODM-1343) and TDM-0230. **Struck from scope** as possible repackager additions: ODM-1338 (VPN service), ODM-1339 (logcat capture), and ODM-1287 (remote banner system; already out of scope as payment). NFR-PRIV-06 now requires every permission to be on the approved list and justified by a named FR.
- The Red Team's screen estimated about 245 rows; this round's hand-checked count is 121 (99 + 22). The difference is mostly single-word option and menu labels (for example "Search", "Delete", "Text size"), which this round left as features because each names a control with behaviour; a finer split is proposed for the full-baseline re-run.

### 12.5 Duplicates (RT-OBJ-004)

| Alias (kept, not deleted) | Survivor | Survivor FR |
|---|---|---|
| C-0281 "Beautiful" cleaned file name | B-0541 | FR-167 |
| C-0445 Share / Send target | B-0001 | FR-082 |
| C-0279 FAT32 large-file error | A-0091 | FR-006 |
| B-0083 Per-task proxy | A-0246 | FR-032 |
| B-0194 Refresh an expired link from the browser | A-0142 | FR-006 |
| B-0501 Verify against an expected hash | A-0095 | FR-004 |
| C-0144 Start / stop all from notification | A-0512 | FR-073 |
| B-0089 Download later / add paused | A-0511 | FR-073 |
| C-0232 In-app language picker | C-0231 | FR-234 |

C-0459 (start-all / pause-all service actions) is kept separate: ADM merge review 2 shows it is the intent-based mechanism, different from the menu actions. Tests that named an alias were re-pointed to the survivor.

### 12.6 P0-by-rule exceptions and other single-row decisions

| Row | Was | Now | Reason |
|---|---|---|---|
| A-0018 Mobile-network accelerator | P0, R1, FR-001 | NOT A FEATURE | Marketing claim without defined behaviour (RT-OBJ-007); measurable behaviour is in FR-001 and N-006 |
| A-0019 File-host accelerator claim | P0, R1, FR-001 | NOT A FEATURE | Marketing claim only |
| C-0368 No account required | P0, R1, FR-270 | NOT A FEATURE | Principle; carried by NFR-PRIV-04 |
| C-0505 Store distribution channels | P0, R1, FR-302 | NOT A FEATURE | Competitor channel fact; our channels follow D-077 |
| C-0510 Sibling build outside the store | P0, R1, FR-302 | NOT A FEATURE | Unverified fact about ADM |
| C-0515 Rate-this-app link | P0, R1, FR-302 | EXCLUDED (channel) | Opens a Play listing; D-077 means none exists |
| C-0407 Statistics on past downloads | P0, R1, FR-281 | P1, R2, FR-282 | No ADM screen (own note) |
| A-0395 Association switches | P0, R1, FR-050 | P2, R3, FR-063 | ADM merge review 2: ADM has no such switches; qBittorrent (desktop) remains |
| A-0221 Embedded libcurl engine | P1, R2, FR-350 | P2, R3, FR-029 | Review C-12; ADR-002 Option C rejects libcurl (Download_Engine_Specification P-4) |
| A-0232, B-0592, B-0641 Wi-Fi toggles | NOT PRIORITISED (BLOCKED) | EXCLUDED (infeasible) | Review C-18 |
| B-0276, A-0043, A-0220 | NOT PRIORITISED (BLOCKED) | same, labelled "pack/companion only" | Review C-18 |
| A-0265 Certificate pinning | P2, R3 | unchanged, note added | Final check NF-6: a user feature, not product supply-chain security |
| 73 rows "confirmed" whose own text says part is unverified | — | note "re-check before build" | RT-OBJ-006 / C-7 |

### 12.7 Phase 6 (innovation) changes

| GIP item | Applied | Rows / FRs |
|---|---|---|
| C-1 | Yes (PR) — N-003, N-006, N-008 P3 → P1, release R1a unchanged | FR-327, FR-328, FR-319 |
| C-2 | **No** — N-111 to P1 R2 waits for the Board ruling on finding F-11 (§25 supply-chain deferral; review C-9) | FR-324 (criterion C-9 added) |
| C-3 | In part — the display-safety part of N-062 is a criterion of FR-329 (R1a); the warning part stays P3 R5; nothing malware-related | FR-329, N-062 |
| C-4 / C-13 | Yes — signature list: N-007 and N-022 join; N-008 and N-064 leave; no priority change by itself | FR-333, FR-382, FR-319, FR-326 |
| C-5 | **No** — N-013 commit card in R2 is an option that needs a roadmap check by PM | — |
| C-6 | Yes (PR) — N-101 thermal back-off R5 → R2 (P3) | FR-380 |
| C-7 / C-12 | Yes — novelty text replaced for all 106 innovation rows that have a verdict in `Prior_Art_Searches.md` §4 / §6.4 (includes the 44 "not found in any app examined" rows and the 18 narrowed labels) | CSV `rationale` |
| C-8 | Yes — per-idea criteria from GIP §5 field 10 replace the generic "success measure" line in grouped innovation FRs | FR-334…FR-347, FR-374…FR-381 |
| C-9 | Yes — "no Google account, no Play metadata"; advanced flow after the global phase (D-077) | FR-323, FR-324 |
| C-10 | Not this round (signature criteria of GIP §3 beyond Phase 8 are for Phase 10) | — |
| C-11 | Yes (Board-approved under D-076) — N-048 → R-0070, N-050 → R-0078, N-051 → a new staging row (F-Droid-compatible repository client, to be proposed to the registry); FR-338 loses three ideas | CSV, FR-338 |
| C-14 | Yes — N-022 waste meter R5 → R2 (P3), own FR-382 | FR-382 |
| C-15 | Yes — N-107 delta self-updates R5+ → R3 (P3), own FR-383 with the hash and signing-certificate check and full-package fallback | FR-383 |
| C-16 | Yes — F-Droid nearby swap and USB/SD mirrors added as alternatives of N-106; novelty narrowed | FR-323 |
| C-17 | Yes — recorded; N-052, N-110, N-112 stay P3 R5+ until the F-11 ruling; reuse the F-Droid trust model if kept | CSV notes |

### 12.8 Red Team objections that concern Phase 8

| Objection | Status in Phase 8 files | Where |
|---|---|---|
| RT-OBJ-001 baseline gate not passed | Recorded: Phase 8 carries the condition "re-derive after baseline approval" | §7 |
| RT-OBJ-002 repackaged 1DM+ rows | **Fixed** for Phase 8: D-079 holds (680), APK annex (22), three struck rows, NFR-PRIV-06 approved-list rule | §12.3, §12.4; NFR |
| RT-OBJ-003 UI strings are not features | **Fixed** (121 rows; residual single-word labels left for the re-run) | §12.4 |
| RT-OBJ-004 duplicates in T0 | **Fixed** (9 pairs) | §12.5 |
| RT-OBJ-005 unreviewed merge maps | Answered upstream: merge review 2 checked all 703 FDM/Turbo/torrent and 489 ADM MATCH rows (7.0% and 4.7% meaning errors); its result is in the 18:34 master used here | §12.1 |
| RT-OBJ-006 status vs evidence | **Partly**: 73 rows flagged "re-check before build"; class A–F per claim is the master owner's job | CSV rationale |
| RT-OBJ-007 T0 rows ADM does not have | **Fixed** for the named rows; the full re-tier from `adm_apk_delta.csv` is the master owner's | §12.6 |
| RT-OBJ-008 tier errors (R-0078, A-0152, A-0017) | Not fixed here (tier is copied from the master); re-tier proposed; R-0078 absorbs N-050 | CSV notes |
| RT-OBJ-009 D-077 not carried | **Fixed** in Phase 8: FR-294, FR-302, FR-323, FR-324, FR-383, NFR-COMP-06/09, PRD §1, §7, §10; test plan §7 | PRD, NFR, FR |
| RT-OBJ-010 access-control evasion | Already fixed (circumvention correction, §4.8); kept | §4.8 |
| RT-OBJ-011 tests cover bundles | **Partly**: tests citing removed rows amended or retired; 17 new cases, including first cases for two P2 FRs; P2–P4 still mostly untested (rule kept: one case per row before its release) | `Test_Case_Inventory_staging.csv`; QAS |
| RT-OBJ-012 R1 too big | **Fixed** in Phase 8 (R1a 350 / R1b 101); roadmap and velocity measurement are Phase 10's | §12.2 |
| RT-OBJ-013 Android limits untested | **Partly**: B-0029 reworded; overlay rows marked; fallback for the six-hour limit already in NFR-REL-07; S6/S7 before R1a freeze proposed | §12.2, §4.5 |
| RT-OBJ-015 innovations with prior art | **Fixed** via GIP C-7/C-11/C-12 | §12.7 |
| RT-OBJ-016 missing features | Not in Phase 8 until verified: RTF-0001…RTF-0006 go to registry staging (RTF-0005 excluded pending the sponsor) | §13 |
| RT-OBJ-017 over-bundled rows | Not fixed (row splitting is the master owner's); FRs unchanged | — |
| RT-OBJ-018 phase order | Recorded: every Phase 8 approval tonight stays provisional | §7 |
| RT-OBJ-020 monetisation rows in T0 | **Fixed** in reporting: in-scope T0 420, recorded only 59 | §2.1 |
| RT-OBJ-014, -019, -021 | Not Phase 8 (ADRs, Release_Strategy, file copies); RT-OBJ-021 noted: the canonical inventory is `03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv` | Testing_QA_Plan |

### 12.9 Review conflicts C-1…C-18 (Phases_1_7_Independent_Review.md)

| Item | Status in my files | Where |
|---|---|---|
| C-1 D-077 not applied | **Fixed** for Phase 8 and testing (Release_Strategy, roadmap, ADRs are other teams') | PRD §1, §7, §10; NFR-COMP-06, NFR-COMP-09; FR-294, FR-302; Testing_QA_Plan §7 |
| C-2 R1 exit "≥ 200 testers" | **Fixed** in PRD (criterion reworded); roadmap line is Phase 10's | PRD §7 |
| C-3 access-control rows | Already fixed (§4.8) | — |
| C-4 B-0357 vs B-0427, FR-149 DRM guard | Already fixed (circumvention correction; FR-149 refusal rule) | FR-149 |
| C-5 1DM+ permission rows | **Fixed** (APK annex; D-079 hold for all 1DM+-only rows, R2a and R2b alike) | §12.3, §12.4 |
| C-6 T0 → P0 non-features | **Fixed** | §12.6 |
| C-7 merge-derived status | **Partly**: master of 18:34 includes merge review 2; 73 rows flagged | §12.1, §12.6 |
| C-8 innovation labels | **Fixed** (GIP C-1, C-3, C-4, C-6, C-7 applied; C-2 and C-5 open with reason) | §12.7 |
| C-9 N-111 vs §25 | **Not fixed** — needs the Board ruling on F-11 | §13 |
| C-10 retry budget | **Fixed** | FR-003, TC-01100 |
| C-11 ADM "Smart" | **Fixed** | FR-001, FR-006, TC-01101 |
| C-12 A-0221 libcurl | **Fixed** | §12.6 |
| C-13 specialUse FGS / UIDT | Not Phase 8 (ADR-005) | — |
| C-14 Firebase Test Lab ends 30 Sep 2027 | **Fixed** | Testing_QA_Plan Q-T2 |
| C-15 32-connection sweep | Already consistent: PS-01 sweeps 1/4/8/16/32; the plan to fix is Performance_Engineering_Plan (other team) | Performance_Standards PS-01 |
| C-16 P2/P3 test coverage | **Partly** (see RT-OBJ-011) | QAS §5 |
| C-17 risk register | Not Phase 8 | — |
| C-18 restricted Android rows | **Fixed** | §4.2, §4.5, §12.6 |

Final-check open items: NF-1 coverage figures re-synced again (this round); NF-5 (FR-074.1, FR-046.1 older PARTIAL matches) not changed; NF-6 fixed (A-0265 note); N-6 (sponsor acceptance of the P2–P4 deferral) still open and listed in §13.

### 12.10 Counts before → after

| Measure | Before | After |
|---|---|---|
| CSV rows | 2,847 | 2,863 (+16 new, 5 retired kept as markers) |
| Prioritised rows (P0–P4) | 2,742 | 2,615 (of which 680 held) |
| Rows whose priority value changed | — | 153 (9 between P levels; 140 from a P level to a non-feature, duplicate, excluded, folded or retired status; 4 between non-prioritised statuses) |
| Rows whose release changed without a priority change | — | 1,134 (680 held, 448 R1 → R1a/R1b, 6 innovation moves) |
| R1 | 498 | R1a 350 + R1b 101 = 451 |
| R2 / R3 / R4 / R5 / R5+ / Unscheduled | 1,394 / 485 / 165 / 29 / 68 / 82 | 647 / 481 / 162 / 27 / 64 / 83 |
| FRs | 381 | 384 numbers, 381 active (FR-382, FR-383, FR-384 new; FR-277, FR-297, FR-304 emptied) |
| Test cases | 1,099 (805 active, 294 retired) | 1,116 (766 active, 49 HELD, 301 retired) |

## 13. Pending inputs

| Input | From | Effect on this file when it arrives |
|---|---|---|
| Phase 6 prior-art priority changes | Innovation team (GIP §9) | **Arrived during this round and applied** (§12.7), except GIP C-2 and C-5 below |
| Board ruling on review finding F-11 (security scope) | Board | Decides GIP C-2 (N-111 to P1 R2), review C-9, RTF-0006, and whether N-052, N-110, N-112 stay |
| Roadmap check of GIP C-5 (N-013 commit card in R2) | PM / Phase 10 | Moves N-013 and possibly FR-313 to R2 |
| DT-002 or a genuine 1DM/1DM+ APK | Sponsor (device test) | Releases or closes the 680 held rows (D-079); then split R2 as proposed in §2.2 |
| DT-001 ADM device inventory | Sponsor | Confirms Classic/Smart behaviour (FR-001, FR-006), re-checks the 24 R1a rows with weak evidence, completes the T0 re-tier (RT-OBJ-007) |
| S6, S7, S8 device results; velocity measured in R0 | Sponsor, PM | Entry conditions for the R1a freeze (§12.2) |
| Master re-labelling under D-079 and RT-OBJ-006/007/008/017 | Baseline owner (Phase 4) | New evidence classes and tiers may move priorities by rule; requires a re-sync |
| Registry staging of RTF-0001…RTF-0006 and the N-051 repository-client row | Phase 3 / registry | New rows to prioritise once verified (RTF-0005 needs a sponsor decision) |
| Counsel's opinion on the 20 legal-review rows and the Extractor Pack | Sponsor / lawyer | Schedules or excludes the rows of §4.8 |
| Sponsor acceptance of deferring P2–P4 row-level criteria and tests (final check N-6) | Sponsor | Turns §7 "not met for P2–P4" into an accepted deferral |
| Revisit of D-077 before the first public release | Sponsor | Changes the distribution criteria of FR-302 and NFR-COMP-09 |
| Full-baseline re-run (D-075) | All phases | Phase 8 is re-derived on the full baseline |

## 14. Correction log — correction round 3 (PR, 2026-11-18)

| Change | Where |
|---|---|
| Re-sync with the 18:34 master: +16 rows, 5 retired IDs marked, 3 re-tiered rows re-prioritised | CSV; §2, §12.1 |
| D-079 holds on 680 rows | CSV `release_phase`, `scope_status`, `rationale`; §12.3 |
| RT-OBJ-002/003/004/007/012/020 and C-5/C-6/C-12/C-18 | CSV; §2, §3, §4.2, §4.5, §12 |
| D-077: developer-verification gate replaced; channel exclusion C-0515 | §5.1; CSV |
| D-078: 2 markers in §5.2 and 2 in the CSV (B-0215, B-0223) now read "approved by the sponsor in D-078"; the §10 log row that quotes the old marker is history | §5.2; CSV |
| GIP C-1, C-3, C-4, C-6…C-9, C-11, C-13…C-17 | CSV; §12.7 |
| Pending inputs listed | §13 |
| CSV checked with Python `csv`: 2,863 rows, 16 fields each, header unchanged, IDs unique; every P0–P4 row has an existing FR; every FR source ID exists and maps back | CSV |
