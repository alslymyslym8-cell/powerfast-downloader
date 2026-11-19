# ADR-006 — Storage back-ends: MediaStore by default, SAF and all-files access as user choices

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed; **X3 INCONCLUSIVE for phones** (ext4 reference only); S1, S19 pending
Inputs: BP §3.8; T7 §2; BC V23–V25, M7; SPIKES/X3_prealloc_sparse/RESULT.md; review F-4. Limits: SAF/FUSE random-write cost, sparse-file behaviour on exFAT, `allocateBytes` on public volumes and MediaStore on SD are all UNKNOWN.

**ملخص عربي.** ثلاثة أنماط تخزين خلف واجهة واحدة: الافتراضي MediaStore (مجلد التنزيلات) بلا أي صلاحية؛ واختيارياً SAF لمجلد يختاره المستخدم؛ واختيارياً «الوصول لكل الملفات» لمن يريد أي مجلد أو بطاقة SD. نخزّن معرّفاً ثابتاً للوجهة لا مساراً فقط. على الوسائط القابلة للإزالة قد نكتب المقاطع في ملفات مؤقتة داخلية ثم نضمّها، بحسب نتيجة القياس.

## Context

- **X3 (filed, VM ext4, not a phone):** a 4 GiB file pre-sized sparse in 0.001 s but reserved 0 bytes; `posix_fallocate` reserved the full size in 0.009 s; zero-fill took 6.195 s. With 8 or 32 concurrent positional writers a sparse file fragmented to 30–65 extents while a fallocated file stayed at 18; the write phase was 2–4× faster into the fallocated file, while total time including fsync was similar (spread up to about 55 %). Verdict INCONCLUSIVE for S1/S19 by design: no FUSE, SAF, FAT32/exFAT or SD card was tested.

- `MANAGE_EXTERNAL_STORAGE` gives shared storage, SD and USB-OTG roots and direct paths; not `Android/data` (BC V23).
- SAF tree picker on Android 11+ cannot grant the internal root, the root of reliable SD volumes, or `Download`; persistable grants exist; `DocumentFile.canWrite()` is unreliable (BC V24, V25).
- MediaStore Downloads with `IS_PENDING` needs no permission for own files (BP §3.8). Random access through direct paths on FUSE may be up to twice as slow (BP §3.8, as stated there).
- ADM and 1DM both handle FAT32's 4 GB limit (1DM: "FAT32 4 GB error", `onedm_android_apk.md` line 2312).

## Options

| Option | For | Against |
|---|---|---|
| A. All-files access as default | Any folder, SD and OTG with paths; like classic managers | Heavy permission at first run; off-Play policy reading is an inference (BC V23) |
| B. SAF only | User-chosen folders; no broad permission | Cannot pick `Download` or root; unreliable write checks; seek support on SD unknown |
| C. App-private storage, export on completion | Fastest writes; no permissions | Double space and copy time at completion; files invisible until export |
| **D. `StorageBackend` interface with three implementations: MediaStore default; SAF and all-files as opt-in** | Works from first run with no permission; power users can choose; write strategy can vary per medium | Three code paths to test |

## Decision

Option D.

| Back-end | When | Write strategy |
|---|---|---|
| MediaStore Downloads (`IS_PENDING` until verified) | Default | Positional writes into one file; reserve space where supported, else sparse |
| SAF tree (persistable grant) | User picks a folder | If the descriptor supports seek: positional writes; else segments in internal temp files, then join (needs double space temporarily) |
| Direct path under all-files access | User opts in | Positional writes; real reservation (`allocateBytes` / fallocate) on ext4/f2fs where available, else sparse |
| Removable FAT32/exFAT (any back-end) | Detected | Safe path by default (temp segments then join, or few ordered segments) until S1 shows positional writes are acceptable |

**Pre-allocation rule (X3, SR-14):** reserve real space where the back-end allows it; otherwise pre-size sparse and run the free-space check with a margin, because a sparse file reserves nothing and "disk full" can then appear mid-download (paused, not failed); never zero-fill. More than about 8 writers does not speed up local storage (X3 point 2), so connection counts above that are justified by the network only.

`destinationRef` stores an abstract reference (content URI, or volume ID plus relative path), never a bare path (BP §3.5 notes). Pre-flight: free space with margin, FAT32 4 GiB limit, name legality on the target filesystem (reserved characters, 255 bytes, case collisions). During download: free-space watch with pause (not fail) at a threshold; `setRequiresStorageNotLow()` on jobs; every write error resumable (OTG removal). Shares use explicit URI grants.

## Consequences

- The engine sees only "open for positional write", "supports seek", "supports sync", "finalise". Back-ends declare capabilities.
- Media files need `READ_MEDIA_*` or selected-photos access for any built-in viewer without all-files access (BC M7).

## Risks

| Risk | Mitigation | Test |
|---|---|---|
| SAF/FUSE positional writes far slower than direct | Temp-then-join fallback | S1 (pass ≥ 70% of direct [estimate]) |
| `allocateBytes` absent on public volumes; MediaStore cannot insert on SD | Capability flags; fall back | S19 |
| SAF grant lost when folder moved | Detect, NEEDS_USER, re-pick | Device test |
| Join step doubles space need | Pre-flight includes join margin | Unit |
| Space runs out during a transfer (sparse files reserve nothing, X3) | In-transfer free-space monitoring: below a threshold the task **pauses** (reason code, not a failure) and resumes when space returns; jobs carry the "storage not low" constraint (`setRequiresStorageNotLow`) (Storage SC-6; T7 §2.3 item 6) | Unit; S19 |

## Evidence

BC V23–V25 (Android storage docs, updated 2026-11-13); BC M7; BP §3.8; T7 §2. X3/RESULT.md (filed; INCONCLUSIVE for phones; allocation table and writers table; "What it means" points 1–3; review claim 55 CONFIRMED). Phone filesystems (f2fs, FUSE, exFAT) are untested.

## Revisit when

S1 or S19 results arrive (X3 is filed and read).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| Reliability R-P2; Storage SC-6 | In-transfer free-space monitoring with pause threshold and storage-not-low job constraint (also API §2.3 and System_Architecture §8.2) | 03_TECHNICAL_RESEARCH |
| D-078 | "pending sponsor review" on D-075 replaced | D-078 |
