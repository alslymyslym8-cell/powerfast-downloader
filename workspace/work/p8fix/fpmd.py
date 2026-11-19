import re
p = '/home/claude/work/p8fix/Feature_Prioritization_before.md'
t = open(p, encoding='utf-8').read()
lines = t.split('\n')

def repl_line(prefix, new):
    global lines
    for i, l in enumerate(lines):
        if l.startswith(prefix):
            lines[i] = new
            return
    raise KeyError(prefix)

def repl_line_contains(prefix, old, new):
    for i, l in enumerate(lines):
        if l.startswith(prefix):
            assert old in l, (prefix, old)
            lines[i] = l.replace(old, new)
            return
    raise KeyError(prefix)

repl_line_contains('| Status |', '| Status | DRAFT — ', '| Status | DRAFT — correction round 3 (PR, 2026-11-18): re-synced with the 2,738-row master of 18:34; D-077, D-078 and D-079 applied; Red Team objections and review conflicts C-1…C-18 that concern Phase 8 applied or answered; R1 split into R1a and R1b; Phase 6 changes GIP C-1…C-17 applied (C-11…C-17 Board-approved under D-076; C-1, C-3, C-6, C-7, C-8, C-9 adopted by PR); see §12 and §13. NOT INDEPENDENTLY VERIFIED. Earlier: ')
repl_line('| Companion file |', '| Companion file | `Feature_Prioritization.csv` — one row per current baseline row (2,738), one marker row per ID retired at the 18:34 rebuild (5), and one per innovation (120) = 2,863 rows. Same 16-column header as before; IDs unique (Python `csv`, correction round 3) |')
repl_line('| Baseline frozen for this version |', '| Baseline frozen for this version | `/home/claude/out/baseline_master.csv`, rebuilt 18:34 after merge review 2 (all four APK maps re-checked); 2,738 rows; SHA-256 `210d50823615089164b5bf349fe05343ceb573ddcd95ddddf6f897c61aa31be3`. Previous version: 2,727 rows of 10:39 (SHA-256 `89b6f423…5991ab`). A later rebuild requires a new re-sync |')
repl_line_contains('| Inputs used |', '| Inputs used | ', '| Inputs used | Correction round 3: the 18:34 master above; `research/merge_review2_summary.md`, `adm_merge_review2_summary.md` and the `*_merge_review2.csv` files; `00_GOVERNANCE/Decision_Log.md` D-077, D-078, D-079; `05_RED_TEAM/Red_Team_Report.md` (RT-OBJ-001…021); `PROJECT_CONTROL/BATCH_REPORTS/Phases_1_7_Independent_Review.md` (C-1…C-18), `Phase_8_10_Final_Check.md` (NF-1…NF-6); `07_FEASIBILITY/Circumvention_Exclusions.md` (kept), `Android_Feasibility_Report.md` §9, `Distribution_Options.md`, `Cost_Infrastructure_Assessment.md`; `03_TECHNICAL_RESEARCH/Download_Engines/Download_Engine_Specification.md` §5 (P-1, P-3, P-4); `06_INNOVATION/Global_Innovation_Proposal.md` §5, §7, §9 and `Prior_Art_Searches.md` §4, §6.4. Earlier rounds: ')
repl_line('| Not available when written |', '| Not available when written | Correction round 3: Phases 5, 6 and 7 outputs now exist and are used (row above). Still missing: an approved baseline (RT-OBJ-001: the baseline gate has not passed), Tier 1 dossiers, the genuine-1DM confirmation DT-002, the ADM device inventory DT-001, the Board ruling on finding F-11, and the full-baseline re-run (D-075) |')

