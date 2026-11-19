import csv,re,sys
R='/home/claude/research/'
base=[]
for f in 'ABC': base+=list(csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')))
for p in sys.argv[1:]:
    hits=[b for b in base if re.search(p,' '.join([b['subcategory'],b['feature_en'],b['description_en'],b['notes']]),re.I)]
    print(f'== {p} : {len(hits)}')
    for b in hits[:6]:
        t=b['feature_en']+' :: '+b['description_en']
        m=re.search(p,t,re.I)
        s=max(0,(m.start()-80)) if m else 0
        print('  ',b['id'],b['feature_en'][:50],'::',(b['description_en'])[:130] if not m or m.start()<180 else '…'+t[s:s+200])
