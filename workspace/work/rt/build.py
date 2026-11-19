import json,csv,re,collections
import adds,judg
items=json.load(open('items.json'))
# assign R ids
rid={a[0]:f'R-{i+1:04d}' for i,a in enumerate(adds.A)}
stat={a[0]:a[9] for a in adds.A}
used=set();out=[];before=collections.defaultdict(collections.Counter);after=collections.defaultdict(collections.Counter)
for it in items:
    s=int(it['req_id'].split('-')[1].split('.')[0]);t=it['requirement']
    key=None
    for (ks,kt) in judg.J:
        if ks!=s: continue
        if kt==t or (kt.endswith('…') and t.startswith(kt[:-1])):
            assert key is None,(it,key,kt); key=(ks,kt)
    assert key,it
    used.add(key)
    cov,ids,miss,cl,aft=judg.J[key]
    real=[c for c in cl if c!='__dist__']
    for c in real: assert c in rid,c
    if cov=='COVERED': a='COVERED'
    elif aft: a=aft
    elif 'Skipped at client' in miss: a=cov
    elif '__dist__' in cl: a='COVERED'
    elif real and any(stat[c] in('confirmed','likely') for c in real): a='COVERED'
    elif real: a='PARTIAL'
    else: a=cov
    if cov!='COVERED' and 'Skipped at client' not in miss:
        tail=[]
        if real: tail.append('Added: '+'; '.join(rid[c] for c in real))
        if '__dist__' in cl: tail.append('Added: distribution-specific restrictions table in requirements_report.md')
        tail.append('After additions: '+a + ('' if a=='COVERED' else (' (unverified rows only)' if real and not any(stat[c] in('confirmed','likely') for c in real) else ' (needs plan/process change or further study)')))
        miss=miss+' | '+' | '.join(tail)
    before[s][cov]+=1;after[s][a]+=1
    out.append([it['req_id'],it['section'],t,cov,ids,miss])
assert used==set(judg.J),set(judg.J)-used
R='/home/claude/research/'
with open(R+'requirements_trace.csv','w',encoding='utf-8',newline='') as f:
    w=csv.writer(f);w.writerow(['req_id','section','requirement','coverage','covering_ids','what_is_missing']);w.writerows(out)
with open(R+'requirements_additions.csv','w',encoding='utf-8',newline='') as f:
    w=csv.writer(f);w.writerow('id,category,subcategory,feature_en,description_ar,description_en,found_in,tier,android_feasibility,status,notes'.split(','))
    for a in adds.A:
        k,cat,sub,fe,dar,den,fi,tier,feas,st,reason,u=a
        notes='Feasibility reason: '+reason+'.'
        if u: notes+=f' Source: {adds.U[u]} (accessed {adds.D}).'
        else: notes+=' No source fetched on 2026-11-18.'
        w.writerow([rid[k],cat,sub,fe,dar,den,fi,tier,feas,st,notes])
json.dump(dict(before={k:dict(v) for k,v in before.items()},after={k:dict(v) for k,v in after.items()},rid=rid),open('counts.json','w'))
tb=collections.Counter();ta=collections.Counter()
for s in sorted(before):
    tb.update(before[s]);ta.update(after[s]);print(s,dict(before[s]),'->',dict(after[s]))
print('TOTAL',dict(tb),dict(ta),len(out))
# verify
for fn,n in [('requirements_trace.csv',6),('requirements_additions.csv',11)]:
    rows=list(csv.reader(open(R+fn,encoding='utf-8',newline='')));assert all(len(r)==n for r in rows),fn;print(fn,len(rows)-1)
# check cited ids exist
import corpus
known={r[0] for r in corpus.rows}
bad=set()
for o in out:
    for m in re.findall(r'\b(?:ADM|[ABCN])-\d{3,4}\b',o[4]):
        if m not in known: bad.add(m)
print('bad ids',bad)
