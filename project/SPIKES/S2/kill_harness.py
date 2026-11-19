#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). S2 kill -9 / resume campaign driver.
# Starts the Java downloader, kills it with SIGKILL at random points, restarts it until it completes,
# then verifies the file by SHA-256 against the server's deterministic generator.
import csv, os, random, signal, subprocess, sys, time, urllib.request

C = "/home/claude/project/SPIKES/_rig/classes"
WORK = "/home/claude/spike_work/s2"
ENV = dict(os.environ, JAVA_TOOL_OPTIONS="", _JAVA_OPTIONS="")
PORT = int(sys.argv[1]); OUTCSV = sys.argv[2]; TARGET_KILLS = int(sys.argv[3]); SEED = int(sys.argv[4])
EXTRA = sys.argv[5].split() if len(sys.argv) > 5 and sys.argv[5] else []   # extra downloader args (e.g. bug=...)
JOB_PREFIX = sys.argv[6] if len(sys.argv) > 6 else "j"
SIZES = [int(x) for x in sys.argv[7].split(",")] if len(sys.argv) > 7 else None
rnd = random.Random(SEED)
os.makedirs(WORK, exist_ok=True)

MiB = 1 << 20
def pick_size():
    if SIZES: return rnd.choice(SIZES)
    r = rnd.random()
    if r < 0.25: return 1 * MiB + rnd.randint(0, 4096)
    if r < 0.50: return 16 * MiB + rnd.randint(0, 99999)
    if r < 0.75: return 128 * MiB + rnd.randint(0, 99999)
    if r < 0.93: return 512 * MiB + rnd.randint(0, 99999)
    return 2048 * MiB  # 2 GiB, sparse pre-sized

def meta(fid, size):
    with urllib.request.urlopen(f"http://127.0.0.1:{PORT}/meta/{fid}/{size}", timeout=10) as r:
        v, s, served = r.read().decode().split()
        return int(v), int(s), int(served)

fields = ["job", "size", "mode", "conns", "kills", "runs", "final_secs", "wall_secs", "result", "etag", "server_version",
          "served_bytes", "overhead_bytes", "overhead_per_kill_bytes", "final_run_events", "verify", "crashmodel_violation_any_run"]
new = not os.path.exists(OUTCSV)
fo = open(OUTCSV, "a", newline=""); w = csv.DictWriter(fo, fieldnames=fields)
if new: w.writeheader()
total_kills = 0; job = 0
while total_kills < TARGET_KILLS:
    job += 1
    size = pick_size()
    mode = rnd.choice(["dynamic", "dynamic", "dynamic", "fixed", "single"])
    conns = 1 if mode == "single" else rnd.choice([2, 4, 4, 8])
    target_secs = rnd.uniform(6, 14)
    rate = max(20000, int(size / target_secs / conns))
    fid = f"{JOB_PREFIX}{SEED}_{job}"
    url = f"http://127.0.0.1:{PORT}/f/{fid}/{size}?rate={rate}"
    out = f"{WORK}/{fid}.bin"
    for p in (out, out + ".journal", out + ".journal.tmp", out + ".VIOLATION"):
        if os.path.exists(p): os.remove(p)
    kills_planned = rnd.randint(5, 40)
    kills = 0; runs = 0; t0 = time.time(); result = "?"; line = ""
    while True:
        runs += 1
        cmd = ["java", "-cp", C, "Seg", url, out, f"conns={conns}", f"mode={mode}", "stallMs=3000", "minSeg=262144"] + EXTRA
        p = subprocess.Popen(cmd, stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, env=ENV)
        if kills < kills_planned:
            delay = rnd.uniform(0.3, 2.5)
            try:
                o, _ = p.communicate(timeout=delay)
            except subprocess.TimeoutExpired:
                os.kill(p.pid, signal.SIGKILL); p.wait(); kills += 1; total_kills += 1
                continue
        else:
            try:
                o, _ = p.communicate(timeout=900)
            except subprocess.TimeoutExpired:
                os.kill(p.pid, signal.SIGKILL); p.wait(); result = "TIMEOUT"; break
        if p.returncode == 0:
            line = o.decode().strip().splitlines()[-1] if o else ""
            result = "COMPLETED"; break
        else:
            result = f"EXIT{p.returncode}"
            break
    wall = time.time() - t0
    etag = ""; verify = ""; fsecs = ""
    if result == "COMPLETED":
        kv = dict(x.split("=", 1) for x in line.split()[1:] if "=" in x)
        etag = kv.get("etag", ""); fsecs = kv.get("secs", "")
        v = subprocess.run(["java", "-cp", C, "Verify", out, etag, "42"], capture_output=True, env=ENV)
        verify = v.stdout.decode().strip().split(" ")[0]
    sv, ss, served = meta(fid, size)
    ov = served - (int(etag.replace('"', '').split("-")[1]) if etag else size)
    events = " ".join(x for x in line.split()[1:] if not x.startswith(("etag=", "size=", "secs=")))
    w.writerow(dict(job=fid, size=size, mode=mode, conns=conns, kills=kills, runs=runs, final_secs=fsecs, wall_secs=f"{wall:.1f}",
                    result=result, etag=etag, server_version=f"v{sv}-{ss}", served_bytes=served, overhead_bytes=ov,
                    overhead_per_kill_bytes=(ov // kills if kills else ""), final_run_events=events, verify=verify, crashmodel_violation_any_run=os.path.exists(out + ".VIOLATION")))
    fo.flush()
    print(f"{fid} size={size} {mode}/{conns} kills={kills} {result} {verify} total_kills={total_kills}", flush=True)
    if verify == "MATCH":
        for p in (out, out + ".journal"):
            if os.path.exists(p): os.remove(p)
fo.close()
