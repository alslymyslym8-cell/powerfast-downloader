// X25: records a web call (WebRTC) that runs in this page. Loaded only when the user switched the call recorder on,
// and it records only after the user pressed record. It sends nothing anywhere except to the app, and it stops
// when the page uses protected media (EME).
(function () {
  try { if (window.__pfRecorder) return; Object.defineProperty(window, '__pfRecorder', { value: true }); } catch (e) { return; }
  var bridge = window.pfBridge, Native = window.RTCPeerConnection;
  if (!bridge || !bridge.postMessage || !Native || !window.MediaRecorder) return;
  var TOKEN = '__PF_TOKEN__', send = bridge.postMessage;
  var tracks = [], run = null, locked = false, told = -1;
  function post(kind, n, data) { try { send.call(bridge, 'pfrec:' + TOKEN + ':' + kind + ':' + n + ':' + (data || '')); } catch (e) {} }
  function alive() { tracks = tracks.filter(function (t) { return t.readyState === 'live'; }); return tracks; }
  function tell() { var n = locked ? 0 : alive().length; if (n !== told) { told = n; post('tracks', n); } if (run && (!n || locked)) stop(); }
  function add(t) {
    if (!t || tracks.indexOf(t) >= 0) return;
    tracks.push(t);
    t.addEventListener('ended', function () { setTimeout(tell, 0); });
    if (run) run.add(t);
    tell();
  }
  function watch(pc) { pc.addEventListener('track', function (e) { add(e.track); }); return pc; }
  window.RTCPeerConnection = new Proxy(Native, { construct: function (T, a, N) { return watch(Reflect.construct(T, a, N)); } });
  if (window.webkitRTCPeerConnection) window.webkitRTCPeerConnection = window.RTCPeerConnection;
  document.addEventListener('encrypted', function () { locked = true; tell(); }, true);
  setInterval(tell, 2000);

  // All pictures go side by side into one video and all voices into one sound, because people come and go in a call.
  function start() {
    if (run || locked || !alive().length) return;
    var W = 1280, H = 720, canvas = document.createElement('canvas'), g = canvas.getContext('2d');
    canvas.width = W; canvas.height = H;
    var audio = new (window.AudioContext || window.webkitAudioContext)(), mix = audio.createMediaStreamDestination();
    var views = [], holders = [], rec = null, timer = 0, queue = Promise.resolve(), n = 0;
    audio.resume();
    run = {
      add: function (t) {
        var s = new MediaStream([t]);
        // A muted player keeps the track flowing; without it Chrome gives silence and black pictures.
        var v = document.createElement(t.kind === 'video' ? 'video' : 'audio');
        v.muted = true; v.playsInline = true; v.srcObject = s;
        var p = v.play(); if (p) p.catch(function () {});
        holders.push(v);
        if (t.kind === 'video') views.push({ track: t, video: v }); else audio.createMediaStreamSource(s).connect(mix);
      },
      end: function () { clearInterval(timer); if (rec && rec.state !== 'inactive') rec.stop(); }
    };
    alive().forEach(run.add);
    function draw() {
      var on = views.filter(function (v) { return v.track.readyState === 'live' && v.video.videoWidth > 0; });
      g.fillStyle = '#000'; g.fillRect(0, 0, W, H);
      var c = Math.ceil(Math.sqrt(on.length)) || 1, r = Math.ceil(on.length / c) || 1, w = W / c, h = H / r;
      on.forEach(function (v, i) {
        var k = Math.min(w / v.video.videoWidth, h / v.video.videoHeight), a = v.video.videoWidth * k, b = v.video.videoHeight * k;
        g.drawImage(v.video, (i % c) * w + (w - a) / 2, Math.floor(i / c) * h + (h - b) / 2, a, b);
      });
    }
    draw();
    timer = setInterval(draw, 40);
    var all = new MediaStream(canvas.captureStream(25).getVideoTracks().concat(mix.stream.getAudioTracks()));
    var type = ['video/webm;codecs=vp8,opus', 'video/webm'].filter(function (t) { return MediaRecorder.isTypeSupported(t); })[0];
    rec = new MediaRecorder(all, { mimeType: type, videoBitsPerSecond: 2500000, audioBitsPerSecond: 96000 });
    rec.ondataavailable = function (e) {
      if (!e.data.size) return;
      queue = queue.then(function () { return e.data.arrayBuffer(); }).then(function (b) {
        var u = new Uint8Array(b);
        for (var i = 0; i < u.length; i += 98304) { var s = ''; for (var j = i; j < Math.min(i + 98304, u.length); j += 8192) s += String.fromCharCode.apply(null, u.subarray(j, Math.min(j + 8192, i + 98304, u.length))); post('data', n++, btoa(s)); }
      });
    };
    rec.onstop = function () {
      queue.then(function () {
        post('end', n);
        holders.forEach(function (v) { v.srcObject = null; });
        try { audio.close(); } catch (e) {}
      });
      run = null;
    };
    rec.onerror = function () { post('error', 0); stop(); };
    rec.start(1000);
    post('started', audio.state === 'running' ? 1 : 0);
  }
  function stop() { if (run) run.end(); }
  function order(m) { try { if (m === 'pfrec:start') start(); else if (m === 'pfrec:stop') stop(); } catch (e) { run = null; post('error', 1); } }
  if (bridge.addEventListener) bridge.addEventListener('message', function (e) { order(e.data); });
  // Old WebViews have no answer channel; the app then calls the page's top frame only.
  else document.addEventListener('pfrec', function (e) { order(e.detail); });
})();
