# Baseline A — summary (engine, protocols, network, torrent, cloud/remote, queues)

File: `/home/claude/research/baseline_A.csv` — 552 rows, UTF-8, RFC-4180, loads with Python `csv`.
Sources: the eight team reports and Board reviews A, B, C in `/home/claude/research/`. Consolidation only; no web research, no code.

Scope note: only existing features are rows. Team 8's innovations are not rows unless the Board showed that a product already has the feature. Browser, media capture, post-processing, automation, UI, settings, file management and security belong to the other baseline parts; a few boundary rows (HLS/DASH as protocols, intent API, cloud backup, file-exists policy) are kept here with a note so nothing is lost between parts.

## 1. Counts

### By category, tier and status

| Category | T0 | T1 | T2 | T3 | confirmed | likely | unverified | Total |
|---|---|---|---|---|---|---|---|---|
| A1 Download engine | 27 | 86 | 34 | 1 | 133 | 13 | 2 | 148 |
| A2 Protocols and sources | 3 | 26 | 8 | 36 | 57 | 13 | 3 | 73 |
| A3 Network | 7 | 45 | 13 | 5 | 63 | 7 | 0 | 70 |
| A4 Torrent/P2P | 16 | 66 | 37 | 1 | 111 | 8 | 1 | 120 |
| A5 Cloud, hosters, debrid, remote control and sync | 2 | 27 | 41 | 27 | 79 | 13 | 5 | 97 |
| A6 Queues and concurrency | 7 | 18 | 19 | 0 | 36 | 7 | 1 | 44 |
| **Total** | **62** | **268** | **152** | **70** | **479** | **61** | **12** | **552** |

Tier key: T0 = in ADM Android; T1 = in another Android app; T2 = desktop only; T3 = specialised tools, protocol clients, libraries or service APIs only.

### Android feasibility

| high | medium | low | blocked |
|---|---|---|---|
| 385 | 108 | 48 | 11 |

The 11 blocked rows: external aria2c engine and embedded aria2 (GPL-2.0-or-later, closed-source build); rsync (GPL-3.0); switching Wi-Fi on/off (Android 10+); dial-up management and hang-up (no such model on Android); cookies from another browser's profile (sandbox); process memory priority; Tixati channels (proprietary protocol); COM/SDK API; post-queue shutdown/sleep (needs root or Shizuku).

### How "status" was set

- `confirmed`: vendor text, source code/strings, or a Board check. It means the feature exists in at least one named product, not in every product listed.
- `likely`: one third-party source, Wikipedia/Softpedia-only rows (Board B rule), or "names-only" confirmations from a source tree.
- `unverified`: no source was read; kept only so the feature is not lost.
- T0 does not mean every detail of the ADM version is known. Where ADM's own setting is unread (retry, timeout, buffer, proxy, torrent settings contents, Site Manager fields), the note says so.

## 2. Scope per category (Arabic)

### A1 Download engine — محرك التحميل (148)

