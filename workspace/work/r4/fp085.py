import csv,io
F='/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv'
rows=list(csv.DictReader(open(F,encoding='utf-8',newline='')))
H=list(rows[0].keys())
B=(" Correction round 4 (Verifier with PR, 2026-11-18), IR4-05, D-085: the 'reconnect' {what} stays class (b) only for reconnecting the user's own network connection (for example re-dialling the user's own router or mobile data after a drop); "
   "using it to obtain a new IP address in order to reset a file host's per-IP waiting time or download limit is excluded (D-084 (1), D-082 (2); A-0451, A-0452, A-0454, B-0728, B-0730) and the product refuses it: no hoster-limit trigger, no IP-change goal, no per-hoster reconnect rule.")
n=0
for r in rows:
    if r['our_id']=='B-0608': r['rationale']+=B.format(what='action'); n+=1
    if r['our_id']=='B-0662': r['rationale']+=B.format(what='script trigger'); n+=1
o=io.StringIO(newline=''); w=csv.DictWriter(o,fieldnames=H,lineterminator='\r\n'); w.writeheader(); w.writerows(rows)
open(F,'w',encoding='utf-8',newline='').write(o.getvalue()); print(n)
