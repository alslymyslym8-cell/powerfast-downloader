# Phase 2 Dossier Review 3 — independent reviewer IR-06

| Header | Value |
|---|---|
| Phase | 2 — Individual application audits (fast track D-075, Wave 1 download module); independent re-check of corrections under Research_Standards §5, §6, §15 |
| Owner role | Independent reviewer IR-06 (fresh agent; wrote none of the dossiers, none of the D-090 corrections, and none of the earlier reviews) |
| Date | 2026-11-19 |
| Status | Review record. It approves nothing on the sponsor's or the Board's behalf. No dossier was edited |
| Scope | **D-090 correction round (6):** DSK-004 XDM (redone), DSK-005 Motrix, DSK-006 Persepolis, ADJ-001 yt-dlp (+TEC-010), DSK-029 qBittorrent, DSK-221 Cat-Catch. **Label / wording fixes (7 + template):** AND-003, AND-004, AND-007, AND-050, DSK-009, AND-002, DSK-002, `_Dossier_Template.md` |
| Rules applied | Research_Standards §1, §5, §6, §8, §15, §23, §27; Decision_Log D-079, D-082, D-084–D-091 (in particular D-090: verbatim read for classes A / C, summarised reads are class D Low, Verifier not the author; D-091: classifications of A-0342, S-0107 "du", S-0016 JS-challenge part, S-0014, S-0021); `07_FEASIBILITY/Circumvention_Exclusions.md` (as updated for D-091) |
| Inputs used | The 13 dossiers and the template; `Phase_2_Dossier_Review_2.md` (IR-05, findings N-01…N-19); `Decision_Log.md`; `Circumvention_Exclusions.md`; `Research_Standards.md` §15, §27. **Primary sources, read as text only:** existing read-only clones `/home/claude/clones/xdm_vrb2/repo` (9cbbbb3), `motrix_vrb2/repo` (`origin/main` 6ca7b0d, `origin/master` for v1), `persepolis_vrb2/repo` (109e952, `origin/test` 8940bcf), `persepolis_ext_vrb2/repo` (6ecc318), `vrc2_yt-dlp` (2d596f4), `vrc2_yt-dlp-wiki` (ee29d16), `vrc2_qBittorrent` (d9aae7f), `vrc2_qBittorrent-website` (bd20fae), `vrc2_qBittorrent-wiki` (52a1881), `vrc2_cat-catch` (f86e980); `/tmp/src/download-navi` (AND-003 licence) |
| Limits | Nothing was built, installed or run; files were read with `git show`, `sed`, `grep`, `wc`, `git log`, `git ls-tree`. No WebFetch was used: the store / release-page facts that the dossiers class D Low or E (XDM and Motrix release pages, YYB listing for AND-050, AMO for Cat-Catch, F-Droid for Navi) were not re-fetched. One `git log -S` in the Cat-Catch clone triggered git's automatic housekeeping (`git gc --auto`) in that clone's `.git`; no tracked file changed. Using existing clones made by the correction agents means a planted difference in a clone would not be detected; commit hashes and dates match those IR-05 recorded from its own independent clones on 2026-11-18. Standing disclosure (§15): all agents run on the same underlying model and the project controller writes their briefs |

## ملخص بالعربية

راجعتُ بصفتي مراجعاً مستقلاً جديداً (IR-06) الملفات الستة التي صُحّحت بموجب قرار المجلس D-090، وتصحيحات الصياغة في سبعة ملفات أخرى والقالب. تحققتُ من 101 ادعاءً حرفياً من النسخ المستنسخة للقراءة فقط: لم يفشل أي ادعاء، وجاء ادعاء واحد جزئياً (أرقام أسطر خاطئة في ملف XDM مع صحة المضمون). كل ملاحظات المراجعة السابقة (IR-05) الخاصة بهذه الملفات أُغلقت، بما فيها الملاحظتان العاليتا الخطورة N-01 وN-02. ملف XDM أُعيد بناؤه بشكل سليم: الإصدار 9.0.11، وتغيير ترخيص المحرك إلى GPL v3 بعد 9.0.9، وعبارتا يوتيوب وDRM، ومجلد أندرويد القانوني — كلها مطابقة للمصدر. التصنيفات: «هوية العميل» (أ) مستبعدة، وخطاف HLS وتخطي الطلبات المكررة (ج)، وجزء Deno (أ)؛ ولا يُعرض أي بند تحايل كميزة. ملاحظات متوسطة ومنخفضة: المُتحقِّق (VR-B2 / VR-C2) هو نفسه كاتب التصحيحات؛ صياغة لم تُحدَّث بعد قرار D-091 في ملفي Motrix وXDM؛ وصفحات الإصدارات في yt-dlp وCat-Catch ما تزال مصنّفة A رغم قراءتها عبر أداة تلخيص. الحكم: XDM وMotrix وyt-dlp وCat-Catch مقبولة بشروط بسيطة، وPersepolis وqBittorrent مقبولان. التوصية: لا يُغلق باب المرحلة الثانية للمستوى الأول بعد، لسبب واحد عالي الخطورة خارج الملفات الستة: سبعة ملفات من المستوى الأول (AND-001، AND-005، AND-006، DSK-001، DSK-003، DSK-007، DSK-008) بلا مُتحقِّق مُسمّى، والمعيار §27 يشترط أن يكون كل ملف «مُتحقَّقاً منه». يمكن إغلاق الباب بمجرد تسمية المتحققين وتطبيق الشروط البسيطة، مع إدراج الملفات التوثيقية الخمسة على حدة وحمل الفجوات التي يتابعها المجلس.

## 1. Verdicts

### 1.1 D-090 correction round

