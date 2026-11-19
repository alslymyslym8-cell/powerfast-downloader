"""Phase 3/4 consolidation build (CB with CQO, 2026-11-18).
Reads the rebuilt master and the evidence files; writes the registry, traceability, matrix,
unverified findings, duplicate record, baseline list and manifest. Run with python3 -I."""
import csv, re, json, hashlib, os, shutil, collections as C, sys
sys.path.insert(0, '/home/claude/work/p34')
P = '/home/claude/project/BEYOND_ADM/'
DB = P + '04_MASTER_FEATURE_DATABASE/'
MASTER = '/home/claude/out/baseline_master.csv'
DATE = '2026-11-18'
def rd(p): return list(csv.DictReader(open(p, encoding='utf-8-sig')))
def wr(p, cols, rows):
    with open(p, 'w', encoding='utf-8', newline='') as f:
        w = csv.DictWriter(f, fieldnames=cols, extrasaction='raise'); w.writeheader(); w.writerows(rows)
def sha(p): return hashlib.sha256(open(p, 'rb').read()).hexdigest()

master = rd(MASTER); mby = {r['id']: r for r in master}
master_sha = sha(MASTER)
imp = {r['feature_id']: r for r in rd(P + 'IMPORT_PRE_PHASE1/PROJECT_CONTROL/FEATURE_REGISTRY_import.csv')}
extra = rd(P + 'IMPORT_PRE_PHASE1/PROJECT_CONTROL/FEATURE_REGISTRY_import_extra.csv')
o2f = {r['our_id']: r['feature_id'] for r in extra}
fp = {r['our_id']: r for r in rd(P + '08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv')}
tr = rd(P + 'IMPORT_PRE_PHASE1/04_MASTER_FEATURE_DATABASE/Feature_Traceability_import.csv')
t1 = rd(DB + 'Tier1_Evidence_Verification.csv')
amap = {r['raw_name']: r['app_id_or_tech_id_or_none'] for r in rd(P + 'IMPORT_PRE_PHASE1/PROJECT_CONTROL/app_name_map.csv')}
cdm = rd(P + 'IMPORT_PRE_PHASE1/PROJECT_CONTROL/category_domain_map.csv')
from notconf import res as NOTCONF
AUD = P + '02_INDIVIDUAL_AUDITS/'

# ---------- audited applications ----------
DOC_ONLY = {'AND-004': 'D-086', 'AND-007': 'D-086', 'AND-050': 'D-086', 'DSK-003': 'D-082 (3), D-086', 'DSK-009': 'D-087'}
dossiers = {}
for root, _, files in os.walk(AUD):
    for f in files:
        m = re.match(r'((?:AND|DSK|BRW|ADJ|TEC)-\d{3})_Dossier\.md$', f)
        if m: dossiers[m.group(1)] = os.path.relpath(os.path.join(root, f), P)
AUDITED = sorted(a for a in dossiers if a not in DOC_ONLY)

# ---------- dossier confirmations (full-form desktop dossiers with a per-row result table) ----------
dconf = C.defaultdict(list)   # (our_id, app) -> list
for a in ['DSK-004', 'DSK-005', 'DSK-006', 'DSK-007', 'ADJ-001', 'DSK-029']:
    if a not in dossiers: continue
    for ln, l in enumerate(open(P + dossiers[a], encoding='utf-8').read().split('\n'), 1):
        if not l.startswith('|'): continue
        c = [x.strip() for x in l.strip('|').split('|')]
        if len(c) == 7 and a in ('ADJ-001', 'DSK-029'): c = [c[0], c[1], c[2], c[4].replace('CONFIRMED', 'Confirmed'), c[5]]
        if len(c) != 5: continue
        ids = re.findall(r'\b[ABCRX]-\d{4}\b', c[0])
        if not ids: continue
        res, cls = c[3], c[4]
        if not re.match(r'(Confirmed|PARTIAL)', res): continue
        letters = [x for x in re.findall(r'\b([A-F])\b', cls.replace('(import)', '')) if x in 'ABCD']
        if 'import' in cls or not letters: continue
        best = min(letters)
        for i in ids:
            dconf[(i, a)].append(dict(cls=best, conf='Low' if res.startswith('PARTIAL') or 'only' in cls else 'Medium',
                                      src=f'{dossiers[a]} l.{ln}', partial=res.startswith('PARTIAL')))
notconf = {(r['our_id'], r['app_id']): r for r in NOTCONF}
EXTRA_EV = [('A-0123', 'AND-006', 'D', 'Medium', '02_INDIVIDUAL_AUDITS/FDM/AND-006_Dossier.md conflict C5; research/fdm_apk_delta.csv FDM-0174'),
            ('A-0521', 'AND-006', 'D', 'Medium', '02_INDIVIDUAL_AUDITS/FDM/AND-006_Dossier.md conflict C5; research/fdm_apk_delta.csv FDM-0182')]

# ---------- evidence records per feature ----------
CONF = {'High': 3, 'Medium': 2, 'Low': 1, '': 0}
def letter(s):
    m = re.match(r'\s*([A-F])\b', s or ''); return m.group(1) if m else 'F'
t1by = C.defaultdict(list)
for r in t1:
    app = re.search(r'\((\w+-\d+)\)', r['product']).group(1)
    t1by[r['our_id']].append((app, r))
trby = C.defaultdict(list)
for r in tr: trby[r['feature_id']].append(r)

