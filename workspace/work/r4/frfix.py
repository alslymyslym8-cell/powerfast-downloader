import re
F='/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Functional_Requirements.md'
t=open('/home/claude/work/r4/bak/Functional_Requirements.md',encoding='utf-8').read()
C4='Correction round 4 (Verifier with PR, 2026-11-18)'
def sec(fr):
    s=t.index(f'#### {fr} ')
    e=t.index('\n#### ',s+5)
    return s,e
def edit(fr,pairs):
    global t
    s,e=sec(fr); b=t[s:e]
    for a,c in pairs:
        assert b.count(a)==1,(fr,a,b.count(a))
        b=b.replace(a,c)
    t=t[:s]+b+t[e:]
def rep(a,c):
    global t
    assert t.count(a)==1,(a,t.count(a)); t=t.replace(a,c)
# index table
for a,c in [('| FR-031 | Wi-Fi and mobile rules | P0 | 6 | R1a (6) |','| FR-031 | Wi-Fi and mobile rules | P0 | 5 | R1a (5) |'),
            ('| FR-035 | Wi-Fi and mobile rules | P1 | 4 | R2 (4) |','| FR-035 | Wi-Fi and mobile rules | P1 | 5 | R2 (5) |'),
            ('| FR-050 | Settings and info | P0 | 5 | R1b (5) |','| FR-050 | Settings and info | P0 | 4 | R1b (4) |'),
            ('| FR-062 | Other P1 features of this category | P1 | 12 | R2 (6); held pending DT-002 (D-079) (6) |','| FR-062 | Other P1 features of this category | P1 | 13 | R2 (7); held pending DT-002 (D-079) (6) |'),
            ('| FR-178 | Conditions | P0 | 4 | R1a (4) |','| FR-178 | Conditions | P0 | 3 | R1a (3) |'),
            ('| FR-183 | Other P1 features of this category | P1 | 7 | R2 (5); held pending DT-002 (D-079) (2) |','| FR-183 | Other P1 features of this category | P1 | 8 | R2 (6); held pending DT-002 (D-079) (2) |'),
            ('| FR-201 | Other P0 features of this category | P0 | 10 | R1a (10) |','| FR-201 | Other P0 features of this category | P0 | 9 | R1a (9) |'),
            ('| FR-215 | Other P1 features of this category | P1 | 31 | R2 (23); held pending DT-002 (D-079) (8) |','| FR-215 | Other P1 features of this category | P1 | 32 | R2 (24); held pending DT-002 (D-079) (8) |'),
            ('| FR-232 | Themes | P0 | 6 | R1a (6) |','| FR-232 | Themes | P0 | 5 | R1a (5) |'),
            ('| FR-237 | Themes | P1 | 13 | R2 (5); held pending DT-002 (D-079) (8) |','| FR-237 | Themes | P1 | 14 | R2 (6); held pending DT-002 (D-079) (8) |')]:
    rep(a,c)
MOVED=lambda row,to,why: f'({C4}, IR4-04: {row} moved to {to} — {why})'
edit('FR-031',[('Per-download allowed network type; ',''),('**Rows:** 6 · **Release:** R1a (6)','**Rows:** 5 · **Release:** R1a (5)'),
  ('A-0222, A-0223, A-0225, A-0226, A-0227, A-0228','A-0222, A-0223, A-0226, A-0227, A-0228 '+MOVED('A-0225','FR-035 (P1, R2)','T0 → T1: ADM has only a per-download Only-via-Wi-Fi flag, which C-0132 carries')),
  ('  - [A-0222, A-0225] With Wi-Fi-only active','  - [A-0222] With Wi-Fi-only active')])
