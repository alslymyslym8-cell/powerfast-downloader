# API Specifications — Download Module (Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 9 — Complete System Architecture (fast track D-075) |
| Owner role | AR (Deliverables_Map item 15) |
| Date | 2026-11-18 |
| Status | DRAFT — correction round 3 (Chief Architect, 2026-11-18): C-10 retry budget, free-space pause, D-079, D-078 (see Correction log — correction round 3). Earlier: revised after independent review (correction round 1). Entry condition not met: Phase 8 not accepted (review F-7; D-075, approved by sponsor ruling D-078). Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. |
| Inputs used | System_Architecture.md; ADR-002 to ADR-019; BP §3.2, §3.10, §3.12; NFR-SAF-02, NFR-SAF-04; `SPIKES/SUMMARY.md`, `S2/RESULT.md` (defects 1–6), `S16/RESULT.md`, `X5_captive_portal/RESULT.md`; review F-4, F-8, F-17; `team1_adm_android.md` rows 40, 186–188, A516–A519 (ADM 14.0.38 APK reading); `onedm_android_apk.md` ODM-1325, ODM-1369, line 2312 (1DM+ 20.0 APK reading, third-party repackaged copy); `board_A_review.md` §4 items 1, 2, 10; `fdm_android_apk.md` FDM-0111 to FDM-0117; `team3_desktop.md` lines 144–154 (aria2 RPC); `team5_protocols.md` rows 81, 186 |
| Limits | Interfaces are described as tables of operations, parameters, results and errors. No code, no IDL, no pseudocode. ADM and 1DM extras come from static APK reading and integrator code; their exact semantics were not observed on a device ("inferred from code strings" in the sources). aria2 notification names are taken from `team3_desktop.md` line 153 (aria2 manual, confirmed there); aria2's numeric error codes were NOT INVESTIGATED. Watchdog and timeout values marked [estimate] are design values, not measurements; the spike values they start from were measured on a VM. Our package name is not frozen; it is written `{pkg}`. |

**ملخص عربي.** (عُدّلت في جولة التصحيح الأولى: تعريف «التوقف» صار حداً أدنى للسرعة إلى جانب مهلة الصمت؛ فحص صفحة بوابة الدخول قبل منطق ETag؛ قواعد If-Range وتغيّر الطول؛ مهلة قراءة الجسم؛ مواصفات الـ webhooks.) هذه الوثيقة تصف واجهات النظام كجداول: (1) الواجهات الداخلية بين الموديولات (النقل، التخزين، الـ journal، عقد مضيف التنفيذ، المتصفح)؛ (2) عقد IPC مع Extractor Pack: ربط بخدمة، تحقق متبادل من شهادة التوقيع، تفاوض على الإصدار، عمليات «استخرج» و«حدّث الرابط» و«ألغِ»، وحدود الحجم والزمن؛ (3) واجهة الـ intents للأتمتة، مع قبول مفاتيح ADM و 1DM التي رأيناها في ملفات APK كأهداف توافق؛ (4) واجهة التحكم المحلية المتوافقة مع aria2 JSON-RPC. كل مدخل خارجي غير موثوق ويمر بالتحقق وبشاشة تأكيد.

---

## 1. Conventions

- "Operation" means a capability of an interface, not a function signature.
- Every operation that can fail returns one error from the table given for that interface. Errors carry a stable code (text), a human message key, and a "retryable" flag.
- Sizes: KiB = 1,024 bytes.
- All cross-process messages are size-limited and schema-validated by the receiver; unknown fields are ignored; missing required fields are errors.

## 2. Internal module interfaces

### 2.1 `Transport` (defined in `engine-core`, implemented by `protocol-*`)

