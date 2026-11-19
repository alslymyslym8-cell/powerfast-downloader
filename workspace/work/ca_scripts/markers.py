import re,glob,sys
root='/home/claude/project/BEYOND_ADM/'
files=glob.glob(root+'09_SYSTEM_ARCHITECTURE/**/*.md',recursive=True)+glob.glob(root+'11_UI_UX/*.md')+glob.glob(root+'13_ROADMAP/*.md')
tot={}
for f in files:
    t=open(f).read(); n=0
    def r1(m):
        global n
        return 'approved by sponsor ruling D-078 (overnight decision %s'%m.group(1)
    t2,k1=re.subn(r'(?<!")provisional — overnight decision (OD-\d) awaiting the sponsor',lambda m:'overnight decision %s, approved by sponsor ruling D-078'%m.group(1),t)
    t2,k2=re.subn(r'(?<!")provisional — overnight decisions? awaiting the sponsor','approved by sponsor ruling D-078',t2)
    t2,k3=re.subn(r'D-075, pending sponsor review','D-075, approved by sponsor ruling D-078',t2)
    t2,k4=re.subn(r'D-075, pending spon(sor revi(ew)?)?','D-075, approved by sponsor ruling D-078',t2)
    if t2!=t:
        open(f,'w').write(t2); tot[f.replace(root,'')]=(k1,k2,k3,k4)
for k,v in tot.items(): print(k,v)
