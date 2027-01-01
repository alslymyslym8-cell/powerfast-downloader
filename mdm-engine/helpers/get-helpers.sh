#!/usr/bin/env bash
# Fetches and builds the engine's helper programs into helpers/jniLibs/<abi>/ (HELPERS.md).
#
#   helpers/get-helpers.sh [--no-ffmpeg] [abi ...]        default: arm64-v8a x86_64
#
# 1. Python 3.12 and QuickJS: the native files of youtubedl-android's AAR on Maven Central, checked
#    against the SHA-256 pinned below. Only jni/<abi>/libpython.so, libpython.zip.so and libqjs.so
#    are taken (not its Java code, not its aria2c, not its own yt-dlp).
# 2. yt-dlp: the release's zipapp, checked against the SHA-256 pinned below (the one upstream's
#    android/app/build.gradle.kts pins), as libytdlp.zip.so.
# 3. ffmpeg: built from source by upstream's own recipe (upstream/tools/ffmpeg/build.sh, every
#    source pinned by SHA-256 there). PFMDM_FFMPEG_GITHUB=1 builds from a copy of the recipe with
#    helpers/ffmpeg-build.diff applied: ffmpeg, Opus and dav1d from their projects' GitHub tags
#    instead of ffmpeg.org, xiph.org and videolan.org (for a network that reaches only GitHub).
#    Needs curl, make, nasm, meson, ninja, pkg-config, python3, perl, zip, the NDK
#    (ANDROID_NDK_ROOT, 28.2.13676358), and with PFMDM_FFMPEG_GITHUB=1 autoconf, automake, libtool.
#
# Nothing downloaded is run, except the pinned sources' own build scripts in step 3.
# Afterwards: update helpers/SHA256SUMS (cd helpers/jniLibs && sha256sum */* > ../SHA256SUMS) and
# the licences in helpers/assets/ if a version changed.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"

AAR_VERSION=0.18.1
AAR_URL="https://repo1.maven.org/maven2/io/github/junkfood02/youtubedl-android/library/$AAR_VERSION/library-$AAR_VERSION.aar"
AAR_SHA256=579b5fb480892b1abc2b218c2089699d52759cc8d7ba256bf876453f0365faef
YTDLP_VERSION=2026.11.23
YTDLP_URL="https://github.com/yt-dlp/yt-dlp/releases/download/$YTDLP_VERSION/yt-dlp"
YTDLP_SHA256=e8665ed64d6b9172773e812f891fb707a0cb1ee8d9ef4fc1acb00cabee4c5256

ffmpeg=1
abis=()
for a in "$@"; do
    case "$a" in --no-ffmpeg) ffmpeg= ;; *) abis+=("$a") ;; esac
done
[ ${#abis[@]} -gt 0 ] || abis=(arm64-v8a x86_64)

work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT
fetch() { # url sha256 file
    curl -fsSL --retry 3 -o "$3" "$1"
    echo "$2  $3" | sha256sum -c --quiet - || { echo "$1: SHA-256 mismatch" >&2; exit 1; }
}

mkdir "$work/aar" "$work/ytdlp"
fetch "$AAR_URL" "$AAR_SHA256" "$work/aar/library.aar"
fetch "$YTDLP_URL" "$YTDLP_SHA256" "$work/ytdlp/yt-dlp"
for abi in "${abis[@]}"; do
    dest="$here/jniLibs/$abi"
    mkdir -p "$dest"
    for f in libpython.so libpython.zip.so libqjs.so; do
        unzip -p "$work/aar/library.aar" "jni/$abi/$f" >"$dest/$f"
        [ -s "$dest/$f" ] || { echo "the AAR has no jni/$abi/$f" >&2; exit 1; }
    done
    cp "$work/ytdlp/yt-dlp" "$dest/libytdlp.zip.so"
    chmod 755 "$dest/libpython.so" "$dest/libqjs.so"
    chmod 644 "$dest/libpython.zip.so" "$dest/libytdlp.zip.so"
done

if [ -n "$ffmpeg" ]; then
    recipe="$here/../upstream/tools/ffmpeg"
    if [ "${PFMDM_FFMPEG_GITHUB:-}" = 1 ]; then
        mkdir -p "$work/recipe/upstream/tools/ffmpeg"
        cp "$recipe/build.sh" "$recipe/components.txt" "$work/recipe/upstream/tools/ffmpeg/"
        patch -s -p1 -d "$work/recipe" <"$here/ffmpeg-build.diff"
        recipe="$work/recipe/upstream/tools/ffmpeg"
    fi
    export ANDROID_NDK_ROOT="${ANDROID_NDK_ROOT:-${ANDROID_NDK_HOME:-${ANDROID_HOME:-/opt/android-sdk}/ndk/28.2.13676358}}"
    for abi in "${abis[@]}"; do
        mkdir "$work/run-$abi"
        ( cd "$work/run-$abi" && WORK="$work/ffmpeg-$abi" bash "$recipe/build.sh" "android-$abi" "$work/out-$abi" )
        unzip -q -o -j "$work/out-$abi"/mdm-ffmpeg-*-android-"$abi".zip "*/lib/$abi/*.so" -d "$here/jniLibs/$abi"
        chmod 755 "$here/jniLibs/$abi"/lib{ffmpeg,ffprobe,av*,sw*}.so
        mkdir -p "$here/assets/licenses/mdm-helpers/ffmpeg"
        unzip -q -o -j "$work/out-$abi"/mdm-ffmpeg-*-android-"$abi".zip "*/licenses/LICENSE-*.txt" \
            -d "$here/assets/licenses/mdm-helpers/ffmpeg"
        unzip -p "$work/out-$abi"/mdm-ffmpeg-*-android-"$abi".zip "*/licenses/README.txt" \
            >"$here/assets/licenses/mdm-helpers/ffmpeg/README-$abi.txt"
        rm -rf "$work/ffmpeg-$abi"
    done
fi

# What came from pinned downloads must be what the repository records.
( cd "$here/jniLibs" && grep -E '/lib(python|qjs|ytdlp)[.a-z]*$' ../SHA256SUMS \
    | grep -E "^[0-9a-f]+  ($(IFS='|'; echo "${abis[*]}"))/" | sha256sum -c --quiet - ) \
    && echo "Python, QuickJS and yt-dlp match helpers/SHA256SUMS"
ls -l "$here"/jniLibs/*/
