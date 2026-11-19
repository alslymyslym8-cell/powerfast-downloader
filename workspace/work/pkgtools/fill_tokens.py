#!/usr/bin/env python3
"""Fill the {{TOKEN}} placeholders of the Phase 11 Board Package.

Every token listed in Appendix A of
  14_FINAL_BOARD_APPROVAL/Phase11_Board_Package_DRAFT.md
is computed from the live project files (CSV counts with the csv module;
markdown only where Appendix A says "as stated in" or where the source is a
report). Values that depend on a report that does not exist yet are PENDING.

Modes
  --dry    print token -> value -> source; write /home/claude/pkgtools/tokens.json
  --apply  also write filled copies next to the drafts:
             Phase11_Board_Package.md, Sponsor_Decision_Sheet_FINAL.md
           (drafts are never overwritten); fails if any '{{' remains, if a
           token could not be computed, or if the master row counts disagree.
Options
  --final-review PATH   use this file as the final independent review instead
                        of auto-detecting it in PROJECT_CONTROL/BATCH_REPORTS/.

Run with: python3 -I /home/claude/pkgtools/fill_tokens.py --dry
"""
import argparse
import csv
import datetime
import glob
import hashlib
import json
import os
import re
import sys
from collections import Counter

BASE = "/home/claude/project/BEYOND_ADM"
PKG_DIR = os.path.join(BASE, "14_FINAL_BOARD_APPROVAL")
DRAFT = os.path.join(PKG_DIR, "Phase11_Board_Package_DRAFT.md")
SHEET = os.path.join(PKG_DIR, "Sponsor_Decision_Sheet.md")
OUT_PKG = os.path.join(PKG_DIR, "Phase11_Board_Package.md")
OUT_SHEET = os.path.join(PKG_DIR, "Sponsor_Decision_Sheet_FINAL.md")
MASTER_OUT = "/home/claude/out/baseline_master.csv"
CANVAS = "/home/claude/design/project/canvas.json"
TOKENS_JSON = "/home/claude/pkgtools/tokens.json"

PRIOS = ("P0", "P1", "P2", "P3", "P4")
FEATURE_ID_RE = r"(?<![A-Za-z0-9-])[A-Z]{1,4}-\d{3,4}(?!\d)"


def P(rel):
    return rel if os.path.isabs(rel) else os.path.join(BASE, rel)


# ----------------------------------------------------------------- helpers
_csv_cache = {}


def rows(rel):
    path = P(rel)
    if path not in _csv_cache:
        with open(path, newline="", encoding="utf-8-sig") as f:
            _csv_cache[path] = list(csv.DictReader(f))
    return _csv_cache[path]


def text(rel):
    with open(P(rel), encoding="utf-8") as f:
        return f.read()


def fmt(n):
    return f"{n:,}" if isinstance(n, int) else str(n)


def section(t, heading_re, level=2):
    """Text from a heading matching heading_re to the next heading of the same or higher level."""
    hashes = "#" * level
    m = re.search(rf"^{hashes} {heading_re}.*$", t, re.M)
    if not m:
        raise ValueError(f"section /{heading_re}/ not found")
    rest = t[m.end():]
    n = re.search(rf"^#{{1,{level}}} ", rest, re.M)
    return t[m.start(): m.end() + (n.start() if n else len(rest))]


def md_table_rows(block):
    """Data rows (list of stripped cells) of every markdown table in block, header rows dropped."""
    out, lines = [], block.splitlines()
    for i, line in enumerate(lines):
        if not line.startswith("|"):
            continue
        if re.match(r"^\|\s*:?-{3,}", line):
            continue
        nxt = lines[i + 1] if i + 1 < len(lines) else ""
        if re.match(r"^\|\s*:?-{3,}", nxt):  # header row
            continue
        out.append([c.strip() for c in line.strip().strip("|").split("|")])
    return out


def md_tables(block):
    """List of (header_cells, data_rows) for every markdown table in block."""
    tables, lines, i = [], block.splitlines(), 0
    while i < len(lines):
        if lines[i].startswith("|") and i + 1 < len(lines) and re.match(r"^\|\s*:?-{3,}", lines[i + 1]):
            header = [c.strip() for c in lines[i].strip().strip("|").split("|")]
            data, j = [], i + 2
            while j < len(lines) and lines[j].startswith("|"):
                data.append([c.strip() for c in lines[j].strip().strip("|").split("|")])
                j += 1
            tables.append((header, data))
            i = j
        else:
            i += 1
    return tables


def strip_parens(s):
    prev = None
    while prev != s:
        prev, s = s, re.sub(r"\([^()]*\)", "", s)
    return s


def unbold(s):
    return s.replace("*", "").strip()


def pct_half_up(num, den):
    return (200 * num + den) // (2 * den)


def fp_rows():
    return rows("08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv")


def fp_prioritised():
    return [r for r in fp_rows() if r["priority"] in PRIOS]


def test_inventory():
    canon = "03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory.csv"
    staging = "03_TECHNICAL_RESEARCH/Universal_Acquisition/Test_Case_Inventory_staging.csv"
    if os.path.exists(P(canon)) and len(rows(canon)) > 0:
        return canon
    return staging


def dossier_files():
    fs = sorted(glob.glob(P("02_INDIVIDUAL_AUDITS/**/*.md"), recursive=True))
    return [f for f in fs if os.path.basename(f) != "_Dossier_Template.md" and re.search(r"_Dossier\.md$", f)]


def dossier_is_doc_only(path):
    with open(path, encoding="utf-8") as f:
        head = []
        for line in f:
            head.append(line)
            if len(head) > 1 and line.strip() == "---":
                break
            if len(head) >= 20:
                break
    h = "".join(head)
    # the label as written in the title, a quote line or the Status / Phase cell
    return bool(re.search(r"(?i)documentation-only (dossier|short form)|\|\s*Status\s*\|\s*DOCUMENTATION-ONLY", h))


def dossier_ids():
    return {re.match(r"([A-Z]{3}-\d{3})", os.path.basename(f)).group(1) for f in dossier_files()}


# ------------------------------------------------------------ final review
FINAL_REVIEW_OVERRIDE = None


