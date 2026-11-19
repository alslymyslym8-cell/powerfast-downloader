exec(open('/home/claude/work/pass2/build.py').read())
rows=json.load(open('/home/claude/work/pass2/rows.json'))
V=json.load(open('/home/claude/work/pass2/valid.json'))
prev=list(PREV.values())
ORDER=['R1a','R1b','R2','R3','R4','R5','R5+','HELD(prop. R1)','HELD(prop. R2)','HELD(prop. R3)','HELD(prop. R4)','LEGAL(prop. R2)','LEGAL(prop. R3)','LEGAL(prop. R4)','UNSCHEDULED(P4)']
def tot(rs):
    uf=[r for r in rs if r['ui_class']=='USER-FACING']
    c=collections.Counter(r['status'] for r in uf)
    return len(rs),len(uf),c['COVERED'],c['PARTLY'],c['MISSING']
def pct(a,b): return f'{100*a/b:.0f}%' if b else '—'
L=[]
A=L.append
A('# Screen–feature coverage audit, pass 2 (feature-id tags vs prioritised features)\n')
A('| Field | Value |\n|---|---|')
A('| Date | 2026-11-18 |')
A('| Inputs | 132 artboards `/home/claude/design/project/*.dc.html` and `canvas.json`; pass 1 `Screen_Feature_Coverage.csv` (2,609 rows); `Feature_Prioritization.csv` read once (2,962 rows, 2,683 with priority P0–P4); `07_FEASIBILITY/Circumvention_Exclusions.md` §3 class (a) |')
A('| Output | `Screen_Feature_Coverage_Pass2.csv` (pass-1 columns + `tag_found`; one row per prioritised feature, 2,683 rows) and this file |')
A('| Method | Python/BeautifulSoup extraction of every feature-id tag (`A-/B-/C-/R-/S-/X-/ADM-/ODM-/TDM-/FDM-/FLD-/TTL-nnnn`, `N-nnn`) with the text of the element it sits on; per-row verdict from the rules below; meaning checked by hand on a stratified random sample and on targeted scans (tag clusters, unavailable/disabled states, English-only rows, circumvention keywords) |')
A('| Status | DRAFT — second-pass audit of mock-ups by an auditor who did not draw them; not a usability review |')
A('\n## Rules used\n')
A('- **USER-FACING / BACKGROUND** as in pass 1 (pass-1 `ui_class` kept). The 95 prioritised rows not in pass 1 (all `S-` rows) were classified here: 69 USER-FACING, 26 BACKGROUND. Four rows were reclassified BACKGROUND → USER-FACING (section 6).')
A('- **COVERED**: a tag for the id exists on an artboard and the element next to it shows that feature in Arabic (a control, a setting row, a status text, a menu item, or a catalogue row with an Arabic description).')
A('- **PARTLY**: (a) the target artboard exists but no tag for the id (includes controls that are drawn but untagged); (b) the tag exists but is on a wrong element, on an element shown as unavailable / not possible, or on an English-only feature-name placeholder.')
A('- **MISSING**: no artboard exists where the feature belongs. Every target screen named NEW in pass 1 now exists, so no row is MISSING in pass 2.')
A('- Releases come from the current `release_phase` (same mapping as pass 1). "Before" figures are the pass-1 CSV as written; "after" figures are this pass. Tags on non-prioritised ids (aliases, umbrella headers) do not count.')
A('\n## 1. Totals by release — before (pass 1) → after (pass 2)\n')
A('| Release | Rows before → after | User-facing | Covered | Partly | Missing | Covered % of user-facing |\n|---|---|---|---|---|---|---|')
def line(name,b,a,bold=False):
    n=f'**{name}**' if bold else name
    A(f'| {n} | {b[0]} → {a[0]} | {b[1]} → {a[1]} | {b[2]} → {a[2]} | {b[3]} → {a[3]} | {b[4]} → {a[4]} | {pct(b[2],b[1])} → {pct(a[2],a[1])} |')
for r in ORDER:
    line(r,tot([x for x in prev if x['release']==r]),tot([x for x in rows if x['release']==r]),r in('R1a','R1b'))
