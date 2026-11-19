package com.powerfast.downloader.spikes

/**
 * One device spike. [passCriterion] is copied from SPIKES/DEVICE_SPIKE_REQUESTS.md; [scopeNote]
 * records how the criterion is applied on any Android phone (D-099).
 */
data class Spike(
    val id: String,
    val title: String,
    val titleAr: String,
    val gate: String,
    val measures: String,
    val passCriterion: String,
    val scopeNote: String,
    val stepsAr: String,
)

object SpikeCatalog {
    private const val SCOPE_ALL =
        "Scope: any Android 8+ phone, any manufacturer (D-099). Results are kept per device model and Android/skin version."

    val S1 = Spike(
        id = "S1",
        title = "S1 — Random-write cost through SAF and FUSE",
        titleAr = "S1 — كلفة الكتابة العشوائية عبر SAF و FUSE",
        gate = "R0 exit (ADR-006)",
        measures = "Writes one file with 8, 16 and 32 concurrent positional writers (64 KiB chunks) through the app-private path, the app-specific external path (FUSE), a MediaStore Downloads URI and a SAF tree URI (internal, SD card or USB-OTG). Records MB/s including the final sync and whether positional writes work on the descriptor.",
        passCriterion = "SAF ≥ 70% of direct-path throughput on the same medium [estimate].",
        scopeNote = "$SCOPE_ALL Run the SAF part twice: once with a folder on internal storage (same medium as the direct path) and once on the SD card / USB stick if available; type the medium (e.g. 'internal', 'SD exFAT', 'OTG FAT32') before each run.",
        stepsAr = "1) اختر الحجم (2048 MiB هو المطلوب). 2) اضغط الزر «اختر مجلداً / Choose folder» واختر مجلداً في الذاكرة الداخلية — بدون هذه الخطوة لا تُقاس SAF ويُسجَّل «SAF: not chosen». 3) اكتب نوع الوسيط ثم اضغط «تشغيل». 4) كرّر مع مجلد على بطاقة SD أو USB إن وُجدت (اضغط «اختر مجلداً» مرة أخرى). 5) شارك ملف النتائج.",
    )

    val S2 = Spike(
        id = "S2",
        title = "S2 (device part) — Kill -9 and power cut vs. journal durability",
        titleAr = "S2 (جزء الجهاز) — القتل القسري وانقطاع الطاقة ومتانة السجل",
        gate = "R0 exit, before the R1a freeze (ADR-004)",
        measures = "Runs the :core segmented engine in a separate process against an in-app loopback server with deterministic content. Mode A kills the worker with SIGKILL at random times (Process.killProcess) and resumes; mode B asks you to force-restart the phone during the download and resumes after boot. Each finished file is checked by SHA-256. Records mismatches, re-download per interruption (journal read by the controller after each kill), boot-to-resume time, and per download the checkpoint (fdatasync + journal commit) p95 latency and its share of wall time, for a time-only (2 s) or time-or-bytes (2 s or 16 MiB) checkpoint trigger.",
        passCriterion = "50 power cuts with zero byte differences and checkpoint cost ≤ 5% of throughput. (Also requested: 1,000 kill -9 cycles.)",
        scopeNote = "$SCOPE_ALL Most phones have no removable battery: a forced restart is used as the power cut (on Samsung hold Side key + Volume Down about 7 s; on most other phones hold Power, or Power + Volume Down/Up, about 10 s — see your phone's manual); it drops the page cache but is not a true power loss — recorded as such. Storage back-ends: app-private file, MediaStore Downloads, SAF folder (R0 exit 5).",
        stepsAr = "الوضع A: اختر الواجهة الخلفية ومشغّل نقطة الحفظ (وقت فقط 2 ث، أو وقت أو 16 MiB) وهدف عدد مرات القتل (1000) ونافذة وقت القتل، ثم «بدء دورات القتل» واترك الشاشة مفتوحة. للمقارنة شغّل الوضعين. الوضع B: اضغط «بدء تنزيل لاختبار الانقطاع»، ثم أثناء التنزيل أعد تشغيل الهاتف قسرياً بتركيبة أزراره (انظر الملاحظة أعلاه)، ثم افتح التطبيق واضغط «استئناف بعد الانقطاع». كرّر 50 مرة ثم شارك النتائج.",
    )

