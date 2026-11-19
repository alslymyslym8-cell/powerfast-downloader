import sys,re
t=open('/home/claude/project/BEYOND_ADM/08_PRODUCT_REQUIREMENTS/Functional_Requirements.md',encoding='utf-8').read()
for fid in sys.argv[1:]:
    m=re.search(r'^#### '+fid+r' — .*?(?=^#{2,4} )',t,re.S|re.M)
    print(m.group(0) if m else 'NOTFOUND '+fid)
