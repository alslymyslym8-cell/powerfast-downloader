#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). Aggregates S2 kill-campaign CSVs into kill_cycles.csv and prints a summary.
import csv, sys, collections, statistics
srcs = sys.argv[2:]; out = sys.argv[1]
rows = []
for s in srcs:
    tag = s.split("/")[-1].replace(".csv", "")
    for r in csv.DictReader(open(s)):
        r["campaign"] = tag; rows.append(r)
fields = ["campaign"] + [k for k in rows[0].keys() if k != "campaign"]
if "crashmodel_violation_any_run" not in fields: fields.append("crashmodel_violation_any_run")
with open(out, "w", newline="") as f:
    w = csv.DictWriter(f, fieldnames=fields, extrasaction="ignore"); w.writeheader(); w.writerows(rows)
by = collections.defaultdict(list)
for r in rows: by[r["campaign"]].append(r)
for c, rs in by.items():
    kills = sum(int(r["kills"]) for r in rs); ok = sum(r["verify"] == "MATCH" for r in rs)
    viol = sum(r.get("crashmodel_violation_any_run") == "True" for r in rs)
    print(f"{c}: jobs={len(rs)} kills={kills} match={ok} mismatch={sum(r['verify']=='MISMATCH' for r in rs)} other={[r['result'] for r in rs if r['result']!='COMPLETED']} crashmodel_viol_jobs={viol}")
main = [r for r in rows if not r["campaign"].startswith("s2_neg")]
sizes = collections.Counter()
for r in main:
    s = int(r["size"]); b = "1MiB" if s < 2e6 else "16MiB" if s < 2e7 else "128MiB" if s < 2e8 else "512MiB" if s < 1e9 else "2GiB"
    sizes[b] += int(r["kills"])
print("kills by size:", dict(sizes))
print("kills by mode:", dict(collections.Counter({m: sum(int(r['kills']) for r in main if r['mode'] == m) for m in {r['mode'] for r in main}})))
ev = collections.Counter()
for r in main:
    for kv in r["final_run_events"].split():
        k, v = kv.split("=", 1)
        if k not in ("netBytes", "segs"): ev[k] += int(v)
print("final-run events (summed):", dict(ev))
pk = [int(r["overhead_per_kill_bytes"]) / (int(r["size"]) / float(r["final_secs"]) if r["final_secs"] else 1) for r in main if r["overhead_per_kill_bytes"] and r["final_secs"]]
print("re-download per kill, in seconds of transfer at the job's rate: median=%.2f p90=%.2f" % (statistics.median(pk), sorted(pk)[int(0.9 * len(pk))]))
