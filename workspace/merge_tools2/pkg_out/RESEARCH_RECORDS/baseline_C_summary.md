# Baseline C summary: interface, notifications, appearance, files, settings, security, diagnostics, platform, monetisation

Companion to `baseline_C.csv` (515 rows, IDs C-0001 to C-0515). Consolidation only: no web research and no code. Sources: the eight team reports and three Board reviews in `/home/claude/research/`, including Team 1 revision 3 (ADM 14.0.38 APK reading, section 2A).

Tier rule used: **T0** = present in ADM Android (parity minimum; the row status says how well it is evidenced); **T1** = present in another Android app, including specialised Android apps such as Seal, YTDLnis, Aria2App and Android torrent clients; **T2** = desktop download managers only; **T3** = specialised non-Android tools only (desktop torrent clients, CLI engines) or, in 8 rows, a platform or Board requirement that no surveyed product has (found_in starts with "none found").

Scope boundary: engine, protocols, network rules, torrent, cloud and queues are Part A; capture, browser, media, post-processing and automation are Part B. Where a row touches those (editor header fields, limiter switch, browser launcher icon, share card), it carries a cross-reference in notes so the merge can de-duplicate.

## 1. Counts

### By category and tier

| Category | Rows | T0 | T1 | T2 | T3 |
|---|---|---|---|---|---|
| C1 Main interface and download list | 135 | 70 | 37 | 28 | 0 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 70 | 34 | 23 | 12 | 1 |
| C3 Appearance and personalisation | 41 | 19 | 12 | 6 | 4 |
| C4 File management and storage | 69 | 20 | 38 | 9 | 2 |
| C5 Settings and profiles | 52 | 19 | 26 | 6 | 1 |
| C6 Security and privacy | 38 | 7 | 20 | 8 | 3 |
| C7 Statistics, logs and diagnostics | 30 | 7 | 12 | 7 | 4 |
| C8 Platform integration and accessibility | 41 | 16 | 19 | 4 | 2 |
| C9 Monetisation and distribution | 39 | 16 | 15 | 7 | 1 |
| **Total** | **515** | **208** | **202** | **87** | **18** |

### By category and status

| Category | confirmed | likely | unverified |
|---|---|---|---|
| C1 Main interface and download list | 134 | 1 | 0 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 64 | 5 | 1 |
| C3 Appearance and personalisation | 37 | 2 | 2 |
| C4 File management and storage | 68 | 1 | 0 |
| C5 Settings and profiles | 50 | 2 | 0 |
| C6 Security and privacy | 33 | 3 | 2 |
| C7 Statistics, logs and diagnostics | 29 | 1 | 0 |
| C8 Platform integration and accessibility | 38 | 1 | 2 |
| C9 Monetisation and distribution | 28 | 10 | 1 |
| **Total** | **481** | **26** | **8** |

### By category and Android feasibility

| Category | high | medium | low | blocked |
|---|---|---|---|---|
| C1 Main interface and download list | 126 | 9 | 0 | 0 |
| C2 Notifications, widgets, tiles, overlays and dialogs | 50 | 16 | 2 | 2 |
| C3 Appearance and personalisation | 38 | 2 | 1 | 0 |
| C4 File management and storage | 63 | 4 | 2 | 0 |
| C5 Settings and profiles | 47 | 3 | 0 | 2 |
| C6 Security and privacy | 26 | 8 | 3 | 1 |
| C7 Statistics, logs and diagnostics | 28 | 2 | 0 | 0 |
| C8 Platform integration and accessibility | 34 | 4 | 2 | 1 |
| C9 Monetisation and distribution | 29 | 6 | 2 | 2 |
| **Total** | **441** | **54** | **12** | **8** |

Blocked rows (reason is in the CSV notes): C-0180 Tray icon and tray menu; C-0181 Taskbar / Dock progress; C-0332 Desktop window behaviour toggles; C-0335 Process memory priority; C-0400 Mark-of-the-Web / quarantine flag; C-0466 Android Auto; C-0493 Play licence check; C-0513 Billing through Play and Huawei.

