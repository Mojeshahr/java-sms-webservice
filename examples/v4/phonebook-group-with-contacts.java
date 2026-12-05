// phonebook/group-with-contacts - ساخت گروه همراه مخاطبان.
//
// شماره نامعتبر کل درخواست را رد می‌کند و شماره تکراری یک بار ذخیره می‌شود.
// تعداد ردیف‌ها، تعداد درج‌شده و خطاهای ردیف‌ها را هم بررسی کنید.
//
// تنها وابستگی Gson است؛ HTTP با کتابخانه استاندارد جاوا انجام می‌شود.
//
//   PAYAM_RESAN_API_KEY=... java -cp lib/gson.jar examples/v4/phonebook-group-with-contacts.java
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

public class PhonebookGroupWithContacts {
    public static void main(String[] args) throws Exception {
        JsonObject contact = new JsonObject();
        contact.addProperty("mobile", 9121112222L);
        contact.addProperty("firstName", "علی");
        contact.addProperty("lastName", "احمدی");
        JsonArray contacts = new JsonArray();
        contacts.add(contact);

        JsonObject payload = new JsonObject();
        payload.addProperty("apiKey", System.getenv("PAYAM_RESAN_API_KEY"));
        payload.addProperty("name", "مشتریان نمونه");
        payload.add("contacts", contacts);

        HttpClient http = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.payam-resan.com/uapi/v4/phonebook/group-with-contacts"))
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
        System.out.println("شناسه گروه: " + result.get("groupId"));
        System.out.printf("ردیف‌ها: %s، درج‌شده: %s%n", result.get("totalRows"), result.get("inserted"));
        result.getAsJsonArray("errors").forEach(item -> {
            JsonObject row = item.getAsJsonObject();
            System.out.printf("ردیف %s: %s%n", row.get("index"), row.get("title").getAsString());
            row.getAsJsonArray("problems").forEach(problem -> System.out.println(problem.getAsString()));
        });
        if (result.getAsJsonArray("errors").size() > 0) {
            System.exit(1);
        }
    }
}
// docs:end