| Dossier | Verdict | Claims checked / failed / partial | IR-05 findings for this dossier | Conditions |
|---|---|---|---|---|
| DSK-004 XDM (redone) | **ACCEPTED WITH CONDITIONS** | 24 / 0 / 1 | N-01 closed, N-02 closed, N-05 closed (see R-01), N-07 closed | R-01 (Verifier wrote the current text), R-02 (S-0014 still "proposed" after D-091), R-04 (hls-hook line numbers) |
| DSK-005 Motrix | **ACCEPTED WITH CONDITIONS** | 19 / 0 / 0 | N-02, N-03, N-05 closed | R-02 ("du" and "Transmission" still "proposed / referred to Team P" after D-091 ruled both class (a)) |
| DSK-006 Persepolis | **ACCEPTED** | 14 / 0 / 0 | N-02, N-05, N-11 closed (line 2 INSPECTED now justified: labels and defaults read), §5.7 wording closed | None |
| ADJ-001 yt-dlp | **ACCEPTED WITH CONDITIONS** | 18 / 0 / 0 | N-02, N-05, N-09 closed | R-03 (releases page Y2 still class A though read only by WebFetch) |
| DSK-029 qBittorrent | **ACCEPTED** | 13 / 0 / 0 | N-02, N-05, N-10 closed (34 + 57 rows, the 3 missing rows listed; P-DSK029-02 widened) | None |
| DSK-221 Cat-Catch | **ACCEPTED WITH CONDITIONS** | 13 / 0 / 0 | N-02, N-05, N-08, N-11 closed | R-03 (GitHub releases API K10 still class A though read only by WebFetch) |
| **Total (6)** | 2 ACCEPTED, 4 ACCEPTED WITH CONDITIONS, 0 rejected | **101 / 0 / 1** | All closed | All conditions are Low or Medium wording / record items; none changes a feature status |

### 1.2 Label / wording fixes

| Dossier / file | IR-05 finding | Checked | Result |
|---|---|---|---|
| AND-003 Download Navi | N-13 (F-Droid classed A), N-05 | Evidence-class rule now F-Droid → E; licence re-sourced to `LICENSE.md` (GPL v3 text, verified in `/tmp/src/download-navi`) and README notice (lines 82–96, "version 3 of the License, or … any later version"); versions to `NEWS.md`; Verifier VR-C2 | **Closed** — ACCEPTED |
| AND-004 DAP (Android) | N-06, N-16, N-05 | "Documentation-only dossier (D-086)" in Status, Limits, Coverage; "Board to confirm" removed; "`Tier1_Evidence_Verification.csv`: no rows … (NOT CHECKED)" | **Closed** — ACCEPTED (documentation-only) |
| AND-007 Loader Droid | N-06, N-12, N-16, N-05 | Label per D-086 / D-087; LD-21 rewritten, "ad space shows download info" marked UNKNOWN (in neither source); Tier 1 file statement | **Closed** — ACCEPTED (documentation-only) |
| AND-050 Xunlei Android | N-04, N-06, N-16, N-05 | V25.3.10 (25.3.10.294), 2026-11-12 in summary, S1, §3, class E (listing not re-fetched by me); label; Tier 1 file statement | **Closed** — ACCEPTED (documentation-only) |
| DSK-009 EagleGet | N-06, N-05 | Evidence-class paragraph now states documentation-only per D-087 and withdraws the contrary statement; Status and Coverage labelled | **Closed** — ACCEPTED (documentation-only) |
| AND-002 1DM / 1DM+ | N-14 (F-04), N-05 | Banner cites D-082(1): inadmissible, pointer only, genuine app the only remedy; no remaining "for the Board and the sponsor" | **Closed** — wording; evidence stays provisional until DT-002 / genuine APK |
| DSK-002 JDownloader 2 | N-14 (F-06), N-05 | §22 cites D-082(2), D-084(1), D-085; no remaining request to the Board | **Closed** |
| `_Dossier_Template.md` | N-15 (template part) | Form line FULL / SHORT / DOCUMENTATION-ONLY; definition with D-082(3) / D-086 / D-087; labelling rule ("Do not ask the Board to confirm"); list of the five; D-090 verbatim-read rule and Verifier rule | **Closed for the template.** Research_Standards is unchanged (the template says so) and the gate-list owner has still to list the five separately — other owners (R-07) |

## 2. Method

1. Each of the six dossiers was read in full (header, evidence-class rule, sources, checklist, inventory, 24 sections, conflicts, unknowns, proposals, coverage, review record, correction log).
2. For each, 13–24 factual claims were chosen across identity, version, licence, defaults, counts, security, DRM and circumvention items, and checked verbatim in the clone at the commit the dossier names (file, line and, where cited, commit history). A claim is CONFIRMED when the file says what the dossier says; PARTIAL when the substance holds but a stated detail (line number, count) does not.
3. Every IR-05 finding addressed to each dossier was traced to its correction-log entry and then to the corrected text.
4. Evidence classes were checked against D-079 / D-090: a claim resting only on a WebFetch read must be class D (Low) or a class that does not need a verbatim read (E store listing, D third party).
5. Circumvention items were checked against D-082(2), D-084, D-085, D-091 and the current `Circumvention_Exclusions.md` (rows A-0342, S-0107, B-0278 / S-0016, S-0014, S-0021); and §21 "worth adopting" and the proposed rows were read to make sure none carries a class (a) or (c) item.
6. The Verifier line of every dossier in `02_INDIVIDUAL_AUDITS/` was listed by script for the gate check (§6).

## 3. Per-dossier review

Results: CONFIRMED unless stated.

### 3.1 DSK-004 — XDM (redone from clone 9cbbbb3)

