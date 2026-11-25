package com.powerfast.updater

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ManifestParserTest {
    private val sha = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"

    private fun full(extraRelease: String = "") = """
        {
          "schema": 1,
          "package": "com.powerfast.downloader",
          "halt": false,
          "downloadPage": "https://example.org/download",
          "futureField": {"x": [1, 2, 3]},
          "releases": [
            {
              "channel": "stable",
              "versionCode": 12,
              "versionName": "0.4.0",
              "minSdk": 26,
              "apk": {"url": "https://example.org/pf.apk", "mirrors": ["https://m.example.org/pf.apk", "http://plain.example.org/pf.apk"],
                      "size": 18345012, "sha256": "${sha.uppercase()}"},
              "signingCertSha256": ["AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11:AA:11"],
              "rolloutPercent": 25,
              "publishedAt": "2026-11-25T10:00:00Z",
              "changelog": {"ar": "إصلاح \"التنزيل\"\nسطر ثانٍ", "en": "Fixed A thing"}
            }$extraRelease
          ]
        }
    """.trimIndent()

    @Test fun parsesFullManifest() {
        val m = ManifestParser.parse(full())
        assertEquals(1, m.schema)
        assertEquals("com.powerfast.downloader", m.packageName)
        assertFalse(m.halted)
        assertEquals("https://example.org/download", m.downloadPage)
        val r = m.releases.single()
        assertEquals(12L, r.versionCode)
        assertEquals("0.4.0", r.versionName)
        assertEquals("stable", r.channel)
        assertEquals(26, r.minSdk)
        assertEquals(18345012L, r.apk.sizeBytes)
        assertEquals(sha, r.apk.sha256)
        assertEquals(listOf("https://m.example.org/pf.apk"), r.apk.mirrors) // the http mirror is dropped
        assertEquals(listOf(CERT_A), r.signingCertSha256)
        assertEquals(25, r.rolloutPercent)
        assertEquals("إصلاح \"التنزيل\"\nسطر ثانٍ", r.changelogFor("ar"))
        assertEquals("Fixed A thing", r.changelogFor("en-GB"))
        assertEquals(r.changelogFor("ar"), r.changelogFor("fr")) // Arabic is the fallback
        assertTrue(m.rejected.isEmpty())
    }

    @Test fun flatSingleReleaseWithDefaults() {
        val m = ManifestParser.parse("""{"versionCode": 7, "versionName": "0.7", "apk": {"url": "https://e.org/a.apk", "size": 10, "sha256": "$sha"}, "changelog": "Notes"}""")
        val r = m.releases.single()
        assertEquals("stable", r.channel)
        assertEquals(100, r.rolloutPercent)
        assertEquals(1, r.minSdk)
        assertTrue(r.signingCertSha256.isEmpty())
        assertEquals("Notes", r.changelogFor("ar"))
        assertNull(m.packageName)
    }

    @Test fun badReleaseIsSkippedAndReported() {
        val bad = """, {"versionCode": 13, "versionName": "0.5.0", "apk": {"url": "http://example.org/pf.apk", "size": 1, "sha256": "$sha"}}"""
        val m = ManifestParser.parse(full(bad))
        assertEquals(listOf(12L), m.releases.map { it.versionCode })
        assertEquals(1, m.rejected.size)
        assertTrue(m.rejected[0].contains("https"))
    }

    @Test fun rejectsInvalidEntries() {
        fun one(fields: String) = """{"releases": [{$fields}]}"""
        val apk = """"apk": {"url": "https://e.org/a.apk", "size": 10, "sha256": "$sha"}"""
        val cases = listOf(
            one(""""versionName": "1", $apk"""),                                       // no versionCode
            one(""""versionCode": 0, "versionName": "1", $apk"""),                      // not positive
            one(""""versionCode": 1.5, "versionName": "1", $apk"""),                    // not an integer
            one(""""versionCode": "9", "versionName": "1", $apk"""),                    // string
            one(""""versionCode": 9, $apk"""),                                          // no versionName
            one(""""versionCode": 9, "versionName": "1""""),                            // no apk
            one(""""versionCode": 9, "versionName": "1", "apk": {"url": "https://e.org/a.apk", "size": 10, "sha256": "abc"}"""),
            one(""""versionCode": 9, "versionName": "1", "apk": {"url": "https://e.org/a.apk", "size": 0, "sha256": "$sha"}"""),
            one(""""versionCode": 9, "versionName": "1", "apk": {"url": "ftp://e.org/a.apk", "size": 10, "sha256": "$sha"}"""),
            one(""""versionCode": 9, "versionName": "1", "apk": {"url": "https://user@evil.org/a.apk", "size": 10, "sha256": "$sha"}"""),
            one(""""versionCode": 9, "versionName": "1", $apk, "rolloutPercent": 101"""),
            one(""""versionCode": 9, "versionName": "1", $apk, "signingCertSha256": ["zz"]"""),
            one(""""versionCode": 9, "versionName": "1", $apk, "channel": "Not A Channel!""""),
        )
        cases.forEachIndexed { i, json ->
            try {
                ManifestParser.parse(json)
                fail("case $i should be rejected")
            } catch (e: ManifestException) {
                assertEquals("case $i", ManifestException.Reason.NO_VALID_RELEASE, e.reason)
            }
        }
    }

    @Test fun rejectsNonJsonAndWrongShapes() {
        val expectations = mapOf(
            "<html>Sign in</html>" to ManifestException.Reason.NOT_JSON,
            "" to ManifestException.Reason.NOT_JSON,
            "{\"releases\": [}" to ManifestException.Reason.NOT_JSON,
            "{} trailing" to ManifestException.Reason.NOT_JSON,
            "[1,2]" to ManifestException.Reason.NOT_AN_OBJECT,
            "{\"schema\": 2, \"releases\": []}" to ManifestException.Reason.UNSUPPORTED_SCHEMA,
        )
        for ((json, reason) in expectations) {
            try {
                ManifestParser.parse(json)
                fail("should fail: $json")
            } catch (e: ManifestException) {
                assertEquals(json, reason, e.reason)
            }
        }
    }

    @Test fun emptyReleaseListIsValidAndHaltFlagIsRead() {
        val m = ManifestParser.parse("""{"schema": 1, "halt": true, "releases": []}""")
        assertTrue(m.halted)
        assertTrue(m.releases.isEmpty())
    }

    @Test fun httpsRule() {
        assertTrue(ManifestParser.isHttps("https://example.org/a"))
        assertTrue(ManifestParser.isHttps("HTTPS://example.org"))
        assertFalse(ManifestParser.isHttps("http://example.org/a"))
        assertFalse(ManifestParser.isHttps("https:///nohost"))
        assertFalse(ManifestParser.isHttps("https://a b.org/"))
        assertFalse(ManifestParser.isHttps("file:///sdcard/a.apk"))
        assertFalse(ManifestParser.isHttps("content://x/y"))
        assertFalse(ManifestParser.isHttps(null))
    }

    @Test fun gitHubReleaseAssetLookup() {
        fun rel(tag: String, draft: Boolean, pre: Boolean, asset: String) =
            """{"tag_name": "$tag", "draft": $draft, "prerelease": $pre, "assets": [
               {"name": "powerfast.apk", "browser_download_url": "https://github.com/o/r/releases/download/$tag/powerfast.apk"},
               {"name": "$asset", "browser_download_url": "https://github.com/o/r/releases/download/$tag/$asset"}]}"""
        val name = GitHubReleases.DEFAULT_MANIFEST_ASSET
        assertEquals(
            "https://github.com/o/r/releases/download/v2/$name",
            GitHubReleases.findManifestAssetUrl(rel("v2", false, false, name), name, false),
        )
        val list = "[" + listOf(rel("v5", true, false, name), rel("v4", false, true, name), rel("v3", false, false, name)).joinToString(",") + "]"
        assertEquals("https://github.com/o/r/releases/download/v3/$name", GitHubReleases.findManifestAssetUrl(list, name, false))
        assertEquals("https://github.com/o/r/releases/download/v4/$name", GitHubReleases.findManifestAssetUrl(list, name, true))
        assertNull(GitHubReleases.findManifestAssetUrl(rel("v2", false, false, "other.json"), name, false))
        assertNull(GitHubReleases.findManifestAssetUrl("{\"message\": \"Not Found\"}", name, false))
        assertNull(GitHubReleases.findManifestAssetUrl("not json", name, false))
        assertEquals("https://github.com/o/r/releases/latest/download/$name", GitHubReleases.latestAssetUrl("o", "r"))
        assertEquals("https://api.github.com/repos/o/r/releases/latest", GitHubReleases.latestReleaseApiUrl("o", "r"))
    }

    @Test fun sourcesFallBackToMirrorsAndPassHeadersOnlyFromProvider() {
        val manifest = full().toByteArray()
        val fetcher = FakeFetcher()
        fetcher.failing.add("https://a.example.org/m.json")
        fetcher.bodies["https://b.example.org/m.json"] = "<html>".toByteArray()
        fetcher.bodies["https://c.example.org/m.json"] = manifest
        val src = HttpManifestSource(listOf("https://a.example.org/m.json", "https://b.example.org/m.json", "https://c.example.org/m.json"), fetcher)
        assertEquals(12L, src.fetch().releases.single().versionCode)
        assertEquals(3, fetcher.requests.size)
        assertTrue(fetcher.requests.none { (_, h) -> h.keys.any { it.equals("Authorization", true) } })

        val gh = FakeFetcher()
        val api = "https://api.github.com/repos/o/r/releases/latest"
        val assetUrl = "https://github.com/o/r/releases/download/v2/update-manifest.json"
        gh.bodies[api] = """{"draft": false, "prerelease": false, "assets": [{"name": "update-manifest.json", "browser_download_url": "$assetUrl"}]}""".toByteArray()
        gh.bodies[assetUrl] = manifest
        val ghSrc = GitHubReleasesSource(api, fetcher = gh, headerProvider = { mapOf("Authorization" to "Bearer user-supplied") })
        assertEquals(12L, ghSrc.fetch().releases.single().versionCode)
        assertEquals("Bearer user-supplied", gh.requests[0].second["Authorization"])
    }

    @Test(expected = IllegalArgumentException::class) fun manifestUrlMustBeHttps() {
        HttpManifestSource(listOf("http://example.org/m.json"), FakeFetcher())
    }
}
