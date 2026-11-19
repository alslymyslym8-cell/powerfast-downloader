# ADR-015 — Self-updater: update manifest over TLS, hash check, `PackageInstaller` session, metered-aware

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — Board ruling D-093 (2026-11-19): item 3 gains the updater's own same-key check (RTF-0006, D-085) and the S15 confirmation of the platform signer rule; N-111 consequence corrected (see the last correction log). Earlier: DRAFT — aligned after correction round 1 (alignment team, OD-4). Revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, pending S15; signed-manifest chain removed (review F-8; OD-4 option (a), approved by sponsor ruling D-078) · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) then carried (correction round 2) the marker "provisional — overnight decision OD-n awaiting the sponsor" [sync pass 2026-11-18 evening: those markers now read "approved by sponsor ruling D-078"; OD-5 stays open] with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §3.2 module 18, §9.1, §9.2, §9.4, §9.6; BC V27–V33, M17; T7 §4; FR-294 (C-0473, C-0475 updater criteria), FR-302 (C-0514, C-0515), FR-303 (C9 distribution); D-077 (no Google developer registration); RT-OBJ-009; Google help page 16561738 (re-read 2026-11-18); NFR-COMP-06, NFR-SAF-02, NFR-SAF-05; review F-8. Limits: conditions for silent update on Android 14–17 are UNKNOWN (S15); interaction with developer verification's advanced flow documented only from Google's FAQ. The file name keeps "Signed_Manifest" so that links do not break; the signed manifest itself is no longer part of the decision.

**ملخص عربي.** التطبيق يُوزَّع خارج Play أولاً، فيحتاج محدِّثاً ذاتياً. نجلب ملف التحديث عبر TLS بتحقق كامل من الشهادة، ونتحقق أن بصمة SHA-256 للـ APK المنزَّل تطابق ما في الملف، ثم نثبّت عبر `PackageInstaller` بعد موافقة المستخدم. لا تنزيل تلقائي على شبكة محدودة، ونعرض الحجم قبل التنزيل. حُذف في جولة التصحيح الأولى توقيع الـ manifest بمفتاح offline والمفاتيح المثبَّتة وتدويرها، لأنها عمل «سلسلة توريد» مؤجل بقرار صاحب المشروع (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a manifest signed with an offline key, pinned keys and rotation)؛ وقد اعتمد الراعي القرار OD-4 بالقرار D-078. وبسبب قرار الراعي D-077 (عدم التسجيل لدى Google) قد يرفض النظام تثبيت التحديث بعد فرض التحقق من المطوّر؛ عندها يعرض المحدِّث السبب ويقترح صفحة التنزيل وخطوات «المسار المتقدم» و ADB (البند 9).

## Context

