"""Automatic part of the signature sourcing check (review D105 H-1, second review R2-M1).

Usage: python3 check_sources.py <file/file magic/Magdir dir> <tika.json> <signatures.csv>

  Magdir     magic/Magdir of https://github.com/file/file at bbffb78dc8d764a707aa20f5c7a3b74c40c2b27c
  tika.json  tika-mimetypes.xml of apache/tika at 6ef8f501b1610fcb36d275332d2337e3113de74d, parsed to
             {mime: {"magic": [{"rules": [{"type", "offset", "value", "mask", "and": [...]}]}]}}

A rule is covered when ONE source entry asserts every byte of every clause at the same offset along one
path of tests (a libmagic test with its parent tests, or a Tika match with its enclosing matches).
Bytes credited from two unrelated entries do not count. The check does not parse regex, masked numeric,
indirect or relative tests; rules it cannot cover were read by hand and are recorded in sig_sources.py
with the exact lines. It prints, for every rule, the class recorded in sig_sources.py and whether the
automatic check covers it, and fails if a rule recorded as class F is covered (it should be re-read)."""
# Per-entry sourcing check: a rule is covered by ONE source entry (a libmagic level-0 test with its
# continuation lines, or one Tika mime-type) when every clause byte is asserted by that entry at the same offset.
import os, re, json, sys, csv
MAGDIR = sys.argv[1]; TIKA = json.load(open(sys.argv[2])); SIGS = sys.argv[3]

def unescape(s):
    out = bytearray(); i = 0
    while i < len(s):
        c = s[i]
        if c == '\\' and i + 1 < len(s):
            d = s[i + 1]
            if d == 'x':
                m = re.match(r'[0-9a-fA-F]{1,2}', s[i + 2:i + 4])
                if m:
                    out.append(int(m.group(0), 16)); i += 2 + len(m.group(0)); continue
            m = re.match(r'[0-7]{1,3}', s[i + 1:])
            if m:
                out.append(int(m.group(0), 8) & 255); i += 1 + len(m.group(0)); continue
            out.extend({'n': b'\n', 'r': b'\r', 't': b'\t', 'b': b'\b', 'f': b'\f', 'v': b'\v', 'a': b'\a'}.get(d, d.encode('latin-1', 'replace'))); i += 2; continue
        out.extend(c.encode('latin-1', 'replace')); i += 1
    return bytes(out)

NUM = {'byte': (1, 'big'), 'beshort': (2, 'big'), 'leshort': (2, 'little'), 'belong': (4, 'big'), 'lelong': (4, 'little'),
       'bequad': (8, 'big'), 'lequad': (8, 'little')}
# entries: list of dict(origin, desc, asserts=[(lo,hi,bytes,lineno,text)])
ENTRIES = []
def split_line(line):
    # offset, type, value (value may contain escaped spaces), rest
    m = re.match(r'^(>*)(\S+)\s+(\S+)\s+((?:\\.|[^\\\s])+)\s*(.*)$', line.rstrip('\n'))
    return m
for fn in sorted(os.listdir(MAGDIR)):
    cur = None
    for ln, line in enumerate(open(os.path.join(MAGDIR, fn), encoding='latin-1'), 1):
        if not line.strip() or line.startswith('#') or line.startswith('!:'):
            continue
        m = split_line(line)
        if not m:
            continue
        lvl, offs, typ, val, desc = len(m.group(1)), m.group(2), m.group(3), m.group(4), m.group(5)
        if lvl == 0:
            cur = {'origin': 'libmagic:Magdir/%s:%d' % (fn, ln), 'desc': desc.strip(), 'asserts': [], 'descs': [], 'file': fn}
            ENTRIES.append(cur); stack = {}
        if cur is None:
            continue
        node = {'lvl': lvl, 'parent': stack.get(lvl - 1), 'a': None, 'ln': ln, 'txt': line.rstrip(), 'desc': desc.strip()}
        stack[lvl] = node
        for k in [k for k in stack if k > lvl]: del stack[k]
        cur.setdefault('nodes', []).append(node)
        if desc.strip(): cur['descs'].append(desc.strip())
        try:
            off = int(offs, 16) if offs.lower().startswith('0x') else int(offs, 10)
        except ValueError:
            continue  # relative (&) or indirect offsets are not used
        base = typ.split('/')[0]
        if '&' in base:
            continue  # masked numeric: not used
        unsigned = base[1:] if base.startswith('u') and base[1:] in NUM else base
        b = None; hi = off
        if base == 'string':
            if val in ('x',) or val[0] in '<>!' :
                continue
            b = unescape(val[1:] if val.startswith('=') else val)
        elif base == 'search':
            rng = typ.split('/')[1] if '/' in typ else '0'
            try: n = int(rng, 16) if rng.lower().startswith('0x') else int(re.match(r'\d+', rng).group(0))
            except Exception: n = 0
            b = unescape(val); hi = off + n
        elif unsigned in NUM and re.fullmatch(r'=?(0x[0-9a-fA-F]+|\d+)', val):
            n, order = NUM[unsigned]
            vv = val.lstrip('=')
            try: b = (int(vv, 16) if vv.lower().startswith('0x') else int(vv, 10)).to_bytes(n, order)
            except (OverflowError, ValueError): b = None
        if b:
            node['a'] = (off, hi, b)

