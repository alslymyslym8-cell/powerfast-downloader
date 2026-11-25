# Format Adapter Development Guide (`:discovery`)

How to add a format, a signature, a protocol, a DRM system or an adapter without changing the
architecture (Directive §12.3, §18 "future compatibility", Additional Requirement 5 "registry updates").
Everything below refers to code that exists in `discovery/`.

## 1. Decide what you are adding

| You have | Add it to | Code change needed? |
|---|---|---|
| A new format with a fixed byte signature | `formats.csv` + `signatures.csv` | no |
| A new extension or MIME type for a known format | `formats.csv` (then `extensions.csv` / `mime_types.csv`) | no |
| A ZIP-based package told apart by entry names | `formats.csv` + a rule in `ZipPackageDetector.classify` | yes (small) |
| A text format | `formats.csv` + a rule in `TextSniffer.sniff`/`markup` | yes (small) |
| A structure check (computed offsets, size equations) | `formats.csv` + `BinaryStructureDetector` or a new `ContentDetector` | yes |
| A URI scheme / protocol | `protocols.csv` | no (classification is data-driven) |
| A DRM system ID or HLS key format | `drm_systems.csv` | no |
| An acquisition/analysis capability (engine, parser, extractor) | an `Adapter` registered in `AdapterRegistry` | yes |

## 2. Registry rules

* Every file starts with `# registry=<name>; version=<n>; schema=<n>; updated=<YYYY-MM-DD>; <note>`.
  Bump `version` whenever rows change; bump `schema` only when columns change (and update
  `Registries.load`). `signatures.csv`, `formats.csv` and `extensions.csv` are schema 2.
* The CSV files are generated: edit `discovery/tools/registry-gen/` (`formats_def.py`, `sigs_def.py`,
  `sig_sources.py`, `gen.py`) and run `python3 gen.py <registry dir>`. A direct edit of a CSV is
  lost at the next run.
* Lists inside a field are separated by `|`.
* Statuses use the exact Directive §22 labels (`Fully Supported`, `Partially Supported`,
  `Detection Only`, `Analysis Only`, `Requires External Dependency`, `Requires Authorized
  Authentication`, `Requires Specialized Hardware`, `Protected / Not Downloadable`, `Unsupported`,
  `Unknown`). Protection classes use the exact §7.5 labels. The loader rejects anything else.
* `parent` expresses "is a specialised reading of": `docx → ooxml → zip`, `nef → tiff`,
  `cbr → rar`. Parents enable refinement (content proves the parent, a declared extension names the
  child) and keep child/parent from being reported as conflicts.
* `family` groups interchangeable readings of the same bytes (e.g. all ISOBMFF brands). Broad
  families (`text`, `xml`, `zip`, `cfb`, `tiff`, `riff`, …, see `Registries.BROAD_FAMILIES`) never make
  two formats compatible — add a family there if its members must still conflict with each other.
* **No claim without tests** (Directive §1 rule 7, §22; Decision D-107 (2)):
  * `Fully Supported` needs the capability's functional tests to pass on an **emulator or a device**.
    No such run exists for this module, so nothing may claim it today.
    `RegistryConsistencyTest.nothingClaimsFullySupportedWithoutADeviceRun` fails the build if a registry
    row or a built-in adapter does.
  * JVM unit tests in CI cap a capability at `Partially Supported`. The test must exercise the item
    itself: a protocol's scheme must be named by a test
    (`protocolDetectionClaimsAreBackedByATest`), not only listed in `protocols.csv`.
  * Without such a test the status is `Detection Only`, `Analysis Only` or `Unsupported`.
  * `RegistryConsistencyTest.everyFormatIsHonestAboutSupport` enforces that no format claims
    download/resume/process/validate/play/export today.
* **No detection claim without a source** (review D105 H-1). A format's `detection_support` is
  `Partially Supported` only when `detection_basis` names something sourced that a test exercises:
  `signature` (at least one verified rule, see §3), `structural`, `text-sniff`, or, for a format with
  no content method, `extension:tika` / `extension:mime-db` (Apache Tika or mime-db lists the
  extension). With no basis the row is `Unsupported` with `evidence_class` F, and the loader refuses a
  higher claim. `formatDetectionStatusFollowsItsSourcedBasis` checks every row.
