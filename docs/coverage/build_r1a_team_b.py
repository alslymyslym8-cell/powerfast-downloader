# -*- coding: utf-8 -*-
"""Builds docs/coverage/R1A_TEAM_B.csv and .md from the R1a audit (docs/R1A_COVERAGE.csv on branch r1a-inc3)
and the verdicts below. Usage: python3 build_r1a_team_b.py <path to R1A_COVERAGE.csv>"""
import csv, sys, collections, os
E = "downloads/…/engine/"
V = {
"A-0016": ("DONE", "EngineOptions.splitMode SMART/CLASSIC → DownloadConfig.dynamicSplit (engine/TaskRunner.kt); setting in r1ab/AdvancedSettingsScreen.kt (expert)"),
"A-0027": ("DONE", "HostProfile (speed, User-Agent, user/password → Basic auth for that host only, stored encrypted): DownloadsRuntime.hostProfile/headersFor/effectiveTaskLimit; core HostMatch + test; editor in AdvancedSettingsScreen"),
"A-0028": ("DONE", "DownloadsExtrasApi.edit (r1ab/ExtrasApiImpl.kt: pause through the journal path, change, queue again); UI r1ab/TaskToolsScreen.kt EditOptions"),
"A-0065": ("DONE", "EngineOptions.maxRetries (exact count, 0 = none) → core RetryCount + TaskRunner.transient; test R1abRulesTest.retryCountIsExact"),
"A-0085": ("DONE", "r1ab/Prealloc.kt (posix_fallocate) before the transfer; fallback = free-space check with margin, logged PREALLOC_FALLBACK"),
"A-0091": ("DONE", "core Fat32 (fs type from /proc/mounts, 4 GiB rule) + TaskRunner refusal before the first byte with the message and fix; test fat32RefusesFourGigabytes. Limit: the working storage is checked (files are always published to primary shared storage)"),
"A-0094": ("DONE", "EngineOptions.autoHash md5/sha1/sha256 computed at completion (TaskRunner step 3b), kept with the download, shown in TaskToolsScreen"),
"A-0129": ("DONE", "EngineOptions.maxSizeOnMobileBytes → core MobileSizeRule.REFUSE → task fails with the reason; starts on Wi-Fi; test sizeRulesOnMobileData"),
"A-0142": ("PARTIAL", "TaskToolsScreen: 'Get a new link in the browser' opens the source page, 'Use the copied link' calls refreshLink (same-file check). Missing: the built-in browser handing the new link back to the same task by itself (needs a :browser bridge message)"),
"A-0143": ("DONE", "TaskToolsScreen 'Enter a new link' → DownloadsApi.refreshLink; a different file is refused with a plain message"),
"A-0050": ("DONE", "EngineOptions.checkpointSeconds (1–30, default 2) → DownloadConfig.checkpointIntervalMs"),
"A-0078": ("DONE", "EngineOptions.speedFloorBytesPerSecond / speedFloorWindowSeconds → TaskRunner.floorFor / DownloadConfig; test userSpeedFloorIsUsedUnlessALimitIsSet"),
"A-0208": ("DONE", "Link-list files opened or shared as content:// / file:// are read through the content resolver (r1ab/BatchAddScreen.readLinkFile, manifest VIEW text/plain + SEND_MULTIPLE); .torrent was already handled"),
"A-0223": ("DONE", "EngineOptions.wifiAboveBytes → MobileSizeRule.WAIT_FOR_WIFI → task becomes Wi-Fi-only and waits (TaskRunner)"),
"A-0246": ("DONE", "Proxy choice per download in BatchAddScreen and TaskToolsScreen (TaskEdit.proxyName); fail-closed rule unchanged"),
"A-0268": ("DONE", "EngineOptions.userAgent (global) → DownloadsRuntime.headersFor and the probe; core UserAgents.resolve + test"),
"A-0269": ("DONE", "Mobile / desktop presets (UserAgents.PRESETS) chosen in AdvancedSettingsScreen"),
"A-0271": ("DONE", "Preset switcher: app, mobile, desktop, Firefox, Safari, curl, Wget, custom"),
"A-0272": ("DONE", "Free 'Name: value' header lines (core HeaderLines + test) in BatchAddScreen and TaskToolsScreen; HTTP_HEADERS bundle of the intent API"),
"A-0275": ("PARTIAL", "unchanged: browser hand-off passes the session headers; needs a device/emulator login-fixture test"),
"A-0261": ("DONE", "EngineOptions.minTls 1.2 / 1.3 → OkHttp ConnectionSpec (DownloadsRuntime.http); TLS 1.0/1.1 never offered; handshake refusal explained (TaskRunner.explainTls + test)"),
"A-0506": ("DONE", "ADM-compatible extras (ACTION_LIST_ADD with <line>/<info>, ACTION_LIST_PATH, HTTP_HEADERS, filename): core AdmIntentList + test, r1ab/R1ab.parse; always lands on the batch screen for confirmation"),
"A-0514": ("DONE", "EngineOptions.maxParallelOnMobile → core ParallelCap in Scheduler.evaluate; test mobileCapAppliesOnlyOnMobileData"),
"A-0518": ("DONE", "TaskOptions.force at add time and the extra-slot cap (EngineOptions.forceExtraSlots, core ForceSlots + test) on top of main's DownloadsApi.forceStart / OverrideStore"),
"A-0543": ("DONE", "Move up / down in TaskToolsScreen (DownloadsExtrasApi.moveBy); the order is the real start order and is stored in the database. Drag in the list is not built (buttons only)"),
"A-0544": ("DONE", "Move to top / to bottom in TaskToolsScreen (moveToTop / moveToBottom)"),
"B-0002": ("DONE", "ACTION_SEND_MULTIPLE filter on r1ab/R1abActivity; every link listed on the batch screen (R1ab.parse)"),
"B-0008": ("DONE", "r1ab/BrowserShareActivity: share-sheet entry 'Open in PowerFast browser'"),
"B-0015": ("DONE", "http(s) VIEW filters moved to activity-alias .LinkHandler; EngineOptions.linkHandlerEnabled switches the component (R1ab.applyLinkHandler)"),
"B-0022": ("DONE", "AddSheet: an HTML answer shows the note and 'Open the page in the built-in browser' (R1ab.openInBrowser)"),
"B-0029": ("DONE", "Platform-compliant form: a newly copied link is offered when the app comes to the front (R1ab.offerClipboard); setting 'Clipboard monitoring' explains the Android 10+ rule"),
"B-0063": ("DONE", "BatchAddScreen multi-line field; core LinkLines (HTTP, HTTPS, magnet; invalid lines shown) + test"),
"B-0067": ("DONE", "EngineOptions.quickAdd → R1ab.intercept / quickAdd adds with the defaults and shows a confirmation toast"),
"B-0069": ("DONE", "TaskOptions.folder → Publisher.publish(sub) (MediaStore RELATIVE_PATH / legacy dir, contained in Download/PowerFast); core FolderNames + test. Folders outside Download/PowerFast belong to the storage rows (Team C)"),
"B-0093": ("DONE", "Category chips and recent folders in BatchAddScreen; 'save as the default folder'"),
"B-0098": ("DONE", "'Open the source page' in BatchAddScreen and TaskToolsScreen (TaskOptions.pageUrl / Referer)"),
"B-0110": ("DONE", "core BatchPattern.expandNumbers (* placeholder, zero-padded width) and inline [001-120]; PatternDialog; test"),
"B-0111": ("DONE", "core BatchPattern.expandLetters and inline [a-f]; test"),
"B-0118": ("DONE", "BatchAddScreen tools: Stop (file read and add loop), Sort (original / link / name / site), Delete duplicates"),
"B-0167": ("DONE", "r1ab/CaptureTile (TileService) opens the add sheet, which pre-fills the copied link"),
"B-0502": ("DONE", "DownloadsExtrasApi.hash (progress, cancel) + HashSection in TaskToolsScreen"),
"B-0541": ("DONE", "core NameBeautifier (URL encoding, tracking parameters, doubled extension; real extension kept) + test; EngineOptions.beautifyNames in DownloadsRuntime.resolveName"),
"B-0551": ("DONE", "EngineOptions.catalogByType → core Categories / FolderNames.resolve → type folder at publish; test"),
"B-0587": ("DONE", "'Install' in TaskToolsScreen hands the APK to the system installer (R1ab.installApk); explains and opens the install-unknown-apps permission; never automatic (core SafeOpen)"),
"ADM-0303": ("DONE", "Scheduler emits scheduledStops when the schedule closes; EngineOptions.closeAfterScheduledStop → R1ab.exitApp (the host has already been released)"),
"B-0595": ("DONE", "EngineOptions.windowDays → core WeeklyWindow (weekdays, midnight wrap) in Scheduler; simulated-week test"),
"B-0620": ("DONE", "r1ab/PowerMonitor + core PowerRule (pause below N % while not charging) in Scheduler; test"),
"B-0621": ("DONE", "EngineOptions.onlyWhenCharging → PowerRule.NOT_CHARGING"),
"B-0632": ("PARTIAL", "Links intercepted from other apps (share / open with) are added without the editor when quick add is on. Missing: the built-in browser still asks (its dialog lives in :browser)"),
"B-0640": ("DONE", "EngineOptions.onComplete: open file / open folder / remove from list, plus sound and exit; runs once on success only (TaskRunner → ExtrasStore.completions → R1ab.onCompletion). 'Send' is not included"),
"B-0642": ("DONE", "EngineOptions.exitWhenAllDone → R1ab.exitApp after the last completion"),
"B-0653": ("DONE", "TaskOptions.onComplete / TaskEdit.onComplete per download (BatchAddScreen, TaskToolsScreen)"),
"B-0654": ("DONE", "OPEN_FILE / OPEN_FOLDER; files that can run code are never opened automatically (core SafeOpen + test); works while the app is in front (Android background-start rule)"),
"N-004": ("PARTIAL", "unchanged (P3): 2-slot CRC journal; no per-block checksum ledger"),
"N-006": ("DONE", "core Trickle + TaskRunner: one connection, watchdog off, checkpoint every 256 KiB / 1 s, no dynamic split; AUTO from the measured speed of the previous run; test"),
"N-008": ("PARTIAL", "r1ab/KillForensics (ApplicationExitInfo, Android 11+) explained in Arabic with the fix step; survival self-test keeps the host for 2 minutes and reports pass/fail on return (ForensicsScreen). Missing: a real dummy transfer and per-brand steps"),
"N-084": ("DONE", "Digit style choice (EngineOptions.numerals → Fmt.arabicDigits, core Numerals + test); Arabic-Indic digits accepted in number fields"),
"N-085": ("PARTIAL", "see C-0467 (Team C); team-B screens use headings, labelled buttons, live regions and 48 dp targets"),
"N-086": ("DONE", "Simple mode default with 'Expert mode' switch (AdvancedSettingsScreen); bundled searchable help in Arabic and English (r1ab/HelpScreen.kt, core HelpSearch + test); R1ab.helpIntent(topic) opens a paragraph (linking it from the error card is wiring for the lead)"),
}
src = sys.argv[1]
rows = list(csv.DictReader(open(src, encoding="utf-8")))
pre = ("A1", "A2", "A3", "A5", "A6", "B1", "B5", "B6", "IN")
# Scope = the rows that were open when team B started (status before increment 3), whatever happened to them since.
mine = [r for r in rows if r["our_id"] in V]
assert len(mine) == len(V)
TEAM_A = {r["our_id"] for r in mine if r["status"] == "DONE"}
here = os.path.dirname(os.path.abspath(__file__))
out = []
for r in mine:
    st, ev = V[r["our_id"]]
    if r["our_id"] in TEAM_A:
        ev += " — ALSO built by Team A in increment 3 (" + r["evidence"][:120] + "); two entry points now exist, the lead keeps one"
    r = dict(r, status=r["status_before_inc3"])
    support = "" if st == "NOT DONE" else ("Partially Supported (JVM-tested logic; no device test yet, D-107)")
    out.append({"our_id": r["our_id"], "feature_en": r["feature_en"], "category": r["category"], "priority": r["priority"], "fr_id": r["fr_id"],
                "status_before": r["status"], "status": st, "support_status": support, "evidence": ev})