    val S6 = Spike(
        id = "S6",
        title = "S6 — User-initiated data transfer (UIDT) job",
        titleAr = "S6 — مهمة نقل بيانات يبدأها المستخدم (UIDT)",
        gate = "R0 exit — entry condition of the R1a freeze (ADR-005)",
        measures = "Schedules a UIDT job (Android 14+) that downloads a large total (default 20 GB) from your test URL with the screen off. Logs every start and stop with the stop reason, network loss and return, reboot and whether the job came back without opening the app.",
        passCriterion = "20 GB completes screen-off on 4 manufacturers after the readiness check; any failing manufacturer gets the FGS fallback path documented.",
        scopeNote = "$SCOPE_ALL Applied here as: 20 GB completes screen-off on each tested phone; job restore after reboot and network loss/return recorded per device.",
        stepsAr = "1) ضع رابط الاختبار (https). 2) اضغط «جدولة مهمة UIDT» والتطبيق ظاهر. 3) أطفئ الشاشة. 4) أثناء التنزيل: أطفئ الواي فاي ثم شغّله، وأعد تشغيل الجهاز مرة واحدة دون فتح التطبيق. 5) بعد الانتهاء اضغط «حفظ النتائج» وشاركها.",
    )

    val S7 = Spike(
        id = "S7",
        title = "S7 — Foreground service in deep Doze and the 6-hour limit",
        titleAr = "S7 — خدمة الواجهة الأمامية في وضع Doze وحدّ الست ساعات",
        gate = "R0 exit — entry condition of the R1a freeze (ADR-005)",
        measures = "Runs a dataSync foreground service that downloads from your test URL and writes a heartbeat every minute (bytes, Doze state, screen state). Logs every onTimeout() call, the time taken to stop, and crashes found in the app's exit records.",
        passCriterion = "No crash at timeout in 20 attempts; documented answers to both questions: does the network stay up under FGS in Doze, and is the 6-hour window sliding or fixed?",
        scopeNote = "$SCOPE_ALL Android 15+ only for the timeout part. 20 timeouts need adb to shorten the limit (commands shown below); without a PC only the real 6 h limit can be observed.",
        stepsAr = "1) ضع رابط الاختبار. 2) اضغط «تشغيل الخدمة» ثم اخرج من التطبيق. 3) (اختياري بحاسوب) استخدم أوامر adb أدناه لتقصير المهلة وفرض Doze. 4) عند كل انتهاء مهلة افتح التطبيق وأعد التشغيل حتى 20 مرة. 5) احفظ النتائج وشاركها.",
    )

    val S8 = Spike(
        id = "S8",
        title = "S8 — \"Stopped\" state after swipe-from-Recents",
        titleAr = "S8 — حالة «الإيقاف» بعد السحب من التطبيقات الأخيرة",
        gate = "R0 exit — entry condition of the R1a freeze (ADR-005)",
        measures = "Arms a heartbeat foreground service, an alarm and a persisted job, then you either swipe the app from Recents or use Settings → Force stop. On reopening it records whether the alarm and job still ran, when the heartbeat stopped, the exit reason Android recorded, and how long it took to rebuild alarms and jobs.",
        passCriterion = "Alarms and jobs rebuilt within 1 s of opening; a behaviour table per manufacturer.",
        scopeNote = "$SCOPE_ALL The behaviour table is per phone model (and per Android/skin version, e.g. One UI, HyperOS/MIUI, ColorOS).",
        stepsAr = "1) اختر الطريقة (سحب أو إيقاف قسري) ثم «تجهيز». 2) نفّذ الطريقة. 3) انتظر 3 دقائق. 4) افتح التطبيق وادخل S8 واضغط «تسجيل التجربة». كرّر بالطريقتين على كل جهاز.",
    )

