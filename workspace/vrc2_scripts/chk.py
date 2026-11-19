import re,sys,html
dossier=sys.argv[1]; files=sys.argv[2:]
txt=""
for f in files:
    t=open(f,encoding='utf-8',errors='replace').read()
    txt+=html.unescape(t)
norm=lambda x: re.sub(r'\s+',' ',x.lower().replace('’',"'").replace('&amp;','&'))
T=norm(txt)
d=open(dossier,encoding='utf-8').read()
quotes=set(re.findall(r'"([^"\n]{4,160})"',d))
ticks=set(re.findall(r'`([a-z_][a-z0-9_/]{2,60})`',d))
miss_q=[q for q in sorted(quotes) if norm(q) not in T]
miss_t=[k for k in sorted(ticks) if k.lower() not in T]
print("quotes",len(quotes),"missing",len(miss_q))
for q in miss_q: print("  Q:",q)
print("keys",len(ticks),"missing",len(miss_t))
for k in miss_t: print("  K:",k)
