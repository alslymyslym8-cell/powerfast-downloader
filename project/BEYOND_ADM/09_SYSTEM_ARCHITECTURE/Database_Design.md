# Database Design — Download Module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 9 — Complete System Architecture (fast track D-075) |
| Owner role | AR (Deliverables_Map item 14) |
| Date | 2026-11-18 |
| Status | DRAFT — correction round 3 (Chief Architect, 2026-11-18): retry-episode field (C-10), D-078 markers (see Correction log — correction round 3). Earlier: aligned after correction round 1 (alignment team PM-1 with PR, AR, RD, 2026-11-18: credential rule CR-1, OD-7). Revised after independent review (correction round 1). Entry condition not met: Phase 8 not accepted (review F-7; D-075, approved by sponsor ruling D-078). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. |
| Inputs used | BP §3.5 (data model), §3.6 (journaling), §4 (Room on SQLite WAL), §7.3; T7 §5.1 (Room 2.8.5, DataStore 1.3.0 KMP versions); ADR-004 (journal), ADR-006 (storage), ADR-007 (torrent), ADR-013 (RPC), ADR-019 (proxy); `SPIKES/X2_journal_write_cost/RESULT.md` and `S2/RESULT.md` (filed; VM); FR-318 (N-004), NFR-DATA-03, NFR-SAF-01, PS-15; review F-4, F-6, F-16 |
| Limits | Logical design. No schema file, no DDL, no code. Field types are logical (text, integer, boolean, timestamp, blob reference). Sizes and write rates are design estimates, marked [estimate]; none were measured on Android. Payment entities are OUT OF CURRENT SCOPE and are not listed (the earlier `entitlement` placeholder was removed in correction round 1 (overnight decision OD-2, approved by sponsor ruling D-078; it replaced keeping the `entitlement` entity)). |

**ملخص عربي.** (عُدّلت في جولة التصحيح الأولى: جدول جديد `block_hash` لبصمات الكتل (N-004)؛ سجل البيانات المستهلكة يُكتب في نفس معاملة الـ checkpoint بدل مرة كل دقيقة؛ معاملة الـ checkpoint بـ synchronous=FULL حسب نتيجة X2؛ قاعدة نسخ احتياطي واحدة لبيانات الدخول؛ حُذف جدول مفاتيح الترخيص.) قاعدة البيانات Room فوق SQLite بوضع WAL، يكتب فيها كاتب واحد هو العملية الرئيسية. الجداول الأساسية: المهمة (Task)، المصدر (Source)، المقطع (Segment) الذي يحمل الإزاحة المثبَّتة، والجداول المساندة (الطوابير، الفئات، القواعد، الجداول الزمنية، ملفات المواقع، بيانات الدخول المشفَّرة، الـ proxies، التورنت، البث، خطوات المعالجة، سجل البيانات المستهلكة، سجل الأحداث، سجل مضيف التنفيذ). الجدول الساخن هو Segment: صفوف ضيقة تُحدَّث في معاملة واحدة كل ثانيتين تقريباً لكل المقاطع النشطة. سياسة الهجرات: إصدارات متزايدة، هجرة مكتوبة ومختبرة لكل إصدار، لا حذف مدمر للبيانات.

---

## 1. Storage layout

| Store | Engine | Owner process | Contents | Backed up? |
|---|---|---|---|---|
| `main.db` | Room on SQLite, WAL | Main | All entities in §4 except browser data | Yes, excluding `credential` secrets (unless the user opts in to a password-encrypted export, §4.6, rule CR-1) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export), `block_hash` and `journal_tick` |
| `browser.db` | Room on SQLite, WAL | `:browser` | Bookmarks, history, tabs, site permissions, cookie-consent per origin, ad-block list sources and settings (ADR-018) | Optional (user choice) |
| Settings | DataStore | Main | Preferences (theme, defaults, limits) | Yes |
| Keystore | Android Keystore | Main | AES-GCM key(s) for the credential vault | Never (not exportable) |
| Torrent resume blobs | App-private files, one per torrent, atomic replace | Main | libtorrent resume data | Yes |
| Extractor Pack data | Pack's own storage | Pack | yt-dlp cache, Python files | Not ours |

Rule: one writer per database (ADR-016). Other processes request writes through the main process.

## 2. Conventions

