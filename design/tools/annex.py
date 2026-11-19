import csv,re,html,math,sys
P="/home/claude/design/project"
MINE=["FilterSort","Settings","SettingsExpert","SiteProfiles","Vault","Readiness","Help","Updates","More","VisitMode","OfflineShare","Sneakernet","FamilyProfiles","PhoneUpdate","CopiedLink","WidgetTiles","Overlay","ListExpert","Tablet","TV","ListDark","ListEnglish","ListLargeText"]
cov=[r for r in csv.DictReader(open("/home/claude/project/BEYOND_ADM/11_UI_UX/Screen_Feature_Coverage.csv",encoding="utf-8")) if r["ui_class"]=="USER-FACING"]
mas={r["id"]:r for r in csv.DictReader(open("/home/claude/out/baseline_master.csv",encoding="utf-8-sig"))}
E=html.escape
def short(t,n):
    t=re.sub(r"\s+"," ",t or "").strip()
    return t if len(t)<=n else t[:n-1].rstrip()+"…"
SW=lambda: '<span aria-hidden="true" style="width: 44px; height: 26px; border-radius: 13px; background: #C9D1D8; display: inline-flex; align-items: center; padding: 3px; box-sizing: border-box; flex-shrink: 0"><span style="width: 20px; height: 20px; border-radius: 10px; background: #FFFFFF"></span></span>'
def tag(i): return f'<span style="font-size: 11px; color: #5E6A75; background: #EEF1F4; border-radius: 6px; padding: 2px 6px; font-family: ui-monospace, monospace" dir="ltr">{E(i)}</span>'
def ctrl(fe):
    f=fe.lower()
    if re.search(r"toggle|enable|disable|on/off|switch|option|allow|show|hide|auto|remember|use |keep|block",f): return "switch"
    if re.search(r"select|choose|mode|type|format|language|theme|order|sort|default",f): return "choice"
    if re.search(r"button|action|open|export|import|share|test|run|check|clear|delete|reset|add|create|scan|copy|send",f): return "button"
    return "value"