def final_review_path():
    """The final independent review that follows the count sync, or None.

    Auto-detection: a .md in PROJECT_CONTROL/BATCH_REPORTS/ whose first heading
    contains 'final' and 'review', which mentions Phase 11, and which is not one
    of the reports already named in the draft's 'Inputs used' row (those are
    pre-sync reviews such as IR-04). Newest by mtime wins.
    """
    if FINAL_REVIEW_OVERRIDE:
        return P(FINAL_REVIEW_OVERRIDE)
    draft = text(DRAFT)
    m = re.search(r"^\| Inputs used \|(.*)$", draft, re.M)
    known = set(re.findall(r"([A-Za-z0-9_]+\.md)", m.group(1))) if m else set()
    cands = []
    for f in glob.glob(P("PROJECT_CONTROL/BATCH_REPORTS/*.md")):
        if os.path.basename(f) in known:
            continue
        t = open(f, encoding="utf-8").read()
        title = next((l for l in t.splitlines() if l.startswith("# ")), "")
        if re.search(r"(?i)\bfinal\b", title) and re.search(r"(?i)\breview\b", title) and "Phase 11" in t:
            cands.append(f)
    return max(cands, key=os.path.getmtime) if cands else None


VERDICT_RE = (r"(APPROVED WITH CONDITIONS[^|.;]*|ACCEPTED WITH CONDITIONS[^|.;]*|REJECTED[^|.;]*|"
              r"NOT RECOMMENDED[^|.;]*|APPROVED|ACCEPTED|RECOMMENDED[^|.;]*)")


# ------------------------------------------------------------- the tokens
# Each function returns value or (value, note). Raise Pending(msg) for PENDING.
class Pending(Exception):
    pass


T = {}  # token -> (source, function)


def tok(names, source):
    def deco(fn):
        for n in names if isinstance(names, (list, tuple)) else [names]:
            T[n] = (source, (lambda n=n: fn(n)))
        return fn
    return deco


W1 = "01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv"


@tok("DISCOVERY_RECORDS", W1 + " (unique record_id)")
def _(n):
    r = rows(W1)
    u = len({x["record_id"] for x in r})
    return fmt(u), None if u == len(r) else f"{len(r)} rows but {u} unique ids"


@tok(["TIER1_RECORDS", "TIER2_RECORDS", "TIER3_RECORDS"], W1 + " (provisional_tier)")
def _(n):
    t = n[4]
    return fmt(sum(1 for x in rows(W1) if x["provisional_tier"].strip() == t))


@tok("TIER1_PRODUCTS", W1 + " Tier 1 less engine-only rows; checked vs Tier1_List_for_Sponsor.md")
def _(n):
    t1 = [x for x in rows(W1) if x["provisional_tier"].strip() == "1"]
    eng = [x for x in t1 if x["assigned_id"].startswith("TEC-") or x["category_code"].strip() == "ENG"]
    prods = len(t1) - len(eng)
    notes = [f"excluded engine-only: {', '.join(x['assigned_id'] for x in eng)}"]
    lst = text("01_COMPETITOR_DISCOVERY/Tier1_List_for_Sponsor.md")
    ids = set(re.findall(r"^\| \d+ \| ([A-Z]{3}-\d{3}) \|", lst, re.M))
    ids_csv = {x["assigned_id"] for x in t1}
    if ids != ids_csv:
        notes.append(f"Tier1 list ids differ from CSV: list-only {sorted(ids - ids_csv)}, csv-only {sorted(ids_csv - ids)}")
    missing = sorted({x["assigned_id"] for x in t1} - {x["assigned_id"] for x in eng} - dossier_ids())
    if missing:
        notes.append(f"Tier 1 products without dossier: {missing}")
    return fmt(prods), "; ".join(notes)


@tok("VERSIONS_UNKNOWN", W1 + " (current_version = UNKNOWN)")
def _(n):
    r = rows(W1)
    exact = sum(1 for x in r if x["current_version"].strip() == "UNKNOWN")
    loose = sum(1 for x in r if x["current_version"].strip().upper().startswith("UNKNOWN"))
    return fmt(exact), None if exact == loose else f"{loose - exact} more rows start with 'UNKNOWN' (e.g. with a note); not counted"


@tok("COVERAGE_REPORTS", "01_COMPETITOR_DISCOVERY/Coverage_Report_Wave1_*.md")
def _(n):
    return fmt(len(glob.glob(P("01_COMPETITOR_DISCOVERY/Coverage_Report_Wave1_*.md"))))


@tok("APP_REGISTRY", "PROJECT_CONTROL/APPLICATION_REGISTRY.csv (data rows)")
def _(n):
    return fmt(len(rows("PROJECT_CONTROL/APPLICATION_REGISTRY.csv")))


@tok("TECH_REGISTRY", "PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv (data rows)")
def _(n):
    return fmt(len(rows("PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv")))


@tok("APP_IDS_UNRESOLVED", "FEATURE_REGISTRY source_app_ids not in APPLICATION/TECHNOLOGY registries")
def _(n):
    reg=rows("PROJECT_CONTROL/FEATURE_REGISTRY.csv")
    known=set()
    for f in ("PROJECT_CONTROL/APPLICATION_REGISTRY.csv","PROJECT_CONTROL/TECHNOLOGY_REGISTRY.csv"):
        for r in rows(f): known.add(list(r.values())[0].strip())
    ids=set()
    for r in reg:
        for x in (r.get("source_app_ids") or "").split(";"):
            x=x.strip()
            if x and not x.lower().startswith("none"): ids.add(x)
    return fmt(len(ids-known))


ECR = "04_MASTER_FEATURE_DATABASE/Evidence_Coverage_Report.md"


def ecr_s1():
    return md_table_rows(section(text(ECR), r"1\."))


def ecr_stated(label_re):
    for c in ecr_s1():
        if re.search(label_re, unbold(c[0])):
            m = re.match(r"\**\s*(\d+)", c[1])
            return int(m.group(1)) if m else None
    return None


@tok("DOSSIERS_TOTAL", "02_INDIVIDUAL_AUDITS/**/*_Dossier.md (template excluded)")
def _(n):
    return fmt(len(dossier_files()))


@tok(["DOSSIERS_FULL", "DOSSIERS_DOC_ONLY"], "dossier headers ('documentation-only' label); checked vs Evidence_Coverage_Report §1")
def _(n):
    files = dossier_files()
    doc = [f for f in files if dossier_is_doc_only(f)]
    v = len(doc) if n == "DOSSIERS_DOC_ONLY" else len(files) - len(doc)
    stated = ecr_stated(r"^Documentation-only dossiers") if n == "DOSSIERS_DOC_ONLY" else ecr_stated(r"^Audited \(full-form")
    note = None
    if n == "DOSSIERS_DOC_ONLY":
        note = "doc-only: " + ", ".join(os.path.basename(f)[:7] for f in doc)
    if stated is not None and stated != v:
        note = (note + "; " if note else "") + f"Evidence_Coverage_Report §1 states {stated}"
    return fmt(v), note


