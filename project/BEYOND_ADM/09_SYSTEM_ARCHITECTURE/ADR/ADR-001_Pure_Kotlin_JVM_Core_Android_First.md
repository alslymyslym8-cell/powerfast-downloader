# ADR-001 — Pure Kotlin/JVM core, Android first

Phase 9 · Owner AR · 2026-11-18 · Status: DRAFT — revised after independent review (correction round 1) · Entry condition not met: Phase 8 not accepted (D-075, approved by sponsor ruling D-078) · Decision status: Proposed (rests on working decision D-076 (a))
Inputs: BP §2.5, §4; T7 §5.1–5.4; BC V39; BB-L §5. Limits: no build was made; no measurement of build time or test speed exists.

**ملخص عربي.** نكتب نواة التنزيل (المحرك، القواعد، الـ pipeline) بلغة Kotlin على JVM نقي بلا أي نوع من Android، والواجهة بـ Compose على Android فقط. هذا يسمح باختبار الاستئناف بسرعة على JVM عادي، ويُبقي باب نسخة سطح المكتب مفتوحاً، دون كلفة Kotlin Multiplatform الكاملة الآن.

## Context

- The engine must be tested heavily for resume correctness (10,000 randomised kill/resume cycles proposed, BP §7.3). Running those on an emulator is slow; on a plain JVM it is fast.
- A desktop version may come later (BP §2.5). Both Android and desktop JVM are JVM targets.
- OkHttp is JVM/Android only; KMP support was dropped before 5.0 (T7 §5.1 [V]).
- Kotlin Multiplatform core and Compose Multiplatform are stable on Android and desktop JVM; Room 2.8.5, DataStore 1.3.0 have KMP versions (T7 §5.1 [V], read 2026-11-18).

## Options

| Option | For | Against |
|---|---|---|
| A. Android-only Kotlin + Compose, engine mixed with Android code | Simplest build; direct API access | Engine tests need a device or emulator; desktop later needs a rewrite of mixed parts |
| B. Full KMP with Compose Multiplatform now | Engine written once for all targets | Higher build complexity; iOS would need another HTTP engine; Compose desktop gaps (tray, file dialogs) (T7 §5.4); cost paid before desktop is funded |
| **C. Android first, pure Kotlin/JVM core behind interfaces** | Fast JVM tests with a fault-injecting server; desktop door open; Android UI stays native | Needs discipline: no `android.*` in core modules, enforced in CI |
| D. Rust or C++ core through JNI | Shared with desktop/CLI; deterministic memory | JNI surface; 16 KB alignment per ABI; hard network binding and SAF access (file descriptors passed down); smaller talent pool (T7 §5.2) |

## Decision

Option C. Modules `engine-core`, `rules` and `pipeline-core` are pure Kotlin/JVM and depend only on the Kotlin standard library, kotlinx.coroutines and their own interfaces (`Transport`, `StorageBackend`, `Journal`, `Clock`, `NetworkSelector`, `HostLease`). Android adapters implement those interfaces. UI is Jetpack Compose on Android. KMP is adopted formally only when a desktop target is funded. Native code only where unavoidable: libtorrent, optional FFmpeg, optional Cronet (T7 §5.3 item 2).

## Consequences

- Positive: the whole resume and segmentation test suite runs on a CI JVM in minutes; the workspace spikes already run that way (SPIKES/_rig).
- Positive: a later desktop app reuses the core unchanged.
- Negative: two dependency-injection styles (constructor injection in the core, a framework in `app`).
- Negative: interfaces must be designed before code; a leak of Android types into the core is a build failure, not a review comment.

## Risks

| Risk | Mitigation |
|---|---|
| Boundary erodes under schedule pressure | Module-graph check in CI (System_Architecture DR5) |
| JVM test results differ from Android runtime behaviour (file sync cost, scheduler) | Device spikes S2 (device part), S6, S7; JVM tests prove logic, devices prove timing |
| KMP becomes necessary earlier than expected | Core already free of Android types; migration is a build change |

## Evidence

T7 §5.1 (KMP stability, Jetpack KMP versions, OkHttp JVM-only) [V]; T7 §5.2 option table; BP §2.5 recommendation; D-076 (a).

## Revisit when

A desktop or iOS target is funded; or the CI boundary check proves too costly.

## Correction log — correction round 3 (Chief Architect, 2026-11-18)

| Item | Change | Source |
|---|---|---|
| D-078 | Provisional / "pending sponsor" markers replaced by "approved by sponsor ruling D-078"; no change of substance | Decision_Log D-078 |
