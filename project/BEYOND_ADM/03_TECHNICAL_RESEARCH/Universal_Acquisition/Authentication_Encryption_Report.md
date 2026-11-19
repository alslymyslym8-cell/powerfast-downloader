# Authentication and Encryption Report — compatibility (Download module, Wave 1 fast track)

| Field | Value |
|---|---|
| Phase | 2 — Technical research (fast track D-075, download module only) |
| Owner role | UA-4 (Universal Acquisition README deliverable 4; Research_Standards §24 items "secure credential storage", "safe network connections", "authentication compatibility") |
| Date | 2026-11-18 |
| Status | DRAFT — fast track D-075, not yet reviewed |
| Inputs used | `team5_protocols.md` rows 104–107, 117, 120, 153, 167, 175–182, 194 (T5); `team6_media_capture.md` A44–A50, C11–C13 (T6); `team7_platform_tech.md` §3.3 items 7–9, §6.1 (T7); `board_B_review.md` §2.2, §5 (BB, BB-L); `board_C_review.md` V17, V19, M14 (BC); baseline rows A-0264, A-0266, A-0267, A-0283–A-0291, A-0432, R-0048–R-0052; FR-039, FR-040, FR-041, FR-066, FR-117, FR-271, FR-273; NFR-SAF-01, NFR-SAF-02, NFR-SAF-03; `System_Architecture.md` §9.1, §9.2, §9.6 (SA); ADR-009, ADR-013, ADR-014, ADR-019; Decision_Log D-078 (OD-7 rule CR-1 approved); Conscrypt and Apache Commons Net repository pages (fetched 2026-11-18 for licence) |
| Limits | **Compatibility only.** No threat model, no attack analysis, no security architecture: dedicated security research is DEFERRED (Research_Standards §25). No authentication flow was tested. RFC 8252 / RFC 8628 content is as recorded in baseline rows R-0048–R-0050 (sources accessed 2026-11-18 by the requirements team), not re-read here. No code. |

**ملخص عربي.** هذا التقرير يجيب عن سؤال واحد: ما طرق تسجيل الدخول والتشفير التي تستعملها المواقع والخوادم فعلاً، وكيف يتوافق معها التطبيق؟ لا يحتوي نموذج تهديدات (مؤجل بقرار صاحب المشروع). الخلاصة: Basic و Digest تُدعمان عبر OkHttp مع كود إضافي لـ Digest، و NTLM قليل الاستعمال على الهاتف ولم نجد له مكتبة HTTP موثقة فيبقى مقيّداً؛ الكوكيز تأتي من المتصفح المدمج بموافقة لكل موقع، أو من ملف كوكيز، أو من نية المشاركة؛ رموز Bearer ومفاتيح API تُرسل فقط للمضيف نفسه ولا تُمرَّر بعد إعادة التوجيه لمضيف آخر؛ OAuth 2.0 للتخزين السحابي عبر متصفح خارجي مع PKCE إلزامي (مكتبة AppAuth-Android، ترخيص Apache-2.0)؛ التحقق من شهادات TLS مفعّل دائماً بلا مفتاح عام لتعطيله. كل الأسرار تُحفظ وفق القاعدة CR-1 التي اعتمدها صاحب المشروع (D-078): مشفّرة بمفتاح في Android Keystore، لا تدخل النسخ الاحتياطي التلقائي، ولا تظهر في أي تصدير إلا إذا اختار المستخدم ذلك ووضع كلمة مرور للتصدير.

---

## 1. Four things kept apart (Research_Standards §8)

| Thing | Meaning in this report | Section |
|---|---|---|
| Encrypted connection | TLS on HTTP, FTP, SMTP-style protocols; SSH for SFTP | §6 |
| Authenticated resource | A resource the user may fetch with their own credentials, cookies or tokens | §2–§5 |
| Encrypted file | A file encrypted at rest whose key is served openly to authorised clients (HLS AES-128) or held by the user (MEGA link key, password-protected archive) | §8 |
| DRM-protected content | Widevine / PlayReady / FairPlay | Not supported; detected and refused (Media_Acquisition_Specification §8) |

