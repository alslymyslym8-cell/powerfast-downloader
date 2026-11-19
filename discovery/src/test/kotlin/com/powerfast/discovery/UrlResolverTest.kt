package com.powerfast.discovery

import com.powerfast.discovery.url.UrlKind
import com.powerfast.discovery.url.UrlResolver
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.Base64

class UrlResolverTest {
    private val now = Instant.parse("2026-11-19T12:00:00Z")
    private val r = UrlResolver(Fixtures.registries) { now }

    @Test fun directHttps() {
        val c = r.classify("https://files.example.org/pub/app-1.2.zip")
        assertEquals(setOf(UrlKind.DIRECT), c.kinds)
        assertEquals("https", c.protocol!!.id); assertEquals("zip", c.extension); assertEquals("app-1.2.zip", c.fileName)
        assertEquals("files.example.org", c.host); assertNull(c.signed)
    }

    @Test fun redirectsAndDowngrade() {
        val c = r.classify("https://short.example/x", listOf("https://cdn.example.net/a/b.mp4", "http://cdn2.example.net/b.mp4"))
        assertTrue(UrlKind.REDIRECTED in c.kinds); assertTrue(UrlKind.CROSS_HOST_REDIRECT in c.kinds)
        assertEquals(2, c.redirectCount); assertEquals("cdn2.example.net", c.host)
        assertTrue(c.notes.any { it.contains("downgrades") })
        val same = r.classify("https://a.example/x", listOf("https://a.example/y"))
        assertFalse(UrlKind.CROSS_HOST_REDIRECT in same.kinds)
    }

    @Test fun awsV4Presigned() {
        val u = "https://bucket.s3.amazonaws.com/v.mp4?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=AKIDEXAMPLE%2F20261119%2Fus-east-1%2Fs3%2Faws4_request" +
            "&X-Amz-Date=20261119T110000Z&X-Amz-Expires=7200&X-Amz-SignedHeaders=host&X-Amz-Signature=abcdef0123456789abcdef0123456789abcdef0123456789abcdef0123456789"
        val c = r.classify(u)
        assertTrue(c.kinds.containsAll(listOf(UrlKind.SIGNED, UrlKind.EXPIRING, UrlKind.TEMPORARY, UrlKind.CLOUD_STORAGE)))
        assertEquals("AWS Signature V4 (S3 presigned)", c.signed!!.provider)
        assertEquals(Instant.parse("2026-11-19T13:00:00Z"), c.signed!!.expiresAt)
        assertEquals(false, c.signed!!.expired)
        assertFalse(c.redactedUrl.contains("abcdef0123456789"))
        assertFalse(c.redactedUrl.contains("AKIDEXAMPLE"))
        assertTrue(c.redactedUrl.contains("X-Amz-Expires=7200"), "expiry is not secret and helps diagnosis")
        assertFalse(UrlKind.DIRECT in c.kinds)
    }

    @Test fun cloudFrontExpiresAndPolicy() {
        val a = r.classify("https://d111111abcdef8.cloudfront.net/v.m3u8?Expires=1700000000&Signature=abc~def&Key-Pair-Id=APKAEXAMPLE")
        assertEquals("Amazon CloudFront signed URL", a.signed!!.provider)
        assertEquals(Instant.ofEpochSecond(1700000000), a.signed!!.expiresAt)
        assertEquals(true, a.signed!!.expired)
        assertEquals("Amazon CloudFront", a.cdn)
        assertTrue(UrlKind.MANIFEST in a.kinds); assertEquals("hls", a.manifestHint)
        val policy = "{\"Statement\":[{\"Resource\":\"https://x/*\",\"Condition\":{\"DateLessThan\":{\"AWS:EpochTime\":1900000000}}}]}"
        val enc = Base64.getEncoder().encodeToString(policy.toByteArray()).replace('+', '-').replace('=', '_').replace('/', '~')
        val b = r.classify("https://d1.cloudfront.net/f.zip?Policy=$enc&Signature=x&Key-Pair-Id=K")
        assertEquals(Instant.ofEpochSecond(1900000000), b.signed!!.expiresAt)
        assertEquals(false, b.signed!!.expired)
        assertTrue(b.redactedUrl.contains("Policy=REDACTED"))
        val bad = r.classify("https://d1.cloudfront.net/f.zip?Policy=%%%&Signature=x&Key-Pair-Id=K")
        assertNull(bad.signed!!.expiresAt)
    }

