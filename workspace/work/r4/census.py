import csv,re,collections,sys
R='/home/claude/research/'
T=sys.argv[1] if len(sys.argv)>1 else '/home/claude/project/BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv'
rs=list(csv.DictReader(open(T,encoding='utf-8-sig')))
def mp(f,k):
    d=collections.defaultdict(set)
    for r in csv.DictReader(open(R+f,encoding='utf-8')):
        for b in r['baseline_ids'].split(';'):
            if b.strip(): d[r[k]].add(b.strip())
    return d
maps={'ADM':mp('adm_merge_map.csv','adm_id'),'FDM':mp('fdm_merge_map.csv','fdm_id'),'ODM':mp('onedm_merge_map.csv','odm_id')}
bad=[]
for r in rs:
    if not r['verification_basis'].startswith('CROSS-REFERENCE: merge map'): continue
    ids=re.findall(r'(?:ADM|FDM|ODM)-\d{4}',r['location_in_source'])
    ok=[i for i in ids if r['our_id'] in maps[i[:3]].get(i,set()) or i==r['our_id']]
    if not ok: bad.append((r['our_id'],r['product'][:6],r['verification_result'],ids))
print(len(bad))
for b in bad: print(b)