| Operation | Parameters | Result | Errors |
|---|---|---|---|
| probe | source (URL, method, headers, credential reference, resolved proxy route, network handle), header timeout, read timeout | status, total length or unknown, validator (strong ETag / Last-Modified / none), accepts ranges, protocol seen, filename hint, final URL after redirects, content type, first bytes (≤ 512 [estimate]) for type sniffing, and an open body handle that the engine adopts as the first segment or closes. **The probe returns after headers and never buffers the body** (S2 defect 5) | NETWORK_UNAVAILABLE, DNS_FAILED, CONNECT_TIMEOUT, TLS_INVALID (with reason), HTTP_STATUS (code), REDIRECT_LOOP, DOWNGRADE_REDIRECT, CAPTIVE_PORTAL, LOOKS_LIKE_WEB_PAGE, AUTH_REQUIRED, PROXY_FAILED, PROXY_UNSUPPORTED |
| openRange | source, start offset, end offset or open, validator for `If-Range` (sent on **every** ranged request when a strong validator exists), connection policy (HTTP/1.1 dedicated connection, or a separate connection pool per segment for HTTP/2-only origins; never a shared HTTP/2 client — ADR-003), read timeout | a byte stream handle plus response facts (status, `Content-Range` start and total, content length, content type, first bytes) for the engine's classifier (§2.1a) | all of probe's, plus RESOURCE_CHANGED, RANGE_IGNORED, RANGE_NOT_SATISFIABLE (416), WRONG_RANGE (start differs), LENGTH_CHANGED (total differs) |
| read | stream handle, buffer budget (never more than the rate limiter's tokens, ADR-017) | bytes or end of stream; **always returns within the read timeout** (S2 defect 4: a transport without a body read timeout can block forever) | CONNECTION_RESET, STALL_SILENT (no byte within the read timeout), TRUNCATED, CLOSED_BY_WATCHDOG (stream closed by the engine's minimum-speed watchdog, §2.1b) |
| close | stream handle | Callable from any thread; unblocks a pending read. Cancellation never interrupts threads (S2 defect 1) | — |
| capabilities | — | supports ranges, supports per-network binding, proxy types honoured (HTTP, HTTPS, SOCKS4/4a, SOCKS5 with auth), body read timeout supported, protocols | — |

#### 2.1a Response classification (owned by `engine-core`, applied to the probe and every ranged response)

The transport reports facts; `engine-core` decides, in this order, and stops at the first match (System_Architecture §8.2 step 3 has the evidence column):

| Order | Condition | Engine outcome |
|---|---|---|
| 1 | Transport error (connect, DNS, TLS, proxy) | Error code; TLS never silently bypassed |
| 2 | **Captive-portal suspect:** 200/206 with an HTML/XHTML content type or HTML first bytes while the Source's probed type is not HTML, or `NetworkSelector` reports a captive portal | CAPTIVE_PORTAL: body discarded, nothing written, **no validator comparison**, task → WAITING_NETWORK (X5) |
| 2a | Probe only: HTML with no captive-portal signal | LOOKS_LIKE_WEB_PAGE → NEEDS_USER (FR-305) |
| 3 | 206, `Content-Range` start ≠ requested start | WRONG_RANGE: discard, retry the connection |
| 4 | 206, `Content-Range` total ≠ stored length | LENGTH_CHANGED → **length-change rule**: checkpoint; stop all segments of the task; re-probe (streaming); validator or length changed → RESOURCE_CHANGED (NEEDS_USER); unchanged → RETRY_WAIT with back-off; 3 [estimate] consecutive mismatches → FAILED (SERVER_INCONSISTENT). Never an unbounded loop (S2 defect 2) |
| 5 | 200 to a request carrying `If-Range` | New validator or length differs from stored → RESOURCE_CHANGED; same → RANGE_IGNORED. Both → NEEDS_USER; nothing written |
| 6 | 200 to a range request without a validator | RANGE_IGNORED → NEEDS_USER |
| 7 | 416 | RANGE_NOT_SATISFIABLE → re-probe |
| 8 | 429, 503 | RETRY_WAIT honouring `Retry-After`, or immediate switch to another mirror with demotion (X6) |
| 9 | 401, 403, 410 | AUTH_REQUIRED or LINK_EXPIRED → NEEDS_USER or pack `refresh` |
| 10 | 206 with matching start and total | Accept |

**If-Range rules.** (a) `If-Range` carries the stored strong ETag; a weak ETag is never sent. (b) A Last-Modified date is used only when it qualifies as a strong validator under HTTP rules [K: RFC 9110 not re-read]. (c) With no usable validator: segmentation only inside one session and only while every 206 total equals the probed length; resuming across sessions first runs verified resume (overlap re-fetch and compare, FR-327). Without these rules two versions of a file mix silently (S2 negative control: 1 of 2 files; SUMMARY defect 6).

#### 2.1b Stall watchdog (replaces the silence-only STALL definition)

