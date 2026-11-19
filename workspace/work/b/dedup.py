import csv,re
from collections import defaultdict
P='/home/claude/project/BEYOND_ADM/03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv'
rows=list(csv.DictReader(open(P,newline='')))
g=defaultdict(list)
for x in rows:
    if x['status']!='RETIRED': g[x['steps']].append(x)
D={}
n=0
for s,l in g.items():
    if len(l)<2: continue
    for x in l:  # scope every member, including the first, so each names its own FR rows
        fr,rows_=x['related_feature_ids'].split(';',1) if ';' in x['related_feature_ids'] else (x['related_feature_ids'],'')
        title=x['scenario'].split(':')[0]
        x['steps']=f"Scope: {title.strip()}; subject rows {rows_.strip()} (each step is run on the functions of these rows only). "+s
        x['notes']+=' | Correction round 2: steps were identical to another FR\'s copy of the same cross-cutting facet; scoped to this FR\'s rows so the case is distinct.'
        n+=1
w=csv.DictWriter(open(P+'.tmp','w',newline=''),fieldnames=list(rows[0].keys())); w.writeheader(); w.writerows(rows)
import os; os.replace(P+'.tmp',P); print('scoped',n)