def evidence(our_id, fid):
    recs = []
    t1apps = {}
    for app, r in t1by.get(our_id, []):
        res = r['verification_result']; L = letter(r['evidence_class'])
        d = dict(app=app, src='Tier1_Evidence_Verification.csv (' + r['product'] + ')', kind='T1V', ids=set(re.findall(r'\b[A-Z]{3}-\d{4}\b', r['location_in_source'] + ' ' + r['source_url'])))
        if res.startswith('INADMISSIBLE'):
            d.update(cls=L, conf='Low', adm=False, why='INADMISSIBLE (D-082): repackaged 1DM+ APK, pointer only')
        elif res == 'CONFIRMED':
            d.update(cls=L, conf=r['confidence'], adm=True, why='Tier1 CONFIRMED')
        elif res == 'PARTIAL':
            d.update(cls=L, conf='Low', adm=True, why='Tier1 PARTIAL', partial=True)
        elif res == 'LIKELY':
            d.update(cls='D', conf='Low', adm=True, why='Tier1 LIKELY (D-079 (2): cannot by itself establish T0)', likely=True)
        elif res in ('NOT FOUND', 'CONTRADICTED'):
            d.update(cls='F', conf='Low', adm=False, why='Tier1 ' + res + ' for this product', negative=res)
        else:
            d.update(cls='F', conf='Low', adm=False, why='Tier1 ' + res[:60])
        recs.append(d); t1apps.setdefault(app, []).append(d)
    for r in trby.get(fid, []):
        app = r['app_id']; L = letter(r['evidence_class']); n = r['notes_and_limitations']
        d = dict(app=app, src=r['evidence_id'], kind='EV', ev=r['evidence_id'])
        prov = r['source_type'].startswith('Pre-Phase-1 research record')
        if 'repackaged' in r['evidence_class']:
            d.update(cls=L, conf='Low', adm=False, why='INADMISSIBLE (D-082): repackaged 1DM+ APK, pointer only')
        elif app in t1apps and (any(x.get('negative') or 'INADMISSIBLE' in x['why'] for x in t1apps[app]) or (set(re.findall(r'\b[A-Z]{3}-\d{4}\b', r['doc_section_or_screenshot_ref'])) & set().union(*[x['ids'] for x in t1apps[app]]))):
            d.update(cls=L, conf=r['confidence'], adm=False, why='SUPERSEDED by the Tier1 verification record for this product (negative result or same source re-checked)')
        elif (our_id, app) in notconf and not notconf[(our_id, app)]['verdict'].startswith('PARTLY'):
            d.update(cls=L, conf='Low', adm=False, why='NOT CONFIRMED by dossier re-read (' + notconf[(our_id, app)]['dossier_line'] + ')')
        else:
            likely = 'Our status: likely' in n
            unver = 'Our status: unverified' in n
            if unver: L = 'F'
            conf = r['confidence']
            if prov and conf != 'Low': conf = 'Low'   # per-row external source not linked
            d.update(cls=L, conf=conf, adm=L in 'ABCDE', why=('provisional consolidated-report record' if prov else r['source_type']) + (' ; status likely' if likely else ''), likely=likely)
        recs.append(d)
    for (i, app, cls_, conf_, src_) in EXTRA_EV:
        if i == our_id: recs.append(dict(app=app, src=src_, kind='DOSSIER', cls=cls_, conf=conf_, adm=True, why='dossier conflict resolution (APK row read)'))
    for (i, app), lst in dconf.items():
        if i != our_id: continue
        for x in lst:
            recs.append(dict(app=app, src=x['src'], kind='DOSSIER', cls=x['cls'], conf=x['conf'], adm=True, why='dossier re-read ' + ('PARTIAL' if x['partial'] else 'confirmed'), partial=x['partial']))
    return recs

def classify(recs):
    good = [r for r in recs if r['adm'] and r['cls'] in 'ABCD']
    if good:
        best = min(r['cls'] for r in good)
        conf = max((r['conf'] for r in good if r['cls'] == best), key=lambda c: CONF.get(c, 0))
        return best, conf or 'Low'
    e = [r for r in recs if r['adm'] and r['cls'] == 'E']
    if e: return 'E', 'Low'
    return 'F', 'Low'

def adm_admissible(recs):
    ok = [r for r in recs if r['app'] == 'AND-001' and r['adm'] and r['cls'] in 'ABCD' and not r.get('likely')]
    neg = [r for r in recs if r['app'] == 'AND-001' and r.get('negative')]
    return bool(ok), ok, neg

VS = {'A': 'Officially documented, not independently verified', 'B': 'Verified and implemented (sponsor testing)',
      'C': 'Verified and implemented — source code read, not run (class C)', 'D': 'Verified and implemented — credible independent or static evidence read, not run (class D)',
      'E': 'Advertised but unclear', 'F': 'Unknown'}

def apps_of(found_in):
    out = []
    for p in found_in.split(';'):
        p = p.strip()
        if not p: continue
        a = amap.get(p, '')
        if p == 'DAP': a = 'AND-004'   # after the D-086 relabel, plain "DAP" rows are the ones the AND-004 dossier found consistent with the Android listing
        if a and a != 'none' and not a.startswith('none'): out.append(a)
    return list(dict.fromkeys(out))

# ---------- scope ----------
def scope_of(our_id, feas):
    f = fp.get(our_id, {})
    s, pr = f.get('scope_status', ''), f.get('priority', '')
    if feas.startswith('restricted or infeasible'): return 'EXCLUDED — restricted or infeasible (D-082 (2))'
    if s.startswith('DEFERRED'): return 'DEFERRED (dedicated security research, §25)'
    if s.startswith('OUT OF CURRENT SCOPE') or pr == 'OUT OF CURRENT SCOPE': return 'OUT OF CURRENT SCOPE (payment, §25)'
    if s.startswith('EXCLUDED') or pr.startswith('EXCLUDED'): return 'EXCLUDED — ' + (pr or s)
    if pr.startswith('NOT A FEATURE') or s.startswith('UI COPY') or s.startswith('APK EVIDENCE ANNEX'): return 'NOT A FEATURE — ' + (pr or s)
    if pr.startswith('DUPLICATE') or s.startswith('MERGED INTO') or pr.startswith('RETIRED') or s.startswith('RETIRED'): return 'ALIAS / RETIRED — ' + (s or pr)
    if s.startswith('STRUCK') or 'STRUCK' in s: return 'STRUCK — ' + s
    if 'HELD PENDING DT-002' in s: return 'IN SCOPE — HELD (1DM+ pointer only, D-079 (5)); unverified'
    return 'IN SCOPE'

# ---------- build master rows ----------
TPL = rd.__globals__  # placeholder to keep linters quiet
COLS = open(P + 'PROJECT_CONTROL/FEATURE_REGISTRY.csv', encoding='utf-8-sig').readline().strip().split(',')
if 'our_id' in COLS: COLS = COLS[:COLS.index('our_id')]
EXTRA = ['our_id', 'tier', 'evidence_confidence', 'evidence_basis', 'admissible_records', 'excluded_records', 'row_type', 'phase3_note']
retier = {o['id']: o['value'] + ' — ' + o['reason'].split('): ', 1)[-1][:160] for o in csv.DictReader(open('/home/claude/work/master_overrides.csv', encoding='utf-8')) if o['reason'].startswith('Phase 3/4') and o['field'] == 'tier'}
odmblock = {o['id'] for o in csv.DictReader(open('/home/claude/work/master_overrides.csv', encoding='utf-8')) if 'ODM_tier_to_T1 removed' in o['reason']}
dapre = {o['id'] for o in csv.DictReader(open('/home/claude/work/master_overrides.csv', encoding='utf-8')) if o['reason'].startswith('Phase 3/4') and 'D-086' in o['reason']}
textunver = re.compile(r'\b(unverified|not verified|unconfirmed|not confirmed)\b', re.I)