The earlier definition, "no bytes within watchdog interval", is defeated by a slow-loris server that sends 1 byte every 2 s: S2 measured 41 s instead of about 6 s for 20 MiB (S2 defect 3). The watchdog now has two independent triggers per connection:

| Trigger | Definition | Default [estimate] | Trickle profile (N-006, FR-328) [estimate] | Spike value (VM) |
|---|---|---|---|---|
| Silence (STALL_SILENT) | No byte received for the read timeout | 30 s | 120 s | — (JDK client had no body read timeout; S2 used an external watchdog) |
| Speed floor (STALL_SLOW) | Bytes received over the last W seconds < F × W, checked once the connection has run for W seconds | F = 4 KiB/s, W = 10 s | F = 256 B/s, W = 60 s | 4 KiB/s over 3 s; 6 aborts in the final runs, all files byte-identical |

Action on either trigger: the engine checkpoints, closes that connection from the watchdog (closing the stream unblocks the read; no thread interrupt), and returns the remaining range to the segment scheduler (work-stealing). It counts toward per-host connection reduction. If **every** connection of a task is below the floor, the engine does not keep aborting: it reduces the task to one connection and switches it to the trickle profile; repeated silence on all connections leads to RETRY_WAIT. The floor and window are user-visible expert settings and are tuned on shaped links (PEP RT-8; open decision OD-5).

#### 2.1c Retry budget (correction round 3, review C-10)

A task's retry budget has two parts, and the task becomes FAILED only when **both** are spent: (a) an attempt count; (b) a **minimum persistence time** measured from the first failure of the current failure episode. Default (b) is not shorter than ADM's: ADM gives up after 128 errors with a 16 s pause, about 34 minutes (T1 A196, A197; Reliability_Recovery_Specification R-P3; Download_Engine_Specification P-3). Defaults: count 128 [estimate, ADM's value], persistence 35 min [estimate, rounded up from ADM's ≈ 34 min], back-off growing from 16 s to a cap of 120 s [estimate], `Retry-After` honoured. Any committed progress ends the episode and resets both parts. A lost host lease, WAITING_NETWORK and CAPTIVE_PORTAL do not consume the budget (System_Architecture §5). The trickle profile (FR-328) doubles the persistence time [estimate]. All values are user-settable; they are tuned with OD-5 on shaped links (PEP RT-8).

### 2.2 `StorageBackend` (defined in `engine-core`, implemented by `storage`)

| Operation | Parameters | Result | Errors |
|---|---|---|---|
| preflight | destination folder reference, name, expected size, strategy | sanitised final name, free space, filesystem facts (FAT32 4 GiB limit, case sensitivity), capability flags | NO_SPACE, FILE_TOO_LARGE_FOR_FS, NAME_INVALID, PERMISSION_LOST, VOLUME_MISSING |
| create | destination, name, size hint | destination reference (abstract), capability flags: seekable, can pre-size, sync honoured | same as preflight; ALREADY_EXISTS (with suggested rename) |
| openForWrite | destination reference | write handle | PERMISSION_LOST, VOLUME_MISSING |
| writeAt | handle, position, bytes | bytes written | IO_ERROR (retryable), NO_SPACE, VOLUME_MISSING |
| freeSpace (event) | volume, bytes free, threshold | Below the threshold the engine checkpoints and moves the task to PAUSED with reason LOW_SPACE (not FAILED); it resumes when space returns. Jobs carry the "storage not low" constraint (ADR-006; Storage SC-6) | — |
| syncData | handle | — | IO_ERROR |
| length | destination reference | current length | VOLUME_MISSING |
| finalise | destination reference, hash state | published reference (MediaStore pending flag cleared) | PERMISSION_LOST |
| join | list of temp parts, destination | — | NO_SPACE, IO_ERROR |
| delete | destination reference | — | — |

### 2.3 `Journal` (defined in `engine-core`, implemented by `data`)

| Operation | Parameters | Result | Errors |
|---|---|---|---|
| commitTick | list of (segment id, committed offset, speed sample); list of completed blocks (task id, block index, checksum) for the block ledger (N-004); byte-ledger deltas (task, network, bytes down, bytes up); list of state changes — all in **one** transaction | — | DB_FULL, DB_IO (engine pauses all tasks) |
| verifyTail | task id, number of last committed blocks per segment | first mismatching block per segment, if any | NOT_FOUND |
| loadTask | task id | task, sources, segments | NOT_FOUND |
| splitSegment | segment id, split point | new segment id | CONFLICT (segment changed) |
| transition | task id, from state, to state, reason | — | ILLEGAL_TRANSITION |

