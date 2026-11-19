import csv,sys,collections
R='/home/claude/research/'
base={}
for f in ['baseline_A.csv','baseline_B.csv','baseline_C.csv']:
    for x in csv.DictReader(open(R+f,encoding='utf-8')): base[x['id']]=x
cats=sorted({x['category'] for x in base.values()})
code={c.split()[0]:c for c in cats}
adm=list(csv.DictReader(open(R+'adm_apk_delta.csv',encoding='utf-8')))
admids=[x['id'] for x in adm]
spec={}
for ln in open('/home/claude/work/m/spec.txt',encoding='utf-8'):
    ln=ln.rstrip('\n')
    if not ln: continue
    a=ln.split('|')
    assert len(a)==4,ln
    i='ADM-'+a[0]; assert i not in spec,i
    spec[i]=a[1:]
assert set(spec)==set(admids),(set(admids)-set(spec),set(spec)-set(admids))
fx=[]
for ln in open('/home/claude/work/m/fixes.txt',encoding='utf-8'):
    ln=ln.rstrip('\n')
    if not ln or ln.startswith('#'): continue
    a=ln.split('|'); a+=['']*(5-len(a)); assert len(a)==5,ln
    fx.append(a)
fxids=[a[0] for a in fx]; assert len(set(fxids))==len(fxids)
up={a[0] for a in fx if a[1]=='U'}; rem={a[0] for a in fx if a[1].startswith('R')}
out=[];cnt=collections.Counter();matched=set()
for i in admids:
    d,x,reason=spec[i]
    if d=='M':
        ids=x.split(';')
        for b in ids: assert b in base,(i,b)
        assert len(set(ids))==len(ids),i
        matched|=set(ids)
        out.append([i,'MATCH',';'.join(ids),base[ids[0]]['category'],reason])
    elif d=='N':
        out.append([i,'NEW','',code[x],reason])
    else:
        assert x==''; out.append([i,'NOISE','','',reason])
    cnt[out[-1][1]]+=1
with open(R+'adm_merge_map.csv','w',encoding='utf-8',newline='') as f:
    w=csv.writer(f); w.writerow(['adm_id','decision','baseline_ids','target_category','reason']); w.writerows(out)
rows=[]
for b,ch,ev,en,ar in fx:
    assert b in base,b
    for e in ev.split(';'): assert e in admids,(b,e)
    t=base[b]['tier']
    if ch=='U': assert t!='T0',b; nt='T0'; c='upgrade_to_T0'
    elif ch.startswith('R'): assert t=='T0',b; nt=ch[2:]; c='remove_ADM_claim'; assert en and ar
    else: assert t=='T0',b; nt='T0'; c='correct_description'; assert en and ar
    rows.append([b,t,nt,c,ev,en,ar])
with open(R+'adm_tier_fixes.csv','w',encoding='utf-8',newline='') as f:
    w=csv.writer(f); w.writerow(['baseline_id','current_tier','new_tier','change','evidence_adm_id','corrected_description_en','corrected_description_ar']); w.writerows(rows)
print(cnt, 'upg',len(up),'rem',len(rem),'corr',len(fx)-len(up)-len(rem))
print('matched non-T0 not upgraded:',sorted(b for b in matched if base[b]['tier']!='T0' and b not in up))
print('upgraded not matched:',sorted(up-matched))
print('removed but matched:',sorted(rem&matched))
# verify
m=list(csv.DictReader(open(R+'adm_merge_map.csv',encoding='utf-8')))
assert [x['adm_id'] for x in m]==admids and len(m)==553
assert all(x['target_category'] in cats for x in m if x['decision']!='NOISE')
t=list(csv.DictReader(open(R+'adm_tier_fixes.csv',encoding='utf-8')))
print(len(m),len(t),collections.Counter(x['change'] for x in t))
print(collections.Counter(x['target_category'] for x in m if x['decision']=='NEW'))
