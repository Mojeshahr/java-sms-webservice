// campaign/draft/finalize - نهایی‌سازی پیش‌نویس.
//
// این متد ارسال را نهایی می‌کند؛ برخلاف submit، خطا پیش‌نویس را حذف نمی‌کند.
// campaignId را از پاسخ ساخت پیش‌نویس بگیرید و ابتدا هزینه و issues را بررسی کنید.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... PAYAM_RESAN_CAMPAIGN_ID=... java -cp lib/gson.jar examples/v4/campaign-draft-finalize.java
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

public class CampaignDraftFinalize {
    public static void main(String[] args) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("campaignId", System.getenv("PAYAM_RESAN_CAMPAIGN_ID"));

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/campaign/draft/finalize"))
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
        System.out.println("کمپین: " + result.get("campaignId"));
        System.out.printf("وضعیت: %s — %s%n", result.get("status"), result.get("statusTitle").getAsString());
        // خالی بودن زمان پاسخ را به معنی ارسال فوری نگیرید؛ وضعیت را هم بررسی کنید.
        String scheduled = result.get("scheduledAt").isJsonNull()
                ? "در پاسخ مشخص نشده" : result.get("scheduledAt").getAsString();
        System.out.println("زمان ارسال: " + scheduled);
    }
}
// docs:end
