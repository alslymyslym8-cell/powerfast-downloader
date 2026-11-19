import csv,collections,re,sys
sys.path.insert(0,'/home/claude/work')
from frparse import parse_fr
from saparse import parse_sa
P='/home/claude/project/BEYOND_ADM/'
frs,order,_=parse_fr()
num=lambda k:int(k[3:])
ids=sorted(frs,key=num)
R=list(csv.DictReader(open(P+'08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv',encoding='utf-8')))
by=collections.defaultdict(list)
for r in R:
    if r['fr_id']: by[r['fr_id']].append(r)
DEFREL=('R5','R5+','Unscheduled')
def deferred_rel(rel): return rel.split(' ')[0] in DEFREL
# ---------- SA 13.1
L,s,e,sarows=parse_sa()
catcode=lambda f: f['cat'][0] if f['cat'][0] not in ('INN',) else 'INN'
out=[]; stat=collections.Counter(); deflist=collections.defaultdict(list)
for k in ids:
    f=frs[k]
    if k in sarows:
        c=list(sarows[k]); c[2]=f['title']; c[3]=f['pri']; c[4]=f['rel']
    elif k=='FR-348':
        c=[k,'A1',f['title'],f['pri'],f['rel'],'`engine-core` (journal, resume validator, response classifier), `storage`, `scheduler` (restart at next process start)','task, segment, source.validator*, block_hash','ADR-004; ADR-005; §8.2; §13.2']
    elif k=='FR-373':
        c=[k,'C8',f['title'],f['pri'],f['rel'],'`app` (TV layout)','—','ADR-001']
    else:
        p=sarows[f['split']]
        c=[k,p[1],f['title'],f['pri'],f['rel'],p[5],p[6],p[7]]
        if deferred_rel(f['rel']):
            c[5]='Not designed (%s)'%f['rel'].split(' ')[0]; c[6]='—'; c[7]='Architecture deferred'
        c[2]=f['title']+' (split from %s)'%f['split'] if 'split from' not in f['title'] else f['title']
    if k in ('FR-070','FR-357','FR-358') :
        c[5]='`hosters`, `sync` (outside Wave 1 depth)'; c[7]='Architecture deferred'
    d=('deferred' in c[7].lower()) or ('not designed' in c[5].lower())
    stat[(f['pri'],d)]+=1
    if d: deflist[f['pri']].append(k)
    out.append('| '+' | '.join(c)+' |')
tot=len(ids); home=sum(v for (p,d),v in stat.items() if not d)
pris=['P0','P1','P2','P3','P4']
cnt={p:sum(1 for k in ids if frs[k]['pri']==p) for p in pris}
r1=[k for k in ids if 'R1' in frs[k]['rel']]
r1home=[k for k in r1 if k not in sum(deflist.values(),[])]
cov=("Coverage (re-run after correction round 1 for FR-001 to FR-381): %d FRs. With a designed home: %d (%s). Architecture deferred: %d (%s). All %d FRs with R1 rows have a home (%d of %d). "
 % (tot,home,', '.join('%d of %d %s'%(stat[(p,False)],cnt[p],p) for p in pris), tot-home,
    '; '.join('%s: %s'%(p,', '.join(deflist[p])) if p in ('P0','P1','P2') else '%s: %d'%(p,len(deflist[p])) for p in pris if deflist[p]), len(r1),len(r1home),len(r1)))
cov+="Release and priority are taken from the current FR file; FRs split by release (FR-349 to FR-381) inherit the module of the FR they were split from, except R5/R5+ parts, which are architecture deferred. FR-070 and its split parts FR-357 (R2) and FR-358 (R4) are architecture deferred: `hosters`/`sync` is outside Wave 1 depth (alignment decision, `PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-8)."
# rewrite SA section
hdr_i=next(i for i in range(s,e) if L[i].startswith('| FR | Cat.'))
cov_i=next(i for i in range(s,e) if L[i].startswith('Coverage:'))
src_i=next(i for i in range(s,e) if L[i].startswith('Source:'))
L[src_i]=L[src_i].replace('(FR-001 to FR-347, file of 10:12; not renumbered at the time of this round)','(FR-001 to FR-381, file as renumbered and split in correction round 1; trace re-run by the alignment team)')
L[cov_i]=cov
first=hdr_i+2; last=max(i for i in range(s,e) if L[i].startswith('| FR-'))
L[first:last+1]=out
open('/home/claude/work/SA_new.md','w',encoding='utf-8').write('\n'.join(L))
print(cov); print(len(out))
import json; json.dump({'deferred':deflist,'home':home,'tot':tot},open('/home/claude/work/s1.json','w'))
