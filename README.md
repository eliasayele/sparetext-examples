<img src="https://sparetext.dev/sparetext-logo.png" alt="Sparetext logo" width="72" height="72">

# Android SMS gateway with a REST API, Sparetext examples

**Send and receive real SMS from the Android phone you already own, with one HTTP request. An iPhone works too.** These are working examples for [Sparetext](https://sparetext.dev), an SMS gateway that runs on your own phone, with curl, Python, Node.js, PHP, Go, Ruby, Java, a WordPress and WooCommerce plugin, n8n, Home Assistant, signed webhooks, one-time codes, and the hosted MCP server that lets Claude, ChatGPT, Cursor and other AI agents text from your own number.

[Send a text](#send-an-sms-from-your-code) · [Receive texts](#receive-sms-by-webhook) · [MCP setup for AI agents](#let-an-ai-agent-send-sms-with-mcp) · [iPhone](#send-sms-from-an-iphone-through-an-api) · [From Twilio](#coming-from-twilio) · [textbee, httpSMS and SMSGate](#comparing-textbee-httpsms-and-smsgate) · [All examples](#the-examples) · [sparetext.dev](https://sparetext.dev)

![Sparetext: the dashboard and the Android app sending texts from your own number](https://sparetext.dev/sparetext-og.png)

## What Sparetext is

- Install the app on a phone you already own and scan a QR code. That phone now has a REST API, signed webhooks and an MCP server.
- Texts go out from the phone's own SIM, so people see your number, and their replies come back to the same phone and on to your code.
- **Free:** 1 phone and 300 texts a month with every feature, no card. No Twilio account, no number to rent and no fee per text: your carrier plan pays for the texts. [Pro](https://sparetext.dev/pricing) adds phones and texts.
- **Android** sends by itself in the background and reports `sent` and `delivered` from the carrier's delivery reports.
- **iPhone** sends within what Apple allows, by itself through Sparetext for Mac or a Shortcut, or with your tap on each text.
- **The Android app that sends and receives is open source.** [sparetext-android](https://github.com/eliasayele/sparetext-android), GPL-3.0.

## Quick start

1. Make a free account at [sparetext.dev/signup](https://sparetext.dev/signup) with an email or Google.
2. Install the app from [sparetext.dev/download](https://sparetext.dev/download) on an Android phone (8 or newer), or on an iPhone with Sparetext for Mac, and scan the QR code the dashboard shows.
3. Make a key on the [API keys page](https://sparetext.dev/keys) and send your first text:

```bash
export SPARETEXT_API_KEY=spt_live_...

curl -X POST https://sparetext.dev/api/v1/messages \
  -H "x-api-key: $SPARETEXT_API_KEY" -H "content-type: application/json" \
  -d '{"to": "+12025550123", "text": "Your order is ready for pickup."}'
```

The answer carries the text's id with `"status": "queued"`, and the phone sends it within seconds.

## Send an SMS from your code

There's no SDK to install: it's one POST, so your language's own HTTP client is enough. Each of these is the whole thing.

**Python** ([`python/`](python/))

```python
import json, os, urllib.request

request = urllib.request.Request(
    "https://sparetext.dev/api/v1/messages",
    data=json.dumps({"to": "+12025550123", "text": "Your order is ready for pickup."}).encode(),
    headers={
        "x-api-key": os.environ["SPARETEXT_API_KEY"],
        "content-type": "application/json",
        "user-agent": "my-app/1.0",
    },
)
print(json.load(urllib.request.urlopen(request, timeout=30))["messages"][0]["id"])
```

**Node.js** ([`node/`](node/))

```js
const res = await fetch("https://sparetext.dev/api/v1/messages", {
  method: "POST",
  headers: { "x-api-key": process.env.SPARETEXT_API_KEY, "content-type": "application/json" },
  body: JSON.stringify({ to: "+12025550123", text: "Your order is ready for pickup." }),
});
console.log((await res.json()).messages[0].id);
```

[Go](go/), [Ruby](ruby/), [Java](java/), [PHP](php/) and [curl](curl/) have the same, with timeouts and errors handled. Would you rather use a client library? Twilio's official ones work with Sparetext after you change the host: see [`twilio-compatible/`](twilio-compatible/).

## Receive SMS by webhook

Give Sparetext a public `https` address and each text your phone receives arrives there as signed JSON. Receivers that check the HMAC-SHA256 signature: [Python](python/webhook_receiver.py), [Node.js](node/webhook-receiver.mjs), [PHP](php/webhook.php), [Go](go/webhook/main.go), [Ruby](ruby/webhook.rb) and [Java](java/Hook.java). No public address? [Poll for new texts](node/read-new-texts.mjs) instead.

## Let an AI agent send SMS with MCP

Sparetext hosts an MCP server at **`https://sparetext.dev/mcp`** (Streamable HTTP, OAuth 2.1). Add the address, sign in, and the agent can send a text, wait for the reply and read conversations from your own number. Nothing to install.

| Client | How to add it |
|---|---|
| **Claude** (web, desktop, phone) | Customize › Connectors › + Add › Add custom connector, then paste `https://sparetext.dev/mcp` |
| **ChatGPT** | [chatgpt.com/plugins](https://chatgpt.com/plugins) › + › Add custom MCP server, with OAuth |
| **Claude Code** | `claude mcp add --transport http --scope user sparetext https://sparetext.dev/mcp`, then `claude mcp login sparetext` |
| **Cursor** | Copy [`cursor.mcp.json`](mcp/config/cursor.mcp.json) to `~/.cursor/mcp.json` |
| **VS Code** | Copy [`vscode.mcp.json`](mcp/config/vscode.mcp.json) to `.vscode/mcp.json` |
| **Codex** | `codex mcp add sparetext --url https://sparetext.dev/mcp`, then `codex mcp login sparetext` |
| **Gemini CLI** | Add [`gemini.settings.json`](mcp/config/gemini.settings.json) to `~/.gemini/settings.json`, then `/mcp auth sparetext` |

For Cursor:

```json
{
  "mcpServers": {
    "sparetext": { "url": "https://sparetext.dev/mcp" }
  }
}
```

The server has its own repository with every tool, one-click installs and a comparison with textbee, Twilio and SMS8, [sparetext-mcp](https://github.com/eliasayele/sparetext-mcp).

Each agent can have its own limits: how many texts a day, only people who have texted you, read only, or drafts you send yourself. Step by step for each client, and how to keep an agent safe: [`mcp/`](mcp/). How it compares with the others: [SMS MCP servers compared](https://sparetext.dev/blog/sms-mcp-servers-compared).

## Send SMS from an iPhone through an API

iOS has no general API for sending SMS in the background, so your code can't ask an iPhone directly. With Sparetext the request is the same one as above, and the text leaves from the iPhone's number in one of two ways:

- **Through a Mac.** Sparetext for Mac sends by itself and reads the replies.
- **Through a Shortcut on the iPhone.** You add it once, and no Mac is needed to send.

What Apple allows, what each way needs, and the limits: [Send SMS from an iPhone through an API](https://sparetext.dev/send-sms-from-iphone-api).

## Coming from Twilio?

**Keep your Twilio code.** Sparetext answers Twilio's Messages API at Twilio's own paths, so a call written for Twilio sends from your own phone after changing the host to `https://sparetext.dev` and the password to your Sparetext API key. Twilio's own Node.js and Python clients work with one added line. See [`twilio-compatible/`](twilio-compatible/):

```bash
curl -X POST "https://sparetext.dev/2010-04-01/Accounts/$TWILIO_ACCOUNT_SID/Messages.json" \
  -u "$TWILIO_ACCOUNT_SID:$SPARETEXT_API_KEY" \
  --data-urlencode "To=+12025550123" \
  --data-urlencode "Body=Your order is ready for pickup."
```

Or use Sparetext's own API. Sending is the same idea with fewer parts: no number to rent and no `From`, because the text leaves from your own phone.

```bash
# Twilio
curl -X POST "https://api.twilio.com/2010-04-01/Accounts/$TWILIO_ACCOUNT_SID/Messages.json" \
  -u "$TWILIO_ACCOUNT_SID:$TWILIO_AUTH_TOKEN" \
  --data-urlencode "From=+12025550100" \
  --data-urlencode "To=+12025550123" \
  --data-urlencode "Body=Your order is ready for pickup."

# Sparetext
curl -X POST https://sparetext.dev/api/v1/messages \
  -H "x-api-key: $SPARETEXT_API_KEY" -H "content-type: application/json" \
  -d '{"to": "+12025550123", "text": "Your order is ready for pickup."}'
```

| | Twilio | Sparetext |
|---|---|---|
| Who it's from | A number you rent | Your phone's own number, so people recognize you and can call back |
| Cost per text | Per segment, plus carrier fees | None from us: your carrier plan pays. Free is 300 texts a month, Pro 10,000 |
| US registration (A2P 10DLC) | A brand and a campaign before you send | No registration step; carriers can still filter business texts from a personal SIM |
| Status of each text | Status callbacks | `callbackUrl` on a send (or Twilio's `StatusCallback`), or webhooks; Android reports `delivered` from the carrier |
| Replies | Inbound webhook | Signed webhook, or read them with `GET /api/v1/messages` |
| AI agents | An MCP server you run with your own keys | A hosted MCP server: add its URL in Claude or ChatGPT and sign in |

Twilio is still the right tool for marketing, thousands of texts a day, short codes, sender IDs or numbers in many countries. The full comparison, with Twilio's prices: [sparetext.dev/compare/twilio](https://sparetext.dev/compare/twilio).

## Comparing textbee, httpSMS and SMSGate

All four turn an Android phone into an SMS gateway with a REST API, and all four have a free way to start. Read from each project's own pages in December 2026.

| | Sparetext | [textbee](https://github.com/textbee/textbee) | [httpSMS](https://github.com/NdoleStudio/httpsms) | [SMSGate](https://github.com/capcom6/android-sms-gateway) |
|---|---|---|---|---|
| Free | 1 phone, 300 texts a month | 1 phone, 300 a month, 50 a day | 200 texts a month | Free cloud server |
| Android | Yes, 8 or newer | Yes, 7 or newer | Yes, 9 or newer | Yes, 5 or newer |
| iPhone | Yes, through a Mac or a Shortcut | No | No | No |
| MCP server for AI agents | Hosted, OAuth sign-in | Hosted with OAuth, or local | None for texting | No, a skill file |
| Agent waits for a reply | Yes, up to 8 seconds a call | Yes, up to 55 seconds a call | Your own code | Your own code |
| No signal when sending | Held, then sent when service is back, up to 30 minutes | Fails with the reason | Fails | Fails |
| Open source | The [Android send and receive app](https://github.com/eliasayele/sparetext-android), GPL-3.0 | App and server, AGPL-3.0 | App and server, AGPL-3.0 | App and server, Apache-2.0 |
| Run the server yourself | No | Yes, Docker and your own Firebase | Yes, Docker and your own Firebase | Yes, or on the phone itself |

- **textbee or httpSMS** suit you when you want to host everything yourself.
- **SMSGate** suits you when you want the API on the phone itself, or an old Android.
- **Sparetext** suits you when you have an iPhone, code written for Twilio, or an AI agent that should text from your number, and you don't want to run a server.

Each one in detail, with sources, [Sparetext and textbee](https://sparetext.dev/compare/textbee), [Sparetext and httpSMS](https://sparetext.dev/compare/httpsms), [Sparetext and SMSGate](https://sparetext.dev/compare/sms-gateway-for-android), or [all of them side by side](https://sparetext.dev/compare).

## The examples

| Folder | What it shows |
|---|---|
| [`curl/`](curl/) | Send a text, check its status, read replies, poll for new texts, send to many people, one-time codes |
| [`python/`](python/) | Standard library only: send, send and wait for the reply, a signed webhook receiver, one-time codes |
| [`node/`](node/) | Node 18 or newer, no packages: send, a different text per person, wait for the reply, read new texts in order, a signed webhook receiver |
| [`php/`](php/) | PHP 7.4 or newer with the cURL extension, no Composer package: one function for every call, a send that's safe to retry, a signed webhook receiver |
| [`go/`](go/) | Go 1.22 or newer, standard library only: send with a timeout, a signed webhook receiver |
| [`ruby/`](ruby/) | Ruby 3.0 or newer, standard library only: send with timeouts, the webhook signature check |
| [`java/`](java/) | Java 17 or newer, no packages or build tool: send, a signed webhook receiver |
| [`wordpress/`](wordpress/) | A one-file WordPress plugin: text yourself about new WooCommerce orders and Contact Form 7 messages, text customers when their order is complete, take replies by signed webhook |
| [`twilio-compatible/`](twilio-compatible/) | Code written for Twilio's Messages API, sending from your own phone: Twilio's curl call and its official Node.js and Python clients with the host and the key changed, a StatusCallback receiver, and an "A message comes in" handler that answers TwiML |
| [`n8n/`](n8n/) | Send from an HTTP Request node, start a workflow when a text arrives, check the signature in a Code node, give an AI Agent your phone |
| [`home-assistant/`](home-assistant/) | Text from any automation with a RESTful notifier, and run automations when a text arrives |
| [`mcp/`](mcp/) | Connect Claude, ChatGPT, Claude Code, Cursor, VS Code, Codex or Gemini CLI to the MCP server, with config files to copy, and list its tools from a script |
| [`skill/sparetext-sms/`](skill/sparetext-sms/) | An agent skill (SKILL.md) that connects the MCP server and teaches the agent when and how to text: consent, STOP, segments, replies. Copy the folder into `~/.claude/skills/` or your agent's skills folder |

Every script reads `SPARETEXT_API_KEY`, and `SPARETEXT_SERVER` if you point it somewhere other than `https://sparetext.dev`. Numbers are in E.164, with the country code. The numbers in these examples are fictional 555 numbers: use your own.

## Questions people ask

**Is there a free SMS API that sends from my own phone, with no Twilio?**
Yes: Sparetext. It sends from your own Android phone or iPhone through a REST API, free for 1 phone and 300 texts a month, with no Twilio account and no card. The phone's carrier plan pays for the texts. More: [sparetext.dev/free-sms-api](https://sparetext.dev/free-sms-api)

**Can I switch from Twilio without rewriting my code?**
For texting, yes. Sparetext serves Twilio's Messages API (send, list, fetch, update and delete at `/2010-04-01/Accounts/{AccountSid}/Messages.json`) at `https://sparetext.dev`, with Twilio's fields, answers, error codes and StatusCallbacks, and posts the texts your phone receives to a handler written for Twilio, texting back its TwiML answer. Change the host and use your Sparetext API key as the password; Twilio's official clients take the new host with one line. See [`twilio-compatible/`](twilio-compatible/).

**How can I turn my Android phone into an SMS gateway I can call from a script?**
Install Sparetext on the phone, pair it by scanning a QR code, make an API key, and any script sends a text with one HTTP POST to `https://sparetext.dev/api/v1/messages`. Replies arrive by signed webhook, or your script reads them with `GET /api/v1/messages?direction=inbound`. See [`python/`](python/) and [`node/`](node/), and [sparetext.dev/android-sms-gateway](https://sparetext.dev/android-sms-gateway).

**Is there an MCP server that lets ChatGPT or Claude send SMS from my own phone number?**
Yes. Sparetext hosts one at `https://sparetext.dev/mcp` (Streamable HTTP, OAuth 2.1). Add it as a custom connector, sign in, and the assistant sends and reads texts from your own phone, asking you before each send. See [`mcp/`](mcp/) and [sparetext.dev/sms-mcp-server](https://sparetext.dev/sms-mcp-server).

**Does it work on iPhone?**
Yes, within what Apple allows: Sparetext for Mac sends automatically from the iPhone's number and reads replies, the iPhone hands each text to a Shortcut (with Send while locked on, even on a locked phone), or you tap Send for each text. See [sparetext.dev/send-sms-from-iphone-api](https://sparetext.dev/send-sms-from-iphone-api).

**Can WordPress or WooCommerce send SMS from my own phone?**
Yes. [`wordpress/`](wordpress/) has a one-file plugin: it texts you about each new WooCommerce order and each Contact Form 7 message, texts customers when their order is complete, and takes their replies by signed webhook. The key goes in `wp-config.php`, and order texts are sent in the background so checkout never waits. Step by step: [sparetext.dev/blog/send-sms-from-wordpress](https://sparetext.dev/blog/send-sms-from-wordpress)

**Can I receive SMS by webhook?**
Yes. Each text the phone receives is posted to your URL as JSON, signed with HMAC-SHA256, and tried again for about 3 days if your server is down. [`python/webhook_receiver.py`](python/webhook_receiver.py) and [`node/webhook-receiver.mjs`](node/webhook-receiver.mjs) check the signature.

**Is Sparetext open source?**
In part. The Android app that sends and receives is open source under GPL-3.0 in [sparetext-android](https://github.com/eliasayele/sparetext-android), and these examples are MIT licensed. The service, the iPhone app and the Mac app are closed, so there is no server for you to run.

## Good to know

- Texts from a personal SIM suit reminders, alerts, one-time codes and conversations with people who know your number. Carriers filter bulk A2P marketing sent from personal numbers, so for blasts, short codes or a delivery guarantee, use a registered sender. Where US 10DLC registration does and doesn't come in: [Can you send texts without 10DLC registration?](https://sparetext.dev/blog/send-sms-without-10dlc)
- An Android phone sends about 30 SMS parts a minute (Android's own limit). A long text is split into concatenated parts: 160 GSM-7 characters fit in one part, 153 in each part after that, and 70 or 67 for UCS-2 (emoji and many non-Latin scripts). One emoji or curly quote switches the whole text to UCS-2: [why one emoji can double your SMS](https://sparetext.dev/blog/why-one-emoji-can-double-your-sms).
- A text that says `delivered` can still go missing on the other phone, in a spam filter for one. What the carrier's report can and can't tell you, and how to catch texts nobody confirmed: [SMS delivered but not received](https://sparetext.dev/blog/sms-delivered-but-not-received).
- Replies sent over RCS never reach Sparetext. Turn RCS chats off on a phone that receives replies.
- Webhook URLs must be public `https` addresses. Without one, poll with `GET /api/v1/messages?order=asc` ([`node/read-new-texts.mjs`](node/read-new-texts.mjs)).

## More

- [sparetext-android](https://github.com/eliasayele/sparetext-android), the open source Android app, and [sparetext-mcp](https://github.com/eliasayele/sparetext-mcp), the MCP server for AI agents
- [API reference](https://sparetext.dev/docs) with every endpoint, webhook event and error
- [OpenAPI 3.1 spec](https://sparetext.dev/openapi.json) for n8n, Make and code generators
- [MCP server card](https://sparetext.dev/.well-known/mcp.json) and [llms.txt](https://sparetext.dev/llms.txt)
- Guides: [receive SMS by webhook](https://sparetext.dev/receive-sms-webhook), [OTP codes](https://sparetext.dev/sms-otp-verification), [n8n](https://sparetext.dev/n8n-sms), [Home Assistant](https://sparetext.dev/home-assistant-sms), [AI agents](https://sparetext.dev/ai-agent-send-sms), [sending from an iPhone through an API](https://sparetext.dev/send-sms-from-iphone-api), [setting up an iPhone as an SMS gateway](https://sparetext.dev/iphone-sms-gateway)
- Walkthroughs: [SMS alerts from Uptime Kuma](https://sparetext.dev/blog/uptime-kuma-sms-alerts), [SMS from WordPress and WooCommerce](https://sparetext.dev/blog/send-sms-from-wordpress), [an SMS reply bot with webhooks](https://sparetext.dev/blog/build-an-sms-reply-bot-with-webhooks)
- Choosing a gateway: [Android SMS gateway apps compared](https://sparetext.dev/blog/android-sms-gateway-apps-compared) (textbee, httpSMS, SMSGate, Sparetext and Twilio, with links to the sources and what each one does better) and [SMS MCP servers compared](https://sparetext.dev/blog/sms-mcp-servers-compared)
- The MCP server on Glama: [![Sparetext MCP connector](https://glama.ai/mcp/connectors/dev.sparetext/sparetext/badges/score.svg)](https://glama.ai/mcp/connectors/dev.sparetext/sparetext)
- Questions and what people build: [r/sparetext](https://www.reddit.com/r/sparetext/), [Discord](https://discord.gg/gTK3F4y3v7), or hello@sparetext.dev

## License

[MIT](LICENSE)
