# ADR-015 — Self-updater: update manifest over TLS, hash check, `PackageInstaller` session, metered-aware

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — aligned after correction round 1 (alignment team, OD-4). Revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, pending S15; signed-manifest chain removed (review F-8; open decision OD-4) · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) now carries the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §3.2 module 18, §9.1, §9.2, §9.4, §9.6; BC V27–V33, M17; T7 §4; FR-302, FR-303 (C9 distribution); NFR-COMP-06, NFR-SAF-02, NFR-SAF-05; review F-8. Limits: conditions for silent update on Android 14–17 are UNKNOWN (S15); interaction with developer verification's advanced flow documented only from Google's FAQ. The file name keeps "Signed_Manifest" so that links do not break; the signed manifest itself is no longer part of the decision.

**ملخص عربي.** التطبيق يُوزَّع خارج Play أولاً، فيحتاج محدِّثاً ذاتياً. نجلب ملف التحديث عبر TLS بتحقق كامل من الشهادة، ونتحقق أن بصمة SHA-256 للـ APK المنزَّل تطابق ما في الملف، ثم نثبّت عبر `PackageInstaller` بعد موافقة المستخدم. لا تنزيل تلقائي على شبكة محدودة، ونعرض الحجم قبل التنزيل. حُذف في جولة التصحيح الأولى توقيع الـ manifest بمفتاح offline والمفاتيح المثبَّتة وتدويرها، لأنها عمل «سلسلة توريد» مؤجل بقرار صاحب المشروع (overnight decision OD-2, approved by sponsor ruling D-078; it replaced a manifest signed with an offline key, pinned keys and rotation)؛ القرار المفتوح OD-4 يعرض ذلك عليه.

## Context

- Direct APK is the initial distribution assumption (Research_Standards §12, D-012; channel strategy open until Phase 7, review F-15); GitHub Releases and own site first (BP §9.2).
- Developer verification: updates to unregistered apps fail when the advanced flow is off (BC V33); package registration needs signing-key proof; lost key means no registration (BC V32).
- Yemen users often pay per megabyte; updater size matters; offline phone-to-phone hand-over was missing from Team 7 (BC M17).
- FR-302 acceptance: "The updater installs only APKs signed with the release key and refuses downgrades … the user confirms every install".

## Options

| Option | For | Against |
|---|---|---|
| A. No updater; users re-download | No `REQUEST_INSTALL_PACKAGES` | Users stay on old, broken versions |
| B. Rely on stores only (Play, F-Droid, Obtainium) | No own infrastructure | Closed core cannot use main F-Droid; Play policies on video/torrent downloaders UNKNOWN |
| **C. Own updater: manifest over TLS + APK hash check + `PackageInstaller` session; stores where possible** | Works for sideloaded users; control of rollout | Infrastructure; Play Protect may flag apps that install APKs |
| D. Silent install via Shizuku/root | Seamless | Needs Shizuku or root, which few users have; niche (overnight decision OD-2, approved by sponsor ruling D-078; it replaced the wording "needs a security decision (full build plan §9.3 item 7)") |

## Decision

Option C.

1. Manifest fetched over TLS from our domain and mirrors, with full certificate validation on the platform trust store (NFR-SAF-02). No endpoint pinning. (overnight decision OD-2, approved by sponsor ruling D-078; it replaced pinning of the update endpoints)
2. Versions only move forward; staged rollout percentages; a "halt" flag for a bad release.
3. Before install: the SHA-256 of the downloaded APK must equal the manifest entry (file integrity, §24; NFR-SAF-05). The platform itself requires an update to carry the installed app's signing certificate and, for a normal install, a version not lower than the installed one [K: platform behaviour, not re-read in our sources]; together with item 2 this is how FR-302's "release key, no downgrade" criterion is met.
4. Install through a `PackageInstaller` session so we are installer of record; silent update where Android allows (conditions UNKNOWN, S15), otherwise the standard dialog. The user confirms every install (FR-302).
5. Metered networks: no automatic download; size and estimated cost shown first; delta updates where possible; T1 rule updates separate and small.
6. Offline phone-to-phone update: a received APK is checked the same way (hash from a manifest the user also received, platform signer rule); developer verification and the advanced flow apply on the receiving phone (BC M17). Phone-to-phone hand-over as a feature is N-106 (FR-323, R5), architecture deferred.
7. `REQUEST_INSTALL_PACKAGES` requested in context, for self-update and user-confirmed APK installs only.
8. The same downloader (`engine-core`) fetches updates, so updates resume like any download, take the user's proxy (ADR-019) and are counted in the byte ledger.

Removed in correction round 1 (System_Architecture §9.7 items 5–6): manifest signed with an offline key, two public keys pinned in the app with a rotation plan, pinning of the update endpoints. Origin: BP §9.1 "other keys" row and the full build plan §9.3, excluded at the sponsor's request. Open decision OD-4 was resolved overnight by the alignment team for the sponsor's review: option (a), no signed manifest; integrity rests on TLS, the SHA-256 match and Android's own APK signature check on install; NFR-COMP-06 now says so (`PROJECT_CONTROL/Overnight_Open_Decisions.md` OD-4). (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys)

## Consequences

- Keys to manage: app signing key and Extractor Pack key (BP §9.1; S13). The build plan's other keys (manifest, plug-in repository) are not needed by this design; its licence key is OUT OF CURRENT SCOPE (payment).
- An "is this copy authentic" screen (BP §9.4) is N-111 (FR-324, R5), architecture deferred.
- Without a signed manifest, the integrity of an update rests on TLS to our domain and the platform signer rule (overnight decision OD-4, approved by sponsor ruling D-078; it replaced a signed update manifest with pinned keys).

## Risks

| Risk | Mitigation |
|---|---|
| Update domain or mirror serves a wrong manifest | TLS validation; hash check; platform signer rule refuses an APK with another signer; OD-4 for a signed manifest |
| Play Protect flags self-installing apps | Clear user-initiated flow; document in help |
| Unregistered package after global verification enforcement | Register package name early (S13; D-076 (a)) |

## Evidence

BP §9.1, §9.2, §9.4, §9.6; BC V27–V33, M17; T7 §4; Research_Standards §12; FR-302; NFR-COMP-06, NFR-SAF-02, NFR-SAF-05.

## Revisit when

S15 result; global developer-verification date published; the sponsor rules on OD-4.
