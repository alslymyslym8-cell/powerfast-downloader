import re,csv,json,numpy as np
from sklearn.feature_extraction.text import TfidfVectorizer
R='/home/claude/research/'
P=json.load(open('parsed.json'))
base=[]
for f in 'ABC':
    base+=list(csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')))
feat_tables=set(list(range(2,18))+list(range(20,33))+[34]+list(range(35,70))+[70,72]+list(range(74,169))+list(range(170,175))+list(range(176,185))+list(range(189,194))+[195]+[218,225,228,231]+[241,247])
src=[]
for r in P['rows']:
    if r['tid'] not in feat_tables: continue
    h=r['hdr'];c=r['cells']
    d=dict(zip(h,c))
    # feature name & desc
    name=d.get('Feature') or d.get('IDM feature') or d.get('Standout capability') or d.get('Desktop feature') or d.get('Standout feature(s)') or d.get('Unique feature(s)') or d.get('Threat') or d.get('Form factor') or d.get('Need') or d.get('Feature worth absorbing') or c[0]
    desc=d.get('Detailed description') or d.get('Detailed description (behaviour, limits, numbers)') or d.get('Description') or ''
    if not desc:
        desc=' ; '.join(x for k,x in d.items() if k not in('ID','#','Feature','Source','Source URL','Confidence','Conf.','Free/Paid') and x!=name)
    rid=d.get('ID') or d.get('#') or ''
    prod=d.get('Product') or d.get('App') or d.get('Found in') or ''
    conf=d.get('Confidence') or d.get('Conf.') or ''
    src.append(dict(file=r['file'],line=r['line'],tid=r['tid'],sec=' > '.join(r['heads'][-2:]),rid=rid,name=name,desc=desc,prod=prod,conf=conf))
def norm(s): return re.sub(r'[`*\[\]]',' ',s)
bt=[norm(' '.join([b['subcategory'],b['feature_en'],b['feature_en'],b['description_en'],b['notes']])) for b in base]
st=[norm(s['name']+' '+s['name']+' '+s['desc']) for s in src]
v1=TfidfVectorizer(ngram_range=(1,2),sublinear_tf=True,stop_words='english',min_df=1)
v2=TfidfVectorizer(analyzer='char_wb',ngram_range=(3,5),sublinear_tf=True)
B1=v1.fit_transform(bt+st);B2=v2.fit_transform(bt+st)
n=len(bt)
S=(B1[n:]@B1[:n].T).toarray()*0.6+(B2[n:]@B2[:n].T).toarray()*0.4
for i,s in enumerate(src):
    idx=np.argsort(-S[i])[:3]
    s['top']=[(base[j]['id'],round(float(S[i][j]),3)) for j in idx]
    s['score']=float(S[i][idx[0]])
json.dump(src,open('src.json','w'),ensure_ascii=False)
import collections
print(len(src))
sc=np.array([s['score'] for s in src])
print(np.percentile(sc,[5,10,25,50,75,90]))
print(collections.Counter(s['file'] for s in src))
