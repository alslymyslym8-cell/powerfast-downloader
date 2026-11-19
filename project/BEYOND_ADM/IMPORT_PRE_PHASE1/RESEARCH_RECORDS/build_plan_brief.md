# موجز خطة البناء / Build Plan Brief

18 نوفمبر 2026. التفاصيل في `build_plan.md`. **[غ.م]** = غير مُتحقَّق منه. المدد تقديرات ±30%.

## 1. القرارات الموصى بها / Recommended Decisions

1. **الترخيص:** نواة مغلقة بمكتبات متساهلة فقط + «Extractor Pack» اختياري GPL-3.0 في APK منفصل عبر IPC موثَّق. شرط: مراجعة محامٍ. البديل: yt-dlp عبر Chaquopy بلا GPL.
2. **نموذج العمل:** مجاني بلا إعلانات + Pro لمرة واحدة بمفاتيح Ed25519 تعمل offline. بيع محلي أولاً (موزّعون، رصيد، صرافون **[غ.م]**)، ثم كيان أجنبي. Paddle و Lemon Squeezy و Stripe لا تخدم اليمن.
3. **Developer verification:** التسجيل الآن. تجميد اسم الحزمة وتوليد المفتاح ونسخه أولاً. مسار Play Console (اليمن مدعوم) ومسار منظمة أجنبية بالتوازي.
4. **المتصفح:** WebView. GeckoView كـ flavour اختياري لاحقاً.
5. **KMP:** Android أولاً بنواة Kotlin/JVM نقية خلف واجهات. KMP رسمياً عند تمويل سطح المكتب.
6. **الإصدار:** minSdk 26، targetSdk 36. يُراجع ببيانات أجهزة العميل **[غ.م]**.

## 2. طبقات المعمارية / Architecture Layers

1. **المداخل:** intents، tile، widget، إشعارات، Remote API، IPC للحزم المرافقة.
2. **العرض:** `app` (Compose، RTL، وضع بسيط/متقدم)؛ المتصفح في عملية `:browser`.
3. **الميزات:** `capture`، `browser`، `media`، `torrent`، `hosters`، `remote`، `sync`، `updater`، `diagnostics`، `entitlements`.
4. **الأتمتة:** `rules`، `pipeline` (في `:media`)، `plugin-host` (JS في `:sandbox`).
5. **النواة:** `engine-core`: آلة حالات، تقسيم ديناميكي، استئناف، طابور، rate limiter.
6. **المحوّلات:** `protocol-*` (OkHttp، Cronet اختياري، FTP/SFTP/SMB/WebDAV)، libtorrent، `storage` (direct، MediaStore، SAF)، `net`.
7. **التنفيذ:** `scheduler`: UIDT job بقيد شبكة إلزامي، FGS (حد 6 ساعات)، exact alarms، boot.
8. **البيانات:** Room/SQLite WAL، journal، DataStore، Keystore.
9. **المنصة:** خدمات Android والمكتبات الأصلية.

جانبياً: `security`. خارجياً: Extractor Pack APK.

## 3. خارطة الطريق / Roadmap

| المرحلة | الهدف | معيار الخروج | منفرد + AI | فريق من 4 |
|---|---|---|---|---|
| Phase 0 | قرارات، spikes، CI، جرد ADM على جهاز | حكم لكل spike؛ قائمة الجاهزية 100% | 6–8 أسابيع | 4–5 |
| Phase 1 MVP | نواة تكافؤ ADM | ≥ 95% من قائمة ADM؛ 10,000 دورة kill/resume مطابقة؛ soak 72 ساعة على 3 مصنِّعين | 18–22 | 10–12 |
| Phase 2 | تكافؤ سوق Android | ≥ 90% من القائمة؛ crash-free ≥ 99.5% | 16–20 | 9–11 |
| Phase 3 | تكافؤ سطح المكتب | ≥ 85% مما يُنقل؛ توافق AriaNg | 20–26 | 12–15 |
| Phase 4 | مصادر شاملة و plugins | إصلاح extractor خلال ≤ 72 ساعة؛ 3 plugins خارجية | 18–24 | 10–14 |
| Phase 5 | ابتكارات مميِّزة | الابتكارات الباقية مشحونة ومقاسة | 12–16 | 7–9 |
| **المجموع** | | | **90–116** | **52–66** |

مسارات مستمرة: الجودة، الأمن، الترجمة، صيانة الـ extractors.

## 4. أهم عشرة مخاطر / Top 10 Risks

1. رفض أو سحب تسجيل developer verification.
2. لا قناة دفع تعمل من اليمن.
3. فقدان مفتاح التوقيع (يمنع تسجيل الحزمة).
4. إنذار قانوني بسبب الاستخراج أو الـ torrent.
5. المحامي يرفض فصل GPL عبر IPC.
6. قتلة الخلفية عند Xiaomi و Huawei و Samsung.
7. تشديد Google لـ UIDT أو all-files access في Android 18.
8. تلف صامت للملف بعد الاستئناف.
9. تضخم النطاق، وخط أساس ADM ناقص (رفضه المجلس A).
10. انكسار الـ extractors أسبوعياً.

## 5. الـ spikes

- S1 أداء الكتابة العشوائية عبر SAF على SD/USB.
- S2 صحة الاستئناف والـ journal بعد `kill -9` وقطع الكهرباء.
- S3 jlibtorrent و libtorrent4j على صفحات 16 KB.
- S4 yt-dlp على Android: Python 3.11+، QuickJS، الحجم، Chaquopy.
- S5 حدود الالتقاط في WebView وإشارات DRM.
- S6 سلوك UIDT عند المصنِّعين، بعد الإقلاع، ومع حصة Android 16.
- S7 FGS في Doze وتسليم `onTimeout`.
- S8 الحالة stopped وقتل السحب.
- S9 النص العربي عند target 36.
- S10 ربط Wi-Fi + خلوي.
- S11 بناء FFmpeg LGPL خاص وتغطية Media3.
- S12 واجهة الـ plugin ورأي المحامي.
- S13 تسجيل المطوّر ودفع 25 USD من اليمن.
- S14 اختبار دفع حي.
- S15 التحديث الذاتي.
- S16 تقسيم OkHttp و SOCKS5.
- S17 محدِّد الذاكرة في Android 17.
- S18 خط أساس ADM/1DM وجرد ADM.
- S19 الحجز المسبق و MediaStore على SD.
- S20 ربط Cronet بالشبكة.

الأولوية: S2، S6، S1، S13، S12.
