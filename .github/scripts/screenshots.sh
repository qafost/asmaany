#!/usr/bin/env bash
# بيولّد أغاني تجريبية بغلاف وصوت حقيقي، يحطها على ذاكرة المحاكي،
# وبعدين يفتح التطبيق ويصوّر كل شاشة من التطبيق شغال.
set -euo pipefail
export LANG=C.UTF-8
export LC_ALL=C.UTF-8
trap 'echo "!! فشل عند السطر $LINENO"' ERR

PACKAGE="com.qafost.asmaany"
APK="app/build/outputs/apk/release/app-release.apk"
OUT="screenshots"

rm -rf "$OUT" samples
mkdir -p "$OUT" samples
echo "== 1/5 توليد الأغاني =="

gen() {
  local dir="$1" album="$2" artist="$3" color="$4" idx="$5" title="$6"
  mkdir -p "samples/$dir"
  if [ ! -f "samples/$dir/cover.png" ]; then
    # غلاف شبه حقيقي: خلفية بلون الألبوم + اسمه بخط واضح
    ffmpeg -y -loglevel error -f lavfi \
      -i "color=c=0x$color:s=600x600" \
      -vf "drawbox=x=60:y=380:w=480:h=8:color=white@0.55:t=fill,drawtext=text='$album':fontcolor=white:fontsize=54:x=(w-text_w)/2:y=250:fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf,drawtext=text='$artist':fontcolor=white@0.75:fontsize=32:x=(w-text_w)/2:y=420:fontfile=/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf" \
      -frames:v 1 "samples/$dir/cover.png"
  fi
  ffmpeg -y -loglevel error \
    -f lavfi -i "sine=frequency=$((180 + idx * 41)):duration=30" \
    -i "samples/$dir/cover.png" \
    -map 0:a -map 1:v -c:v mjpeg -id3v2_version 3 \
    -metadata title="$title" -metadata artist="$artist" -metadata album="$album" \
    -metadata track="$idx" \
    -metadata:s:v title="Album cover" -metadata:s:v comment="Cover (front)" \
    "samples/$dir/$idx.mp3"
  echo "  - $title"
}

gen cairo "نص الليل في القاهرة" "كايرو ساوند" "221440" 1 "حاجة تشبه الصبح"
gen cairo "نص الليل في القاهرة" "كايرو ساوند" "221440" 2 "تاكسي ٤ الفجر"
gen cairo "نص الليل في القاهرة" "كايرو ساوند" "221440" 3 "كوبري أكتوبر"
gen sahara "شريط الصحرا" "مصطفى عادل" "3A2414" 1 "رمل ونجوم"
gen sahara "شريط الصحرا" "مصطفى عادل" "3A2414" 2 "قهوة على الطريق"
gen nile "مفاتيح النيل" "نور" "123A32" 1 "نغمة النيل"
gen nile "مفاتيح النيل" "نور" "123A32" 2 "سلم مينور"
gen nile "مفاتيح النيل" "نور" "123A32" 3 "حبر أزرق"

# أغنية من غير غلاف مدمج — للتأكد من البديل (حرف الاسم على لون مشتق منه)
mkdir -p samples/nocover
ffmpeg -y -loglevel error -f lavfi -i "sine=frequency=520:duration=30" \
  -metadata title="ليل طويل" -metadata artist="سلمى" -metadata album="اسكتشات" \
  samples/nocover/1.mp3

echo "== 2/5 نسخ الأغاني على الذاكرة =="
adb wait-for-device
sleep 5
MUSIC_DIR="/sdcard/Music"
if ! adb shell "mkdir -p $MUSIC_DIR && touch $MUSIC_DIR/.probe && rm $MUSIC_DIR/.probe" 2>/dev/null; then
  echo "  /sdcard/Music مش قابل للكتابة، هنستخدم /sdcard/Download"
  MUSIC_DIR="/sdcard/Download"
  adb shell mkdir -p "$MUSIC_DIR"
fi

push_one() {
  local src="$1" dst="$2"
  for attempt in 1 2 3 4 5; do
    if adb push "$src" "$dst" > /dev/null 2>&1; then return 0; fi
    echo "  محاولة $attempt فشلت لـ $dst، هستنى وأجرب تاني"
    sleep 4
  done
  return 1
}