| # | Claim | Source checked (clone 9cbbbb3 unless stated) | Result |
|---|---|---|---|
| 1 | Newest release 9.0.11: tag `9.0.11` → 80d9b2d, 2026-11-15 20:28 +0530 "updated classlist and app version"; v9.0.10 → e002d24 (2026-11-12); v9.0.9 → 805ded0 (2026-11-01) | `git log -1 <tag>` | CONFIRMED |
| 2 | `app-version.json` `"currentVersion": "9.0.11"` | `xdm-app/src/main/resources/app-version.json` | CONFIRMED |
| 3 | `xdm-core/NOTICE` l.4–10: GPL-3.0-or-later "From the first release after 9.0.9 … Versions up to and including 9.0.9 were released under the Apache License 2.0" | NOTICE; tree at v9.0.9 holds `xdm-core/LICENSE`, tree at v9.0.10 holds the GPL NOTICE | CONFIRMED |
| 4 | Commit 275e686 (2026-11-08) deletes `xdm-core/LICENSE` (202 lines), adds `xdm-android/NOTICE`; message "The Android app itself follows separately." | `git show --stat 275e686` | CONFIRMED |
| 5 | 225 of 229 Kotlin / Java files in `xdm-core/src` carry `GPL-3.0-or-later WITH AdditionRef…` | grep count 225 / 229 | CONFIRMED |
| 6 | Store-build exception "granted only to the copyright holder and to parties the copyright holder authorizes in writing" (`xdm-android/NOTICE` l.67–69) | NOTICE | CONFIRMED |
| 7 | README l.220 "the Android app itself ([`xdm-android`])"; l.230 desktop app and extensions GPL v3 | README (263 lines) | CONFIRMED |
| 8 | README l.246–247 "does not support downloading from YouTube"; "does not support DRM-protected content and does not circumvent DRM…" | README | CONFIRMED |
| 9 | `xdm-android/` holds only NOTICE, TRADEMARK.md, branding/LICENSE.md; no `AndroidManifest.xml` in the tree | `find` | CONFIRMED |
| 10 | MpdParser rejects `ContentProtection` ("Encrypted manifest", l.78–80); HlsParser rejects SAMPLE-AES / -CTR / -CENC "(only full-segment AES-128)" (l.173–181) | Both files | CONFIRMED |
| 11 | `TorrentClients.kt`: libtorrent (default), XDM, "qBittorrent 5.1.3" (`qBittorrent/5.1.3`), "Deluge 2.2.0" (`Deluge/2.2.0 libtorrent/2.0.11`) | File (32 lines) | CONFIRMED |
| 12 | `en.txt` l.667 "Some private trackers ban clients that report another client…" | `BT_CLIENT_SUB` | CONFIRMED |
| 13 | `hls-hook.js` l.3–9 rationale "Some CDNs sign a playlist link for a single request…"; registered in every frame except blocked sites (`app.js` l.15–28) | Both files | CONFIRMED |
| 14 | Hook replaces `window.fetch` and wraps XHR at "l.46–48, 79" | `window.fetch` at l.105–107, `XMLHttpRequest.prototype` at l.138 | **PARTIAL** — substance right, line numbers wrong (R-04) |
| 15 | `en.txt` l.361 "Helps with sites that reject repeated requests (HTTP 410)" (S-0014) | `MSG_SKIP_DUP_MANIFEST_SUB` | CONFIRMED |
| 16 | Deno passed to yt-dlp as `--js-runtimes deno:<path>` (`YtDlp.kt` l.120–124) | l.124 | CONFIRMED |
| 17 | `Queues.kt` `attachToQueue` empty; `QueueService.kt` only the package line | Both files | CONFIRMED (A-0522 evidence against) |
| 18 | AppConfig defaults: segments 8, retries 5, proxy port 8080, keep awake true, ignore cert false, mark files true, batch-as-one browser true / clipboard false, DHT / LSD true, encryption 0, seed ratio 1.0 / time 0; l.211–212 "29 is unused: the proxy password is never saved" | `AppConfig.kt` (835 lines) l.211–212, 436–474, 491–493 | CONFIRMED |
| 19 | `en.txt` 717 lines; 32 language files; `ar.txt` 432 lines | `wc`, `ls` | CONFIRMED |
| 20 | `blocked-sites.js` l.4–11 Chrome Web Store reason, "not configurable" | File | CONFIRMED |
| 21 | PRIVACY.md "Last updated: 8 November 2026"; "Windows, macOS, Linux and Android"; Android certificate exceptions (l.92–93); clipboard offer on app switch (l.106) | PRIVACY.md | CONFIRMED |
| 22 | CONTRIBUTING l.61 shared modules; l.137–139 permissive-licence rule for copied code | CONTRIBUTING.md | CONFIRMED |
| 23 | `SettingsWindow.kt` l.51 "Six pages" comment (C7) | File | CONFIRMED |
| 24 | Extension `MIN_XDM_VERSION = "9.0.9"` (`app.js` l.34); loopback filter: non-extension `Origin` refused, state-changing paths POST-only, loopback `Host` only (`BrowserIntegration.kt` l.244–259) | Both files | CONFIRMED |

**IR-05 findings.** N-01: all four identity facts corrected and now verbatim-correct (claims 1–9); X-0025 → PARTIAL and B-0425 → confirmed are right on this evidence. N-02: every repository fact is from the clone; release-page labels downgraded to D Low (C6 records the inconsistent pages honestly). N-07: A-0342 now "class (a) EXCLUDED, restricted or infeasible" (§8, §23, P-01); S-0021 class (c), withdrawn from §21. N-05: Verifier named (see R-01).

**Class and circumvention check.** D-091(2) is reflected for A-0342 (a), S-0021 (c) and the Deno / JS-challenge part of S-0016 (a, under B-0278, P-02). S-0014 is treated as class (c) but still worded "proposed" (§5b "proposed change P-04", §23 "proposed for the same class (c) referral", coverage "S-0014 proposed") although D-091(2) has ruled it (R-02). No class (a) or (c) item appears in §21 or in the proposed new rows N9–N11 (loopback endpoint filter, SHA-256-checked tool installer, per-site certificate exception — all §24-type practices). The engine-reuse idea is withdrawn and the v9.0.9 Apache snapshot is left to counsel (P-05), consistent with D-091(3).