edit('FR-035',[('Large-file alert on mobile data; Wi-Fi lock.','Large-file alert on mobile data; Wi-Fi lock; Per-download allowed network type.'),('**Rows:** 4 · **Release:** R2 (4)','**Rows:** 5 · **Release:** R2 (5)'),
  ('A-0229, A-0230, A-0231, A-0233','A-0229, A-0230, A-0231, A-0233, A-0225 ('+C4+': A-0225 added from FR-031, IR4-04)'),
  ('  - Universal criteria U1, U2 and U3 apply.','  - [A-0225] ('+C4+') A per-download allowed network set (Wi-Fi, mobile, roaming) is honoured: a device traffic counter shows 0 task bytes on a disallowed network over a 30-minute test, and the task waits with the reason shown.\n  - Universal criteria U1, U2 and U3 apply.'),
  ('**Test reference:** TC-00670 (','**Test reference:** TC-00670 (A-0225 added to its scope in correction round 4) (')])
edit('FR-050',[('Site Manager profiles for torrents; Torrent statistics and peer views.','Site Manager profiles for torrents.'),('**Rows:** 5 · **Release:** R1b (5)','**Rows:** 4 · **Release:** R1b (4)'),
  ('A-0388, A-0389, A-0390, A-0391, A-0392 (Correction round 3','A-0388, A-0389, A-0390, A-0391 '+MOVED('A-0392','FR-062 (P1, R2)','T0 → T1: ADM shows only the count rows that A-0390 carries')+' (Correction round 3'),
  ('  - [A-0390, A-0392] The torrent properties screen shows peers, seeds, uploaded bytes, share ratio, seeding time and a piece map that match','  - [A-0390] The torrent properties screen shows peers, seeds, uploaded bytes, share ratio and seeding time that match'),
  ('TC-00098, TC-00692, TC-00693, TC-00694, TC-00695 (','TC-00098, TC-00692, TC-00693, TC-00695 (correction round 4: TC-00694 moved to FR-062 with A-0392) (')])
edit('FR-062',[('Search file names; Use custom search app.','Search file names; Use custom search app; Torrent statistics and peer views.'),('**Rows:** 12 · **Release:** R2 (6); held','**Rows:** 13 · **Release:** R2 (7); held'),
  ('ODM-0982, ODM-0983, TTL-0047','ODM-0982, ODM-0983, TTL-0047, A-0392 ('+C4+': A-0392 added from FR-050, IR4-04)'),
  ('  - Universal criteria U1, U2 and U3 apply.','  - [A-0392] ('+C4+') The peer list (address, client name, flags, rates) and the piece map match the engine\'s own peer and piece state at the moment of display.\n  - Universal criteria U1, U2 and U3 apply.'),
  ('**Test reference:** TC-00710 (','**Test reference:** TC-00710, TC-00694 (TC-00694 moved here with A-0392 in correction round 4) (')])
edit('FR-178',[('Download only when charging; Per-link allowed connection type; ','Download only when charging; '),('**Rows:** 4 · **Release:** R1a (4)','**Rows:** 3 · **Release:** R1a (3)'),
  ('B-0620, B-0621, B-0625, B-0623','B-0620, B-0621, B-0623 '+MOVED('B-0625','FR-183 (P1, R2)','T0 → T1: ADM has only a per-download Only-via-Wi-Fi flag, which C-0132 carries')),
  ('  - [B-0625] A per-link allowed connection type (Wi-Fi, mobile, roaming) is honoured: 0 bytes of that task on a disallowed network (traffic counter).\n',''),
  ('TC-00287, TC-00862, TC-00863, TC-00864, TC-00865 (','TC-00287, TC-00862, TC-00863, TC-00865 (correction round 4: TC-00864 moved to FR-183 with B-0625) (')])
