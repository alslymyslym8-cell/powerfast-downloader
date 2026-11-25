# Team R4 coverage audit — Phase 4: universal sources and plug-ins

Scope: the 173 rows of `r1a/R4_scope_all.csv` (project-docs) plus the D-105 directive parts placed in R4
(plug-in architecture, declarative extractors, cloud adapters, stream recording workflows, authorized DRM test laboratory).
Per-row evidence: `R4_COVERAGE.csv` (`status_before` = audit of `main` at 0dde90b, `status_now` = this branch).

## Baseline (main at 0dde90b)

| Status | Rows |
|---|---|
| DONE | 1 |
| PARTIAL | 12 |
| NOT DONE | 160 |

Method: every row was checked against the code of all modules on main (`core`, `model`, `downloads`, `discovery`,
`browser`, `streams-core`, `streams`, `torrent`, `app`) by keyword search and by reading the matching files.
Main has no plug-in, extractor, cloud, OAuth, research-source, upload or DRM-laboratory code; the PARTIAL rows are
detection-only links in `:discovery` and HLS/DASH selection in `:streams-core`.

## Now (branch team-r4)

| Status | Before | Now |
|---|---|---|
| DONE | 1 | 1 |
| PARTIAL | 12 | 126 |
| NOT DONE | 160 | 46 |
| Held for legal review (outside the 173) | 12 | 12 — not built |

By priority now: P0 1 PARTIAL (C-0463 Android TV); P1 1 DONE, 46 PARTIAL, 15 NOT DONE; P2 79 PARTIAL, 31 NOT DONE.

**Why PARTIAL and not DONE.** Everything built here is module logic with JVM tests. None of it is reachable from the
UI yet, nothing ran on an emulator or device, and D-107 forbids calling that more than «Partially Supported».
A row moves to DONE when the lead wires it and a device test passes.

**CI.** Last green run: 45537893809 (commit ebc1564: `:plugins` 48 tests, `:extractors` 44 tests, merged with main).
Commits after it (`:cloud`, `:sources`, `:recording`, `:drmlab`, app entries) were **not run in CI — billing block on
GitHub Actions**. They were compiled and tested locally with the Kotlin 2.0.21 compiler that ships inside Gradle
(JUnit API shim): cloud 17, sources 19, recording 7, drmlab 9 tests passing; `R4Graph.kt` compiled against the modules.
The Android parts (manifest alias, banner drawable, strings, `app/build.gradle.kts`) could not be compiled locally.

## What was built

| Module | Content | Tests |
|---|---|---|
| `:plugins` | Versioned manifest (API 1), declared capabilities, URL-scoped host permissions shown before consent; signed data-only packages (ECDSA P-256; any code entry — dex, jar, so, js, apk, class — is refused); registry with consent, silent updates only when nothing is widened, pin/rollback, block list, matching order, allow/deny, broken state, defect reports, per-plug-in settings; lifecycle hooks; declarative event rules; signed webhooks with SSRF guard; sandbox policy and broker; signed catalogue; bridge to `:discovery` `AdapterRegistry` (trust THIRD_PARTY); `HttpFetcher` door and safe XML reader for all R4 modules | 48 |
| `:extractors` | Extractor framework + generic fallback (JSON-LD, OpenGraph, HTML5 media, oEmbed, RSS/Atom/podcast/Media RSS), M3U channel lists, declarative site extractors (URL templates + JSON paths only), format recognition/sort/selection/presets/filters, list filters, archive, subscriptions, SRT/VTT, info JSON, shortcuts, chapters, privacy-preserving segment lookup | 44 |
| `:cloud` | OAuth 2.0 authorization code + PKCE (client IDs from configuration, secrets rejected), Google Drive / Dropbox / OneDrive adapters behind `CloudAdapter`, tus 1.0.0, Google resumable upload, SigV4 + S3 multipart, relay, sync safety, encrypted backup | 17 |
| `:sources` | arXiv, Zenodo, OAI-PMH, DOI, Unpaywall, Hugging Face, Kaggle, GitHub Releases, PyPI, Internet Archive, OPDS 1.2, CKAN, Discourse, Moodle; thunder, ed2k, IPFS/IPNS, Gopher, Gemini text, NZB, yEnc/uuencode | 19 |
| `:recording` | Live stream detection as RECORD workflows; Icecast/SHOUTcast recorder; RTSP DESCRIBE/SDP analysis; RTMP detection; RTMPE/SRTP refused | 7 |
| `:drmlab` | Authorized test laboratory, never in the app: PSSH/KID/tenc/schm inspector, self-generated Clear Key content, licence-server simulator for the lab's own keys (renewal, expiry), lab player that refuses commercial DRM, isolation test | 9 |
| `:app` | Android TV leanback features + `TvLauncher` alias with banner; `R4Graph` seam; `strings_r4.xml` (ar/en); dependencies on the five product modules | — |