**Other.** The dossier is thorough and honest about what was not read (four dialogs, progress window, Firefox extension, `xdm-core` retry logic). Line 2 INSPECTED is supported (seven panels plus labels from `en.txt`).

### 3.2 DSK-005 — Motrix

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | `main` 6ca7b0d, 2026-11-17 10:46 +0800, "chore(release): prepare 2.4.3…"; tag v2.4.3 = 6ca7b0d | `git log` | CONFIRMED |
| 2 | v2.0.0 → 954e62c, 2026-10-24; v1.8.19 → a0a1fe9, 2023-05-03; 95 tags | `git log -1 <tag>`, `git tag | wc -l` | CONFIRMED |
| 3 | `package.json` `"version": "2.4.3"` | main | CONFIRMED |
| 4 | `docs/release-notes/2.0.0.md` l.5–6 "Motrix 2.0.0 is the first stable release of Motrix v2" | File | CONFIRMED |
| 5 | v1 `ua.js`: `DU_UA = 'netdisk;6.0.0.12;PC;PC-Windows;10.0.16299;WindowsBaiduYunGuanJia'`, `TRANSMISSION_UA = 'Transmission/3.00'`, Chrome 111 default | `origin/master:src/shared/ua.js` | CONFIRMED |
| 6 | v2 presets Motrix, Chrome, Firefox, Safari, Transmission (`Transmission/4.1.3`); no "du" | `src/shared/constants/user-agents.ts` | CONFIRMED |
| 7 | v2 engine schema: RPC port 16800, simultaneous downloads 10 (1–200), UA `Motrix/2.0` | `engine-settings.ts` l.26, 37, 53 | CONFIRMED |
| 8 | `MAX_CONNECTIONS_PER_SERVER = 64`; Maximum profile split 64 | `engine-performance-profiles.ts` l.1, 51 | CONFIRMED |
| 9 | RPC secret 8 characters from a 55-character alphabet, WebCrypto, "≈ 46 bits" | `rpc-secret.ts` | CONFIRMED (alphabet counted: 23 + 24 + 8 = 55) |
| 10 | v1 defaults: max-concurrent 5, `enable-dht6` true, `follow-metalink` true, listen-port 21301, `rpc-secret` empty, `seed-ratio` 2, `seed-time` 2880 | `origin/master:ConfigManager.js` l.64–80 | CONFIRMED |
| 11 | v1 keep seeding ratio 0 / 525,600 min, off 1 / 60 | `Basic.vue` l.546–549 | CONFIRMED |
| 12 | v1 README "Up to 10 concurrent download tasks", "64 threads" (l.129–130) | `origin/master:README.md` | CONFIRMED |
| 13 | MIT, "Copyright 2018-present Dr_rOot" on both branches | Both LICENSE files | CONFIRMED |
| 14 | 26 locale files incl. `ar.json`, `fa.json`; README l.80 still "Simplified Chinese and English UI" (C2) | `src/shared/locales`, README | CONFIRMED |
| 15 | C6: README l.270 "Electron 44" vs 2.4.3 notes "Update **Electron to 45.3.3**" | Both files | CONFIRMED |
| 16 | beta.47: "Motrix verifies their signed archives"; "production trust and the signed feed remain unconfigured" (S-0024 correction) | `docs/release-notes/2.0.0-beta.47.md` l.23–26, 59–62 | CONFIRMED |
| 17 | `"checksumMismatch": "File checksum did not match"` (l.1233) | `en-US.json` | CONFIRMED |
| 18 | Task kinds `hls`, `mux`; phases `hls_segment`, `hls_subtitle`, `hls_audio`; bridge `kind: 'direct' | 'hls' | 'dash' | 'mux' | 'magnet'` | `task.ts` l.43–54, 263 | CONFIRMED |
| 19 | README l.216–217 "Internet access requires a TLS reverse proxy…" (A-0501 not confirmed); l.307 SPDX 2.3 SBOM | README | CONFIRMED |

**IR-05 findings.** N-03 closed: v2.4.3 stable everywhere (§2, §3, §17, §20, C1; title; T-D5-01 closed). N-02 closed: every file from the clone; release pages D Low. N-05: Verifier named.

**Class and circumvention check.** The "du" preset (Baidu Netdisk client string) and the "Transmission" presets are correctly kept out of §21 and recorded in §8 / §23 as competitor facts. But the text predates D-091: §8 "class question referred to Team P", §23 "**proposed class (a)** — restricted or infeasible, for Team P to confirm (P-03)", T-D5-07 open, P-03 "Team P to class". D-091(2) has ruled: "du" is class (a) (new row S-0107) and the "Transmission" preset is class (a) under A-0342; `Circumvention_Exclusions.md` already shows both. §5a also maps the v2 "Transmission" preset under A-0271 "Confirmed" without saying that this evidence now belongs to A-0342 (R-02). Nothing is presented as a feature.

