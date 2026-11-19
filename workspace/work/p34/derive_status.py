import csv,pickle,collections as C
OV='/home/claude/work/master_overrides.csv'
rows=list(csv.DictReader(open(OV,encoding='utf-8')))
keep=[r for r in rows if 'RT-OBJ-006 status derived' not in r['reason']]
S=pickle.load(open('/home/claude/work/p34/stats.pkl','rb'))
# status as merge produced it before these overrides: rebuild from merged.pkl is not possible without rerun; use the master minus previous derived overrides
import subprocess
with open(OV,'w',encoding='utf-8',newline='') as f:
    w=csv.DictWriter(f,fieldnames=['id','field','value','reason']); w.writeheader(); w.writerows(keep)
subprocess.run(['python3','merge.py'],cwd='/home/claude/work',check=True,capture_output=True)
m={r['id']:r for r in csv.DictReader(open('/home/claude/out/baseline_master.csv',encoding='utf-8-sig'))}
reg={r['our_id']:r for r in csv.DictReader(open('/home/claude/project/BEYOND_ADM/PROJECT_CONTROL/FEATURE_REGISTRY.csv',encoding='utf-8'))}
new=[];ch=C.Counter()
for o,d in S['derived'].items():
    cur=m[o]['status']
    if cur.startswith('unverified (repackaged') and d=='unverified': continue
    if cur!=d:
        ch[(cur,d)]+=1
        new.append(dict(id=o,field='status',value=d,reason=f"Phase 3/4 consolidation (CB with CQO, 2026-11-18): RT-OBJ-006 status derived from evidence, not text: registry class {reg[o]['evidence_class']} ({reg[o]['evidence_basis'][:120]}); was '{cur}'"))
with open(OV,'a',encoding='utf-8',newline='') as f: csv.DictWriter(f,fieldnames=['id','field','value','reason']).writerows(new)
with open('/home/claude/work/p34/status_changes.csv','w',newline='') as f:
    w=csv.writer(f); w.writerow(['our_id','was','now','registry_class']); [w.writerow([x['id'],x['reason'].split("was '")[1][:-1],x['value'],reg[x['id']]['evidence_class']]) for x in new]
print(ch,len(new))