reg, perrow = [], {}
for m in master:
    oid = m['id']; fid = o2f[oid]; base = imp[fid]
    recs = evidence(oid, fid)
    cls, conf = classify(recs)
    t0ok, admrec, admneg = adm_admissible(recs)
    selftext = cls in 'ABCD' and bool(textunver.search(m['description_en'] + ' ' + m['notes'].split(' | IR4')[0].split(' | Phase 3/4')[0]))
    if selftext and conf != 'Low': conf = 'Low'
    good = [r for r in recs if r['adm'] and r['cls'] in 'ABCDE']
    bad = [r for r in recs if not r['adm']]
    basis = '; '.join(sorted({f"{r['app']}:{r['cls']}/{r['conf']} ({r['src'] if r['kind'] != 'T1V' else 'Tier1'})" for r in good})[:6]) or 'no admissible record'
    excl = '; '.join(sorted({f"{r['app']}: {r['why']}" for r in bad})[:5])
    note = [f'Created in Phase 3 consolidation {DATE} from baseline_master.csv SHA-256 {master_sha[:12]}… (Registry_Source_Manifest.csv)']
    if oid in retier: note.append(f'Re-tiered in Phase 3/4 to {retier[oid]} (Quality_Control_Record.md §5)')
    if oid in odmblock: note.append('Tier no longer raised by the 1DM+ match (merge.py fix, D-082 (1))')
    if oid in dapre: note.append('found_in relabelled "DAP (desktop)" (D-086)')
    if selftext: note.append('Row text itself says part of the claim is unverified/not confirmed: confidence capped Low (IR4-10)')
    feas = m['android_feasibility']
    row = {k: base.get(k, '') for k in COLS}
    row.update({
        'standardized_feature_name': m['feature_en'], 'detailed_description': m['description_en'],
        'functional_category': m['category'], 'subcategory': m['subcategory'],
        'source_app_ids': '; '.join(apps_of(m['found_in'])) or 'none (document or standard)',
        'verification_status': VS[cls], 'evidence_class': cls, 'android_feasibility': feas,
        'implementation_class': fp.get(oid, {}).get('implementation_class', '') or 'NOT ASSIGNED',
        'legal_restrictions': ('Access-control circumvention — never product functionality (D-082 (2); 07_FEASIBILITY/Circumvention_Exclusions.md)' if feas.startswith('restricted') else base.get('legal_restrictions', 'NOT INVESTIGATED')),
        'scope_status': scope_of(oid, feas),
        'priority': (fp.get(oid, {}).get('priority', '') + ' (Phase 8 draft)') if fp.get(oid, {}).get('priority') else '',
        'last_updated': DATE,
    })
    row.update({'our_id': oid, 'tier': m['tier'], 'evidence_confidence': conf, 'evidence_basis': basis,
                'admissible_records': len(good), 'excluded_records': len(bad), 'row_type': 'MASTER', 'phase3_note': ' | '.join(note)})
    reg.append(row)
    best = [x for x in good if x['cls'] == cls]
    dstat = {'E': 'likely', 'F': 'unverified'}.get(cls) or ('likely' if best and all(x.get('likely') or x.get('partial') for x in best) else 'confirmed')
    perrow[oid] = dict(dstat=dstat, recs=recs, cls=cls, conf=conf, t0ok=t0ok, admrec=admrec, admneg=admneg, selftext=selftext, fid=fid)

# ---------- staging rows ----------
def dom_for(cat):
    cat = cat.strip()
    m = re.match(r'([ABC]\d)', cat)
    if m:
        for r in cdm:
            if r['our_category'].startswith(m.group(1)) and r['our_subcategory'] == '*': return r['target_domain'].split('/')[0]
    if cat.startswith('C '): return 'UIX'
    return 'MSC'
CODE = {'ENG', 'PRO', 'BRW', 'MED', 'FIL', 'DOC', 'ARC', 'NET', 'AUT', 'CLD', 'AIX', 'SEC', 'CFG', 'SYN', 'PLG', 'UIX', 'AOS', 'MSC'}
allf = set(imp) | {r['feature_id'] for r in fp.values()} | {r['feature_id'] for r in tr} | {'F-PRO-0183', 'F-UIX-0312', 'F-UIX-0313', 'F-FIL-0089', 'F-CFG-0093'}
nxt = C.Counter()
for f in allf:
    m = re.match(r'F-([A-Z]{3})-(\d{4})$', f)
    if m: nxt[m.group(1)] = max(nxt[m.group(1)], int(m.group(2)))
ev_n = max(int(r['evidence_id'][3:]) for r in tr)
staging, stage_ev = [], []
APPNAME = {'AND-003': 'Download Navi', 'AND-050': 'Xunlei (Android)', 'DSK-004': 'XDM', 'DSK-005': 'Motrix', 'DSK-006': 'Persepolis', 'DSK-007': 'uGet'}
for a in sorted(dossiers):
    txt = open(P + dossiers[a], encoding='utf-8').read().split('\n'); on = False; hdr = None
    for ln, l in enumerate(txt, 1):
        if l.startswith('## Proposed new master rows'): on = True; hdr = None; continue
        if on and l.startswith('## '): break
        if not on or not l.startswith('|'): continue
        c = [x.strip() for x in l.strip('|').split('|')]
        if hdr is None: hdr = c; continue
        if set(''.join(c)) <= set('-: '): continue
        d = dict(zip(hdr, c))
        local = d.get('#', '')
        name = d.get('Proposed feature', '')
        evid = d.get('Evidence', ''); clsfield = d.get('Class', '') or evid
        letters = [x for x in re.findall(r'\b([A-F])\b', clsfield) if x in 'ABCDEF']
        cls = min([x for x in letters if x in 'ABCD'] or ['E' if 'E' in letters else 'F'])
        dom = None
        if 'Domain' in d:
            dom = re.match(r'[A-Z]{3}', d['Domain']).group(0)
            cat = 'STAGING (domain ' + d['Domain'] + ')'
        else:
            cat = d.get('Category', ''); dom = dom_for(cat)
        if cat.startswith('C6') or 'SEC' in d.get('Domain', ''): dom = 'SEC'
        assert dom in CODE, (a, local, dom)
        nxt[dom] += 1; fid = f'F-{dom}-{nxt[dom]:04d}'
        ev_n += 1; ev = f'EV-{ev_n:05d}'
        sid = f'STG-{a}-{local}'
        conf = 'Medium' if cls in 'AC' else 'Low'
        note = d.get('Note', '')
        stage_ev.append({'evidence_id': ev, 'feature_id': fid, 'app_id': a, 'application_name': APPNAME.get(a, a), 'application_version': 'as stated in the dossier header',
                         'platform_os': 'Desktop' if a.startswith('DSK') else 'Android', 'exact_feature_description': name, 'evidence_class': cls + ' (dossier: ' + (clsfield or evid) + ')',
                         'source_id': 'dossier local label (SRC ID not assigned)', 'source_url': '', 'source_type': 'Phase 2 dossier (proposed new master row)', 'access_date': DATE,
                         'doc_section_or_screenshot_ref': f'{dossiers[a]} l.{ln} ({local}): {evid}', 'verification_status': 'Phase 2 dossier draft — not independently verified',
                         'confidence': conf, 'verified_by': '', 'notes_and_limitations': note or 'Proposed by the dossier author; not yet a master row',
                         'correction_2026_11_18': f'Created {DATE} in Phase 3 consolidation for staging row {sid}'})
        row = {k: '' for k in COLS}
        row.update({'feature_id': fid, 'standardized_feature_name': name, 'detailed_description': name + (' — ' + note if note else ''),
                    'functional_category': cat, 'subcategory': 'Proposed new row', 'source_app_ids': a, 'source_platform': 'Desktop' if a.startswith('DSK') else 'Android',
                    'evidence_ids': ev, 'verification_status': VS[cls], 'evidence_class': cls, 'android_feasibility': 'NOT INVESTIGATED', 'implementation_class': 'NOT ASSIGNED',
                    'technical_dependencies': 'NOT INVESTIGATED', 'legal_restrictions': ('Legal / terms flag raised by the dossier (§8, §23)' if 'Legal' in note else 'NOT INVESTIGATED'),
                    'channel_restrictions': 'NOT INVESTIGATED', 'scope_status': 'STAGING — proposed by Phase 2 dossier; not in the master; Phase 4 owner and Board to accept or reject',
                    'security_implications': ('Essential safety consideration (§24) named by the dossier' if dom == 'SEC' or '§24' in cat else 'NOT INVESTIGATED'),
                    'performance_implications': 'NOT INVESTIGATED', 'development_complexity': 'NOT INVESTIGATED', 'priority': '', 'acceptance_criteria': 'NOT INVESTIGATED',
                    'testing_requirements': 'NOT INVESTIGATED', 'related_feature_ids': ', '.join(re.findall(r'[ABC]-\d{4}', note)), 'date_added': DATE, 'last_updated': DATE})
        row.update({'our_id': sid, 'tier': 'UNTIERED (staging)', 'evidence_confidence': conf, 'evidence_basis': f'{a}:{cls}/{conf} ({dossiers[a]} l.{ln})',
                    'admissible_records': 1 if cls in 'ABCDE' else 0, 'excluded_records': 0, 'row_type': 'STAGING',
                    'phase3_note': f'Staging row created {DATE} (Phase 3/4) from the dossier proposal {local}; not in baseline_master.csv; F- ID reserved, retired if rejected'})
        staging.append(row)