# §2.1 totals
s = lines.index('### 2.1 Totals')
e = next(i for i in range(s + 1, len(lines)) if lines[i].startswith('### 2.2'))
lines[s + 1:e] = '''
Correction round 3 (2026-11-18). "Before" is the circumvention-corrected version of 2,847 rows.

| Priority / status | Baseline rows | Innovations | Total | Before |
|---|---|---|---|---|
| P0 essential baseline | 446 | 0 | 446 | 492 |
| P1 important advanced | 1,442 | 3 | 1,445 | 1,523 |
| P2 professional / power-user | 536 | 0 | 536 | 534 |
| P3 innovative differentiator | 0 | 100 | 100 | 106 |
| P4 experimental / future | 85 | 3 | 88 | 87 |
| **Prioritised (P0–P4)** | **2,509** | **106** | **2,615** | **2,742** |
| of which held pending DT-002 (D-079; §12.3) | 680 | 0 | 680 | — |
| NOT A FEATURE — UI copy and messages (RT-OBJ-003; §12.4) | 99 | 0 | 99 | — |
| NOT A FEATURE — APK evidence annex: permissions and components (RT-OBJ-002; §12.4) | 22 | 0 | 22 | — |
| NOT A FEATURE — claim or fact without behaviour (RT-OBJ-007; §12.6) | 5 | 0 | 5 | — |
| DUPLICATE — alias of a surviving row (RT-OBJ-004; §12.5) | 9 | 0 | 9 | — |
| FOLDED into a baseline row (GIP C-11) | 0 | 3 | 3 | — |
| RETIRED ID (18:34 rebuild; marker row) | 5 | 0 | 5 | — |
| OUT OF CURRENT SCOPE (payment) | 38 | 7 | 45 | 45 |
| DEFERRED (dedicated security) | 13 | 4 | 17 | 17 |
| NOT PRIORITISED (BLOCKED) | 15 | 0 | 15 | 18 |
| EXCLUDED (non-goal, infeasible, channel; §4.1, §12.6) | 12 | 0 | 12 | 9 |
| EXCLUDED (access-control or DRM circumvention; §4.8) | 16 | 0 | 16 | 16 |
| **Total rows** | **2,743** | **120** | **2,863** | **2,847** |

T0 (RT-OBJ-020): the master has 479 T0 rows (plus the retired ADM-0299). **In-scope T0: 420** (418 P0, C-0407 now P1, A-0395 now P2). **Recorded only: 59** — 30 UI-copy rows, 10 payment rows, 8 duplicate aliases (their survivors are P0), 6 excluded (Wi-Fi toggles, anti-features, C-0515), 5 claims or facts. P0 = 418 T0 rows + 28 promotions (§3; C-0232 is now an alias of C-0231). Of the 446 P0 rows, 1 is held (ODM-1347) and 1 is R4 (Android TV); 24 R1a rows still have evidence "likely" or "unverified" and are re-checked before the R1a freeze.

Earlier text of this section (correction round 1, 2,847-row version) is superseded by the table above.
'''.split('\n')

# §2.2 releases
s = lines.index('### 2.2 Release phases')
e = next(i for i in range(s + 1, len(lines)) if lines[i].startswith('### 2.3'))
lines[s + 1:e] = '''
| Release | P0 | P1 | P2 | P3 | P4 | Total | Before |
|---|---|---|---|---|---|---|---|
| R1a MVP core: engine, journal, capture, queue, notifications, storage | 343 | 3 | 0 | 4 | 0 | 350 | R1 498 |
| R1b MVP completion: torrent, built-in browser, stream capture, overlays | 101 | 0 | 0 | 0 | 0 | 101 | (in R1) |
| R2 Android parity | 0 | 643 | 0 | 4 | 0 | 647 | 1,394 |
| R3 desktop parity | 0 | 57 | 423 | 1 | 0 | 481 | 485 |
| R4 universal sources and plugins | 1 (Android TV) | 64 | 97 | 0 | 0 | 162 | 165 |
| R5 signature innovations | 0 | 0 | 0 | 27 | 0 | 27 | 29 |
| R5+ (after R5) | 0 | 0 | 0 | 64 | 0 | 64 | 68 |
| Unscheduled (P4) | 0 | 0 | 0 | 0 | 83 | 83 | 82 |
| **Held pending DT-002 (D-079)** — proposed R1 1, R2 669, R3 7, R4 3 | 1 | 676 | 3 | 0 | 0 | 680 | — |
| Not scheduled — legal review required before scheduling (§4.8) | 0 | 2 | 13 | 0 | 5 | 20 | 21 |
| Not scheduled (not a feature, duplicate, retired, folded, excluded, blocked, deferred, out of scope) | | | | | | 248 | 105 |
| **Total** | | | | | | **2,863** | **2,847** |

ODM-0974 is counted once, under "held" (it is also held for legal review). R2 fell from 1,394 to 647 rows mainly because 669 rows that rest only on the repackaged 1DM+ APK are held (297 of them built-in-browser rows, B2): the earlier finding that R2 was too big and browser-heavy is answered by D-079 rather than by a split. If DT-002 confirms them, they return to R2 and the Phase 10 roadmap should then split R2 (R2a engine, network, torrent, queues; R2b browser and appearance), as already proposed.
'''.split('\n')

