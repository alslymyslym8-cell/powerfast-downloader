# Batch Report — Phase 1, Batches 1A and 1B, Wave 1 (download domain) discovery

Phase: 1 (discovery) · Batches: 1A and 1B, extended to the whole Wave 1 download domain (media, P2P, browser capture, cloud/remote) under the fast track D-075 · Owner role: PM-1 (batch report), Teams A, B, K, E, D, C, L scopes · Date: 2026-11-18 · Status: **DRAFT — fast track D-075, not yet reviewed** · Phase 1 authorised by D-073.

**ملخص بالعربية:** هذا تقرير دفعة الاكتشاف للموجة الأولى (مجال التنزيل). سجّلنا 384 مرشحًا جديدًا لم تغطه الأبحاث السابقة (80 في المستوى المبدئي 2 و304 في المستوى 3، ولا أحد في المستوى 1)، وأنشأنا سجلات اكتشاف لـ131 عنصرًا مغطى سابقًا ضمن النطاق. تحقق شرط "جولتين متتاليتين دون مرشح جديد من المستوى 1 أو 2" في الفئات السبع، لكن البحث المستقل (1X) والتحقق (Verifier) لم يُنفّذا بعد، لذلك تبقى كل الفئات "مفتوحة". لم يُعدّل أي سجل حي؛ كل الصفوف في ملفات مرحلية. لا ندّعي الشمول الكامل.

Inputs: FAST_TRACK_BRIEF.md (incl. 17:50 update); Research_Standards §1-4, §7, §9, §9a, §11, §20-23; Research_Execution_Plan batches 1A/1B; live registry headers; IMPORT_PRE_PHASE1/PROJECT_CONTROL snapshot (read-only, taken 2026-11-18 ~17:50; the folder was regenerated at 17:51 with the same IDs, only usage counts changed); /home/claude/out/baseline_master.csv (for the "absent from baseline" check only). Web sources: see each coverage report and the source_urls column.

Limits: no application was installed, run or tested; every fact is read from a listing, repository metadata or article (class D/E at best, nothing verified). GitHub star counts and "last push" dates come from the GitHub search API on 2026-11-18. Many stores (Google Play, Cafe Bazaar, Aptoide, Firefox Add-ons) refuse automated reading; F-Droid and Flathub APIs were blocked by the proxy. "Candidates found" per pass was not tallied for already-known names. Tiers are provisional (§23); the Board confirms them after T-013.

## Outputs (staging; live registries untouched)

| File | Content | Rows |
|---|---|---|
| 01_COMPETITOR_DISCOVERY/Wave1_Discovery_Records.csv | One discovery record per candidate per platform (§22 fields + tier reason, status, legal flag, prior ID) | 515 |
| PROJECT_CONTROL/APPLICATION_REGISTRY_wave1_new.csv | New AND/DSK/ADJ rows, live header | 341 |
| PROJECT_CONTROL/TECHNOLOGY_REGISTRY_wave1_new.csv | New TEC rows, live header | 43 |
| 01_COMPETITOR_DISCOVERY/Coverage_Report_Wave1_<category>.md | AND_DM, DSK_DM, ENG, MEDIA, P2P, BRX, CLOUD, REGIONAL, HISTORICAL | 9 files |

ID ranges used (continuing after the highest ID in the live registry and the app_name_map / import registries): AND-037 to AND-097, DSK-050 to DSK-220, ADJ-047 to ADJ-155, TEC-099 to TEC-141. No BRW ID was used. All prefixes existed in the map, so the AND-200/DSK-200/BRW-200/ADJ-200/TEC-300 fallback was not needed. All files were read back with Python csv: equal column counts in every row, headers identical to the live registries, no duplicate IDs, no collision with existing IDs.

## Candidates per category