## 2. HTTP authentication schemes

| Scheme | Seen in (baseline) | Android / library support | Product handling | Release | Evidence |
|---|---|---|---|---|---|
| **Basic** | A-0283, A-0284, A-0286 (without password), A-0287 (global and URI credentials) | OkHttp `Authenticator` answers a 401 challenge; preemptive header possible through an interceptor | `protocol-http` authenticator; credential from the vault scoped by host or URL prefix; URI-embedded credentials (`user:pass@host`) are moved into the vault at intake and stripped from the stored URL | R2 (FR-041) | T5 row 105; SA §9.6 |
| **Digest** | A-0285 (IDM, Neat, libcurl) | OkHttp `Authenticator` is the hook; Digest calculation needs add-on code (UNVERIFIED in T5). A third-party Digest module for OkHttp exists [K]; licence and maintenance **NOT INVESTIGATED** | Implement or adopt after licence check; FR-041 acceptance names Digest reference endpoints | R2 | T5 row 105 |
| **Bearer** / custom token headers | `Authorization` from intents (ADM reads it, team1 A517); OCI registries (T5 153) | Header on the request | Per task or site profile; sent only to the host it was scoped to (§4) | R1 intake / R2 profiles | SA §9.6; API §4.3 |
| **NTLM** | A-0285 (IDM, XDM, Neat) | Not in OkHttp core [K]; no Android HTTP-NTLM library verified; smbj implements NTLM **for SMB**, not HTTP (T5 120) | Restricted: not planned for R1–R2; A-0285 is T2 medium | Not scheduled | T5 rows 105, 120; baseline A-0285 note "little use on mobile" |
| **Negotiate / Kerberos** | A-0285 | No Android client path found | Not planned | — | baseline A-0285 |
| `netrc` file | A-0288 | Plain file parse | Imported once into the vault; the file itself is not kept (rule CR-1 forbids plain-text secrets) | R2 (FR-041) | baseline A-0288 |
| 401/403 detection and prompt | A-0290 | Response classification | 401/403 → `AUTH_REQUIRED` → NEEDS_USER with a login prompt; 410 → `LINK_EXPIRED` (SA §8.2 row 9) | R2 (FR-041) | SA §8.2 |
| Site login with 2FA | A-0291 | Site-specific; only through the Extractor Pack (yt-dlp options) or a WebView login | Pack / WebView | R4 | baseline A-0291 |

## 3. Cookies and sessions

| # | Source of cookies | Handling | Evidence |
|---|---|---|---|
| CK-1 | Built-in browser login (WebView `CookieManager`) | Cookies cross from `:browser` to the main process only for a named origin, with per-site consent stored; the fetch uses the same user agent as the login (Cloudflare) | ADR-008; T6 C11, C12 |
| CK-2 | Intent extras (`{pkg}.extra.COOKIES`, ADM `Cookie` header, 1DM `extra_cookies`) | Accepted and stored as a credential (CR-1) | API §4.2–4.4 |
| CK-3 | Netscape cookie file import/export (FR-040) | Import parses into the vault; **export of cookies is an export of secrets** and falls under CR-1 (opt-in plus export password). Warn that a full export exposes every site's session (T6 C12) | T6 A44, C12; FR-040 |
| CK-4 | Cookies from another installed browser | Impossible (app sandbox; A-0281 infeasible) | T6 A45 |
| CK-5 | Cookies handed to the Extractor Pack | Only for the requested origin, with consent, after the pack's signing certificate is checked | ADR-009 rule 5; API §3.2 |
| CK-6 | Redirect rule | A cookie is never sent to a different host after a redirect unless the cookie's domain matches | SA §9.6 |
| CK-7 | Session expiry | A 401/403 mid-download moves the task to NEEDS_USER (re-login in the browser) or calls the pack's `refresh`; bytes already verified are kept | SA §8.2 row 9, §8.4 step 9 |
| CK-8 | Incognito | Separate WebView profile if S5 shows support, otherwise cleared on exit; incognito cookies are never stored in the vault | ADR-008; FR-117 |

