# Working with this repository

You are looking at runnable Java examples for the **Payam Resan** SMS web
service (`www.payam-resan.com`), an Iranian SMS provider. **V4 is the recommended
and primary version for new integrations.** V3 remains available for compatibility
and reference.

Copy the V4 example that matches the method, adapt it, and keep the rules below.
Use the V3 compatibility reference only when working on an existing V3 integration.

## Documentation version priority

Lead documentation, quick starts, method selection, request examples and
implementation guidance with V4. Use V4 endpoints, field names and examples in
general sections. Keep V3-specific guidance in clearly labeled compatibility
sections after the V4 material. Both READMEs must retain complete, separate method
tables for all 26 V4 operations and all 13 V3 operations, with V4 first.
Keep their section order and coverage aligned.

## Start here

```bash
bash lib/get-gson.sh
export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
java -cp lib/gson.jar examples/v4/get-account-info.java
```

[get-account-info.java](examples/v4/get-account-info.java) sends nothing and
spends no credit. Run it first to check the production key and connection.

Java 11 or newer: that is where both `java.net.http.HttpClient` and single-file
source mode arrived.

## Rule 1: the file name and the class name differ on purpose

[send-bulk.java](examples/v4/send-bulk.java) contains `public class SendBulk`.
A hyphen is not legal in a Java class name, and the file name is a contract with
the documentation site, so the two deliberately disagree. This works because
the examples run in **single-file source mode**:

```bash
java -cp lib/gson.jar examples/v4/send-bulk.java
```

There is no `javac` step and no `.class` file. Do not rename the repository files.
When copying an example into a real project, rename it to match its public class.

## Rule 2: exactly one dependency

The JDK has no JSON parser. The examples use Gson for JSON and the standard
`java.net.http.HttpClient` for HTTP. Keep that implementation pattern: no other
HTTP client, logging framework or build tool belongs in these examples.

If the user's project already has Jackson, keep the request fields and response
validation and swap only the parsing. In V4 the success field is `success`.

## Rule 3: validate the V4 response envelope

Every V4 operation documents HTTP `200`, `429` and `default` responses. HTTP
`200` alone does not prove success; HTTP errors may lack the normal JSON envelope.
Validate the parsed root and boolean `success` before reading fields:

```java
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
    System.err.printf("ناموفق. کد %s: %s%n", response.get("errorCode"), response.get("error"));
    System.exit(1);
}
```

On failure, display non-null `moreInfo` when present. On success, check whether
`result` is an object or array as required by the method before reading it.
`errorCode` and `error` are null on success.

Transport and IO problems escape as an exception from
`main(String[] args) throws Exception`; service rejection uses `System.exit(1)`.

## Rule 4: phone numbers are long; V4 ids are strings

`9121112222` overflows `int`, so phone numbers and sender lines use `long`.
Message, tracking, group and campaign ids in V4 are strings. Keep them as strings
throughout, including the `ids` and `userTraceIds` arrays in status requests:

```java
recipients.add(recipient(9121112222L, "1001"));
payload.addProperty("sender", Long.parseLong(System.getenv("PAYAM_RESAN_SENDER")));
```

Print ids as raw `JsonElement` values or strings; never use `getAsInt()` for an
id or phone number. Integer conversions are appropriate for status codes.

## Rule 5: the key never leaves the server