- Primary keys: integer surrogate keys (`id`), auto-assigned, never reused for live rows. Tasks also carry a `publicId` (random, 16 hex characters) used by the intent API and RPC (aria2 "GID" mapping, §4.9), so internal IDs never leak.
- Timestamps: UTC milliseconds since epoch.
- Enumerations stored as short text codes (readable in diagnostics; stable across migrations).
- Foreign keys enforced; cascade delete from `task` to its children.
- No secrets in any column except `credential.secretCiphertext`.
- `destinationRef` is an abstract reference (content URI, or volume ID + relative path), never a bare absolute path (BP §3.5 notes; ADR-006).

## 3. Entity overview

| Entity | Purpose | Rows (typical / large) [estimate] | Write frequency |
|---|---|---|---|
| `task` | One download of any kind | 100 / 100,000 (history) | On state change |
| `source` | URL(s) and validators for a task | 1–5 per task | On probe, refresh |
| `segment` | Byte ranges and committed offsets | 1–32 per active HTTP task | **Every checkpoint tick** (hot) |
| `block_hash` | Per-block checksums (N-004, FR-318) | 1 per MiB of file per HTTP task (4,096 for 4 GiB) | **Every checkpoint tick**: inserts for blocks completed since the previous tick |
| `queue` | Named queues | 1–20 | Rare |
| `category` | Auto-sorting categories | 5–50 | Rare |
| `rule` | Automation rules | 0–200 | Rare |
| `schedule` | Timed starts and windows | 0–50 | Rare |
| `site_profile` | Per-host settings | 0–500 | Rare |
| `credential` | Encrypted secrets | 0–200 | Rare |
| `proxy` | Proxy definitions | 0–20 | Rare |
| `torrent_meta`, `torrent_file` | Torrent details and per-file selection | 1 per torrent; up to 100,000 files per torrent | On state change; file progress batched |
| `stream_job` | HLS/DASH details | 1 per stream task | On state change |
| `pipeline_step` | Post-processing steps | 0–6 per task | On step change |
| `data_ledger` | Bytes per day per network and task | 1 per day × network × task | **Every checkpoint tick**, in the tick transaction (§7; System_Architecture §13.3) |
| `data_budget` | User data caps | 0–10 | Rare |
| `event_log` | Local diagnostics events | Ring buffer, capped | On event |
| `execution_record` | Which host ran, why it stopped | 1 per lease | On lease start/end |
| `plugin_install` | Installed plug-ins and grants | 0–100 | Rare |
| `rpc_gid` | aria2 GID ↔ task mapping | 1 per task exposed | On RPC add |
| `journal_tick` | Optional audit of checkpoint timing (debug builds only) | Ring buffer | Every tick (debug only) |

## 4. Entities

### 4.1 `task`

| Field | Type | Null | Notes |
|---|---|---|---|
| id | integer | no | PK |
| publicId | text(16) | no | Unique; exposed to intent results and RPC |
| kind | code | no | HTTP, FTP, SFTP, SMB, TORRENT, STREAM, PACK (pack-extracted media) |
| state | code | no | QUEUED, WAITING_HOST, WAITING_NETWORK, PROBING, RUNNING, RETRY_WAIT, NEEDS_USER, PAUSED, VERIFYING, POST_PROCESSING, COMPLETED, FAILED, CANCELLED (System_Architecture §7) |
| stateReason | code | yes | e.g. LEASE_LOST, FGS_TIMEOUT, RESOURCE_CHANGED, LINK_EXPIRED, DISK_FULL, LOW_SPACE (PAUSED, resumes by itself), AUTH_REQUIRED, DRM_REFUSED |
| queueId | integer | yes | FK `queue` |
| queuePosition | integer | no | Order inside the queue |
| categoryId | integer | yes | FK `category` |
| priority | integer | no | Higher first |
| displayName | text | no | Sanitised filename |
| destinationRef | text | no | Abstract reference |
| storageBackend | code | no | MEDIASTORE, SAF, DIRECT |
| writeStrategy | code | no | IN_PLACE, TEMP_THEN_JOIN |
| totalBytes | integer | yes | Null when unknown |
| doneBytes | integer | no | Derived from segments; refreshed on tick for UI |
| blockSize | integer | no | Block size for the block ledger (§4.4); default 1 MiB [estimate]; fixed at creation |
| expectedHash | text | yes | Algorithm prefix + hex |
| hashState | code | yes | NONE, PENDING, MATCH, MISMATCH |
| createdAt, startedAt, completedAt | timestamp | partly | |
| origin | code | no | SHARE, VIEW, INTENT_API, BROWSER, CLIPBOARD, RPC, PACK, IMPORT, USER |
| callerPackage | text | yes | Package that sent the intent, if known |
| sourcePageUrl | text | yes | For link refresh |
| networkPolicy | code | no | ANY, UNMETERED, SPECIFIC |
| maxConnections | integer | no | Per task ceiling |
| speedLimit | integer | yes | Bytes/s |
| siteProfileId, proxyId | integer | yes | FKs |
| retryCount | integer | no | Attempts in the current failure episode (API §2.1c) |
| retryEpisodeStartedAt | timestamp | yes | First failure of the current episode; with `retryCount`, decides when the budget is spent (count **and** minimum persistence time, API §2.1c; C-10). Cleared on committed progress |
| errorCode | code | yes | Last error |
| userNote | text | yes | |