with open(os.path.join(here, "R1A_TEAM_B.csv"), "w", encoding="utf-8", newline="") as f:
    w = csv.DictWriter(f, fieldnames=list(out[0].keys())); w.writeheader(); w.writerows(out)
before = collections.Counter(r["status_before"] for r in out); after = collections.Counter(r["status"] for r in out)
md = ["# R1a team B coverage (engine, network, queues, capture, post-download, automation, innovations)", "",
      "Scope: the %d rows of `docs/R1A_COVERAGE.csv` (branch `r1a-inc3`) that were NOT DONE or PARTIAL (before increment 3) in categories A1, A2, A3, A5, A6, B1, B5, B6 and INNOVATION." % len(out), "",
      "| | DONE | PARTIAL | NOT DONE |", "|---|---|---|---|",
      "| Before | %d | %d | %d |" % (before["DONE"], before["PARTIAL"], before["NOT DONE"]),
      "| After | %d | %d | %d |" % (after["DONE"], after["PARTIAL"], after["NOT DONE"]), "",
      "Support status (D-107): every row here is at most **Partially Supported** — logic is JVM-tested, nothing was run on a device or emulator in this increment.", "",
      "## Rows still PARTIAL", ""]
for r in out:
    if r["status"] != "DONE": md.append("- **%s** %s (%s): %s" % (r["our_id"], r["feature_en"], r["priority"], r["evidence"]))
md += ["", "## All rows", "", "| ID | Feature | Pri | Before | After | Evidence |", "|---|---|---|---|---|---|"]
for r in out:
    md.append("| %s | %s | %s | %s | %s | %s |" % (r["our_id"], r["feature_en"].replace("|", "/"), r["priority"], r["status_before"], r["status"], r["evidence"].replace("|", "/")))
open(os.path.join(here, "R1A_TEAM_B.md"), "w", encoding="utf-8").write("\n".join(md) + "\n")
print(len(out), dict(before), dict(after))
