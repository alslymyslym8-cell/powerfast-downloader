import csv,re,sys
B='/home/claude/project/BEYOND_ADM/'
t=open(B+'08_PRODUCT_REQUIREMENTS/Functional_Requirements.md',encoding='utf-8').read()
rows=list(csv.DictReader(open(B+'03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv',newline='',encoding='utf-8')))
st={r['test_case_id']:r['status'] for r in rows}
from collections import Counter
print('cases',len(rows),Counter(st.values()))
ids=[r['test_case_id'] for r in rows]; assert len(ids)==len(set(ids))
blocks=dict(re.findall(r'^#### (FR-\d+) — .*?\n(.*?)(?=^#{2,4} |\Z)',t,re.S|re.M))
fr2tc={}
for f,b in blocks.items():
    m=re.search(r'\*\*Test reference:\*\*(.*)',b)
    fr2tc[f]=set(re.findall(r'TC-\d{5}',m.group(1).split('(`Test_Case')[0])) if m else set()
tc2fr={r['test_case_id']:set(re.findall(r'FR-\d+',r['related_feature_ids'])) for r in rows}
bad1=[(f,c,st.get(c)) for f,s in fr2tc.items() for c in s if st.get(c)!='PLANNED' or f not in tc2fr.get(c,())]
bad2=[(c,f) for c,s in tc2fr.items() if st[c]=='PLANNED' for f in s if c not in fr2tc.get(f,set())]
print('FR cites TC not active or TC not naming FR:',len(bad1)); print(bad1[:40])
print('active TC names FR that does not cite it:',len(bad2)); print(bad2[:60])
