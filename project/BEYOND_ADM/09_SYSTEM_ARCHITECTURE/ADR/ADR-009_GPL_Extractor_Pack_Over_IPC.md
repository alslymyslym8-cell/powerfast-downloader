# ADR-009 — Site-specific extraction in a separate GPL "Extractor Pack" APK over a public IPC contract

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed (working decision D-076 (a)); legal sufficiency is a question for counsel · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §2.1, §3.12; BB-L §5 and "Business reading"; BC V51, D1, X9, C12; T6 lines 18–21, 354, 377; T7 §5.3 item 6. Limits: not legal advice. Whether a separate APK over IPC avoids GPL reach is unresolved [lawyer]. Nothing was prototyped (S12 pending).

**ملخص عربي.** الاستخراج الخاص بالمواقع (yt-dlp) يعيش في تطبيق منفصل اختياري مفتوح المصدر GPL-3.0 يُنزَّل من صفحة مستقلة. النواة المغلقة تتحدث معه عبر خدمة مربوطة بعقد عام منشور: «أعطني رابطاً ← أعيد قائمة صيغ بصيغة JSON». لا كود مشترك. البايتات ينزّلها محرك النواة. إن رفض المحامي هذا الفصل، يُبنى الـ pack من مكوّنات متساهلة فقط، والعقد نفسه لا يتغير.

## Context

- yt-dlp has about 1,900 extractors; every serious Android media downloader wraps it through youtubedl-android (T6 line 18).
- youtubedl-android is GPL-3.0 and its FFmpeg build is GPL-3.0; NewPipe Extractor GPL-3.0-or-later (BB-L).
- yt-dlp source and wheel are Unlicense; Chaquopy MIT; QuickJS-NG and Deno MIT (BB-L). A closed product is feasible for extraction if yt-dlp runs on a permissive Python runtime (BB-L "Business reading").
- Hamburg youtube-dl/Uberspace judgment is cited by BP §2.1 as a reason to keep site-specific extraction outside the core (legal reading, not verified here).
- Size: a 25 MB base APK target conflicts with bundling Python, a JS runtime and FFmpeg (BC M19).

## Options

| Option | For | Against |
|---|---|---|
| A. Whole app GPL-3.0, link youtubedl-android directly | No separation question; reuse Seal/YTDLnis patterns | Closes commercial options while the business model is undecided (BP §2.1) |
| **B. Closed core + optional GPL pack APK over documented IPC** | Core stays proprietary; full yt-dlp coverage available; base APK small; legal risk of site extraction outside the core | Separation sufficiency is for counsel; two packages to sign and keep keys for; extra install step, and under D-077 a second unverified app to install (advanced flow or ADB once verification applies) |
| C. Closed core, permissive extraction inside core (Chaquopy + yt-dlp source) | No GPL question | Base APK grows by Python + JS runtime; site-extraction legal risk inside the core |
| D. Proprietary extractor framework with a few site plug-ins | Full control | Highest maintenance; sites change weekly (T7 §5.3 item 6 (c)) |

## Decision

Option B, with Option C's component set as the ready fallback for the pack's contents (not for the core). Rules:

1. The contract is public and versioned (API_Specifications §3). Any third party may implement it.
2. No shared code or library between the APKs; DR8 in System_Architecture.
3. The core works fully without the pack. Generic HLS/DASH/progressive sniffing stays in the core (`media`).
4. The pack returns metadata and URLs; the core engine downloads bytes.
5. The core verifies the pack's signing certificate before binding (expected certificate digest), because cookies and headers may be handed to the pack; this is mapped to secure credential storage (§24; NFR-SAF-01; System_Architecture §9.0). The pack verifies the caller's certificate for the same reason on its side.
6. The pack is offered from a separate page with its source; a "store-safe" core build has no mention of the pack (BP §3.12).
7. Post-install code in the pack follows the platform rules (AD9): no native code from outside an installed APK; Python source updates checked by hash against the update manifest and stored read-only (ADR-010) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced offline-key-signed updates of the Python files).
8. The pack receives the proxy route for each request and must use it or refuse (ADR-019; API §3.3).

## Consequences

- Two signing keys and two package names to freeze and back up (BP §9.1; S13 key custody). No developer registration (D-077): once developer verification is enforced in a user's country (30 Sep 2026 in the first countries, globally in 2027, Google help 16561738), the pack, like the core, installs only through the advanced flow or ADB. The pack's install page carries the same instructions as the core (Release_Strategy §4).
- An IPC round-trip adds latency to the "paste link → formats" flow; budget in PEP §2.
- Cookies passed to the pack cross an app boundary; per-site consent required.

## Risks

| Risk | Mitigation |
|---|---|
| Counsel rejects separation | Permissive pack (Chaquopy + yt-dlp source + QuickJS-NG + own LGPL FFmpeg); contract unchanged |
| Another app presents itself as the pack and receives cookies | Certificate check on bind; signature-level permission where both are ours (NFR-SAF-01) |
| Contract drift between versions | Version negotiation; capability list (API §3.3) |
| Pack cannot be installed on a certified device after verification enforcement (D-077) | Accepted risk; core works fully without the pack (rule 3); advanced-flow / ADB help; revisit D-077 before the first public release |

## Evidence

BB-L §5 verified licence table and business reading; BC V51 (alternatives, referred to counsel); BC §7 D1; T6 lines 18–21, 354, 377; BP §2.1, §3.12; D-076 (a).

## Revisit when

S12 result and counsel's written opinion; the sponsor decides the business model.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Boundary added by the circumvention correction: the pack, like the core, never defeats an access control (NFR-LEG-03). No JavaScript challenge solver or PO-token provider ships in it (ADR-010 as corrected); the separation into a pack is a licence and liability measure, not a place where circumvention becomes acceptable. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-1, RT-OBJ-009 | "register" removed (D-077): keys are frozen and backed up only; the unverified-pack install path added as an accepted risk | D-077; Google help 16561738 |
| Circumvention | Correction log of the circumvention pass kept unchanged (Circumvention_Exclusions.md) | 07_FEASIBILITY |
| D-078 | Provisional marker on OD-2 replaced | D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |
