package com.powerfast.rules

import com.powerfast.r3.common.HttpClient
import com.powerfast.r3.common.HttpResponse
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class RulesTest {
    private val utc = ZoneId.of("UTC")
    private fun at(y: Int, mo: Int, d: Int, h: Int, mi: Int = 0, zone: ZoneId = utc) = ZonedDateTime.of(y, mo, d, h, mi, 0, 0, zone).toInstant().toEpochMilli()
    // 2026-01-05 is a Monday
    private val facts = LinkFacts("https://cdn.video.example.com/shows/Show.S02E05.1080p.mkv?t=1", "Show.S02E05.1080p.mkv", 2L shl 30, "video/x-matroska", "https://blog.test/post", "Pack", addedAtMillis = at(2026, 1, 5, 12))

    // ---- packagizer ----
    @Test fun conditionsOfEveryOperator() {
        fun c(f: Field, o: Op, v: String) = Condition(f, o, v).match(facts) != null
        assertTrue(c(Field.FILE_NAME, Op.CONTAINS, "s02e05")); assertTrue(c(Field.FILE_NAME, Op.NOT_CONTAINS, "720p")); assertTrue(c(Field.EXTENSION, Op.EQUALS, "MKV"))
        assertTrue(c(Field.FILE_NAME, Op.WILDCARD, "show.*.mkv")); assertTrue(c(Field.EXTENSION, Op.IN_LIST, "mp4, .mkv;avi")); assertFalse(c(Field.EXTENSION, Op.IN_LIST, "mp4,avi"))
        assertTrue(c(Field.HOST, Op.HOST_IS, "example.com")); assertFalse(c(Field.HOST, Op.HOST_IS, "ample.com")); assertTrue(c(Field.SIZE, Op.GREATER, "1G")); assertFalse(c(Field.SIZE, Op.LESS, "500M"))
        assertTrue(c(Field.MIME, Op.CONTAINS, "video/")); assertTrue(c(Field.SOURCE_PAGE, Op.CONTAINS, "blog.test")); assertTrue(c(Field.PACKAGE, Op.EQUALS, "pack"))
        assertFalse(c(Field.FILE_NAME, Op.REGEX, "(unclosed")); assertFalse(c(Field.SIZE, Op.GREATER, "big"))
        assertEquals(listOf("S02E05", "02", "05"), Condition(Field.FILE_NAME, Op.REGEX, "S(\\d+)E(\\d+)").match(facts))
        assertNull(Condition(Field.SIZE, Op.GREATER, "1").match(facts.copy(sizeBytes = null)))
        assertTrue(Condition(Field.TAG, Op.EQUALS, "HD").match(facts.copy(tags = setOf("hd"))) != null)
    }

    @Test fun rulesSetFolderNameAndOptionsFirstValueWins() {
        val rules = listOf(
            Rule("off", listOf(Condition(Field.EXTENSION, Op.EQUALS, "mkv")), Actions(folder = "WRONG"), enabled = false),
            Rule("episodes", listOf(Condition(Field.FILE_NAME, Op.REGEX, "^(.*?)\\.S(\\d+)E(\\d+)"), Condition(Field.EXTENSION, Op.IN_LIST, "mkv,mp4")),
                Actions(folder = "Series/{match:1}/Season {match:2}", fileName = "{match:1} - {match:2}x{match:3}.{ext}", priority = 2, addTags = listOf("tv", "new episode"), connections = 99)),
            Rule("big", listOf(Condition(Field.SIZE, Op.GREATER, "1G")), Actions(folder = "Big", autoStart = false, addTags = listOf("TV", "large"), speedLimitBytesPerSecond = 1000)),
            Rule("site", listOf(Condition(Field.HOST, Op.HOST_IS, "example.com")), Actions(maxParallelPerHost = 1, waitBetweenMillis = 5000, referer = "https://example.com/")),
            Rule("never", listOf(Condition(Field.EXTENSION, Op.EQUALS, "zip")), Actions(folder = "Zips")),
        )
        val d = Packagizer(rules, utc).decide(facts)
        assertEquals("Series/Show/Season 02", d.folder); assertEquals("Show - 02x05.mkv", d.fileName); assertEquals(2, d.priority); assertEquals(32, d.connections)
        assertEquals(false, d.autoStart); assertEquals(1000L, d.speedLimitBytesPerSecond); assertEquals(listOf("tv", "new-episode", "TV", "large").distinct(), d.tags)
        assertEquals(1, d.maxParallelPerHost); assertEquals(5000L, d.waitBetweenMillis); assertEquals(listOf("episodes", "big", "site"), d.appliedRules)
    }

    @Test fun matchAnyStopAfterAndDrop() {
        val any = Rule("any", listOf(Condition(Field.EXTENSION, Op.EQUALS, "zip"), Condition(Field.HOST, Op.CONTAINS, "video")), Actions(category = "V"), matchAll = false, stopAfter = true)
        val later = Rule("later", emptyList(), Actions(folder = "X"))
        val d = Packagizer(listOf(any, later)).decide(facts)
        assertEquals("V", d.category); assertNull(d.folder)
        val drop = Packagizer(listOf(Rule("ads", listOf(Condition(Field.URL, Op.CONTAINS, "cdn.video")), Actions(drop = true)), later)).decide(facts)
        assertTrue(drop.drop); assertNull(drop.folder)
        assertEquals("X", Packagizer(listOf(later)).decide(facts).folder)
        assertEquals(1, Packagizer(listOf(Packagizer.domainRule("*.example.com", Actions(connections = 2)))).decide(facts).appliedRules.size)
    }

    @Test fun templatesCannotEscapeTheFolder() {
        val evil = facts.copy(fileName = "../../etc/passwd", packageName = "..", sourcePage = "https://a/b")
        assertEquals("pkg/_/.._.._etc_passwd", Templates.expand("pkg/{package}/{filename}", evil, asPath = true))
        assertEquals("a/b", Templates.safePath("a/../b/./")); assertEquals("/sd/x", Templates.safePath("/sd//x")); assertEquals("a_b", Templates.safeSegment("a/b"))
        assertEquals("2026-01-05 2026 01 05 05.01", Templates.expand("{date} {year} {month} {day} {date:dd.MM}", facts, zone = utc))
        assertEquals("example.com cdn.video.example.com blog.test {unknown}", Templates.expand("{domain} {host} {source} {unknown}", facts))
        assertEquals("2026-01-05", Templates.expand("{date:QQQQQQQ'}", facts, zone = utc))
        val d = Packagizer(listOf(Rule("r", emptyList(), Actions(folder = "{match:1}/../../x", fileName = "{package}")))).decide(evil)
        assertEquals("x", d.folder); assertNull(d.fileName)
    }

    @Test fun rulesJsonRoundTripAndBadEntries() {
        val rules = listOf(Rule("a", listOf(Condition(Field.HOST, Op.HOST_IS, "x.com"), Condition(Field.SIZE, Op.GREATER, "10M")),
            Actions("F/{name}", "n", "p", 1, true, false, 4, 99, "C", listOf("t"), "M", true, "c", 2, 30, "r", "ua", true, 5), enabled = false, matchAll = false, stopAfter = true))
        val (back, errors) = Packagizer.fromJson(Packagizer.toJson(rules))
        assertEquals(rules, back); assertTrue(errors.isEmpty())
        val (some, errs) = Packagizer.fromJson("""{"rules":[{"name":"ok","conditions":[],"actions":{}},{"conditions":[{"field":"NOPE","op":"EQUALS","value":"x"}]},{"conditions":[{"field":"URL","op":"REGEX","value":"("}]},5]}""")
        assertEquals(1, some.size); assertEquals(2, errs.size)
        assertEquals(listOf("not a rules file"), Packagizer.fromJson("[").second)
    }

    @Test fun tagsAndCategories() {
        assertEquals(listOf("to-watch", "HD", "a"), Tags.parse(" to watch , HD;hd\n a ,, "))
        assertEquals("Video", Categories.forFile("x.MKV")!!.name); assertNull(Categories.forFile("x.unknown"))
        val c = Category("Work", "Docs/../Work", appendLabelToPath = true)
        assertEquals("Download/PowerFast/Docs/Work/client_A", Categories.folderFor("Download/PowerFast/", c, "client/A")); assertEquals("D", Categories.folderFor("D", null, "x"))
        assertEquals(100L, Categories.effectiveLimit(null, 500, 100, 0)); assertNull(Categories.effectiveLimit(null, 0))
    }

    // ---- weekly grid ----
    @Test fun weeklyGridStatesLimitsAndNextChange() {
        var g = WeeklyGrid().set(DayOfWeek.MONDAY, 0..7, HourState.OFF).set(DayOfWeek.MONDAY, 8..17, HourState.LIMITED).set(DayOfWeek.SUNDAY, 23..23, HourState.OFF)
        assertEquals(HourState.OFF, g.stateAt(at(2026, 1, 5, 3), utc)); assertEquals(HourState.LIMITED, g.stateAt(at(2026, 1, 5, 8), utc)); assertEquals(HourState.NORMAL, g.stateAt(at(2026, 1, 5, 18), utc))
        assertEquals(0L, g.limitAt(at(2026, 1, 5, 3), utc)); assertEquals(256 * 1024L, g.limitAt(at(2026, 1, 5, 9, 30), utc)); assertNull(g.limitAt(at(2026, 1, 6, 9), utc))
        assertEquals(at(2026, 1, 5, 8), g.nextChange(at(2026, 1, 5, 3, 20), utc)); assertEquals(at(2026, 1, 5, 18), g.nextChange(at(2026, 1, 5, 8), utc))
        assertEquals(at(2026, 1, 11, 23), g.nextChange(at(2026, 1, 5, 18), utc)); assertEquals(at(2026, 1, 5, 8), g.nextChange(at(2026, 1, 4, 23, 30), utc))
        assertNull(WeeklyGrid().nextChange(0, utc))
        g = g.copy(enabled = false)
        assertEquals(HourState.NORMAL, g.stateAt(at(2026, 1, 5, 3), utc)); assertNull(g.nextChange(at(2026, 1, 5, 3), utc))
        assertEquals(g.cells, WeeklyGrid.parse(g.cells)!!.cells); assertNull(WeeklyGrid.parse("2".repeat(167))); assertNull(WeeklyGrid.parse("3".repeat(168)))
        // time zone: 02:00 in Riyadh is 23:00 UTC of the day before
        val riyadh = ZoneId.of("Asia/Riyadh")
        assertEquals(HourState.OFF, WeeklyGrid().set(DayOfWeek.MONDAY, 2..2, HourState.OFF).stateAt(at(2026, 1, 4, 23), riyadh))
    }

    @Test fun speedScheduleByWeekdayAndTimeWithProfiles() {
        val s = SpeedSchedule(listOf(SpeedProfile("Night", 0), SpeedProfile("Work", 100_000, maxParallel = 1), SpeedProfile("Base", 500_000)),
            listOf(SpeedSlot(setOf(DayOfWeek.MONDAY, DayOfWeek.TUESDAY), LocalTime.of(9, 0), LocalTime.of(17, 0), "work"), SpeedSlot(setOf(DayOfWeek.FRIDAY), LocalTime.of(23, 0), LocalTime.of(6, 0), "Night")), "Base")
        assertEquals("Work", s.profileAt(at(2026, 1, 5, 9), utc)!!.name); assertEquals("Base", s.profileAt(at(2026, 1, 5, 17), utc)!!.name); assertEquals("Base", s.profileAt(at(2026, 1, 7, 10), utc)!!.name)
        assertEquals("Night", s.profileAt(at(2026, 1, 9, 23, 30), utc)!!.name); assertEquals("Night", s.profileAt(at(2026, 1, 10, 5, 59), utc)!!.name); assertEquals("Base", s.profileAt(at(2026, 1, 10, 6), utc)!!.name)
        assertEquals("Base", s.profileAt(at(2026, 1, 9, 5), utc)!!.name)
        assertEquals(at(2026, 1, 5, 17), s.nextChange(at(2026, 1, 5, 9, 1), utc)); assertEquals(at(2026, 1, 9, 23), s.nextChange(at(2026, 1, 6, 17), utc))
        assertNull(SpeedSchedule(emptyList(), emptyList()).profileAt(0, utc)); assertNull(SpeedSchedule(emptyList(), emptyList()).nextChange(0, utc))
    }

    // ---- scheduler rules ----
    @Test fun nextFireForEveryRuleType() {
        val start = ScheduledAction(ScheduledActionType.START_ALL)
        assertEquals(1000L, ScheduleRule("1", "once", Repeat.ONCE, start, atMillis = 1000).nextFire(999, utc)); assertNull(ScheduleRule("1", "once", Repeat.ONCE, start, atMillis = 1000).nextFire(1000, utc))
        val daily = ScheduleRule("2", "d", Repeat.DAILY, start, time = LocalTime.of(2, 30))
        assertEquals(at(2026, 1, 5, 2, 30), daily.nextFire(at(2026, 1, 5, 1), utc)); assertEquals(at(2026, 1, 6, 2, 30), daily.nextFire(at(2026, 1, 5, 2, 30), utc))
        val weekly = ScheduleRule("3", "w", Repeat.WEEKLY, start, time = LocalTime.of(8, 0), days = setOf(DayOfWeek.WEDNESDAY, DayOfWeek.MONDAY))
        assertEquals(at(2026, 1, 7, 8), weekly.nextFire(at(2026, 1, 5, 8), utc)); assertEquals(at(2026, 1, 12, 8), weekly.nextFire(at(2026, 1, 7, 9), utc))
        assertNull(weekly.copy(days = emptySet()).nextFire(0, utc)); assertNull(weekly.copy(enabled = false).nextFire(0, utc))
        val every = ScheduleRule("4", "i", Repeat.INTERVAL, start, atMillis = 10_000, intervalMinutes = 90)
        assertEquals(10_000L, every.nextFire(0, utc)); assertEquals(10_000L + 90 * 60_000, every.nextFire(10_000, utc)); assertNull(every.copy(intervalMinutes = 0).nextFire(0, utc))
        assertEquals(at(2026, 1, 5, 4, 15), ScheduleRule("5", "h", Repeat.HOURLY, start, time = LocalTime.of(0, 15)).nextFire(at(2026, 1, 5, 3, 15), utc))
    }

    @Test fun dailyRuleFollowsLocalTimeAcrossDst() {
        val berlin = ZoneId.of("Europe/Berlin")
        val r = ScheduleRule("d", "d", Repeat.DAILY, ScheduledAction(ScheduledActionType.STOP_ALL), time = LocalTime.of(7, 0))
        val beforeChange = r.nextFire(at(2026, 3, 28, 8, 0, berlin), berlin)!!   // DST starts 2026-03-29
        assertEquals(at(2026, 3, 29, 7, 0, berlin), beforeChange)
        assertEquals(23 * 3_600_000L, beforeChange - at(2026, 3, 28, 7, 0, berlin))
    }

    @Test fun dueRulesFireOnceAndMissedRunsAreSkipped() {
        val speed = ScheduleRule("s", "slow", Repeat.DAILY, ScheduledAction(ScheduledActionType.SET_SPEED_LIMIT, "100K"), time = LocalTime.of(8, 0), graceMinutes = 30)
        val every = ScheduleRule("e", "feeds", Repeat.INTERVAL, ScheduledAction(ScheduledActionType.CHECK_FEEDS), atMillis = at(2026, 1, 5, 0), intervalMinutes = 60, graceMinutes = 120)
        assertTrue(Scheduler.due(listOf(speed), at(2026, 1, 5, 7), at(2026, 1, 5, 7, 59), utc).isEmpty())
        val d = Scheduler.due(listOf(speed, every), at(2026, 1, 5, 7, 59), at(2026, 1, 5, 8, 1), utc)
        assertEquals(listOf("s", "e"), d.map { it.rule.id }); assertTrue(d.none { it.missed })
        // the phone was off for three days: one run each, the daily one is too late and reported as missed
        val late = Scheduler.due(listOf(speed, every), at(2026, 1, 5, 7), at(2026, 1, 8, 12, 10), utc).associateBy { it.rule.id }
        assertTrue(late["s"]!!.missed); assertEquals(at(2026, 1, 8, 8), late["s"]!!.scheduledForMillis)
        assertFalse(late["e"]!!.missed); assertEquals(at(2026, 1, 8, 12), late["e"]!!.scheduledForMillis)
        assertEquals(at(2026, 1, 5, 8), Scheduler.nextWake(listOf(speed, every.copy(enabled = false)), at(2026, 1, 5, 7), utc))
        assertEquals(7, Scheduler.countdownLeft(0, 3000, 10, false)); assertEquals(0, Scheduler.countdownLeft(0, 60_000, 10, false)); assertEquals(-1, Scheduler.countdownLeft(0, 0, 10, true))
    }

    // ---- quotas ----
    @Test fun rollingQuotaWindow() {
        val h = 3_600_000L
        val q = RollingQuota(1000, 2 * h)
        q.record(600, 0); q.record(300, h)
        assertEquals(100L, q.remaining(h)); assertFalse(q.exhausted(h))
        q.record(200, h + 60_000)
        assertTrue(q.exhausted(h + 60_000)); assertEquals(2 * h + 1, q.availableAt(h + 60_000)); assertEquals(2 * h + 1, q.availableAt(h + 60_000, 500))
        assertEquals(3 * h + 1, q.availableAt(h + 60_000, 800))
        assertEquals(500L, q.used(2 * h + 1)); assertEquals(0L, q.used(10 * h))
        val copy = RollingQuota(1000, 2 * h); q.record(50, 10 * h); copy.restore(q.snapshot(), 10 * h)
        assertEquals(50L, copy.used(10 * h)); assertEquals(10 * h, copy.availableAt(10 * h))
    }

    @Test fun batchQuotaAndMaxSizeRule() {
        val b = BatchQuota(1000)
        assertTrue(b.fits(1000)); assertFalse(b.fits(1001)); assertTrue(b.fits(null))
        b.record(999); assertTrue(b.mayStartNext()); assertFalse(b.fits(2)); b.record(1); assertFalse(b.mayStartNext()); assertFalse(b.fits(null))
        assertTrue(BatchQuota(0).apply { record(1 shl 30) }.mayStartNext())
        assertEquals(MaxSizeRule.Verdict.CONTINUE, MaxSizeRule.check(null, 10, 10)); assertEquals(MaxSizeRule.Verdict.ABORT_DECLARED_TOO_LARGE, MaxSizeRule.check(100, 101, 0))
        assertEquals(MaxSizeRule.Verdict.ABORT_RECEIVED_TOO_MUCH, MaxSizeRule.check(100, null, 101)); assertEquals(MaxSizeRule.Verdict.CONTINUE, MaxSizeRule.check(100, 100, 100))
    }

    @Test fun queueRules() {
        assertEquals(6000L, QueueRules.nextStartAfterWait(1000, 5000, 2000)); assertEquals(9000L, QueueRules.nextStartAfterWait(1000, 5000, 9000))
        assertEquals(100L, QueueRules.nextStartByRate(listOf(10, 20), 3, 1000, 100)); assertEquals(1020L, QueueRules.nextStartByRate(listOf(10, 20, 30, 40), 3, 1000, 100)); assertEquals(5L, QueueRules.nextStartByRate(listOf(1), 0, 1000, 5))
        assertEquals(listOf(3L, 2L, 1L), QueueRules.order(listOf(1, 2, 3), true)); assertEquals(listOf(1L, 2L), QueueRules.beforeStopMark(listOf(1, 2, 3), 2)); assertEquals(listOf(1L, 2L, 3L), QueueRules.beforeStopMark(listOf(1, 2, 3), 9))
        val p = QueueRules.RestartPolicy(enabled = true, waitMinutes = 5, maxRestarts = 2)
        assertEquals(1000 + 300_000L, QueueRules.restartAt(p, "NETWORK", 1000, 0)); assertNull(QueueRules.restartAt(p, "NETWORK", 1000, 2)); assertNull(QueueRules.restartAt(p, "CHECKSUM_MISMATCH", 1000, 0))
        assertNull(QueueRules.restartAt(p, "NO_SPACE", 1000, 0)); assertNull(QueueRules.restartAt(p, "LINK_EXPIRED", 1000, 0)); assertNotNull(QueueRules.restartAt(p.copy(onlyTransient = false), "LINK_EXPIRED", 1000, 0))
        assertNull(QueueRules.restartAt(QueueRules.RestartPolicy(), "NETWORK", 0, 0)); assertEquals(1, QueueRules.retriesLeft(3, 2)); assertEquals(0, QueueRules.retriesLeft(3, 5))
    }

    // ---- hooks ----
    private val done = DownloadEvent(EventType.COMPLETED, "movie.mkv", "https://h/movie.mkv?token=SECRET", 1000, "Download", "Video", listOf("hd"), atMillis = at(2026, 1, 5, 12))

    @Test fun hooksPlanEffectsAndNeverRunPrograms() {
        assertTrue(HookAction.values().none { it.name.contains("EXEC") || it.name.contains("RUN") || it.name.contains("SHELL") || it.name.contains("COMMAND") })
        val hooks = listOf(Hook("n", setOf(EventType.COMPLETED), HookAction.NOTIFY), Hook("mv", setOf(EventType.COMPLETED), HookAction.MOVE_TO_FOLDER, "Sorted/{category}/../{year}"),
            Hook("tag", setOf(EventType.COMPLETED), HookAction.ADD_TAG, "done today"), Hook("open", setOf(EventType.COMPLETED), HookAction.OFFER_OPEN),
            Hook("only-zip", setOf(EventType.COMPLETED), HookAction.PLAY_SOUND, "ding", listOf(Condition(Field.EXTENSION, Op.EQUALS, "zip"))),
            Hook("failed", setOf(EventType.FAILED), HookAction.NOTIFY), Hook("off", setOf(EventType.COMPLETED), HookAction.NOTIFY, enabled = false))
        val effects = Hooks.plan(hooks, done)
        assertEquals(listOf(HookEffect.Notify("Download finished", "movie.mkv"), HookEffect.Move("Sorted/Video/2026", false), HookEffect.Tag("done-today"), HookEffect.OfferOpen("movie.mkv")), effects)
        assertTrue("manual stop skips completion hooks", Hooks.plan(hooks, done.copy(stoppedByUser = true)).isEmpty())
        val apk = Hooks.plan(hooks, done.copy(fileName = "game.apk")).filterIsInstance<HookEffect.Refused>()
        assertEquals(1, apk.size); assertEquals("open", apk[0].hook)
    }

    @Test fun webhooksRedactAndRestrictTargets() {
        val hooks = listOf(Hook("json", setOf(EventType.COMPLETED), HookAction.WEBHOOK_JSON, "https://hook.test/in?key=K", secret = "tok"),
            Hook("ntfy", setOf(EventType.COMPLETED), HookAction.WEBHOOK_NTFY, "http://192.168.1.5/downloads"), Hook("gotify", setOf(EventType.COMPLETED), HookAction.WEBHOOK_GOTIFY, "https://g.test/message", secret = "Basic abc"),
            Hook("clear", setOf(EventType.COMPLETED), HookAction.WEBHOOK_JSON, "http://public.example.com/x"), Hook("ftp", setOf(EventType.COMPLETED), HookAction.WEBHOOK_JSON, "ftp://x/y"),
            Hook("full", setOf(EventType.COMPLETED), HookAction.WEBHOOK_JSON, "https://mine.test/", includeFullUrl = true))
        val fx = Hooks.plan(hooks, done)
        val json = (fx[0] as HookEffect.Webhook).request
        assertEquals("POST", json.method); assertEquals("Bearer tok", json.headers["Authorization"])
        val body = String(json.body!!)
        assertFalse(body.contains("SECRET")); assertTrue(body.contains("\"url\":\"https://h/movie.mkv?<redacted>\"")); assertTrue(body.contains("\"event\":\"COMPLETED\""))
        val ntfy = (fx[1] as HookEffect.Webhook).request
        assertEquals("movie.mkv", String(ntfy.body!!)); assertEquals("Download finished", ntfy.headers["Title"])
        assertEquals("Basic abc", (fx[2] as HookEffect.Webhook).request.headers["Authorization"]); assertTrue(String((fx[2] as HookEffect.Webhook).request.body!!).contains("\"priority\":4"))
        assertTrue(fx[3] is HookEffect.Refused); assertTrue(fx[4] is HookEffect.Refused)
        assertTrue(String((fx[5] as HookEffect.Webhook).request.body!!).contains("token=SECRET"))
        assertFalse(fx[0].toString().contains("key=K")); assertFalse(hooks[0].toString().contains("key=K")); assertFalse(hooks[0].toString().contains("tok"))
        var seen = 0
        assertEquals(204, Hooks.send(fx[0] as HookEffect.Webhook, HttpClient { seen++; HttpResponse(204, emptyMap(), ByteArray(0).inputStream(), it.url) }))
        assertNull(Hooks.send(fx[0] as HookEffect.Webhook, HttpClient { throw java.io.IOException("down") })); assertEquals(1, seen)
        assertTrue(Hooks.isPrivateHost("10.1.2.3")); assertTrue(Hooks.isPrivateHost("172.20.0.1")); assertFalse(Hooks.isPrivateHost("172.32.0.1")); assertFalse(Hooks.isPrivateHost("8.8.8.8")); assertTrue(Hooks.isPrivateHost("nas.local"))
    }

    @Test fun dangerousFileTypes() {
        fun level(n: String, m: String? = null) = DangerousTypes.assess(n, m).level
        assertEquals(DangerousTypes.Level.PROGRAM, level("app.APK")); assertEquals(DangerousTypes.Level.PROGRAM, level("setup.exe")); assertEquals(DangerousTypes.Level.NONE, level("movie.mkv"))
        assertEquals(DangerousTypes.Level.CAUTION, level("report.docm")); assertEquals(DangerousTypes.Level.PROGRAM, level("photo.jpg", "application/vnd.android.package-archive"))
        assertTrue("double_extension" in DangerousTypes.assess("invoice.pdf.exe").reasons)
        val rtl = DangerousTypes.assess("invoice‮fdp.exe")
        assertEquals(DangerousTypes.Level.PROGRAM, rtl.level); assertTrue("hidden_direction_marks" in rtl.reasons)
        assertEquals(DangerousTypes.Level.CAUTION, level("notes‮txt.cod")); assertEquals(DangerousTypes.Level.PROGRAM, level("run.exe. ")); assertTrue("padded_name" in DangerousTypes.assess("doc.pdf          .exe").reasons)
        assertEquals(DangerousTypes.Level.NONE, level("noextension"))
    }

    // ---- renaming / housekeeping ----
    @Test fun renamingMasksCleanupAndRoles() {
        assertEquals("My Show S01E02 720p.mkv", Renaming.clean("My.Show_S01E02..720p.mkv", Renaming.DEFAULT_CLEANUP))
        assertEquals("a.mkv", Renaming.clean("a.mkv", listOf(Renaming.CleanStep("(bad", "x"), Renaming.CleanStep(".*", ""))))
        assertEquals("x_y.mkv", Renaming.clean("x.mkv", listOf(Renaming.CleanStep("x", "x/y"))))
        val f = facts.copy(category = "Video")
        assertEquals("Video/2026" to "Show.S02E05.1080p.mkv", Renaming.applyMask("{category}/{year}/{name}.{ext}", f, utc))
        assertEquals("example.com" to "Show.S02E05.1080p.mkv", Renaming.applyMask("{domain}/../{name}", f, utc)); assertEquals("" to "Show.S02E05.1080p.mkv", Renaming.applyMask("{filename}", f, utc))
        assertEquals(Renaming.Role.SUBTITLE, Renaming.roleOf("a.en.srt")); assertEquals(Renaming.Role.THUMBNAIL, Renaming.roleOf("poster.jpg")); assertEquals(Renaming.Role.MAIN, Renaming.roleOf("holiday.jpg"))
        assertEquals(Renaming.Role.METADATA, Renaming.roleOf("v.info.json")); assertEquals(Renaming.Role.SAMPLE, Renaming.roleOf("movie-sample.mkv")); assertEquals(Renaming.Role.CHECKSUM, Renaming.roleOf("a.sfv")); assertEquals(Renaming.Role.TEMPORARY, Renaming.roleOf("a.part"))
        assertEquals("Subs", Renaming.routeByRole("a.srt", mapOf(Renaming.Role.SUBTITLE to "../Subs"))); assertEquals("", Renaming.routeByRole("a.mkv", mapOf(Renaming.Role.SUBTITLE to "Subs")))
    }

    @Test fun housekeeping() {
        val day = 86_400_000L
        val items = listOf(Housekeeping.Finished(1, 0, true), Housekeeping.Finished(2, 5 * day, false), Housekeeping.Finished(3, 9 * day, true), Housekeeping.Finished(4, 0, false, failed = true))
        assertTrue(Housekeeping.rowsToRemove(items, Housekeeping.CleanPolicy(), 10 * day).isEmpty())
        assertEquals(listOf(1L, 2L), Housekeeping.rowsToRemove(items, Housekeeping.CleanPolicy(true, afterDays = 3), 10 * day))
        assertEquals(listOf(2L), Housekeeping.rowsToRemove(items, Housekeeping.CleanPolicy(true, afterDays = 3, onlyWhenFileMissing = true), 10 * day))
        assertEquals(listOf(1L, 2L, 4L), Housekeeping.rowsToRemove(items, Housekeeping.CleanPolicy(true, afterDays = 3, keepFailed = false), 10 * day))
        assertEquals(listOf(1L, 2L), Housekeeping.rowsToRemove(items, Housekeeping.CleanPolicy(true, afterDays = 100, maxFinishedKept = 1), 10 * day))
        val root = java.nio.file.Files.createTempDirectory("pf-rules").toFile()
        try {
            java.io.File(root, "a/b/c").mkdirs(); java.io.File(root, "keep").mkdirs(); java.io.File(root, "keep/f.txt").writeText("x"); java.io.File(root, "a/d").mkdirs()
            assertEquals(4, Housekeeping.deleteEmptySubfolders(root)); assertTrue(root.isDirectory); assertTrue(java.io.File(root, "keep/f.txt").exists()); assertFalse(java.io.File(root, "a").exists())
        } finally { root.deleteRecursively() }
        assertEquals("/new/x.mkv", Housekeeping.followThrough("/old/x.mkv", "/old", "/new")); assertEquals("/b.mkv", Housekeeping.followThrough("/a.mkv", "/a.mkv", "/b.mkv")); assertEquals("/older/x", Housekeeping.followThrough("/older/x", "/old", "/new"))
    }
}
