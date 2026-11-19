import csv, re, sys, collections
FPN = sys.argv[1] if len(sys.argv) > 1 else 'FP_new.csv'
FRN = sys.argv[2] if len(sys.argv) > 2 else 'FR_new.md'
TCN = sys.argv[3] if len(sys.argv) > 3 else 'TC_new.csv'
def load(p):
    with open(p, encoding='utf-8-sig', newline='') as fh:
        rd = csv.reader(fh); h = next(rd); rows = list(rd)
    return h, rows
h, rows = load(FPN); hb, _ = load('FP_before.csv')
assert h == hb, 'FP header changed'
assert all(len(r) == len(h) for r in rows)
ids = [r[0] for r in rows]; assert len(ids) == len(set(ids)), 'dup FP ids'
th, trows = load(TCN); tb, _ = load('TC_before.csv')
assert th == tb and all(len(r) == len(th) for r in trows)
tids = [r[0] for r in trows]; assert len(tids) == len(set(tids)), 'dup TC ids'
fp = {r[0]: dict(zip(h, r)) for r in rows}
txt = open(FRN, encoding='utf-8').read()
secs = {}
for sec in re.split(r'\n(?=#### FR-)', txt)[1:]:
    fr = re.match(r'#### (FR-\d+)', sec).group(1)
    secs[fr] = sec
P = re.compile(r'^P[0-4]$')
pri_rows = [k for k, r in fp.items() if P.match(r['priority'])]
miss = [k for k in pri_rows if fp[k]['fr_id'] not in secs]
print('prioritised rows', len(pri_rows), 'without existing FR', miss)
bad = []
for fr, sec in secs.items():
    src = re.search(r'- \*\*Source row IDs:\*\* (.*)', sec).group(1)
    if src.startswith('none'):
        continue
    lst = re.match(r'((?:[A-Z]{1,3}-\d{3,4}(?:, )?)+)', src).group(1)
    for k in re.findall(r'[A-Z]{1,3}-\d{3,4}', lst):
        if k not in fp or fp[k]['fr_id'] != fr:
            bad.append((fr, k))
print('FR source ids not existing/mapped back', bad[:10], len(bad))
# every row listed in exactly one FR
cnt = collections.Counter()
for fr, sec in secs.items():
    src = re.search(r'- \*\*Source row IDs:\*\* (.*)', sec).group(1)
    if src.startswith('none'): continue
    for k in re.findall(r'[A-Z]{1,3}-\d{3,4}', re.match(r'((?:[A-Z]{1,3}-\d{3,4}(?:, )?)+)', src).group(1)):
        cnt[k] += 1
print('rows listed 0 times', [k for k in pri_rows if cnt[k] == 0][:5], 'more than once', [k for k, v in cnt.items() if v > 1][:5])
# test refs exist
refs = set(re.findall(r'TC-\d{5}', txt)); tset = set(tids)
print('TC refs not in inventory', sorted(refs - tset)[:5])
print('FP rows', len(rows), 'TC rows', len(trows), 'FR sections', len(secs))
