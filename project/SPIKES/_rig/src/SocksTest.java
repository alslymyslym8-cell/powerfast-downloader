// THROWAWAY SPIKE CODE (D-076). What works through a local SOCKS5 proxy with username/password auth, using only the JDK.
import java.io.*; import java.net.*; import java.net.http.*; import java.nio.file.*; import java.security.*; import java.util.*; import java.util.concurrent.*;
public class SocksTest {
    static String stats() throws Exception { Thread.sleep(1200); return Files.readString(Path.of("/home/claude/spike_work/socks_stats.txt")).trim(); }
    public static void main(String[] a) throws Exception {
        String url = a[0]; int sp = Integer.parseInt(a[1]); String user = a[2], pass = a[3]; long size = Long.parseLong(a[4]); int parts = Integer.parseInt(a[5]);
        Proxy px = new Proxy(Proxy.Type.SOCKS, new InetSocketAddress("127.0.0.1", sp));
        System.out.println("baseline socks stats: " + stats());
        // 1. JDK HttpClient with a ProxySelector that returns a SOCKS proxy
        try {
            HttpClient hc = HttpClient.newBuilder().proxy(new ProxySelector() {
                public List<Proxy> select(URI u) { return List.of(px); }
                public void connectFailed(URI u, SocketAddress s, IOException e) {} }).build();
            HttpResponse<byte[]> r = hc.send(HttpRequest.newBuilder(URI.create(url)).header("Range", "bytes=0-1023").build(), HttpResponse.BodyHandlers.ofByteArray());
            System.out.println("T1 HttpClient+SOCKS selector: status=" + r.statusCode() + " bytes=" + r.body().length + " | socks after: " + stats());
        } catch (Exception e) { System.out.println("T1 HttpClient+SOCKS selector: EXC " + e); }
        // 2. wrong password via Authenticator
        Authenticator.setDefault(new Authenticator() { protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(user, "wrong".toCharArray()); } });
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection(px);
            c.setRequestProperty("Range", "bytes=0-1023"); c.getInputStream().readAllBytes();
            System.out.println("T2 wrong password: unexpectedly succeeded code=" + c.getResponseCode());
        } catch (Exception e) { System.out.println("T2 wrong password: refused as expected: " + e.getClass().getSimpleName() + ": " + e.getMessage() + " | " + stats()); }
        // 3. HttpURLConnection over SOCKS5 with correct credentials, N parallel ranges
        Authenticator.setDefault(new Authenticator() { protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(user, pass.toCharArray()); } });
        long t0 = System.nanoTime();
        byte[] all = new byte[(int) size];
        ExecutorService ex = Executors.newFixedThreadPool(parts); List<Future<Integer>> fs = new ArrayList<>();
        long per = size / parts;
        for (int i = 0; i < parts; i++) {
            long s = i * per, e = (i == parts - 1) ? size - 1 : (i + 1) * per - 1;
            fs.add(ex.submit(() -> {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection(px);
                c.setRequestProperty("Range", "bytes=" + s + "-" + e);
                c.setRequestProperty("Connection", "close");
                int code = c.getResponseCode();
                try (InputStream in = c.getInputStream()) { int off = (int) s, n; while ((n = in.read(all, off, (int) Math.min(65536, e + 1 - off))) > 0) off += n; }
                return code;
            }));
        }
        List<Integer> codes = new ArrayList<>(); for (Future<Integer> f : fs) codes.add(f.get()); ex.shutdown();
        double secs = (System.nanoTime() - t0) / 1e9;
        Files.write(Path.of("/home/claude/spike_work/socks_out.bin"), all);
        System.out.printf("T3 HttpURLConnection+SOCKS5 userpass, %d parallel ranges: codes=%s secs=%.3f MBps=%.1f | %s%n", parts, codes, secs, size / secs / 1e6, stats());
    }
}
