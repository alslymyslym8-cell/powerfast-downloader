import csv,sys,importlib.util,os,re
from collections import Counter
P='/home/claude/project/BEYOND_ADM/03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
rows=list(csv.DictReader(open(P,newline='')))
hdr=list(rows[0].keys())
byid={r['test_case_id']:r for r in rows}
for fn in sys.argv[1:]:
    spec=importlib.util.spec_from_file_location('m',fn);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
    for k,v in m.D.items():
        r=byid[k]; pre,steps,exp,fm,env=v
        assert 'Steps are generic' in r['notes'] or 'REWRITTEN correction round 2' in r['notes'], k
        r['preconditions']=pre; r['steps']=steps; r['expected_result']=exp; r['failure_mode_covered']=fm; r['environment_required']=env
        r['notes']=r['notes'].replace('Steps are generic and are detailed in Phase 10.','REWRITTEN correction round 2 (2026-11-18): specific test design replaces the generic template; criterion text kept in the scenario.')
    for nr in getattr(m,'NEW',[]):
        if nr['test_case_id'] in byid: byid[nr['test_case_id']].update(nr)
        else: rows.append(nr); byid[nr['test_case_id']]=nr
    for k,note in getattr(m,'RETIRE',{}).items():
        r=byid[k]
        if r['status']!='RETIRED': r['status']='RETIRED'; r['notes']+=' | RETIRED correction round 2: '+note
tmp=P+'.tmp'
with open(tmp,'w',newline='') as f:
    w=csv.DictWriter(f,fieldnames=hdr,quoting=csv.QUOTE_MINIMAL); w.writeheader(); w.writerows(rows)
os.replace(tmp,P)
# validate
rr=list(csv.DictReader(open(P,newline='')))
assert all(len(x)==13 and None not in x for x in rr)
ids=[x['test_case_id'] for x in rr]; assert len(ids)==len(set(ids))
act=[x for x in rr if x['status']!='RETIRED']
c=Counter(x['steps'] for x in act); d=[(s[:60],n) for s,n in c.items() if n>1]
gen=sum('Steps are generic' in x['notes'] for x in act)
tmpl=sum(x['steps'].startswith('1. Prepare the fixture or device state named') for x in act)
print('rows',len(rr),'active',len(act),'retired',len(rr)-len(act),'generic',gen,'template',tmpl,'dup-steps groups',len(d))
for s,n in d: print('  DUP',n,s)