## 2. Scope per category (Arabic)

### C1 الواجهة الرئيسية وقائمة التنزيلات

- تبويبات القائمة (Queue / Finished) والتنقل بينها بالسحب، مع تبويب "Started" وإعادة ترتيب التبويبات وعدّاد العناصر.
- تبويبات وعروض حسب الحالة (running، queued، scheduled، errored، Recycled) وشجرة الفئات في IDM.
- قائمة موحّدة لـ HTTP والـ torrent، وعرض list / grid، وصور مصغّرة للوسائط.
- محتوى السطر: السرعة والحجم والوقت، خيارات عرض التقدّم، بطاقة قابلة للتخصيص، وأعمدة IDM وتخصيصها.
- مؤشرات: قابلية الاستكمال (Resume)، السرعة المتوسطة أو اللحظية، وحدات الحجم والسرعة، التاريخ النسبي.
- حالات التنزيل، ومنها انتظار الشبكة وانتظار إعادة المحاولة وحالة كل جزء.
- الترتيب: order والحجم والاسم والوقت والفئة والتقدّم والسرعة، وزر Apply sorting، والترتيب الطبيعي للأسماء.
- الفلترة: درج أيمن، حسب النوع والحالة والـ Torrents والـ Seeding وتاريخ الإضافة والامتداد، وفلاتر مركّبة و Views محفوظة.
- البحث في القائمة، شريط بحث دائم، وبحث بـ regex.
- التجميع: حسب النوع أو الوقت، packages، عرض شجري، ووسوم tags.
- التحديد المتعدد: Select all، عكس التحديد، الحجم الإجمالي للمحدَّد.
- الإجراءات الجماعية: Start all / Stop all / Delete all، حذف مع الملفات، مشاركة، تغيير المجلد، Retry all، مسح المكتمل، النقل إلى queue أو فئة.
- الإيماءات: النقر للبدء والإيقاف، الضغط المطوّل لقائمة السياق، السحب على السطر، السحب لإعادة الترتيب.
- الدرج الأيسر للخيارات السريعة مع رسم السرعة والتقدّم الإجمالي، الشريط السفلي، زر FAB، و "Buttons in menu".
- شريط أدوات IDM وتخصيصه، تسميات الأيقونات، زر إجراء سريع، الشاشة المفضّلة، ولوحة dashboard.
- قائمة السياق: Open / Open with / Open folder، مشاركة، نسخ الرابط، إعادة التنزيل، الحذف مع الملف، التعديل.
- الخصائص والتفاصيل: نافذة Properties، تبويبات Details / Files / Statistics / Servers / Peers، الوصف، صفحة المصدر، الـ hashes.
- حقول الـ Editor: الرابط والاسم و Start / Add، Scheduler و Checksum و Downloading، الـ threads والسرعة والمجلد والأولوية والمساحة الحرة.
- حقول إضافية في تطبيقات أخرى: login/password، headers و referer و cookies و User-Agent، سجل الروابط.
- تصوير التقدّم: شريط الأجزاء، مخطط الاتصالات، piece map، رسم السرعة لكل مهمة، ونافذة تقدّم مستقلة.
- إضافات من قراءة ADM APK: خيار Single list، إحصاءات إضافية في السطر، تحريك العنصر Up / Down / To top / To bottom، نوافذ "Open or download again" و "Stop or force download"، وزر Refresh في الـ Editor.

### C2 الإشعارات والـ widgets والـ overlay

