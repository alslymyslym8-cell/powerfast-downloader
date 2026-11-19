"""Correction round 3: re-sync Feature_Prioritization.csv (Phase 8) with the current master and apply
D-077/D-078/D-079, Red Team objections, review C-items and GIP C-1..C-17. Writes FP_new.csv and changes.json."""
import csv, collections, json, re

MASTER = '/home/claude/out/baseline_master.csv'
FP = '/home/claude/work/p8fix/FP_before.csv'
OUT = '/home/claude/work/p8fix/FP_new.csv'
CR = 'Correction round 3 (2026-11-18)'

m = {r['id']: r for r in csv.DictReader(open(MASTER, encoding='utf-8-sig'))}
rows = list(csv.DictReader(open(FP, encoding='utf-8-sig')))
HEADER = list(rows[0].keys())
fp = {r['our_id']: r for r in rows}
before = {k: dict(v) for k, v in fp.items()}
log = collections.defaultdict(list)

REL = {
    'R1a': 'R1a (MVP core: engine, journal, capture, queue, notifications, storage)',
    'R1b': 'R1b (MVP completion: torrent, built-in browser, stream capture, overlays)',
    'R2': 'R2 (build plan Phase 2: Android-market parity)',
    'R3': 'R3 (build plan Phase 3: desktop parity)',
    'R4': 'R4 (build plan Phase 4: universal sources and plugins)',
    'R5': 'R5 (build plan Phase 5: signature innovations)',
    'R5+': 'R5+ (after R5; to be scheduled in the Phase 10 roadmap)',
    'U': 'Unscheduled (P4: experimental / future)',
    'NS': 'Not scheduled',
}

def short(rel):
    if rel.startswith('Held pending DT-002'):
        return 'HELD'
    if rel.startswith('Not scheduled — legal'):
        return 'LEGAL'
    for k in ['R1a', 'R1b', 'R1 ', 'R2', 'R3', 'R4', 'R5+', 'R5 ']:
        if rel.startswith(k):
            return k.strip()
    if rel.startswith('Unscheduled'):
        return 'U'
    return 'NS'

def proposed(rel):
    mm = re.search(r'proposed (R\d\+?|Unscheduled)', rel)
    if mm:
        return mm.group(1)
    s = short(rel)
    return {'U': 'Unscheduled'}.get(s, s)

PRIORITISED = re.compile(r'^P[0-4]$')

def note(k, text):
    r = fp[k]
    r['rationale'] = (r['rationale'].rstrip() + f' {CR}: ' + text).strip()

# ---------- FR lookup built from the state before this round ----------
fr_by = collections.defaultdict(collections.Counter)
for r in rows:
    if PRIORITISED.match(r['priority']) and r['fr_id']:
        s = short(r['release_phase'])
        if s in ('LEGAL',):
            s = proposed(r['release_phase'])
        fr_by[(r['category'], r['priority'], s, r['subcategory'])][r['fr_id']] += 1
        fr_by[(r['category'], r['priority'], s, '*')][r['fr_id']] += 1

def find_fr(cat, pri, rel, sub):
    for key in [(cat, pri, rel, sub), (cat, pri, rel, '*')]:
        if fr_by.get(key):
            return fr_by[key].most_common(1)[0][0]
    return None

# ---------- 1. Re-sync with the master ----------
base_ids = [k for k in fp if not k.startswith('N-')]
gone = [k for k in base_ids if k not in m]
new = [k for k in m if k not in fp]
RETIRED_TO = {}
for k in gone:
    surv = [i for i, x in m.items() if re.search(r'merged duplicate ' + re.escape(k) + r'\b', x['notes'])]
    RETIRED_TO[k] = surv
RETIRED_TO['ADM-0299'] = ['A-0232', 'B-0592']  # adm_merge_review2.csv: MISSED MATCH
for k in gone:
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}"
    surv = ', '.join(RETIRED_TO[k])
    r['priority'] = 'RETIRED (ID no longer in the baseline)'
    r['scope_status'] = f'RETIRED — merged into {surv} by the 18:34 merge review'
    r['release_phase'] = REL['NS']
    r['fr_id'] = ''
    note(k, f'ID retired by the master rebuild of 18:34 (merge review 2; survivor {surv} notes "merged duplicate {k}" or `research/adm_merge_review2.csv` MISSED MATCH). Was {old}. Row kept as a marker, never deleted.')
    log['retired'].append((k, surv, old))

