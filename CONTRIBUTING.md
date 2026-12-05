# Contributing

Maintainer notes for this repository: the rules that keep the examples
consistent with the other language repositories and with the documentation site.

If you came here to integrate the service into your own project, read
`AGENTS.md` instead. This file is about changing the examples, not using them.

## Version priority

V4 is the recommended and primary version for new integrations. Lead both
READMEs with V4 setup, method selection, examples and implementation guidance.
Keep complete, separate method tables for all 26 V4 and 13 V3 operations, in
that order. Retain V3 guidance in a clearly labeled compatibility reference
after the V4 sections. General examples use V4 endpoints and field names.

## Rule one: exactly one dependency, and only because Java forces it

Every other language in this organisation has examples with no dependencies at
all. Java is the exception, and it is worth knowing why so nobody "fixes" it:
**the JDK has no JSON parser**. HTTP is fine, `java.net.http.HttpClient` has
been in the platform since Java 11, but reading the response is not.

The alternative was extracting fields from the JSON with string handling, which
is the wrong thing to teach and worse to copy. So the examples take Gson, one
small jar, fetched by `lib/get-gson.sh` into a gitignored folder.

One dependency, and no more. No HTTP client, no logging framework, no build
tool. If something feels like it needs a second jar, it does not belong in an
example.

## Rule two: run from source, with the slug as the file name

Files are named after the documentation page they appear on: `send-bulk.java`,
`status-by-user-trace-id.java`. A hyphen is not legal in a Java class name, so
the class inside is `SendBulk` and the two deliberately differ.

That works because these run in single-file source mode, where the launcher
does not require the name to match:

```bash
java -cp lib/gson.jar examples/v4/send-bulk.java
```

Do not rename the files to match their classes. The name is a contract with the
documentation site.

## Rule three: the examples are the documentation

Each file carries `// docs:start` and `// docs:end`. The region between them is
lifted verbatim into the method's page on docs.payam-resan.com, so it is read by
people who have never seen this repository.

Two consequences:

- **Full-line comments are stripped** when the region is lifted. Anything the
  reader must see has to be code. The V4 `success` check is an `if`, not a note.
- A path with two variants gets two files, the plain name for `POST` and a
  `-get` suffix for `GET`.

The API reference is available at [docs.payam-resan.com](https://docs.payam-resan.com).

## Rule four: validate the V4 response envelope

V4 operations document HTTP `200`, `429` and `default` responses. HTTP `200`
alone does not prove success; errors may lack the normal JSON envelope.

Validate that the parsed root is an object before reading it. Check the boolean
`success` and the other envelope fields before using the response:

```java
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

Display non-null `moreInfo` on failure and validate the method's `result` shape
on success. Preserve V4 string ids and `long` phone numbers. For V3 compatibility
work, keep its capitalized `Success`, `ErrorCode`, `Error`, `Result` fields and
numeric ids; do not apply V4 field names or types to V3 examples.

## Rule five: a version is a folder

A new service version means a new `examples/v<n>/`. No file inside an existing
version folder is moved or renamed; older versions still have users.

## Secrets

The key comes from `PAYAM_RESAN_API_KEY` in the environment. No key, no real
phone number and no customer name goes into a file here, not even a dead one.
Example numbers are `9121112222` upward and the example key is
`123456-XXXXXXXXXXXXXXX`.

## Layout

| Path | What it holds |
|---|---|
| `examples/v4/` | 26 self-contained examples; primary version for new integrations |
| `examples/v3/` | 13 self-contained examples for compatibility and reference |
| `lib/get-gson.sh` | fetches the one dependency; `lib/` is gitignored |
| `.env.example` | the environment variables the examples read |

## Before every commit

```bash
bash lib/get-gson.sh
```

For runtime checks, copy the changed V4 examples and replace their production
URL prefix `https://www.payam-resan.com/uapi/v4` with
`https://www.payam-resan.com/uapi/v4/sandbox`, keeping the method path. Run the
copies in single-file source mode with Gson on the classpath. Keep the original
production examples unchanged. `SendMultiple` is production-only; HTTP `404`
or `405` is not a passing sandbox test. Check both HTTP errors and the response
envelope; sandbox results do not prove production key validity or delivery.

When changing V3 compatibility examples, use copies pointed at
`https://www.payam-resan.com/api/V3SandBox` and preserve that version's checks.

## Git

Semantic messages, `type(scope): subject`, with no explanatory body and no
attribution trailer. Commits here are authored as Payam Resan.