- إشعار الخدمة الدائم مع التقدّم والسرعة، وتشغيل الخدمة عند الحاجة فقط.
- إشعار مستقل لكل تنزيل مع أزرار إجراءات، أو إشعار مُجمّع.
- قنوات الإشعارات (Notification channels) في ADM و 1DM و YTDLnis.
- أزرار الأوامر في الإشعار: Add و Settings و Browser، وبدء أو إيقاف الكل، والخروج.
- إعدادات: الأولوية، شاشة القفل، المسح عند الخروج، مفاتيح إشعار التقدّم والاكتمال والانتظار.
- أنواع الأحداث القابلة للاختيار، الإخفاء عند إطفاء الشاشة، معدّل التحديث، إلغاء الإشعارات الترويجية.
- محتوى الإشعار: حالة انتظار الشبكة، فتح أو مشاركة الملف من إشعار الاكتمال، Live Update.
- الأصوات: صوت الاكتمال، نغمة مخصّصة، منتقي نغمات مع بحث، صوت لكل حدث.
- الاهتزاز ومدته، ومؤشر LED ولونه.
- Home-screen widget للتنزيلات النشطة (موجود في ADM: ميزة parity).
- Quick Settings tile (ADM) وحتى أربع بلاطات قابلة للتخصيص (1DM).
- اختصارات التطبيق (App shortcuts) وأيقونة مستقلة للمتصفح في المشغّل.
- شريط تقدّم overlay فوق كل النوافذ ونافذة always-on-top للتنزيلات النشطة.
- سلة عائمة (drop target) ومراقب مهام عائم في برامج سطح المكتب.
- أسطح سطح المكتب غير القابلة للنقل: tray و taskbar / Dock.
- نوافذ الاكتمال: Download complete، مفتاح عام ولكل تنزيل، فتح الملف تلقائياً، تحذير قابل للإلغاء قبل الإجراء.
- الوضع الصامت بلا نوافذ ومفتاح نافذة تأكيد التنزيل.
- قنوات أخرى: مركز إشعارات داخلي، فقاعات قابلة للضبط، gaming mode، بريد إلكتروني، Growl و Discord.
- إضافات من قراءة ADM APK: إحصاءات إشعار الخدمة، أسماء الأوامر، أصوات واهتزاز لكل حدث، قناة الصوت، إعدادات الـ widget، إجراءات البلاطتين، وإعدادات Top window (ألوان وحجم ومحاذاة).

### C3 المظهر والتخصيص

- واجهة Material فاتحة افتراضياً.
- سمة داكنة، اتباع النظام، سمة سوداء (AMOLED)، ومفتاح سريع في الدرج.
- سمة عالية التباين و Dynamic colour (Material You).
- مجموعات سمات مسمّاة وسمة افتراضية منفصلة للداكن والفاتح (AB DM).
- سمات مخصّصة ومتجر سمات مع مشاركة عبر URL (1DM).
- Skins لشريط الأدوات ونمط الواجهة ومجموعة الأيقونات في برامج سطح المكتب.
- ألوان شريط الأدوات ومنتقي ألوان مع شفافية (ADM)، ولون accent.
- أيقونات adaptive واختيار أيقونة التطبيق.
- الخط المخصّص ومقياس الواجهة (UI scale) ودعم High-DPI.
- التخطيط: قائمة edge-to-edge، إظهار وإخفاء أجزاء الواجهة، وضع menubar، splash screen.
- اللغات: عدد اللغات في كل منتج، منتقي لغة داخل التطبيق، لغة لكل تطبيق من النظام.
- اكتشاف اللغة عند أول تشغيل، الترجمة المجتمعية عبر Crowdin، والترجمات الجزئية.
- دعم RTL (العربية والفارسية والعبرية) ومتطلبات bidi والأرقام.
- الأجهزة اللوحية: تخطيط بلوحتين، تخطيط متجاوب، multi-window، والأجهزة القابلة للطي.
- إضافات من قراءة ADM APK: Material You، لون accent، ألوان فردية لكل عنصر، أيقونات ملوّنة، ولوحة جانبية دائمة على الأجهزة اللوحية.

### C4 إدارة الملفات والتخزين

