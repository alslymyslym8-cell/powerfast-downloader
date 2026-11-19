import json, re, sys
loc, *files = sys.argv[1:]
d = json.load(open(loc, encoding='utf-8'))
flat = {}
def walk(x, p=''):
    if isinstance(x, dict):
        for k, v in x.items(): walk(v, p + k + '.')
    else: flat[p[:-1]] = x
walk(d)
for f in files:
    txt = open(f, encoding='utf-8').read()
    print('=====', f.split('/')[-1])
    seen = []
    for m in re.finditer(r"""['"`]((?:settings|common|preferences|task|engine|nat|integration|plugins?|app)\.[A-Za-z0-9_.\-]+)['"`]""", txt):
        k = m.group(1)
        if k in seen: continue
        seen.append(k)
        ln = txt[:m.start()].count('\n') + 1
        v = flat.get(k)
        if v is None:
            # prefix (template) keys
            continue
        print(f'{ln}\t{k}\t{str(v)[:170]}')
