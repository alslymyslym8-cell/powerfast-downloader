# Android API paper — Storage

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | Team I (Android platform), with UA-10 (Deliverables_Map "Android API papers") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `/home/claude/research/team7_platform_tech.md` §2 (cited T7 §n); `/home/claude/research/board_C_review.md` V23–V26, M5, M6, M7 (cited BC; **Board C corrections win over Team 7**); `09_SYSTEM_ARCHITECTURE/ADR/ADR-006_Storage_Backends_MediaStore_SAF_AllFiles.md`; `09_SYSTEM_ARCHITECTURE/System_Architecture.md` §8.2, §9.3, §9.5 (cited SA); `SPIKES/SUMMARY.md` and `SPIKES/X3_prealloc_sparse/RESULT.md` (via ADR-006); `SPIKES/DEVICE_SPIKE_REQUESTS.md` S1, S19; baseline `/home/claude/out/baseline_master.csv` |
| Limits | Documentation only. Nothing was run on a phone. X3 was measured on a Linux VM ext4 disk, not on FUSE, SAF, FAT32 or exFAT. Tags: **[V]** read from a primary page by Team 7 or Board C on 2026-11-18; **[K]** team knowledge, not verified; **[U]** looked for and not found. "Confirmed" means read, never tested. No code. |

**ملخص عربي.** التخزين على Android اليوم له ثلاثة طرق: (1) MediaStore في مجلد التنزيلات، ولا يحتاج أي صلاحية لملفات التطبيق نفسه، ونخفي الملف أثناء الكتابة بـ `IS_PENDING`؛ (2) SAF لمجلد يختاره المستخدم، لكن منتقي المجلدات لا يسمح باختيار جذر الذاكرة الداخلية ولا جذر بطاقة SD ولا مجلد `Download`؛ (3) صلاحية «الوصول لكل الملفات» `MANAGE_EXTERNAL_STORAGE`، وتعطي مسارات مباشرة حتى جذر SD و USB-OTG، لكن ليس `Android/data`. المعمارية (ADR-006) تعتمد MediaStore افتراضياً والطريقين الآخرين باختيار المستخدم. نقاط الخطر: كتابة المقاطع المتوازية عبر SAF و FUSE وعلى بطاقات FAT32/exFAT لم تُقَس على أي هاتف (S1 و S19)، وحد 4 جيجابايت لملف واحد على FAT32 معلومة غير موثقة من مصدر أولي بعد. الملفات الكاملة فقط تذهب للتخزين المشترك؛ قاعدة البيانات والسجل وكلمات المرور تبقى في التخزين الخاص بالتطبيق.

---

## 1. Verified platform facts

