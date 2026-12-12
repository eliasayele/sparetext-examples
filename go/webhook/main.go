// Receives signed webhooks on :3000/hooks/sparetext and prints each text your phone gets.
//
//	SPARETEXT_WEBHOOK_SECRET=whsec_... go run ./webhook
package main

import (
	"crypto/hmac"
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"io"
	"log"
	"math"
	"net/http"
	"os"
	"regexp"
	"strconv"
	"time"
)

var (
	secret = []byte(os.Getenv("SPARETEXT_WEBHOOK_SECRET"))
	stamp  = regexp.MustCompile(`(?:^|,)t=(\d+)`)
	sigs   = regexp.MustCompile(`v1=([0-9a-f]{64})`)
)

func fromSparetext(raw []byte, header string) bool {
	m := stamp.FindStringSubmatch(header)
	if m == nil {
		return false
	}
	t, _ := strconv.ParseInt(m[1], 10, 64)
	if math.Abs(float64(time.Now().Unix()-t)) > 300 {
		return false // more than five minutes off: maybe a replayed request
	}
	mac := hmac.New(sha256.New, secret)
	mac.Write([]byte(m[1] + "."))
	mac.Write(raw)
	want := []byte(hex.EncodeToString(mac.Sum(nil)))
	for _, s := range sigs.FindAllStringSubmatch(header, -1) {
		if hmac.Equal(want, []byte(s[1])) {
			return true
		}
	}
	return false
}

func main() {
	http.HandleFunc("POST /hooks/sparetext", func(w http.ResponseWriter, r *http.Request) {
		raw, err := io.ReadAll(io.LimitReader(r.Body, 1<<20)) // the bytes exactly as they arrived
		if err != nil || !fromSparetext(raw, r.Header.Get("X-Sparetext-Signature")) {
			w.WriteHeader(http.StatusUnauthorized)
			return
		}
		var event struct {
			Type string
			Data struct {
				Message struct{ Contact, Text string }
			}
		}
		json.Unmarshal(raw, &event)
		if event.Type == "message.received" {
			log.Println(event.Data.Message.Contact, "said:", event.Data.Message.Text)
		}
		w.WriteHeader(http.StatusOK)
	})
	log.Fatal(http.ListenAndServe(":3000", nil))
}
