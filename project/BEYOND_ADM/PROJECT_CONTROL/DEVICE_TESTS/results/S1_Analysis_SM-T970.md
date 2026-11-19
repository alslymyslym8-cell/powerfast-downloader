# S1 result — Galaxy Tab S7+ (SM-T970), Android 13, One UI, patch 2024-08-01 — 2026-11-19 06:38

2 GiB file, 64 KiB chunks, final sync included, internal storage.

| Back-end | 8 writers | 16 writers | 32 writers |
|---|---|---|---|
| direct-internal (filesDir) | 758.9 MB/s | 692.9 | 653.6 |
| direct-app-external (FUSE) | 749.6 | **45.1** | **26.0** |
| MediaStore Downloads | **61.4** | 22.8 | 29.0 |
| SAF folder | not run | not run | not run |

Positional (random-offset) writes worked on every back-end.

## Reading (lead, provisional — one device, one run)
1. App-private storage is fast and scales; more writers make it slightly slower, not faster.
2. App-specific external storage (FUSE) is as fast as private storage at 8 writers but collapses 16–29× at 16 and 32 writers on this device.
3. Writing a file in place through MediaStore is about 12× slower than direct storage even at 8 writers.
4. The SAF part (criterion: SAF ≥ 70 % of direct on the same medium) was not run — the folder picker step is still needed.

## Consequences proposed for the design (for the Board at R0 exit; not yet decided)
- The engine writes downloads into app-private or app-specific storage and moves/publishes the finished file to the public folder (MediaStore/SAF) at completion, instead of writing in place through MediaStore.
- At most 8 concurrent writers per file on FUSE paths; segment count above 8 is served by more connections feeding fewer writers, not by more writers.
- Needs: the SAF run, and the same test on a second phone (S23/S24 Ultra, Android 14+), before deciding. Single run: no variance yet.
