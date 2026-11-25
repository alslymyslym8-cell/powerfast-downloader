# Team R5 coverage — signature innovations (88 rows)

Scope: `r1a/R5_scope_all.csv` (25 rows R5, 63 rows R5+). Audit of `main` at 0dde90b, then the state of branch `team-r5`.

Status words: DONE = logic built with passing JVM tests and an app entry (D-107: «Partially Supported» until an emulator/device test); PARTIAL = part of the acceptance criterion is built; NOT DONE = nothing.

| | All 88 | R5 (25) | R5+ (63) |
|---|---|---|---|
| On main (before) | DONE 0 · PARTIAL 10 · NOT DONE 78 · HELD 0 | DONE 0 · PARTIAL 7 · NOT DONE 18 · HELD 0 | DONE 0 · PARTIAL 3 · NOT DONE 60 · HELD 0 |
| Branch team-r5 (now) | DONE 0 · PARTIAL 10 · NOT DONE 78 · HELD 0 | DONE 0 · PARTIAL 7 · NOT DONE 18 · HELD 0 | DONE 0 · PARTIAL 3 · NOT DONE 60 · HELD 0 |

| ID | Feature | Rel. | On main | Now | Evidence now | Remaining |
|---|---|---|---|---|---|---|
| N-001 | Link-expiry clock and expiry-aware queue | R5 | PARTIAL | PARTIAL | discovery/.../url/UrlResolver.kt parses expiresAt of signed URLs (UrlKind.EXPIRING); model FailureKind.LINK_EXPIRED; no countdown, no expiry-ordered queue, no will-expire-before-finish warning |  |
| N-005 | Outage pattern learner | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-009 | Background time meter and host hand-over | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-010 | Usable-early download order | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-011 | Adopt orphaned partial files | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-012 | Live relocation when storage fails | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-014 | Spend history by file, site and day | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-015 | Bundle ledger with expiry and voucher types | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-016 | Use-it-before-it-expires planner | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-017 | Balance from a pasted or shared operator message | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-018 | Tariff windows with their own price | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-019 | Deadline planner | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-020 | Learned speed map | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-021 | Visit mode: fill a limited-time connection | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-023 | Archive-aware delta without server support | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-024 | Pre-download duplicate guard by digest and fingerprint | R5 | PARTIAL | PARTIAL | model ConflictPolicy/DuplicateLinkException + downloads/DownloadsApiImpl.kt: duplicate by link only; no digest or head-fingerprint guard |  |
| N-025 | Remote archive file picker on the phone | R5 | PARTIAL | PARTIAL | discovery/.../detect/ZipInspector.kt lists entries from head/tail evidence; no remote range picker / single-entry fetch plan |  |
| N-026 | Streaming extraction on low-storage phones | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-027 | Variant advisor with cost labels across file types | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-028 | Built-in offline sharing with resume and verification | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-029 | Sneakernet shopping list | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-030 | Torrent upload inside the data budget | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-031 | Polite mode driven by latency | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-033 | Link inbox with zero-cost triage | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-034 | Network cost labels without mandatory location | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-035 | Natural-language rules in Arabic and English | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-036 | 'What is this file?' card | R5+ | PARTIAL | PARTIAL | discovery engine identifies the true type (ProbeResult.detectedType/supportStatus shown in the add sheet); no card model with risk/usability notes |  |
| N-037 | Failure-risk forecast | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-038 | Fix memory per host | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-039 | Learned filing and naming that keeps Arabic names | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-040 | Standards-based mirror finder | R5+ | PARTIAL | PARTIAL | model AddRequest.mirrors + downloads/DownloadsRuntime.kt mirror failover with same-file check; no standards-based discovery (Link rel=duplicate / Digest headers) |  |
| N-041 | 'Why is it slow?' bottleneck explainer | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-042 | Real-link finder on download pages | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-043 | Paste-anything harvester with gap detection | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-044 | Multi-volume archive doctor | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-045 | Signed declarative resolver packs with permission and budget | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-046 | Universal identifier box | R5+ | PARTIAL | PARTIAL | discovery/.../url/UrlResolver.kt classifies magnet, ed2k, ipfs/ipns, data, blob; no DOI/ISBN/arXiv/info-hash/CID box and routing table |  |
| N-047 | Model and dataset repository mode | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-049 | Offline knowledge packs catalogue, Arabic-first | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-053 | Watch any source within a budget | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-054 | Survey-first site grab with a budget | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-055 | Open directory and remote folder browser | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-056 | Verified multi-gateway IPFS retrieval | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-057 | Large-file passport for firmware and disk images | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-061 | Provenance record for every file | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-062 | Right-to-left spoof and masquerade guard | R5 | PARTIAL | PARTIAL | core/.../util/FileNames.kt strips bidi controls from saved names; no warning model, no double-extension / masquerade report, no isolated display helper |  |
| N-063 | Expectation mismatch alarm | R5 | PARTIAL | PARTIAL | model FailureKind.SIZE_CHANGED / CHECKSUM_MISMATCH and ProbeResult.conflicts (HTML_INSTEAD_OF_FILE); no expected-vs-actual type/size alarm before the file becomes openable |  |
| N-064 | Family profiles with an approval queue | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-065 | Privacy receipt: what the server saw | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-066 | Route policy per source with leak guard | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-068 | Household web page with no install | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-069 | Shared family queue with fair shares | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-070 | Old-phone download box mode | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-071 | Zero-storage pass-through | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-072 | Friend relay with pairing by QR | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-073 | One-step hand-off of an unfinished download | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-075 | Rule and settings passport by QR | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-076 | Arabic-normalised full-text library search | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-077 | Storage forecast | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-078 | Cost-aware cleanup with a recycle bin | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-079 | Offload with verified restore | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-080 | Archive guard: scheduled scrub and optional parity | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-081 | Storage health check for fake or failing cards | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-082 | Tiered storage with a live index | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-083 | Catalogue of detached media | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-087 | Decision trace: a 'why?' on everything | R5 | PARTIAL | PARTIAL | app/.../ui/details/DetailsScreen.kt WhyCard for waiting states (model WaitReason, 4 reasons); no rule+effect trace for every state and automatic decision, no 100% state coverage check |  |
| N-088 | Life-situation setup presets | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-089 | Anchored time estimates | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-090 | Audio-guided mode for low literacy | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-091 | Spoken status and voice entry | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-092 | Whole-app one-hand layout independent of text direction | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-093 | Adaptive low-end profile with resource labels | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-094 | Zero-data practice mode | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-095 | Budget-scoped access tokens | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-096 | Structured command line over adb and Termux | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-097 | Capability-sandboxed scripting | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-098 | Rule simulator with history replay | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-099 | Signed reproducible job manifest | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-100 | Automation-app plug-in with budget and window conditions | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-102 | Battery budget and energy estimate | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-103 | Flash-friendly write mode | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-104 | Heavy-work scheduler for cool and charging periods | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-105 | Device impact report | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-106 | Offline app and engine updates phone to phone | R5 | PARTIAL | PARTIAL | spikes/.../s15/S15.kt proves PackageInstaller update flow only (spike); no phone-to-phone package/pack hand-over or no-downgrade + same-signer gate in the app |  |
| N-108 | Signed community rule packs | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-109 | Operator tariff catalogue pack | R5 | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-110 | Multi-channel verified update fetch | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
| N-112 | Neighbourhood mirror mode | R5+ | NOT DONE | NOT DONE | no code on main (grep of all modules: no class, setting or screen for this innovation) |  |
