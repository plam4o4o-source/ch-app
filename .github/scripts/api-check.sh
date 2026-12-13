#!/usr/bin/env bash
# Проверката на API-то на Android 8 в shared (animal-sniffer, виж shared/api-check.gradle.kts).
# Нарушение (Java 9+ метод) — грешка. Ако приставката или подписът не се свалят (Maven Central
# отговаря 429 при много паралелни build-ове) — само предупреждение: тестовете вече минаха, а
# проверката ще върви при следващия build с кеша.
set -uo pipefail
cd "$(dirname "$0")/../../shared"
out=$(bash ../.github/scripts/gradle-retry.sh ../gradlew animalsnifferMain -PapiCheck=true 2>&1)
code=$?
echo "$out" | tail -40
if [ $code -eq 0 ]; then echo "API на Android 8: OK"; exit 0; fi
if echo "$out" | grep -q "Undefined reference"; then
  echo "::error::Код в shared използва API, което го няма на Android 8 (виж по-горе)."
  exit 1
fi
if echo "$out" | grep -qE "Could not resolve|Could not GET|status code 429|Could not download"; then
  echo "::warning::Проверката на API-то на Android 8 не се изпълни: приставката не се свали (мрежа). Ще върви при следващия build."
  exit 0
fi
exit $code
