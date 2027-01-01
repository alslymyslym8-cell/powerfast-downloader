# :mdm-engine

The Mister Download Manager (MDM) 0.6.1 engine as a native Android library, `libpfmdm.so`, run without
a window and started from Kotlin (`com.powerfast.mdmengine.MdmNative`). Licence: GPL-3.0-or-later
(`upstream/LICENSE`); third parties in `upstream/ATTRIBUTION.md`.

| Path | What |
|---|---|
| `src/main/kotlin/.../MdmNative.kt` | `start(dataDir, downloadsDir, cacheDir): Int`, `stop()` |
| `src/main/jniLibs/<abi>/` | the built `libpfmdm.so` and the NDK's `libc++_shared.so` (committed) |
| `ffi/` | the Rust crate `pfmdm`: the two JNI functions, and its tests |
| `upstream/` | MDM's source, with the changes `PATCHES.md` lists |
| `libs/rustls-platform-verifier-0.2.0.jar` | the Java half of the engine's HTTPS certificate checks |
| `helpers/` | the programs video look-ups need, as `lib*.so` files: Python with yt-dlp, QuickJS, ffmpeg (`HELPERS.md`: sources, licences, how the engine finds them) |
| `build-engine.sh` | rebuilds the libraries with cargo-ndk (`./gradlew :mdm-engine:cargoBuildEngine`) |

## What `start` returns

0: starting, or already running. 1: a path is empty or not absolute. 2, 3, 4: the data, downloads or
cache folder can't be made or written. 5: the engine already ran in this process with another data
folder. 6: its thread could not start. 7: an earlier `stop` hasn't finished. 8: Android's certificate
checks could not be set up. 9: a string could not be read, or the start panicked.

After 0 the engine writes `ipc.json` (`{"port", "token", "pid"}`) into `dataDir`, usually within a
tenth of a second. `start` deletes the previous run's `ipc.json` before it returns, and the engine
deletes its own when it stops, so a file that is there belongs to a running engine.

## Tests (on a computer, not on Android)

    cd upstream
    CARGO_TARGET_DIR=/tmp/pfmdm-host-target cargo test -p pfmdm --test engine -- --nocapture

starts the engine as `MdmNative.start` does, asks it what `MdmClient` asks, downloads a file from a
server on the same computer, stops it and starts it again. `ffi/tests/jvm/JvmHarness.java` does the
first part from a JVM through the real `MdmNative` class (its header says how to run it).