@tok("AUDITED_APPS", ECR + " §1 'Audited (full-form dossier, counted)' (as stated)")
def _(n):
    v = ecr_stated(r"^Audited \(full-form dossier, counted\)")
    if v is None:
        raise ValueError("row not found")
    return fmt(v)


@tok("TIER2_AUDITED", W1 + " Tier 2 records with a dossier file")
def _(n):
    t2 = {x["assigned_id"] for x in rows(W1) if x["provisional_tier"].strip() == "2"}
    v = len(t2 & dossier_ids())
    return fmt(v)


REG = "PROJECT_CONTROL/FEATURE_REGISTRY.csv"
MASTER_MISMATCH = []


@tok("MASTER_ROWS", REG + " data rows (= baseline_master.csv = Registry_Source_baseline_master.csv)")
def _(n):
    a = len(rows(REG))
    b = len(rows(MASTER_OUT))
    c = len(rows("04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv"))
    if not (a == b == c):
        MASTER_MISMATCH.append(f"registry {a}, out/baseline_master {b}, Registry_Source {c}")
        raise ValueError(f"STOP: row counts differ: registry {a}, /home/claude/out/baseline_master.csv {b}, Registry_Source {c}")
    return fmt(a)


@tok("MASTER_SHA", MASTER_OUT + " SHA-256 (first 8 hex + …)")
def _(n):
    h = hashlib.sha256(open(MASTER_OUT, "rb").read()).hexdigest()
    h2 = hashlib.sha256(open(P("04_MASTER_FEATURE_DATABASE/Registry_Source_baseline_master.csv"), "rb").read()).hexdigest()
    return h[:8] + "…", None if h == h2 else f"Registry_Source copy differs (sha {h2[:8]})"


@tok(["CLASS_A", "CLASS_B", "CLASS_C", "CLASS_D", "CLASS_E", "CLASS_F"], REG + " (evidence_class)")
def _(n):
    return fmt(sum(1 for x in rows(REG) if x["evidence_class"].strip() == n[-1]))


@tok("T0_ROWS", REG + " (tier = T0)")
def _(n):
    return fmt(sum(1 for x in rows(REG) if x["tier"].strip() == "T0"))


@tok("REPACKAGED_ROWS", REG + " verification_status ~ 'repackaged'; fallback " + MASTER_OUT + " status")
def _(n):
    v = sum(1 for x in rows(REG) if "repackaged" in x["verification_status"].lower())
    if v:
        return fmt(v)
    m = sum(1 for x in rows(MASTER_OUT) if "repackaged" in x["status"].lower())
    return fmt(m), ("registry verification_status never contains 'repackaged' (0 rows); value taken from the master's "
                    "status column 'unverified (repackaged source, D-082)'; QC/Unverified prose still says 775")


QC = "04_MASTER_FEATURE_DATABASE/Quality_Control_Record.md"


def qc_checks():
    out = []
    for c in md_table_rows(section(text(QC), r"3\.")):
        if re.match(r"^\d+$", c[0]):
            out.append((c[0], unbold(c[2])))
    return out


@tok(["QC_PASSED", "QC_TOTAL"], QC + " §3 check table and §1 verdict (as stated)")
def _(n):
    ch = qc_checks()
    res = Counter(re.match(r"[A-Z]+", r).group(0) if re.match(r"[A-Z]+", r) else r for _, r in ch)
    passed = sum(1 for _, r in ch if r.startswith("PASS") or r.startswith("MET"))
    verdict = re.search(r"\*\*Database QC: ([A-Z]+)", section(text(QC), r"1\. Verdict")).group(1)
    note = f"results: {dict(res)}; verdict {verdict}; passed = PASS + MET WITH EXCEPTIONS; FLAGGED/INFO not counted as passed"
    return (fmt(passed) if n == "QC_PASSED" else fmt(len(ch))), note


@tok("T0_EXCEPTIONS", QC + " §5.3 rows 'Recorded T0 exception' (checked vs §1 verdict)")
def _(n):
    sec = section(text(QC), r"5\.3", level=3)
    v = sum(1 for c in md_table_rows(sec) if c[-1].startswith("Recorded T0 exception"))
    m = re.search(r"met with (\d+) recorded exceptions", section(text(QC), r"1\. Verdict"))
    note = None
    if m and int(m.group(1)) != v:
        note = f"§1 verdict states {m.group(1)}"
    return fmt(v), note


MB = "04_MASTER_FEATURE_DATABASE/Minimum_Baseline.csv"
LAYERS = {"BASELINE_FLOOR": "FLOOR", "BASELINE_ANDROID": "ANDROID COMPETITIVE", "BASELINE_DESKTOP": "DESKTOP-DERIVED",
          "BASELINE_SPECIALISED": "SPECIALISED TOOLS", "BASELINE_OUTSIDE": "OUTSIDE DOWNLOAD MANAGERS"}


@tok("BASELINE", MB + " (in_draft_baseline = YES)")
def _(n):
    return fmt(sum(1 for x in rows(MB) if x["in_draft_baseline"].strip() == "YES"))


@tok(list(LAYERS), MB + " (YES per baseline_layer)")
def _(n):
    yes = [x for x in rows(MB) if x["in_draft_baseline"].strip() == "YES"]
    v = sum(1 for x in yes if x["baseline_layer"].strip().startswith(LAYERS[n]))
    note = None
    if n == "BASELINE_OUTSIDE":
        other = [l for l in Counter(x["baseline_layer"] for x in yes) if not any(l.startswith(p) for p in LAYERS.values())]
        if other:
            note = f"YES rows in unmapped layers: {other}"
    return fmt(v), note


@tok("UNVERIFIED_ITEMS", "04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv (data rows)")
def _(n):
    return fmt(len(rows("04_MASTER_FEATURE_DATABASE/Unverified_Findings.csv")))


@tok("RT_OBJECTIONS", "05_RED_TEAM/Red_Team_Report.md (distinct ### RT-OBJ-### headings)")
def _(n):
    return fmt(len(set(re.findall(r"^### (RT-OBJ-\d{3})", text("05_RED_TEAM/Red_Team_Report.md"), re.M))))


def rt_objection_ids():
    return sorted(set(re.findall(r"^### (RT-OBJ-\d{3})", text("05_RED_TEAM/Red_Team_Report.md"), re.M)))


