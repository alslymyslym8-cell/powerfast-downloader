#!/usr/bin/env python3
"""Check Android string resources per module and locale.

Reports: missing keys across values/, values-ar/, values-en/; duplicate keys;
format-argument mismatches; unescaped apostrophes; positional/plain mixing.
Exit code 1 when any error is found. Usage: check_strings.py <repo root>
"""
import os, re, sys
import xml.etree.ElementTree as ET

LOCALES = ("values", "values-ar", "values-en")
FMT = re.compile(r"%(?:(\d+)\$)?[-#+ 0,(]*\d*(?:\.\d+)?([sdfxXoceEgGb%n])")


def text_of(el):
    return "".join(el.itertext()) if el is not None else ""


def raw_of(path, name):
    return None


def fmt_args(s):
    args = []
    for m in FMT.finditer(s):
        if m.group(2) in "%n":
            continue
        args.append((m.group(1), m.group(2).lower().replace("x", "d")))
    return args


def normalise(args):
    """Return {position: type}; plain args are numbered in order."""
    out, i = {}, 0
    for pos, t in args:
        i += 1
        out[int(pos) if pos else i] = t
    return out


def load(dirpath):
    keys, dups, problems = {}, [], []
    for fn in sorted(os.listdir(dirpath)):
        if not fn.endswith(".xml"):
            continue
        p = os.path.join(dirpath, fn)
        try:
            root = ET.parse(p).getroot()
        except ET.ParseError as e:
            problems.append(f"{p}: XML parse error {e}")
            continue
        for el in root:
            if el.tag not in ("string", "plurals", "string-array"):
                continue
            name = el.get("name")
            if el.get("translatable") == "false":
                kind = "nt"
            else:
                kind = el.tag
            if name in keys:
                dups.append(f"{p}: duplicate key {name} (also in {keys[name][1]})")
            if el.tag == "string":
                vals = [text_of(el)]
            else:
                vals = [text_of(c) for c in el]
            keys[name] = (vals, fn, kind, el.tag)
            for v in vals:
                # apostrophe must be escaped unless the whole value is quoted
                stripped = v.strip()
                if not (stripped.startswith('"') and stripped.endswith('"')):
                    if re.search(r"(?<!\\)'", v):
                        problems.append(f"{p}: unescaped apostrophe in {name}: {v!r}")
                a = fmt_args(v)
                if a and any(x[0] for x in a) and any(not x[0] for x in a):
                    problems.append(f"{p}: mixed positional/plain format args in {name}")
                if len([x for x in a if not x[0]]) > 1:
                    problems.append(f"{p}: >1 non-positional format args in {name} (lint StringFormatCount)")
    return keys, dups, problems


def main(root):
    errors = 0
    for mod in sorted(os.listdir(root)):
        res = os.path.join(root, mod, "src", "main", "res")
        if not os.path.isdir(res):
            continue
        present = {l: os.path.join(res, l) for l in LOCALES if os.path.isdir(os.path.join(res, l))}
        loaded = {}
        for l, d in present.items():
            k, dups, probs = load(d)
            if not k:
                continue
            loaded[l] = k
            for x in dups + probs:
                print("ERROR", x); errors += 1
        if not loaded:
            continue
        print(f"== {mod}: " + ", ".join(f"{l}={len(v)}" for l, v in loaded.items()))
        base = loaded.get("values", {})
        translatable = {n for n, v in base.items() if v[2] != "nt"}
        for l, k in loaded.items():
            if l == "values":
                continue
            missing = sorted(translatable - set(k))
            extra = sorted(set(k) - set(base))
            for n in missing:
                print(f"ERROR {mod}/{l}: missing key {n}"); errors += 1
            for n in extra:
                print(f"ERROR {mod}/{l}: key {n} not in default values/ (crash/lint ExtraTranslation)"); errors += 1
            for n in sorted(set(k) & set(base)):
                bv, lv = base[n][0], k[n][0]
                if len(bv) != len(lv) and base[n][3] == "string-array":
                    print(f"WARN {mod}/{l}: array {n} has {len(lv)} items vs {len(bv)}")
                ba = normalise(fmt_args(" ".join(bv)))
                la = normalise(fmt_args(" ".join(lv)))
                if base[n][3] == "plurals":
                    # plural 'one' may legitimately drop %d
                    if set(la) - set(ba):
                        print(f"ERROR {mod}/{l}: plurals {n} uses args {la} not in default {ba}"); errors += 1
                elif ba != la:
                    print(f"ERROR {mod}/{l}: format args differ in {n}: default {ba} vs {la}"); errors += 1
        if "values-en" not in loaded and "values-ar" in loaded:
            print(f"NOTE {mod}: no values-en/ (English falls back to default values/)")
    print(f"{errors} error(s)")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1] if len(sys.argv) > 1 else "."))