# re-tier from master
for k in m:
    if k in fp and m[k]['tier'] != fp[k]['tier']:
        log['retier'].append((k, fp[k]['tier'], m[k]['tier']))
        fp[k]['tier'] = m[k]['tier']
        fp[k]['android_feasibility'] = m[k]['android_feasibility']
        fp[k]['evidence_status'] = m[k]['status']

def set_pri(k, pri, rel, fr, why):
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}"
    r['priority'] = pri
    r['release_phase'] = REL[rel] if rel in REL else rel
    r['fr_id'] = fr or ''
    if r['scope_status'].startswith(('IN SCOPE', 'RETIRED')) is False and PRIORITISED.match(pri):
        r['scope_status'] = 'IN SCOPE'
    note(k, f'{why} Was {old}; now {pri}, {r["release_phase"].split(" (")[0]}, {fr or "no FR"}.')
    log['reprioritised'].append((k, old, f'{pri}, {r["release_phase"].split(" (")[0]}, {fr or "no FR"}', why))

set_pri('A-0070', 'P2', 'R3', find_fr(fp['A-0070']['category'], 'P2', 'R3', fp['A-0070']['subcategory']),
        'Re-tiered T1 → T2 by the master rebuild of 18:34 (fdm_merge_review2: FDM-0040 citation WRONG, so no Android app remains); rule 6: T2 → P2, R3.')
set_pri('A-0373', 'P2', 'R3', find_fr(fp['A-0373']['category'], 'P2', 'R3', fp['A-0373']['subcategory']),
        'Re-tiered T1 → T2 by the master rebuild of 18:34 (fdm_merge_review2: FDM-0064 citation WRONG); rule 6: T2 → P2, R3.')
set_pri('B-0387', 'P4', 'U', find_fr(fp['B-0387']['category'], 'P4', 'U', fp['B-0387']['subcategory']),
        'Re-tiered T1 → T2 by the master rebuild of 18:34; rule 7: T2 with low feasibility → P4, Unscheduled.')