## 4. Bearer tokens, API keys and signed URLs

| # | Rule | Evidence |
|---|---|---|
| TK-1 | A token or API key is stored per site profile in the vault (CR-1) and attached only to requests to the host it is scoped to. | SA §9.1, §9.6 |
| TK-2 | `Authorization` is **not** forwarded across hosts on redirect. The OCI distribution rule says so explicitly (T5 153); OneDrive's `/content` returns 302 to a short-lived pre-authenticated URL that must be fetched with Range and **without** the `Authorization` header (T5 167). | T5 rows 153, 167 |
| TK-3 | Signed, expiring URLs (S3 presigned, CDN tokens): expiry is recorded (`Source.expiresAt`); an expired URL triggers re-capture from the page or pack `refresh`. A presigned URL may expire earlier than its stated lifetime because the signing credentials expire first; the client can only warn (R-0052). | SA §9.6; FR-317; R-0052 |
| TK-4 | Private API tokens of debrid or cloud services are never embedded in the public APK. | T5 row 180 |
| TK-5 | Rate limits are part of compatibility: Real-Debrid 250 requests/min; AllDebrid 12/s and 600/min (verified by Board B). | BB §2.2 rows 18, 19 |
| TK-6 | The local RPC server (ADR-013) uses a mandatory secret token (`token:SECRET`, aria2 style), off by default, loopback by default. | ADR-013 |

## 5. OAuth 2.0 for cloud downloads

Scope note: cloud and hoster integrations are outside Wave 1 depth (`hosters`, OD-8 deferred, approved by D-078). FR-066 (Google Drive, Dropbox, MEGA) is R4; FR-041's OAuth rows are R2. This section fixes the compatibility rules those FRs will need.

| # | Rule | Evidence |
|---|---|---|
| OA-1 | Native-app pattern: external user agent (Custom Tabs or the system browser), never an embedded WebView for the provider login; PKCE mandatory for public clients. | R-0048 (RFC 8252 §5, §6, §8.1, §8.12 as recorded); FR-041 |
| OA-2 | Redirect URI: reverse-domain private-use scheme (for example `com.example.app:/oauth2redirect`) or a claimed https link (Android App Links need a domain we control and `assetlinks.json`); loopback is for desktop. | R-0049 (RFC 8252 §7.1–7.3 as recorded) |
| OA-3 | Device authorization grant for providers and form factors without a good browser (TV, remote setups): poll at the stated interval (5 s if absent), `slow_down` adds 5 s, `authorization_pending` means keep polling, stop at `expires_in`. | R-0050 (RFC 8628 as recorded) |
| OA-4 | Library: AppAuth-Android, Apache-2.0 (licence verified by Board B). | BB-L; BB §7 row 194 |
| OA-5 | Each provider needs its own app registration (client ID). Google Drive broad scopes may require Google app verification; flow for a non-Play APK UNVERIFIED. MSAL use for OneDrive UNVERIFIED; generic PKCE works with Microsoft Graph per T5. | T5 rows 164, 167, 194 |
| OA-6 | Debrid device flows: Real-Debrid OAuth2 device flow (open-source variant issuing per-user credentials); AllDebrid PIN flow with new-location verification (`AUTH_BLOCKED`); Premiumize device code and PKCE. | T5 row 180; BB §2.2 rows 18–20 |
| OA-7 | Refresh tokens and access tokens are credentials under CR-1; access tokens are never logged; a refresh failure moves dependent tasks to NEEDS_USER. | NFR-SAF-01; SA §9.1 |
| OA-8 | Provider registration interacts with D-077 only indirectly: OAuth app registration with Google is a separate Google Cloud project and does not require Android developer verification [K]; whether Google restricts OAuth clients for unregistered Android packages is UNKNOWN. | Android_APIs/Version_Changes.md §4.2 |

