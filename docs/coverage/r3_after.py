"""State of branch team-r3 per scope row. DONE = code + JVM tests + reachable from the app's Desktop tools screen.
PARTIAL = logic + JVM tests in a pure module, not (fully) wired into the app, or only part of the row."""

def fill(a, DN, PA, ND):
    NW = " — logic + JVM tests; not wired into the app yet"
    AR = "archive/src/main/kotlin/com/powerfast/archive/"
    LK = "links/src/main/kotlin/com/powerfast/links/"
    GR = "grabber/src/main/kotlin/com/powerfast/grabber/"
    RU = "rules/src/main/kotlin/com/powerfast/rules/"
    RP = "rpc/src/main/kotlin/com/powerfast/rpc/"
    AC = "accounts/src/main/kotlin/com/powerfast/accounts/"
    FE = "feeds/src/main/kotlin/com/powerfast/feeds/"
    ST = "stats/src/main/kotlin/com/powerfast/stats/"
    APP = "app/.../r3/R3ToolsActivity.kt"

    # ---- archive ----
    a("S-0008", DN, AR + "Safety.kt, Extractor.kt (path, link, count, size, ratio, overlap limits) + ArchiveTest; used by " + APP)
    a("B-0512", DN, AR + "Zip.kt ZipCrypto + WinZip AES-128/192/256 + ArchiveTest; password field in " + APP)
    a("B-0509", PA, AR + "Formats.kt: ZIP, TAR, GZIP, TAR.GZ unpacked; RAR, 7z, bz2, xz, zstd recognised only")
    a("B-0510", ND, "RAR4/RAR5 recognised (Formats.kt) and reported as unsupported; no decoder bundled (UnRAR licence not on the allow-list — lead decision)")
    a("B-0508", PA, AR + "Queue.kt AutoExtractPlanner + tests; manual extraction in " + APP + "; not triggered by a finished download yet")
    a("B-0511", PA, AR + "Formats.kt MultipartSets (rar parts, .r00, .z01, .001) + SplitJoiner; unpacking limited to joined ZIP/TAR")
    a("B-0514", PA, AR + "Extractor.kt deleteArchiveAfter (only after success)" + NW)
    a("B-0519", PA, AR + "Queue.kt ExtractionQueue with progress and cancel" + NW)
    a("B-0513", PA, AR + "Safety.kt PasswordList + Extractor auto-try; the screen takes one password")
    a("B-0515 B-0516 B-0517 B-0523 B-0521", PA, AR + "Extractor.kt / Post.kt / Formats.kt" + NW)
    a("B-0518", PA, AR + "Extractor.kt OverwritePolicy (skip / overwrite / rename); no CPU priority")
    a("B-0520 B-0108 B-0109", PA, AR + "Zip.kt ZipDirectory + ZipEntryReader over RandomRead (Range reads) + test; no UI, no Range reader in the app")
    a("B-0499 B-0504 B-0505 A-0096", PA, AR + "Post.kt ChecksumFiles (SFV, md5/sha sidecars, GNU and BSD lines) + tests" + NW)
    a("B-0560", PA, AR + "Post.kt ContentHashIndex" + NW)
    a("B-0524 A-0045", PA, AR + "Post.kt SplitJoiner + Queue.kt plan Join" + NW)
    # ---- links ----
    a("B-0114", DN, LK + "UrlPatterns.kt + LinksTest; Batch links in " + APP)
    a("B-0731", DN, LK + "LinkChecker.kt checkAll + summary; Check links in " + APP)
    a("A-0139", PA, LK + "LinkChecker.kt; manual check in " + APP + "; not run automatically before each download")
    a("B-0734 B-0732", PA, LK + "LinkChecker.kt recover(), LinkStatus.colour" + NW)
    a("B-0124 B-0125 B-0128 B-0130", DN, LK + "ForeignLists.kt (aria2 input, IDM .ef2, JDownloader .crawljob, HTML, M3U/PLS, OPML, feeds, bookmarks JSON, CSV) + LinksTest; Import in " + APP)
    a("C-0356", PA, LK + "ForeignLists.kt import (in the app) and export to aria2 / .ef2 / .crawljob (no UI)")
    a("B-0126", PA, LK + "ForeignLists.kt lazy sequences + test; the screen reads files up to 4 MiB whole")
    a("B-0164", PA, LK + "SchemeLinks.kt thunder / flashget / qqdl / motrix / ed2k decoding + tests; no intent filters")
    a("R-0053 R-0055 R-0056", PA, LK + "SignedUrls.kt (expiry, advice) + tests; used by LinkChecker; not used by the engine")
    a("B-0033 B-0034 B-0035 B-0038 B-0051 B-0052", PA, LK + "Clipboard.kt ClipboardRules / ClipboardScanner + tests" + NW)
    a("B-0137 B-0142 B-0143 B-0144 B-0145 B-0146 B-0147 B-0148 B-0149 B-0151", PA, LK + "Staging.kt (+ archive MultipartSets.correctNames) + tests" + NW)
    a("B-0141", PA, LK + "CrawlerRules.kt: REWRITE, DIRECTHTTP, FOLLOWREDIRECT, DEEPDECRYPT applied; SUBMITFORM parsed, never run")
    a("B-0103 B-0104 B-0116 S-0041 C-0386", PA, LK + "Staging.kt AddHistory / StagedPackage" + NW)
    a("R-0036", PA, LK + "CrawlerRules.kt ApiRecipe + test" + NW)
    a("A-0497 A-0500 S-0040", PA, LK + "SessionFile.kt (portable session; always imported paused) + tests" + NW)
    a("S-0026", PA, LK + "SessionFile.kt + app R3Mapping.toAddRequest: imported tasks are added paused")
    a("B-0678 B-0679", PA, LK + "ForeignLists.kt crawljob fields + test; no watched folder")
    # ---- grabber ----
    g = GR + "Grabber.kt / Scope.kt / Project.kt + GrabberTest"
    a("B-0431 B-0443 R-0001 R-0002 R-0004 R-0005 R-0006 R-0007 B-0449 B-0452 B-0433 B-0434 B-0435 B-0436 B-0437 B-0438 B-0439 B-0441 B-0442 B-0445 B-0446 B-0448 B-0450 B-0451 B-0453 B-0458 B-0459 B-0461 B-0464 B-0465 B-0467 B-0139 B-0140", PA, g + NW)
    a("B-0440 R-0003 B-0466 R-0008", PA, GR + "Mirror.kt LinkConverter / Timestamping + tests" + NW)
    a("B-0432 B-0462", PA, GR + "Project.kt GrabberWizard (four steps, back keeps input) + test; no screen")
    a("B-0463", PA, GR + "Project.scheduleDaily + rules ScheduledActionType.RUN_GRABBER_PROJECT; no runner")
    a("B-0456", PA, GR + "Grabber.kt GrabberStats; no window")
    a("B-0444", PA, "the crawler runs no script and opens no windows (Grabber.kt); nothing to ignore")
    a("B-0471 B-0476 B-0477 B-0481", PA, GR + "PageSaver.kt single-file HTML, MHTML, WARC(.gz), bundle + tests" + NW)
    # ---- rules ----
    a("B-0634 B-0635 B-0636 B-0637 B-0638 B-0633 R-0025", PA, RU + "Packagizer.kt + RulesTest" + NW)
    a("B-0639", PA, RU + "Quotas.kt QueueRules.restartAt" + NW)
    a("S-0038 A-0121 A-0120 B-0605 B-0607 B-0601 B-0610 B-0611 A-0376", PA, RU + "Schedule.kt (WeeklyGrid, SpeedSchedule, ScheduleRule, Scheduler.due) + tests" + NW)
    a("A-0126 R-0012 A-0378", PA, RU + "Quotas.kt RollingQuota / BatchQuota + tests" + NW)
    a("A-0360 A-0361 A-0377 C-0048 C-0268 C-0257 B-0534", PA, RU + "Packagizer.kt Tags / Categories + tests" + NW)
    a("B-0651", PA, RU + "Hooks.kt OFFER_OPEN (a button the user taps; never for program files); running a program is refused by design")
    a("B-0652 B-0656 S-0070 C-0192", PA, RU + "Hooks.kt (webhook JSON / ntfy / Gotify, https or local network only, URLs redacted) + tests" + NW)
    a("C-0401", PA, RU + "Hooks.kt DangerousTypes (program types, double extension, direction marks) + tests" + NW)
    a("B-0546 B-0547 B-0548 C-0308 C-0301 C-0300", PA, RU + "Files.kt Renaming / Housekeeping + tests" + NW)
    # ---- rpc ----
    a("A-0483 A-0482 A-0480 A-0484 S-0100 S-0061 S-0062 S-0022", DN, RP + "Aria2Rpc.kt / Server.kt + RpcTest; loopback server switch, masked secret in " + APP)
    a("A-0478", PA, RP + "Server.kt JSON-RPC over HTTP and WebSocket; no XML-RPC")
    a("A-0479", PA, RP + "token on every call (in the app); TLS only as a socket-factory parameter, no certificate UI")
    a("A-0481", PA, RP + "Aria2Rpc.METHODS + notification(); the app does not push events to WebSocket clients yet")
    a("A-0485", PA, RP + "Server.kt Mcp (tools list/add/pause/resume) + test; off, no switch in the app")
    a("A-0488", PA, "aria2 method set and status fields follow aria2; not tested with AriaNg or other remotes")
    a("S-0029", PA, RP + "RpcConfig.problems(): LAN needs TLS or an explicit opt-in; the app offers loopback only")
    a("FDM-0272", PA, RP + "Server.kt PairingInfo (QR text) + test; no QR drawing or scanner")
    a("A-0461 A-0462 A-0463 A-0465 A-0466 A-0468 A-0467 A-0475 A-0476 A-0477 FDM-0273 FDM-0276", PA, RP + "client/Remotes.kt (aria2, Transmission, qBittorrent, profiles, watcher) + RpcTest" + NW)
    a("S-0063", ND, "not built on purpose: a subnet that skips the secret is unsafe on shared Wi-Fi; needs a lead decision")
    # ---- stats ----
    a("C-0407", DN, ST + "Statistics.kt + StatsTest; Statistics in " + APP + " (from the current list; no stored history yet)")
    a("R-0034 C-0414", PA, ST + "Statistics.kt MetricsTemplate / ConnectionTest + tests" + NW)
    # ---- accounts ----
    a("A-0289 R-0029 R-0051 B-0703 B-0706", PA, AC + "Accounts.kt (AES-GCM vault, store, temporary disable) + AccountsTest; vault used by the app for the RPC secret; no accounts screen")
    a("A-0285 R-0030", PA, AC + "HttpAuth.kt Basic / Bearer / Digest (RFC 7616 vectors), strongest scheme; NTLM / Negotiate declined; not used by the engine")
    a("A-0279", PA, AC + "HttpAuth.kt CookieJar (Netscape file, JSON export, raw header) + tests" + NW)
    # ---- feeds / torrent files ----
    a("A-0217 A-0398 FLD-0072 FLD-0075 TTL-0066 S-0059 S-0060 B-0677", PA, FE + "Feeds.kt (reader, rules, watcher, OPML) + FeedsTest" + NW)
    a("A-0386 S-0053 A-0298 S-0106", PA, FE + "torrent/TorrentFiles.kt (creator, bounded reader, BEP 53) + FeedsTest; not connected to :torrent")
