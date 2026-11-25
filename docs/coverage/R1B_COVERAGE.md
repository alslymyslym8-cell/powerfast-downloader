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
