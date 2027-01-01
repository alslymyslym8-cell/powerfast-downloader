# Integration R1 — release 1.0 preparation (branch `integrate-r1`)

Base: `main` f14c384 (R1a increments 1–3 with team A and team B, R1b first pass, discovery, updater, protocols-core).
Version: `versionName = "0.9.0-rc1"` (app/build.gradle.kts; versionCode still from `PF_VERSION_CODE`).

**Status: not compiled.** GitHub Actions is blocked by billing (D-115) and Gradle cannot run offline here. Every
resolution below was made by reading both sides. The first CI run after the block is the authority; the list of
first-compile risks is in §4. Nothing here was run on a device or an emulator (D-107: at most Partially Supported).

Checks run locally after all merges:
- `python3 tools/check_strings.py`: 0 errors (every module: values/ = Arabic, values-ar/, values-en/ = English; no key twice in one locale).
- No conflict markers (`<<<<<<<`, `=======`, `>>>>>>>`) in the tree.
- Every `res/**/*.xml` and the merged `AndroidManifest.xml` parse; every workflow YAML parses.
- `when` over FailureKind (UNSUPPORTED_RESOURCE, PROTECTED), WaitReason and RefusalReason (NETWORK): all are exhaustive
  or have `else` (script scan over all modules; hits were name collisions only).
- No reference to deleted files (`StreamHistory_r1b` is gone; nothing imports it; `r1ac_network_security.xml` removed and unreferenced).

## 1. Merges, in order

| # | Branch (commit) | Merge commit | Textual conflicts |
|---|---|---|---|
| 1 | team-r1b-complete (f924f55) | 2b15950 | ci.yml, AndroidManifest.xml, DEPENDENCIES.md |
| 2 | r1a-team-c (1fdd5b9) | d6ed7d7 | AndroidManifest.xml, AppRoot.kt, Format.kt, DEPENDENCIES.md, DownloadsRuntime.kt, TaskRunner.kt, Publisher.kt |
| 3 | audit-android (dc28276) | d7c89fd | ci.yml, AndroidManifest.xml |
| 4 | audit-modules (da6b262) | 14a0cdc | AndroidManifest.xml, TorrentWork.kt |
| 5 | audit-ui (38795b1) | 1f4d898 | AppRoot.kt, torrent values/ and values-en/ strings.xml |
| 6 | audit-security (f2bd9c6) | 3def9b2 | data_extraction_rules.xml (add/add) |
| 7 | bug-discovery (4f73c1d) | b93e24b | none |
| 8 | bug-browser (03cc2d7, not 0c14ba3) | 4a461c3 | ci.yml, AndroidManifest.xml, DEPENDENCIES.md |
| 9 | audit-engine (bfe7121) | efa2c9b | OkHttpTransport.kt, DownloadsApiImpl.kt, TaskRunner.kt, Publisher.kt |
| 10 | bug-streams (8f1c879) | 764a288 | MainActivity.kt, BrowserBridge.kt, AddViewModel.kt, BrowserController.kt, StreamsEngine.kt, StreamMergeService.kt |
| – | follow-ups | | strings layout of bug-streams, D-116 UI removal, first-run dialog order, version, D-118 |
| 11 | audit-static (f86d18e) | 0b81b58 | StreamMergeService.kt |
| 12 | feat-media (ffbadaf) | b8e3768 | ci.yml, DEPENDENCIES.md, libs.versions.toml, settings.gradle.kts |
| 13 | e2e-media (c2f26df) | f46de7d | none |

## 2. Conflicts and how each was resolved

### 1 · team-r1b-complete
- **ci.yml**: main's `:protocols-core` job and team r1b's "R1b Room schema history" step both kept (the step at the end of the build job, then the protocols job).
- **AndroidManifest.xml**: git put r1b's two http(s) `.torrent` VIEW filters (A-0293) inside team B's R1abActivity. They were moved back into MainActivity, before its shortcuts meta-data, where team r1b had them.
- **DEPENDENCIES.md**: both notes kept.

