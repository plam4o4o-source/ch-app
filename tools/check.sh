#!/usr/bin/env bash
# Проверките на Android CI на собствената машина, преди push — за да не се плаща с минути в GitHub за
# грешка, която личи и тук (docs/CI.md). Същите команди като в .github/workflows/android.yml.
#
#   tools/check.sh           бързо: скриптове и workflow-и, шрифтове, Lottie, тестовете на shared, компилация
#   tools/check.sh --full    и тестовете на приложението, lint и debug build — каквото иска „checks“
#   tools/check.sh --release и release build-ът с проверките за Google Play (временен ключ)
#   tools/check.sh --tests 'org.chyavorec.app.ui.MyTest'   бързо + само тези тестове
#
# Нищо не се качва и не се публикува. Промяна само в документация не иска нищо от това.
set -euo pipefail
cd "$(dirname "$0")/.."

MODE=quick TESTS=""
while [ $# -gt 0 ]; do
  case $1 in
    --full) MODE=full ;;
    --release) MODE=release ;;
    --tests) TESTS=${2:?"--tests иска име на клас"}; shift ;;
    *) sed -n '2,12p' "$0"; exit 2 ;;
  esac
  shift
done
step() { printf '\n== %s\n' "$1"; }

step "Скриптове и workflow-и"
for f in .github/scripts/*.sh tools/*.sh; do bash -n "$f"; done
if command -v actionlint > /dev/null; then
  actionlint -shellcheck= && echo "actionlint: OK"
elif python3 -c 'import yaml' 2> /dev/null; then
  python3 -c 'import glob, yaml; [yaml.safe_load(open(f, encoding="utf-8")) for f in glob.glob(".github/**/*.yml", recursive=True)]'
  echo "YAML: OK (за пълна проверка: pip install actionlint-py)"
fi

step "Lottie и шрифтове"
python3 tools/lottie/generate_lottie.py --check
if python3 -c 'import fontTools' 2> /dev/null; then
  python3 tools/subset_fonts.py --check
else
  echo "Шрифтовете се пропускат: pip install fonttools==4.67.0"
fi

step "Тестове на shared"
(cd shared && ../gradlew test)

if [ "$MODE" = quick ]; then
  step "Компилация"
  ./gradlew :app:compileProdDebugUnitTestKotlin :app:compileDevDebugUnitTestKotlin :app:compileProdReleaseKotlin
  if [ -n "$TESTS" ]; then step "$TESTS"; ./gradlew testProdDebugUnitTest --tests "$TESTS"; fi
else
  step "Тестове, lint и debug build"
  ./gradlew testProdDebugUnitTest testDevDebugUnitTest --tests 'org.chyavorec.app.ui.MainFlowsUiTest'
  ./gradlew --continue lintDevDebug :app:processProdDebugMainManifest assembleDevDebug assembleProdDebug \
    :baselineprofile:assembleProdNonMinifiedRelease
  git diff --exit-code -- app/schemas || { echo "Схемата на Room е променена: добави app/schemas в commit-а (и миграция)."; exit 1; }
fi

if [ "$MODE" = release ]; then
  step "Release build и проверките за Google Play"
  KEYS=$(mktemp -d)
  trap 'rm -rf "$KEYS"' EXIT
  PASS=$(openssl rand -hex 16)
  keytool -genkeypair -noprompt -keystore "$KEYS/test.jks" -storepass "$PASS" -keypass "$PASS" \
    -alias ci-test -keyalg RSA -keysize 2048 -validity 1 -dname "CN=local test key, O=not for release"
  SIGNING_STORE_FILE="$KEYS/test.jks" SIGNING_STORE_PASSWORD="$PASS" SIGNING_KEY_ALIAS=ci-test SIGNING_KEY_PASSWORD="$PASS" \
    ./gradlew --no-daemon bundleProdPlay assembleProdRelease lintProdRelease -x lintVitalProdPlay -x lintVitalProdRelease
  SIGNING_KIND=local-test bash .github/scripts/verify-release.sh
fi
printf '\nВсичко мина.\n'