def tika_value(lo, r, v, t):
    b = None
    if lo is not None and not r.get('mask'):
        if v.startswith('0x') and re.fullmatch(r'0x[0-9a-fA-F]+', v) and len(v) % 2 == 0 and t in ('string', 'big32', 'big16', 'byte', 'unicodeLE', 'unicodeBE'):
            b = bytes.fromhex(v[2:])
        elif t == 'string':
            b = unescape(v)
        elif t in ('little32', 'little16') and re.fullmatch(r'0x[0-9a-fA-F]+', v):
            b = int(v, 16).to_bytes(4 if t == 'little32' else 2, 'little')
        elif t in ('big32', 'big16') and re.fullmatch(r'\d+', v):
            b = int(v).to_bytes(4 if t == 'big32' else 2, 'big')
        elif t in ('little32', 'little16') and re.fullmatch(r'\d+', v):
            b = int(v).to_bytes(4 if t == 'little32' else 2, 'little')
    return b

def tika_rules(rules, acc, parent=None, mt=''):
    for r in rules:
        v = r.get('value') or ''; t = r.get('type') or 'string'
        off = (r.get('offset') or '0').split(':')
        try: lo = int(off[0]); hi = int(off[-1])
        except ValueError: lo = None
        b = None
        try:
            b = tika_value(lo, r, v, t)
        except (OverflowError, ValueError):
            b = None
        if False:
            if v.startswith('0x') and re.fullmatch(r'0x[0-9a-fA-F]+', v) and len(v) % 2 == 0 and t in ('string', 'big32', 'big16', 'byte', 'unicodeLE', 'unicodeBE'):
                b = bytes.fromhex(v[2:])
            elif t == 'string':
                b = unescape(v)
            elif t in ('little32', 'little16') and re.fullmatch(r'0x[0-9a-fA-F]+', v):
                b = int(v, 16).to_bytes(4 if t == 'little32' else 2, 'little')
            elif t in ('big32', 'big16') and re.fullmatch(r'\d+', v):
                b = int(v).to_bytes(4 if t == 'big32' else 2, 'big')
            elif t in ('little32', 'little16') and re.fullmatch(r'\d+', v):
                b = int(v).to_bytes(4 if t == 'little32' else 2, 'little')
        node = {'parent': parent, 'a': (lo, hi, b) if b else None, 'ln': 0, 'txt': '<match value="%s" type="%s" offset="%s"/>' % (v, t, r.get('offset')), 'desc': ''}
        acc.append(node)
        tika_rules(r.get('and', []), acc, node, mt)
for mt, e in TIKA.items():
    acc = []
    for mg in e['magic']:
        tika_rules(mg['rules'], acc)
    if acc:
        ENTRIES.append({'origin': 'tika:%s' % mt, 'desc': e.get('comment') or '', 'nodes': acc, 'descs': []})

def parse_clause(c):
    m = re.match(r'^(-?\d+)(?:-(\d+))?:([0-9A-Fa-f?]+)(?:/([0-9A-Fa-f]+))?$', c.strip())
    tail = m.group(1).startswith('-')
    lo = int(m.group(1)); hi = int(m.group(2)) if m.group(2) else lo
    hx = m.group(3); pat = [None if hx[i:i+2] == '??' else int(hx[i:i+2], 16) for i in range(0, len(hx), 2)]
    mask = bytes.fromhex(m.group(4)) if m.group(4) else None
    return lo, hi, pat, mask, tail

def path(node):
    out = []
    while node is not None:
        out.append(node); node = node['parent']
    return out

def clause_covered(p, cl):
    lo, hi, pat, mask, tail = cl
    used = []
    asserts = [(n['a'], n) for n in p if n['a']]
    if lo == hi:
        for i, pb in enumerate(pat):
            if pb is None: continue
            pos = lo + i; ok = False
            for (alo, ahi, b), n in asserts:
                if alo != ahi: continue
                k = pos - alo
                if 0 <= k < len(b) and ((mask and (b[k] & mask[i]) == pb) or (not mask and b[k] == pb)):
                    ok = True
                    if n not in used: used.append(n)
                    break
            if not ok: return None
        return used
    if None in pat: return None
    pb = bytes(pat)
    for (alo, ahi, b), n in asserts:
        k = b.find(pb)
        if k >= 0 and alo + k <= hi and ahi + k >= lo:
            return [n]
    return None

def check(clauses_text):
    cls = [parse_clause(c) for c in clauses_text.split('&')]
    full = []
    for e in ENTRIES:
        best = None
        for n in e['nodes']:
            if not n['a']: continue
            p = path(n)
            res = [clause_covered(p, c) for c in cls]
            if all(r is not None for r in res):
                used = []
                for r in res:
                    for x in r:
                        if x not in used: used.append(x)
                if n not in used: continue  # the deepest line must contribute
                used.sort(key=lambda x: x['ln'])
                descs = [x['desc'] for x in reversed(path(n)) if x['desc']]
                full.append((e, used, descs))
    return full, []

if __name__ == '__main__':
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from sig_sources import SIG_SOURCES
    rows = [r for r in csv.reader(l for l in open(SIGS) if not l.startswith('#'))][1:]
    covered = 0; bad = []
    for r in rows:
        full, _ = check(r[2])
        cls, src = SIG_SOURCES[r[0]]
        refs = sorted(set(e['origin'] for e, used, descs in full))
        covered += 1 if refs else 0
        print('%-24s %s %-9s %s' % (r[0], cls, 'covered' if refs else 'by-hand' if cls != 'F' else 'unsourced', ' | '.join(refs[:3])))
        if cls == 'F' and refs and r[0] not in ('cur',):  # cur: the only covering entry is Lotus 1-2-3, an unrelated format
            bad.append(r[0])
    print('%d rules; %d covered automatically; class F: %d' % (len(rows), covered, sum(1 for v in SIG_SOURCES.values() if v[0] == 'F')))
    if bad:
        sys.exit('class F rules covered by one source entry (re-read them): %s' % ', '.join(bad))