Rules: `commitTick` is called only after `syncData` has returned for every handle whose offsets or blocks are in the tick (ADR-004). File I/O is never cancelled by thread interrupt (S2 defect 1).

### 2.4 `HostLease` (defined in `engine-core`, implemented by `scheduler`)

| Operation / event | Parameters | Meaning |
|---|---|---|
| request | task set, network policy, estimated bytes, kind (transfer / media processing) | Scheduler chooses host per ADR-005 |
| granted (event) | lease id, host type, network handle, deadline if known (FGS budget) | Engine may run |
| revokeSoon (event) | lease id, seconds left | Checkpoint now, stop within deadline (`onTimeout`, job stop) |
| lost (event) | lease id, reason | Engine marks tasks WAITING_HOST |
| release | lease id | Engine finished or paused |
| updateEstimate | lease id, bytes remaining | Feeds the job's estimated network bytes |

### 2.5 `NetworkSelector` (implemented by `net`)

| Operation | Parameters | Result | Errors |
|---|---|---|---|
| currentFor | network policy | network handle, metered flag, Data Saver flag, VPN flag, captive-portal flag | NETWORK_UNAVAILABLE, POLICY_NOT_MET |
| watch | policy | events: available, lost, capabilities changed, captive portal cleared | — |
| resolveProxy | task, URL, protocol | route: direct, or proxy (type, host, port, credential reference, remote DNS flag) — ADR-019 | PROXY_UNSUPPORTED (caller must refuse, never connect direct) |

### 2.6 `BrowserEngine` (implemented inside `:browser`)

| Operation / event | Parameters | Notes |
|---|---|---|
| load | URL, tab id, profile (normal / incognito) | |
| requestObserved (event) | URL, method, headers (no body), initiator | From `shouldInterceptRequest` |
| downloadRequested (event) | URL, user agent, content disposition, MIME, length | From `DownloadListener` |
| mediaDetected (event) | manifest URL, type, page URL, DRM signals | From observation and injected hooks |
| exportCookies | origin | Only after user consent for that origin |
| injectScript | script id (from signed T1/T2 set), origin allow-list | |

### 2.7 `:browser` → main process messages

| Message | Fields | Limits | Receiver action |
|---|---|---|---|
| discovery | page URL, candidate URL, kind (file, HLS, DASH, page), suggested name, headers to replay (Referer, User-Agent), DRM flag | ≤ 64 KiB per message; ≤ 20 per second per tab [estimate] | `capture` shows in the "found media" panel; nothing starts until the user picks |
| cookiesForOrigin | origin, cookie set | Consent recorded | Stored as `credential` type COOKIE_SET |

### 2.8 Engine command surface (used by `app`, `capture`, `remote`, `rules`)

| Command | Parameters | Result | Errors |
|---|---|---|---|
| addTask | kind, sources, name hint, destination, queue, network policy, headers, credential refs, expected hash, start mode (queue / start now / paused), origin, caller package | task publicId | INVALID_URL, UNSUPPORTED_SCHEME, DUPLICATE (with existing publicId), NO_SPACE, POLICY_BLOCKED |
| pause / resume / cancel / remove | publicId(s), remove-file flag | — | NOT_FOUND, ILLEGAL_TRANSITION |
| setPriority / move | publicId, queue, position | — | NOT_FOUND |
| setLimits | scope (global, queue, task), bytes/s, connections | — | OUT_OF_RANGE |
| status | publicId | state, reason, bytes, speed, ETA, segments summary | NOT_FOUND |
| list | filter (state, queue, category), page | tasks | — |

### 2.9 Engine events (observable streams)

TaskAdded, TaskStateChanged (with reason), Progress (coalesced, at most 4 per second per task to UI [estimate]), SegmentSplit, LeaseChanged, NeedsUser (with reason and suggested actions), Completed, Failed. Events are in-process; `remote` relays a subset to RPC clients.

## 3. Extractor Pack IPC contract (public, versioned)

This contract is published so any third party can implement it (ADR-009). Version described here: contract 1.

### 3.1 Transport and binding

