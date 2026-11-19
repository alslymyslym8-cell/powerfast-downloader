import csv, collections, sys
CATS=[("b1a.txt","B1 Link capture and adding downloads"),("b1b.txt","B1 Link capture and adding downloads"),
("b2.txt","B2 Built-in browser"),("b3a.txt","B3 Media and stream download"),("b3b.txt","B3 Media and stream download"),
("b4.txt","B4 Site and content capture"),("b5.txt","B5 Post-download processing"),
("b6.txt","B6 Scheduling and automation"),("b7.txt","B7 Hoster/account and captcha features")]
F={"h":"high","m":"medium","l":"low","b":"blocked"}; S={"c":"confirmed","l":"likely","u":"unverified"}
rows=[];errs=[];seen={}
for fn,cat in CATS:
    for ln,line in enumerate(open(fn,encoding="utf-8"),1):
        line=line.rstrip("\n")
        if not line.strip(): continue
        p=line.split("|")
        if len(p)!=9: errs.append((fn,ln,len(p),line[:80])); continue
        sub,feat,ar,en,found,tier,feas,st,notes=[x.strip() for x in p]
        if tier not in "0123" or feas not in F or st not in S: errs.append((fn,ln,"code",line[:60])); continue
        adm=any(x.strip()=="ADM" for x in found.split(";"))
        if (tier=="0")!=adm: errs.append((fn,ln,"tier/ADM mismatch",feat))
        if feas=="b" and not notes: errs.append((fn,ln,"blocked w/o reason",feat))
        WEAK={"DAP","EagleGet","FlashGet","Internet Download Accelerator","Xunlei"}
        apps={x.strip() for x in found.split(";")}
        if st=="c" and apps<=WEAK:
            st="l"; notes=(notes+"; " if notes else "")+"Third-party source only (Softpedia/Wikipedia/AlternativeTo): rated likely per Board B"
        k=(cat,feat.lower())
        if k in seen: errs.append((fn,ln,"dup",feat))
        seen[k]=1
        rows.append([cat,sub,feat,ar,en,found,"T"+tier,F[feas],S[st],notes])
if errs:
    for e in errs: print("ERR",e)
out="/home/claude/research/baseline_B.csv"
with open(out,"w",encoding="utf-8",newline="") as f:
    w=csv.writer(f,quoting=csv.QUOTE_MINIMAL,lineterminator="\r\n")
    w.writerow("id,category,subcategory,feature_en,description_ar,description_en,found_in,tier,android_feasibility,status,notes".split(","))
    for i,r in enumerate(rows,1): w.writerow(["B-%04d"%i]+r)
# verify
R=list(csv.DictReader(open(out,encoding="utf-8",newline="")))
print("rows",len(R)); 
for col in ("category","tier","status","android_feasibility"):
    print(col,dict(sorted(collections.Counter(r[col] for r in R).items())))
assert all(len(r)==11 and None not in r.values() for r in R)
import re
print("arabic missing:",[r["id"] for r in R if not re.search(r"[؀-ۿ]",r["description_ar"])])
# stats md
ct=collections.defaultdict(collections.Counter); cs=collections.defaultdict(collections.Counter)
for r in R: ct[r["category"]][r["tier"]]+=1; cs[r["category"]][r["status"]]+=1; ct[r["category"]]["f_"+r["android_feasibility"]]+=1
L=["| Category | Rows | T0 | T1 | T2 | T3 | confirmed | likely | unverified | high | medium | low | blocked |","|---|---|---|---|---|---|---|---|---|---|---|---|---|"]
tot=collections.Counter()
for _,c in dict.fromkeys((None,c) for _,c in CATS):
    v=[sum(ct[c][t] for t in ("T0","T1","T2","T3"))]+[ct[c][t] for t in ("T0","T1","T2","T3")]+[cs[c][s] for s in ("confirmed","likely","unverified")]+[ct[c]["f_"+x] for x in ("high","medium","low","blocked")]
    L.append("| "+c+" | "+" | ".join(map(str,v))+" |")
    for i,x in enumerate(v): tot[i]+=x
L.append("| **Total** | "+" | ".join(str(tot[i]) for i in range(12))+" |")
open("stats.md","w",encoding="utf-8").write("\n".join(L)+"\n")
print("\n".join(L))
