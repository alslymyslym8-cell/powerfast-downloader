import csv,re,json
R='/home/claude/research/'
rows=[]
for f in ['baseline_A.csv','baseline_B.csv','baseline_C.csv','adm_apk_delta.csv']:
    for x in csv.DictReader(open(R+f,encoding='utf-8')):
        rows.append((x['id'],x['feature_en'],' '.join([x['subcategory'],x['description_en'],x['notes'],x['found_in']])))
for x in csv.DictReader(open(R+'innovations.csv',encoding='utf-8')):
    rows.append((x['id'],x['name_en'],x['description_en']))
plan=open(R+'build_plan.md',encoding='utf-8').read().split('\n')
def plansec(rx):
    out={};cur='0'
    for l in plan:
        m=re.match(r'^#{2,3} (\d+(?:\.\d+)?)',l)
        if m: cur=m.group(1)
        elif re.search(rx,l,re.I): out[cur]=out.get(cur,0)+1
    return out
def search(rx,k=5):
    c=re.compile(rx,re.I);h=[]
    for i,t,d in rows:
        s=(3 if c.search(t) else 0)+(1 if c.search(d) else 0)
        if s: h.append((s,i,t))
    h.sort(key=lambda z:(-z[0], {'A':0,'B':0,'C':0,'N':1}.get(z[1][0],0) if not z[1].startswith('ADM') else 2))
    return len(h),h[:k]