Indexes: unique(`publicId`); (`state`, `queueId`, `queuePosition`) for the scheduler's "next runnable" query; (`completedAt`) for history paging; (`categoryId`).

### 4.2 `source`

| Field | Type | Null | Notes |
|---|---|---|---|
| id | integer | no | PK |
| taskId | integer | no | FK, cascade |
| url | text | no | |
| mirrorRank | integer | no | 0 = primary |
| method | code | no | GET by default |
| headersRef | text | yes | JSON of non-secret headers (Referer, User-Agent, custom) |
| cookieCredentialId | integer | yes | FK `credential` (cookies are secrets) |
| authCredentialId | integer | yes | FK `credential` |
| validatorType | code | yes | STRONG_ETAG, LAST_MODIFIED, NONE |
| validatorValue | text | yes | |
| contentLength | integer | yes | From probe |
| acceptsRanges | boolean | yes | |
| protocolSeen | code | yes | HTTP1_1, HTTP2, HTTP3 (ADR-003) |
| tlsOverride | boolean | no | Per-download "allow this server" with warning (§9.2 of System_Architecture) |
| expiresAt | timestamp | yes | For signed URLs |
| failureCount | integer | no | For mirror demotion |
| lastStatus | integer | yes | Last HTTP status |

Indexes: (`taskId`, `mirrorRank`).

### 4.3 `segment` (hot table)

| Field | Type | Null | Notes |
|---|---|---|---|
| id | integer | no | PK |
| taskId | integer | no | FK, cascade |
| idx | integer | no | Ordinal within task |
| startOffset | integer | no | Inclusive |
| endOffset | integer | yes | Exclusive; null = to end (unknown length) |
| committedOffset | integer | no | Durable bytes written up to here (ADR-004 ordering) |
| state | code | no | PENDING, ACTIVE, DONE, STOLEN (split away), FAILED |
| sourceId | integer | yes | Mirror serving this segment |
| networkTag | code | yes | WIFI, CELL (future multi-network) |
| tempRef | text | yes | Temp file for TEMP_THEN_JOIN |
| lastSpeed | integer | yes | Bytes/s sample for work-stealing |
| updatedAt | timestamp | no | Last checkpoint |

Indexes: unique(`taskId`, `idx`). No other index, to keep tick updates cheap.

Design notes: rows are narrow; the tick updates only `committedOffset`, `lastSpeed`, `updatedAt` (and `state` on change). Splitting a segment inserts one row and shortens another in the same transaction.

### 4.4 Journal design (ADR-004) and block ledger (N-004)

There is no separate "journal entry" table for offsets in the release design. BP §3.5 listed `JournalEntry` (taskId, segmentIndex, committedOffset, fileSyncEpoch, timestamp); it is folded into `segment` for these reasons:

| Concern | Separate append-only `journal_entry` | Folded into `segment` (chosen) |
|---|---|---|
| Rows written per tick | One new row per active segment; needs pruning | One update per active segment; no growth |
| Recovery | Read latest row per segment | Read segment rows directly |
| Write amplification | Inserts + index maintenance + pruning deletes | Updates of narrow rows; WAL pages only |
| Audit trail | Built in | Debug-only `journal_tick` ring buffer |

**Block ledger (added in correction round 1, review F-6; FR-318, N-004, P3, R1).** Offsets stay folded into `segment`; per-block checksums get their own narrow table, written in the same tick transaction, so the two cannot disagree (System_Architecture §13.2).