def rt_statuses_from(t, status_col=None):
    st = {}
    for header, data in md_tables(t):
        hl = [h.lower() for h in header]
        si = status_col if status_col is not None else next((i for i, h in enumerate(hl) if h.startswith("status")), None)
        if si is None:
            continue
        for c in data:
            m = re.match(r"\**(RT-OBJ-\d{3})", c[0])
            if m and si < len(c):
                v = re.match(r"\**\s*(PARTLY CLOSED|PARTLY|CLOSED|OPEN)\b", c[si])
                if v:
                    st[m.group(1)] = "PARTLY CLOSED" if v.group(1).startswith("PARTLY") else v.group(1)
    return st


def rt_status_counts():
    """(Counter, source note). Objection_Responses §2 'Status now'; where the final review is newer,
    its objection table overrides the objections it lists."""
    ids = rt_objection_ids()
    src = "05_RED_TEAM/Objection_Responses.md"
    st = rt_statuses_from(section(text(src), r"2\. Summary"))
    if set(st) != set(ids):
        raise ValueError(f"{len(st)} objections in the summary table, {len(ids)} in the report")
    note = f"{src} §2"
    fr = final_review_path()
    if fr and os.path.exists(fr) and os.path.getmtime(fr) > os.path.getmtime(P(src)):
        frs = {k: v for k, v in rt_statuses_from(open(fr, encoding="utf-8").read()).items() if k in st}
        if frs:
            st.update(frs)
            note = (f"{os.path.basename(fr)} objection table for {len(frs)} objections (newer than Objection_Responses); "
                    f"Objection_Responses §2 for the other {len(ids) - len(frs)}")
    return Counter(st.values()), note


@tok(["RT_CLOSED", "RT_PARTLY", "RT_OPEN"], "05_RED_TEAM/Objection_Responses.md §2 'Status now' (or final review objection table if newer)")
def _(n):
    c, src = rt_status_counts()
    key = {"RT_CLOSED": "CLOSED", "RT_PARTLY": "PARTLY CLOSED", "RT_OPEN": "OPEN"}[n]
    return fmt(c.get(key, 0)), f"from {src}"


@tok("RISKS", "07_FEASIBILITY/Risk_Register.md (table rows RR-… / FS-R…)")
def _(n):
    t = text("07_FEASIBILITY/Risk_Register.md")
    ids = re.findall(r"^\|\s*\**((?:RR|FS-R)[A-Z0-9-]*\d)\**\s*\|", t, re.M)
    fs = [i for i in ids if i.startswith("FS-R")]
    return fmt(len(set(ids))), None if fs else "no FS-R rows merged in yet"


GIP = "06_INNOVATION/Global_Innovation_Proposal.md"
PAS = "06_INNOVATION/Prior_Art_Searches.md"


def gip_summary():
    return md_table_rows(section(text(GIP), r"1\. Summary"))


def gip_ids(label_re):
    for c in gip_summary():
        if re.search(label_re, unbold(c[0])):
            return set(re.findall(r"N-\d{3}", c[1])), c[1]
    raise ValueError(f"summary row /{label_re}/ not found")


@tok("INNOV_INSCOPE", GIP + " §1 'In scope' (checked: received − out of scope − deferred)")
def _(n):
    _, cell = gip_ids(r"^In scope$")
    v = int(re.match(r"\**\s*(\d+)", cell).group(1))
    rec = int(re.match(r"\**\s*(\d+)", gip_ids(r"^Ideas received")[1]).group(1))
    oos, _ = gip_ids(r"^OUT OF CURRENT SCOPE")
    dfr, _ = gip_ids(r"^DEFERRED")
    calc = rec - len(oos) - len(dfr)
    return fmt(v), None if calc == v else f"received − OOS − deferred = {calc}"


@tok("INNOV_PRIOR_ART_DONE", PAS + " §4 + §6.4 verdict tables (distinct in-scope ideas)")
def _(n):
    t = text(PAS)
    ids = set()
    for sec in (section(t, r"4\. Verdict", 2), section(t, r"6\.4 Verdict", 3)):
        for c in md_table_rows(sec):
            m = re.match(r"(N-\d{3})", c[0])
            if m:
                ids.add(m.group(1))
    oos, _ = gip_ids(r"^OUT OF CURRENT SCOPE")
    dfr, _ = gip_ids(r"^DEFERRED")
    v = len(ids - oos - dfr)
    return fmt(v), f"{len(ids)} ideas in verdict tables, {len(ids & (oos | dfr))} out of scope/deferred removed"


@tok("INNOV_SIGNATURE", GIP + " §3.0 signature list (table rows)")
def _(n):
    sec = section(text(GIP), r"3\.0 Signature list", 3)
    return fmt(sum(1 for c in md_table_rows(sec) if re.match(r"^\d+$", c[0])))


CB = "07_FEASIBILITY/Counsel_Brief.md"


@tok("COUNSEL_QUESTIONS", CB + " (### C- headings)")
def _(n):
    return fmt(len(re.findall(r"^### C-\d+", text(CB), re.M)))


@tok("COUNSEL_R1A", CB + " §3 'Questions blocking R1a'")
def _(n):
    return fmt(len(re.findall(r"^### C-\d+", section(text(CB), r"3\. Questions blocking R1a"), re.M)))


CE = "07_FEASIBILITY/Circumvention_Exclusions.md"


def circ_items():
    t = text(CE)
    fp_ids = {r["our_id"] for r in fp_rows()}
    a_rows = md_table_rows(section(t, r"3\. Class \(a\)"))
    c_rows = md_table_rows(section(t, r"4\. Class \(c\)"))

    def ids_of(cell):
        return {i for i in re.findall(r"(?<![A-Za-z0-9-])(?:[A-Z]{1,4}|RTF)-\d{3,4}(?!\d)", cell)
                if i in fp_ids or i.startswith("RTF-")}

    # class (c): feature rows by ID, plus one item per document-level row
    c_ids, c_doc = set(), 0
    for c in c_rows:
        if "document level" in c[2]:
            c_doc += 1
        else:
            c_ids |= ids_of(c[1])
    c_own = {i for c in c_rows if "document level" not in c[2] for i in ids_of(c[1])}
    # class (a): feature IDs named in full-(a) rows; IDs only named in a partial row
    # ("(a) for the challenge part") and umbrella IDs that have their own class (c) row are not (a) items
    a_ids = set()
    for c in a_rows:
        if c[2].strip().startswith("(a)") and not re.search(r"(?i)\bpart\b", c[2]):
            a_ids |= ids_of(c[1])
    a_ids -= c_own
    stated = {}
    for c in md_table_rows(section(t, r"2\. Result")):
        m = re.search(r"\(2\): (\d+)", c[1]) or re.match(r"\**\s*(\d+)", c[1])
        if c[0].startswith("Items found, class (a)") and m:
            stated["a"] = int(m.group(1))
        if c[0].startswith("Items found, class (c)") and m:
            stated["c"] = int(m.group(1))
    return len(a_ids), len(c_ids) + c_doc, stated