## 6. TLS validation and encrypted connections

| # | Rule | Evidence |
|---|---|---|
| TL-1 | Platform trust store with Network Security Config; user-added CAs not trusted by default; a user-chosen custom CA or client certificate is a per-site setting (FR-273). | SA §9.2; T7 §3.3 item 9 |
| TL-2 | Certificate validation always on. No global "ignore certificate errors" switch; a per-download "allow this server once" exists with a warning naming the problem, recorded on the Source and shown in details. FR-273's "Ignore SSL certificate errors" row is satisfied only in this per-download form. | SA §9.2; NFR-SAF-02 |
| TL-3 | Cleartext `http` is allowed for downloads (many mirrors are http) but warned; an https→http redirect is not followed silently (NEEDS_USER). Android 17 deprecates `usesCleartextTraffic`, so cleartext permission must be expressed in the Network Security Config. | SA §9.2; BC V16 |
| TL-4 | TLS 1.0/1.1 are not usable through the platform stack at target 35; there is no legacy-TLS lane. | BC V19; SA AD14 |
| TL-5 | Target 37: Certificate Transparency on by default; ECH where the stack supports it. Servers with private CAs or self-signed certificates must be re-checked before moving to target 37. | BC V17 |
| TL-6 | mTLS (A-0264, FR-039): client certificates from Android `KeyChain`, presented only to the hosts they are assigned to. | baseline A-0264; FR-039 criterion |
| TL-7 | "Own TLS 1.3 stack for old Android" (A-0267, FR-039): with minSdk 26, devices on Android 8–9 lack platform TLS 1.3 [K]. Conscrypt (Apache-2.0, supports API 21+, per its repository page fetched 2026-11-18) is the usual route; bundling it adds native code subject to the 16 KB rule. Whether TLS 1.3 is needed by real servers for Android 8–9 users is UNKNOWN; size cost NOT INVESTIGATED. | Conscrypt repository page; BB-L does not list Conscrypt |
| TL-8 | Browser TLS-fingerprint imitation (A-0266): **restricted or infeasible — not a compatibility item** (circumvention correction 2026-11-18). Imitating a browser's TLS fingerprint (curl-impersonate / uTLS-style stack) exists to pass anti-bot checks that sites use to decide who may access them, so it is access-control circumvention (Research_Standards §8, §23). The row is EXCLUDED and removed from FR-039; every handshake carries the stack's own fingerprint (NFR-LEG-03). Compatibility boundary: a standard User-Agent string and the user's own cookies remain allowed (FR §4 X-8). | baseline A-0266; T6 A41; FR-039 refusal rule |
| TL-9 | SFTP: host-key verification (`known_hosts`-style pinning per server, A-0167), password, public-key and keyboard-interactive auth; sshj ≥ 0.38.0 for the Terrapin fix; sshj 0.40.0 Apache-2.0 (verified). Keys stored in the vault. | T5 row 117; BB §2.2 row 14, §3 item 15 |
| TL-10 | FTPS explicit and implicit TLS through Apache Commons Net `FTPSClient` (Apache-2.0, verified on the repository page 2026-11-18). Same validation rules as TL-1/TL-2. | T5 row 116 |
| TL-11 | SMB2/3 signing and sealing, NTLM/SPNEGO via smbj (Apache-2.0, licence header). | T5 row 120; BB-L |
| TL-12 | Local RPC in LAN mode: optional TLS with a self-generated certificate whose fingerprint is shown. | ADR-013 |

## 7. Credential storage — rule CR-1 (approved: OD-7, D-078)

Rule CR-1, as written identically in NFR-SAF-01, SA §9.1 and Database_Design §4.6: credentials (passwords, tokens, cookies) never enter Android auto-backup or device-to-device transfer and never appear in plain text in any export; a user-initiated export includes them only when the user opts in ("include passwords") and sets an export password, which encrypts them (key derived from that password; restoring asks for it); restoring any other backup marks credentials "needs re-entry".

