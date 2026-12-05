// StatusByUserTraceId - گزارش تحویل با شناسه خودتان.
//
// پس از timeout، پیش از ارسال دوباره، ثبت شدن پیام را اینجا بررسی کنید.
// کد ۸ یعنی شناسه یافت نشد؛ ۰، ۱، ۲، ۳ و ۱۰ را بعداً دوباره استعلام کنید.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v4/status-by-user-trace-id.java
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
import java.util.Set;

public class StatusByUserTraceId {
    static final Set<Integer> PENDING = Set.of(0, 1, 2, 3, 10);

    public static void main(String[] args) throws Exception {
        JsonArray ids = new JsonArray();
        ids.add("1001");
        ids.add("1002");

        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.add("userTraceIds", ids);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/StatusByUserTraceId"))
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
            if (message.get("statusCode").getAsInt() == 8) {
                System.out.println(message.get("userTraceId") + ": ثبت نشده");
                return;
            }

            String again = PENDING.contains(message.get("statusCode").getAsInt()) ? " (بعداً دوباره بپرسید)" : "";
            System.out.printf("%s: %s%s%n", message.get("userTraceId"), message.get("status").getAsString(), again);
            if (!message.get("rejectionReason").isJsonNull()) {
                System.out.println("دلیل رد: " + message.get("rejectionReason").getAsString());
            }
        });
    }
}
// docs:end