| # | Fact | Tag | Source |
|---|---|---|---|
| ST-1 | `MANAGE_EXTERNAL_STORAGE` grants read/write to all shared storage, `MediaStore.Files`, and the roots of SD cards and USB-OTG drives through direct paths. It does not grant write access to `Android/data` or other apps' private directories. | [V] | T7 §2.1; BC V23 (page updated 2026-11-13) |
| ST-2 | All-files access is requested through `ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION` and checked with `Environment.isExternalStorageManager()`. Play restricts who may hold it. That the Play review "does not apply off-Play" is an **inference**: the page is silent on non-Play apps. | [V] / inference | T7 §2.1; BC V23 |
| ST-3 | Android 10+: an app needs no permission to create and later access its own files in `MediaStore.Downloads`. Other apps' downloads need SAF. | [V] | T7 §2.1 |
| ST-4 | `IS_PENDING = 1` hides a file from other apps while it is written. | [V] | T7 §2.1 |
| ST-5 | Android 11+: direct paths work for files the app owns in shared folders. Random reads/writes through direct paths can be up to about twice as slow as MediaStore; sequential access is comparable. | [V] (as stated by the page) | T7 §2.1 |
| ST-6 | MediaStore: only the primary volume is described as modifiable; writing to an SD volume through MediaStore is not documented on that page. | [V] (absence) | T7 §2.1 |
| ST-7 | SAF `ACTION_OPEN_DOCUMENT_TREE` grants a subtree; grants persist across reboot only after `takePersistableUriPermission()`; access is lost if the folder is moved or deleted. | [V] | T7 §2.1; BC V25 |
| ST-8 | Android 11+: the tree picker cannot grant the internal-storage root, the root of "reliable" SD volumes, or `Download`; `Android/data` and `Android/obb` are off limits. | [V] | T7 §2.1; BC V24 |
| ST-9 | `ACTION_CREATE_DOCUMENT` never overwrites (adds a suffix). `DocumentFile.canWrite()` is unreliable; check `FLAG_SUPPORTS_WRITE`. Enumerating large trees is slow. | [V] | T7 §2.1; BC V25 |
| ST-10 | The Android common kernel supports ext4, f2fs, FUSE, vfat, exFAT (kernel 5.10+), incfs and EROFS; sdcardfs is deprecated. | [V] | T7 §2.1 (source.android.com) |
| ST-11 | Target 34: `ZipFile`/`ZipInputStream` throw on entries containing `..` or a leading `/`; an opt-out exists through `ZipPathValidator.clearCallback()`. | [V] | BC V26 |
| ST-12 | Target 34: dynamically loaded DEX/JAR/APK files must be read-only; target 37 extends the rule to native libraries loaded with `System.load()`. | [V] | BC M5 |
| ST-13 | Media permissions: `READ_MEDIA_*` and selected-photos access (`READ_MEDIA_VISUAL_USER_SELECTED`) exist; Android 16 pre-selects app-owned photos in the picker. Needed for any built-in viewer that works without all-files access. | [V] | BC M7 |
| ST-14 | Private Space (Android 15): apps installed there are stopped when the space is locked. Storage behaviour inside Private Space was **NOT INVESTIGATED**. | [V] (stop rule) | BC M6 |

## 2. Unverified items that the design still depends on

| # | Item | Tag | Settled by |
|---|---|---|---|
| SU-1 | FAT32 caps a file at 4 GiB − 1 byte; exFAT does not. ADM and 1DM both show a FAT32 4 GB error (`onedm_android_apk.md` line 2312, cited in ADR-006), which supports the behaviour but is not a primary source. | [K] | S19 ("files > 4 GiB on FAT32 must fail cleanly") |
| SU-2 | FAT32/exFAT have no sparse files; a first out-of-order positional write materialises everything before it. ext4/f2fs support sparse files and `fallocate`. | [K] | S1, S19 |
| SU-3 | `StorageManager.getAllocatableBytes()` / `allocateBytes()` (API 26+) reserve space; `ACTION_MANAGE_STORAGE` opens the free-space UI. Reference page could not be read. | [K] | S19 |
| SU-4 | Whether a SAF `ParcelFileDescriptor` opened `"rw"` is seekable depends on the provider; cloud providers may return pipes. | [K] | S1 |
| SU-5 | Persisted URI grant cap per app (historically 128, said to be 512 on Android 11+). | [K] | Device test (not yet requested) |
| SU-6 | SAF and FUSE overhead for 8–32 parallel positional writers on Android 14–17. No trustworthy 2024–2026 benchmark was found. | [U] | S1 (pass: SAF ≥ 70 % of direct path [estimate]) |
| SU-7 | `allocateBytes(fd)` on public volumes; MediaStore insert into a secondary (SD) volume; exFAT positional writes on vendor kernels below 5.10. | [U] | S19 |

## 3. Measured evidence (server, not phone)

X3 (VM, ext4; via ADR-006 and SPIKES/SUMMARY.md): a 4 GiB file pre-sized sparse in 0.001 s but reserved 0 bytes; `posix_fallocate` reserved the full size in 0.009 s; zero-fill took 6.195 s. With 32 concurrent positional writers a sparse file fragmented to up to 65 extents against 18 for a fallocated file. Verdict: INCONCLUSIVE for phones. Consequences already in ADR-006 and SA §10.3 SR-14: reserve real space where possible, otherwise sparse plus a free-space margin, never zero-fill.

## 4. What this means for the download module

