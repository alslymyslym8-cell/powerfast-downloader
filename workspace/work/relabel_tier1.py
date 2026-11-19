import csv, re, sys, collections

PATH = sys.argv[1]
RES = '/home/claude/research/'

with open(PATH, newline='', encoding='utf-8') as f:
    raw = f.read()
bom = raw.startswith('﻿')
rows = list(csv.DictReader(raw.lstrip('﻿').splitlines(True)))
fields = list(rows[0].keys())

# merge review 2 links removed (FDM) and ADM review 2 verdicts
def removed_links(path, key):
    out = collections.defaultdict(set)
    for x in csv.DictReader(open(path, newline='', encoding='utf-8')):
        old = {i.strip() for i in x['old_baseline_ids'].split(';') if i.strip()}
        new = {i.strip() for i in x['new_baseline_ids'].split(';') if i.strip()}
        for b in old - new:
            out[(x[key], b)].add(x['verdict'])
    return out
fdm_rm = removed_links(RES + 'fdm_merge_review2.csv', 'fdm_id')
adm_rm = removed_links(RES + 'adm_merge_review2.csv', 'adm_id')

A_KEYS = ('Official help', 'Official FAQ', 'Official developer FAQ', 'Official developer changelog',
          'Official version history', 'Official API documentation', 'Official support knowledgebase',
          'release notes')
E_KEYS = ('Official store listing', 'Official features page', 'Official vendor features page',
          'Official developer website', 'app description', 'Official MyJDownloader client list')
C_KEYS = ('Source code', 'Third-party integrator source code')
D_KEYS = ('Static APK reading', 'Wikipedia', 'Third-party')
ORDER = 'ABCDEF'

def comp_class(p):
    if any(k in p for k in C_KEYS):
        return 'C'
    if 'Wikipedia' in p or 'Third-party' in p:
        return 'D'
    if any(k in p for k in A_KEYS):
        return 'A'
    if any(k in p for k in E_KEYS):
        return 'E'
    if any(k in p for k in D_KEYS):
        return 'D'
    return None

CONF = {'High': 3, 'Medium': 2, 'Low': 1}
def cap(c, top):
    return c if CONF.get(c, 0) <= CONF[top] else top

counts = collections.Counter()
for x in rows:
    prod = x['product']
    old_cls, old_conf = x['evidence_class'], x['confidence']
    new_cls, new_conf, why = old_cls, old_conf, []
    if old_cls.startswith('D (static'):
        if 'AND-002' in prod:
            new_cls = 'D (static APK reading; repackaged source)'
            new_conf = 'Low'
            why.append('D-079(5): 1DM+ evidence from a third-party repackaged copy: class D, confidence Low, flagged repackaged source; counts toward no verified or T0/T1 status and schedules no release item until confirmed on the genuine app (DT-002 or a genuine APK). Verification result kept as a reading result only')
        elif x['verification_result'] == 'LIKELY':
            new_conf = 'Low'
            why.append('D-079(2): APK item inferred from symbols/code strings: class D, confidence Low; cannot by itself establish T0 or confirmed status')
        else:
            new_conf = cap(old_conf, 'Medium')
            why.append('D-079(1): static reading of a closed-source binary is class D, confidence Medium (capped, not raised)')
    elif old_cls == 'A' and x['source_type']:
        comps = [comp_class(p) for p in x['source_type'].split(' ; ')]
        comps = [c for c in comps if c]
        if comps:
            best = min(comps, key=ORDER.index)
            if best != old_cls:
                new_cls = best
                if best == 'E':
                    why.append('D-079(4): store listings and marketing pages (store listing, features page, developer website, app description) are class E; no manual, help page or changelog among the sources')
                elif best == 'A':
                    why.append('D-079(4): vendor manual, help page or changelog among the sources: class A')
                elif best == 'D':
                    why.append('D-079(4): marketing/store page is class E; best remaining source is third-party or static reading: class D')
                elif best == 'C':
                    why.append('D-079(1): readable source code is class C')
        # 1DM rows partly resting on the repackaged APK
        if 'AND-002' in prod and 'repackaged' in x['source_type'] and new_cls not in ('A', 'C'):
            new_conf = 'Low'
            why.append('D-079(5): repackaged source')
    if 'AND-002' in prod and 'repackaged' in x['source_type'] and 'repackaged source' not in new_cls and new_cls.startswith('A'):
        rmnote_flag = ('D-079(5): the vendor source carries the class; the repackaged-APK part is flagged repackaged source and counts toward nothing until DT-002')
    else:
        rmnote_flag = None
    # merge review 2 link removals (note only; result kept)
    ids = re.findall(r'\b(FDM-\d{4}|ADM-\d{4})\b', x['location_in_source'] + ' ' + x['source_url'])
    rm = []
    for i in set(ids):
        tab = fdm_rm if i.startswith('FDM') else adm_rm
        if (i, x['our_id']) in tab:
            rm.append(f"{i} ({'/'.join(sorted(tab[(i, x['our_id'])]))})")
    rmnote = None
    if rm:
        src = 'fdm_merge_review2.csv' if rm[0].startswith('FDM') else 'adm_merge_review2.csv'
        rmnote = ('Merge review 2 (' + src + ', 18:26-18:33) removed the link ' + ', '.join(sorted(rm)) + ' to this row; the result was not re-verified here and needs a re-check')
        counts['review2_flag'] += 1
    changed = (new_cls != old_cls) or (new_conf != old_conf)
    if rmnote_flag:
        rmnote = (rmnote + ' | ' if rmnote else '') + rmnote_flag
        counts['1DM_mixed_flag'] += 1
    if changed or rmnote:
        note = 'Correction 2026-11-18 (Phase 2 correction round): '
        parts = []
        if changed:
            parts.append(f'D-079 relabel: was {old_cls}/{old_conf}, now {new_cls}/{new_conf}. ' + ' | '.join(why))
        if rmnote:
            parts.append(rmnote)
        note += ' | '.join(parts) + '.'
        x['correction_2026_11_18'] = (x['correction_2026_11_18'] + ' || ' if x['correction_2026_11_18'] else '') + note
    if changed:
        counts[(prod, 'class' if new_cls != old_cls else 'conf-only')] += 1
        counts['total'] += 1
        if new_cls != old_cls:
            counts['class_changed'] += 1
        if new_conf != old_conf:
            counts['conf_changed'] += 1
    x['evidence_class'], x['confidence'] = new_cls, new_conf

with open(PATH, 'w', newline='', encoding='utf-8') as f:
    if bom:
        f.write('﻿')
    w = csv.DictWriter(f, fieldnames=fields)
    w.writeheader()
    w.writerows(rows)
for k, v in sorted(counts.items(), key=str):
    print(v, k)
