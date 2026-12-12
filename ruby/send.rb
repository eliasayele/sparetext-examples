# Sends one text from your own phone. Standard library only.
#   SPARETEXT_API_KEY=spt_live_... ruby send.rb +12025550123 "Your order is ready for pickup."
require "net/http"
require "json"

abort 'usage: ruby send.rb +12025550123 "Your order is ready for pickup."' unless ARGV.size == 2
uri = URI("#{ENV.fetch("SPARETEXT_SERVER", "https://sparetext.dev")}/api/v1/messages")
payload = { to: ARGV[0], text: ARGV[1] }

res = Net::HTTP.start(uri.host, uri.port, use_ssl: uri.scheme == "https",
                      open_timeout: 5, read_timeout: 15) do |http|
  http.post(uri.path, payload.to_json,
            "x-api-key" => ENV.fetch("SPARETEXT_API_KEY"),
            "content-type" => "application/json")
end

body = JSON.parse(res.body)
abort "#{res.code} #{body["error"]["code"]}: #{body["error"]["message"]}" unless res.is_a?(Net::HTTPSuccess)
pp body["messages"].first.slice("id", "status", "deviceName")
