#!/usr/bin/env python3
# THROWAWAY SPIKE CODE (D-076). Minimal HTTP/2 (TLS + ALPN h2) server with Range support and a
# per-TCP-connection throttle, for S16 (HTTP/2 single connection vs N connections).
# Content: byte at offset o = BLOCK[o % len(BLOCK)], BLOCK = 1 MiB from random.Random(42).
import random, select, socket, ssl, sys, threading, time
import h2.config, h2.connection, h2.events

PORT = int(sys.argv[1]); CERT = sys.argv[2]; KEY = sys.argv[3]
RATE = float(sys.argv[4]) if len(sys.argv) > 4 else 0  # bytes/s per TCP connection, 0 = unlimited
BLOCK = random.Random(42).randbytes(1 << 20)
BIG = BLOCK * 2
conn_count = 0; lock = threading.Lock()

def chunk(off, n):
    s = off % len(BLOCK)
    return BIG[s:s + n]

def handle(sock):
    cfg = h2.config.H2Configuration(client_side=False, header_encoding="utf-8")
    c = h2.connection.H2Connection(config=cfg)
    c.initiate_connection(); sock.sendall(c.data_to_send())
    streams = {}  # sid -> [pos, end_inclusive]
    sent_total = 0; t0 = time.time()
    try:
        while True:
            busy = any(True for v in streams.values())
            r, _, _ = select.select([sock], [], [], 0 if (busy or sock.pending()) else 5)
            if r or sock.pending():
                data = sock.recv(65536)
                if not data: return
                for ev in c.receive_data(data):
                    if isinstance(ev, h2.events.RequestReceived):
                        h = dict(ev.headers)
                        path = h.get(":path", "/")
                        size = int(path.split("/")[3].split("?")[0])
                        rng = h.get("range")
                        if rng:
                            a, b = rng.replace("bytes=", "").split("-")
                            start = int(a); end = min(int(b), size - 1) if b else size - 1
                            hdrs = [(":status", "206"), ("content-range", f"bytes {start}-{end}/{size}")]
                        else:
                            start, end = 0, size - 1; hdrs = [(":status", "200")]
                        hdrs += [("content-length", str(end - start + 1)), ("etag", '"h2-v1"'), ("content-type", "application/octet-stream")]
                        c.send_headers(ev.stream_id, hdrs)
                        streams[ev.stream_id] = [start, end]
                    elif isinstance(ev, h2.events.StreamReset):
                        streams.pop(ev.stream_id, None)
                    elif isinstance(ev, h2.events.ConnectionTerminated):
                        return
            # round-robin data across streams, respecting flow control
            for sid in list(streams):
                pos, end = streams[sid]
                try:
                    win = c.local_flow_control_window(sid)
                except Exception:
                    streams.pop(sid, None); continue
                n = min(win, c.max_outbound_frame_size, end - pos + 1, 16384)
                if n <= 0: continue
                last = pos + n > end
                c.send_data(sid, chunk(pos, n), end_stream=last)
                streams[sid][0] = pos + n; sent_total += n
                if last: streams.pop(sid, None)
            out = c.data_to_send()
            if out: sock.sendall(out)
            if RATE > 0:
                should = sent_total / RATE; el = time.time() - t0
                if should > el + 0.002: time.sleep(should - el)
    except (ssl.SSLError, OSError, ConnectionError):
        pass
    finally:
        try: sock.close()
        except Exception: pass

def main():
    global conn_count
    ctx = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    ctx.load_cert_chain(CERT, KEY); ctx.set_alpn_protocols(["h2"])
    ls = socket.socket(); ls.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    ls.bind(("127.0.0.1", PORT)); ls.listen(128)
    print("h2 listening", PORT, flush=True)
    while True:
        s, _ = ls.accept()
        with lock: conn_count += 1
        print("accept", conn_count, flush=True)
        try:
            ss = ctx.wrap_socket(s, server_side=True)
        except Exception as e:
            print("tls fail", e, flush=True); continue
        print("alpn", ss.selected_alpn_protocol(), flush=True)
        threading.Thread(target=handle, args=(ss,), daemon=True).start()

main()
