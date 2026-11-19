import sys, json, re
P = "/home/claude/design/project/"

REL = {"R1a": None, "R1b": "الإصدار ١ب", "R2": "الإصدار ٢", "R3": "الإصدار ٣", "R4": "الإصدار ٤", "R5": "الإصدار ٥", "R5+": "بعد الإصدار ٥", "HELD": "بانتظار تأكيد 1DM", "UNSCHEDULED": "غير مجدول"}
import csv
RELMAP = {}
for _r in csv.DictReader(open("/home/claude/project/BEYOND_ADM/11_UI_UX/Screen_Feature_Coverage.csv", encoding="utf-8-sig")):
    _v = _r["release"]
    if _v.startswith("HELD"): _v = "HELD"
    elif _v.startswith("UNSCHED"): _v = "UNSCHEDULED"
    RELMAP[_r["id"]] = _v
USED = []
def norm(item):
    # (id, label, effect, kind, val) -> (label, effect, kind, val, rel, id)
    fid, label, effect, kind, val = item
    ids = [x.strip() for x in fid.split(",") if x.strip()]
    rel = RELMAP.get(ids[0], "R1a") if ids else "R1a"
    USED.extend(ids)
    return (label, effect, kind, val, rel, ids)

HEAD = '''<!doctype html>
<html lang="ar" dir="rtl">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=IBM+Plex+Sans+Arabic:wght@400;500;600;700&amp;display=swap" rel="stylesheet">
<style>
body{{margin:0}}
a{{color:#0B5F86}}a:hover{{color:#084766}}
</style>
</helmet>
<div dir="rtl" style="width: 390px; height: {h}px; box-sizing: border-box; background: #F5F6F8; font-family: 'IBM Plex Sans Arabic', system-ui, sans-serif; color: #15202B; display: flex; flex-direction: column">
<header style="background: #FFFFFF; padding: 12px 8px 12px 16px; display: flex; flex-direction: column; gap: 10px; border-bottom: 1px solid #E3E6EA">
<div style="display: flex; align-items: center; gap: 4px">
<a href="SettingsExpert.dc.html" aria-label="رجوع إلى الإعدادات" style="width: 44px; height: 44px; display: flex; align-items: center; justify-content: center; border-radius: 12px"><svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="#15202B" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M5 12h14M13 6l6 6-6 6"/></svg></a>
<h1 style="margin: 0; font-size: 20px; font-weight: 700; flex: 1">{group}</h1>
<span style="display: inline-flex; align-items: center; gap: 4px; padding: 4px 10px; border-radius: 999px; background: #F0ECF7; color: #4B3373; font-size: 13px; font-weight: 600">الوضع المتقدم</span>
</div>
<div style="padding-inline-start: 8px">
<label for="{sid}" style="position: absolute; width: 1px; height: 1px; overflow: hidden; clip: rect(0 0 0 0)">بحث في كل الإعدادات</label>
<input id="{sid}" type="search" placeholder="ابحث في كل الإعدادات…" style="width: 100%; box-sizing: border-box; height: 44px; border: 1px solid #B9C3CC; border-radius: 12px; padding: 0 12px; font: inherit; font-size: 15px; background: #FFFFFF; color: #15202B">
</div>
{intro}</header>
<main style="flex: 1; padding: 12px; display: flex; flex-direction: column; gap: 12px">
'''

TAIL = '''</main>
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":390,"height":{h}}}}}'>
class Component extends DCLogic {{
renderVals() {{
return {{}};
}}
}}
</script>
</body>
</html>
'''

CHEV = '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#4A5560" stroke-width="2" stroke-linecap="round" aria-hidden="true"><path d="M15 6l-6 6 6 6"/></svg>'

def idtag(ids):
    return "".join(f'<span dir="ltr" style="display: inline-flex; padding: 0 6px; border-radius: 6px; background: #F1F3F5; color: #4A5560; font-size: 10px; font-family: ui-monospace, monospace; margin-inline-start: 6px; vertical-align: middle">{i}</span>' for i in ids)

def chip(rel):
    t = REL.get(rel)
    if not t:
        return ""
    return f'<span style="display: inline-flex; padding: 1px 8px; border-radius: 999px; background: #EEF1F4; color: #33404C; font-size: 11px; font-weight: 600; margin-inline-start: 6px; vertical-align: middle">{t}</span>'

