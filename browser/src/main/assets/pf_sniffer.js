// PowerFast browser sniffer (ADR-008): observes media on the page and reports it. It never blocks,
// changes or delays the page, only reads resource URLs and associated public metadata, and never touches keys.
// EME use (requestMediaKeySystemAccess / setMediaKeys / "encrypted") is reported so the app can mark
// the page's media as DRM-protected and refuse to download it (NFR-LEG-01).
(function () {
  try { if (window.__pfSniffer) return; window.__pfSniffer = true; } catch (e) { return; }
  var bridge = window.pfBridge;
  if (!bridge || !bridge.postMessage) return;
  // Per-tab token (replaced by the app before injection): the app drops every message without it, so other
  // scripts of the page or of ad frames cannot fake reports. Own references, so page scripts cannot wrap them.
  var TOKEN = '__PF_TOKEN__';
  var send = bridge.postMessage, stringify = JSON.stringify;
  var sent = {};
  function post(type, url, extra) {
    try {
      var key = type + '|' + (url || '') + '|' + (extra && extra.mime || '');
      var signature = (type === 'doc' || type === 'viewer') && extra ? stringify(extra) : 1;
      if (sent[key] === signature && type !== 'meta') return;
      sent[key] = signature;
      var m = { t: type, u: url || '' };
      if (extra) for (var k in extra) if (k !== 'k') m[k] = extra[k];
      m.k = TOKEN;
      send.call(bridge, stringify(m));
    } catch (e) {}
  }
  function abs(u) { try { return new URL(String(u), location.href).href; } catch (e) { return null; } }
  var MEDIA = /\.(m3u8|mpd|mp4|m4v|webm|mkv|mov|mp3|m4a|aac|ogg|oga|opus|flac|wav)(\?|#|$)/i;
  function maybe(u) { if (!u) return; var a = abs(u); if (a && /^https?:/i.test(a) && MEDIA.test(a)) post('net', a, null); }

  // EME (DRM) detection only: the original function is always called unchanged.
  try {
    if (navigator.requestMediaKeySystemAccess) {
      var rmksa = navigator.requestMediaKeySystemAccess;
      navigator.requestMediaKeySystemAccess = function (ks, cfg) { post('eme', '', { ks: String(ks) }); return rmksa.apply(navigator, arguments); };
    }
  } catch (e) {}
  try {
    var smk = HTMLMediaElement.prototype.setMediaKeys;
    if (smk) HTMLMediaElement.prototype.setMediaKeys = function (k) { if (k) post('eme', '', { ks: 'setMediaKeys' }); return smk.apply(this, arguments); };
  } catch (e) {}
  try { document.addEventListener('encrypted', function () { post('eme', '', { ks: 'encrypted' }); }, true); } catch (e) {}

  // MSE: a MediaSource attached to an element means the real media comes from requests we observe natively.
  try {
    var coURL = URL.createObjectURL;
    URL.createObjectURL = function (o) {
      try { if (window.MediaSource && o instanceof MediaSource) post('mse', '', null); } catch (e) {}
      return coURL.apply(URL, arguments);
    };
  } catch (e) {}

  // SourceBuffer MIME types carry the codecs an MSE player uses.
  try {
    if (window.MediaSource && MediaSource.prototype.addSourceBuffer) {
      var asb = MediaSource.prototype.addSourceBuffer;
      MediaSource.prototype.addSourceBuffer = function (mime) { post('sb', '', { mime: String(mime).slice(0, 200) }); return asb.apply(this, arguments); };
    }
  } catch (e) {}

  // Manifests served from URLs without an extension (".../playlist?id=1", signed API URLs) are only
  // recognisable by their response Content-Type; segments are never reported this way (MSE players fetch
  // hundreds of them). Observation only: the page receives the very same Response / XHR object.
  var MANIFEST_MIME = /(mpegurl|dash\+xml)/i;
  function maybeType(u, ct) {
    try {
      if (!u || !ct) return;
      var mime = String(ct).trim().slice(0, 100);
      var type = DOCUMENT_MIME.test(mime) ? 'doc' : MANIFEST_MIME.test(mime) ? 'net' : null;
      if (!type) return;
      var parsed = new URL(u, location.href);
      if (!/^https?:$/.test(parsed.protocol) || parsed.username || parsed.password) return;
      post(type, parsed.href, { mime: mime });
    } catch (e) {}
  }

  // fetch / XHR URLs that look like manifests or media files (service-worker requests may not reach WebView).
  try {
    var of = window.fetch;
    if (of) window.fetch = function (i) {
      var u = null;
      try { u = typeof i === 'string' ? i : (i && i.url); if (u && typeof u !== 'string') u = String(u); maybe(u); } catch (e) {}
      var p = of.apply(this, arguments);
      try {
        if (u && p && p.then) p.then(function (r) { try { maybeType(r.url || u, r.headers && r.headers.get('content-type')); } catch (e) {} }, function () {});
      } catch (e) {}
      return p;
    };
  } catch (e) {}
  try {
    var oo = XMLHttpRequest.prototype.open;
    XMLHttpRequest.prototype.open = function (m, u) {
      try {
        maybe(u);
        var x = this, uu = u;
        x.addEventListener('load', function () { try { maybeType(x.responseURL || uu, x.getResponseHeader('content-type')); } catch (e) {} });
      } catch (e) {}
      return oo.apply(this, arguments);
    };
  } catch (e) {}

  var DOCUMENT = /\.(pdf|epub|docx?|xlsx?|pptx?|odt|ods|odp|rtf)$/i;
  var DOCUMENT_MIME = /^(?:application\/(?:pdf|epub\+zip|msword|rtf|vnd\.ms-(?:excel|powerpoint)|vnd\.openxmlformats-officedocument\.[\w.]+|vnd\.oasis\.opendocument\.[\w.]+)|text\/rtf)(?:\s*;|$)/i;
  function metadata(name) {
    var node = document.querySelector('meta[name="' + name + '" i]');
    return node ? (node.getAttribute('content') || '').trim().slice(0, 160) : '';
  }
  function scanDocuments() {
    try {
      // Explicit citation links associate metadata with one article, never with unrelated links.
      var els = document.querySelectorAll('meta[name="citation_pdf_url" i][content],link[rel~="alternate"][href],a[href],iframe[src],embed[src],object[data]');
      for (var i = 0, count = 0; i < els.length && count < 80; i++) {
        var el = els[i];
        var citation = el.tagName === 'META';
        var value = citation ? el.getAttribute('content') : el.getAttribute('href') || el.getAttribute('data') || el.getAttribute('src');
        if (!value || !value.trim()) continue;
        var parsed;
        try { parsed = new URL(value, document.baseURI || location.href); } catch (e) { continue; }
        if (!/^https?:$/.test(parsed.protocol) || parsed.username || parsed.password) continue;
        var mime = citation ? 'application/pdf' : (el.getAttribute('type') || '').trim().slice(0, 100);
        if (!DOCUMENT.test(parsed.pathname) && !DOCUMENT_MIME.test(mime)) continue;
        var extra = { mime: mime, title: (el.getAttribute('download') || el.getAttribute('title') || '').trim().slice(0, 160) };
        if (citation) {
          extra.title = metadata('citation_title') || metadata('dc.title');
          extra.author = metadata('citation_author') || metadata('dc.creator');
          var first = Number(metadata('citation_firstpage')), last = Number(metadata('citation_lastpage'));
          if (Number.isSafeInteger(first) && Number.isSafeInteger(last) && first > 0 && last >= first) {
            extra.pages = last - first + 1;
          }
        }
        post('doc', parsed.href, extra);
        count++;
      }
    } catch (e) {}
  }

  // Inspect only page structure. Never read text, pixels, or font data, or request hidden pages.
  var lastViewer = null, previousPages = [], virtualPages = false;
  function scanViewer() {
    try {
      var root = document.querySelector('.pdfViewer,.react-pdf__Document,[data-document-viewer],[role="document"],.document-viewer');
      var pages = (root || document).querySelectorAll('[data-page-number],[data-page-index],.react-pdf__Page,.pdf-page,.document-page');
      if (!pages.length || (!root && !pages[0].querySelector('canvas,svg,.textLayer,img,[data-text-layer]'))) {
        if (lastViewer) post('viewer', '', { pages: 0 });
        lastViewer = null;
        return;
      }
      var viewer = root || pages[0].parentNode;
      if (viewer !== lastViewer) {
        previousPages = [];
        virtualPages = false;
        lastViewer = viewer;
      }
      var numbers = [], flags = [];
      function mark(flag) {
        if (flags.indexOf(flag) === -1) flags.push(flag);
      }
      for (var i = 0; i < Math.min(pages.length, 512); i++) {
        var page = pages[i];
        var number = Number(page.getAttribute('data-page-number'));
        var index = page.getAttribute('data-page-index');
        if (!number && index !== null && index !== '') number = Number(index) + 1;
        if (Number.isInteger(number) && number > 0 && number <= 100000) numbers.push(number);
        if (i >= 12) continue;
        if (page.querySelector('canvas')) mark('canvas');
        if (page.querySelector('svg')) mark('svg');
        if (page.querySelector('.textLayer,[data-text-layer],.react-pdf__Page__textContent')) mark('text');
        if (page.querySelector('p,article,section')) mark('html');
        if (page.querySelector('img,picture')) mark('images');
        if (page.querySelector('[data-tile],.tile,.leaflet-tile')) mark('tiles');
      }
      if (numbers.length && previousPages.some(function (n) { return numbers.indexOf(n) === -1; })) virtualPages = true;
      previousPages = numbers;
      if (virtualPages) mark('virtual');
      if (root && root.matches('.pdfViewer,.react-pdf__Document')) mark('pdf');
      if (viewer.matches('[data-preview="true"],.preview') || viewer.querySelector('[data-preview="true"],.preview-overlay')) mark('preview');
      if (document.fonts && document.fonts.size > 0) mark('fonts');
      post('viewer', '', {
        pages: pages.length,
        first: numbers.length ? Math.min.apply(null, numbers) : 0,
        last: numbers.length ? Math.max.apply(null, numbers) : 0,
        flags: flags.join(',')
      });
    } catch (e) {}
  }

  function scan() {
    scanViewer();
    scanDocuments();
    try {
      var els = document.querySelectorAll('video,audio,video source,audio source');
      for (var i = 0; i < els.length; i++) {
        var el = els[i];
        var src = el.currentSrc || el.src || el.getAttribute('src');
        if (src && /^(blob|mediasource):/i.test(src)) { post('blob', '', null); continue; }
        if (!src || /^data:/i.test(src)) continue;
        var a = abs(src);
        // tag: the element says what the resource is even when its URL has no extension (".../stream?id=1").
        var media = el.tagName === 'SOURCE' ? el.parentElement : el;
        var tag = media && media.tagName ? media.tagName.toLowerCase() : '';
        if (a && /^https?:/i.test(a)) post('el', a, { mime: el.type || el.getAttribute('type') || '', tag: tag });
      }
    } catch (e) {}
  }
  try {
    document.addEventListener('loadedmetadata', function (ev) {
      var el = ev.target;
      if (!el || (el.tagName !== 'VIDEO' && el.tagName !== 'AUDIO')) return;
      scan();
      var src = el.currentSrc;
      if (src && /^https?:/i.test(src)) post('meta', abs(src), { w: el.videoWidth || 0, h: el.videoHeight || 0, d: isFinite(el.duration) ? el.duration : 0, tag: el.tagName.toLowerCase() });
    }, true);
    document.addEventListener('loadstart', scan, true);
    document.addEventListener('play', scan, true);
    document.addEventListener('DOMContentLoaded', scan);
    setTimeout(scan, 1500);
    var timer = 0;
    // A continuously updating page should still get a scan every 600 ms.
    new MutationObserver(function () {
      if (timer) return;
      timer = setTimeout(function () {
        timer = 0;
        scan();
      }, 600);
    })
      .observe(document.documentElement || document, { childList: true, subtree: true, attributes: true, attributeFilter: ['src', 'href', 'data', 'type', 'content', 'download', 'title', 'name', 'rel', 'data-page-number', 'data-page-index', 'data-preview'] });
  } catch (e) {}
})();