### 3.3 DSK-006 — Persepolis

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | `master` 109e952, 2025-08-11 01:22 +0330; `test` 8940bcf, 2025-10-09 "upload limit speed checkbox has been added" | `git log` | CONFIRMED |
| 2 | Defaults: tries 5, retry wait 5, timeout 10, connections 64, chunk 100, subfolder yes, browser-persepolis yes, notification "QT notification", awake no, toolbar 32, font Ubuntu 9 | `useful_tools.py` `returnDefaultSettings()` | CONFIRMED |
| 3 | Native-messaging defaults: Chrome, Chromium, Firefox true; Brave, LibreWolf, Opera, Vivaldi false | Same | CONFIRMED |
| 4 | Default style platform-dependent (System / Breeze / Adwaita / macOS / windows11, Fusion fallback) (C5) | Same | CONFIRMED |
| 5 | `appdata.xml`: 5.2.0 2025-07-14; 5.0.2 2025-03-25 (C4); developer "AliReza AmirSamimi"; `project_license` GPL-3.0 | appdata.xml l.5, 31, 33–36 | CONFIRMED |
| 6 | `addlink_db_table` `proxy_user`, `proxy_passwd`, `download_user`, `download_passwd` as `TEXT` | `data_base.py` l.420–445 | CONFIRMED |
| 7 | Add dialog writes `'limit_value': 10` | `addlink.py` l.503 | CONFIRMED |
| 8 | `--agent` help "Default: aria2/$VERSION" (stale) | `persepolis.py` l.157–158 | CONFIRMED |
| 9 | Engine imports `requests`; no FTP code in the engine | `persepolis_lib_prime.py` imports; grep "ftp" none | CONFIRMED (absence shown in the engine file; Requests has no FTP adapter) |
| 10 | Video Finder `import yt_dlp` | `ytdlp_downloader.py` l.16 | CONFIRMED |
| 11 | HTTPS proxy radio hidden "until https support" | `addlink_ui.py` l.188–194 | CONFIRMED |
| 12 | 18 translation files | `resources/locales`: 18 `.ts` (+ 18 `.qm`) | CONFIRMED |
| 13 | Labels "Don't use certificate to verify the peers" (l.590), "Check system clipboard for copied links" (l.651), "…executed immediately." (l.656); 13 table columns, Gid and Link hidden | `setting_ui.py`; `mainwindow_ui.py` l.396–403 | CONFIRMED |
| 14 | Extension 6ecc318 (2024-04-19), manifest version 4.0.0, "Download All Links with Persepolis" | Extension clone | CONFIRMED |

**IR-05 findings.** N-11 closed: line 2 stays INSPECTED, now with labels (P1) and defaults (P3) read, which is the condition IR-05 set. Wording "No commits since 2025-10-09" corrected exactly as asked. N-02 closed: release-note-only items (A-0031, platform details) are D Low; versions and dates come verbatim from `appdata.xml` (A). N-05: Verifier named.

**Class and circumvention check.** No circumvention item; B-0273 Video Finder recorded as a fact with YouTube held class (c) (B-0277). Minor (not a condition): A-0031 is counted among the 52 "confirmed" while it rests only on a D Low release note; the dossier says so in the row and in the coverage line.

### 3.4 ADJ-001 — yt-dlp (+TEC-010)

| # | Claim | Source checked (clone 2d596f4) | Result |
|---|---|---|---|
| 1 | README 2,504 lines / 179,127 bytes; Changelog 6,632 lines / 788,081 bytes; `common.py` 4,185 lines; supportedsites 1,741 lines | `wc` | CONFIRMED |
| 2 | Changelog 143 `###` headings; `### 2026.10.26` at l.7, 2026.10.21 l.37, 2026.08.19 l.104; last changed f264a6c 2026-10-26 | grep, `git log` | CONFIRMED (CY-2 rightly withdrawn) |
| 3 | 2026 tags 2026.01.29 … 2026.10.26 (12) | `git tag` | CONFIRMED |
| 4 | "Python versions 3.11+ (CPython and PyPy) are supported" (README l.196) | README | CONFIRMED |
| 5 | 1,734 list entries, 136 "Currently broken" | `supportedsites.md` | CONFIRMED |
| 6 | `report_drm` → "This video is DRM protected", expected=True (l.1224–1227); `has_drm` 'maybe' wording (l.239–240) | `common.py` | CONFIRMED |
| 7 | CVE-2026-26331 `--netrc-cmd` injection, Changelog l.401, under 2026.02.21 | Changelog | CONFIRMED |
| 8 | CVE-2026-50574 (aria2c manifest RCE) and CVE-2026-50019 (curl cookie leak) under 2026.06.09; CVE-2026-55404 (`--write-link`) under 2026.07.04 | Changelog l.169, 266, 270 with headings | CONFIRMED |
| 9 | SABR: one entry, 2025.04.30, l.1289 "Improve warning for SABR-only/SSAP player responses" | Changelog | CONFIRMED |
| 10 | 2026.10.21 MITM advisory, avoid the self-updater (l.40–43) | Changelog | CONFIRMED |
| 11 | 2026.10.26: Windows 10+ binaries; "Remove Python 3.10 support" | Changelog l.12, 18 | CONFIRMED |
| 12 | `player_client` default `tv_samsung,visionos,web`; some clients "require a `po_token`" (README l.1862) | README | CONFIRMED |
| 13 | `-r, --limit-rate RATE` single value (l.559) | README | CONFIRMED |
| 14 | `instagram:user` "(**Currently broken**)" (l.579) | supportedsites.md | CONFIRMED |
| 15 | Developer options "not intended to be used by the end-user"; `--allow-unplayable-formats` "List unplayable formats also" (l.2432–2437) | README | CONFIRMED |
| 16 | `--update-to` other repository: "there is no verification done for binaries from different repositories" (l.174) | README | CONFIRMED |
| 17 | No "fMP4" / "CMAF" in README or Changelog (B-0359 NOT FOUND) | grep | CONFIRMED |
| 18 | Wiki FAQ (ee29d16, 203 lines): exported cookies "for ALL sites… take care in not letting this text file fall into the wrong hands" | `FAQ.md` l.94 | CONFIRMED |

**IR-05 findings.** N-09 closed (CY-2 withdrawn, Y3 range correct, T-Y-02 reduced). N-02 closed for every repository file; counts corrected from summariser estimates (1,734 / 136; 250 option entries; 30 extractor headings). N-05: Verifier named.

