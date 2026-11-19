import sys,json
from corpus import *
items={x['req_id']:x for x in json.load(open('items.json'))}
for l in open(sys.argv[1],encoding='utf-8'):
    l=l.rstrip('\n')
    if not l or '|' not in l: continue
    rid,rx=l.split('|',1)
    n,h=search(rx,int(sys.argv[2]) if len(sys.argv)>2 else 5)
    p=plansec(rx)
    print(f"## {rid} {items['REQ-'+rid]['requirement'][:40]} [{n}] plan:{','.join(list(p)[:6])}")
    for s,i,t in h: print(f"  {i}{'*' if s>=3 else ''} {t[:48]}")