| Field | Type | Null | Notes |
|---|---|---|---|
| taskId | integer | no | FK `task`, cascade |
| blockIndex | integer | no | Block number from file offset 0; block size fixed per task (`task.blockSize`, default 1 MiB [estimate]) |
| checksum | integer | no | Fast non-cryptographic checksum of the block (CRC-32C class [estimate]) |
| tickAt | timestamp | no | Tick that committed the block |

Primary key (`taskId`, `blockIndex`); no other index. Rows are inserted only for blocks wholly below their segment's `committedOffset`, after the data sync. On restart the engine re-reads the blocks committed in the last two ticks [estimate] and compares; on demand it compares all blocks (bad SD card). Kept while the task exists; excluded from backups. Not used for torrents (libtorrent piece hashes). `task` gains one field: `blockSize` (integer, bytes).

`fileSyncEpoch` survives as a concept: the engine increments an in-memory epoch after each file data sync, and only offsets written before that sync are committed. It is not stored.

Torrent resume data is a blob file per torrent, replaced atomically (write new file, sync, rename); `torrent_meta.resumeDataRef` points to it and `resumeSavedAt` records time.

Pipeline steps journal themselves through `pipeline_step.state` and `outputRef`.

### 4.5 Organisation entities

| Entity | Key fields |
|---|---|
| `queue` | id, name (unique), maxParallel, speedLimit, scheduleId, networkRule, postAction (NONE, NOTIFY, EXIT_APP; a desktop-style "shut down device" action is not offered on Android), sortOrder |
| `category` | id, name (unique), folderRef, matchExtensions, matchMime, matchHosts, icon, sortOrder |
| `rule` | id, trigger code, conditions JSON, actions JSON, enabled, sortOrder, scope (global, queue, category) |
| `schedule` | id, type (TIME, WINDOW, CONDITION), daysMask, startMinute, endMinute, exactAlarm (boolean), alarmState (SET, INEXACT, LOST_BY_STOP), targetQueueId |
| `site_profile` | id, hostPattern (unique), maxConnections, userAgent, headersRef, proxyId, credentialId, cookiesPolicy, speedLimit, minSegmentSize |
| `proxy` | id, type (HTTP, HTTPS, SOCKS5, PAC), host, port, credentialId, bypassList |

### 4.6 `credential` (essential safety §24: credential storage)

| Field | Type | Notes |
|---|---|---|
| id | integer | PK |
| scope | text | Host or URL prefix |
| type | code | BASIC, DIGEST, FTP, SFTP_PASSWORD, SFTP_KEY, PROXY, BEARER, COOKIE_SET, HOSTER_TOKEN |
| username | text | Not secret, but excluded from crash reports |
| secretCiphertext | blob | AES-GCM ciphertext, nonce included |
| keyAlias | text | Keystore alias (one key per purpose; Keystore cap 50,000 at target 37, T7 §6.1) |
| createdAt, lastUsedAt | timestamp | |

Indexes: (`scope`, `type`). **Backup rule (single rule CR-1 (alignment decision OD-7) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export): credentials (passwords, tokens, cookies) never enter Android auto-backup or device-to-device transfer and never appear in plain text in any export; a user-initiated export includes them only when the user opts in ("include passwords") and sets an export password, which encrypts them (key derived from that password; restoring asks for it); restoring any other backup marks credentials "needs re-entry"; follows NFR-SAF-01, review F-16):** `secretCiphertext` and the Keystore key are never in Android auto-backup or device transfer. User-initiated exports are FR-258, FR-262, FR-265, FR-271 and FR-356; in an opted-in export each secret is re-encrypted under the key derived from the export password. Rows restored from any other backup are marked "needs re-entry".

### 4.7 Torrent and stream entities

| Entity | Key fields | Indexes |
|---|---|---|
| `torrent_meta` | taskId (PK, FK), infoHashV1, infoHashV2, name, trackers JSON, seedRatioLimit, seedTimeLimit, uploadedBytes, sequential, resumeDataRef, resumeSavedAt, webTorrentEnabled (default false) | unique(`infoHashV1`), unique(`infoHashV2`) — both nullable |
| `torrent_file` | id, taskId, fileIndex, path (sanitised), size, priority, doneBytes | unique(`taskId`, `fileIndex`) |
| `stream_job` | taskId (PK, FK), manifestUrl, type (HLS, DASH, SS, PROGRESSIVE), chosenVariant JSON, audioTracks JSON, subtitleTracks JSON, isLive, segmentCount, segmentsDone, drmDetected, packRequestId | — |