### 2 · r1a-team-c
- **Network security config**: Team C's `res/xml/r1ac_network_security.xml` had the same content as main's `network_security_config.xml` (D-113). Kept ONE file (main's) and ONE `android:networkSecurityConfig` attribute (the merged manifest had two, which is invalid XML). Team C's coverage row C-0404 now points at the kept file.
- **Duplicate intent filters**: team B (R1abActivity) and Team C (MainActivity) both declared `SEND_MULTIPLE text/*` and `com.powerfast.downloader.action.ADD`; two activities of the same app would produce a chooser. Kept one of each, on MainActivity. Team B's link-list file filter (VIEW content/file text/plain, text/csv; A-0208) also moved to MainActivity. `MainActivity.handle` forwards `SEND_MULTIPLE` to team B's batch screen (links and shared files, sort, de-duplicate, confirm). `R1ab.intercept` already forwards rich VIEW/ADD payloads there. Team C's `R1acIntents` still handles ADD with its extras (url, name, folder, headers, links, ADM list) first.
- **R1abActivity is no longer exported** (this is also audit finding S-13). Its only filter is `action.BATCH`, kept for the app's own static shortcut. Everything external reaches it through MainActivity with an explicit intent.
- **Widget, configuration activity, two tiles**: added. Team B's CaptureTile is also kept, so there are three tiles; the lead may drop one.
- **AppRoot**: team A (main) already had a two-pane layout (PaneLogic ≥ 840 dp), and Team C wrapped Details in `R1acTwoPane`. Keeping both would show the list twice, so only ONE tablet layout is kept: team A's panes hold Team C's `R1acAdaptiveHome` (bottom bar on phones, permanent side menu C-0246, "Show in menu"). The More tab is Team C's `R1acMoreHost`, which contains the old SettingsScreen. On phones, Details is still shown full screen without the bar.
- **Format.kt digits**: team B (`Fmt.arabicDigits`, N-084) and Team C (`R1acLive.numerals`, C-0238) each have a digit setting. There is now one conversion: Team C's style wins when it is not Western, otherwise team B's switch applies. `bytes()` was converting twice and now converts once. Both settings screens still exist (see §5).
- **Publisher.publish(src, name, mime, policy, sub, taskId, keepSource)**: a team B sub-folder (B-0069 per-download folder / B-0551 type folders) wins; if there is none, Team C's `StorageRouter` (FR-242…244: other default folder, per-task folder, category, SD card) can route the file.
- **DownloadsRuntime.tickNotifications**: Team C's `R1acRuntimeHooks.tick` and stats line, plus r1b's hosted-work counts and speed.
- **Old channels `pf_downloads` / `pf_finished`**: Team C's Notifier deletes them on first run. Nothing else posts to them: only the Notifier creates download channels, and the streams merge service, updater and spikes use their own ids. The ENGINE-14 fallback notification uses `Notifier.CH_PROGRESS` (now `pf_progress`).

### 3 · audit-android
- **Manifest**: the audit split the `.torrent` VIEW+SEND filter into a VIEW filter (content/file) and a SEND filter with only the type (ANDROID-1). git placed the change inside R1abActivity, so it was applied to MainActivity's existing filter instead. `dataExtractionRules` attribute added.
- **ci.yml**: release build + merged-manifest lint step kept at the end of the build job.

### 4 · audit-modules
- **Manifest**: its `.torrent` SEND split is the same fix as audit-android's (MODULES-07); one filter kept.
- **TorrentWork**: `PROXY_WAIT_MS` (audit) and `COUNTED` (r1b) both kept in the companion.
- **Extra**: `WebViewEngine.setProxy` now refuses the `unreadable://` ProxySecret marker explicitly (stays blocked). Without this it depended on ProxyConfig rejecting the scheme.

### 5 · audit-ui
- **AppRoot**: the torrent dialog and stream picker state now live in `AddViewModel` (UI-5), including the result of team r1b's `AddRoute.TorrentLink` fetch. The fallback SnackbarHost (UI-4) is kept.
- **Default language**: team-r1b-complete and audit-ui both flipped :torrent to Arabic in values/. Kept once; audit-ui's two new keys (`pft_remove_confirm`, `pft_remove_data_confirm`) were added to values/ and values-en/. Team C's `:downloads` `strings_r1ac.xml` was still English in values/, and bug-streams' `strings_streams_fix.xml` was the same. Both were flipped (values/ = Arabic, values-en/ = English).

### 6 · audit-security
- **data_extraction_rules.xml**: audit-android and audit-security both added it, with the same five excluded domains (root, file, database, sharedpref, external) in both sections. Kept one file and one manifest attribute.
- **S-13** fixed (R1abActivity not exported, see merge 2).
- **S-18** fixed: protocols-core `OkHttpPort` (WebDAV) installs the redirect guard.

### 7 · bug-discovery
- No textual conflict. Open point wired: when the bytes identify a `.torrent` (registry format id `torrent`), a link reached over HTTP now goes to team r1b's `AddRoute.TorrentLink` (torrent add dialog) instead of a plain file download. This happens after the probe and on submit.

### 8 · bug-browser (03cc2d7)
- bug-browser had re-resolved the team-r1b/main conflicts on its own branch. integrate-r1's resolutions were kept: one set of r1b http `.torrent` filters on MainActivity, the ANDROID-audit CI step, and one copy of each dependency note. The browser code merged cleanly with team r1b's proxy fail-closed code and audit-security's intent grant clearing.

### 9 · audit-engine
- **One redirect credential guard.** audit-engine's `CrossOriginHeaderGuard` (with its `Origin` tag) was merged into audit-security's `CredentialScope.RedirectGuard` (`core/net/CredentialScope.kt`), with the union of the rules:
  - any hop to a different scheme, host or port: drop Authorization and Proxy-Authorization;
  - another site (`CredentialScope.sameSite`, shared-hosting suffixes compared by exact host) or https→http: also drop Cookie and every caller header outside the safe list (User-Agent, Referer, Accept, Accept-Language, Accept-Encoding, Range, If-Range);
  - the internal `X-PowerFast-Credential-Origin` marker is never sent.

  The caller's headers are read from `chain.call().request()`, so no request tag is needed. `OkHttpTransport` and `OkHttpPort` install it. `newCall` keeps both `Accept-Encoding: identity` (ENGINE-5b) and `CredentialScope.scoped` (S-02 stream fan-out). Tests: `CredentialScopeTest` unchanged; `EngineAuditTest.sameSiteRule` now calls `CredentialScope`.
- **Publisher / TaskRunner**: `keepSource = true` (ENGINE-6) is combined with the sub/taskId routing. Team C's `StorageRouter.publish` got a `keepSource` parameter, so the runner deletes the temp file only after the COMPLETED write.
- **DownloadsApiImpl.settings**: the lazy flow (ENGINE-13, DB opened off the main thread) is combined with `ProxySecret.plain` (MODULES-06 fail-closed).

### 10 · bug-streams
- **One manifest decision**: `StreamHandoff.isManifest(url, mime, name)` = `StreamRouting.isStream`. bug-browser's `isManifestHandOff` delegates to it (its test stays valid), and team r1b's `BridgeListRules.isManifest` (a subset) is no longer used by the app. The bridge ADD branch uses StreamRouting with K_MIME plus the 4 KiB sniff, and opens the picker through the new `StreamHandoff.openPicker`.
- **AddViewModel**: bug-streams' `runProbe` is kept. bug-discovery's identification is ONE input of `StreamRouting.kindAfterProbe` (new `kindOfIdentification(formatId, streamManifest)`) rather than a parallel route, and submit() uses the same rule. The torrent routing (TorrentLinkRules plus identification `torrent`) runs after the stream decision.
- **StreamsEngine.probe**: audit-security's `CredentialScope.bind` now sits inside bug-streams' probe, which never throws.
- **StreamMergeService**: one startForeground guard (audit-android ANDROID-4, bug-streams, and audit-static's coming fix are all the same change).
- **BrowserController**: bug-browser's name rule is kept (replace the extension: `index.php` → `index.m3u8`).
- **Open point closed**: quick add (`R1ab.intercept`) already used `StreamHandoff.isManifest`, which is now StreamRouting. Team B's batch screen and Team C's batch dialog send the first HLS/DASH link to the quality picker. Later manifest links are queued; discovery ends them as `STREAM_DETAIL` and Details offers "Choose quality", so they are never saved as a playlist file.

### Follow-ups on the branch
- **D-116**: team B's "Download tools" no longer shows move (A-0543, A-0544), force start (A-0518), link refresh/replace (A-0142, A-0143), name/connections/speed/network/headers edit (A-0028, A-0272) or hashes (A-0094, B-0502). Team A's dialogs are the single UI. Team B's engine logic (`DownloadsExtrasApi` moveBy/moveTo*, hash, edit, auto-hash, OverrideStore force) is unchanged. The screen keeps team B's own rows: per-download proxy, folder, completion action, APK install, source page.
- **First-run dialogs one after the other**: `R1acNav.firstLaunchPending` (set from prefs in `R1acLive.start`) replaces Team C's local state. AppRoot's notification rationale and the Android 8–9 storage request wait until the first-launch notice is closed.

### D-118 (lead decisions, after merge 10)
- **Digit style**: only Team C's Appearance setting remains. Team B's Advanced "١٢٣" row and `Fmt.arabicDigits` are removed, and `Fmt` converts with `R1acLive.digits` only. Team B screens format numbers with `Fmt.num`. If a user had chosen team B's "arabic", it is copied once into Team C's setting (only when that was never set), and team B's option is reset. Team B's parsing of Arabic-Indic digits in number fields (`Numerals.toLatin`) is unchanged.
- **Quick Settings tiles**: team B's `CaptureTile` (B-0167) is removed from the code, the manifest and the strings (`r1ab_tile_label`). Team C's two configurable tiles remain; tile 2 defaults to "Add download". The file `r1ab/CaptureTile.kt` now holds only `BrowserShareActivity`.
- **Categories**: Team C's `Categories` / `Routing` is now the only category system. Team B's auto-category rules (B-0551) were added to it: their extra extensions (m2ts, vob, mka, aiff, avif, heif, azw3, md, srt, ass, vtt, lz, lzma, apkm, pkg) joined the built-in lists, and their MIME-type fallback (`Categories.byMime`) applies when the extension is unknown. `StorageRouter` passes the server MIME type. Where team B and Team C disagree on an extension, Team C wins (`img` → Programs).
  - Team B's "catalogue by type" switch is removed. If it was on, it is copied once into Team C's cataloguing and then reset.
  - `TaskRunner` passes `catalogByType = false`.
  - The batch screen's preview and category chips use Team C's categories, so the folder names match (Programs, Others).

### 11 · audit-static
- `StreamMergeService`: the same startForeground guard for the fourth time (STATIC-3). One guard is kept (`catch (e: Exception)`, log, `stopSelf()`). The rest are new files (`.github/workflows/static-analysis.yml`, `config/detekt`, `config/static`, docs).

### 12 · feat-media
- Only the modules are merged (`:media-core`, `:media`); they are **not wired into :app**, and `app/build.gradle.kts` has no media dependency.
- `settings.gradle.kts` and `libs.versions.toml` got union resolutions.
- `ci.yml`: integrate-r1's build and protocols jobs are kept, with feat-media's own `media` job added between them. Its licence-scan additions merged cleanly. Its strings are already Arabic in values/.

### 13 · e2e-media
- The committed `tools/e2e-media/__pycache__/*.pyc` is dropped, and `__pycache__/` and `*.pyc` were added to `.gitignore`.
- `integrate-r1` is added as an optional target in `tools/e2e-media/targets.json` and to the workflow's push branches.

## 3. Fixes from the lead's list
- S-13 (R1abActivity not exported), S-18 (WebDAV redirect guard): done, see above.
- Single interceptor (S-01 + ENGINE-5): done.
- `.torrent` over HTTP → `AddRoute.TorrentLink`: done.
- Manifest links through StreamRouting from quick add and batch: done.

## 4. Risks for the first compile / first run
1. **AppRoot.kt**: the new `adaptiveHome: @Composable (@Composable () -> Unit) -> Unit` lambda and the merged home/details `when`. There are now unused imports (NavigationBar, icons, Column); these are warnings only, since the build has no `allWarningsAsErrors`.
2. **CredentialScope.RedirectGuard** uses `chain.call().request().headers.names()` and `HttpUrl.port`. `OkHttpTransport` keeps now-unused imports (`HttpUrl`, `toHttpUrl`, `Interceptor`). The MockWebServer redirect tests (`EngineAuditTest`, `CredentialScopeTest`) have never run.
3. **Publisher.publish signature** `(src, name, mime, policy, sub, taskId, keepSource)`: the only positional caller with more than 3 args is TaskRunner (named `keepSource`). `HostedWork` calls it with 3 args.
4. **TaskToolsScreen**: after the D-116 removal there are unused imports and an unused `val o` (warnings). `ExperimentalLayoutApi` opt-in remains.
5. **R1acNav.firstLaunchPending** is set in `R1acLive.start` (Application.onCreate, main thread). If Team C's init were skipped, the first-launch notice would not show.
6. **Manifest**: the static shortcut `action.BATCH` now targets a non-exported activity. Launchers start static shortcuts as the publishing app, so this should work, but check it on the emulator. Also check that a shared link-list file (content:// via MainActivity → R1abActivity) is still readable after the forward.
7. **ENGINE-13 lazy DB**: Team C's runtime hooks, bug-discovery's `identification()` (EventDao.latest) and r1b's hosted works now trigger the lazy open on first use. Check for main-thread access with StrictMode on the emulator.
8. **S-02 + bug-streams redirects**: credentials are bound to the URL as typed. A manifest that redirects to a CDN on another site gets no Cookie on its segments (intended; tell the sponsor if a site breaks).
9. **Lint step** (`:app:lintDebug`, `checkDependencies = true`) never ran. It is non-blocking (`|| true`, `abortOnError = false`), but `:app:assembleRelease` in the same step is blocking.
10. **bug-discovery UI** (`IdentificationUi.kt`) and the AddSheet/DetailsScreen hooks were never compiled by anyone.
11. D-118 one-time migrations in `R1ab.init`: they suspend on `options.first { … }`, and `R1acStore.K_CATALOGUING` / `K.NUMERALS` are read from :app.
12. New CI jobs that have never run: `media` (:media-core tests, :media assemble/lint/androidTest APK) and `static-analysis.yml`. The e2e-media workflow now also runs on pushes to integrate-r1.
13. Unused code left in place (warnings only): team B's `categoryLabel`, core `r1ab.Categories`, unused imports in `CaptureTile.kt`, and the strings of the removed team B rows.

## 5. Left for the lead (behaviour, not compile)
- Digit style, tiles and categories: decided in D-118 and done (see §2).
- Team B's own default folder (`EngineOptions.defaultFolder`, a sub-folder of Download/PowerFast) still wins over Team C's default-folder and category routing when it is set (Publisher rule). This could be unified later.
- UI-18 (open): with two panes, changing tab keeps the details on the right.
- Crash-note prompt (C-0435) can still appear together with the notification rationale on the run after a crash. The first-launch notice and the rationale are sequenced.

## 6. Branches still to merge and expected conflict areas

All branches named so far are merged (audit-static, feat-media and e2e-media in §2 merges 11–13). The notes below were written before those merges and are kept for the record.
- **audit-static** (f86d18e): `StreamMergeService.kt`, the same startForeground guard as audit-android and bug-streams. Keep one; the current code already has the guard. The rest are new files (`.github/workflows/static-analysis.yml`, `config/detekt`, `config/static`), so no conflict.
- **feat-media** (ffbadaf): `settings.gradle.kts` (adds `:media-core`, `:media` at the end), `gradle/libs.versions.toml` (androidx test runner/ext-junit), `.github/workflows/ci.yml` (job or steps; the build job now ends with the r1b schema step and the ANDROID release/lint step, then the protocols job), and `docs/DEPENDENCIES.md`. If it wires into :app later: AppRoot/Details (two-pane block) and the strings layout (values/ Arabic).
- **e2e-media** (c2f26df): new files only (workflow, tools/e2e-media). It contains a committed `__pycache__/*.pyc`; drop it when merging. Its targets expect the debug seams that are now on integrate-r1 (`PF-DISCOVERY` log tag, `PfStreams` tag, `IncomingCapture.ACTION_DEBUG_PICK_STREAM`, browser debug receiver).
