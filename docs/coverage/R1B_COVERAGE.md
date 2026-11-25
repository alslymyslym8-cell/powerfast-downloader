# R1b coverage audit (team r1b, Directive §25)

Scope: the 100 rows of `r1a/R1b_scope_all.csv` (torrent A4, built-in browser B2, media/stream B3, HLS/DASH A2, overlays C2).
All 100 rows are IN SCOPE; none is held or excluded. Row-by-row evidence: `R1B_COVERAGE.csv`.

Status words follow D-107: DONE here means "code complete with JVM tests where the logic is pure". Nothing is
called «Fully Supported» without an emulator or device test; these rows are «Partially Supported» until then.

## Counts on main (before this branch)

| Status | Rows |
|---|---|
| DONE | 85 |
| PARTIAL | 13 |
| NOT DONE | 2 |
| Held / excluded | 0 |

## Gaps found on main

| Row | Gap |
|---|---|
| A-0387 | No Torrents / Seeding filters in the torrent list (NOT DONE) |
| A-0391 | No site profiles for torrents (NOT DONE) |
| A-0389 | No quick torrent options menu |
| ADM-0226 | Incoming-connections switch works, but the listening port / listen error is never shown |
| A-0293 | An http(s) link to a .torrent opens the HTTP add sheet, not the torrent dialog |
| A-0347 | Sequential download has no first/last-piece priority (play while downloading) |
| A-0292 | Torrents publish through their own publisher; records live in files, not Room; the foreground notification does not count torrents |
| A-0156, A-0157 | Finished stream jobs are lost after a restart; an expired signed link ends the job |
| B-0197 | A manifest handed over by the browser is recognised by URL ending only, not by MIME type |
| B-0198 | The browser process can only probe and add (no list / pause) |
| B-0224 | Ad lists update only while the browser is open |
| B-0223 | No cosmetic (element-hiding) filters (ADR-018 option A: hosts lists only) |
| B-0271 | Tabs-only left menu is there; tab selection mode is not |
| C-0176 | The floating window lists HTTP downloads only |

Also outside the rows: module strings default to English while the app defaults to Arabic; `browser/schemas`
is not committed, so the CI Room check does not cover browser.db.

## Counts on branch team-r1b-complete (after)

| Status | Rows |
|---|---|
| DONE | 98 |
| PARTIAL | 2 |
| NOT DONE | 0 |
| Held / excluded | 0 |

## What closed each gap

| Row | Built | Where |
|---|---|---|
| A-0387 | Filter chips All / Downloading / Seeding / Completed / Paused / Errors with counts | `torrent/.../logic/TorrentFilters_r1b.kt`, `torrent/.../ui/TorrentR1bUi.kt`, `app/.../ui/torrent/TorrentScreens.kt` |
| A-0389 | Quick-options sheet on the Torrents tab (pause/resume all, engine, seeding, sequential, Wi-Fi only, incoming, limits). The app has a bottom bar, not a left drawer, so the sheet stands in for ADM's left menu | `torrent/.../ui/TorrentR1bUi.kt` |
| A-0391 | Site profiles by tracker host (limits, seeding, sequential) applied at add time; the user's own choice wins | `torrent/.../logic/SiteProfiles_r1b.kt`, engine `addWithProfile` |
| ADM-0226 | Listening port or listen error in `EngineStatus` and in Settings > Torrent | engine `LISTEN_SUCCEEDED` / `LISTEN_FAILED`, `ListeningStatusRow` |
| A-0293 | http(s) links to a .torrent are fetched through the shared transport (proxy fail-closed) and open the torrent dialog; two intent filters | `torrent/.../logic/TorrentLinks_r1b.kt`, `app/.../integration/TorrentUrl_r1b.kt` |
| A-0347 | First and last 2 MiB of each wanted file get top piece priority when sequential is on | `torrent/.../logic/EdgePieces_r1b.kt`, engine `applyEdgePieces` |
| A-0292 | Publishing through the downloads module (`TreePublish`, folder trees kept, copy not move); records in Room `torrent.db` with one-time import of the old files; foreground notification counts torrents | `downloads/.../storage/TreePublish_r1b.kt`, `torrent/.../data/TorrentDb.kt`, `HostedWork.activeCount` |
| A-0156, A-0157 | Finished jobs kept across restarts; an expired link refreshes the playlist (at most 3 tries without progress) and resumes from the journal | `streams-core/.../job/StreamRefreshRules.kt`, `app/.../integration/StreamHistory_r1b.kt`, `StreamsEngine.restart` |
| B-0197 | Manifest recognised by MIME type on handover | `browser/.../logic/BridgeRules_r1b.kt` (`MimeAwareDownloads`) |
| B-0198 | Browser process can list, pause, resume, retry, cancel, pause all, resume all | `app/.../integration/BrowserBridge.kt`, `BrowserBridge_r1b.kt` |
| B-0224 | Daily JobScheduler job in process `:browser`; does nothing when the proxy setting cannot be read | `browser/.../adblock/AdListUpdateJob_r1b.kt` |
| C-0176 | Floating window lists downloading torrents and running stream jobs | `browser/.../logic/OverlayExtras_r1b.kt`, `app/.../integration/OverlayTransfers_r1b.kt` |

Also done outside the rows: module strings default to Arabic (`values/` = Arabic, `values-en/` = English);
`browser/schemas` and `torrent/schemas` are committed and checked by CI.

## Still PARTIAL

| Row | What is missing | Why |
|---|---|---|
| B-0223 | Cosmetic (element-hiding) filters | ADR-018 chose option A (hosts lists) for R1b; hosts and network blocking are done |
| B-0271 | Selection mode (multi-select of tabs) | Tabs-only left menu is done; multi-select was not built in this pass |

## Not built, with reason

- Subtitles inside the MP4 file: Media3's muxer writes no text tracks, so subtitles stay side files (.vtt/.srt).
- Live streams stay refused (B-0389 is R2). The reason is shown on the job row; a master playlist cannot tell
  live from VOD before its media playlist is read, so the refusal comes when the job starts, not in the picker.
- Reader mode has no row in the R1b scope.
