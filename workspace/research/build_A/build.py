import csv, sys, collections
CATS={'a1':'A1 Download engine','a2':'A2 Protocols and sources','a3':'A3 Network','a4':'A4 Torrent/P2P','a5':'A5 Cloud, hosters, debrid, remote control and sync','a6':'A6 Queues and concurrency'}
FE={'h':'high','m':'medium','l':'low','b':'blocked'}; ST={'c':'confirmed','l':'likely','u':'unverified'}
rows=[]; n=0; seen={}
for k in CATS:
    for ln,line in enumerate(open(f'{k}.txt',encoding='utf-8'),1):
        line=line.rstrip('\n')
        if not line.strip(): continue
        p=line.split('|')
        if len(p)!=9: sys.exit(f'{k}:{ln} has {len(p)} fields: {line[:80]}')
        sub,feat,ar,en,found,tier,fe,st,notes=[x.strip() for x in p]
        assert tier in '0123' and fe in FE and st in ST,(k,ln)
        assert ar and en and found,(k,ln)
        if fe in 'lb' and not notes: print('NO REASON',k,ln,feat)
        key=(k,feat.lower())
        if key in seen: sys.exit(f'dup {key}')
        seen[key]=1
        if tier=='0' and 'ADM' not in [f.strip() for f in found.split(';')]: sys.exit(f'T0 without ADM {k}:{ln}')
        WEAK={'EagleGet','DAP','FlashGet','Xunlei','Internet Download Accelerator'}
        if st=='c' and set(f.strip() for f in found.split(';'))<=WEAK:
            st='l'; notes=(notes+' ' if notes else '')+'Secondary source only (Softpedia/Wikipedia): rated likely per Board B.'
        n+=1
        rows.append([f'A-{n:04d}',CATS[k],sub,feat,ar,en,found,'T'+tier,FE[fe],ST[st],notes])
with open('../baseline_A.csv','w',encoding='utf-8',newline='') as f:
    w=csv.writer(f,quoting=csv.QUOTE_MINIMAL); w.writerow('id,category,subcategory,feature_en,description_ar,description_en,found_in,tier,android_feasibility,status,notes'.split(',')); w.writerows(rows)
R=list(csv.DictReader(open('../baseline_A.csv',encoding='utf-8',newline='')))
print('rows',len(R))
for col in ('category','tier','android_feasibility','status'):
    print(col,dict(sorted(collections.Counter(r[col] for r in R).items())))
print('| Category | T0 | T1 | T2 | T3 | confirmed | likely | unverified | Total |')
for c in CATS.values():
    x=[r for r in R if r['category']==c]
    print('|',c,'|',' | '.join(str(sum(r['tier']==t for r in x)) for t in ('T0','T1','T2','T3')),'|',' | '.join(str(sum(r['status']==s for r in x)) for s in ('confirmed','likely','unverified')),'|',len(x),'|')
