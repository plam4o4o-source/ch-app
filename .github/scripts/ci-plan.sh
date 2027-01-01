#!/usr/bin/env bash
# Какво да провери Android CI за този commit (android.yml, задачата „plan“).
#
# Правилото: нищо не се проверява два пъти и нищо непроверено не се пропуска. Търси се commit
# в историята (най-новият е самият HEAD), който
#   1) има зелена проверка от GitHub Actions на точно своя sha, и
#   2) се различава от HEAD само по файлове, които не участват в проверките (документация,
#      другите workflow-и, генерираният профил за бърз старт) — списъкът NEUTRAL по-долу.
# Ако има такъв, резултатът важи и за HEAD. Списъкът е на „безвредните“ файлове: всичко, което го
# няма в него (и всеки нов файл или папка), пуска пълната проверка. При грешка от API — също.
# store/privacy-policy.md не е безвреден: PrivacyPolicyTest го сравнява с текста в приложението.
#
# Две независими решения:
#   code — тестовете, lint и debug build-ът (събрани в задължителната „checks“);
#   r8   — release build-ът с проверките за Google Play (задачата „release“).
#
# Вход: GH_TOKEN, GITHUB_REPOSITORY, GITHUB_EVENT_NAME, GITHUB_REF, GITHUB_REF_NAME;
#       FULL=true — всичко, без пропускане (ръчно пускане с отметката „full“);
#       WARM=false — в main липсва кешът за сегашните зависимости: code върви, за да го запише.
# Изход ($GITHUB_OUTPUT): code=true|false, r8=true|false.
set -uo pipefail

MAX_COMMITS=${MAX_COMMITS:-40}
MAX_QUERIES=${MAX_QUERIES:-10}

NEUTRAL=(
  ':(exclude,glob)*.md'
  ':(exclude)docs'
  ':(exclude)store'
  ':(exclude).gitignore'
  ':(exclude)app/src/main/generated/baselineProfiles'
  ':(exclude).github/dependabot.yml'
  ':(exclude).github/workflows/auto-release.yml'
  ':(exclude).github/workflows/baseline-profile.yml'
  ':(exclude).github/workflows/dependabot-automerge.yml'
  ':(exclude).github/workflows/dependency-report.yml'
  ':(exclude).github/workflows/emulator-check.yml'
  ':(exclude).github/workflows/release.yml'
  ':(exclude).github/workflows/update-control.yml'
  ':(exclude,glob).github/scripts/baseline-profile-*.sh'
  ':(exclude).github/scripts/emulator-smoke.sh'
  ':(exclude).github/scripts/emulator'
  ':(exclude).github/scripts/macrobenchmark-report.py'
  ':(exclude).github/scripts/release-profile.sh'
  ':(exclude).github/scripts/update-control-prepare.py'
  ':(exclude)tools/check.sh'
  ':(exclude)tools/dependency_report.py'
  ':(exclude)tools/play_screenshots.py'
  ':(exclude)tools/vulnerability_check.py'
  ':(exclude)gradle/dependency-list.init.gradle.kts'
  ':(exclude)tools/whats_new.py'
)
# Файловете, които решават какво влиза в release build-а (R8, манифести, зависимости, подпис,
# самообновяването): промяна в тях пуска „release“ и в работен клон, не чак преди main.
RELEASE_PATHS='^(gradle/|gradlew|gradle\.properties$|settings\.gradle\.kts$|app/proguard-rules\.pro$|app/src/(play|selfUpdate|noSelfUpdate|appCheck[A-Za-z]*)/|\.github/scripts/(verify-release|check-scanner-orientation)\.sh$|\.github/scripts/play-dex-check\.py$|\.github/workflows/android\.yml$)|\.gradle\.kts$|AndroidManifest\.xml$'

say() { echo "$1"; [ -n "${GITHUB_STEP_SUMMARY:-}" ] && echo "- $1" >> "$GITHUB_STEP_SUMMARY"; return 0; }
finish() {
  echo "code=$CODE" >> "$GITHUB_OUTPUT"
  echo "r8=$R8" >> "$GITHUB_OUTPUT"
  exit 0
}

# 0 — [commit] и HEAD са еднакви във всичко, което проверките виждат.
same_content() {
  git diff --quiet --no-renames "$1" HEAD -- . "${NEUTRAL[@]}" &&
    git diff --quiet --no-renames "$1" HEAD -- store/privacy-policy.md
}

# 0 — проверката [име] на [sha] е зелена (и няма червена). app.id 15368 = GitHub Actions.
# Пропуснатите и отменените не са нито зелени, нито червени.
green() {
  local r ok bad
  r=$(gh api "repos/$GITHUB_REPOSITORY/commits/$2/check-runs?check_name=$1&filter=latest&per_page=100" \
    --jq '[.check_runs[] | select(.app.id == 15368 and .status == "completed")] |
          "\(map(select(.conclusion == "success")) | length) \(map(select(.conclusion | IN("success", "skipped", "cancelled") | not)) | length)"') || return 1
  read -r ok bad <<< "$r"
  [ "${ok:-0}" -gt 0 ] && [ "${bad:-1}" -eq 0 ]
}

CODE=true
R8=true
if [ "${FULL:-false}" = true ]; then
  say "Поискана е пълна проверка — всичко върви."
  finish
fi

CHECKED="" BUILT="" QUERIES=0
for sha in $(git rev-list -n "$MAX_COMMITS" HEAD); do
  same_content "$sha" || continue
  if [ -z "$CHECKED" ] && green checks "$sha"; then CHECKED=$sha; fi
  if [ -z "$BUILT" ] && green release "$sha"; then BUILT=$sha; fi
  QUERIES=$((QUERIES + 1))
  if [ -n "$CHECKED" ] && [ -n "$BUILT" ]; then break; fi
  if [ "$QUERIES" -ge "$MAX_QUERIES" ]; then break; fi
done

if [ -n "$CHECKED" ]; then
  if [ "${WARM:-true}" = false ]; then
    say "Тестове, lint и debug build: вървят, за да запишат кеша за новите зависимости (кодът вече е проверен в ${CHECKED::7})."
  else
    CODE=false
    say "Тестове, lint и debug build: без повторение — същият код е зелен в ${CHECKED::7}."
  fi
else
  say "Тестове, lint и debug build: вървят (този код още не е проверен)."
fi

if [ -n "$BUILT" ]; then
  R8=false
  say "Release build (R8): без повторение — същият код е зелен в ${BUILT::7}."
  finish
fi
# Непроверен с R8 код: винаги в main (преди издание), в pull request (Dependabot), при ръчно пускане,
# в claude/** и в сборния клон wave*/integ. В останалите работни клонове — само когато са пипнати
# файловете, които решават какво влиза в release build-а.
case "$GITHUB_EVENT_NAME:$GITHUB_REF" in
  push:refs/heads/wave*/integ) ;;
  push:refs/heads/wave*)
    FILES=$(gh api "repos/$GITHUB_REPOSITORY/compare/main...$(git rev-parse HEAD)" --jq '.files[].filename') || FILES=""
    # Без отговор или над 300 файла (границата на API-то) — build-ът върви.
    if [ -n "$FILES" ] && [ "$(wc -l <<< "$FILES")" -lt 300 ] && ! grep -qE "$RELEASE_PATHS" <<< "$FILES"; then
      R8=false
      say "Release build (R8): при сливането в wave*/integ и преди main (тук не са пипани манифести, Gradle или правила на R8)."
      finish
    fi
    ;;
esac
say "Release build (R8): върви."
finish
