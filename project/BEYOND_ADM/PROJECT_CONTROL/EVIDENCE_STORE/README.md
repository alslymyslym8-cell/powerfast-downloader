# Evidence Store

Original evidence is preserved here so that a finding can be re-checked after its source changes or disappears (Directive Part 2 §19). The store is empty: no research has been performed.

## What is kept, by kind of evidence

| Evidence | What is kept | Where the durable copies are |
|---|---|---|
| Public web page (classes A, D, E) | The URL, the access time, a SHA-256 hash of the full text exactly as it was fetched, the relevant passage as a short excerpt with its location on the page, and the address of a public web-archive snapshot of the page when one exists | Manifest row and excerpt file: in the Claude Project and in the ZIP |
| Source code (class C) | Repository URL, commit hash, file path and line range, and the excerpt. The commit hash makes the exact code retrievable later from the repository | Manifest row and excerpt file: in the Claude Project and in the ZIP |
| Specification or standard | Document identifier and version or date, section number, short excerpt | Manifest row and excerpt file: in the Claude Project and in the ZIP |
| Sponsor's screenshots and recordings (class B) | The file as received, its SHA-256 hash, and the device-testing request it answers | The sponsor keeps the originals; a copy is in the ZIP; the manifest row (with the hash) is in the Claude Project |
| Store listing | URL, access time, listed version and date, hash of the fetched text, short excerpt | As for a public web page |

## Why excerpts, not full copies

Third-party pages are copyrighted. The store keeps the shortest excerpt that supports the claim, plus a hash of the full text, which proves what was read without keeping a copy of it. Where a later reader needs the full page, the archive snapshot (when one exists) or the original URL is used. This is a deliberate limit, disclosed in the consolidated report.

## Files

- `Evidence_Manifest.csv` — one row per piece of preserved evidence (header only for now).
- `<application or technology ID>/<evidence ID>_<short description>.md` — excerpt files, one folder per ID, created with the first evidence.
- `<application ID>/DT-###/` — files returned by the sponsor for a device-testing request.

## Checks

At every batch close PM-1 recomputes the hash of every stored file, compares it with the manifest, and records the result in the batch report. Each evidence ID in `04_MASTER_FEATURE_DATABASE/Feature_Traceability.csv` points to its manifest row through the `doc_section_or_screenshot_ref` field.

## Limits

Pages behind a login or that refuse automated reading cannot be captured and are recorded as such. No new archive snapshots can be created from the research environment; only existing ones are recorded. Large media files cannot be stored as documents in a Claude Project, so for those the sponsor's original and the ZIP copy are the two durable copies.