**Class and circumvention check.** §8 is unchanged and still exemplary: impersonation, `--xff`, geo-verification proxy, EJS / JS runtimes, PO tokens and DRM are "restricted or infeasible", competitor facts only; cookies-from-browser (b) with boundary; `--throttled-rate`, `hls_key` / `key_query` (c). B-0280 player-client selection is left "not classed" with task T-Y-08 — D-091 did not rule on it, so this is correct; it is not in §21 or the proposed rows. **R-03:** the evidence-class rule still lists the "releases page" as A, and §2 / §3 / §15 cite Y2 as A, although Y2 was read only through WebFetch and was not re-read (Limits says so). Every Y2 fact used is also in Changelog.md read verbatim (claims 10–11), so no claim changes; the class label should be D Low for Y2 or the citations moved to Y3. Master counts are from the 10:39 rebuild (disclosed, N-18).

### 3.5 DSK-029 — qBittorrent

| # | Claim | Source checked | Result |
|---|---|---|---|
| 1 | Clone d9aae7f, 2026-11-17 | `git log` | CONFIRMED |
| 2 | `advancedsettings.cpp` 1,122 lines; last changed d049bdb 2026-11-09 "Add control for setting 'maximum directory depth'…" | `wc`, `git log -- file` | CONFIRMED |
| 3 | `AdvSettingsRows`: 34 rows in the qBittorrent section, 57 in the libtorrent section | Enum count between the section headers (l.63–199) | CONFIRMED |
| 4 | "Maximum directory depth when loading torrents" (l.579), default 100 (`preferences.cpp` l.364) | Both files | CONFIRMED |
| 5 | "I2P inbound / outbound length variance" rows (l.1085, 1090) | File | CONFIRMED |
| 6 | Ignore SSL errors default false (`preferences.cpp` l.1511) | File | CONFIRMED |
| 7 | Validate HTTPS tracker certificate and SSRF mitigation default true (`sessionimpl.cpp` l.558–559) | File | CONFIRMED |
| 8 | COPYING: source GPLv2+, binaries GPLv3+, OpenSSL exception | `COPYING` | CONFIRMED |
| 9 | `news.md` 90 entries; l.142 "WEBUI: Fix authentication bypass via X-Forwarded-For spoofing" | Website clone bd20fae | CONFIRMED |
| 10 | 5.3.0 "Mon Oct 19th 2026"; libtorrent 1.2.20 / 2.1.2; Qt 6.11.2 | `news.md` l.7, 26, 30 | CONFIRMED |
| 11 | `versions.json`: win 5.3.0, macOS 5.2.3 (CQ-2) | Website clone | CONFIRMED |
| 12 | Embedded tracker default disabled, port 9000 (wiki l.133–134; CQ-4) | Wiki clone 52a1881 | CONFIRMED |
| 13 | WebUI API page 3,292 lines, 94 method headings; `isPrivate` "added in 5.0.0" (l.1258) | Wiki clone | CONFIRMED |

**IR-05 findings.** N-10 closed: 34 + 57 = 91 rows, the three missing rows listed with conditions, ranges and dates; line 3 INSPECTED is now supported; P-DSK029-02 widened with the directory-depth limit. N-02 closed: news, download page and wiki read from their source repositories, `advancedsettings.cpp`, `preferences.cpp`, `sessionimpl.cpp` and `COPYING` from the clone; Wikipedia (Q7) stays D. N-05: Verifier named.

**Class and circumvention check.** No circumvention capability; anonymous mode treated as privacy; the X-Forwarded-For bypass is a fixed vulnerability recorded as a fact. D-091 accepts this dossier's proposals without classification changes. Correct.

### 3.6 DSK-221 — Cat-Catch

| # | Claim | Source checked (clone f86e980) | Result |
|---|---|---|---|
| 1 | Clone f86e980, 2026-11-18 04:10 +0800 | `git log` | CONFIRMED |
| 2 | `manifest.json` l.88 `"version": "2.7.4"`, set by 7a05f7a 2026-10-27 07:16 +0800 (CK-1 withdrawn) | File; pickaxe log | CONFIRMED |
| 3 | `options.html` 1,006 lines, 18 `optionsTitle` sections | `wc`, grep | CONFIRMED |
| 4 | CHANGELOG 756 lines, 63 version headings | `###` count 63 (plus one `##` title) | CONFIRMED |
| 5 | `ump.js` 211 lines; cap 4 GB (l.18) | File | CONFIRMED |
| 6 | `search.js` 988 lines; `catCatchAddKey` (27 occurrences) | File | CONFIRMED |
| 7 | SAMPLE-AES-CTR not handled (`m3u8.js` l.792–793); locale "Resources encrypted with SAMPLE-AES-CTR cannot be handled at the moment."; ADTS / AES-128-ECB message | `m3u8.js`, `_locales/en/messages.json` | CONFIRMED |
| 8 | Defaults `M3u8Thread` 6, `chromeLimitSize` 1.8 GiB, `deepSearch` false, `umpDecode` true, `mqttBroker` "test.mosquitto.org" | `js/init.js` l.141, 151, 156–157, 162 | CONFIRMED |
| 9 | Size checks against `chromeLimitSize` shown as "2G" (`m3u8.js` l.1262, 1891) | File | CONFIRMED |
| 10 | DASH `isDRM()` reads `ContentProtection` / `cenc:pssh` (`mpd.js` l.104–112); message "This media is DRM-protected. Please use a third-party tool to download it." | `mpd.js`, locale l.856 | CONFIRMED |
| 11 | README l.62 user-responsibility disclaimer | `README.md` | CONFIRMED |
| 12 | README l.96–102: 1.0 MIT, 2.0 GPL v3, reason "希望使用猫抓源码的扩展仍然保持开源" | `README.md` | CONFIRMED |
| 13 | `minimum_chrome_version` "93" | `manifest.json` l.19 | CONFIRMED |

**IR-05 findings.** N-08 closed (CK-1 withdrawn, registry update kept). N-11 closed: labels from `_locales/*/messages.json` and defaults from `js/init.js` (the first draft pointed at the wrong file) now read; line 2 INSPECTED supported. N-02 closed for every repository file; the documentation site K3–K5, which could not be re-read, is now class D Low and claims resting on it alone are marked so. N-05: Verifier named.

