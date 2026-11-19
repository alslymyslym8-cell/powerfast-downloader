// THROWAWAY SPIKE CODE (D-076). Minimal SOCKS5 server (RFC 1928 CONNECT, RFC 1929 username/password).
import java.io.*; import java.net.*; import java.util.concurrent.atomic.*;
public class Socks5Server {
    static String user, pass; static final AtomicLong conns = new AtomicLong(), authOk = new AtomicLong(), authFail = new AtomicLong(), bytes = new AtomicLong();
    public static void main(String[] a) throws Exception {
        int port = Integer.parseInt(a[0]); user = a.length > 1 ? a[1] : null; pass = a.length > 2 ? a[2] : null;
        ServerSocket ss = new ServerSocket(port, 128, InetAddress.getByName("127.0.0.1"));
        System.err.println("socks5 on " + port + (user != null ? " auth=userpass" : " auth=none"));
        Runtime.getRuntime().addShutdownHook(new Thread(() -> System.err.println("STATS conns=" + conns + " authOk=" + authOk + " authFail=" + authFail + " bytes=" + bytes)));
        new Thread(() -> { while (true) { try { Thread.sleep(1000); } catch (Exception e) {}
            try (PrintWriter w = new PrintWriter(new FileWriter("/home/claude/spike_work/socks_stats.txt"))) { w.println("conns=" + conns + " authOk=" + authOk + " authFail=" + authFail + " bytes=" + bytes); } catch (IOException e) {} } }) {{ setDaemon(true); }}.start();
        while (true) { Socket s = ss.accept(); conns.incrementAndGet(); new Thread(() -> handle(s)).start(); }
    }
    static void handle(Socket c) {
        try (c) {
            DataInputStream in = new DataInputStream(c.getInputStream()); OutputStream out = c.getOutputStream();
            if (in.read() != 5) return;
            int n = in.read(); byte[] m = in.readNBytes(n);
            int want = user != null ? 2 : 0; boolean offered = false;
            for (byte b : m) if (b == want) offered = true;
            if (!offered) { out.write(new byte[]{5, (byte) 0xFF}); return; }
            out.write(new byte[]{5, (byte) want});
            if (want == 2) {
                in.read(); String u = new String(in.readNBytes(in.read())); String p = new String(in.readNBytes(in.read()));
                if (!u.equals(user) || !p.equals(pass)) { authFail.incrementAndGet(); out.write(new byte[]{1, 1}); return; }
                authOk.incrementAndGet(); out.write(new byte[]{1, 0});
            }
            in.read(); int cmd = in.read(); in.read(); int at = in.read();
            String host;
            if (at == 1) host = InetAddress.getByAddress(in.readNBytes(4)).getHostAddress();
            else if (at == 3) host = new String(in.readNBytes(in.read()));
            else host = InetAddress.getByAddress(in.readNBytes(16)).getHostAddress();
            int port = in.readUnsignedShort();
            if (cmd != 1) { out.write(new byte[]{5, 7, 0, 1, 0, 0, 0, 0, 0, 0}); return; }
            Socket t = new Socket(host, port);
            out.write(new byte[]{5, 0, 0, 1, 127, 0, 0, 1, 0, 0}); out.flush();
            Thread up = new Thread(() -> pipe(c, t, false)); up.start();
            pipe(t, c, true);
            t.close();
        } catch (IOException e) { }
    }
    static void pipe(Socket from, Socket to, boolean count) {
        try { InputStream i = from.getInputStream(); OutputStream o = to.getOutputStream(); byte[] b = new byte[65536]; int n;
            while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (count) bytes.addAndGet(n); }
            to.shutdownOutput();
        } catch (IOException e) { }
    }
}
