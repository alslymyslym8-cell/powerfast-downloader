# -*- coding: utf-8 -*-
"""H-1 fix: per-rule primary-source check of the 470 :discovery signature rules (92ad0de) against
(a) Apache Tika tika-mimetypes.xml (SRC-01001, verbatim) and (b) libmagic magic/Magdir of file/file
@bbffb78 (SRC-01076, verbatim; BSD-2-Clause-style COPYING read, SRC for 'file').
A clause OFFSET:HEX is SOURCED when a source rule at offset o carries bytes v with v[n-o:n-o+len(b)] == b
(the clause lies inside the source pattern; masks ignored). A rule is SOURCED only if every clause is.
Output: tools/_sig_sourcing.json and ../DISCOVERY_SIGNATURE_SOURCING_D105.csv (for the :discovery owner)."""
import os, re, json, sys, csv
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import M, wcsv
import align as A
S = M + 'tools/src_snapshots/'
TIKA = json.load(open(S + 'tika.json'))

def unescape(s):
    out = bytearray(); i = 0
    while i < len(s):
        c = s[i]
        if c == '\\' and i + 1 < len(s):
            d = s[i + 1]
            if d == 'x' and re.match(r'[0-9a-fA-F]{2}', s[i + 2:i + 4]):
                out.append(int(s[i + 2:i + 4], 16)); i += 4; continue
            m = re.match(r'[0-7]{1,3}', s[i + 1:])
            if m:
                out.append(int(m.group(0), 8) & 255); i += 1 + len(m.group(0)); continue
            out.extend({'n': b'\n', 'r': b'\r', 't': b'\t', '0': b'\0', 'b': b'\b', 'f': b'\f', 'v': b'\v', 'a': b'\a'}.get(d, d.encode('latin-1', 'replace'))); i += 2; continue
        out.extend(c.encode('latin-1', 'replace')); i += 1
    return bytes(out)

SRC = []  # (lo, hi, bytes, origin)
def tika_rules(rules, mime):
    for r in rules:
        v = r.get('value') or ''
        t = r.get('type') or 'string'
        off = (r.get('offset') or '0').split(':')
        try:
            lo = int(off[0]); hi = int(off[-1])
        except ValueError:
            continue
        b = None
        if v.startswith('0x') and re.fullmatch(r'0x[0-9a-fA-F]+', v) and len(v) % 2 == 0:
            b = bytes.fromhex(v[2:])
        elif t in ('string', 'stringignorecase', 'unicodeLE'):
            b = unescape(v)
        if b:
            SRC.append((lo, hi, b, 'Tika %s' % mime))
        tika_rules(r.get('and', []), mime)
for mt, e in TIKA.items():
    for mg in e['magic']:
        tika_rules(mg['rules'], mt)

NUM = {'byte': (1, 'big'), 'beshort': (2, 'big'), 'leshort': (2, 'little'), 'belong': (4, 'big'), 'lelong': (4, 'little'), 'bequad': (8, 'big'), 'lequad': (8, 'little'), 'short': (2, 'little'), 'long': (4, 'little')}
MAGDIR = S + 'libmagic_bbffb78/Magdir/'   # review 2 R2-L2: snapshot of file/file @bbffb78 kept in the project record (SHA256SUMS beside it)
nmag = 0
if os.path.isdir(MAGDIR):
    for fn in os.listdir(MAGDIR):
        for line in open(MAGDIR + fn, encoding='latin-1'):
            if not line.strip() or line.startswith('#'):
                continue
            m = re.match(r'^(>*)(&?)(\d+|0x[0-9a-fA-F]+)\s+(\S+)\s+(\S+)', line)
            if not m or m.group(2):
                continue
            off = int(m.group(3), 16) if m.group(3).lower().startswith('0x') else int(m.group(3), 10); typ = m.group(4).split('/')[0].split('&')[0]; val = m.group(5)
            b = None
            if typ in ('string',):
                if val.startswith(('=', '<', '>', '!', 'x')) and len(val) == 1:
                    continue
                b = unescape(val.lstrip('='))
            elif typ in NUM and re.fullmatch(r'=?(0x[0-9a-fA-F]+|\d+)', val):
                n, order = NUM[typ]
                try:
                    vv = val.lstrip('='); b = (int(vv, 16) if vv.lower().startswith('0x') else int(vv, 10)).to_bytes(n, order)
                except (OverflowError, ValueError):
                    b = None
            if b and len(b) >= 1:
                SRC.append((off, off, b, 'libmagic %s' % fn)); nmag += 1

