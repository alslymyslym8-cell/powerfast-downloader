package com.powerfast.testserver;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/**
 * Transparent TCP relay that counts accepted connections. Placed in front of any server (TLS or
 * HTTP/2 included) it gives a server-side connection count independent of the protocol (OT-1).
 */
public final class CountingTcpRelay implements Closeable {
    private final ServerSocket ss;
    private final InetSocketAddress target;
    private final Set<Socket> open = ConcurrentHashMap.newKeySet();
    private volatile boolean closed;
    public final AtomicLong accepted = new AtomicLong();

    public CountingTcpRelay(String targetHost, int targetPort) throws IOException {
        this.target = new InetSocketAddress(targetHost, targetPort);
        ss = new ServerSocket(0, 128, InetAddress.getByName("127.0.0.1"));
        Thread t = new Thread(() -> {
            while (!closed) {
                try {
                    Socket c = ss.accept();
                    accepted.incrementAndGet();
                    Socket u = new Socket();
                    u.connect(target, 5000);
                    open.add(c); open.add(u);
                    start(() -> pipe(c, u));
                    start(() -> pipe(u, c));
                } catch (IOException e) { if (closed) return; }
            }
        }, "relay-accept");
        t.setDaemon(true);
        t.start();
    }

    public int port() { return ss.getLocalPort(); }

    private static void start(Runnable r) { Thread t = new Thread(r, "relay-pipe"); t.setDaemon(true); t.start(); }

    private static void pipe(Socket from, Socket to) {
        try {
            InputStream i = from.getInputStream(); OutputStream o = to.getOutputStream();
            byte[] b = new byte[65536]; int n;
            while ((n = i.read(b)) > 0) { o.write(b, 0, n); o.flush(); }
            to.shutdownOutput();
        } catch (IOException e) { /* end */ }
    }

    @Override public void close() {
        closed = true;
        try { ss.close(); } catch (IOException ignored) { }
        for (Socket s : open) { try { s.close(); } catch (IOException ignored) { } }
    }
}
