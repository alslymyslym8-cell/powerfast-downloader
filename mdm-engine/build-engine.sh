#!/usr/bin/env bash
# Builds libpfmdm.so (the Mister Download Manager engine, ffi/ + upstream/) with cargo-ndk and
# puts it, stripped, in src/main/jniLibs/<abi>/ with the NDK's libc++_shared.so.
#
#   ./build-engine.sh [abi ...]        default: arm64-v8a x86_64
#
# Needs: Rust (the version upstream/Cargo.toml names) with the Android targets, cargo-ndk,
# the NDK (ANDROID_NDK_HOME, else $ANDROID_HOME/ndk/28.2.13676358), cmake and libclang
# (BoringSSL's and AWS-LC's builds). Cargo's output goes to CARGO_TARGET_DIR (default
# /tmp/pfmdm-target), never into the repository. PFMDM_PROFILE=android-ci builds quicker and
# larger (no whole-program optimisation); the default is upstream's release profile.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
abis=("$@")
[ ${#abis[@]} -gt 0 ] || abis=(arm64-v8a x86_64)
export ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-${ANDROID_HOME:-/opt/android-sdk}/ndk/28.2.13676358}"
export CARGO_TARGET_DIR="${CARGO_TARGET_DIR:-/tmp/pfmdm-target}"
# What the engine's log and About say it was built from (upstream/crates/app/build.rs).
export PFMDM_COMMIT="${PFMDM_COMMIT:-powerfast}"
profile="${PFMDM_PROFILE:-release}"
[ -d "$ANDROID_NDK_HOME" ] || { echo "no NDK at $ANDROID_NDK_HOME" >&2; exit 1; }
strip="$(ls "$ANDROID_NDK_HOME"/toolchains/llvm/prebuilt/*/bin/llvm-strip | head -n 1)"
out="$(mktemp -d)"
trap 'rm -rf "$out"' EXIT
targets=()
for abi in "${abis[@]}"; do targets+=(-t "$abi"); done
# From the engine's workspace, so its .cargo/config.toml applies.
cd "$here/upstream"
cargo ndk --platform 26 --link-libcxx-shared "${targets[@]}" -o "$out" \
    build -p pfmdm --locked --profile "$profile"
for abi in "${abis[@]}"; do
    dest="$here/src/main/jniLibs/$abi"
    mkdir -p "$dest"
    for lib in libpfmdm.so libc++_shared.so; do
        [ -f "$out/$abi/$lib" ] || { echo "cargo-ndk made no $abi/$lib" >&2; exit 1; }
        "$strip" --strip-unneeded -o "$dest/$lib" "$out/$abi/$lib"
    done
    ls -l "$dest"
done