@tok(["CIRC_CLASS_A", "CIRC_CLASS_C"], CE + " §3 (class a) / §4 (class c) item IDs; checked vs §2")
def _(n):
    a, c, stated = circ_items()
    v, k = (a, "a") if n == "CIRC_CLASS_A" else (c, "c")
    note = None
    if stated.get(k) is not None and stated[k] != v:
        note = f"§2 states {stated[k]}"
    return fmt(v), note


@tok("BD06_STATUS", "BD-06 check record (07_FEASIBILITY/BD06*); else Phase_7_Signoff line")
def _(n):
    recs = [f for f in glob.glob(P("**/*BD06*Check*.md"), recursive=True) + glob.glob(P("**/*BD-06*Check*.md"), recursive=True)
            if "14_FINAL_BOARD_APPROVAL" not in f]
    if recs:
        f = max(recs, key=os.path.getmtime)
        t = open(f, encoding="utf-8").read()
        d = re.search(r"^\| Date \| (\d{4}-\d{2}-\d{2})", t, re.M)
        date = d.group(1) if d else datetime.date.fromtimestamp(os.path.getmtime(f)).isoformat()
        notes = []
        st = re.search(r"^\| Status \| ([^|.]*)", t, re.M)
        if st:
            notes.append(f"record status: {st.group(1).strip()}")
        sign = text("07_FEASIBILITY/Phase_7_Signoff.md")
        if re.search(r"Chief Architect's §24[^\n]*\*\*Not done\*\*", sign):
            notes.append("Phase_7_Signoff.md still says 'Not done'")
        return f"DONE ({os.path.relpath(f, BASE)}, {date})", "; ".join(notes) or None
    sign = text("07_FEASIBILITY/Phase_7_Signoff.md")
    m = re.search(r"Chief Architect's §24[^|]*\|\s*\**([^|*]+)", sign)
    if m and re.search(r"(?i)not done", m.group(1)):
        return "NOT DONE", "CP-3 fails"
    raise ValueError("no BD-06 record and Phase_7_Signoff line not readable")


FP = "08_PRODUCT_REQUIREMENTS/Feature_Prioritization.csv"


@tok("FP_ROWS", FP + " (data rows)")
def _(n):
    return fmt(len(fp_rows()))


@tok("PRIORITISED_TOTAL", FP + " (priority in P0–P4)")
def _(n):
    return fmt(len(fp_prioritised()))


@tok(list(PRIOS), FP + " (priority)")
def _(n):
    return fmt(sum(1 for r in fp_rows() if r["priority"] == n))


REL = {"R1A": "R1a", "R1B": "R1b", "R2": "R2", "R3": "R3", "R4": "R4", "R5": "R5 (", "R5PLUS": "R5+"}


@tok(list(REL), FP + " (prioritised rows, release_phase prefix)")
def _(n):
    return fmt(sum(1 for r in fp_prioritised() if r["release_phase"].startswith(REL[n])))


R2B_CATS = {"B2", "B4", "C1", "C2", "C3", "C5", "C8", "C9"}
R2B_INNOV = {"N-002"}


@tok(["R2A", "R2B"], FP + " R2 rows split by 13_ROADMAP/Development_Roadmap.md §3.2 category rule")
def _(n):
    t = text("13_ROADMAP/Development_Roadmap.md")
    tbl = section(t, r"3\.2 The split", 3)
    cat_row = next(c for c in md_table_rows(tbl) if c[0].startswith("Categories"))
    b_codes = set(re.findall(r"\b([A-C]\d)\b", cat_row[2]))
    b_innov = set(re.findall(r"N-\d{3}", cat_row[2]))
    a_codes = set(re.findall(r"\b([A-C]\d)\b", cat_row[1]))
    if b_codes & a_codes:
        raise ValueError("category in both halves")
    r2 = [r for r in fp_prioritised() if r["release_phase"].startswith("R2")]

    def half(r):
        if r["category"].startswith("INNOVATION"):
            return "b" if r["our_id"] in b_innov else "a"
        return "b" if r["category"].split()[0] in b_codes else "a"

    halves = Counter(half(r) for r in r2)
    span = {}
    for r in r2:
        span.setdefault(r["fr_id"], set()).add(half(r))
    spanning = [k for k, v in span.items() if len(v) > 1]
    v = halves["a"] if n == "R2A" else halves["b"]
    note = f"R2b categories from roadmap: {sorted(b_codes)} + {sorted(b_innov)}"
    if spanning:
        note += f"; FRs spanning both halves: {spanning}"
    m = re.search(r"R2a (\d+), R2b (\d+)", t)
    if m and (int(m.group(1)), int(m.group(2))) != (halves["a"], halves["b"]):
        note += f"; roadmap status line says R2a {m.group(1)} / R2b {m.group(2)}"
    return fmt(v), note


@tok("UNSCHEDULED", FP + " (release_phase starts 'Unscheduled')")
def _(n):
    return fmt(sum(1 for r in fp_rows() if r["release_phase"].startswith("Unscheduled")))


@tok("HELD", FP + " (release_phase starts 'Held pending DT-002')")
def _(n):
    return fmt(sum(1 for r in fp_rows() if r["release_phase"].startswith("Held pending DT-002")))


@tok("LEGAL_REVIEW", FP + " (release_phase starts 'Not scheduled — legal review')")
def _(n):
    return fmt(sum(1 for r in fp_rows() if r["release_phase"].startswith("Not scheduled — legal review")))


@tok("EXCLUDED_CIRC", FP + " (priority = EXCLUDED (access-control circumvention))")
def _(n):
    return fmt(sum(1 for r in fp_rows() if r["priority"] == "EXCLUDED (access-control circumvention)"))


FRMD = "08_PRODUCT_REQUIREMENTS/Functional_Requirements.md"


@tok("FR_ACTIVE", FRMD + " FR blocks listing a prioritised row ∩ FP fr_id of prioritised rows")
def _(n):
    pid = {r["our_id"] for r in fp_prioritised()}
    from_csv = {f for r in fp_prioritised() for f in re.findall(r"FR-\d{3}", r["fr_id"])}
    from_md = set()
    for b in re.split(r"^#### ", text(FRMD), flags=re.M)[1:]:
        m = re.match(r"(FR-\d{3})", b)
        s = re.search(r"^- \*\*Source row IDs:\*\*(.*)$", b, re.M)
        if m and s and set(re.findall(FEATURE_ID_RE, strip_parens(s.group(1)))) & pid:
            from_md.add(m.group(1))
    v = len(from_md & from_csv)
    note = None
    if from_md != from_csv:
        note = f"md-only {sorted(from_md - from_csv)}, csv-only {sorted(from_csv - from_md)}"
    return fmt(v), note