* `detection_methods` must match the code: `magic-bytes` iff the format has a signature rule,
  `structural` iff a structural detector emits it, `text-sniff` iff `TextSniffer` emits it.
  `RegistryConsistencyTest.detectionMethodsMatchTheDetectorsInCode` checks both directions.

## 3. Writing a signature rule

`signatures.csv` columns: `id, format_id, clauses, confidence, verified, evidence_class, source, note`.

**Every rule needs a source.** A magic number written from memory is not evidence, and the generated
test of a rule proves the matcher, not the rule. Record where the bytes were read in
`tools/registry-gen/sig_sources.py`:

| `evidence_class` | Meaning | `verified` |
|---|---|---|
| A | primary specification or official registry, read verbatim (for example the MP4RA brand list, RFC 1952) | true |
| C | Apache Tika `tika-mimetypes.xml`, libmagic `magic/Magdir`, or the format owner's own source code, read verbatim | true |
| F | no primary source found | false |

* `source` names the place: `libmagic:<Magdir file>:<lines>`, `tika:<mime type>`, `mp4ra:<file>:<line>`,
  `rfc1952:<section>`, `spec:<repository>:<file>:<line>`, `src:<repository>:<file>:<line>`. The pinned
  commits are listed at the top of `sig_sources.py`. A class F rule says `none: <reason>`.
* One source entry must carry **every** clause of the rule at the same offsets. Bytes found in two
  unrelated entries are a coincidence, not a source.
* `narrows <ref>` is allowed when the rule adds bytes to a sourced rule for the same format: it can
  then match only a subset of what the source matches.
* A summary of a web page is not a verbatim read (D-090). Read the raw file.
* `python3 check_sources.py <Magdir> <tika.json> <signatures.csv>` re-runs the automatic part of the
  check against the snapshots.

**An unverified rule still ships, but as weak evidence.** Its weight is capped at 0.70. A candidate
supported only by unverified rules is capped at 0.79 and flagged `weakEvidenceOnly`: it can be
Probable, never Identified, until an independent signal confirms it (a verified rule, a structural
or text detector, or declared metadata that names the format). It is not ranked above a verified
parent format and raises no extension or MIME conflict. A format whose only rules are unverified has
detection `Unsupported`. `RegistryConsistencyTest.classFSignatureRulesAreNeverStrong` and
`UnverifiedRuleTest` enforce this.

```
OFFSET:HEX[/MASK] & OFFSET:HEX[/MASK] & ...
  OFFSET = n        fixed offset from the start
         | a-b      the pattern may start anywhere in [a, b]
         | -n       n bytes before the end (needs tail bytes)
  HEX    = pairs of hex digits, ?? = any byte
  MASK   = same length as HEX; input byte AND mask must equal the pattern byte
```

Examples from the registry:

| Rule | Meaning |
|---|---|
| `0:89504E470D0A1A0A` | PNG signature |
| `4:66747970 & 8:68656963` | `ftyp` box with major brand `heic` |
| `0:1A45DFA3 & 4-64:7765626D` | EBML header and DocType `webm` within the first 64 bytes |
| `0:FFF0/FFF6` | ADTS sync word with any protection bit and MPEG version |
| `-512:6B6F6C79` | DMG `koly` trailer in the last 512 bytes |
| `32769:4344303031` | ISO 9660 `CD001` (needs ≥ 32 774 head bytes) |

Confidence guidance: ≥ 8 distinct bytes or several clauses 0.95–0.98; 4 bytes 0.8–0.9; 2–3 bytes
or shared magics 0.3–0.6. A rule below 0.5 can never identify a resource on its own. Where two formats
share a magic, give the more specific rule extra clauses and a higher confidence (e.g. `git-pack-v2`
`PACK` + version vs `quake-pak` `PACK`), or add a structure check.