    @Test fun azureSas() {
        val c = r.classify("https://acct.blob.core.windows.net/c/f.iso?sv=2022-11-02&ss=b&srt=o&sp=r&se=2026-11-18T10:00:00Z&st=2026-11-18T00:00:00Z&spr=https&sig=AbC%2Bdef%3D")
        assertEquals("Azure Shared Access Signature", c.signed!!.provider)
        assertEquals(Instant.parse("2026-11-18T10:00:00Z"), c.signed!!.expiresAt)
        assertEquals(true, c.signed!!.expired)
        assertTrue(c.signed!!.notes.any { it.contains("fresh URL") })
        assertEquals("Azure Blob Storage (storage)", c.cdn)
        assertTrue(c.redactedUrl.contains("sig=REDACTED"))
    }

    @Test fun googleCloudStorage() {
        val v4 = r.classify("https://storage.googleapis.com/b/o.bin?X-Goog-Algorithm=GOOG4-RSA-SHA256&X-Goog-Credential=sa%40p.iam&X-Goog-Date=20261119T120000Z&X-Goog-Expires=900&X-Goog-SignedHeaders=host&X-Goog-Signature=0011")
        assertEquals("Google Cloud Storage V4 signed URL", v4.signed!!.provider)
        assertEquals(Instant.parse("2026-11-19T12:15:00Z"), v4.signed!!.expiresAt)
        val v2 = r.classify("https://storage.googleapis.com/b/o.bin?GoogleAccessId=sa@p&Expires=1795000000&Signature=AAA")
        assertEquals("Google Cloud Storage V2 signed URL", v2.signed!!.provider)
    }

    @Test fun akamaiGoogleVideoNginxGeneric() {
        val ak = r.classify("https://example-vh.akamaihd.net/i/v.mp4/master.m3u8?hdnts=st=1700000000~exp=1795000000~acl=/*~hmac=0f0f")
        assertEquals("Akamai token authorization", ak.signed!!.provider)
        assertEquals(Instant.ofEpochSecond(1795000000), ak.signed!!.expiresAt)
        assertEquals("Akamai", ak.cdn)
        val gv = r.classify("https://rr1---sn-abc.googlevideo.com/videoplayback?expire=1795000000&sig=AOq0&id=o-1")
        assertEquals("Google Video signed URL", gv.signed!!.provider)
        val ng = r.classify("https://dl.example.org/f.bin?md5=Zm9v&expires=1600000000")
        assertEquals("nginx secure_link", ng.signed!!.provider); assertEquals(true, ng.signed!!.expired)
        val gen = r.classify("https://api.example.org/file/42?token=abc.def&e=1795000000")
        assertEquals("generic token/signature parameter", gen.signed!!.provider)
        assertTrue(UrlKind.AUTHENTICATION_DEPENDENT in gen.kinds)
        assertEquals(Instant.ofEpochSecond(1795000000), gen.signed!!.expiresAt)
        val ms = r.classify("https://dl.example.org/f.bin?token=x&expires=1795000000123")
        assertEquals(Instant.ofEpochMilli(1795000000123), ms.signed!!.expiresAt)
    }

