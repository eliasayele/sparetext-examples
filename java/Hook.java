// Receives signed webhooks on :3000/hooks/sparetext and prints each event. Java 17 or newer, no packages:
//   SPARETEXT_WEBHOOK_SECRET=whsec_... java Hook.java
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class Hook {
    static final byte[] SECRET = System.getenv("SPARETEXT_WEBHOOK_SECRET").getBytes(StandardCharsets.UTF_8);
    static final Pattern STAMP = Pattern.compile("(?:^|,)t=(\\d+)");
    static final Pattern SIG = Pattern.compile("v1=([0-9a-f]{64})");

    static boolean fromSparetext(byte[] raw, String header) throws Exception {
        if (header == null) return false;
        var t = STAMP.matcher(header);
        if (!t.find() || Math.abs(System.currentTimeMillis() / 1000 - Long.parseLong(t.group(1))) > 300) {
            return false; // missing, or more than five minutes off: maybe a replayed request
        }
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(SECRET, "HmacSHA256"));
        mac.update((t.group(1) + ".").getBytes(StandardCharsets.UTF_8));
        byte[] want = HexFormat.of().formatHex(mac.doFinal(raw)).getBytes(StandardCharsets.UTF_8);
        var sig = SIG.matcher(header);
        while (sig.find()) {
            if (MessageDigest.isEqual(want, sig.group(1).getBytes(StandardCharsets.UTF_8))) return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(3000), 0);
        server.createContext("/hooks/sparetext", exchange -> {
            try (exchange) {
                byte[] raw = exchange.getRequestBody().readAllBytes(); // the bytes exactly as they arrived
                boolean ok = "POST".equals(exchange.getRequestMethod())
                    && fromSparetext(raw, exchange.getRequestHeaders().getFirst("X-Sparetext-Signature"));
                if (ok) System.out.println(new String(raw, StandardCharsets.UTF_8));
                exchange.sendResponseHeaders(ok ? 200 : 401, -1);
            } catch (Exception e) {
                exchange.sendResponseHeaders(500, -1);
            }
        });
        server.start();
    }
}
