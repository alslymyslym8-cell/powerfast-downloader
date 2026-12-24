# PowerFast 2 on Android

PowerFast 2 uses the native Kotlin and Compose application on `integrate-r1` as its Android base. The React application remains the web version. The Android port uses the existing WebView, transfer queue, and Android storage integration.

## First increment

The browser discovers supported direct document URLs in WebView requests and document links or embeds. PDF, EPUB, Office and OpenDocument resources appear in a dedicated Documents filter. The capture list retains explicit download confirmation and the existing session consent flow. Document classification uses URL or MIME evidence. A reported URL alone does not establish download permission or file availability.

Validate classification, reporting, and deduplication with `:browser:testDebugUnitTest`. The Android runtime check uses a test page with a direct PDF link and an embedded PDF, followed by a confirmed download of an authorized fixture and a byte comparison of the saved file.

The React interface and server engines have not been ported. Document metadata inspection, OCR and assembling authorized page images into PDFs have no Android implementation in this increment.