edit('FR-183',[('Internal broadcast/service actions; State broadcasts.','Internal broadcast/service actions; State broadcasts; Per-link allowed connection type.'),('**Rows:** 7 · **Release:** R2 (5); held','**Rows:** 8 · **Release:** R2 (6); held'),
  ('ODM-0051, ODM-1350, ODM-1351','ODM-0051, ODM-1350, ODM-1351, B-0625 ('+C4+': B-0625 added from FR-178, IR4-04)'),
  ('  - Universal criteria U1, U2 and U3 apply.','  - [B-0625] ('+C4+') A per-link allowed connection type (Wi-Fi, mobile, roaming) is honoured: 0 bytes of that task on a disallowed network (traffic counter).\n  - Universal criteria U1, U2 and U3 apply.'),
  ('**Test reference:** TC-00873 (','**Test reference:** TC-00873, TC-00864 (TC-00864 moved here with B-0625 in correction round 4) (')])
edit('FR-201',[('Tree / folder view of multi-file tasks; Segmented progress bar.','Tree / folder view of multi-file tasks.'),('**Rows:** 10 · **Release:** R1a (10)','**Rows:** 9 · **Release:** R1a (9)'),
  ('C-0041, C-0047, C-0112','C-0041, C-0047 '+MOVED('C-0112','FR-215 (P1, R2)','T0 → T1: no ADM 14.0.38 evidence; FDM Android and Turbo DM APKs have it')),
  ("  - [C-0112] The segmented progress bar shows each active part's progress, matching the engine's segment offsets.\n",''),
  ('TC-00916, TC-00917, TC-00918 (','TC-00916, TC-00917 (correction round 4: TC-00918 moved to FR-215 with C-0112) (')])
edit('FR-215',[('**Rows:** 31 · **Release:** R2 (23); held','**Rows:** 32 · **Release:** R2 (24); held'),
  ('TDM-0183, TTL-0049, TTL-0083','TDM-0183, TTL-0049, TTL-0083, C-0112 ('+C4+': C-0112 Segmented progress bar added from FR-201, IR4-04)'),
  ('  - Universal criteria U1, U2 and U3 apply.',"  - [C-0112] ("+C4+") The segmented progress bar shows each active part's progress, matching the engine's segment offsets.\n  - Universal criteria U1, U2 and U3 apply."),
  ('**Test reference:** TC-00350 (','**Test reference:** TC-00350, TC-00918 (TC-00918 moved here with C-0112 in correction round 4) (')])
edit('FR-232',[('Follow system dark mode; Pure black theme; ','Follow system dark mode; '),('**Rows:** 6 · **Release:** R1a (6)','**Rows:** 5 · **Release:** R1a (5)'),
  ('C-0206, C-0207, C-0208, C-0209, C-0210, C-0212','C-0206, C-0207, C-0208, C-0210, C-0212 '+MOVED('C-0209','FR-237 (P1, R2)','T0 → T1: ADM 14.0.38 theme is light/dark only')),
  ('  - [C-0206, C-0207, C-0209] Light, dark and pure black themes apply','  - [C-0206, C-0207] Light and dark themes apply'),
  ('  - Rows with evidence status likely/unverified (C-0209) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.\n','')])
edit('FR-237',[('Submit theme; Black Theme (AMOLED).','Submit theme; Black Theme (AMOLED); Pure black theme.'),('**Rows:** 13 · **Release:** R2 (5); held','**Rows:** 14 · **Release:** R2 (6); held'),
  ('ODM-1181, ODM-1261, ODM-1262\n','ODM-1181, ODM-1261, ODM-1262, C-0209 ('+C4+': C-0209 added from FR-232, IR4-04)\n'),
  ('  - Universal criteria U1, U2 and U3 apply.','  - [C-0209] ('+C4+') The pure black theme applies to every screen with text contrast ≥ 4.5:1 (NFR-A11Y-04).\n  - Universal criteria U1, U2 and U3 apply.\n  - Rows with evidence status likely/unverified (C-0209) are re-checked against a source or a device test before build; if the competitor feature is not real, the row is closed, not built.'),
  ('**Test reference:** TC-00967 (','**Test reference:** TC-00967 (C-0209 added to its scope in correction round 4) (')])