line('R1 (a+b)',tot([x for x in prev if x['release'] in('R1a','R1b')]),tot([x for x in rows if x['release'] in('R1a','R1b')]))
SCH=['R1a','R1b','R2','R3','R4','R5','R5+']
line('Scheduled R1a–R5+',tot([x for x in prev if x['release'] in SCH]),tot([x for x in rows if x['release'] in SCH]))
line('All prioritised rows',tot(prev),tot(rows),True)
A('\nEight rows moved release since pass 1 (B-0579, C-0062, C-0206 R1a → R2; A-0145, A-0239, A-0371, C-0407 R2 → R3; A-0203 R4 → UNSCHEDULED); "before" keeps pass-1 placement. Rows before → after also change because 95 `S-` rows were added and 21 pass-1 rows left the prioritised set (merged, split or excluded).')
A('\n## 2. Totals by release and priority — before → after (user-facing / covered / partly / missing)\n')
A('| Release | Priority | User-facing | Covered | Partly | Missing |\n|---|---|---|---|---|---|')
keys=sorted(set((x['release'],x['priority']) for x in prev)|set((x['release'],x['priority']) for x in rows),key=lambda k:(ORDER.index(k[0]) if k[0] in ORDER else 99,k[1]))
for k in keys:
    b=tot([x for x in prev if (x['release'],x['priority'])==k]); a=tot([x for x in rows if (x['release'],x['priority'])==k])
    A(f'| {k[0]} | {k[1]} | {b[1]} → {a[1]} | {b[2]} → {a[2]} | {b[3]} → {a[3]} | {b[4]} → {a[4]} |')
A('\n| Priority (all releases) | User-facing | Covered | Partly | Missing |\n|---|---|---|---|---|')
for p in ['P0','P1','P2','P3','P4']:
    b=tot([x for x in prev if x['priority']==p]); a=tot([x for x in rows if x['priority']==p])
    A(f'| {p} | {b[1]} → {a[1]} | {b[2]} → {a[2]} | {b[3]} → {a[3]} | {b[4]} → {a[4]} |')