# new rows
NEWDEF = {
    # id: (priority, release, why)
    'A-0120': ('P2', 'R3', 'New ID at the 18:34 rebuild: survivor of C-0341 (P2, R3, FR-268), which it absorbed ("merged duplicate C-0341"); T2 → P2 by rule 6; priority carried by the survivor (rule 11).'),
    'FDM-0197': ('P1', 'R2', 'New row (fdm_merge_review2: was a WRONG match, now NEW); T1 → P1 by rule 6. Boundary (Circumvention_Exclusions class b): a standard browser User-Agent string is allowed; it is not TLS-fingerprint imitation. Evidence likely (re-check before build).'),
    'FLD-0071': ('P1', 'R2', 'New row (torrent_apps_merge_review2: NEW); T1 → P1 by rule 6.'),
    'FLD-0074': ('P1', 'R2', 'New row (torrent_apps_merge_review2: NEW); T1 → P1 by rule 6.'),
    'TTL-0062': ('P1', 'R2', 'New row (torrent_apps_merge_review2: NEW); T1 → P1 by rule 6.'),
    'FDM-0276': ('P1', None, 'New row (fdm_merge_review2: NEW); T1 → P1 by rule 6; release follows the remote-control rows of A5 (build plan §5.4).'),
    'TTL-0056': ('P1', None, 'New row (torrent_apps_merge_review2: NEW); T1 → P1 by rule 6; release follows the remote-control rows of A5. Served-API safety NFR-SAF-02 applies (UPnP off by default).'),
    'A-0447': ('P2', 'R4', 'New ID at the 18:34 rebuild: survivor of B-0707 (P2, R4, FR-188); T2 → P2; hoster rows are R4 (build plan §5.6). It uses the user\'s own premium hoster account (not app payment, final check NF-6); no link unlocking (X-8).'),
    'B-0027': ('P1', 'R2', 'New ID at the 18:34 rebuild: survivor of A-0498 (P1, R3, FR-069); T1 → P1; as a B1 share/open-with row it follows the B1 rule (R2).'),
    'B-0613': ('P1', 'R2', 'New ID at the 18:34 rebuild: survivor of A-0537 (P1, R2, FR-077); priority carried (rule 11).'),
    'FDM-0183': ('P1', 'R2', 'New row (fdm_merge_review2: NEW); T1 → P1 by rule 6.'),
    'FDM-0211': ('P1', 'R2', 'New row (fdm_merge_review2: NEW); T1 → P1 by rule 6.'),
    'TDM-0127': ('P1', 'R2', 'New row (turbodm_merge_review2: NEW); T1 → P1 by rule 6.'),
}
for k in new:
    x = m[k]
    r = {h: '' for h in HEADER}
    r.update(our_id=k, feature_id='F-ID pending', feature_en=x['feature_en'], category=x['category'],
             subcategory=x['subcategory'], tier=x['tier'], android_feasibility=x['android_feasibility'],
             evidence_status=x['status'], implementation_class='Android-native', scope_status='IN SCOPE')
    fp[k] = r
    if k in NEWDEF:
        pri, rel, why = NEWDEF[k]
        if rel is None:
            c = collections.Counter(short(o['release_phase']) for o in fp.values()
                                    if o['category'] == x['category'] and o['subcategory'] == x['subcategory']
                                    and o['priority'] == pri)
            rel = c.most_common(1)[0][0] if c else 'R2'
        fr = find_fr(x['category'], pri, rel, x['subcategory'])
        r['priority'] = pri
        r['release_phase'] = REL[rel]
        r['fr_id'] = fr
        same = [o for o in fp.values() if o.get('fr_id') == fr and o['our_id'] != k and o['dependencies']]
        r['dependencies'] = same[0]['dependencies'] if same else ''
        r['rationale'] = f'{CR}: {why}'
        log['added'].append((k, x['tier'], pri, rel, fr))
    # ADM-0465, TDM-0143, TDM-0230 are classified below (UI copy / APK annex)

# ---------- 2. RT-OBJ-003: UI strings and messages; RT-OBJ-002: permission/component annex ----------
MESSAGES = ('ADM-0236 ADM-0237 ADM-0420 ADM-0421 ADM-0422 ADM-0423 ADM-0424 ADM-0425 ADM-0426 ADM-0427 ADM-0428 '
            'ADM-0429 ADM-0430 ADM-0431 ADM-0432 ADM-0433 ADM-0434 ADM-0435 ADM-0436 ADM-0441 ADM-0443 ADM-0445 '
            'ADM-0448 ADM-0451 ADM-0454 ADM-0455 ADM-0465 ADM-0475 ADM-0399 ADM-0305 TDM-0143 '
            'ODM-1198 ODM-1200 ODM-1202 ODM-1203 ODM-1204 ODM-1205 ODM-1209 ODM-1212 ODM-1215 ODM-1216 ODM-1219 '
            'ODM-1220 ODM-1221 ODM-1223 ODM-1225 ODM-1226 ODM-1227 ODM-1228 ODM-1229 ODM-1230 ODM-1231 ODM-1232 '
            'ODM-1233 ODM-1234 ODM-1236 ODM-1237 ODM-1238 ODM-1239 ODM-1240 ODM-1241 ODM-1242 ODM-1243 ODM-1244 '
            'ODM-1245 ODM-1246 ODM-1248 ODM-1249 ODM-1250 ODM-0778 ODM-0819 ODM-1042 ODM-1004 ODM-0891 ODM-0892 '
            'ODM-0918 ODM-1188 ODM-1063 ODM-1083 ODM-1091 ODM-1164 ODM-0899 ODM-0972 ODM-0973 ODM-1120 ODM-0957 '
            'ODM-0959 ODM-1252 ODM-1256 ODM-1020 ODM-1023 ODM-1274 ODM-1045 ODM-1275 ODM-1290 ODM-0967 ODM-1090 '
            'ODM-1196 ODM-1026').split()
ANNEX = ('ODM-1299 ODM-1305 ODM-1307 ODM-1308 ODM-1309 ODM-1310 ODM-1311 ODM-1312 ODM-1313 ODM-1314 ODM-1315 '
         'ODM-1317 ODM-1318 ODM-1335 ODM-1336 ODM-1337 ODM-1338 ODM-1339 ODM-1340 ODM-1341 ODM-1343 TDM-0230').split()