- مجلد الحفظ الافتراضي ومنتقي المجلدات مع إنشاء مجلد جديد.
- مجلدات حديثة ومفضّلة، "Save as default"، والسؤال عن المكان كل مرة.
- متغيّرات المسار (سنة / شهر / يوم) ومجلد فرعي حسب الموقع أو قائمة التشغيل.
- مجلدات منفصلة للفيديو والصوت وللـ torrents.
- Cataloging: مجلد لكل نوع ملف، مع قائمة الفئات الجاهزة.
- فئات مخصّصة بامتدادات وأنماط URL، تصنيف تلقائي، إعادة ترتيب وإعادة ضبط.
- استراتيجية الحفظ عند الإضافة المتعددة وفئات لها حدودها الخاصة.
- الـ SD card: صلاحية الوصول، زر SD-card، منتقي SAF، اختيار جذر التخزين.
- USB OTG، تخزين التطبيق الخاص، وخيار All-files access، والحفظ الافتراضي بلا صلاحيات.
- المساحة: شاشة Storage info، فحص المساحة قبل البدء، خطأ FAT32، إيقاف مؤقت عند امتلاء القرص.
- التسمية: Beautiful file name، إصلاح المحارف، Unicode والأسماء العربية، قوالب التسمية.
- أنواع ملفات إضافية وتصحيح الأنواع الخاطئة.
- تعارض الأسماء: إعادة تسمية تلقائية، سؤال قبل الاستبدال، سياسة file-exists.
- الملفات المؤقتة: مجلد مؤقت، لاحقة .part، التنزيل إلى cache ثم النقل، مدير الملفات المؤقتة.
- حذف الملف الجزئي عند الإلغاء أو عند الخطأ.
- عمليات الملفات: إعادة التسمية، النقل بعد التنزيل، تغيير المجلد، متابعة النقل، حذف المجلدات الفارغة.
- تتبّع الملفات المحذوفة خارج التطبيق، وقت الخادم للملف، Media rescan، وتثبيت APK.
- تنظيف القائمة: مسح المكتمل القديم تلقائياً وسياسات الإزالة.
- مدير ملفات مدمج، مجلد مخفي، ومجلد خاص.
- تصدير تنزيل غير مكتمل لجهاز آخر، ووضع portable، ووسوم يبحث فيها النظام.

### C5 الإعدادات والملفات التعريفية

- خريطة أقسام إعدادات ADM وشجرة إعدادات 1DM.
- بحث في الإعدادات (Settings search).
- محرّر كامل لخيارات المحرّك وقائمة Quick options ومعدّل تحديث الواجهة.
- التشغيل بعد الإقلاع (Autostart) واستكمال التنزيلات عند فتح التطبيق.
- عدّ تنازلي قبل البدء، صفحات تعريفية، ومعالج أول تشغيل مع الاستعادة.
- سلوك الخروج: خيارات الخروج، الخروج عند الاكتمال، Terminate app، رجوع مرتين.
- سلوك التطبيق بعد الاكتمال أو الإيقاف أو الخطأ.
- الطاقة: إبقاء الشاشة مضاءة، wake lock و Wi-Fi lock.
- Site Manager: ملف إعدادات لكل موقع (ADM).
- قواعد لكل host مع wildcards وعدد الأجزاء لكل نطاق.
- ملفات تعريف حسب نوع الاتصال (Wi-Fi / mobile) والتبديل حسب الشبكة أو الـ SSID.
- واجهة الحدود: أوضاع السرعة الجاهزة، تغيير الحدّ أثناء التنزيل، مفتاح محدّد السرعة، ملفات حدود متعددة.
- النسخ الاحتياطي والاستعادة إلى ملف، والتصدير والاستيراد الانتقائي.
- نسخ سحابي (Google Drive / Dropbox / REST)، حماية بكلمة مرور، استعادة انتقائية.
- نسخ مجدول، قواعد Wi-Fi والاحتفاظ، نسخ إلى الحافظة.
- تصدير القائمة إلى txt أو JSON أو صيغة التطبيق، واستيراد قوائم برامج أخرى.
- تصدير واستيراد الإعدادات والملفات التعريفية.
- إعادة الضبط ومسح البيانات.
- المساعدة: FAQ و Telegram والبريد، سجل التغييرات، صفحة التطبيق والسياسة، Tell a Friend.
- إضافات من قراءة ADM APK: بدء التنزيل بعد الإضافة، الإضافة أعلى أو أسفل القائمة، إيقاف الخدمة عند عدم النشاط، نسخ Android الاحتياطي، ونصائح داخل الإعدادات.

