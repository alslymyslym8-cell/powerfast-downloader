# Text your home phone

You are out without internet. You send an SMS to the phone at home, it downloads the link on Wi-Fi and answers when the
file is ready. Settings → Advanced download settings → Smart features → Text your home phone. Off by default.

| You send | What happens |
|---|---|
| `word https://…` (up to 5 links, magnet and .torrent too) | Added to the list; an answer when it is finished or fails |
| `word status` / `word حالة` | What is running, waiting, paused, failed |
| `word pause` / `word توقف` | Pauses everything |
| `word resume` / `word استمر` | Continues everything |

## Rules

- SMS senders can be forged, so an order needs a trusted number **and** the secret word in front. Everything else is
  ignored without an answer, and is not stored or logged. The numbers and the word are encrypted (Android Keystore).
- At most 40 links and 40 answers a day, so a fault cannot fill the phone or empty its credit.
- Web pages, video pages and HLS/DASH links that need a choice of quality get a "failed" answer with the reason.
- The phone outside needs no permission: the app writes the message and opens the messages app.

## Limits of Android

- Android 13 and later may refuse the SMS permission to an app installed from a file until the user opens App info → ⋮ →
  "Allow restricted settings".
- Android 8.0 alone also asks for the "phone" permission before it sends the answers. Later versions do not ask.
- After a restart nothing arrives until the phone was unlocked once. After "Force stop" nothing arrives until the app is
  opened.
- With battery optimisation on, Android may start the download a little later.

## Code and tests

`core/unique/TextOrder.kt` (rules, `TextOrderTest`), `app/sms/HomePhone.kt`, `app/sms/HomePhoneScreen.kt`.
`tools/home_phone_emulator.sh` sends real SMS to emulators while the app is not running
(`.github/workflows/home-phone-emulator.yml`). Not tried on a real phone or SIM card.
