import json,csv,sys,random
R='/home/claude/research/'
base={}
for f in 'ABC':
    for b in csv.DictReader(open(R+f'baseline_{f}.csv',encoding='utf-8')): base[b['id']]=b
src=json.load(open('src.json'))
lo,hi=float(sys.argv[1]),float(sys.argv[2]); files=sys.argv[3].split(',') if len(sys.argv)>3 and sys.argv[3]!='all' else None
samp=int(sys.argv[4]) if len(sys.argv)>4 else 0
dl=int(sys.argv[5]) if len(sys.argv)>5 else 150
sel=[(i,s) for i,s in enumerate(src) if lo<=s['score']<hi and (not files or s['file'][:5] in files or s['file'] in files)]
if samp: random.seed(3); sel=random.sample(sel,min(samp,len(sel)))
print(len(sel))
for i,s in sel:
    t=s['top']
    print(f"#{i} {s['file'][:5]}:{s['line']} [{s['prod'][:25]}] {s['name'][:70]} :: {s['desc'][:dl]}")
    print('    -> '+' || '.join(f"{a} {base[a]['feature_en'][:45]} ({sc:.2f})" for a,sc in t[:2]))
