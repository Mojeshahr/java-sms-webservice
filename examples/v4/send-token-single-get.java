// SendTokenSingle - ارسال قالب با GET.
//
// در query نام پارامترها P1 تا P10 است، نه p1 تا p10.
// در محیط عملیاتی POST را ترجیح بدهید تا کلید و کد در نشانی ثبت نشوند.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v4/send-token-single-get.java
//

// docs:start
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class SendTokenSingleGet {
    public static void main(String[] args) throws Exception {
        String query = "ApiKey=" + encode(System.getenv("PAYAM_RESAN_API_KEY"))
                + "&TemplateKey=" + encode(System.getenv().getOrDefault("PAYAM_RESAN_TEMPLATE_KEY", "verifycode"))
                + "&Destination=" + encode("9121112222")
                + "&P1=" + encode("123456");

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/SendTokenSingle?" + query))
                .header("source-app", "fsc-java")
                .timeout(Duration.ofSeconds(30))
                .GET()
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

    static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
// docs:end
