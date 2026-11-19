# Team 6 Research Report — Media Capture, Web Capture and Post-Processing

Research-only phase. No code. Date of research: 2026-11-18.
Scope: (a) media/stream downloaders, (b) streaming technology, (c) built-in browser and capture, (d) whole-site/content capture, (e) post-download processing — for an Android download manager distributed as an APK outside Google Play.

## 0. Method and confidence legend

- About 50 web searches/fetches were made against primary sources (official READMEs, wikis, vendor docs, statute text) and a few secondary sources (news, directories).
- **Confidence column**
  - **High** — read in a primary source during this session (URL given).
  - **Medium** — secondary source, or primary source confirmed only part of the claim.
  - **Low / UNVERIFIED** — from the team's prior knowledge; not re-checked this session. Must be verified before design decisions rely on it.
- Release dates: several GitHub release pages showed day and month but no year. Those are flagged "year not shown".
- Nothing here is legal advice; section 6 lists the questions a lawyer must answer.

## 1. Key findings (read this first)

1. **yt-dlp is the de-facto extraction engine** (roughly 1,900 extractor entries; Unlicense source) and every serious Android media downloader (Seal, YTDLnis) wraps it through `youtubedl-android`. Reproducing its site coverage natively is not realistic.
2. **YouTube now needs a JavaScript runtime.** Since yt-dlp 2025.11.12, YouTube extraction depends on the `yt-dlp-ejs` scripts plus Deno/Node/QuickJS (Bun deprecated); PO tokens (BotGuard attestation) are additionally needed for several clients. On Android this means shipping QuickJS (added in youtubedl-android 0.18.1) or Deno/Node as updatable packages (YTDLnis 1.9 approach). This is the single largest moving-target risk.
3. **ffmpeg-kit is retired.** Binaries were pulled in April 2025, the repo was archived in July 2026; the author's successor **FFmpegKitNext is source-only**. Options: build FFmpeg yourself, use a community fork (best-effort), use the FFmpeg bundled in youtubedl-android, and use Media3 Transformer (hardware codecs) for simple transcodes.
4. **Licensing pulls the app towards GPL-3.0.** youtubedl-android and NewPipeExtractor are GPL-3.0; cobalt and SingleFile are AGPL-3.0; AdblockAndroid and 7-Zip-JBinding are LGPL-2.1; Media3 is Apache-2.0 (unverified this session); libarchive-android is Apache-2.0; adblock-rust is MPL-2.0. A closed-source product cannot link the GPL components.
5. **DRM is a hard boundary.** Reputable tools detect and refuse: yt-dlp refuses services that are DRM-only, IDM shows a "cannot download due to legal restrictions" message for protected streams, cobalt limits itself to free public content. Circumvention is prohibited by 17 U.S.C. §1201 and equivalents; even YouTube's non-DRM "rolling cipher" was held to be a protection measure by the Hamburg courts (youtube-dl/Uberspace, upheld Nov 2024), while the US question (Yout v. RIAA, 2d Cir.) was still pending in April 2026.
6. **WebView sniffing has structural limits.** `shouldInterceptRequest` exposes URL/method/headers but not request bodies, and `blob:`/MSE playback is not a downloadable URL — the manifest (m3u8/mpd) request must be captured instead, or JS hooks injected. GeckoView is the alternative engine with real WebExtension support (built-in extensions + native messaging).
7. **Sideloading is getting harder.** Android developer verification enforcement began 30 Sep 2026 in Brazil, Indonesia, Singapore and Thailand, with global rollout planned for 2027; unverified apps need ADB or a 24-hour "advanced flow". An APK-only product must plan for developer registration. (Outside this team's core scope, flagged because it affects every feature.)

## 2. Product profiles

| Product | What it does | License / model | Status as of 2026 | Legal limits noted by the project | Source | Confidence |
|---|---|---|---|---|---|---|
| yt-dlp | CLI audio/video downloader with ~1,900 extractor entries; fork of youtube-dl with many additions | Unlicense (PyInstaller builds are GPLv3+ as a combined work) | Active; needs Python 3.11+, ffmpeg strongly recommended, JS runtime for YouTube | Will not support DRM-only services or sites primarily used for piracy | [S1] [S2] [S6] | High |
| youtube-dl | Original project; smaller option set, older defaults | Unlicense (UNVERIFIED this session) | Slow-moving; superseded in practice by yt-dlp (UNVERIFIED) | 2020 RIAA §1201 takedown, reinstated by GitHub; German hosting ruling 2023/2024 | [S57] [S58] | Medium |
| gallery-dl | CLI image-gallery/collection downloader, ~370 sites listed | GPL-2.0 | Active (v1.32.x); development moved to Codeberg | Site auth via user's own credentials/OAuth/cookies | [S17] [S19] | High |
| streamlink | Extracts live/VOD streams and pipes to a player or file; plugin system; Python API | BSD 2-clause | Active (8.6.3) | CLI docs do not mention DRM; protected streams not a feature | [S20] [S21] | High |
| N_m3u8DL-RE | Cross-platform MPD/M3U8/ISM stream downloader, VOD + live | MIT | Active (help text shows 0.6.0, build 20261012) | Ships key-based decryption (`--key`, mp4decrypt/shaka-packager engines) — this is the part we must NOT replicate for DRM content | [S22] | High |
| ffmpeg | Universal demux/mux/transcode/protocol toolkit | LGPL 2.1+ or GPL depending on build (UNVERIFIED this session) | Active | Codec patents (H.264/HEVC/AAC) are a separate question | — | Low |
| Video DownloadHelper | Browser extension that detects media on pages, HLS/DASH, converts, audio extraction | Custom licence; freemium (one-time premium) | Active (10.7.1.2, 11 Nov 2026); v10 no longer needs the companion app (archived Dec 2025) | Stance on DRM not stated on fetched pages | [S26] [S27] [S28] | High |
| Cobalt | Web app + API: paste link, get file; 21 services | AGPL-3.0 | Active; no public hosted API — self-host | States it is not a piracy tool and handles only free, publicly accessible content | [S23] [S24] | High |
| 4K Video Downloader (Plus) | Desktop/Android GUI: playlists, channels, subscriptions, in-app browser, private content login | Proprietary, paid tiers | Active | — | [S29] | Medium |
| JDownloader 2 | Java download manager with hundreds of host/crawler plugins, link grabber, archive extraction | GPLv3 but partly closed source; donationware | Active, continuous deployment | German court (2013) treated RTMPE stream download in nightly builds as unlawful | [S30] | Medium |
| IDM | Windows accelerator with browser video panel, site grabber, scheduler | Proprietary, paid | Active | Refuses protected streams with a "legal restrictions" message | [S31] [S32] | High |
| 1DM (Android) | Browser + download manager: media grabbing, m3u8/MPD, torrents, 16-part acceleration | Proprietary, ads/paid | Active (UNVERIFIED) | — | [S33] | Medium |
| Seal | Android GUI for yt-dlp (Compose, Material 3) | GPL-3.0; name reserved | Stable 1.13.1; 2.0.0 alpha line; user reports of missing JS runtime with 2026 yt-dlp — appears to lag (inference) | — | [S10] [S11] [S12] | Medium |
| YTDLnis | Android GUI for yt-dlp, most complete feature set | GPL-3.0; name reserved | Active (v1.9.1.1, 19 Oct 2026; nightly 2 Nov 2026) | — | [S13] [S14] | High |
| NewPipe Extractor | Java library extracting YouTube, SoundCloud, media.ccc.de, PeerTube, Bandcamp | GPL-3.0-or-later | Active (v0.26.5, 15 Aug, year not shown) | — | [S15] [S16] | High |
| spotDL | Reads Spotify metadata, finds matching audio on YouTube, downloads via yt-dlp, tags it | MIT | Active (UNVERIFIED version) | Does not download from Spotify itself; disclaims user responsibility | [S25] | High |

## 3. Feature catalogue

Columns: ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Confidence.

### 3A. Media extraction, selection and download control

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Conf. |
|---|---|---|---|---|---|---|
| A01 | Site extractor framework | Per-site modules turn a page URL into metadata plus format list; roughly 1,900 entries, a few flagged broken at any time | yt-dlp, youtube-dl, JDownloader, cobalt (21) | youtubedl-android (GPL-3.0) embeds Python + yt-dlp; feasible, large APK | [S2] [S8] | High |
| A02 | Generic extractor | Fallback that scans arbitrary pages for media/manifests; supportability cannot be known in advance, must run and see | yt-dlp | via yt-dlp | [S5] | High |
| A03 | Self-update of extractor engine | Engine updates independently of the app, stable/nightly channels | yt-dlp (`-U`, `--update-to`), youtubedl-android (`updateYoutubeDL`), YTDLnis, Seal | Built into youtubedl-android; essential because sites break weekly | [S1] [S8] | High |
| A04 | Format listing | Show every available format with codec, resolution, bitrate, size | yt-dlp `-F`, YTDLnis, Seal, 4KVD | via `-J` JSON parsing | [S1] | High |
| A05 | Format selection expressions | Operators: merge (`+`), fallback (`/`), multiple (`,`), filters in brackets, grouping; selectors best/bv/ba/bv*/ba*, n-th best | yt-dlp | Expose as "advanced" field; build GUI presets on top | [S1] | High |
| A06 | Format sorting | Sort keys such as resolution, fps, HDR, video/audio codec, size, bitrate, protocol, extension; prefer nearest value; default prefers resolution/codec over bitrate | yt-dlp `-S` | via yt-dlp | [S1] | High |
| A07 | Quality/codec/HDR preference presets | User picks max resolution, codec family (AV1/VP9/H.264), HDR on/off, container | yt-dlp, cobalt (H.264/AV1/VP9, 8K, HDR), 4KVD, YTDLnis | GUI over A05/A06 | [S1] [S24] | High |
| A08 | Check formats before download | Verify candidate formats are really downloadable | yt-dlp `--check-formats` | via yt-dlp | [S1] | High |
| A09 | Multi-stream merge | Allow several video or audio streams merged in one file | yt-dlp `--video-multistreams/--audio-multistreams` | Needs ffmpeg | [S1] | High |
| A10 | Merge container choice | Choose output container list (e.g. mp4/mkv) for merged A/V | yt-dlp `--merge-output-format` | ffmpeg | [S1] | High |
| A11 | Prefer free formats | Prefer open codecs/containers at equal quality | yt-dlp | via yt-dlp | [S1] | High |
| A12 | Playlist download | Whole playlist with item ranges, lazy loading, flat listing | yt-dlp, Seal, YTDLnis, 4KVD, JDownloader | via yt-dlp | [S1] [S10] [S13] | High |
| A13 | Per-item playlist editing | Change format/path/name per playlist entry before starting | YTDLnis | App-level UI | [S13] | High |
| A14 | Channel download | All uploads of a channel/user | yt-dlp, 4KVD | via yt-dlp | [S1] [S29] | High |
| A15 | Subscriptions (auto-download new uploads) | Watch channels/playlists and fetch new items automatically | 4KVD Plus | WorkManager + download archive (A22); feasible | [S29] | Medium |
| A16 | Date filters | Only items before/after/on a date | yt-dlp, gallery-dl | via yt-dlp | [S1] [S18] | High |
| A17 | Match filters | Boolean expressions over metadata (duration, views, live status…) to include/exclude; break variants stop processing | yt-dlp `--match-filters` | via yt-dlp | [S1] | High |
| A18 | File-size limits | Skip items below/above a size | yt-dlp | via yt-dlp | [S1] | High |
| A19 | Age limit | Skip content above an age rating | yt-dlp | via yt-dlp | [S1] | High |
| A20 | Max downloads / break on existing | Stop after N items or at first already-archived item | yt-dlp; Instaloader `--fast-update` | via yt-dlp | [S1] [S64] | High |
| A21 | Skip playlist after N errors | Abort a playlist after repeated failures | yt-dlp | via yt-dlp | [S1] | High |
| A22 | Download archive | Persistent ID list so items are never fetched twice | yt-dlp `--download-archive`; gallery-dl (SQLite or PostgreSQL) | App DB can mirror this | [S1] [S18] | High |
| A23 | Search as input | Treat free text as a site search (`ytsearch:` etc.) | yt-dlp `--default-search`, YTDLnis, 4KVD in-app browser | via yt-dlp | [S1] [S13] | High |
| A24 | Batch file input | Read URLs from a text file | yt-dlp `-a`, YTDLnis (shared text files) | Trivial | [S1] [S13] | High |
| A25 | Concurrent fragments | Download N fragments of HLS/DASH in parallel | yt-dlp `-N`, N_m3u8DL-RE (default 10 threads), streamlink (1–10) | via engine or native | [S1] [S21] [S22] | High |
| A26 | Rate limit | Cap bytes/s; also random range per file | yt-dlp `-r`, gallery-dl, N_m3u8DL-RE `--max-speed` | Easy | [S1] [S18] [S22] | High |
| A27 | Throttle detection | Re-extract when speed drops below a threshold | yt-dlp `--throttled-rate` | via yt-dlp | [S1] | High |
| A28 | Retries and backoff | Separate counters for whole file, fragment, extractor; configurable sleep functions | yt-dlp, gallery-dl, streamlink, N_m3u8DL-RE | via engine | [S1] [S18] [S21] | High |
| A29 | Skip/abort on unavailable fragments | Choose whether a missing fragment is fatal | yt-dlp | via yt-dlp | [S1] | High |
| A30 | Keep fragments | Keep raw segments after merge for debugging | yt-dlp, N_m3u8DL-RE | storage cost | [S1] [S22] | High |
| A31 | HTTP chunked download | Request ranges of fixed size to dodge server throttling (YouTube throttles chunks above 10 MB) | yt-dlp `--http-chunk-size` | via yt-dlp | [S1] [S5] | High |
| A32 | External downloader hand-off | Delegate transfer to aria2c/ffmpeg/curl with custom args | yt-dlp `--downloader`; Seal and YTDLnis bundle aria2c | youtubedl-android `aria2c` module (aria2 1.37.0) | [S1] [S8] [S9] | High |
| A33 | Download sections | Fetch only a time range or named chapters; frame-accurate cuts need re-encode | yt-dlp `--download-sections`, YTDLnis (cut by timestamp/chapter) | ffmpeg required | [S1] [S5] [S13] | High |
| A34 | Live stream recording | Record ongoing streams | yt-dlp, streamlink, N_m3u8DL-RE, VDH | Foreground service; battery/Doze risk | [S1] [S21] [S22] [S26] | High |
| A35 | Live from start | Rewind and capture a live stream from its beginning (experimental) | yt-dlp `--live-from-start` | via yt-dlp | [S1] | High |
| A36 | Wait for scheduled video | Poll until a premiere/stream starts | yt-dlp `--wait-for-video`; streamlink `--retry-streams` | WorkManager polling | [S1] [S21] | High |
| A37 | MPEG-TS container for HLS | Write TS so partial live recordings stay playable | yt-dlp `--hls-use-mpegts`; 1DM converts ts→mp4 afterwards | ffmpeg | [S1] [S33] | High |
| A38 | Proxy support | HTTP/SOCKS proxy; separate geo-verification proxy | yt-dlp, streamlink, N_m3u8DL-RE, gallery-dl | via engine | [S1] [S21] [S22] | High |
| A39 | Geo workaround header | Fake `X-Forwarded-For` | yt-dlp `--xff` | Legal/ToS sensitivity | [S1] | High |
| A40 | Source address / IPv4/IPv6 forcing | Bind to an interface or IP family | yt-dlp, N_m3u8DL-RE `--interface` | Android can bind to a Network | [S1] [S22] | High |
| A41 | Browser impersonation (TLS fingerprint) | Mimic Chrome/Edge/Safari TLS/HTTP fingerprints through curl_cffi | yt-dlp `--impersonate` | YTDLnis ships Python 3.14 with curl-cffi; native build burden | [S1] [S14] | High |
| A42 | Custom headers / UA | Add arbitrary request headers | yt-dlp, streamlink, N_m3u8DL-RE, wget | Trivial | [S1] [S21] [S22] [S47] | High |
| A43 | Sleep between requests/downloads/subtitles | Politeness delays, random ranges | yt-dlp, gallery-dl | via engine | [S1] [S18] | High |
| A44 | Cookies file | Netscape-format cookie jar in/out | yt-dlp, gallery-dl, streamlink, N_m3u8DL-RE, wget | Export WebView CookieManager to Netscape file | [S1] [S5] [S22] | High |
| A45 | Cookies from browser | Read cookies straight from an installed browser profile | yt-dlp, gallery-dl | Not possible across Android app sandboxes; substitute = in-app WebView login (C12) | [S1] [S17] | High |
| A46 | Username/password, 2FA, netrc | Site login from credentials | yt-dlp, gallery-dl | Store in Android Keystore-backed storage | [S1] [S17] | High |
| A47 | OAuth login to sites | Token flows for Pixiv, DeviantArt, Flickr, Reddit, Tumblr | gallery-dl | Custom Tabs/WebView redirect | [S17] | High |
| A48 | Video password | Per-video password | yt-dlp; streamlink (per-plugin) | via engine | [S1] [S21] | High |
| A49 | TV-provider (Adobe Pass) auth | US cable provider login | yt-dlp | Niche | [S1] | High |
| A50 | Client certificates | mTLS | yt-dlp | KeyChain API | [S1] | High |
| A51 | JS challenge solving (EJS) | External scripts executed in Deno ≥2.3, Node ≥22, QuickJS or Bun (deprecated) to solve YouTube challenges; only Deno on by default; old QuickJS builds can take minutes | yt-dlp | youtubedl-android 0.18.1 adds QuickJS; YTDLnis ships Deno/Node packages | [S3] [S7] [S9] [S14] | High |
| A52 | PO token provisioning | Proof-of-Origin tokens from BotGuard etc.; needed by several YouTube clients; provider plugins (bgutil) recommended; tokens are per-video | yt-dlp plugins; YTDLnis runs bgutil server in-app | Heavy (Node modules on device); fragile | [S4] [S14] | High |
| A53 | Player-client selection | Choose which YouTube client API to imitate; defaults change frequently | yt-dlp `--extractor-args`; NewPipeExtractor switched clients for SABR | Expose as advanced setting | [S1] [S16] | High |
| A54 | Extractor arguments | Per-site knobs (comment limits, API choice, etc.) | yt-dlp | Free-text advanced field | [S1] | High |
| A55 | Output templates | Field substitution with traversal, arithmetic, date formatting, alternatives, defaults, conversions; per-file-type templates | yt-dlp `-o`; gallery-dl; N_m3u8DL-RE `--save-pattern`; streamlink | Reuse engine templates and mirror in native rename rules (E-section) | [S1] [S17] [S21] [S22] | High |
| A56 | Path routing by type | Different folders for temp, final, thumbnails, subtitles | yt-dlp `-P` | SAF/MediaStore mapping needed | [S1] | High |
| A57 | Filename sanitising | ASCII-only, Windows-safe, length trimming | yt-dlp | Needed for FAT/exFAT SD cards | [S1] [S5] | High |
| A58 | Resume / .part files | Continue partial downloads | yt-dlp, gallery-dl, all managers | Standard | [S1] [S18] | High |
| A59 | File mtime from server/upload date | Set modification time | yt-dlp `--mtime`, gallery-dl `mtime` | Limited under scoped storage | [S1] [S18] | Medium |
| A60 | Simulate / print / JSON dump | Dry run and machine-readable metadata | yt-dlp `-s -j -J -O`, gallery-dl `-j` | This is how a GUI integrates | [S1] [S18] | High |
| A61 | Custom progress template | Structured progress output | yt-dlp | youtubedl-android progress callback | [S1] | High |
| A62 | Config files, aliases, presets | Reusable option sets (`-t mp3`, `mp4`, `mkv`, `sleep`) | yt-dlp | Map to app "profiles" | [S1] | High |
| A63 | Compat options | Restore youtube-dl behaviours | yt-dlp | n/a | [S1] | High |
| A64 | Plugin system | Third-party extractor and post-processor plugins loaded without sandboxing | yt-dlp; streamlink (`--plugin-dir`); YTDLnis (pip in terminal) | Security risk — plugins are arbitrary code | [S1] [S14] [S21] | High |
| A65 | Custom command templates | Save and run raw yt-dlp command lines | Seal, YTDLnis | Easy | [S10] [S13] | High |
| A66 | Built-in terminal | Shell to run yt-dlp/pip directly | YTDLnis | Power-user feature | [S13] [S14] | High |
| A67 | Download queue with scheduling | Queue, schedule by date/time, simultaneous limit | YTDLnis, IDM, JDownloader | WorkManager/AlarmManager | [S13] [S31] | High |
| A68 | Quick-download mode | Skip the format dialog and use defaults | YTDLnis; 4KVD "Smart Mode" (preset type/quality/folder) | Easy | [S13] [S29] | High |
| A69 | Incognito downloads | No history entry | YTDLnis | Easy | [S13] | High |
| A70 | Re-download failed/cancelled | One-tap retry list; retry queue for failed metadata fetches | YTDLnis | Easy | [S13] [S14] | High |
| A71 | Download logs | Per-download log view | YTDLnis | Easy | [S13] | High |
| A72 | Settings/template backup and restore | Export/import JSON | YTDLnis; 4KVD exports downloads+subscriptions as JSON | Easy | [S13] [S29] | High |
| A73 | Audio-only / mute / remux modes | One-tap variants of a link | cobalt | ffmpeg | [S24] | High |
| A74 | Multi-item picker for posts | Choose which photos/videos of a carousel, story or slideshow to save | cobalt (Instagram, Twitter/X, Snapchat, TikTok slideshows) | gallery-dl/yt-dlp provide lists; app UI | [S24] | High |
| A75 | TikTok without watermark, original audio | Fetch clean video variant | cobalt | via extractor | [S24] | High |
| A76 | Dubbed audio track choice | Select YouTube dub language | cobalt, yt-dlp (lang sort) | via engine | [S24] [S1] | High |
| A77 | Metadata-driven music matching | Take Spotify track/playlist metadata, find the audio on YouTube, download at up to 128 kbps (256 kbps with YT Music Premium), tag with art and lyrics | spotDL | Possible via yt-dlp search + tagging; uses Spotify API (ToS question) | [S25] | High |
| A78 | Playlist sync | Keep a folder mirrored to a playlist, adding and removing files | spotDL `sync` | App-level | [S25] | High |
| A79 | Player hand-off instead of saving | Pipe stream to VLC/mpv or serve over local HTTP | streamlink | Intent to external player or built-in player | [S21] | High |
| A80 | Record while playing | Write to file and play simultaneously | streamlink `-r` | Media3 + cache | [S21] | High |
| A81 | Low-latency / platform options | Twitch low-latency, codec preference, API headers that can avoid ads | streamlink | via port or yt-dlp | [S21] | High |
| A82 | Headless-browser assisted extraction | Drive a Chromium via CDP for sites needing a real browser | streamlink `--webbrowser` | Android analogue = hidden WebView (YTDLnis uses a separate WebView process for cookies) | [S21] [S14] | High |
| A83 | Native Java extractor without Python | Extract YouTube/SoundCloud/PeerTube/Bandcamp/media.ccc.de in-process; needs Rhino JS and desugaring below API 33 | NewPipe Extractor | Small, fast; only 5 services; GPL-3.0 | [S15] | High |
| A84 | Premium hoster accounts | Log in to one-click hosters for full speed | JDownloader | Per-host plugins; big maintenance | [S30] | Medium |
| A85 | Link container decryption (DLC/CCF/RSDF), Metalink | Import link-container files | JDownloader | DLC needs JD service (UNVERIFIED) | [S30] | Medium |
| A86 | CAPTCHA handling | OCR module and wait-time handling for hosters | JDownloader | Show CAPTCHA in WebView for user to solve; automated solving is a ToS/legal risk | [S30] | Medium |
| A87 | IPTV M3U channel lists | Pick a channel by name from an M3U list of HTTP-TS streams | N_m3u8DL-RE | Parse M3U natively | [S22] | High |

### 3B. Streaming technology

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Conf. |
|---|---|---|---|---|---|---|
| B01 | Progressive MP4/WebM/MP3 | Single file over HTTP with range requests; simplest case | All | Core HTTP engine (OkHttp etc.) | [S26] | High |
| B02 | HLS master/media playlist parsing | Read m3u8, list variants, download segments in order | yt-dlp, N_m3u8DL-RE, streamlink, VDH, IDM, 1DM, Media3 | Media3 `DownloadHelper`/HLS module, or own parser; spec RFC 8216 (not re-fetched) | [S22] [S37] | High |
| B03 | HLS AES-128 (clear-key) decryption | Segment encryption with key URI in the playlist; not DRM — key is served to any authorised client | yt-dlp (pycryptodomex), N_m3u8DL-RE, streamlink (key URI override), ffmpeg | javax.crypto AES-CBC; straightforward | [S1] [S21] [S22] | High |
| B04 | HLS fMP4 / CMAF segments | Init segment + fragmented MP4 instead of TS | yt-dlp, N_m3u8DL-RE, ffmpeg, Media3 | Concatenate init+fragments, remux | [S22] | Medium |
| B05 | HLS discontinuities / ad splitting | Split or drop sections at discontinuity tags; filter ad segments by keyword | yt-dlp `--hls-split-discontinuity`; N_m3u8DL-RE `--ad-keyword` | Parser logic | [S1] [S22] | High |
| B06 | HLS live edge and DVR window | Start N segments from live edge, offset start, limit duration, catch up from a past time | streamlink, N_m3u8DL-RE (`--live-catchup`, record limit, wait time, idle timeout) | Foreground service; playlist polling | [S21] [S22] | High |
| B07 | Real-time merge while recording | Mux live segments on the fly, pipe-mux to ffmpeg | N_m3u8DL-RE | ffmpeg pipes on Android are awkward; TS append is simpler | [S22] | High |
| B08 | HLS redundant-stream failover and interstitials | Fall back to alternate location on load error; interstitial tags | Media3 1.10 (playback) | Media3 | [S38] | High |
| B09 | MPEG-DASH MPD parsing | Periods, adaptation sets, representations, segment templates/timelines; dynamic manifests optional | yt-dlp, N_m3u8DL-RE, streamlink, VDH, 1DM, Media3 | Media3 DASH module or own parser | [S1] [S21] [S22] [S37] | High |
| B10 | DASH live | Manifest reloads for dynamic MPD | streamlink, N_m3u8DL-RE | Harder than HLS live | [S21] [S22] | High |
| B11 | Smooth Streaming (ISM) | Microsoft manifest format | N_m3u8DL-RE, yt-dlp (UNVERIFIED), Media3 | Media3 smoothstreaming module | [S22] [S37] | High |
| B12 | Separate audio+video merge | Adaptive formats deliver A and V separately; must mux | yt-dlp, streamlink, N_m3u8DL-RE (ffmpeg or mkvmerge), cobalt | FFmpeg, or Media3 Muxer/Transformer (MP4 only; UNVERIFIED breadth) | [S5] [S21] [S22] | High |
| B13 | Track selection filters | Select/drop video, audio, subtitle tracks by language, codec, resolution, frame rate, channels, dynamic range, bandwidth, role | N_m3u8DL-RE; Media3 `DownloadHelper` track selection | Media3 or own | [S22] [S37] | High |
| B14 | Multi-audio / multi-subtitle muxing | Keep several languages in one MKV/MP4 with language tags; import external tracks | N_m3u8DL-RE `--mux-import`, yt-dlp | ffmpeg | [S22] | High |
| B15 | Subtitle track conversion | WebVTT/TTML segments to SRT/VTT; fix VTT timing against audio in live | N_m3u8DL-RE, yt-dlp `--convert-subs` | ffmpeg or native parser | [S1] [S22] | High |
| B16 | HDR / Dolby Vision / VVC awareness | Identify and prefer or avoid HDR formats; Media3 1.10 extracts Dolby Vision profile 10 and VVC in MP4 | yt-dlp (`hdr` sort key), cobalt, Media3 | Display capability check via `Display.HdrCapabilities` (UNVERIFIED) | [S1] [S24] [S38] | High |
| B17 | Partial range of a stream | Download only selected periods/parts or a custom time range | N_m3u8DL-RE (`--custom-range`, VOD part selection), yt-dlp | Parser logic | [S22] | High |
| B18 | Binary merge vs remux | Concatenate bytes vs ffmpeg concat (several modes) | N_m3u8DL-RE | TS binary concat is trivial; fMP4 needs care | [S22] | High |
| B19 | Offline cache download with stream keys | Download selected tracks into a cache index, pause/resume, requirements (network type, idle, charging), parallel limit, schedulers | Media3 `DownloadManager`/`DownloadService` | Media3 (Apache-2.0, UNVERIFIED licence this session); output is a cache, not a portable file — export step needed | [S37] | High |
| B20 | blob:/MSE detection in a WebView | Pages feed segments to MediaSource so the `<video>` src is a `blob:` URL with no downloadable target; capture the manifest/segment requests at network level instead, or inject JS hooks | VDH, IDM, 1DM (network sniffers) | `shouldInterceptRequest` sees URL/method/headers, not bodies; JS hook on `fetch`/XHR/`MediaSource.addSourceBuffer` (UNVERIFIED detail; API page could not be read in full) | [S26] [S33] | Medium |
| B21 | DRM detection and refusal | Recognise Widevine/PlayReady/FairPlay signalling (e.g. DASH ContentProtection, HLS SAMPLE-AES with key-system URIs, EME license requests) and stop with a clear message | IDM (message about legal restrictions), yt-dlp (no DRM-only services) | Implement detection only; never ship CDM keys or decryptors | [S32] [S6] | High (policy) / Low (signal list UNVERIFIED) |
| B22 | Key-supplied CENC decryption | User supplies content keys; tool decrypts with mp4decrypt/shaka-packager/ffmpeg | N_m3u8DL-RE | **Out of scope — do not build.** Listed only for completeness | [S22] | High |
| B23 | Licensed offline DRM playback | Legitimate offline licences tied to a download (key-set id) for the app's own licensed content | Media3 | Only for content the operator is licensed to serve; not applicable to a generic downloader | [S37] | High |
| B24 | RTMP / MMS legacy protocols | Old streaming protocols; rtmpdump is deprecated in yt-dlp in favour of ffmpeg; IDM lists MMS | yt-dlp, IDM | ffmpeg; low priority | [S1] [S31] | High |
| B25 | SABR-era YouTube delivery | YouTube's server-driven adaptive protocol forces extractors to change clients; formats may go missing | yt-dlp, NewPipe Extractor (workaround in v0.26.3) | Follow upstream; no own implementation | [S16] | Medium |

### 3C. Built-in browser and capture

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Conf. |
|---|---|---|---|---|---|---|
| C01 | Built-in browser | Browse and download without leaving the app | 1DM, 4KVD Plus, ADM (UNVERIFIED) | Android System WebView, or GeckoView (MPL-2.0, UNVERIFIED licence) | [S33] [S29] | High |
| C02 | Resource/media sniffer | Lists media, manifests and files requested by the current page; one-tap download | VDH, IDM panel, 1DM | WebViewClient interception + MIME/extension heuristics | [S26] [S32] [S33] | High |
| C03 | Floating "download this video" panel | Overlay button on detected players; option to show it even for protected content, then explain refusal | IDM | Overlay view in own browser | [S32] | High |
| C04 | Variant list per detected stream | Show qualities/sizes for each detected stream | VDH, IDM | Parse manifest (B02/B09) | [S26] | Medium |
| C05 | Ad blocker (network rules) | EasyList/AdGuard-syntax blocking | 1DM, Brave | adblock-rust (MPL-2.0; needs JNI wrapper) or AdblockAndroid (LGPL-2.1; maintenance unclear) | [S54] [S55] [S33] | High |
| C06 | Cosmetic filtering and scriptlets | Element hiding, extended CSS, scriptlet injection, redirect resources, uBO syntax | adblock-rust, AdblockAndroid | Inject CSS/JS via `evaluateJavascript` | [S54] [S55] | High |
| C07 | Filter list subscriptions and custom rules | Background download/update of lists, checksum validation, user rules | AdblockAndroid | App-level | [S55] | High |
| C08 | Hosts-file blocking | Hosts syntax lists | adblock-rust | Easy | [S54] | High |
| C09 | User scripts | Greasemonkey-style scripts per site | Desktop browsers with extensions; some Android browsers (UNVERIFIED) | WebView: inject at document start (`WebViewCompat.addDocumentStartJavaScript`, UNVERIFIED); GM_* API emulation needed | — | Low |
| C10 | Real WebExtension support | Bundle extensions in the APK, exchange messages between extension and app | GeckoView | `installBuiltIn`/`ensureBuiltIn`, native messaging ports; third-party extension install not covered in the doc read | [S53] | High |
| C11 | User-agent switching | Desktop/mobile/custom UA; must match the UA used when cookies were obtained for Cloudflare-protected sites | Browsers, yt-dlp, wget | `WebSettings.setUserAgentString` | [S5] [S47] | High |
| C12 | Login/cookie capture | User signs in inside the browser; cookies are passed to the download engine | 4KVD Plus (in-app login for private content), YTDLnis (WebView cookies, separate process for incognito), yt-dlp | CookieManager → Netscape file; warn that a full export exposes all sites' cookies | [S29] [S14] [S5] | High |
| C13 | Cookie injection into native extractor | Give cookies to NewPipe Extractor for private videos | YTDLnis 1.9.1 | App-level | [S14] | High |
| C14 | Incognito browsing | No history/cookies persisted | Browsers, YTDLnis | Separate WebView data directory/profile | [S14] | Medium |
| C15 | Tabs | Multiple pages | Browsers, 1DM (UNVERIFIED) | Multiple WebView instances; memory heavy | — | Low |
| C16 | Bookmarks / history / saved links | Store pages and links for later | Browsers; Seal 2.0 alpha ("saved links") | Room DB | [S11] | Medium |
| C17 | Site-specific rules | Per-domain settings: UA, referer, credentials, connection count, engine | JDownloader (link crawler rules, UNVERIFIED), IDM (site logins, UNVERIFIED) | App-level rule table | [S30] | Low |
| C18 | Link grabber | Collect every link on a page or from pasted text, check availability/size, group into packages before download | JDownloader LinkGrabber, IDM "Download All" | DOM scrape via JS + HEAD checks | [S30] [S31] | Medium |
| C19 | Grab by filter | Filter grabbed links by type, extension, pattern, size | IDM site grabber, gallery-dl filters | Regex/glob filters | [S31] [S18] | High |
| C20 | Batch / numbered URL patterns | Expand ranges such as `img[001-100].jpg`, letter ranges, step | IDM batch download (UNVERIFIED this session), curl globbing (UNVERIFIED), ADM (UNVERIFIED) | Pure logic, easy | — | Low |
| C21 | Clipboard monitoring | Offer a download when a URL is copied | 1DM ("smart download"), IDM (UNVERIFIED), JDownloader (UNVERIFIED) | Android 10+ blocks background clipboard reads; only works while app/IME is focused — design as "paste detected on resume" (UNVERIFIED platform detail) | [S33] | Medium |
| C22 | Share-intent handling | Appear in the share sheet for URLs and text files, including batch lists | YTDLnis, Seal | `ACTION_SEND`/`ACTION_SEND_MULTIPLE`/`ACTION_VIEW` filters | [S13] | High |
| C23 | Take over browser downloads | Catch downloads started in other browsers | IDM (desktop browser integration) | Android: only via share/open-with intents or companion extension; no global hook | [S31] | High |
| C24 | Desktop-extension hand-off to phone | Browser extension sends the current link to the phone app | MyJDownloader remote (UNVERIFIED), KDE Connect-style tools (UNVERIFIED) | Needs relay server or LAN pairing; own extension must pass store review | — | Low |
| C25 | QR code hand-off | Scan a QR to import URL or pair with desktop | (UNVERIFIED in any surveyed product) | ZXing (Apache-2.0, UNVERIFIED) or ML Kit (needs Play services) | — | Low |
| C26 | Remote control / web UI | Control the manager from another device | JDownloader (MyJDownloader, web interface module), spotDL `web`, streamlink external HTTP | Embedded HTTP server; security review | [S30] [S25] [S21] | Medium |
| C27 | Blob download bridge | Save `blob:`/`data:` files that the WebView DownloadListener cannot fetch, by reading them in page JS and passing bytes to native | Common WebView workaround | JS FileReader + JavascriptInterface; memory-bound for large files (UNVERIFIED; source page unreachable) | — | Low |
| C28 | Download-all media on page | One action to queue every detected image/video | IDM, gallery-dl, VDH (UNVERIFIED) | C18 + C19 | [S31] | Medium |
| C29 | Hidden/private folder | Save into a folder hidden from the gallery | 1DM | `.nomedia` or app-private storage | [S33] | Medium |
| C30 | In-browser search to download | Search inside the app and press Download on a result | 4KVD Plus | C01 + A23 | [S29] | Medium |

### 3D. Whole-site and content capture

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Conf. |
|---|---|---|---|---|---|---|
| D01 | Recursive site mirror | Follow links to a depth (wget default 5, or infinite), rebuild directory structure locally | HTTrack, wget, IDM site grabber | HTTrack is GPL-3.0 C code with an Android app; or own crawler (jsoup, UNVERIFIED) | [S45] [S46] [S31] | High |
| D02 | Link conversion for offline browsing | Rewrite links to relative local paths; keep originals as backup | wget `-k -K`, HTTrack | Own implementation or HTTrack engine | [S46] [S45] | High |
| D03 | Page requisites | Fetch images, CSS, scripts needed to render one page | wget `-p` | Own | [S46] | High |
| D04 | Mirror update / timestamping | Re-run to fetch only changed files; resume interrupted mirrors | wget `-m`/`-N`, HTTrack, IDM periodic sync | Conditional GET | [S46] [S45] [S31] | High |
| D05 | Crawl filters, limits, robots | Include/exclude patterns, depth and size limits, robots.txt handling | HTTrack, wget, IDM grabber filters | Own | [S45] [S31] | Medium |
| D06 | Scheduled grabber projects | Run a site-grab project once, at a time, or periodically | IDM | WorkManager | [S31] | High |
| D07 | Pre-fetch and delete | Download then delete (cache warming) | wget `--delete-after` | Niche | [S46] | High |
| D08 | Single-file HTML page save | Inline all resources into one HTML | SingleFile (extension + CLI; Firefox for Android), ArchiveBox | SingleFile core is AGPL-3.0 — injecting it into a WebView has licence impact; commercial licence offered by author | [S44] [S48] | High |
| D09 | Auto-save pages | Save automatically after load for current/all tabs | SingleFile | App-level | [S44] | High |
| D10 | Annotate before saving | Highlight, add notes, remove elements | SingleFile | JS editor in WebView | [S44] | High |
| D11 | Self-extracting ZIP page | Page stored as a ZIP that is also viewable HTML | SingleFile | Complex; low priority | [S44] | High |
| D12 | Proof-of-existence / cloud upload of saved page | Hash-based proof; upload to Drive/GitHub | SingleFile | Optional | [S44] | High |
| D13 | MHTML web archive | Chromium web-archive format | Android WebView `saveWebArchive` (UNVERIFIED this session), Chrome | Built in to WebView; viewer support varies | — | Low |
| D14 | WARC capture | ISO web-archive container of raw HTTP exchanges; wget can write WARC (options not confirmed in the page fetched); ArchiveBox stores a wget WARC | wget, ArchiveBox | Java WARC libraries exist (jwarc, UNVERIFIED Android fit); WACZ packaging by Webrecorder (UNVERIFIED) | [S48] | Medium |
| D15 | Page to PDF | Render page to PDF | ArchiveBox (headless Chrome) | Android `PrintManager`/`WebView.createPrintDocumentAdapter` (UNVERIFIED this session) | [S48] | Medium |
| D16 | Full-page screenshot | PNG of the page | ArchiveBox | WebView draw to bitmap | [S48] | Medium |
| D17 | Reader-mode text extraction | Article text via Readability/Mercury | ArchiveBox | Readability.js in WebView (Apache-2.0, UNVERIFIED) | [S48] | Medium |
| D18 | Multi-format snapshot bundle | One URL → HTML, PDF, screenshot, WARC, text, media, favicon, headers, archive.org link | ArchiveBox | Combination of D08–D17 | [S48] | High |
| D19 | Bulk import of URLs to archive | From bookmarks export, browser history, RSS, Pocket/Pinboard/Instapaper, text/JSON/CSV | ArchiveBox | Parsers | [S48] | High |
| D20 | Image gallery download | Whole galleries/albums/user profiles from ~370 sites with site-aware naming | gallery-dl, JDownloader | gallery-dl is Python (GPL-2.0); could run in the same embedded Python as yt-dlp — packaging UNVERIFIED | [S17] [S19] | High |
| D21 | Gallery filters and ranges | Python-expression filters on files/posts/children, index ranges, uniqueness, date bounds | gallery-dl | via gallery-dl | [S18] | High |
| D22 | Ugoira conversion | Pixiv animation ZIP → WebM/MP4 via ffmpeg (mkvmerge for exact timing) | gallery-dl | ffmpeg | [S17] [S18] | High |
| D23 | Metadata sidecar files | Write JSON/text metadata next to media | gallery-dl `metadata`, yt-dlp `--write-info-json`/description/link files | Easy | [S18] [S1] | High |
| D24 | Version compare | Detect changed versions of an already-saved file; replace or enumerate | gallery-dl `compare` | Hash compare | [S18] | High |
| D25 | Manga chapter download | Chapter filters (e.g. chapter ranges), packaging as CBZ/ZIP | gallery-dl (chapter filter, zip post-processor), Tachiyomi/Mihon family | Legal exposure: Tachiyomi halted Jan 2024 after Kakao Entertainment threats | [S17] [S18] [S61] | High |
| D26 | Comic archive output | Store a chapter as ZIP/CBZ | gallery-dl `zip` | java.util.zip | [S18] | High |
| D27 | E-book download/convert | Fetch web serials to EPUB etc. | (FanFicFare, Calibre — UNVERIFIED, not researched) | Gap — needs follow-up | — | Low |
| D28 | Podcast subscription | RSS/Atom feeds, automatic episode download, OPML import/export, queue, auto-delete | AntennaPod (GPL-3.0; feature details UNVERIFIED on fetched page) | Own RSS parser + WorkManager | [S63] | Medium |
| D29 | RSS-driven automation | Watch any feed and auto-queue enclosures/links matching rules | ArchiveBox (RSS input, scheduled imports); torrent clients (UNVERIFIED) | Own | [S48] | Medium |
| D30 | Social media saver | Posts, reels, stories, carousels, clean TikTok; public and (with user login) private profiles; captions/comments/geotags | cobalt, Instaloader (MIT), yt-dlp, gallery-dl | yt-dlp/gallery-dl; account-ban risk when logged in | [S24] [S64] | High |
| D31 | Incremental profile sync | Stop at first known item; only newer than last run; follow profile renames | Instaloader | Archive DB (A22) | [S64] | High |
| D32 | Comments download | Save video comments with limits | yt-dlp (`max_comments` extractor arg), Instaloader | via engine | [S1] [S64] | High |
| D33 | Git/code repository capture | Clone repositories as part of archiving | ArchiveBox | JGit (EDL, UNVERIFIED) — low priority | [S48] | Medium |
| D34 | Proxy-based capture of other devices | MITM proxy archiving all traffic routed through it | ArchiveBox proxy | Out of scope on a phone | [S48] | Medium |

### 3E. Post-download processing

| ID | Feature | Detailed description | Found in | Android library / feasibility | Source | Conf. |
|---|---|---|---|---|---|---|
| E01 | Audio extraction | Strip video, keep/convert audio to mp3/aac/opus/flac etc. with quality setting | yt-dlp `-x`, VDH, cobalt, Seal, YTDLnis, 4KVD | ffmpeg (youtubedl-android ffmpeg module, FFmpeg 7.0.1) | [S1] [S9] [S26] | High |
| E02 | Remux | Change container without re-encoding | yt-dlp `--remux-video`, cobalt, 1DM (ts→mp4) | ffmpeg; Media3 Transformer for MP4 | [S1] [S24] [S33] | High |
| E03 | Re-encode / transcode | Convert codecs and formats | yt-dlp `--recode-video`, VDH (MP4/MKV/WebM), ffmpeg | ffmpeg (software, slow) or Media3 Transformer (MediaCodec hardware, API 23+, device-dependent) | [S1] [S26] [S39] | High |
| E04 | Custom post-processor arguments | Pass raw ffmpeg options per stage | yt-dlp `--postprocessor-args` | Advanced UI | [S1] | High |
| E05 | Embed subtitles | Mux subtitle tracks into the file | yt-dlp, Seal, YTDLnis | ffmpeg | [S1] [S10] [S13] | High |
| E06 | Burn-in subtitles | Hard-code subtitles into video | YTDLnis (internal yt-dlp plugin) | ffmpeg with libass; slow on phones | [S14] | High |
| E07 | Subtitle download and conversion | Manual and auto-generated subs, language lists, format preference, convert to srt/vtt/ass | yt-dlp, 4KVD, N_m3u8DL-RE | via engine | [S1] [S29] | High |
| E08 | External subtitle fetch | Search subtitles by file hash, title or IMDb id; free tiers 5/day anonymous, 20/day with account | OpenSubtitles API (used by media players) | REST client; quotas and API terms apply | [S51] | High |
| E09 | Embed thumbnail / cover art | Put thumbnail into audio/video file; convert thumbnail format | yt-dlp (mutagen/AtomicParsley/ffmpeg), Seal, spotDL | ffmpeg or tag library | [S1] [S10] [S25] | High |
| E10 | Embed metadata tags | Title, artist, album, date etc. into the container | yt-dlp `--embed-metadata`, Seal, YTDLnis (edit title/author), spotDL | ffmpeg; Java tag libs (jaudiotagger — licence UNVERIFIED) | [S1] [S13] [S25] | High |
| E11 | Parse/replace metadata | Regex extraction from title into fields; find-replace; `meta_` overrides | yt-dlp `--parse-metadata`, `--replace-in-metadata` | via engine | [S1] | High |
| E12 | Embed chapters | Write chapter markers | yt-dlp, YTDLnis | ffmpeg | [S1] [S13] | High |
| E13 | Split by chapters | One file per chapter | yt-dlp `--split-chapters`, YTDLnis | ffmpeg | [S1] [S13] | High |
| E14 | Remove chapters by regex | Cut chapters whose title matches | yt-dlp `--remove-chapters` | ffmpeg | [S1] | High |
| E15 | SponsorBlock mark | Turn crowd-sourced segments into chapters; categories: sponsor, self-promo, interaction reminder, intro, outro, preview/recap, filler, non-music, highlight (plus full-video labels) | yt-dlp | SponsorBlock HTTP API; database licence not confirmed | [S1] [S49] | High |
| E16 | SponsorBlock remove | Cut those segments from the file; optional keyframe forcing for clean cuts | yt-dlp, YTDLnis | ffmpeg; re-encode cost for exact cuts | [S1] [S13] | High |
| E17 | Embed info JSON | Attach full metadata JSON inside MKV | yt-dlp | ffmpeg | [S1] | High |
| E18 | Concatenate playlist | Join playlist items into one file | yt-dlp `--concat-playlist`, N_m3u8DL-RE `concat` | ffmpeg concat | [S1] [S22] | High |
| E19 | Fixups | Auto-repair known container faults (e.g. malformed AAC, DASH m4a) | yt-dlp `--fixup` | ffmpeg | [S1] | High |
| E20 | Exec hooks | Run a command after download/move | yt-dlp `--exec`, gallery-dl `exec`/`python`, JDownloader Event Scripter (UNVERIFIED) | On Android: Tasker/broadcast intent instead of shell | [S1] [S18] | High |
| E21 | Lyrics embedding | Fetch synced/plain lyrics and embed | spotDL, YTDLnis (lrclib.net, registered client to avoid throttling) | REST + tag write | [S25] [S14] | High |
| E22 | Extended attributes | Store source URL etc. in xattrs | yt-dlp `--xattrs` | Not meaningful on Android shared storage | [S1] | High |
| E23 | Internet shortcut files | Write .url/.webloc/.desktop link next to media | yt-dlp | Easy | [S1] | High |
| E24 | Checksum computation | MD5/SHA digests of downloaded files | gallery-dl `hash` (md5, sha1 default), 7-Zip-JBinding (hash fix noted), download managers | `MessageDigest`, `CRC32` in JDK | [S18] | High |
| E25 | Checksum verification against published value | Compare with user-pasted hash, `.sha256`/`.md5` sidecar, or Metalink hash | JDownloader (Metalink), aria2 (UNVERIFIED) | Easy | [S30] | Medium |
| E26 | PGP signature verification | Verify detached `.asc/.sig` | (UNVERIFIED in surveyed managers) | Bouncy Castle OpenPGP / PGPainless (licences UNVERIFIED) | — | Low |
| E27 | Archive extraction (zip/7z/rar/tar…) | Auto-extract after download; 7-Zip-JBinding lists 7z, Zip, Rar, Tar, GZip, BZip2, Cab, Iso, Lzh, Wim, Xar and more for extraction, and 7z/Zip/Tar/GZip/BZip2 for creation | JDownloader, 7-Zip family | 7-Zip-JBinding-4Android (LGPL-2.1, 7-Zip 16.02 — old engine; 16 KB alignment added); libarchive-android (Apache-2.0 wrapper, v1.1.6) | [S42] [S43] [S41] [S30] | High |
| E28 | Multi-part archives | Detect and extract split RAR/7z sets once all parts are present | JDownloader, 7-Zip-JBinding | Supported by the binding | [S30] [S42] | High |
| E29 | Password-protected archives with password list | Try each saved password automatically | JDownloader | Loop over list with 7-Zip-JBinding | [S30] [S42] | High |
| E30 | Delete archives after extraction | Clean-up option | JDownloader (UNVERIFIED) | Easy | — | Low |
| E31 | File joining (.001 / HJSplit) | Concatenate split parts; 7-Zip "Split" format listed | 7-Zip-JBinding | Trivial stream concat | [S42] | High |
| E32 | RAR5 support | Newer RAR format | libarchive (UNVERIFIED on Android build), newer 7-Zip (16.02 engine predates full RAR5? UNVERIFIED) | Must be tested; unRAR licence restrictions (UNVERIFIED) | — | Low |
| E33 | Rename rules/templates | Build names from metadata fields; rename existing files | yt-dlp templates, gallery-dl `rename`/`directory`, streamlink metadata variables | Own template engine | [S1] [S18] [S21] | High |
| E34 | Auto-sort into categories | Route by type/extension/rule into folders | IDM categories, gallery-dl `classify`, JDownloader Packagizer (UNVERIFIED) | Rule engine + SAF/MediaStore | [S31] [S18] | High |
| E35 | Duplicate detection | Skip by archive ID, by URL seen in run, by hash | yt-dlp archive, gallery-dl (`file-unique`, archive, compare) | DB + hashing | [S1] [S18] | High |
| E36 | Antivirus hand-off | Launch a scanner on completion | IDM | Android has no generic scanner intent (UNVERIFIED) | [S31] | High |
| E37 | VirusTotal hash lookup | Query file hash; public API is limited to 4 requests/min and 500/day and must not be used in commercial products | (third-party tools) | Feasible only with user-supplied key or a paid Premium licence | [S50] | High |
| E38 | Media-server naming | Jellyfin layout: `Series (year) [provider id]/Season 01/Series S01E01.ext`; specials in Season 00; sidecar subtitles `name.lang.flags.srt` | Jellyfin/Plex conventions; yt-dlp templates can produce them | Template presets | [S52] | High |
| E39 | Built-in player | Play completed and in-progress downloads; supports HLS/DASH/SS, Dolby Vision p10, VVC extraction | Media3 ExoPlayer; streamlink hands off to VLC/mpv | Media3 (Apache-2.0, UNVERIFIED); libVLC/libmpv alternatives (LGPL/GPL, UNVERIFIED) | [S38] [S21] | High |
| E40 | Built-in viewers | Images, PDF, text, archives browsing | File-manager-style apps (UNVERIFIED) | Android `PdfRenderer`, Coil/Glide (UNVERIFIED) | — | Low |
| E41 | Casting | Send playback to Cast devices via `CastPlayer` using the same Player interface; needs a receiver app | Media3 Cast | Cast framework depends on Google Play services (UNVERIFIED) — unavailable on de-Googled devices; DLNA/UPnP as alternative (UNVERIFIED) | [S40] | Medium |
| E42 | Open with external player | Launch default player on a file | VDH companion app (historic), streamlink | `ACTION_VIEW` + FileProvider | [S28] [S21] | High |
| E43 | Speed/frame-rate edit on export | Limit output frame rate, change speed, trim, crop, effects, tone-mapping | Media3 Transformer | Media3 | [S38] [S39] | High |
| E44 | Mtime/metadata sync on files | Set file time from metadata | gallery-dl `mtime`, yt-dlp | Limited by scoped storage | [S18] | Medium |
| E45 | Metadata refresh of existing library | Re-tag files already downloaded | spotDL `meta` | Tag library | [S25] | High |
| E46 | Post-processing in separate upgradable packages | ffmpeg/Python/Node/Deno delivered as updatable add-ons instead of baked into the APK | YTDLnis 1.9 | Own package repo; code-loading policy matters less off-Play, security matters more | [S14] | High |

## 4. Android libraries — licence and maintenance (as of Nov 2026)

| Library | Purpose | Licence | Maintenance status | Risks / notes | Source | Conf. |
|---|---|---|---|---|---|---|
| youtubedl-android | Wraps yt-dlp with bundled Python; optional ffmpeg and aria2c modules; runtime yt-dlp update (stable/nightly) | GPL-3.0 | 0.18.1 pre-release (16 Nov, year not shown) adds QuickJS; 0.18.0 added 16 KB page-size support; Python 3.11.10, FFmpeg 7.0.1, aria2 1.37.0 since 0.17.1 | Needs `extractNativeLibs=true`; README still mentions Python 3.8 (stale text); forces GPL on the app; yt-dlp requires Python 3.11+ | [S8] [S9] | High |
| yt-dlp (engine) | Extraction | Unlicense | Very active | JS runtime + PO tokens for YouTube; plugins are unsandboxed code | [S1] [S3] [S4] | High |
| NewPipe Extractor | Pure-JVM extractor for 5 services | GPL-3.0+ | v0.26.5; monthly fixes | Needs core-library desugaring below API 33, ProGuard keeps for Rhino | [S15] [S16] | High |
| ffmpeg-kit | FFmpeg wrapper | LGPL-3.0 (GPL-3.0 with GPL libs) | **Retired**: binaries removed Apr 2025; repo archived 2 Jul 2026; last Android release 6.0 (Aug 2023) | Do not adopt | [S34] [S35] [S36] | High |
| FFmpegKitNext | Author's successor | (licence not confirmed) | Source-only distribution; tracks newer FFmpeg | Requires own NDK build pipeline; repo not located by search this session | [S34] [S36] | Medium |
| Community ffmpeg-kit forks (`dev.ffmpegkit-maintained`, 16 KB forks) | Prebuilt binaries | LGPL-3.0 (one fork) | Best-effort, single maintainers; described by its own author as early | Supply-chain risk; verify builds | [S35] [S36] | Medium |
| Media3 (ExoPlayer, Transformer, Cast, download) | Playback, adaptive download-to-cache, hardware transcode, casting | Apache-2.0 (UNVERIFIED this session) | 1.10 released 30 Mar 2026; Google-maintained | Download output is a cache; Transformer codec support varies by device; Cast needs Play services (UNVERIFIED) | [S37] [S38] [S39] [S40] | High |
| libarchive-android (zhanghai) | libarchive via NDK with Java binding; bundles zlib, bzip2, xz, lz4, zstd, mbedcrypto | Apache-2.0 (wrapper) | v1.1.6; used by Material Files (UNVERIFIED) | Format list not stated on page; RAR support depth must be tested | [S41] | Medium |
| 7-Zip-JBinding-4Android | JNI to 7-Zip | LGPL-2.1 | omicronapps 16.02-2.03 (16 KB alignment); SorrowBlue Maven fork 16.02-2.03.1 (~6 months old) | 7-Zip 16.02 engine is from 2016 — security patches missing; unRAR terms UNVERIFIED | [S42] [S43] | High |
| adblock-rust (Brave) | Network + cosmetic filter engine, uBO syntax | MPL-2.0 | Active | No official Android/Kotlin binding listed — JNI wrapper needed | [S54] | High |
| AdblockAndroid | WebView adblock engine (C++ from brave/ad-block) | LGPL-2.1 | Activity unclear (105 commits; no release dates seen) | Possibly stale | [S55] | Medium |
| GeckoView | Alternative engine with WebExtensions and native messaging | MPL-2.0 (UNVERIFIED) | Mozilla-maintained | +50–80 MB APK per ABI (UNVERIFIED estimate) | [S53] | Medium |
| Chaquopy | Python in Android via Gradle | MIT | Active (version not shown) | Alternative to youtubedl-android's own Python packaging; yt-dlp integration effort UNVERIFIED | [S56] | Medium |
| aria2c (via youtubedl-android) | Multi-connection downloader | GPL-2.0+ (UNVERIFIED) | 1.37.0 bundled | — | [S9] | Medium |

## 5. Features unique to a single surveyed product

(“Unique” = seen in only one of the products examined in this session; other tools not surveyed may have them.)

| Product | Unique feature(s) | Source |
|---|---|---|
| yt-dlp | SponsorBlock mark/remove built in; `--live-from-start`; format-sort mini-language; TLS impersonation targets; Adobe Pass auth; metadata parse/replace language; EJS remote components | [S1] [S3] |
| N_m3u8DL-RE | Rich per-track select/drop filter language; live catch-up from a past time; real-time merge/pipe-mux; ad-keyword segment filtering; IPTV M3U channel pick; `doctor` self-check | [S22] |
| streamlink | Serve a stream to other devices over local HTTP; Chromium CDP "webbrowser" API for plugins; record-while-playing as a first-class mode | [S21] |
| gallery-dl | PostgreSQL download archive; `compare` post-processor for changed versions; Ugoira conversion; OAuth for art sites; Python-expression filters | [S17] [S18] |
| cobalt | Multi-item picker for carousel/story posts as a hosted paste-a-link flow; proxy-style design with no caching | [S23] [S24] |
| spotDL | Cross-service matching (metadata from one service, audio from another); two-way playlist folder sync | [S25] |
| YTDLnis | In-app PO-token provider server; separately upgradable Python/ffmpeg/Node/Deno packages; built-in terminal with pip; burn-subtitles plugin; cookie injection into NewPipe Extractor | [S13] [S14] |
| Seal | (none clearly unique; 2.0 alpha adds saved links and a troubleshooting page) | [S11] |
| 4K Video Downloader Plus | Channel subscriptions with auto-download; Smart Mode presets; single JSON export of downloads + subscriptions | [S29] |
| IDM | Panel option to show for protected content and then try an unprotected variant before refusing; hourly megabyte quota limiter; scheduled grabber projects with dial-up/shutdown actions | [S31] [S32] |
| JDownloader | DLC/CCF/RSDF container decryption; own CAPTCHA OCR; password-list search for split RARs; hundreds of hoster plugins with premium accounts | [S30] |
| SingleFile | Self-extracting ZIP/HTML hybrid; annotation editor before save; blockchain proof of existence | [S44] |
| ArchiveBox | One URL → many redundant formats; MITM archiving proxy; imports from read-later services | [S48] |
| Instaloader | Follows profile renames; `--latest-stamps` incremental mode | [S64] |
| Media3 | Requirements-based download scheduling (idle/charging/network) tied to a cache with stream keys; legitimate offline DRM licences | [S37] |
| GeckoView | Bundled WebExtensions with native messaging to the host app | [S53] |
| 1DM | Hidden-folder saving combined with torrent + browser + sniffer in one Android app (description from a directory listing) | [S33] |

## 6. Legal notes

1. **DRM circumvention is out of scope and unlawful.** Under 17 U.S.C. §1201, bypassing a measure that controls access to a copyrighted work is prohibited, and so is making or distributing tools primarily designed for that purpose or for defeating copy controls. "Circumvent" covers descrambling, decrypting, avoiding, bypassing, removing, deactivating or impairing a measure without the owner's authority. [S60] (High). The EU (InfoSoc Directive Art. 6) and many other jurisdictions have equivalents (UNVERIFIED this session).
   - Product rule: detect Widevine/PlayReady/FairPlay and refuse with an explanation; never embed CDM keys, key-extraction, licence-server spoofing, or a "paste your keys" decryptor (N_m3u8DL-RE-style `--key`).
   - Reference behaviour: yt-dlp declines DRM-only services [S6]; IDM refuses protected streams and says so [S32]; cobalt restricts itself to free public content [S23].
2. **Non-DRM protections are legally contested.**
   - Germany: the Hamburg Regional Court (2023) held that youtube-dl circumvents YouTube's protection and found the host Uberspace liable; the Higher Regional Court rejected the appeal in November 2024; the host faced fines up to €250,000 [S58] (Medium — news source).
   - USA: RIAA's 2020 §1201 notice took youtube-dl off GitHub; GitHub reinstated it on 16 Nov 2020 after EFF argued the signature mechanism is not an effective access control and the tool has substantial lawful uses [S57] (High). In Yout v. RIAA the district court dismissed Yout's suit; the Second Circuit appeal (22-2760) was argued in Feb 2024 and still pending in April 2026, with RIAA arguing the "rolling cipher" is an access control [S59] (Medium).
   - Consequence: shipping YouTube extraction (JS challenge solving, PO-token generation) carries real litigation risk, especially in Germany. Consider making the engine a user-installed/updatable component, geo-aware defaults, and counsel review.
3. **Copyright.** Downloading may be lawful for own content, public-domain/Creative Commons works, licensed content, or private-copy exceptions in some countries; redistribution generally is not. The app should state that the user is responsible, as spotDL and cobalt do [S25] [S23]. Not legal advice.
4. **Site terms of service.** Most platforms forbid downloading outside their own features (YouTube ToS text not fetched this session — UNVERIFIED). Logged-in scraping can lead to account or IP blocks; yt-dlp's PO-token guide warns of blocks [S4], and its FAQ describes 429/402 IP blocking [S5].
5. **Piracy-oriented sources.** yt-dlp rejects sites primarily used for infringement [S6]. Tachiyomi stopped development in January 2024 after legal threats from Kakao Entertainment over extensions reaching pirated manga [S61]. Do not bundle extensions/sources for infringing sites; an open plugin system shifts but does not remove risk.
6. **Music matching (spotDL model).** Audio comes from YouTube, not Spotify [S25]; still involves Spotify metadata API terms and YouTube ToS (UNVERIFIED).
7. **Open-source licence obligations.** GPL-3.0 (youtubedl-android, NewPipe Extractor, AntennaPod code), GPL-2.0 (gallery-dl, vdhcoapp), AGPL-3.0 (cobalt, SingleFile), LGPL (7-Zip-JBinding, AdblockAndroid, ffmpeg builds), MPL-2.0 (adblock-rust). Seal and YTDLnis additionally reserve their names for forks [S10] [S13]. A proprietary app must avoid linking GPL/AGPL parts; whether invoking a separately installed yt-dlp package avoids GPL reach is a question for counsel.
8. **Third-party API terms.** VirusTotal public API: 4 req/min, 500/day, no use in commercial products [S50]. OpenSubtitles: 5/day anonymous, 20/day free account [S51]. SponsorBlock database licence not confirmed [S49]. lrclib asks clients to register/identify (inferred from YTDLnis notes) [S14].
9. **Codec patents.** H.264/HEVC/AAC encoders in a self-built FFmpeg may raise patent-licence questions (UNVERIFIED); hardware MediaCodec via Media3 avoids shipping encoders.
10. **Distribution.** Android developer verification: enforcement from 30 Sep 2026 in BR/ID/SG/TH on certified devices, global rollout expected 2027; unverified apps installable only via ADB or a high-friction 24-hour flow; $25 standard account, limited-distribution accounts capped at 20 devices [S62] (Medium — news source). A downloader with contested legal status may face verification or Play Protect problems (speculative).

## 7. Feasibility and risk summary

| Area | Feasibility on Android | Main risks |
|---|---|---|
| yt-dlp-based extraction | Proven (Seal, YTDLnis) | APK size (Python + ffmpeg + JS runtime per ABI); GPL; weekly breakage; YouTube JS/PO-token arms race; QuickJS slowness on old builds |
| Native HLS/DASH/SS downloader | Good — Media3 parsers or own; AES-128 trivial | Live recording vs Doze/background limits; fMP4 muxing correctness; exporting from Media3 cache to a normal file |
| Muxing/transcoding | Good with FFmpeg; partial with Media3 Transformer | ffmpeg-kit retirement → own build pipeline; 16 KB page alignment; thermal/battery cost of software encodes |
| WebView sniffer | Good for manifests and progressive files | No request bodies; blob/MSE; service workers; sites with token-bound segment URLs; DRM streams must be refused |
| Ad block / user scripts | Moderate | No extension API in WebView; JNI wrapper for adblock-rust; GeckoView adds size |
| Site mirroring / page capture | Moderate | JS-heavy sites need a rendered capture (WebView) rather than wget-style crawl; AGPL of SingleFile |
| Gallery/manga/social | Moderate (via gallery-dl in embedded Python) | Legal exposure (manga), account bans, NSFW content handling |
| Archive extraction | Good | Old 7-Zip engine in the JBinding (security); RAR5 coverage; path-traversal ("zip slip") and decompression-bomb defences required |
| Verification/scanning | Checksums easy; PGP moderate | VirusTotal terms block commercial use of the free API |
| Player/casting | Good with Media3 | Cast depends on Play services (UNVERIFIED) |
| Storage | — | Scoped storage: youtubedl-android notes direct writes limited to Download/Documents on API 30+ [S8]; SAF/MediaStore copy step needed |

## 8. Open questions

1. Is the product open source (GPL-3.0 compatible)? If not, yt-dlp must be integrated without youtubedl-android/NewPipe Extractor, or delivered as a separate user-installed component — is that legally sufficient?
2. Which JS runtime ships: QuickJS (small, slower) vs Deno/Node (large, faster)? What is measured EJS solve time on low-end ARM devices? (Not measured.)
3. Will the app generate PO tokens on-device (hidden WebView/BotGuard)? Legal and stability review needed.
4. FFmpeg supply: own NDK build, FFmpegKitNext source build, or a community fork? Who owns security updates? LGPL-only or GPL build (x264/x265)?
5. WebView or GeckoView for the built-in browser? Need a size/performance/extension-capability benchmark.
6. Exact WebView interception limits (schemes not delivered to `shouldInterceptRequest`, service-worker requests via `ServiceWorkerClient`) — the API page could not be read fully; needs a prototype.
7. DRM detection signal list (HLS key-format URIs, DASH scheme UUIDs, EME events) must be compiled and tested; not verified this session.
8. Which jurisdictions will the APK target? Germany's youtube-dl rulings and the pending US Yout decision change the risk of a built-in YouTube path.
9. Does SponsorBlock's database licence permit use in a commercial app? Not confirmed.
10. RAR5 and encrypted-header support in libarchive-android vs 7-Zip-JBinding (16.02): test matrix required; is there a maintained binding to a current 7-Zip?
11. Gaps not researched in depth: e-book downloaders (FanFicFare, Calibre recipes), JDownloader Packagizer/Event Scripter/MyJDownloader specifics (official feature page was empty), IDM batch wildcard syntax, 4K Video Downloader Android feature list, youtube-dl current status, HTTrack Android details, DLNA libraries, PGP libraries, MHTML/WARC Android APIs, AntennaPod feature list, Android clipboard restrictions, Widevine level details.
12. Release-year ambiguity for Seal 1.13.1 / 2.0.0-alpha.5, youtubedl-android 0.18.1 and NewPipe Extractor 0.26.5 — confirm on GitHub.
13. Developer verification: will the client register as a verified developer, and could a downloader app be refused?

## 9. Sources

[S1]: https://github.com/yt-dlp/yt-dlp/blob/master/README.md
[S2]: https://github.com/yt-dlp/yt-dlp/blob/master/supportedsites.md
[S3]: https://github.com/yt-dlp/yt-dlp/wiki/EJS
[S4]: https://github.com/yt-dlp/yt-dlp/wiki/PO-Token-Guide
[S5]: https://github.com/yt-dlp/yt-dlp/wiki/FAQ
[S6]: https://github.com/yt-dlp/yt-dlp/blob/master/CONTRIBUTING.md
[S7]: https://www.gigazine.net/gsc_news/en/20251113-yt-dlp-required-deno-javascript-runtime
[S8]: https://github.com/yausername/youtubedl-android
[S9]: https://github.com/yausername/youtubedl-android/releases
[S10]: https://github.com/JunkFood02/Seal
[S11]: https://github.com/JunkFood02/Seal/releases
[S12]: https://github.com/JunkFood02/Seal/issues/2543
[S13]: https://github.com/deniscerri/ytdlnis
[S14]: https://github.com/deniscerri/ytdlnis/releases
[S15]: https://github.com/TeamNewPipe/NewPipeExtractor
[S16]: https://github.com/TeamNewPipe/NewPipeExtractor/releases
[S17]: https://github.com/mikf/gallery-dl
[S18]: https://github.com/mikf/gallery-dl/blob/master/docs/configuration.rst
[S19]: https://github.com/mikf/gallery-dl/blob/master/docs/supportedsites.md
[S20]: https://streamlink.github.io/
[S21]: https://streamlink.github.io/cli.html
[S22]: https://github.com/nilaoda/N_m3u8DL-RE
[S23]: https://github.com/imputnet/cobalt
[S24]: https://github.com/imputnet/cobalt/blob/main/api/README.md
[S25]: https://github.com/spotDL/spotify-downloader
[S26]: https://addons.mozilla.org/en-US/firefox/addon/video-downloadhelper
[S27]: https://www.downloadhelper.net/
[S28]: https://github.com/aclap-dev/vdhcoapp
[S29]: https://www.4kdownload.com/blog/2023/07/10/introducing-4k-video-downloader-plus
[S30]: https://en.wikipedia.org/wiki/JDownloader
[S31]: https://www.internetdownloadmanager.com/features2.html
[S32]: https://internetdownloadmanager.com/register/new_faq/video11.html
[S33]: https://alternativeto.net/software/1dm/about
[S34]: https://github.com/arthenica/ffmpeg-kit
[S35]: https://dev.to/lucquebec/ffmpegkit-is-retired-heres-how-to-fix-your-android-build-ndk-r26c-patch-35j0
[S36]: https://www.itpathsolutions.com/ffmpegkit-shutdown-what-to-do-next
[S37]: https://developer.android.com/media/media3/exoplayer/downloading-media
[S38]: https://android-developers.googleblog.com/2026/03/media3-110-is-out.html
[S39]: https://developer.android.com/media/media3/transformer
[S40]: https://developer.android.com/media/media3/cast
[S41]: https://github.com/zhanghai/libarchive-android
[S42]: https://github.com/omicronapps/7-Zip-JBinding-4Android
[S43]: https://central.sonatype.com/artifact/com.sorrowblue.sevenzipjbinding/7-Zip-JBinding-4Android
[S44]: https://github.com/gildas-lormeau/SingleFile
[S45]: https://github.com/xroche/httrack
[S46]: https://www.gnu.org/software/wget/manual/html_node/Recursive-Retrieval-Options.html
[S47]: https://www.gnu.org/software/wget/manual/html_node/HTTP-Options.html
[S48]: https://github.com/ArchiveBox/ArchiveBox
[S49]: https://wiki.sponsor.ajay.app/w/Segment_Categories
[S50]: https://docs.virustotal.com/reference/public-vs-premium-api
[S51]: https://opensubtitles.tawk.help/article/about-the-api
[S52]: https://jellyfin.org/docs/general/server/media/shows
[S53]: https://firefox-source-docs.mozilla.org/mobile/android/geckoview/consumer/web-extensions.html
[S54]: https://github.com/brave/adblock-rust
[S55]: https://github.com/Edsuns/AdblockAndroid
[S56]: https://github.com/chaquo/chaquopy
[S57]: https://www.eff.org/deeplinks/2020/11/github-reinstates-youtube-dl-after-riaas-abuse-dmca
[S58]: https://torrentfreak.com/court-rejects-appeal-of-youtube-dl-hosting-provider-uberspace-241127/
[S59]: https://www.digitalmusicnews.com/2026/04/13/yout-v-riaa-cox-decision/
[S60]: https://www.law.cornell.edu/uscode/text/17/1201
[S61]: https://alternativeto.net/news/2024/1/manga-reader-app-tachiyomi-ceases-development-amid-legal-threats-from-kakao-entertainment
[S62]: https://thehackernews.com/2026/06/google-sets-sept-30-deadline-for.html
[S63]: https://github.com/AntennaPod/AntennaPod
[S64]: https://github.com/instaloader/instaloader

Notes on sources: S1 was read through a CDN mirror of the same file; S6 through a third-party git mirror of yt-dlp's CONTRIBUTING.md; S30 and S33 are secondary (encyclopaedia/directory); S58, S59, S61, S62 are news reports. Pages that could not be read: JDownloader's official feature wiki (empty placeholder), the Android `WebViewClient` reference (truncated), a ProAndroidDev article on blob downloads (client error).