| # | Consequence | Where it is handled |
|---|---|---|
| SC-1 | Three storage back-ends behind one `StorageBackend` interface: MediaStore Downloads (default, zero permission), SAF tree (user choice), direct path under all-files access (user opt-in). | ADR-006 Option D |
| SC-2 | "Save to Downloads" must go through MediaStore or all-files access, because the SAF picker cannot grant `Download` (ST-8). | ADR-006 |
| SC-3 | Destination identity is a content URI or volume ID plus relative path, never a bare path (MediaStore can rename or relocate entries). | ADR-006 `destinationRef`; Database_Design |
| SC-4 | Segmented writes need positional I/O. On removable FAT32/exFAT, or on a SAF descriptor that cannot seek, use the safe path (segments in internal temp files, then join; needs double space briefly) until S1 shows positional writes are acceptable. | ADR-006 "Removable FAT32/exFAT" row |
| SC-5 | Pre-flight: free space with margin (sparse files reserve nothing, X3), the FAT32 4 GiB limit (SU-1), name legality on the target filesystem (reserved characters, 255 bytes, case-insensitive collisions). | SA §8.2 step 5; ADR-006 |
| SC-6 | Low space during a transfer pauses the task (not fails); jobs use `setRequiresStorageNotLow()`. | ADR-006; T7 §2.3 item 6 |
| SC-7 | Every write error on removable media is resumable (OTG unplug); length is verified on resume. | ADR-006; T7 §2.4 |
| SC-8 | MediaStore entries stay `IS_PENDING` until verification passes, so other apps never see a partial file. | SA §9.4 |
| SC-9 | Partial-file metadata lives in the database, never in sidecar files on removable media. | T7 §2.3 item 7 |
| SC-10 | Archive extraction keeps the Android 14 zip check on (never call `clearCallback()`) and extracts into an empty app-private directory first. | SA §9.3; BC V26 |
| SC-11 | Anything loaded as code after install (Extractor Pack Python files, plug-ins, optional FFmpeg) must be stored read-only; native code changes only through a new APK. | SA AD9; ADR-010; ADR-011 |
| SC-12 | A built-in viewer or gallery without all-files access needs `READ_MEDIA_*` or selected-photos access (ST-13). | ADR-006 Consequences |

## 5. Engine compatibility: torrent and native engines

- libtorrent writes through POSIX paths. Under SAF it needs file descriptors passed down, or files kept in app-specific storage and moved at completion. Team 5 records that "engines that want POSIX paths (lt, aria2) are awkward with SAF" and that LibreTorrent's Play build lacks full file access on Android 12+ (`team5_protocols.md` row 201, High). The torrent destination policy is therefore: direct path (all-files access or app-specific storage) for the active session; MediaStore/SAF publication after completion. **This is a proposal; ADR-007 does not state a storage rule for torrents** (listed as a proposed change in the hand-off report).
- `torrent` with 100,000-file torrents enumerating SAF trees is slow (ST-9); the T7 test strategy already includes "100,000-file torrents" (T7 §8.3 item 4).

## 6. Basic data protection (Research_Standards §24) — storage part

| Data | Location | Rule |
|---|---|---|
| Main database, journal, block ledger, settings | App-private internal storage | Never on shared storage (SA §9.5) |
| Credentials, cookies kept for a site | App-private, encrypted with a Keystore key | Rule CR-1 (NFR-SAF-01; SA §9.1); never in Android auto-backup or device transfer |
| Browser data (`browser.db`, WebView profile) | App-private, process `:browser` | Excluded from auto-backup unless the user opts in (Database_Design §8, cited by SA) |
| Partial downloads | Destination back-end (hidden by `IS_PENDING` in MediaStore) or app-specific temp | Not visible to other apps until verified |
| Finished files | Shared storage chosen by the user | The only data that leaves app-private storage |

## 7. Device tests this paper depends on

| Test | Question | Status |
|---|---|---|
| S1 | SAF/FUSE random-write cost on SD and OTG; seekability of SAF descriptors | Requested, not run |
| S19 | `allocateBytes` on public volumes, MediaStore on SD, exFAT positional writes, > 4 GiB on FAT32 | Requested, not run |

## 8. Open questions

1. Can MediaStore insert into a secondary volume on Android 14–17? [U] (S19)
2. Does the persisted-grant cap still hold, and at what number? [K]
3. How do OEMs classify "reliable" SD volumes (ST-8)? [U]
4. What happens to downloads of an app installed in Private Space when the space locks mid-write? Stop rule [V], file state NOT INVESTIGATED.
