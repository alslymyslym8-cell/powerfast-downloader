import csv,re,numpy as np,json
from sklearn.feature_extraction.text import TfidfVectorizer
R='/home/claude/research/'
base=[]
for f in 'ABC': base+=list(csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')))
names=[re.sub(r'[^a-z0-9 ]',' ',b['feature_en'].lower()) for b in base]
full=[b['feature_en']+' '+b['feature_en']+' '+b['description_en'] for b in base]
v=TfidfVectorizer(ngram_range=(1,2),sublinear_tf=True,stop_words='english'); X=v.fit_transform(full)
vn=TfidfVectorizer(ngram_range=(1,2),sublinear_tf=True); N=vn.fit_transform(names)
S=(X@X.T).toarray(); SN=(N@N.T).toarray()
pairs=[]
for i in range(len(base)):
    for j in range(i+1,len(base)):
        if base[i]['id'][0]==base[j]['id'][0]: continue
        sc=0.5*S[i,j]+0.5*SN[i,j]
        if sc>=0.42 or SN[i,j]>=0.75:
            pairs.append((sc,SN[i,j],i,j))
pairs.sort(reverse=True)
json.dump([(base[i]['id'],base[j]['id'],round(sc,3)) for sc,sn,i,j in pairs],open('dups.json','w'))
print(len(pairs))
import sys
lo,hi=int(sys.argv[1]),int(sys.argv[2])
for sc,sn,i,j in pairs[lo:hi]:
    print(f"{sc:.2f} {base[i]['id']} {base[i]['feature_en'][:48]} <> {base[j]['id']} {base[j]['feature_en'][:48]}")