done={}
for name in MINE:
    fn=f"{P}/{name}.dc.html"; s=open(fn,encoding="utf-8").read()
    if "data-annex=" in s: print(name,"already annexed"); continue
    rows=[r for r in cov if r["artboard"]==name]
    if not rows: continue
    part=[r for r in rows if r["status"]=="PARTLY"]; covd=[r for r in rows if r["status"]=="COVERED"]
    m=re.search(r'"\$preview"\s*:\s*\{\s*"width"\s*:\s*(\d+)\s*,\s*"height"\s*:\s*(\d+)\s*\}',s)
    W,H=int(m.group(1)),int(m.group(2))
    wide=W>=1000; cols=3 if wide else 1
    pad=16 if not wide else 32
    blocks=[]
    blocks.append(f'<header style="display: flex; flex-direction: column; gap: 4px"><h2 style="margin: 0; font-size: 18px; font-weight: 700; color: #15202B">ملحق هذه الشاشة: كل الميزات المرتبطة بها</h2><p style="margin: 0; font-size: 13px; color: #4A5560">الجزء الأول: عناصر مرسومة أعلاه مع رقم الميزة. الجزء الثاني: عناصر تُضاف إلى هذه الشاشة. الإصدار مذكور عندما لا يكون 1a.</p></header>')
    if covd:
        items=[]
        for r in covd:
            el=short(r["element"],70) or short(r["feature_en"],70)
            items.append(f'<li style="display: flex; align-items: center; justify-content: space-between; gap: 8px; background: #FFFFFF; border: 1px solid #E3E6EA; border-radius: 10px; padding: 8px 10px; font-size: 13px; color: #15202B"><span style="min-width: 0">{E(el)}</span>{tag(r["id"])}</li>')
        g=f"display: grid; grid-template-columns: repeat({cols}, minmax(0, 1fr)); gap: 8px"
        blocks.append(f'<section style="display: flex; flex-direction: column; gap: 8px"><h3 style="margin: 0; font-size: 15px; font-weight: 700">مرسوم أعلاه ({len(covd)})</h3><ul style="list-style: none; margin: 0; padding: 0; {g}">{"".join(items)}</ul></section>')
    if part:
        items=[]
        for r in part:
            mr=mas.get(r["id"],{})
            ar=short(mr.get("description_ar",""),120) or short(r["feature_en"],90)
            en=short(r["feature_en"] or mr.get("feature_en",""),90)
            rel=r["release"]
            rtag="" if rel in ("R1a","") else f'<span style="font-size: 11px; color: #0B5F86; background: #E7F0F6; border-radius: 6px; padding: 2px 6px">{E(rel)}</span>'
            k=ctrl(en)
            if k=="switch": c=SW()
            elif k=="button": c='<button style="height: 44px; padding: 0 12px; border: 1px solid #B9C3CC; border-radius: 10px; background: #FFFFFF; color: #15202B; font: inherit; font-size: 13px; font-weight: 600; flex-shrink: 0">تنفيذ</button>'
            elif k=="choice": c='<span style="font-size: 13px; color: #0B5F86; font-weight: 600; flex-shrink: 0">اختيار ›</span>'
            else: c='<span style="font-size: 13px; color: #0B5F86; font-weight: 600; flex-shrink: 0">قيمة ›</span>'
            items.append(f'<li style="display: flex; align-items: center; gap: 10px; background: #FFFFFF; border: 1px solid #E3E6EA; border-radius: 12px; padding: 10px 12px; min-height: 64px; box-sizing: border-box"><div style="flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 3px"><span style="font-size: 14px; font-weight: 600; color: #15202B">{E(ar)}</span><span style="font-size: 12px; color: #4A5560" dir="ltr">{E(en)}</span><span style="display: flex; gap: 6px; flex-wrap: wrap">{tag(r["id"])}{rtag}</span></div>{c}</li>')
        g=f"display: grid; grid-template-columns: repeat({cols}, minmax(0, 1fr)); gap: 8px"
        blocks.append(f'<section style="display: flex; flex-direction: column; gap: 8px"><h3 style="margin: 0; font-size: 15px; font-weight: 700">يُضاف إلى هذه الشاشة ({len(part)})</h3><ul style="list-style: none; margin: 0; padding: 0; {g}">{"".join(items)}</ul></section>')
    # height estimate
    if wide:
        hc=math.ceil(len(covd)/3)*52; hp=math.ceil(len(part)/3)*150
    else:
        hc=sum(36+18*math.ceil(len(short(r["element"],70) or "x")/40) for r in covd)
        hp=sum(40+22*math.ceil(len(short(mas.get(r["id"],{}).get("description_ar",""),120) or "x")/34)+18*math.ceil(len(r["feature_en"][:90])/44)+30 for r in part)
    annexH=120+ (60+hc if covd else 0) + (60+hp if part else 0) + 60
    annexH=int(math.ceil(annexH/10)*10)
    NH=H+annexH
    # wrap
    i=s.find("</helmet>"); j=s.find("<div",i); e=s.find(">",j)
    root=s[j:e+1]
    newroot=root.replace('style="','style="flex-shrink: 0; ',1)
    outer=f'<div data-annex="1" style="width: {W}px; height: {NH}px; box-sizing: border-box; display: flex; flex-direction: column; background: #E9ECEF; font-family: \'IBM Plex Sans Arabic\', system-ui, sans-serif; color: #15202B">\n'
    annex=f'\n<div dir="rtl" style="flex: 1; box-sizing: border-box; padding: 24px {pad}px; display: flex; flex-direction: column; gap: 16px; border-top: 4px dashed #B9C3CC">\n'+"\n".join(blocks)+'\n</div>\n</div>\n'
    k=s.rfind("</x-dc>")
    s2=s[:j]+outer+newroot+s[e+1:k]+annex+s[k:]
    old=m.group(0); new=f'"$preview":{{"width":{W},"height":{NH}}}'
    assert s2.count(old)==1
    s2=s2.replace(old,new)
    open(fn,"w",encoding="utf-8").write(s2)
    done[name]=(W,NH,len(covd),len(part))
for k,v in done.items(): print(k,v)
