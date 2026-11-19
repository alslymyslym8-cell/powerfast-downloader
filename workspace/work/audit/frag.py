import json,csv,re,sys,numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
R='/home/claude/research/'
base=[]
for f in 'ABC': base+=list(csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')))
bt=[' '.join([b['subcategory'],b['feature_en'],b['description_en'],b['notes']]) for b in base]
src=json.load(open('src.json'))
STOP=set('the a an and or of to in on for with by from at as is are be can may not no per each all any its it this that when than then also only via into over under after before while during which who whose more most less other own same such both either new old one two three four five six setting settings option options default defaults user users app apps file files download downloads downloading downloaded item items list lists support supported supports use used using uses added add adds since version versions page pages time times set sets show shows shown choose chosen pick lets allow allows allowed without within between where there their them they have has had been will would could should must about including include includes plus etc e.g i.e like off on yes'.split())
def toks(s): return [w for w in re.findall(r'[A-Za-z][A-Za-z0-9]{2,}',s)]
def stem(w):
    w=w.lower()
    for suf in ('ations','ation','ising','izing','ised','ized','ing','ies','ed','es','s','ly'):
        if w.endswith(suf) and len(w)-len(suf)>=4: return w[:-len(suf)]
    return w
bs=[set(stem(w) for w in toks(t)) for t in bt]
skip_t={18,33,70,72,168,184,195,34}
v=TfidfVectorizer(ngram_range=(1,2),sublinear_tf=True,stop_words='english')
allfr=[];meta=[]
for i,s in enumerate(src):
    if s['tid'] in skip_t: continue
    d=re.sub(r'https?://\S+','',s['desc'])
    d=re.sub(r'\([^)]*\)',lambda m:m.group(0).replace(',',' ').replace(';',' '),d)
    frs=[x.strip() for x in re.split(r'[;,]| and (?=[a-z])|\. ',d) if len(x.strip())>3]
    if len(frs)<3: continue
    for fr in frs:
        allfr.append(s['name']+' '+fr); meta.append((i,fr))
X=v.fit_transform(bt+allfr); n=len(bt)
S=(X[n:]@X[:n].T)
out={}
for k,(i,fr) in enumerate(meta):
    row=S[k].toarray()[0]
    top=np.argsort(-row)[:6]
    words=set(stem(w) for w in toks(fr) if w.lower() not in STOP)
    if not words: continue
    cov=max(len(words&bs[j])/len(words) for j in top)
    # also any baseline row covering all words
    if cov<float(sys.argv[1]):
        best=max(range(len(bs)),key=lambda j:len(words&bs[j]))
        cov2=len(words&bs[best])/len(words)
        if cov2<float(sys.argv[1]):
            out.setdefault(i,[]).append((fr,round(cov2,2),base[best]['id']))
files=sys.argv[2].split(',')
lo,hi=int(sys.argv[3]),int(sys.argv[4])
c=0
for i,l in out.items():
    s=src[i]
    if s['file'][:5] not in files or not (lo<=s['line']<hi): continue
    c+=1
    print(f"#{i} {s['file'][:5]}:{s['line']} {s['name'][:45]} || "+' | '.join(f"{fr[:60]} ({cv},{b})" for fr,cv,b in l))
print(c)
