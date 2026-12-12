# Checks a webhook's signature. In Rails: from_sparetext?(request.raw_post, request.headers["X-Sparetext-Signature"], ENV.fetch("SPARETEXT_WEBHOOK_SECRET"))
require "openssl"

# True when a request really came from Sparetext. Pass the body exactly as it arrived.
def from_sparetext?(raw, header, secret, now: Time.now.to_i)
  header = header.to_s # nil when the request isn't signed at all
  t = header[/(?:\A|,)t=(\d+)/, 1]
  return false if t.nil? || (now - t.to_i).abs > 300 # missing, or a replayed old request

  want = OpenSSL::HMAC.hexdigest("SHA256", secret, "#{t}.#{raw}")
  header.scan(/v1=([0-9a-f]{64})/).flatten.any? { |got| OpenSSL.secure_compare(want, got) }
end