# ADJ-001 style proposed-row table (bold heading, 8 columns)
for a in sorted(dossiers):
    txt = open(P + dossiers[a], encoding='utf-8').read().split('\n'); on = False; hdr = None
    for ln, l in enumerate(txt, 1):
        if l.startswith('**Proposed new rows'): on = True; hdr = None; continue
        if on and l.strip() and not l.startswith('|') and hdr is not None: break
        if not on or not l.startswith('|'): continue
        c = [x.strip() for x in l.strip('|').split('|')]
        if hdr is None: hdr = c; continue
        if set(''.join(c)) <= set('-: '): continue
        d = dict(zip(hdr, c)); local = d['Proposed ID']; cls = d['Class'][0]; cat = d['Category']
        dom = dom_for(cat); nxt[dom] += 1; fid = f'F-{dom}-{nxt[dom]:04d}'; ev_n += 1; ev = f'EV-{ev_n:05d}'; sid = f'STG-{a}-{local}'
        conf = 'Medium' if cls in 'AC' else 'Low'
        stage_ev.append({'evidence_id': ev, 'feature_id': fid, 'app_id': a, 'application_name': {'ADJ-001': 'yt-dlp', 'DSK-029': 'qBittorrent', 'DSK-221': 'Cat-Catch'}.get(a, a), 'application_version': 'as stated in the dossier header',
                         'platform_os': 'Desktop', 'exact_feature_description': d['Feature'] + ': ' + d['Description'], 'evidence_class': cls + ' (dossier)', 'source_id': 'dossier local label (SRC ID not assigned)',
                         'source_url': '', 'source_type': 'Phase 2 dossier (proposed new master row)', 'access_date': DATE, 'doc_section_or_screenshot_ref': f'{dossiers[a]} l.{ln} ({local}): {d["Source"]}',
                         'verification_status': 'Phase 2 dossier draft — not independently verified', 'confidence': conf, 'verified_by': '', 'notes_and_limitations': 'Proposed tier ' + d.get('Tier (proposed)', '') + '; feasibility ' + d.get('Android feasibility (proposed)', ''),
                         'correction_2026_11_18': f'Created {DATE} in Phase 3 consolidation for staging row {sid}'})
        row = {k: '' for k in COLS}
        row.update({'feature_id': fid, 'standardized_feature_name': d['Feature'], 'detailed_description': d['Description'], 'functional_category': cat, 'subcategory': 'Proposed new row',
                    'source_app_ids': a, 'source_platform': 'Desktop / CLI', 'evidence_ids': ev, 'verification_status': VS[cls], 'evidence_class': cls,
                    'android_feasibility': d.get('Android feasibility (proposed)', 'NOT INVESTIGATED') + ' (proposed by dossier)', 'implementation_class': 'NOT ASSIGNED', 'technical_dependencies': 'NOT INVESTIGATED',
                    'legal_restrictions': 'NOT INVESTIGATED', 'channel_restrictions': 'NOT INVESTIGATED', 'scope_status': 'STAGING — proposed by Phase 2 dossier; not in the master; Phase 4 owner and Board to accept or reject',
                    'security_implications': 'NOT INVESTIGATED', 'performance_implications': 'NOT INVESTIGATED', 'development_complexity': 'NOT INVESTIGATED', 'acceptance_criteria': 'NOT INVESTIGATED',
                    'testing_requirements': 'NOT INVESTIGATED', 'date_added': DATE, 'last_updated': DATE})
        row.update({'our_id': sid, 'tier': 'UNTIERED (staging; proposed ' + d.get('Tier (proposed)', '') + ')', 'evidence_confidence': conf, 'evidence_basis': f'{a}:{cls}/{conf} ({dossiers[a]} l.{ln})',
                    'admissible_records': 1, 'excluded_records': 0, 'row_type': 'STAGING', 'phase3_note': f'Staging row created {DATE} (Phase 3/4) from the dossier proposal {local}; not in baseline_master.csv; F- ID reserved, retired if rejected'})
        staging.append(row)
# N-051 fold (GIP C-11, IR4-11)
nxt['AOS'] += 1; fid = f'F-AOS-{nxt["AOS"]:04d}'; ev_n += 1; ev = f'EV-{ev_n:05d}'
stage_ev.append({'evidence_id': ev, 'feature_id': fid, 'app_id': 'none (project documentation)', 'application_name': 'F-Droid client (project blog) and Guardian Project article', 'application_version': 'UNKNOWN',
                 'platform_os': 'Android', 'exact_feature_description': 'F-Droid-compatible repository client: signed index verified with a locally kept key, mirrors searched until the package is found, installer hand-off',
                 'evidence_class': 'A (project blog, D-079 (4)); D (Guardian Project article)', 'source_id': 'not registered', 'source_url': 'https://f-droid.org/hr/2019/06/20/two-new-ways-to-get-apps-nearby-without-internet.html ; https://guardianproject.info/2020/12/07/distribution-in-depth-mirrors-as-a-source-of-resiliency/',
                 'source_type': 'Prior-art search record (Phase 6)', 'access_date': DATE, 'doc_section_or_screenshot_ref': '06_INNOVATION/Prior_Art_Searches.md W-34 and l.370 (N-051)', 'verification_status': 'Phase 6 prior-art reading — not independently verified',
                 'confidence': 'Medium', 'verified_by': '', 'notes_and_limitations': 'Row promised by GIP C-11 (N-051 folded); did not exist (IR4-11)', 'correction_2026_11_18': f'Created {DATE} in Phase 3 consolidation for staging row STG-N-051'})