### C6 الأمان والخصوصية

- العمل بلا حساب.
- مجموعة الصلاحيات المطلوبة في ADM.
- معالج صلاحيات يشرح السبب، وموقف الحد الأدنى من الصلاحيات.
- طلب صلاحية الإشعارات.
- وضع خاص برمز مرور وقفل وإخفاء تنزيلات (DAP).
- تشفير ملفات التنزيلات الخاصة.
- خزنة كلمات مرور مشفّرة (1DM) مع فتح بـ PIN أو البصمة.
- مولّد كلمات مرور، تعبئة تلقائية، استيراد وتصدير مشفّر و CSV.
- قائمة بيانات دخول المواقع (Site logins).
- Secure URL mode لإخفاء الروابط.
- تنزيل متخفٍّ (Incognito) وإيقاف المعاينات.
- مسح cookies والسجل والـ cache وسجل الروابط.
- مفتاح إحصاءات الاستخدام، وبناء بلا متتبّعات.
- سياسة الخصوصية وإفصاح data-safety.
- الشهادات: تجاهل أخطاء SSL، تفاصيل الشهادة، CA مخصّصة، أدنى إصدار TLS.
- فحص الفيروسات: hook بعد التنزيل، إعدادات جاهزة للبرامج، فحص متعدد، VirusTotal.
- آراء المجتمع في الملفات، و Mark-of-the-Web.
- تحذير الملفات الخطرة وتنبيه Private Space (متطلبات منصة لا ميزات سوق).
- إضافات من قراءة ADM APK: طلب صلاحية STORAGE، السماح بـ cleartext HTTP، ومعرّفات الإعلانات ونوافذ الموافقة.

### C7 الإحصاءات والسجلات والتشخيص

- قائمة المكتمل كسجل للتنزيلات.
- إحصاءات التنزيلات السابقة (ADM).
- ترتيب السجل وإزالة المكرّر والبحث والحذف المتعدد.
- مسح السجل وحذف الملفات كإجراءين منفصلين.
- سجل في قاعدة بيانات مع تنظيف السجلات القديمة.
- تبويب إحصاءات لكل مهمة وإحصاءات إجمالية ورسوم.
- اختبار الاتصال وزر Test connection.
- سجل لكل تنزيل وسجل حيّ للمهمة.
- مفتاح التشخيص مع مشاركة السجل، ومجلد السجلات.
- نافذة السجل ومستويات التسجيل، وسجلات peers و DHT.
- رسائل خطأ مفهومة مع اقتراح الحل (AB DM).
- صفحة Troubleshooting ورموز خطأ مميّزة.
- تصدير ZIP تشخيصي وفحص سلامة قاعدة البيانات.
- نافذة تقرير التعطّل، وتقارير أعطال الإضافات، و SDK خارجي للأعطال.
- إضافات من قراءة ADM APK: قائمة رسائل الحالة والخطأ (نحو 60 رسالة)، صف Message في الخصائص، ورسالة "App crash? Send me video!".

### C8 التكامل مع النظام وإمكانية الوصول

