import sys;sys.path.insert(0,'/home/claude/work/rev')
from load import b
import re
for q in sys.argv[1:]:
    print('==',q)
    for k,r in b.items():
        t=k+' '+r['feature_en']+' '+r['description_en']
        if re.search(q,t,re.I): print('  ',k,r['feature_en'],'::',r['description_en'][:120])
