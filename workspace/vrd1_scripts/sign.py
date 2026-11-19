import sys, re, json
path, spec = sys.argv[1], json.load(open(sys.argv[2], encoding='utf-8'))
t = open(path, encoding='utf-8').read()
lines = t.split('\n')
# 1. Verifier field in the Application ID line, and signed line after it
i = next(k for k, l in enumerate(lines) if l.startswith('Application ID:'))
new, n = re.subn(r'Verifier: [^·]*·', 'Verifier: VR-D1 (not an author; D-092(2)) · ', lines[i], count=1)
assert n == 1, 'verifier field'
lines[i] = new
lines.insert(i + 1, '')
lines.insert(i + 2, '**Verifier: VR-D1 (not an author), 2026-11-19 — ' + spec['result'] + '**')
# 2. Review record row
r = next(k for k, l in enumerate(lines) if l.strip() == '## Review record')
k = r + 1
while k < len(lines) and not lines[k].startswith('|'):
    k += 1
while k < len(lines) and lines[k].startswith('|'):
    k += 1
lines.insert(k, spec['row'])
open(path, 'w', encoding='utf-8').write('\n'.join(lines))
print('ok', path, i, k)
