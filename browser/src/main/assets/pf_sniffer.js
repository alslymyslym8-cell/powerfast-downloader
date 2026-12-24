// PowerFast browser sniffer (ADR-008): observes media on the page and reports it. It never blocks,
// changes or delays the page, never reads page content beyond media and document URLs, and never touches keys.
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
      if (sent[key] && type !== 'meta') return;
      sent[key] = 1;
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
      if (!u || !ct || !MANIFEST_MIME.test(ct)) return;
      var a = abs(u);
      if (a && /^https?:/i.test(a)) post('net', a, { mime: String(ct).slice(0, 100) });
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
  function scanDocuments() {
    try {
      var els = document.querySelectorAll('a[href],iframe[src],embed[src],object[data]');
      for (var i = 0, count = 0; i < els.length && count < 80; i++) {
        var el = els[i];
        var value = el.getAttribute('href') || el.getAttribute('data') || el.getAttribute('src');
        if (!value) continue;
        var url = abs(value);
        if (!url) continue;
        var parsed = new URL(url);
        if (!/^https?:$/.test(parsed.protocol) || parsed.username || parsed.password) continue;
        var mime = (el.getAttribute('type') || '').slice(0, 100);
        if (!DOCUMENT.test(parsed.pathname) && !/^application\/pdf(?:\s*;|$)/i.test(mime)) continue;
        post('doc', url, { mime: mime });
        count++;
      }
    } catch (e) {}
  }

  function scan() {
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
    new MutationObserver(function () { clearTimeout(timer); timer = setTimeout(scan, 600); })
      .observe(document.documentElement || document, { childList: true, subtree: true, attributes: true, attributeFilter: ['src', 'href', 'data', 'type'] });
  } catch (e) {}
})();