`SignatureCoverageTest` generates two tests per rule automatically: bytes synthesised from the
rule must match and be reported as a content-verified candidate; the same bytes cut short must not
match. A new rule is therefore tested as soon as it is added — but synthetic bytes are not real
files: add a hand-made fixture in `StructuralDetectionTest`/`IdentificationPipelineTest` when the
format has look-alikes.

## 4. Writing a content detector

```kotlin
class MyDetector : ContentDetector {
    override val id = "my-detector"
    override val producedFormatIds = setOf("my-format")          // must exist in formats.csv
    override fun detect(input: ContentInput): List<Finding> {
        val b = input.head                                         // may be truncated
        if (b.size < 16 || Bytes.u32be(b, 0) != 0x12345678L) return emptyList()
        return listOf(Finding("my-format", 0.9, DetectionMethod.STRUCTURAL, "magic + version ${Bytes.u16be(b, 4)}"))
    }
}
```

Rules: read only (`Bytes` helpers are bounds-checked), never allocate based on untrusted sizes, never
decompress or execute, put the observation in `detail` (it appears in reports, after redaction),
return nothing when unsure. Pass it as `ResourceIdentifier(extraDetectors = listOf(MyDetector()))` or
move it into `ResourceIdentifier.detectors` when it becomes a built-in. A detector that throws is
skipped and noted; it does not stop identification.

## 5. Writing an adapter

```kotlin
class SmbClientAdapter : Adapter {
    override val descriptor = AdapterDescriptor(
        id = "proto.smb", name = "SMB client", version = "0.1.0", interfaceVersion = ADAPTER_INTERFACE_VERSION,
        category = AdapterCategory.PROTOCOL_CLIENT, supportedFormats = setOf("*"), supportedProtocols = setOf("smb"),
        detectionMethods = emptySet(),
        requiredDependencies = listOf(AdapterDependency("smbj", "0.13.0", "Apache-2.0", bundled = false)),
        androidCompatibility = AndroidCompatibility.COMPATIBLE,
        capabilities = mapOf(Capability.DOWNLOAD to SupportStatus.PARTIALLY_SUPPORTED),
        securityRequirements = listOf("credentials from the user's vault only"),
        knownLimitations = listOf("SMB1 not supported"),
        testCoverage = listOf("SmbAdapterTest"),            // required for a working status; JVM tests cap it at Partially Supported (D-107 (2))
        trust = AdapterTrust.FIRST_PARTY,
    )
}
```

Registration (`AdapterRegistry.register`) rejects: ids not matching `[a-z0-9]+([.-][a-z0-9]+)*`,
duplicates, another interface version, non-semver versions, Android-incompatible adapters, unknown
format/protocol ids, working capabilities without test coverage, and THIRD_PARTY adapters claiming
anything beyond detect/analyse. Dependencies that are neither bundled nor listed in
`availableDependencies` downgrade working capabilities to `Requires External Dependency`.

Optional `detect(evidence)` returns `Finding`s; they enter identification as `DetectionMethod.ADAPTER`
evidence. Findings for unknown format ids or with confidence outside (0, 1) are dropped. Non-built-in
adapters receive redacted evidence. An adapter that throws three times is disabled.

Engine selection never chooses an adapter for a resource classified DRM protected, Requires license,
Authentication required, or whose signed URL has expired; it never chooses an adapter whose
`unsuitableCategories` contains the resource's category.

## 6. Checklist for a pull request

1. Registry rows added with honest statuses and `last_verified` set; registry `version` bumped.
   No `Fully Supported` without an emulator or device run (D-107 (2)).
2. Signature rules have notes explaining shared magics, and each has a source in `sig_sources.py`
   (class A or C) or is marked class F.
3. Tests: at least one realistic fixture per new detector path, plus look-alike negatives.
4. `./gradlew :discovery:test` green in CI (the step "Discovery engine tests" prints the totals).
5. `docs/IMPLEMENTATION_STATUS_REPORT.md` updated if a capability status changed.
6. No dependency added without an entry in `docs/DEPENDENCIES.md` and a permissive licence.
