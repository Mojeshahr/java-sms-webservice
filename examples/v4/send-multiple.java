// SendMultiple - متن و خط فرستنده جدا برای هر گیرنده.
//
// برای پیام‌های شخصی‌سازی‌شده که یک متن مشترک ندارند.
// این متد در sandbox ارائه نمی‌شود؛ فقط روی سرور عملیاتی در دسترس است.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... PAYAM_RESAN_SENDER=... java -cp lib/gson.jar examples/v4/send-multiple.java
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

public class SendMultiple {
    public static void main(String[] args) throws Exception {
        long sender = Long.parseLong(System.getenv("PAYAM_RESAN_SENDER"));

        JsonArray recipients = new JsonArray();
        recipients.add(recipient(sender, 9121112222L, "آقای محمدی، سفارش شما ارسال شد.", "1001"));
        recipients.add(recipient(sender, 9121113333L, "خانم رضایی، سفارش شما ارسال شد.", "1002"));

        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.add("recipients", recipients);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendMultiple"))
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
        });
    }

    static JsonObject recipient(long sender, long destination, String text, String userTraceId) {
        JsonObject one = new JsonObject();
        one.addProperty("sender", sender);
        one.addProperty("destination", destination);
        one.addProperty("text", text);
        one.addProperty("userTraceId", userTraceId);
        return one;
    }
}
// docs:end