def row(item, last):
    label, effect, kind, val, rel, ids = norm(item)
    border = "" if last else " border-bottom: 1px solid #EEF1F4;"
    lab_color = "#4A5560" if kind == "na" else "#15202B"
    text = f'<span style="flex: 1; min-width: 0; display: flex; flex-direction: column"><span style="font-size: 15px; color: {lab_color}">{label}{chip(rel)}{idtag(ids)}</span><span style="font-size: 12px; color: #4A5560">{effect}</span></span>'
    if kind == "sw":
        on = val
        ctl = f'<label style="display: inline-flex; align-items: center; gap: 6px; min-height: 44px; flex-shrink: 0"><input type="checkbox"{" checked" if on else ""} aria-label="{re.sub("<[^>]+>","",label)}" style="width: 22px; height: 22px; accent-color: #0B5F86"><span style="font-size: 14px">{"مفعّل" if on else "معطّل"}</span></label>'
        return f'<div style="display: flex; align-items: center; gap: 10px; padding: 10px 14px; min-height: 56px;{border}">{text}{ctl}</div>'
    if kind == "val":
        ctl = f'<span style="font-size: 15px; font-weight: 600; flex-shrink: 0; max-width: 130px; text-align: end">{val}</span>'
        return f'<div style="display: flex; align-items: center; gap: 10px; padding: 10px 14px; min-height: 56px;{border}">{text}{ctl}</div>'
    if kind in ("ch", "act"):
        color = "#0B5F86" if kind == "act" else "#15202B"
        ctl = f'<span style="display: inline-flex; align-items: center; gap: 2px; font-size: 14px; font-weight: 600; color: {color}; flex-shrink: 0; max-width: 140px; text-align: end">{val}{CHEV}</span>'
        return f'<a href="#" style="display: flex; align-items: center; gap: 10px; padding: 10px 14px; min-height: 56px; text-decoration: none; color: inherit;{border}">{text}{ctl}</a>'
    if kind == "danger":
        return f'<div style="padding: 10px 14px; min-height: 56px; display: flex; align-items: center; flex-wrap: wrap; gap: 6px;{border}">{idtag(ids)}<button style="height: 44px; padding: 0 14px; border: 1px solid #C9473B; border-radius: 12px; background: #FFFFFF; color: #8E2116; font: inherit; font-size: 14px; font-weight: 600">{label}</button><span style="font-size: 12px; color: #4A5560; margin-inline-start: 10px; flex: 1">{effect}</span></div>'
    if kind == "na":
        ctl = '<span style="display: inline-flex; align-items: center; gap: 4px; padding: 4px 10px; border-radius: 999px; background: #EEF1F4; color: #33404C; font-size: 12px; font-weight: 600; flex-shrink: 0"><svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="#33404C" stroke-width="2.4" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M6 6l12 12"/></svg>غير متاح</span>'
        return f'<div style="display: flex; align-items: center; gap: 10px; padding: 10px 14px; min-height: 56px;{border}">{text}{ctl}</div>'
    raise ValueError(kind)

def build(fname, group, title, sections, intro=""):
    n = 0
    h = 190 + (70 if intro else 0)
    body = []
    for sec_title, items in sections:
        body.append('<section style="background: #FFFFFF; border-radius: 16px; border: 1px solid #E3E6EA; display: flex; flex-direction: column">')
        body.append(f'<h2 style="margin: 0; padding: 12px 14px 4px; font-size: 13px; font-weight: 700; color: #4A5560">{sec_title}</h2>')
        h += 48
        for i, it in enumerate(items):
            body.append(row(it, i == len(items) - 1))
            n += 1
            elen = len(re.sub("<[^>]+>", "", it[2]))
            nid = len([x for x in it[0].split(",") if x.strip()])
            llen = len(re.sub("<[^>]+>", "", it[1])) + 14 + 9 * nid
            extra = 0
            if elen > 34: extra += 17 * ((elen - 1) // 34)
            if llen > 26: extra += 22 * ((llen - 1) // 26)
            h += 62 + extra
        body.append('</section>')
        h += 12
    h = int(h + 40)
    sid = "s_" + fname.split(".")[0].lower()
    intro_html = f'<p style="margin: 0; padding: 0 8px; font-size: 12px; color: #4A5560">{intro}</p>\n' if intro else ""
    html = HEAD.format(title=title, h=h, group=group, sid=sid, intro=intro_html) + "\n".join(body) + "\n" + TAIL.format(h=h)
    open(P + fname, "w", encoding="utf-8").write(html)
    return fname, h, n

def est_section(items):
    h = 60
    for it in items:
        elen = len(re.sub("<[^>]+>", "", it[2]))
        nid = len([x for x in it[0].split(",") if x.strip()])
        llen = len(re.sub("<[^>]+>", "", it[1])) + 14 + 9 * nid
        extra = 0
        if elen > 34: extra += 17 * ((elen - 1) // 34)
        if llen > 26: extra += 22 * ((llen - 1) // 26)
        h += 62 + extra
    return h

def build_split(base, group, title, sections, limit=3700, intro=""):
    parts, cur, ch = [], [], 230
    for sec in sections:
        e = est_section(sec[1])
        if cur and ch + e > limit:
            parts.append(cur); cur, ch = [], 230
        cur.append(sec); ch += e
    if cur: parts.append(cur)
    res = []
    nums = "١٢٣٤٥"
    for i, p in enumerate(parts):
        fn = f"{base}.dc.html" if i == 0 else f"{base}{i+1}.dc.html"
        g = group if len(parts) == 1 else f"{group} ({nums[i]}/{nums[len(parts)-1]})"
        res.append(build(fn, g, f"{title}" + ("" if len(parts) == 1 else f" ({i+1})"), p, intro if i == 0 else ""))
    return res