| Item | Specification |
|---|---|
| Mechanism | Android bound service exported by the pack, discovered by a documented intent action `{pkg}.extractor.BIND` (final name fixed when package names freeze) |
| Messages | Typed message parcels whose payload is UTF-8 JSON; one request → one or more responses (progress, then final) |
| Large data | Never inline. Files (e.g. for an optional mux) passed as file descriptors with explicit read or write grant |
| Concurrency | Up to 2 extractions in parallel per caller [estimate]; further requests queued by the pack |
| Lifetime | Core binds only while a task needs extraction and a host lease exists; unbinds after idle 60 s [estimate] |

### 3.2 Identity and trust

| Check | By | Rule |
|---|---|---|
| Pack identity | Core | Before binding, the core reads the pack's signing certificate digest and compares it with the expected digest(s) for the official pack, because cookies may be sent (mapped to NFR-SAF-01, System_Architecture §9.0); a third-party implementation must be explicitly allowed by the user ("allow unofficial extractor", with warning) |
| Caller identity | Pack | Pack checks the calling UID's package signature against the official core digest, or an allow-list chosen by the pack's user |
| Permission | Both | Where both packages are ours, a signature-level permission protects the service |
| Data minimisation | Core | Cookies are sent only for the URL's origin and only if the user has consented for that site; no history, no other tasks |

### 3.3 Operations

| Operation | Request fields | Response fields | Errors |
|---|---|---|---|
| hello | contract versions supported by caller, caller app version | chosen contract version, pack version, yt-dlp version, JS runtime name and version, capabilities list (extract, refresh, playlist, subtitles, mux, liveFromStart), update channel | VERSION_UNSUPPORTED |
| extract | requestId, URL, page URL (optional), cookies for origin (optional), user agent, proxy route (optional field added in correction round 1; the pack must use it or answer PROXY_UNSUPPORTED, ADR-019), preferred formats (resolution ceiling, container, audio only), playlist mode (single / all / range), deadline seconds | status ACCEPTED, then progress (stage text), then final result: title, uploader, duration, thumbnail URL, list of variants, subtitle tracks, playlist entries (if any), expiry hint, DRM flag, warnings | INVALID_URL, UNSUPPORTED_SITE, LOGIN_REQUIRED, GEO_BLOCKED, DRM_PROTECTED, RATE_LIMITED, EXTRACTOR_BROKEN (with yt-dlp message, redacted), PROXY_UNSUPPORTED, TIMEOUT, CANCELLED, INTERNAL |
| refresh | requestId, original page URL, variant identity (format id) | fresh variant entry with new URL, headers and expiry | same as extract, plus VARIANT_GONE |
| cancel | requestId | acknowledged | UNKNOWN_REQUEST |
| mux (optional capability) | requestId, input descriptors, output descriptor, container | progress, done | UNSUPPORTED, INPUT_INVALID, NO_SPACE |
| updateStatus | — | installed yt-dlp version, last update time, available update, last update error | — |

Variant entry fields: format id, protocol (https, HLS, DASH), URL, required headers (name/value list), container, video codec, audio codec, width, height, frame rate, bitrate, file size or estimate, has audio, has video, language.

### 3.4 Limits and validation (core side)

| Item | Limit |
|---|---|
| Final result size | ≤ 4 MiB JSON [estimate]; larger results (big playlists) paged |
| Variants per item | ≤ 200 |
| URL schemes accepted | http, https only |
| Header names accepted | Allow-list (Referer, User-Agent, Cookie, Authorization, Origin, Accept, Accept-Language, Range excluded) |
| Deadline | Default 60 s per extract; user-visible cancel |
| Strings | Length-capped; titles sanitised before becoming file names |

### 3.5 Versioning

- Contract version is an integer; `hello` negotiates the highest common version.
- New optional fields may be added in the same version; removing or changing a field's meaning needs a new version.
- The core keeps support for the previous contract version for at least one pack release cycle [estimate].

## 4. Automation intent API

### 4.1 Exported entry points (minimum set)

| Component (role) | Accepts | Behaviour |
|---|---|---|
| Add activity (`capture`) | `SEND`, `SEND_MULTIPLE` (text, any MIME for shared files), `VIEW` http/https (and by file extension, as ADM A518 and FDM-0112 do), `PROCESS_TEXT`, `magnet:`, `application/x-bittorrent`, our own action `{pkg}.action.ADD` | Parse → validate → confirmation sheet. Never starts silently, except when the caller package is on the user's trusted-caller list with "start without asking" |
| Control receiver | our actions `{pkg}.action.START_ALL`, `{pkg}.action.STOP_ALL` (ADM has `com.dv.get.ACTION_START_ALL`/`STOP_ALL`, T1 A006, A007) | Requires the caller to be on the trusted list; otherwise ignored and logged |
| Tile, widget, shortcuts | System-defined | Internal |

