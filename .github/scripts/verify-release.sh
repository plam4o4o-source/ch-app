#!/usr/bin/env bash
# Проверките на готовия release build — преди да стигне до някого: AAB-ът за Google Play (prodPlay)
# и APK-ът от GitHub (prodRelease). Един и същ скрипт за Android CI (задачата „release“, преди main)
# и за release.yml (точно файловете, които се публикуват). Всяко нарушение спира с грешка.
#
# Вход: сглобените файлове в app/build/outputs; ANDROID_HOME (aapt2); SIGNING_KIND — само за лога.
set -e

# ---------- AAB за Google Play ----------
jarsigner -verify app/build/outputs/bundle/prodPlay/app-prod-play.aab | tail -1
echo "Signed with: ${SIGNING_KIND:-?}"
M=app/build/intermediates/merged_manifest/prodPlay/processProdPlayMainManifest/AndroidManifest.xml
[ -f "$M" ] || M=$(find app/build/intermediates -path '*prodPlay*' -name AndroidManifest.xml | head -1)
if grep -q "REQUEST_INSTALL_PACKAGES\|UpdateInstallReceiver" "$M"; then
  echo "::error::Play build must not contain self-update"; exit 1
fi
# Изтеглянето на нова версия (dataSync) — само в APK-а от GitHub. Атрибутите, не коментарите
# (сливането пази коментарите от AndroidManifest.xml).
if grep -n 'permission.FOREGROUND_SERVICE_DATA_SYNC"\|foregroundServiceType="dataSync"' "$M"; then
  echo "::error::Play build must not contain the update download service type"; exit 1
fi
bash .github/scripts/check-scanner-orientation.sh "$M"
echo "Play manifest OK ($M)"
# Кодът за самообновяване изобщо не е в Play build-а (src/noSelfUpdate вместо src/selfUpdate,
# виж app/build.gradle.kts): в dex-а на AAB-а няма сесия на PackageInstaller (само
# SessionInfo/SessionParams от библиотеките на Google), адрес на update.json и приемника.
# Точният дескриптор с „;“ — иначе би хванал и PackageInstaller$SessionInfo.
AAB=app/build/outputs/bundle/prodPlay/app-prod-play.aab
DEX=$(mktemp -d)
unzip -q -o "$AAB" 'base/dex/*.dex' -d "$DEX"
ls "$DEX"/base/dex/*.dex >/dev/null || { echo "::error::No dex files in the Play AAB"; exit 1; }
for pattern in 'Landroid/content/pm/PackageInstaller$Session;' 'releases/latest/download/update.json' 'UpdateInstallReceiver'; do
  if grep -l -a -F "$pattern" "$DEX"/base/dex/*.dex; then
    echo "::error::Play AAB dex contains self-update code: $pattern"; exit 1
  fi
done
# Firebase (docs/PUSH.md, docs/FIREBASE.md): Debug Provider на App Check, Analytics, рекламният
# идентификатор и пробите на сривовете нямат място в издание. „heap dump“ — Crashlytics 21.1+ качва снимка на
# цялата памет; затова версията е закована в gradle/libs.versions.toml.
for pattern in 'Lcom/google/firebase/appcheck/debug/' 'Lcom/google/firebase/analytics/FirebaseAnalytics;' 'Lcom/google/android/gms/ads/identifier/' 'org.chyavorec.app.firebase.CrashTestReceiver' 'Lorg/chyavorec/app/firebase/CrashTestReceiver;' 'uploading heap dump' 'X-Goog-Upload-'; do
  if grep -l -a -F "$pattern" "$DEX"/base/dex/*.dex; then
    echo "::error::Play AAB dex contains $pattern"; exit 1
  fi
done
if grep -n 'com.google.android.gms.permission.AD_ID\|AppMeasurement\|DebugAppCheck\|CrashTestReceiver' "$M"; then
  echo "::error::Analytics, advertising ID, the App Check debug provider or the crash test in the Play manifest"; exit 1
fi
grep -q 'org.chyavorec.app.push.PushService' "$M" || { echo "::error::PushService missing from the Play manifest"; exit 1; }
grep -A1 'firebase_messaging_auto_init_enabled' "$M" | grep -q 'false' || { echo "::error::FCM auto-init must stay off"; exit 1; }
# Отчетите за сривове и бързодействие тръгват само по избор на читателя.
for flag in firebase_crashlytics_collection_enabled firebase_performance_collection_enabled; do
  grep -A1 "$flag" "$M" | grep -q 'false' || { echo "::error::$flag must be false in the manifest"; exit 1; }
done
rm -rf "$DEX"
echo "Play AAB dex OK (no self-update code)"
# Изискването на Play за DEX: R8 (shrinking, optimization, obfuscation) и mapping файлът в
# AAB-а, покритие поне 25 %; над 9 MB DEX — предупреждение в обобщението (границата е 10 MB).
python3 .github/scripts/play-dex-check.py "$AAB"
# USE_BIOMETRIC — за отключването на личните екрани (по избор); старото USE_FINGERPRINT
# не се ползва и AndroidManifest.xml го маха (tools:node="remove"); APK-ът — в следващата стъпка.
# Атрибутите, не коментарите (коментарът в AndroidManifest.xml споменава и двете).
if ! grep -q 'android:name="android.permission.USE_BIOMETRIC"' "$M"; then
  echo "::error::USE_BIOMETRIC missing from the Play manifest"; exit 1
fi
if grep -q 'android:name="android.permission.USE_FINGERPRINT"' "$M"; then
  echo "::error::Unused USE_FINGERPRINT permission in the Play manifest"; exit 1
fi
# Символите на native библиотеките за Google Play. Сегашните .so (Compose graphics-path,
# DataStore) идват от AAR-и вече без символи — тогава няма какво да се вгради
# и Play Console само информира; не е грешка на изданието.
if unzip -l app/build/outputs/bundle/prodPlay/app-prod-play.aab | grep "BUNDLE-METADATA/com.android.tools.build.debugsymbols/"; then
  echo "Native debug symbols included"
else
  echo "::notice::No native debug symbols in the AAB (prebuilt stripped .so from AndroidX)"
fi

# ---------- APK от GitHub ----------
# Native библиотеките са компресирани (useLegacyPackaging, виж app/build.gradle.kts) — тогава
# манифестът не бива да има extractNativeLibs=false, иначе инсталирането пропада.
# USE_BIOMETRIC — да, старото USE_FINGERPRINT — не.
APK=$(ls app/build/outputs/apk/prod/release/*.apk | head -1)
ls -l "$APK"
unzip -v "$APK" 'lib/*' | grep -E '\.so$'
if unzip -v "$APK" 'lib/*' | grep -E '\.so$' | grep -q ' Stored '; then
  echo "::error::Uncompressed .so in the GitHub APK (useLegacyPackaging)"; exit 1
fi
AAPT2=$(ls "$ANDROID_HOME"/build-tools/*/aapt2 | sort -V | tail -1)
if "$AAPT2" dump xmltree --file AndroidManifest.xml "$APK" | grep -i 'extractNativeLibs.*=false'; then
  echo "::error::extractNativeLibs=false with compressed .so — the APK would not install"; exit 1
