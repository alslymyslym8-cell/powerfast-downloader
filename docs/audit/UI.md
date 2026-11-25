# Audit — user interface (area tag UI, D-114)

Branch `audit-ui`. Scope: `app/.../ui/**`, UI of `:torrent`, `:streams`, `:browser`, `:updater`, all string resources.
Status words: **fixed** = changed in this branch, compiled by nobody yet (CI not run, billing block) and not device-tested;
**open** = reported only.

Strings script: `tools/check_strings.py` (also a CI step). Before: 0 missing/duplicate keys, 0 format mismatches,
0 unescaped apostrophes, but 4 modules had English as default `values/` (see UI-13). After: 0 errors, every module has
`values/` (Arabic), `values-ar/`, `values-en/`. A call-site check (args passed vs. placeholders) found no real mismatch.

| # | Sev | Where | Finding | Fix | Status |
|---|---|---|---|---|---|
| UI-1 | P1 | torrent/ui/TorrentDetailsScreen.kt `Actions` | "Remove with files" deleted the downloaded data on one tap, with no confirmation. "Remove" didn't ask either. | Confirm dialog for both (new strings `pft_remove_confirm`, `pft_remove_data_confirm`). | fixed |
| UI-2 | P0 | torrent/ui/TorrentAddDialog.kt Start button | `api.add` caught only `TorrentException`. An IOException or SecurityException (content-URI permission gone, unreadable file) or a libtorrent load error went into `rememberCoroutineScope` uncaught, which crashes the app. | Catch `Exception` (rethrow cancellation) and show the ENGINE error. | fixed |
| UI-3 | P1 | ui/add/AddViewModel.submit | The duplicate dialog always appeared, and the choice was sent without `onDuplicate`, so the engine applied the setting again. With OVERWRITE, "New name" or "Add anyway" **deleted the old entry and its file**. With SKIP, "Add anyway" failed. | A forced submit sends `onDuplicate = ASK`. The URL-duplicate dialog is shown only when the setting is ASK. | fixed |
| UI-4 | P2 | ui/AppRoot.kt | Only the downloads list and the details screen had a `SnackbarHost`. "Torrent added" (shown right after switching to Torrents) was never displayed. `showSnackbar` waits for a host, so it blocked every completion snackbar until the user went back to Downloads. | Fallback `SnackbarHost` for the other screens. | fixed |
| UI-5 | P2 | ui/AppRoot.kt | The torrent add dialog and the stream quality picker were plain `remember` state, so a rotation closed them and lost the magnet link. | Moved into the activity-scoped `AddViewModel` (memory only, so headers are still never saved). | fixed |
| UI-6 | P2 | torrent/ui/TorrentSettingsSection.kt `NumberField` | `remember(value)` reset the text after each commit: typing `1.5` in the seed ratio gave `1.05`, and `1..` cleared the field. | Keep the typed text. Resync only when the stored number differs. | fixed |
| UI-7 | P2 | ui/list/DownloadsScreen.kt `SummaryHeader` | The total-speed line was a polite live region that changes every second, so TalkBack talked over everything. | Live region removed. | fixed |
| UI-8 | P2 | torrent/ui/TorrentDetailsScreen.kt Peers | `key = address`: two entries with the same address crash LazyColumn (duplicate key). | No key. | fixed |
| UI-9 | P3 | streams/ui/QualityPickerSheet.kt | `manifest.variants.first()` crashes on an empty list (the resolver guards against this today; the UI didn't). | Shown as MALFORMED. | fixed |
| UI-10 | P3 | ui/add/AddSheet.kt connections slider | `toInt()` on the slider float can land one step low. | `roundToInt()`. | fixed |
| UI-11 | P3 | browser/ui/Screens.kt, BrowserApp.kt | `c.db.x().all().collectAsState()` built a new Room flow on each recomposition, so the bookmarks, history (2000 rows) and adblock lists were re-queried every time. | Wrapped in `remember`. | fixed |
| UI-12 | P3 | torrent/ui/Format.kt | Locale digits (Arabic-Indic, "٫") next to the app's Western digits in the same row. `percent(NaN)` showed "NaN", and a negative duration showed "-1:-1". | `Locale.US`, guards. | fixed |
| UI-13 | P3 | res of :browser :downloads :streams :torrent | Default `values/` was English while :app's is Arabic. On a device in a third language (e.g. French), screens mixed Arabic and English. | `values/` = Arabic, English moved to new `values-en/`. | fixed |
| UI-14 | P3 | torrent Choice rows, file rows | Touch targets were under 48 dp. | `heightIn(min = 48.dp)`. | fixed |
| UI-15 | P3 | torrent/updater/browser strings with `%d` (`pft_files_count`, `pft_peers_connected`, `pft_pieces_summary`, `upd_progress`, 23 in browser) | Android formats `%d` with the locale, so these show Arabic-Indic digits while the rest of the app shows Western ones. | Pass pre-formatted strings (`%s`) as :app does. | open |
| UI-16 | P3 | ui/torrent/TorrentScreens.kt `TorrentSettingsRoute` | The watch-folder callback lives in `remember`, so a rotation while the folder picker is open drops the chosen folder. | Hold the pending pick in a ViewModel/saveable flag and apply it in the result callback. | open |
| UI-17 | P3 | ui/common/Format.kt | `Fmt.sizeUnits` and `speedInBits` are plain `@Volatile` vars, not Compose state. Screens other than the list update only on their next recomposition. | Read from `ListPrefsStore.prefs`. | open |
| UI-18 | P3 | ui/AppRoot.kt two-pane | With details open at 840 dp or wider, switching to Torrents or More keeps the download details on the right. | Clear Details when the tab changes. | open |
| UI-19 | P3 | fake/FakeDownloadsApi.kt | The demo API and `isDemo` banner are still compiled into the APK. They are never used: `AppGraph.api = Downloads.api(this)`, so the banner can't appear. | Move to a debug source set. | open |
| UI-20 | P3 | browser/ui/BrowserApp.kt | The browser uses its own system light/dark theme and ignores the app's theme setting. | Pass the theme across (`BrowserDeps`). | open |
| UI-21 | P3 | ui/torrent/TorrentScreens.kt magnet dialog | Save is enabled for a blank field and then does nothing. | Validate blank as invalid. | open |
| UI-22 | P3 | ui/streams/StreamsUi.kt `StreamPickerHost` | Download can be tapped twice before the sheet closes, which starts two jobs. | `busy` flag. | open |

Checked and fine: navigation back stack (saveable, Route encode/decode, BackHandlers); every Settings field is read by the
`:downloads` engine; every dialog has a dismiss path; no `!!` on nullable UI state except a smart-cast-safe one in
TorrentAddDialog; format arguments match at all call sites; progress bars and segment maps mirror in RTL; row
semantics (merged description, custom actions); notification rationale.
