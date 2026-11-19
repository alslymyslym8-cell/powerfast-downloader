// THROWAWAY SPIKE CODE (D-076). Verifies a downloaded file byte-for-byte via SHA-256 against the generator.
import java.io.*; import java.nio.*; import java.nio.channels.*; import java.nio.file.*; import java.security.*;
public class Verify {
    public static void main(String[] a) throws Exception {
        Path p = Path.of(a[0]); String et = a[1].replace("\"", ""); FaultServer.SEED = Long.parseLong(a[2]);
        long ver = Long.parseLong(et.substring(1, et.indexOf('-'))); long size = Long.parseLong(et.substring(et.indexOf('-') + 1));
        MessageDigest exp = MessageDigest.getInstance("SHA-256"), act = MessageDigest.getInstance("SHA-256");
        byte[] g = new byte[1 << 20]; ByteBuffer bb = ByteBuffer.allocate(1 << 20);
        long fileLen = Files.size(p); long firstDiff = -1;
        try (FileChannel c = FileChannel.open(p)) {
            for (long off = 0; off < size; off += g.length) {
                int n = (int) Math.min(g.length, size - off);
                FaultServer.fill(g, n, off, ver); exp.update(g, 0, n);
                bb.clear(); bb.limit(n); int r = 0; while (r < n) { int k = c.read(bb, off + r); if (k < 0) break; r += k; }
                act.update(bb.array(), 0, r);
                if (firstDiff < 0) for (int i = 0; i < r; i++) if (bb.array()[i] != g[i]) { firstDiff = off + i; break; }
            }
        }
        String e = java.util.HexFormat.of().formatHex(exp.digest()), x = java.util.HexFormat.of().formatHex(act.digest());
        boolean ok = e.equals(x) && fileLen == size;
        System.out.println((ok ? "MATCH" : "MISMATCH") + " expected=" + e + " actual=" + x + " size=" + size + " fileLen=" + fileLen + " firstDiff=" + firstDiff);
        System.exit(ok ? 0 : 3);
    }
}