fi
echo "Native libraries compressed; extractNativeLibs OK"
# Настройката на Firebase наистина е влязла (без нея известията тихо не работят). Номерът на приложението не е тайна.
if [ -f app/src/prod/google-services.json ]; then
  "$AAPT2" dump resources "$APK" | grep -A1 'string/google_app_id' | grep -q '1:427054285486:android:' || { echo "::error::Firebase config missing from the GitHub APK"; exit 1; }
  echo "Firebase config OK"
fi
# Шрифтовете — некомпресирани (mmap направо от APK-а; noCompress в app/build.gradle.kts).
unzip -v "$APK" '*.ttf' | grep -E '\.ttf$'
if unzip -v "$APK" '*.ttf' | grep -E '\.ttf$' | grep -vq ' Stored '; then
  echo "::error::Compressed fonts in the GitHub APK (androidResources.noCompress)"; exit 1
fi
PERMS=$("$AAPT2" dump permissions "$APK")
echo "$PERMS"
if ! grep -q "USE_BIOMETRIC" <<< "$PERMS"; then
  echo "::error::USE_BIOMETRIC missing from the GitHub APK"; exit 1
fi
if grep -q "USE_FINGERPRINT" <<< "$PERMS"; then
  echo "::error::Unused USE_FINGERPRINT permission in the GitHub APK"; exit 1
fi
# Обратната проверка на тази за AAB-а: APK-ът от GitHub има самообновяването (сесията на
# PackageInstaller, адреса на update.json, приемника и разрешението за инсталиране).
grep -q "REQUEST_INSTALL_PACKAGES" <<< "$PERMS" || { echo "::error::REQUEST_INSTALL_PACKAGES missing from the GitHub APK"; exit 1; }
DEX=$(mktemp -d)
unzip -q -o "$APK" 'classes*.dex' -d "$DEX"
for pattern in 'Landroid/content/pm/PackageInstaller$Session;' 'releases/latest/download/update.json' 'UpdateInstallReceiver'; do
  grep -q -a -F "$pattern" "$DEX"/classes*.dex || { echo "::error::GitHub APK dex lacks the self-updater: $pattern"; exit 1; }
done
rm -rf "$DEX"
echo "GitHub APK self-updater present"