Everything else is not exported. `PendingIntent`s are immutable.

### 4.2 Our extras (action `{pkg}.action.ADD`)

| Extra | Type | Required | Meaning |
|---|---|---|---|
| `{pkg}.extra.URLS` | string list | yes (or `android.intent.extra.TEXT`) | One or more URLs |
| `{pkg}.extra.FILENAME` | string | no | Suggested name (sanitised) |
| `{pkg}.extra.FOLDER_HINT` | string | no | Category or folder name; never a raw path to write to |
| `{pkg}.extra.HEADERS` | bundle of string → string | no | Allow-listed headers |
| `{pkg}.extra.COOKIES` | string | no | Cookie header value; stored as a credential |
| `{pkg}.extra.REFERER`, `{pkg}.extra.USER_AGENT` | string | no | |
| `{pkg}.extra.QUEUE` | string | no | Queue name |
| `{pkg}.extra.START_MODE` | code ASK, QUEUE, START | no (default ASK) | QUEUE/START honoured only for trusted callers |
| `{pkg}.extra.NETWORK` | code ANY, UNMETERED | no | |
| `{pkg}.extra.CHECKSUM` | string (algorithm:hex) | no | Expected hash |
| `{pkg}.extra.NOTIFY_CALLER` | boolean | no | If true and the user allowed it, a completion broadcast is sent to the caller package only, carrying publicId, state and a content URI with a read grant |

Result: when started for result, the add activity returns publicId(s) or an error code.

### 4.3 ADM compatibility targets (observed in ADM 14.0.38)

Compatibility applies when another app sends these extras **to us** (for example, apps that let the user pick an external downloader by package). Intents addressed explicitly to ADM's component (`com.dv.adm/.AEditor`) cannot reach us; this is an Android rule, not a design choice.

| ADM extra or element | Observed meaning | Source and evidence level | Our handling |
|---|---|---|---|
| `com.dv.get.ACTION_LIST_ADD` | One string: URL(s); `<line>` between items; `<info>` before the file name | T1 rows 186, A517 (integrator code; DEX strings — inferred) | Parsed into URLs and names |
| `com.dv.get.ACTION_LIST_PATH` | Destination folder | T1 row 187, A517 | Used only as a folder hint (category), never as a raw write path |
| `com.dv.get.ACTION_LIST_OPEN` | UNKNOWN | T1 A517 (DEX string only) | Ignored; device test needed |
| `android.media.intent.extra.HTTP_HEADERS` | Bundle, one string per header | T1 row 188 | Allow-listed headers |
| `headers` | Headers | T1 A517 | Same |
| Header names Cookie, User-Agent, Authorization, Referer | Read by the Editor | T1 A517 | Accepted; Cookie and Authorization stored as credentials |
| `android.intent.extra.TEXT` / `TITLE` / `SUBJECT`, `com.android.extra.filename`, `uri`, `title` | URL and name candidates | T1 A517 | Accepted |
| `song`, `hash`, `secure_uri`, `secure_loads`, `secure_threads`, `Backup` | UNKNOWN semantics | T1 A517 (DEX strings) | Ignored until a device test establishes meaning |
| Actions `com.dv.get.ACTION_START_ALL` / `STOP_ALL` | Start/stop all | T1 A006, A007, A516 | Not registered (namespace belongs to ADM); our equivalents in §4.1 |

### 4.4 1DM compatibility targets (observed in 1DM+ 20.0, third-party repackaged copy)

Evidence rule (D-079 (5)): every row below comes from a third-party repackaged copy (class D, confidence Low, "repackaged source"). The handling column is kept because accepting an extra costs nothing when it is absent, but no release item and no acceptance test depends on these rows until they are confirmed on the genuine 1DM app (DT-002) or its documentation (board_A item 10 is already such a confirmation for the rows marked "confirmed").

