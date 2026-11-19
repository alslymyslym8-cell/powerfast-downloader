import csv, re, collections
tc = {t['test_case_id']: t for t in csv.DictReader(open('TC_new.csv', encoding='utf-8'))}
tcb = {t['test_case_id']: t for t in csv.DictReader(open('TC_before.csv', encoding='utf-8'))}
frs_of = {k: re.findall(r'FR-\d+', t['related_feature_ids']) for k, t in tc.items()}
cites = collections.defaultdict(list)
for k, t in tc.items():
    if t['status'] != 'RETIRED':
        for f in frs_of[k]:
            cites[f].append(k)
lines = open('FR_new.md', encoding='utf-8').read().split('\n')
cur = None
changed = 0
for i, l in enumerate(lines):
    mm = re.match(r'#### (FR-\d+)', l)
    if mm:
        cur = mm.group(1); continue
    if cur and l.startswith('- **Test reference:**'):
        refs = re.findall(r'TC-\d{5}', l)
        keep = [r for r in refs if r in tc and tc[r]['status'] != 'RETIRED' and cur in frs_of[r]]
        newly = [r for r in cites.get(cur, []) if r not in refs and (r not in tcb or frs_of[r] != re.findall(r'FR-\d+', tcb[r]['related_feature_ids']))]
        final = keep + newly
        if final == refs:
            continue
        gone = [r for r in refs if r not in keep]
        tail = ''
        mt = re.search(r' \(`Test_Case_Inventory_staging\.csv`.*$', l)
        tail = mt.group(0) if mt else ' (`Test_Case_Inventory_staging.csv`)'
        note = []
        if gone: note.append('dropped ' + ', '.join(gone) + ' (retired or moved)')
        if newly: note.append('added ' + ', '.join(newly))
        if final:
            lines[i] = '- **Test reference:** ' + ', '.join(final) + tail + ' Correction round 3 (2026-11-18): ' + '; '.join(note) + '.'
        else:
            lines[i] = '- **Test reference:** No active test case (correction round 3: ' + '; '.join(note) + ').'
        changed += 1
open('FR_new.md', 'w', encoding='utf-8').write('\n'.join(lines))
print('test refs changed in', changed, 'FRs')
# coverage: FRs (non-emptied, prioritised) citing >=1 active case
txt = '\n'.join(lines)
n = 0; tot = 0
for sec in re.split(r'\n(?=#### FR-)', txt)[1:]:
    if '**Status:** EMPTIED' in sec: continue
    tot += 1
    tr = re.search(r'- \*\*Test reference:\*\* (.*)', sec).group(1)
    if re.search(r'TC-\d{5}', tr): n += 1
print('FRs citing cases', n, 'of', tot)
