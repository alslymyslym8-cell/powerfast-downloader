# Baseline B — consolidated feature baseline (categories B1–B7)

Consolidation of `team1`…`team8` reports and Board reviews A, B, C. No web research, no code. File: `/home/claude/research/baseline_B.csv` (734 rows, UTF-8, RFC 4180, verified with Python `csv`).

Reading notes:

- **Tier**: T0 = present in ADM Android; T1 = present in another Android app; T2 = desktop managers only; T3 = only in specialised tools or libraries (yt-dlp, HTTrack, gallery-dl, Media3 and similar).
- **Status** follows the Boards: rows resting only on Softpedia, Wikipedia or AlternativeTo are "likely" (11 rows downgraded automatically); "names-only" Board findings are "likely".
- Board corrections applied: ADM FTP, USB and RTL rows, IDM "Download Logic Optimizer", Team 4 clone rows, Loader Droid "Music Library", UC cloud storage, InsTube and Unchained are not carried. IDM batch-from-clipboard and the Chrome download-later prompt are downgraded. Board "missing features" (ADM and 1DM intent contracts, AB DM shutdown and completion dialog, Ghost Downloader 3 live recording, YTDLnis observe sources and multi-cut, FanFicFare, SponsorBlock hash-prefix lookup, IDM protected-content panel, JDownloader reconnect plugins, account rules and container formats, pyLoad addons, Xunlei tiers, debrid endpoints) are included.
- Overlap with other parts is flagged in `notes` (queue model, engine limiter, remote control, tiles).

## 1. Counts per category, by tier, status and Android feasibility

| Category | Rows | T0 | T1 | T2 | T3 | confirmed | likely | unverified | high | medium | low | blocked |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| B1 Link capture and adding downloads | 168 | 32 | 77 | 58 | 1 | 154 | 14 | 0 | 131 | 27 | 10 | 0 |
| B2 Built-in browser | 104 | 19 | 84 | 0 | 1 | 101 | 3 | 0 | 91 | 12 | 1 | 0 |
| B3 Media and stream download | 158 | 4 | 85 | 16 | 53 | 153 | 5 | 0 | 38 | 96 | 19 | 5 |
| B4 Site and content capture | 64 | 0 | 6 | 36 | 22 | 53 | 9 | 2 | 41 | 17 | 6 | 0 |
| B5 Post-download processing | 95 | 7 | 48 | 30 | 10 | 81 | 12 | 2 | 63 | 22 | 10 | 0 |
| B6 Scheduling and automation | 99 | 14 | 35 | 47 | 3 | 85 | 12 | 2 | 45 | 39 | 13 | 2 |
| B7 Hoster/account and captcha features | 46 | 0 | 2 | 38 | 6 | 38 | 7 | 1 | 19 | 16 | 11 | 0 |
| **Total** | 734 | 76 | 337 | 225 | 96 | 665 | 62 | 7 | 428 | 229 | 70 | 7 |

Not verified on a device: every ADM row whose note says "unverified" (Editor fields, Site Manager fields, completion-action list, checksum algorithms, browser options).

## 2. Scope per category (Arabic)

### B1 — التقاط الروابط وإضافة التنزيلات (168)