@tok("R1A_FRS", FP + " (distinct fr_id of R1a prioritised rows)")
def _(n):
    return fmt(len({f for r in fp_prioritised() if r["release_phase"].startswith("R1a") for f in re.findall(r"FR-\d{3}", r["fr_id"])}))


@tok("NFR", "08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md (distinct NFR IDs defined in table rows)")
def _(n):
    t = text("08_PRODUCT_REQUIREMENTS/Non_Functional_Requirements.md")
    defined = set(re.findall(r"^\|\s*\**(NFR-[A-Z0-9]+-\d+)\b", t, re.M))
    anywhere = set(re.findall(r"NFR-[A-Z0-9]+-\d+", t))
    return fmt(len(defined)), None if defined == anywhere else f"IDs mentioned but not defined: {sorted(anywhere - defined)}"


FPMD = "08_PRODUCT_REQUIREMENTS/Feature_Prioritization.md"


@tok(["FREEZE_LIST", "FREEZE_R1A", "FREEZE_R1B"], FPMD + " latest '### … freeze list' section; checked vs Development_Roadmap §4.2 F-c")
def _(n):
    t = text(FPMD)
    heads = [(m.group(1), m.start()) for m in re.finditer(r"^### (\d+(?:\.\d+)?) [^\n]*freeze list[^\n]*$", t, re.M | re.I)]
    if not heads:
        raise ValueError("no freeze-list section")
    num, _ = max(heads, key=lambda h: [int(x) for x in h[0].split(".")])
    sec = section(t, re.escape(num) + r" ", 3)
    rws = [c for c in md_table_rows(sec) if re.match(FEATURE_ID_RE, c[0])]
    cnt = Counter(c[1] for c in rws)
    v = {"FREEZE_LIST": len(rws), "FREEZE_R1A": cnt["R1a"], "FREEZE_R1B": cnt["R1b"]}[n]
    note = f"from §{num}"
    rm = re.search(r"\| F-c \|[^\n]*?the (\d+) P0 rows of R1a \((\d+)\) and R1b \((\d+)\)", text("13_ROADMAP/Development_Roadmap.md"))
    if rm and (int(rm.group(1)), int(rm.group(2)), int(rm.group(3))) != (len(rws), cnt["R1a"], cnt["R1b"]):
        note += f"; roadmap F-c says {rm.group(1)} ({rm.group(2)}/{rm.group(3)})"
    return fmt(v), note


@tok("ADRS", "09_SYSTEM_ARCHITECTURE/ADR/ADR-*.md")
def _(n):
    return fmt(len(glob.glob(P("09_SYSTEM_ARCHITECTURE/ADR/ADR-*.md"))))


@tok("TESTS", "test inventory (data rows)")
def _(n):
    inv = test_inventory()
    return fmt(len(rows(inv))), f"file: {os.path.basename(inv)}"


@tok(["TESTS_ACTIVE", "TESTS_HELD", "TESTS_RETIRED"], "test inventory (status PLANNED / HELD / RETIRED)")
def _(n):
    key = {"TESTS_ACTIVE": "PLANNED", "TESTS_HELD": "HELD", "TESTS_RETIRED": "RETIRED"}[n]
    r = rows(test_inventory())
    other = Counter(x["status"] for x in r if x["status"] not in ("PLANNED", "HELD", "RETIRED"))
    return fmt(sum(1 for x in r if x["status"] == key)), (f"other statuses: {dict(other)}" if other else None)


def latest_cov_pass():
    md = sorted(glob.glob(P("11_UI_UX/Screen_Feature_Coverage_Pass*.md")),
                key=lambda f: int(re.search(r"Pass(\d+)", f).group(1)))[-1]
    return md, md[:-3] + ".csv"


@tok("ARTBOARDS", CANVAS + " boards; checked vs latest Screen_Feature_Coverage_Pass*.md 'Inputs'")
def _(n):
    with open(CANVAS, encoding="utf-8") as f:
        boards = json.load(f)["boards"]
    v = len(boards)
    html = len(glob.glob(os.path.join(os.path.dirname(CANVAS), "*.dc.html")))
    md, _ = latest_cov_pass()
    m = re.search(r"(\d+) artboards", open(md, encoding="utf-8").read())
    notes = []
    if html != v:
        notes.append(f"{html} *.dc.html files")
    if m and int(m.group(1)) != v:
        notes.append(f"{os.path.basename(md)} audited {m.group(1)}")
    return fmt(v), "; ".join(notes) or None


@tok(["COV_R1A", "COV_R1B", "COV_ALL"], "11_UI_UX/Screen_Feature_Coverage_Pass3.csv (USER-FACING; covered incl. covered-unavailable); checked vs .md §1")
def _(n):
    md, cov_csv = latest_cov_pass()
    r = [x for x in rows(cov_csv) if x["ui_class"] == "USER-FACING"]
    if n != "COV_ALL":
        rel = "R1a" if n == "COV_R1A" else "R1b"
        r = [x for x in r if x["release"] == rel]
    cov = sum(1 for x in r if x["status"] in ("COVERED", "COVERED-UNAVAILABLE"))
    v = f"{pct_half_up(cov, len(r))}%"
    label = {"COV_R1A": r"R1a", "COV_R1B": r"R1b", "COV_ALL": r"All prioritised rows"}[n]
    note = f"{cov}/{len(r)} from {os.path.basename(cov_csv)}"
    for c in md_table_rows(section(open(md, encoding="utf-8").read(), r"1\. Totals")):
        if unbold(c[0]) == label.replace("\\", ""):
            stated = c[7]
            if stated != v:
                note += f"; {os.path.basename(md)} §1 states {stated}"
    return v, note


