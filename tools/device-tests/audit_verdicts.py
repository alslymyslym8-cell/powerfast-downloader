#!/usr/bin/env python3
"""Read-only device verdict audit. Does not alter the emulator runner or CI exit code.

Usage: python3 tools/device-tests/audit_verdicts.py results/35/verdicts.json
Exit 0 means the audit completed, NOT that the release is ready.
"""
import json
import pathlib
import sys

REQUIRED_R0 = ("S1", "S19", "S2A", "S2B", "S8", "S6", "S7")
BAD_WORDS = ("FAIL", "ERROR", "INCOMPLETE", "NOT PROVEN", "NOT EVALUABLE", "SKIPPED", "PARTIAL")


def audit(path):
    data = json.loads(pathlib.Path(path).read_text(encoding="utf-8"))
    spikes = data.get("spikes", {})
    if not isinstance(spikes, dict):
        raise ValueError("spikes must be an object")
    findings = []
    for name in REQUIRED_R0:
        if name not in spikes:
            findings.append((name, "MISSING", "No verdict recorded"))
    for name, item in sorted(spikes.items()):
        if not isinstance(item, dict):
            findings.append((name, "INVALID", "Spike verdict must be an object"))
            continue
        status = str(item.get("status", ""))
        verdict = str(item.get("verdict", ""))
        upper = (status + " " + verdict).upper()
        if "N/A" in upper and not any(word in upper for word in BAD_WORDS):
            findings.append((name, "NOT_APPLICABLE", verdict))
        elif any(word in upper for word in BAD_WORDS):
            findings.append((name, "REVIEW", verdict))
        elif status.upper() in ("N/A", "N\u002fA"):
            findings.append((name, "NOT_APPLICABLE", verdict))
        if name == "S2A":
            details = item.get("details", {})
            triggers = details.get("perTrigger", {}) if isinstance(details, dict) else {}
            if isinstance(triggers, dict):
                for trigger, metrics in triggers.items():
                    if not isinstance(metrics, dict):
                        continue
                    try:
                        cost = float(metrics["checkpointCostFractionMax"])
                    except (KeyError, ValueError, TypeError):
                        continue
                    if cost > 0.05:
                        findings.append((name, "THRESHOLD", f"{trigger}: checkpoint cost {cost:.2%} exceeds 5%"))
    return findings


def main(argv):
    if len(argv) < 2:
        print("Usage: audit_verdicts.py verdicts.json [verdicts.json ...]", file=sys.stderr)
        return 2
    total = 0
    for file in argv[1:]:
        try:
            findings = audit(file)
        except (OSError, ValueError, TypeError) as exc:
            print(f"{file}: audit input error: {exc}", file=sys.stderr)
            return 2
        print(f"\n{file}: {len(findings)} finding(s)")
        for name, kind, detail in findings:
            print(f"  {name}: {kind}: {detail}")
        total += len(findings)
    print(f"\nAUDIT COMPLETE: {total} finding(s); no release verdict or CI gate applied.")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