# fidelity
cov=[r for r in rows if r['status']=='COVERED']
fid=collections.Counter('appendix' if 'appendix row only' in r['note'] else ('catalogue' if 'catalogue row' in r['note'] else 'designed') for r in cov)
A('\n### How the covered rows are drawn\n')
A(f'Of {len(cov)} COVERED rows: {fid["designed"]} sit on a drawn control or row in the screen body; {fid["catalogue"]} only on a catalogue-style row (Arabic description, the English feature name, tag and a generic action such as «تنفيذ» or «قيمة ›»); {fid["appendix"]} only in a «يُضاف إلى هذه الشاشة» appendix list. The last two groups name and place the feature but are not a finished control design; they are flagged in the CSV `note`. {sum(1 for r in cov if "generic template" in r["note"])} covered rows use generic template wording («عنصر يفتح نافذة أو ينفّذ إجراء …»).')
A('\n## 3. Sample check of tag meaning and error rate\n')
s=json.load(open('/home/claude/work/pass2/sample.json')); ns=json.load(open('/home/claude/work/pass2/nsample.json'))
A(f'- **Main sample:** {len(s)} tagged prioritised ids, stratified random (seed 20261118) over release × artboard group, 58 strata, proportional allocation with at least one id per stratum. All 10 artboard groups (Settings 64, Browser 32, Core list 25, Other screens 15, Remote/cloud 15, Media 10, Site capture 10, Add flow 9, List variants 5, Torrent 4) and releases R1a 23, R1b 11, R2 44, R3 31, R4 15, HELD 56, LEGAL 2, UNSCHEDULED 7. Each element text was read against `feature_en` (and the raw HTML where the extracted text was thin). Errors: **3 / 189** — ODM-0310 and B-0154 (wrong element), B-0615 (shown as «غير متاح»).')
A(f'- **Supplement for `N-` ids:** the first extraction pass missed `N-nnn` tags (three-digit ids), so R5/R5+ were absent from the main sample; 15 random N tags were added (R2 2, R5 3, R5+ 8, UNSCHEDULED 2). Errors: **6 / 15** — N-113, N-108, N-080, N-038, N-082, N-081 are English-only feature-name rows with no Arabic label or control.')
A('- **Sample error rate: 9 / 204 = 4.4 %** (raw). Weighted by the population (2,137 non-N tag occurrences at 1.6 %, 75 N tag occurrences at 40 %), the estimated error rate over all tags is **≈ 2.9 %**. Errors are concentrated in English-only placeholder rows on the R5/R5+ screens; outside those the rate is 1.6 %.')
A('- **Targeted scans after the sample** (whole population, not sampled): every tag cluster of 3+ ids on one label (17 clusters, 62 ids; mostly legitimate duplicates of one feature from several sources); every tag on an element marked unavailable, not possible, later, blocked or pending counsel; every English-only doubled feature-name row (31). All findings are applied in the CSV and listed in section 5.')
A('\nSample ids judged correct (main sample): '+', '.join(sorted(x['id'] for x in s if x['id'] not in ('ODM-0310','B-0154','B-0615')))+'.')
A('\nN supplement judged correct: '+', '.join(sorted(i for i in ns if i not in ('N-113','N-108','N-080','N-038','N-082','N-081')))+'.')
# still missing
nc=[r for r in rows if r['ui_class']=='USER-FACING' and r['status']!='COVERED']
A(f'\n## 4. User-facing ids still not covered, by the screen they belong on ({len(nc)} ids: {sum(1 for r in nc if r["status"]=="PARTLY")} PARTLY, {sum(1 for r in nc if r["status"]=="MISSING")} MISSING)\n')
dr=[r for r in nc if 'but no feature-id tag' in r['note']]
A(f'Legend: **[T]** = control already drawn on that screen (pass-1 element text found) but carries no feature-id tag — {len(dr)} ids, fixed by adding the tag; **[W]** = tag on a wrong element; **[U]** = shown as unavailable; **[P]** = English-only placeholder; **[N]** = row new since pass 1; no mark = control not drawn. Release shown after the id when not R1a.\n')
g=collections.defaultdict(list)
for r in nc: g[r['artboard'].split(';')[0].strip()].append(r)
def mark(r):
    n=r['note']
    m='T' if 'but no feature-id tag' in n else 'W' if 'WRONG ELEMENT' in n else 'U' if 'UNAVAILABLE' in n else 'P' if 'PLACEHOLDER' in n else 'N' if 'new row' in n else ''
    rr='' if r['release']=='R1a' else f" {r['release']}"
    return f"{r['id']}{(' ['+m+']') if m else ''}{rr}"
def rk(r): return (ORDER.index(r['release']) if r['release'] in ORDER else 99, r['id'])
for ab in sorted(g,key=lambda a:(-sum(1 for r in g[a] if r['release'] in('R1a','R1b')),a)):
    rs=sorted(g[ab],key=rk); r1=sum(1 for r in rs if r['release'] in('R1a','R1b'))
    A(f'- **{ab}** — {len(rs)} ({r1} in R1a/R1b): '+', '.join(mark(r) for r in rs))
A('\n## 5. Ids tagged on a wrong or non-working element\n')
A('| Id | Release | Artboard | Problem |\n|---|---|---|---|')
for r in sorted([r for r in rows if r['tag_found']!='no' and r['status']=='PARTLY'],key=rk):
    A(f"| {r['id']} | {r['release']} | {r['artboard']} | {r['note'].replace('|','/')} |")