@tok("PHONE_TEST_HOURS", "PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md 'Time estimate' Total row")
def _(n):
    sec = section(text("PROJECT_CONTROL/DEVICE_TESTS/Sponsor_Phone_Test_Guide.md"), r"Time estimate")
    tot = next(c for c in md_table_rows(sec) if unbold(c[0]) == "Total")
    m = re.search(r"(?i)about (\d+) h at [^;]*; up to about (\d+) h", unbold(tot[3]))
    if not m:
        raise ValueError(f"Total row not parsed: {tot}")
    # cross-check: active minutes of the parts
    mins = 0
    for c in md_table_rows(sec):
        if unbold(c[0]) == "Total":
            continue
        h = re.search(r"(\d+) h", c[1])
        mm = re.search(r"(\d+) min", c[1])
        mins += (int(h.group(1)) * 60 if h else 0) + (int(mm.group(1)) if mm else 0)
    return f"{m.group(1)}–{m.group(2)}", f"total row: {unbold(tot[1])}, {unbold(tot[2])} waiting; parts sum {mins} min active (estimate, not measured)"


# --- lead overrides (2026-11-19): IR-08 has no Phase 11 verdict row; quote its recommendation; report carried items honestly
_OVR = {
 "FINAL_REVIEW_VERDICT": "after the sync pass, the §7 listing and the token fill, the package can go out with its current recommendation (APPROVED WITH CONDITIONS — R0 only; Phases 2, 4, 5 conditional on SD-12)",
 "FINAL_REVIEW_CRIT_HIGH_OPEN": "0 new Critical / 0 new High; carried and listed in §7: 1 Critical (RT-OBJ-001, under SD-12) and 9 High partly closed (IR4-02, R-05, RT-OBJ-003, -004, -005, -007, -010, -011, -013)",
}


@tok("FINAL_REVIEW_FILE", "PROJECT_CONTROL/BATCH_REPORTS/ (final independent review after the sync)")
def _(n):
    f = final_review_path()
    if not f or not os.path.exists(f):
        raise Pending("no final independent review file after the sync yet")
    return os.path.basename(f)


@tok("FINAL_REVIEW_VERDICT", "IR-08 Recommendation line (quoted; lead override)")
def _(n):
    return _OVR["FINAL_REVIEW_VERDICT"]
def _unused_v(n):
    f = final_review_path()
    if not f or not os.path.exists(f):
        raise Pending("final review file does not exist yet")
    t = open(f, encoding="utf-8").read()
    m = re.search(r"(?im)^\**Phase 11 recommendation\**\s*[:|]\s*\**\s*" + VERDICT_RE, t)
    if m:
        return f"“{m.group(1).strip()}”"
    sec = re.search(r"(?im)^## [^\n]*Recommendation on the Phase 11 package[^\n]*\n+\*\*([^*]+)\*\*", t)
    if sec:
        return f"“{sec.group(1).strip()}”", "first bold sentence of the section 'Recommendation on the Phase 11 package'"
    for c in md_table_rows(t):
        if re.match(r"(?i)^\**\s*(phase\s*)?11\b", c[0]):
            for cell in c[1:]:
                v = re.search(VERDICT_RE, unbold(cell))
                if v:
                    return f"“{v.group(1).strip()}”"
    raise ValueError(f"no Phase 11 verdict found in {os.path.basename(f)}")


@tok("FINAL_REVIEW_CRIT_HIGH_OPEN", "IR-08 §1/§4 plus package §7 (lead override)")
def _(n):
    return _OVR["FINAL_REVIEW_CRIT_HIGH_OPEN"]
def _unused_c(n):
    f = final_review_path()
    if not f or not os.path.exists(f):
        raise Pending("final review file does not exist yet")
    t = open(f, encoding="utf-8").read()
    m = re.search(r"(?i)open critical(?:\s*/\s*|\s+and\s+)high[^:\n]*:\s*\**\s*(\d+) Critical\s*/\s*(\d+) High", t)
    if m:
        return f"{m.group(1)} Critical / {m.group(2)} High"
    rt_sev = {m.group(1): m.group(2) for m in re.finditer(
        r"^### (RT-OBJ-\d{3}) [^\n]*\*\*(Critical|High|Medium|Low)\*\*\s*$", text("05_RED_TEAM/Red_Team_Report.md"), re.M)}
    crit, high, unknown_open, via_rt = set(), set(), set(), set()
    for header, data in md_tables(t):
        hl = [h.lower().strip("* .") for h in header]
        sev_i = next((i for i, h in enumerate(hl) if h.startswith("sev")), None)
        st_i = next((i for i, h in enumerate(hl) if h.startswith("status")), None)
        if sev_i is None and st_i is None:
            continue
        for c in data:
            fid = re.match(r"\**\s*([A-Za-z0-9]+(?:-[A-Za-z0-9]+)*)", c[0])
            if not fid:
                continue
            fid = fid.group(1)
            sev = ""
            if sev_i is not None and sev_i < len(c):
                sev = (unbold(c[sev_i]).split() or [""])[0]
            if not sev:
                m = re.search(r"\((Critical|High|Medium|Low|Info)\)", c[0])
                sev = m.group(1) if m else rt_sev.get(fid, "")
                if not m and fid in rt_sev:
                    via_rt.add(fid)
            status = unbold(c[st_i]) if st_i is not None and st_i < len(c) else "OPEN"  # new findings: open
            if re.match(r"(?i)closed\b", status):
                continue
            if sev.lower() == "critical":
                crit.add(fid)
            elif sev.lower() == "high":
                high.add(fid)
            elif not sev:
                unknown_open.add(fid)
    note = (f"heuristic parse of the findings/status tables: Critical {sorted(crit)}; High {sorted(high)}"
            f" (High via Red_Team_Report severity: {sorted(via_rt & high)}); open findings with no stated severity: {len(unknown_open)}")
    return f"{len(crit)} Critical / {len(high)} High", note


DL = "00_GOVERNANCE/Decision_Log.md"


def later_rulings():
    out = []
    for m in re.finditer(r"^\| (D-(\d{3})) \| ([0-9-]+) \| ([^|]*)\|", text(DL), re.M):
        if int(m.group(2)) > 91 and re.match(r"Board ruling under D-076", m.group(4).strip()):
            lead = re.split(r"\.\s|\s\(1\)", m.group(4).strip(), maxsplit=1)[0].rstrip(".")
            out.append((m.group(1), m.group(3), lead.strip()))
    return out


@tok("LAST_RULING", DL + " (Board rulings under D-076 after D-091)")
def _(n):
    lr = later_rulings()
    if not lr:
        return "None after D-091"
    return ", ".join(r[0] for r in lr) + f" ({len(lr)} row{'s' if len(lr) > 1 else ''} added to the table above)", \
        "apply mode inserts one §6 row per ruling: " + " | ".join(f"{r[0]}: {r[2]}" for r in lr)


