import csv,glob,re,os
B="/home/claude/project/BEYOND_ADM/"
new=B+"PROJECT_CONTROL/APPLICATION_REGISTRY_1Z_new.csv"
live=next(csv.reader(open(B+"PROJECT_CONTROL/APPLICATION_REGISTRY.csv",encoding="utf-8")))
rows=list(csv.reader(open(new,encoding="utf-8")))
assert rows[0]==live, "header mismatch"
assert all(len(r)==len(live) for r in rows), "width"
ids=[r[0] for r in rows[1:]]; assert len(ids)==len(set(ids))
others=[f for f in glob.glob(B+"**/*.csv",recursive=True) if os.path.abspath(f)!=os.path.abspath(new)]
used=set(); names=set(); urls=set()
for f in others:
    try: txt=open(f,encoding="utf-8",errors="ignore").read()
    except: continue
    used|=set(re.findall(r'\b(?:AND|DSK|ADJ|TEC)-\d{3}\b',txt))
for f in glob.glob(B+"PROJECT_CONTROL/APPLICATION_REGISTRY*.csv")+[B+"01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv"]:
    if os.path.abspath(f)==os.path.abspath(new): continue
    for r in csv.DictReader(open(f,encoding="utf-8")):
        for k,v in r.items():
            if k and 'name' in k.lower() and v: names.add(v.strip().lower())
            if k and 'url' in k.lower() and v: urls.add(v.strip().lower())
coll=[i for i in ids if i in used]
nd=[r[1] for r in rows[1:] if r[1].strip().lower() in names]
ud=[r[11] for r in rows[1:] if r[11].strip().lower() in urls and r[11]!="UNKNOWN"]
print("rows",len(rows)-1,"cols",len(live),"collisions",coll,"name dups",nd,"url dups",ud)
print("empty tier reasons",[r[0] for r in rows[1:] if len(r[6])<20])