Compatibility consequences for each credential type:

| Credential type | Stored as | Export (FR-258, FR-262, FR-265, FR-271, FR-356) | Notes |
|---|---|---|---|
| Site password (Basic/Digest/FTP/SFTP/SMB/WebDAV) | AES-GCM ciphertext under a Keystore key; `credential` row holds ciphertext and key alias only | Only with opt-in + export password | SA §9.1; Database_Design §4.6 |
| SFTP private key | Same | Same | TL-9 |
| Proxy credentials (HTTP, SOCKS5) | Same (credential type PROXY) | Same | ADR-019 item 6 |
| Cookies kept for a site profile | Same | Same; cookie-file export (FR-040) is an export of secrets | CK-3 |
| OAuth refresh/access tokens; debrid API tokens | Same | Same | OA-7 |
| Intent-supplied `Cookie` / `Authorization` | Same, scoped to the task | Same | API §4.3 |
| RPC secret token (our own server) | Shown once; stored as a credential | Same | ADR-013 |

Platform rules that shape the vault:

- One Keystore key per purpose, never one per credential: target 37 caps Keystore at 50,000 keys per app (T7 §6.1; SA §9.1).
- Keys bound to biometrics are invalidated when biometrics change; downloads never depend on such keys, only the optional locked vault does (SA §9.1).
- Secrets never appear in logs, event messages, diagnostic bundles or crash reports; redaction happens in `diagnostics` (ADR-014).
- Jetpack Security deprecation is UNVERIFIED (T7 §6.1 [K]) and is not the reason for using Keystore directly (SA §9.1).

## 8. Encrypted files the product meets (compatibility)

| Case | Product behaviour | Evidence |
|---|---|---|
| HLS AES-128 clear-key | Decrypt with the served key (`javax.crypto`) | T6 B03; Media_Acquisition_Specification MF-3 |
| MEGA public links (file key in the URL fragment, client-side AES decryption) | R4 (FR-066); MEGA SDK is BSD 2-clause with Java bindings, needs Android 9 per its README (BB-L, BB §3 item 18); cipher details UNVERIFIED | T5 row 170; BB-L |
| Password-protected archives (password list) | Archive extraction step; passwords stored as credentials | T6 E29 |
| DRM | Refused | Media_Acquisition_Specification §8 |

## 9. Export-control note (not researched)

Board C recorded a recollection that open-source encryption software has a notification-based exemption under US export rules while closed binaries are treated differently, and asked counsel to confirm (BC M14). Not researched here; listed for the Legal Restrictions Report.

## 10. Proposed changes (for Phases 8–10; not edited here)

- **A-1** FR-273 acceptance: state that "Ignore SSL certificate errors" is satisfied only by the per-download "allow once" form (TL-2), so the FR and SA §9.2 cannot be read as conflicting.
- **A-2** FR-040 acceptance: cookie-file export falls under CR-1 (opt-in and export password), because cookies are credentials under NFR-SAF-01.
- **A-3** FR-041: add "netrc and URI-embedded credentials are imported into the vault; no plain-text credential file is kept".
- **A-4** FR-039 "Own TLS 1.3 stack for old Android": add the size and 16 KB cost of Conscrypt and a measured need (share of target users on Android 8–9, BC M20) before it is built.
- **A-5** NTLM/Negotiate (A-0285): record as restricted (no verified Android HTTP library) at the full-baseline re-run.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- TL-8 reclassified: TLS-fingerprint imitation is access-control circumvention, not compatibility (F-05). Debrid items TK-4, TK-5, OA-6 stay as research record; debrid hoster-link unlocking is EXCLUDED and the remaining debrid rows are held for legal review. Register: `07_FEASIBILITY/Circumvention_Exclusions.md`.