row = {k: '' for k in COLS}
row.update({'feature_id': fid, 'standardized_feature_name': 'F-Droid-compatible repository client', 'detailed_description': 'Browse F-Droid-compatible repositories; verify the signed index with a locally kept key; search mirrors; hand the package to the system installer (N-051 folded into the baseline by GIP C-11)',
            'functional_category': 'C8 Platform integration and accessibility', 'subcategory': 'Proposed new row (from N-051)', 'source_app_ids': 'none (F-Droid client, outside download managers)', 'source_platform': 'Android',
            'evidence_ids': ev, 'verification_status': VS['A'], 'evidence_class': 'A', 'android_feasibility': 'NOT INVESTIGATED', 'implementation_class': 'NOT ASSIGNED', 'technical_dependencies': 'NOT INVESTIGATED',
            'legal_restrictions': 'NOT INVESTIGATED', 'channel_restrictions': 'NOT INVESTIGATED (installing third-party packages may meet store policy limits; not researched)', 'scope_status': 'STAGING — folded innovation N-051 (GIP C-11); not in the master; Board to accept',
            'security_implications': 'Essential safety consideration (§24): file integrity (index signature). Malware judgement DEFERRED (D-083 (1))', 'performance_implications': 'NOT INVESTIGATED', 'development_complexity': 'NOT INVESTIGATED',
            'acceptance_criteria': 'NOT INVESTIGATED', 'testing_requirements': 'NOT INVESTIGATED', 'related_feature_ids': 'A-0216, C-0398, N-051', 'date_added': DATE, 'last_updated': DATE})
row.update({'our_id': 'STG-N-051', 'tier': 'UNTIERED (staging; prior art outside download managers)', 'evidence_confidence': 'Medium', 'evidence_basis': 'F-Droid project blog:A/Medium (Prior_Art_Searches.md W-34)',
            'admissible_records': 1, 'excluded_records': 0, 'row_type': 'STAGING', 'phase3_note': f'Staging row created {DATE} to close IR4-11 (N-051 folded into a row that did not exist); F- ID reserved'})
staging.append(row)

def stage(sid, name, desc, cat, dom, app, cls, conf, ref, url, note, related, scope, appname, platform, evcls):
    global ev_n
    nxt[dom] += 1; fid = f'F-{dom}-{nxt[dom]:04d}'; ev_n += 1; ev = f'EV-{ev_n:05d}'
    stage_ev.append({'evidence_id': ev, 'feature_id': fid, 'app_id': app, 'application_name': appname, 'application_version': 'UNKNOWN (as in the cited source)',
                     'platform_os': platform, 'exact_feature_description': desc, 'evidence_class': evcls, 'source_id': 'not registered', 'source_url': url,
                     'source_type': 'Red Team record' if sid.startswith('STG-RTF') else 'Parent master row evidence (split)', 'access_date': DATE, 'doc_section_or_screenshot_ref': ref,
                     'verification_status': 'Not independently verified', 'confidence': conf, 'verified_by': '', 'notes_and_limitations': note, 'correction_2026_11_18': f'Created {DATE} in Phase 3 consolidation for staging row {sid}'})
    row = {k: '' for k in COLS}
    row.update({'feature_id': fid, 'standardized_feature_name': name, 'detailed_description': desc, 'functional_category': cat, 'subcategory': 'Proposed new row' if sid.startswith('STG-RTF') else 'Split from bundled row',
                'source_app_ids': app, 'source_platform': platform, 'evidence_ids': ev, 'verification_status': VS[cls], 'evidence_class': cls, 'android_feasibility': 'NOT INVESTIGATED',
                'implementation_class': 'NOT ASSIGNED', 'technical_dependencies': 'NOT INVESTIGATED', 'legal_restrictions': 'NOT INVESTIGATED', 'channel_restrictions': 'NOT INVESTIGATED', 'scope_status': scope,
                'security_implications': 'NOT INVESTIGATED', 'performance_implications': 'NOT INVESTIGATED', 'development_complexity': 'NOT INVESTIGATED', 'acceptance_criteria': 'NOT INVESTIGATED',
                'testing_requirements': 'NOT INVESTIGATED', 'related_feature_ids': related, 'date_added': DATE, 'last_updated': DATE})
    row.update({'our_id': sid, 'tier': 'UNTIERED (staging)', 'evidence_confidence': conf, 'evidence_basis': f'{app}:{cls}/{conf} ({ref[:90]})', 'admissible_records': 1 if cls in 'ABCDE' else 0,
                'excluded_records': 0, 'row_type': 'STAGING', 'phase3_note': f'Staging row created {DATE} (Phase 3/4): {note[:200]}'})
    staging.append(row)
# RT-OBJ-016: RTF-0001…0004
rtf = {r['id']: r for r in rd(P + '05_RED_TEAM/Red_Team_Missing_Features.csv')}
RTFC = {'RTF-0001': ('A', 'Medium', 'qBittorrent project wiki WebUI API (project documentation, D-079 (4))'), 'RTF-0002': ('D', 'Low', 'qbittorrent-api documentation (third-party client library)'),
        'RTF-0003': ('D', 'Low', 'qbittorrent-api documentation (third-party client library)'), 'RTF-0004': ('A', 'Medium', 'Android developer reference (platform documentation)')}
for k, (cls, conf, why) in RTFC.items():
    r = rtf[k]; url = '; '.join(re.findall(r'https?://[^\s;)]+', r['notes']))
    dom = 'PRO' if r['category'].startswith('A4') else 'NET'
    app = 'qBittorrent (TEC/BRW ID per registry)' if 'qBittorrent' in r['found_in'] else 'none (Android platform)'
    stage('STG-' + k, r['feature_en'], r['description_en'], r['category'], dom, app, cls, conf, f'05_RED_TEAM/Red_Team_Missing_Features.csv {k}; {why}', url,
          f'Red Team gap {k} (RT-OBJ-016); proposed tier {r["tier"]}; read by the Red Team, not tested; {r["notes"][:150]}', '', 'STAGING — Red Team gap (RT-OBJ-016); not in the master; Board to accept',
          r['found_in'], 'Desktop / Web API' if dom == 'PRO' else 'Android', cls + ' — ' + why)
# RT-OBJ-017 and RT-OBJ-010: splits of bundled rows (children inherit the parent's evidence)
SPL = {'A-0174': [('Mail protocols (IMAP/S, POP3/S, SMTP/S) as download sources', 'PRO'), ('Directory protocol (LDAP/S) queries as download source', 'PRO'), ('MQTT/S topic retrieval', 'PRO'),
                  ('RTSP stream retrieval through libcurl', 'MED'), ('TFTP download', 'PRO'), ('WebSocket (WS/WSS) transfer', 'PRO'), ('Legacy text protocols (DICT, GOPHER/S, TELNET)', 'PRO'), ('FILE: URL handling', 'PRO')],
       'A-0405': [('Media transcoding of downloaded torrent content (BiglyBT)', 'MED'), ('DLNA browsing and sending to devices (BiglyBT)', 'MED')],
       'A-0184': [('Metalink PGP signature verification', 'PRO'), ('Metalink P2P links (torrent, ed2k, magnet) beside mirrors', 'PRO')],
       'B-0675': [('pyLoad addon framework', 'PLG'), ('Deluge plugin framework (AutoAdd, Blocklist, Execute, Extractor, Label, Notifications, Scheduler, Stats, Toggle, WebUi)', 'PLG'), ('BiglyBT plugin framework', 'PLG')],
       'A-0434': [('Premiumize: cloud transfers (create from URI or file, list, retry, delete, folders, zip)', 'CLD', 'STAGING — split part; class (c): legal review by counsel before scheduling (Circumvention_Exclusions.md l.78, l.183)'),
                  ('Premiumize: direct download of hoster links (directdl)', 'CLD', 'EXCLUDED — class (a) unlocking (D-082 (2)); recorded, never product functionality')],
       'A-0436': [('TorBox: torrent and Usenet downloads (requestdl, async create, queued over-limit items, RSS)', 'CLD', 'STAGING — split part; class (c): legal review by counsel before scheduling (Circumvention_Exclusions.md l.80, l.183)'),
                  ('TorBox: web downloads of hoster links', 'CLD', 'EXCLUDED — class (a) unlocking (D-082 (2)); recorded, never product functionality')]}