    @Test fun sessionAndCredentials() {
        val s = r.classify("https://shop.example.org/file;jsessionid=ABC123?x=1")
        assertTrue(UrlKind.SESSION_DEPENDENT in s.kinds)
        val p = r.classify("https://example.org/f?PHPSESSID=abc")
        assertTrue(UrlKind.SESSION_DEPENDENT in p.kinds)
        val u = r.classify("ftp://user:hunter2@ftp.example.org/pub/f.iso")
        assertTrue(UrlKind.AUTHENTICATION_DEPENDENT in u.kinds)
        assertFalse(u.redactedUrl.contains("hunter2")); assertFalse(u.redactedUrl.contains("user:"))
        assertTrue(UrlKind.PROTOCOL_SPECIFIC in u.kinds); assertEquals("ftp", u.protocol!!.id)
    }

    @Test fun cdnRecognition() {
        val cases = mapOf(
            "a.akamaized.net" to "Akamai", "x.fastly.net" to "Fastly", "y.b-cdn.net" to "Bunny CDN", "z.azureedge.net" to "Azure CDN",
            "cdn.jsdelivr.net" to "jsDelivr", "scontent.xx.fbcdn.net" to "Meta CDN", "dl.dropboxusercontent.com" to "Dropbox (storage)",
            "pub-123.r2.dev" to "Cloudflare R2 (storage)", "abc.llnwd.net" to "Edgio/Limelight", "f.vimeocdn.com" to "Vimeo CDN",
        )
        for ((host, cdn) in cases) assertEquals(cdn, UrlResolver.cdnOf(host), host)
        assertNull(UrlResolver.cdnOf("notcloudfront.net.example.org"))
        assertNull(UrlResolver.cdnOf("example.org"))
    }

    @Test fun manifestHints() {
        assertEquals("hls", r.classify("https://x/y/index.m3u8?a=1").manifestHint)
        assertEquals("dash-mpd", r.classify("https://x/stream.mpd").manifestHint)
        assertEquals("smooth-client-manifest", r.classify("https://x/v.ism/Manifest").manifestHint)
        assertEquals("dash-mpd", r.classify("https://x/v.isml/manifest(format=mpd-time-csf)").manifestHint)
        assertEquals("hls", r.classify("https://x.streaming.media.azure.net/l/v.ism/manifest(format=m3u8-aapl)").manifestHint)
        assertEquals("hds-f4m", r.classify("https://x/manifest.f4m").manifestHint)
        assertEquals("pls", r.classify("https://x/radio.pls").manifestHint)
        assertEquals("hls", r.classify("https://x/api/stream?format=m3u8").manifestHint)
        assertNull(r.classify("https://x/video.mp4").manifestHint)
    }

    @Test fun magnetV1HexAndBase32() {
        val m = r.classify("magnet:?xt=urn:btih:C12FE1C06BBA254A9DC9F519B335AA7C1367A88A&dn=Ubuntu%20ISO&tr=udp%3A%2F%2Ftracker.example.org%3A1337&tr=https%3A%2F%2Ft2.example%2Fannounce&ws=https%3A%2F%2Fmirror.example%2Fu.iso&xl=4000000000&so=0,2,4-6&x.pe=10.0.0.1:6881")
        assertTrue(UrlKind.MAGNET in m.kinds); assertFalse(UrlKind.DIRECT in m.kinds)
        val l = m.magnet!!
        assertEquals(listOf("c12fe1c06bba254a9dc9f519b335aa7c1367a88a"), l.btih)
        assertEquals("Ubuntu ISO", l.displayName)
        assertEquals(listOf("udp://tracker.example.org:1337", "https://t2.example/announce"), l.trackers)
        assertEquals(listOf("https://mirror.example/u.iso"), l.webSeeds)
        assertEquals(4_000_000_000L, l.exactLength)
        assertEquals("0,2,4-6", l.selectOnly)
        assertEquals(listOf("10.0.0.1:6881"), l.peers)
        assertTrue(l.issues.isEmpty(), l.issues.toString())
        assertTrue(l.isValid)
        val b32 = r.parseMagnet("magnet:?xt=urn:btih:YEX6DQDLXISUVHOJ6UM3GNNKPQJWPKEK")
        assertEquals(listOf("c12fe1c06bba254a9dc9f519b335aa7c1367a88a"), b32.btih)
    }

