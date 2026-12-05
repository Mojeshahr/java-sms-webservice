// campaign/recipients - گیرندگان و وضعیت هر کدام.
//
// پس از recipientsSeeded برابر true در campaign/get این متد را اجرا کنید.
// وضعیت گیرنده کمپین با StatusById فرق دارد؛ null یعنی هنوز ارسال نشده است.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... PAYAM_RESAN_CAMPAIGN_ID=... java -cp lib/gson.jar examples/v4/campaign-recipients.java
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

public class CampaignRecipients {
    public static void main(String[] args) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("campaignId", System.getenv("PAYAM_RESAN_CAMPAIGN_ID"));
        payload.addProperty("page", 1);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/campaign/recipients"))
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

        if (!response.get("result").isJsonObject()) {
            System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.");
            System.exit(1);
        }

        JsonObject result = response.getAsJsonObject("result");
        System.out.printf("صفحه %s از %s، کل: %s%n", result.get("page"), result.get("totalPages"), result.get("totalCount"));
        result.getAsJsonArray("items").forEach(item -> {
            JsonObject recipient = item.getAsJsonObject();
            String status = recipient.get("status").isJsonNull() ? "هنوز ارسال نشده" : recipient.get("status").getAsString();
            System.out.printf("%s: %s — %s، %s ریال%n", recipient.get("mobile"), status,
                    recipient.get("statusTitle").getAsString(), recipient.get("reducedCredit"));
            String sentAt = recipient.get("sentAt").isJsonNull() ? "ثبت نشده" : recipient.get("sentAt").getAsString();
            System.out.println("زمان ارسال: " + sentAt);
        });
        // برای صفحه بعد page را زیاد کنید؛ از totalPages جلوتر نروید.
    }
}
// docs:end
