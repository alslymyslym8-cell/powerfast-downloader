#!/usr/bin/env bash
# "Text your home phone" on an emulator with real SMS (docs/HOME_PHONE.md): the app is not running when they arrive.
set -u
P=com.powerfast.downloader
T=$P.test/androidx.test.runner.AndroidJUnitRunner
C=$P.sms.HomePhoneOnDeviceTest
OUT=${1:-home-phone-report}
FILE=https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
PREFS=/data/data/$P/shared_prefs/lab.xml
mkdir -p "$OUT"
fail() { echo "::error::$1"; adb logcat -d | grep -iE "powerfast|sms|ForegroundService" | tail -150 > "$OUT/log.txt"; adb exec-out screencap -p > "$OUT/failed.png"; adb shell content query --uri content://sms --projection address:body:type > "$OUT/sms.txt"; cat "$OUT/sms.txt"; tail -60 "$OUT/log.txt"; adb shell cat $PREFS | grep sms_; adb shell ls -l /sdcard/Download/PowerFast; adb shell dumpsys activity processes $P | grep -iE "adj|state|service" | head -30; exit 1; }
run() { adb shell am instrument -w -e class "$C#$1" "${@:2}" "$T" | tee "$OUT/$1.txt"; grep -q "^OK (1 test)" "$OUT/$1.txt" || fail "$1 failed"; }
sent() { adb shell content query --uri content://sms/sent --projection address:body; }
await() { # text seconds
  for _ in $(seq "$2"); do sent | grep -qF "$1" && return 0; sleep 1; done; fail "no answer with: $1"; }
quiet() { # the app goes to the background and its process ends as when memory is short, without "force stop"
  adb shell input keyevent HOME; sleep 2
  for _ in $(seq 20); do PID=$(adb shell pidof $P | tr -d "\r"); [ -z "$PID" ] && return 0; adb shell kill -9 $PID; sleep 2; done; fail "the app is still running"; }

adb root; sleep 3; adb wait-for-device # to read the sent messages and end the process, also on Android 8
adb install -r -g app/build/outputs/apk/debug/app-debug.apk || exit 1
adb install -r -g app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk || exit 1
run strangersAndWrongWordsAreIgnored
run prepare -e stage prepare
adb shell cat $PREFS | grep -q 'name="sms_on">1<' || fail "the settings were not saved"
adb shell am start -W -n $P/.MainActivity; sleep 5
quiet

adb emu sms send 15557654321 "testword9 $FILE"
adb emu sms send 15551234567 "wrongword $FILE"
sleep 12
sent | grep -q "PowerFast:" && fail "a stranger or a wrong word was answered"
adb shell ls /sdcard/Download/PowerFast 2>/dev/null | grep -q junit && fail "a stranger or a wrong word started a download"

quiet
adb emu sms send 15551234567 "testword9 $FILE"
await "PowerFast: finished junit-4.13.2.jar" 150
SIZE=$(adb shell stat -c %s /sdcard/Download/PowerFast/junit-4.13.2.jar | tr -d '\r')
[ "$SIZE" = 384581 ] || fail "the file has $SIZE bytes"

adb emu sms send 15551234567 "testword9 status"
await "PowerFast: 0 running" 60
adb emu sms send 15551234567 "testword9 https://example.com/film.zip"
await "PowerFast: failed film.zip" 120
sent | tee "$OUT/answers.txt"
[ "$(sent | grep -c "PowerFast: finished")" = 1 ] || fail "the answer was sent more than once"

for L in ar en; do
  adb shell am instrument -w -e class "$C#show" -e stage show -e lang $L "$T" > "$OUT/show-$L.txt" &
  sleep 7; adb exec-out screencap -p > "$OUT/screen-$L.png"; wait
  grep -q "^OK (1 test)" "$OUT/show-$L.txt" || fail "the screen did not open in $L"
done
echo "::notice::the message, the download and the answers work"
