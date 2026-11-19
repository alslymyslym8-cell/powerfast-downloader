#!/usr/bin/env python3
"""
Copies the small text results of a device-tests run into the `device-results` branch layout:
    <dest>/<api>/...   from   <incoming>/results-api-<api>/...
Only JSON/CSV/log/text files up to --max-kib each are copied (no pcaps, no APKs); everything else is
listed in NOT_COMMITTED.txt (it stays in the run's artifacts). Writes <dest>/RUN.md with the evidence label.
Standard library only.
"""
import argparse
import json
import os
import shutil
import sys

EVIDENCE = ("emulator, class D — not a real device; power cut = host kill of the emulator process, "
            "host page cache may retain writes the guest did not flush")
TEXT = (".json", ".jsonl", ".csv", ".log", ".txt", ".md", ".properties", ".png")  # png: S9 screenshots


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--incoming", required=True)
    p.add_argument("--dest", required=True)
    p.add_argument("--max-kib", type=int, default=3072)
    p.add_argument("--run-url", default="")
    p.add_argument("--sha", default="")
    p.add_argument("--inputs", default="{}")
    a = p.parse_args()
    os.makedirs(a.dest, exist_ok=True)
    apis, skipped, rows = [], [], []
    for art in sorted(os.listdir(a.incoming)) if os.path.isdir(a.incoming) else []:
        if not art.startswith("results-api-"):
            continue
        api = art[len("results-api-"):]
        apis.append(api)
        src_root = os.path.join(a.incoming, art)
        for dirpath, _, files in os.walk(src_root):
            for name in files:
                src = os.path.join(dirpath, name)
                rel = os.path.relpath(src, src_root)
                size = os.path.getsize(src)
                if not name.endswith(TEXT) or size > a.max_kib * 1024:
                    skipped.append("%s/%s (%d bytes)" % (api, rel, size))
                    continue
                dst = os.path.join(a.dest, api, rel)
                os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copyfile(src, dst)
        v = os.path.join(src_root, "verdicts.json")
        if os.path.exists(v):
            try:
                for k, s in json.load(open(v, encoding="utf-8")).get("spikes", {}).items():
                    rows.append("| %s | %s | %s | %s |" % (api, k, s.get("status"), str(s.get("verdict")).replace("|", "/")))
            except ValueError:
                rows.append("| %s | verdicts.json unreadable | | |" % api)
        else:
            rows.append("| %s | no verdicts.json (job did not finish?) | | |" % api)
    with open(os.path.join(a.dest, "NOT_COMMITTED.txt"), "w", encoding="utf-8") as f:
        f.write("# Files kept only in the run's artifacts (binary or larger than %d KiB)\n" % a.max_kib)
        f.write("\n".join(skipped) + "\n")
    with open(os.path.join(a.dest, "RUN.md"), "w", encoding="utf-8") as f:
        f.write("# Device tests run\n\n> **Evidence: %s**\n\n" % EVIDENCE)
        f.write("- Run: %s\n- Commit: %s\n- Inputs: `%s`\n- API levels with results: %s\n\n" % (
            a.run_url, a.sha, a.inputs, ", ".join(apis) or "none"))
        f.write("| API | Spike | Run status | Verdict |\n|---|---|---|---|\n" + "\n".join(rows) + "\n")
    print("collected %d API level(s), %d file(s) not committed" % (len(apis), len(skipped)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
