import re,glob,os,json,collections
from bs4 import BeautifulSoup, NavigableString
IDRE=re.compile(r'\b(?:ADM|ODM|TDM|FDM|FLD|TTL|A|B|C|R|N|S|X)-\d{4}\b')
out=[]
for f in sorted(glob.glob('/home/claude/design/project/*.dc.html')):
    ab=os.path.basename(f)[:-8]
    soup=BeautifulSoup(open(f,encoding='utf-8').read(),'lxml')
    for s in soup.find_all(string=IDRE):
        if s.parent.name in ('script','style','title'): continue
        el=s.parent
        txt=el.get_text(' ',strip=True)
        ids=IDRE.findall(str(s))
        is_tag = (not re.search(r'[\u0600-\u06FF]',txt)) and len(txt)<80
        # context: climb until text beyond tag text
        ctx=el.parent; depth=0
        while ctx is not None and len(ctx.get_text(' ',strip=True).replace(txt,'').strip())<3 and depth<6:
            ctx=ctx.parent; depth+=1
        ctxt=ctx.get_text(' ',strip=True) if ctx else ''
        # remove all tags from ctx text
        ctxt_clean=IDRE.sub('',ctxt)
        ctxt_clean=re.sub(r'·\s*R\d\w*\+?','',ctxt_clean)
        ctxt_clean=re.sub(r'\s+',' ',ctxt_clean).strip()
        for i in ids:
            out.append(dict(id=i,artboard=ab,tag_text=txt,is_tag=is_tag,ctx=ctxt_clean[:300],ctx_tag=ctx.name if ctx else '',nids_ctx=len(IDRE.findall(ctxt))))
json.dump(out,open('/home/claude/work/pass2/tags.json','w'),ensure_ascii=False)
c=collections.Counter(o['is_tag'] for o in out); print(len(out),c)
print(len(set(o['id'] for o in out if o['is_tag'])))
for o in out:
    if not o['is_tag']: print('NONTAG',o['artboard'],o['id'],o['tag_text'][:120])