STRUCK = {'ODM-1338': 'VPN service component (IDMVpnService)', 'ODM-1339': 'logcat capture service',
          'ODM-1287': 'remote banner system'}
assert len(set(MESSAGES)) == len(MESSAGES) and not set(MESSAGES) & set(ANNEX)
PARENT_DEFAULT = {'ADM-0465': 'FR-281', 'TDM-0143': None}
for k in MESSAGES:
    r = fp[k]
    parent = r['fr_id'] or PARENT_DEFAULT.get(k) or find_fr(r['category'], 'P1', 'R2', r['subcategory']) or ''
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}" if r['priority'] else 'new row'
    r['priority'] = 'NOT A FEATURE (UI copy / message)'
    r['scope_status'] = f'UI COPY AND MESSAGES INVENTORY — attached to parent {parent}'
    r['release_phase'] = 'With its parent FR (no own release)'
    r['fr_id'] = ''
    r['rationale'] = (r['rationale'] + f' {CR}: RT-OBJ-003 — a status, error, prompt or label string, not a feature. Kept as UI copy of its parent requirement {parent} (parity and translation checks use it); it counts in no tier total of prioritised features. Was {old}.').strip()
    log['ui_copy'].append((k, parent, old))
for k in ANNEX:
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}" if r['priority'] else 'new row'
    parent = r['fr_id']
    r['priority'] = 'NOT A FEATURE (APK evidence annex)'
    if k in STRUCK:
        r['scope_status'] = 'STRUCK FROM SCOPE — possible repackager addition (RT-OBJ-002); APK evidence annex only'
    else:
        r['scope_status'] = 'APK EVIDENCE ANNEX — manifest permission or component, not a feature'
    r['release_phase'] = REL['NS']
    r['fr_id'] = ''
    extra = (f' Struck from scope ({STRUCK[k]}): a third-party repackaged APK can contain injected code; not adopted unless the genuine app shows it.' if k in STRUCK else '')
    r['rationale'] = (r['rationale'] + f' {CR}: RT-OBJ-002 / C-5 — a manifest permission or component name, not a feature. Moved to the APK evidence annex; the product requests a permission only from the approved list, each justified by a named FR (NFR-PRIV-06).{extra} Was {old}{"; parent " + parent if parent else ""}.').strip()
    log['annex'].append((k, old, k in STRUCK))
# ODM-1287 already OUT OF CURRENT SCOPE: mark struck
r = fp['ODM-1287']
r['scope_status'] = 'OUT OF CURRENT SCOPE; STRUCK FROM SCOPE — possible repackager addition (RT-OBJ-002)'
note('ODM-1287', 'RT-OBJ-002: the remote banner system is struck from scope (possible repackager addition) in addition to being payment/monetisation.')
log['annex_struck_oos'].append('ODM-1287')

# ---------- 3. RT-OBJ-004: duplicate pairs ----------
DUPS = [('C-0281', 'B-0541'), ('C-0445', 'B-0001'), ('C-0279', 'A-0091'), ('B-0083', 'A-0246'),
        ('B-0194', 'A-0142'), ('B-0501', 'A-0095'), ('C-0144', 'A-0512'), ('B-0089', 'A-0511'),
        ('C-0232', 'C-0231')]
for alias, surv in DUPS:
    r = fp[alias]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}"
    r['priority'] = f'DUPLICATE (alias of {surv})'
    r['scope_status'] = f'MERGED INTO {surv} (RT-OBJ-004); kept as alias, never deleted'
    r['release_phase'] = f'With {surv}'
    r['fr_id'] = ''
    r['rationale'] = (r['rationale'] + f' {CR}: RT-OBJ-004 — same feature as {surv}; merged, this ID stays as an alias. Criteria and tests that name {alias} now test {surv}. Was {old}.').strip()
    note(surv, f'RT-OBJ-004 — absorbs duplicate {alias} (alias kept); its entry points and wording are part of this row.')
    log['duplicates'].append((alias, surv, old))