- التقسيم متعدد الأجزاء (segmentation): حتى 16 جزءاً في ADM و32 في 1DM+/IDM و64 في Persepolis/Motrix، مع إعداد عام ولكل تحميل.
- التقسيم الديناميكي (dynamic segmentation) وإعادة استخدام الاتصالات والحد الأدنى لحجم الجزء و work stealing.
- خوارزميات اختيار القطع (inorder/random/geom) والتحميل المتسلسل للمعاينة.
- الكتابة المباشرة في الملف النهائي دون دمج، مقابل الدمج في النهاية ومجلد مؤقت وخيارات الدمج على الذاكرة الداخلية.
- أوضاع ADM: Smart download و Turbo mode ومسرّع 2G/3G/4G، و"advanced download method" في 1DM.
- حدود الاتصال لكل خادم/host وجداول الاستثناءات وقواعد per-host.
- كشف دعم Range والرجوع لاتصال واحد، وطلبات chunk ثابتة ضد الخنق (throttling).
- الاستكمال (resume): تلقائي بعد انقطاع الشبكة، بعد قتل العملية، بعد انقطاع الكهرباء، ملف التحكم وفترات الحفظ.
- التحقق عند الاستكمال (ETag، تغيّر الحجم، conditional GET) وإعادة التحميل إذا تغيّر الملف.
- البدء التلقائي عند التشغيل وبعد الإقلاع، وحفظ الجلسات (session) ونسخها الاحتياطية.
- إعادة المحاولة (retry): العدد، المهلة، غير محدود، حسب نوع الخطأ، إعادة كل الفاشل.
- المهلات (timeouts): الاتصال، I/O، حد السرعة الأدنى (stall watchdog)، حد زمني للتحميل.
- المخازن المؤقتة و I/O: write buffer و disk cache و mmap و socket buffer.
- حجز المساحة (pre-allocation): empty file و prealloc/trunc/falloc و sparse وفحص المساحة الحرة ولاحقة .part.
- السلامة (integrity): Checksum في ADM، MD5/SHA-1/SHA-256، hash متوقع، فحص وإصلاح القطع، فحص تلقائي.
- المرايا (mirrors/multi-source): عدة روابط، HTTP+BitTorrent معاً، اختيار المرآة وإحصاءات الخوادم، P2SP، مرايا GitHub.
- تحديد السرعة: عام ولكل تحميل ولكل قطعة، أوضاع جاهزة، profiles، جدول زمني، خفض تلقائي.
- الحصص (quotas): "N ميجابايت كل M ساعة"، حد يومي للبيانات، إلغاء الملفات الكبيرة.
- معالجة الأخطاء: شرح الخطأ مع الحل، كشف HTML بدل الملف، إعادة التوجيه، سياسة التكرار، السجلات.
- تحديث الرابط (link refresh): عبر المتصفح، يدوياً، "listen for URL update"، تلقائي، وتغيير الرابط أثناء التحميل.
- الخدمة الخلفية و wake lock والتسليم لـ Android DownloadManager أو لمحرك خارجي.

### A2 Protocols and sources — البروتوكولات والمصادر (73)

- HTTP/HTTPS مع keep-alive و pipelining و HTTP/2 و HTTP/3 (QUIC).
- فك ضغط gzip/deflate/Brotli وترويسات no-cache.
- HLS و MPEG-DASH و M3U كمصادر (التفاصيل في baseline الوسائط).
- FTP: passive/active، binary/ASCII، إعادة استخدام الاتصال، الدخول المجهول، FTPS explicit/implicit، تصفح الخادم.
- SFTP و SCP مع تثبيت host key وطرق المصادقة.
- WebDAV و SMB/CIFS و NFS و rsync وبروتوكولات libcurl الإضافية.
- بروتوكولات قديمة: MMS و RTSP و RTMP.
- Metalink v3/v4: المتابعة التلقائية، فلاتر اللغة/النظام/الموقع، تفضيل البروتوكول، Metalink/HTTP، التوقيعات.
- ed2k و Kad وبحث خوادم ed2k وروابط thunder://.
- Gnutella و Soulseek و Direct Connect وميزاته المتقدمة.
- Usenet: NNTP و NZB و yEnc و PAR2 وأتمتة NZB.
- IPFS: عبر gateway، الاسترجاع الموثَّق (trustless)، node محلي، IPNS.
- Tor/.onion و I2P/eepsite و Gemini و Gopher.
- مصادر محلية ومتصفحية: data: و blob: و file:/content:.
- مخازن الكائنات: S3 و Azure Blob و GCS و rclone كواجهة شاملة.
- مصادر المطورين: Git و Git LFS و OCI registries وسجلات الحزم.
- RSS/podcast enclosures ومرفقات البريد و DLNA.
- المحركات المضمّنة: aria2 (محظور ترخيصياً للتطبيق المغلق) و libcurl.

### A3 Network — الشبكة (70)