`torrent_file.doneBytes` is updated in batches (at most once per tick, only for files whose progress changed) to avoid 100,000-row updates.

### 4.8 Pipeline, accounting, diagnostics, execution

| Entity | Key fields | Indexes / notes |
|---|---|---|
| `pipeline_step` | id, taskId, ord, type (HASH, MUX, EXTRACT, RENAME, MOVE, OPEN), params JSON, state, outputRef, attempts | unique(`taskId`, `ord`) |
| `data_ledger` | day, networkType, networkKey (hashed SSID or SIM slot), taskId (0 = system traffic: updates, filter lists, plug-in fetches), bytesDown, bytesUp, estimated (boolean, for reconciliation rows, OD-1) | PK(`day`, `networkType`, `networkKey`, `taskId`); updated in the tick transaction by adding the deltas since the previous tick; SSIDs stored hashed (data protection) |
| `data_budget` | id, name, network, capBytes, validFrom, validUntil | — |
| `event_log` | id, time, taskId, level, code, message (redacted) | (`time`); capped ring (e.g. 10,000 rows [estimate]); pruned on insert batch |
| `execution_record` | id, host (UIDT, FGS_DATASYNC, FGS_MEDIA, FGS_SPECIAL, VISIBLE, JOB), startedAt, endedAt, stopReason, fgsBudgetUsedMs, exitInfoReason | (`startedAt`); pruned after 30 days [estimate]; feeds the FGS budget tracker |
| `plugin_install` | id, tier, version, signerDigest, grantedCapabilities JSON, enabled | unique(`id`, `version`) |

### 4.9 `rpc_gid`

| Field | Notes |
|---|---|
| gid | 16 hex characters, aria2 format (unique) |
| taskId | FK |

The GID equals `task.publicId`, so the table may be dropped if every task's publicId is accepted as GID; kept as a separate table so that RPC exposure can be revoked per task.

## 5. Key queries and their indexes

| Query | Used by | Index |
|---|---|---|
| Next runnable tasks per queue in order | `engine-core` scheduler | `task`(`state`, `queueId`, `queuePosition`) |
| All segments of a task | Resume, UI details | `segment` unique(`taskId`, `idx`) |
| Active task list with progress | UI list | `task`(`state`,…) + in-memory progress flow (UI does not poll DB per tick) |
| History page by completion time | UI history | `task`(`completedAt`) |
| Credential for a host | `protocol-http` authenticator | `credential`(`scope`, `type`) |
| Site profile for a host | Engine before probe | `site_profile` unique(`hostPattern`); exact match first, then pattern scan in memory |
| FGS budget used in last 24 h | `scheduler` | `execution_record`(`startedAt`) |
| Find task by publicId | Intent API, RPC | `task` unique(`publicId`) |

## 6. Migrations policy

1. Every schema change increments the database version and ships a written, tested migration. Destructive fallback ("drop and recreate") is disabled in release builds.
2. Each migration is tested by migrating real exported schemas from every released version to the newest, with fixture data including active tasks mid-download; the resume must still succeed after migration.
3. Migrations never run while a host lease is active for a RUNNING task; the app pauses the engine, migrates, and resumes.
4. Enumeration codes are append-only; a removed code maps to a documented successor.
5. Columns are added nullable or with defaults; renames use add-copy-drop in two releases.
6. The exported schema of every version is kept in the repository as a review artefact.
7. Backup/restore carries the schema version; restoring a newer backup into an older app is refused with a clear message.

## 7. Write-amplification notes

Estimates for design, not measurements [estimate], except where §7.1 quotes the filed X2 result (VM). Device measurements come from the S2 device part.

| Factor | Effect | Design response |
|---|---|---|
| Checkpoint tick every ~2 s | Updates = active segments per tick | One transaction per tick for all tasks; narrow `segment` rows |
| 8 tasks × 8 segments | 64 row updates per tick, ~32 per second | WAL appends a few pages per transaction; checkpointing of the WAL into the main file happens in the background |
| Index maintenance | Every indexed column updated costs extra page writes | `segment` has one index on non-changing columns |
| `doneBytes` on `task` | 8 more updates per tick | Updated on tick only for tasks whose bytes changed; UI uses in-memory flow |
| Torrent with 100,000 files | Potentially huge per-file updates | Batch only changed files; at most once per tick |
| Event log | Inserts on events | Ring buffer with batched pruning |
| Data ledger | Byte counters | Deltas added in the tick transaction (one upsert per active task × network); at most one tick of bytes unrecorded after a hard kill (System_Architecture §13.3, OD-1) (overnight decision OD-1, approved by sponsor ruling D-078; it replaced "exact" byte accounting). The earlier "flushed once per minute" rule lost up to a minute of accounting on a kill (review F-6) |
| Block ledger | One insert per completed block | About 20 inserts per tick at 10 MB/s with a 2 s tick; narrow rows, one primary-key index; device cost measured in the S2 device part and RT-11 |
| Flash wear on cheap eMMC | Small random writes | Interval adapts upward when measured sync cost exceeds budget (ADR-004) |

