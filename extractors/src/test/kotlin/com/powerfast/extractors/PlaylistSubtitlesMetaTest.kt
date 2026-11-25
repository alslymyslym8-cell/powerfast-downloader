package com.powerfast.extractors

import com.powerfast.extractors.meta.SegmentPlanner
import com.powerfast.extractors.meta.Segment
import com.powerfast.extractors.meta.Sidecars
import com.powerfast.extractors.meta.SponsorBlockClient
import com.powerfast.extractors.playlist.DownloadArchive
import com.powerfast.extractors.playlist.ListEditor
import com.powerfast.extractors.playlist.ListFilters
import com.powerfast.extractors.playlist.ListOrder
import com.powerfast.extractors.playlist.ListPlanner
import com.powerfast.extractors.playlist.SkipReason
import com.powerfast.extractors.playlist.SourceSync
import com.powerfast.extractors.subtitles.Cue
import com.powerfast.extractors.subtitles.SubtitleConverter
import com.powerfast.extractors.subtitles.SubtitleException
import com.powerfast.extractors.subtitles.SubtitleSelector
import com.powerfast.plugins.net.HttpFetcher
import com.powerfast.plugins.net.HttpRequest
import com.powerfast.plugins.net.HttpResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class PlaylistSubtitlesMetaTest {
    private fun item(id: String, title: String, date: String? = null, size: Long? = null, age: Int? = null, dur: Double? = null) = MediaInfo(id, "https://s.example.org/$id", "ex", title,
        published = date, ageLimit = age, durationSeconds = dur, formats = listOf(MediaFormat("f", "https://c.example.org/$id.mp4", FormatKind.MUXED, "mp4", sizeBytes = size)))
    private val list = MediaList("pl", "https://s.example.org/pl", "ex", "My List", listOf(
        item("a", "Intro trailer", "2026-01-01", 100, null, 30.0), item("b", "Lesson 1", "2026-02-01", 5000, null, 700.0), item("c", "Lesson 2", "Tue, 03 Mar 2026 10:00:00 GMT", 9000, 18, 800.0),
        item("d", "Lesson 3", "20260401", 7000, null, 900.0), item("e", "Lesson 4", null, 7000, null, 1000.0)))

    private fun skips(f: ListFilters, archive: DownloadArchive? = null, deselected: Set<String> = emptySet()) = ListPlanner.plan(list, f, archive, deselected).map { it.skip }

    @Test
    fun dateMatchSizeAgeAndRangeFilters() {
        assertEquals(listOf(SkipReason.DATE, null, null, SkipReason.DATE, SkipReason.DATE), skips(ListFilters(dateAfter = LocalDate.parse("2026-01-15"), dateBefore = LocalDate.parse("2026-03-31"))))
        assertEquals(listOf(SkipReason.MATCH_FILTER, null, null, null, null), skips(ListFilters(match = listOf("!title*=trailer", "duration>60"))))
        assertEquals(listOf(SkipReason.SIZE, null, SkipReason.SIZE, null, null), skips(ListFilters(minSizeBytes = 1000, maxSizeBytes = 8000)))
        assertEquals(listOf(null, null, SkipReason.AGE_LIMIT, null, null), skips(ListFilters(ageLimit = 13)))
        assertEquals(listOf(null, SkipReason.RANGE, null, null, null), skips(ListFilters(ranges = "1,3-")))
        assertEquals(listOf(null, null, SkipReason.MAX_DOWNLOADS, SkipReason.MAX_DOWNLOADS, SkipReason.MAX_DOWNLOADS), skips(ListFilters(maxDownloads = 2)))
        assertEquals(listOf(null, SkipReason.DESELECTED, null, null, null), skips(ListFilters(), deselected = setOf("b")))
        assertThrows(IllegalArgumentException::class.java) { skips(ListFilters(match = listOf("nonsense"))) }
    }

    @Test
    fun archiveSkipsAndBreakOnExistingStops() {
        val archive = DownloadArchive.parse("# done\nex b\nother a\n")
        assertEquals(listOf(null, SkipReason.IN_ARCHIVE, null, null, null), skips(ListFilters(), archive))
        assertEquals(listOf(null, SkipReason.IN_ARCHIVE, SkipReason.MAX_DOWNLOADS, SkipReason.MAX_DOWNLOADS, SkipReason.MAX_DOWNLOADS), skips(ListFilters(breakOnExisting = true), archive))
        assertTrue(archive.add("ex", "c")); assertFalse(archive.add("ex", "c"))
        assertEquals("ex b\nother a\nex c\n", archive.serialize())
        assertTrue(ListPlanner.shouldAbort(3, 3)); assertFalse(ListPlanner.shouldAbort(2, 3)); assertFalse(ListPlanner.shouldAbort(99, null))
    }

    @Test
    fun orderingRenamingAndAlbumOptions() {
        assertEquals(listOf("e", "d", "c", "b", "a"), ListEditor.order(list.entries, ListOrder.REVERSE).map { it.id })
        assertEquals(listOf("d", "c", "b", "a", "e"), ListEditor.order(list.entries, ListOrder.DATE_NEWEST).map { it.id })
        val r1 = ListEditor.order(list.entries, ListOrder.RANDOM, seed = 7).map { it.id }
        assertEquals(r1, ListEditor.order(list.entries, ListOrder.RANDOM, seed = 7).map { it.id })
        assertEquals(setOf("a", "b", "c", "d", "e"), r1.toSet())
        assertEquals("03 - Lesson 2", ListEditor.bulkRename(list.entries, "{index} - {title}")[2].title)
        val album = ListEditor.asAlbum(list, "Various")
        assertTrue(album.all { it.album == "My List" && it.artist == "Various" })
        assertEquals("b", ListEditor.entryFor(list, "https://s.example.org/b")?.id)
        assertNull(ListEditor.entryFor(list, "https://s.example.org/zzz"))
    }

    @Test
    fun subscriptionsFutureOnlySyncAndRetryMissing() {
        val old = list.copy(entries = list.entries.take(3))
        var sub = SourceSync.subscribe(old, futureOnly = true)
        assertTrue(SourceSync.plan(sub, old).toDownload.isEmpty())
        var plan = SourceSync.plan(sub, list)
        assertEquals(listOf("d", "e"), plan.toDownload.map { it.id })
        sub = SourceSync.markDownloaded(sub, "d"); sub = SourceSync.markFailed(sub, "e")
        plan = SourceSync.plan(sub, list.copy(entries = list.entries.filter { it.id != "d" }))
        assertTrue(plan.toDownload.isEmpty())
        assertEquals(listOf("e"), plan.toRetry.map { it.id })
        assertEquals(setOf("d"), plan.removedAtSource)
        assertEquals(5, SourceSync.plan(SourceSync.subscribe(old, futureOnly = false), list).toDownload.size)
    }

    // ---- subtitles ----

    private val srt = "1\r\n00:00:01,000 --> 00:00:03,500\r\nمرحبا\r\nHello\r\n\r\n2\r\n00:01:00,000 --> 00:01:02,000\r\n<i>Bye</i>\r\n"

    @Test
    fun srtToVttAndBack() {
        val vtt = SubtitleConverter.convert(srt, "vtt")
        assertTrue(vtt.startsWith("WEBVTT\n\n00:00:01.000 --> 00:00:03.500\nمرحبا\nHello\n"))
        val back = SubtitleConverter.convert(vtt, "srt")
        assertEquals(SubtitleConverter.parse(srt), SubtitleConverter.parse(back))
        assertTrue(back.contains("2\n00:01:00,000 --> 00:01:02,000\n<i>Bye</i>"))
    }

    @Test
    fun vttWithHeadersNotesShortTimestampsAndVoiceTags() {
        val vtt = "WEBVTT - Title\nKind: captions\n\nNOTE a comment\n\nintro\n00:01.500 --> 00:04.000 align:start position:10%\n<v Sam>Hi <c.yellow>there</c></v>\n\n01:00:00.000 --> 01:00:01.000\nLate\n"
        val cues = SubtitleConverter.parse(vtt)
        assertEquals(listOf(Cue(1500, 4000, "Hi there"), Cue(3_600_000, 3_601_000, "Late")), cues)
        assertThrows(SubtitleException::class.java) { SubtitleConverter.parse("just text") }
        assertThrows(SubtitleException::class.java) { SubtitleConverter.convert(srt, "ass") }
    }

    @Test
    fun cuesFollowACutPlan() {
        val cues = listOf(Cue(0, 1000, "a"), Cue(5000, 7000, "b"), Cue(11000, 12000, "c"))
        assertEquals(listOf(Cue(0, 1000, "a"), Cue(4000, 5000, "c")), SubtitleConverter.shift(cues, listOf(0L to 3000L, 10000L to 13000L)))
    }

    @Test
    fun subtitleLanguageSelectionPrefersManualTracks() {
        val tracks = listOf(SubtitleTrack("https://c.example.org/en-auto.vtt", "en", null, "vtt", automatic = true), SubtitleTrack("https://c.example.org/en.srt", "en-US", null, "srt"),
            SubtitleTrack("https://c.example.org/ar.vtt", "ar", null, "vtt"), SubtitleTrack("https://c.example.org/fr.vtt", "fr", null, "vtt", automatic = true))
        assertEquals(listOf("https://c.example.org/ar.vtt", "https://c.example.org/en.srt"), SubtitleSelector.select(tracks, listOf("ar", "en", "de")).map { it.url })
        assertTrue(SubtitleSelector.select(tracks, listOf("fr"), allowAutomatic = false).isEmpty())
        assertEquals(4, SubtitleSelector.select(tracks, listOf("all")).size)
        assertEquals(listOf("en", "en-US", "ar", "fr"), SubtitleSelector.languages(tracks))
    }

    // ---- metadata ----

    @Test
    fun infoJsonRedactsSignedUrlsAndRoundTrips() {
        val info = MediaInfo("id1", "https://s.example.org/v?session=abc", "ex", "T", durationSeconds = 10.0, chapters = listOf(Chapter(0.0, 5.0, "A")),
            formats = listOf(MediaFormat("f1", "https://c.example.org/v.mp4?token=SIGNED123456", FormatKind.MUXED, "mp4", height = 720)))
        val redacted = Sidecars.infoJson(info)
        assertFalse(redacted.contains("SIGNED123456"))
        val read = Sidecars.readInfoJson(redacted)!!
        assertEquals("T", read.title); assertEquals(720, read.formats.single().height); assertEquals(1, read.chapters.size)
        assertFalse(Sidecars.canResumeFrom(read))
        val kept = Sidecars.readInfoJson(Sidecars.infoJson(info, keepUrls = true))!!
        assertTrue(Sidecars.canResumeFrom(kept))
        assertEquals("https://c.example.org/v.mp4?token=SIGNED123456", kept.formats.single().url)
        assertNull(Sidecars.readInfoJson("[]"))
    }

    @Test
    fun shortcutFilesCannotBeInjected() {
        assertEquals("[InternetShortcut]\r\nURL=https://a.example.org/x  [Evil] IconFile=\\\\h\\s\r\n", Sidecars.urlShortcut("https://a.example.org/x\r\n[Evil]\nIconFile=\\\\h\\s"))
        assertTrue(Sidecars.weblocShortcut("https://a.example.org/?a=1&b=<2>").contains("<string>https://a.example.org/?a=1&amp;b=&lt;2&gt;</string>"))
        val d = Sidecars.desktopShortcut("https://a.example.org/", "Name\nExec=rm -rf")
        assertTrue(d.contains("Type=Link")); assertFalse(d.lines().any { it.startsWith("Exec=") })
    }

    @Test
    fun tagsChaptersAndFfmetadata() {
        val info = MediaInfo("i", "https://s.example.org/v?token=zzzzzzzz", "ex", "Song", uploader = "Chan", album = "LP", published = "2026-05-06T10:00:00Z")
        val tags = Sidecars.tags(info, trackNumber = 3, albumArtist = "VA")
        assertEquals("Chan", tags["artist"]); assertEquals("VA", tags["album_artist"]); assertEquals("3", tags["track"]); assertEquals("2026-05-06", tags["date"])
        assertFalse(tags.getValue("purl").contains("zzzzzzzz"))
        val ch = Sidecars.chaptersFromDescription("Notes\n0:00 Intro\n1:30 - Part = one\n(1:02:03) End\nbye", 4000.0)
        assertEquals(listOf(Chapter(0.0, 90.0, "Intro"), Chapter(90.0, 3723.0, "Part = one"), Chapter(3723.0, 4000.0, "End")), ch)
        assertTrue(Sidecars.chaptersFromDescription("5:00 Not from zero\n6:00 x", 900.0).isEmpty())
        val ff = Sidecars.ffmetadata(ch, mapOf("title" to "A;B"))
        assertTrue(ff.startsWith(";FFMETADATA1\ntitle=A\\;B\n[CHAPTER]\nTIMEBASE=1/1000\nSTART=0\nEND=90000\ntitle=Intro\n"))
        assertTrue(ff.contains("title=Part \\= one"))
    }

    // ---- segments ----

    private val answer = """[{"videoID":"other111111","segments":[{"segment":[1,2],"category":"sponsor","actionType":"skip","UUID":"x"}]},
      {"videoID":"vid00000001","segments":[{"segment":[100.5,130],"category":"sponsor","actionType":"skip","UUID":"u1"},{"segment":[10,20],"category":"intro","actionType":"skip","UUID":"u2"},
      {"segment":[120,140],"category":"sponsor","actionType":"skip","UUID":"u3"},{"segment":[50,40],"category":"sponsor","actionType":"skip","UUID":"bad"}]}]"""

    @Test
    fun segmentLookupSendsOnlyAHashPrefix() {
        val requests = ArrayList<HttpRequest>()
        val http = HttpFetcher { r -> requests += r; HttpResponse(200, emptyMap(), answer.toByteArray()) }
        val segs = SponsorBlockClient(http, "https://sb.example.org/").segments("vid00000001", setOf("sponsor", "intro"))
        assertEquals(listOf("u2", "u1", "u3"), segs.map { it.uuid })
        val url = requests.single().url
        assertFalse(url.contains("vid00000001"))
        assertTrue(url.startsWith("https://sb.example.org/api/skipSegments/${SponsorBlockClient.hashPrefix("vid00000001")}?"))
        assertEquals(4, SponsorBlockClient.hashPrefix("vid00000001").length)
        assertTrue(SponsorBlockClient(HttpFetcher { HttpResponse(404) }).segments("vid00000001").isEmpty())
        assertThrows(IllegalArgumentException::class.java) { SponsorBlockClient(http, "http://sb.example.org") }
        assertThrows(IllegalArgumentException::class.java) { SponsorBlockClient(http, "https://127.0.0.1") }
        assertThrows(IllegalArgumentException::class.java) { SponsorBlockClient(http).segments("v", setOf("nope")) }
    }

    @Test
    fun segmentsBecomeChaptersOrKeepRanges() {
        val segs = SponsorBlockClient.parse(answer, "vid00000001", setOf("sponsor", "intro"))
        assertEquals(listOf(10.0 to 20.0, 100.5 to 140.0), SegmentPlanner.merge(segs, 200.0))
        val keep = SegmentPlanner.keepRanges(segs, 200.0)
        assertEquals(listOf(0.0 to 10.0, 20.0 to 100.5, 140.0 to 200.0), keep)
        val chapters = SegmentPlanner.asChapters(segs, 200.0, existing = listOf(Chapter(0.0, 60.0, "One"), Chapter(60.0, 200.0, "Two")))
        assertEquals(listOf("One", "[intro]", "One", "Two", "[sponsor]", "Two"), chapters.map { it.title })
        assertEquals(200.0, chapters.last().endSeconds)
        val remapped = SegmentPlanner.remapChapters(listOf(Chapter(0.0, 60.0, "One"), Chapter(60.0, 200.0, "Two")), keep)
        assertEquals(listOf(Chapter(0.0, 50.0, "One"), Chapter(50.0, 150.5, "Two")), remapped)
        assertEquals(listOf(0.3 to 200.0).size, SegmentPlanner.keepRanges(listOf(Segment(0.0, 0.3, "intro", "skip", null)), 200.0).size)
        assertNotNull(keep)
    }
}
