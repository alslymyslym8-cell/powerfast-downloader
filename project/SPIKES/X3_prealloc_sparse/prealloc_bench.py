#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). X3: pre-allocation strategies and multi-writer positional writes on the
# workspace filesystem (ext4 on a VM disk). Measures allocation time, allocated blocks, extents (filefrag),
# and throughput of W concurrent positional writers (os.pwrite releases the GIL) including the final fsync.
import csv, os, subprocess, sys, threading, time

WORK = "/home/claude/spike_work/x3"; os.makedirs(WORK, exist_ok=True)
OUT = sys.argv[1]
GiB = 1 << 30

def extents(p):
    o = subprocess.run(["filefrag", p], capture_output=True, text=True).stdout.strip()
    try: return int(o.split(":")[1].split()[0])
    except Exception: return -1

def alloc(p, size, how):
    if os.path.exists(p): os.remove(p)
    t = time.perf_counter()
    fd = os.open(p, os.O_RDWR | os.O_CREAT, 0o644)
    if how == "sparse_truncate": os.ftruncate(fd, size)
    elif how == "posix_fallocate": os.posix_fallocate(fd, 0, size)
    elif how == "zero_fill":
        z = b"\0" * (8 << 20); off = 0
        while off < size: off += os.pwrite(fd, z[:min(len(z), size - off)], off)
    os.fsync(fd); os.close(fd)
    return time.perf_counter() - t

def drop_caches():
    try:
        os.sync(); open("/proc/sys/vm/drop_caches", "w").write("3\n"); return True
    except Exception: return False

def write_test(p, size, writers, chunk=1 << 16):
    fd = os.open(p, os.O_RDWR)
    buf = os.urandom(chunk)
    per = size // writers
    def w(i):
        off = i * per; end = size if i == writers - 1 else (i + 1) * per
        while off < end:
            n = min(chunk, end - off); os.pwrite(fd, buf[:n], off); off += n
    t = time.perf_counter()
    th = [threading.Thread(target=w, args=(i,)) for i in range(writers)]
    [x.start() for x in th]; [x.join() for x in th]
    tw = time.perf_counter() - t
    os.fsync(fd); tt = time.perf_counter() - t
    os.close(fd)
    return tw, tt

rows = []
dc = drop_caches()
# 1. allocation of a >4 GiB file (FAT32 limit check is meaningless here; ext4 has no 4 GiB limit)
for how in ["sparse_truncate", "posix_fallocate", "zero_fill"]:
    p = f"{WORK}/alloc_{how}.bin"; size = 4 * GiB + 12345
    secs = alloc(p, size, how); st = os.stat(p)
    rows.append(dict(test="alloc_4GiB+", method=how, size=size, writers="", secs=f"{secs:.3f}", write_secs="", MBps="",
                     allocated_bytes=st.st_blocks * 512, extents=extents(p), drop_caches=dc))
    print(rows[-1], flush=True); os.remove(p)
# 2. concurrent positional writers into a 2 GiB file, sparse vs fallocated
for how in ["sparse_truncate", "posix_fallocate"]:
    for writers in [1, 8, 32]:
        for rep in (1, 2):
            p = f"{WORK}/w_{how}_{writers}.bin"; size = 2 * GiB
            alloc(p, size, how); drop_caches()
            tw, tt = write_test(p, size, writers)
            st = os.stat(p)
            rows.append(dict(test=f"pwrite_2GiB_rep{rep}", method=how, size=size, writers=writers, secs=f"{tt:.3f}", write_secs=f"{tw:.3f}",
                             MBps=f"{size / tt / 1e6:.1f}", allocated_bytes=st.st_blocks * 512, extents=extents(p), drop_caches=dc))
            print(rows[-1], flush=True); os.remove(p)
with open(OUT, "w", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(rows[0])); w.writeheader(); w.writerows(rows)
