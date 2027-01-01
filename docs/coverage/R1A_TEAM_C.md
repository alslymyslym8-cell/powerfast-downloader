# R1a Team C coverage (C2–C9)

Scope: the 91 rows of docs/R1A_COVERAGE.csv (branch r1a-inc3) with status NOT DONE or PARTIAL in categories C2–C9.

| | Before | After |
|---|---|---|
| DONE | 0 | 65 |
| PARTIAL | 29 | 24 |
| NOT DONE | 62 | 2 (both by decision) |

D-107: nothing here was run on a device or emulator. DONE means built, with JVM tests for the pure rules
(R1acLogicTest 29 tests, SettingsCodecTest 6 tests); every such feature is **Partially Supported** until a device run.

## Rows not DONE

| Row | Feature | Status | What is missing |
|---|---|---|---|
| C-0193 | Statistics shown in service notification | PARTIAL | downloads/src/main/kotlin/com/powerfast/downloads/r1ac/R1acControl.kt stats(): percent, downloaded, size, speed, time, time left in chosen order; HTTP tasks only (torrent/stream totals are not in HostedWork) |
| C-0219 | Toolbar colours | PARTIAL | toolbar colour + text colour (R1acAppearance.topBarColors) on the list, settings and all Team C pages; Details / torrent / browser bars need the one-line hook r1acTopBarColors() |
| C-0235 | Community translation | PARTIAL | docs/TRANSLATING.md + in-app "Help translate" page; no hosted translation platform (sponsor decision) |
| C-0239 | Tablet support | PARTIAL | app/src/main/kotlin/com/powerfast/downloader/r1ac/R1acAppearance.kt R1acTwoPane (list + details ≥ 840 dp), pages limited to 720 dp; not run on a tablet |
| C-0242 | Multi-window support | PARTIAL | android:resizeableActivity="true", state in ViewModels and the service; not tested in split-screen |
| C-0245 | Coloured icons in menus and dialogs | PARTIAL | "Coloured icons" switch tints icons of the settings map and folder picker; other teams' menus not yet |
| C-0246 | Permanent side menu on tablets | PARTIAL | permanent side menu ≥ 840 dp with "Hide the side menu"; not run on a tablet |
| C-0238 | Bidi-safe text and numeral choice | PARTIAL | numeral choice (Western / Arabic-Indic / Persian) for sizes, speeds, counts through Fmt (test numeralStyles); dates, times and notification texts stay Western |
| C-0256 | Separate torrent folder | PARTIAL | unchanged: the torrent UI has its own folder picker; Settings › Storage links to it |
| C-0262 | Auto-categorise on add | PARTIAL | category applied automatically from the extension; the add sheet has the switch but does not yet name the suggested category |
| C-0269 | Save to SD card | PARTIAL | SAF tree publish (StorageRouter.writeTree) after download in app storage; no FAT32/exFAT device run (S1, S19) |
| C-0299 | Change folder of an existing download | PARTIAL | R1acFileOps.changeFolder: finished file copied, size-checked, old copy deleted; unfinished keeps its journal and is saved to the new folder at completion; no SHA-256 device check |
| C-0302 | Track files deleted outside the app | PARTIAL | R1acFileOps.missingFiles at app start; "mark" (Files page, Details button label) or "remove"; the list row itself needs Team A's one-line hook (R1acMissing.ids) |
| C-0336 | Site Manager (per-site profiles) | PARTIAL | site profiles: connections, speed limit, Referer, User-Agent, folder, start paused, help text (test siteProfileMatching); simultaneous downloads stay in host rules; seeding not; values not yet shown in Properties |
| C-0357 | Settings and profile export / import | PARTIAL | settings + site profiles + categories export/import (SettingsCodec); credentials always excluded, the password-protected opt-in export is not built |
| C-0366 | Android system backup | NOT DONE | EXCLUDED BY DECISION: allowBackup=false (CR-1, Keystore-bound secrets); explained in Backup page; full backup file replaces it |
| C-0404 | Cleartext HTTP allowed | PARTIAL | res/xml/network_security_config.xml (D-113, one file for the app; cleartext for user links, system CAs only) + switch that refuses http://; HTTPS→HTTP downgrade flag not built |
| C-0434 | Site-specific help message | PARTIAL | site help text shown in the failed notification; Details/error explainer does not show it yet |
| C-0440 | Extra scheme handlers: magnet, ftp, sftp | PARTIAL | HELD: magnet only; ftp/sftp are later releases |
| C-0447 | Multi-item share (SEND_MULTIPLE) | PARTIAL | SEND_MULTIPLE text/* with confirmation list (test sharedTextsGiveEveryLinkOnce); other MIME types are not claimed on purpose (nothing to add from a photo) |
| C-0454 | Selectable as external downloader | PARTIAL | docs/INTENT_API.md; not tried with NewPipe or a browser |
| C-0467 | Screen-reader (TalkBack) usability | PARTIAL | polite live region announces each 10 % step (ProgressSteps test); labels on all Team C controls; no TalkBack device run |
| C-0468 | Large text / OS font scale | PARTIAL | sp text, wrapping rows, scrolling dialogs; no 200 % test run |
| R-0110 | User-initiated data transfer job: stop reasons, user Stop and estimated-bytes updates | PARTIAL | unchanged: stop reason logged, not shown; estimate covers HTTP tasks only |
| C-0508 | Separate legacy build line | NOT DONE | NOT BUILT BY DECISION: single build line (minSdk 26) |
| C-0514 | Store fallback message | PARTIAL | fallback-source text in Settings › Updates (never Google Play); the updater's own unreachable-source message belongs to :updater |

Details per row: R1A_TEAM_C.csv. Interfaces for other apps and one-line hooks for other teams: docs/INTENT_API.md.