for parent, kids in SPL.items():
    pm = mby[parent]; pr = perrow[parent]
    for n, kid in enumerate(kids, 1):
        name, dom = kid[0], kid[1]
        scope = kid[2] if len(kid) > 2 else 'STAGING — split of bundled row (RT-OBJ-017); parent stays until the Board accepts the split'
        stage(f'STG-SPLIT-{parent}-{n}', name, name + ' — split from ' + parent + ' "' + pm['feature_en'] + '": ' + pm['description_en'][:200], pm['category'], dom,
              imp[o2f[parent]]['source_app_ids'] or 'none', pr['cls'], pr['conf'], f'parent {parent} ({o2f[parent]}) evidence: {imp[o2f[parent]]["evidence_ids"]}', '',
              f'Split of {parent} (RT-OBJ-017' + (', RT-OBJ-010' if parent in ('A-0434', 'A-0436') else '') + '); evidence inherited from the parent, which covers the whole bundle', parent, scope,
              pm['found_in'], 'as parent', pr['cls'] + ' (inherited from parent ' + parent + ')')
UMB = set(SPL)
for r in reg:
    if r['our_id'] in UMB: r['phase3_note'] += ' | Bundled row: split proposed into STG-SPLIT-' + r['our_id'] + '-n (RT-OBJ-017); umbrella header once accepted'
    if r['our_id'] == 'R-0021': r['phase3_note'] += ' | Overlaps A-0174 (same curl protocol list plus FTP/HTTP/SCP/SFTP, which have own rows): alias of A-0174 proposed (RT-OBJ-017)'
    if r['our_id'] == 'A-0001': r['phase3_note'] += ' | RT-OBJ-017: description mixes part counts of 12 apps (parity target); proposed rewording: feature = segmented download; part counts move to notes'

ALL = reg + staging
assert len({r['feature_id'] for r in ALL}) == len(ALL)
wr(P + 'PROJECT_CONTROL/FEATURE_REGISTRY.csv', COLS + EXTRA, ALL)

# ---------- traceability (live) ----------
TCOLS = list(tr[0].keys()) + ['phase3_admissibility', 'phase3_note']
used = {}
for oid, pr in perrow.items():
    for r in pr['recs']:
        if r['kind'] == 'EV': used[r['ev']] = r
trows = []
for r in tr:
    x = dict(r); u = used.get(r['evidence_id'])
    if u is None:
        x['phase3_admissibility'] = 'UNREFERENCED (feature row retired or link changed by merge review 2); kept, never deleted'
    elif u['adm']:
        x['phase3_admissibility'] = 'ADMISSIBLE — counts as class ' + u['cls'] + ' / ' + u['conf']
    else:
        x['phase3_admissibility'] = 'NOT COUNTED — ' + u['why']
    if 'repackaged' in r['evidence_class']:
        x['verification_status'] = 'INADMISSIBLE (D-082) — pointer only; ' + r['verification_status']
    x['phase3_note'] = f'Phase 3 consolidation {DATE}: record carried from IMPORT_PRE_PHASE1 Feature_Traceability_import.csv; admissibility set by the rules in Quality_Control_Record.md §2'
    trows.append(x)
for e in stage_ev:
    e = dict(e); e['phase3_admissibility'] = 'ADMISSIBLE (staging row) — class ' + letter(e['evidence_class']); e['phase3_note'] = f'Phase 3 consolidation {DATE}: new record for a staging row'
    trows.append(e)
wr(DB + 'Feature_Traceability.csv', TCOLS, trows)

# ---------- feature matrix ----------
MCOLS = open(DB + 'Feature_Matrix.csv', encoding='utf-8-sig').readline().strip().split(',')
if 'phase3_note' in MCOLS: MCOLS = MCOLS[:MCOLS.index('phase3_note')]
APPCOLS = MCOLS[9:]
mrows = []
for r in ALL:
    oid = r['our_id']; pr = perrow.get(oid)
    named = set(x.strip() for x in r['source_app_ids'].split(';'))
    out = {'feature_id': r['feature_id'], 'feature_name': r['standardized_feature_name'], 'category': r['functional_category'], 'subcategory': r['subcategory']}
    appsn = [a for a in named if re.match(r'(AND|DSK|BRW)-', a)]
    out['industry_standard'] = 'yes' if len(appsn) >= 3 else 'no'
    out['desktop_only'] = 'yes' if r['tier'] == 'T2' else 'no'
    out['android_only'] = 'yes' if appsn and all(a.startswith('AND') for a in appsn) else 'no'
    out['requires_infrastructure'] = 'yes' if r['implementation_class'] in ('Requires backend infrastructure', 'Requires third-party service') else 'no'
    out['infeasible'] = 'yes' if r['android_feasibility'].startswith('restricted') or r['implementation_class'] == 'Restricted or infeasible' else 'no'
    for a in APPCOLS:
        cell = ''
        if pr:
            rs = [x for x in pr['recs'] if x['app'] == a]
            g = [x for x in rs if x['adm']]
            if g: cell = min(x['cls'] for x in g) + ('?' if all(x.get('likely') or x.get('partial') for x in g if x['cls'] == min(y['cls'] for y in g)) else '')
            elif any(x.get('negative') for x in rs): cell = [x for x in rs if x.get('negative')][0]['negative']
            elif any('INADMISSIBLE' in x['why'] for x in rs): cell = 'INADMISSIBLE'
            elif rs: cell = 'NOT CONFIRMED'
            elif a in named: cell = 'named'
        elif a in named: cell = r['evidence_class']
        out[a] = cell
    out['phase3_note'] = ('STAGING row' if r['row_type'] == 'STAGING' else 'Phase 3 matrix') + f' {DATE}: cell = best admissible class for that app (? = likely or partial only); named = app cited in found_in without its own record; INADMISSIBLE/NOT FOUND/CONTRADICTED/NOT CONFIRMED as recorded'
    mrows.append(out)
wr(DB + 'Feature_Matrix.csv', MCOLS + ['phase3_note'], mrows)