    @Test fun magnetV2AndHybrid() {
        val mh = "1220" + "ab".repeat(32)
        val v2 = r.parseMagnet("magnet:?xt=urn:btmh:$mh&dn=x")
        assertEquals(listOf(mh), v2.btmh); assertFalse(v2.isHybrid)
        val hy = r.parseMagnet("magnet:?xt=urn:btih:${"0".repeat(40)}&xt=urn:btmh:$mh")
        assertTrue(hy.isHybrid)
        val numbered = r.parseMagnet("magnet:?xt.1=urn:btih:${"1".repeat(40)}&xt.2=urn:sha1:ABC&kt=linux+iso")
        assertEquals(1, numbered.btih.size); assertEquals(listOf("urn:sha1:ABC"), numbered.otherTopics)
        assertEquals(listOf("linux", "iso"), numbered.keywords)
    }

    @Test fun magnetInvalid() {
        val bad = r.parseMagnet("magnet:?xt=urn:btih:XYZ&xl=-5&so=a&foo=1")
        assertFalse(bad.isValid)
        assertTrue(bad.issues.any { it.contains("btih") }); assertTrue(bad.issues.any { it.contains("xl") })
        assertTrue(bad.issues.any { it.contains("so") }); assertTrue(bad.issues.any { it.contains("foo") })
        assertTrue(bad.issues.any { it.contains("no exact topic") })
        assertTrue(r.parseMagnet("magnet:xt=urn:btih:${"0".repeat(40)}").issues.any { it.contains("magnet:?") })
        assertTrue(r.parseMagnet("magnet:?xt=urn:btmh:1220abcd").issues.any { it.contains("btmh") })
        assertTrue(r.parseMagnet("magnet:?xt=notaurn").issues.any { it.contains("URN") })
    }

    @Test fun base32Decoder() {
        assertEquals("66", UrlResolver.base32ToHex("MY"))
        assertNull(UrlResolver.base32ToHex("1!"))
    }

    @Test fun ed2kLinks() {
        val c = r.classify("ed2k://|file|The%20File.avi|734003200|0123456789ABCDEF0123456789ABCDEF|h=AICHHASH|/")
        assertTrue(UrlKind.ED2K in c.kinds)
        val e = c.ed2k!!
        assertEquals("file", e.type); assertEquals("The File.avi", e.fileName); assertEquals(734003200L, e.size)
        assertEquals("0123456789abcdef0123456789abcdef", e.md4); assertEquals("AICHHASH", e.aich); assertTrue(e.issues.isEmpty())
        assertEquals("server", r.parseEd2k("ed2k://|server|10.0.0.1|4661|/").type)
        assertEquals("10.0.0.1:4661", r.parseEd2k("ed2k://|server|10.0.0.1|4661|/").server)
        assertEquals("serverlist", r.parseEd2k("ed2k://|serverlist|http://x/server.met|/").type)
        assertTrue(r.parseEd2k("ed2k://|file|x|notanumber|zz|/").issues.size >= 2)
        assertEquals("invalid", r.parseEd2k("ed2k://file/x").type)
        assertTrue(r.parseEd2k("ed2k://|weird|x|/").issues.any { it.contains("unknown") })
    }