A('\nTags on ids that are not prioritised (no effect on totals; may be removed or re-pointed to the surviving id): '+'; '.join(f"{i} ({fp}) on {', '.join(sorted(set(t['artboard'] for t in bytag[i])))}" for i,fp in sorted((i,next(x['priority'] for x in FP if x['our_id']==i)) for i in bytag if next((x['priority'] for x in FP if x['our_id']==i),'')[:1]!='P'))+'.')
A('\n## 6. BACKGROUND verdicts re-checked\n')
A('A random sample of 60 pass-1 BACKGROUND rows (seed 60) was re-read. **3 / 60 (5 %) misclassified**, now USER-FACING and PARTLY: A-0144 Listen for URL update (prompt on ExpiredLink), A-0108 Automatic mirror search (needs a switch and the found-mirror list; AddExpert), B-0292 File name from page title (a user setting, as ODM-0863; SettingsMedia). Outside the sample, TDM-0226 Fullscreen video in browser is tagged on Browser as a user-facing item and was reclassified USER-FACING / COVERED. Six other BACKGROUND rows carry tags on Browser or Scheduler as explanatory list items (B-0196, B-0240, ODM-1096, ODM-1097, ODM-1365, B-0599); they stay BACKGROUND. The other 57 sampled verdicts stand (engine, protocol, format and platform behaviour shown only through generic row state, Details › Why/Log or the add sheet).')
A('\n## 7. Artboard quality spot check\n')
A('Random sample of 20 artboards (seed 77): '+', '.join(V['sample'])+'.')
A('\nChecks: exactly one `<x-dc>…</x-dc>` block; exactly one `<script type="text/x-dc" data-dc-script data-props=…>` after it with a `Component extends DCLogic` class; `data-props` parses as JSON; `$preview` height and width equal the board in `canvas.json`.')
bad=[k for k in V['sample'] if V['all'][k]]
A(f'\n- **Sample: {len(bad)} / 20 invalid** — '+'; '.join(f'{k}.dc.html: {", ".join(V["all"][k])}' for k in bad)+'. In both, `$preview` height matches `canvas.json` but `data-props` ends in `}}}` (one closing brace too many), so `JSON.parse` fails.')
allbad=[k for k,v in V['all'].items() if v]
A(f'- **Same check on all 132 artboards:** {len(allbad)} invalid, all with the same extra brace: '+', '.join(f'{k}.dc.html' for k in allbad)+'. Fix: remove the last `}` in `data-props`. Heights match `canvas.json` on all 132; `<x-dc>` and the script block are present once in all 132.')
A('- Every artboard loads `./support.js`, which is not in `/home/claude/design/project/` (it may be supplied by the canvas runtime; not checked further).')
A('- **Circumvention (Circumvention_Exclusions.md §3, class (a)):** none of the 21 class (a) ids (and no RTF-0005 DPI item) is tagged on any of the 132 artboards, and a keyword scan of all artboards (debrid unlock, captcha solving/OCR, Cloudflare, X-Forwarded-For, TLS fingerprint, peer-ID spoofing, PO token/EJS, watermark removal, IP reconnect, CENC/CDM/DRM) found no class (a) item shown as working. DRM-protected media is shown as refused (Browser, MediaChoice, MediaPlayer, Plugins); captcha items (HosterPrompt) are manual solving only; Cloudflare (SettingsBrowser3) is «حل تحقق Cloudflare بنفسك — لا حلّ آلي»; Scheduler B-0608 says reconnect to bypass site limits is forbidden. Class (c) debrid rows on Accounts2 are shown pending counsel with switches off. One gap: Plugins B-0662 (class (b) script triggers incl. reconnect and captcha) does not repeat the D-085 boundary (own-network reconnect only, no captcha solving) on screen.')
A('\n## 8. What changed since pass 1, in short\n')
b=tot(prev); a=tot(rows)
A(f'- Covered user-facing rows {b[2]} → {a[2]}: the 90 new artboards and the feature-id tags explain most of the rise; pass 1 judged coverage by keyword without tags.')
A(f'- {len(dr)} rows that pass 1 counted COVERED are drawn but untagged on the original 42 boards (mainly AddExpert, AddSheet, Main, TorrentDetails, TorrentAdd, BatchAdd, Details); under the tag rule they are PARTLY until tagged. {sum(1 for r in nc if "not found on" in r["note"])} more pass-1 COVERED rows have neither a tag nor their pass-1 element text on the board.')
A('- MISSING fell to 0 because every screen pass 1 asked for now exists; the remaining work is PARTLY (draw or tag on an existing board).')
A('- Known limits: meaning was checked on a sample plus targeted scans, not on all 2,142 tagged ids; the extracted element text is the nearest label, so a tag placed between two rows may read against the wrong one (checked in the raw HTML for every doubtful sample item).')
open('/home/claude/project/BEYOND_ADM/11_UI_UX/Screen_Feature_Coverage_Pass2.md','w',encoding='utf-8').write('\n'.join(L)+'\n')
print(tot(prev),tot(rows)); 
for r in ['R1a','R1b']: print(r,tot([x for x in prev if x['release']==r]),tot([x for x in rows if x['release']==r]))
print(len(nc))