- Wi-Fi فقط مع بدء/إيقاف تلقائي، وانتظار Wi-Fi فوق حجم معين.
- ملفات تعريف لكل نوع اتصال (ADM) وشبكة مسموحة لكل تحميل (Loader Droid).
- قواعد metered/unmetered العامة ولكل تحميل، وسؤال البيانات (once/always/never).
- التحكم في التجوال (roaming) وتنبيه الملفات الكبيرة على البيانات.
- تشغيل/إطفاء Wi-Fi من التطبيق (محظور منذ Android 10) و Wi-Fi lock.
- تعدد الشبكات: Wi-Fi + cellular + Ethernet لملف واحد، الربط بواجهة، التوزيع على عدة واجهات.
- Proxy: HTTP/HTTPS مع مصادقة، SOCKS4/4a/5، لكل بروتوكول، PAC، proxy النظام، قائمة التجاوز.
- Proxy متقدم: طريقة GET/CONNECT، لكل تحميل، نطاقات مستقلة، مدير متعدد proxies، proxy المتصفح المصدر.
- Proxy خاص: ضغط سحابي (UC)، geo-verification proxy، ترويسة X-Forwarded-For.
- Dial-up/VPN وقطع الاتصال (غير قابلة للتطبيق على Android).
- DNS: خوادم مخصصة، DoH، DoT، async DNS، IPv6/Happy Eyeballs، إجبار IPv4.
- TLS: TLS 1.3 وأدنى إصدار، CA bundle، تجاهل أخطاء الشهادة، mTLS، pinning.
- محاكاة بصمة TLS للمتصفح (anti-bot) و TLS خاص للأجهزة القديمة.
- User-Agent: مخصص، mobile/desktop، لكل تحميل، presets.
- الترويسات: headers مخصصة، Referer، Authorization بعد challenge.
- Cookies: جلسة المتصفح المدمج، من الإضافة، ملفات Netscape/SQLite، استيراد من متصفح خارجي، JSON، WebView لكل موقع.
- المصادقة: Site Manager، قائمة site logins، بيانات لكل تحميل، Basic/Digest/NTLM/Negotiate/Kerberos.
- netrc وبيانات عامة في الرابط، مدير كلمات مرور مشفّر، كشف 401/403، 2FA.

### A4 Torrent/P2P — التورنت (120)

- عميل مدمج: ملفات .torrent وروابط magnet و info-hash والمتابعة التلقائية وخيارات metadata.
- BitTorrent v2/hybrid و private torrents و SSL torrents و web seeds و WebTorrent و I2P.
- اكتشاف الـ peers: DHT (وإعداداته) و PEX و LSD و Vuze DHT و hole punching.
- الـ trackers: التعديل، القوائم الافتراضية، الجلب من رابط/اشتراك، announce يدوي، فحص الصحة، المهل، tracker مدمج.
- النقل: uTP، التشفير (MSE/PE)، UPnP/NAT-PMP/PCP، منفذ الاستماع، IPv6.
- الخصوصية: proxy للـ peers، ربط الواجهة (VPN binding)، كشف VPN، anonymous mode، IP filter، حظر peers.
- حدود الاتصالات والـ slots و QoS/DSCP و peer-ID spoofing.
- اختيار الملفات والمجلدات مع بحث وفرز، وأولويات الملفات وتغييرها أثناء التحميل.
- التحميل المتسلسل، أولوية أول/آخر قطعة، البث أثناء التحميل.
- Force check وخيارات التحقق و fast resume وحجز المساحة.
- التخزين: مجلد خاص بالتورنت (ADM)، النقل عند الاكتمال، SAF/SD card، الفئات والوسوم، المجلدات المراقَبة.
- الطابور: حدود النشط، force start، فصل الـ seeding عن حد التحميل، إيقاف الجلسة كلها.
- السرعة: حدود عامة، سرعة الرفع (ADM)، حدود بديلة مجدولة، حدود دقيقة، سقوف الحجم.
- الـ seeding: الكل أو تورنت واحد (ADM)، نسبة المشاركة، المدة والإجراء، super-seeding، إنشاء تورنت.
- إعدادات ADM: قسم Settings > Torrent، الخيارات السريعة، نافذة الخصائص، Site Manager للتورنت، فلاتر Torrents/Seeding.
- المعلومات: إحصاءات peers/seeders وخريطة القطع، تشخيص swarm عميق، GeoIP.
- البحث و RSS: تحميل تلقائي من RSS، بحث داخل التطبيق، نشر feeds.
- إضافات BiglyBT/Tixati: swarm merging، دردشة وتقييمات، قنوات، تحويل وسائط، plugins.

### A5 Cloud, hosters, debrid, remote control and sync — السحابة والتحكم عن بُعد (97)

