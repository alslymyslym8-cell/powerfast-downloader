# Application Dossier — aria2 (download engine and command-line utility)

| Header | Value |
|---|---|
| Phase | 2 — Individual application audit (fast track D-075, download module only); short form, every section present |
| Owner role | Team B, Desktop download managers and engines (Team Registry lists aria2 under Team B; Deliverables Map row 3); verifier Team K |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075. Independent review IR-03 (`PROJECT_CONTROL/BATCH_REPORTS/Phase_2_Dossier_Review.md`): ACCEPTED WITH CONDITIONS (short form). Corrected 2026-11-18 in the Phase 2 correction round (see Correction log); the corrections await a re-check by a reviewer other than their author (§15) |
| Inputs used | `team3_desktop.md` §1.1, §2, §3, §4; `team5_protocols.md` rows 100–117, 161, 186, 203 and §7; `board_B_review.md` (rows 1–4, 26, 27; licence table; conflicts 1, 2, 4); `baseline_master.csv` (159 rows naming aria2); aria2 manual and GitHub releases page fetched 2026-11-18 (S4, S5) |
| Limits | aria2 was not built or run. Options and defaults are read from the manual; nothing is measured. `Tier1_Evidence_Verification.csv` holds no aria2 rows (it covers ADM, 1DM, IDM, FDM Android, FDM desktop and JDownloader only). SRC / EV IDs not assigned; local labels S1–S7 |

**ملخص عربي.** ملف تدقيق مختصر لـ aria2، أداة تحميل سطر أوامر متعددة البروتوكولات (HTTP(S) وFTP وSFTP وBitTorrent وMetalink) مع واجهة تحكم عن بُعد JSON-RPC/XML-RPC عبر HTTP وWebSocket. الإصدار الموثّق في الدليل الرسمي 1.37.0، وهو آخر إصدار على GitHub. الترخيص GPL-2.0 أو أحدث مع استثناء OpenSSL، لذلك لا يمكن ربطه داخل تطبيق مغلق المصدر؛ قرارنا (ADR-002) محرّكنا الخاص فوق OkHttp، وaria2 فقط كإضافة منفصلة اختيارية، وواجهة RPC متوافقة مع aria2 (ADR-013). وجدنا خطأً في وثيقة ADR-003: تقول إن الافتراضي في aria2 هو 16 اتصالاً لكل خادم وأدنى حجم تقسيم 1 ميغابايت، بينما الدليل الرسمي يقول: الافتراضي اتصال واحد لكل خادم (والحد الأعلى المبرمج 16)، وأدنى حجم تقسيم 20M (المسموح من 1M إلى 1024M). نقترح تصحيح ADR-003.

Application ID: DSK-008 · Team: B · Lead Analyst: B-T1 (overnight fast-track agent) · Verifier: VR-D1 (not an author; D-092(2)) · Batch: 2B (fast track) · Research date: 2026-11-18 · Dossier status: DRAFT

**Verifier: VR-D1 (not an author), 2026-11-19 — VERIFIED WITH CONDITIONS. 15 claims checked, 0 failed, 1 partial (14 confirmed). Read verbatim from a new read-only clone, never built or run: `/home/claude/clones/vrd1_aria2/repo` (github.com/aria2/aria2, HEAD 9e72735, 2026-06-25; tag release-1.37.0 = 02f2d0d, 2023-11-15). Files read: `doc/manual-src/en/aria2c.rst`, `README.rst`, `src/OptionHandlerFactory.cc` and `src/main.cc`; also `Feature_Traceability_import.csv`. Labels: D-079 conforms and the short form is confirmed. D-090: S4 (manual, read by fetch, first 100,000 characters) and S5 (releases page) are cited as class A. The facts checked here are now confirmed verbatim in the clone, which is the manual source, so the A cells can cite the clone instead (condition V-01). D-091(2): §8 and §23 should record `--peer-id-prefix` client-identity spoofing (A-0342) as class (a), excluded, rather than "low value" (V-02). Partial: one quotation is not verbatim (V-03).**

## Evidence-class rule

Board ruling D-079 applies. Official manual, README and release page → A (D-079(4)), but a feature row is recorded as A only once its per-row link to a manual section exists; until then the row keeps the import's provisional class (review F-11). Published aria2 source code, including the file headers (licence) read by Board B → C (D-079(1): C is for readable source code of open-source projects such as aria2). GitHub issue reactions (user demand) → D. Packaging observations (Termux, youtubedl-android shipping 1.37.0) → D. Rows with status "likely" → E (import, provisional).