# ---------- unverified findings (CSV) ----------
U = []
for r in ALL:
    if r['evidence_class'] in 'EF':
        U.append({'item_type': 'FEATURE CLASS ' + r['evidence_class'] + (' (STAGING)' if r['row_type'] == 'STAGING' else ''), 'our_id': r['our_id'], 'feature_id': r['feature_id'], 'app_id': '', 'tier': r['tier'],
                  'finding': r['standardized_feature_name'] + ' — ' + (perrow[r['our_id']]['recs'] and '; '.join(sorted({x['why'] for x in perrow[r['our_id']]['recs'] if not x['adm']}))[:250] if r['our_id'] in perrow else 'staging'),
                  'source': r['evidence_basis'][:200], 'required_action': 'Genuine-app check (DT-002 or genuine APK) for 1DM+ rows; otherwise primary source or DT-001 device check'})
for n in NOTCONF:
    fid = o2f.get(n['our_id'], '')
    U.append({'item_type': 'DOSSIER CITATION ' + n['verdict'] + ' (D-087)', 'our_id': n['our_id'], 'feature_id': fid, 'app_id': n['app_id'], 'tier': mby.get(n['our_id'], {}).get('tier', ''),
              'finding': n['application'] + ': ' + n['finding'], 'source': n['dossier_line'], 'required_action': 'Kept in the master (not deleted, D-087); correct found_in or re-check the source'})
for oid, pr in perrow.items():
    for x in pr['recs']:
        if x.get('negative'):
            U.append({'item_type': 'TIER1 ' + x['negative'], 'our_id': oid, 'feature_id': pr['fid'], 'app_id': x['app'], 'tier': mby[oid]['tier'], 'finding': mby[oid]['feature_en'] + ' — ' + x['why'],
                      'source': 'Tier1_Evidence_Verification.csv', 'required_action': 'Product claim not counted; re-check or remove the product from found_in'})
    if pr['selftext']:
        U.append({'item_type': 'SELF-DECLARED PARTLY UNVERIFIED (IR4-10)', 'our_id': oid, 'feature_id': pr['fid'], 'app_id': '', 'tier': mby[oid]['tier'],
                  'finding': mby[oid]['feature_en'] + ' — row text: ' + (textunver.search(mby[oid]['description_en'] + ' ' + mby[oid]['notes']).group(0)), 'source': 'baseline_master.csv description/notes',
                  'required_action': 'Split the verified and unverified parts or re-check; confidence capped Low'})
UCOLS = ['item_type', 'our_id', 'feature_id', 'app_id', 'tier', 'finding', 'source', 'required_action', 'phase4_note']
for u in U: u['phase4_note'] = f'Phase 4 unverified-findings list {DATE}'
wr(DB + 'Unverified_Findings.csv', UCOLS, U)

# ---------- duplicate / merge record ----------
D = []
for m in master:
    for i in re.findall(r'merged duplicate ([ABC]-\d{4})', m['notes']):
        D.append({'record_type': 'DEDUPE (merge.py cross-file pair)', 'kept_id': m['id'], 'other_id': i, 'basis': 'research/baseline_audit.md §8 cross-file duplicate table; union-find group; survivor by tier, description length, PREF set, lowest ID', 'status': 'MERGED (other row dropped from the master; found_in, adm_evidence, notes carried over)'})
for oid, f in fp.items():
    s = f['scope_status']
    mm = re.match(r'MERGED INTO ([ABC]-\d{4})', s)
    if mm: D.append({'record_type': 'ALIAS (RT-OBJ-004)', 'kept_id': mm.group(1), 'other_id': oid, 'basis': s, 'status': 'ALIAS — row kept, never deleted'})
    mm = re.match(r'RETIRED — merged into (.*) by the 18:34 merge review', s)
    if mm: D.append({'record_type': 'RETIRED (merge review 2)', 'kept_id': mm.group(1), 'other_id': oid, 'basis': s, 'status': 'RETIRED — ID not reused'})
R = '/home/claude/research/'
for app, mf, idc in [('ADM', 'adm_merge_map.csv', 'adm_id'), ('FDM', 'fdm_merge_map.csv', 'fdm_id'), ('1DM+', 'onedm_merge_map.csv', 'odm_id'), ('Turbo DM', 'turbodm_merge_map.csv', 'tdm_id'), ('Flud/tTorrent', 'torrent_apps_merge_map.csv', 'app_id')]:
    for x in rd(R + mf):
        if x['decision'].strip().upper().startswith('DUP'):
            D.append({'record_type': f'APK MERGE MAP DUP ({app})', 'kept_id': x['baseline_ids'], 'other_id': x[idc], 'basis': f'research/{mf}: ' + x.get('reason', '')[:150], 'status': 'NOT ADDED (duplicate of a delta row)'})
names = C.defaultdict(list)
for m in master: names[re.sub(r'\W+', ' ', m['feature_en'].lower()).strip()].append(m['id'])
ALIAS = {'ODM-1092': 'ODM-0757', 'ODM-1139': 'B-0173', 'ODM-0916': 'ODM-0808', 'ODM-1142': 'ODM-0578', 'ODM-1059': 'ODM-0549', 'ODM-1089': 'ODM-0743', 'ODM-1171': 'ODM-0304',
         'ODM-1261': 'ODM-0592', 'ODM-1141': 'ODM-0577', 'ODM-1056': 'ODM-0562', 'ODM-0460': 'C-0050', 'ODM-0502': 'C-0050', 'ODM-0525': 'C-0084', 'ODM-0350': 'ODM-0349'}
def screen(i):
    d = mby[i]['description_en']; return (d.split(' (')[0] if ' (' in d[:80] else d[:60]).strip()
ngroups = 0
for n, ids in sorted(names.items()):
    if len(ids) < 2: continue
    ngroups += 1
    for i in ids:
        if i in ALIAS:
            k = ALIAS[i]
            st = ('ALIAS PROPOSED — identical label and description; distinction not recorded in the APK reading; reviewer to merge or record it' if i == 'ODM-0350'
                  else 'ALIAS PROPOSED — same function: menu entry point and its own screen/setting (or the 1DM+ copy of an existing row); not merged in the master (1DM+ rows are held pointers, D-082)')
            D.append({'record_type': 'SAME-NAME GROUP (RT-OBJ-004, IR4-10)', 'kept_id': k, 'other_id': i, 'basis': f'name "{n}": {screen(k)} / {screen(i)}', 'status': st})
        elif i != ids[0]:
            D.append({'record_type': 'SAME-NAME GROUP (RT-OBJ-004, IR4-10)', 'kept_id': ids[0], 'other_id': i, 'basis': f'name "{n}": "{screen(ids[0])}" vs "{screen(i)}" [{mby[ids[0]]["subcategory"]} vs {mby[i]["subcategory"]}]',
                      'status': 'DISTINCT — same action label on a different screen or object (Research_Standards §1 rule 8); kept as separate rows'})
ovl = {'B-0579': 'C-0082; C-0306', 'C-0062': 'C-0123; C-0081', 'C-0142': 'C-0136; C-0139', 'C-0206': 'C-0212; C-0207'}
for k, v in ovl.items():
    D.append({'record_type': 'OVERLAP FOUND IN PHASE 3 (leftover re-tier)', 'kept_id': v, 'other_id': k, 'basis': 'adm_merge_review2.csv verdict WRONG; the ADM part of the row is covered by the kept rows', 'status': 'OPEN — Phase 4 owner proposes alias or narrower wording; not merged'})
