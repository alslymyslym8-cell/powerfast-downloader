# Device tests — API 35 (emulator)

> **Evidence: emulator, class D — not a real device; power cut = host kill of the emulator process, host page cache may retain writes the guest did not flush**

| Spike | Run status | Verdict |
|---|---|---|
| SETUP | ERROR | setup failed: [Errno 2] No such file or directory: '/home/runner/.android/avd/pf35.avd/config.ini' |
