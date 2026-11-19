package com.powerfast.testserver;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Local fault-injection HTTP/1.1 server — product test fixture (R0 exit 8, BP §7.1).
 * Rewritten from the throwaway spike rig (SPIKES/_rig/src/FaultServer.java) as an instance class.
 *
 * Content is generated deterministically from (seed, version, offset), so multi-GiB files need no disk.
 *
 * Paths:
 *   /f/{id}/{size}          file with Range/206, strong ETag, If-Range
 *   /meta/{id}/{size}       "version size bytesSent"
 *   /r?to={url-encoded}     302 redirect
 *   /stats                  counters
 * Per-request query options on /f:
 *   rate={bytes/s}          per-connection throttle
 *   nofault                 disable random faults for this request
 *   ignorerange=1           always answer 200 with the full body
 *   mode=silent             send headers, then nothing (OT-4)
 *   mode=slowloris&interval={ms}   send one byte every interval (OT-4)
 *   dropOnceAt={offset}     the first ranged response starting above byte 0 (never the probe's bytes=0-) that
 *                           reaches this file offset is cut (retry tests)
 *   closeAfterHeadersOnce=1 the first request of this file gets a hard close right after its headers
 *   fail503Once=1           the first request of this file (the probe) gets 503 with Retry-After: 1
 *   cutEvery={bytes}        every response ends cleanly (FIN) after this many body bytes; Content-Length promises more
 *   maxChunk={bytes}        a ranged 206 carries at most this many bytes; Content-Range shows the shorter range
 *   novalidator=1           no ETag and no Last-Modified; If-Range is ignored (ranges still served)
 */
public final class FaultServer implements Closeable {
    /** Random faults (probabilities per request unless noted). */
    public static final class Faults {
        public double dropPerMiB, stall, wrongContentLength, badContentRange, e416, e429, e503, ignoreRange, change, portal;
        public int maxChanges = 2, stallSec = 8;
    }

    public final long seed;
    public final Faults faults;
    private final ServerSocket serverSocket;
    private final ExecutorService pool = Executors.newCachedThreadPool(r -> { Thread t = new Thread(r, "fault-server"); t.setDaemon(true); return t; });
    private final ConcurrentHashMap<String, long[]> files = new ConcurrentHashMap<>(); // id -> {version, size, changes, bytesSent}
    private final ConcurrentHashMap<String, AtomicBoolean> dropDone = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicBoolean> closeDone = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, AtomicBoolean> fail503Done = new ConcurrentHashMap<>();
    private final Set<Socket> open = ConcurrentHashMap.newKeySet();
    public final AtomicLong connections = new AtomicLong(), requests = new AtomicLong();
    public final ConcurrentHashMap<String, AtomicLong> stats = new ConcurrentHashMap<>();
    private volatile boolean closed;

    public FaultServer() throws IOException { this(0, 42, new Faults()); }

    public FaultServer(int port, long seed, Faults faults) throws IOException {
        this.seed = seed;
        this.faults = faults;
        serverSocket = new ServerSocket();
        serverSocket.setReuseAddress(true);
        serverSocket.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), port), 512);
        Thread acceptor = new Thread(this::acceptLoop, "fault-server-accept");
        acceptor.setDaemon(true);
        acceptor.start();
    }

    public int port() { return serverSocket.getLocalPort(); }

    public String url(String pathAndQuery) { return "http://127.0.0.1:" + port() + pathAndQuery; }

    public long bytesSent(String id) { long[] f = files.get(id); if (f == null) return 0; synchronized (f) { return f[3]; } }

    /** Simulates a changed resource: next responses carry a new ETag and different bytes. */
    public void bumpVersion(String id, long initSize) {
        long[] f = files.computeIfAbsent(id, k -> new long[]{1, initSize, 0, 0});
        synchronized (f) { f[0]++; }
    }

    public long stat(String key) { AtomicLong v = stats.get(key); return v == null ? 0 : v.get(); }

    private void count(String k) { stats.computeIfAbsent(k, x -> new AtomicLong()).incrementAndGet(); }

    @Override public void close() {
        closed = true;
        try { serverSocket.close(); } catch (IOException ignored) { }
        for (Socket s : open) { try { s.close(); } catch (IOException ignored) { } }
        pool.shutdownNow();
    }

    private void acceptLoop() {
        while (!closed) {
            try {
                Socket s = serverSocket.accept();
                connections.incrementAndGet();
                open.add(s);
                pool.submit(() -> { try { handle(s); } finally { open.remove(s); } });
            } catch (IOException e) {
                if (closed) return;
            } catch (RejectedExecutionException e) {
                return;
            }
        }
    }

    // ---- deterministic content ----
    static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    /** Fills buf[0..len) with the content bytes at [off, off+len) of version ver. */
    public static void fill(long seed, byte[] buf, int len, long off, long ver) {
        long salt = seed * 0x9E3779B97F4A7C15L + ver * 0xD1B54A32D192ED03L;
        int i = 0;
        while (i < len) {
            long p = off + i;
            long w = mix((p >>> 3) ^ salt);
            int b = (int) (p & 7);
            int n = Math.min(8 - b, len - i);
            for (int k = 0; k < n; k++) buf[i + k] = (byte) (w >>> ((b + k) * 8));
            i += n;
        }
    }

    /** SHA-256 (hex) of version 1 of a file of the given size served with this seed. */
    public static String expectedSha256(long seed, long size) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 16];
            for (long off = 0; off < size; off += buf.length) {
                int n = (int) Math.min(buf.length, size - off);
                fill(seed, buf, n, off, 1);
                md.update(buf, 0, n);
            }
            return hex(md.digest());
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    public static String sha256(File file) {
        try (InputStream in = new BufferedInputStream(new FileInputStream(file), 1 << 16)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buf = new byte[1 << 16];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            return hex(md.digest());
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static String hex(byte[] d) { StringBuilder sb = new StringBuilder(); for (byte b : d) sb.append(String.format("%02x", b)); return sb.toString(); }

    static String etag(long ver, long size) { return "\"v" + ver + "-" + size + "\""; }

    private void handle(Socket s) {
        Random rnd = new Random();
        try (s) {
            s.setTcpNoDelay(true);
            s.setSoTimeout(60000);
            InputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = new BufferedOutputStream(s.getOutputStream(), 65536);
            while (!closed) {
                String line = readLine(in);
                if (line == null || line.isEmpty()) return;
                requests.incrementAndGet();
                Map<String, String> h = new HashMap<>();
                String hl;
                while ((hl = readLine(in)) != null && !hl.isEmpty()) {
                    int c = hl.indexOf(':');
                    if (c > 0) h.put(hl.substring(0, c).trim().toLowerCase(Locale.ROOT), hl.substring(c + 1).trim());
                }
                String[] parts = line.split(" ");
                String method = parts[0], target = parts[1];
                String path = target, query = "";
                int q = target.indexOf('?');
                if (q >= 0) { path = target.substring(0, q); query = target.substring(q + 1); }
                Map<String, String> qp = new HashMap<>();
                for (String kv : query.split("&")) {
                    if (kv.isEmpty()) continue;
                    int e = kv.indexOf('=');
                    if (e > 0) qp.put(kv.substring(0, e), URLDecoder.decode(kv.substring(e + 1), StandardCharsets.UTF_8));
                    else qp.put(kv, "");
                }
                if (path.equals("/stats")) {
                    StringBuilder sb = new StringBuilder("conns=" + connections + " reqs=" + requests + "\n");
                    new TreeMap<>(stats).forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));
                    simple(out, 200, "text/plain", sb.toString(), null); continue;
                }
                if (path.equals("/r")) {
                    count("redirect");
                    simple(out, 302, "text/plain", "moved", qp.get("to")); continue;
                }
                String[] seg = path.split("/");
                if (seg.length < 4 || !(seg[1].equals("f") || seg[1].equals("meta"))) { simple(out, 404, "text/plain", "nf", null); continue; }
                String id = seg[2];
                long initSize = Long.parseLong(seg[3]);
                long[] f = files.computeIfAbsent(id, k -> new long[]{1, initSize, 0, 0});
                if (seg[1].equals("meta")) { synchronized (f) { simple(out, 200, "text/plain", f[0] + " " + f[1] + " " + f[3], null); } continue; }
                boolean noFaults = qp.containsKey("nofault");
                if (qp.containsKey("fail503Once") && fail503Done.computeIfAbsent(id, k -> new AtomicBoolean()).compareAndSet(false, true)) {
                    count("inj_503_once");
                    String b = "busy";
                    out.write(("HTTP/1.1 503 Service Unavailable\r\nRetry-After: 1\r\nContent-Length: " + b.length() + "\r\n\r\n" + b).getBytes(StandardCharsets.ISO_8859_1));
                    out.flush();
                    continue;
                }
                if (!noFaults) {
                    if (rnd.nextDouble() < faults.e429) { count("inj_429"); retryAfter(out, 429, rnd); continue; }
                    if (rnd.nextDouble() < faults.e503) { count("inj_503"); retryAfter(out, 503, rnd); continue; }
                    if (rnd.nextDouble() < faults.portal) {
                        count("inj_portal");
                        simple(out, 200, "text/html; charset=utf-8", "<html><head><title>Wi-Fi Login</title></head><body><form action=/login>Accept terms</form></body></html>", null);
                        continue;
                    }
                    synchronized (f) {
                        if (f[2] < faults.maxChanges && rnd.nextDouble() < faults.change) {
                            f[0]++; f[2]++;
                            if (rnd.nextBoolean()) f[1] = f[1] + 1 + rnd.nextInt(1 << 20);
                            count("inj_change");
                        }
                    }
                }
                long ver, size;
                synchronized (f) { ver = f[0]; size = f[1]; }
                String et = etag(ver, size);
                boolean noValidator = "1".equals(qp.get("novalidator"));
                String range = h.get("range"), ifRange = noValidator ? null : h.get("if-range");
                long start = 0, end = size - 1;
                boolean partial = false;
                boolean ignoreRange = "1".equals(qp.get("ignorerange"));
                if (range != null && !ignoreRange && (ifRange == null || ifRange.equals(et))) {
                    String r = range.replace("bytes=", "");
                    int d = r.indexOf('-');
                    start = Long.parseLong(r.substring(0, d));
                    String e = r.substring(d + 1);
                    if (!e.isEmpty()) end = Math.min(Long.parseLong(e), size - 1);
                    if (start >= size) { count("real_416"); r416(out, size); continue; }
                    partial = true;
                } else if (range != null && ifRange != null && !ifRange.equals(et)) count("ifrange_mismatch_200");
                if (!noFaults && partial) {
                    if (rnd.nextDouble() < faults.e416) { count("inj_416"); r416(out, size); continue; }
                    if (rnd.nextDouble() < faults.ignoreRange) { count("inj_ignorerange"); partial = false; start = 0; end = size - 1; }
                }
                long maxChunk = Long.parseLong(qp.getOrDefault("maxChunk", "0"));
                if (partial && maxChunk > 0 && end - start + 1 > maxChunk) { count("short_206"); end = start + maxChunk - 1; }
                long reportedStart = start;
                if (!noFaults && partial && start > 0 && rnd.nextDouble() < faults.badContentRange) { count("inj_badcr"); start = 0; reportedStart = 0; }
                long len = end - start + 1;
                long cl = len;
                boolean wrongCL = false;
                if (!noFaults && rnd.nextDouble() < faults.wrongContentLength) { count("inj_wrongcl"); cl = len + 1000 + rnd.nextInt(100000); wrongCL = true; }
                StringBuilder hdr = new StringBuilder();
                hdr.append(partial ? "HTTP/1.1 206 Partial Content\r\n" : "HTTP/1.1 200 OK\r\n");
                hdr.append("Content-Type: application/octet-stream\r\nAccept-Ranges: bytes\r\n");
                if (!noValidator) hdr.append("ETag: ").append(et).append("\r\nLast-Modified: Tue, 17 Nov 2026 0").append(ver % 10).append(":00:00 GMT\r\n");
                if (partial) hdr.append("Content-Range: bytes ").append(reportedStart).append('-').append(end).append('/').append(size).append("\r\n");
                hdr.append("Content-Length: ").append(cl).append("\r\n");
                boolean closeAfter = wrongCL || "close".equalsIgnoreCase(h.get("connection"));
                if (closeAfter) hdr.append("Connection: close\r\n");
                hdr.append("\r\n");
                out.write(hdr.toString().getBytes(StandardCharsets.ISO_8859_1));
                out.flush();
                if (method.equals("HEAD")) { if (closeAfter) return; continue; }
                if (qp.containsKey("closeAfterHeadersOnce") && closeDone.computeIfAbsent(id, k -> new AtomicBoolean()).compareAndSet(false, true)) {
                    count("inj_close_after_headers"); s.setSoLinger(true, 0); return;
                }
                String mode = qp.getOrDefault("mode", "");
                if (mode.equals("silent")) {
                    count("silent");
                    while (!closed && !s.isClosed()) { Thread.sleep(200); if (in.available() < 0) break; }
                    return;
                }
                byte[] buf = new byte[16384];
                if (mode.equals("slowloris")) {
                    count("slowloris");
                    long interval = Long.parseLong(qp.getOrDefault("interval", "2000"));
                    for (long k = 0; k < len && !closed; k++) {
                        fill(seed, buf, 1, start + k, ver);
                        out.write(buf, 0, 1); out.flush();
                        synchronized (f) { f[3] += 1; }
                        Thread.sleep(interval);
                    }
                    return;
                }
                long rate = Long.parseLong(qp.getOrDefault("rate", "0"));
                // Only ranged responses that start above 0: the probe (bytes=0-) is cancelled after its headers, and if it
                // could use up the one-time drop, no segment would be cut (IR-10 #1).
                long dropOnceAt = (partial && start > 0) ? Long.parseLong(qp.getOrDefault("dropOnceAt", "-1")) : -1;
                long cutEvery = Long.parseLong(qp.getOrDefault("cutEvery", "0"));
                long stallAt = (!noFaults && rnd.nextDouble() < faults.stall) ? (long) (rnd.nextDouble() * len) : -1;
                long sent = 0, nextMiB = 1 << 20;
                long t0 = System.nanoTime();
                while (sent < len) {
                    int n = (int) Math.min(buf.length, len - sent);
                    if (cutEvery > 0) {
                        if (sent >= cutEvery) { count("inj_cut"); out.flush(); return; } // clean close (FIN): every byte sent arrives
                        n = (int) Math.min(n, cutEvery - sent);
                    }
                    if (dropOnceAt >= 0 && start + sent + n > dropOnceAt && start + sent <= dropOnceAt
                            && dropDone.computeIfAbsent(id, k -> new AtomicBoolean()).compareAndSet(false, true)) {
                        count("inj_drop_once"); out.flush(); s.setSoLinger(true, 0); return;
                    }
                    fill(seed, buf, n, start + sent, ver);
                    if (stallAt >= 0 && sent >= stallAt) {
                        count("inj_stall"); out.flush(); stallAt = -1;
                        for (int k = 0; k < faults.stallSec / 2; k++) { Thread.sleep(2000); out.write(buf, 0, 1); out.flush(); sent++; fill(seed, buf, n, start + sent, ver); }
                        return;
                    }
                    out.write(buf, 0, n);
                    sent += n;
                    synchronized (f) { f[3] += n; }
                    if (sent >= nextMiB) {
                        nextMiB += 1 << 20;
                        if (!noFaults && rnd.nextDouble() < faults.dropPerMiB) { count("inj_drop"); out.flush(); s.setSoLinger(true, 0); return; }
                    }
                    if (rate > 0) {
                        double should = sent / (double) rate * 1e9;
                        long el = System.nanoTime() - t0;
                        if (should > el + 2e6) { out.flush(); Thread.sleep((long) ((should - el) / 1e6)); }
                    }
                }
                out.flush();
                if (closeAfter) return;
            }
        } catch (Exception e) {
            // connection-level end (client closed, injected fault, server closed)
        }
    }

    static void retryAfter(OutputStream out, int code, Random rnd) throws IOException {
        String b = "busy";
        out.write(("HTTP/1.1 " + code + (code == 429 ? " Too Many Requests" : " Service Unavailable") + "\r\nRetry-After: " + (1 + rnd.nextInt(2))
                + "\r\nContent-Length: " + b.length() + "\r\n\r\n" + b).getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
    }

    static void r416(OutputStream out, long size) throws IOException {
        out.write(("HTTP/1.1 416 Range Not Satisfiable\r\nContent-Range: bytes */" + size + "\r\nContent-Length: 0\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
    }

    static void simple(OutputStream out, int code, String ct, String body, String location) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        String loc = location == null ? "" : "Location: " + location + "\r\n";
        out.write(("HTTP/1.1 " + code + " X\r\n" + loc + "Content-Type: " + ct + "\r\nContent-Length: " + b.length + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write(b);
        out.flush();
    }

    static String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') { int l = sb.length(); if (l > 0 && sb.charAt(l - 1) == '\r') sb.setLength(l - 1); return sb.toString(); }
            sb.append((char) c);
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    /** Manual use: ./gradlew :core:runFaultServer --args="port=18080 drop=0.01 e503=0.05" */
    public static void main(String[] args) throws Exception {
        int port = 18080; long seed = 42; Faults f = new Faults();
        for (String a : args) {
            String[] kv = a.split("=", 2);
            switch (kv[0]) {
                case "port" -> port = Integer.parseInt(kv[1]);
                case "seed" -> seed = Long.parseLong(kv[1]);
                case "drop" -> f.dropPerMiB = Double.parseDouble(kv[1]);
                case "stall" -> f.stall = Double.parseDouble(kv[1]);
                case "wrongcl" -> f.wrongContentLength = Double.parseDouble(kv[1]);
                case "badcr" -> f.badContentRange = Double.parseDouble(kv[1]);
                case "e416" -> f.e416 = Double.parseDouble(kv[1]);
                case "e429" -> f.e429 = Double.parseDouble(kv[1]);
                case "e503" -> f.e503 = Double.parseDouble(kv[1]);
                case "ignorerange" -> f.ignoreRange = Double.parseDouble(kv[1]);
                case "change" -> f.change = Double.parseDouble(kv[1]);
                case "portal" -> f.portal = Double.parseDouble(kv[1]);
                default -> throw new IllegalArgumentException(a);
            }
        }
        try (FaultServer s = new FaultServer(port, seed, f)) {
            System.err.println("FaultServer listening on " + s.port() + " — try " + s.url("/f/demo/104857600"));
            Thread.currentThread().join();
        }
    }
}
