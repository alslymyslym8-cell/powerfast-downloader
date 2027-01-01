# Changes to Mister Download Manager's source

`upstream/` is Mister Download Manager 0.6.1 (GPL-3.0-or-later, by Ahmed Nefzaoui; `upstream/LICENSE`,
`upstream/ATTRIBUTION.md`), copied from the Powerfast-2 repository's `engine/mdm` (its commit 5cdb673).
Everything in `upstream/` is as it was there, except what this file lists. `ffi/` and the rest of
`mdm-engine/` are PowerFast's own, under the same licence (`libpfmdm.so` links the engine).

Every changed line in `upstream/` carries a comment that starts with `PowerFast:`.

## Left out of the copy

- `target/`, `.git/`, `website/`, `docs/images/` (not needed by the build).
- `i18n/<language>.tsv` for every language but English (`i18n/en.tsv`): 89 catalogs, 75 MB. The app's
  build script packs whichever catalogs are in `i18n/`, so the engine is built with English only. The
  engine draws no window here; its texts reach PowerFast only in a few answers of the automation API
  (an error's words). `i18n/languages.tsv`, `i18n/style/` and `i18n/terms/` are kept (the build reads
  the first).

## Changed files

1. `Cargo.toml` (the workspace): `members = ["crates/*", "../ffi"]`, so `ffi/` (the crate `pfmdm`)
   builds as a member with the workspace's lock file, `[patch]` entries and release profile.
2. `Cargo.lock`: one entry added, for `pfmdm` (it names `mdm-tools` among its dependencies, for `ffi/`'s
   call of `mdm_tools::android::init`). No dependency's version changed (`cargo build --locked`).
3. `crates/app/src/lib.rs`: three public functions added, `embedded_main(args)`, `embedded_stop()` and
   `embedded_stop_reset()`. `embedded_main` takes the same steps as the desktop's `main` takes around a
   `--headless` run (the clock's thread, `headless::main`, the log flushed), with the arguments given to
   it instead of the process's command line. Nothing existing is changed.
4. `crates/app/src/headless.rs` (`--headless`, the app without a window): a new flag, `--embedded`,
   for a run inside another program's process. With it, and only with it:
   - `headless::stop()` ends the run as SIGTERM ends a server's (the list is saved, `main` returns):
     two statics (`EMBEDDED_STOP`, `EMBEDDED_WAKE`), one more condition in the loop's exit test;
   - the SIGTERM/SIGINT handlers are not installed (the process and its signals are the app's);
   - the remote control keeps its saved setting (off by default) instead of being forced on, so a phone
     opens no port on the local network that nobody asked for;
   - the update check is turned off (`settings.update_check = false`) and the helper programs are
     frozen (`mdm_tools::freeze_helpers()`: none is downloaded), as MDM's own Google Play edition does;
   - on Android, downloads' resume states are kept in `<data>/states`, not beside the files in shared
     storage (`mdm_engine::state::keep_states_in`), as MDM's own Android app does.
   Without `--embedded` the function behaves as before.
5. `crates/app/build.rs`: the commit the engine's log names is taken from the `PFMDM_COMMIT`
   environment variable when it is set (`build-engine.sh` sets `powerfast`), before `git rev-parse`:
   inside this repository git would answer with PowerFast's commit, which is not MDM's.

## Not changed, but chosen in `ffi/`

- `mdm-app` is built with its default features (the browser-like connection, BoringSSL) and not with
  `play`: the full edition.
- eframe's `android-game-activity` backend is turned on because winit and eframe don't build for
  Android without it (eframe's `accesskit` needs that one). No activity is declared, nothing is drawn,
  and `android_main` in `ffi/src/lib.rs` is empty. The library therefore still exports GameActivity's
  JNI symbols (`Java_com_google_androidgamesdk_GameActivity_*`), which nothing calls.
- The helper programs: `ffi/src/lib.rs` calls upstream's own `mdm_tools::android::init` with the
  application's `nativeLibraryDir` when the APK carries `libpython.so` (`HELPERS.md`); no file in
  `upstream/` is changed for it. They stay frozen (change 4): the engine uses the yt-dlp and ffmpeg
  in the APK and downloads none.
