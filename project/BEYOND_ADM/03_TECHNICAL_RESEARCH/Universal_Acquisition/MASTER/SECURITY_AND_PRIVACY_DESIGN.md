# Security and Privacy Design — Universal Acquisition

| Field | Value |
|---|---|
| Directive | §16 (19 items + 4 rules), §1 rules 17–20, §2.3 last rule, §3.13, §3.18, §6.1 last rules, §12.3 last rule, §20.3 item 37, §24 item 18; AR-09 (privacy safeguards in observability) |
| Scope note | Dedicated security research is DEFERRED (Research_Standards §25, Directive Part 6). This document covers only the safety properties the acquisition platform needs to work safely, mapped to the six essential considerations of Research_Standards §24 and to NFR-SAF-01…06, NFR-PRIV-*, NFR-LEG-*. It is a design, not a security audit or threat model |
| Builds on | `System_Architecture.md` §9 (essential safety items; §9.0 control map, §9.2 TLS, §9.3 archive limits, §9.5 single filename sanitiser), D-093 (BD-06 safety coverage check), ADR-012 (plug-in isolation), ADR-014 (crash reports without telemetry), ADR-019 (proxy), `Authentication_Encryption_Report.md`, `07_FEASIBILITY/Circumvention_Exclusions.md` |
| Date / status | 2026-11-19 — DRAFT, NOT INDEPENDENTLY VERIFIED |

**ملخص عربي.** نغطي هنا متطلبات §16 فقط بالقدر اللازم لعمل المنصة بأمان، ضمن البنود الستة الأساسية: التحقق من TLS والشهادات دون أي تجاوز صامت، معالجة التحويلات بأمان مع حماية SSRF، منع الخروج من مجلد الحفظ وتنقية أسماء الملفات، حدود فك الأرشيف وقنابل ZIP، عدم تشغيل أي ملف تلقائياً، حماية الرموز والكوكيز في Keystore، حجب البيانات الحساسة من السجلات والتقارير، وحدود الذاكرة والتخزين. الجزء المختبر حالياً (JVM): منع الخروج من المجلد، إزالة محارف التحكم وbidi، حجب الترويسات السرية، رفض حقن الترويسات، البروكسي الذي يفشل مغلقاً.

## 1. §16 items → control → state

| §16 item | Control | Where | State |
|---|---|---|---|
| Secure TLS validation; certificate validation | Platform trust store; no global bypass; only "allow this server once, for this download" in R1a, per-site exception S-0102 in R2 with fingerprint (D-093 (1)); TLS 1.0/1.1 refused at target 35 (AD14) | SA §9.2; NFR-SAF-02; A-0261, A-0262 | design; HTTPS paths use platform TLS in the engine |
| Safe redirect handling | redirect chain limit and record, credentials not forwarded across hosts, https→http not silent | A-0134, R-0016; `:discovery` UrlResolverTest.redirectsAndDowngrade | JVM-tested (discovery) |
| SSRF protection | links from other apps, pages and plug-ins cannot reach loopback, link-local or private ranges without an explicit one-time user choice; re-check after every redirect and DNS answer | proposed S-0154, TC-01233 | NEW |
| Path traversal protection; filename sanitisation | single sanitiser for Content-Disposition, URL names, torrent and Metalink lists, archive entries: no `../`, absolute paths, device names, control/bidi characters; 255-byte limit keeping the extension (D-093 (2), NFR-RTL-08) | r1a-engine FileNamesTest; r1b-torrent `hostile paths stay inside the save folder`; `:discovery` ContentDispositionTest.pathTraversalIsStripped | JVM-tested; TC-01147…TC-01149 planned |
| Archive extraction limits; ZIP-bomb protection | default limits on expanded size, entry count, compression ratio, nesting depth, directory depth, free-space margin; partial output deleted; one-archive override after warning (SA §9.3, D-093 (2)) | NFR-SAF-06; ARCHIVE registry `safe_extraction_requirements` | design (R3) |
| Malicious file precautions | never auto-open or auto-run; warn on executable, script, macro (docm/xlsm) and double/bidi-spoofed extensions; packages never installed without user confirmation (B-0587); APK signature shown | proposed S-0155; NFR-SAF-04 | design; scanner/VirusTotal rows DEFERRED (§25) |
| Authentication token protection; secure cookie storage | Keystore-wrapped credential vault; cookies per origin with consent; tokens never in URLs written to logs | SA §9.1; NFR-SAF-01; NFR-PRIV-05 | design |
| Sensitive log redaction | redact Cookie, Authorization, Proxy-Authorization, Set-Cookie, signed query parameters (X-Amz-*, sig, token, Expires…), tracker passkeys, magnet `tr` passkeys, user names in paths; same rule for logs, diagnostic bundles, unknown-resource reports and crash reports (ADR-014) | proposed S-0156; `:discovery` RedactionTest; `:browser` BrowserRulesTest.redaction; r1a-engine secretHeadersAreRecognised | JVM-tested in three modules; TC-01232 planned |
| Permission isolation | processes `:browser`, `:media`, `:sandbox` (isolatedProcess, no network/file access) and the separate Extractor Pack UID (SA §6, ADR-012); untrusted adapters see redacted evidence (`:discovery` untrustedAdaptersSeeRedactedEvidence) | SA §6; ADR-012 | partly JVM-tested |
| Safe temporary file management; resource cleanup | parts and quarantine in app-private storage; temp-file manager; delete on cancel; MediaStore `IS_PENDING` until verified | C-0290, C-0294; ADR-006 | design |
| Checksum validation | MD5/SHA-1/SHA-256/SHA-512 expected-hash checks; Metalink and torrent piece hashes | A-0093…A-0095; Checksums.kt | JVM-tested |
| Network timeout policies | connect/read timeouts, speed-floor watchdog | A-0076, A-0077; OT4 | JVM-tested |
| Memory limits; storage limits | bounded reads for every detector (signature offsets ≤ 64 KiB, manifest size caps, XML without external entities/doctype — `:streams-core` doctypeRefused), per-process memory budgets (PEP §3); free-space pre-flight and pause | proposed S-0157; NFR-STO-01 | partly JVM-tested |

The four rules of §16 ("never disable certificate validation", "never execute downloaded files automatically", "never extract without path and resource-limit validation", "respect access controls, copyright, authorisation and DRM") are NFR-SAF-02, NFR-SAF-04, NFR-SAF-06 and X-8 / NFR-LEG-01 / NFR-LEG-03 respectively.

## 2. Privacy rules for acquisition data

No analytics or advertising SDK (NFR-PRIV-01/02); crash reports opt-in, redacted, no device IDs (NFR-PRIV-03, ADR-014); history, cookies and credentials stay on the device (NFR-PRIV-05); incognito leaves nothing (NFR-PRIV-07); a configured proxy is never bypassed by any transport, including DNS (NFR-PRIV-08; OT-3 shows 0 local DNS resolutions for HTTP; torrent sets `proxy_hostnames`); CMCD client data is not sent by default (STREAMING registry); medical and EXIF metadata are shown locally and never uploaded (SPECIALIZED registry).

## 3. Access-control boundary (binding)

Circumvention_Exclusions.md classes stay binding: class (a) is never product functionality (DRM decryption, key extraction, captcha/challenge solving, PO tokens, debrid unlocking, fake client identity, IP reconnect to reset limits); class (b) keeps the user's own sessions, standard user agents, manual captchas and clear-key AES-128 HLS with the playlist's key URI; class (c) waits for counsel. Plug-ins may not add circumvention (ADR-012 T2 row).
