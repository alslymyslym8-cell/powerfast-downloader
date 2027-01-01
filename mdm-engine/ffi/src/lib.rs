//! `libpfmdm.so`: Mister Download Manager's engine without a window, inside the PowerFast
//! Android app's process.
//!
//! Kotlin's `com.powerfast.mdmengine.MdmNative` has two native functions, both here:
//!
//! - `start(dataDir, downloadsDir, cacheDir): Int` starts the engine on a thread of its own
//!   (which starts the engine's other threads) and returns at once: 0 when it is starting or
//!   already running, else one of the [`code`]s;
//! - `stop()` asks it to save its list and stop, and returns once it has (or after
//!   [`STOP_WAIT`]).
//!
//! The engine is the one `misterdownloadmanager --headless --data <dir> --downloads <dir>` runs
//! on a desktop (`mdm_app::embedded_main`, upstream/crates/app/src/headless.rs), with
//! `--embedded`: it writes `ipc.json` (`{"port", "token", "pid"}`) into the data
//! folder and answers one JSON line per connection on 127.0.0.1.

use std::path::{Path, PathBuf};
use std::sync::Mutex;
use std::time::{Duration, Instant};

/// What `start` returns.
pub mod code {
    /// Starting, or running already.
    pub const OK: i32 = 0;
    /// A folder's path is empty or not absolute.
    pub const BAD_PATH: i32 = 1;
    /// The data folder can't be made or written.
    pub const DATA_DIR: i32 = 2;
    /// The downloads folder can't be made or written.
    pub const DOWNLOADS_DIR: i32 = 3;
    /// The cache folder can't be made or written.
    pub const CACHE_DIR: i32 = 4;
    /// The engine ran in this process with another data folder: one process, one data folder.
    pub const OTHER_DATA_DIR: i32 = 5;
    /// The engine's thread could not start.
    pub const NO_THREAD: i32 = 6;
    /// An earlier run was asked to stop and hasn't yet.
    pub const STILL_STOPPING: i32 = 7;
    /// Android's certificate checks could not be set up (no application context yet, or the
    /// `org.rustls.platformverifier` classes are not in the app).
    pub const NO_TLS: i32 = 8;
    /// A string could not be read, or the start panicked.
    pub const FAILED: i32 = 9;
}

/// How long `stop` waits for the engine to save its list and end.
pub const STOP_WAIT: Duration = Duration::from_secs(8);

struct Run {
    thread: std::thread::JoinHandle<()>,
    data: PathBuf,
    stopping: bool,
}

/// The engine's thread, while there is one.
static RUN: Mutex<Option<Run>> = Mutex::new(None);

/// The data folder of this process's first start: the engine keeps it for the process's life
/// (`mdm_ipc::set_data_dir`).
static DATA: std::sync::OnceLock<PathBuf> = std::sync::OnceLock::new();

/// The folder, made if it isn't there, with a file written in it.
fn writable(dir: &Path) -> bool {
    if std::fs::create_dir_all(dir).is_err() {
        return false;
    }
    let probe = dir.join(format!(".pfmdm-write-test-{}", std::process::id()));
    let ok = std::fs::write(&probe, b"").is_ok();
    let _ = std::fs::remove_file(&probe);
    ok
}

/// Start the engine: what `MdmNative.start` does, after its strings are read.
pub fn start(data: &str, downloads: &str, cache: &str) -> i32 {
    start_with(data, downloads, cache, || {})
}

/// [`start`], with `before` run once the folders are accepted and just before the engine's
/// thread starts (Android: the APK's helper programs made known to the engine, [`helpers`]).
/// Not run when the engine runs already or can't start.
pub fn start_with(data: &str, downloads: &str, cache: &str, before: impl FnOnce()) -> i32 {
    let (data, downloads, cache) = (
        PathBuf::from(data),
        PathBuf::from(downloads),
        PathBuf::from(cache),
    );
    if ![&data, &downloads, &cache].iter().all(|p| p.is_absolute()) {
        return code::BAD_PATH;
    }
    let mut run = RUN.lock().unwrap_or_else(|e| e.into_inner());
    if let Some(r) = run.as_ref() {
        if !r.thread.is_finished() {
            return if r.stopping {
                code::STILL_STOPPING
            } else if r.data == data {
                code::OK
            } else {
                code::OTHER_DATA_DIR
            };
        }
        if let Some(r) = run.take() {
            let _ = r.thread.join();
        }
    }
    if DATA.get().is_some_and(|d| d != &data) {
        return code::OTHER_DATA_DIR;
    }
    if !writable(&data) {
        return code::DATA_DIR;
    }
    if !writable(&downloads) {
        return code::DOWNLOADS_DIR;
    }
    if !writable(&cache) {
        return code::CACHE_DIR;
    }
    let _ = DATA.set(data.clone());
    log_panics();
    // The last run's address: whoever reads ipc.json from now on reads this run's.
    let endpoint = data.join("ipc.json");
    let _ = std::fs::remove_file(&endpoint);
    let args: Vec<String> = [
        "--headless",
        "--embedded",
        "--data",
        &data.to_string_lossy(),
        "--downloads",
        &downloads.to_string_lossy(),
    ]
    .iter()
    .map(|s| (*s).to_owned())
    .collect();
    mdm_app::embedded_stop_reset();
    before();
    let spawned = std::thread::Builder::new()
        .name("pfmdm-engine".into())
        // The window's thread on a desktop is the program's main thread (8 MiB on Linux).
        .stack_size(8 << 20)
        .spawn(move || {
            let outcome = std::panic::catch_unwind(|| mdm_app::embedded_main(args));
            match outcome {
                Ok(c) if c == std::process::ExitCode::SUCCESS => {
                    log::info!("the engine stopped: its list is saved");
                }
                Ok(_) => log::error!(
                    "the engine could not start (the data folder is in use, or can't be used)"
                ),
                Err(p) => log::error!("the engine panicked: {}", panic_text(p.as_ref())),
            }
            let _ = std::fs::remove_file(&endpoint);
        });
    match spawned {
        Ok(thread) => {
            *run = Some(Run {
                thread,
                data,
                stopping: false,
            });
            code::OK
        }
        Err(e) => {
            log::error!("the engine's thread: {e}");
            code::NO_THREAD
        }
    }
}

