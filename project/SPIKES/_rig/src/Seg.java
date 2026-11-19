// THROWAWAY SPIKE CODE (D-076). Not product code.
// Segmented downloader on the JDK HttpClient (OkHttp could not be fetched: Maven Central refused by proxy).
// Write order: data write -> fdatasync (FileChannel.force(false)) -> journal (tmp + fsync + atomic rename + dir fsync).
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.zip.CRC32;

public class Seg {
    // config
    static String url; static Path out, jpath;
    static int conns = 4; static String mode = "dynamic"; static long ckptMs = 2000; static long minSeg = 1 << 20;
    static String bug = "none"; // none | journal-ahead | no-ifrange | no-force
    static long stallMs = 6000; static String httpVersion = "1.1"; static boolean perSegClient = false;
    static boolean crashCheck = false; static final List<long[]> pendingW = new ArrayList<>(); static final TreeMap<Long, Long> durable = new TreeMap<>();
    // multi-mirror (X6)
    static final class Mirror { final String url; volatile double ewma = -1; int consecFails; volatile long demotedUntil; final AtomicInteger inUse = new AtomicInteger(); final AtomicLong bytes = new AtomicLong(); Mirror(String u) { url = u; } }
    static final List<Mirror> mirrors = new ArrayList<>(); static String mirrorPolicy = "first"; static final AtomicInteger rrIdx = new AtomicInteger();
    static long rateLimit = 0; static long minSpeedBytes = 4096; // floor bytes/s // client-side limit bytes/s (0 = none)

    // state
    static final class S { long start, end, pos; volatile boolean active; volatile long lastProgress; final AtomicLong winBytes = new AtomicLong(); volatile long winStart; volatile InputStream cur; long id; }
    static final List<S> segs = new ArrayList<>();
    static String etag; static long size;
    static FileChannel ch;
    static volatile boolean restart = false, reprobe = false;
    static final ConcurrentHashMap<String, AtomicLong> ev = new ConcurrentHashMap<>();
    static void ev(String k) { ev.computeIfAbsent(k, x -> new AtomicLong()).incrementAndGet(); }
    static final AtomicLong bytesNet = new AtomicLong();
    static HttpClient sharedClient;
    static long segIds = 0;
    static TokenBucket limiter;

    public static void main(String[] a) throws Exception {
        url = a[0]; out = Path.of(a[1]); jpath = Path.of(a[1] + ".journal");
        for (int i = 2; i < a.length; i++) {
            String[] kv = a[i].split("=", 2);
            switch (kv[0]) {
                case "conns" -> conns = Integer.parseInt(kv[1]);
                case "mode" -> mode = kv[1];
                case "ckptMs" -> ckptMs = Long.parseLong(kv[1]);
                case "minSeg" -> minSeg = Long.parseLong(kv[1]);
                case "bug" -> bug = kv[1];
                case "stallMs" -> stallMs = Long.parseLong(kv[1]);
                case "http" -> httpVersion = kv[1];
                case "perSegClient" -> perSegClient = Boolean.parseBoolean(kv[1]);
                case "rate" -> rateLimit = Long.parseLong(kv[1]);
                case "crashCheck" -> crashCheck = Boolean.parseBoolean(kv[1]);
                case "mirrors" -> { for (String m : kv[1].split(",")) mirrors.add(new Mirror(m)); }
                case "mirrorPolicy" -> mirrorPolicy = kv[1];
                default -> throw new IllegalArgumentException(a[i]);
            }
        }
        if (mode.equals("single")) conns = 1;
        mirrors.add(0, new Mirror(url));
        if (rateLimit > 0) limiter = new TokenBucket(rateLimit, rateLimit / 10);
        sharedClient = newClient();
        long t0 = System.nanoTime();
        int restarts = 0;
        while (true) {
            restart = false;
            if (!loadJournal()) fresh();
            runWorkers();
            if (restart) { restarts++; ev("restart_resource_changed"); resetAll(); continue; }
            if (allDone()) break;
        }
        ch.force(true);
        writeJournal(snapshot(), "DONE");
        ch.close();
        double secs = (System.nanoTime() - t0) / 1e9;
        StringBuilder sb = new StringBuilder();
        sb.append("RESULT etag=").append(etag).append(" size=").append(size).append(" secs=").append(String.format("%.3f", secs))
          .append(" netBytes=").append(bytesNet.get()).append(" segs=").append(segs.size());
        new TreeMap<>(ev).forEach((k, v) -> sb.append(' ').append(k).append('=').append(v));
        for (int i = 0; i < mirrors.size(); i++) sb.append(" mirror").append(i).append("_bytes=").append(mirrors.get(i).bytes.get());
        System.out.println(sb);
        System.exit(0);
    }

