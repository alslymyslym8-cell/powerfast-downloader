//! The engine as the PowerFast app runs it, on this computer: `pfmdm::start` (what
//! `MdmNative.start` calls), the automation API as `com.powerfast.mdm.MdmClient` speaks it
//! (one JSON line per connection, the token from ipc.json), a real download from a server on
//! this computer, then `pfmdm::stop` and a second start in the same process.
//!
//! One test: the engine is one per process (its data folder is set once).

use std::io::{BufRead, BufReader, Read, Write};
use std::net::{TcpListener, TcpStream};
use std::path::Path;
use std::time::{Duration, Instant};

/// `until` asked every 50 ms for at most `limit`.
fn wait_for<T>(limit: Duration, what: &str, mut until: impl FnMut() -> Option<T>) -> T {
    let end = Instant::now() + limit;
    loop {
        if let Some(v) = until() {
            return v;
        }
        assert!(Instant::now() < end, "timed out waiting for {what}");
        std::thread::sleep(Duration::from_millis(50));
    }
}

/// ipc.json's port and token, once the engine has written it.
fn endpoint(data: &Path) -> (u16, String) {
    wait_for(Duration::from_secs(60), "ipc.json", || {
        let text = std::fs::read_to_string(data.join("ipc.json")).ok()?;
        let v: serde_json::Value = serde_json::from_str(&text).ok()?;
        Some((
            u16::try_from(v["port"].as_u64()?).ok()?,
            v["token"].as_str()?.to_owned(),
        ))
    })
}

/// One question as MdmClient.ask sends it; the answer's line.
fn ask(data: &Path, mut fields: serde_json::Value) -> String {
    let (port, token) = endpoint(data);
    fields["token"] = token.into();
    let mut s = TcpStream::connect(("127.0.0.1", port)).expect("connect to the engine");
    s.set_read_timeout(Some(Duration::from_secs(20))).unwrap();
    s.write_all(format!("{fields}\n").as_bytes()).unwrap();
    let mut line = String::new();
    BufReader::new(s).read_line(&mut line).unwrap();
    line.trim().to_owned()
}

/// A web server with one file, `body`, at any path; its address.
fn serve(body: &'static [u8]) -> String {
    let listener = TcpListener::bind("127.0.0.1:0").unwrap();
    let addr = listener.local_addr().unwrap();
    std::thread::spawn(move || {
        for conn in listener.incoming().flatten() {
            std::thread::spawn(move || {
                let mut conn = conn;
                let mut head = Vec::new();
                let mut byte = [0u8; 1];
                while !head.ends_with(b"\r\n\r\n") {
                    if conn.read(&mut byte).unwrap_or(0) == 0 {
                        return;
                    }
                    head.push(byte[0]);
                }
                let is_head = head.starts_with(b"HEAD");
                let _ = conn.write_all(
                    format!(
                        "HTTP/1.1 200 OK\r\nContent-Type: application/octet-stream\r\n\
                         Content-Length: {}\r\nConnection: close\r\n\r\n",
                        body.len()
                    )
                    .as_bytes(),
                );
                if !is_head {
                    let _ = conn.write_all(body);
                }
            });
        }
    });
    format!("http://{addr}")
}

/// Every file under `dir` named `name`.
fn find(dir: &Path, name: &str) -> Option<std::path::PathBuf> {
    for e in std::fs::read_dir(dir).ok()?.flatten() {
        let p = e.path();
        if p.is_dir() {
            if let Some(f) = find(&p, name) {
                return Some(f);
            }
        } else if p.file_name().is_some_and(|n| n == name) {
            return Some(p);
        }
    }
    None
}