by_off = {}
for lo, hi, b, o in SRC:
    by_off.setdefault('all', []).append((lo, hi, b, o))

def clause_sourced(n, hexs):
    try:
        b = bytes.fromhex(hexs)
    except ValueError:
        return None
    found = set()
    for lo, hi, v, o in SRC:
        for start in range(lo, hi + 1):
            k = n - start
            if 0 <= k and v[k:k + len(b)] == b and len(b) >= min(2, len(v)):
                found.add(o); break
    return found or None

rows = []; stats = {'SOURCED': 0, 'PARTLY SOURCED': 0, 'UNSOURCED': 0}
for x in A.rd('signatures.csv'):
    clauses = [c.strip() for c in x['clauses'].split('&')]
    res = []
    for c in clauses:
        m = re.match(r'^(-?\d+)(?:-(\d+))?:([0-9A-Fa-f]+)(?:/[0-9A-Fa-f]+)?$', c)
        if not m:
            res.append(None); continue
        if m.group(1).startswith('-'):
            res.append(None); continue  # tail clauses: no fixed-offset source format here
        lo = int(m.group(1)); hi = int(m.group(2) or lo)
        o = set()
        for n in ([lo] if hi == lo else range(lo, min(hi, lo + 64) + 1)):
            o |= clause_sourced(n, m.group(3)) or set()
        if not o and hi > lo:
            o = clause_sourced(0, m.group(3)) or set()
        res.append(o or None)
    ok = sum(1 for r in res if r)
    # review 2 R2-M1: a rule is SOURCED only when ONE source entry (same Tika type or same libmagic Magdir file) carries every clause
    common = set.intersection(*[r for r in res]) if ok == len(res) and res else set()
    cross = ok == len(res) and not common
    st = 'SOURCED' if common else ('PARTLY SOURCED' if ok else 'UNSOURCED')
    res = [(', '.join(sorted(common)) if common else ', '.join(sorted(r)[:3]) + (' …' if len(r) > 3 else '')) if r else None for r in res]
    stats[st] += 1
    rows.append({'discovery_signature_id': x['id'], 'format_id': x['format_id'], 'clauses': x['clauses'], 'confidence_in_code': x['confidence'],
                 'source_check': st, 'matched_sources': ' | '.join(r or '—' for r in res),
                 'evidence_class': 'C (every clause found verbatim in one Tika type or one libmagic file)' if st == 'SOURCED' else ('F (clauses match only rules of different, unrelated source entries — coincidence of bytes, not a source)' if cross else ('F (only part of the clauses found in a source)' if st == 'PARTLY SOURCED' else 'F (no primary source found; model knowledge until verified)')),
                 'action_for_discovery_owner': '' if st == 'SOURCED' else 'cite a primary specification for the unmatched clause(s) or mark the rule unverified in signatures.csv before the R1a exit (review D105 H-1)',
                 'note': x['note']})
wcsv(M + 'DISCOVERY_SIGNATURE_SOURCING_D105.csv', rows, list(rows[0].keys()))
fmt_ok = {}
for r in rows:
    fmt_ok.setdefault(r['format_id'], set()).add(r['source_check'])
json.dump({'stats': stats, 'magic_rules': nmag, 'tika_rules': len(SRC) - nmag, 'fmt': {k: sorted(v) for k, v in fmt_ok.items()}}, open(M + 'tools/_sig_sourcing.json', 'w'), indent=0)
print(stats, nmag, len(SRC) - nmag)
