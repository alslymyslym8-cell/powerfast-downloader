# Application Dossier — yt-dlp (command-line media downloader and embeddable engine)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); full form, every template part present |
| Owner role | Audit team C (Phase 2 fast track); products of the Media and stream category (Team E in the registry, `audit_tier` E). Verifier: VR-C2 (correction round, not the original author) |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075; reviewed by IR-05 (ACCEPTED WITH CONDITIONS); conditions N-02 / N-09 applied in the D-090 correction round by VR-C2 (see correction log); awaits re-check by a reviewer other than VR-C2 |
| Application IDs | ADJ-001 yt-dlp (product); TEC-010 yt-dlp as embedded engine (technology row, same product, D-081 (1)) |
| Inputs used | `01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv` W1-0086 (ADJ-001), W1-0115 (TEC-010), W1-0116 (TEC-011 yt-dlp-ejs); `Tier1_List_for_Sponsor.md` rows 17–18; `/home/claude/research/team6_media_capture.md` §1, §2, §3A, §4, §6, §9; `/home/claude/research/board_B_review.md` (yt-dlp rows 1–3, licence table); `/home/claude/out/baseline_master.csv` (102 rows with yt-dlp in `found_in`; 6 more mention it in text only); `09_SYSTEM_ARCHITECTURE/ADR/ADR-010`; `07_FEASIBILITY/Circumvention_Exclusions.md`; eight WebFetch reads on 2026-11-18 (Y1–Y6 below); **D-090 correction round:** read-only `git clone` of `yt-dlp/yt-dlp` at commit 2d596f4 (2026-11-17) in `/home/claude/clones/vrc2_yt-dlp/` and of the wiki `yt-dlp/yt-dlp.wiki` at ee29d16 (2026-09-27) in `/home/claude/clones/vrc2_yt-dlp-wiki/` |
| Limits | yt-dlp was not installed, built or run. **D-090:** the first draft read documentation and one source file through WebFetch (a summarising helper). In the correction round every cited repository file was re-read verbatim from the clone: Y1 `README.md` (179,127 bytes, 2,504 lines), Y3 `Changelog.md` in full (788,081 bytes, 6,632 lines, 143 headings), Y4 `supportedsites.md` (1,741 lines), Y6 `yt_dlp/extractor/common.py` in full (4,185 lines), Y5 wiki `FAQ.md` (203 lines). Y2 (GitHub releases page) is a web page: the release tags were checked with `git tag` in the clone and the 2026.10.26 notes against `Changelog.md`; the page itself was not re-fetched. Classes A / C below now rest on these verbatim reads. No performance figure was measured. Licence facts are recorded; legal conclusions (ADR-009 / ADR-010 GPL Extractor Pack) stay with counsel. SRC / EV IDs are not assigned; local labels Y1–Y11 are used, with registered SRC IDs where they exist |

**ملخص عربي.** هذا ملف تدقيق كامل لـ yt-dlp، أداة سطر أوامر مفتوحة المصدر بلغة Python لتحميل الصوت والفيديو من آلاف المواقع، وهي أيضاً المحرّك المضمَّن داخل تطبيقات مثل Seal وYTDLnis، والمرشّح لحزمة المستخرجات (Extractor Pack) في ADR-010. قرأنا التوثيق الرسمي (README كاملاً، صفحة الإصدارات، سجل التغييرات، قائمة المواقع، الأسئلة الشائعة) وملفاً واحداً من الشيفرة. في جولة التصحيح (قرار المجلس D-090) أُعيدت قراءة كل ملف مذكور حرفياً من نسخة git للقراءة فقط: سُحب التعارض CY-2 لأن سجل التغييرات يبدأ فعلاً بالإصدار 2026.10.26، وصُحّحت أعداد الخيارات والمستخرجات (1,734 مدخلاً، 136 منها «معطّل حالياً»). أحدث إصدار مستقر 2026.10.26 ويتطلب Python 3.11 أو أحدث. الترخيص: الشيفرة Unlicense، والملفات التنفيذية المبنية بـ PyInstaller بترخيص GPLv3+ (حقائق فقط؛ الاستنتاج القانوني للمحامي). من 102 سطر في القائمة الرئيسية تذكر yt-dlp: أكدنا 91، و7 جزئية، و4 لم نؤكدها (بعد التصحيح). خيارات التحايل — انتحال بصمة المتصفح (curl_cffi)، رموز PO، حلّ تحديات JavaScript (EJS)، ترويسة X-Forwarded-For المزيفة، وأي DRM — مسجّلة فقط «مقيّدة أو غير ممكنة» وليست ميزات. قراءة الكوكيز من متصفح المستخدم نفسه (cookies-from-browser) فئة (ب) بحدود مكتوبة، وهي محجوبة أصلاً على أندرويد. نقترح 10 أسطر جديدة، ونحيل إلى الفريق P سؤالاً جديداً: هل اختيار «عميل المشغّل» (player_client) الذي يقلّد عملاء YouTube الرسميين تحايل أم توافق؟