#[test]
fn the_engine_starts_answers_downloads_stops_and_starts_again() {
    let root = tempfile::tempdir().unwrap();
    let data = root.path().join("files/mdm");
    let downloads = root.path().join("downloads");
    let cache = root.path().join("cache");
    let (d, dl, c) = (
        data.to_str().unwrap(),
        downloads.to_str().unwrap(),
        cache.to_str().unwrap(),
    );

    // Paths that can't be used are refused with their own numbers, and start nothing.
    assert_eq!(pfmdm::start("", dl, c), pfmdm::code::BAD_PATH);
    assert_eq!(pfmdm::start("relative/dir", dl, c), pfmdm::code::BAD_PATH);
    assert!(!pfmdm::running());

    // start returns at once; the folders are made; the engine writes ipc.json.
    let before = Instant::now();
    assert_eq!(pfmdm::start(d, dl, c), pfmdm::code::OK);
    let took = before.elapsed();
    assert!(took < Duration::from_secs(2), "start took {took:?}");
    assert!(pfmdm::running());
    // A second start while it runs: 0, and still one engine; another data folder is refused.
    assert_eq!(pfmdm::start(d, dl, c), pfmdm::code::OK);
    let other = root.path().join("other");
    assert_eq!(
        pfmdm::start(other.to_str().unwrap(), dl, c),
        pfmdm::code::OTHER_DATA_DIR
    );
    let (port, token) = endpoint(&data);
    println!("ipc.json after {:?}: port {port}, a token of {} characters", before.elapsed(), token.len());

    // The API is off until asked for, as MdmClient.isRunning expects.
    let off = ask(&data, serde_json::json!({"query": "list"}));
    println!("list before api on: {off}");
    let off: serde_json::Value = serde_json::from_str(&off).expect("a JSON answer");
    assert_eq!(off["code"], "api-off", "{off}");
    // A wrong token gets nothing.
    let mut s = TcpStream::connect(("127.0.0.1", port)).unwrap();
    s.set_read_timeout(Some(Duration::from_secs(5))).unwrap();
    s.write_all(b"{\"query\":\"list\",\"token\":\"wrong\"}\n").unwrap();
    let mut refused = String::new();
    let _ = BufReader::new(s).read_line(&mut refused);
    println!("list with a wrong token: {:?}", refused.trim());
    assert!(!refused.contains("downloads"));

    // MdmClient.turnApiOn, then the list.
    let on = ask(&data, serde_json::json!({"api": true}));
    println!("api on: {on}");
    assert_eq!(on, r#"{"api":true}"#);
    let list = ask(&data, serde_json::json!({"query": "list"}));
    println!("list: {list}");
    let list: serde_json::Value = serde_json::from_str(&list).expect("a JSON list");
    assert!(list["downloads"].as_array().is_some_and(Vec::is_empty), "{list}");

    // MdmDownloads.add: a file from a server on this computer, downloaded into the folder.
    static BODY: &[u8] = b"PowerFast and Mister Download Manager: a download through libpfmdm.\n";
    let url = format!("{}/pfmdm-test.bin", serve(BODY));
    let added = ask(
        &data,
        serde_json::json!({"url": url, "name": "pfmdm-test.bin", "silent": true, "id": "test-1"}),
    );
    println!("add: {added}");
    let file = wait_for(Duration::from_secs(60), "the download's file", || {
        let f = find(&downloads, "pfmdm-test.bin")?;
        (std::fs::read(&f).ok()? == BODY).then_some(f)
    });
    println!("downloaded: {}", file.strip_prefix(root.path()).unwrap().display());
    let list = wait_for(Duration::from_secs(30), "the download complete in the list", || {
        let list = ask(&data, serde_json::json!({"query": "list"}));
        let v: serde_json::Value = serde_json::from_str(&list).ok()?;
        let all = v["downloads"].as_array()?;
        (all.len() == 1 && all[0]["status"].as_str().is_some_and(|s| s.eq_ignore_ascii_case("complete")))
            .then_some(list)
    });
    println!("list after the download: {list}");

    // No helper programs here (yt-dlp, ffmpeg), and no remote control's port opened.
    assert!(!data.join("aria2-secret").exists());

    // stop: the list is saved, ipc.json goes, nothing listens on the port any more... (the
    // channel's own thread stays until the process ends, but its commands go nowhere).
    let before = Instant::now();
    assert!(pfmdm::stop(), "the engine didn't stop in time");
    println!("stop took {:?}", before.elapsed());
    assert!(!pfmdm::running());
    assert!(!data.join("ipc.json").exists(), "ipc.json is still there");
    let saved = std::fs::read_to_string(data.join("downloads.json")).expect("downloads.json");
    assert!(saved.contains("pfmdm-test.bin"), "the list wasn't saved with the download");
    assert!(pfmdm::stop(), "a second stop");

    // A second start in the same process: a new port and token, the saved list read again.
    assert_eq!(pfmdm::start(d, dl, c), pfmdm::code::OK);
    let (port2, token2) = endpoint(&data);
    assert_ne!(token, token2);
    println!("second start: port {port2} (was {port})");
    // The saved setting: the API stays on.
    let list = ask(&data, serde_json::json!({"query": "list"}));
    println!("list after the second start: {list}");
    let list: serde_json::Value = serde_json::from_str(&list).expect("a JSON list");
    assert_eq!(list["downloads"].as_array().map(Vec::len), Some(1), "{list}");
    assert!(pfmdm::stop());
    assert!(!data.join("ipc.json").exists());
}