- التخزين السحابي: Google Drive (ملفات ومجلدات وتصدير)، OneDrive/SharePoint، Dropbox، MEGA، MediaFire، pCloud.
- Telegram كمصدر ملفات، وتوسيع روابط المجلدات السحابية، وأنماط OAuth.
- خدمات المورّد السحابية (Xunlei): offline download والقناة السريعة والعضويات والسحابة الشخصية.
- Debrid: Real-Debrid (unrestrict و cloud torrents)، AllDebrid، Premiumize، TorBox.
- ميزات debrid المشتركة: device-code/PIN، cache check، روابط البث، كشف الـ hosts المدعومة، الرفع لسحابات أخرى.
- الـ hosters: منظومة plugins (JDownloader/pyLoad)، إضافات المصادر (Gopeed/Motrix)، التعامل مع free hosters.
- حسابات premium وقواعد استخدامها، وإعدادات كل plugin، ووضع premium فقط.
- حاويات الروابط DLC/CCF/RSDF و Click'n'Load.
- Reconnect لتغيير IP: تلقائي، المهل، فحص IP، الطرق والمعالج.
- Captcha: OCR، نوافذ الحل، المتصفح، خدمات مدفوعة، الحل عن بُعد، قواعد التخطي.
- التحكم بأدوات أخرى: aria2 (profiles، طرق الاتصال، التبديل حسب SSID، إشعارات، DirectDownload).
- remotes أخرى: qBittorrent WebAPI، Transmission RPC، Synology، MyJDownloader، Deluge، NZBGet/SABnzbd.
- خادم RPC داخل التطبيق: JSON-RPC/WebSocket، token و TLS، CORS، 36 طريقة و6 إشعارات، توافق aria2.
- REST API و MCP endpoint وواجهة ويب ذاتية الاستضافة و daemon/thin client و AriaNg.
- سطر الأوامر (CLI): مفاتيح IDM، وضع headless، ملفات الإعداد، COM/SDK.
- intents: إضافة تحميل (ADM و1DM)، التحكم بالخدمة، دور external downloader.
- بين الأجهزة: تصدير/استيراد تحميل غير مكتمل، نسخ احتياطي سحابي، ملف جلسة، relay سحابي.
- النقل المحلي: LocalSend و Nearby Connections و Wi-Fi Direct/hotspot.

### A6 Queues and concurrency — الطوابير والتزامن (44)

- الحد الأقصى للتحميلات المتزامنة (ADM 5، 1DM+ 30) والطابور الضمني.
- Start مقابل Add (إضافة للطابور) و Start all / Stop all / Pause all.
- حدود لكل host وحد خاص ببيانات الهاتف وحدود مستقلة للمهام والـ peers.
- زيادة التزامن تلقائياً عند السرعة المنخفضة وضبطه حسب عرض النطاق.
- Force download وتحميل واحد في كل مرة ومهلة عشوائية بين التحميلات.
- طوابير متعددة مسماة (IDM، AB DM، Ninja، DLMan) وطوابير حسب الفئة.
- الطابور الرئيسي وطابور المزامنة (synchronization queue) والتشغيل الدوري.
- اختيار الطابور عند الإضافة، عمود الطابور، النقل بين الطوابير، التحميل خارج الطابور.
- packages/groups كوحدات طابور.
- إعدادات كل طابور: عدد الملفات المتزامنة، حد السرعة، جدول البدء والإيقاف، حد المحاولات.
- إجراءات بعد انتهاء الطابور (shutdown/sleep محظورة على Android دون root).
- الإيقاف عند الفراغ، auto-advance، البدء عند التشغيل، أزرار Start/Stop Queue، التفريغ.
- الترتيب: إعادة ترتيب يدوية، top/bottom، الموضع عند الإضافة، "Apply sorting" في ADM.
- الأولويات لكل تحميل، stop mark، الاستثناء من الطابور، خيارات البدء، حد النتائج المحفوظة.

## 3. The 15 hardest features to build on Android, and why

