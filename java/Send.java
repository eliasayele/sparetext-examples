// Sends one text from your own phone. Java 17 or newer, no packages:
//   SPARETEXT_API_KEY=spt_live_... java Send.java +12025550123 "Your order is ready for pickup."
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Send {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            System.err.println("usage: java Send.java +12025550123 \"Your order is ready for pickup.\"");
            System.exit(1);
        }
        String server = System.getenv().getOrDefault("SPARETEXT_SERVER", "https://sparetext.dev");
        String json = "{\"to\": " + quote(args[0]) + ", \"text\": " + quote(args[1]) + "}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(server + "/api/v1/messages"))
            .header("x-api-key", System.getenv("SPARETEXT_API_KEY"))
            .header("content-type", "application/json")
            .timeout(Duration.ofSeconds(15))
            .POST(HttpRequest.BodyPublishers.ofString(json))
            .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
            .send(request, HttpResponse.BodyHandlers.ofString());
        System.out.println(response.statusCode() + " " + response.body());
        if (response.statusCode() >= 400) System.exit(1);
    }

    /** A JSON string, so quotes and line breaks in the text arrive as they are. */
    static String quote(String s) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') out.append('\\').append(c);
            else if (c < 0x20) out.append(String.format("\\u%04x", (int) c));
            else out.append(c);
        }
        return out.append('"').toString();
    }
}
