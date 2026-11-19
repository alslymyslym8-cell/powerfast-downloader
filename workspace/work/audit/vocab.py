import json,csv,re,sys,collections
R='/home/claude/research/'
bt=''
for f in 'ABC':
    for b in csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')): bt+=' '.join([b['subcategory'],b['feature_en'],b['description_en'],b['notes'],b['found_in']])+'\n'
def toks(s): return re.findall(r'[A-Za-z][A-Za-z0-9_\-]{3,}',s)
def stem(w):
    w=w.lower().replace('-','').replace('_','')
    for suf in ('ations','ation','ising','izing','ised','ized','ing','ies','ed','es','s','ly'):
        if w.endswith(suf) and len(w)-len(suf)>=4: return w[:-len(suf)]
    return w
bv=set(stem(w) for w in toks(bt))
# also raw lowercase blob for substring check
blob=re.sub(r'[\-_ ]','',bt.lower())
src=json.load(open('src.json'))
skip_t={18,33,70,72,168,184,195,34}
out=[]
for i,s in enumerate(src):
    if s['tid'] in skip_t: continue
    text=s['name']+' '+s['desc']
    text=re.sub(r'https?://\S+','',text)
    un=[]
    for w in toks(text):
        st=stem(w)
        if st in bv: continue
        if st[:6] in blob and len(st)>=6 and st in blob: continue
        if st in blob: continue
        un.append(w)
    un=list(dict.fromkeys(un))
    s['un']=un
    out.append((i,s))
json.dump([[i,s['un']] for i,s in out],open('un.json','w'))
sel=[(i,s) for i,s in out if len(s['un'])>=int(sys.argv[1]) and s['file'][:5] in sys.argv[2].split(',')]
print(len(sel))
for i,s in sel:
    print(f"#{i} {s['file'][:5]}:{s['line']} {s['name'][:50]} | UNSEEN: {', '.join(s['un'][:14])}")