- الظهور في قائمة Share واستقبال رابط واحد أو عدة عناصر (SEND / SEND_MULTIPLE) وملفات نصية كدفعة.
- معالجات open-with لروابط http/https و ftp و sftp و magnet وملفات .torrent مع خيار تعطيلها.
- إجراء PROCESS_TEXT لتحديد النص، وبطاقة تنزيل فوق التطبيق المصدر، ومدخل «تنزيل فوري».
- العمل كمنزّل خارجي يُختار بـ package name (Aniyomi, Kiwi, LibreTube).
- فتح الروابط غير المباشرة في المتصفح المدمج و «special page mode».
- مراقبة clipboard (قديمة في ADM، محجوبة منذ Android 10) وبدائلها: زر لصق، فحص عند العودة للتطبيق، استيراد متعدد.
- تكامل متصفحات سطح المكتب: extension، استيلاء تلقائي، مفاتيح force/prevent، قوائم استثناء، Click'n'Load، drop target.
- نافذة الإضافة (Editor): رابط واسم ومجلد وأجزاء وسرعة وأولوية وجدولة و checksum.
- حقول متقدمة لكل تنزيل: User-Agent و Referer و headers و cookies ومصادقة و proxy و mirrors.
- سلوك النافذة: جلب الحجم والاسم مسبقاً، المساحة الحرة، تحذير عدم دعم resume، نافذة الرابط المكرر.
- Multi-link editor وإدخال متعدد الأسطر وخطوة resolve واستراتيجية حفظ الإضافة المتعددة.
- معاينة محتوى ZIP/RAR قبل التنزيل وتنزيل ZIP جزئي.
- قوالب الدفعات: علامة * بمدى رقمي أو حرفي، BigNumber، معاينة، صيغة aria2 الموسّعة.
- استيراد وتصدير قوائم الروابط: txt و JSON وقوائم مديرين آخرين و HTML و playlists.
- حاويات الروابط DLC/CCF/RSDF وصيغ إضافية (NZB, Metalink, SFDL).
- Link grabber على مستوى الصفحة (1DM) مع recursion و regex وفلتر الحجم.
- LinkGrabber من JDownloader: منطقة تجميع، deep analyse، قواعد LinkCrawler، فلاتر و views، حزم.
- مسح رمز QR وإدخال رمز قصير على TV.
- عقد intents: ADM (ACTION_LIST_ADD, ACTION_LIST_PATH, HTTP_HEADERS) و 1DM (schemes, extras, multi-file keys, flags).
- Deep links (gopeed://, thunder://, ed2k://) ومفاتيح سطر الأوامر واختصارات launcher و Quick Settings tile.
- إدخال الروابط عن بُعد عبر chat bot.

### B2 — المتصفح المدمج (104)

- متصفح WebView مدمج مع تبويبات متعددة وإغلاق الكل.
- إدارة تبويبات متقدمة: درج، سحب، clone، تحديد متعدد، تجميد، استعادة المغلق، تذكّر التبويبات.
- المفضلة: مجلدات وترتيب وفتح الكل واستيراد/تصدير و bookmarklets.
- السجل مع تحديد متعدد.
- ربط التنزيل: الضغط على الرابط يفتح Editor، ضغط مطوّل للصور، قوائم قابلة للتخصيص، زر عائم.
- تحديث رابط منتهٍ من المتصفح، رفع الملفات، تنزيل blob: و data:.
- Resource sniffer: كاشف وسائط، شارة وقائمة ملتقطة، فلاتر الحجم والمدة والدقة واللغة و regex.
- أنواع sniffer مخصّصة ومفتاح إيقاف الالتقاط وعرض مصدر الصفحة.
- User-Agent مخصّص ووضع desktop.
- الخصوصية: incognito، مسح cookies/history/cache، مسح عند الخروج، DNT، Save-Data، WebRTC، تفاصيل SSL.
- حجب الإعلانات: pop-up blocker، قوائم hosts وفلاتر شبكة وتجميلية، مصادر افتراضية، اشتراك بالقوائم، عدّاد.
- Hide element picker وقواعد uBO و scriptlets.
- Userscripts مع أذونات وتحديثات، ودعم extensions حقيقي (Kiwi / GeckoView).
- Password manager: خزنة مشفّرة، autofill، استيراد CSV.
- تسجيل الدخول و cookies: جلسة داخل المتصفح، متصفح خارجي، توليد cookies بصيغة Netscape، عزل WebView.
- قواعد المواقع: Site Manager في ADM، قواعد per-host، أجزاء لكل نطاق، site logins، أذونات وعرض لكل موقع.
- أدوات القراءة: reader mode، قراءة صوتية، ترجمة، طباعة، وضع داكن، بحث في الصفحة، بحث عكسي بالصورة.
- محركات البحث وصفحة البداية والاختصارات والبحث الصوتي وموجز الأخبار.
- شريط العنوان السفلي والإجراءات والإيماءات ووضع اليد الواحدة.
- تكامل النظام: متصفح افتراضي، أيقونة launcher مستقلة، تعطيله أو إخفاؤه.

### B3 — تنزيل الوسائط والبث (158)

- إطار المستخرِجات (yt-dlp ≈ 1900 موقع) والمستخرج العام والتحديث الذاتي للمحرك.
- YouTube: JS challenge (EJS) و PO tokens واختيار player client — عالي المخاطر.
- المستخرج الداخلي NewPipe Extractor (محجوب بترخيص GPL) وحزم runtime قابلة للتبديل.
- أزرار مواقع التواصل، TikTok بلا علامة مائية، منتقي عناصر carousel، حفظ الحالات.
- لوحة «Download this video» وإعداداتها (أنواع الملفات، أدنى حجم، تعطيل لكل موقع).
- قائمة الصيغ وتعبيرات الاختيار والفرز وإعدادات الجودة و codec والحاوية.
- استخراج الصوت، مسارات صوت متعددة، لغة الدبلجة، HDR و 4K/8K و AV1.
- قوائم التشغيل والقنوات: مدى، تعديل لكل عنصر، تعديل جماعي، أرشيف التنزيل.
- مراقبة المصادر (observe sources) والاشتراكات والمزامنة مع المصدر.
- فلاتر yt-dlp: التاريخ، match filters، الحجم، العمر، الحد الأقصى.
- البحث كمدخل، التوصيات، M3U/IPTV، مطابقة الموسيقى (spotDL).
- سير العمل: quick download، incognito، قوالب أوامر، terminal، logs، aria2c خارجي (محجوب GPL).
- الترجمات: التقاط، تنزيل بلغات، تضمين، حرق، تحويل الصيغ، بحث خارجي (OpenSubtitles).
- HLS (m3u8) مع AES-128 ومفتاح يدوي و fMP4 وفلترة الإعلانات.
- MPEG-DASH و DASH live و Smooth Streaming.
- دمج الصوت والفيديو، TS→MP4، MKV، اختيار المسارات، دمج متعدد اللغات.
- القص: download sections، multi-cut، crop، مدى جزئي.
- المقاطع المتوازية، إعادة المحاولة، حجم chunk، كشف الخنق.
- البث المباشر: تسجيل، stop-and-save، live-from-start، انتظار العرض، DVR window.
- مصادقة المواقع: cookies، بيانات دخول و 2FA، OAuth، كلمة مرور الفيديو.
- البيانات الوصفية: غلاف، وسوم، فصول، lyrics، sidecar، fixups.
- SponsorBlock: تعليم وحذف المقاطع، API مخصّص، استعلام يحفظ الخصوصية.
- DRM: اكتشاف ورفض فقط؛ فك التشفير بالمفاتيح وتجاوز CDM محجوب (غير قانوني).

### B4 — التقاط المواقع والمحتوى (64)

- Site grabber من IDM: معالج بأربع خطوات وقوالب مشاريع ومشاريع محفوظة.
- تسجيل الدخول للموقع واستثناء صفحات logout.
- وضع الحفظ: حسب الفئة أو مجلد واحد، إبقاء المجلدات النسبية، الكتابة فوق الموجود.
- تحويل الروابط للتصفح دون اتصال.
- مستويات العمق للموقع الحالي والمواقع الأخرى ومفاتيح النطاق (popups، المجلدات الأب، النطاق الرئيسي).
- معالجة JavaScript أثناء الزحف.
- فلاتر الصفحات والملفات والحجم والمسار وإخفاء المكرر.
- نافذة الجامع: شريط أدوات، إجراءات العناصر، إحصاءات، مصغّرات.
- إعدادات التزامن وحد إعادة المحاولة وجدولة المشاريع والمزامنة الدورية.
- أدوات wget/HTTrack: page requisites، timestamping، robots.txt، pre-fetch.
- Site Explorer ومتصفح FTP وقارئ offline.
- حفظ الصفحة: offline، ملف HTML واحد (SingleFile)، حفظ تلقائي، تعليقات.
- صيغ الأرشفة: MHTML و WARC و PDF ولقطة كاملة ونص reader وحزمة متعددة الصيغ.
- معارض الصور (gallery-dl): فلاتر ومدى، Ugoira، مقارنة النسخ.
- حفظ ملفات مواقع التواصل ومزامنة تزايدية.
- المانغا والقصص المصوّرة (CBZ) — مخاطر قانونية.
- الكتب الإلكترونية: FanFicFare (EPUB مع تحديث تزايدي) و Calibre recipes (غير موثّق).
- Podcasts عبر RSS مع OPML.
- التقاط مستودعات git والتقاط عبر proxy (خارج النطاق عملياً).

### B5 — المعالجة بعد التنزيل (95)

- Checksum في Editor (ADM) وخوارزميات MD5 و SHA-1 و SHA-256 و CRC/SFV.
- التحقق من hash متوقع، مقارنة مع clipboard، أداة فحص لعدة عناصر، فحص تلقائي.
- ملفات checksum مرافقة و Metalink، وتوقيع PGP (غير موجود في أي مدير).
- الاستخراج التلقائي والصيغ المدعومة و RAR/RAR5 والأرشيفات متعددة الأجزاء.
- كلمات مرور الأرشيف وقائمة كلمات مرور وحذف الأرشيف بعد الاستخراج.
- مسار الاستخراج، deep extraction، قوائم سوداء، طابور وتقدم.
- PAR2 repair وتخطي recovery volumes.
- ضم الملفات المقسّمة (.001 / HJSplit).
- التحويل: remux، transcode، إعدادات أجهزة، Media3 Transformer، قوالب FFmpeg.
- الوسوم والمكتبة: tags، media rescan، تسمية Jellyfin/Plex، وقت الملف من الخادم، تصحيح النوع.
- إعادة التسمية: «beautiful name»، تعارض الأسماء، محارف غير صالحة، قوالب، أقنعة، regex.
- توجيه المسارات: مجلد حسب القائمة/الموقع، فيديو/صوت منفصل.
- الفرز التلقائي: cataloguing حسب النوع، مجلد torrents، قواعد امتداد/رابط/موقع، move after download.
- المكرر: تحذير، استبدال، منع بالرابط أو الأرشيف، mirror detection، hash.
- فحص الفيروسات: hook خارجي، إعدادات ماسحات، VirusTotal (قيود تجارية).
- المشغّل: مدمج، تشغيل أثناء التنزيل، معاينة قبل التنزيل، PiP وخلفية، إيماءات، ترجمات، equalizer.
- عارض الملفات وفتح بالتطبيق المفضل وبث ملف بعيد.
- Casting عبر Cast و DLNA/UPnP.
- تثبيت APK وأنواع apks/xapk ومثبّت split-APK/OBB.

### B6 — الجدولة والأتمتة (99)

- Scheduler: بدء في وقت محدد، منبّه النظام، بدء/إيقاف، أيام الأسبوع، نافذة يومية.
- جدولة لكل طابور ولكل تنزيل، مرة واحدة أو متكررة، بقاء بعد إعادة التشغيل.
- تبديل Wi-Fi من المجدول (محجوب منذ Android 10).
- مزامنة دورية وإعادة تنزيل عند تغيّر الملف وإيقاظ الجهاز.
- JDownloader Scheduler: أنواع القواعد و 18 إجراء (سرعة، chunks، حسابات، reconnect).
- جدولة السرعة حسب اليوم والساعة.
- الشروط: Wi-Fi فقط، انتظار Wi-Fi فوق حجم، إلغاء الملفات الكبيرة.
- البطارية والشحن والتجوال والشبكات metered وسؤال شبكة الجوال.
- ملفات تعريف نوع الاتصال، تبديل حسب SSID، قيد لكل رابط.
- Autostart بعد الإقلاع (مقيّد في Android 15).
- إجراءات بعد الاكتمال: خروج، إطفاء Wi-Fi (محجوب)، حذف المنتهي، تنظيف القديم.
- Shutdown/sleep/hibernate مع تحذير قابل للإلغاء، فتح ملف أو تشغيل برنامج.
- إشعارات خارجية: بريد SMTP، PushOver/PushBullet، Growl.
- Auto-add و Domain rules ومحرك Packagizer (شروط، إجراءات، متغيرات).
- Event Scripter (JavaScript) بـ 26 مشغّلاً وأزرار مخصّصة.
- Hooks: أوامر aria2، scripts بعد التنزيل، webhooks.
- الإضافات: نظام JavaScript extensions ومتجر (Gopeed)، Feature Packs، plugins في sandbox.
- RSS auto-download بقواعد ومراقبة الخلاصات.
- Watched folders: Folder Watch و crawljob و HotFolder.
- واجهات الأتمتة: intents بأسلوب Tasker، إجراءات خدمة 1DM، REST API، MCP، aria2 RPC.

### B7 — المستضيفات والحسابات و captcha (46)

- منظومة plugins للمستضيفات و decrypters (JDownloader ≈ 1104 + 680، pyLoad ≈ 210 + 71).
- تحديث صامت للـ plugins وقائمة سوداء وإعدادات لكل plugin وحالة «معطوب».
- معالجة مهلات المستضيف المجاني وحدود IP ومهلات إعادة المحاولة.
- قواعد التقاط لمواقع الاستضافة ونمط «ملف واحد لكل موقع» من IDM.
- مدير الحسابات المميزة و multi-hoster ومفتاح premium وتحديث الحساب.
- تعطيل مؤقت للحساب وقواعد استخدام الحسابات.
- Cookie login وكلمة مرور التنزيل ووضع premium-only.
- عضويات VIP (Xunlei).
- Debrid: فتح الروابط، روابط مؤجلة، كشف المستضيفات المدعومة.
- تسجيل دخول device code/PIN، تحقق الموقع الجديد، فحص cache، روابط stream.
- Captcha: OCR مدمج، نوافذ نصية وبالنقر، حل عبر المتصفح/WebView.
- خدمات حل مدفوعة (2Captcha, Anti-Captcha, 9kw …) وحل عن بُعد عبر MyJDownloader.
- قواعد الجودة والتخطي والوضع الصامت.
- Reconnect: IP جديد تلقائياً، مهلات، فحص IP، معالج، طرق (LiveHeader, UPnP, batch).
- فحص الروابط: حالة online جماعية، link checker بالألوان، dry-run.

## 3. The 15 hardest features to build on Android, and why

| # | Feature (rows) | Why it is hard |
|---|---|---|
| 1 | System-wide capture from other browsers and apps (B1 automatic takeover, advanced integration) | No global hook. VpnService cannot read TLS content; accessibility and overlay are restricted settings for sideloaded apps and accessibility triggers Play Protect blocks. Only intent filters, share and the in-app browser remain. |
| 2 | Background clipboard monitoring (B1) | Android 10+ lets only the focused app or the default keyboard read the clipboard. ADM removed it in 8.5. Must become check-on-foreground. |
| 3 | YouTube extraction with EJS and PO tokens (B3) | Needs Python 3.11+, yt-dlp-ejs and a JavaScript runtime per ABI; breaks weekly; German rulings and the pending US appeal create litigation risk. |
| 4 | Site-extractor coverage without GPL (B3) | youtubedl-android and NewPipe Extractor are GPL-3.0. A closed app must run yt-dlp through a permissive runtime or write its own extractors. |
| 5 | Runtime-updated engines, plugins and extension store (B3, B6) | Target 34 requires dynamically loaded code to be read-only, target 37 extends this to native libraries; unsigned code is a security hole. Team 7's own rule on this is unresolved (X9). |
| 6 | Live stream recording and long transfers (B3) | `dataSync` foreground services stop after 6 h per 24 h on target 35+; user-initiated jobs cannot be started from an alarm or boot. |
| 7 | Scheduler, autostart at boot, resume after reboot (B6) | Boot receivers cannot start `dataSync` at target 35+; exact alarms are user-granted; force stop cancels alarms; OEM battery killers. |
| 8 | FFmpeg-dependent processing: merge, transcode, burn-in subtitles, cut, crop (B3, B5) | ffmpeg-kit is retired; the FFmpeg inside youtubedl-android is a GPL-3.0 build. An own LGPL build without x264/x265, dynamically linked, 16 KB aligned, per ABI is needed; software encodes are slow and hot; codec patents. |
| 9 | Media sniffer for blob/MSE and service-worker sites (B2, B3) | `shouldInterceptRequest` gives URL and headers but no bodies; `blob:` playback has no downloadable URL; token-bound segment URLs. |
| 10 | Real extensions, userscripts and full ad blocking in the browser (B2) | System WebView has no extension API. GeckoView adds an estimated 50–80 MB per ABI; adblock-rust needs a JNI wrapper; GM_* APIs must be emulated. |
| 11 | Hoster plugin ecosystem, premium accounts and captcha solving (B7) | Hundreds of site plugins maintained daily; automated captcha solving is a terms-of-service and legal risk; debrid providers are under legal pressure. |
| 12 | IP reconnect (B7) | Phones rarely control the router; toggling mobile data or airplane mode needs root or Shizuku. |
| 13 | Shutdown, Wi-Fi switching and run-a-program post-actions (B6) | Apps cannot power off the device or toggle Wi-Fi since Android 10; there is no exec of external programs. Only intents, broadcasts and webhooks are available. |
| 14 | Archive extraction with RAR5, password lists and multi-part sets (B5) | No system library. 7-Zip-JBinding ships a 2016 engine; unRAR licence terms are unverified; zip-slip and decompression-bomb defences are mandatory. |
| 15 | Site mirroring with link conversion and JavaScript rendering (B4) | HTTrack is GPL-3.0 and SingleFile AGPL-3.0, so the crawler must be written from scratch; script-built sites need a hidden WebView; long crawls hit the background limits. |

Always blocked, whatever the effort: DRM circumvention (key-supplied CENC decryption, CDM key extraction, licence spoofing, RTMPE). The product detects protected streams and refuses.

## 4. Contradictions between reports and how they were resolved

| # | Contradiction | Resolution in the CSV |
|---|---|---|
| 1 | ADM per-download scheduling: vendor 6.3.5 changelog (Team 1) vs a review saying whole-app only (Teams 1 and 4) | Kept as T0, status likely; needs a device check. |
| 2 | Team 4 says no app has a Quick Settings tile or widget; Team 1 and Team 2 confirm both for ADM and 1DM | Tile kept as an existing T0 feature (Board A). |
| 3 | Team 6 credits subscriptions only to 4K Video Downloader Plus; Team 4 and Board B show YTDLnis "observe sources" | Both listed; T1. |
| 4 | Team 6 tags JDownloader link-crawler rules, clipboard observer, Event Scripter, Packagizer, delete-after-extract as unverified; Team 3 read them from source | Confirmed, citing Team 3 (Board B). |
| 5 | Clipboard limit on Android 10+: fact in Team 3, unverified in Team 6 | Treated as verified (Board B); background monitoring rated low. |
| 6 | Team 3 says accessibility or keyboard capture is acceptable off-Play; Team 7 and Board C say never | Team 7 followed: capture rows that need accessibility are rated low with the reason. |
| 7 | Team 3 matrix: RSS auto-download "Folx only"; Team 5 lists it in qBittorrent, LibreTorrent, Flud and others | Merged row, T1 through the Android torrent clients. |
| 8 | Team 6 "every Android media downloader wraps youtubedl-android" vs YTDLnis 1.9 shipping its own packages | Both facts kept as separate rows (engine self-update; upgradable runtime packages). |
| 9 | FFmpeg licence: Team 6 groups builds under LGPL; Board B shows the youtubedl-android build is GPL-3.0 | Notes state that a closed app needs its own LGPL build. |
| 10 | Team 3 Folder Watch interval 10 s (source) vs 1 s (article) | Both values recorded in the row. |
| 11 | 1DM scheduler tier: store says Plus-only, Lite changelog lists it | Feature kept as T1 confirmed; tier noted where relevant. |
| 12 | IDM batch download from clipboard: Team 2 "likely", Board A says the cited page is about single-URL monitoring | Not credited to IDM; the feature stands on 1DM, AB DM, uGet, XDM. |
| 13 | Chrome download-later prompt: Team 4 "confirmed", Board A "2020 flag only" | Status likely with the note. |
| 14 | Team 8 "MCP not found on Android" vs Team 4 Gopeed strings | Listed as T1 (Board C). |
| 15 | Developer-verification scope (Team 6 vs Team 7) | Not a feature row; Team 7 and Board C position assumed. |

## 5. Unresolved

- ADM settings were never read from the app. Site Manager fields, Editor fields (login, headers, referer, cookies), completion actions, checksum algorithms, browser options (incognito, desktop mode, search engine) and the stream quality picker stay unverified, so the T0 set (76 rows) is a lower bound.
- IDM batch dialog details, `.ef2` extension, per-download completion options and COM API rest on recollection.
- JDownloader and pyLoad "names-only" rows (account rules, extra containers, notifier and captcha addons) describe file names, not observed behaviour.
- Whether Gopeed and AB Download Manager shared strings (post-download scripts, shutdown, browser-extension hand-off) are active in their Android builds.
- FDM 6 settings, FlashGet classic and Xunlei rows rest on thin or secondary sources.
- SponsorBlock data licence, unRAR terms, WebView `saveWebArchive` and print adapter, Cast dependence on Play services.
- Split-APK install and the code-loading rule (X9, X17) await a client and security decision.
