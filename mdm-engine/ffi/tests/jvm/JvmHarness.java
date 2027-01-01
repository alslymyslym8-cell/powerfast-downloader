// Not part of any build. Loads this computer's build of libpfmdm.so in a JVM and calls the app's own
// MdmNative class, to check the JNI names and arguments:
//   (cd upstream && CARGO_TARGET_DIR=/tmp/pfmdm-host-target cargo build -p pfmdm)
//   javac -cp <MdmNative classes>:<kotlin-stdlib.jar> -d out JvmHarness.java
//   java -Djava.library.path=/tmp/pfmdm-host-target/debug -cp out:<classes>:<kotlin-stdlib.jar> JvmHarness <an empty folder>
import com.powerfast.mdmengine.MdmNative;
import java.io.*;
import java.net.*;
import java.nio.file.*;

/** Loads libpfmdm.so (this computer's build) in a JVM and calls the app's own MdmNative class. */
public class JvmHarness {
    static String ask(Path data, String fields) throws Exception {
        String json = new String(Files.readAllBytes(data.resolve("ipc.json")), "UTF-8");
        int port = Integer.parseInt(json.replaceAll(".*\"port\":(\\d+).*", "$1"));
        String token = json.replaceAll(".*\"token\":\"([^\"]+)\".*", "$1");
        try (Socket s = new Socket(InetAddress.getLoopbackAddress(), port)) {
            s.setSoTimeout(20000);
            s.getOutputStream().write(("{" + fields + ",\"token\":\"" + token + "\"}\n").getBytes("UTF-8"));
            s.getOutputStream().flush();
            return new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8")).readLine();
        }
    }
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]);
        Path data = root.resolve("files/mdm"), downloads = root.resolve("downloads"), cache = root.resolve("cache");
        System.out.println("available = " + MdmNative.INSTANCE.getAvailable());
        System.out.println("start(relative) = " + MdmNative.INSTANCE.start("x", downloads.toString(), cache.toString()));
        long t = System.nanoTime();
        int code = MdmNative.INSTANCE.start(data.toString(), downloads.toString(), cache.toString());
        System.out.println("start = " + code + " in " + (System.nanoTime() - t) / 1000000 + " ms");
        System.out.println("start again = " + MdmNative.INSTANCE.start(data.toString(), downloads.toString(), cache.toString()));
        for (int i = 0; i < 600 && !Files.exists(data.resolve("ipc.json")); i++) Thread.sleep(50);
        System.out.println("ipc.json: " + new String(Files.readAllBytes(data.resolve("ipc.json")), "UTF-8").replaceAll("\"token\":\"[^\"]+\"", "\"token\":\"<hidden>\""));
        System.out.println("list (api off): " + ask(data, "\"query\":\"list\""));
        System.out.println("api on: " + ask(data, "\"api\":true"));
        String list = ask(data, "\"query\":\"list\"");
        System.out.println("list: " + list.substring(0, Math.min(140, list.length())) + "...");
        t = System.nanoTime();
        MdmNative.INSTANCE.stop();
        System.out.println("stop returned in " + (System.nanoTime() - t) / 1000000 + " ms; ipc.json exists = " + Files.exists(data.resolve("ipc.json")) + "; downloads.json exists = " + Files.exists(data.resolve("downloads.json")));
        MdmNative.INSTANCE.stop();
        System.out.println("second stop returned");
    }
}