**Class and circumvention check.** Deep-search key harvesting stays "(a) proposed — restricted or infeasible, Team P to confirm" (D-091 did not rule on it; correct to leave it proposed); cache capture, recordings, UMP capture, hidden-manifest discovery and image-wrapper stripping are class (c), referred; AES-128 with the playlist key (b) within B-0357. §21 and P-DSK221-01…09 contain none of them. **R-03:** the evidence-class rule lists "GitHub releases" as A, and §3 cites K10 (GitHub releases API, read only through WebFetch and not re-read — correction log row 8) for the 2026-10-26 release date. The date is consistent with the verbatim manifest commit and CHANGELOG, so nothing fails; the K10 class should be D Low under D-090.

## 4. Cross-dossier checks

### 4.1 D-079 / D-090 class use

| Dossier | Verbatim reads for A / C | Summarised reads classed D Low | Result |
|---|---|---|---|
| DSK-004 | Yes (clone 9cbbbb3, tags) | Release pages X14 D Low; C6 records inconsistent pages | PASS |
| DSK-005 | Yes (both branches, tags, in-repo release notes) | Release pages M13 D Low | PASS |
| DSK-006 | Yes (two clones; `appdata.xml` for dates) | Release-note-only items D Low | PASS |
| ADJ-001 | Yes (clone, wiki clone) | **Y2 releases page still A** | PASS WITH CONDITION (R-03) |
| DSK-029 | Yes (clone, website and wiki source repositories) | None left; Wikipedia D | PASS |
| DSK-221 | Yes (clone) | K3–K5 D Low; **K10 releases API still A** | PASS WITH CONDITION (R-03) |
| AND-007 / AND-050 | n/a (documentation-only) | LD-21 and YYB re-read by WebFetch, classed E (store listing) — a class that does not depend on a verbatim read | PASS |

### 4.2 D-091 classifications

| D-091(2) item | Circumvention_Exclusions.md | Dossier text | Result |
|---|---|---|---|
| XDM "Client identity" (A-0342) class (a) | Row 63 | DSK-004 §8, §23, P-01: class (a) EXCLUDED | PASS |
| Motrix "Transmission" preset (A-0342) class (a) | Row 63 | DSK-005 §8 / §23: "class question referred to Team P"; §5a maps it under A-0271 | **Wording lags** (R-02) |
| Motrix v1 "du" preset (S-0107) class (a) | Row 62 | DSK-005 §23 "proposed class (a) … for Team P to confirm"; T-D5-07, P-03 open | **Wording lags** (R-02) |
| S-0016 JS-challenge part (Deno) class (a) | Row 64 | DSK-004 §5b, §23, P-02; ADJ-001 B-0278 | PASS |
| S-0021 class (c) | Row 89 | DSK-004 §5b, §23, P-03 | PASS |
| S-0014 class (c) | Row 88 | DSK-004 treated as (c) but worded "proposed" (§5b, §23, coverage) | **Wording lags** (R-02) |
| D-091(3) xdm-core GPL; 9.0.9 snapshot to counsel | — | DSK-004 §24, P-05 | PASS |

### 4.3 Circumvention presented as a feature

None. In all six dossiers every class (a) item is "restricted or infeasible, competitor fact only" and every class (c) item is "referred / held for counsel, not proposed"; §21 lists and proposed rows were read line by line.

### 4.4 Verifier line

All six name a Verifier (VR-B2 for DSK-004/005/006; VR-C2 for ADJ-001, DSK-029, DSK-221) and so do the seven label-fix dossiers (VR-C2). In each case the named Verifier is the agent who wrote the D-090 corrections. See R-01.

## 5. Findings

| # | Severity | Dossier(s) | Finding | Evidence | Required action |
|---|---|---|---|---|---|
| R-05 | **High** (gate) | AND-001, AND-005, AND-006, DSK-001, DSK-003, DSK-007, DSK-008 (outside the six, but Tier 1) | Seven of the 20 Tier 1 dossiers still name no Verifier ("not yet assigned" / "Team B (not yet assigned)" / "Team K (not yet assigned)"). Research_Standards §27 requires every Tier 1 dossier to be "verified, cross-reviewed and accepted"; D-090 requires each dossier to name a Verifier who is not its author. This is IR-05 N-05, which was applied only to the twelve dossiers of the correction round | Header lines of the seven dossiers (script listing, §4.4) | Assign and record a Verifier (not the author) for each of the seven before the gate closes |
| R-01 | Medium | DSK-004 especially; also DSK-005, DSK-006, ADJ-001, DSK-029, DSK-221 and the seven label-fix dossiers | The named Verifier is the agent who wrote the corrections. For DSK-004, VR-B2 redid the dossier from the clone and is in substance the author of the current text, so its "Verifier" is its author (D-090: "Each dossier names its Verifier, who is not its author"). §15 is met for the corrections by this review (IR-06 is not their author), but the record conflates the two roles | DSK-004 header, Review record, Correction log, "Changes against the previous version" | Board / PM to record either (a) that VR-B2 / VR-C2 verify the original authors' work and IR-06 is the independent check of their corrections, or (b) a different Verifier for DSK-004. No re-work of content needed: all 24 DSK-004 claims checked hold |
| R-02 | Low | DSK-005, DSK-004 | Text predates D-091(2): DSK-005 still calls "du" "proposed class (a), for Team P to confirm" and the "Transmission" presets a question referred to Team P (§8, §23, T-D5-07, P-03), and maps the v2 Transmission preset under A-0271 without noting D-091 moved that evidence to A-0342; DSK-004 still calls S-0014 "proposed" class (c) | §3.2, §3.1, §4.2 | Cite D-091(2): "du" = S-0107 class (a) EXCLUDED; Transmission = A-0342 class (a); S-0014 = class (c); close T-D5-07 |
| R-03 | Low | ADJ-001, DSK-221 | GitHub releases pages (ADJ-001 Y2; DSK-221 K10) read only through WebFetch and not re-read are still class A in the evidence-class rules and in §2 / §3 / §15 citations; DSK-004 and DSK-005 class the same kind of source D Low. Every fact affected is also in a verbatim source (Changelog.md; manifest commit, CHANGELOG), so no claim fails | §3.4, §3.6 | Class Y2 / K10 D Low, or cite the verbatim source instead |
| R-04 | Low | DSK-004 | §8 gives `hls-hook.js` "l.46–48, 79" for the `window.fetch` replacement and XHR wrap; they are at l.105–107 and l.138 | §3.1 claim 14 | Correct the line numbers |
| R-06 | Low | DSK-007 (outside scope) | IR-05 N-17 (C2 can close: `COPYING` is LGPL-2.1) not applied; the dossier still says "the COPYING file itself was not read" | DSK-007 evidence-class rule, S6 | Apply N-17 with R-05's Verifier assignment |
| R-07 | Info | Governance (N-15 remainder) | Template now carries the documentation-only definition and the D-090 rules; Research_Standards is unchanged and the gate record listing the five documentation-only dossiers separately does not exist yet | `_Dossier_Template.md` l.9 | Gate-record owner to list them (see §6); Research_Standards change optional |
| R-08 | Info | ADJ-001, DSK-029 | Master counts from the 10:39 rebuild (102 / 97 rows); the 20:37+ rebuilds have more (yt-dlp 112). Disclosed in both coverage statements (N-18) | Coverage statements | None beyond the disclosure |

