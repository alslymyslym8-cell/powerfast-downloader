# X3 — Pre-allocation, sparse files and multi-writer positional writes (server analogue of S1/S19)

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: build_plan.md §3.8 (storage), §6 rows S1 and S19 · Limits: **measured on a server workspace: ext4 on a VM virtio disk, not an Android phone.** No FUSE, no SAF, no FAT32/exFAT, no SD card. It does not answer S1 or S19. It only sets an ext4 reference and checks the pre-allocation assumptions in the spike engine.

**ملخص عربي:** على ext4 في الخادم: إنشاء ملف 4 GiB بشكل sparse يأخذ 1 ms ولا يحجز أي مساحة. الحجز بـ `posix_fallocate` يأخذ 9 ms ويحجز المساحة كاملة. الكتابة بالأصفار تأخذ 6.2 ثانية. مع 8 أو 32 كاتباً متزامناً، الملف الـ sparse يتشظى أكثر (حتى 65 extent مقابل 18)، ومرحلة الكتابة أبطأ مرتين إلى أربع، لكن الزمن الكلي مع fsync متقارب. التوصية: الحجز الحقيقي (fallocate أو `allocateBytes`) حيث يتاح، والتحقق على أجهزة حقيقية.

## Question
On a Linux filesystem, what do sparse pre-sizing, `posix_fallocate` and zero-fill cost for a file over 4 GiB? Does the number of concurrent positional writers (1, 8, 32) change throughput or fragmentation?
Criterion (own): a behaviour matrix with measured numbers; no pass threshold in the build plan for a server run.

## Setup
Linux VM kernel 6.18.44, 2 vCPU, 8 GB RAM, ext4 (`/dev/vda`, mount options include `discard`). Python 3.13.18 (`os.ftruncate`, `os.posix_fallocate`, `os.pwrite` from threads, which release the GIL), `filefrag` for extents. Page cache dropped (`/proc/sys/vm/drop_caches`) before each write test (succeeded). Script `prealloc_bench.py`.

## Raw numbers
`prealloc.csv` (15 rows).

### Allocation of a 4 GiB + 12,345 B file (measured, includes fsync)
| Method | Seconds | Allocated bytes | Extents |
|---|---|---|---|
| sparse `ftruncate` (= Java `setLength`) | 0.001 | 0 | 0 |
| `posix_fallocate` | 0.009 | 4,294,987,776 | 35 |
| zero-fill (8 MiB writes) | 6.195 | 4,294,987,776 | 35 |

### 2 GiB written by W concurrent positional writers, 64 KiB chunks (measured, 2 repetitions)
| Pre-allocation | Writers | Total s incl. fsync (rep1 / rep2) | Write phase s (rep1 / rep2) | MB/s (rep1 / rep2) | Extents after (rep1 / rep2) |
|---|---|---|---|---|---|
| sparse | 1 | 1.926 / 1.717 | 1.376 / 1.068 | 1115 / 1250 | 18 / 18 |
| sparse | 8 | 1.903 / 2.946 | 1.387 / 2.171 | 1129 / 729 | 35 / 30 |
| sparse | 32 | 2.601 / 2.275 | 1.829 / 1.459 | 826 / 944 | 65 / 49 |
| fallocate | 1 | 1.831 / 1.415 | 0.517 / 0.556 | 1173 / 1518 | 18 / 18 |
| fallocate | 8 | 2.372 / 1.686 | 0.481 / 0.542 | 905 / 1274 | 18 / 18 |
| fallocate | 32 | 2.533 / 2.663 | 0.520 / 0.606 | 848 / 807 | 18 / 18 |

## Verdict
**INCONCLUSIVE for S1/S19** (wrong platform by design). Measured ext4 facts:
1. Sparse pre-sizing is free but reserves nothing, so "disk full" can appear mid-download. `fallocate` reserves 4 GiB in 9 ms.
2. Concurrent writers fragment a sparse file (18 → 35 → up to 65 extents). A fallocated file stays at 18 extents.
3. The write phase is 2–4× faster into a fallocated file (no block allocation on the write path). The total time including fsync is similar on this VM disk, and the spread between repetitions is up to about 55%.

## What it means for the architecture
1. Prefer real reservation (`fallocate` / `StorageManager.allocateBytes`) on internal storage. Fall back to sparse plus a free-space check with a margin. Keep the S19 device test to learn what public volumes and SD/exFAT actually support.
2. More writers do not speed up local disk writes. Above about 8 segments, the reason to add connections is the network, not storage. On SAF/FUSE (S1) the per-write cost is expected to be higher, so the "internal temp segments then merge" fallback stays a live option until S1 runs on devices.
3. The spike engine pre-sizes sparse (`setLength`). The S2 resume check "file length ≥ highest offset" works with sparse files. Holes read as zeros, which is why S2 verifies by SHA-256 and not by length.
