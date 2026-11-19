import re, sys
en_path, *files = sys.argv[1:]
en = {}
for line in open(en_path, encoding='utf-8'):
    if '=' in line and not line.startswith('#'):
        k, v = line.rstrip('\n').split('=', 1); en[k.strip()] = v
for f in files:
    txt = open(f, encoding='utf-8').read()
    print('=====', f.split('/')[-1])
    seen = []
    for m in re.finditer(r'"([A-Z][A-Z0-9_]{3,})"', txt):
        k = m.group(1)
        if k in en and k not in seen:
            seen.append(k)
            ln = txt[:m.start()].count('\n') + 1
            print(f'{ln}\t{k}\t{en[k]}')
    cfg = sorted(set(re.findall(r'config\.([a-zA-Z0-9]+)', txt)))
    print('config keys:', ' '.join(cfg))
