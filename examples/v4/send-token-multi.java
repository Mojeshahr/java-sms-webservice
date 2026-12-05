// SendTokenMulti - یک قالب، چند گیرنده.
//
// پارامترها به ترتیب شماره جای‌گاه {1} و {2} و ... قرار می‌گیرند.
// این متد حتی برای یک گیرنده هم userTraceId می‌پذیرد؛ مجوز OTP لازم است.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v4/send-token-multi.java
//

// docs:start
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class SendTokenMulti {
    public static void main(String[] args) throws Exception {
        JsonArray recipients = new JsonArray();
        recipients.add(recipient(9121112222L, "1001", "123456"));
        recipients.add(recipient(9121113333L, "1002", "654321"));

        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("templateKey", System.getenv().getOrDefault("PAYAM_RESAN_TEMPLATE_KEY", "verifycode"));
        payload.add("recipients", recipients);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendTokenMulti"))
                .header("Content-Type", "application/json; charset=utf-8")
                .header("source-app", "fsc-java")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        String raw = http.send(request, HttpResponse.BodyHandlers.ofString()).body();
        JsonElement document = JsonParser.parseString(raw);
        if (!document.isJsonObject()) {
            System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.");
            System.exit(1);
        }
        JsonObject response = document.getAsJsonObject();

        if (!response.has("success") || !response.get("success").isJsonPrimitive()
                || !response.getAsJsonPrimitive("success").isBoolean()
                || !response.has("errorCode") || !response.has("error")
                || !response.has("moreInfo") || !response.has("result")) {
            System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.");
            System.exit(1);
        }

        if (!response.get("success").getAsBoolean()) {
            if (!response.get("moreInfo").isJsonNull()) {
                System.err.println("جزئیات: " + response.get("moreInfo").getAsString());
            }
            System.err.printf("ناموفق. کد %s: %s%n", response.get("errorCode"), response.get("error"));
            System.exit(1);
        }

        if (!response.get("result").isJsonArray()) {
            System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.");
            System.exit(1);
        }

        response.getAsJsonArray("result").forEach(item -> {
            JsonObject message = item.getAsJsonObject();
            System.out.printf("%s => شناسه %s%n", message.get("userTraceId"), message.get("id"));
            System.out.printf("پارت: %s، هزینه: %s ریال%n", message.get("parts"), message.get("credit"));
            System.out.printf("خط: %s، متن نهایی: %s%n",
                    message.get("sender"), message.get("finalText").getAsString());
        });
    }

    static JsonObject recipient(long destination, String userTraceId, String... parameters) {
        JsonArray values = new JsonArray();
        for (String value : parameters) {
            values.add(value);
        }

        JsonObject one = new JsonObject();
        one.addProperty("destination", destination);
        one.addProperty("userTraceId", userTraceId);
        one.add("parameters", values);
        return one;
    }
}
// docs:end