# §2.3 category table
s = lines.index('### 2.3 Priority by category (baseline rows)')
e = next(i for i in range(s + 1, len(lines)) if lines[i].startswith('### 2.4'))
cat = '''| A1 Download engine | 37 | 84 | 38 | 2 | 6 | 4 | 165 |
| A2 Protocols and sources | 4 | 24 | 35 | 12 | 0 | 2 | 77 |
| A3 Network | 17 | 57 | 17 | 3 | 9 | 8 | 102 |
| A4 Torrent/P2P | 45 | 86 | 30 | 6 | 30 | 8 | 175 |
| A5 Cloud, hosters, debrid, remote control and sync | 1 | 31 | 48 | 7 | 1 | 11 | 98 |
| A6 Queues and concurrency | 9 | 26 | 17 | 0 | 3 | 2 | 54 |
| B1 Link capture and adding downloads | 27 | 98 | 47 | 8 | 35 | 6 | 186 |
| B2 Built-in browser | 45 | 366 | 3 | 0 | 297 | 7 | 421 |
| B3 Media and stream download | 3 | 116 | 60 | 9 | 45 | 12 | 200 |
| B4 Site and content capture | 0 | 27 | 58 | 5 | 16 | 1 | 91 |
| B5 Post-download processing | 9 | 53 | 27 | 3 | 9 | 5 | 97 |
| B6 Scheduling and automation | 17 | 28 | 31 | 11 | 11 | 6 | 93 |
| B7 Hoster/account and captcha features | 0 | 6 | 14 | 3 | 4 | 5 | 28 |
| C1 Main interface and download list | 98 | 108 | 25 | 0 | 59 | 2 | 233 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 35 | 44 | 8 | 1 | 18 | 5 | 93 |
| C3 Appearance and personalisation | 22 | 63 | 7 | 1 | 47 | 1 | 94 |
| C4 File management and storage | 20 | 60 | 8 | 2 | 20 | 5 | 95 |
| C5 Settings and profiles | 21 | 52 | 3 | 0 | 22 | 7 | 83 |
| C6 Security and privacy | 10 | 35 | 3 | 0 | 22 | 19 | 67 |
| C7 Statistics, logs and diagnostics | 5 | 43 | 5 | 2 | 21 | 66 | 121 |
| C8 Platform integration and accessibility | 18 | 27 | 10 | 2 | 5 | 13 | 70 |
| C9 Monetisation and distribution | 3 | 4 | 0 | 0 | 0 | 39 | 46 |
| NEW: Content detection and file identification | 0 | 3 | 19 | 0 | 0 | 0 | 22 |
| NEW: Enterprise and managed-device transfer | 0 | 0 | 0 | 6 | 0 | 0 | 6 |
| NEW: Research, education and open-data sources | 0 | 0 | 16 | 1 | 0 | 0 | 17 |
| NEW: Transfer modes and resumable upload | 0 | 1 | 7 | 1 | 0 | 0 | 9 |
| **Total** | **446** | **1,442** | **536** | **85** | **680** | **234** | **2,743** |'''
lines[s + 1:e] = ['', 'Correction round 3. "Held" counts rows inside the P columns that are held under D-079. "Not prioritised" includes UI copy, APK annex, claims, duplicates, retired IDs, payment, deferred, blocked and excluded rows. Totals include the 5 retired marker rows.', '', '| Category | P0 | P1 | P2 | P4 | of which held (D-079) | Not prioritised | Total |', '|---|---|---|---|---|---|---|---|'] + cat.split('\n') + ['', 'C7 lost most of its P0 rows because ADM status and error strings are UI copy now (RT-OBJ-003); the messages stay attached to C-0432 / FR-280 and FR-281 and are still checked for both languages and reason codes. Media download (B3) keeps 3 P0 rows; site extraction lands in R4 with the separately distributed Extractor Pack (licence strategy b, D-076).', '']

# §2.4 classes
s = lines.index('### 2.4 Implementation classes (prioritised rows, provisional)')
e = next(i for i in range(s + 1, len(lines)) if lines[i].startswith('The class was set'))
lines[s + 1:e] = '''
| Class (§17) | Prioritised rows (correction round 3) |
|---|---|
| Android-native | 2,289 |
| Requires native Android integration | 248 |
| Requires third-party service | 51 |
| Requires external application | 16 |
| Requires backend infrastructure | 11 |
| Restricted or infeasible | 0 prioritised (all such rows are not prioritised) |
'''.split('\n')

# §3 promotions: note
i = next(i for i, l in enumerate(lines) if l.startswith('Promotions were limited on purpose.'))
lines.insert(i, 'Correction round 3: 28 promotions remain. C-0232 (in-app language picker) is now an alias of C-0231 (RT-OBJ-004), whose P0 row carries the picker. ODM-1347 (network security config) is held under D-079 because its only source is the repackaged 1DM+ APK; the safety property itself is required from R1a by NFR-SAF-02, so nothing is lost. The R1 rows are now R1a or R1b (§12.2).\n')

