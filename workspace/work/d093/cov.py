import csv,re,sys
B='/home/claude/project/BEYOND_ADM/'
fr=sys.argv[1] if len(sys.argv)>1 else B+'08_PRODUCT_REQUIREMENTS/Functional_Requirements.md'
tcp=sys.argv[2] if len(sys.argv)>2 else B+'03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
t=open(fr,encoding='utf-8').read()
st={r['test_case_id']:r['status'] for r in csv.DictReader(open(tcp,newline='',encoding='utf-8'))}
idx=dict((m[0],m[1]) for m in re.findall(r'^\| (FR-\d+) \| [^|]* \| (P\d) \| (\d+) \|',t,re.M) if True)
rows=dict((m[0],int(m[2])) for m in re.findall(r'^\| (FR-\d+) \| [^|]* \| (P\d) \| (\d+) \|',t,re.M))
blocks=dict(re.findall(r'^#### (FR-\d+) — .*?\n(.*?)(?=^#{2,4} |\Z)',t,re.S|re.M))
from collections import Counter
act=Counter();tot=Counter();aoh=0
for f,p in idx.items():
    if rows[f]==0: continue
    tot[p]+=1
    m=re.search(r'\*\*Test reference:\*\*(.*)',blocks[f]); s=set(re.findall(r'TC-\d{5}',m.group(1).split('(`Test_Case')[0])) if m else set()
    if any(st.get(c)=='PLANNED' for c in s): act[p]+=1
    if any(st.get(c) in('PLANNED','HELD') for c in s): aoh+=1
print('total',sum(tot.values()),dict(tot)); print('active',sum(act.values()),dict(act)); print('active or held',aoh)