note('C-0459', 'RT-OBJ-004 named C-0459 with A-0512/C-0144, but `research/adm_merge_review2_summary.md` shows C-0459 is the intent-based service action (a different mechanism from the menu Start all / Stop all); kept as its own row.')

# ---------- 4. RT-OBJ-007 / C-6 / RT-OBJ-009: P0-by-rule exceptions ----------
NOTFEAT = {
    'A-0018': 'marketing claim with no defined behaviour (row notes: "Marketing-level claim; behaviour unverified"). The measurable behaviour behind it is covered by FR-001 segmentation criteria and trickle mode N-006 (FR-328).',
    'A-0019': 'marketing claim only (row notes); no behaviour to build or test.',
    'C-0368': '"no account required" is a product principle, not a feature; carried as NFR-PRIV-04 and PRD principle.',
    'C-0510': 'a fact about ADM\'s distribution (evidence unverified), not a feature of the product.',
    'C-0505': 'a fact about competitors\' store channels, not a feature; the product\'s channels are set by D-077 and `13_ROADMAP/Release_Strategy.md`.',
}
for k, why in NOTFEAT.items():
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}"
    r['priority'] = 'NOT A FEATURE (claim or fact without behaviour)'
    r['scope_status'] = 'RECORDED ONLY — P0-by-rule exception (RT-OBJ-007, review C-6)'
    r['release_phase'] = REL['NS']
    r['fr_id'] = ''
    r['rationale'] = (r['rationale'] + f' {CR}: RT-OBJ-007 / C-6 — T0 row kept on record, not built: {why} Was {old}.').strip()
    log['t0_exception'].append((k, old, 'NOT A FEATURE'))
r = fp['C-0515']
old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id']}"
r['priority'] = 'EXCLUDED (channel: no Google Play listing, D-077)'
r['scope_status'] = 'EXCLUDED'
r['release_phase'] = REL['NS']
r['fr_id'] = ''
r['implementation_class'] = 'Restricted or infeasible'
note('C-0515', f'RT-OBJ-007 / RT-OBJ-009 / C-6 — ADM\'s "rate this app" opens market://details?id=com.dv.adm; under D-077 the product has no Play listing, so there is nothing to rate. A feedback link to the project\'s own page may be proposed as a new row. Was {old}.')
log['t0_exception'].append(('C-0515', old, 'EXCLUDED (channel)'))

set_pri('C-0407', 'P1', 'R2', find_fr(fp['C-0407']['category'], 'P1', 'R2', fp['C-0407']['subcategory']),
        'RT-OBJ-007 / C-6 — T0 row without ADM evidence (own note: "No separate statistics screen appears in the 14.0.38 strings"); not ADM parity, so not P0 by rule. Kept as an ordinary statistics feature (P1, R2); re-tier proposed to the baseline owner.')
set_pri('A-0395', 'P2', 'R3', find_fr(fp['A-0395']['category'], 'P2', 'R3', fp['A-0395']['subcategory']),
        'RT-OBJ-007 / C-6 — ADM merge review 2 found A-0395 WRONG for ADM-0519 ("association on/off switches, which ADM does not have"); remaining evidence is qBittorrent (desktop) → treated as T2 → P2, R3; re-tier proposed to the baseline owner.')
for k in ['C-0477', 'C-0478', 'C-0481', 'C-0485', 'C-0495', 'C-0484', 'C-0512']:
    if k in fp:
        note(k, 'RT-OBJ-020 — counted as "T0 recorded only" (payment), not in the in-scope T0 total.')
note('B-0029', 'RT-OBJ-013 — built as "offer the copied link when the app comes to the foreground" (Android 10+ allows clipboard reads only to the focused app or default keyboard); this is not counted as ADM parity for background monitoring.')

# ---------- 5. C-12 (A-0221), C-18, NF-6, overlay rows ----------
set_pri('A-0221', 'P2', 'R3', find_fr(fp['A-0221']['category'], 'P2', 'R3', fp['A-0221']['subcategory']),
        'C-12 / Download_Engine_Specification P-4 — ADR-002 rejects libcurl for the core (Option C), so an embedded libcurl engine is not an R2 commitment; kept as P2 with reason "ADR-002 Option C"; satisfied by the own engine unless ADR-002 changes.')
