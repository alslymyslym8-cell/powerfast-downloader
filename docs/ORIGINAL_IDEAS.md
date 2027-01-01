# The 22 original ideas

Where: **More > Smart features > Original ideas** lists all of them. What belongs to one download is also in its tools, and
what helps before a download is in the add sheet. Logic: `core/.../ideas` (pure Kotlin) and `streams-core/.../sharp`; Android:
`app/.../ideas`, `downloads/.../ideas`. Tests: `IdeasTest`, `SharpLaterTest`, `tools/shrinker/test_shrink.py` on a computer and
`IdeasOnDeviceTest` in the whole app on Android emulators (`ideas-emulator.yml`).

"Emulator" below means a test on an emulator covers it. "Code" means only the logic is tested. Nothing here was ever run on a
real phone.

| # | Idea | What it does | Tested | Limits |
|---|---|---|---|---|
| 1 | Ghost files | Removes a finished file and keeps its name. The app, or any app through Android's file picker, downloads it again when it is opened; it counts as back only with the same SHA-256. | Emulator | Refused for temporary links, logins, links in the home network, files under 1 MB. If the site deletes the file later, it is gone; the screen says so. |
| 2 | Taste before download | Nine pictures from the whole film through its index. | Emulator | MP4/MOV with an index, on sites that give ranges. |
| 3 | Whole film first, sharp later | HLS/DASH: small version first, watchable at once, then replaced part by part, then saved. | Emulator | All versions must be cut at the same places, else it says why not. No live, no protected streams. |
| 4 | Future slider | Plays the queue forward with the app's rules and the speeds measured at each hour; gives a range. | Code | Needs a few downloads before it knows the line. |
| 5 | Hand over while downloading | A phone nearby takes the file while it still comes in. | Emulator (both ends on one phone) | Same Wi-Fi. |
| 6 | Find the minute | Searches subtitles and cuts out only that minute. | Emulator | Subtitles in the MP4, beside it, or a link given by the user. |
| 7 | Lecture mode | Sound as M4A and every new slide as a PDF page with its time. | Emulator | Says so when it saves little. |
| 8 | Just these pages | Takes pages out of a far PDF. | Emulator | Not for locked PDFs. |
| 9 | Regret meter | How many files like this were opened. | Code | Counts only what is opened from this app. |
| 10 | Ready before class | Files linked in tomorrow's calendar. | Code | A few times a day on Wi-Fi, when Android allows. |
| 11 | Balance that reads itself | Asks the operator by short code and compares with the queue. | Code | Needs a real SIM; codes that open a menu do not work with Android's interface. Codes that change the line are refused. |
| 12 | Family brake | A page in the home Wi-Fi with one button: ten minutes at 32 KB/s. | Emulator | Six times an hour. Not for the separate MDM engine. |
| 13 | What changed? | Word differences between the old and the new version of a document. | Emulator | PDF, DOCX, PPTX, ODT, HTML, text. Not for scans. |
| 14 | Feel the progress | Shake, and the progress comes as beats. | Code | Needs a real phone; strength and sensor differ. |
| 15 | The picture develops | A poster that gets its colour with the bytes; also as live wallpaper. | Emulator (the drawing) | The wallpaper itself is not tested. |
| 16 | A face for every file | Emblem and six letters from the SHA-256. | Code | It helps people compare; it is not a security check. |
| 17 | Point at the link | Reads a printed link and asks the site about letters that look alike. | Emulator (a drawn picture) | The camera itself needs a real phone. |
| 18 | Sticker switch | NFC stickers: start all, pause all, or a link with its fingerprint. | Emulator (the message of a sticker) | Writing and touching need a real phone with NFC. A link is always shown before it downloads. |
| 19 | Downloader that repairs itself | Records a failed page without private data, asks the user's assistant for new steps, tries them on the recording, the user approves. | Code | Needs the assistant to be set up. |
| 20 | One download for a classroom | One phone sends by multicast, all receive; lost packets are repaired together. | Code, and the network part on one emulator | Some access points block or slow multicast; needs a try with several phones. |
| 21 | Downloads from the sky | Takes files out of a .ts recording: DSM-CC carousels and ZIPs. | Code (made recordings) | Toosheh does not publish its packing, so its channel may not work. |
| 22 | Shrink it before it crosses | `tools/shrinker/powerfast_shrink.py` on a home computer; the phone gets the small film. | Computer side and protocol | Needs Python 3 and ffmpeg; same network or VPN, the line is signed but not encrypted. |

Rules kept: no DRM or access control is bypassed, downloaded files are never executed, cookies and logins are not written to
logs or recordings, permissions are asked for only when a button needs them.
Files in the private folder take no part in the ideas: no picture, no older copy, no ghost, no hand-over.
