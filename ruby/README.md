# Send and receive SMS from Ruby

Standard library only, Ruby 3.0 or newer (`send.rb` also runs on the Ruby 2.6 that comes with macOS). Texts leave from your own phone through [Sparetext](https://sparetext.dev).

```bash
export SPARETEXT_API_KEY=spt_live_...
ruby send.rb +12025550123 "Your order is ready for pickup."
```

| File | What it does |
|---|---|
| [`send.rb`](send.rb) | Sends one text with timeouts, and prints its id, its status and the phone that has it |
| [`webhook.rb`](webhook.rb) | One method that says whether a request really came from Sparetext: HMAC-SHA256 over the raw body, and not older than five minutes |

Delivery status, safe retries and a CSV of bookings: [Send SMS from Ruby](https://sparetext.dev/blog/send-sms-from-ruby).