for k in ['B-0276', 'A-0043', 'A-0220']:
    r = fp[k]
    r['release_phase'] = 'Not scheduled — restricted: separately distributed pack or companion only'
    note(k, 'C-18 / Android_Feasibility_Report §9 item 1 — restricted for the closed core only: may be hosted by the separately distributed GPL Extractor Pack (B-0276, ADR-009) or a separately installed companion (aria2, ADR-002); needs counsel. Priority stays NOT PRIORITISED until a pack/companion is planned.')
    log['c18'].append(k)
for k in ['A-0232', 'B-0592', 'B-0641']:
    r = fp[k]
    old = r['priority']
    r['priority'] = 'EXCLUDED (infeasible)'
    r['scope_status'] = 'EXCLUDED'
    note(k, f'C-18 — Wi-Fi/mobile-data toggling is infeasible for normal apps since Android 10 (row notes; Android_Feasibility_Report §9 item 3 asks to cite the platform page, not yet re-read); class aligned with ADM-0299 (now merged here). Substitute: open the system settings panel. Was {old}.')
    log['c18'].append(k)
OVERLAY = ['C-0071', 'C-0175', 'C-0176', 'C-0201', 'C-0202', 'C-0203', 'C-0204']
for k in OVERLAY:
    note(k, 'RT-OBJ-013 / C-18 — overlay permission is a "restricted setting" for sideloaded apps (team7 §4, from an Android Authority article; platform text not re-read); optional, with an in-app explanation and a notification fallback.')
note('A-0265', 'Final check NF-6 — user-level certificate pinning for a host the user chooses (competitor feature); not product supply-chain security and not part of the deferred security stream.')

# ---------- 6. RT-OBJ-006 / C-7: confirmed rows whose own text says unverified ----------
flag = []
for k, r in fp.items():
    if k in m and r['evidence_status'] == 'confirmed' and PRIORITISED.match(r['priority']):
        txt = (m[k]['description_en'] + ' ' + m[k]['notes']).lower()
        if re.search(r'\bunverified\b|behaviour inferred|not verified|undocumented', txt) and 're-check before build' not in r['rationale']:
            note(k, 'RT-OBJ-006 — status "confirmed" but the row\'s own text says part of it is unverified: re-check before build.')
            flag.append(k)
log['rt006_flagged'] = flag

# ---------- 7. D-079: hold rows resting only on the repackaged 1DM+ APK ----------
held = []
for k, r in fp.items():
    if k in m and m[k]['found_in'].strip() == '1DM+ 20.0' and PRIORITISED.match(r['priority']):
        prop = proposed(r['release_phase'])
        legal = short(r['release_phase']) == 'LEGAL'
        r['release_phase'] = (f'Held pending DT-002 (D-079; proposed {prop})' if not legal else
                              f'Held pending DT-002 and legal review (D-079; proposed {prop})')
        r['scope_status'] = 'IN SCOPE — HELD PENDING DT-002 (D-079: repackaged 1DM+ source only)'
        if r['evidence_status'] == 'confirmed':
            pass
        note(k, 'D-079 — the only evidence is the third-party repackaged 1DM+ 20.0 APK (class D, confidence Low, "repackaged source"); it schedules no release until confirmed on the genuine app (device test DT-002 or a genuine APK). Priority shown is the proposal.')
        held.append((k, r['priority'], prop))
log['held'] = held
# ODM-1347 (P0 promotion) held: the requirement itself continues as NFR-SAF-02
if fp['ODM-1347']['release_phase'].startswith('Held'):
    note('ODM-1347', 'The safety property (Network Security Config: system CAs, no cleartext surprises) is required by NFR-SAF-02 from R1 regardless of this row; only the 1DM+ row is held.')

# ---------- 8. GIP (Phase 6) changes ----------
lab = {}
t = open('/home/claude/project/BEYOND_ADM/06_INNOVATION/Prior_Art_Searches.md', encoding='utf-8').read()
for sec in [t[t.index('## 4. Verdict'):t.index('## 5. Coverage')], t[t.index('### 6.4'):t.index('### 6.5')]]:
    for line in sec.splitlines():
        if line.startswith('| N-'):
            cells = [c.strip() for c in line.strip('|').split('|')]
            lab[cells[0].split()[0]] = (cells[-2].replace('**', ''), cells[-1].replace('**', ''))