| # | Feature (row area) | Why it is hard |
|---|---|---|
| 1 | Long-running background downloads and 24/7 seeding (A1 background service, A4 seeding) | `dataSync` foreground services are capped at 6 h per 24 h for target API 35+; user-initiated data transfer jobs must be scheduled while the app is visible and need a network constraint; no sanctioned path for indefinite seeding; Android 16 quota interaction with UIDT is undocumented. |
| 2 | Autostart and resume after boot (A1) | A `BOOT_COMPLETED` receiver cannot start a `dataSync` service at target 35+; after a force stop the boot broadcast and alarms are lost. Only a persisted job or a one-tap notification remains. |
| 3 | Multi-network download, Wi-Fi + cellular + Ethernet (A3) | Each socket and its DNS lookup must be bound to a `Network`; one UIDT job has one network constraint; carrier billing risk. Only Turbo DM does it. |
| 4 | Everything that depends on aria2 (A2 embedded engine, A1 external downloader, Metalink/mixed HTTP+BT shortcut) | aria2 is GPL-2.0-or-later: not linkable in a closed APK, separate-process use needs counsel, and Android 10+ only executes binaries packaged as native libraries. The features must be rebuilt natively. |
| 5 | Mixed HTTP/FTP + BitTorrent for one file, and swarm merging (A1, A4) | Not provided by libtorrent wrappers; needs custom piece mapping between an HTTP range engine and the torrent engine. |
| 6 | HTTP/3 (QUIC) with segmentation (A2) | OkHttp has no HTTP/3; Cronet adds about 5 MB per ABI, limits per-socket control and loses OkHttp features through the bridge. HTTP/2 and HTTP/3 multiplexing also changes how segmentation should work. |
| 7 | Browser TLS-fingerprint imitation (A3) | Needs a custom native TLS/HTTP stack (curl-impersonate style), 16 KB page-size builds for every ABI, and constant upkeep as browsers change. |
| 8 | Hoster plugin ecosystem with premium accounts (A5) | JDownloader ships 1,104 hoster and 680 decrypter plugins updated continuously; the code is GPL/AGPL (reference only); runtime-updated code hits the read-only DEX/native rule and the unresolved "no code outside the APK" question. |
| 9 | Captcha solving and IP reconnect (A5) | Interactive captchas need a visible WebView or paid services; router reconnect scripts cannot be run reliably from a phone, and apps cannot toggle mobile data or airplane mode. |
| 10 | Automatic link refresh without user action (A1) | A hidden WebView must run inside a valid process lifecycle and breaks on logins, captchas and one-time links. Only EagleGet (desktop, secondary source) claims it. |
| 11 | In-app torrent search and RSS auto-download (A4) | qBittorrent's search uses Python plugins (no Python on Android); content search has the highest legal exposure; periodic feed polling is quota-bound. |
| 12 | Usenet with PAR2 repair, and ed2k/Kad (A2) | par2cmdline is GPL and CPU-heavy; no verified Java yEnc library; jed2k has partial Kad and an ambiguous licence text; Gopeed's ed2k engine is GPL-3.0. |
| 13 | Served RPC/REST/web UI and remote-notification service (A5) | A listening server is a long-running task (6 h cap), needs local-network permission at target 37, and must be secured against CSRF and LAN attackers. |
| 14 | Cloud accounts: Google Drive, OneDrive, Dropbox, MEGA, Telegram (A5) | Each needs provider app registration and OAuth; Google broad scopes need verification; MEGA needs client-side crypto or a large SDK; TDLib is a large native library with API-terms obligations; registrations are exposed to account risk for a Yemen-based developer. |
| 15 | Torrent storage on SD card/SAF, VPN binding and LSD/UPnP (A4) | libtorrent wants POSIX paths, so SAF needs a custom storage backend or all-files access; binding to a VPN interface is untested on Android; LSD/UPnP need multicast and the local-network permission. |

Also hard but outside engineering: P2SP, offline cloud download and compression proxies need vendor servers; debrid integrations carry legal and continuity risk.

## 4. Contradictions found and how they were resolved

