# Unknown Resource Analysis Guide (`:discovery`)

What the discovery engine does when it meets something it cannot identify (Directive §2.2, §18), how
to read the diagnostic report, and how to turn a report into a new detector or adapter.

## 1. Principles implemented

1. **Never reject silently.** Every resource gets a `ResourceIdentification`; an inconclusive one has
   `verdict = UNKNOWN`, `best = null`, `formatId = "unknown"` and keeps every candidate and its evidence.
2. **Never fabricate.** UNKNOWN is returned when content evidence is weak (< 0.5), when declared
   metadata (extension, MIME type) is not confirmed by bytes that should show it, or when there is no
   evidence at all. A weak rule alone (bare MP3 frame sync, `BM`, `MZ`, `PK`-less fragments) cannot
   produce IDENTIFIED.
3. **Say what is missing.** Rules that could not be evaluated with the supplied bytes are listed in
   `needsMoreBytes` (e.g. `iso9660-1 (iso9660): rule iso9660-1 needs 32774 head bytes`); truncated
   prefixes that match so far are reported as partial evidence.
4. **Always produce a report.** `DiscoveryEngine.discover` builds a `DiagnosticReport` for every
   resource; for UNKNOWN resources it is the research record (§18 step 10).

## 2. Report layout (`DiagnosticReport.REPORT_VERSION = 1`)

| Field | Directive step | Content |
|---|---|---|
| `verdict`, `format`, `confidence` | §2.2.7, §18.8 | result and its confidence |
| `candidates[]` | §2.2.4, §18.6 | up to 8 candidates with confidence, `contentVerified` and evidence (method, detail, weight) |
| `conflicts[]` | §2.2.2 | extension/MIME/Content-Disposition mismatches, HTML instead of file, error status |
| `observable` | §2.2.2, §18.1 | redacted URL, final URL, scheme, host, redirect chain, status, protocol, declared extension, Content-Type, Content-Disposition name, Content-Encoding, total size, bytes inspected, ZIP entry sample |
| `headers` | §18.2 | all response headers, redacted (`Set-Cookie: REDACTED`, `Cookie: REDACTED (n cookie(s))`, `Authorization: Bearer REDACTED`, URL headers with sensitive parameters removed) |
| `bytes` | §2.2.3, §18.3 | hex of the first 64 and last 32 bytes, Shannon entropy (bits/byte), printable and NUL ratios, text detection and encoding, ASCII strings (redacted) |
| `containerGuesses[]` | §18.4 | structure heuristics: ISOBMFF-like box, RIFF/IFF-like chunk, MPEG-TS-like packets (188/192/204), embedded ZIP/PNG/PDF/Ogg/EBML/ftyp, zero-filled header, compressed-or-encrypted payload, highly repetitive data, key/value text, markup, ASN.1 DER |
| `transport` | §2.2.5, §18.5–6 | protocol and category, URL kinds, CDN, signer and expiry, manifest hint, whether the scheme resembles a registered protocol |
| `manifest` | — | first-look manifest facts when one was recognised |
| `protection` | §7.5 | decisive class, all classes, DRM systems, schemes, signal details, `verified`, notes |
| `capabilities` | §13.8 | per-capability §22 status, adapter, reason |
| `rulesNeedingMoreBytes` | §2.2.3 | signature rules not evaluable with the supplied bytes |
| `dependenciesNeeded` | §2.2.6, §18.7 | protocol clients, streaming engine, archive password, "none legitimate" for DRM |
| `suggestedAdapterCategory` | §18.7 | `FORMAT_DETECTOR`, `PROTOCOL_CLIENT`, `STREAMING_ENGINE`, `EXTRACTOR`, `DRM_RESEARCH`, … |
| `notes[]`, `nextSteps[]` | §2.2.10 | pipeline notes and concrete next actions |

The report is JSON (`toJson()`), written by the module's own writer; `Json.parse` reads it back.

## 3. Privacy

Reports are designed to be exported and attached to bug reports (Additional Requirement 9). The
`Redactor` removes: cookies; `Authorization`/`Proxy-Authorization` credentials (the scheme name is
kept); headers whose name contains token/secret/session/auth/key/password/signature/credential/cookie;
URL user-info; query and fragment parameters with sensitive names (signatures, policies, tokens, API
keys, session ids …); JWTs, bearer tokens and `key=value` secrets inside free text and byte strings;
long opaque base64/hex runs. Paths and ordinary words are kept so the report stays useful.
`RedactionTest.pipelineNeverLeaksSecrets` checks that a secret placed in the URL, the redirect chain,
five headers and the body never appears in the JSON.

## 4. Collecting better evidence

| Report says | Do |
|---|---|
| `nextSteps`: inspect the first 4096 bytes | the caller had no body bytes: read the head of the body |
| `rulesNeedingMoreBytes` lists `iso9660-*`/`udf-*` and a zero-filled header guess | supply ≥ 36 KiB of head bytes |
| `rulesNeedingMoreBytes` lists tail rules (`dmg-koly`, `vhd-footer-tail`, `tga-v2-footer`, `nrg-*`, `parquet-tail`) | supply tail bytes (suffix range) |
| ZIP candidate without a package type | supply tail bytes (central directory) or the entry list |
| Content-Encoding note | identify the decoded entity, not the transfer-encoded bytes |
| HTML_INSTEAD_OF_FILE | open the page in the browser with the user's session; the link is a page |
| `protection.verified = false` | the absence of encryption signals was seen only in partial data |

## 5. From report to adapter

1. Group reports by `bytes.hexFirstBytes` prefix, `containerGuesses` and `declaredExtension`.
2. Find the specification (IANA, vendor docs, format notes). Record it in `formats.csv` with
   `support_status = Detection Only` and honest limitations.
3. If the format has a fixed signature, add a `signatures.csv` rule (see the development guide);
   otherwise write a `ContentDetector`.
4. Add a realistic synthetic fixture and look-alike negatives to the tests.
5. Only when acquisition or analysis is implemented and tested, register an `Adapter` with a
   working status and its test names.

## 6. Worked examples (all covered by tests)

* **Random bytes, `.xyz` URL** → UNKNOWN; notes: extension not in the registry; protection: Unknown
  protection mechanism (high entropy, unverified); guess: compressed or encrypted payload;
  suggested category FORMAT_DETECTOR (`IdentificationPipelineTest.unknownBytesStayUnknown`,
  `DiagnosticReportTest.unknownResourceReportHasEveryDirectiveField`).
* **`movie.mp4` that is an HTML login page** → `html`, conflicts HTML_INSTEAD_OF_FILE ("login page or
  captive portal"), EXTENSION_MISMATCH, MIME_MISMATCH; suggested category EXTRACTOR.
* **`disc.iso` with 4 KiB of zeros** → PROBABLE `iso9660` from the extension, `rulesNeedingMoreBytes`
  lists the ISO rules, guess "zero-filled header … supply ≥ 36 KiB".
* **`newproto://x/y`** → UNKNOWN, scheme not registered, suggested category PROTOCOL_CLIENT.
