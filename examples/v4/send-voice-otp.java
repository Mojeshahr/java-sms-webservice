// SendVoiceOtp - خواندن کد با تماس صوتی.
//
// شماره ثابت هم پذیرفته می‌شود. repeat برابر true کد را دوباره می‌خواند
// و هزینه تماس بیشتر می‌شود؛ parts در پاسخ تعداد پالس قابل پرداخت است.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v4/send-voice-otp.java
//

// docs:start
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class SendVoiceOtp {
    public static void main(String[] args) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("destination", 9121112222L);
        payload.addProperty("code", "123456");
        payload.addProperty("userTraceId", "1001");
        payload.addProperty("repeat", false);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendVoiceOtp"))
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
}
// docs:end