| 1DM extra or element | Observed meaning | Source and evidence level | Our handling |
|---|---|---|---|
| `extra_filename`, `extra_title` | File name, title | ODM-1369 (code strings, inferred); board_A §4 item 10 (1DM FAQ, confirmed for `extra_filename`) | Name hint |
| `extra_cookies`, `extra_referer`, `extra_useragent` | Request context | ODM-1369; board_A item 10 (confirmed) | Accepted |
| `extra_headers`, `headers`, `request`, `android.media.intent.extra.HTTP_HEADERS` | Headers as Bundle or alternating string array | board_A item 10 (confirmed) | Both forms accepted; allow-listed |
| `url_list`, `url_list_delimited`, `video_list`, `subs` | Multiple URLs, delimited list, video entries, subtitles | ODM-1369, line 2312 | URL lists accepted; `video_list` and `subs` parsed if format matches observed strings, otherwise ignored |
| `extra_audio_url`, `extra_download_and_merge` | Separate audio stream to merge | ODM-1369 (inferred) | Creates a mux pipeline step (Media3) |
| `extra_conflictaction` | Behaviour on name conflict | ODM-1369 (inferred) | Mapped to our rename/overwrite-ask policy; never silent overwrite |
| `extra_file_path`, `extra_file_paths`, `extra_use_phone_storage` | Destination hints | ODM-1369 (inferred) | Folder hint only |
| `extra_incognito`, `extra_open_new_tab`, `hide_browser_option` | Browser behaviour | ODM-1369, line 2312 | Accepted for browser hand-off |
| `secure_uri`, `force_editor`, `use_proxy`, `mime_type` | Flags | ODM-1369 | `force_editor` → always show confirmation (our default anyway); `mime_type` hint; others ignored until verified |
| Schemes `1dmdownload://`, `idmdownload://` | Deep link to add | ODM-1325 (manifest, confirmed) | **Not registered**: registering another product's scheme would capture links meant for that app; revisit in Phase 8 |

### 4.5 Errors (intent API)

| Code | When |
|---|---|
| NO_URL | No usable URL in any accepted extra |
| UNSUPPORTED_SCHEME | `file:`, `content:` as a web link, `javascript:`, unknown scheme |
| TOO_MANY_ITEMS | More than 1,000 URLs in one intent [estimate] |
| EXTRA_TOO_LARGE | Any string over its cap |
| UNTRUSTED_CALLER | START_MODE other than ASK from a caller not on the trusted list (falls back to ASK, not rejected) |
| USER_CANCELLED | Confirmation dismissed |

## 5. Local remote-control API (aria2-compatible JSON-RPC subset)

### 5.1 Transport and authentication

| Item | Specification |
|---|---|
| Default state | Off |
| Bind | Loopback by default; LAN only after explicit user action (needs `ACCESS_LOCAL_NETWORK` at target 37, BC V17) |
| Protocols | JSON-RPC over HTTP POST; JSON-RPC over WebSocket for notifications. XML-RPC and GET/JSONP not supported |
| Authentication | aria2 style: first parameter `token:SECRET` in each call (T3 line 146); secret ≥ 128 bits, generated by the app (NFR-SAF-02 "authenticated"). The separate LAN "add-only" secret was removed in correction round 1 (System_Architecture §9.7 item 7) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a separate LAN "add-only" token) |
| TLS | Optional in LAN mode; self-generated certificate, fingerprint shown to the user |
| Availability | Only while a host lease exists (app visible, job or FGS active), because background network outside a valid lifecycle fails on Android 15 (BC M3) |
| Request size | Cap 2 MiB, aria2's default `--rpc-max-request-size` (T3 line 149). The failed-token back-off was removed in correction round 1 (§9.7 item 7) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a per-client failed-token back-off) |

### 5.2 Methods (names as listed in T3 line 152; the namespace prefix is to be re-read in the aria2 manual before implementation)

