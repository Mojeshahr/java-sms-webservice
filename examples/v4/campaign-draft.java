// campaign/draft - ساخت پیش‌نویس و برآورد هزینه.
//
// این متد چیزی ارسال نمی‌کند؛ برای ارسال باید پیش‌نویس را نهایی کنید.
// canAfford و readyToSubmit و issues را پیش از نهایی‌سازی بررسی کنید.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... PAYAM_RESAN_SENDER=... java -cp lib/gson.jar examples/v4/campaign-draft.java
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

public class CampaignDraft {
    public static void main(String[] args) throws Exception {
        JsonArray recipients = new JsonArray();
        recipients.add(9121112222L);

        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("title", "کمپین نمونه");
        payload.addProperty("note", "نمونه اتصال Java");
        payload.addProperty("sender", Long.parseLong(System.getenv("PAYAM_RESAN_SENDER")));
        payload.addProperty("text", "سفارش شما ثبت شد.");
        // زمان محلی تهران، بدون Z یا offset؛ null یعنی ارسال فوری.
        payload.addProperty("sendTime", (String) null);
        payload.add("recipients", recipients);
        payload.add("phoneBookGroupIds", new JsonArray());

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/campaign/draft"))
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
        System.out.printf("گیرندگان: %s، حذف‌شده: %s%n", result.get("totalRecipients"), result.get("excludedCount"));
        System.out.printf("اعتبار لازم: %s، اعتبار فعلی: %s ریال%n", result.get("requiredCredit"), result.get("currentCredit"));
        System.out.println("اعتبار کافی: " + (result.get("canAfford").getAsBoolean() ? "بله" : "خیر"));
        System.out.println("آماده ثبت: " + (result.get("readyToSubmit").getAsBoolean() ? "بله" : "خیر"));
        result.getAsJsonArray("issues").forEach(issue -> System.out.println("نیاز به بررسی: " + issue.getAsString()));
    }
}
// docs:end