pushed=0
for f in samples/*/*.mp3; do
  n="$(basename "$(dirname "$f")")-$(basename "$f")"
  if push_one "$f" "$MUSIC_DIR/$n"; then
    pushed=$((pushed + 1))
    adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file://$MUSIC_DIR/$n" > /dev/null 2>&1 || true
  else
    echo "  !! فشل نسخ $n"
  fi
done
echo "  اتنقل $pushed ملف"

count_media() {
  adb shell content query --uri content://media/external/audio/media --projection title 2>/dev/null | grep -c "title=" || true
}

echo "  reboot عشان ماسح الميديا يقرا الميتاداتا والصور"
adb reboot || true
adb wait-for-device
sleep 50
COUNT=$(count_media)
echo "  MediaStore فيه: $COUNT أغنية"
if [ "$COUNT" -lt 1 ]; then
  echo "  مفيش حاجة اتقريت — هعمل reboot عشان المسح الكامل"
  adb reboot || true
  adb wait-for-device
  sleep 45
  COUNT=$(count_media)
  echo "  بعد الـreboot MediaStore فيه: $COUNT أغنية"
fi

echo "--- تفاصيل اللي في MediaStore:"
adb shell content query --uri content://media/external/audio/media --projection _id:is_music:duration:title 2>&1 | head -12 || true

echo "== 3/5 تثبيت التطبيق =="
adb install -r "$APK"
adb shell pm grant "$PACKAGE" android.permission.READ_MEDIA_AUDIO || true
adb shell pm grant "$PACKAGE" android.permission.POST_NOTIFICATIONS || true

shot() {
  local name="$1" wait="${2:-3}"
  sleep "$wait"
  adb exec-out screencap -p > "$OUT/$name.png"
  echo "  صوّرت $name ($(stat -c%s "$OUT/$name.png") بايت)"
}

echo "--- إعادة مسح المكتبة قبل التصوير ---"
adb shell am broadcast -a android.intent.action.MEDIA_MOUNTED -d file:///sdcard > /dev/null 2>&1 || true
adb shell content call --uri content://media/external --method scan_volume --arg external_primary > /dev/null 2>&1 || true
sleep 8

echo "== 4/5 تصوير الشاشات =="
adb shell am start -n "$PACKAGE/.MainActivity" > /dev/null
sleep 6
adb shell am start -n "$PACKAGE/.MainActivity" --es screen reload > /dev/null
sleep 6
echo "--- صلاحيات التطبيق:"
adb shell dumpsys package "$PACKAGE" 2>/dev/null | grep -A 12 "runtime permissions" | head -16 || true
adb shell dumpsys package "$PACKAGE" 2>/dev/null | grep -iE "READ_MEDIA_AUDIO|READ_EXTERNAL_STORAGE" | head -6 || true

echo "--- logcat من التطبيق:"
adb logcat -d -t 200 2>/dev/null | grep -iE "asmaany|AndroidRuntime" | tail -15 || true
shot 01-home 2

adb shell am start -n "$PACKAGE/.MainActivity" --es screen library > /dev/null
shot 02-library 4

adb shell am start -n "$PACKAGE/.MainActivity" --es screen radio > /dev/null
shot 03-radio 4

adb shell am start -n "$PACKAGE/.MainActivity" --es screen album > /dev/null
shot 04-album 4

adb shell am start -n "$PACKAGE/.MainActivity" --es screen player > /dev/null
shot 05-player 7

adb shell am start -n "$PACKAGE/.MainActivity" --es screen search > /dev/null
shot 06-search 4

adb shell am start -n "$PACKAGE/.MainActivity" --es screen radio-player > /dev/null
shot 07-player-radio 9

adb shell am start -n "$PACKAGE/.MainActivity" --es screen settings > /dev/null
shot 08-settings 4

echo "--- الثيم النهاري ---"
adb shell am start -n "$PACKAGE/.MainActivity" --es theme light --es screen home > /dev/null
shot 09-home-light 4
adb shell am start -n "$PACKAGE/.MainActivity" --es theme light --es screen library > /dev/null
shot 10-library-light 4
adb shell am start -n "$PACKAGE/.MainActivity" --es theme light --es screen radio-player > /dev/null
shot 11-player-radio-light 9
adb shell am start -n "$PACKAGE/.MainActivity" --es theme light --es screen settings > /dev/null
shot 12-settings-light 4

echo "--- الثيم الليلي (فرض) ---"
adb shell am start -n "$PACKAGE/.MainActivity" --es theme dark --es screen home > /dev/null
shot 13-home-dark 4
adb shell am start -n "$PACKAGE/.MainActivity" --es theme dark --es screen settings > /dev/null
shot 14-settings-dark 4
adb shell am start -n "$PACKAGE/.MainActivity" --es theme dark --es screen radio-player > /dev/null
shot 15-player-dark 9

adb shell am start -n "$PACKAGE/.MainActivity" --es theme dark --es screen radio > /dev/null
shot 16-radio-dark 4

echo "== 5/5 خلاص =="
ls -la "$OUT"