/// Ask the engine to save its list and stop; returns once it has, or after [`STOP_WAIT`]
/// (false: it is still stopping). Nothing to do, and true, when it doesn't run.
pub fn stop() -> bool {
    let mut run = RUN.lock().unwrap_or_else(|e| e.into_inner());
    let Some(r) = run.as_mut() else {
        return true;
    };
    r.stopping = true;
    mdm_app::embedded_stop();
    let until = Instant::now() + STOP_WAIT;
    while !r.thread.is_finished() {
        if Instant::now() >= until {
            log::warn!("the engine is still stopping after {STOP_WAIT:?}");
            return false;
        }
        std::thread::sleep(Duration::from_millis(20));
    }
    if let Some(r) = run.take() {
        let _ = r.thread.join();
    }
    true
}

/// Whether the engine's thread runs.
pub fn running() -> bool {
    RUN.lock()
        .unwrap_or_else(|e| e.into_inner())
        .as_ref()
        .is_some_and(|r| !r.thread.is_finished())
}

/// A panic on any of the engine's threads, in the log too (logcat on Android, where nothing
/// reads the process's standard error), before the hook there was. Once per process.
fn log_panics() {
    static ONCE: std::sync::Once = std::sync::Once::new();
    ONCE.call_once(|| {
        let before = std::panic::take_hook();
        std::panic::set_hook(Box::new(move |info| {
            log::error!("panic: {info}");
            before(info);
        }));
    });
}

fn panic_text(payload: &(dyn std::any::Any + Send)) -> String {
    if let Some(s) = payload.downcast_ref::<&'static str>() {
        (*s).to_owned()
    } else if let Some(s) = payload.downcast_ref::<String>() {
        s.clone()
    } else {
        "a panic with no message".to_owned()
    }
}

// ---- JNI ------------------------------------------------------------------------------------

use jni::objects::{JObject, JString};
use jni::sys::jint;

/// `MdmNative.start(dataDir, downloadsDir, cacheDir): Int`.
#[unsafe(no_mangle)]
pub extern "system" fn Java_com_powerfast_mdmengine_MdmNative_start<'local>(
    mut env: jni::EnvUnowned<'local>,
    _this: JObject<'local>,
    data: JString<'local>,
    downloads: JString<'local>,
    cache: JString<'local>,
) -> jint {
    #[cfg(target_os = "android")]
    android_logger::init_once(
        android_logger::Config::default()
            .with_max_level(log::LevelFilter::Info)
            .with_tag("pfmdm"),
    );
    env.with_env(|env| -> jni::errors::Result<jint> {
        let (Ok(data), Ok(downloads), Ok(cache)) = (
            data.try_to_string(env),
            downloads.try_to_string(env),
            cache.try_to_string(env),
        ) else {
            return Ok(code::FAILED);
        };
        #[cfg(target_os = "android")]
        if let Err(e) = tls(env) {
            log::error!("Android's certificate checks: {e}");
            return Ok(code::NO_TLS);
        }
        // The APK's helper programs (yt-dlp's Python, ffmpeg), when it carries them: asked of
        // Android here, where there is a JNI environment, and given to the engine by `start`.
        #[cfg(target_os = "android")]
        let native_lib = match native_library_dir(env) {
            Ok(dir) => Some(dir),
            Err(e) => {
                log::warn!("the APK's helper programs are not looked for: {e}");
                None
            }
        };
        #[cfg(not(target_os = "android"))]
        let native_lib: Option<PathBuf> = None;
        let started = std::panic::catch_unwind(|| {
            start_with(&data, &downloads, &cache, || {
                if let Some(lib) = &native_lib {
                    helpers(lib, Path::new(&data), Path::new(&cache));
                }
            })
        });
        Ok(started.unwrap_or(code::FAILED))
    })
    .resolve::<jni::errors::ThrowRuntimeExAndDefault>()
}

