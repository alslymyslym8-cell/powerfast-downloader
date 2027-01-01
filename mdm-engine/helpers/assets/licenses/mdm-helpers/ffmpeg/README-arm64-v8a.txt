ffmpeg 9.1 for Mister Download Manager (android-arm64-v8a, MDM build 20261203)
https://github.com/anefzaoui/misterdownloadmanager/tree/main/tools/ffmpeg

FFmpeg is licensed under the GNU Lesser General Public License; this build is LGPL
version 3 or later (LICENSE-ffmpeg.txt, with the GPL 3 it adds to in
LICENSE-ffmpeg-GPLv3.txt), as it contains OpenSSL 3 (Apache License 2.0). It enables no
GPL part. It contains LAME (LGPL), Opus, libvpx, OpenH264, dav1d (BSD) and OpenSSL:
LICENSE-*.txt. zlib is Android's own.
OpenH264 here is built from its source, not Cisco's binary.

Sources (SHA-256):
  https://codeload.github.com/FFmpeg/FFmpeg/tar.gz/refs/tags/n9.1
    0ac7c9b9806b58eda00a528dcba316a2f33d291d949438900efa811d04b051bd
  https://downloads.sourceforge.net/project/lame/lame/3.100/lame-3.100.tar.gz
    ddfe36cab873794038ae2c1210557ad34857a4b6bdc515785d1da9e175b1da1e
  https://codeload.github.com/xiph/opus/tar.gz/refs/tags/v1.6.1
    bf0b97ec7a65890b8db90ef94c4d6c18de12584c3085031953a10986f5917745
  https://github.com/webmproject/libvpx/archive/refs/tags/v1.16.0.tar.gz
    7a479a3c66b9f5d5542a4c6a1b7d3768a983b1e5c14c60a9396edc9b649e015c
  https://github.com/cisco/openh264/archive/refs/tags/v2.7.0.tar.gz
    5178775c8b440073e70920e97d195efff721c0e56d0a78cc82c919e95d54924d
  https://codeload.github.com/videolan/dav1d/tar.gz/refs/tags/1.5.5
    76ad07ab121d68407b64a6f50f540c90ca0b066d178bdc9adbea14acf4ce25a9
  https://github.com/openssl/openssl/releases/download/openssl-3.5.10/openssl-3.5.10.tar.gz
    809c73022dfbda5dc7c6c6908cb838d59cbbace61c02f4e6b5cbf0b3c456ca03
  Android NDK 28.2.13676358

Recipe (tools/ffmpeg/build.sh and components.txt): c56338398f11bcb70fbf9a39c6452a1c2651945d275d90943cf8f09d71f53856

Configured with:
  --prefix=<build>/ffmpeg --enable-cross-compile --target-os=android --arch=aarch64 --cross-prefix= 
  --cc=aarch64-linux-android26-clang --cxx=aarch64-linux-android26-clang++ 
  --extra-ldflags='-L<build>/prefix/lib -Wl,-z,max-page-size=16384 -Wl,-z,common-page-size=16384 
  -Wl,--exclude-libs,ALL' 
  --extra-libs='<ndk>/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc
  ++_static.a 
  <ndk>/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++abi.a -lm' 
  --enable-pic --enable-pthreads --enable-version3 --enable-openssl --ar=llvm-ar --ranlib=llvm-ranlib 
  --nm=llvm-nm --strip=llvm-strip --pkg-config=pkg-config --pkg-config-flags=--static 
  --extra-cflags=-I<build>/prefix/include --disable-everything --disable-autodetect --disable-debug 
  --disable-doc --disable-static --enable-shared --disable-avdevice --disable-ffplay --enable-network 
  --enable-zlib --enable-libmp3lame --enable-libopus --enable-libvpx --enable-libopenh264 
  --enable-libdav1d --enable-demuxer=mov --enable-demuxer=matroska --enable-demuxer=mpegts 
  --enable-demuxer=hls --enable-demuxer=aac --enable-demuxer=ac3 --enable-demuxer=eac3 
  --enable-demuxer=mp3 --enable-demuxer=ogg --enable-demuxer=flac --enable-demuxer=wav 
  --enable-demuxer=flv --enable-demuxer=live_flv --enable-demuxer=webvtt --enable-demuxer=srt 
  --enable-demuxer=ass --enable-demuxer=ffmetadata --enable-demuxer=image2 
  --enable-demuxer=image_jpeg_pipe --enable-demuxer=image_png_pipe --enable-demuxer=image_webp_pipe 
  --enable-demuxer=gif --enable-muxer=mp4 --enable-muxer=ipod --enable-muxer=mov --enable-muxer=webm 
  --enable-muxer=matroska --enable-muxer=mpegts --enable-muxer=mp3 --enable-muxer=adts 
  --enable-muxer=flac --enable-muxer=ogg --enable-muxer=opus --enable-muxer=wav --enable-muxer=srt 
  --enable-muxer=webvtt --enable-muxer=ass --enable-muxer=ffmetadata --enable-muxer=image2 
  --enable-decoder=h264 --enable-decoder=hevc --enable-decoder=vp8 --enable-decoder=vp9 
  --enable-decoder=libdav1d --enable-decoder=mpeg4 --enable-decoder=mjpeg --enable-decoder=png 
  --enable-decoder=webp --enable-decoder=gif --enable-decoder=aac --enable-decoder=aac_latm 
  --enable-decoder=opus --enable-decoder=vorbis --enable-decoder=mp3float --enable-decoder=mp3 
  --enable-decoder=flac --enable-decoder=ac3 --enable-decoder=eac3 --enable-decoder=pcm_s16le 
  --enable-decoder=webvtt --enable-decoder=subrip --enable-decoder=ass --enable-decoder=ssa 
  --enable-decoder=movtext --enable-encoder=libopenh264 --enable-encoder=libvpx_vp9 
  --enable-encoder=mpeg4 --enable-encoder=aac --enable-encoder=libopus --enable-encoder=libmp3lame 
  --enable-encoder=flac --enable-encoder=pcm_s16le --enable-encoder=mjpeg --enable-encoder=subrip 
  --enable-encoder=srt --enable-encoder=movtext --enable-encoder=webvtt --enable-encoder=ass 
  --enable-parser=h264 --enable-parser=hevc --enable-parser=av1 --enable-parser=vp8 
  --enable-parser=vp9 --enable-parser=mpeg4video --enable-parser=aac --enable-parser=aac_latm 
  --enable-parser=ac3 --enable-parser=opus --enable-parser=vorbis --enable-parser=flac 
  --enable-parser=mpegaudio --enable-parser=mjpeg --enable-parser=png --enable-parser=webp 
  --enable-parser=gif --enable-bsf=aac_adtstoasc --enable-bsf=h264_mp4toannexb 
  --enable-bsf=hevc_mp4toannexb --enable-bsf=extract_extradata --enable-bsf=vp9_superframe 
  --enable-bsf=setts --enable-filter=scale --enable-filter=format --enable-filter=aformat 
  --enable-filter=aresample --enable-filter=null --enable-filter=anull --enable-filter=trim 
  --enable-filter=atrim --enable-filter=crop --enable-filter=transpose --enable-filter=hflip 
  --enable-filter=vflip --enable-protocol=file --enable-protocol=pipe --enable-protocol=http 
  --enable-protocol=https --enable-protocol=tls --enable-protocol=tcp --enable-protocol=httpproxy 
  --enable-protocol=crypto --enable-protocol=data --enable-protocol=ftp --enable-protocol=rtmp 
  --enable-protocol=rtmps
