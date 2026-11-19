"""Write the TLS update feed shipped beside a signed release APK."""
import argparse
import hashlib
import json
from pathlib import Path

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("apk", type=Path)
    parser.add_argument("version", type=int)
    parser.add_argument("notes")
    args = parser.parse_args()
    expected_name = f"powerfast-{args.version}-release.apk"
    if args.version <= 0 or args.apk.name != expected_name or not args.notes.strip():
        parser.error("expected a release APK matching the positive version code and a change list")
    with args.apk.open("rb") as apk:
        digest = hashlib.file_digest(apk, "sha256").hexdigest()
    manifest = {"versionCode": args.version, "changes": args.notes, "sha256": digest}
    (args.apk.parent / "powerfast-update.json").write_text(json.dumps(manifest, ensure_ascii=False), encoding="utf8")

if __name__ == "__main__":
    main()
