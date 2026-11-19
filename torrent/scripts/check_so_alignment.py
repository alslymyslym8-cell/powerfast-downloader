#!/usr/bin/env python3
"""16 KB page check for native libraries inside an APK/AAR (AD10, ADR-007 S3).

For every lib/<abi>/*.so (APK) or jni/<abi>/*.so (AAR) it reads the ELF program headers and reports the smallest
PT_LOAD p_align, and for stored (uncompressed) entries the zip data offset modulo 16384.
Fails when a 64-bit library (arm64-v8a, x86_64) has PT_LOAD alignment < 16384 or is stored unaligned.
32-bit libraries are reported but do not fail (Android's 16 KB requirement covers 64-bit ABIs).
Usage: check_so_alignment.py <file.apk|file.aar> [...]
"""
import struct
import sys
import zipfile

PAGE = 16384
STRICT = {"arm64-v8a", "x86_64"}


def load_align(data):
    if data[:4] != b"\x7fELF":
        raise ValueError("not an ELF file")
    is64 = data[4] == 2
    endian = "<" if data[5] == 1 else ">"
    if is64:
        phoff = struct.unpack_from(endian + "Q", data, 0x20)[0]
        phentsize, phnum = struct.unpack_from(endian + "HH", data, 0x36)
    else:
        phoff = struct.unpack_from(endian + "I", data, 0x1C)[0]
        phentsize, phnum = struct.unpack_from(endian + "HH", data, 0x2A)
    aligns = []
    for i in range(phnum):
        off = phoff + i * phentsize
        p_type = struct.unpack_from(endian + "I", data, off)[0]
        if p_type != 1:  # PT_LOAD
            continue
        if is64:
            p_align = struct.unpack_from(endian + "Q", data, off + 0x30)[0]
        else:
            p_align = struct.unpack_from(endian + "I", data, off + 0x1C)[0]
        aligns.append(p_align)
    return min(aligns) if aligns else 0


def data_offset(zf, info):
    # local header: 30 bytes + name + extra
    with open(zf.filename, "rb") as f:
        f.seek(info.header_offset)
        hdr = f.read(30)
        n, e = struct.unpack("<HH", hdr[26:30])
        return info.header_offset + 30 + n + e


def main(paths):
    failed = False
    found = 0
    for path in paths:
        with zipfile.ZipFile(path) as zf:
            for info in zf.infolist():
                parts = info.filename.split("/")
                if len(parts) != 3 or parts[0] not in ("lib", "jni") or not parts[2].endswith(".so"):
                    continue
                found += 1
                abi = parts[1]
                align = load_align(zf.read(info))
                stored = info.compress_type == zipfile.ZIP_STORED
                zip_ok = (data_offset(zf, info) % PAGE == 0) if stored else None
                ok = align >= PAGE and (zip_ok is not False)
                verdict = "OK" if ok else ("FAIL" if abi in STRICT else "WARN (32-bit)")
                print(f"{verdict}: {path} {info.filename} PT_LOAD align={align} "
                      f"stored={'yes' if stored else 'no'} zip16k={zip_ok}")
                if not ok and abi in STRICT:
                    failed = True
    if found == 0:
        print("::error::no native libraries found in " + " ".join(paths))
        return 1
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
