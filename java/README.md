# Send and receive SMS from Java

Java 17 or newer, no packages and no build tool. Texts leave from your own phone through [Sparetext](https://sparetext.dev).

```bash
export SPARETEXT_API_KEY=spt_live_...
java Send.java +12025550123 "Your order is ready for pickup."
```

| File | What it does |
|---|---|
| [`Send.java`](Send.java) | Sends one text with a timeout and prints the answer |
| [`Hook.java`](Hook.java) | Receives events by webhook and checks the HMAC-SHA256 signature and its age before trusting them |

A typed client with Gson, safe retries and many texts at once: [Send SMS from Java](https://sparetext.dev/blog/send-sms-from-java).
