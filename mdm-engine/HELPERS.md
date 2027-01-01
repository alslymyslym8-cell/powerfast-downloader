# The engine's helper programs (video look-ups)

A video look-up (`video_lookup` in the automation API) runs yt-dlp; joining a video with its sound,
and most conversions, run ffmpeg. On Android a program runs only from the folder the system installs
an APK's native libraries into (`applicationInfo.nativeLibraryDir`), so the helpers ship in the APK
as `lib*.so` files, exactly as Mister Download Manager's own Android app ships them
(`upstream/android/app/build.gradle.kts`, `upstream/crates/tools/src/android.rs`). Nothing is
downloaded at run time: the embedded engine's helpers are frozen (`PATCHES.md`), so a newer yt-dlp
comes only with a new build of the app.

## What is in `helpers/`

| File (per ABI, `helpers/jniLibs/<abi>/`) | What | Where it comes from |
|---|---|---|
| `libpython.so`, `libpython.zip.so` | Python 3.12.11: the program, and a zip of its standard library, its libraries (OpenSSL, SQLite, readline…), mutagen, pycryptodomex and a CA list | youtubedl-android 0.18.1, Maven Central `io.github.junkfood02.youtubedl-android:library:0.18.1` (the AAR's `jni/<abi>/`), the same artifact and version upstream takes |
| `libqjs.so` | QuickJS 2025-04-26, the JavaScript runtime yt-dlp is told of (`--js-runtimes quickjs:`) | the same AAR |
| `libytdlp.zip.so` | yt-dlp 2026.12.12, the release's zipapp (Python code; it carries yt-dlp-ejs) | `github.com/yt-dlp/yt-dlp/releases/download/2026.12.12/yt-dlp`, SHA-256 `64dc23fc…9a07cf`, from the release's own `SHA2-256SUMS` (upstream pins 2026.11.23). The CI build of the app takes a newer stable release when there is one (`helpers/update-ytdlp.sh`) |
| `libffmpeg.so`, `libffprobe.so`, `libavcodec.so`, `libavfilter.so`, `libavformat.so`, `libavutil.so`, `libswresample.so`, `libswscale.so` | ffmpeg 9.1 with only the parts MDM uses (`upstream/tools/ffmpeg/components.txt`), LAME 3.100, Opus 1.6.1, libvpx 1.16.0, OpenH264 2.7.0, dav1d 1.5.5 and OpenSSL 3.5.10 linked in | built here from source with NDK 28.2.13676358 by upstream's recipe `upstream/tools/ffmpeg/build.sh`, with `helpers/ffmpeg-build.diff` applied (below) |

`helpers/SHA256SUMS` lists every file. `helpers/get-helpers.sh` fetches and builds them again.
`helpers/assets/licenses/mdm-helpers/` holds the licences, and goes into the APK's assets.
7-Zip (`lib7zz.so`), which upstream's app also carries for 7z and RAR archives, is not included.

### How the ffmpeg here differs from upstream's

Upstream's recipe downloads ffmpeg, Opus and dav1d from ffmpeg.org, xiph.org and videolan.org. The
machine these files were built on reaches none of the three, so `helpers/ffmpeg-build.diff` takes
the same versions from the projects' own GitHub repositories instead (the tags `n9.1`, `v1.6.1` and
`1.5.5`; their archives' SHA-256 are in the diff), and makes Opus's `configure` with autoreconf, as
a tag's archive has none. LAME, libvpx, OpenH264 and OpenSSL are the files upstream pins, with the
digests upstream pins. Nothing else differs: the component list and the configure line are
upstream's (`helpers/assets/licenses/mdm-helpers/ffmpeg/README-<abi>.txt` has both). A build on
GitHub Actions can use upstream's recipe as it is (`get-helpers.sh` without `PFMDM_FFMPEG_GITHUB`).

## How the engine finds them

1. `MdmNative.start` (`ffi/src/lib.rs`) asks Android for the application's `nativeLibraryDir`
   (`ActivityThread.currentApplication().getApplicationInfo().nativeLibraryDir`; no new argument).
2. If `libpython.so` is a file there, it calls `mdm_tools::android::init(nativeLibraryDir, dataDir,
   cacheDir)` just before the engine's thread starts, as upstream's app does
   (`upstream/crates/android/src/lib.rs` `use_folders`). If it is not, nothing is done and the engine
   runs as before, answering a video look-up with `no-ytdlp`.
3. `init` unpacks `libpython.zip.so` once per APK into `<dataDir>/helpers/python` (files made
   read-only), and makes `<dataDir>/helpers/bin/{python,ffmpeg,ffprobe,qjs}`, links to the APK's
   programs. Python's libraries are loaded from there; only the programs must be in
   `nativeLibraryDir`.
4. The engine then takes `libytdlp.zip.so` as its yt-dlp (`mdm_tools::installed`, before any other),
   runs it as `libpython.so libytdlp.zip.so …` with `PYTHONHOME`, `LD_LIBRARY_PATH`, `SSL_CERT_FILE`,
   `HOME`, `TMPDIR` and `PATH` set (`mdm_tools::android::command`), and takes
   `<dataDir>/helpers/bin/ffmpeg` as its ffmpeg (`mdm_tools::ffmpeg::installed`).

No file in `upstream/` was changed for this.

## What the app module must do

The system must extract the APK's native libraries on install, or there is no file to run.
`src/main/AndroidManifest.xml` declares `android:extractNativeLibs="true"`, which the manifest
merger carries into the app. Two things in the app module decide the rest:

- `app/build.gradle.kts` has `packaging { jniLibs.useLegacyPackaging = false }` (for 16 KB pages).
  Without a manifest value, the Android Gradle plugin then writes `extractNativeLibs="false"` into
  the app's manifest, and no helper could run. With this module's `extractNativeLibs="true"` merged
  in, the libraries should be extracted while staying uncompressed in the APK (the APK grows by the
  files' full size, about 74 MB for two ABIs, and the phone holds them twice). **That combination
  has not been built or checked**: after a build, look for `android:extractNativeLibs="true"` in
  `app/build/intermediates/merged_manifests/<variant>/…/AndroidManifest.xml`. The setting known
  to work (it is upstream's, and this module's test APK's) is `useLegacyPackaging = true`, which
  also compresses them (about 32 MB for two ABIs). Every library here and libpfmdm.so is linked
  for 16 KB pages either way.
- If the app's own manifest ever sets `android:extractNativeLibs="false"`, the helpers stop running
  (the engine then logs `no helper programs in …` under the tag `pfmdm`).

`-Ppfmdm.helpers=false` builds the module without `helpers/`.

## Licences

The helpers are separate programs the engine starts; none is linked into libpfmdm.so or the app.
They are committed files, not Gradle dependencies, so the repository's licence check (the `licence`
CI job, Apache-2.0/MIT/BSD only) does not see them. The texts are in
`helpers/assets/licenses/mdm-helpers/`.

| File | Licence |
|---|---|
| `libpython.so`, `libpython.zip.so` | The build is youtubedl-android's: GPL-3.0 (`LICENSE-youtubedl-android-GPLv3.txt`). Python itself: PSF-2.0 (`LICENSE-python.txt`). The zip also holds, built by Termux: OpenSSL (Apache-2.0), SQLite (public domain), zlib (Zlib), bzip2 (bzip2 licence), xz's liblzma (0BSD), libffi and expat (MIT), ncurses (X11), **readline and gdbm (GPL-3.0-or-later)**, libc++ (Apache-2.0 with LLVM exception), Termux's libandroid-support and libandroid-posix-semaphore, **mutagen (GPL-2.0-or-later)**, pycryptodomex (BSD-2-Clause and public domain), and Mozilla's CA list (MPL-2.0). The zip carries no licence texts of its own; these are the licences the projects publish. |
| `libqjs.so` | MIT (`LICENSE-quickjs.txt`) |
| `libytdlp.zip.so` | Unlicense (`LICENSE-yt-dlp.txt`); yt-dlp-ejs inside it: Unlicense, with meriyah (ISC) and astring (MIT) in its script (`LICENSE-yt-dlp-ejs.txt`) |
| `libffmpeg.so`, `libffprobe.so`, `libav*.so`, `libsw*.so` | **LGPL-3.0-or-later** (`ffmpeg/LICENSE-ffmpeg.txt`, `ffmpeg/LICENSE-ffmpeg-GPLv3.txt`): ffmpeg without its GPL parts, with OpenSSL 3 (Apache-2.0), LAME (LGPL-2.0-or-later), Opus, libvpx, OpenH264 built from source, and dav1d (BSD). Sources and the configure line: `ffmpeg/README-<abi>.txt`. |

The engine is GPL-3.0-or-later already (`README.md`); the Python bundle adds GPL-3.0 programs and
ffmpeg an LGPL-3.0 one. An app that ships them must offer their source: the recipe and pinned
sources above are that for ffmpeg; youtubedl-android's repository is it for Python and QuickJS.

## Not tested here

Nothing in this file has run on Android yet. `EngineOnDeviceTest.helpersRunAndTheEngineFindsYtDlp`
runs each program on the emulator and looks up a page the test serves itself
(`.github/workflows/mdm-emulator.yml`, x86_64, API 26, 34 and 35); the arm64 files are checked by
nothing until they run on a phone. `upstream/tools/ffmpeg/test.py run <libs> <media> --adb <serial>`
is upstream's own test of every ffmpeg command line MDM and yt-dlp use; it has not been run on
these files.

## Updating on GitHub Actions (a sketch, not a committed workflow)

```yaml
name: MDM helpers
on: workflow_dispatch
permissions:
  contents: read
jobs:
  helpers:
    runs-on: ubuntu-24.04
    timeout-minutes: 90
    steps:
      - uses: actions/checkout@v4
      - run: |
          sudo apt-get update -q
          sudo apt-get install -y -q --no-install-recommends nasm meson ninja-build pkg-config zip
          yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "ndk;28.2.13676358"
      - run: ANDROID_NDK_ROOT="$ANDROID_HOME/ndk/28.2.13676358" mdm-engine/helpers/get-helpers.sh
      - run: cd mdm-engine/helpers/jniLibs && sha256sum */* | tee ../SHA256SUMS
      - uses: actions/upload-artifact@v4
        with:
          name: mdm-helpers
          path: mdm-engine/helpers/
```

To move to a newer yt-dlp: run `helpers/update-ytdlp.sh --pin`. It takes the newest stable release, checks it
against the release's `SHA2-256SUMS`, and writes the version, the digest and `SHA256SUMS`. `ci.yml` runs the
same script (without `--pin`) before it builds the APK, so each new APK starts with the current yt-dlp; when
the script fails, the committed one is used. The app itself still downloads no program.