| # | Contradiction | Resolution in the CSV |
|---|---|---|
| 1 | ADM FTP: Team 1 rev. 1 listed it; Board A ordered it dropped (tertiary source). | No ADM in the FTP row; FTP is T1 through Navi, Gopeed, Aria2App, Ghost Downloader 3. Note records the drop. |
| 2 | ADM per-file scheduling: vendor 6.3.5 changelog adds it, GuidingTech and Team 4 say whole-app only. | Out of this part's scope (automation); not used to set any tier here. Still open. |
| 3 | ADM retry, timeout, buffer, proxy, torrent settings: Board A recalls them, no source shows them. | Board recollection not merged. Those rows are tiered by other apps (T1), with "ADM unverified" in notes. ADM torrent rows are T0 only where sourced (seeding scope, upload speed, force check, announce, file selection, torrent folder). |
| 4 | IDM queues "unlimited" vs "no limit stated" (Board A). | Row says "no limit stated"; note marks unlimited as likely only. |
| 5 | IDM limiter "off by default"; IDM "always turn on"; IDM COM API. | First is noted as likely; the other two are `unverified` rows. IDM Download Logic Optimizer dropped (Board A). |
| 6 | 1DM free concurrency: Team 1 "10 or more", Team 2 unverified, Board A "likely 10". | Row gives free 10 (likely), Lite 10, 1DM+ 30. |
| 7 | 1DM torrent depth: Team 4 complaint says no trackers/peers control; Team 2 confirms tracker editing, PeX, IP filter. | Team 2 used. 1DM seeding, DHT, encryption, sequential stay unverified and are not credited to 1DM. |
| 8 | Dual-network download: Team 8 "not found"; Team 4 Turbo DM. | T1, Turbo DM, confirmed (Board C X1). |
| 9 | MCP on Android: Team 8 "not found"; Team 4 Gopeed Android. | T1, Gopeed (Board C X2). |
| 10 | Data limit: Team 8 "no app has a cap"; Team 2 1DM daily/data-usage limit. | T1, 1DM (Board C X3). |
| 11 | ed2k on Android: Team 5 says only jed2k; Team 3/4 document Gopeed and Ghost Downloader 3. | ed2k row is T1 with those engines; licence caveats in notes. |
| 12 | aria2 licence: GPL-2.0 vs GPL-2.0-or-later with OpenSSL exception. | Board B value used; aria2-dependent rows are `blocked` for a closed build. |
| 13 | aria2 SOCKS: generic "proxy" claims vs aria2's top open issue. | SOCKS rows exclude aria2; note states it. |
| 14 | BEP 17 web seeds "removed in libtorrent 2.1" (Team 5) vs upstream docs (Board B). | Web-seed row covers BEP 19/17 with the claim marked disputed. |
| 15 | jlibtorrent minimum SDK 24 (Team 5, Board C) vs API 26 (Board B, from README). | Board B's API 26 used in the torrent-client note. Still inconsistent between Boards. |
| 16 | Team 5 rows 169–172, 185, 192 rejected by Board B, yet the features are in scope. | Team 5's content removed. Dropbox, MEGA account/quota and MediaFire kept as `unverified` placeholders; MEGA links kept as confirmed on Team 2's 1DM evidence; seedbox pull covered by Aria2App DirectDownload; AirDC++ remote row dropped. |
| 17 | FDM "pause slow downloads so others go first": Team 4 confirmed, Board A not reproducible. | `unverified`. |
| 18 | RSS and torrent search "Folx only" (Team 3) vs many clients (Team 5). | Rows list all clients; T1. |
| 19 | Motrix "64 threads" vs aria2's 16-per-server ceiling. | Both numbers kept in the segmentation row; mechanism unexplained. |
| 20 | Rows confirmed only from Softpedia/Wikipedia (EagleGet, DAP desktop, FlashGet, Xunlei, Internet Download Accelerator). | Downgraded to `likely` where no other product supports the row (6 rows), per Board B. |
| 21 | Ghost Downloader 3 minimum Android 11 (Team 4) vs 9.0 (Board A). | Not a feature row; Board A value applies. |
| 22 | TorBox: Team 5 unverified vs Board B verified from OpenAPI. | Confirmed, with the four Board B additions merged. |

## 5. Known gaps in this baseline

- ADM's real settings (Downloading, Torrent, Site Manager, connection profiles, Editor fields) were never read from the app. T0 is therefore a lower bound on ADM parity; an APK string dump is still needed.
- FDM 6 settings, Xunlei, Synology Download Station and Internet Download Accelerator rest on thin sources.
- About 42 Team 5 rows keep partial UNVERIFIED tags; they appear here as `likely` or `unverified`.
- Rows merge several apps; a numeric limit in a row belongs to the app named next to it, not to all apps in `found_in`.