/// `MdmNative.stop()`.
#[unsafe(no_mangle)]
pub extern "system" fn Java_com_powerfast_mdmengine_MdmNative_stop<'local>(
    _env: jni::EnvUnowned<'local>,
    _this: JObject<'local>,
) {
    let _ = std::panic::catch_unwind(stop);
}

/// HTTPS on Android: the engine's connections (rustls) have their certificates checked by
/// Android itself, with the user's own CAs, through rustls-platform-verifier's Java classes
/// (`org.rustls.platformverifier`, mdm-engine/libs), which it finds through a `Context`'s class
/// loader. `MdmNative.start` is given no context, so the application's is asked of Android:
/// `ActivityThread.currentApplication()`. Once per process.
#[cfg(target_os = "android")]
fn tls(env: &mut jni::Env) -> Result<(), String> {
    static DONE: std::sync::OnceLock<()> = std::sync::OnceLock::new();
    if DONE.get().is_some() {
        return Ok(());
    }
    let application = application(env)?;
    rustls_platform_verifier::android::init_with_env(env, application).map_err(|e| {
        env.exception_clear();
        e.to_string()
    })?;
    let _ = DONE.set(());
    Ok(())
}

/// `ActivityThread.currentApplication()`: the application's context.
#[cfg(target_os = "android")]
fn application<'local>(env: &mut jni::Env<'local>) -> Result<JObject<'local>, String> {
    use jni::{jni_sig, jni_str};
    let application = env
        .call_static_method(
            jni_str!("android/app/ActivityThread"),
            jni_str!("currentApplication"),
            jni_sig!("()Landroid/app/Application;"),
            &[],
        )
        .and_then(|v| v.l())
        .map_err(|e| {
            // A Java exception must not stay pending when `start` returns its number.
            env.exception_clear();
            format!("ActivityThread.currentApplication: {e}")
        })?;
    if application.is_null() {
        return Err("no application yet".into());
    }
    Ok(application)
}

/// `application.getApplicationInfo().nativeLibraryDir`: where Android installs the APK's
/// `lib*.so` files, the only folder it runs an app's programs from (as
/// upstream/crates/android/src/lib.rs `native_library_dir`).
#[cfg(target_os = "android")]
fn native_library_dir(env: &mut jni::Env) -> Result<PathBuf, String> {
    use jni::{jni_sig, jni_str};
    let application = application(env)?;
    let dir = (|| -> jni::errors::Result<PathBuf> {
        let info = env
            .call_method(
                &application,
                jni_str!("getApplicationInfo"),
                jni_sig!("()Landroid/content/pm/ApplicationInfo;"),
                &[],
            )?
            .l()?;
        let dir = env
            .get_field(
                &info,
                jni_str!("nativeLibraryDir"),
                jni_sig!("Ljava/lang/String;"),
            )?
            .l()?;
        let dir = env.cast_local::<JString>(dir)?;
        Ok(PathBuf::from(dir.try_to_string(env)?))
    })();
    dir.map_err(|e| {
        env.exception_clear();
        format!("nativeLibraryDir: {e}")
    })
}

/// The file whose presence in `nativeLibraryDir` says the APK carries the video helpers and
/// Android installed them as files (HELPERS.md): Python, which runs yt-dlp.
pub const HELPERS_MARK: &str = "libpython.so";

/// The helper programs the APK carries (mdm-engine/HELPERS.md: Python with yt-dlp, QuickJS,
/// ffmpeg), made known to the engine as MDM's own Android app does
/// (`mdm_tools::android::init`): Python's files are unpacked into `<data>/helpers` on a thread
/// of their own, and the engine then finds yt-dlp (`libytdlp.zip.so`) and ffmpeg in `lib`.
/// Nothing is done, and the engine stays without helpers as before, when `lib` has no
/// [`HELPERS_MARK`] (an APK built without them, or one that keeps its libraries inside the APK:
/// `android:extractNativeLibs="false"`). Nothing is ever downloaded: the engine's helpers are
/// frozen (PATCHES.md). Once per process.
#[allow(unused_variables)]
fn helpers(lib: &Path, data: &Path, cache: &Path) {
    if !lib.join(HELPERS_MARK).is_file() {
        log::info!(
            "no helper programs in {}: video look-ups stay off",
            lib.display()
        );
        return;
    }
    #[cfg(target_os = "android")]
    mdm_tools::android::init(lib, data, cache);
    log::info!("helper programs: {}", lib.display());
}

/// winit's Android backend (android-activity's GameActivity glue) calls the app's
/// `android_main` when its activity starts, and the library doesn't load without one. No
/// activity of this library's is ever declared or started: the engine draws nothing.
#[cfg(target_os = "android")]
#[unsafe(no_mangle)]
fn android_main(_app: egui_winit::winit::platform::android::activity::AndroidApp) {}
