#!/usr/bin/env bash
# Puts a newer yt-dlp release into helpers/jniLibs/<abi>/libytdlp.zip.so, so a new APK starts with the
# current one (video sites change often, and an old yt-dlp then stops working).
#
#   helpers/update-ytdlp.sh           the newest stable release, if it is newer than the one here
#   helpers/update-ytdlp.sh --pin     the same, and writes the version and digest into get-helpers.sh
#
# The file is checked against the SHA-256 list of the same release and is never run here. On any
# problem nothing is changed and the exit code is 1: the yt-dlp in the repository stays in use.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
base="https://github.com/yt-dlp/yt-dlp/releases/latest/download"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

version_in() { # zipapp -> "2026.12.12"
    unzip -p "$1" yt_dlp/version.py 2>/dev/null | sed -n "s/^__version__ = '\([0-9.]*\)'.*/\1/p" | head -1
}

curl -fsSL --retry 3 -o "$work/SHA2-256SUMS" "$base/SHA2-256SUMS"
curl -fsSL --retry 3 -o "$work/yt-dlp" "$base/yt-dlp"
want="$(awk '$2 == "yt-dlp" { print $1 }' "$work/SHA2-256SUMS")"
have="$(sha256sum "$work/yt-dlp" | cut -d' ' -f1)"
[ -n "$want" ] && [ "$want" = "$have" ] || { echo "yt-dlp: SHA-256 mismatch, nothing changed" >&2; exit 1; }

new="$(version_in "$work/yt-dlp" || true)"
old="$(version_in "$here/jniLibs/arm64-v8a/libytdlp.zip.so" || true)"
[ -n "$new" ] || { echo "yt-dlp: the release has no readable version, nothing changed" >&2; exit 1; }
if [ "$new" = "$old" ] || [ "$(printf '%s\n%s\n' "$old" "$new" | sort -V | tail -1)" != "$new" ]; then
    echo "yt-dlp $old is current (newest release: $new)"
    exit 0
fi
for abi in arm64-v8a x86_64; do
    install -m 644 "$work/yt-dlp" "$here/jniLibs/$abi/libytdlp.zip.so"
    sed -i "s|^[0-9a-f]\{64\}  $abi/libytdlp.zip.so\$|$have  $abi/libytdlp.zip.so|" "$here/SHA256SUMS"
done
if [ "${1:-}" = --pin ]; then
    sed -i -e "s/^YTDLP_VERSION=.*/YTDLP_VERSION=$new/" -e "s/^YTDLP_SHA256=.*/YTDLP_SHA256=$have/" "$here/get-helpers.sh"
fi
echo "yt-dlp $old -> $new"