    val S15 = Spike(
        id = "S15",
        title = "S15 — Self-update through PackageInstaller",
        titleAr = "S15 — التحديث الذاتي عبر PackageInstaller",
        gate = "R1a exit (updater features) — not an R0 exit; included so it can be run early (ADR-015)",
        measures = "Installs a newer build of this spikes app (spikes-update APK from the same CI run) from inside the app. Records the PackageInstaller status sequence, whether a confirmation was needed (one tap) or none (silent), and the version after the update.",
        passCriterion = "At least one-tap update on every version; conditions documented.",
        scopeNote = "$SCOPE_ALL Record the developer-verification 'advanced flow' state (D77-4) if your Android version shows it.",
        stepsAr = "1) نزّل ملف spikes-update.apk من نفس تشغيل CI إلى الهاتف. 2) اسمح لهذا التطبيق بتثبيت التطبيقات (زر الإعدادات أدناه). 3) اضغط «اختيار ملف التحديث وتثبيته». 4) بعد إعادة الفتح ادخل S15 واضغط «حفظ النتائج».",
    )

    val S16 = Spike(
        id = "S16",
        title = "S16 (device part) — OkHttp 5 on Android, real network",
        titleAr = "S16 (جزء الجهاز) — OkHttp 5 على أندرويد بشبكة حقيقية",
        gate = "Before FR-032 is accepted (R1a exit); OT-1…OT-6 on the JVM are the R0 exit (ADR-002, ADR-003, ADR-019)",
        measures = "Part 1: N ranged segments toward your HTTP/2 test URL with (A) one shared client, (B) HTTP/1.1 forced, (C) one connection pool per segment; counts TCP connects and protocols with OkHttp's event listener and measures throughput. Part 2: SOCKS5 with username/password through the product's own socket factory via an in-app proxy, with a wrong-password check.",
        passCriterion = "N real TCP connections proven by packet capture toward an HTTP/2 server.",
        scopeNote = "$SCOPE_ALL The app counts connections on the client side; the proof by packet capture needs PCAPdroid (capture this app only, export the pcap and attach it with the results).",
        stepsAr = "1) ضع رابط https لملف كبير على خادم يدعم HTTP/2 وRange. 2) (اختياري) شغّل PCAPdroid لهذا التطبيق. 3) اضغط «تشغيل الجزء 1» ثم «تشغيل الجزء 2». 4) شارك النتائج وملف pcap.",
    )

    val S19 = Spike(
        id = "S19",
        title = "S19 — Pre-allocation and volumes",
        titleAr = "S19 — الحجز المسبق للمساحة ووحدات التخزين",
        gate = "R0 exit (ADR-006)",
        measures = "For every volume (internal, SD card, USB-OTG): StorageManager.allocateBytes, posix_fallocate and sparse setLength (time and blocks really allocated), a far positional write, MediaStore insert on each volume, and a write beyond 4 GiB (must fail cleanly on FAT32). Lists the mount type of each volume.",
        passCriterion = "Behaviour matrix per combination.",
        scopeNote = "$SCOPE_ALL Insert the SD card / USB stick (FAT32 and exFAT if you have both) before running; the >4 GiB test needs about 4.2 GB free on the volume.",
        stepsAr = "1) أدخل بطاقة SD أو وصلة USB (FAT32 و exFAT إن وُجدتا). 2) اضغط «تشغيل». 3) فعّل اختبار ما فوق 4 GiB إذا توفرت المساحة. 4) شارك النتائج.",
    )

    val all = listOf(S1, S2, S6, S7, S8, S15, S16, S19)
}
