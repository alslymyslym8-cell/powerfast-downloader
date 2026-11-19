import re,json,sys
R='/home/claude/research/'
files=['team2_idm_1dm','team3_desktop','team4_android','team5_protocols','team6_media_capture','team7_platform_tech','team8_user_needs','board_A_review','board_B_review','board_C_review']
def split(line):
    s=line.strip()
    if s.startswith('|'): s=s[1:]
    if s.endswith('|'): s=s[:-1]
    cells=re.split(r'(?<!\\)\|',s)
    return [c.strip() for c in cells]
rows=[];tables=[]
for f in files:
    L=open(R+f+'.md',encoding='utf-8').read().split('\n')
    heads=[];hdr=None;tid=None
    i=0
    while i<len(L):
        l=L[i]
        m=re.match(r'^(#+)\s+(.*)',l)
        if m:
            lv=len(m.group(1)); heads=[h for h in heads if h[0]<lv]+[(lv,m.group(2))]
        if l.startswith('|'):
            if hdr is None:
                if i+1<len(L) and re.match(r'^\|[\s:\-|]+\|?\s*$',L[i+1]):
                    hdr=split(l); tid=len(tables); tables.append(dict(file=f,line=i+1,heads=[h[1] for h in heads],hdr=hdr,n=0)); i+=2; continue
                else:
                    hdr=['?']; tid=len(tables); tables.append(dict(file=f,line=i+1,heads=[h[1] for h in heads],hdr=hdr,n=0))
            c=split(l)
            rows.append(dict(file=f,line=i+1,tid=tid,heads=[h[1] for h in heads],hdr=hdr,cells=c)); tables[tid]['n']+=1
        else:
            hdr=None
        i+=1
json.dump(dict(rows=rows,tables=tables),open('parsed.json','w'),ensure_ascii=False)
for t in tables: print(tables.index(t),t['file'],t['line'],t['n'],' > '.join(t['heads'][-2:])[:70],'||',' | '.join(t['hdr'])[:110])
print(len(rows))
