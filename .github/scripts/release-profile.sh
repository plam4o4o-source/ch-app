#!/usr/bin/env bash
# Свеж профил за бърз старт преди издание (виж auto-release.yml).
#
# Сегашният профил е генериран от commit-а в съобщението „Профил за бърз старт: генериран на
# емулатор от <sha>“ (виж baseline-profile.yml). Два режима:
#
#   decide  — нужен ли е нов профил? Ако кодът на приложението (app/src/main, shared/src/main — без
#             самия профил) не е променян след онзи commit: profile=fresh (изданието е със
#             сегашния). Иначе profile=stale и auto-release.yml първо минава през Baseline profile.
#   resolve — след Baseline profile: кой commit се издава. Върхът на main, ако след REF има само
#             профил (новият, или никакъв — тогава предупреждение и издание с предишния: емулаторът
#             никога не спира издание). Ако в main е влязъл друг commit — release=false: Android CI на
#             него пуска Auto release отново и то издава най-новото.
#
# Вход: REF (commit-ът от плана, == origin/main). Изход ($GITHUB_OUTPUT): profile=fresh|stale или
# release=true|false и ref=<commit за издаване>.
set -euo pipefail

PROFILE_DIR=app/src/main/generated/baselineProfiles
NOT_PROFILE=":(exclude)$PROFILE_DIR"
CODE_PATHS="app/src/main shared/src/main"

done_with() {
  echo "release=$1" >> "$GITHUB_OUTPUT"
  [ -n "${2:-}" ] && echo "ref=$2" >> "$GITHUB_OUTPUT"
  exit 0
}

# Commit-ът, от който е генериран профилът в [rev] (празно — няма профил).
profile_source() {
  local subject sha
  subject=$(git log -1 --format=%s "$1" -- "$PROFILE_DIR")
  sha=$(sed -n 's/.*генериран на емулатор от \([0-9a-f]\{7,40\}\).*/\1/p' <<< "$subject")
  if [ -n "$sha" ] && git rev-parse -q --verify "$sha^{commit}" >/dev/null; then
    git rev-parse "$sha^{commit}"
  else
    # Без такова съобщение (напр. ръчен профил) — самият commit с профила.
    git log -1 --format=%H "$1" -- "$PROFILE_DIR"
  fi
}

# 0 — профилът в [rev] е от код, който до [rev] не е променян.
fresh() {
  local src
  src=$(profile_source "$1")
  [ -n "$src" ] && git diff --quiet "$src" "$1" -- $CODE_PATHS "$NOT_PROFILE"
}

# 0 — [rev] е [REF] или след него има само профил.
only_profile_after_ref() {
  git merge-base --is-ancestor "$REF" "$1" && git diff --quiet "$REF" "$1" -- . "$NOT_PROFILE"
}

case "${1:-}" in
  decide)
    if fresh "$REF"; then
      echo "Профилът е от $(git rev-parse --short "$(profile_source "$REF")"); кодът след това не е променян — издание с него."
      echo "profile=fresh" >> "$GITHUB_OUTPUT"
    else
      echo "Кодът е променен след commit-а на профила — нов профил преди изданието."
      echo "profile=stale" >> "$GITHUB_OUTPUT"
    fi
    ;;
  resolve)
    git fetch -q origin main
    HEAD=$(git rev-parse origin/main)
    if ! only_profile_after_ref "$HEAD"; then
      echo "В main влезе нов commit ($(git rev-parse --short "$HEAD")) — изданието ще е от следващото пускане на Auto release."
      done_with false
    fi
    if fresh "$HEAD"; then
      echo "Новият профил е в main ($(git rev-parse --short "$HEAD")) — издание от него."
      echo "- профил за бърз старт: свеж, издание от \`$(git rev-parse --short "$HEAD")\`" >> "$GITHUB_STEP_SUMMARY"
    else
      # И когато новият профил е същият като стария: тогава няма какво да се слива.
      echo "::warning::Изданието е с предишния профил за бърз старт (нов не влезе в main: непроменен, отхвърлен или с грешка — виж задачата „baseline“)."
      echo "- профил за бърз старт: предишният" >> "$GITHUB_STEP_SUMMARY"
    fi
    done_with true "$HEAD"
    ;;
  *)
    echo "Употреба: release-profile.sh decide|resolve" >&2
    exit 2
    ;;
esac
