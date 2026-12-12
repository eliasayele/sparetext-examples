# Send and receive SMS from Go

Standard library only, Go 1.22 or newer. Texts leave from your own phone through [Sparetext](https://sparetext.dev).

```bash
export SPARETEXT_API_KEY=spt_live_...
go run ./send +12025550123 "Your order is ready for pickup."
```

| File | What it does |
|---|---|
| [`send/main.go`](send/main.go) | Sends one text with a timeout, and prints its id, its status and the phone that has it |
| [`webhook/main.go`](webhook/main.go) | Receives texts by webhook and checks the HMAC-SHA256 signature and its age before trusting them |

Delivery status, retries that can't send twice, and a different text per person: [Send SMS from Go](https://sparetext.dev/blog/send-sms-from-go).