No new third-party dependency (Kotlin stdlib and JDK/Android platform classes only).

### Plug-in isolation (directive §12.3)

1. A third-party plug-in is **data**: manifest, extractor spec, rules, catalogue. The host interprets it. There is no
   class loader, no script engine, no `eval`; a package with any executable entry is refused on read.
2. The declarative grammars cannot express a computation: URL templates, JSON paths, glob conditions, fixed actions.
   A rule cannot run a program; a hook can rename but not relocate a file.
3. A plug-in reaches the network only for hosts the user granted, never with cookies or credentials, never to local
   addresses, without redirects, rate limited (`sandbox/Broker`).
4. Code plug-ins (`kind: isolated-code`) are **refused** until the app ships an `android:isolatedProcess="true"`
   service speaking the broker's framed protocol. They are never loaded in the app process.

### Boundaries kept (Circumvention_Exclusions.md)

No DRM handling beyond detection and refusal; no signature/cipher solving; sign-in walls (401/403/451), "not free"
markers, Drive quota and abuse flags, OPDS buy/borrow/protected acquisitions, RTMPE and SRTP are reported and never
worked around. The DRM laboratory accepts only key IDs it generated itself and refuses any content that names a
commercial DRM system.

## Remaining (46 NOT DONE)

- Needs another engine/team: muxing, cutting, burn-in, audio re-encoding, embedding (B-0307, B-0351, B-0352, B-0371, B-0374, B-0403, B-0419).
- Needs a native or external component: Tor (A-0202), MEGA (A-0417, A-0418), Telegram (A-0421), NNTP client (A-0193, A-0197).
- Needs a project-run service: A-0501, S-0011.
- Hoster/account features with no official API built: A-0419, A-0420, A-0442, A-0443, A-0444, A-0447, A-0448, B-0697, B-0702.
- Excluded by design here: JavaScript extensions (B-0668) and Click'n'Load 2 (A-0450) need a script engine.
- Not built: B-0055, B-0280, B-0282, B-0286, B-0289, B-0310, B-0332, B-0335, B-0354, B-0424, B-0470, B-0472, B-0488, B-0489, B-0490, B-0491, B-0672, X-0002, X-0004, S-0042.

## Wiring for the lead

1. `PowerFastApp.onCreate`: `R4Graph.install(http, tokens, oauthConfig)` — `http` is an `HttpFetcher` over the app's
   OkHttp client (same proxy fail-closed and TLS rules as downloads; do not follow redirects for broker requests),
   `tokens` a `TokenStore` over Keystore-encrypted storage, `oauthConfig` the keys `oauth.<provider>.clientId`
   (`google-drive`, `dropbox`, `onedrive`) from build configuration. The sponsor must register the OAuth clients.
2. OAuth redirect: an activity for `com.powerfast.downloader:/oauth2redirect` that calls `OAuthClient.complete`.
3. Add-download flow: `R4Graph.recogniseCloudLink`, `assessLive`, `analysePage`; hand `MANIFEST_HLS/DASH` formats to `:streams`.
4. Download engine: call `HookDispatcher` at the four hook points, feed events to `RuleEngine`, honour `retryCount`.
5. Screens (strings exist in `strings_r4.xml`): plug-ins list + consent sheet, cloud browser, record sheet.
6. TV: check D-pad focus on the Compose screens on an Android TV emulator before claiming more than PARTIAL.
7. `:model`: add `TransferMode` as an additive field when the contract owner agrees (R-0057).
8. Sandbox service for code plug-ins (`isolatedProcess`) — only if the sponsor wants code plug-ins at all.
9. `:drmlab` must stay out of every Android module; CI runs its tests with the other R4 modules.

## Rows held for legal review — not built (12)

These rows belong to the R4 feature groups but are "not scheduled until legal review"
(Functional_Requirements FR-071, FR-365, FR-188; `07_FEASIBILITY/Circumvention_Exclusions.md` class (c)).
They are not in the 173-row scope and nothing was built for them.

| Row | FR |
|---|---|
| A-0449, A-0429, A-0430, A-0432, A-0433, A-0435, A-0437, A-0438, S-0096, S-0098 | FR-071 |
| B-0277 (YouTube downloading) | FR-365 |
| B-0710 | FR-188 |