| Category | New candidates | Already covered (records made) | New Tier 1 | New Tier 2 | New Tier 3 | Passes | Two-pass stopping condition | Independent search (1X) | Status |
|---|---|---|---|---|---|---|---|---|---|
| Android download managers | 20 | 20 | 0 | 5 | 15 | 5 (P1:+8/2, P2:+3/2, P3:+3/1, P4:+6/0, P6:+0/0) | met | not run | DISCOVERY OPEN |
| Desktop download managers (Windows, macOS, Linux) | 70 | 27 | 0 | 11 | 59 | 7 (P1:+7/1, P2:+10/5, P3:+43/4, P4:+8/1, P5:+2/0, P6:+0/0, P7:+0/0) | met | not run | DISCOVERY OPEN |
| Download engines and libraries | 43 | 27 | 0 | 12 | 31 | 5 (P2:+26/9, P5:+2/2, P6:+12/1, P7:+2/0, P8:+1/0) | met | not run | DISCOVERY OPEN |
| Media and stream downloaders | 86 | 17 | 0 | 16 | 70 | 7 (P1:+11/1, P2:+42/12, P3:+6/0, P4:+13/0, P5:+3/3, P6:+11/0, P7:+0/0) | met | not run | DISCOVERY OPEN |
| Torrent and P2P clients | 61 | 28 | 0 | 16 | 45 | 7 (P1:+26/10, P2:+9/3, P3:+2/0, P4:+9/1, P5:+5/2, P6:+10/0, P7:+0/0) | met | not run | DISCOVERY OPEN |
| Browser download managers and extensions | 33 | 2 | 0 | 4 | 29 | 6 (P2:+7/1, P3:+1/0, P4:+2/1, P5:+16/2, P6:+0/0, P7:+7/0) | met | not run | DISCOVERY OPEN |
| Cloud, remote and offline download services | 71 | 10 | 0 | 16 | 55 | 7 (P1:+2/1, P2:+19/2, P3:+1/0, P4:+8/4, P5:+35/9, P6:+5/0, P7:+1/0) | met | not run | DISCOVERY OPEN |
| **Total** | **384** | **131** | 0 | 80 | 304 | | | | |

Pass notation: P<pass>:+<new rows>/<new Tier 1 or 2>. Pass methods are listed in each coverage report; each pass used a different kind of source (catalogues, code hosting, alternative-listing sites, regional searches, specialist lists, package repositories, dependency tracing, container catalogues, encyclopaedia). Cross-cutting views: 70 new regional rows (Chinese 42, Russian 8, Persian 6, Japanese 4, Polish 3, Arabic 2, Vietnamese 2, Indonesian 1, Czech 1, Brazilian 1) and 31 historical/abandoned rows; see the REGIONAL and HISTORICAL coverage reports.

Already-covered records: 131 in-scope items from the pre-Phase-1 import and live seeds (16 live seeds = provisional Tier 1 as named in the directives; the other 115 are "TBD", not re-assessed here). Out of Wave 1 scope and given no record: browsers BRW-001 to BRW-015 (batch 1C), and ADJ rows for file transfer, archiving, e-books, podcasts, installers, cloud storage and open-data services.

New-platform rows of products already covered on another platform: 5 (Ghost Downloader 3 desktop, FluxDown desktop, Xunlei Android, FrostWire Android, Tixati Android).

## Tier counts (new candidates)

| Provisional tier | Count |
|---|---|
| 1 | 0 |
| 2 | 80 |
| 3 | 304 |

No new candidate received Tier 1: no source read in this batch shows category leadership or a capability that no other candidate has. Rows with possibly unique capabilities (list below) are Tier 2 or 3 pending Verifier and Board review. Inclusion threshold used for repository-only candidates: listed by an independent catalogue (IzzyOnDroid, F-Droid, alternativeto, Wikipedia, Chocolatey, a review list) or at least about 500 GitHub stars, or regional relevance; smaller repositories (dozens of 2026 repositories under 500 stars, several of them look like spam or lure repositories, e.g. two identical "media-savant" repositories) were not registered. This threshold is my call and needs Board confirmation.

## Top 15 new candidates likely to add features absent from the baseline

Checked by keyword against baseline_master.csv (2,711 rows); "absent" means no row found by keyword, not proof of absence (§1 rule 4).

| # | ID | Candidate | Tier | Feature that looks absent or technically different |
|---|---|---|---|---|
| 1 | DSK-126 | VidBee | 2 | Local transcription with speaker labels after download; baseline has no transcription row |
| 2 | ADJ-128 | rdt-client | 2 | Exposes debrid services behind a qBittorrent-style API so *arr automation can drive them; baseline has no *arr/PVR row |
| 3 | DSK-164 | Tribler | 2 | Onion-routed anonymous BitTorrent with P2P content discovery; baseline Tor support (A-0202) is SOCKS routing, a different mechanism |
| 4 | DSK-173 | RetroShare | 2 | Friend-to-friend encrypted sharing network; baseline has no F2F row |
| 5 | ADJ-078 | PeerBanHelper | 2 | Automatic rule/behaviour-based blocking of leeching peers; baseline A-0336 is manual and IP-range banning |
| 6 | ADJ-110 | MultCloud | 2 | Server-side remote upload into 30+ cloud drives; baseline R-0059 relays cloud-to-cloud through the device |
| 7 | DSK-209 | LinkSwift (网盘直链下载助手) | 2 | Direct-link extraction for Chinese cloud drives (Baidu, Aliyun, Tianyi, Xunlei); baseline has no netdisk row (legal/terms flag) |
| 8 | ADJ-077 | TorrServer | 2 | Torrent-to-HTTP stream server with DLNA for TVs and external players; baseline has sequential download and DLNA browsing, not a stream server |
| 9 | DSK-145 | Bili23-Downloader | 3 | Danmaku (bullet comment) metadata capture with video; baseline has no danmaku row |
| 10 | ADJ-127 | KnightLoader (server) | 2 | One self-hosted manager for hosters, debrid, torrents and Usenet with an Android remote client |
| 11 | ADJ-066 | Pinchflat | 2 | Subscription-driven archiving of channels into a media-server library; baseline has channel download (B-0319), scheduled library sync to verify |
| 12 | DSK-089 | Transloader | 2 | Start downloads on a Mac from an iPhone/iPad; baseline remote intake is chat-bot/IRC only (B-0168) |
| 13 | ADJ-106 | Webtor.io | 2 | Server-side torrent streaming in the browser, self-hostable; baseline WebTorrent row (A-0303) is client-side WebRTC |
| 14 | DSK-113 | Chamongo | 3 | Decodes legacy Chinese link schemes incl. qqdl:// (QQ Xuanfeng); baseline has thunder:// and FlashGet but no qqdl row |
| 15 | ADJ-085 | Sonarr | 3 | PVR automation that drives torrent/Usenet clients from release calendars; baseline has no PVR row (Tier 3, adjacent) |

