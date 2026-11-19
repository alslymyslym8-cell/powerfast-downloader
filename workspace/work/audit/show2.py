import json,csv,sys
R='/home/claude/research/'
base={}
for f in 'ABC':
    for b in csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')): base[b['id']]=b
src=json.load(open('src.json'))
lo,hi=float(sys.argv[1]),float(sys.argv[2]); files=sys.argv[3].split(',')
dl=int(sys.argv[4])
for i,s in enumerate(src):
    if lo<=s['score']<hi and s['file'][:5] in files:
        a,sc=s['top'][0]
        print(f"#{i} L{s['line']} {s['name'][:60]} :: {s['desc'][:dl]} => {a} {base[a]['feature_en'][:50]}")
