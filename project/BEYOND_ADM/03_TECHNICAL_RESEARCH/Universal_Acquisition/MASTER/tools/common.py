"""Shared loaders for the D-105 MASTER deliverables (read-only use of project files)."""
import csv, re, os, sys, json, collections
P = '/home/claude/project/BEYOND_ADM/'
M = P + '03_TECHNICAL_RESEARCH/Universal_Acquisition/MASTER/'
sys.path.insert(0, M + 'tools')
from frparse import parse_fr
TODAY = '2026-11-19'

def rcsv(p):
    with open(p, encoding='utf-8-sig', newline='') as f:
        return list(csv.DictReader(f))

def wcsv(p, rows, cols):
    with open(p, 'w', encoding='utf-8', newline='') as f:
        w = csv.DictWriter(f, fieldnames=cols, extrasaction='raise')
        w.writeheader()
        for r in rows:
            w.writerow({c: r.get(c, '') for c in cols})
    return len(rows)

FP = rcsv(P + '08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv')
FPI = {r['our_id']: r for r in FP}
INACTIVE = ('NOT A FEATURE', 'DUPLICATE', 'EXCLUDED', 'RETIRED', 'UMBRELLA', 'OUT OF CURRENT', 'FOLDED')
def active(r):
    return not r['priority'].startswith(INACTIVE)

TC = rcsv(P + '03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv')
TC_BY_TOKEN = collections.defaultdict(set)
for t in TC:
    if t['status'] == 'RETIRED':
        continue
    for tok in re.findall(r'(?:FR|NFR-[A-Z]+)-\d+|[A-Z]{1,3}-\d{4}', t['related_feature_ids']):
        TC_BY_TOKEN[tok].add(t['test_case_id'])

FRS, FR_ORDER, _ = parse_fr()

REL_SHORT = [('R1a', 'R1a'), ('R1b', 'R1b'), ('R2', 'R2'), ('R3', 'R3'), ('R4', 'R4'), ('R5+', 'R5+'), ('R5 ', 'R5'), ('Held', 'Held'), ('Unscheduled', 'Unscheduled'), ('Not scheduled', 'Not scheduled'), ('With', 'With parent')]
def rel_short(s):
    for k, v in REL_SHORT:
        if s.startswith(k):
            return v
    return s[:12]

def fdb_search(pattern, flags=re.I, only_active=True, limit=8):
    rx = re.compile(pattern, flags)
    out = [r for r in FP if rx.search(r['feature_en']) and (active(r) or not only_active)]
    return out[:limit]

def expand(ids):
    """ids -> (feature ids present, fr ids, tc ids, releases)"""
    fids, frs, tcs, rels = [], [], [], []
    for i in ids:
        r = FPI.get(i)
        if not r:
            raise KeyError('unknown feature id ' + i)
        fids.append(i)
        if r['fr_id']:
            for fr in re.findall(r'FR-\d+', r['fr_id']):
                frs.append(fr)
        rels.append(rel_short(r['release_phase']))
        tcs.extend(TC_BY_TOKEN.get(i, ()))
    for fr in frs:
        tcs.extend(TC_BY_TOKEN.get(fr, ()))
    uniq = lambda x: sorted(set(x))
    return uniq(fids), uniq(frs), uniq(tcs), uniq(rels)