- معالج الروابط في "Complete action using" وإمكانية تعطيله.
- تسجيل المتصفح المدمج كمتصفح نظام.
- معالجة ملفات .torrent ومخططات magnet و ftp و sftp.
- عميل BT افتراضي ومعالج تنزيلات النظام (VIEW_DOWNLOADS).
- مخطط deep-link خاص ورابط intent: من صفحات الويب.
- هدف المشاركة (Share target)، مشاركة الصفحة إلى المتصفح، SEND_MULTIPLE.
- إجراء تحديد النص (PROCESS_TEXT) وبطاقة مشاركة فوق التطبيق المصدر.
- Intent API في ADM: إضافة تنزيل، مجلد الوجهة، headers.
- قابلية الاختيار كمنزِّل خارجي من تطبيقات أخرى.
- Intent API في 1DM: extras مسمّاة، قوائم ملفات، أعلام، فتح المتصفح، start-all / pause-all.
- Tasker: خروج قابل للاستدعاء و intents بخلفية صامتة.
- التسليم إلى منزِّل آخر أو منزِّل النظام.
- Android TV و Chrome OS، مع Wear OS و Android Auto (غير موجودة في أي تطبيق).
- TalkBack، النص الكبير ومقياس الخط، واختصارات لوحة المفاتيح.
- تحذيرات battery saver و battery optimization وإرشادات البقاء في الخلفية.
- محدّث داخل التطبيق، قنوات stable / beta، وفحص دوري للتحديثات.

### C9 تحقيق الدخل والتوزيع

- إعلان banner دائم وإعلانات بملء الشاشة.
- شبكات الإعلانات والـ SDKs المدمجة.
- مساحة الإعلان لمعلومات التنزيل، وعلامات المتجر.
- منتجات مجانية بلا إعلانات، والممارسات السيئة (ad fraud و bundleware) المطلوب تجنّبها.
- شراء لمرة واحدة لإزالة الإعلانات (ADM) وما الذي يفتحه Pro.
- نسخة مدفوعة كتطبيق مستقل (1DM+) وما الذي تفتحه.
- بوابات Pro في Loader Droid و DAP و Folx وتطبيقات أخرى.
- ميزة للنسخ المسجّلة فقط (IDM).
- التحقق من الترخيص عبر Play والتسجيل برقم تسلسلي.
- استعادة الشراء ومهلة الاسترداد.
- تجربة 30 يوماً ومستويات الترخيص والأسعار المرجعية.
- موزّعون إقليميون وطرق دفع محلية.
- الاشتراكات: خدمة سحابية، عضوية VIP، مستويات إضافية مدفوعة.
- التبرّعات والرعاية.
- قنوات التوزيع: المتاجر، خارج Play، المصدر المفتوح.
- خط إصدار قديم، نسخة Lite، نسخة شقيقة خارج المتجر، واستبعادات سياسة المتجر.
- إضافات من قراءة ADM APK: خيارات اشتراك شهري وسنوي لإزالة الإعلانات، الدفع عبر Play Billing و Huawei IAP، رسالة المتجر البديل، ورابط التقييم.

## 3. ADM screens still needing a device walkthrough

