<div align="center">

<a href="https://payam-resan.com">
  <img src=".github/assets/logo.svg" width="64" height="64" alt="پیام رسان">
</a>

<h1>نمونه‌کدهای Java وب‌سرویس پیام رسان</h1>

اتصال به وب‌سرویس <a href="https://payam-resan.com"><b>پنل پیامکی پیام رسان</b></a> با Java<br>
یک فایل قابل اجرا به‌ازای هر متد سرویس<br>
نسخه <b>۴ برای اتصال‌های جدید پیشنهاد می‌شود.</b> نسخه ۳ برای سازگاری و مراجعه باقی می‌ماند.

[![API](https://img.shields.io/badge/API-V4%20%26%20V3-0a7cbd)](https://payam-resan.com)
[![Java](https://img.shields.io/badge/Java-11%2B-f89820)](https://adoptium.net)
[![Dependency](https://img.shields.io/badge/dependency-gson-2ea44f)](https://github.com/google/gson)
[![License](https://img.shields.io/badge/license-MIT-6e7781)](LICENSE)

<b>فارسی</b> · <a href="README.en.md">English</a>

</div>

<sub>دنبال زبان دیگری هستید؟ همین نمونه‌ها برای زبان‌های دیگر هم در
[github.com/Mojeshahr](https://github.com/Mojeshahr) هست.</sub>

---

## شروع سریع نسخه ۴

```bash
git clone https://github.com/Mojeshahr/java-sms-webservice.git
cd java-sms-webservice

bash lib/get-gson.sh

export PAYAM_RESAN_API_KEY='123456-XXXXXXXXXXXXXXX'
export PAYAM_RESAN_SENDER='30004040'

java -cp lib/gson.jar examples/v4/get-account-info.java
```

با نمونه [get-account-info.java](examples/v4/get-account-info.java) شروع کنید؛
چیزی ارسال نمی‌کند و اعتباری مصرف نمی‌کند. پاسخ موفق در سرور عملیاتی، کلید و
اتصال را تأیید می‌کند. جاوا نسخه ۱۱ یا بالاتر لازم است.

برای فهرست متدها و رفتارهای مخصوص نسخه ۳، بخش
[مرجع سازگاری نسخه ۳](#مرجع-سازگاری-نسخه-۳) را ببینید.

## چرا یک وابستگی

نمونه‌های بقیه زبان‌های این سازمان هیچ وابستگی ندارند. جاوا استثناست و دلیلش
ساده است: **JDK پارسر JSON ندارد.** بخش HTTP مشکلی نیست و `java.net.http` از
جاوا ۱۱ در خود پلتفرم است، ولی خواندن پاسخ بدون کتابخانه یعنی دست‌کاری رشته‌ای
JSON، که روش غلطی است و کپی‌شدنش بدتر.

پس یک jar کوچک، Gson، که `lib/get-gson.sh` می‌آوردش. در پروژه واقعی به‌جای آن
اسکریپت، وابستگی را در Maven یا Gradle تعریف می‌کنید.

## پیش از ارسال واقعی

از نمونه نسخه ۴ یک کپی بگیرید و پیشوند نشانی
`https://www.payam-resan.com/uapi/v4` را با
`https://www.payam-resan.com/uapi/v4/sandbox` جایگزین کنید؛ مسیر متد را نگه دارید.
محیط آزمایشی پیام واقعی نمی‌فرستد و اعتباری مصرف نمی‌کند. متد `SendMultiple`
فقط در سرور عملیاتی ارائه می‌شود. آزمون sandbox معتبر بودن کلید، مجوز یا
تحویل پیام در سرور عملیاتی را ثابت نمی‌کند.

## کدام متد نسخه ۴ را انتخاب کنم

<div dir="rtl">

| اگر… | این متد |
|---|---|
| متن یکسان به چند گیرنده با شناسه پی‌گیری می‌خواهید | `Send` یا `SendBulk` |
| متن متفاوت برای هر گیرنده می‌خواهید | `SendMultiple` |
| کد پیامکی ۴ تا ۸ رقمی بدون قالب اختصاصی می‌فرستید | `SendOtp` |
| کد ۴ تا ۸ رقمی را با تماس صوتی می‌خوانید | `SendVoiceOtp` |
| قالب تأییدشده به یک گیرنده می‌فرستید | `SendTokenSingle` |
| قالب با مقادیر جداشده با نقطه‌ویرگول می‌فرستید | `SendTokenSingleConcatParam` |
| قالب با شناسه پی‌گیری جداگانه برای هر گیرنده می‌خواهید | `SendTokenMulti` |
| وضعیت تحویل را با شناسه‌های پی‌گیری خودتان می‌پرسید | `StatusByUserTraceId` |
| گروه‌ها و مخاطبان دفترچه تلفن را مدیریت می‌کنید | متدهای `phonebook/*` |
| هزینه کمپین را برآورد یا کمپین را ثبت و گزارش‌گیری می‌کنید | متدهای `campaign/*` |

</div>

---

## نمونه‌های نسخه ۴، نسخه پیشنهادی

این ۲۶ نمونه مستقل در [examples/v4/](examples/v4/) تمام عملیات نسخه ۴
را طبق [مرجع وب‌سرویس](https://docs.payam-resan.com) پوشش می‌دهند. برای اتصال‌های
جدید از این نمونه‌ها استفاده کنید. نشانی پایه در هر
نمونه نسخه ۴ مستقیماً `https://www.payam-resan.com/uapi/v4` و بدون اسلش پایانی است.
پس از واردکردن متغیرهای محیطی به روش بالا، پیش از ارسال، کلید و اتصال را با این
عملیات فقط‌خواندنی بررسی کنید:

```bash
java -cp lib/gson.jar examples/v4/get-account-info.java
```

برای متدهای قالب، متغیر `PAYAM_RESAN_TEMPLATE_KEY` را با کلید قالب تأییدشده از
متد `GetToken` پر کنید. برای تغییر مخاطبان، مقدار `PAYAM_RESAN_GROUP_ID` شناسه
گروه موجود دفترچه تلفن و برای نهایی‌سازی یا گزارش کمپین، مقدار
متغیر `PAYAM_RESAN_CAMPAIGN_ID` شناسه کمپین است. این تنظیمات اختیاری در
فایل [.env.example](.env.example) آمده‌اند. پیش از اجرای عملیاتی، گیرندگان و
مقدارهای نمونه را متناسب با پروژه تغییر دهید؛ عملیات دفترچه تلفن اطلاعات حساب را
تغییر می‌دهند و عملیات ارسال، نهایی‌سازی و ثبت کمپین می‌توانند پیام بفرستند و اعتبار مصرف کنند.

### متدهای نسخه ۴

<div dir="rtl">

| نمونه | روش HTTP و مسیر | کار |
|---|---|---|
| [get-account-info.java](examples/v4/get-account-info.java) | `POST /GetAccountInfo` | اعتبار و خطوط مجاز |
| [send.java](examples/v4/send.java) | `POST /Send` | یک متن به گیرندگان با شناسه پی‌گیری |
| [send-bulk.java](examples/v4/send-bulk.java) | `POST /SendBulk` | یک متن به چند گیرنده |
| [send-multiple.java](examples/v4/send-multiple.java) | `POST /SendMultiple` | متن متفاوت برای هر گیرنده |
| [send-otp.java](examples/v4/send-otp.java) | `POST /SendOtp` | کد پیامکی ۴ تا ۸ رقمی بدون قالب اختصاصی |
| [send-voice-otp.java](examples/v4/send-voice-otp.java) | `POST /SendVoiceOtp` | کد ۴ تا ۸ رقمی با تماس صوتی؛ شماره ثابت هم پذیرفته می‌شود |
| [send-token-multi.java](examples/v4/send-token-multi.java) | `POST /SendTokenMulti` | یک قالب تأییدشده برای چند گیرنده |
| [send-token-single.java](examples/v4/send-token-single.java) | `POST /SendTokenSingle` | قالب با پارامترهای جداگانه |
| [send-token-single-get.java](examples/v4/send-token-single-get.java) | `GET /SendTokenSingle` | همان، با پارامترهای نشانی |
| [send-token-single-concat-param.java](examples/v4/send-token-single-concat-param.java) | `POST /SendTokenSingleConcatParam` | قالب با پارامترهای جداشده با نقطه‌ویرگول |
| [send-token-single-concat-param-get.java](examples/v4/send-token-single-concat-param-get.java) | `GET /SendTokenSingleConcatParam` | همان، با پارامترهای نشانی |
| [get-token.java](examples/v4/get-token.java) | `POST /GetToken` | فهرست قالب‌ها و وضعیت تأیید؛ توکن ورود تولید نمی‌کند |
| [status-by-id.java](examples/v4/status-by-id.java) | `POST /StatusById` | وضعیت تحویل با شناسه پیام‌ها |
| [status-by-user-trace-id.java](examples/v4/status-by-user-trace-id.java) | `POST /StatusByUserTraceId` | وضعیت تحویل با شناسه‌های پی‌گیری شما |
| [get-inbox.java](examples/v4/get-inbox.java) | `POST /GetInbox` | پیام‌های خوانده‌نشده؛ پیام‌های برگشتی خوانده‌شده می‌شوند |
| [phonebook-groups.java](examples/v4/phonebook-groups.java) | `POST /phonebook/groups` | فهرست گروه‌های دفترچه تلفن |
| [phonebook-group.java](examples/v4/phonebook-group.java) | `POST /phonebook/group` | ساخت گروه |
| [phonebook-group-with-contacts.java](examples/v4/phonebook-group-with-contacts.java) | `POST /phonebook/group-with-contacts` | ساخت گروه همراه مخاطبان |
| [phonebook-contacts.java](examples/v4/phonebook-contacts.java) | `POST /phonebook/contacts` | افزودن یا ویرایش مخاطبان گروه |
| [phonebook-contacts-remove.java](examples/v4/phonebook-contacts-remove.java) | `POST /phonebook/contacts/remove` | حذف مخاطبان گروه |
| [campaign-draft.java](examples/v4/campaign-draft.java) | `POST /campaign/draft` | پیش‌نویس و برآورد هزینه بدون ارسال |
| [campaign-draft-finalize.java](examples/v4/campaign-draft-finalize.java) | `POST /campaign/draft/finalize` | نهایی‌سازی پیش‌نویس برای ارسال |
| [campaign-submit.java](examples/v4/campaign-submit.java) | `POST /campaign/submit` | ساخت و نهایی‌سازی کمپین در یک درخواست |
| [campaign-get.java](examples/v4/campaign-get.java) | `POST /campaign/get` | پیشرفت و هزینه کمپین |
| [campaign-search.java](examples/v4/campaign-search.java) | `POST /campaign/search` | جست‌وجوی صفحه‌به‌صفحه کمپین‌ها |
| [campaign-recipients.java](examples/v4/campaign-recipients.java) | `POST /campaign/recipients` | گیرندگان و وضعیت آن‌ها، صفحه‌به‌صفحه |

</div>

در نسخه ۴، هر دو متد `Send` و `SendBulk` از POST و اسکیمای درخواست
`SendBulkRequest` و پاسخ یکسان استفاده می‌کنند. هر دو چند گیرنده با شناسه
پی‌گیری جداگانه می‌پذیرند؛ مشخصات، جز مسیر متدها تفاوت رفتاری دیگری بیان نمی‌کند.
تفاوت GET و POST این دو متد در نسخه ۳ را به نسخه ۴ تعمیم ندهید.

مخاطبان دفترچه تلفن با `mobile` شناسایی می‌شوند. متد `phonebook/contacts`
اطلاعات شماره موجود را ویرایش یا شماره تازه را اضافه می‌کند؛ برای تغییر خود شماره،
مخاطب تازه را اضافه و شماره قدیمی را حذف کنید. پیش از حذف، موفقیت افزودن را
بررسی کنید. متد `phonebook/groups` فقط اطلاعات گروه و تعداد مخاطبان را برمی‌گرداند،
نه جزئیات مخاطبان؛ مشخصات، متدی برای دریافت فهرست مخاطبان ندارد.

**نام و نوع فیلدهای نسخه ۴ مهم است.** بدنه JSON در POST از `apiKey`،
`templateKey`، `destination`، فیلدهای `p1` تا `p10` یا `p` استفاده می‌کند؛ دو روش
ارسال با GET از `ApiKey`، `TemplateKey`، `Destination`، فیلدهای `P1` تا `P10` یا
`P` استفاده می‌کنند. برای نرفتن اطلاعات محرمانه در نشانی، POST را ترجیح بدهید.
پاسخ JSON را با Gson به شیء تبدیل و معتبر بودنش را پیش از خواندن `success`، `errorCode`،
`error`، `moreInfo` و `result` بررسی کنید. دریافت HTTP `200` به‌تنهایی موفقیت
نیست؛ پاسخ HTTP `429` و دیگر خطاهای HTTP ممکن است این پاکت را نداشته باشند.
کد خطای API برابر `20` با نام `OtpApiLimitReached` یعنی سهمیه مجزای روزانه یا
شبانه OTP حساب تمام شده است؛ این خطا با محدودیت نرخ درخواست HTTP `429` تفاوت دارد.

شناسه پیام، پی‌گیری، گروه و کمپین را در تمام مسیر رشته نگه دارید؛ آرایه‌های
`ids` و `userTraceIds` در درخواست وضعیت هم رشته می‌گیرند. هرجا ورودی
`userTraceId` وجود دارد آن را بفرستید و پس از نتیجه نامعلوم، پیش از ارسال مجدد
با `StatusByUserTraceId` استعلام کنید. دو متد قالب تکی ورودی شناسه پی‌گیری ندارند؛
متد `SendTokenMulti` برای هر گیرنده آن را می‌پذیرد. مقدار `status` قالب:
`1` در انتظار، `2` تأییدشده، `3` ردشده و `4` رد قطعی است. فیلد فرستنده پیام
ورودی `from` است؛ نسخه ۳ از `Form` استفاده می‌کند. پیام‌های برگشتی را در کار
پس‌زمینه ذخیره کنید، چون `GetInbox` آن‌ها را خوانده‌شده می‌کند.

زمان‌های نسخه ۴ به وقت محلی تهران (`UTC+03:30`) و بدون `Z` یا offset هستند.
برای فیلدهای `date-time-local` از `YYYY-MM-DDTHH:mm:ss` با بخش اعشاری اختیاری
ثانیه استفاده کنید؛ قالب فیلد `time` پیام ورودی `yyyy-MM-dd HH:mm:ss` است.
مقدار `sendTime: null` در کمپین یعنی ارسال فوری. شکست نهایی‌سازی، پیش‌نویس را
نگه می‌دارد؛ شکست `campaign/submit` آن را حذف می‌کند. جست‌وجو و گیرندگان کمپین
از `page: 1` تا `totalPages` با فیلدهای `items` و `totalCount` صفحه‌بندی می‌شوند؛
اندازه صفحه را سرور تعیین می‌کند. دریافت گیرندگان را پس از `recipientsSeeded: true`
انجام دهید. وضعیت گیرنده کمپین جدول کد جداگانه‌ای از وضعیت تحویل پیام دارد.
مبلغ‌ها به ریال هستند؛ مقدار `reducedCredit` مبلغ کسرشده منهای مبلغ برگشتی است.
زمان `createdAt` کمپین، زمان ساخت است، نه زمان درخواستی `sendTime`.
خالی بودن `scheduledAt` پاسخ را به معنی ارسال فوری نگیرید؛ وضعیت کمپین را
بررسی کنید. پایان پردازش به معنی تحویل به همه گیرندگان نیست؛ وضعیت هر گیرنده را
ببینید. جست‌وجوی کمپین، کمپین‌های ساخته‌شده با API را فهرست می‌کند، نه لزوماً
همه کمپین‌های ساخته‌شده در پنل حساب.

همه درخواست‌های نسخه ۴ هدر HTTP با مقدار `source-app: fsc-java` دارند.

### آزمون نسخه ۴ بدون ارسال عملیاتی

از نمونه دلخواه نسخه ۴ یک کپی بگیرید و پیشوند نشانی
`https://www.payam-resan.com/uapi/v4` را با
`https://www.payam-resan.com/uapi/v4/sandbox` جایگزین کنید؛ مسیر متد را نگه دارید.
متغیرهای محیطی لازم برای همان نمونه را تنظیم و صادر کنید، سپس کپی را با فرمان
`java -cp lib/gson.jar path/to/example.java` اجرا کنید.

محیط sandbox پیام واقعی نمی‌فرستد و اعتباری کم نمی‌کند. متد `SendMultiple`
در این محیط پشتیبانی نمی‌شود؛ دریافت HTTP `404` یا `405` موفقیت آزمون نیست.
دیگر پاسخ‌های ناموفق HTTP یا پاکت پاسخ نامعتبر یا خالی، شکست آزمون محسوب
می‌شوند. آزمون sandbox کلید، مجوز یا تحویل پیام در محیط عملیاتی را ثابت نمی‌کند.

---

## نام فایل و نام کلاس فرق دارند

فایل نسخه ۴ [send-bulk.java](examples/v4/send-bulk.java) است و کلاس داخلش `SendBulk`. خط تیره در نام کلاس جاوا
مجاز نیست، ولی در حالت اجرا از سورس، لازم نیست نام فایل و کلاس یکی باشند.

نام فایل عمداً همان اسلاگ صفحه مستندات است، پس تغییرش ندهید.

## استفاده از نمونه‌های نسخه ۴ در پروژه خودتان

نمونه مناسب را از پوشه [examples/v4/](examples/v4/) در سرویس خود کپی کنید،
نام فایل را با کلاس عمومی آن یکسان کنید و مقدارهای درخواست را تغییر دهید. Gson را با Maven یا Gradle بیاورید:

```xml
<dependency>
  <groupId>com.google.code.gson</groupId>
  <artifactId>gson</artifactId>
  <version>2.11.0</version>
</dependency>
```

اگر در پروژه‌تان Jackson دارید، فقط بخش خواندن پاسخ را عوض کنید؛ نام فیلدهای
درخواست نسخه ۴، شناسه‌های رشته‌ای و اعتبارسنجی `success` همان می‌مانند.

## امنیت کلید

کلید یک راز است. در مخزن کد، در جاوااسکریپت مرورگر و در بسته اپلیکیشن موبایل
نباید قرار بگیرد. جای آن متغیر محیطی است، همان‌طور که همه نمونه‌ها می‌خوانندش.

اگر کلیدی لو رفت، از پنل یکی تازه بسازید. کلید حذف‌شده برنمی‌گردد.

## مرجع سازگاری نسخه ۳

نمونه‌های نسخه ۳ برای اتصال‌های موجود و مراجعه باقی می‌مانند. برای پیاده‌سازی
جدید از [شروع سریع نسخه ۴](#شروع-سریع-نسخه-۴) و جدول متدهای نسخه ۴ در بالا
استفاده کنید. بخش‌های زیر فقط به نسخه ۳ مربوط‌اند.

### بررسی اتصال نسخه ۳

پس از صادرکردن کلید API به روش بالا، متد فقط‌خواندنی حساب را اجرا کنید:

```bash
java -cp lib/gson.jar examples/v3/account-info.java
```

### انتخاب متد نسخه ۳

<div dir="rtl">

| اگر… | این متد |
|---|---|
| فقط می‌خواهید سریع یک پیامک بفرستید | `Send` |
| متن یکسان به چند نفر، با پی‌گیری وضعیت | `SendBulk` |
| متن متفاوت برای هر گیرنده | `SendMultiple` |
| رمز یک‌بارمصرف یا هر قالب تأییدشده | `SendTokenSingle` |
| ارسال قالب با مقادیر جداشده با نقطه‌ویرگول | `SendTokenSingleConcatParam` |
| یک قالب برای چند نفر با مقادیر متفاوت | `SendTokenMulti` |

</div>

برای ارسال عملیاتی `SendBulk` بهترین انتخاب است: کلید را از نشانی بیرون
می‌برد و برای هر گیرنده شناسه پی‌گیری اختصاصی می‌پذیرد.

---

### متدهای نسخه ۳

<div dir="rtl">

| نمونه | متد | کار |
|---|---|---|
| [account-info.java](examples/v3/account-info.java) | `AccountInfo` | اعتبار و خطوط فعال |
| [send.java](examples/v3/send.java) | `Send` | ارسال ساده با `GET` |
| [send-bulk.java](examples/v3/send-bulk.java) | `SendBulk` | یک متن به چند گیرنده، با شناسه پی‌گیری |
| [send-multiple.java](examples/v3/send-multiple.java) | `SendMultiple` | متن جدا برای هر گیرنده |
| [send-token-single.java](examples/v3/send-token-single.java) | `SendTokenSingle` | ارسال قالب به یک شماره |
| [send-token-single-get.java](examples/v3/send-token-single-get.java) | `SendTokenSingle` | همان، با `GET` |
| [send-token-single-concat-param.java](examples/v3/send-token-single-concat-param.java) | `SendTokenSingleConcatParam` | مقادیر قالب در رشته `p` با جداکننده نقطه‌ویرگول |
| [send-token-single-concat-param-get.java](examples/v3/send-token-single-concat-param-get.java) | `SendTokenSingleConcatParam` | همان، با `GET` |
| [send-token-multi.java](examples/v3/send-token-multi.java) | `SendTokenMulti` | یک قالب، چند گیرنده |
| [token-list.java](examples/v3/token-list.java) | `TokenList` | فهرست قالب‌ها |
| [status-by-id.java](examples/v3/status-by-id.java) | `StatusById` | وضعیت با شناسه سامانه |
| [status-by-user-trace-id.java](examples/v3/status-by-user-trace-id.java) | `StatusByUserTraceId` | وضعیت با شناسه خودتان |
| [get-inbox.java](examples/v3/get-inbox.java) | `GetInbox` | پیامک‌های رسیده |

</div>

### رفتارها و نکته‌های سازگاری نسخه ۳

**پاکت پاسخ را بررسی کنید.** تمام عملیات نسخه ۳ پاسخ‌های HTTP برابر `200`،
پاسخ `429` و `default` دارند. دریافت HTTP برابر `200` به‌تنهایی موفقیت نیست؛
خطاها ممکن است پاکت معمول JSON را نداشته باشند. پیش از خواندن نتیجه یا خطا،
شیء بودن JSON و بولی بودن فیلد `Success` را بررسی کنید.

**اول ببینید `Success` اصلاً هست.** نشانی اشتباه ممکن است بدنه‌ای برگرداند
که فقط فیلد `Message` دارد. هر نمونه وجود و نوع فیلد موفقیت را بررسی می‌کند.

**شماره گیرنده صفر ابتدایی ندارد.** یعنی `9121112222` یا با کد کشور
`989121112222`. شماره‌ای که با `9` یا `989` شروع نشود کد خطای `13` می‌گیرد.

**متن را دوباره encode نکنید.** در `send.java` تابع `URLEncoder.encode` خودش یک
بار این کار را می‌کند. اگر پیش از آن هم encode کنید، پیامک با نویسه‌های `%D8` به
گوشی می‌رسد.

**برای هر گیرنده یک `UserTraceId` یکتا بفرستید.** بعد از یک timeout، این تنها
راه فهمیدن این است که پیامک ثبت شده یا نه.

**پیام‌های ورودی را فوری ذخیره کنید.** هر فراخوانی `GetInbox` نسخه ۳ کل صندوق
را برمی‌گرداند و پیام‌های برگشتی را برای همیشه حذف می‌کند. آن را در کار
زمان‌بندی‌شده‌ای اجرا کنید که مستقیم در پایگاه داده می‌نویسد.

همه درخواست‌ها هدر HTTP با مقدار `source-app: fsc-java` دارند.

### محیط آزمایشی نسخه ۳

یک سرور آزمایشی هست که مثل سرور عملیاتی جواب می‌دهد ولی پیامکی نمی‌فرستد و
اعتباری مصرف نمی‌کند. کافی است `V3` در نشانی را با `V3SandBox` عوض کنید.
متد `TokenList` در آن فهرستی ساختگی برمی‌گرداند؛ برای قالب‌های واقعی حساب،
سرور عملیاتی را صدا بزنید. محیط آزمایشی هر کلیدی را می‌پذیرد، پس معتبر بودن
کلید عملیاتی را ثابت نمی‌کند.

## ساختار

<div dir="rtl">

| مسیر | چه چیزی دارد |
|---|---|
| `examples/v4/` | ۲۶ نمونه عملیات نسخه ۴؛ پیشنهادشده برای اتصال‌های جدید |
| `examples/v3/` | ۱۳ نمونه عملیات نسخه ۳ برای سازگاری و مراجعه |
| `lib/get-gson.sh` | آوردن تنها وابستگی. خود `lib/` کامیت نمی‌شود |
| `.env.example` | نمونه متغیرهای محیطی |

</div>

پوشه‌های نسخه‌دار، نمونه‌های نسخه ۳ و ۴ را جدا نگه می‌دارند.

## مستندات و پشتیبانی

راهنمای کامل وب‌سرویس در [docs.payam-resan.com](https://docs.payam-resan.com)
است. توصیف ماشین‌خوان OpenAPI هم در
[sms-webservice-spec](https://github.com/Mojeshahr/sms-webservice-spec).

سؤال یا خطایی هست؟ [issue باز کنید](https://github.com/Mojeshahr/java-sms-webservice/issues)
یا با [پشتیبانی](https://payam-resan.com) تماس بگیرید.

## مجوز

منتشرشده با مجوز MIT. متن کامل در [`LICENSE`](LICENSE).

<br>
<div align="center">
  <sub>
    <img src=".github/assets/logo.svg" width="16" height="16" alt="" align="top">
    &nbsp;<b>پنل پیامکی پیام رسان - موج شهر</b>&nbsp;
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
