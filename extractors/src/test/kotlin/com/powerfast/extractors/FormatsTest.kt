package com.powerfast.extractors

import com.powerfast.extractors.formats.CodecFamily
import com.powerfast.extractors.formats.CodecInfo
import com.powerfast.extractors.formats.DeviceSupport
import com.powerfast.extractors.formats.DynamicRange
import com.powerfast.extractors.formats.FormatFilter
import com.powerfast.extractors.formats.FormatSelector
import com.powerfast.extractors.formats.FormatSort
import com.powerfast.extractors.formats.Preset
import com.powerfast.extractors.formats.SelectorException
import com.powerfast.extractors.formats.Variants
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FormatsTest {
    private fun v(id: String, h: Int, codec: String, ext: String = "mp4", br: Int = h * 3, size: Long? = h * 1000L, fps: Double = 30.0) =
        MediaFormat(id, "https://c.example.org/$id.$ext", FormatKind.VIDEO, ext, width = h * 16 / 9, height = h, fps = fps, vcodec = codec, bitrateKbps = br, sizeBytes = size)
    private fun a(id: String, codec: String, ext: String, br: Int, lang: String? = null, original: Boolean? = null) =
        MediaFormat(id, "https://c.example.org/$id.$ext", FormatKind.AUDIO, ext, acodec = codec, bitrateKbps = br, sizeBytes = br * 100L, language = lang, originalAudio = original)
    private fun m(id: String, h: Int, ext: String = "mp4") =
        MediaFormat(id, "https://c.example.org/$id.$ext", FormatKind.MUXED, ext, height = h, vcodec = "avc1.64001f", acodec = "mp4a.40.2", bitrateKbps = h * 2, sizeBytes = h * 900L)

    private val formats = listOf(
        v("v2160av1", 2160, "av01.0.12M.10.0.110.09.16.09.0", "mp4"), v("v2160vp9", 2160, "vp09.02.51.10.01.09.16.09.01", "webm"),
        v("v1080avc", 1080, "avc1.640028"), v("v1080vp9", 1080, "vp09.00.40.08", "webm"), v("v720avc", 720, "avc1.64001f"), v("v480avc", 480, "avc1.4d401e"),
        a("a-opus", "opus", "webm", 160, "en", true), a("a-aac", "mp4a.40.2", "m4a", 128, "en", true), a("a-aac-ar", "mp4a.40.2", "m4a", 128, "ar", false),
        m("m720", 720), m("m360", 360),
    )

    @Test
    fun codecFamiliesAndDynamicRangeAreRecognised() {
        assertEquals(CodecFamily.AV1, CodecInfo.family("av01.0.12M.10"))
        assertEquals(CodecFamily.HEVC, CodecInfo.family("hvc1.2.4.L153.B0"))
        assertEquals(CodecFamily.DOLBY_VISION, CodecInfo.family("dvh1.05.06"))
        assertEquals(CodecFamily.VVC, CodecInfo.family("vvc1.1.L51.CQA"))
        assertEquals(CodecFamily.AAC, CodecInfo.family("mp4a.40.2"))
        assertEquals(CodecFamily.MP3, CodecInfo.family("mp4a.40.34"))
        assertEquals(CodecFamily.UNKNOWN, CodecInfo.family("xyz1"))
        assertEquals(DynamicRange.HDR10, CodecInfo.dynamicRange("vp09.02.51.10.01.09.16.09.01"))
        assertEquals(DynamicRange.HLG, CodecInfo.dynamicRange("av01.0.12M.10.0.110.09.18.09.0"))
        assertEquals(DynamicRange.DOLBY_VISION, CodecInfo.dynamicRange("dvhe.08.07"))
        assertEquals(DynamicRange.SDR, CodecInfo.dynamicRange("avc1.640028"))
        assertEquals(DynamicRange.UNKNOWN, CodecInfo.dynamicRange("vp09.00.40.08"))
        assertEquals("4K", CodecInfo.resolutionLabel(3840, 2160))
        assertEquals("8K", CodecInfo.resolutionLabel(7680, 4320))
        assertEquals("1080p", CodecInfo.resolutionLabel(1080, 1920))
        assertNull(CodecInfo.resolutionLabel(null, null))
    }

    @Test
    fun defaultSortPutsHighestResolutionThenBetterCodecFirst() {
        val sorted = FormatSort.parse(FormatSort.DEFAULT).sort(formats.filter { it.kind == FormatKind.VIDEO })
        assertEquals("v2160av1", sorted[0].id)
        assertEquals(listOf(2160, 2160, 1080, 1080, 720, 480), sorted.map { it.height })
    }

    @Test
    fun sortStringLimitsPreferencesAndReverse() {
        val videos = formats.filter { it.kind == FormatKind.VIDEO }
        assertEquals("v1080avc", FormatSort.parse("res:1080,codec:avc").sort(videos)[0].id)
        assertEquals("v1080vp9", FormatSort.parse("res:1080,codec:vp9").sort(videos)[0].id)
        assertEquals("v480avc", FormatSort.parse("+res").sort(videos)[0].id)
        assertEquals("v2160vp9", FormatSort.parse("free,res").sort(videos)[0].id)
        assertEquals("a-aac-ar", FormatSort.parse("lang:ar,br").sort(formats.filter { it.kind == FormatKind.AUDIO })[0].id)
        assertEquals("a-opus", FormatSort.parse("lang,br").sort(formats.filter { it.kind == FormatKind.AUDIO })[0].id)
        assertThrows(IllegalArgumentException::class.java) { FormatSort.parse("res,bogus") }
    }

    @Test
    fun selectionExpressions() {
        fun ids(expr: String, sort: String = FormatSort.DEFAULT) = FormatSelector.select(expr, formats, FormatSort.parse(sort))?.formats?.map { it.id }
        assertEquals(listOf("v2160av1", "a-opus"), ids("bv+ba"))
        assertEquals(listOf("m720"), ids("b"))
        assertEquals(listOf("m360"), ids("w"))
        assertEquals(listOf("v720avc", "a-aac"), ids("bv[height<=720]+ba[ext=m4a]"))
        assertEquals(listOf("v1080vp9"), ids("bv[height=1080][vcodec^=vp09]"))
        assertEquals(listOf("m720"), ids("bv[height>4000]+ba/b"))
        assertEquals(listOf("a-aac-ar"), ids("ba[lang=ar]"))
        assertEquals(listOf("v480avc"), ids("v480avc"))
        assertEquals(listOf("v720avc", "v480avc"), ids("all[kind=video][height<1000]"))
        assertNull(ids("bv[height>4000]"))
        assertEquals(listOf("v2160av1"), ids("bv[size>1M]"))
        assertEquals(2, FormatSelector.candidates("bv[height>4000]+ba/b/w", formats).size)
    }

    @Test
    fun missingValuesFailUnlessLenient() {
        val unknown = listOf(MediaFormat("x", "https://c.example.org/x.mp4", FormatKind.MUXED, "mp4"))
        assertNull(FormatSelector.select("b[height<=720]", unknown))
        assertEquals("x", FormatSelector.select("b[height<=?720]", unknown)!!.formats.single().id)
    }

    @Test
    fun badExpressionsAreErrorsNotGuesses() {
        for (bad in listOf("bv+", "b[height<=720", "b[colour=red]", "b[height<=abc]", "/b", "b[ext<mp4]")) {
            assertThrows(SelectorException::class.java) { FormatSelector.select(bad, formats) }
        }
    }

    @Test
    fun filtersAndUnsupportedFormatsAreHidden() {
        val f = FormatFilter(kinds = setOf(FormatKind.VIDEO), maxHeight = 1080, videoFamilies = setOf(CodecFamily.AVC))
        assertEquals(listOf("v1080avc", "v720avc", "v480avc"), formats.filter { f.accepts(it) }.map { it.id })
        val hide = FormatFilter(hideUnsupported = DeviceSupport.BASELINE.copy(maxHeight = 1080))
        val shown = formats.filter { hide.accepts(it) }.map { it.id }
        assertFalse("v2160av1" in shown); assertFalse("v2160vp9" in shown)
        assertTrue("v1080vp9" in shown && "a-opus" in shown)
        assertFalse(DeviceSupport.BASELINE.supports(v("dv", 1080, "dvh1.05.06")))
        assertEquals(listOf("a-aac-ar"), formats.filter { FormatFilter(kinds = setOf(FormatKind.AUDIO), language = "ar-SA").accepts(it) }.map { it.id })
    }

    @Test
    fun presetsAndVariants() {
        val variants = Variants.of(formats, DeviceSupport.BASELINE.copy(maxHeight = 1080))
        val byPreset = variants.associateBy { it.preset }
        assertEquals(listOf("v1080avc", "a-opus"), byPreset.getValue(Preset.BALANCED_1080).selected.formats.map { it.id })
        assertEquals(listOf("a-opus"), byPreset.getValue(Preset.AUDIO_ONLY).selected.formats.map { it.id })
        assertEquals(listOf("m720"), byPreset.getValue(Preset.MOST_COMPATIBLE_MP4).selected.formats.map { it.id })
        assertEquals(listOf("v480avc", "a-aac"), byPreset.getValue(Preset.DATA_SAVER_480).selected.formats.map { it.id }.let { listOf(it[0], "a-aac") })
        assertTrue(byPreset.getValue(Preset.BALANCED_1080).label.startsWith("1080p"))
        assertEquals(1080 * 1000L + 16000L, byPreset.getValue(Preset.BALANCED_1080).totalBytes)
        assertTrue(Variants.of(listOf(m("only", 360))).none { it.preset == Preset.AUDIO_ONLY || it.preset == Preset.VIDEO_ONLY_MUTE })
    }
}