Application ID: ADJ-001 (with TEC-010) · Team: C (Phase 2 audit team; registry team E) · Lead Analyst: C-T1 (overnight fast-track agent) · Verifier: VR-C2 (correction round, not the original author) · Batch: 2C (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

## Evidence-class rule used in this dossier

| Evidence | Class |
|---|---|
| yt-dlp README, wiki FAQ, supported-sites list, Changelog.md (project's own documentation and release notes), read verbatim from the clones | A (D-079 (4), D-090) |
| GitHub releases page (Y2), read only through WebFetch in the first draft and not re-read verbatim | **D, confidence Low** (D-090; IR-06 R-03, corrected 2026-11-19). Every Y2 fact used here is also in `Changelog.md` (Y3, A) or in the clone's tags, which are cited for it |
| yt-dlp source file read directly (`yt_dlp/extractor/common.py`) | C (D-079 (1): readable source of an open-source project; read, not run) |
| team6 / Board B statements not re-read today | Class of their own source, as recorded in those reports; flagged "not re-read" |
| Wikipedia, articles | D |
| GitHub star counts and registry popularity notes | E (repository metadata, not a feature claim) |
| Row not found in any source read | F (UNKNOWN; absence of documentation is not proof of absence) |

## Sources

| Label | Source | Version covered | Access date | Proposed SRC ID |
|---|---|---|---|---|
| Y1 | `README.md` — first draft: WebFetch of the raw file (three passes); **re-read verbatim from the clone** (2,504 lines) | master 2d596f4 (2026-11-17) | 2026-11-18 | SRC-00411 (same file, blob URL) |
| Y2 | https://github.com/yt-dlp/yt-dlp/releases (WebFetch, first draft; **class D Low**, D-090); tags re-checked with `git tag` in the clone | 2026 tags: 2026.01.29, 2026.01.31, 2026.02.04, 2026.02.21, 2026.03.03, 2026.03.13, 2026.03.17, 2026.06.09, 2026.07.04, 2026.08.19, 2026.10.21, 2026.10.26 | 2026-11-18 | not registered |
| Y3 | `Changelog.md` — first draft: WebFetch of the raw file, first 100,000 characters only; **re-read in full from the clone** (788,081 bytes; last changed by commit f264a6c, 2026-10-26) | 143 headings, newest `### 2026.10.26` (line 7), then 2026.10.21 (line 37), 2026.08.19 (line 104) … back to the yt-dlc history (line 6534) | 2026-11-18 | not registered |
| Y4 | `supportedsites.md` — re-read verbatim from the clone (1,741 lines; 1,734 list entries) | master 2d596f4 | 2026-11-18 | SRC-00412 |
| Y5 | wiki `FAQ.md` — re-read verbatim from a read-only clone of `yt-dlp.wiki` | wiki ee29d16 (2026-09-27) | 2026-11-18 | SRC-00415 |
| Y6 | `yt_dlp/extractor/common.py` — first draft: first 100,000 characters via WebFetch; **re-read in full from the clone** (4,185 lines) | master 2d596f4 | 2026-11-18 | not registered |
| Y7 | `/home/claude/research/team6_media_capture.md` §1–§9 (its sources S1–S7 include the EJS wiki SRC-00414 and the PO-Token guide SRC-00416, **not re-read today** — the excluded items need no further reading) | as of team6 | 2026-11-18 | SRC-00409…00416 |
| Y8 | `/home/claude/research/board_B_review.md` (yt-dlp rows 1–3; licence table rows yt-dlp, yt-dlp-ejs, Chaquopy) | — | 2026-11-18 | SRC-00027 |
| Y9 | `/home/claude/out/baseline_master.csv` (rebuild 10:39, 2,738 rows when read) | — | 2026-11-18 | SRC-00066 |
| Y10 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-010`, `07_FEASIBILITY/Circumvention_Exclusions.md` | project drafts | 2026-11-18 | project files |
| Y11 | `Wave1_Discovery_Records.csv` W1-0086, W1-0115, W1-0116; `Tier1_List_for_Sponsor.md` | — | 2026-11-18 | project files |

## Audit depth checklist

| # | Area | Status | Evidence class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED: yt-dlp has no GUI; its interface is the command line. Usage line and all 17 option groups read (General, Network, Geo-restriction, Video Selection, Download, Filesystem, Thumbnail, Internet Shortcut, Verbosity and Simulation, Workarounds, Video Format, Subtitle, Authentication, Post-Processing, SponsorBlock, Extractor, Preset Aliases) | A | Y1 |
| 2 | Every settings screen and submenu | INSPECTED: the equivalent of settings is the option set and the configuration files; every option entry of the 16 option groups (250 entries, README lines 306–1163) plus the 5 preset aliases, and the configuration-file locations, were read verbatim (correction round; the first draft's "about 300 names" was a summariser estimate) | A | Y1 |
| 3 | Advanced and expert settings | PARTIAL: Workarounds, `--compat-options`, extractor arguments (30 extractor headings, README lines 1851–1992; youtube and generic in detail) read; the deprecated-option sub-lists (82 entries, lines 2378–2499, incl. Developer options `--test`, `--load-pages`, `--allow-unplayable-formats`) read verbatim in the correction round; arguments of the other 28 extractor headings not analysed | A | Y1 |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED — not applicable: a command-line tool has no contextual or long-press actions; nothing was inspected (same handling as DSK-008, review F-10) | — | Y1 |
| 5 | Task details and context menus | PARTIAL: the per-item detail surface is the info JSON and the output-template fields; `--print`, `-J`, `--progress-template` read; the output-template section (lines 1277–1512, 112 field entries) is complete in the clone (the first draft's cut at `playlist_channel` was a tool limit); fields not analysed one by one | A | Y1 |
| 6 | Queue management and scheduling | PARTIAL: no queue or scheduler is documented; batch order controls read (`--batch-file`, `--playlist-items`, `--playlist-random`, `--lazy-playlist`, `--max-downloads`, `--break-on-existing`, sleep intervals). That no scheduler exists beyond the README is UNKNOWN, not proven | A | Y1 |
| 7 | Browser integrations and extensions | PARTIAL: browser integration is cookie reading only (`--cookies-from-browser`, 9 browsers, 5 keyrings); no official extension is mentioned in Y1; extensions outside the README NOT INVESTIGATED | A | Y1; Y5 |
| 8 | Protocols and file formats | PARTIAL: transfer protocols named in `--downloader` (http, ftp, m3u8, dash, rtmp), external downloaders, containers through ffmpeg, AES-128 HLS via pycryptodomex; fMP4 / CMAF, MMS, RTSP and the full site list not read row by row (count estimate only, conflict CY-1) | A | Y1; Y4 |
| 9 | Import and export | INSPECTED: batch file of URLs in; cookie file in and out; info JSON out and back in (`--load-info-json`); download archive file; configuration files; internet-shortcut files out | A | Y1 |
| 10 | Notifications and background behavior | INSPECTED: no notifications and no daemon; progress output controls (`--newline`, `--progress-template`, `--progress-delta`, `--console-title`, `--quiet`) and post-download command hooks (`--exec`) read | A | Y1 |
| 11 | Error handling and recovery | INSPECTED: `--ignore-errors` / `--abort-on-error`, retries (default 10) per file, fragment, file access and extractor, `--retry-sleep` functions, skip or abort on missing fragments, `--continue` / `--part`, playlist error limit; FAQ guidance on 403 / 429 | A | Y1; Y5 |
| 12 | Advanced configuration | PARTIAL: configuration-file priority order, `--alias`, preset aliases, plugin directories and `YTDLP_NO_PLUGINS` read; per-extractor arguments read only for youtube and generic in detail | A | Y1 |
| 13 | Accessibility and customization | PARTIAL: `--color`, `--encoding`, `--bidi-workaround` (right-to-left text in terminals); no GUI; screen-reader behaviour of terminal output NOT INVESTIGATED | A | Y1 |
| 14 | Developer APIs and integrations | PARTIAL: embedding API read in summary (`YoutubeDL` class, `extract_info`, `sanitize_info`, progress hooks, logger, custom post-processors, custom format selector); the full list of `YoutubeDL` options in source was not read | A | Y1 |
| 15 | Release-note-only features | PARTIAL: `Changelog.md` re-read in full from the clone (143 headings, 2026.10.26 back to yt-dlc); items found only there and checked: CVE fixes (2026.06.09, 2026.07.04, 2026.02.21 CVE-2026-26331 `--netrc-cmd` command injection), aria2c HLS/DASH removal, `--exec` safe conversions, minimum JS-runtime versions, 2026.10.21 self-updater MITM advisory, 2025.04.30 SABR-only warning; older entries searched by keyword only, not analysed release by release | A | Y3 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: `common.py` re-read in full from the clone for DRM refusal (lines 1224–1227), `has_drm` (lines 239–240) and the login hint (line 602); no other source file read; no testing | C | Y6 |
| 17 | Release history | PARTIAL: release tags (12 in 2026, 2026.01.29 … 2026.10.26) from the clone and all 143 `Changelog.md` headings (2026.10.26 at line 7 down to the yt-dlc history) listed; release contents analysed only for 2026.10.26 and 2026.10.21 and by keyword search for the rest | A | Y3; clone tags (Y2 D Low) |
| 18 | Developer documentation | PARTIAL: "Developing Plugins" and "EMBEDDING YT-DLP" sections read in summary; CONTRIBUTING.md (SRC-00410) and the wiki developer pages not re-read today | A | Y1; Y7 |

## Screen and setting inventory

yt-dlp has no screens. Each row is an option group or another configuration surface. Option names are verbatim from Y1.

| Screen or menu | Path to reach it | Items and options found | Status | Evidence class | Source IDs |
|---|---|---|---|---|---|
| General Options | command line / config file | `--update`, `--update-to`, `--ignore-errors`, `--abort-on-error`, `--list-extractors`, `--extractor-descriptions`, `--use-extractors`, `--default-search`, `--config-locations`, `--plugin-dirs`, `--js-runtimes`*, `--remote-components`*, `--flat-playlist`, `--live-from-start`, `--wait-for-video`, `--mark-watched`, `--color`, `--compat-options`, `--alias`, `--preset-alias` | INSPECTED | A | Y1 |
| Network Options | same | `--proxy`, `--socket-timeout`, `--source-address`, `--impersonate`*, `--list-impersonate-targets`*, `--force-ipv4`, `--force-ipv6`, `--enable-file-urls` (off by default "for security reasons") | INSPECTED | A | Y1 |
| Geo-restriction | same | `--geo-verification-proxy`*, `--xff`* | INSPECTED | A | Y1 |
| Video Selection | same | `--playlist-items`, `--min-filesize`, `--max-filesize`, `--date`, `--datebefore`, `--dateafter`, `--match-filters`, `--break-match-filters`, `--no-playlist`, `--yes-playlist`, `--age-limit`, `--download-archive`, `--max-downloads`, `--break-on-existing`, `--break-per-input`, `--skip-playlist-after-errors` | INSPECTED | A | Y1 |
| Download Options | same | `--concurrent-fragments` (default 1), `--limit-rate`, `--throttled-rate`, `--retries` (default 10), `--file-access-retries`, `--fragment-retries`, `--retry-sleep`, `--skip-unavailable-fragments`, `--abort-on-unavailable-fragments`, `--keep-fragments`, `--buffer-size`, `--resize-buffer`, `--http-chunk-size`, `--playlist-random`, `--lazy-playlist`, `--hls-use-mpegts`, `--download-sections`, `--downloader` (native, aria2c, axel, curl, ffmpeg, httpie, wget), `--downloader-args` | INSPECTED | A | Y1 |
| Filesystem Options | same | `--batch-file`, `--paths` (home, temp), `--output`, `--output-na-placeholder`, `--restrict-filenames`, `--windows-filenames`, `--trim-filenames`, `--no-overwrites`, `--force-overwrites`, `--continue`, `--part`, `--mtime`, `--write-description`, `--write-info-json`, `--write-playlist-metafiles`, `--clean-info-json`, `--write-comments`, `--load-info-json`, `--cookies`, `--cookies-from-browser`, `--cache-dir`, `--rm-cache-dir` | INSPECTED | A | Y1 |
| Thumbnail / Internet Shortcut | same | `--write-thumbnail`, `--write-all-thumbnails`, `--list-thumbnails`; `--write-link`, `--write-url-link`, `--write-webloc-link`, `--write-desktop-link` | INSPECTED | A | Y1 |
| Verbosity and Simulation | same | `--quiet`, `--no-warnings`, `--simulate`, `--ignore-no-formats-error`, `--skip-download`, `--print`, `--print-to-file`, `--dump-json`, `--dump-single-json`, `--force-write-archive`, `--newline`, `--no-progress`, `--console-title`, `--progress-template`, `--progress-delta`, `--verbose`, `--dump-pages`, `--write-pages`, `--print-traffic` | INSPECTED | A | Y1 |
| Workarounds | same | `--encoding`, `--legacy-server-connect`, `--no-check-certificates`, `--prefer-insecure`, `--add-headers`, `--bidi-workaround`, `--sleep-requests`, `--sleep-interval`, `--max-sleep-interval`, `--sleep-subtitles` | INSPECTED | A | Y1 |
| Video Format Options | same | `--format`, `--format-sort` (+ reset / force), `--video-multistreams`, `--audio-multistreams`, `--prefer-free-formats`, `--check-formats`, `--check-all-formats`, `--list-formats`, `--merge-output-format`; sort keys `hasvid, ie_pref, lang, quality, source, proto, vcodec, acodec, codec, vext, aext, ext, filesize, fs_approx, size, height, width, res, fps, hdr, channels, tbr, vbr, abr, br, asr` | INSPECTED | A | Y1 |
| Subtitle Options | same | `--write-subs`, `--write-auto-subs`, `--list-subs`, `--sub-format`, `--sub-langs` | INSPECTED | A | Y1 |
| Authentication Options | same | `--username`, `--password`, `--twofactor`, `--netrc`, `--netrc-location`, `--netrc-cmd`, `--video-password`, `--ap-mso`, `--ap-username`, `--ap-password`, `--ap-list-mso`, `--client-certificate`, `--client-certificate-key`, `--client-certificate-password` | INSPECTED | A | Y1 |
| Post-Processing Options | same | `--extract-audio`, `--audio-format`, `--audio-quality`, `--remux-video`, `--recode-video`, `--postprocessor-args`, `--keep-video`, `--post-overwrites`, `--embed-subs`, `--embed-thumbnail`, `--embed-metadata`, `--embed-chapters`, `--embed-info-json`, `--parse-metadata`, `--replace-in-metadata`, `--xattrs`, `--concat-playlist`, `--fixup`, `--ffmpeg-location`, `--exec`, `--convert-subs`, `--convert-thumbnails`, `--split-chapters`, `--remove-chapters`, `--force-keyframes-at-cuts`, `--use-postprocessor` | INSPECTED | A | Y1 |
| SponsorBlock Options | same | `--sponsorblock-mark`, `--sponsorblock-remove`, `--sponsorblock-chapter-title`, `--no-sponsorblock`, `--sponsorblock-api` | INSPECTED | A | Y1 |
| Extractor Options | same | `--extractor-retries`, `--allow-dynamic-mpd`, `--ignore-dynamic-mpd`, `--hls-split-discontinuity`, `--extractor-args` | INSPECTED | A | Y1 |
| Extractor arguments (per site) | `--extractor-args KEY:ARGS` (30 extractor headings) | youtube: `player_client` (default `tv_samsung,visionos,web`), `po_token`*, `fetch_pot`*, `pot_trace`*, `jsc_trace`*, `player_js_variant`, `player_skip`, `formats`, `lang`, `max_comments` …; youtube-ejs `jitless`*; youtubepot-webpo*; youtubetab `skip`, `approximate_date`; generic `fragment_query`, `variant_query`, `key_query`, `hls_key`, `is_live`, `impersonate`*; 25 more extractor headings named only | PARTIAL | A | Y1 |
| Preset Aliases | `-t NAME` | `mp3`, `aac`, `mp4`, `mkv`, `sleep` | INSPECTED | A | Y1 |
| Configuration files | portable, home, user, system locations | `--config-locations` file; portable `yt-dlp.conf`; home path; `${XDG_CONFIG_HOME}` and `~`; `/etc/yt-dlp.conf`, `/etc/yt-dlp/config`, `/etc/yt-dlp/config.txt` | INSPECTED | A | Y1 |
| Plugins | plugin folders, pip, zip / egg / whl | extractor and postprocessor plugins; "Use plugins at your own risk"; "there are no checks performed on plugin code"; `YTDLP_NO_PLUGINS` disables loading | INSPECTED | A | Y1 |
| Embedding API | Python import | `YoutubeDL` context manager, `download`, `extract_info`, `sanitize_info`, `download_with_info_file`, `progress_hooks`, `logger`, `postprocessors`, `match_filter`, `add_post_processor(..., when='pre_process')`, callable format selector | PARTIAL | A | Y1 |
| Release channels | `--update-to CHANNEL@TAG` | stable, nightly, master; other repositories allowed with "no verification" | INSPECTED | A | Y1 |
| Developer / deprecated options | README "CHANGES FROM YOUTUBE-DL" (lines 2378–2499) | 82 option entries in eight sub-lists (Almost redundant, Redundant, Not recommended, Developer, Old aliases, Sponskrub, No longer supported, Removed); Developer options: `--test`, `--load-pages`, `--allow-unplayable-formats` ("List unplayable formats also"), "not intended to be used by the end-user" | INSPECTED (labels read verbatim in the correction round; effects not traced in source) | A | Y1 |

\* restricted or infeasible (access-control circumvention, Research_Standards §8 / §23; D-082 (2)) — recorded as a competitor fact only, never as a feature of our product. See §8.

## Sections

### 1. Application identity and developer

yt-dlp, a command-line audio and video downloader written in Python and a fork of youtube-dl (Y7 §2, A via its S1). Maintained by the `yt-dlp` GitHub organisation (repository https://github.com/yt-dlp/yt-dlp; Y1). The registry's developer field reads UNKNOWN (Y11); no person or company is named as developer in the pages read. Popularity (E): 208,853 GitHub stars, last push 2026-11-17 (Y11, GitHub search API). The same product is registered twice: ADJ-001 (product) and TEC-010 (embedded engine); TEC-011 yt-dlp-ejs is its JavaScript challenge component, which is restricted (§8).

### 2. Supported platforms

| Platform | Evidence | Class |
|---|---|---|
| Any OS with CPython or PyPy 3.11+ | "Python versions 3.11+ (CPython and PyPy) are supported" (README line 196); platform-independent zipimport binary `yt-dlp` "Needs Python" | A (Y1) |
| Windows 10+ x64 (also 32-bit and ARM64 builds) | `yt-dlp.exe`; 2026.10.26: "official Windows binaries now require Windows 10 or later" | A (Y1; Y3 line 12); Y2 D Low |
| macOS 10.15+ (universal) | `yt-dlp_macos` | A (Y1) |
| Linux glibc 2.17+ x86_64 and aarch64; musl builds | `yt-dlp_linux`, `yt-dlp_linux_aarch64` | A (Y1) |
| Android | No official build. Runs inside apps through youtubedl-android (Seal, YTDLnis) or, as ADR-010 proposes, Chaquopy | D (Y7 §2, §4); project ADR (Y10) |

### 3. Current version and research date

Current stable: **2026.10.26** (26 Oct 2026), preceded by 2026.10.21 (clone tags and Y3, A; also Y2, D Low). Its notes: minimum Python raised to 3.11 ("Remove Python 3.10 support"), Windows binaries need Windows 10+, brotli 1.2.1 and curl-cffi 0.17.0 in the executables (Y3, A; also Y2, D Low). `Changelog.md` agrees: its newest heading is `### 2026.10.26` (line 7, present since commit f264a6c of 26 Oct; verbatim read from the clone), with the same Important changes (Python 3.11 minimum, Windows 10+, brotli 1.2.1, curl-cffi 0.17.0). The first draft's conflict CY-2 is withdrawn (D-090 correction round). Discovery record and Tier 1 list also give 2026.10.26 (Y11). Research date 2026-11-18.

### 4. Official documentation and sources

README with INSTALLATION, USAGE AND OPTIONS, CONFIGURATION, OUTPUT TEMPLATE, FORMAT SELECTION, MODIFYING METADATA, EXTRACTOR ARGUMENTS, PLUGINS, EMBEDDING YT-DLP, CHANGES FROM YOUTUBE-DL, CONTRIBUTING, WIKI (Y1); supported-sites list (Y4); wiki FAQ (Y5), EJS and PO-Token wiki pages (Y7, not re-read); releases with SHA2-256SUMS / SHA2-512SUMS and `.sig` files (Y1 README lines 128–136; also Y2, D Low); Changelog.md (Y3); THIRD_PARTY_LICENSES.txt named in Y1 (not read).

### 5. Complete feature inventory

All 102 master rows with yt-dlp in `found_in` (Y9), each checked against the sources read today. Result: **91 CONFIRMED** (of which 5 are restricted or infeasible, class (a), and 3 are kept only with a class (b) boundary or held for counsel), **7 PARTIAL**, **4 not confirmed** (3 NOT FOUND, 1 not applicable) — after the D-090 correction round (B-0386 and B-0486 moved from NOT FOUND to PARTIAL on the verbatim reads of Y3 and Y4). Six more rows mention yt-dlp only in their text (B-0013, B-0277, B-0340, B-0341, B-0558, C-0294); they describe YTDLnis / Seal or YouTube downloading and are not yt-dlp claims. Feature status vocabulary: CONFIRMED here means "Officially documented, not independently verified" (read, never tested). EV IDs not assigned.

| Feature ID | Feature (master) | Tier | Android feasibility | Result in this audit | Class | Evidence |
|---|---|---|---|---|---|---|
| A-0033 | Fixed-size HTTP chunk requests against throttling | T1 | high | CONFIRMED | A | Y1 Download Options `--http-chunk-size` |
| A-0034 | Throttle detection and re-extraction | T1 | medium | CONFIRMED — class (c) held for counsel | A | Y1 `--throttled-rate`; Circumvention_Exclusions §4 |
| A-0043 | External downloader engine (aria2c) | T1 | blocked | CONFIRMED (HTTP/FTP); aria2c HLS/DASH removed | A | Y1 `--downloader` (native, aria2c, axel, curl, ffmpeg, httpie, wget); Y3 2026.06.09 CVE-2026-50574 removed aria2c HLS/DASH support |
| A-0074 | Separate retry counters and backoff functions | T1 | high | CONFIRMED | A | Y1 `--retries` (default 10), `--fragment-retries`, `--file-access-retries`, `--extractor-retries`, `--retry-sleep [TYPE:]EXPR` |
| A-0125 | Random rate range per file | T3 | high | NOT FOUND for yt-dlp | F | Y1 verbatim: `-r, --limit-rate RATE` takes one value ("e.g. 50K or 4.2M", line 559); random sleep only (`--min-sleep-interval` / `--max-sleep-interval`). No range syntax documented; options source not read (T-Y-03 narrowed) |
| A-0156 | HLS (m3u8) as a download protocol | T0 | high | CONFIRMED | A | Y1 `--hls-use-mpegts`, `--concurrent-fragments` (dash/hlsnative) |
| A-0157 | MPEG-DASH (mpd) as a download protocol | T0 | high | CONFIRMED | A | Y1 `--allow-dynamic-mpd`, `--concurrent-fragments` (dash) |
| A-0235 | Bind to interface or source address | T1 | medium | CONFIRMED | A | Y1 Network `--source-address` |
| A-0264 | TLS client certificate (mTLS) | T1 | high | CONFIRMED | A | Y1 Authentication `--client-certificate`, `--client-certificate-key`, `--client-certificate-password` |
| A-0266 | Browser TLS-fingerprint imitation | T1 | restricted or infeasible | CONFIRMED — restricted or infeasible (class (a); competitor fact only) | A | Y1 `--impersonate CLIENT[:OS]`, `--list-impersonate-targets`; curl_cffi dependency; class (a) A-0266 EXCLUDED |
| A-0277 | Load / save cookie files | T1 | high | CONFIRMED | A | Y1 `--cookies FILE` (Netscape format, read and dump) |
| A-0280 | Per-site cookie generation via WebView login | T1 | high | NOT APPLICABLE to yt-dlp (no WebView); not confirmed | F | Row describes Seal / YTDLnis WebView login; yt-dlp only consumes the cookie file (Y1) |
| A-0288 | netrc credentials file | T1 | high | CONFIRMED | A | Y1 `--netrc`, `--netrc-location`, `--netrc-cmd` |
| A-0252 | Fake X-Forwarded-For header | T3 | restricted or infeasible | CONFIRMED — restricted or infeasible (class (a); competitor fact only) | A | Y1 Geo-restriction `--xff`; class (a) A-0252 EXCLUDED |
| A-0281 | Cookies from an installed browser profile | T3 | blocked | CONFIRMED — class (b) with boundary (see §8) | A | Y1 `--cookies-from-browser BROWSER[+KEYRING][:PROFILE][::CONTAINER]`; browsers brave, chrome, chromium, edge, firefox, opera, safari, vivaldi, whale |
| A-0291 | Site login with 2FA | T3 | medium | CONFIRMED | A | Y1 `--username`, `--password`, `--twofactor` |
| A-0520 | Random delay between downloads | T1 | high | CONFIRMED | A | Y1 Workarounds `--sleep-requests`, `--sleep-interval`, `--max-sleep-interval`, `--sleep-subtitles` |
| B-0273 | Site extractor framework | T1 | medium | CONFIRMED (supportedsites.md has 1,734 entries; master's "about 1,900" not supported — CY-1) | A | Y1 `--list-extractors`; Y4 supported-sites list (1,734 entry lines, verbatim count) |
| B-0274 | Generic extractor fallback | T1 | medium | CONFIRMED | A | Y5 FAQ: generic extractor makes support undetectable in advance |
| B-0275 | Self-update of the extractor engine | T1 | medium | CONFIRMED | A | Y1 `--update`, `--update-to [CHANNEL]@[TAG]`; channels stable, nightly, master |
| B-0278 | JS challenge solving (EJS) | T1 | restricted or infeasible | CONFIRMED — restricted or infeasible (class (a); competitor fact only) | A | Y1 `--js-runtimes` (deno, node, quickjs, bun; only deno on by default), `--remote-components` (none allowed by default); Y3 2026.06.09 minimum Deno 2.3 / Node 22, Bun deprecated; class (a) B-0278 EXCLUDED |
| B-0279 | PO token provisioning | T1 | restricted or infeasible | CONFIRMED — restricted or infeasible (class (a); competitor fact only) | A | Y1 extractor args `youtube:po_token`, `fetch_pot`, `pot_trace`; class (a) B-0279 EXCLUDED |
| B-0280 | Player-client selection | T1 | medium | CONFIRMED | A | Y1 `youtube:player_client` (default `tv_samsung,visionos,web`) |
| B-0281 | Extractor arguments | T1 | medium | CONFIRMED | A | Y1 `--extractor-args KEY:ARGS`; 30 extractor headings with documented arguments (lines 1851–1992) |
| B-0283 | Extractor plugin system | T1 | low | CONFIRMED | A | Y1 PLUGINS: extractor and postprocessor plugins; "there are no checks performed on plugin code"; `YTDLP_NO_PLUGINS` |
| B-0297 | Format listing | T1 | medium | CONFIRMED | A | Y1 `--list-formats` |
| B-0299 | Format sorting string | T1 | medium | CONFIRMED | A | Y1 `--format-sort`; default sort `lang,quality,res,fps,hdr:12,vcodec,channels,acodec,size,br,asr,proto,ext,hasaud,source,id` |
| B-0300 | Quality / codec / container presets | T1 | medium | CONFIRMED | A | Y1 Preset Aliases `-t mp3`, `-t aac`, `-t mp4`, `-t mkv`, `-t sleep` |
| B-0303 | Multiple audio / video streams in one file | T1 | medium | CONFIRMED | A | Y1 `--video-multistreams`, `--audio-multistreams` |
| B-0304 | Merge output container choice | T1 | medium | CONFIRMED | A | Y1 `--merge-output-format` |
| B-0307 | Audio extraction with format and quality | T1 | medium | CONFIRMED | A | Y1 `--extract-audio`, `--audio-format`, `--audio-quality` |
| B-0308 | Dubbed audio / preferred language | T1 | medium | CONFIRMED | A | Y1 sort key `lang` |
| B-0315 | Playlist download | T1 | medium | CONFIRMED | A | Y1 `--playlist-items`, `--flat-playlist`, `--lazy-playlist`, `--yes-playlist` |
| B-0319 | Channel download | T1 | medium | PARTIAL | A | Y1 `youtubetab` extractor arguments; "all uploads of a channel" not stated as such |
| B-0330 | Download archive | T1 | high | CONFIRMED | A | Y1 `--download-archive`, `--force-write-archive` |
| B-0331 | Search as input | T1 | medium | CONFIRMED | A | Y1 `--default-search` |
| B-0346 | Custom post-processor arguments / extra flags per item | T1 | medium | CONFIRMED | A | Y1 `--postprocessor-args` |
| B-0350 | Subtitle download with language list | T1 | medium | CONFIRMED | A | Y1 `--write-subs`, `--write-auto-subs`, `--list-subs`, `--sub-langs` |
| B-0351 | Embed subtitles | T1 | medium | CONFIRMED | A | Y1 `--embed-subs` |
| B-0353 | Subtitle format conversion | T1 | medium | CONFIRMED | A | Y1 `--convert-subs` |
| B-0357 | HLS AES-128 clear-key decryption | T1 | high | CONFIRMED — class (b) with boundary | A | Y1 dependency pycryptodomex "AES-128 HLS"; generic extractor args `hls_key`, `key_query` are class (c) like B-0358 |
| B-0364 | Merge separate audio and video | T1 | medium | CONFIRMED | A | Y1 ffmpeg "needed for merging"; `--merge-output-format` |
| B-0373 | Download sections / clip by time or chapter | T1 | medium | CONFIRMED | A | Y1 `--download-sections`, `--force-keyframes-at-cuts` |
| B-0377 | Concurrent fragment downloads | T1 | high | CONFIRMED | A | Y1 `--concurrent-fragments` (default 1) |
| B-0379 | Keep fragments | T1 | high | CONFIRMED | A | Y1 `--keep-fragments` |
| B-0386 | SABR-era YouTube delivery handling | T1 | low | PARTIAL — only a warning is documented | A | No SABR text in Y1; Y3 (full read) has one entry, 2025.04.30 line 1289: "Improve warning for SABR-only/SSAP player responses". No SABR download support documented. Class (c) held for counsel |
| B-0389 | Live stream recording | T1 | medium | PARTIAL | A | Y1 live-related options exist (`--live-from-start`, `--wait-for-video`, `--hls-use-mpegts`); a general "record live stream" statement was not read |
| B-0391 | Live from start | T1 | medium | CONFIRMED | A | Y1 `--live-from-start` |
| B-0392 | Wait for scheduled video | T1 | medium | CONFIRMED | A | Y1 `--wait-for-video` |
| B-0403 | Embed thumbnail / cover art | T1 | medium | CONFIRMED | A | Y1 `--embed-thumbnail`, `--convert-thumbnails`; mutagen / AtomicParsley dependencies |
| B-0404 | Save thumbnail as file | T1 | high | CONFIRMED | A | Y1 `--write-thumbnail`, `--write-all-thumbnails` |
| B-0405 | Embed metadata tags | T1 | medium | CONFIRMED | A | Y1 `--embed-metadata` |
| B-0409 | Embed chapters | T1 | medium | CONFIRMED | A | Y1 `--embed-chapters` |
| B-0410 | Split by chapters | T1 | medium | CONFIRMED | A | Y1 `--split-chapters` |
| B-0413 | Metadata sidecar files | T1 | high | CONFIRMED | A | Y1 `--write-info-json`, `--write-description`, `--clean-info-json` |
| B-0420 | SponsorBlock: mark segments as chapters | T1 | medium | CONFIRMED | A | Y1 `--sponsorblock-mark`, `--sponsorblock-chapter-title`, `--sponsorblock-api`; category list not re-read |
| B-0421 | SponsorBlock: remove segments | T1 | medium | CONFIRMED | A | Y1 `--sponsorblock-remove` |
| B-0313 | 4K / 8K and AV1 recognition | T2 | medium | PARTIAL | A | Y1 sort keys `res`, `hdr`, `vcodec`; "4K/8K recognition" is not a yt-dlp statement |
| B-0387 | RTMP / MMS / RTSP legacy streams | T2 | low | PARTIAL | A | Y1 `--downloader` protocol prefix `rtmp`; rtmpdump deprecated; MMS / RTSP not seen |
| B-0425 | DRM detection and refusal | T2 | high | CONFIRMED | C | Y6 `report_drm` raises "This video is DRM protected" as an expected no-formats error; format field `has_drm` |
| B-0285 | Geo-verification proxy and X-Forwarded-For workaround | T3 | restricted or infeasible | CONFIRMED — restricted or infeasible (class (a); competitor fact only) | A | Y1 `--geo-verification-proxy`, `--xff`; class (a) B-0285 EXCLUDED |
| B-0298 | Format selection expressions | T3 | medium | CONFIRMED | A | Y1 FORMAT SELECTION filters and operators |
| B-0302 | Check formats before download | T3 | medium | CONFIRMED | A | Y1 `--check-formats`, `--check-all-formats` |
| B-0305 | Prefer free formats | T3 | medium | CONFIRMED | A | Y1 `--prefer-free-formats` |
| B-0312 | HDR / Dolby Vision / VVC awareness | T3 | medium | CONFIRMED | A | Y1 sort key `hdr` |
| B-0324 | Date filters | T3 | medium | CONFIRMED | A | Y1 `--date`, `--datebefore`, `--dateafter` |
| B-0325 | Match filters | T3 | medium | CONFIRMED | A | Y1 `--match-filters`, `--break-match-filters` |
| B-0326 | File-size limits for items | T3 | medium | CONFIRMED | A | Y1 `--min-filesize`, `--max-filesize` |
| B-0327 | Age limit | T3 | medium | CONFIRMED | A | Y1 `--age-limit` |
| B-0328 | Max downloads / break on existing | T3 | medium | CONFIRMED | A | Y1 `--max-downloads`, `--break-on-existing`, `--break-per-input` |
| B-0329 | Skip playlist after N errors | T3 | medium | CONFIRMED | A | Y1 `--skip-playlist-after-errors` |
| B-0342 | Config files, aliases and presets | T3 | medium | CONFIRMED | A | Y1 CONFIGURATION file locations; `--alias`, `--config-locations` |
| B-0343 | Simulate / JSON metadata dump | T3 | medium | CONFIRMED | A | Y1 `--simulate`, `--dump-json`, `--dump-single-json`, `--print`; EMBEDDING advice to use `-J`/`--print` |
| B-0344 | Custom progress template | T3 | medium | CONFIRMED | A | Y1 `--progress-template`, `--progress-delta` |
| B-0345 | Compatibility options | T3 | medium | CONFIRMED | A | Y1 `--compat-options` |
| B-0359 | HLS fMP4 / CMAF segments | T3 | medium | NOT FOUND in the sources read (status likely) | F | No "fMP4" or "CMAF" text in Y1 or Y3 (both read in full, keyword search). UNKNOWN in source, task T-Y-04 |
| B-0360 | HLS discontinuities and ad-segment filtering | T3 | medium | CONFIRMED (yt-dlp part) | A | Y1 `--hls-split-discontinuity`; `--ad-keyword` is N_m3u8DL-RE, not yt-dlp |
| B-0369 | MPEG-TS container for live HLS | T3 | high | CONFIRMED | A | Y1 `--hls-use-mpegts` |
| B-0371 | Multi-audio and multi-subtitle muxing | T3 | medium | CONFIRMED (via multistreams) | A | Y1 `--audio-multistreams`, `--embed-subs`; `--mux-import` is N_m3u8DL-RE |
| B-0372 | Partial range of a stream | T3 | medium | CONFIRMED | A | Y1 `--download-sections` |
| B-0378 | Skip or abort on unavailable fragments | T3 | high | CONFIRMED | A | Y1 `--skip-unavailable-fragments`, `--abort-on-unavailable-fragments` |
| B-0380 | HTTP chunk size for throttled hosts | T3 | high | CONFIRMED | A | Y1 `--http-chunk-size` |
| B-0398 | Username / password, 2FA and netrc | T3 | medium | CONFIRMED | A | Y1 `-u`/`-p`, `--twofactor`, `--netrc` |
| B-0400 | Video password | T3 | medium | CONFIRMED | A | Y1 `--video-password` |
| B-0401 | TV-provider (Adobe Pass) login | T3 | low | CONFIRMED | A | Y1 `--ap-mso`, `--ap-username`, `--ap-password`, `--ap-list-mso` |
| B-0408 | Parse / replace metadata by regex | T3 | medium | CONFIRMED | A | Y1 MODIFYING METADATA `--parse-metadata`, `--replace-in-metadata` |
| B-0411 | Remove chapters by regex | T3 | medium | CONFIRMED | A | Y1 `--remove-chapters` |
| B-0412 | Embed info JSON | T3 | medium | CONFIRMED | A | Y1 `--embed-info-json` |
| B-0415 | Internet shortcut files | T3 | high | CONFIRMED | A | Y1 `--write-link`, `--write-url-link`, `--write-webloc-link`, `--write-desktop-link`; Y3 CVE-2026-55404 / CVE-2026-50023 hardening |
| B-0416 | Extended attributes | T3 | low | CONFIRMED | A | Y1 `--xattrs` |
| B-0417 | Comments download | T3 | medium | CONFIRMED | A | Y1 `--write-comments`; `youtube:max_comments` |
| B-0418 | Container fixups | T3 | medium | CONFIRMED | A | Y1 `--fixup` |
| B-0419 | Concatenate playlist into one file | T3 | medium | CONFIRMED | A | Y1 `--concat-playlist` |
| B-0486 | Social-media profile saver | T2 | medium | PARTIAL | A | Y4 lists user / profile extractors, e.g. `instagram:user` "Instagram user profile (**Currently broken**)" (line 579), `tiktok:user` (line 1411), `dailymotion:user`; they download a profile's media, not a profile archive as the row describes |
| B-0526 | Remux container | T1 | medium | CONFIRMED | A | Y1 `--remux-video` |
| B-0527 | Transcode / convert format | T1 | medium | CONFIRMED | A | Y1 `--recode-video` |
| B-0544 | Restrict and trim file names | T1 | high | CONFIRMED | A | Y1 `--restrict-filenames`, `--windows-filenames`, `--trim-filenames` |
| B-0545 | Output name templates | T1 | high | CONFIRMED | A | Y1 `--output`; OUTPUT TEMPLATE section |
| B-0537 | Media-server naming presets | T3 | high | PARTIAL (inference in the row itself) | A | Y1 output templates exist; no media-server preset is documented |
| B-0548 | Path routing by file role | T3 | medium | CONFIRMED | A | Y1 `--paths [TYPES:]PATH` (home, temp) |
| B-0560 | Duplicate detection by content hash | T3 | high | NOT FOUND for yt-dlp | F | yt-dlp de-duplicates by archive ID (`--download-archive`), not by content hash; the row text cites only gallery-dl. Remove yt-dlp from found_in, or task T-Y-05 |
| B-0667 | Exec hooks in extractor tools | T3 | low | CONFIRMED | A | Y1 `--exec [WHEN:]CMD`; Y3 2026.06.09 `--exec` safe conversions only |
**Proposed new rows (features the master lacks; proposed, not added — owner Phase 4 / master-list owner).**

| Proposed ID | Category | Feature | Description | Tier (proposed) | Android feasibility (proposed) | Class | Source |
|---|---|---|---|---|---|---|---|
| P-ADJ001-01 | B3 Media and stream download | Mark as watched on the site | `--mark-watched` marks the item watched in the user's own account (changes account state; off by default) | T3 | medium (via engine) | A | Y1 General |
| P-ADJ001-02 | B3 Media and stream download | Resume from saved metadata | `--load-info-json` re-runs a download from a saved info JSON without re-extracting | T3 | medium | A | Y1 Filesystem |
| P-ADJ001-03 | B3 Media and stream download | Extractor allow / deny list | `--use-extractors` limits which extractors may run; `--list-extractors`, `--extractor-descriptions` | T3 | medium | A | Y1 General |
| P-ADJ001-04 | C7 Statistics, logs and diagnostics | Request and page dump for diagnostics | `--print-traffic`, `--dump-pages`, `--write-pages` write HTTP traffic or fetched pages for bug reports (privacy: contains cookies and URLs; must stay opt-in and local) | T3 | high | A | Y1 Verbosity |
| P-ADJ001-05 | B3 Media and stream download | Per-site "currently broken" status | The supported-sites list marks 136 of its 1,734 entries "Currently broken" (verbatim count, clone 2d596f4); the product could show a support status before the user tries | T3 | high (data only) | A | Y4 |
| P-ADJ001-06 | A1 Download engine | File-access retries | `--file-access-retries` retries when the output file is locked by another process | T3 | high | A | Y1 Download |
| P-ADJ001-07 | B3 Media and stream download | In-process embedding API with hooks | Library use with progress hooks, logger, pre- and post-process hooks and a callable format selector; JSON output recommended over parsing stdout | T3 | medium (inside the pack, ADR-009 IPC) | A | Y1 Embedding |
| P-ADJ001-08 | B3 Media and stream download | Pin or roll back the engine version | `--update-to CHANNEL@TAG` selects stable / nightly / master or a fixed tag; other repositories allowed but "no verification is done" | T3 | medium (ADR-010 rollback) | A | Y1 Update |
| P-ADJ001-09 | B3 Media and stream download | Random playlist order | `--playlist-random` downloads playlist items in random order | T3 | high | A | Y1 Download |
| P-ADJ001-10 | A3 Network | Credential helper command | `--netrc-cmd` obtains credentials for an extractor from an external command (desktop password managers); Android analogue: credential provider / Keystore. Note: 2026.02.21 fixed CVE-2026-26331 "Arbitrary command injection with the `--netrc-cmd` option" — the Android analogue must not run shell commands | T3 | medium | A | Y1 Authentication; Y3 line 401 |

Items deliberately **not** proposed as rows: `--remote-components`, `--js-runtimes`, `jitless`, `jsc_trace`, `po_token`, `fetch_pot`, `pot_trace`, youtubepot-webpo, `--impersonate`, `generic:impersonate` (class (a), §8); generic `hls_key` / `key_query` (class (c), same question as B-0358); `--no-check-certificates`, `--prefer-insecure`, `--legacy-server-connect` (they weaken §24 safe connections; recorded in §15 only).

### 6. Advanced features

Format selection language with filters and sorting (B-0298, B-0299); download sections by time or chapter (B-0373); live from start and wait-for-video (B-0391, B-0392); concurrent fragments (B-0377); download archive (B-0330); match filters with break variants (B-0325); metadata parsing and replacement (B-0408); SponsorBlock marking and removal (B-0420, B-0421; database licence not confirmed per the master note); external downloaders per protocol (A-0043); extractor and post-processor plugins (B-0283); embedding API (P-ADJ001-07). All A (Y1).

### 7. Small features and settings

Output placeholder for missing fields (`--output-na-placeholder`); file modification time from server (`--mtime`, matches A-0137 / B-0539 family); playlist meta-files; console title; progress delta; subtitle sleep; Windows-safe names; buffer size and resize; cache directory controls; preset aliases `-t mp3 / aac / mp4 / mkv / sleep` (Y1, A).

### 8. Hidden or less obvious capabilities — and the circumvention boundary (D-082, Circumvention_Exclusions.md)

| Capability | yt-dlp surface | Class | Treatment |
|---|---|---|---|
| Browser TLS / HTTP fingerprint impersonation | `--impersonate`, `--list-impersonate-targets`, `generic:impersonate`; curl_cffi dependency (curl-cffi 0.17.0 in 2026.10.26 executables) | (a) | **Restricted or infeasible** (A-0266 EXCLUDED). Competitor fact only |
| Fake client address / geo workaround | `--xff`, `--geo-verification-proxy` | (a) | **Restricted or infeasible** (A-0252, B-0285 EXCLUDED) |
| JavaScript challenge solving | yt-dlp-ejs with `--js-runtimes` (deno default; node, quickjs, bun), `--remote-components` (none allowed by default), `youtube-ejs:jitless`, `jsc_trace`; 2026.06.09 raised minimum Deno 2.3 / Node 22 | (a) | **Restricted or infeasible** (B-0278 EXCLUDED; ADR-010 refusal rule) |
| Proof-of-origin (PO) tokens | `youtube:po_token`, `fetch_pot`, `pot_trace`, youtubepot-webpo provider args; some clients "require a po_token for their formats to be downloadable" | (a) | **Restricted or infeasible** (B-0279 EXCLUDED) |
| DRM | yt-dlp refuses: `report_drm` → "This video is DRM protected" as an expected no-formats error; formats carry `has_drm` (`'maybe'` = "may have DRM and has to be tested before download") (Y6 lines 239–240, 1224–1227, C). Developer option `--allow-unplayable-formats` reads only "List unplayable formats also" and is "not intended to be used by the end-user" (Y1 lines 2432–2437); its effect in source NOT INVESTIGATED | refusal = (b) B-0425 | yt-dlp's own refusal matches NFR-LEG-01; any DRM capture or decryption is **restricted or infeasible** |
| Cookies from the user's own browser | `--cookies-from-browser BROWSER[+KEYRING][:PROFILE][::CONTAINER]`; 9 browsers, keyrings basictext, gnomekeyring, kwallet 5/6; secretstorage dependency for Chromium on Linux; login hint "Use --cookies-from-browser or --cookies for the authentication" (Y6) | **(b)** with boundary | Boundary: only the user's own browser profile on the same device, for sites where the user has an account; cookies sent only to the requested origin (as B-0402); never exported, shared or harvested. Y5 warns an export holds cookies "for ALL sites" — the product must not create whole-jar exports. On Android another app's browser store is unreadable (A-0281 blocked); the class (b) substitute is in-app WebView login (A-0280) |
| Player-client selection | `youtube:player_client` chooses which YouTube client identity to request as (default `tv_samsung,visionos,web`) | **not classed** | B-0280 is not in Circumvention_Exclusions.md. Question for Team P (task T-Y-08): plain API choice (b) or imitation of official clients to pass an access check (a)? Not proposed as a feature until classed |
| Throttle detection and re-extraction | `--throttled-rate` | (c) | Held for counsel (A-0034) |
| Supplying an HLS key to the generic extractor | generic `hls_key`, `key_query` | (c) | Same question as B-0358; not proposed |
| Extractors that de-obfuscate signed or ciphered URLs | inside extractors | (c), document level | ADR-010 holds the pack for counsel (R10); which extractors do so NOT INVESTIGATED |

Other less obvious capabilities (ordinary): `--enable-file-urls` is off by default "for security reasons"; plugins load "even if not invoked" (`YTDLP_NO_PLUGINS` disables); `allow-unsafe-ext` and `allow-unsafe-exec-expansion` compat options "can enable remote code execution" (Y1, A).

### 9. Download engine technologies

Native downloader for HTTP and HLS / DASH fragments, or external downloaders aria2c, axel, curl, ffmpeg, httpie, wget chosen per protocol (http, ftp, m3u8, dash, rtmp) (Y1). Since 2026.06.09 aria2c no longer handles HLS / DASH (CVE-2026-50574, arbitrary code execution through manifest downloads) (Y3). ffmpeg / ffprobe "strongly recommended" for merging and post-processing; pycryptodomex for AES-128 HLS; mutagen / AtomicParsley for thumbnails; optional certifi, brotli, websockets, requests (Y1). Python 3.11+.

### 10. Supported protocols and file types

HTTP(S), FTP, HLS (m3u8), DASH (mpd, including dynamic MPD with `--allow-dynamic-mpd`), RTMP through external tools (rtmpdump deprecated), `file://` only when enabled (Y1). Output containers through ffmpeg merge, remux and recode; subtitle and thumbnail conversion; internet shortcuts `.url`, `.webloc`, `.desktop` (restricted to `--write-link` by CVE-2026-50023) (Y1, Y3). Site coverage: supported-sites list, count disputed (CY-1); the list says "Not all sites listed here are guaranteed to work" and "The only reliable way to check if a site is supported is to try it" (Y4); many entries carry a netrc-machine tag (login may be needed). Site policy: piracy-focused sites are excluded at maintainers' discretion (Y5).

### 11. Browser integrations

Cookie reading from nine browsers (class (b), §8). No browser extension in the official documentation read. Third-party front-ends (MeTube, Seal, YTDLnis …) are separate registry records.

### 12. Automation capabilities

Batch-file input; configuration files and aliases; download archive for incremental runs; match / date / size filters; `--exec` hooks at stated times (2026.06.09: only safe conversions, `%(...)q`); `--print` / `--print-to-file`; JSON output; plugins; embedding API with hooks (Y1, Y3).

### 13. User interface and customization

Command line only: `--color`, `--console-title`, progress template and delta, `--newline`, `--quiet`, `--verbose`, `--bidi-workaround`, `--encoding` (Y1). No GUI, themes or localisation of messages documented.

### 14. Performance characteristics

No measurements (none taken; none published in the sources read). Defaults that bound throughput: 1 concurrent fragment, 10 retries (Y1). `--http-chunk-size` exists because YouTube throttles large chunks (team6, A via its S1/S5; not re-read). Plugins are all imported at start even when unused (Y1).

### 15. Security and privacy (six essential considerations only)

| Consideration | What is known | Class |
|---|---|---|
| Secure credential storage | Credentials come from command-line options, a `.netrc` file (`--netrc-location`) or a helper command (`--netrc-cmd`); cookies are kept in a Netscape-format text file. FAQ: an exported cookie file holds cookies "for ALL sites" — "take care in not letting this text file fall into the wrong hands". Encrypted storage NOT documented | A (Y1, Y5) |
| Safe network connections | Certificate validation is on unless the user passes `--no-check-certificates` ("Suppress HTTPS certificate validation"); `--prefer-insecure` and `--legacy-server-connect` are further opt-outs; `--enable-file-urls` off by default; optional certifi CA bundle | A (Y1) |
| Authentication compatibility | Username / password, two-factor code, netrc, video password, Adobe Pass TV-provider login, TLS client certificates, cookie file, cookies from the user's browser (class (b)) | A (Y1) |
| Basic data protection | Release notes record fixes: cookie leak in the curl downloader (CVE-2026-50019, 2026.06.09), command injection via `--write-link` output (CVE-2026-55404, 2026.07.04), command injection via `--netrc-cmd` (CVE-2026-26331, 2026.02.21), `--exec` restricted to safe conversions (2026.06.09) — recorded as release-note facts; security research is deferred (§25) | A (Y3) |
| File integrity verification | Releases publish SHA2-256SUMS and SHA2-512SUMS with GPG `.sig` files ("gpg --verify SHA2-256SUMS.sig SHA2-256SUMS", README lines 128–136); `--update-to` another repository: "there is no verification done for binaries from different repositories" (line 174). 2026.10.21 notes: "Old yt-dlp executables are vulnerable to man-in-the-middle attacks"; users who may be targeted should avoid the self-updater and install the release manually (Y3 lines 40–43; certifi advisory). Hash checking of downloaded media: none documented (UNKNOWN) | A (Y1, Y3) |
| Safe archive extraction | Not applicable: yt-dlp extracts no archives. Plugin `.zip` / `.egg` / `.whl` loading exists; how archives are read NOT INVESTIGATED | A (Y1) |

### 16. Offline capabilities

Post-processing from a saved info JSON (`--load-info-json`), `--fixup`, remux / recode and metadata steps run on local files; extraction itself needs the network. Beyond this NOT INVESTIGATED.

### 17. Limitations

Sites break and need engine updates ("sites break weekly", team6 / master B-0275 note); YouTube needs the excluded challenge solver and PO tokens for full support (Y1 dependencies; Y7) — so B-0277 may not work without them; DRM refused (Y6); FAQ: 429 / 402 mean the service blocks the IP for overuse; Cloudflare 403s come from anti-bot fingerprinting (Y5) — the FAQ's IP-change and impersonation advice is circumvention and is not adopted; merging needs ffmpeg; Python 3.11+.

### 18. Missing features

No GUI, no persistent queue or scheduler, no notifications, no torrent / P2P, no segmented multi-connection HTTP of its own beyond fragments and external downloaders, no content-hash de-duplication (B-0560 not confirmed) (Y1; absence in documentation only).

### 19. Pricing and licensing

Free. Licence facts (Y1, A; agrees with Board B, Y8): "yt-dlp itself is released under the Unlicense"; the PyInstaller-bundled executables include GPLv3+ code, "so the combined work is GPLv3+"; the zipimport Unix binary and the source tarball include ISC and MIT code (meriyah, astring); "The git repository, PyPI sdist, and wheel contain only Unlicense code"; details in THIRD_PARTY_LICENSES.txt (not read). Board B: yt-dlp-ejs Unlicense bundling MIT / ISC parts; Chaquopy MIT; youtubedl-android GPL-3.0 (Y8). **GPL Extractor Pack (ADR-009 / ADR-010):** these are licence facts only. Whether a pack built on the Unlicense source with Chaquopy, or on youtubedl-android (GPL-3.0), can sit beside a closed core over IPC is for counsel; this dossier draws no legal conclusion. Payment infrastructure is out of scope.

### 20. Strengths and weaknesses

| Strengths | Weaknesses |
|---|---|
| Widest site coverage of any registered tool; engine behind most media front-ends (Y11) | CLI only; not an Android app |
| Very rich, documented option set; JSON output and embedding API | Weekly site breakage; YouTube now tied to excluded challenge solving and PO tokens |
| Public-domain source (Unlicense) for the git / wheel distribution | Plugins run unchecked code; several CVEs fixed in 2026 releases |
| Signed checksum files on releases | Large dependency surface (ffmpeg, JS runtimes, curl_cffi) |
| Refuses DRM-protected media | Many options are circumvention aids that our product cannot carry |

### 21. Features worth adopting

Format sorting and selection with simple GUI presets on top (B-0298, B-0299, B-0300); download archive (B-0330); output templates with preview (B-0545); download sections (B-0373); separate retry counters with sleep functions (A-0074); skip / abort policy for missing fragments (B-0378); match, date and size filters (B-0324–B-0326); chapters and metadata embedding (B-0405, B-0409, B-0410); info JSON sidecars (B-0413); "currently broken" support status (P-ADJ001-05); version pinning / rollback (P-ADJ001-08); refusal on DRM (B-0425).

### 22. Features worth improving

Plugin system → only signed, reviewed plug-ins in a sandbox (ADR-012), never unchecked code; `--exec` → Android intents with no shell; cookie handling → per-origin cookies in Keystore-backed storage, never whole-jar exports; traffic dumps → opt-in, redacted, local only; external downloader hand-off → in-process engine (ADR-002).

### 23. Features not worth implementing

All class (a) items in §8 (restricted or infeasible, not merely low value): impersonation, `--xff`, geo-verification proxy, EJS / JS runtimes / remote components, PO tokens, any DRM handling. Also: `--no-check-certificates` and `--prefer-insecure` as user options (they defeat §24 safe connections); `--xattrs` (B-0416, no meaning on Android shared storage); `.desktop` / `.webloc` shortcuts; Adobe Pass (B-0401, niche); console-title and terminal workarounds.

### 24. Technical feasibility on Android

Master rows (Y9): 102 — tiers T1 55, T3 41, T2 4, T0 2; feasibility medium 64, high 25, low 6, restricted or infeasible 5, blocked 2; status confirmed 100, likely 2. yt-dlp cannot ship in the core: it needs Python 3.11+ and, for merging, ffmpeg. ADR-010 proposes Chaquopy (MIT) with youtubedl-android (GPL-3.0) as fallback inside the separate Extractor Pack, with no challenge solver or PO-token provider; S4 decides. Feasibility therefore rests on the S4 spike (not run) and on counsel (YouTube, ciphered-URL extractors). Cookies from other browsers are blocked by the Android sandbox (A-0281); WebView login is the substitute.

**Proposed changes to other files (not edited here):**
- Master A-0043 note: yt-dlp 2026.06.09 removed aria2c HLS / DASH support (CVE-2026-50574) — aria2c hand-off now covers progressive downloads only.
- Master B-0560 and A-0280: remove yt-dlp from `found_in` or mark it "not confirmed" (§5).
- Team P: class B-0280 player-client selection (T-Y-08).
- Master B-0273: reword the extractor count to 1,734 listed entries (CY-1). Master B-0486: yt-dlp PARTIAL (user / profile extractors).
- Registry TEC-010: `current_version` 2026.10.26 (UNKNOWN today); ADJ-001 developer "yt-dlp GitHub organisation".

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution or task |
|---|---|---|---|---|
| CY-1 | Number of extractors | team6 / master B-0273: "about 1,900 extractor entries" (Y7) | supportedsites.md, verbatim line count in the clone (2d596f4): **1,734** entries, **136** marked "Currently broken" (the first draft's "about 1,300 / 135" were summariser estimates) (Y4) | Resolved for the documented list: 1,734 (A). The master's "about 1,900" is not supported by the list; propose rewording B-0273 to "1,734 listed extractors (supportedsites.md, 2026-11-17)". `--list-extractors` output not produced (nothing run) |
| CY-2 | ~~Newest release~~ **WITHDRAWN** (D-090 correction round) | Releases page: 2026.10.26 and 2026.10.21 (Y2) | `Changelog.md` re-read verbatim: newest heading `### 2026.10.26` at line 7 since commit f264a6c (26 Oct); its first 100,000 characters run 2026.10.26 → 2025.12.08 | No conflict: the first draft's "2026.08.19" was an artefact of the summarising fetch (IR-05 N-09). Both sources give 2026.10.26 |
| CY-3 | aria2c as external downloader | Master A-0043: yt-dlp `--downloader` with aria2c for streams (Seal / YTDLnis bundle aria2 1.37.0) | yt-dlp 2026.06.09: aria2c HLS / DASH support removed (CVE-2026-50574) (Y3) | Newer official source wins for current builds; master note to update (§24) |
| CY-4 | Licence detail | Discovery W1-0086: "Unlicense (source); PyInstaller binaries GPLv3+" (Y11) | README: also ISC / MIT code in the zipimport binary and source tarball; git / sdist / wheel only Unlicense (Y1) | Not a contradiction; record the finer statement (§19) |

## Unknowns and investigation tasks

| Task | Question | How to close | Device test |
|---|---|---|---|
| T-Y-01 | Exact extractor count and number marked "Currently broken" | **Closed for the documented list** (correction round): 1,734 entries, 136 "Currently broken" in supportedsites.md at 2d596f4. Open only if the runtime `--list-extractors` count is ever needed | None |
| T-Y-02 | ~~Changelog vs releases page (CY-2)~~ withdrawn; remaining: analyse the older release history (headings listed, contents read by keyword only) | Read older Changelog.md sections release by release | None |
| T-Y-03 | A-0125 random rate range: does yt-dlp have it? | `--limit-rate` help text read verbatim (single value, no range); remaining: options source (`yt_dlp/options.py`) | None |
| T-Y-04 | B-0359 fMP4 / CMAF and B-0386 SABR handling | Changelog.md and README searched in full (SABR: warning only, 2025.04.30; fMP4 / CMAF: no text); remaining: HLS downloader and YouTube extractor source | None |
| T-Y-05 | B-0560 hash de-duplication (B-0486 now PARTIAL from supportedsites.md) | Drop the B-0560 citation if no source shows it | None |
| T-Y-06 | Effect of `--allow-unplayable-formats` on DRM formats (README label read: "List unplayable formats also") | Read `YoutubeDL.py` format filtering (reading only) | None |
| T-Y-07 | Which extractors de-obfuscate signed or ciphered URLs (ADR-010 R10) | Source reading per extractor, for counsel | None |
| T-Y-08 | Class of B-0280 player-client selection | Team P ruling under Circumvention_Exclusions §1 | None |
| T-Y-09 | Engine behaviour on Android (Python 3.11, size, update) | ADR-010 spike S4 (research, not product code; D-083 (3)) | None requested |

No question here maps to DT-001…DT-004 (yt-dlp is not an installed Android app).

## Coverage statement

Checklist lines inspected: 5/18 (1, 2, 9, 10, 11); PARTIAL 12 (3, 5, 6, 7, 8, 12–18); NOT INVESTIGATED 1 (4, not applicable to a CLI) · Features by evidence class (102 master rows citing yt-dlp, this audit): A 97 / B 0 / C 1 / D 0 / E 0 / F 4 · Verification: 91 CONFIRMED (5 restricted or infeasible, class (a); 2 class (b) with boundary; 1 class (c)), 7 PARTIAL, 4 not confirmed (3 NOT FOUND, 1 not applicable) · Proposed new rows: 10 (P-ADJ001-01…10) · Open questions: 8 (T-Y-02…09; T-Y-01 closed for the documented list; CY-2 withdrawn, CY-1 resolved) · Classes A and C rest on verbatim clone reads (D-090); master counts taken on the 10:39 rebuild (IR-05 N-18: the 20:37 rebuild lists 112 rows with yt-dlp, not re-counted here)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075); needs a §15 reviewer who did not write it | — |
| IR-05 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (11 claims checked / 1 failed / 1 partial) | N-02 (summarised reads recorded as A / C), N-09 (CY-2 spurious; Y3 range wrong), N-05 (no Verifier) |
| VR-C2 (Verifier, correction round, not the original author) | 2026-11-18 | Corrections applied under D-090 (log below); every cited repository file re-read verbatim from a read-only clone | Needs a re-check by a reviewer other than VR-C2 (IR-05 §7 step 5) |

## Correction log (D-090 correction round, VR-C2, 2026-11-18)

| # | Finding | Change made | Source re-read verbatim |
|---|---|---|---|
| 1 | N-02 / D-090 (summarised reads) | Every cited repository file re-read from a read-only clone (2d596f4) and the wiki clone (ee29d16); header Limits, Sources Y1–Y6 rewritten; classes A / C kept because they now rest on verbatim reads | README.md, Changelog.md, supportedsites.md, extractor/common.py, wiki FAQ.md |
| 2 | N-09 CY-2 | Conflict withdrawn; §3 corrected; Y3 range corrected (143 headings, newest 2026.10.26 at line 7, since f264a6c of 26 Oct); checklist lines 15 and 17 reworded; T-Y-02 reduced to older history | Changelog.md |
| 3 | CY-1 (N-02 consequence) | "About 1,300 / 135" estimates replaced by verbatim counts 1,734 / 136; CY-1 resolved for the documented list; T-Y-01 closed; P-ADJ001-05 updated; master B-0273 rewording proposed | supportedsites.md |
| 4 | Counts in lines 2–3 | "About 300 names" → 250 option entries in 16 groups + 5 presets; "about 29 extractors" → 30 extractor headings; deprecated sub-lists read (82 entries) and inventory row moved from NOT INVESTIGATED to INSPECTED (labels) | README.md |
| 5 | Rows found on full reads | B-0386 NOT FOUND → PARTIAL (SABR-only warning, 2025.04.30); B-0486 NOT FOUND → PARTIAL (user / profile extractors); A-0125, B-0359 stay NOT FOUND with narrower tasks; tallies A 97 / C 1 / F 4, 91 / 7 / 4 | Changelog.md, supportedsites.md, README.md |
| 6 | Facts added from the full changelog | CVE-2026-26331 (`--netrc-cmd` command injection, 2026.02.21) added to §15 and P-ADJ001-10; 2026.10.21 self-updater MITM advisory added to §15 file integrity | Changelog.md lines 40–43, 401 |
| 7 | Small wording | Python quote corrected to "Python versions 3.11+ (CPython and PyPy) are supported" (line 196); `has_drm` 'maybe' quoted exactly; `--allow-unplayable-formats` label quoted | README.md, common.py |
| 8 | Not changed | Y2 releases page not re-fetched (tags checked in the clone); Y7 / Y8 team reports not re-read (no repository file); §8 circumvention classes unchanged (IR-05: PASS) | — |
| 9 | IR-06 R-03 (VR-D1, 2026-11-19, D-092(3)) | Y2 (GitHub releases page, read only through WebFetch, not re-read) relabelled **class D, confidence Low** under D-090: evidence-class rule split (releases page removed from the A row, new D Low row), Y2 source row, §1, §2 Windows row, §3 (two citations), §4, §15 file-integrity row, checklist line 17. Each fact is now cited to `Changelog.md` (Y3), README (Y1) or the clone's tags; no claim changed | IR-06 §3.4 claims 10–11 (Changelog l.12, 18, 40–43) |
