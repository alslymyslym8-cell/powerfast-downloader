#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). X2: cost of one progress checkpoint for D active downloads x S segments each,
# comparing SQLite journal modes (the engine under Room) with an atomic-rename journal file.
# Measures per-checkpoint latency and bytes written to the storage layer (/proc/self/io write_bytes).
import csv, os, sqlite3, statistics, sys, time, zlib

WORK = "/home/claude/spike_work/x2"; os.makedirs(WORK, exist_ok=True)
OUT = sys.argv[1]; N = int(sys.argv[2]) if len(sys.argv) > 2 else 200

def wbytes():
    for l in open("/proc/self/io"):
        if l.startswith("write_bytes:"): return int(l.split()[1])

def bench_sqlite(jmode, sync, downloads, segs):
    p = f"{WORK}/j_{jmode}_{sync}.db"
    for s in ("", "-wal", "-shm", "-journal"):
        if os.path.exists(p + s): os.remove(p + s)
    db = sqlite3.connect(p, isolation_level=None)
    db.execute(f"PRAGMA journal_mode={jmode}"); db.execute(f"PRAGMA synchronous={sync}")
    db.execute("CREATE TABLE segment(id INTEGER PRIMARY KEY, download_id INTEGER, start INTEGER, end_ INTEGER, committed INTEGER, state INTEGER)")
    db.execute("CREATE INDEX seg_dl ON segment(download_id)")
    db.execute("BEGIN")
    for d in range(downloads):
        for s in range(segs): db.execute("INSERT INTO segment VALUES(NULL,?,?,?,?,0)", (d, s << 30, (s + 1) << 30, s << 30))
    db.execute("COMMIT")
    lat = []; w0 = wbytes()
    for i in range(N):
        t = time.perf_counter()
        db.execute("BEGIN")
        db.executemany("UPDATE segment SET committed=committed+65536 WHERE id=?", [(k + 1,) for k in range(downloads * segs)])
        db.execute("COMMIT")
        lat.append(time.perf_counter() - t)
    w1 = wbytes(); db.close()
    return lat, (w1 - w0) / N

def bench_file(downloads, segs):
    p = f"{WORK}/journal.txt"; d = os.open(WORK, os.O_RDONLY)
    lat = []; w0 = wbytes(); pos = [s << 30 for s in range(downloads * segs)]
    for i in range(N):
        t = time.perf_counter()
        pos = [x + 65536 for x in pos]
        body = "BADM-SPIKE-1\n" + "\n".join(f"{x} {x + 1000} {x}" for x in pos)
        data = (body + f"\ncrc {zlib.crc32(body.encode())}\n").encode()
        fd = os.open(p + ".tmp", os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o644)
        os.write(fd, data); os.fsync(fd); os.close(fd)
        os.replace(p + ".tmp", p); os.fsync(d)
        lat.append(time.perf_counter() - t)
    w1 = wbytes(); os.close(d)
    return lat, (w1 - w0) / N

rows = []
for downloads, segs in [(1, 8), (8, 8), (8, 32)]:
    cfgs = [("WAL", "NORMAL"), ("WAL", "FULL"), ("DELETE", "FULL"), ("FILE", "rename+fsync")]
    for jm, sy in cfgs:
        lat, wb = bench_file(downloads, segs) if jm == "FILE" else bench_sqlite(jm, sy, downloads, segs)
        lat_ms = sorted(x * 1000 for x in lat)
        row = dict(downloads=downloads, segments_per_download=segs, rows=downloads * segs, journal=jm, sync=sy, checkpoints=N,
                   p50_ms=f"{statistics.median(lat_ms):.3f}", p95_ms=f"{lat_ms[int(0.95 * len(lat_ms)) - 1]:.3f}",
                   max_ms=f"{lat_ms[-1]:.3f}", write_bytes_per_ckpt=int(wb),
                   write_bytes_per_hour_at_2s=int(wb * 1800))
        rows.append(row); print(row, flush=True)
with open(OUT, "w", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0])); w.writeheader(); w.writerows(rows)