# §4.2 / §4.5 notes
i = lines.index('### 4.2 Not prioritised: blocked (18 rows; B-0428 and B-0429 moved to §4.8 on 2026-11-18)')
lines[i] = '### 4.2 Not prioritised: blocked (15 rows after correction round 3; B-0428 and B-0429 moved to §4.8; A-0232, B-0592, B-0641 to EXCLUDED (infeasible))'
lines.insert(i + 1, '\nCorrection round 3 (review C-18; `07_FEASIBILITY/Android_Feasibility_Report.md` §9): A-0232, B-0592 and B-0641 (Wi-Fi/mobile-data toggling) are now EXCLUDED (infeasible), the same class as ADM-0299, which the 18:34 rebuild merged into A-0232 and B-0592. B-0276, A-0043 and A-0220 stay NOT PRIORITISED but are labelled "restricted — separately distributed pack or companion only": they are infeasible only for the closed core (Extractor Pack under ADR-009; companion app under ADR-002) and need counsel. The table below is the earlier list.')
i = next(i for i, l in enumerate(lines) if l.startswith('### 4.5 T0 rows kept at P0'))
lines.insert(i + 1, '\nCorrection round 3: C-0515 left this list (EXCLUDED, no Play listing under D-077). B-0029 is built as "offer the copied link when the app comes to the foreground" and is no longer counted as ADM parity for background monitoring (RT-OBJ-013). The overlay rows C-0071, C-0175, C-0176, C-0201…C-0204 carry the note "restricted setting for sideloaded apps" (review C-18; team7 §4, platform text not re-read); FR-221 moved to R1b.')

# §5.1 rows
repl_line('| Self-updater and signing key |', '| Self-updater and signing key | C9, C8 self-update rows (C-0473, C-0475 in R1a); N-106, N-111, N-107 (FR-383, R3) | S15; sponsor action on signing key (D-076); D-077 | Not run (no workspace result). Correction round 3: under D-077 the updater must survive Android refusing an unregistered update (FR-294 criterion, TC-01102) |')
repl_line('| Developer verification |', '| Developer verification | Distribution of every release | D-077 (sponsor, 17:46): **no Google developer registration for now**; can be revisited before release | Correction round 3: no registration step exists. Consequences recorded as risks (PRD §10; NFR-COMP-09): today unregistered apps install outside the enforcement countries; after the global phase ("2027 and beyond", no global date) each new user on a certified device needs ADB or the one-day advanced flow, and updates fail while the flow is off; free limited distribution covers at most 20 test devices (`07_FEASIBILITY/Distribution_Options.md` F1, F5, F7). Google Play and the F-Droid main repository are closed to the product (no account; closed core) |')

# markers in §5.2
t2 = '\n'.join(lines)
t2, n = re.subn(r'\(provisional — overnight decision (OD-\d) awaiting the sponsor; it replaced ([^)]*)\)', r'(overnight decision \1, approved by the sponsor in D-078; it replaced \2)', t2)
assert n == 2, n

# §7 exit check rows
t2 = t2.replace('| Every feature has an ID | Met against the frozen baseline (2,727 rows, SHA-256 above)', '| Every feature has an ID | Correction round 3: met against the 18:34 baseline (2,738 rows, SHA-256 above; 5 retired IDs kept as marker rows; 13 new rows wait for an F- ID). Earlier: met against the frozen baseline (2,727 rows)')
t2 = t2.replace('| Every feature has a priority | Met: 2,756 rows have P0–P4;', '| Every feature has a priority | Correction round 3: met — 2,615 rows have P0–P4 (680 of them held under D-079 with the proposal shown); 248 rows have an explicit non-prioritised status with a reason (§2.1). Earlier: Met: 2,756 rows have P0–P4;')
t2 = t2.replace('| Every feature has tests | **Met for P0 in design;', '| Every feature has tests | **Correction round 3 (Python): 1,116 cases (766 active, 49 HELD, 301 RETIRED); FRs with at least one active case — P0 87/87, P1 156/200 (+44 with HELD cases only), P2 8/33, P3 8/39, P4 0/22; non-held rows named by an active case — P0 444/445, P1 747/769, P2 12/533, P3 8/100, P4 0/88. Not met for P2–P4; nothing executed.** Earlier wording: **Met for P0 in design;')
t2 = t2.replace('| Phase 5–7 inputs | **Not met.**', '| Phase 5–7 inputs | **Correction round 3: now used** (Red Team, GIP, feasibility; §12). The baseline gate itself has not passed (RT-OBJ-001): every priority here must be re-derived after baseline approval, and Phase 8 approvals tonight stay provisional (RT-OBJ-018). Earlier: **Not met.**')
open('/home/claude/work/p8fix/FP_md_stage1.md', 'w', encoding='utf-8').write(t2)
print('ok')
