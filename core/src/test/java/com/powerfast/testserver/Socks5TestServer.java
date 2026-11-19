package com.powerfast.testserver;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Minimal SOCKS5 server (RFC 1928 CONNECT, RFC 1929 username/password) that counts everything,
 * for OT-2 and OT-3. Derived from SPIKES/_rig/src/Socks5Server.java.
 */
public final class Socks5TestServer implements Closeable {
    private final String user, pass;
    private final ServerSocket ss;
    private final Set<Socket> open = ConcurrentHashMap.newKeySet();
    private volatile boolean closed;
    public final AtomicLong accepted = new AtomicLong(), authOk = new AtomicLong(), authFail = new AtomicLong(),
            upstreamConnects = new AtomicLong(), domainRequests = new AtomicLong(), ipRequests = new AtomicLong(), bytesDown = new AtomicLong();
    public final Queue<String> destinations = new ConcurrentLinkedQueue<>();

    public Socks5TestServer(String user, String pass) throws IOException {
        this.user = user; this.pass = pass;
        ss = new ServerSocket(0, 128, InetAddress.getByName("127.0.0.1"));
        Thread t = new Thread(() -> {
            while (!closed) {
                try { Socket s = ss.accept(); accepted.incrementAndGet(); open.add(s); Thread h = new Thread(() -> handle(s)); h.setDaemon(true); h.start(); }
                catch (IOException e) { if (closed) return; }
            }
        }, "socks5-accept");
        t.setDaemon(true);
        t.start();
    }

    public int port() { return ss.getLocalPort(); }

    @Override public void close() {
        closed = true;
        try { ss.close(); } catch (IOException ignored) { }
        for (Socket s : open) { try { s.close(); } catch (IOException ignored) { } }
    }

    private void handle(Socket c) {
        try (c) {
            DataInputStream in = new DataInputStream(c.getInputStream());
            OutputStream out = c.getOutputStream();
            if (in.read() != 5) return;
            int n = in.read();
            byte[] m = in.readNBytes(n);
            int want = user != null ? 2 : 0;
            boolean offered = false;
            for (byte b : m) if (b == want) offered = true;
            if (!offered) { out.write(new byte[]{5, (byte) 0xFF}); return; }
            out.write(new byte[]{5, (byte) want});
            if (want == 2) {
                in.read();
                String u = new String(in.readNBytes(in.read()), StandardCharsets.UTF_8);
                String p = new String(in.readNBytes(in.read()), StandardCharsets.UTF_8);
                if (!u.equals(user) || !p.equals(pass)) { authFail.incrementAndGet(); out.write(new byte[]{1, 1}); return; }
                authOk.incrementAndGet();
                out.write(new byte[]{1, 0});
            }
            in.read();
            int cmd = in.read();
            in.read();
            int at = in.read();
            String host;
            if (at == 1) { host = InetAddress.getByAddress(in.readNBytes(4)).getHostAddress(); ipRequests.incrementAndGet(); }
            else if (at == 3) { host = new String(in.readNBytes(in.read()), StandardCharsets.UTF_8); domainRequests.incrementAndGet(); }
            else { host = InetAddress.getByAddress(in.readNBytes(16)).getHostAddress(); ipRequests.incrementAndGet(); }
            int port = in.readUnsignedShort();
            destinations.add(host + ":" + port);
            if (cmd != 1) { out.write(new byte[]{5, 7, 0, 1, 0, 0, 0, 0, 0, 0}); return; }
            Socket t;
            try {
                t = new Socket(host.equals("localhost") ? "127.0.0.1" : host, port);
                upstreamConnects.incrementAndGet();
            } catch (IOException e) {
                out.write(new byte[]{5, 5, 0, 1, 0, 0, 0, 0, 0, 0}); return;
            }
            open.add(t);
            out.write(new byte[]{5, 0, 0, 1, 127, 0, 0, 1, 0, 0});
            out.flush();
            Thread up = new Thread(() -> pipe(c, t, false));
            up.setDaemon(true);
            up.start();
            pipe(t, c, true);
            t.close();
        } catch (IOException e) {
            // connection end
        } finally {
            open.remove(c);
        }
    }

    private void pipe(Socket from, Socket to, boolean count) {
        try {
            InputStream i = from.getInputStream(); OutputStream o = to.getOutputStream();
            byte[] b = new byte[65536]; int n;
            while ((n = i.read(b)) > 0) { o.write(b, 0, n); if (count) bytesDown.addAndGet(n); }
            to.shutdownOutput();
        } catch (IOException e) { /* end */ }
    }
}
