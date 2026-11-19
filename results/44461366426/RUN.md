# Device tests run

> **Evidence: emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush**

- Run: https://github.com/alslymyslym8-cell/powerfast-downloader/actions/runs/44461366426
- Commit: e76ccc882b23a25cc965987e6f46f98d8f12ad1d
- Inputs: `{}`
- API levels with results: 30, 34, 35

| API | Spike | Run status | Verdict |
|---|---|---|---|
| 30 | SETUP | ERROR | setup failed: [Errno 2] No such file or directory: '/home/runner/.android/avd/pf30.avd/config.ini' |
| 34 | SETUP | ERROR | setup failed: [Errno 2] No such file or directory: '/home/runner/.android/avd/pf34.avd/config.ini' |
| 35 | SETUP | ERROR | setup failed: [Errno 2] No such file or directory: '/home/runner/.android/avd/pf35.avd/config.ini' |
