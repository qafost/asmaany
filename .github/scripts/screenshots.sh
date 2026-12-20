#!/usr/bin/env bash
# بيولّد أغاني تجريبية بغلاف وصوت حقيقي، يحطها على الذاكرة،
# وبعدين يفتح التطبيق ويصوّر كل شاشة.
set -euo pipefail

PACKAGE="com.qafost.asmaany"
APK="app/build/outputs/apk/release/app-release.apk"
OUT="screenshots"
mkdir -p "$OUT"

echo "== تجهيز ملفات الأغاني =="
mkdir -p samples
python3 - <<'PY'
import os
albums = [
    ("midnight-cairo", "نص الليل في القاهرة", "كايرو ساوند", ["111111", "2A2A2A", "0F2E3D"]),
    ("sahara-tape", "شريط الصحرا", "مصطفى عادل", ["33241A", "5A3A1E", "1C140F"]),
    ("nile-keys", "مفاتيح النيل", "نور", ["123028", "1F4A3E", "0B1A16"]),
]
tracks = [
    ("01 - حاجة تشبه الصبح", "midnight-cairo", 0),
    ("02 - تاكسي ٤ الفجر", "midnight-cairo", 1),
    ("03 - كوبري أكتوبر", "midnight-cairo", 2),
    ("01 - رمل ونجوم", "sahara-tape", 0),
    ("02 - قهوة على الطريق", "sahara-tape", 1),
    ("01 - نغمة النيل", "nile-keys", 0),
    ("02 - سلم مينور", "nile-keys", 1),
    ("03 - حبر أزرق", "nile-keys", 2),
]
for slug, album, artist, colors in albums:
    os.makedirs("samples/" + slug, exist_ok=True)
    open(f"samples/{slug}/meta.txt", "w").write(f"{album}|{artist}|{colors[0]}")
for title, slug, idx in tracks:
    open(f"samples/{slug}/{idx}.title", "w").write(title)
PY

i=0
for meta in samples/*/meta.txt; do
  dir=$(dirname "$meta")
  IFS='|' read -r album artist color < "$meta"
  # غلاف الألبوم: تدرّج لوني مع مربع داكن
  ffmpeg -y -loglevel error -f lavfi -i "gradients=s=600x600:c0=0x$color:c1=0x0B0B10:x0=0:y0=0:x1=600:y1=600:d=1" -frames:v 1 "$dir/cover.png"
  for t in "$dir"/*.title; do
    title=$(cat "$t")
    idx=$(basename "$t" .title)
    dur=$((140 + (i % 5) * 23))
    # نغمة حقيقية مسموعة (كورد بسيط) بمساحة 8 ثواني كفاية للاختبار
    ffmpeg -y -loglevel error -f lavfi -i "sine=frequency=$((220 + i * 37)):duration=8" \
      -i "$dir/cover.png" -map 0:a -map 1:v -c:v mjpeg -id3v2_version 3 \
      -metadata title="$title" -metadata artist="$artist" -metadata album="$album" \
      -metadata track="$((i + 1))" \
      -metadata:s:v title="Album cover" -metadata:s:v comment="Cover (front)" \
      "$dir/$idx.mp3"
    i=$((i + 1))
  done
done

echo "== نسخ الأغاني على الذاكرة =="
adb shell mkdir -p /sdcard/Music || true
for f in samples/*/*.mp3; do
  adb push "$f" "/sdcard/Music/$(basename "$(dirname "$f")")-$(basename "$f")"
done
for f in $(adb shell ls /sdcard/Music); do
  adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file:///sdcard/Music/$f" > /dev/null || true
done
adb shell content query --uri content://media/external/audio/media --projection title 2>/dev/null | head -20 || true

echo "== تثبيت التطبيق =="
adb install -r "$APK"
adb shell pm grant "$PACKAGE" android.permission.READ_MEDIA_AUDIO || true
adb shell pm grant "$PACKAGE" android.permission.POST_NOTIFICATIONS || true

shot() {
  sleep "${2:-3}"
  adb exec-out screencap -p > "$OUT/$1.png"
  echo "captured $1"
}

echo "== تصوير الشاشات =="
adb shell am start -n "$PACKAGE/.MainActivity" > /dev/null
shot 01-home 6

adb shell am start -n "$PACKAGE/.MainActivity" --es screen library > /dev/null
shot 02-library 3

adb shell am start -n "$PACKAGE/.MainActivity" --es screen search > /dev/null
shot 03-search 3

adb shell am start -n "$PACKAGE/.MainActivity" --es screen radio > /dev/null
shot 04-radio 3

adb shell am start -n "$PACKAGE/.MainActivity" --es screen album > /dev/null
shot 05-album 3

adb shell am start -n "$PACKAGE/.MainActivity" --es screen player > /dev/null
shot 06-player 6

echo "== خلاص =="
ls -la "$OUT"
