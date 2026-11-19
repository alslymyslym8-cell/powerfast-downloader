# ADR-010 — yt-dlp runtime inside the Extractor Pack: Chaquopy preferred, youtubedl-android as fallback

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — circumvention correction 2026-11-18 (Team P with the Chief Architect: no JavaScript challenge solver and no PO-token provider in the pack; see the correction log at the end) · revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed, decided finally by S4 · Correction round 2 (2026-11-18, re-review N-9): every place that applies an overnight decision (OD-1…OD-8) or a §9.7 removal (OD-2) now carries the marker "provisional — overnight decision OD-n awaiting the sponsor" with the alternative it replaced; requirement substance unchanged. Logged in System_Architecture §17.
Inputs: BP §4, §6 S4, §3.12 R1–R4; T6 lines 19, 57, 105, 296, 302, 314, 378; BC V44–V46, C2, C11, M5, M19; BB-L §5. Limits: Chaquopy integration effort with yt-dlp is UNVERIFIED (T6 line 314); EJS solve time on low-end ARM not measured; target-37 compatibility of runtime-updated Python files UNKNOWN.

**ملخص عربي.** داخل الـ Extractor Pack نحتاج Python 3.11 أو أحدث لتشغيل yt-dlp، ومحرك JavaScript لحل تحديات YouTube. نفضّل Chaquopy (ترخيص MIT) لأنه يبقي خيار pack متساهل الترخيص مفتوحاً، مع QuickJS-NG. إن فشل Chaquopy في الاختبار S4 نستخدم youtubedl-android (GPL، مجرَّب في Seal و YTDLnis). القرار النهائي بعد قياس الحجم وزمن الحل على جهاز 2 GB.

## Context

- yt-dlp requires Python 3.11+ (BC V45). youtubedl-android's README still says 3.8, but its release notes record Python 3.11.10, FFmpeg 7.0.1, aria2 1.37.0 since 0.17.1; 0.18.0 added 16 KB support; 0.18.1 adds QuickJS; needs `extractNativeLibs=true` (T6 line 302; BC C2, V44).
- YouTube extraction needs yt-dlp-ejs plus Deno, Node or QuickJS; only Deno is on by default; old QuickJS builds can take minutes (T6 line 105). yt-dlp-ejs solves YouTube's JavaScript challenge, and PO tokens attest the client to YouTube's bot check: both defeat an access control and are **restricted or infeasible** (Research_Standards §8, §23; B-0278, B-0279 EXCLUDED 2026-11-18).
- Engine self-update is essential because sites break weekly (T6 line 57); YTDLnis delivers Python/ffmpeg/Node/Deno as updatable packages (T6 line 296).
- Target 34: dynamically loaded DEX/JAR/APK read-only; target 37 extends to native libraries (BC M5).

## Options

| Option | For | Against | Licence |
|---|---|---|---|
| **A. Chaquopy + yt-dlp source/wheel + QuickJS-NG** | All permissive: keeps the permissive-pack fallback of ADR-009 available without a rebuild | Integration effort UNVERIFIED; pack build owned by us | MIT / Unlicense / MIT |
| B. youtubedl-android (+ its QuickJS) | Proven in Seal and YTDLnis; 16 KB since 0.18.0; built-in update call | Forces GPL on the pack; `extractNativeLibs=true` | GPL-3.0 |
| C. Deno or Node as the JS runtime | Faster EJS solving; Deno is yt-dlp's default | **Rejected 2026-11-18:** its only purpose here is challenge solving, which is excluded; also large per ABI; native binary updates collide with target-37 rule | MIT |
| D. NewPipe Extractor (JVM) | No Python | Five services only; GPL-3.0-or-later | GPL |

## Decision

Option A as the target, Option B as the fallback if S4 shows Chaquopy cannot run yt-dlp acceptably. **Refusal rule (circumvention correction 2026-11-18):** the pack ships no yt-dlp-ejs, no other JavaScript challenge solver, no PO-token provider (e.g. bgutil-type plug-ins) and no JS runtime wired to yt-dlp for challenge solving; an extractor that needs one returns "not supported". Option B's bundled QuickJS is not wired to yt-dlp. Extractors on other sites that de-obfuscate signed or ciphered URLs are held for counsel (Legal_Restrictions_Report R10) before the pack ships. YouTube downloading (B-0277) is held for legal review and may not work at all without the excluded parts. Update policy (R4): yt-dlp Python source files are updated inside the pack only, fetched over TLS and checked by hash against the update manifest (file integrity, §24; NFR-SAF-05), versions only move forward, stored read-only (platform rule AD9), with rollback; native code changes only by a new pack APK. An offline-key signature on the manifest was removed in correction round 1 as supply-chain work DEFERRED by §25 (System_Architecture §9.7 item 4) (overnight decision OD-2, approved by sponsor ruling D-078; it replaced an offline-key signature on the manifest). Release cadence target: within 72 hours of a stable upstream yt-dlp release after automated tests (BP §9.6, estimate).

## Consequences

- Pack size per ABI must be measured and shown to the sponsor (S4 records it).
- The pack, not the core, carries the weekly-breakage maintenance load.
- Update traffic: small source updates rather than full APKs, which matters for metered users (BC M17).

## Risks

| Risk | Mitigation |
|---|---|
| Chaquopy route fails | youtubedl-android fallback (GPL pack acceptable under ADR-009 Option B) |
| QuickJS-NG too slow on ARM low-end | Retired 2026-11-18: no challenge solving ships |
| Target 37 rejects runtime-updated Python files | Updates only via new pack APK; S4 tests this |
| YouTube PO-token arms race | Not entered: PO tokens and challenge solving are excluded; YouTube support depends on counsel (B-0277) |

## Evidence

T6 lines 19, 57, 105, 296, 302, 314; BC V44–V46, C2, C11, M5, M19; BB-L §5 (Chaquopy MIT, QuickJS-NG/Deno MIT, yt-dlp Unlicense, youtubedl-android GPL-3.0).

## Revisit when

S4 result; yt-dlp changes its runtime requirements.

## Correction log — access-control circumvention (Team P with the Chief Architect, 2026-11-18)

- Context, Option C, Decision and Risks rewritten: the Extractor Pack carries no JavaScript challenge solver and no PO-token provider (B-0278, B-0279 EXCLUDED as access-control circumvention; F-05, RT-OBJ-010). The S4 "EJS solve time" criterion (PS-23 / PB18) no longer applies to challenge solving; PS-23 stays only as plain extraction latency. Register `07_FEASIBILITY/Circumvention_Exclusions.md`.
