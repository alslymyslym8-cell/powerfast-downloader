import csv,re,collections
R='/home/claude/research/'
T='/home/claude/project/BEYOND_ADM/04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv'
rs=list(csv.DictReader(open(T,encoding='utf-8-sig')))
m={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
def mp(f,k):
    d=collections.defaultdict(set)
    for r in csv.DictReader(open(R+f,encoding='utf-8')):
        for b in r['baseline_ids'].split(';'):
            if b.strip(): d[r[k]].add(b.strip())
    return d
maps={'ADM':mp('adm_merge_map.csv','adm_id'),'FDM':mp('fdm_merge_map.csv','fdm_id')}
delta={}
for f in ['adm_apk_delta.csv','fdm_apk_delta.csv']:
    for r in csv.DictReader(open(R+f,encoding='utf-8')): delta[r['id']]=r
rev={}
for f in ['adm_merge_review2.csv','fdm_merge_review2.csv']:
    for r in csv.DictReader(open(R+f,encoding='utf-8')):
        rev[list(r.values())[0]]=r
for r in rs:
    if 'Merge review 2' not in r['correction_2026_11_18']: continue
    ids=re.findall(r'(?:ADM|FDM)-\d{4}',r['location_in_source'])
    p='ADM' if r['product'].startswith('ADM') else 'FDM'
    keep=[i for i in ids if r['our_id'] in maps[i[:3]].get(i,set())]
    mr=m.get(r['our_id'])
    print('#',r['our_id'],p,r['verification_result'],'| master:',mr and (mr['tier'],mr['status'],mr['feature_en'],mr['description_en'][:200],'adm_ev=',mr['adm_evidence']))
    for i in ids:
        d=delta.get(i,{}); v=rev.get(i,{})
        print('   ',i,'KEEP' if i in keep else 'GONE', d.get('feature_en','')[:70],'/',d.get('description_en','')[:90],'| now->',sorted(maps[i[:3]].get(i,[])),'|',v.get('verdict',''),v.get('reason','')[:120])
