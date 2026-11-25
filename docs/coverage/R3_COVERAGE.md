# Team R3 coverage audit (desktop parity)

Scope: 537 rows of R3_scope_all.csv. No row is Held / Not scheduled (all IN SCOPE). `before` = main at the audit, `after` = branch team-r3. DONE = code + JVM tests + reachable from the app (Settings → Desktop tools). PARTIAL = logic + JVM tests in a pure module that is not (fully) wired into the app, or only part of the row. Nothing here has had an emulator or device test, so for users every row is at most «Partially Supported» (D-107). CI was not run for the later commits (GitHub Actions billing block); modules were compiled and tested locally with Kotlin 2.0.21.

| | DONE | PARTIAL | NOT DONE |
|---|---|---|---|
| All rows — before | 16 | 31 | 490 |
| All rows — after | 33 | 211 | 293 |
| Rows owned by r3 — before | 2 | 9 | 267 |
| Rows owned by r3 — after | 19 | 189 | 70 |

## Owners

| Owner | Rows |
|---|---|
| r3 | 278 |
| owned by Team R2b (browser/UI) | 75 |
| owned by Team R2a (engine/network) | 68 |
| owned by :media team | 43 |
| owned by Team R4 (plug-ins, cloud, extractors) | 39 |
| owned by :protocols team | 32 |
| owned by :updater team | 2 |

## r3 packages

| Package | Rows | DONE | PARTIAL | NOT DONE |
|---|---|---|---|---|
| accounts | 9 | 0 | 8 | 1 |
| archive | 28 | 2 | 24 | 2 |
| browser | 2 | 0 | 2 | 0 |
| engine | 1 | 0 | 1 | 0 |
| feeds | 7 | 0 | 7 | 0 |
| grabber | 49 | 0 | 43 | 6 |
| links | 45 | 7 | 35 | 3 |
| media | 1 | 0 | 1 | 0 |
| remote | 46 | 7 | 19 | 20 |
| rpc | 2 | 1 | 1 | 0 |
| rules | 37 | 0 | 36 | 1 |
| stats | 3 | 1 | 2 | 0 |
| torrent | 40 | 1 | 2 | 37 |
| torrent-tools | 3 | 0 | 3 | 0 |
| ui | 5 | 0 | 5 | 0 |

## r3 rows

