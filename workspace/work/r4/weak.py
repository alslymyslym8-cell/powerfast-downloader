import csv,collections,re
P='/home/claude/project/BEYOND_ADM/'
fp=list(csv.DictReader(open(P+'08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv',encoding='utf-8')))
t1=collections.defaultdict(list)
for r in csv.DictReader(open(P+'04_MASTER_FEATURE_DATABASE/Tier1_Evidence_Verification.csv',encoding='utf-8')): t1[r['our_id']].append(r)
m={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
out=[]
for r in fp:
    if r['priority']!='P0' or not r['release_phase'].startswith(('R1a','R1b')): continue
    i=r['our_id']; why=[]
    if r['evidence_status'] not in ('confirmed','proposal (not a market feature)'): why.append('W1 status '+r['evidence_status'])
    for t in t1.get(i,[]):
        res=t['verification_result']; p=t['product'].split(' (')[0]
        if res in ('NOT FOUND','CONTRADICTED'): why.append(f'W2 {p} {res}')
        if 'Correction round 4' in t['correction_2026_11_18'] and 'IR4-04 re-check' in t['correction_2026_11_18'] and res!='CONFIRMED': why.append(f'W3 {p} stale link re-checked: {res}')
    if r['tier']=='T0':
        adm=[t for t in t1.get(i,[]) if t['product'].startswith('ADM')]
        okadm=any(t['verification_result']=='CONFIRMED' for t in adm)
        apk=m.get(i,{}).get('adm_evidence','') or i.startswith('ADM-')
        if not okadm and not apk: why.append('W4 T0 without admissible ADM evidence ('+('ADM '+'/'.join(t['verification_result'] for t in adm) if adm else 'no ADM Tier 1 record')+', no APK ID)')
    if r['proposal' if False else 'evidence_status']=='proposal (not a market feature)': pass
    if why: out.append((r['release_phase'][:3],i,r['tier'],r['fr_id'],'; '.join(dict.fromkeys(why))))
c=collections.Counter(o[0] for o in out); print(len(out),c)
crit=collections.Counter(w.split()[0] for o in out for w in o[4].split('; ')); print(crit)
for o in out: print('|'.join(o))
