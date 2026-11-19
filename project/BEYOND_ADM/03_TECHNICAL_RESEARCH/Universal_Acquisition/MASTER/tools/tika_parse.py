"""Parse Apache Tika tika-mimetypes.xml (read verbatim from the raw GitHub file) into
mime -> {globs, magic, aliases, parents, comment}. Used to fill registry signature,
extension and MIME columns with source-backed values (evidence class C)."""
import xml.etree.ElementTree as ET, json, sys
def parse(path):
    root = ET.parse(path).getroot()
    out = {}
    def mg(el, depth=0):
        res = []
        for m in el.findall('match'):
            d = {'type': m.get('type'), 'offset': m.get('offset'), 'value': m.get('value'), 'mask': m.get('mask')}
            ch = mg(m, depth+1)
            if ch: d['and'] = ch
            res.append(d)
        return res
    for mt in root.findall('mime-type'):
        t = mt.get('type')
        e = {'globs': [g.get('pattern') for g in mt.findall('glob')],
             'aliases': [a.get('type') for a in mt.findall('alias')],
             'parents': [s.get('type') for s in mt.findall('sub-class-of')],
             'comment': (mt.findtext('_comment') or '').strip(),
             'acronym': (mt.findtext('acronym') or '').strip(),
             'magic': []}
        for m in mt.findall('magic'):
            e['magic'].append({'priority': m.get('priority'), 'rules': mg(m)})
        out[t] = e
    return out
if __name__ == '__main__':
    d = parse(sys.argv[1]); json.dump(d, open(sys.argv[2], 'w'), indent=0)
    print(len(d), sum(1 for v in d.values() if v['magic']), sum(len(v['globs']) for v in d.values()))