- Direct APK is the initial distribution assumption (Research_Standards §12, D-012; channel strategy open until Phase 7, review F-15); GitHub Releases and own site first (BP §9.2).
- **No developer registration (D-077, sponsor, 17:46).** The app is distributed without a verified developer identity. Google: apps from developers who have not completed verification "will be unavailable for new installation" on certified devices in applicable countries from 30 Sep 2026 (Indonesia, Singapore, Thailand on the fetched page; team7 §4 and the sponsor's brief add Brazil — conflict open, RT-OBJ-019), and verification "will be expanded globally for all apps on certified Android devices in 2027"; advanced users can install through an "advanced flow" after "acknowledging the potential risks and completing a one-time setup"; ADB installs remain possible; a free limited-distribution account reaches up to 20 devices without ID (support.google.com/android-developer-console/answer/16561738, re-read 2026-11-18). How updates behave for unverified apps is not on that page; BC V33 / team7 §4 say updates fail when the advanced flow is off [K, not re-verified]. The signing key must still be generated, frozen and backed up: Android refuses an update signed by another key, and a later registration (if D-077 is revisited) needs proof of the key (BC V32).
- Yemen users often pay per megabyte; updater size matters; offline phone-to-phone hand-over was missing from Team 7 (BC M17).
- FR-294 acceptance [C-0473, C-0475]: "The updater checks only when the user enabled it, shows the change list, installs only APKs signed with the release key and refuses downgrades". FR-302 [C-0514]: when an update source is unreachable the app names an alternative official source; [C-0515]: "Rate this app" opens the listing of the install channel or is hidden when there is none — under D-077 there is no Play listing, so the link is hidden in the direct-APK build (no `market://` link). (The earlier text attributed the updater criterion to FR-302; corrected, review C-6.)

## Options

| Option | For | Against |
|---|---|---|
| A. No updater; users re-download | No `REQUEST_INSTALL_PACKAGES` | Users stay on old, broken versions |
| B. Rely on stores only (Play, F-Droid, Obtainium) | No own infrastructure | Closed core cannot use main F-Droid; Play needs a developer account, which D-077 rules out for now |
| **C. Own updater: manifest over TLS + APK hash check + `PackageInstaller` session; stores where possible** | Works for sideloaded users; control of rollout | Infrastructure; Play Protect may flag apps that install APKs |
| D. Silent install via Shizuku/root | Seamless | Needs Shizuku or root, which few users have; niche (overnight decision OD-2, approved by sponsor ruling D-078; it replaced the wording "needs a security decision (full build plan §9.3 item 7)") |

## Decision

Option C.

1. Manifest fetched over TLS from our domain and mirrors, with full certificate validation on the platform trust store (NFR-SAF-02). No endpoint pinning. (overnight decision OD-2, approved by sponsor ruling D-078; it replaced pinning of the update endpoints)
2. Versions only move forward; staged rollout percentages; a "halt" flag for a bad release.
3. Before install: the SHA-256 of the downloaded APK must equal the manifest entry (file integrity, §24; NFR-SAF-05). The platform itself requires an update to carry the installed app's signing certificate and, for a normal install, a version not lower than the installed one [K: platform behaviour, not re-read in our sources]; together with item 2 this is how FR-294's "release key, no downgrade" criterion is met. **Board ruling D-093 (2026-11-19), BD-06 F-9:** (a) the updater does not rely on that platform rule alone: before opening the installer it compares the signing certificate of the downloaded APK with that of the installed copy and refuses a mismatch (RTF-0006 in the D-085 form: this product's own updates only; no check of other apps, no judgement of other software); (b) the platform rule itself is to be confirmed on devices by spike S15 (`SPIKES/DEVICE_SPIKE_REQUESTS.md`: install a same-key update, a foreign-key APK and a lower version on Android 14–17 and record the installer result); until S15 reports, the [K] note stands and check (a) carries the criterion. Test: TC-00567.
4. Install through a `PackageInstaller` session so we are installer of record; silent update where Android allows (conditions UNKNOWN, S15), otherwise the standard dialog. The user confirms every install (FR-294).
5. Metered networks: no automatic download; size and estimated cost shown first; delta updates where possible; T1 rule updates separate and small.
6. Offline phone-to-phone update: a received APK is checked the same way (hash from a manifest the user also received, platform signer rule); developer verification and the advanced flow apply on the receiving phone (BC M17). Phone-to-phone hand-over as a feature is N-106 (FR-323, R5), architecture deferred.
7. `REQUEST_INSTALL_PACKAGES` requested in context, for self-update and user-confirmed APK installs only.
8. The same downloader (`engine-core`) fetches updates, so updates resume like any download, take the user's proxy (ADR-019) and are counted in the byte ledger.
9. **Refused-update fallback (D-077, RT-OBJ-009 resolution 3).** When the platform refuses the install (session status failure, installer blocked because the developer is unverified or the advanced flow is off, signer mismatch) the updater does not retry silently. It keeps the verified APK, shows a plain message with the reason code, and offers: (a) open the official download page; (b) the advanced-flow instructions; (c) for technical users, the ADB install instructions. The same screen is reachable from Settings → About. The behaviour is tested on a certified device once the global flow exists (device-test request DT-UPD-1, R1 exit condition in Development_Roadmap).

Removed in correction round 1 (System_Architecture §9.7 items 5–6): manifest signed with an offline key, two public keys pinned in the app with a rotation plan, pinning of the update endpoints. Origin: BP §9.1 "other keys" row and the full build plan §9.3, excluded at the sponsor's request. Open decision OD-4 was resolved overnight by the alignment team and approved by sponsor ruling D-078: option (a), no signed manifest; integrity rests on TLS, the SHA-256 match and Android's own APK signature check on install; NFR-COMP-06 now says so (`PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-4). (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys)

## Consequences

- Keys to manage: app signing key and Extractor Pack key (BP §9.1; S13 is now a key-custody check — generate, freeze, back up — with no registration, D-077). The build plan's other keys (manifest, plug-in repository) are not needed by this design; its licence key is OUT OF CURRENT SCOPE (payment).
- An "is this copy authentic" screen (BP §9.4) is N-111: FR-324, P1, R2 (D-083 (1): hash and same-key check only), with its home in `updater` (System_Architecture §13.1); TC-01117. *(Board ruling D-093, BD-06 F-10; the earlier text "FR-324, R5, architecture deferred" predated D-083 (1).)*
- Without a signed manifest, the integrity of an update rests on TLS to our domain and the platform signer rule (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys).

## Risks

| Risk | Mitigation |
|---|---|
| Update domain or mirror serves a wrong manifest | TLS validation; hash check; platform signer rule refuses an APK with another signer; OD-4 for a signed manifest |
| Play Protect flags self-installing apps | Clear user-initiated flow; document in help |
| Unverified developer after enforcement (30 Sep 2026 in the first countries; global in 2027): new installs blocked on certified devices; updates may fail when the advanced flow is off | Accepted risk under D-077. Fallback item 9; first-run and help pages explain the advanced flow and ADB; testers through a free limited-distribution account (≤ 20 devices) where useful; key generated and backed up so registration stays possible; dated revisit of D-077 before the first public release (Release_Strategy RS-D3) |

## Evidence

BP §9.1, §9.2, §9.4, §9.6; BC V27–V33, M17; T7 §4; Research_Standards §12; FR-302; NFR-COMP-06, NFR-SAF-02, NFR-SAF-05.

## Revisit when

S15 result; global developer-verification date published; the sponsor revisits D-077 (registration); a refused-update test on a certified device (DT-UPD-1).

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| C-1, RT-OBJ-009 | D-077 applied: no registration; Context rewritten from the Google page (re-read); risk row now an accepted risk with fallbacks; "register package name early" removed | D-077; Google help 16561738 |
| RT-OBJ-009 (3) | New decision item 9: refused-update fallback (download page, advanced flow, ADB instructions) | RT-OBJ-009 |
| C-6 (FR-302) | Updater criterion re-attributed to FR-294 (C-0473, C-0475); FR-302 C-0515 "Rate this app" hidden in the direct-APK build (no `market://` link) | Functional_Requirements FR-294, FR-302 |
| RT-OBJ-019 | Country list: three on the fetched page, Brazil per team7 §4 and the brief; conflict left open | Google page; team7 §4 |
| D-078 | Provisional markers on OD-2 and OD-4 replaced by "approved by sponsor ruling D-078" | D-078 |

## Correction log — sync pass (PM with the Chief Architect, 2026-11-18, evening)

| Change | Where |
|---|---|
| Header sentence that said the file "now carries" the provisional overnight-decision marker annotated: the markers were replaced by "approved by sponsor ruling D-078" in correction round 3; OD-5 open | Header |

## Correction log — Board ruling D-093 (2026-11-19) (Chief Architect with the PR owner and the QA lead)

| Change | Where | BD-06 fix |
|---|---|---|
| Updater's own same-key check before the installer (RTF-0006, D-085 form); S15 named as the device confirmation of the platform signer rule | Decision item 3 | F-9 |
| N-111 is FR-324, P1, R2 with a home in `updater` (D-083 (1)), not "R5, architecture deferred" | Consequences | F-10 |

