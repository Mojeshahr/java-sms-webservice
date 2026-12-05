// GetInbox - پیامک‌هایی که کاربران به خطوط حساب شما فرستاده‌اند.
//
// این یک استعلام است، نه webhook: سامانه چیزی به سرور شما نمی‌فرستد و باید
// خودتان دوره‌ای صدایش بزنید. فاصله را کمتر از چند دقیقه نگذارید، وگرنه به
// خطای ۲۰ می‌خورید.
//
// هر فراخوانی کل صندوق را می‌خواند و پیام‌های برگشتی را برای همیشه حذف می‌کند.
// پیام‌ها را در کار زمان‌بندی‌شده مستقیم در پایگاه داده ذخیره کنید.
//
// جز Gson به چیزی وابسته نیست. جاوا در کتابخانه استاندارد پارسر JSON ندارد و
// این تنها زبانی است که نمونه‌هایش یک وابستگی می‌خواهند.
//
//   ./lib/get-gson.sh
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v3/get-inbox.java

// docs:start
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GetInbox {
    public static void main(String[] args) throws Exception {
        JsonObject payload = new JsonObject();
        payload.addProperty("ApiKey", System.getenv("PAYAM_RESAN_API_KEY"));

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/api/V3/GetInbox"))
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

        if (!response.has("Success") || !response.get("Success").isJsonPrimitive()
                || !response.getAsJsonPrimitive("Success").isBoolean()) {
            System.err.println("ساختار پاسخ وب‌سرویس معتبر نیست.");
            System.exit(1);
        }

        if (!response.get("Success").getAsBoolean()) {
            System.err.printf("ناموفق. کد %s: %s%n", response.get("ErrorCode"), response.get("Error"));
            System.exit(1);
        }

        response.getAsJsonArray("Result").forEach(item -> {
            JsonObject sms = item.getAsJsonObject();
            String time = sms.get("Time").isJsonNull() ? "" : sms.get("Time").getAsString();
            String text = sms.get("Text").isJsonNull() ? "" : sms.get("Text").getAsString();
            // نام فیلد فرستنده در خود سرویس Form است، نه From. دنبال From نگردید.
            System.out.printf("%s  %s -> %s: %s%n",
                    time, sms.get("Form"), sms.get("To"), text);
        });
    }
}
// docs:end