| Method | Supported | Mapping / notes |
|---|---|---|
| addUri | Yes | `addTask` (HTTP/FTP/magnet); options subset: dir (as folder hint), out (name), header, referer, user-agent, split / max-connection-per-server (→ maxConnections), max-download-limit, checksum |
| addTorrent | Yes | Torrent bytes in base64 → torrent task |
| addMetalink | Later | Metalink support is a later phase |
| remove, forceRemove | Yes | cancel; files kept unless option says otherwise |
| pause, forcePause, pauseAll, forcePauseAll, unpause, unpauseAll | Yes | Engine commands |
| tellStatus | Yes | status; fields mapped (gid, status, totalLength, completedLength, downloadSpeed, connections, files, errorCode) |
| tellActive, tellWaiting, tellStopped | Yes | list with filters and paging |
| getUris, getFiles | Yes | From `source`, `torrent_file` |
| getPeers, getServers | Partial | Peers for torrent tasks; servers summary for HTTP |
| changePosition | Yes | move |
| changeUri | Yes | Add/remove mirror |
| getOption, changeOption, getGlobalOption, changeGlobalOption | Subset | Only options with a mapping; others return "not supported" |
| getGlobalStat | Yes | Speeds and counts |
| purgeDownloadResult, removeDownloadResult | Yes | Clear history entries |
| getVersion | Yes | Returns our version and an "aria2-compatible subset" marker |
| getSessionInfo | Yes | Random session id |
| saveSession | No-op | Our state is always persisted |
| shutdown, forceShutdown | No | Not applicable on Android; returns "not supported" |
| system.multicall, system.listMethods | Yes | |
| system.listNotifications | Yes | Returns the six aria2 notifications, sent over WebSocket: onDownloadStart, onDownloadPause, onDownloadStop, onDownloadComplete, onDownloadError, onBtDownloadComplete (T3 line 153, aria2 manual, confirmed there). Mapping: TaskStateChanged to RUNNING / PAUSED / CANCELLED, Completed, Failed, and Completed for torrent tasks |

### 5.3 Errors

JSON-RPC error objects with our stable text codes in the data field: UNAUTHORIZED, METHOD_NOT_SUPPORTED, INVALID_PARAMS, NOT_FOUND (gid), ILLEGAL_STATE, REQUEST_TOO_LARGE. The numeric codes aria2 uses were NOT INVESTIGATED; compatibility testing with AriaNg will decide whether numeric parity is needed.

### 5.4 Small REST layer and outgoing webhooks

| Operation | Parameters | Result |
|---|---|---|
| Add | URL list, name, queue | publicIds |
| Status | publicId | state, bytes, speed |
| List | state filter | tasks |
| Control | publicId, action (pause, resume, cancel) | — |

Same token and limits as §5.1.

**Outgoing webhooks (PRD R2; review F-17).** The user may register up to 5 [estimate] webhook URLs. Off by default.

| Item | Specification |
|---|---|
| Events | TaskAdded, Completed, Failed, NeedsUser, and optionally TaskStateChanged; chosen per webhook |
| Request | HTTP POST, JSON body: event name, time (UTC), publicId, display name, state, reason code, total bytes, done bytes, queue, category. No URLs of the download, cookies, headers or file paths unless the user ticks "include source URL" |
| Authentication | Optional user-supplied header (e.g. `Authorization: Bearer …`) stored in the vault (§24 credential storage) |
| Transport | Sent by `engine-core` through `net` (proxy, network rules and byte accounting apply); TLS validated as for downloads (NFR-SAF-02); http allowed only to a user-confirmed LAN address |
| Delivery | At least once; up to 3 retries with back-off 10 s, 60 s, 300 s [estimate] on network error or 5xx; 4xx is not retried; failures written to the event log |
| Lifecycle | Sent only while a host lease exists (BC M3); events raised without a lease are queued (≤ 100 [estimate]) and sent at the next lease |
| Ordering | Per task in event order; no global ordering |

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-10 | §2.1c retry budget added: count **and** minimum persistence time ≥ ADM's ≈ 34 min; Database_Design `task` gains `retryEpisodeStartedAt`; System_Architecture §5 cites it | Phases_1_7 review C-10; Reliability R-P3; Download_Engine P-3 |
| R-P2 | `freeSpace` event and PAUSED (reason LOW_SPACE) in §2.2 (ADR-006) | Reliability R-P2; Storage SC-6 |
| D-079 | §4.4 1DM targets: the source is a repackaged copy, class D confidence Low; intent extras stay "accepted if present" but no release item depends on them until confirmed on the genuine app (DT-002) | Decision_Log D-079 (5) |
| D-078 | OD-2 markers replaced by "approved by sponsor ruling D-078"; OD-5 (speed floor) stays open | D-078 |
| DSK-008 | §5 consistent with the aria2 1.37.0 manual (token, 2 MiB cap); method namespace still to be re-read | DSK-008 dossier §24 |
| Consistency check | API ↔ Database_Design ↔ System_Architecture re-checked (System_Architecture §17, correction round 3) | — |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