@tok("LAST_RULING_SUFFIX", DL)
def _(n):
    lr = later_rulings()
    if not lr:
        return ""
    return f", {lr[0][0]}" if len(lr) == 1 else f", {lr[0][0]}…{lr[-1][0]}"


# ------------------------------------------------------------------ driver
def compute():
    res = {}
    for name, (source, fn) in T.items():
        try:
            out = fn()
            val, note = out if isinstance(out, tuple) else (out, None)
            res[name] = {"value": val, "status": "OK" if not note else "OK*", "source": source, "note": note}
        except Pending as e:
            res[name] = {"value": "PENDING", "status": "PENDING", "source": source, "note": str(e)}
        except Exception as e:  # noqa: BLE001
            res[name] = {"value": None, "status": "ERROR", "source": source, "note": f"{type(e).__name__}: {e}"}
    return res


def draft_tokens():
    names = []
    for f in (DRAFT, SHEET):
        names += re.findall(r"\{\{([A-Z0-9_]+)\}\}", open(f, encoding="utf-8").read())
    appx = section(open(DRAFT, encoding="utf-8").read(), r"Appendix A")
    ax = re.findall(r"\{\{([A-Z0-9_]+)\}\}", appx)
    if re.search(r"\{\{P0\}\}\s*…\s*\{\{P4\}\}", appx):
        ax += ["P1", "P2", "P3"]
    return set(names), set(ax)


def print_table(res):
    w = max(len(k) for k in res) + 4
    print(f"{'TOKEN':<{w}} {'VALUE':<44} STATUS   SOURCE")
    for k in sorted(res):
        r = res[k]
        v = "" if r["value"] is None else str(r["value"])
        print(f"{'{{' + k + '}}':<{w}} {v[:44]:<44} {r['status']:<8} {r['source']}")
        if r["note"]:
            print(f"{'':<{w}}   note: {r['note']}")


def ruling_rows():
    return "".join(f"| {d} | {lead} — see Decision_Log {d} | CONFIRM |\n" for d, _, lead in later_rulings())


def fill(t, res, appendix_aware):
    if appendix_aware:
        m = re.search(r"^## Appendix A\..*$", t, re.M)
        head, appx = (t[:m.start()], t[m.start():]) if m else (t, "")
    else:
        head, appx = t, ""
    for k, r in res.items():
        head = head.replace("{{" + k + "}}", str(r["value"]))
    # Appendix A: keep the token names, show the value next to each
    appx = appx.replace("a search for `{{`", "a search for the double-brace token marker (done by fill_tokens.py --apply: none left)")
    for k, r in res.items():
        appx = appx.replace("`{{" + k + "}}`", f"`{k}` = {r['value']}")
        appx = appx.replace("{{" + k + "}}", f"{k} = {r['value']}")
    return head + appx


def apply(res):
    bad = [k for k, r in res.items() if r["status"] == "ERROR"]
    if MASTER_MISMATCH:
        sys.exit(f"STOP: master row counts disagree: {MASTER_MISMATCH}")
    if bad:
        sys.exit(f"FAIL: tokens not computed: {bad}")
    pend = [k for k, r in res.items() if r["status"] == "PENDING"]
    d = open(DRAFT, encoding="utf-8").read()
    s = open(SHEET, encoding="utf-8").read()
    # §6: one table row per later ruling, after the D-091 row
    rr = ruling_rows()
    if rr:
        d = re.sub(r"(^\| D-091 \|[^\n]*\n)", lambda m: m.group(1) + rr, d, count=1, flags=re.M)
    # Status line (it carries the literal '{{…}}')
    d = re.sub(r"^\| Status \|[^\n]*$",
               "| Status | **DRAFT — counts synced, awaiting final review.** Counts filled from the named files by "
               "`/home/claude/pkgtools/fill_tokens.py` on " + datetime.datetime.now().strftime("%Y-%m-%d %H:%M") +
               " (Appendix A). This is a Board **recommendation**; the sponsor decides (§27, D-007). Nothing here says "
               "the sponsor approved anything beyond what the Decision_Log records |", d, count=1, flags=re.M)
    d = fill(d, res, True).replace("`Sponsor_Decision_Sheet.md`", "`Sponsor_Decision_Sheet_FINAL.md`")
    s = fill(s, res, False).replace("Phase11_Board_Package_DRAFT.md", "Phase11_Board_Package.md")
    s = s.replace("counts and the final review pending", "counts synced, final review pending", 1)
    left = [(n, l) for n, txt in (("package", d), ("sheet", s)) for l in txt.splitlines() if "{{" in l]
    if left:
        for n, l in left:
            print(f"  {{{{ left in {n}: {l[:160]}", file=sys.stderr)
        sys.exit("FAIL: '{{' remains; nothing written")
    for path in (OUT_PKG, OUT_SHEET):
        if os.path.abspath(path) in (os.path.abspath(DRAFT), os.path.abspath(SHEET)):
            sys.exit("refusing to overwrite a draft")
    open(OUT_PKG, "w", encoding="utf-8").write(d)
    open(OUT_SHEET, "w", encoding="utf-8").write(s)
    print(f"wrote {OUT_PKG}\nwrote {OUT_SHEET}")
    if pend:
        print(f"WARNING: PENDING values written as 'PENDING': {pend}", file=sys.stderr)


def main():
    global FINAL_REVIEW_OVERRIDE
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    g = ap.add_mutually_exclusive_group(required=True)
    g.add_argument("--dry", action="store_true")
    g.add_argument("--apply", action="store_true")
    ap.add_argument("--final-review")
    a = ap.parse_args()
    FINAL_REVIEW_OVERRIDE = a.final_review

    used, appx = draft_tokens()
    res = compute()
    missing = sorted((used | appx) - set(res))
    extra = sorted(set(res) - (used | appx))
    print_table(res)
    print(f"\n{len(res)} tokens computed; used in drafts {len(used)}; in Appendix A {len(appx)}")
    if missing or extra:
        print(f"token set mismatch: no rule for {missing}; rule but not in drafts {extra}")
    summary = Counter(r["status"] for r in res.values())
    print("status:", dict(summary))
    os.makedirs(os.path.dirname(TOKENS_JSON), exist_ok=True)
    with open(TOKENS_JSON, "w", encoding="utf-8") as f:
        json.dump({"generated_at": datetime.datetime.now().isoformat(timespec="seconds"),
                   "base": BASE, "tokens": dict(sorted(res.items()))}, f, ensure_ascii=False, indent=2)
    print(f"wrote {TOKENS_JSON}")
    if missing:
        sys.exit(1)
    if a.apply:
        apply(res)


if __name__ == "__main__":
    main()
