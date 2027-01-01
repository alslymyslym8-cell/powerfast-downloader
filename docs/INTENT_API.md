# PowerFast Downloader — interface for other apps (FR-293)

R1a Team C. Status (D-107): built and JVM-tested for parsing; not yet run on a device, so **Partially Supported**.

## 1. Add a download

Start the launcher activity with action `com.powerfast.downloader.action.ADD`. The add sheet opens with the
values filled in and **the user confirms**; nothing starts by itself (NFR-SAF-04).

| Extra | Type | Meaning |
|---|---|---|
| `url` or `android.intent.extra.TEXT` | String | One http/https link |
| `name` or `com.android.extra.filename` | String | File name (only the last path part is used) |
| `folder` | String | Sub-folder of public `Download` for this file (relative; `..` is removed) |
| `headers` | Bundle | Header name → value. Accepted names: Referer, User-Agent, Cookie, Authorization, Accept, Accept-Language, Origin. Values with line breaks are dropped |
| `referer`, `user_agent`, `cookie` | String | The same as single extras |
| `links` | String[] | Several links: a confirmation dialog lists them, then they are added with the default settings |
| `com.dv.get.ACTION_LIST_ADD` | String | List in the ADM format `url<info>name<line>url…` (read as an extra; the foreign action name is not registered) |
| `com.dv.get.ACTION_LIST_PATH` | String | Folder for that list; only the part after `/Download/` is used |

```
adb shell am start -a com.powerfast.downloader.action.ADD -p com.powerfast.downloader \
  --es url "https://example.com/file.zip" --es name "file.zip" --es folder "Work" --es referer "https://example.com/"
```

Other ways in: `ACTION_SEND` (text/plain), `ACTION_SEND_MULTIPLE` (text/*), `ACTION_VIEW` for http/https file links,
magnet links and .torrent files.

## 2. Start all / pause all

Off by default. The user turns on **Settings → Other apps → Allow other apps to start and pause downloads**.
Then a broadcast to the package works from another app or from adb on Android 8+:

```
adb shell am broadcast -a com.powerfast.downloader.action.START_ALL -p com.powerfast.downloader
adb shell am broadcast -a com.powerfast.downloader.action.PAUSE_ALL -p com.powerfast.downloader
```

Adding without confirmation, deleting and exiting are never possible from outside. When Android does not allow a
foreground service from the background, the queue continues in a job (ADR-005).

## 3. Hooks for the other teams (one line each)

| Need | Call |
|---|---|
| Rename / change folder of one download (C-0297, C-0299) | `R1acRenameMoveDialog(item, onDismiss)` |
| "File missing" mark on a finished row (C-0302) | `item.id in R1acMissing.ids` |
| Toolbar colours the user chose (C-0219) | `TopAppBar(colors = r1acTopBarColors(), …)` |
| Confirmation with "Don't ask again" (C-0205) | `ConfirmDialog(id, title, text, confirmLabel, onConfirm, onDismiss)` |
| Folder picker | `FolderPickerDialog(initial, showSaveAsDefault, onPick, onDismiss)` |
