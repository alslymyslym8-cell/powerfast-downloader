#!/usr/bin/env python3
"""STATIC audit (D-114): summarise Android Lint XML and detekt checkstyle XML reports.

Usage: python3 -I summarize.py <report-dir>   (writes <report-dir>/SUMMARY.md and prints it)
Lists every Error/Fatal lint issue and every issue in the Security / Correctness:crash-class ids,
plus counts per id; and detekt counts per rule with each potential-bugs/coroutines/exceptions finding.
"""
import collections
import pathlib
import sys
import xml.etree.ElementTree as ET

CRASH_IDS = {
    "NewApi", "InlinedApi", "MissingPermission", "UnspecifiedImmutableFlag", "MissingTranslation",
    "StringFormatMatches", "StringFormatInvalid", "StringFormatCount", "ForegroundServiceType",
    "ForegroundServicePermission", "NotificationPermission", "ProtectedPermissions", "ScopedStorage",
    "WakelockTimeout", "Wakelock", "UnspecifiedRegisterReceiverFlag", "MutableImplicitPendingIntent",
    "MissingClass", "Instantiatable", "MissingDefaultResource", "ResourceType", "WrongConstant",
    "Range", "MissingSuperCall", "WrongThread", "UnsafeOptInUsageError", "RestrictedApi",
    "StateFlowValueCalledInComposition", "CoroutineCreationDuringComposition",
    "FlowOperatorInvokedInComposition", "UnrememberedMutableState", "ScheduleExactAlarm",
    "InvalidPackage", "DuplicateActivity", "MissingClass", "ExactAlarm", "UnsafeIntentLaunch",
    "UnsafeImplicitIntentLaunch", "ExportedService", "ExportedReceiver", "ExportedContentProvider",
}

def lint(out, d):
    files = sorted(d.glob("lint-*.xml"))
    out.append("## Android Lint\n")
    for f in files:
        try:
            root = ET.parse(f).getroot()
        except ET.ParseError as e:
            out.append(f"- {f.name}: unreadable ({e})\n"); continue
        issues = root.findall("issue")
        sev = collections.Counter(i.get("severity") for i in issues)
        ids = collections.Counter((i.get("severity"), i.get("id")) for i in issues)
        out.append(f"### {f.name}: {len(issues)} issues {dict(sev)}\n")
        out.append("| severity | id | count |\n|---|---|---|\n")
        for (s, i), n in sorted(ids.items(), key=lambda x: (x[0][0] or "", -x[1])):
            out.append(f"| {s} | {i} | {n} |\n")
        out.append("\n#### Error/Fatal, Security and crash-class issues\n")
        for i in issues:
            s, iid, cat = i.get("severity"), i.get("id"), i.get("category") or ""
            if s in ("Error", "Fatal") or "Security" in cat or iid in CRASH_IDS:
                loc = i.find("location")
                where = f"{loc.get('file')}:{loc.get('line')}" if loc is not None else "?"
                where = where.replace(str(pathlib.Path.cwd()) + "/", "")
                out.append(f"- [{s}] {iid} ({cat}) {where} — {i.get('message')}\n")
        out.append("\n")

CFG = pathlib.Path(__file__).resolve().parents[1] / "detekt" / "detekt-audit.yml"
BUG_RULES = {l.split(":")[0].strip() for l in CFG.read_text().splitlines()
             if l.startswith("  ") and ": {" in l}

def detekt(out, d):
    f = d / "detekt.xml"
    out.append("## detekt\n")
    if not f.exists():
        out.append("- no detekt.xml\n"); return
    root = ET.parse(f).getroot()
    rules = collections.Counter()
    keep = []
    for file in root.findall("file"):
        for e in file.findall("error"):
            src = e.get("source", "")
            rules[src] += 1
            if src.split(".")[-1] in BUG_RULES:
                name = file.get("name", "").replace(str(pathlib.Path.cwd()) + "/", "")
                keep.append(f"- {src} {name}:{e.get('line')} — {e.get('message')}\n")
    out.append(f"{sum(rules.values())} findings\n\n| rule | count |\n|---|---|\n")
    for r, n in rules.most_common():
        out.append(f"| {r} | {n} |\n")
    out.append("\n### potential-bugs / coroutines / exceptions findings\n")
    out.extend(keep)

def main():
    d = pathlib.Path(sys.argv[1])
    out = ["# Static analysis summary\n\n"]
    lint(out, d)
    detekt(out, d)
    text = "".join(out)
    (d / "SUMMARY.md").write_text(text)
    print(text)

main()