    static HttpClient newClient() {
        HttpClient.Builder b = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5))
                .version(httpVersion.equals("2") ? HttpClient.Version.HTTP_2 : HttpClient.Version.HTTP_1_1)
                .proxy(HttpClient.Builder.NO_PROXY);
        if (url.startsWith("https")) b.sslContext(Tls.trustAll());
        return b.build();
    }

    // ---------- journal ----------
    static boolean loadJournal() throws IOException {
        if (!Files.exists(jpath)) return false;
        List<String> lines = Files.readAllLines(jpath, StandardCharsets.UTF_8);
        if (lines.size() < 5) { ev("journal_invalid"); return false; }
        String crcLine = lines.get(lines.size() - 1);
        String body = String.join("\n", lines.subList(0, lines.size() - 1));
        CRC32 c = new CRC32(); c.update(body.getBytes(StandardCharsets.UTF_8));
        if (!crcLine.equals("crc " + c.getValue())) { ev("journal_crc_bad"); return false; }
        if (!lines.get(0).equals("BADM-SPIKE-1") || !lines.get(1).equals(url)) return false;
        etag = lines.get(2); size = Long.parseLong(lines.get(3));
        segs.clear();
        for (int i = 5; i < lines.size() - 1; i++) {
            String[] p = lines.get(i).split(" ");
            S s = new S(); s.start = Long.parseLong(p[0]); s.end = Long.parseLong(p[1]); s.pos = Long.parseLong(p[2]); s.id = segIds++;
            segs.add(s); resumedFrom.put(s.start, s.pos);
        }
        if (!Files.exists(out) || Files.size(out) < size) { ev("file_short_on_resume"); return false; }
        ch = FileChannel.open(out, StandardOpenOption.WRITE, StandardOpenOption.READ);
        if (lines.get(4).equals("DONE")) { ev("already_done"); }
        ev("resumed");
        return true;
    }

    static List<long[]> snapshot() {
        List<long[]> r = new ArrayList<>();
        synchronized (segs) { for (S s : segs) synchronized (s) { r.add(new long[]{s.start, s.end, s.pos}); } }
        return r;
    }

    static void writeJournal(List<long[]> snap, String state) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("BADM-SPIKE-1\n").append(url).append('\n').append(etag).append('\n').append(size).append('\n').append(state).append('\n');
        for (long[] s : snap) {
            long pos = s[2];
            if (bug.equals("journal-ahead")) pos = Math.min(s[1], pos + (4 << 20)); // DEFECT INJECTION: offset ahead of data
            sb.append(s[0]).append(' ').append(s[1]).append(' ').append(pos).append('\n');
        }
        String body = sb.substring(0, sb.length() - 1);
        CRC32 c = new CRC32(); c.update(body.getBytes(StandardCharsets.UTF_8));
        String all = body + "\ncrc " + c.getValue() + "\n";
        Path tmp = Path.of(jpath + ".tmp");
        try (FileChannel jc = FileChannel.open(tmp, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            jc.write(ByteBuffer.wrap(all.getBytes(StandardCharsets.UTF_8)));
            if (!bug.equals("no-force")) jc.force(true);
        }
        Files.move(tmp, jpath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        if (!bug.equals("no-force")) try (FileChannel dc = FileChannel.open(jpath.toAbsolutePath().getParent(), StandardOpenOption.READ)) { dc.force(true); }
        ev("ckpt");
    }

    static void checkpoint() throws IOException {
        List<long[]> snap = snapshot();          // 1. snapshot offsets (data below them is already written)
        List<long[]> pend = null;
        if (crashCheck) synchronized (pendingW) { pend = new ArrayList<>(pendingW); pendingW.clear(); }
        if (!bug.equals("no-force")) ch.force(false); // 2. fdatasync the data
        if (crashCheck && !bug.equals("no-force")) synchronized (durable) { for (long[] w : pend) addDurable(w[0], w[1]); }
        writeJournal(snap, "RUN");               // 3. persist offsets
        if (crashCheck) checkJournalCovered(snap);
    }

    // Model of a power cut right after this journal became durable: data not covered by a completed
    // fdatasync is assumed lost. Every journalled committed range must lie inside durable data.
    static void addDurable(long a, long b) {
        Map.Entry<Long, Long> e = durable.floorEntry(a);
        if (e != null && e.getValue() >= a) { a = e.getKey(); b = Math.max(b, e.getValue()); durable.remove(e.getKey()); }
        while (true) { Map.Entry<Long, Long> n = durable.ceilingEntry(a); if (n == null || n.getKey() > b) break; b = Math.max(b, n.getValue()); durable.remove(n.getKey()); }
        durable.put(a, b);
    }
    static boolean covered(long a, long b) {
        if (a >= b) return true;
        Map.Entry<Long, Long> e = durable.floorEntry(a);
        return e != null && e.getValue() >= b;
    }
    static void checkJournalCovered(List<long[]> snap) {
        synchronized (durable) {
            for (long[] sg : snap) {
                long jpos = bug.equals("journal-ahead") ? Math.min(sg[1], sg[2] + (4 << 20)) : sg[2];
                if (resumedFrom.containsKey(sg[0])) { long r = resumedFrom.get(sg[0]); if (r > sg[0]) addDurable(sg[0], r); } // previous-session data already durable
                if (!covered(sg[0], jpos)) { ev("CRASHMODEL_VIOLATION");
                    try { Files.writeString(Path.of(out + ".VIOLATION"), "seg " + sg[0] + " jpos " + jpos + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND); } catch (IOException e) {}
                    return; }
            }
            ev("crashmodel_points_ok");
        }
    }
    static final Map<Long, Long> resumedFrom = new HashMap<>();

    static void resetAll() throws IOException {
        if (ch != null) ch.close();
        Files.deleteIfExists(jpath); Files.deleteIfExists(out);
        segs.clear();
    }

    // ---------- probe ----------
    static void fresh() throws Exception {
        segs.clear();
        int backoff = 500;
        while (true) {
            HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                    .header("Range", "bytes=0-0").header("Accept-Encoding", "identity").GET().build();
            try {
                HttpResponse<byte[]> r = sharedClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
                int code = r.statusCode();
                if (code == 206) {
                    String cr = r.headers().firstValue("content-range").orElse("");
                    size = Long.parseLong(cr.substring(cr.indexOf('/') + 1));
                    etag = r.headers().firstValue("etag").orElse("");
                    break;
                }
                if (code == 200) {
                    String ct = r.headers().firstValue("content-type").orElse("");
                    if (ct.startsWith("text/html")) { ev("probe_html_portal_suspect"); Thread.sleep(backoff); continue; }
                    ev("probe_200_no_range"); // spike: treat as transient (our server always supports ranges)
                    Thread.sleep(200); continue;
                }
                if (code == 429 || code == 503) { ev("probe_" + code); Thread.sleep(retryAfterMs(r)); continue; }
                ev("probe_" + code); Thread.sleep(backoff);
            } catch (IOException e) { ev("probe_ioerr"); Thread.sleep(backoff); }
        }
        Files.deleteIfExists(out);
        try (RandomAccessFile raf = new RandomAccessFile(out.toFile(), "rw")) { raf.setLength(size); } // sparse pre-size
        ch = FileChannel.open(out, StandardOpenOption.WRITE, StandardOpenOption.READ);
        int n = mode.equals("fixed") ? conns : 1;
        long per = size / n;
        for (int i = 0; i < n; i++) {
            S s = new S(); s.start = i * per; s.end = (i == n - 1) ? size : (i + 1) * per; s.pos = s.start; s.id = segIds++;
            segs.add(s);
        }
        writeJournal(snapshot(), "RUN");
    }

    static long retryAfterMs(HttpResponse<?> r) {
        try { return Math.min(30000, 1000L * Long.parseLong(r.headers().firstValue("retry-after").orElse("1"))); }
        catch (Exception e) { return 1000; }
    }

    static boolean allDone() { synchronized (segs) { for (S s : segs) if (s.pos < s.end) return false; } return true; }

    // ---------- work assignment ----------
    static S claim() {
        synchronized (segs) {
            if (restart) return null;
            for (S s : segs) if (!s.active && s.pos < s.end) { s.active = true; return s; }
            if (!mode.equals("dynamic")) return null;
            // IDM-style: split the largest remaining active segment in half
            S best = null; long bestRem = 0;
            for (S s : segs) synchronized (s) { long rem = s.end - s.pos; if (s.active && rem > bestRem) { bestRem = rem; best = s; } }
            if (best == null || bestRem < 2 * minSeg) return null;
            S n = new S();
            synchronized (best) {
                long mid = best.pos + (best.end - best.pos) / 2;
                n.start = mid; n.pos = mid; n.end = best.end; best.end = mid;
            }
            n.id = segIds++; n.active = true;
            segs.add(n);
            ev("split");
            return n;
        }
    }

    static void runWorkers() throws Exception {
        ExecutorService ex = Executors.newFixedThreadPool(conns);
        AtomicInteger live = new AtomicInteger(conns);
        ScheduledExecutorService sch = Executors.newScheduledThreadPool(1);
        if (ckptMs > 0) sch.scheduleAtFixedRate(() -> { try { checkpoint(); } catch (Exception e) { ev("ckpt_err"); } }, ckptMs, ckptMs, TimeUnit.MILLISECONDS);
        sch.scheduleAtFixedRate(Seg::watchdog, 1000, 500, TimeUnit.MILLISECONDS);
        List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < conns; i++) {
            if (i > 0 && mode.equals("dynamic")) Thread.sleep(50); // stagger so later connections split
            fs.add(ex.submit(() -> {
                HttpClient cl = perSegClient ? newClient() : sharedClient;
                S s;
                while ((s = claim()) != null) {
                    try { fetch(cl, s); } catch (Exception e) { ev("worker_exc_" + e.getClass().getSimpleName()); }
                    finally { s.active = false; }
                    if (restart) break;
                }
                live.decrementAndGet();
                return null;
            }));
        }
        for (Future<?> f : fs) f.get();
        // DEFECT FOUND IN SPIKE: shutdownNow() interrupts a thread inside FileChannel.force()/write(); FileChannel is an
        // InterruptibleChannel, so the interrupt CLOSES the channel (ClosedByInterruptException) and the final
        // checkpoint then fails with ClosedChannelException. Fix: never interrupt threads that touch the channel.
        sch.shutdown(); sch.awaitTermination(30, TimeUnit.SECONDS);
        ex.shutdown();
        if (!restart && ckptMs > 0) checkpoint();
    }

    static void watchdog() {
        long now = System.nanoTime();
        synchronized (segs) {
            for (S s : segs) {
                InputStream is = s.cur;
                if (!s.active || is == null) continue;
                if (now - s.winStart < stallMs * 1_000_000L) continue;
                long wb = s.winBytes.getAndSet(0); s.winStart = now;
                if (wb < minSpeedBytes * stallMs / 1000) {   // speed floor over the window (catches slow-loris, not only silence)
                    ev("watchdog_stall_abort");
                    s.cur = null;
                    try { is.close(); } catch (IOException ignored) {}
                }
            }
        }
    }

    // ---------- one segment fetch (retries until segment complete or restart) ----------
    static void fetch(HttpClient cl, S s) throws Exception {
        int fails = 0;
        byte[] buf = new byte[65536];
        while (!restart) {
            long pos, end;
            synchronized (s) { pos = s.pos; end = s.end; }
            if (pos >= end) return;
            Mirror m = pickMirror();
            m.inUse.incrementAndGet();
            try {
            HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(m.url)).timeout(Duration.ofSeconds(10))
                    .header("Range", "bytes=" + pos + "-" + (end - 1)).header("Accept-Encoding", "identity");
            if (!bug.equals("no-ifrange")) rb.header("If-Range", etag);
            HttpResponse<InputStream> r;
            try {
                r = cl.send(rb.GET().build(), HttpResponse.BodyHandlers.ofInputStream());
            } catch (IOException e) { ev("req_ioerr"); mirrorFail(m); fails++; Thread.sleep(Math.min(5000, 200L * fails)); continue; }
            int code = r.statusCode();
            if (code == 206) {
                String cr = r.headers().firstValue("content-range").orElse("");
                long cs, ce, total;
                try {
                    String x = cr.replace("bytes ", "");
                    cs = Long.parseLong(x.substring(0, x.indexOf('-')));
                    ce = Long.parseLong(x.substring(x.indexOf('-') + 1, x.indexOf('/')));
                    total = Long.parseLong(x.substring(x.indexOf('/') + 1));
                } catch (Exception e) { ev("bad_content_range_header"); r.body().close(); fails++; continue; }
                if (total != size) { ev("content_range_total_changed"); r.body().close(); if (reprobeChanged(cl)) { restart = true; return; } fails++; Thread.sleep(300); continue; }
                if (cs != pos) { ev("content_range_mismatch"); r.body().close(); fails++; Thread.sleep(200L * Math.min(fails, 10)); continue; }
                long expect = ce - cs + 1;
                long clh = r.headers().firstValueAsLong("content-length").orElse(expect);
                if (clh != expect) ev("content_length_mismatch");
                InputStream in = r.body();
                s.lastProgress = System.nanoTime(); s.winStart = s.lastProgress; s.winBytes.set(0); s.cur = in;
                long got = 0; long mark = System.nanoTime(), markBytes = 0;
                try {
                    while (got < expect) {
                        int want = (int) Math.min(buf.length, expect - got);
                        if (limiter != null) limiter.take(want);
                        int n = in.read(buf, 0, want);
                        if (n < 0) { ev("body_eof_early"); break; }
                        bytesNet.addAndGet(n);
                        boolean stop = false;
                        synchronized (s) {
                            int w = (int) Math.min(n, s.end - s.pos);   // never write past the (possibly split) end
                            if (w > 0) { ch.write(ByteBuffer.wrap(buf, 0, w), s.pos); if (crashCheck) synchronized (pendingW) { pendingW.add(new long[]{s.pos, s.pos + w}); } s.pos += w; }
                            if (s.pos >= s.end) stop = true;
                        }
                        got += n; s.winBytes.addAndGet(n); m.bytes.addAndGet(n);
                        if (got - markBytes >= (1 << 20)) { long now = System.nanoTime(); mirrorOk(m, (got - markBytes) * 1e9 / Math.max(1, now - mark)); mark = now; markBytes = got; }
                        s.lastProgress = System.nanoTime();
                        if (stop || restart) break;
                    }
                } catch (IOException e) { ev("body_ioerr"); mirrorFail(m); }
                s.cur = null;
                try { in.close(); } catch (IOException ignored) {}
                synchronized (s) { if (s.pos >= s.end) return; }
                fails++;
                Thread.sleep(Math.min(3000, 100L * fails));
                continue;
            }
            try { r.body().close(); } catch (IOException ignored) {}
            if (code == 200) {
                String ct = r.headers().firstValue("content-type").orElse("");
                String et = r.headers().firstValue("etag").orElse("");
                if (ct.startsWith("text/html")) { ev("html_200_portal_suspect"); fails++; Thread.sleep(1000); continue; }
                if (!et.equals(etag)) { ev("ifrange_200_changed"); restart = true; return; }
                ev("range_ignored_200"); fails++; Thread.sleep(300); continue;
            }
            if (code == 416) {
                ev("http_416");
                if (reprobeChanged(cl)) { restart = true; return; }
                fails++; Thread.sleep(300); continue;
            }
            if (code == 429 || code == 503) { ev("http_" + code); mirrorFail(m); if (mirrorPolicy.equals("adaptive") && mirrors.size() > 1) continue; Thread.sleep(retryAfterMs(r)); continue; }
            ev("http_" + code); mirrorFail(m); fails++; Thread.sleep(Math.min(5000, 300L * fails));
            } finally { m.inUse.decrementAndGet(); }
        }
    }

    static Mirror pickMirror() {
        if (mirrors.size() == 1 || mirrorPolicy.equals("first")) return mirrors.get(0);
        if (mirrorPolicy.equals("rr")) return mirrors.get(Math.floorMod(rrIdx.getAndIncrement(), mirrors.size()));
        long now = System.nanoTime(); Mirror best = null; double bestScore = -1;
        for (int pass = 0; pass < 2 && best == null; pass++)
            for (Mirror m : mirrors) {
                if (pass == 0 && m.demotedUntil > now) continue;
                double score = m.ewma < 0 ? Double.MAX_VALUE / (m.inUse.get() + 1) : m.ewma / (m.inUse.get() + 1);
                if (score > bestScore) { bestScore = score; best = m; }
            }
        return best;
    }
    static synchronized void mirrorOk(Mirror m, double bps) { m.ewma = m.ewma < 0 ? bps : 0.7 * m.ewma + 0.3 * bps; m.consecFails = 0; }
    static synchronized void mirrorFail(Mirror m) {
        if (++m.consecFails >= 2) { m.demotedUntil = System.nanoTime() + 10_000_000_000L; m.consecFails = 0; ev("mirror_demoted"); }
    }

    static boolean reprobeChanged(HttpClient cl) {
        try {
            HttpResponse<byte[]> r = cl.send(HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                    .header("Range", "bytes=0-0").GET().build(), HttpResponse.BodyHandlers.ofByteArray());
            if (r.statusCode() != 206) return false;
            String et = r.headers().firstValue("etag").orElse("");
            String cr = r.headers().firstValue("content-range").orElse("");
            long sz = Long.parseLong(cr.substring(cr.indexOf('/') + 1));
            if (!et.equals(etag) || sz != size) { ev("reprobe_changed"); return true; }
        } catch (Exception e) { ev("reprobe_err"); }
        return false;
    }
}