### 7.1 Workspace measurement (X2, filed: PASS on the VM)

`SPIKES/X2_journal_write_cost/RESULT.md` and `journal_cost.csv` (Linux VM ext4, Python 3.13 with SQLite 3.53.1, 300 checkpoints per cell; review claim 54 CONFIRMED). Verdict PASS on that machine; phone flash fsync latency is the number that matters and is measured in the S2 device part:

| Rows per checkpoint | Journal / sync | p95 ms | Bytes written per checkpoint | Bytes per hour at a 2 s tick |
|---|---|---|---|---|
| 64 (8 × 8) | WAL / NORMAL | 0.080 | 4,109 | 7.4 MB |
| 64 | WAL / FULL | 0.367 | 8,205 | 14.8 MB |
| 64 | DELETE (rollback) / FULL | 1.310 | 24,576 | 44.2 MB |
| 64 | Atomic-rename file + fsync | 0.660 | 4,096 | 7.4 MB |
| 256 (8 × 32) | WAL / NORMAL | 0.131 | 8,232 | 14.8 MB |
| 256 | WAL / FULL | 0.532 | 12,328 | 22.2 MB |
| 256 | DELETE (rollback) / FULL | 1.473 | 32,768 | 59.0 MB |
| 256 | Atomic-rename file + fsync | 0.923 | 12,288 | 22.1 MB |

Reading for the design (VM only; phone flash will be slower): WAL writes 3–6 times fewer bytes per checkpoint than the rollback journal, which confirms WAL. A sidecar file journal is not cheaper than WAL, which confirms folding the journal into `segment` (§4.4). On the sync setting (changed in correction round 1): with WAL and `synchronous=NORMAL`, a power cut may lose the most recent committed transaction (X2 RESULT, Verdict; [K] SQLite behaviour). For offsets alone that is safe, because it only moves `committedOffset` backward (X2 point 1). The tick transaction now also carries the byte-ledger deltas and block checksums (§4.4, §4.8), which a lost commit would drop. The tick therefore runs with **`synchronous=FULL`**: X2 measured 0.367–0.532 ms p95 and 14.8–22.2 MB per hour at a 2 s tick on the VM, small against PS-08. `NORMAL` remains the fallback if the S2 device part shows phone fsync latency that breaks PS-08 (ADR-004 Decision 4). The S2 kill campaign (55/55 files byte-identical over 1,306 kills) used a text journal with atomic rename, not SQLite, so SQLite under power loss is still untested.

## 8. Data protection notes (essential safety §24)

- `main.db` and `browser.db` in app-private storage; not world-readable.
- Optional SQLCipher for a private vault only (BP §4; SQLCipher licence BSD-style [K]); not for the main database (performance).
- SSIDs hashed in `data_ledger`; URLs and file names redacted in `event_log` messages before any export.
- Android auto-backup rules exclude `credential.secretCiphertext`, `block_hash`, `journal_tick`, torrent resume blobs of private tasks, and `browser.db` unless the user opts in. Secrets leave the device only in a user-initiated export the user opted in to with an export password (§4.6; rule CR-1; NFR-SAF-01) (overnight decision OD-7, approved by sponsor ruling D-078; it replaced excluding credentials from every backup and export).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-10 | `task.retryEpisodeStartedAt` added; `retryCount` defined as attempts in the current episode (API §2.1c) | Phases_1_7 review C-10 |
| R-P2 | LOW_SPACE is a reason code on the existing PAUSED state; no new table | API §2.2; ADR-006 |
| D-078 | OD-1, OD-2, OD-7 markers replaced by "approved by sponsor ruling D-078" (CR-1 credential backup rule unchanged) | D-078 |
| Consistency check | Entities named in API §2 and System_Architecture §4–§5 exist here; see System_Architecture §17 round-3 table | — |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