## Proposed changes to other phases (not edited)

- Phases 8-10 were written on the pre-Phase-1 baseline. If the Board accepts the rows above, FR and Feature_Prioritization should be checked for: transcription after download, *arr/PVR-compatible API, F2F sharing, onion-routed torrenting, automatic peer banning, server-side remote upload, netdisk direct links, torrent stream server, danmaku capture. I list these; I did not edit 08-13 files.
- Seed IDs in the live registry (AND-001..007, DSK-001..009) have no category-specific Tier 1 confirmation beyond being named in the directives; nothing found here changes that.

## Open questions

1. Browser extensions are registered with the DSK prefix, following the DSK-019/DSK-020 precedent. Should BRW be reserved for browsers only (current practice) or used for extensions too? (Batch 1C owner)
2. Inclusion threshold for repository-only candidates (catalogued, or about 500+ stars) needs Board confirmation; the unregistered long tail is mentioned only by count.
3. Source IDs: discovery rows cite URLs directly. SRC- IDs must be assigned when PM-1 merges into SOURCE_REGISTRY.csv (not done: live registries are not edited in this batch).
4. Several very fast-growing 2026 repositories (Mister Download Manager 12.8k stars, omniget 14.5k) should be checked by the Verifier for authenticity before audit.
5. Legal/terms flags on 18 rows (DRM-dependent tools such as StreamFab and Tidal downloaders are "restricted or infeasible"; netdisk direct-link tools, indexer proxies, Zona, Popcorn Time need Team P review).
6. Should debrid, seedbox and Chinese offline-download services be audited as products (Team L) or only as a service class for the compatibility matrix (UA-1/UA-8)?
7. Identity of F-Droid "SuperX Video Downloader" (com.myAllVideoBrowser) with GitHub alexch33/super-video-downloader is inferred, not verified.
8. qBittorrent Enhanced Edition: GitHub search refused the expected repository path (HTTP 422); Chocolatey lists the package. Repository status UNKNOWN.

## Unmet requirements (reported, not hidden)

- §9a condition 2 (independent search 1X) and the Verifier re-check (§23) were not run: every category is DISCOVERY OPEN.
- §9 post-batch steps 2-10 (registry merge, ZIP backup, SESSION_HANDOFF) are outside this agent's brief; live registries were not edited.
- §13 licence facts for the 43 new technologies are NOT INVESTIGATED beyond repository licence metadata.
- Regional coverage (Indian, Indonesian, Arabic) is thin because regional stores were unreadable.

## WHAT HAVE WE MISSED?

- **Applications:** Google Play and regional Android store category lists (unreadable); Microsoft Store, Mac App Store, winget, Homebrew; Korean webhard clients; historic managers NetAnts, Orbit Downloader, Mass Downloader.
- **Technologies:** Metalink/zsync libraries; HTTP/3 clients for Android (Cronet is registered); the extension and plug-in engines of Gopeed (goja, wazero) need a closer look; more dependency tracing (only 4 projects read).
- **Protocols and formats:** eD2K is carried by three engines (jed2k, goed2k, aMule); legacy Chinese link schemes (thunder://, flashget://, qqdl://) form a small protocol class for UA-3.
- **Use cases and integrations:** *arr/PVR automation, Stremio/Kodi debrid add-ons, Telegram bots as remote download front-ends, MCP agent control (Gopeed, omniget), NAS download stations with keyword search.
- **Product domains:** debrid "media library" tools (Debrid Media Manager, zurg, Riven) sit between downloading and media servers; they were registered only lightly.
- **Unanswered:** current versions, pricing and install counts for most closed-source rows.
