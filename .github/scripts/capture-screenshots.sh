#!/usr/bin/env bash
# يثبّت التطبيق على المحاكي ويلتقط لقطات الشاشة الحقيقية.
set -euo pipefail

echo "== waiting for device =="
adb wait-for-device
for i in $(seq 1 90); do
  [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ] && break
  sleep 2
done
adb shell settings put global window_animation_scale 0 || true
adb shell settings put global transition_animation_scale 0 || true
adb shell settings put global animator_duration_scale 0 || true
adb shell settings put system font_scale 1.0 || true

APK=""
for cand in /tmp/app.apk app/build/outputs/apk/debug/*.apk app/build/outputs/apk/release/*.apk; do
  [ -f "$cand" ] && APK="$cand" && break
done
echo "== installing $APK =="
# إزالة أي نسخة قديمة أولاً: مفتاح التصحيح يتغيّر مع كل تشغيل فيرفض النظام التحديث
adb uninstall com.zaid.hafiza >/dev/null 2>&1 || true
adb install -r -t "$APK"

for p in android.permission.POST_NOTIFICATIONS android.permission.ACCESS_FINE_LOCATION android.permission.ACCESS_COARSE_LOCATION; do
  adb shell pm grant com.zaid.hafiza "$p" || true
done

echo "== crash log =="
adb logcat -d -b crash | tail -40 || true
echo "== diag =="
mkdir -p diag
adb shell dumpsys activity activities | grep -iE "mResumedActivity|topResumedActivity" | head -5 || true
adb shell dumpsys window | grep -iE "mCurrentFocus|mFocusedApp" | head -5 || true
adb exec-out screencap -p > diag/diag-after-launch.png || true
ls -l diag || true
echo "== capturing =="
python3 .github/scripts/capture_screenshots.py