for r in staging:
    rel = r['related_feature_ids']
    if rel: D.append({'record_type': 'STAGING OVERLAP CHECK', 'kept_id': rel, 'other_id': r['our_id'], 'basis': 'dossier note names a near row', 'status': 'OPEN — check before acceptance'})
# dossier proposals that change existing rows (not applied; Board / Phase 4 owner)
for a, path in sorted(dossiers.items()):
    for ln, l in enumerate(open(P + path, encoding='utf-8').read().split('\n'), 1):
        if l.startswith('Additions to `found_in`') or l.startswith('**Existing master rows') or ('found_in` of existing rows' in l):
            for i in dict.fromkeys(re.findall(r'\b[ABCX]-\d{4}\b', l)):
                D.append({'record_type': 'FOUND_IN ADDITION PROPOSAL (dossier)', 'kept_id': i, 'other_id': a, 'basis': f'{path} l.{ln}', 'status': 'NOT APPLIED — awaiting a ruling that a dossier reading may add a product to an existing row'})
        if 'should be **widened**' in l:
            for i in dict.fromkeys(re.findall(r'\b[ABCX]-\d{4}\b', l)):
                D.append({'record_type': 'WIDENING PROPOSAL (dossier)', 'kept_id': i, 'other_id': a, 'basis': f'{path} l.{ln}: ' + l.split(i, 1)[1][:120], 'status': 'NOT APPLIED — Phase 4 owner / Board'})
DCOLS = ['record_type', 'kept_id', 'other_id', 'basis', 'status', 'phase3_note']
for d in D: d['phase3_note'] = f'Phase 3 duplicate/merge record {DATE}'
wr(DB + 'Duplicate_Merge_Record.csv', DCOLS, D)

# ---------- draft baseline ----------
B = []
LAYER = {'T0': 'FLOOR (in ADM)', 'T1': 'ANDROID COMPETITIVE', 'T2': 'DESKTOP-DERIVED (desktop only today)', 'T3': 'SPECIALISED TOOLS', 'T4': 'OUTSIDE DOWNLOAD MANAGERS'}
for r in reg:
    oid = r['our_id']; pr = perrow[oid]
    aud = sorted({x['app'] for x in pr['recs'] if x['adm'] and x['cls'] in 'ABCD' and x['app'] in AUDITED})
    reason = []
    if r['evidence_class'] not in 'ABCD': reason.append('class ' + r['evidence_class'])
    if not aud: reason.append('no A–D record from an audited application')
    if not r['scope_status'].startswith('IN SCOPE') or 'HELD' in r['scope_status']: reason.append(r['scope_status'][:60])
    if r['tier'] == 'T0' and not pr['t0ok']: reason.append('T0 without admissible ADM evidence')
    inb = not reason
    B.append({'feature_id': r['feature_id'], 'our_id': oid, 'feature_name': r['standardized_feature_name'], 'category': r['functional_category'], 'tier': r['tier'],
              'baseline_layer': LAYER.get(r['tier'], ''), 'evidence_class': r['evidence_class'], 'confidence': r['evidence_confidence'], 'audited_sources': '; '.join(aud),
              'android_feasibility': r['android_feasibility'], 'implementation_class': r['implementation_class'], 'platform_split': 'desktop-only' if r['tier'] == 'T2' else ('Android' if r['tier'] in ('T0', 'T1') else 'other'),
              'in_draft_baseline': 'YES' if inb else 'NO', 'reason_if_not': '; '.join(reason), 'phase8_priority': fp.get(oid, {}).get('priority', ''), 'phase4_note': f'Draft Phase 4 baseline {DATE}; awaiting Board approval after Phase 5'})
wr(DB + 'Minimum_Baseline.csv', list(B[0].keys()), B)

# ---------- stats for the documents ----------
S = {'master_sha': master_sha, 'master_rows': len(master), 'staging_rows': len(staging), 'registry_rows': len(ALL), 'trace_rows': len(trows), 'matrix_rows': len(mrows),
     'unverified_rows': len(U), 'dup_rows': len(D), 'audited': AUDITED, 'doc_only': DOC_ONLY, 'dossiers': dossiers,
     'class_master': C.Counter(r['evidence_class'] for r in reg), 'class_all': C.Counter(r['evidence_class'] for r in ALL), 'class_staging': C.Counter(r['evidence_class'] for r in staging),
     'conf_master': C.Counter((r['evidence_class'], r['evidence_confidence']) for r in reg),
     'tier': C.Counter(r['tier'] for r in reg), 'tier_class': C.Counter((r['tier'], r['evidence_class']) for r in reg),
     't0_fail': [o for o, p in perrow.items() if mby[o]['tier'] == 'T0' and not p['t0ok']],
     't0_fail_detail': {o: [x['why'] for x in p['recs'] if x['app'] == 'AND-001'] for o, p in perrow.items() if mby[o]['tier'] == 'T0' and not p['t0ok']},
     'selftext': sum(p['selftext'] for p in perrow.values()),
     'baseline_yes': sum(b['in_draft_baseline'] == 'YES' for b in B), 'baseline_layer': C.Counter(b['baseline_layer'] for b in B if b['in_draft_baseline'] == 'YES'),
     'baseline_no_reason': C.Counter(b['reason_if_not'].split(';')[0] for b in B if b['in_draft_baseline'] == 'NO'),
     'baseline_class': C.Counter(b['evidence_class'] for b in B if b['in_draft_baseline'] == 'YES'),
     'scope': C.Counter(r['scope_status'][:70] for r in reg), 'dup_types': C.Counter(d['record_type'] for d in D), 'dup_status': C.Counter((d['record_type'], d['status'][:20]) for d in D), 'ngroups': ngroups, 'unv_types': C.Counter(u['item_type'] for u in U),
     'staging': [(r['our_id'], r['feature_id'], r['standardized_feature_name'], r['evidence_class'], r['functional_category']) for r in staging],
     'cat': C.Counter(r['functional_category'] for r in reg), 'cat_tier': C.Counter((r['functional_category'], r['tier']) for r in reg), 'cat_class': C.Counter((r['functional_category'], r['evidence_class']) for r in reg),
     'dom': C.Counter(r['feature_id'][2:5] for r in ALL), 'notconf': C.Counter(n['app_id'] for n in NOTCONF), 'notconf_n': len(NOTCONF),
     'excluded_recs': C.Counter(x['why'].split(' (')[0][:50] for p in perrow.values() for x in p['recs'] if not x['adm']),
     'derived': {o: p['dstat'] for o, p in perrow.items()},
     'records_used': C.Counter((x['kind'], x['adm']) for p in perrow.values() for x in p['recs'])}
import pickle; pickle.dump(S, open('/home/claude/work/p34/stats.pkl', 'wb'))
print({k: v for k, v in S.items() if k in ('registry_rows', 'staging_rows', 'class_master', 'class_all', 'tier', 'baseline_yes', 'selftext', 'trace_rows', 'unverified_rows', 'dup_rows')})
print('T0 fail', len(S['t0_fail']), S['t0_fail'][:40])
