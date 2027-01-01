# Privacy policy and data-safety statement (C-0389)

The same text is in the app: More → Privacy and about (Arabic and English, `r1ac_p_policy_body`, `r1ac_p_safety_body`,
`r1ac_p_store_body`), and a short form is shown at first launch.

- **On the device only:** download list, settings, event log, sign-in data (AES-GCM under an Android Keystore key).
- **Connections:** only the servers of links the user adds, the user's proxy, torrent trackers/peers of torrents the user
  adds, and the update source the user configured — only when the update check is on.
  archive.org gets a dead link only when the user presses "Look for a copy"; links with a token or login are never sent.
  The OpenTimestamps servers get a salted fingerprint of a file, never the file, only when the user asks for a time proof.
  "Polite speed" times a connection to the server the download already uses, never another one.
  "Phones nearby" sends files straight to a phone in the same network, its hotspot or its camera; each transfer needs a
  secret code shown on the sending phone. Camera, microphone and Bluetooth are used only after a press and nothing they
  hear or see is stored. A phone that lends mobile data sees the names of sites (https only), never the content.
  Optional, and only after a press: AcoustID gets a fingerprint of a song and its length with the user's key; the assistant
  service the user chose gets the wish and the pages it opens (also for repairing a site recipe), and the search page gets
  the search words; speech models come from alphacephei.com and the sound stays on the phone; Usenet uses the user's own
  server; the Tor test opens check.torproject.org; model pages are read from huggingface.co. A followed page is opened
  regularly until the user removes it. The game update store and the recording team work inside the home network only.
  Visited pages (never private tabs or pages with a password field) and web calls are kept only when switched on, on the
  phone only. Keys and passwords of these services are encrypted like all sign-in data.
  "Text your home phone" (off by default) reads an arriving SMS only to see whether it comes from a number you trust and
  begins with your secret word; other messages are not kept, logged or sent anywhere. Its answers are SMS to that number
  and contain file names. The numbers and the word are encrypted on the phone.
- **Never:** ads, trackers, analytics, accounts, personal-data collection, automatic crash upload.
- **Data collected:** none. **Data shared:** none. **In transit:** https with certificate validation always;
  http only for links the user chose, and it can be switched off.
- **Private folder:** files the user saves there are in the app's internal storage, which other apps, file managers and the
  gallery cannot read, and show only after a password (stored as a salted PBKDF2 hash) or, when switched on, a fingerprint.
  The files are not encrypted with that password. Uninstalling the app or clearing its data deletes them. Another app
  reads one only when the user opens it there. Exports and diagnostic reports leave private downloads out.
- **Backups:** Android system backup is off (CR-1); exports never contain credentials.
- **Deleting:** "Clear all app data" or uninstalling.
- **Distribution:** outside the Play Store; DRM-protected content, access-control bypass and key extraction are refused
  on every channel (Circumvention_Exclusions.md).
