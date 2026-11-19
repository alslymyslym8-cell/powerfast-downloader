import sys


def apply(path, pairs, appends=None):
    s = open(path, encoding='utf-8').read()
    missing = [a[:80] for a, b in pairs if a not in s]
    if missing:
        print('MISSING:', *missing, sep='\n  ')
        sys.exit(1)
    for a, b in pairs:
        s = s.replace(a, b)
    if appends:
        s = s.rstrip('\n') + '\n' + appends
    open(path, 'w', encoding='utf-8').write(s)
    print('ok', path, len(pairs), 'replacements')
