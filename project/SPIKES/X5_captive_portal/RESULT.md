# X5 — Captive-portal response handling (small logic spike)

Phase: pre-Phase-11 throwaway spike (D-076) · Owner role: spike runner (agent) · Date: 2026-11-18 · Status: DRAFT — fast track D-075, not yet reviewed
Inputs: build_plan.md §3.9 point 15 · Limits: **measured on a server workspace (localhost), not an Android phone.** Only one portal style was simulated: HTTP 200 `text/html` login page instead of the file. Redirect (302) portals, portals that return `application/octet-stream`, TLS interception and Android's own `NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL` signal were NOT tested.

**ملخص عربي:** حقنّا صفحة دخول HTML بدل الملف في 20% من الطلبات. المحمّل التجريبي اكتشفها (نوع المحتوى text/html على ملف ثنائي) ولم يكتب أي بايت منها في الملف. أكمل 10 تنزيلات من 10 بتطابق SHA-256 رغم 22 صفحة محقونة. هذا اختبار منطق صغير فقط. أنواع البوابات الأخرى لم تُختبر.

## Question
If a network answers some requests with a portal login page (HTTP 200, HTML), does the engine avoid writing the HTML into the file and avoid treating it as "resource changed, restart"?

## Setup
FaultServer `portal=0.2` (20% of requests answered with a 200 `text/html` login page). Downloader `Seg.java`, dynamic, 4 connections, 16 MiB files at 4 MB/s per connection. Rule in the downloader: a 200 response with `Content-Type: text/html` to a range request (or to the probe) is flagged as a "portal suspect" and retried after 1 s. It is never written and never triggers a restart.

## Raw numbers
`portal_runs.csv` (10 rows). Server counter: 22 portal responses injected over 82 requests.

| Runs | SHA-256 match | Portal responses injected | Completion time, s (min / median / max) |
|---|---|---|---|
| 10 | 10 / 10 | 22 | 1.268 / 1.762 / 8.265 |

## Verdict
**PASS for the simulated case only.** Zero corrupted files. Before the HTML check is reached, a portal page with a new or missing ETag looks exactly like "the resource changed". An engine that checks ETag first would restart the download from zero on every portal hit. So the order of checks matters.

## What it means for the architecture
1. Classify a 200 response before acting on ETag: an HTML content type, or HTML magic bytes, on a request for a non-HTML resource means "portal suspect, pause and ask the user", not "restart".
2. Combine this with Android's captive-portal network capability, which is a device test, and with a known-good check URL. Test 302 portals and portals that lie about the content type on a device or a local rig in Phase 11.