class TokenBucket {
    final double rate, burst; double tokens; long last = System.nanoTime();
    TokenBucket(double rate, double burst) { this.rate = rate; this.burst = burst; this.tokens = burst; }
    void take(long n) throws InterruptedException {
        while (true) {
            long wait;
            synchronized (this) {
                long now = System.nanoTime();
                tokens = Math.min(burst, tokens + (now - last) * rate / 1e9); last = now;
                if (tokens >= n) { tokens -= n; return; }
                wait = (long) ((n - tokens) / rate * 1e9);
            }
            Thread.sleep(Math.max(1, wait / 1_000_000), 0);
        }
    }
}

class Tls {
    static javax.net.ssl.SSLContext trustAll() {
        try {
            javax.net.ssl.TrustManager[] tm = {new javax.net.ssl.X509TrustManager() {
                public void checkClientTrusted(java.security.cert.X509Certificate[] c, String a) {}
                public void checkServerTrusted(java.security.cert.X509Certificate[] c, String a) {}
                public java.security.cert.X509Certificate[] getAcceptedIssuers() { return new java.security.cert.X509Certificate[0]; }
            }};
            javax.net.ssl.SSLContext c = javax.net.ssl.SSLContext.getInstance("TLS");
            c.init(null, tm, null);
            return c;
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