    @Test fun dataAndBlob() {
        val d = r.classify("data:image/png;base64,iVBORw0KGgo=")
        assertTrue(UrlKind.DATA in d.kinds)
        assertEquals("image/png", d.data!!.mediaType); assertTrue(d.data!!.base64); assertEquals(8, d.data!!.decodedBytes)
        assertEquals("data:image/png;base64,<12 chars>", d.redactedUrl)
        val t = r.parseDataUri("data:,Hello%2C%20World")
        assertEquals("text/plain", t.mediaType); assertFalse(t.base64); assertEquals(12, t.decodedBytes)
        val b = r.classify("blob:https://www.example.org/550e8400-e29b-41d4-a716-446655440000")
        assertTrue(UrlKind.BLOB in b.kinds); assertTrue(UrlKind.SESSION_DEPENDENT in b.kinds)
        assertTrue(b.notes.any { it.contains("https://www.example.org") })
    }

    @Test fun ipfsForms() {
        val cid0 = "QmYwAPJzv5CZsnA625s3Xf2nemtYgPpHdWEz79ojWnPbdG"
        val a = r.classify("ipfs://$cid0/readme.txt")
        assertTrue(UrlKind.IPFS in a.kinds); assertEquals(cid0, a.ipfs!!.id); assertEquals(0, a.ipfs!!.cidVersion); assertEquals("/readme.txt", a.ipfs!!.path)
        val gw = r.classify("https://ipfs.io/ipfs/bafybeigdyrzt5sfp7udm7hu76uh7y26nf3efuylqabf3oclgtqy55fbzdi/wiki")
        assertEquals(1, gw.ipfs!!.cidVersion); assertEquals("ipfs.io", gw.ipfs!!.gateway); assertEquals("IPFS gateway", gw.cdn)
        val sub = r.classify("https://bafybeigdyrzt5sfp7udm7hu76uh7y26nf3efuylqabf3oclgtqy55fbzdi.ipfs.dweb.link/x")
        assertEquals("ipfs", sub.ipfs!!.namespace); assertEquals("dweb.link", sub.ipfs!!.gateway)
        val n = r.classify("ipns://example.org")
        assertTrue(UrlKind.IPNS in n.kinds)
    }

    @Test fun realTimeAndOtherSchemes() {
        for (u in listOf("rtmp://live.example.org/app/stream", "rtsp://cam.local:554/h264", "srt://1.2.3.4:9000?mode=caller", "rtmps://x/y", "rist://1.2.3.4:5000")) {
            val c = r.classify(u)
            assertTrue(UrlKind.REAL_TIME_STREAM in c.kinds, u)
            assertFalse(UrlKind.DIRECT in c.kinds, u)
            assertTrue(c.protocol!!.isRealTime, u)
        }
        assertTrue(UrlKind.LOCAL in r.classify("content://media/external/video/1").kinds)
        assertTrue(UrlKind.LOCAL in r.classify("file:///sdcard/Download/a.mp4").kinds)
        val unknown = r.classify("foo+bar://x/y")
        assertTrue(UrlKind.UNKNOWN_SCHEME in unknown.kinds); assertNull(unknown.protocol)
        val invalid = r.classify("just some words")
        assertTrue(UrlKind.INVALID in invalid.kinds)
        assertEquals("webdav", r.classify("davs://nas.local/share/f.mkv").protocol!!.id)
        assertEquals("smb", r.classify("smb://nas/share/f.mkv").protocol!!.id)
        assertEquals("nntp", r.classify("news:comp.lang.kotlin").protocol!!.id)
    }

    @Test fun hostParsing() {
        assertEquals("[::1]", UrlResolver.hostOf("http://[::1]:8080/x"))
        assertEquals("example.org", UrlResolver.hostOf("https://u:p@Example.org:443/x?y#z"))
        assertNull(UrlResolver.hostOf("magnet:?xt=1"))
        assertEquals(mapOf("a" to "1", "b c" to "d&e"), UrlResolver.queryParams("a=1&b+c=d%26e&a=2"))
        assertNotNull(r.classify("HTTPS://EXAMPLE.ORG/A.MP4").protocol)
        assertEquals("mp4", r.classify("HTTPS://EXAMPLE.ORG/A.MP4").extension)
    }
}