High: 1 (R-05, a gate item outside the six dossiers). Medium: 1. Low: 4. Info: 2. **No High finding against any of the six corrected dossiers; all IR-05 High findings (N-01, N-02) are closed.**

Positive results: the DSK-004 rework is a model of a corrected dossier — it states exactly what changed, why, and from which commit, and it found facts the reviewer had not asked for (S-0014's anti-replay purpose, the Deno link to B-0278, the queue stub, the loopback request filter). The correction rounds in all six went beyond the conditions and re-tested previously unconfirmed rows from source (XDM 10, Persepolis 3, qBittorrent 5, yt-dlp 2), each of which I could reproduce where I sampled it.

## 6. Phase 2 gate for Tier 1

**Recommendation: do not close the Phase 2 gate for Tier 1 yet; it can close as soon as R-05 is met and R-01…R-04 are applied, without another full review.**

| Gate requirement (§27: "every Tier 1 and Tier 2 dossier verified, cross-reviewed and accepted") | State after this review |
|---|---|
| A dossier for each of the 20 Tier 1 products (D-081) | Met — 20 dossiers |
| Accepted | Met in substance: the six D-090 dossiers ACCEPTED (2) or ACCEPTED WITH CONDITIONS (4, Low / Medium wording and record items only); label-fix dossiers ACCEPTED; earlier dossiers per IR-05 (AND-001, AND-005, AND-006, DSK-008 ACCEPTED; DSK-001, DSK-007 with conditions; DSK-003 as documentation-only) |
| Verified by a named Verifier who is not the author | **Not met** — 7 Tier 1 dossiers have no Verifier (R-05); for the 13 that do, the Verifier is the correction author (R-01) |
| Cross-reviewed (§15) | Met — IR-03, IR-05 and this re-check of the D-090 corrections by an agent other than their authors |
| Audited counts honest | Met with the separate listing below |

**Steps to close:** (1) assign Verifiers to AND-001, AND-005, AND-006, DSK-001, DSK-003, DSK-007, DSK-008 (R-05) and record the R-01 decision; (2) apply R-02, R-03, R-04 (and R-06 in DSK-007) — small wording edits whose re-check under §15 can be a spot check by any agent other than the editor; (3) write the gate record with the lists below. Tier 2 dossiers are outside this review and are still needed for the full Phase 2 exit.

**Tier 1 audited applications (15 dossiers):** AND-001 ADM, AND-002 1DM / 1DM+ (APK evidence inadmissible under D-082(1) — counts on vendor class A / E sources only until the genuine app is read), AND-003 Download Navi (historical), AND-005 Turbo DM (short form), AND-006 FDM Android, DSK-001 IDM, DSK-002 JDownloader 2, DSK-004 XDM, DSK-005 Motrix, DSK-006 Persepolis, DSK-007 uGet (historical), DSK-008 aria2 (short form), ADJ-001 yt-dlp (+TEC-010), DSK-029 qBittorrent, DSK-221 Cat-Catch.

**Documentation-only dossiers (5; dossiers, not audited applications — D-082(3), D-086, D-087):** DSK-003 FDM desktop, AND-004 Download Accelerator Plus (Android), AND-007 Loader Droid, AND-050 Xunlei Android, DSK-009 EagleGet. Two of them (FDM desktop, Xunlei Android) are active products.

**Board-tracked gaps to carry in the gate record:**
- Full FDM desktop audit (DSK-003) before Wave 1 closes, if FDM desktop stays Tier 1.
- Genuine 1DM / 1DM+ evidence (DT-002 on the Play version or a genuine APK); until then the 1DM+ APK rows count toward nothing (D-082(1), D-088(5)).
- IDM trial-install decision (PM / sponsor) for DSK-001.

## Review record

| Reviewer | Date | Outcome | Deficiencies |
|---|---|---|---|
| IR-06 (fresh independent agent) | 2026-11-19 | D-090 dossiers: DSK-006, DSK-029 ACCEPTED; DSK-004, DSK-005, ADJ-001, DSK-221 ACCEPTED WITH CONDITIONS; 101 claims checked, 0 failed, 1 partial; all IR-05 findings for these dossiers closed; label-fix dossiers and template: findings closed. Phase 2 Tier 1 gate: not yet — closes on R-05 and the listed wording items | R-01…R-08 above |