Copied from the final section of `team1_adm_android.md` (section 4, "Still unverified after the APK reading", revision 3). Team 1 was revised while this consolidation was running: the client supplied the ADM 14.0.38 APK and its strings, manifest and layouts were read as data. That reading closed most of the earlier screen-by-screen walkthrough list, and this baseline uses it (it wins over Team 1's older sections 2.1 to 2.19 where they disagree). What is left needs the app running on a device:

| # | Open item | Why the APK reading does not settle it |
|---|---|---|
| 1 | Slider ranges and step tables: download speed and upload speed steps (default is step 961 = MAX), real maximum of simultaneous downloads (5 inferred) and threads (16 inferred), bounds of battery level, large-file size, service idle minutes, share ratio and seeding time | Values are computed in obfuscated code; only isolated constants (5, 16, 90, 365, 900, 961) are visible |
| 2 | Proxy type and authentication (HTTP vs SOCKS, user/password) | Only a host:port hint string exists; SOCKS strings belong to the torrent library |
| 3 | Which User-Agent presets are offered in each list and their labels | Preset strings are code constants without resource labels |
| 4 | Exact contents of the notification command-button list (8 slots) and of the "Buttons in menu" list | Lists are built in code from shared labels |
| 5 | Media sniffer behaviour: what is detected, whether quality variants are offered in "Streams", how TS is converted to MP4, DRM handling | Runtime behaviour; no ffmpeg library is bundled |
| 6 | "Smart" versus "Classic" multi-threading and "Smart download": what the algorithms do | Behaviour, not strings |
| 7 | Meaning of hidden torrent keys (TORR_WIFI, TORR_CHARGING, TORR_MOVE*, TORR_BEFORE) and whether they have UI | Keys without visible strings |
| 8 | Whether Wi-Fi / mobile-data switching, clipboard auto-interception and silent mode still work on Android 10-14, or are hidden at run time | Strings remain in the APK even where the OS blocks the action |
| 9 | Layout of the main list on phone, tablet and TV; gestures (swipe between tabs, drawer edges); drag reordering | Placement and gestures are not provable from resources |
| 10 | Purchase prices, which of the five purchase options are shown per store, restore behaviour | Filled from the store at run time |
| 11 | Import/export formats in detail: .db schema, settings .xml keys, txt import syntax (the `<line>` / `<info>` separators are known only for intents) | Formats are produced in code |
| 12 | Differences between 14.0.38 and 14.0.44 (Android 10 minimum, any added or removed settings) | Only 14.0.38 was supplied |
| 13 | Real-world reliability items from reviews (torrent regressions, lost lists, background kills) | Behavioural |
| 14 | Human-reading items carried over: changelog 9.x-14.x, the 4PDA threads and DVGet, the vendor FAQ page (URL now known: advancedapp.kz/faq_en.htm) | Not in the APK |

Consequence for Part C: T0 rows now carry real option names, defaults and labels from the APK, but slider ranges and step tables, the exact command-button and "Buttons in menu" lists, list layout and gestures on phone / tablet / TV, purchase prices and restore, import/export file formats, and anything added or removed between 14.0.38 and 14.0.44 remain unverified. The Board reviews predate revision 3, so Board A's "rejected as baseline" verdict on Team 1 refers to an older text.

## 4. Contradictions between reports and how they were resolved

| # | Contradiction | Resolution in baseline_C.csv |
|---|---|---|
| 1 | Team 4 (sections 22, 24) calls a Quick Settings tile and a modern widget absent from every app and a differentiator; Team 1 confirms ADM has a widget, tiles and app shortcuts; Team 2 confirms up to four tiles in 1DM | Board A ruling applied: widget, tiles and shortcuts are T0 parity rows (C2), now with APK detail (two tiles with configurable actions, resizable five-row widget, three static shortcuts). |
| 2 | Team 4 says hidden or encrypted downloads appear only in DAP; Team 2 confirms a 1DM hidden folder; Team 4's own Seal section has a private directory | Three separate rows: hidden folder (1DM), private directory (Seal), passcode + encryption (DAP Android). None exists in ADM 14.0.38. |
| 3 | Team 1 older rows vs the APK reading (section 2A): APK install permission, speed presets, per-download priority, pure black theme | Section 2A wins. Install-APK row no longer lists ADM (no install-packages permission in 14.0.38); "speed mode presets" is now FDM-only (ADM has a slider with MAX and Classic / Smart multi-threading); priority is JDownloader-only (ADM uses queue position); pure black is kept as likely from the 12.3 changelog. |
| 4 | ADM purchase model: vendor text and Team 1 said one-time ad removal only; the APK purchase dialog has monthly, annual, lifetime, cheap and expensive options | New T0 row for subscription options; one-time row kept. Prices and which options each store shows are unverified. |
| 5 | ADM language count: 24 (Uptodown) vs 27 (Crowdin page) vs 29 resource locales in the APK | APK count used (29 besides English), with the caveat that some locales may be SDK-only. Arabic is a verified app translation, so RTL is T0 for existence; quality is still untested. |
| 6 | Team 1 originally listed FTP, USB storage and RTL quality for ADM from a tertiary page; Board A ordered them dropped | FTP stays dropped (the APK registers no ftp scheme). USB OTG is a 1DM-only T1 row. RTL is restored on APK evidence, not on the tertiary page. |
| 7 | ADM per-download scheduling: vendor 6.3.5 changelog vs GuidingTech and Team 4 ("whole-app only") | APK settles it: the Editor has a per-download Scheduler row. |
| 8 | ADM "update link" action: Team 1 called it unknown; Board A asked for a clear statement | APK settles it: Editor has Refresh, the app remembers the source page, and status texts "link is outdated" / "link has been refreshed" exist. |
| 9 | Board A recollections of ADM (context menu items, Editor fields, Site Manager fields) were ordered not to be merged | Now merged only where the APK confirms them (Edit, Copy link, move in queue, delete with file; path, threads, speed, User-Agent, proxy). Login/password fields are not in the APK and stay out. |
| 10 | Android TV: Team 4 and Team 8 credit Download Navi and others; nothing on ADM | APK shows a leanback launcher entry and TV layouts, so Android TV is a T0 parity row. |
| 11 | ADM ad SDK list: privacy policy names six vendors; the APK bundles more (AppLovin, Pangle, Mintegral, Unity, Vungle, Amazon) | APK list used in C9; noted as longer than the policy. |
| 12 | DVGet: current sibling build on 4PDA (Team 1) vs the author's earlier app, 5.1.1, April 2016 (Team 4) | Unresolved; one C9 row with status unverified. The DVGet widget is merged into the ADM widget row as "likely". |
| 13 | 1DM tiers: store says scheduler and MD5 are Plus-only; the Lite changelog lists both; free concurrency unknown (Team 2) vs 10 (MakeUseOf) | "What 1DM+ gates" row records the listing, flags the inconsistency, and takes 10 as likely per Board A. |
| 14 | Team 8 says no app explains errors with fixes; Team 4 confirms AB Download Manager does | Board C ruling applied: T1 confirmed row in C7. ADM has a message catalogue without fixes (separate T0 row). |
| 15 | Team 3 treats overlay bubbles and accessibility capture as acceptable off-Play; Team 7 lists overlay as a restricted setting and accessibility as never | Overlay rows (ADM "Top window") are feasibility medium with the restricted-settings note; nothing in Part C relies on accessibility services. |
| 16 | Boot behaviour: ADM "Auto-start service after turning on phone" (dataSync service) vs the Android 15 rule that a boot receiver cannot start a dataSync service at target 35+ | Row kept as T0 parity with feasibility medium and the Board C wording (persisted job or one-tap notification). ADM targets SDK 34, which is why it still works there. |
| 17 | ADM after-finishing and scheduler options that switch Wi-Fi or mobile data, and silent mode, vs Android 10+ restrictions | Strings remain in the APK; rows carry feasibility medium or a note that the OS blocks the action. |
| 18 | Pricing: Team 7 marks IDM tiers and the 1DM+ price unknown; Team 2 read USD 11.95 / 24.95 and USD 3.99 from vendor pages | Team 2 figures used (Board C correction C13). |
| 19 | Team 3 header claims 544 confirmed rows although several carry "likely" parts; DAP "file shredder" and Folx free-tier torrent are not in the cited sources | Caveats carried in notes; names-only Board B additions are marked likely; the Folx tier claim is removed. |
| 20 | FDM Android update date and rating differ between Team 4 and Team 8; Flud paid twin stated by Team 8 but unverified in Team 5 | Store figures are not used in Part C; the Flud point is carried with its caveat. |

Rows the Boards ordered out and that are therefore absent: Team 1 rows 28 (FTP) and 116 (USB) and the iPhone/PC claim; Loader Droid "Music Library"; UC Browser "built-in cloud storage"; the four generic Play clones; InsTube and Unchained. Board recollections that the APK does not confirm (`com.dv.adm.pay`, IDM `.ef2`, ADM login/password fields) appear only as "unverified" in notes.

Still open after consolidation: ADM slider ranges and the items in section 3; changes between 14.0.38 and 14.0.44; DVGet; ADM purchase prices and whether a separate Pro package still exists; Arabic quality in ADM, 1DM and FDM; 1DM free-tier limits; whether AB Download Manager's completion dialog and shutdown warning are active on Android; the IDM sound-event list. Parts A and B were consolidated in parallel and may still reflect Team 1 before revision 3; cross-referenced rows should be re-checked at merge.