Read `System.getenv("PAYAM_RESAN_API_KEY")`. Never compile a key into a jar:
a string in a class file is trivially extracted. Android calls also belong on
the backend; see [kotlin-sms-webservice](https://github.com/Mojeshahr/kotlin-sms-webservice).

Prefer POST for the two single-template methods. Their GET variants put the key
and template values in the URL. Both `Send` and `SendBulk` use POST in V4.
All requests carry the `source-app: fsc-java` HTTP header; it does not replace
the API key.

## Rule 6: pick the right V4 method

| The user wants | Use | File |
|---|---|---|
| one text to many people | `Send` or `SendBulk` | [send-bulk.java](examples/v4/send-bulk.java) |
| a different text per person | `SendMultiple` | [send-multiple.java](examples/v4/send-multiple.java) |
| a 4–8 digit SMS code without a dedicated template | `SendOtp` | [send-otp.java](examples/v4/send-otp.java) |
| a code read by voice, including to a landline | `SendVoiceOtp` | [send-voice-otp.java](examples/v4/send-voice-otp.java) |
| an approved template to one number | `SendTokenSingle` | [send-token-single.java](examples/v4/send-token-single.java) |
| a template with semicolon parameters | `SendTokenSingleConcatParam` | [send-token-single-concat-param.java](examples/v4/send-token-single-concat-param.java) |
| a template with a trace id for each recipient | `SendTokenMulti` | [send-token-multi.java](examples/v4/send-token-multi.java) |
| delivery status | `StatusByUserTraceId` | [status-by-user-trace-id.java](examples/v4/status-by-user-trace-id.java) |
| balance and sender lines | `GetAccountInfo` | [get-account-info.java](examples/v4/get-account-info.java) |
| the account's templates | `GetToken` | [get-token.java](examples/v4/get-token.java) |

V4 `Send` and `SendBulk` share request and response schemas; the contract does
not document a behavioral distinction beyond the endpoint paths. Use the full
V4 method tables in [README.en.md](README.en.md) and [README.md](README.md) for
phonebook and campaign operations.

Template status values are `1` pending, `2` approved, `3` rejected and `4`
permanently rejected. `GetToken` lists templates; it does not issue login tokens.
Template sending takes its sender line from the template.

## Rule 7: encode the query exactly once

The GET examples use `URLEncoder.encode(value, StandardCharsets.UTF_8)` in a
local helper. Encoding values beforehand as well corrupts the received text.
V4 template query fields are `ApiKey`, `TemplateKey`, `Destination` and
`P1`–`P10` or `P`. POST uses `apiKey`, `templateKey`, `destination` and
`p1`–`p10` or `p`, with `Content-Type: application/json; charset=utf-8`.

## Rule 8: normalize phone numbers

Use `9121112222` or `989121112222` for mobile destinations. Normalize user input
such as `09121112222` or `+989121112222` before sending. `SendVoiceOtp` also
accepts landlines. Do not transfer V3's recipient ceiling to V4 without a
V4-specific contract constraint.

## Rule 9: use a V4 userTraceId where supported

Use a string containing your own database id. After an uncertain outcome,
check `StatusByUserTraceId` before resending to avoid duplicates.

`SendTokenSingle` and `SendTokenSingleConcatParam` have no tracking-id input.
For template sending with a trace id, use `SendTokenMulti`, even for one recipient.

## Rule 10: keep HTTP throttling separate from V4 API errors

HTTP `429` is request throttling. V4 API error `20` (`OtpApiLimitReached`) means
the account's separate daily/nightly OTP quota is exhausted. It is not V3's
`TooManyRequests` error. Consult the V4 error table for V4 behavior; do not copy
V3 retry policies into V4 by default. Check registration after an unclear send
outcome before resending.

## Rule 11: delivery status is a poll

V4 `statusCode` values `0`, `1`, `2`, `3` and `10` are pending; query again later
with a few minutes between polls. Branch on `statusCode`, never on the Persian
`status` text. Campaign recipient statuses have a separate code table and must
not be interpreted as delivery status codes.

## Rule 12: store inbox messages in a background job

V4 `GetInbox` returns unread messages and marks returned messages as read.
Persist them immediately. Run the operation in a scheduled job, rather than
on every servlet or controller request. The V4 sender field is `from`.

## Testing V4 without spending credit

Copy the example and replace the prefix `https://www.payam-resan.com/uapi/v4`
with `https://www.payam-resan.com/uapi/v4/sandbox`, preserving the method path.
No message is sent and no credit is spent. `SendMultiple` is production-only;
HTTP `404` or `405` is not a passing sandbox test. Validate the response envelope.
Sandbox checks do not establish production key validity, permissions or delivery.

## V3 compatibility reference

Keep [examples/v3/](examples/v3/) available for existing integrations. Apply
these V3 rules only within that version:

- V3 POST credentials use `ApiKey`; responses use `Success`, `ErrorCode`,
  `Error` and `Result`. Check that `Success` exists and is a boolean. All
  operations document HTTP `200`, `429` and `default`; errors may lack the
  normal envelope. A missing path can return only `Message`.
- V3 phone numbers, message ids and tracking ids are `long`, with `L` suffixes
  on large literals. Print raw `JsonElement` ids rather than calling `getAsInt()`.
- For a connection check, use [account-info.java](examples/v3/account-info.java).
  `AccountInfo` sends nothing, spends no credit and works on an empty balance.
- `Send` uses GET in V3. Prefer `SendBulk` for production sending to keep the key
  out of the URL and provide `UserTraceId` per recipient. The single-template
  GET methods also expose the key and template values in the URL.
- V3 OTP normally uses an approved template through `SendTokenSingle`.
  [token-list.java](examples/v3/token-list.java) lists templates: `Status` `1`
  means pending, `2` approved and sendable, and `3` rejected.
- V3 `SendTokenSingleConcatParam` uses a semicolon-separated `p` string in both
  GET and POST. Other single-template parameters are `p1` through `p10`.
- Mobile numbers have no leading zero. An invalid destination causes error `13`.
  `SendBulk`, `SendMultiple` and `SendTokenMulti` accept at most 99 recipients.
- Send a numeric `UserTraceId` where supported. After a timeout, error `100` or
  an unknown error, check `StatusByUserTraceId` before resending. `StatusCode`
  `8` means the id is not in the account, so it is safe to send again.
- V3 `SendTokenSingle` has no trace-id input and returns a null `UserTraceId`.
  `SendTokenSingleConcatParam` also has no trace-id input; its response field
  is nullable and determined by the service. Use `SendTokenMulti` for tracking.
- V3 error codes `1`, `2`, `3`, `6`, `8`, `9`, `10`, `11`, `12`, `13`, `14`
  and `19` need their cause fixed before retrying. `19` is an empty balance;
  `10` is an IP outside the allowlist. Blind retries can hit error `20`,
  which means too many requests in V3.
- V3 delivery codes `0`, `1`, `2`, `3` and `10` remain in flight. Query again
  later, no more often than every few minutes; other codes are final. Use
  `StatusCode`, never the Persian `Status` text.
- Each V3 `GetInbox` call returns the entire current inbox and permanently
  removes returned messages. Store them in a scheduled job. The sender field
  is `Form`, not `From`.
- V3 sandbox uses `https://www.payam-resan.com/api/V3SandBox`. It sends nothing
  and spends no credit. `TokenList` returns synthetic templates there. The
  sandbox accepts any key, has credit `1234567` and invented sender lines;
  success does not prove the production key works.

## Where the authoritative answers are

- Method reference and error tables: <https://docs.payam-resan.com>
- Machine-readable OpenAPI: <https://github.com/Mojeshahr/sms-webservice-spec>

Read the specification for the version being implemented. If it disagrees with
an example, the spec wins; report the discrepancy rather than guessing.
