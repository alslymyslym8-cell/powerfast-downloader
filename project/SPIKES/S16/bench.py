#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). S16 driver: runs the spike downloader under a scenario, samples
# /proc/net/tcp for ESTABLISHED client sockets to the server port (socket-level evidence of TCP connection
# count; tcpdump is not installed), verifies the result, and appends a CSV row.
import csv, hashlib, os, random, subprocess, sys, threading, time

C = "/home/claude/project/SPIKES/_rig/classes"
ENV = dict(os.environ, JAVA_TOOL_OPTIONS="", _JAVA_OPTIONS="")
WORK = "/home/claude/spike_work/s16"; os.makedirs(WORK, exist_ok=True)

def est_conns(port):
    n = 0; ph = f"{port:04X}"
    for fn in ("/proc/net/tcp", "/proc/net/tcp6"):
        try:
            for line in open(fn).read().splitlines()[1:]:
                p = line.split()
                if p[3] == "01" and p[2].split(":")[1] == ph: n += 1
        except FileNotFoundError: pass
    return n

def h2_sha(size):
    block = random.Random(42).randbytes(1 << 20); h = hashlib.sha256(); left = size
    while left > 0:
        n = min(left, len(block)); h.update(block[:n]); left -= n
    return h.hexdigest()

def file_sha(p):
    h = hashlib.sha256()
    with open(p, "rb") as f:
        while True:
            b = f.read(1 << 20)
            if not b: break
            h.update(b)
    return h.hexdigest()

def run(scenario, url, port, args, rep, outcsv, kind="fault"):
    out = f"{WORK}/{scenario}_{rep}.bin"
    for p in (out, out + ".journal"):
        if os.path.exists(p): os.remove(p)
    samples = []; stop = threading.Event()
    def sampler():
        while not stop.is_set():
            samples.append(est_conns(port)); time.sleep(0.05)
    th = threading.Thread(target=sampler); th.start()
    t0 = time.time()
    r = subprocess.run(["java", "-cp", C, "Seg", url, out] + args, capture_output=True, env=ENV, timeout=900)
    wall = time.time() - t0
    stop.set(); th.join()
    line = r.stdout.decode().strip().splitlines()[-1] if r.stdout else ""
    kv = dict(x.split("=", 1) for x in line.split()[1:] if "=" in x)
    size = int(kv.get("size", 0)); secs = float(kv.get("secs", "nan"))
    if kind == "fault":
        v = subprocess.run(["java", "-cp", C, "Verify", out, kv.get("etag", ""), "42"], capture_output=True, env=ENV)
        ok = v.stdout.decode().startswith("MATCH")
    else:
        ok = file_sha(out) == h2_sha(size)
    row = dict(scenario=scenario, rep=rep, args=" ".join(args), size=size, secs=f"{secs:.3f}", wall=f"{wall:.3f}",
               MBps=f"{size / secs / 1e6:.2f}" if secs == secs and secs > 0 else "", max_tcp_conns=max(samples) if samples else 0,
               segs=kv.get("segs", ""), splits=kv.get("split", "0"), verify="MATCH" if ok else "MISMATCH", rc=r.returncode)
    new = not os.path.exists(outcsv)
    with open(outcsv, "a", newline="") as f:
        w = csv.DictWriter(f, fieldnames=list(row));
        if new: w.writeheader()
        w.writerow(row)
    print(row, flush=True)
    os.remove(out);
    if os.path.exists(out + ".journal"): os.remove(out + ".journal")

if __name__ == "__main__":
    # usage: bench.py outcsv scenario url port kind reps -- downloader args...
    outcsv, scenario, url, port, kind, reps = sys.argv[1:7]
    args = sys.argv[8:] if len(sys.argv) > 7 and sys.argv[7] == "--" else []
    for rep in range(1, int(reps) + 1):
        run(scenario, url, int(port), args, rep, outcsv, kind)