edit('FR-001',[('  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows.','  - Universal criteria U1, U2 and U3 apply, and U4 (ADM parity) for the T0 rows. ('+C4+', IR4-04: A-0012 is now T2 — ADM evidence is two old third-party articles, class D Low — and stays P0 by Feature_Prioritization.md rule 8 because Download_Engine_Specification ES-02.5 needs the hash-checked join where the back-end has no positional write; U4 does not apply to A-0012.)')])
# IR4-05 / D-085
D85="the user's own network connection only (D-085): reconnecting the user's own router or mobile data after a drop; a reconnect used to obtain a new IP address to reset a file host's per-IP waiting time or download limit is excluded (D-084 (1), D-082 (2)) and refused"
edit('FR-370',[('Script triggers: extraction, crawler, reconnect, captcha, timer, API;','Script triggers: extraction, crawler, reconnect ('+D85+'), captcha (starts user-facing actions only, no solving), timer, API;'),
  ('  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).',
   "  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).\n  - [B-0662] ("+C4+", IR4-05, D-085) The 'reconnect' trigger acts only on the user's own network connection. A script that asks for a reconnect in order to change the public IP address for a file host (a hoster wait-time or per-IP limit as the trigger or the stated goal) is refused with a plain-language reason, and no script, trigger or setting offers per-hoster reconnect or IP-change rules (D-084 (1)). A plain reconnect after network loss is allowed.")])
edit('FR-185',[('Scheduled actions: accounts, reconnect, captcha service, restart;','Scheduled actions: accounts, reconnect ('+D85+'), captcha service (switches only between user-solving modes), restart;'),
  ('  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).',
   "  - Row-level criteria for each row are a condition for scheduling this group into a build (Quality_Acceptance_Standards.md §1).\n  - [B-0608] ("+C4+", IR4-05, D-085) The scheduled 'reconnect' action acts only on the user's own network connection. A schedule that asks for a reconnect in order to reset a file host's per-IP limit (a hoster limit as the trigger, or an IP change as the goal) is refused with a plain-language reason; no per-hoster reconnect rule exists (D-084 (1)).")])
# correction log
t=t.rstrip('\n')+f'''

## Correction log — correction round 4 (Verifier with PR, 2026-11-18)

| Finding | Change | FRs |
|---|---|---|
| IR4-04 (Final_Independent_Review_Phases_1_10.md) | Five T0 rows re-tiered on evidence (ADM 14.0.38 lacks them) and moved P0 → P1 with their criteria and test cases: A-0225 FR-031 → FR-035; B-0625 FR-178 → FR-183; A-0392 FR-050 → FR-062; C-0112 FR-201 → FR-215; C-0209 FR-232 → FR-237. A-0012 now T2, stays P0 in FR-001 by rule 8 (ES-02.5). A-0275 stays T0 (ADM string s395). Index rows updated | FR-001, FR-031, FR-035, FR-050, FR-062, FR-178, FR-183, FR-201, FR-215, FR-232, FR-237 |
| IR4-05 (D-085) | 'reconnect' in B-0662 and B-0608 limited to the user's own network; reconnect to reset a file host's per-IP limit refused; row-level criterion added | FR-370, FR-185 |
| IR4-03 (D-082) | No FR text change: the 1DM+-only rows were already held and listed as held in their FRs; their evidence status is now "unverified (repackaged source, D-082)" in Feature_Prioritization.csv | — |

Coverage after this round: P0 87 FRs, 441 rows; P1 201 FRs, 1,451 rows; total prioritised unchanged at 2,609; 381 active FRs (no FR emptied or created).
'''
rep('| P0 | 87 | 446 | Individual','| P0 | 87 | 441 (446 before correction round 4, IR4-04) | Individual')
rep('| P1 | 201 | 1,446 | Individual','| P1 | 201 | 1,451 (1,446 before correction round 4) | Individual')
open(F,'w',encoding='utf-8').write(t+'\n')
print('ok')
