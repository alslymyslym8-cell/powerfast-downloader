# Baseline B — consolidated feature baseline (categories B1–B7)

Consolidation of `team1`…`team8` reports and Board reviews A, B, C. No web research, no code. File: `/home/claude/research/baseline_B.csv` (734 rows, UTF-8, RFC 4180, verified with Python `csv`).

Reading notes:

- **Tier**: T0 = present in ADM Android; T1 = present in another Android app; T2 = desktop managers only; T3 = only in specialised tools or libraries (yt-dlp, HTTrack, gallery-dl, Media3 and similar).
- **Status** follows the Boards: rows resting only on Softpedia, Wikipedia or AlternativeTo are "likely" (11 rows downgraded automatically); "names-only" Board findings are "likely".
- Board corrections applied: ADM FTP, USB and RTL rows, IDM "Download Logic Optimizer", Team 4 clone rows, Loader Droid "Music Library", UC cloud storage, InsTube and Unchained are not carried. IDM batch-from-clipboard and the Chrome download-later prompt are downgraded. Board "missing features" (ADM and 1DM intent contracts, AB DM shutdown and completion dialog, Ghost Downloader 3 live recording, YTDLnis observe sources and multi-cut, FanFicFare, SponsorBlock hash-prefix lookup, IDM protected-content panel, JDownloader reconnect plugins, account rules and container formats, pyLoad addons, Xunlei tiers, debrid endpoints) are included.
- Overlap with other parts is flagged in `notes` (queue model, engine limiter, remote control, tiles).

## 1. Counts per category, by tier, status and Android feasibility