inno = {r['id']: r for r in csv.DictReader(open('/home/claude/research/innovations.csv', encoding='utf-8-sig'))}
relabelled = []
for k, r in fp.items():
    if not k.startswith('N-') or k not in lab:
        continue
    verdict, label = lab[k]
    oldnov = inno[k]['novelty'].strip()
    rat = r['rationale']
    i = rat.find('Novelty: ')
    if i < 0:
        continue
    rest = rat[i + 9:]
    tail = rest[len(oldnov):] if rest.startswith(oldnov) else ''
    if not rest.startswith(oldnov):
        # novelty text was shortened in the CSV: cut at the first known follow-on phrase
        j = rest.find(' Release pulled forward')
        tail = rest[j:] if j >= 0 else ''
    if label.startswith('Unchanged'):
        newnov = f'{oldnov} — {label}'
    else:
        newnov = label
    r['rationale'] = rat[:i] + f'Novelty (prior-art verdict {verdict}, `06_INNOVATION/Prior_Art_Searches.md` §4/§6.4; GIP C-7, C-12): {newnov}' + tail
    relabelled.append((k, verdict))
log['relabelled'] = relabelled

def inno_set(k, pri, rel, fr, why, tag):
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id'] or 'no FR'}"
    r['priority'] = pri
    if rel:
        r['release_phase'] = REL[rel]
    if fr is not None:
        r['fr_id'] = fr
    r['rationale'] = r['rationale'].replace('Innovation: innovative differentiator, P3 by rule.', f'Innovation, {pri} ({tag}).' if pri != 'P3' else 'Innovation: innovative differentiator, P3 by rule.')
    note(k, f'{tag} — {why} Was {old}; now {pri}, {r["release_phase"].split(" (")[0]}, {r["fr_id"] or "no FR"}.')
    log['gip'].append((k, tag, old, f'{pri}, {r["release_phase"].split(" (")[0]}, {r["fr_id"] or "no FR"}'))

for k, fr in [('N-003', 'FR-327'), ('N-006', 'FR-328'), ('N-008', 'FR-319')]:
    inno_set(k, 'P1', 'R1a', fr, 'prior art found (Prior_Art_Searches §4: DOWNGRADED), so it is no longer an innovative differentiator (§17 P3) but an important advanced capability; release R1a unchanged.', 'GIP C-1, adopted by PR')
inno_set('N-101', 'P3', 'R2', None, 'thermal back-off moves R5 → R2 (score 5; the platform itself stops user-initiated jobs on thermal state, R-0110).', 'GIP C-6, adopted by PR')
inno_set('N-022', 'P3', 'R2', 'FR-382', 'waste meter moves R5 → R2 and joins the signature list (own FR-382, split from FR-335); it reads the crash-consistent byte ledger committed in R1 (OD-1, approved D-078).', 'GIP C-13/C-14, Board-approved under D-076')
inno_set('N-107', 'P3', 'R3', 'FR-383', 'delta self-updates move R5+ → R3 (own FR-383, split from FR-346) with the added criterion: the rebuilt package\'s SHA-256 and signing certificate are checked before the system installer is called, and a failed check falls back to the full package. D-077 makes every update an off-Play download.', 'GIP C-15, Board-approved under D-076')
for k, target in [('N-048', 'R-0070'), ('N-050', 'R-0078'), ('N-051', 'a new staging row "F-Droid-compatible repository client" (proposed to the registry; not yet in the master)')]:
    r = fp[k]
    old = f"{r['priority']}, {r['release_phase'].split(' (')[0]}, {r['fr_id']}"
    r['priority'] = 'FOLDED INTO BASELINE (no longer an innovation)'
    r['scope_status'] = f'FOLDED into {target} (GIP C-11)'
    r['release_phase'] = REL['NS']
    r['fr_id'] = ''
    note(k, f'GIP C-11 (Board-approved under D-076) — prior art exists (Unpaywall / Open Access Helper; KOReader OPDS; F-Droid client: RT-OBJ-015, W-34, W-48); folded into {target} and prioritised by the ordinary baseline rules there. Was {old}; FR-338 loses it.')
    log['gip'].append((k, 'GIP C-11', old, f'folded into {target.split(" (")[0]}'))
