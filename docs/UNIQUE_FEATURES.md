# Unique and rare features

The owner asked on 2027-01-01 for everything rare or unique found in the open-source downloader research. This file is the list and the order.
There are 60 features: 23 marked X (found in one project only, or one family) and 37 marked R (found in a few).

Code is written for PowerFast from the idea, or ported from permissive licences only (MIT, Apache-2.0, BSD). Nothing here opens DRM, accounts or paywalls.
"Tested" means an automated test on the build machine. Nothing here has run on a real phone yet.

## Group 1: faster and smarter downloading (in this pull request)

| Id | Feature | Seen in | Note |
|---|---|---|---|
| R06 | Hedged requests: race the slowest piece | [anmolkapil/plexo](https://github.com/anmolkapil/plexo) | `SegmentedDownloader.hedgeSegment`. Off on metered networks. Tested. |
| R02 | Bond Wi-Fi, mobile data and Ethernet for one download | [anmolkapil/plexo](https://github.com/anmolkapil/plexo) | `core/unique/Lanes.kt`, `downloads/unique/MobilePath.kt`. Off by default, monthly cap 1 GB. Rules tested; the switch of networks on a real phone is not. |
| X18 | Network path chosen per segment from a remembered track record | [zerx-lab/FluxDown](https://github.com/zerx-lab/FluxDown) | Per connection speed of each path is kept per site. Tested. |
| R04 | Learned connection limit per host | [SurgeDM/Surge](https://github.com/SurgeDM/Surge) | `core/unique/HostMemory.kt`. One connection is closed on every 429 or 503. Tested. |
| R05 | Connection count tuned from measured delay | [huggingface/xet-core](https://github.com/huggingface/xet-core) | Fewest connections that reach 90 % of the best known speed. Tested. Uses finished runs, not a live delay measurement. |
| R07 | Mirror chosen by remembered speed | [aria2/aria2](https://github.com/aria2/aria2) | The failover order starts with the fastest known site. Site memory tested. |
| R10 | Pause when a file with the same space need will not fit, then resume by itself | [sabnzbd/sabnzbd](https://github.com/sabnzbd/sabnzbd) | Bytes promised to running downloads are not counted as free. Rule tested. |
| R11 | Explain why a download is slow or stuck | [robtacconelli/OctoMX](https://github.com/robtacconelli/OctoMX) | `core/unique/SpeedDiagnosis.kt`, shown on the download's tools page. Tested. |
| R13 | Rescue a dead link from the Wayback Machine | [dipu-bd/lightnovel-crawler](https://github.com/dipu-bd/lightnovel-crawler) | `core/unique/Rescue.kt`. Runs only when the user presses the button. Links with a token are never sent. Rules tested; archive.org itself could not be reached from the build machine. |
| R28 | Smart preview: last part first | [saldl/saldl](https://github.com/saldl/saldl) | `SegmentPlanner.planEdgesFirst`. Tested. |
| R36 | Full speed only while nobody is using the computer | [nexonic-technologies/nexonic-download-manager](https://github.com/nexonic-technologies/nexonic-download-manager) | `core/unique/SpeedRules.kt`. Off by default. Tested. |
| X16 | Speed control that reads latency instead of a fixed number, for the whole client | [BiglySoftware/BiglyBT](https://github.com/BiglySoftware/BiglyBT) | `LatencyGovernor`, measured against the download's own server. Off by default. Tested with a simulated line. |
| X06 | Keep finished files in sync with the server | [nexonic-technologies/nexonic-download-manager](https://github.com/nexonic-technologies/nexonic-download-manager) | Manual check, or automatic while the app runs on an unmetered network. Comparison rule tested. |

## Group 2: files and media (in this pull request)

| Id | Feature | Seen in | Note |
|---|---|---|---|
| X05 | Safe browser hand-off: test the link before the browser lets go | [nexonic-technologies/nexonic-download-manager](https://github.com/nexonic-technologies/nexonic-download-manager) | `core/unique/LinkCheck.kt`, `browser/net/LinkProbe.kt`: one byte is asked with the real headers; a sign-in page, an expired link or another size is shown before the download starts. Rules tested. |
| X08 | Download a clip from an ordinary MP4 or WebM by reading its index, without yt-dlp or ffmpeg | [tonhowtf/omniget](https://github.com/tonhowtf/omniget) | `core/unique/Mp4Clip.kt`. MP4, MOV and M4A; WebM is not covered yet. Tested; the clip was also checked with ffmpeg, picture for picture. |
| X17 | Free the archive's disk space while it is still downloading and extracting | [agouin/peel](https://github.com/agouin/peel) | `TarStream`, `ForwardReader`: ZIP, TAR and TAR.GZ are unpacked while they are fetched and the archive is never stored. Tested with archives from GNU tar. |
| R01 | Repair a finished archive by fetching only its damaged bytes | [armannnj/AR_DL](https://github.com/armannnj/AR_DL) | `ArchiveRepair`: damaged files are found by checksum and only they are fetched again. Tested. |
| R03 | Delta download: reuse an old local version | [nexonic-technologies/nexonic-download-manager](https://github.com/nexonic-technologies/nexonic-download-manager) | `ZipDelta` for ZIP, APK and similar files. Tested. |
| R31 | Steam, Epic and GOG style chunk patching | [derrod/legendary](https://github.com/derrod/legendary) | `core/unique/Zsync.kt`: for any file with a published `.zsync` block list. Tested with a list written from the format description, not by the original zsync tool. |
| R29 | Merge remote ZIP browsing with normal downloads | [anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager) | `RemoteZip`: see the list of a ZIP on the site and fetch only the chosen files. ZIP64 is read. Tested. |
| R24 | Largest version of any image from its thumbnail | [qsniyg/maxurl](https://github.com/qsniyg/maxurl) | `core/unique/LargestImage.kt`: 19 address rules, and the site must answer with a larger image. Rules tested. |
| R23 | Deep-zoom image joined to full resolution | [lovasoa/dezoomify-rs](https://github.com/lovasoa/dezoomify-rs) | `core/unique/DeepZoom.kt`: IIIF, Deep Zoom and Zoomify, joined to one PNG without a memory limit on the height. Plans and the PNG writer tested. |
| R25 | Choose the right release file for this machine | [zyedidia/eget](https://github.com/zyedidia/eget) | `core/unique/ReleasePicker.kt`: GitHub and Codeberg project pages in the add sheet. Rules tested. |
| R15 | Scheduled re-download when better quality appears | [kieraneglin/pinchflat](https://github.com/kieraneglin/pinchflat) | `core/unique/BetterQuality.kt`, `app/integration/QualityWatch.kt`: looks again after 2, 8, 24, 72 and 168 hours. Off by default. Rules tested. |
| R16 | Look-alike duplicate finder | [hydrusnetwork/hydrus](https://github.com/hydrusnetwork/hydrus) | `core/unique/LookAlike.kt`, `downloads/unique/Looks.kt`: pictures, and videos by five moments. Grouping tested; reading real pictures on Android is not. |
| X22 | Self-opening saved web page that is also a ZIP | [gildas-lormeau/SingleFile](https://github.com/gildas-lormeau/SingleFile) | `core/unique/WholePage.kt`: saved from the built-in browser. Tested; a page saved by Chromium was opened offline again and read by unzip. |
| R12 | Proof of when a file was saved | [gildas-lormeau/single-file-cli](https://github.com/gildas-lormeau/single-file-cli) | `core/unique/TimeProof.kt`: OpenTimestamps file next to the download. Tested against the reference Python library; the public servers could not be reached from the build machine. |
| X21 | Assemble an app update from files already installed | [open-ani/animeko](https://github.com/open-ani/animeko) | `AppDelta`, `app/integration/DeltaDownloader.kt`: must match the SHA-256 of the update manifest, otherwise the whole file is fetched. |

## Group 3: devices and torrents (in this pull request)

| Id | Feature | Seen in | Note |
|---|---|---|---|
| X01 | Swarm merging: torrents that contain the same file feed each other | [BiglySoftware/BiglyBT](https://github.com/BiglySoftware/BiglyBT) | `torrent/logic/SwarmMerge.kt`: files with the same size and piece layout are passed between two torrents; every piece is checked by hash. Tested with real libtorrent sessions. |
| X04 | Adopt another app's half-finished torrent files on Android | [Kaos599/Maglev](https://github.com/Kaos599/Maglev) | `AdoptFiles`, `TreeFiles`: the user picks the folder of the other app; files of the same size are copied in and checked by hash. Tested. |
| R34 | Use torrent, eD2k, Gnutella and Soulseek sources for one single file | [robtacconelli/OctoMX](https://github.com/robtacconelli/OctoMX) | An HTTP link becomes one more source of a torrent, and a torrent is checked piece by piece. HTTP and torrent only: eD2k, Gnutella and Soulseek are not included. Tested. |
| R35 | Torrent peers spread over Wi-Fi and mobile data | [Kaos599/Maglev](https://github.com/Kaos599/Maglev) | Torrents on Wi-Fi and mobile data together, inside the same monthly limit as R02. Plan tested; whether Android lets libtorrent use both is not. |
| X23 | Blocking torrent peers by several behaviours together, written as user expressions | [PBH-BTN/PeerBanHelper](https://github.com/PBH-BTN/PeerBanHelper) | `PeerRules.kt`: rules in plain lines decide which peers are blocked and for how long. Tested. |
| R21 | Search the torrent network from your own index | [bitmagnet-io/bitmagnet](https://github.com/bitmagnet-io/bitmagnet) | `DhtIndex.kt`: a private search index built from the public DHT (BEP 51), off by default. Query rules tested; the public DHT could not be reached from the build machine. |
| X19 | Several CDN servers of the same host used at once (FluxDown and its derivative RinaDown) | [zerx-lab/FluxDown](https://github.com/zerx-lab/FluxDown) | `downloads/unique/ServerLanes.kt`: one path per server address. Off by default. Tested. |
| X27 | Phones as shared internet lanes with their own budgets | [InfoDiveLabs/braid](https://github.com/InfoDiveLabs/braid) | `DataLender`: a phone on the same Wi-Fi lends its mobile data with a code and a limit, for https links only. Tested over a local connection, not with two phones. |
| X14 | Ad hoc Wi-Fi hotspot with credentials agreed over Bluetooth | [spieglt/FlyingCarpet](https://github.com/spieglt/FlyingCarpet) | `app/nearby`: a hotspot of the sending phone; its name and password travel over Bluetooth, sound or a QR code. Ticket and file server tested; radios need two phones. |
| X13 | Connect two devices by sound, then transfer the file directly | [ggerganov/wave-share](https://github.com/ggerganov/wave-share) | `core/unique/SoundCode.kt`: own sound code with error correction, then a direct transfer. Tested with simulated noise and an echo. |
| R19 | Files carried by animated QR codes | [infrost/RaptorQR](https://github.com/infrost/RaptorQR) | `core/unique/MovingCode.kt`: files up to 1 MB, and missed pictures do not matter. Tested with a third of the codes lost; the camera itself is not. |

## Group 4: recognition, archiving and large engines (in this pull request)

| Id | Feature | Seen in | Note |
|---|---|---|---|
| R17 | Local speech recognition for subtitles and search | [nexmoe/VidBee](https://github.com/nexmoe/VidBee) | `core/unique/Speech.kt`, `app/lab/Sounds.kt`: subtitles and speech search with Vosk, without the internet after one model download (31 to 318 MB). Word and subtitle logic tested; Vosk itself was tried on the build machine, not on Android. |
| R18 | Music recognised by fingerprint and tagged | [henriquesebastiao/downtify](https://github.com/henriquesebastiao/downtify) | `SoundPrint.kt`: own fingerprint code, equal to the original fpcalc in the test. The name lookup uses AcoustID with the user's own key and could not be reached from the build machine. |
| R14 | Scrapers that find an element again after a redesign | [D4Vinci/Scrapling](https://github.com/D4Vinci/Scrapling) | `ElementFinder.kt`: finds the followed link again after a page was redesigned. Tested. |
| X20 | Downloader plugins that an AI workflow tests on real hosters and repairs | [firsttris/haul](https://github.com/firsttris/haul) | `SitePlugin.kt`: recipes of simple steps with a built-in test and repair; a recipe cannot run code. Tested. |
| X25 | Record WebRTC video from inside the page | [xifangczy/cat-catch](https://github.com/xifangczy/cat-catch) | `pf_recorder.js`: all pictures and voices of a web call in one file. Off by default, never with protected media. Tested in Chromium with two calls at once; not in Android's WebView. |
| X26 | AI agent that searches the web for the file | [linroid/ketch](https://github.com/linroid/ketch) | `Assistant`: any service with the common chat interface, with the user's key. It can only search and open public pages and it downloads nothing by itself. Tested with a stand-in service. |
| X10 | Quality check of a saved website against the original | [webrecorder/browsertrix-crawler](https://github.com/webrecorder/browsertrix-crawler) | `SaveCheck`: compares text, files and pictures of the saved and the live page. Tested; the picture part needs Android. |
| X11 | Podcast advert removal by downloading the same episode twice | [ttlequals0/MinusPod](https://github.com/ttlequals0/MinusPod) | `AdCut.kt`: removes what differs between two copies of an MP3 episode. Finds only adverts that change between downloads. Tested. |
| X24 | Change crawl filters while the crawl runs by editing a file | [ArchiveTeam/grab-site](https://github.com/ArchiveTeam/grab-site) | `SiteGrab.kt`: whole sites as standard WARC, with rules that can change while it runs. Tested; the file was also read by the reference library. |
| R22 | Passive archive of everything you browse | [Own-Data-Privateer/hoardy-web](https://github.com/Own-Data-Privateer/hoardy-web) | `VisitArchive.kt`: visited pages kept for searching. Off by default; never private tabs or pages with a password field. Tested. |
| R26 | Model-aware downloads from Hugging Face | [bodaay/HuggingFaceModelDownloader](https://github.com/bodaay/HuggingFaceModelDownloader) | `ModelPicker`: model files from Hugging Face pages, the best one for the memory of the phone first. Rules tested; the site could not be reached from the build machine. |
| R27 | Parser sandbox: converters cannot read your files | [scryer-media/weaver](https://github.com/scryer-media/weaver) | `Unpacker.kt`, `UnpackService`: ZIP and TAR are read in an Android process without files, network or permissions. Both sides tested; the Android process itself is not. |
| R08 | Usenet: download, repair and unpack in one pass | [nzbfast/nzbfast](https://github.com/nzbfast/nzbfast) | `Usenet.kt`: own NNTP, yEnc, PAR2 repair and RAR reading, and video plays while it arrives. Tested with real RAR and PAR2 files and a local news server. Packed RAR files are saved as they are; only stored ones are opened. |
| R09 | Play from Usenet while repairing damage | [envermeister/Zanzibarr](https://github.com/envermeister/Zanzibarr) | `Par2.kt`: repairs missing parts. Tested with files made by the original par2. |
| R32 | Off-line network cache for game updates | [regix1/lancache-manager](https://github.com/regix1/lancache-manager) | `StoreCache.kt`: a proxy on the phone that keeps game updates. Tested with a local server; encrypted stores pass through without being kept. |
| X09 | Recording fleet: one controller, many recording machines, automatic hand-over | [biliup/biliup](https://github.com/biliup/biliup) | `Fleet.kt`: phones share the recording of live streams, and the work of a silent phone moves on. Rules and wire tested, not with two phones. |

## Last features (in this pull request)

| Id | Feature | Seen in | Note |
|---|---|---|---|
| X15 | Direct server-to-server FTP copy | [lavv17/lftp](https://github.com/lavv17/lftp) | `FtpDirectCopy.kt`: direct FTP server to server copy. Tested with two local servers; most public servers refuse it today. |
| R20 | Hidden or illegal peers avoided through layered routing | [Tribler/tribler](https://github.com/Tribler/tribler) | Uses the Tor or I2P app on the phone, for downloads and for I2P torrents. It is not an onion network of our own. The I2P path was tested with real libtorrent and a stand-in router. |
| R30 | Encryption that resists later quantum computers | [schollz/croc](https://github.com/schollz/croc) | `Kem.kt`, `Sealed.kt`: ML-KEM-768 (checked against BouncyCastle) and AES-GCM protect transfers between two phones. Web downloads get it once Android's TLS has it. |
| R33 | Retro game sets with one version per title | [shokoe/RomGoGetter](https://github.com/shokoe/RomGoGetter) | `OneVersion`: keeps one version per game title in a list the user brings. Tested. |

## Left out on purpose

| Id | Feature | Seen in | Note |
|---|---|---|---|
| R37 | New IP address by running a router reconnect script when a hoster's limit is reached | [pyload/pyload](https://github.com/pyload/pyload) | Restarting the router for a new address gets around a site's own limit. `07_FEASIBILITY/Circumvention_Exclusions.md` and decision D-084 exclude it, so it is not built. |

## Not rare, but the best version of a common feature

These 13 came up in the same research. Some arrive with the Mister Download Manager work.

- B01: Crash-safe resume that stays honest ([FortoGraphy/prism-download-manager](https://github.com/FortoGraphy/prism-download-manager))
- B02: Work stealing between segments ([anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager))
- B03: Chat next to or inside the video ([lay295/TwitchDownloader](https://github.com/lay295/TwitchDownloader))
- B04: Torrent v2 written from scratch in Kotlin Multiplatform ([linroid/ketch](https://github.com/linroid/ketch))
- B05: Two-layer checksum discovery ([nexonic-technologies/nexonic-download-manager](https://github.com/nexonic-technologies/nexonic-download-manager))
- B06: Captcha solved by the user in their own browser ([firsttris/haul](https://github.com/firsttris/haul))
- B07: Live rewind and recording from the start ([yt-dlp/yt-dlp](https://github.com/yt-dlp/yt-dlp))
- B08: Files routed by content, not only extension ([zerx-lab/FluxDown](https://github.com/zerx-lab/FluxDown))
- B09: MCP server inside the app ([anefzaoui/misterdownloadmanager](https://github.com/anefzaoui/misterdownloadmanager))
- B10: Upload and seed rules for torrents as an automation engine ([autobrr/qui](https://github.com/autobrr/qui))
- B11: Viewers who watch the same HTTP stream share segments ([Novage/p2p-media-loader](https://github.com/Novage/p2p-media-loader))
- B12: Parity added to your own store ([kopia/kopia](https://github.com/kopia/kopia))
- B13: The AICH tree finds bad 180 KB blocks ([irwir/eMule](https://github.com/irwir/eMule))
