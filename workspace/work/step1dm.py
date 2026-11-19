import csv,collections,re,sys
sys.path.insert(0,'/home/claude/work')
from frparse import parse_fr
P='/home/claude/project/BEYOND_ADM/'
frs,order,_=parse_fr(); num=lambda k:int(k[3:]); ids=sorted(frs,key=num)
R=list(csv.DictReader(open(P+'08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv',encoding='utf-8')))
by=collections.defaultdict(list)
for r in R:
    if r['fr_id']: by[r['fr_id']].append(r)
MAP={'Secure credential storage':'NFR-SAF-01','Safe network connections (TLS)':'NFR-SAF-02','Authentication compatibility':'NFR-SAF-03','Basic data protection':'NFR-SAF-04','File integrity verification':'NFR-SAF-05','Safe archive extraction':'NFR-SAF-06'}
def saf(k):
    s=set()
    for r in by[k]:
        for t in r['essential_safety_24'].rstrip('.').split(';'):
            t=t.strip().rstrip('.')
            if t: s.add(MAP[t])
    if frs[k]['cat'][0]=='B5': s.add('NFR-SAF-06')
    return ', '.join(sorted(s)) or '—'
p=P+'13_ROADMAP/Dependency_Map.md'
L=open(p,encoding='utf-8').read().split('\n')
s=next(i for i,l in enumerate(L) if l.startswith('## 9. Functional'))
e=next(i for i,l in enumerate(L) if l.startswith('## 10.'))
rows={}
for i in range(s,e):
    if L[i].startswith('| FR-'):
        c=[x.strip() for x in L[i].strip().strip('|').split('|')]; rows[c[0]]=c
diff=[]
out=[]
for k in ids:
    f=frs[k]
    if k in rows: c=list(rows[k])
    elif k=='FR-348': c=list(rows['FR-001']); c[2]='A1'
    else: c=list(rows[f['split']])
    c[0]=k; c[1]=f['title']+('' if k in rows or 'split from' in f['title'] or not f['split'] else ' (split from %s)'%f['split'])
    c[3]=f['pri']; c[4]=f['rel']
    ns=saf(k)
    if k in rows and ns!=c[9]: diff.append((k,c[9],ns))
    c[9]=ns
    if k in ('FR-070','FR-357','FR-358'):
        c[10]='Architecture deferred: `hosters`/`sync` outside Wave 1 depth (System_Architecture §13.1; Overnight_Open_Decisions OD-8); lawyer review pending (build plan §5.6)'
    out.append('| '+' | '.join(c)+' |')
print(len(out),'safety diffs',len(diff),diff[:10])
first=next(i for i in range(s,e) if L[i].startswith('| FR-'))
last=max(i for i in range(s,e) if L[i].startswith('| FR-'))
L[first:last+1]=out
open('/home/claude/work/DM_new.md','w',encoding='utf-8').write('\n'.join(L))