**Board ruling D-090 applied to the text labels (PM-1, 2026-11-19, for IR-08 (`PROJECT_CONTROL/BATCH_REPORTS/Final_Independent_Review_3.md` §1 item 7) and gate-record condition V-01):** S4 (manual, read by fetch, first 100,000 characters), S5 (releases page) and S1 (team3's summary of the manual source) are not verbatim reads, so every former class A cell in this dossier now reads "D Low" (class D, confidence Low). Verification results (CONFIRMED / NOT FOUND / NOT CHECKED, claims checked by the Verifier) are not changed. The facts VR-D1 confirmed verbatim in clone 9e72735 (review record) may be raised back to class A by citing the clone (task T-D8-05); that is not done here.

## Sources

| Label | Source | Version | Access date |
|---|---|---|---|
| S1 | `/home/claude/research/team3_desktop.md` §1.1 (source A-MAN: manual source `aria2c.rst`; A-ISS: issue list sorted by reactions), §2, §3, §4 | 1.37.0 manual | 2026-11-18 |
| S2 | `/home/claude/research/team5_protocols.md` (S33 https://github.com/aria2/aria2 ; S34 manual) | — | 2026-11-18 |
| S3 | `/home/claude/research/board_B_review.md` | — | 2026-11-18 |
| S4 | https://aria2.github.io/manual/en/html/aria2c.html (first 100,000 of 176,609 characters read) | "aria2 1.37.0 documentation" | 2026-11-18 |
| S5 | https://github.com/aria2/aria2/releases | 1.37.0 latest (15 Nov; year not shown on the page) | 2026-11-18 |
| S6 | `/home/claude/out/baseline_master.csv` (file time 18:27, 2,738 rows; 159 rows naming aria2, recounted after the rebuild) | — | 2026-11-18 |
| S7 | `09_SYSTEM_ARCHITECTURE/ADR/ADR-002`, `ADR-003`, `ADR-012`, `ADR-013`, `API_Specifications.md` §5 | Our drafts, for §24 only | 2026-11-18 |

Proposed SRC IDs (from `IMPORT_PRE_PHASE1/PROJECT_CONTROL/SOURCE_REGISTRY_import.csv`; review F-13): S1 SRC-00049; S2 SRC-00051 (repository SRC-00314); S3 SRC-00027; S4 SRC-00119; S5 not registered; S6 SRC-00066; S7 project files.

## Audit depth checklist

| # | Area | Status | Class | Source IDs |
|---|---|---|---|---|
| 1 | Main interface and visible features | INSPECTED: CLI and console read-out options (no GUI in aria2 itself) | D Low | S1 §1.1 |
| 2 | Every settings screen and submenu | INSPECTED: all 197 option directives named (grouped) by team3; Board B counted 197 | D Low | S1; S3 row 1 |
| 3 | Advanced and expert settings | INSPECTED | D Low | S1 "Advanced options" |
| 4 | Hidden, contextual, long-press actions | NOT INVESTIGATED — not applicable: a CLI has no contextual or long-press actions; nothing was inspected (review F-10) | — | S4 |
| 5 | Task details and context menus | INSPECTED via RPC `tellStatus`, `getFiles`, `getPeers`, `getServers` | D Low | S1 RPC |
| 6 | Queue management and scheduling | INSPECTED: `-j`, `changePosition`, `--optimize-concurrent-downloads`; no time-based scheduler (only `--stop`) | D Low | S1 |
| 7 | Browser integrations and extensions | PARTIAL: none in aria2; third-party front-ends and extensions use RPC (AriaNg, Motrix) — not audited here | D Low, D | S1 §1.2–1.4 |
| 8 | Protocols and file formats | INSPECTED: HTTP(S), FTP, SFTP, BitTorrent, Metalink v3 / v4, Metalink/HTTP; "The supported protocols are HTTP(S), FTP, SFTP, BitTorrent, and Metalink." | D Low | S4; S1 |
| 9 | Import and export | INSPECTED: input file, session save, cookies load / save (Firefox 3, Chromium, Netscape) | D Low | S1 |
| 10 | Notifications and background behavior | INSPECTED: daemon mode; six WebSocket notifications; event hooks | D Low | S1 |
| 11 | Error handling and recovery | INSPECTED: retries, 503 retry, resume options, exit codes 0–32 | D Low | S1 |
| 12 | Advanced configuration | INSPECTED: `aria2.conf`, disk cache, mmap, file allocation, sockets | D Low | S1 |
| 13 | Accessibility and customization | PARTIAL: console colour, human-readable output; no GUI | D Low | S1 |
| 14 | Developer APIs and integrations | INSPECTED: JSON-RPC / XML-RPC / WebSocket, 36 methods, token auth, TLS | D Low | S1; S4 |
| 15 | Release-note-only features | PARTIAL: 1.37.0 notes summarised (S5); earlier release notes not read | D Low | S5 |
| 16 | Documentation, source code or testing discoveries | PARTIAL: licence header read by Board B; Android build recipe noted in README | C, D Low | S3 rows 26–27 |
| 17 | Release history | PARTIAL: last five releases 1.33.1 → 1.37.0 seen on the releases page without years | D Low | S5 |
| 18 | Developer documentation | INSPECTED: manual and RPC section | D Low | S4 |

## Screen and setting inventory

aria2 has no graphical screens. The rows below are its user-facing "surfaces".

| Surface | How to reach it | Items found | Status | Class | Source IDs |
|---|---|---|---|---|---|
| Command line, basic options | `aria2c [options]` | `--dir`, `--input-file`, `--log`, `-j`, `--check-integrity`, `--continue`, `--help` by tag | INSPECTED | D Low | S1 |
| HTTP / FTP / SFTP options | CLI or conf | Proxies (no SOCKS), checksum, timeouts, dry run, lowest speed, `-x` (default 1, ceiling 16), `-s` (default 5), `-k` (default 20M, 1M–1024M), piece length, piece and URI selectors, server stats, netrc | INSPECTED | D Low | S1; S4 |
| HTTP-specific options | CLI or conf | CA / client certs, min TLS (default 1.2), auth, gzip, headers, referer, UA, cookies, keep-alive, pipelining, HEAD, conditional GET | INSPECTED | D Low | S1 |
| FTP / SFTP options | CLI or conf | User / pass, passive, type, reuse, SSH host-key digest pin | INSPECTED | D Low | S1 |
| BitTorrent options | CLI or conf | File select, piece priority, metadata, trackers, peers, crypto, LPD, DHT, PEX, ports, seed ratio / time, upload limits, peer ID | INSPECTED | D Low | S1 |
| Metalink options | CLI or conf | Language / OS / version / location filters, preferred protocol, base URI, chunk checksums, mixed HTTP + BT | INSPECTED | D Low | S1 |
| RPC server | `--enable-rpc` | Port 6800, loopback unless `--rpc-listen-all`, secret token, TLS, CORS, 2M request cap, 36 methods, 6 notifications | INSPECTED | D Low | S1; S4 |
| Advanced options | CLI or conf | Overwrite, auto-rename, resume policy, control file, session, allocation, disk cache, mmap, limits, parameterised URIs, interfaces, `--multiple-interface`, async DNS, hooks, GID, stop | INSPECTED | D Low | S1; S4 |
| Config file | `aria2.conf` / `--conf-path` | Same option names | INSPECTED | D Low | S1 |
| Console read-out | Running process | Summary interval, colour, quiet, log levels, result format | INSPECTED | D Low | S1 |
| Control file | `.aria2` beside the download | Saved every 60 s by default | INSPECTED | D Low | S1 |

## Sections

1. **Identity and developer.** aria2 / `aria2c`, open-source project at github.com/aria2/aria2 (S2 S33). Category assigned as "Download engine" (registry note, PM-1, unverified) — this dossier confirms it is a command-line download utility usable as an engine (S1).
2. **Platforms.** Linux, Windows, macOS, BSD; an Android build is documented in the README (NDK r21e) (S1; S3 row 26). Front-ends: AriaNg, Motrix, Persepolis (until v5), uGet plugin, Varia, Aria2App on Android (S1; S3 row 45).
3. **Version and research date.** 1.37.0, the manual's documented version and the latest release on GitHub (S4, S5). Release year not shown on the page; packagers (Termux, youtubedl-android 0.17.1+) ship 1.37.0 (S3 conflict 2). Research date 2026-11-18.
4. **Official documentation.** Manual (S4), README with Android build recipe and a stated monthly release policy (S3 row 26), releases page (S5), issue tracker (S1 A-ISS).
5. **Complete feature inventory.** 159 master rows name aria2: T1 119, T0 29, T2 10, T3 1; status confirmed 155, likely 4; Android feasibility high 135, medium 15, low 8, blocked 1 (S6, counted 2026-11-18). 81 of them (18:27 master) name aria2 alone or aria2 plus one other product, which is not always a front-end (IR-03 counted 80 on the earlier master, and 59 if the other product must be a front-end); examples: A-0008 piece length, A-0009 segment selection algorithm, A-0097 piece-level repair, A-0103 mixed HTTP / FTP + BitTorrent for one file, A-0104 mirror selection strategy, A-0105 per-server performance profile, A-0179–A-0184 Metalink family, A-0480–A-0482 RPC, B-0114 parameterised URIs, B-0125 input file with mirrors. Recorded class (review F-11, D-079(4)): the import's provisional class — D 155, E 4 (`Feature_Traceability_import.csv`, rows whose app_id contains DSK-008) — because no per-row link to a manual section has been recorded. The 155 confirmed rows are A-candidates (manual); they become A when each row carries its manual section. EV IDs not assigned. The option-level catalogue is S1 §1.1 (197 options grouped in about 120 rows).
6. **Advanced features.** Multi-source download mixing HTTP / FTP mirrors with a BitTorrent swarm; adaptive and feedback mirror selection with saved server statistics; piece-level integrity repair; Metalink with variant filters; link aggregation over several interfaces (`--multiple-interface`: "Requests will be split among the interfaces to achieve link aggregation", S4); auto-tuned concurrency (S1).
7. **Small features and settings.** `--min-split-size` stops tiny files being segmented; `--stream-piece-selector=inorder` for preview; `--bt-detach-seed-only`; `--conditional-get`; `--content-disposition-default-utf8`; `--max-file-not-found`; `--gid` caller-chosen ID (S1).
8. **Hidden or less obvious capabilities.** JSON-RPC over HTTP GET / JSONP; `system.multicall`; `--deferred-input` for huge lists; `--dscp` QoS marking; peer-ID spoofing (S1).
9. **Download engine technologies.** C++ engine writing directly to the final file with a control file; async DNS (c-ares); TLS via OpenSSL or GnuTLS (CI builds both, S5); SFTP via libssh2 (team5 row 117); no HTTP/2, no HLS (S4: "Neither is mentioned").
10. **Protocols and file types.** HTTP(S), FTP, SFTP, BitTorrent v1, magnet, Metalink v3 / v4 (.metalink, .meta4), Metalink/HTTP (RFC 6249). Not supported: SOCKS proxy, HTTP/2, HLS, ed2k, MEGA, RSS, BitTorrent v2 (not mentioned in the manual) (S1; S2 row 14; S4).
11. **Browser integrations.** None in aria2; browser capture is done by front-ends and extensions through RPC with `--rpc-allow-origin-all` for CORS (S1).
12. **Automation capabilities.** Event hooks run external commands on start / pause / stop / complete / error / BT complete; RPC with WebSocket notifications; session save and reload; `--stop` and `--stop-with-process` (S1).
13. **Interface and customization.** Console only; colour, verbosity, summary interval, result format (S1). GUIs are separate products.
14. **Performance characteristics.** No measurements. Defaults bounding throughput: 1 connection per server, 5 splits, min split 20M, 5 concurrent downloads, 16 MiB disk cache (S1; S3 row 2; S4). The 16-per-server ceiling is compiled in and is a top user complaint (33 reactions) (S1, D). Research_Standards §9c: no claim that more connections are faster is made here.
15. **Security and privacy (six considerations).** Credential storage: credentials on the command line, in `aria2.conf` or `.netrc` (must be mode 600) — plain-text files (S1, D Low). Safe connections: `--check-certificate` default true; minimum TLS 1.2 by default; client certificates supported (S4, D Low). Authentication: HTTP Basic (send after challenge optional), FTP user / pass, netrc, cookies import (S1). Data protection: RPC listens on loopback only unless `--rpc-listen-all`; secret token; optional TLS (S4). File integrity: whole-file `--checksum`, piece hashes, Metalink chunk checksums, hash-check-only mode (S1). Archive extraction: none. SFTP host-key validation happens only if `--ssh-host-key-md` is given — "without it no host-key validation is done" (S1, D Low). No security testing done.
16. **Offline capabilities.** Hash-check-only mode and session handling work offline; downloads need network (S1).
17. **Limitations.** No SOCKS; 16 connections per server cap; no HLS, HTTP/2, ed2k, MEGA, RSS, stdout output, rename during download, delete files via RPC (open issues) (S1 A-ISS, D); slow release cadence (S1; S3 conflict 2).
18. **Missing features.** No GUI, no scheduler by time of day, no browser, no media muxing, no archive extraction, no hoster plugins (S1 §2 matrix).
19. **Pricing and licensing.** Free. Licence GPL-2.0-or-later with OpenSSL exception (Board B, from `src/main.cc` header and COPYING; corrects team3's "GPL-2.0 with OpenSSL exception" and team5's "GPL-2.0") (S3 licence table, C). Consequence recorded by Board B: not linkable into a closed APK; separate-process use needs counsel.
20. **Strengths and weaknesses.** Strengths: widest protocol mix in one small engine; Metalink and multi-source unique in the set; de-facto standard RPC with many front-ends; precise, documented options. Weaknesses: GPL for a closed product; no SOCKS; no HLS or HTTP/2; slow releases; POSIX-path engine awkward with Android SAF (S2 row 201).
21. **Features worth adopting.** aria2-compatible RPC subset (already ADR-013); min-split-size rule; in-order piece selector for preview; feedback / adaptive mirror selection with server statistics (spike X6 measured adaptive 6.29 s vs round-robin 6.89 s vs first-only 12.82 s, `SPIKES/SUMMARY.md`); piece-level repair; Metalink import; parameterised URIs; distinct error codes; `--conditional-get`; `--max-file-not-found`.
22. **Features worth improving.** Proxy: add SOCKS (most requested, 108 reactions); connection ceiling: make per-host caps rule-based rather than a fixed 16; SFTP host-key validation on by default.
23. **Features not worth implementing.** Console read-out formatting (X-0005, X-0006); event-poll method and open-file limit (A-0084); `--peer-id-prefix` client spoofing (A-0342) — recorded, low value; external-command hooks as-is (no exec on Android; use intents or webhooks instead, team3 §4).
24. **Technical feasibility on Android.** Builds for Android exist (README recipe; Aria2App wraps it, GPL-3.0). Our ADR-002 rejected embedded aria2 as the core (GPL, process management on Android 10+, POSIX paths vs SAF) and keeps it as an optional separately distributed companion (ADR-012 T3 companion) — consistent with Board B's licence finding. ADR-013 adopts an aria2-compatible JSON-RPC subset with token auth and the 2 MiB request cap — consistent with the manual. **Disagreement with ADR-003 (proposed change):** ADR-003 "Context" states "aria2 defaults to 16 per server and 1 MiB minimum split [K] (T7 §3.1)". The aria2 1.37.0 manual says `--max-connection-per-server` default is 1 (16 is the compiled ceiling) and `--min-split-size` default is 20M with an allowed range of 1M–1024M (S4, fetched 2026-11-18; S1; S3 row 2 verified "1 connection per server"). ADR-003 should be corrected; its decision does not appear to depend on these numbers, but the context line is wrong.

## Conflicts between sources

| # | Topic | Source A | Source B | Resolution |
|---|---|---|---|---|
| C1 | Licence | team3: GPL-2.0 + OpenSSL exception; team5: GPL-2.0; team6: GPL-2.0+ (unverified) | Board B: GPL-2.0-or-later + OpenSSL exception, from source header | Board B's reading adopted |
| C2 | Release cadence | README: monthly policy (team5 "monthly cadence stated") | team3: slow; packagers still ship 1.37.0; releases page shows 1.37.0 as latest | Policy ≠ practice; recorded |
| C3 | Defaults | ADR-003: 16 per server, 1 MiB minimum split | Manual 1.37.0: 1 per server (ceiling 16), 20M minimum split (1M–1024M) | Manual is primary; propose ADR-003 correction |
| C4 | HLS | team3: absent in aria2 | A fork ("Aria2 Next") adds HLS / DASH and ED2K (team3; Board B conflict 4) | Absent in upstream aria2; fork not audited |
| C5 | Category | Registry: "Download engine", PM-1 unverified | Manual describes a command-line download utility | Both true; category kept |

## Unknowns and investigation tasks

| Task | Question | Device test |
|---|---|---|
| T-D8-01 | Release dates (years) of 1.33.1–1.37.0 and any commits since 1.37.0 | None |
| T-D8-02 | Manual characters 100,000–176,609 not re-read in this session (team3 read the full manual source) | None |
| T-D8-03 | Status and licence of the "Aria2 Next" fork | None |
| T-D8-04 | RPC numeric error codes (marked NOT INVESTIGATED in API_Specifications §5) | None |
| T-D8-05 | Link each of the 155 confirmed rows to its manual section so that it can be recorded as class A (review F-11) | None |

No question here maps to DT-003 or DT-004 (desktop / engine, no phone test requested).

## Coverage statement

Checklist lines inspected: 12/18 (1–3, 5, 6, 8–12, 14, 18); PARTIAL 5 (7, 13, 15, 16, 17); NOT INVESTIGATED 1 (line 4, not applicable to a CLI) · Features by evidence class (159 master rows, provisional per import until per-row manual links exist): A 0 / B 0 / C 0 (licence fact only) / D 155 (A-candidates) / E 4 / F 0 · Tier 1 verification: no aria2 rows in the file (NOT CHECKED) · Open questions: 5 (T-D8-01…05)

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| — | — | Not yet reviewed (fast track D-075) | Short-form dossier |
| IR-03 (independent reviewer) | 2026-11-18 | ACCEPTED WITH CONDITIONS (short form) | F-10 line 4; F-11 per-row class; F-19 "80 rows" wording; ADR-003 correction to be routed to the Phase 9 owner |
| Correction round (author side) | 2026-11-18 | Conditions applied (see Correction log); the ADR-003 correction is listed for the Phase 9 owner, ADR-003 not edited | Re-check by a reviewer other than the author still required (§15, review F-20) |
| VR-D1 (Verifier, not an author; D-092(2)) | 2026-11-19 | VERIFIED WITH CONDITIONS. 15 claims checked, 0 failed, 1 partial. **Confirmed in clone 9e72735:** (1) "The supported protocols are HTTP(S), FTP, SFTP, BitTorrent, and Metalink."; (2) `-x` default 1, with the ceiling of 16 compiled in (`OptionHandlerFactory.cc` l.439–441: `"1", 1, 16`), which also confirms the 16 ceiling that ADR-003 left unverified; (3) `-s` default 5; (4) `-k` default 20M, possible values 1M–1024M; (5) RPC port default 6800; (6) `--rpc-max-request-size` default 2M; (7) 36 RPC methods (33 `aria2.*` plus 3 `system.*`) and 6 notifications; (8) `--min-tls-version` default TLSv1.2; (9) `--check-certificate` default true; (10) "split among the interfaces to achieve link aggregation"; (11) 197 `.. option::` directives; (12) `src/main.cc` GPL "version 2 … or" later with the OpenSSL exception; (13) release-1.37.0 is the newest tag (2023-11-15; 42 commits on master since, newest 2026-06-25), which answers the year part of T-D8-01; (14) 159 import records (D 155, E 4). **Partial:** (15) the SFTP host-key quotation "without it no host-key validation is done" is a paraphrase; the manual (l.631–632) says "If this option is not set, which is default, no validation takes place." The substance holds. Also, ADR-003 has since been corrected (its line 14), so the "should be corrected" wording in §24 and C3 is out of date | V-01 (Low): cite the clone for the class A facts, or reclass S4 / S5 D Low (D-090). V-02 (Low): cite D-091(2) for `--peer-id-prefix` (A-0342, class (a), EXCLUDED) in §8 / §23. V-03 (Low): correct the quotation and note that ADR-003 is corrected (owner: Team B) |

## Correction log

| Date | Change | Basis |
|---|---|---|
| 2026-11-18 | Phase 2 correction round: evidence-class rule restated under D-079; blanket "A for all confirmed rows" replaced by the import's provisional class (D 155, E 4) with A-candidate note and task T-D8-05; line 4 → NOT INVESTIGATED (not applicable); "80 rows" wording corrected (81 on the 18:27 master); master recount after the 18:27 rebuild (159 unchanged); Tier 1 status recorded; header status and review record updated. The proposed ADR-003 correction (aria2 defaults 1 per server, 20M min split) stands and is routed to the Phase 9 owner; ADR-003 was not edited | Review F-10, F-11, F-19, §7; D-079 |
| 2026-11-18 | Proposed SRC IDs from the import source registry listed under Sources (local labels kept until the live registries exist) | Review F-13 |

## Correction log — IR-08 text fixes (PM-1, 2026-11-19)

| Change | Where |
|---|---|
| Class A labels resting on S1 / S4 / S5 (summarised reads of the manual and releases page) relabelled to class D, confidence Low per D-090: 28 table cells and 3 prose labels; D-090 note added under the evidence-class rule. Verification results not changed | Audit depth checklist; surface inventory; §15; evidence-class rule |
