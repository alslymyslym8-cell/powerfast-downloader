// THROWAWAY SPIKE CODE (D-076). X4: accuracy and sharing behaviour of a hierarchical token bucket
// (global -> per-download -> per-connection) applied to real HTTP reads from a local server.
import java.io.*; import java.net.*; import java.net.http.*; import java.util.*; import java.util.concurrent.*; import java.util.concurrent.atomic.*;

public class HtbTest {
    static final Object LOCK = new Object();
    static final class Node {
        final String name; final double rate; final double burst; double tokens; long last = System.nanoTime(); final Node parent;
        Node(String name, double rate, Node parent) { this.name = name; this.rate = rate; this.burst = rate > 0 ? Math.max(65536, rate * BURST_S) : 0; this.tokens = burst; this.parent = parent; }
        void refill(long now) { if (rate > 0) { tokens = Math.min(burst, tokens + (now - last) * rate / 1e9); } last = now; }
    }
    static double BURST_S = 0.1;
    // acquire n bytes from leaf and all ancestors atomically
    static void acquire(Node leaf, int n) throws InterruptedException {
        while (true) {
            long waitNs = 0;
            synchronized (LOCK) {
                long now = System.nanoTime();
                for (Node x = leaf; x != null; x = x.parent) { x.refill(now); if (x.rate > 0 && x.tokens < n) waitNs = Math.max(waitNs, (long) ((n - x.tokens) / x.rate * 1e9)); }
                if (waitNs == 0) { for (Node x = leaf; x != null; x = x.parent) if (x.rate > 0) x.tokens -= n; return; }
            }
            Thread.sleep(waitNs / 1_000_000, (int) (waitNs % 1_000_000));
        }
    }
    public static void main(String[] a) throws Exception {
        String base = a[0]; int seconds = Integer.parseInt(a[1]); String outCsv = a[2]; BURST_S = Double.parseDouble(a[3]); String label = a[4];
        double MB = 1e6;
        Node global = new Node("global", 40 * MB, null);
        Node d1 = new Node("D1", 25 * MB, global), d2 = new Node("D2", 10 * MB, global), d3 = new Node("D3", 0, global);
        Node[] dls = {d1, d2, d3};
        long d2StopAt = System.nanoTime() + seconds / 2 * 1_000_000_000L; // D2 stops halfway (tests re-distribution)
        Map<Node, AtomicLong> counters = new LinkedHashMap<>(); for (Node d : dls) counters.put(d, new AtomicLong());
        HttpClient hc = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).proxy(HttpClient.Builder.NO_PROXY).build();
        ExecutorService ex = Executors.newCachedThreadPool(r -> { Thread t = new Thread(r); t.setDaemon(true); return t; });
        long end = System.nanoTime() + seconds * 1_000_000_000L;
        for (Node d : dls) for (int c = 0; c < 4; c++) {
            Node leaf = new Node(d.name + ".c" + c, d == d3 ? 3 * MB : 0, d); // D3 connections capped at 3 MB/s each
            final int ci = c;
            ex.submit(() -> {
                try {
                    HttpResponse<InputStream> r = hc.send(HttpRequest.newBuilder(URI.create(base + "/f/htb_" + leaf.name + "/" + (8L << 30))).build(), HttpResponse.BodyHandlers.ofInputStream());
                    InputStream in = r.body(); byte[] buf = new byte[16384];
                    while (System.nanoTime() < end) {
                        if (d == d2 && System.nanoTime() > d2StopAt) break;
                        acquire(leaf, buf.length);
                        int got = 0; while (got < buf.length) { int n = in.read(buf, got, buf.length - got); if (n < 0) return null; got += n; }
                        counters.get(d).addAndGet(got);
                    }
                    in.close();
                } catch (Exception e) { System.err.println(e); }
                return null;
            });
        }
        try (PrintWriter w = new PrintWriter(new FileWriter(outCsv, true))) {
            long[] prev = new long[3]; long t0 = System.nanoTime();
            for (int s = 1; s <= seconds; s++) {
                Thread.sleep(Math.max(0, t0 + s * 1_000_000_000L - System.nanoTime()) / 1_000_000);
                long[] cur = new long[3]; int i = 0; for (AtomicLong c : counters.values()) cur[i++] = c.get();
                double tot = 0; StringBuilder sb = new StringBuilder(label + "," + BURST_S + "," + s);
                for (i = 0; i < 3; i++) { double r = (cur[i] - prev[i]) / MB; tot += r; sb.append(String.format(",%.3f", r)); }
                sb.append(String.format(",%.3f", tot)); w.println(sb); System.out.println(sb);
                prev = cur;
            }
        }
        System.exit(0);
    }
}
