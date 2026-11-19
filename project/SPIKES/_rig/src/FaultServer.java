// THROWAWAY SPIKE CODE (D-076). Not product code.
// Raw-socket HTTP/1.1 server with Range/206, strong ETag, If-Range, and fault injection.
// Content is generated deterministically from (seed, version, offset) so multi-GB files need no disk.
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

public class FaultServer {
    static long SEED = 42;
    // fault probabilities (per request unless noted)
    static double pDropPerMiB = 0, pStall = 0, pWrongCL = 0, pBadCR = 0, p416 = 0, p429 = 0, p503 = 0,
            pIgnoreRange = 0, pChange = 0, pPortal = 0;
    static int maxChanges = 2, stallSec = 8, latencyMs = 0;
    static long globalRate = 0; // bytes/s shared by all connections, 0 = unlimited
    static double rateJitter = 0; // each connection gets rate * U(1-jitter, 1)
    static final ConcurrentHashMap<String, long[]> files = new ConcurrentHashMap<>(); // id -> {version, size, changes}
    static final AtomicLong connCount = new AtomicLong(), reqCount = new AtomicLong();
    static final ConcurrentHashMap<String, AtomicLong> stats = new ConcurrentHashMap<>();
    static final Object globalLock = new Object();
    static double globalTokens = 0; static long globalLast = System.nanoTime();

    static void stat(String k) { stats.computeIfAbsent(k, x -> new AtomicLong()).incrementAndGet(); }

