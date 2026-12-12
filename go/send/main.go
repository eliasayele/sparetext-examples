// Sends one text from your own phone. Standard library only.
//
//	SPARETEXT_API_KEY=spt_live_... go run ./send +12025550123 "Your order is ready for pickup."
package main

import (
	"bytes"
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"
	"time"
)

// server is Sparetext, unless SPARETEXT_SERVER points somewhere else.
func server() string {
	if s := os.Getenv("SPARETEXT_SERVER"); s != "" {
		return s
	}
	return "https://sparetext.dev"
}

func main() {
	if len(os.Args) != 3 {
		log.Fatal("usage: go run ./send +12025550123 \"Your order is ready for pickup.\"")
	}
	payload, _ := json.Marshal(map[string]string{"to": os.Args[1], "text": os.Args[2]})
	req, _ := http.NewRequest("POST", server()+"/api/v1/messages", bytes.NewReader(payload))
	req.Header.Set("x-api-key", os.Getenv("SPARETEXT_API_KEY"))
	req.Header.Set("content-type", "application/json")

	client := &http.Client{Timeout: 15 * time.Second}
	res, err := client.Do(req)
	if err != nil {
		log.Fatal(err) // the network failed: no answer at all
	}
	defer res.Body.Close()

	var body struct {
		BatchID  string
		Messages []struct{ ID, Status, DeviceName string }
		Error    struct{ Code, Message string }
	}
	if err := json.NewDecoder(res.Body).Decode(&body); err != nil {
		log.Fatal(err)
	}
	if res.StatusCode >= 400 {
		log.Fatalf("%d %s: %s", res.StatusCode, body.Error.Code, body.Error.Message)
	}
	fmt.Println(body.Messages[0].ID, body.Messages[0].Status, "on", body.Messages[0].DeviceName)
}