note('R-0070', 'GIP C-11 — absorbs innovation N-048 (open-access paper fetch by DOI); priority by the baseline rule (T4 → P2), no change.')
note('R-0078', 'GIP C-11 and RT-OBJ-008 — absorbs innovation N-050 (OPDS browser). RT-OBJ-008 shows an Android app (KOReader) browses OPDS, so the row is T1 in substance; re-tier proposed to the baseline owner; priority kept P2 here until the master changes.')
note('N-062', 'GIP C-3 (adopted by PR in part) — its display-safety part (true extension shown, bidi isolation of file names) is added as a criterion of FR-329 (N-084, R1a); the warning part stays here (P3, R5); nothing about malware is built (deferred).')
note('N-064', 'GIP C-4/C-13 — leaves the signature list (N-007 and N-022 join); priority unchanged.')
note('N-008', 'GIP C-13 — leaves the signature list; keeps C-1 (P1, R1a).')
note('N-007', 'GIP C-4/C-13 — joins the signature list; priority unchanged (P3, R2, FR-333).')
note('N-106', 'GIP C-16 — alternatives now include F-Droid nearby swap and USB/SD repository mirrors; novelty narrowed to "app plus engine and rule packs, no-downgrade, without Play or the F-Droid client" (FR-323). No priority change.')
for k in ['N-052', 'N-110', 'N-112']:
    note(k, 'GIP C-17 — supply-chain prior art exists (App Manager pre-install diff W-47; F-Droid signed-index mirrors and swap W-34). Stays P3 R5+ until the Board rules on review finding F-11 (security scope); if kept, reuse the F-Droid trust model.')
note('N-111', 'GIP C-2 (P1, R2) and review C-9 not applied: they wait for the Board ruling on finding F-11 (§25 supply-chain deferral).')
note('N-013', 'GIP C-5 (commit card in R2 with user-entered tariff) not applied: an option that needs a roadmap check by PM.')

# ---------- 9. R1 split (RT-OBJ-012) ----------
R1B_CATS = ('A4 ', 'B2 ', 'B3 ', 'B4 ')
R1B_EXTRA_FR = {'FR-221'}            # overlay FR
R1B_ROWS = {'A-0156', 'A-0157'}      # HLS / DASH protocol rows: new FR-384 (split from FR-023)
for k, r in fp.items():
    if short(r['release_phase']) == 'R1':
        if r['category'].startswith(R1B_CATS) or r['fr_id'] in R1B_EXTRA_FR or k in R1B_ROWS:
            r['release_phase'] = REL['R1b']
            if k in R1B_ROWS:
                r['fr_id'] = 'FR-384'
        else:
            r['release_phase'] = REL['R1a']
for k in R1B_ROWS:
    note(k, 'RT-OBJ-012 — moved to R1b with stream capture; new FR-384 split from FR-023 (one release per FR).')

# ---------- write ----------
order = [r['our_id'] for r in rows] + [k for k in new]
with open(OUT, 'w', encoding='utf-8', newline='') as fh:
    w = csv.DictWriter(fh, fieldnames=HEADER)
    w.writeheader()
    for k in order:
        w.writerow(fp[k])

# counts
def counts(d):
    pr = collections.Counter(r['priority'] for r in d.values())
    rel = collections.Counter(short(r['release_phase']) for r in d.values())
    return pr, rel
changed = [k for k in before if k in fp and (before[k]['priority'], short(before[k]['release_phase']), before[k]['fr_id']) != (fp[k]['priority'], short(fp[k]['release_phase']), fp[k]['fr_id'])]
log['summary'] = dict(rows_before=len(before), rows_after=len(fp), added=len(new), retired=len(gone),
                      changed_priority_release_or_fr=len(changed),
                      priority_before=counts(before)[0], priority_after=counts(fp)[0],
                      release_before=counts(before)[1], release_after=counts(fp)[1])
json.dump(log, open('/home/claude/work/p8fix/changes.json', 'w'), indent=1, default=str)
print(json.dumps(log['summary'], indent=1, default=str))
