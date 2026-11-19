exec(open('/home/claude/work/pass2/build.py').read())
P=[x for x in FP if x['priority'] in ('P0','P1','P2','P3','P4')]
pop=[]
for x in P:
    if x['our_id'] in bytag:
        r=rel(x['release_phase'],x['priority']); rb=r.split('(')[0]
        for t in bytag[x['our_id']]:
            pop.append((rb,group(t['artboard']),x['our_id'],t))
print('tag occurrences on prioritised ids',len(pop),'ids',len(set(p[2] for p in pop)))
random.seed(20261118)
strata=collections.defaultdict(list)
for p in pop: strata[(p[0],p[1])].append(p)
N=175; tot=len(pop); chosen=[];seen=set()
for k,v in sorted(strata.items()):
    n=max(1,round(N*len(v)/tot))
    random.shuffle(v)
    for p in v:
        if n==0: break
        if p[2] in seen: continue
        chosen.append(p); seen.add(p[2]); n-=1
print('sample',len(chosen),'strata',len(strata))
fpi={x['our_id']:x for x in FP}
json.dump([dict(rb=p[0],grp=p[1],id=p[2],artboard=p[3]['artboard'],ctx=p[3]['ctx'],feat=fpi[p[2]]['feature_en'],sub=fpi[p[2]]['subcategory']) for p in chosen],open('sample.json','w'),ensure_ascii=False)