    public static void main(String[] a) throws Exception {
        int port = 18080;
        for (String s : a) {
            String[] kv = s.split("=", 2);
            switch (kv[0]) {
                case "port" -> port = Integer.parseInt(kv[1]);
                case "seed" -> SEED = Long.parseLong(kv[1]);
                case "drop" -> pDropPerMiB = Double.parseDouble(kv[1]);
                case "stall" -> pStall = Double.parseDouble(kv[1]);
                case "stallSec" -> stallSec = Integer.parseInt(kv[1]);
                case "wrongcl" -> pWrongCL = Double.parseDouble(kv[1]);
                case "badcr" -> pBadCR = Double.parseDouble(kv[1]);
                case "e416" -> p416 = Double.parseDouble(kv[1]);
                case "e429" -> p429 = Double.parseDouble(kv[1]);
                case "e503" -> p503 = Double.parseDouble(kv[1]);
                case "ignorerange" -> pIgnoreRange = Double.parseDouble(kv[1]);
                case "change" -> pChange = Double.parseDouble(kv[1]);
                case "maxChanges" -> maxChanges = Integer.parseInt(kv[1]);
                case "portal" -> pPortal = Double.parseDouble(kv[1]);
                case "latencyMs" -> latencyMs = Integer.parseInt(kv[1]);
                case "globalRate" -> globalRate = Long.parseLong(kv[1]);
                case "jitter" -> rateJitter = Double.parseDouble(kv[1]);
                default -> throw new IllegalArgumentException(s);
            }
        }
        ServerSocket ss = new ServerSocket();
        ss.setReuseAddress(true);
        ss.bind(new InetSocketAddress("127.0.0.1", port), 512);
        System.err.println("FaultServer listening on " + port);
        ExecutorService ex = Executors.newCachedThreadPool(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
        while (true) {
            Socket s = ss.accept();
            connCount.incrementAndGet();
            ex.submit(() -> handle(s));
        }
    }

    // ---- deterministic content ----
    static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }
    static void fill(byte[] buf, int len, long off, long ver) {
        long salt = SEED * 0x9E3779B97F4A7C15L + ver * 0xD1B54A32D192ED03L;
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

    static String etag(long[] f) { return "\"v" + f[0] + "-" + f[1] + "\""; }

    static void handle(Socket s) {
        Random rnd = new Random();
        try (s) {
            s.setTcpNoDelay(true);
            s.setSoTimeout(60000);
            InputStream in = new BufferedInputStream(s.getInputStream());
            OutputStream out = new BufferedOutputStream(s.getOutputStream(), 65536);
            double connRate = -1;
            while (true) {
                String line = readLine(in);
                if (line == null || line.isEmpty()) return;
                reqCount.incrementAndGet();
                Map<String, String> h = new HashMap<>();
                String hl;
                while ((hl = readLine(in)) != null && !hl.isEmpty()) {
                    int c = hl.indexOf(':');
                    if (c > 0) h.put(hl.substring(0, c).trim().toLowerCase(), hl.substring(c + 1).trim());
                }
                String[] parts = line.split(" ");
                String method = parts[0], target = parts[1];
                String path = target, query = "";
                int q = target.indexOf('?');
                if (q >= 0) { path = target.substring(0, q); query = target.substring(q + 1); }
                Map<String, String> qp = new HashMap<>();
                for (String kv : query.split("&")) { int e = kv.indexOf('='); if (e > 0) qp.put(kv.substring(0, e), kv.substring(e + 1)); }
                long rate = Long.parseLong(qp.getOrDefault("rate", "0"));
                if (connRate < 0) connRate = rate * (1 - rateJitter * rnd.nextDouble());
                if (latencyMs > 0) Thread.sleep(latencyMs);
                if (path.equals("/stats")) {
                    StringBuilder sb = new StringBuilder("conns=" + connCount + " reqs=" + reqCount + "\n");
                    new TreeMap<>(stats).forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));
                    simple(out, 200, "text/plain", sb.toString(), true); continue;
                }
                String[] seg = path.split("/");
                if (seg.length < 4 || !(seg[1].equals("f") || seg[1].equals("meta"))) { simple(out, 404, "text/plain", "nf", true); continue; }
                String id = seg[2]; long initSize = Long.parseLong(seg[3]);
                long[] f = files.computeIfAbsent(id, k -> new long[]{1, initSize, 0, 0});
                if (seg[1].equals("meta")) { synchronized (f) { simple(out, 200, "text/plain", f[0] + " " + f[1] + " " + f[3], true); } continue; }
                boolean noFaults = qp.containsKey("nofault");
                // --- request-level faults ---
                if (!noFaults) {
                    if (rnd.nextDouble() < p429) { stat("inj_429"); retryAfter(out, 429, rnd); continue; }
                    if (rnd.nextDouble() < p503) { stat("inj_503"); retryAfter(out, 503, rnd); continue; }
                    if (rnd.nextDouble() < pPortal) { stat("inj_portal"); simple(out, 200, "text/html; charset=utf-8",
                            "<html><head><title>Wi-Fi Login</title></head><body><form action=/login>Accept terms</form></body></html>", true); continue; }
                    synchronized (f) {
                        if (f[2] < maxChanges && rnd.nextDouble() < pChange) {
                            f[0]++; f[2]++;
                            if (rnd.nextBoolean()) f[1] = f[1] + 1 + rnd.nextInt(1 << 20); // sometimes the length changes too
                            stat("inj_change");
                        }
                    }
                }
                long ver, size; synchronized (f) { ver = f[0]; size = f[1]; }
                String et = etag(new long[]{ver, size});
                String range = h.get("range"), ifRange = h.get("if-range");
                long start = 0, end = size - 1; boolean partial = false;
                if (range != null && (ifRange == null || ifRange.equals(et))) {
                    String r = range.replace("bytes=", "");
                    int d = r.indexOf('-');
                    start = Long.parseLong(r.substring(0, d));
                    String e = r.substring(d + 1);
                    if (!e.isEmpty()) end = Math.min(Long.parseLong(e), size - 1);
                    if (start >= size) { stat("real_416"); r416(out, size); continue; }
                    partial = true;
                } else if (range != null) stat("ifrange_mismatch_200");
                if (!noFaults && partial) {
                    if (rnd.nextDouble() < p416) { stat("inj_416"); r416(out, size); continue; }
                    if (rnd.nextDouble() < pIgnoreRange) { stat("inj_ignorerange"); partial = false; start = 0; end = size - 1; }
                }
                long reportedStart = start;
                boolean badCR = false;
                if (!noFaults && partial && start > 0 && rnd.nextDouble() < pBadCR) { stat("inj_badcr"); badCR = true; start = 0; reportedStart = 0; }
                long len = end - start + 1;
                long cl = len; boolean wrongCL = false;
                if (!noFaults && rnd.nextDouble() < pWrongCL) { stat("inj_wrongcl"); cl = len + 1000 + rnd.nextInt(100000); wrongCL = true; }
                StringBuilder hdr = new StringBuilder();
                hdr.append(partial ? "HTTP/1.1 206 Partial Content\r\n" : "HTTP/1.1 200 OK\r\n");
                hdr.append("Content-Type: application/octet-stream\r\nAccept-Ranges: bytes\r\n");
                hdr.append("ETag: ").append(et).append("\r\nLast-Modified: Tue, 17 Nov 2026 0").append(ver % 10).append(":00:00 GMT\r\n");
                if (partial) hdr.append("Content-Range: bytes ").append(reportedStart).append('-').append(end).append('/').append(size).append("\r\n");
                hdr.append("Content-Length: ").append(cl).append("\r\n");
                boolean closeAfter = wrongCL || "close".equalsIgnoreCase(h.get("connection"));
                if (closeAfter) hdr.append("Connection: close\r\n");
                hdr.append("\r\n");
                out.write(hdr.toString().getBytes(StandardCharsets.ISO_8859_1));
                if (method.equals("HEAD")) { out.flush(); if (closeAfter) return; continue; }
                // body
                long stallAt = (!noFaults && rnd.nextDouble() < pStall) ? (long) (rnd.nextDouble() * len) : -1;
                byte[] buf = new byte[16384];
                long sent = 0, nextMiB = 1 << 20;
                long t0 = System.nanoTime();
                while (sent < len) {
                    int n = (int) Math.min(buf.length, len - sent);
                    fill(buf, n, start + sent, ver);
                    if (stallAt >= 0 && sent >= stallAt) {
                        stat("inj_stall"); out.flush(); stallAt = -1;
                        // slow-loris: one byte every 2 s for stallSec, then hang up
                        for (int k = 0; k < stallSec / 2; k++) { Thread.sleep(2000); out.write(buf, 0, 1); out.flush(); sent++; fill(buf, n, start + sent, ver); }
                        return;
                    }
                    out.write(buf, 0, n);
                    sent += n;
                    synchronized (f) { f[3] += n; }
                    if (sent >= nextMiB) {
                        nextMiB += 1 << 20;
                        if (!noFaults && rnd.nextDouble() < pDropPerMiB) { stat("inj_drop"); out.flush(); s.setSoLinger(true, 0); return; }
                    }
                    // throttling
                    if (connRate > 0) {
                        double should = sent / connRate * 1e9;
                        long el = System.nanoTime() - t0;
                        if (should > el + 2e6) { out.flush(); Thread.sleep((long) ((should - el) / 1e6)); }
                    }
                    if (globalRate > 0) globalTake(n);
                }
                out.flush();
                if (closeAfter) return;
            }
        } catch (Exception e) {
            // connection-level end
        }
    }

    static void globalTake(int n) throws InterruptedException {
        while (true) {
            long wait;
            synchronized (globalLock) {
                long now = System.nanoTime();
                globalTokens = Math.min(globalRate * 0.05, globalTokens + (now - globalLast) * globalRate / 1e9);
                globalLast = now;
                if (globalTokens >= n) { globalTokens -= n; return; }
                wait = (long) ((n - globalTokens) / globalRate * 1e9);
            }
            Thread.sleep(Math.max(1, wait / 1_000_000));
        }
    }

    static void retryAfter(OutputStream out, int code, Random rnd) throws IOException {
        String b = "busy";
        out.write(("HTTP/1.1 " + code + (code == 429 ? " Too Many Requests" : " Service Unavailable") + "\r\nRetry-After: " + (1 + rnd.nextInt(2)) +
                "\r\nContent-Length: " + b.length() + "\r\n\r\n" + b).getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
    }
    static void r416(OutputStream out, long size) throws IOException {
        out.write(("HTTP/1.1 416 Range Not Satisfiable\r\nContent-Range: bytes */" + size + "\r\nContent-Length: 0\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.flush();
    }
    static void simple(OutputStream out, int code, String ct, String body, boolean keep) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        out.write(("HTTP/1.1 " + code + " X\r\nContent-Type: " + ct + "\r\nContent-Length: " + b.length + "\r\n\r\n").getBytes(StandardCharsets.ISO_8859_1));
        out.write(b); out.flush();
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
}
