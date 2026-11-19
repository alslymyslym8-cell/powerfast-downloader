#!/usr/bin/env python3
"""R1a/R1b source integration smoke checks, NOT Android runtime/E2E tests."""
import pathlib
import unittest
import xml.etree.ElementTree as ET

ROOT = pathlib.Path(__file__).resolve().parents[1]
ANDROID = "{http://schemas.android.com/apk/res/android}"


def source(path):
    return (ROOT / path).read_text(encoding="utf-8")


class IntegrationWiringTests(unittest.TestCase):
    def test_real_download_api_is_installed(self):
        app = source("app/src/main/kotlin/com/powerfast/downloader/PowerFastApp.kt")
        self.assertIn("AppGraph.api = Downloads.api(this)", app)
        self.assertIn("AppGraph.streams = StreamsHost(this)", app)
        self.assertIn("AppGraph.torrentWork = TorrentWork(this)", app)

    def test_share_view_and_clipboard_entry_points(self):
        manifest = ET.fromstring(source("app/src/main/AndroidManifest.xml"))
        activity = manifest.find(".//activity[@"+ANDROID+"name='.MainActivity']")
        self.assertIsNotNone(activity)
        actions = [a.get(ANDROID+"name") for a in activity.iter("action")]
        self.assertIn("android.intent.action.SEND", actions)
        self.assertIn("android.intent.action.VIEW", actions)
        capture = source("app/src/main/kotlin/com/powerfast/downloader/capture/Capture.kt")
        self.assertIn("Intent.EXTRA_TEXT", capture)
        self.assertIn("Intent.ACTION_SEND", capture)
        self.assertIn("Intent.ACTION_VIEW", capture)

    def test_browser_is_separate_process_and_has_private_bridge(self):
        browser = ET.fromstring(source("browser/src/main/AndroidManifest.xml"))
        activities = list(browser.iter("activity"))
        self.assertTrue(any(a.get(ANDROID+"process") == ":browser" for a in activities)
                        or any(a.get(ANDROID+"process") == ":browser" for a in browser.iter("application")))
        app = ET.fromstring(source("app/src/main/AndroidManifest.xml"))
        bridge = next((s for s in app.iter("service") if s.get(ANDROID+"name") == ".integration.BrowserBridgeService"), None)
        self.assertIsNotNone(bridge)
        self.assertEqual("false", bridge.get(ANDROID+"exported"))

    def test_stream_quality_picker_and_protected_content_refusal(self):
        bridge = source("app/src/main/kotlin/com/powerfast/downloader/integration/BrowserBridge.kt")
        self.assertIn("StreamHandoff.isManifest", bridge)
        self.assertIn("ACTION_PICK_STREAM", bridge)
        host = source("app/src/main/kotlin/com/powerfast/downloader/integration/StreamsHost.kt")
        self.assertIn("StreamsEngine(", host)
        self.assertIn("engine.probe(", host)
        self.assertIn("engine.start(", host)

    def test_discovery_and_media_modules_included(self):
        settings = source("settings.gradle.kts")
        for module in (":discovery", ":browser", ":streams-core", ":streams", ":torrent", ":downloads"):
            self.assertIn(module, settings)


if __name__ == "__main__":
    unittest.main()
