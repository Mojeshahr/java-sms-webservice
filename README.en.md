<div align="center">

<a href="https://payam-resan.com">
  <img src=".github/assets/logo.svg" width="64" height="64" alt="Payam Resan">
</a>

<h1>Java examples for the Payam Resan SMS web service</h1>

Talk to the <a href="https://payam-resan.com"><b>Payam Resan SMS panel</b></a> from Java<br>
One runnable file per API method<br>
<b>V4 is recommended for new integrations.</b> V3 is retained for compatibility and reference.

[![API](https://img.shields.io/badge/API-V4%20%26%20V3-0a7cbd)](https://payam-resan.com)
[![Java](https://img.shields.io/badge/Java-11%2B-f89820)](https://adoptium.net)
[![Dependency](https://img.shields.io/badge/dependency-gson-2ea44f)](https://github.com/google/gson)
[![License](https://img.shields.io/badge/license-MIT-6e7781)](LICENSE)

<a href="README.md">فارسی</a> · <b>English</b>

</div>

<sub>Looking for another language? The same examples exist for the others at
[github.com/Mojeshahr](https://github.com/Mojeshahr).</sub>

---

## Quick start (V4)

```bash
git clone https://github.com/Mojeshahr/java-sms-webservice.git
cd java-sms-webservice

bash lib/get-gson.sh

export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
export PAYAM_RESAN_SENDER='30004040'

java -cp lib/gson.jar examples/v4/get-account-info.java
```

Start with [get-account-info.java](examples/v4/get-account-info.java). It sends
nothing and spends no credit. A successful production response verifies your
key and connection. Java 11 or later is required.

For the V3 method inventory and version-specific behavior, see the
[V3 compatibility reference](#v3-compatibility-reference).

## Why one dependency

The examples for every other language in this organisation have none. Java is
the exception for one reason: **the JDK ships no JSON parser**. HTTP is fine,
`java.net.http` has been in the platform since Java 11, but reading the response
without a library means picking JSON apart with string handling, which is the
wrong thing to teach and worse to copy.

So one small jar, Gson, fetched by `lib/get-gson.sh`. In a real project you
would declare it in Maven or Gradle instead of running that script.

## Before sending anything real

Copy a V4 example and replace the URL prefix
`https://www.payam-resan.com/uapi/v4` with
`https://www.payam-resan.com/uapi/v4/sandbox`, keeping the method path.
The sandbox sends no real messages and spends no credit. `SendMultiple` is
production-only. Sandbox checks do not verify production credentials,
permissions or delivery.

## Which V4 method do I want

| If you want to… | Use |
|---|---|
| send one text to several recipients with tracking ids | `Send` or `SendBulk` |
| send a different text to each recipient | `SendMultiple` |
| send a 4–8 digit SMS code without a dedicated template | `SendOtp` |
| read a 4–8 digit code by voice | `SendVoiceOtp` |
| send an approved template to one recipient | `SendTokenSingle` |
| send a template with semicolon-separated values | `SendTokenSingleConcatParam` |
| send a template with a tracking id for each recipient | `SendTokenMulti` |
| check delivery with your own tracking ids | `StatusByUserTraceId` |
| manage phonebook groups and contacts | `phonebook/*` methods |
| estimate costs, submit or report on a campaign | `campaign/*` methods |

---

## V4 examples (recommended)

The 26 standalone examples in [examples/v4/](examples/v4/) cover all V4
operations in the [API reference](https://docs.payam-resan.com).
Use these examples for new integrations. Each V4 example hardcodes the production
base URL `https://www.payam-resan.com/uapi/v4`, without a trailing slash.
After exporting your environment variables as above, check your key and connection
with this read-only operation before sending:

```bash
java -cp lib/gson.jar examples/v4/get-account-info.java
```

For template operations, set `PAYAM_RESAN_TEMPLATE_KEY` to an approved template key
from `GetToken`. Set `PAYAM_RESAN_GROUP_ID` to an existing phonebook group id for
contact changes, and `PAYAM_RESAN_CAMPAIGN_ID` to a campaign id for finalization or
reports. These optional settings are listed in [.env.example](.env.example).
Adapt each example's sample recipients and values before running it in production;
phonebook operations change account data, and send/finalize/submit operations can
send messages and spend credit.

### The V4 methods

| Example | HTTP and path | What it does |
|---|---|---|
| [get-account-info.java](examples/v4/get-account-info.java) | `POST /GetAccountInfo` | Balance and allowed sender lines |
| [send.java](examples/v4/send.java) | `POST /Send` | One text to recipients with tracking ids |
| [send-bulk.java](examples/v4/send-bulk.java) | `POST /SendBulk` | One text to many recipients |
| [send-multiple.java](examples/v4/send-multiple.java) | `POST /SendMultiple` | A different text per recipient |
| [send-otp.java](examples/v4/send-otp.java) | `POST /SendOtp` | A 4–8 digit SMS code without a dedicated template |
| [send-voice-otp.java](examples/v4/send-voice-otp.java) | `POST /SendVoiceOtp` | A 4–8 digit code by voice; also accepts landlines |
| [send-token-multi.java](examples/v4/send-token-multi.java) | `POST /SendTokenMulti` | One approved template to several recipients |
| [send-token-single.java](examples/v4/send-token-single.java) | `POST /SendTokenSingle` | A template with individual parameters |
| [send-token-single-get.java](examples/v4/send-token-single-get.java) | `GET /SendTokenSingle` | The same, with query parameters |
| [send-token-single-concat-param.java](examples/v4/send-token-single-concat-param.java) | `POST /SendTokenSingleConcatParam` | A template with semicolon-separated parameters |
| [send-token-single-concat-param-get.java](examples/v4/send-token-single-concat-param-get.java) | `GET /SendTokenSingleConcatParam` | The same, with query parameters |
| [get-token.java](examples/v4/get-token.java) | `POST /GetToken` | Templates and approval statuses; does not generate a login token |
| [status-by-id.java](examples/v4/status-by-id.java) | `POST /StatusById` | Delivery status by message ids |
| [status-by-user-trace-id.java](examples/v4/status-by-user-trace-id.java) | `POST /StatusByUserTraceId` | Delivery status by your tracking ids |
| [get-inbox.java](examples/v4/get-inbox.java) | `POST /GetInbox` | Unread messages; returned messages are marked read |
| [phonebook-groups.java](examples/v4/phonebook-groups.java) | `POST /phonebook/groups` | List phonebook groups |
| [phonebook-group.java](examples/v4/phonebook-group.java) | `POST /phonebook/group` | Create a group |
| [phonebook-group-with-contacts.java](examples/v4/phonebook-group-with-contacts.java) | `POST /phonebook/group-with-contacts` | Create a group with contacts |
| [phonebook-contacts.java](examples/v4/phonebook-contacts.java) | `POST /phonebook/contacts` | Add or update group contacts |
| [phonebook-contacts-remove.java](examples/v4/phonebook-contacts-remove.java) | `POST /phonebook/contacts/remove` | Remove group contacts |
| [campaign-draft.java](examples/v4/campaign-draft.java) | `POST /campaign/draft` | Create a draft and cost estimate without sending |
| [campaign-draft-finalize.java](examples/v4/campaign-draft-finalize.java) | `POST /campaign/draft/finalize` | Finalize a draft for sending |
| [campaign-submit.java](examples/v4/campaign-submit.java) | `POST /campaign/submit` | Create and finalize a campaign in one request |
| [campaign-get.java](examples/v4/campaign-get.java) | `POST /campaign/get` | Campaign progress and costs |
| [campaign-search.java](examples/v4/campaign-search.java) | `POST /campaign/search` | Search campaigns, one page at a time |
| [campaign-recipients.java](examples/v4/campaign-recipients.java) | `POST /campaign/recipients` | Campaign recipients and their statuses, one page at a time |

In V4, `Send` and `SendBulk` both use POST and the same `SendBulkRequest` and
response schemas. Both accept multiple recipients with individual tracking ids;
the spec documents no behavioral difference beyond their endpoint paths.
Do not apply V3's GET-versus-POST distinction to V4.

Phonebook contacts are matched by `mobile`. `phonebook/contacts` updates an
existing number's details or adds a new number; replacing the number itself
requires adding the new contact and removing the old one. Check that the addition
succeeded before removing the old contact. `phonebook/groups` returns group
metadata and counts, not contact details; the spec has no contact-list endpoint.

**V4 field names and types matter.** POST JSON uses `apiKey`, `templateKey`,
`destination`, `p1`–`p10` or `p`; the two GET variants use `ApiKey`, `TemplateKey`,
`Destination`, `P1`–`P10` or `P`. Prefer POST to keep secrets out of URLs.
Parse JSON with Gson and validate the response object before reading `success`, `errorCode`,
`error`, `moreInfo` and `result`. HTTP `200` alone does not mean success;
HTTP `429` and other HTTP errors may lack that envelope. API error `20`
(`OtpApiLimitReached`) means the account's separate daily/nightly OTP quota is
exhausted; it is different from HTTP `429` request throttling.

Keep message, tracking, group and campaign ids as strings throughout, including
the `ids` and `userTraceIds` arrays in status requests. Use `userTraceId` where
supported and check `StatusByUserTraceId` after an uncertain outcome before
resending. The two single-template methods have no tracking-id input;
`SendTokenMulti` accepts one for each recipient. Template `status` values are
`1` pending, `2` approved, `3` rejected and `4` permanently rejected. The inbox
sender field is `from` (V3 uses `Form`); persist returned messages in a background
job because `GetInbox` marks them read.

V4 timestamps are Tehran local time (`UTC+03:30`) without `Z` or an offset.
Use `YYYY-MM-DDTHH:mm:ss` with optional fractional seconds for `date-time-local`
fields; inbox `time` uses `yyyy-MM-dd HH:mm:ss`. Campaign `sendTime: null` means
send immediately. A failed draft finalization retains the draft; a failed
`campaign/submit` deletes it. Campaign search and recipients use `page: 1`
through `totalPages`, returning `items` and `totalCount`; the server sets page
size. Wait for `recipientsSeeded: true` before requesting recipients. Campaign
recipient statuses have their own code table, separate from delivery statuses.
Amounts are in rials; `reducedCredit` is deducted credit minus refunded credit.
Campaign `createdAt` is the creation time, not the requested `sendTime`.
Do not infer immediate sending from a missing response `scheduledAt`; check the
campaign status. Completed processing does not mean every recipient received
the message; inspect recipient statuses. Campaign search lists API-created
campaigns, not necessarily all campaigns created in the account panel.

All V4 requests include the `source-app: fsc-java` HTTP header.

### V4 checks without production sends

Copy the selected V4 example and replace the URL prefix
`https://www.payam-resan.com/uapi/v4` with
`https://www.payam-resan.com/uapi/v4/sandbox`, keeping the method path. Export
the environment variables required by that example, then run the copy with
`java -cp lib/gson.jar path/to/example.java`.

The sandbox sends no real messages and spends no credit. `SendMultiple` is not
supported there; HTTP `404` or `405` is not a passing test. Other unsuccessful
HTTP responses or missing/invalid response envelopes are failures. Sandbox
checks do not verify the production key, permissions or delivery.

---

## The file name and the class name differ

The V4 file is [send-bulk.java](examples/v4/send-bulk.java) and the class inside is `SendBulk`. A hyphen is not
legal in a Java class name, and in single-file source mode the launcher does not
require the two to match.

The file name is deliberately the documentation page's slug, so leave it alone.

## Using the V4 examples in your own project

Copy the matching file from [examples/v4/](examples/v4/) into your service,
rename it to match its public class, and adapt its request values. Pull Gson in with Maven or Gradle:

```xml
<dependency>
  <groupId>com.google.code.gson</groupId>
  <artifactId>gson</artifactId>
  <version>2.11.0</version>
</dependency>
```

If your project already uses Jackson, change only the response-reading part; the
V4 request fields, string ids and `success` validation stay the same.

## Key safety

The key is a secret. It does not belong in a code repository, in browser
JavaScript, or in a mobile app bundle. It belongs in an environment variable,
which is where every example here reads it from.

If a key leaks, issue a new one from the panel. A deleted key never comes back.

## V3 compatibility reference

V3 examples remain available for existing integrations and reference. For new
implementations, use the [V4 quick start](#quick-start-v4) and V4 method table above.
The following sections apply specifically to V3.

### V3 connection check

After exporting your API key as shown above, run the read-only account method:

```bash
java -cp lib/gson.jar examples/v3/account-info.java
```

### Choosing a V3 method

| If you want to… | Use |
|---|---|
| just send one message, quickly | `Send` |
| send the same text to several people and track each one | `SendBulk` |
| send a different text to each recipient | `SendMultiple` |
| send a one-time password or any approved template | `SendTokenSingle` |
| send a template with semicolon-separated values | `SendTokenSingleConcatParam` |
| send one template to several people with different values | `SendTokenMulti` |

For production sending, `SendBulk` is the best choice: it keeps the API key out
of the URL and accepts your own tracking id for every recipient.

---

### The V3 methods

| Example | Method | What it does |
|---|---|---|
| [account-info.java](examples/v3/account-info.java) | `AccountInfo` | Credit and active lines |
| [send.java](examples/v3/send.java) | `Send` | Simple send over `GET` |
| [send-bulk.java](examples/v3/send-bulk.java) | `SendBulk` | One text to many recipients, with tracking ids |
| [send-multiple.java](examples/v3/send-multiple.java) | `SendMultiple` | A separate text per recipient |
| [send-token-single.java](examples/v3/send-token-single.java) | `SendTokenSingle` | Send a template to one number |
| [send-token-single-get.java](examples/v3/send-token-single-get.java) | `SendTokenSingle` | The same, over `GET` |
| [send-token-single-concat-param.java](examples/v3/send-token-single-concat-param.java) | `SendTokenSingleConcatParam` | Template values in one semicolon-separated `p` string |
| [send-token-single-concat-param-get.java](examples/v3/send-token-single-concat-param-get.java) | `SendTokenSingleConcatParam` | The same, over `GET` |
| [send-token-multi.java](examples/v3/send-token-multi.java) | `SendTokenMulti` | One template, many recipients |
| [token-list.java](examples/v3/token-list.java) | `TokenList` | The account's templates |
| [status-by-id.java](examples/v3/status-by-id.java) | `StatusById` | Status by the service's id |
| [status-by-user-trace-id.java](examples/v3/status-by-user-trace-id.java) | `StatusByUserTraceId` | Status by your own id |
| [get-inbox.java](examples/v3/get-inbox.java) | `GetInbox` | Messages people sent to your lines |

### V3 behavior and compatibility notes

**Check the response envelope.** All V3 operations document HTTP `200`, `429`
and `default` responses. HTTP `200` alone does not prove success; errors may
lack the normal JSON envelope. Validate that the JSON is an object and
`Success` is a boolean before reading the result or error fields.

**Check that `Success` is there at all.** A wrong URL can return a body carrying
only `Message`. Every example checks the field and its type before using it.

**Recipient numbers carry no leading zero.** Use `9121112222`, or
`989121112222` with the country code. A number that does not start with `9` or
`989` returns error code `13`.

**Do not encode the text twice.** In `send.java`, `URLEncoder.encode` already
does it once. Encode it yourself beforehand and the message arrives full of
`%D8`.

**Send a unique `UserTraceId` per recipient.** After a timeout it is the only
way to learn whether the message was registered.

**Persist inbox messages immediately.** Each V3 `GetInbox` call returns the
entire current inbox and permanently removes the returned messages. Run it in
a scheduled job that writes to storage.

Every request includes the `source-app: fsc-java` HTTP header.

### V3 sandbox

There is a sandbox server that answers exactly like production but sends no
message and spends no credit. Swap `V3` for `V3SandBox` in the URL. `TokenList` returns a
synthetic template list there; use production to list the account's real templates.
The sandbox accepts any key, so it does not verify production credentials.

## Layout

| Path | What it holds |
|---|---|
| `examples/v4/` | 26 V4 operation examples; recommended for new integrations |
| `examples/v3/` | 13 V3 operation examples for compatibility and reference |
| `lib/get-gson.sh` | Fetches the one dependency; `lib/` itself is gitignored |
| `.env.example` | The environment variables the examples read |

Versioned directories keep V3 and V4 examples separate.

## Documentation and support

The full guide to the web service is at
[docs.payam-resan.com](https://docs.payam-resan.com), and the machine-readable
OpenAPI description is in
[sms-webservice-spec](https://github.com/Mojeshahr/sms-webservice-spec).

Question or bug? [Open an issue](https://github.com/Mojeshahr/java-sms-webservice/issues)
or contact [support](https://payam-resan.com).

## License

Released under the MIT license. Full text in [`LICENSE`](LICENSE).

<br>
<div align="center">
  <sub>
    <img src=".github/assets/logo.svg" width="16" height="16" alt="" align="top">
    &nbsp;<b>Payam Resan SMS Panel - Moje Shahr</b>&nbsp;
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset=".github/assets/mojeshahr-dark.svg">
      <img src=".github/assets/mojeshahr-light.svg" width="16" height="16" alt="" align="top">
    </picture>
  </sub>
  <br>
  <sub>
    <a href="https://payam-resan.com">payam-resan.com</a>
    &nbsp;·&nbsp;
    <a href="https://mojeshahr.ir">mojeshahr.ir</a>
  </sub>
</div>