| ID | P | Feature | Package | Before | After | Evidence |
|---|---|---|---|---|---|---|
| A-0279 | P2 | Cookie login with pasted browser export | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/HttpAuth.kt CookieJar (Netscape file, JSON export, raw header) + tests — logic + JVM tests; not wired into the app yet |
| A-0285 | P2 | HTTP authentication schemes | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/HttpAuth.kt Basic / Bearer / Digest (RFC 7616 vectors), strongest scheme; NTLM / Negotiate declined; not used by the engine |
| A-0289 | P2 | Encrypted site-password manager | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen |
| B-0703 | P2 | Account temp-disable timeouts | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen |
| B-0706 | P2 | Download password for protected hoster files | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen |
| R-0029 | P2 | Bearer token as a first-class credential (per host or per task) | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen |
| R-0030 | P2 | Automatic choice of the strongest offered HTTP auth scheme | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/HttpAuth.kt Basic / Bearer / Digest (RFC 7616 vectors), strongest scheme; NTLM / Negotiate declined; not used by the engine |
| R-0051 | P2 | Per-source API key / access-token store | accounts | NOT DONE | PARTIAL | accounts/src/main/kotlin/com/powerfast/accounts/Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen |
| S-0051 | P2 | Credential helper command | accounts | NOT DONE | NOT DONE | not built: a helper command would run an external program; not available to an Android app |
| A-0045 | P2 | Automatic capture of split files | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt SplitJoiner + Queue.kt plan Join — logic + JVM tests; not wired into the app yet |
| A-0096 | P2 | Automatic hash check after download (CRC/SFV/MD5/SHA1) | archive | PARTIAL | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt ChecksumFiles (SFV, md5/sha sidecars, GNU and BSD lines) + tests — logic + JVM tests; not wired into the app yet |
| B-0499 | P2 | CRC / SFV | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt ChecksumFiles (SFV, md5/sha sidecars, GNU and BSD lines) + tests — logic + JVM tests; not wired into the app yet |
| B-0504 | P2 | Automatic hash check with retry | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt ChecksumFiles (SFV, md5/sha sidecars, GNU and BSD lines) + tests — logic + JVM tests; not wired into the app yet |
| B-0505 | P2 | Sidecar / Metalink checksum compare | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt ChecksumFiles (SFV, md5/sha sidecars, GNU and BSD lines) + tests — logic + JVM tests; not wired into the app yet |
| B-0507 | P2 | PGP signature verification | archive | NOT DONE | NOT DONE | no implementation found on main |
| B-0508 | P1 | Auto-extract after download | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Queue.kt AutoExtractPlanner + tests; manual extraction in app/.../r3/R3ToolsActivity.kt; not triggered by a finished download yet |
| B-0509 | P1 | Supported archive formats | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Formats.kt: ZIP, TAR, GZIP, TAR.GZ unpacked; RAR, 7z, bz2, xz, zstd recognised only |
| B-0510 | P2 | RAR / RAR5 extraction | archive | NOT DONE | NOT DONE | RAR4/RAR5 recognised (Formats.kt) and reported as unsupported; no decoder bundled (UnRAR licence not on the allow-list — lead decision) |
| B-0511 | P1 | Multi-part archives | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Formats.kt MultipartSets (rar parts, .r00, .z01, .001) + SplitJoiner; unpacking limited to joined ZIP/TAR |
| B-0512 | P1 | Archive password | archive | NOT DONE | DONE | archive/src/main/kotlin/com/powerfast/archive/Zip.kt ZipCrypto + WinZip AES-128/192/256 + ArchiveTest; password field in app/.../r3/R3ToolsActivity.kt |
| B-0513 | P2 | Password list with auto-try | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Safety.kt PasswordList + Extractor auto-try; the screen takes one password |
| B-0514 | P1 | Delete archives after extraction | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt deleteArchiveAfter (only after success) — logic + JVM tests; not wired into the app yet |
| B-0515 | P2 | Custom extraction path and sub-folder pattern | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt / Post.kt / Formats.kt — logic + JVM tests; not wired into the app yet |
| B-0516 | P2 | Deep extraction | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt / Post.kt / Formats.kt — logic + JVM tests; not wired into the app yet |
| B-0517 | P2 | Do-not-extract file blacklist | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt / Post.kt / Formats.kt — logic + JVM tests; not wired into the app yet |
| B-0518 | P2 | Extraction overwrite policy and CPU priority | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt OverwritePolicy (skip / overwrite / rename); no CPU priority |
| B-0519 | P1 | Extraction queue and progress | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Queue.kt ExtractionQueue with progress and cancel — logic + JVM tests; not wired into the app yet |
| B-0520 | P2 | ZIP preview and extract during download | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Zip.kt ZipDirectory + ZipEntryReader over RandomRead (Range reads) + test; no UI, no Range reader in the app |
| B-0521 | P2 | Archive creation | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt / Post.kt / Formats.kt — logic + JVM tests; not wired into the app yet |
| B-0523 | P2 | Skip recovery volumes | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Extractor.kt / Post.kt / Formats.kt — logic + JVM tests; not wired into the app yet |
| B-0524 | P2 | Join split files (.001 / HJSplit) | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt SplitJoiner + Queue.kt plan Join — logic + JVM tests; not wired into the app yet |
| B-0546 | P2 | Renaming masks that create sub-folders | archive | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| B-0547 | P2 | Regex file-name clean-up maps | archive | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| B-0548 | P2 | Path routing by file role | archive | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| B-0558 | P1 | Prevent duplicates by URL, config or archive | archive | PARTIAL | PARTIAL | core/util/Conflicts.kt duplicate-link policy; no archive-file record |
| B-0560 | P2 | Duplicate detection by content hash | archive | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Post.kt ContentHashIndex — logic + JVM tests; not wired into the app yet |
| S-0008 | P2 | Archive extraction with entry-path and size / count checks (negative l | archive | NOT DONE | DONE | archive/src/main/kotlin/com/powerfast/archive/Safety.kt, Extractor.kt (path, link, count, size, ratio, overlap limits) + ArchiveTest; used by app/.../r3/R3ToolsActivity.kt |
| B-0051 | P2 | Site exclusion list for capture | browser | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| B-0052 | P2 | Address exceptions list | browser | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| R-0008 | P2 | Timestamping: download only if the remote copy is newer or the size di | engine | PARTIAL | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Mirror.kt LinkConverter / Timestamping + tests — logic + JVM tests; not wired into the app yet |
| A-0217 | P2 | Podcast / RSS enclosures | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| A-0398 | P1 | RSS auto-download (broadcatching) | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| FLD-0072 | P1 | Per-feed storage path | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| FLD-0075 | P1 | Remove old feed items | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| S-0059 | P2 | RSS smart episode filter and repack / proper handling | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| S-0060 | P2 | RSS rule cloning and per-feed refresh interval | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| TTL-0066 | P1 | Export / import feeds | feeds | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| B-0431 | P2 | Site grabber / spider | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0432 | P2 | Four-step grabber wizard | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Project.kt GrabberWizard (four steps, back keeps input) + test; no screen |
| B-0433 | P2 | Project templates | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0434 | P2 | Start page and protocol | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0435 | P2 | Site login for crawling | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0436 | P2 | Logout page exclusion | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0437 | P2 | Named saved projects | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0438 | P2 | Save by category or to a single folder | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0439 | P2 | Keep relative sub-folders | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0440 | P2 | Convert links for offline browsing | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Mirror.kt LinkConverter / Timestamping + tests — logic + JVM tests; not wired into the app yet |
| B-0441 | P2 | Overwrite existing files | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0442 | P2 | Add checked files to the main list | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0443 | P1 | Crawl depth levels | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0444 | P2 | Ignore popup windows | grabber | NOT DONE | PARTIAL | the crawler runs no script and opens no windows (Grabber.kt); nothing to ignore |
| B-0445 | P2 | Do not explore parent directories | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0446 | P2 | Explore all sites within the main domain | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0448 | P2 | Page include / exclude filters | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0449 | P2 | File-type filters | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0450 | P2 | Search files on this site only | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0451 | P2 | Hide duplicates found in different locations | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0452 | P2 | Size and path filters | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0453 | P2 | Auto-download all matches | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0454 | P2 | Grabber main window | grabber | NOT DONE | NOT DONE | no implementation found on main |
| B-0455 | P2 | Grabber item actions | grabber | NOT DONE | NOT DONE | no implementation found on main |
| B-0456 | P2 | Grabber statistics window | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt GrabberStats; no window |
| B-0457 | P2 | Thumbnail view for grabbed pictures | grabber | NOT DONE | NOT DONE | no implementation found on main |
| B-0458 | P2 | Grabber concurrency settings | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0459 | P2 | Link text used as description | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0461 | P2 | Grabber retry limit | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0462 | P2 | Back navigation in the wizard | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Project.kt GrabberWizard (four steps, back keeps input) + test; no screen |
| B-0463 | P2 | Scheduled grabber projects | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Project.scheduleDaily + rules ScheduledActionType.RUN_GRABBER_PROJECT; no runner |
| B-0464 | P2 | Crawl limits and robots.txt | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0465 | P2 | Page requisites | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0466 | P2 | Mirror update / timestamping | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Mirror.kt LinkConverter / Timestamping + tests — logic + JVM tests; not wired into the app yet |
| B-0467 | P2 | Pre-fetch and delete | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0468 | P2 | Site Explorer / FTP browser | grabber | NOT DONE | NOT DONE | no implementation found on main |
| B-0469 | P2 | Integrated offline reader | grabber | NOT DONE | NOT DONE | no implementation found on main |
| B-0471 | P2 | Single-file HTML page | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/PageSaver.kt single-file HTML, MHTML, WARC(.gz), bundle + tests — logic + JVM tests; not wired into the app yet |
| B-0476 | P2 | MHTML web archive | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/PageSaver.kt single-file HTML, MHTML, WARC(.gz), bundle + tests — logic + JVM tests; not wired into the app yet |
| B-0477 | P2 | WARC capture | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/PageSaver.kt single-file HTML, MHTML, WARC(.gz), bundle + tests — logic + JVM tests; not wired into the app yet |
| B-0481 | P2 | Multi-format snapshot bundle | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/PageSaver.kt single-file HTML, MHTML, WARC(.gz), bundle + tests — logic + JVM tests; not wired into the app yet |
| R-0001 | P2 | Recursive retrieval with depth limit | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| R-0002 | P2 | Mirror preset (recursion + timestamping + infinite depth) | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| R-0003 | P2 | Convert links for offline viewing and fetch page requisites | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Mirror.kt LinkConverter / Timestamping + tests — logic + JVM tests; not wired into the app yet |
| R-0004 | P2 | Crawl scope controls: no-parent, directory include/exclude, host spann | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| R-0005 | P2 | Accept / reject lists by suffix, wildcard and full-URL regex | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| R-0006 | P2 | Spider mode: check that links exist without saving | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| R-0007 | P2 | Polite crawl pacing: fixed wait and random wait | grabber | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| X-0023 | P2 | Content catalogue with size variants | grabber | NOT DONE | NOT DONE | no implementation found on main |
| A-0139 | P2 | Link checker before download | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/LinkChecker.kt; manual check in app/.../r3/R3ToolsActivity.kt; not run automatically before each download |
| A-0497 | P1 | Export / import an unfinished download | links | PARTIAL | PARTIAL | links/src/main/kotlin/com/powerfast/links/SessionFile.kt (portable session; always imported paused) + tests — logic + JVM tests; not wired into the app yet |
| A-0500 | P1 | Portable session file | links | PARTIAL | PARTIAL | links/src/main/kotlin/com/powerfast/links/SessionFile.kt (portable session; always imported paused) + tests — logic + JVM tests; not wired into the app yet |
| B-0033 | P2 | Clipboard capture can skip the editor | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| B-0034 | P2 | Credentials in clipboard prompt | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| B-0035 | P2 | Clipboard monitoring filtered by extension list | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| B-0038 | P2 | Pre-parser finds archive passwords in pasted text | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Clipboard.kt ClipboardRules / ClipboardScanner + tests — logic + JVM tests; not wired into the app yet |
| B-0099 | P2 | Start downloading while the dialog is shown | links | NOT DONE | NOT DONE | none |
| B-0103 | P2 | Add-links dialog package fields | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt AddHistory / StagedPackage — logic + JVM tests; not wired into the app yet |
| B-0104 | P2 | Download-folder and package-name history | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt AddHistory / StagedPackage — logic + JVM tests; not wired into the app yet |
| B-0108 | P2 | Archive content preview before download | links | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Zip.kt ZipDirectory + ZipEntryReader over RandomRead (Range reads) + test; no UI, no Range reader in the app |
| B-0109 | P2 | Partial ZIP download | links | NOT DONE | PARTIAL | archive/src/main/kotlin/com/powerfast/archive/Zip.kt ZipDirectory + ZipEntryReader over RandomRead (Range reads) + test; no UI, no Range reader in the app |
| B-0114 | P2 | Parameterised URIs with sets and stepped ranges | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/UrlPatterns.kt + LinksTest; Batch links in app/.../r3/R3ToolsActivity.kt |
| B-0116 | P2 | OneClick! reuse of last selection settings | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt AddHistory / StagedPackage — logic + JVM tests; not wired into the app yet |
| B-0122 | P2 | Import / export of the manager's own list file | links | DONE | DONE | core/ops/LinkList.kt ExportFormat + DownloadsApi.exportJson/importLinks |
| B-0124 | P2 | Import links from an HTML page or playlist file | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt (aria2 input, IDM .ef2, JDownloader .crawljob, HTML, M3U/PLS, OPML, feeds, bookmarks JSON, CSV) + LinksTest; Import in app/.../r3/R3ToolsActivity.kt |
| B-0125 | P2 | Input file with mirrors and per-URI options | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt (aria2 input, IDM .ef2, JDownloader .crawljob, HTML, M3U/PLS, OPML, feeds, bookmarks JSON, CSV) + LinksTest; Import in app/.../r3/R3ToolsActivity.kt |
| B-0126 | P2 | Deferred reading of huge input lists | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt lazy sequences + test; the screen reads files up to 4 MiB whole |
| B-0128 | P2 | Extra container and import formats | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt (aria2 input, IDM .ef2, JDownloader .crawljob, HTML, M3U/PLS, OPML, feeds, bookmarks JSON, CSV) + LinksTest; Import in app/.../r3/R3ToolsActivity.kt |
| B-0129 | P2 | Auto-import and auto-open containers after download | links | NOT DONE | NOT DONE | no implementation found on main |
| B-0130 | P2 | Bulk import from bookmarks, history, RSS and read-later exports | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt (aria2 input, IDM .ef2, JDownloader .crawljob, HTML, M3U/PLS, OPML, feeds, bookmarks JSON, CSV) + LinksTest; Import in app/.../r3/R3ToolsActivity.kt |
| B-0137 | P2 | LinkGrabber staging area | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0139 | P2 | Crawler thread pool | links | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0140 | P2 | Crawler retry tasks by error type | links | NOT DONE | PARTIAL | grabber/src/main/kotlin/com/powerfast/grabber/Grabber.kt / Scope.kt / Project.kt + GrabberTest — logic + JVM tests; not wired into the app yet |
| B-0141 | P2 | LinkCrawler rules (five types) | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/CrawlerRules.kt: REWRITE, DIRECTHTTP, FOLLOWREDIRECT, DEEPDECRYPT applied; SUBMITFORM parsed, never run |
| B-0142 | P2 | Direct-HTTP acceptance policy | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0143 | P2 | Auto-confirm and auto-start of grabbed links | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0144 | P2 | Offline package and Various package | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0145 | P2 | Archive packagizer | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0146 | P2 | Split package by hoster | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0147 | P2 | File-name correction across split parts | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0148 | P2 | LinkGrabber filters (permanent exclusion) | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0149 | P2 | Views (quick filters) | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0151 | P2 | Mass selection with reusable filters | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt (+ archive MultipartSets.correctNames) + tests — logic + JVM tests; not wired into the app yet |
| B-0164 | P2 | Custom protocol handlers (motrix://, thunder://, ed2k://) | links | PARTIAL | PARTIAL | links/src/main/kotlin/com/powerfast/links/SchemeLinks.kt thunder / flashget / qqdl / motrix / ed2k decoding + tests; no intent filters |
| B-0731 | P2 | Bulk online-status check | links | NOT DONE | DONE | links/src/main/kotlin/com/powerfast/links/LinkChecker.kt checkAll + summary; Check links in app/.../r3/R3ToolsActivity.kt |
| B-0732 | P2 | Colour-coded link checker | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/LinkChecker.kt recover(), LinkStatus.colour — logic + JVM tests; not wired into the app yet |
| B-0734 | P1 | Broken-link detection and recovery | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/LinkChecker.kt recover(), LinkStatus.colour — logic + JVM tests; not wired into the app yet |
| C-0356 | P2 | Export / import lists in own format and from other managers | links | PARTIAL | PARTIAL | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt import (in the app) and export to aria2 / .ef2 / .crawljob (no UI) |
| R-0013 | P2 | Form-based (POST) download with custom method and body | links | NOT DONE | NOT DONE | no implementation found on main |
| R-0036 | P2 | API call recipe that returns the real download URL | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/CrawlerRules.kt ApiRecipe + test — logic + JVM tests; not wired into the app yet |
| R-0053 | P2 | Recognise S3 presigned URLs and plan around their expiry | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/SignedUrls.kt (expiry, advice) + tests; used by LinkChecker; not used by the engine |
| R-0055 | P2 | Recognise Google Cloud Storage V4 signed URLs | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/SignedUrls.kt (expiry, advice) + tests; used by LinkChecker; not used by the engine |
| R-0056 | P2 | Recognise Azure SAS tokens (start / expiry / permissions) | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/SignedUrls.kt (expiry, advice) + tests; used by LinkChecker; not used by the engine |
| S-0041 | P2 | Apply the most recent download settings to new downloads | links | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt AddHistory / StagedPackage — logic + JVM tests; not wired into the app yet |
| B-0534 | P2 | Tags per download with OS search | media | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| A-0461 | P1 | aria2 remote client (JSON-RPC) | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0462 | P1 | Multiple server profiles | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0463 | P1 | Remote connection methods | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0465 | P1 | Remote notification service | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0466 | P1 | DirectDownload from server to phone | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0467 | P2 | qBittorrent remote (WebAPI v2) | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0468 | P1 | Transmission remote (RPC) | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0469 | P2 | Synology Download Station remote | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0470 | P2 | MyJDownloader remote | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0471 | P2 | MyJDownloader direct connection modes | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0472 | P2 | Remote extraction and account management | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0473 | P2 | Deluge remote | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0474 | P2 | NZBGet / SABnzbd remote | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0475 | P1 | Remote start on PC from Android app | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0476 | P2 | Remote download to NAS / router / PC | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0477 | P2 | Hand-off of torrents to another client | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| A-0478 | P1 | JSON-RPC / XML-RPC / WebSocket server | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/Server.kt JSON-RPC over HTTP and WebSocket; no XML-RPC |
| A-0479 | P1 | RPC authentication and TLS | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/token on every call (in the app); TLS only as a socket-factory parameter, no certificate UI |
| A-0480 | P1 | RPC CORS and request-size limits | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| A-0481 | P1 | RPC method set and notifications | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.METHODS + notification(); the app does not push events to WebSocket clients yet |
| A-0482 | P1 | Caller-chosen download ID | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| A-0483 | P1 | aria2-compatible RPC served by the app | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| A-0484 | P1 | REST API with token | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| A-0485 | P1 | MCP endpoint for AI agents | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/Server.kt Mcp (tools list/add/pause/resume) + test; off, no switch in the app |
| A-0486 | P2 | Self-hosted web UI / headless server | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0487 | P1 | Torrent web UI and remote API served by the client | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0488 | P1 | Compatibility with existing remotes | remote | NOT DONE | PARTIAL | aria2 method set and status fields follow aria2; not tested with AriaNg or other remotes |
| A-0489 | P1 | Daemon / thin-client split | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0490 | P2 | Web front-end for a download daemon | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0491 | P2 | Local deprecated API port | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0493 | P2 | Command-line switches | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0502 | P2 | LocalSend-compatible LAN transfer | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0503 | P2 | Nearby Connections transfer | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0504 | P2 | Wi-Fi Direct / hotspot HTTP file server | remote | NOT DONE | NOT DONE | no implementation found on main |
| A-0505 | P2 | Upload manager / file sharing | remote | NOT DONE | NOT DONE | no implementation found on main |
| FDM-0272 | P1 | Pair by scanning a QR code | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/Server.kt PairingInfo (QR text) + test; no QR drawing or scanner |
| FDM-0273 | P1 | Automatically connect at start-up | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| FDM-0276 | P1 | Local-only actions hidden during a remote session | remote | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest — logic + JVM tests; not wired into the app yet |
| S-0022 | P2 | Remote-access secret generator (random token from a cryptographic sour | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| S-0061 | P2 | WebUI hardening options | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| S-0062 | P2 | Login-failure ban and session timeout | remote | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| S-0063 | P2 | Local-subnet authentication bypass | remote | NOT DONE | NOT DONE | not built on purpose: a subnet that skips the secret is unsafe on shared Wi-Fi; needs a lead decision |
| S-0070 | P1 | Send captured items to a user HTTP endpoint | remote | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt (webhook JSON / ntfy / Gotify, https or local network only, URLs redacted) + tests — logic + JVM tests; not wired into the app yet |
| S-0071 | P2 | Publish captured items over MQTT | remote | NOT DONE | NOT DONE | no implementation found on main |
| TTL-0056 | P1 | UPnP for web interface port | remote | NOT DONE | NOT DONE | no implementation found on main |
| X-0024 | P2 | Share installed apps offline | remote | NOT DONE | NOT DONE | no implementation found on main |
| S-0029 | P2 | Remote server HTTPS by default; plain HTTP only by explicit opt-in wit | rpc | NOT DONE | PARTIAL | rpc/src/main/kotlin/com/powerfast/rpc/RpcConfig.problems(): LAN needs TLS or an explicit opt-in; the app offers loopback only |
| S-0100 | P2 | Loopback integration endpoint that refuses web-page origins, non-loopb | rpc | NOT DONE | DONE | rpc/src/main/kotlin/com/powerfast/rpc/Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in app/.../r3/R3ToolsActivity.kt |
| A-0120 | P2 | Named speed-limit profiles | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| A-0121 | P2 | Speed schedule by weekday and time | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| A-0126 | P2 | Rolling download quota (N MB per M hours) | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Quotas.kt RollingQuota / BatchQuota + tests — logic + JVM tests; not wired into the app yet |
| A-0360 | P1 | Categories with save paths | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| A-0361 | P1 | Tags / labels | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| A-0376 | P2 | Alternative limits and bandwidth scheduler | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| A-0377 | P1 | Granular limits (torrent / tag / peer / network) | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| A-0378 | P2 | Capacity limits (overall transfer caps) | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Quotas.kt RollingQuota / BatchQuota + tests — logic + JVM tests; not wired into the app yet |
| B-0601 | P2 | Periodic synchronisation runs | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| B-0605 | P2 | Scheduler rule types | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| B-0607 | P2 | Scheduled actions: speed, chunks, connections, stop mark | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| B-0610 | P2 | Global scheduler with queue insertion | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| B-0611 | P2 | Start mode per download | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| B-0633 | P2 | Domain rules | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0634 | P2 | Packagizer rule engine | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0635 | P2 | Packagizer actions: folder, name, rename, move | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0636 | P2 | Packagizer actions: priority, extract, start, chunks | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0637 | P2 | Packagizer variables | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0638 | P2 | Link filter addon | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| B-0639 | P2 | Restart failed downloads automatically | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Quotas.kt QueueRules.restartAt — logic + JVM tests; not wired into the app yet |
| B-0651 | P2 | Open a file or run a program | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt OFFER_OPEN (a button the user taps; never for program files); running a program is refused by design |
| B-0652 | P2 | Post-actions skipped on manual stop | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt (webhook JSON / ntfy / Gotify, https or local network only, URLs redacted) + tests — logic + JVM tests; not wired into the app yet |
| B-0655 | P2 | E-mail notification on completion | rules | NOT DONE | NOT DONE | no implementation found on main |
| B-0656 | P2 | Push notification services | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt (webhook JSON / ntfy / Gotify, https or local network only, URLs redacted) + tests — logic + JVM tests; not wired into the app yet |
| B-0677 | P2 | Generic feed watch that queues enclosures | rules | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/Feeds.kt (reader, rules, watcher, OPML) + FeedsTest — logic + JVM tests; not wired into the app yet |
| B-0678 | P2 | Folder Watch with job files | rules | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt crawljob fields + test; no watched folder |
| B-0679 | P2 | Crawl-job fields | rules | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/ForeignLists.kt crawljob fields + test; no watched folder |
| B-0680 | P2 | Hot folder for link files | rules | PARTIAL | PARTIAL | torrent/android/WatchFolderScanner.kt (torrent files only) |
| C-0257 | P2 | Append label to save path | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| C-0301 | P2 | Delete empty sub-folders | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| C-0308 | P2 | Auto-clean finished items policy | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| C-0401 | P2 | Dangerous file-type warning | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt DangerousTypes (program types, double extension, direction marks) + tests — logic + JVM tests; not wired into the app yet |
| R-0012 | P2 | Byte quota for an automatic batch | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Quotas.kt RollingQuota / BatchQuota + tests — logic + JVM tests; not wired into the app yet |
| R-0025 | P2 | Abort rule on maximum file size | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt + RulesTest — logic + JVM tests; not wired into the app yet |
| S-0026 | P2 | Migration assistant importing tasks from an older version as paused re | rules | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/SessionFile.kt + app R3Mapping.toAddRequest: imported tasks are added paused |
| S-0038 | P2 | Weekly 7 × 24 hour-grid scheduler with a state per hour (off / limited | rules | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests — logic + JVM tests; not wired into the app yet |
| S-0040 | P2 | Save a category (queue) with its downloads to a file and open it later | rules | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/SessionFile.kt (portable session; always imported paused) + tests — logic + JVM tests; not wired into the app yet |
| C-0407 | P2 | Statistics on past downloads | stats | NOT DONE | DONE | stats/src/main/kotlin/com/powerfast/stats/Statistics.kt + StatsTest; Statistics in app/.../r3/R3ToolsActivity.kt (from the current list; no stored history yet) |
| C-0414 | P2 | Connection test | stats | NOT DONE | PARTIAL | stats/src/main/kotlin/com/powerfast/stats/Statistics.kt MetricsTemplate / ConnectionTest + tests — logic + JVM tests; not wired into the app yet |
| R-0034 | P2 | Per-transfer metrics report from a user template | stats | NOT DONE | PARTIAL | stats/src/main/kotlin/com/powerfast/stats/Statistics.kt MetricsTemplate / ConnectionTest + tests — logic + JVM tests; not wired into the app yet |
| A-0301 | P2 | SSL torrents | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0302 | P1 | Web seeding (BEP 19 / BEP 17) | torrent | PARTIAL | PARTIAL | magnet ws= parsed (torrent/logic/MagnetLink.kt); libtorrent handles url-list; no test |
| A-0305 | P2 | Swarm merging | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0308 | P2 | Vuze DHT (second DHT) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0311 | P2 | Tracker exchange (lt_trackers) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0312 | P2 | NAT hole punching (BEP 55) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0313 | P2 | Swarm discoveries | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0319 | P2 | Tracker health checks / probing | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0323 | P2 | Tracker status filter | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0324 | P2 | Embedded tracker | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0325 | P2 | Cookies for tracker / site downloads | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0330 | P2 | IPv6 peers, trackers and DHT | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0332 | P2 | Network interface / IP binding (VPN binding) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0333 | P2 | VPN detection and integration | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0336 | P2 | Peer banning | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0337 | P2 | Tor for metadata traffic | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0340 | P2 | Tracker / web-seed security options | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0362 | P2 | Automatic torrent management | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0369 | P2 | Disk I/O tuning | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0371 | P2 | Force start | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0373 | P2 | Pause / resume whole session | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0383 | P2 | Super-seeding (BEP 16) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0385 | P2 | Upload slot and choking policy | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0393 | P2 | Deep swarm diagnostics | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0394 | P2 | GeoIP peer flags and hostnames | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0395 | P2 | File-type and magnet association switches | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0396 | P2 | Power management while torrents are active | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0401 | P2 | Cloud / video-site search integration | torrent | NOT DONE | NOT DONE | no implementation found on main |
| A-0408 | P2 | Licensed content portal | torrent | NOT DONE | NOT DONE | no implementation found on main |
| ODM-0859 | P2 | Select files | torrent | DONE | DONE | torrent/logic/FileTree.kt + TorrentAddDialog.kt file selection |
| S-0052 | P2 | Reannounce when IP or port changes | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0054 | P2 | Custom DHT bootstrap nodes | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0055 | P2 | Outgoing connection rate and peer request tuning | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0056 | P2 | Start session paused | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0057 | P2 | Hashing threads / asynchronous piece hashing | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0058 | P2 | Resume-data storage type | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0077 | P2 | Skip hash check when adding a torrent | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0078 | P2 | Torrent content layout on add (Original / Subfolder / NoSubfolder) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0079 | P2 | Stop condition on add (after metadata received / after files checked) | torrent | NOT DONE | NOT DONE | no implementation found on main |
| S-0106 | P2 | Magnet file-selection window with a timeout; download all files if no  | torrent | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/torrent/TorrentFiles.kt (creator, bounded reader, BEP 53) + FeedsTest; not connected to :torrent |
| A-0298 | P2 | Magnet file-index selection (BEP 53) | torrent-tools | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/torrent/TorrentFiles.kt (creator, bounded reader, BEP 53) + FeedsTest; not connected to :torrent |
| A-0386 | P1 | Torrent creation | torrent-tools | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/torrent/TorrentFiles.kt (creator, bounded reader, BEP 53) + FeedsTest; not connected to :torrent |
| S-0053 | P2 | Limits against malformed `.torrent` files | torrent-tools | NOT DONE | PARTIAL | feeds/src/main/kotlin/com/powerfast/feeds/torrent/TorrentFiles.kt (creator, bounded reader, BEP 53) + FeedsTest; not connected to :torrent |
| C-0048 | P2 | Tags / labels on downloads | ui | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| C-0192 | P2 | Third-party notification relays | ui | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Hooks.kt (webhook JSON / ntfy / Gotify, https or local network only, URLs redacted) + tests — logic + JVM tests; not wired into the app yet |
| C-0268 | P2 | Categories with own limits | ui | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Packagizer.kt Tags / Categories + tests — logic + JVM tests; not wired into the app yet |
| C-0300 | P2 | Move / rename follow-through | ui | NOT DONE | PARTIAL | rules/src/main/kotlin/com/powerfast/rules/Files.kt Renaming / Housekeeping + tests — logic + JVM tests; not wired into the app yet |
| C-0386 | P2 | Clear add-URL history | ui | NOT DONE | PARTIAL | links/src/main/kotlin/com/powerfast/links/Staging.kt AddHistory / StagedPackage — logic + JVM tests; not wired into the app yet |

## Rows of other owners (audited on main, not built by r3)

| ID | P | Feature | Owner | Status on main | Evidence |
|---|---|---|---|---|---|
| B-0290 | P2 | "Download this video" floating panel | :media team | NOT DONE | no implementation found on main |
| B-0291 | P2 | Capture from the start regardless of playback position | :media team | NOT DONE | no implementation found on main |
| B-0293 | P2 | Panel file-type list | :media team | NOT DONE | no implementation found on main |
| B-0294 | P2 | Minimum size for the video button | :media team | NOT DONE | no implementation found on main |
| B-0295 | P2 | Disable panel globally or per site | :media team | NOT DONE | no implementation found on main |
| B-0342 | P2 | Config files, aliases and presets | :media team | NOT DONE | no implementation found on main |
| B-0343 | P2 | Simulate / JSON metadata dump | :media team | NOT DONE | no implementation found on main |
| B-0344 | P2 | Custom progress template | :media team | NOT DONE | no implementation found on main |
| B-0345 | P2 | Compatibility options | :media team | NOT DONE | no implementation found on main |
| B-0359 | P2 | HLS fMP4 / CMAF segments | :media team | PARTIAL | streams-core hls/HlsPlaylists.kt (EXT-X-MAP, discontinuity), dash/DashMpd.kt (dynamic detected) |
| B-0360 | P2 | HLS discontinuities and ad-segment filtering | :media team | PARTIAL | streams-core hls/HlsPlaylists.kt (EXT-X-MAP, discontinuity), dash/DashMpd.kt (dynamic detected) |
| B-0362 | P2 | DASH live (dynamic MPD) | :media team | PARTIAL | streams-core hls/HlsPlaylists.kt (EXT-X-MAP, discontinuity), dash/DashMpd.kt (dynamic detected) |
| B-0363 | P2 | Smooth Streaming (ISM) | :media team | NOT DONE | no implementation found on main |
| B-0367 | P2 | MP4 instead of TS switch | :media team | NOT DONE | no implementation found on main |
| B-0369 | P2 | MPEG-TS container for live HLS | :media team | NOT DONE | no implementation found on main |
| B-0370 | P2 | Track selection filters | :media team | NOT DONE | no implementation found on main |
| B-0372 | P2 | Partial range of a stream | :media team | NOT DONE | no implementation found on main |
| B-0375 | P2 | Crop video | :media team | NOT DONE | no implementation found on main |
| B-0376 | P2 | Binary merge vs remux modes | :media team | NOT DONE | no implementation found on main |
| B-0378 | P2 | Skip or abort on unavailable fragments | :media team | NOT DONE | no implementation found on main |
| B-0380 | P2 | HTTP chunk size for throttled hosts | :media team | NOT DONE | no implementation found on main |
| B-0383 | P2 | Offline cache download with requirements | :media team | NOT DONE | no implementation found on main |
| B-0385 | P2 | HLS redundant-stream failover and interstitials | :media team | NOT DONE | no implementation found on main |
| B-0390 | P2 | Live stream stop-and-save | :media team | NOT DONE | no implementation found on main |
| B-0393 | P2 | Live edge, DVR window and catch-up | :media team | NOT DONE | no implementation found on main |
| B-0395 | P2 | Record while playing | :media team | NOT DONE | no implementation found on main |
| B-0398 | P2 | Username / password, 2FA and netrc | :media team | NOT DONE | no implementation found on main |
| B-0399 | P2 | OAuth login to sites | :media team | NOT DONE | no implementation found on main |
| B-0400 | P2 | Video password | :media team | NOT DONE | no implementation found on main |
| B-0408 | P2 | Parse / replace metadata by regex | :media team | NOT DONE | no implementation found on main |
| B-0411 | P2 | Remove chapters by regex | :media team | NOT DONE | no implementation found on main |
| B-0417 | P2 | Comments download | :media team | NOT DONE | no implementation found on main |
| B-0418 | P2 | Container fixups | :media team | NOT DONE | no implementation found on main |
| B-0425 | P2 | DRM detection and refusal | :media team | DONE | streams-core/drm/ProtectionClassifier.kt + browser DrmClassificationTest (refusal) |
| B-0426 | P2 | Panel for protected content with fallback attempt | :media team | NOT DONE | no implementation found on main |
| B-0528 | P2 | Converter device presets | :media team | NOT DONE | no implementation found on main |
| B-0529 | P2 | Hardware transcode and edit on export | :media team | NOT DONE | no implementation found on main |
| B-0530 | P2 | FFmpeg command templates | :media team | NOT DONE | no implementation found on main |
| B-0533 | P2 | Metadata refresh of an existing library | :media team | NOT DONE | no implementation found on main |
| B-0537 | P2 | Media-server naming presets | :media team | NOT DONE | no implementation found on main |
| S-0015 | P2 | Minimum media size threshold for sniffed video (XDM default 1024 KB) | :media team | NOT DONE | no implementation found on main |
| S-0101 | P2 | External helper-tool installer that checks SHA-256 against the publish | :media team | NOT DONE | no implementation found on main |
| X-0013 | P2 | In-app FFmpeg installer | :media team | NOT DONE | no implementation found on main |
| A-0151 | P2 | HTTP/1.1 pipelining | :protocols team | NOT DONE | no implementation found on main |
| A-0152 | P2 | HTTP/2 | :protocols team | PARTIAL | OkHttp negotiates HTTP/2 by ALPN (core/transport/OkHttpTransport.kt); no user control |
| A-0153 | P2 | HTTP/3 over QUIC | :protocols team | NOT DONE | no implementation found on main |
| A-0165 | P2 | FTP site browser / recursive folder download | :protocols team | NOT DONE | no implementation found on main |
| A-0166 | P1 | SFTP | :protocols team | NOT DONE | no implementation found on main |
| A-0167 | P1 | SSH host-key pinning | :protocols team | NOT DONE | no implementation found on main |
| A-0168 | P2 | SFTP authentication methods | :protocols team | NOT DONE | no implementation found on main |
| A-0169 | P2 | SCP | :protocols team | NOT DONE | no implementation found on main |
| A-0170 | P2 | WebDAV | :protocols team | NOT DONE | no implementation found on main |
| A-0171 | P1 | SMB / CIFS | :protocols team | NOT DONE | no implementation found on main |
| A-0178 | P1 | Metalink v3 and v4 files | :protocols team | NOT DONE | no implementation found on main |
| A-0179 | P1 | Auto-follow downloaded Metalink | :protocols team | NOT DONE | no implementation found on main |
| A-0180 | P1 | Metalink variant filters | :protocols team | NOT DONE | no implementation found on main |
| A-0181 | P1 | Metalink protocol preference | :protocols team | NOT DONE | no implementation found on main |
| A-0182 | P1 | Metalink base URI | :protocols team | NOT DONE | no implementation found on main |
| A-0183 | P1 | Metalink/HTTP (RFC 6249) | :protocols team | NOT DONE | no implementation found on main |
| A-0218 | P2 | Email attachments (IMAP/POP3) | :protocols team | NOT DONE | no implementation found on main |
| A-0219 | P2 | DLNA / UPnP media-server pull | :protocols team | NOT DONE | no implementation found on main |
| A-0221 | P2 | Embedded libcurl engine | :protocols team | NOT DONE | no implementation found on main |
| R-0017 | P2 | FTP extras: wildcard globbing, symlink handling, permission preservati | :protocols team | NOT DONE | no implementation found on main |
| R-0033 | P2 | Per-task HTTP version forcing with or without fallback | :protocols team | NOT DONE | no implementation found on main |
| R-0037 | P2 | Directory mirror between a server and local storage with segmented per | :protocols team | NOT DONE | no implementation found on main |
| S-0081 | P2 | Mail protocols (IMAP/S, POP3/S, SMTP/S) as download sources | :protocols team | NOT DONE | no implementation found on main |
| S-0082 | P2 | Directory protocol (LDAP/S) queries as download source | :protocols team | NOT DONE | no implementation found on main |
| S-0083 | P2 | MQTT/S topic retrieval | :protocols team | NOT DONE | no implementation found on main |
| S-0084 | P2 | RTSP stream retrieval through libcurl | :protocols team | NOT DONE | no implementation found on main |
| S-0085 | P2 | TFTP download | :protocols team | NOT DONE | no implementation found on main |
| S-0086 | P2 | WebSocket (WS/WSS) transfer | :protocols team | NOT DONE | no implementation found on main |
| S-0087 | P2 | Legacy text protocols (DICT, GOPHER/S, TELNET) | :protocols team | NOT DONE | no implementation found on main |
| S-0088 | P2 | FILE: URL handling | :protocols team | NOT DONE | no implementation found on main |
| S-0091 | P1 | Metalink PGP signature verification | :protocols team | NOT DONE | no implementation found on main |
| S-0092 | P1 | Metalink P2P links (torrent, ed2k, magnet) beside mirrors | :protocols team | NOT DONE | no implementation found on main |
| N-107 | P3 | Delta updates for the app itself | :updater team | NOT DONE | no implementation found on main |
| S-0031 | P2 | Release ships a dependency inventory, licence texts and SPDX SBOM | :updater team | NOT DONE | no implementation found on main |
| A-0005 | P2 | Connection reuse without reconnect | Team R2a (engine/network) | PARTIAL | OkHttp connection pool in core/transport/OkHttpTransport.kt |
| A-0020 | P2 | Acceleration modes (normal to extreme) | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0022 | P2 | Work stealing / slow-worker handling | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0023 | P2 | Dynamic connection spawn | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0024 | P2 | Automatic reset of hanging connections | Team R2a (engine/network) | PARTIAL | core/engine/SpeedFloorWatchdog.kt + OT4 read-timeout watchdog |
| A-0029 | P2 | Connection type / line speed setting | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0038 | P2 | Pre-download while the dialog is open (toggle) | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0055 | P2 | Ignore file modification time on resume | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0063 | P2 | CDN URL caching for resume | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0070 | P2 | Per-error-class retry wait times | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0084 | P2 | Event-poll method and open-file limit | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0103 | P2 | Mixed HTTP/FTP + BitTorrent for one file | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0107 | P2 | Mirror detection by name and size | Team R2a (engine/network) | PARTIAL | downloads/engine/Sources.kt mirrors + failover; no detection by name/size |
| A-0109 | P2 | Mirror fail-over across workers | Team R2a (engine/network) | PARTIAL | downloads/engine/Sources.kt mirrors + failover; no detection by name/size |
| A-0116 | P2 | Limiter applied per download (not aggregate) | Team R2a (engine/network) | DONE | model AddRequest.speedLimitBytesPerSecond; ADR-017 per-task limiter in SegmentedDownloader |
| A-0117 | P2 | Limiter "always turn on at start" | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0119 | P2 | Pause mode as trickle throttle | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0122 | P2 | Automatic slow-down when other apps use the network | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0124 | P2 | Token-bucket limiter | Team R2a (engine/network) | DONE | core/engine/RateLimiter.kt (token bucket) + core tests |
| A-0125 | P2 | Random rate range per file | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0145 | P2 | Automatic refresh of expired links | Team R2a (engine/network) | PARTIAL | DownloadsApi.refreshLink (manual, verified); no automatic refresh |
| A-0147 | P2 | One-time-link site rules | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0239 | P2 | SOCKS4 / SOCKS4a proxy | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0250 | P2 | Cloud acceleration / compression proxy | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0265 | P2 | Certificate pinning | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0291 | P2 | Site login with 2FA | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0453 | P2 | External IP check | Team R2a (engine/network) | NOT DONE | none |
| A-0523 | P2 | Main (one-time) download queue | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0524 | P2 | Synchronization queue | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0526 | P2 | Queues by category | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0529 | P2 | Move items between queues | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0531 | P2 | Packages / groups as queue units | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0533 | P2 | Per-queue speed limit | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| A-0535 | P2 | Retry limit per file in a queue | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| A-0538 | P2 | Queue auto-advance | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0539 | P2 | Start queues on app launch | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0542 | P2 | One-file-per-site queue recipe | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0548 | P2 | Stop mark / stop after current download | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| A-0549 | P2 | Exclude from queue | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| A-0550 | P2 | Start options per item | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| B-0629 | P2 | Device-idle requirement | Team R2a (engine/network) | NOT DONE | none |
| R-0010 | P2 | Separate DNS, connect and read timeouts | Team R2a (engine/network) | PARTIAL | connect/read timeouts in OkHttpTransport.kt; not user-set separately |
| R-0011 | P2 | Start download at an arbitrary byte offset | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0014 | P2 | HSTS cache that upgrades http:// to https:// | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0016 | P2 | Redirect-chain limit, chain record and credential policy across hosts | Team R2a (engine/network) | PARTIAL | core/engine/Probe.kt follows redirects; no chain record/credential policy |
| R-0019 | P2 | Request compressed responses and decompress on the fly | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0022 | P2 | Arbitrary byte-range fetch forms | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0023 | P2 | Transient-error set with exponential back-off, Retry-After and total r | Team R2a (engine/network) | PARTIAL | core/engine/RetryPolicy.kt: exponential back-off, jitter, Retry-After, budget; no user-set error classes |
| R-0024 | P2 | Request-start rate limit (transfers per time unit) | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| R-0026 | P2 | Parallel transfers with a cap and multiplexing preference | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0027 | P2 | Alt-Svc cache for alternative endpoints (HTTP/3 discovery) | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0028 | P2 | ETag save / compare and time conditions for re-download only when chan | Team R2a (engine/network) | PARTIAL | ETag/If-Range used for resume (core/engine/VerifiedResume.kt); no timestamping mode |
| R-0031 | P2 | Proxy chaining (SOCKS pre-proxy), bypass list and proxy scheme set | Team R2a (engine/network) | PARTIAL | SOCKS5/HTTP proxy, fail-closed, bypass test OT3; no chaining |
| R-0032 | P2 | Host-to-address pinning and connect-to overrides (edge / CDN node sele | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0039 | P2 | Reconnect back-off with base, multiplier and maximum | Team R2a (engine/network) | PARTIAL | core/engine/RetryPolicy.kt: exponential back-off, jitter, Retry-After, budget; no user-set error classes |
| R-0040 | P2 | Per-site sequential command queue with at / repeat scheduling | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0043 | P2 | Idle-bandwidth mode that yields to interactive traffic | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| R-0047 | P2 | Separate limits for checkers (metadata probes) and transfers | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| S-0017 | P2 | Proxy password kept in memory only, never written to disk | Team R2a (engine/network) | PARTIAL | downloads/SecretBox.kt encrypts stored proxy specs (stored, not memory-only) |
| S-0018 | P2 | Retry only the failed items of a finished batch | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| S-0032 | P2 | Queue option to download the bottom of the list first (reverse order) | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| S-0036 | P2 | Fixed wait time between queue items | Team R2a (engine/network) | NOT DONE | single FIFO queue (core/engine/QueueSelector.kt) |
| S-0039 | P2 | Offline mode, including start in offline mode | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| S-0047 | P2 | File-access retries | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| S-0080 | P2 | Captive-portal network state from the platform (hold downloads until l | Team R2a (engine/network) | DONE | core/engine/Rules.kt PortalWait + downloads/net/NetworkMonitor.kt (validated capability) |
| S-0103 | P2 | Reserve a share of the connection for other apps (limit computed from  | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| S-0105 | P2 | Network diagnostics: NAT-type detection by STUN and incoming-port reac | Team R2a (engine/network) | NOT DONE | none |
| TDM-0024 | P2 | Keep Wifi On during Sleep (system shortcut) | Team R2a (engine/network) | NOT DONE | no implementation found on main |
| B-0036 | P2 | Global hotkey to add URL from clipboard | Team R2b (browser/UI) | NOT DONE | none (hardware-keyboard shortcut) |
| B-0045 | P2 | Force / prevent capture keys | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0046 | P2 | Context menu "Download with ..." | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0050 | P2 | Floating panel for selected links | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0054 | P2 | Local listener port for extension hand-off | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0060 | P2 | Drag and drop links onto the main window | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0230 | P2 | uBO-syntax scriptlets, redirect resources and user rules | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0233 | P2 | Real browser-extension support | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0447 | P2 | JavaScript processing while crawling | Team R2b (browser/UI) | NOT DONE | needs the WebView engine; not in a pure-JVM crawler |
| B-0473 | P2 | Annotate before saving | Team R2b (browser/UI) | NOT DONE | none |
| B-0479 | P2 | Full-page screenshot | Team R2b (browser/UI) | NOT DONE | none |
| B-0585 | P2 | Cast to Chromecast-class devices | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| B-0586 | P2 | DLNA / UPnP send and media server | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0007 | P2 | Recycled (trash) status view | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0008 | P2 | Category tree with status folders | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0016 | P2 | Main list columns | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0017 | P2 | Column customisation | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0030 | P2 | Click column header to sort | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0031 | P2 | Fast sorting of very large lists | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0037 | P2 | Filter by file extension | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0038 | P2 | Combined custom filters | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0039 | P2 | Saved views and permanent filters | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0042 | P2 | Persistent search bar with find-next | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0043 | P2 | Regex search | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0057 | P2 | Batch change folder | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0065 | P2 | Configurable double-click action | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0074 | P2 | Main toolbar button set | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0075 | P2 | Toolbar customisation | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0079 | P2 | Customisable dashboard | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0080 | P2 | Summary pane / side panel | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0089 | P2 | Drag finished files out of the app | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0108 | P2 | Start transfer while dialog is open | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0113 | P2 | Per-connection segment chart | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0115 | P2 | Per-task speed chart | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0116 | P2 | Per-download progress window | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0117 | P2 | Progress window tab chooser | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0118 | P2 | Progress window start view | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0169 | P2 | LED indicator and LED colour | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0178 | P2 | Floating drop target / basket | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0179 | P2 | Floating task monitor | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0182 | P2 | Download-complete dialog | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0186 | P2 | Silent mode (no dialogs) | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0188 | P2 | In-app notification centre | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0190 | P2 | Silent / gaming mode | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0217 | P2 | Skins | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0218 | P2 | Desktop style and icon set | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0226 | P2 | High-DPI rendering | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0228 | P2 | Show / hide interface parts | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0230 | P2 | Splash screen toggle | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0233 | P2 | Per-app language via system settings | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0243 | P2 | Foldable posture support | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0263 | P2 | Create category from the add dialog | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0276 | P2 | Zero-permission default save | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0324 | P2 | Launch countdown before auto-start | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0402 | P2 | Private Space warning | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0431 | P2 | Debug and dry-run start flags | Team R2b (browser/UI) | NOT DONE | diagnostic report exists (downloads/ops/Reports.kt) |
| C-0465 | P2 | Wear OS companion | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| C-0469 | P2 | Keyboard shortcuts | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0103 | P2 | Download-button detection inside pages | Team R2b (browser/UI) | NOT DONE | none |
| R-0111 | P2 | Samsung DeX readiness: resizable windows, runtime configuration change | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0112 | P2 | Keep the download process alive across the phone / DeX switch | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0113 | P2 | External monitor / connected-display support with display-change robus | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0114 | P2 | Multi-instance windows and launching a window on a chosen display | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0115 | P2 | Full keyboard operation: shortcuts, shortcut helper, Tab / arrow focus | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0116 | P2 | Mouse and trackpad support: right-click context menus, hover feedback, | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0117 | P2 | Cross-app drag and drop of links and files on Android | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| R-0118 | P2 | Large-screen quality tiers as acceptance targets with a reference devi | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| S-0027 | P2 | Show engine config, session and log file locations in settings | Team R2b (browser/UI) | NOT DONE | diagnostic report exists (downloads/ops/Reports.kt) |
| S-0028 | P2 | Manual interface recovery without stopping downloads | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| S-0035 | P2 | Notification sound volume setting | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| S-0037 | P2 | User-remappable keyboard shortcuts with key capture | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| S-0076 | P2 | F-Droid-compatible repository client | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| X-0001 | P2 | Create destination folder at download start | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| X-0007 | P2 | Help filtered by tag or keyword | Team R2b (browser/UI) | NOT DONE | no implementation found on main |
| X-0010 | P2 | Log marker addon | Team R2b (browser/UI) | NOT DONE | diagnostic report exists (downloads/ops/Reports.kt) |
| A-0209 | P2 | Amazon S3 and S3-compatible stores | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0210 | P2 | Azure Blob Storage | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0211 | P2 | Google Cloud Storage | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0212 | P2 | rclone as universal backend | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0213 | P2 | Git clone / fetch | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0214 | P2 | Git LFS | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0215 | P2 | OCI / Docker registry pulls | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0216 | P2 | Package registries | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0456 | P2 | Captcha dialogs | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0457 | P2 | Browser-based captcha solver | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0459 | P2 | Remote captcha solving / relay | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| A-0460 | P2 | Captcha quality rules and skip logic | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0484 | P2 | Ugoira conversion | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0485 | P2 | Version compare of saved files | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0486 | P2 | Social-media profile saver | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0487 | P2 | Incremental profile sync | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0718 | P2 | Browser / WebView captcha solver | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0722 | P2 | Silent mode for captcha dialogs | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0723 | P2 | Interactive captcha handlers | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| B-0724 | P1 | Pause media capture during site checks | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| R-0018 | P2 | Adjust extension from the declared content type | Team R4 (plug-ins, cloud, extractors) | PARTIAL | core/util/FileNames.withExtension from MIME |
| R-0082 | P2 | Magic-byte rule engine (offset / type / test, nested and indirect rule | Team R4 (plug-ins, cloud, extractors) | PARTIAL | discovery/detect/SignatureMatcher.kt (offset rules; no nested/indirect rules) |
| R-0084 | P2 | Container-aware detection (look inside ZIP and OLE2 containers) | Team R4 (plug-ins, cloud, extractors) | PARTIAL | discovery/detect/ZipInspector.kt (ZIP containers); OLE2 by signature only |
| R-0085 | P2 | User-defined file types (custom signature and glob definitions) | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| R-0086 | P2 | Browser-grade MIME sniffing on the first 1445 bytes | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
| R-0088 | P2 | Font file signatures (TTF, OTF, TTC, WOFF, WOFF2, EOT) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0089 | P2 | Archive signatures (GZIP, ZIP, RAR 4.x) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0090 | P2 | Container sniffing algorithms for MP4, WebM and MP3 plus image / audio | Team R4 (plug-ins, cloud, extractors) | PARTIAL | discovery/detect/StructuralDetectors.kt |
| R-0091 | P2 | HDF5 signature at offsets 0, 512, 1024, 2048 ... | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0092 | P2 | Parquet detection and remote footer peek by Range request | Team R4 (plug-ins, cloud, extractors) | PARTIAL | parquet in registry; tail evidence in downloads/engine/Discovery.kt |
| R-0093 | P2 | NetCDF classic and other scientific containers (FITS, MAT, NPY) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0094 | P2 | 3D model formats (GLB / glTF, STL, OBJ, FBX, PLY, 3MF) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0095 | P2 | Database files (SQLite and others) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0096 | P2 | E-book containers (EPUB, MOBI / AZW, FB2, DjVu, CBZ) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0097 | P2 | Office and document families (OOXML, ODF, OLE2, PDF, RTF) | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0098 | P2 | Executable and package types (ELF, PE, Mach-O, DEX, APK / AAB / XAPK,  | Team R4 (plug-ins, cloud, extractors) | DONE | discovery registry signatures.csv/formats.csv + SignatureCoverageTest |
| R-0099 | P2 | Text, source-code and subtitle identification (BOM, charset, shebang,  | Team R4 (plug-ins, cloud, extractors) | DONE | discovery/detect/TextSniffer.kt + TextSniffTest |
| R-0100 | P2 | Specialised technical formats (disk images, firmware, GIS, CAD) throug | Team R4 (plug-ins, cloud, extractors) | PARTIAL | some disk-image/firmware signatures in signatures.csv |
| R-0102 | P2 | Identification from embedded metadata (EXIF, ID3, PDF info, container  | Team R4 (plug-ins, cloud, extractors) | NOT DONE | no implementation found on main |
