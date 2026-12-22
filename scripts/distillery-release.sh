#!/usr/bin/env bash
# Загружает подписанный релизный APK в Distillery (канал INTERNAL).
#
#   scripts/distillery-release.sh [--dry-run] [файл.apk] [флаги distillery release]
#
# Сначала соберите APK: Android Studio > Generate Signed App Bundle / APK > release.
# Без имени файла берётся самый свежий APK из app/release.
# Название версии и versionCode читаются из самого APK.
#   scripts/distillery-release.sh whoami   проверить токен проекта
#
# Токен проекта: строка DISTILLERY_TOKEN=dst_... в файле distillery.properties
# в корне проекта (файл в .gitignore). Он важнее переменной окружения.
# Если токена нет ни там, ни там, CLI спросит его в терминале.
# Без флага --publish устройства версию не получат.
set -euo pipefail

# Сертификат, которым подписан релиз 1.4.1. APK с другой подписью
# не установится поверх уже установленного приложения.
RELEASE_CERT_SHA256="5f32998d6dc06a637d1cee5c42b2ff4fa22e03085362a68c2596c49f8c8d0a54"
APPLICATION_ID="com.fichadorada.cashbox"

die() { echo "Ошибка: $*" >&2; exit 1; }

ROOT="$(cd "$(dirname "$0")/.." && pwd)"

command -v distillery >/dev/null || die "не найден distillery. Установка: npm install -g https://api.versioncontroller.dev/v1/cli/distillery.tgz"

TOKEN_FILE="$ROOT/distillery.properties"
if [[ -f "$TOKEN_FILE" ]]; then
  TOKEN="$(sed -n 's/^[[:space:]]*DISTILLERY_TOKEN[[:space:]]*=//p' "$TOKEN_FILE" | tail -1 | tr -d "[:space:]\"'")"
  if [[ -n "$TOKEN" ]]; then export DISTILLERY_TOKEN="$TOKEN"; fi
fi

if [[ "${1:-}" == "whoami" ]]; then exec distillery "$@"; fi

DRY_RUN=false
if [[ "${1:-}" == "--dry-run" ]]; then DRY_RUN=true; shift; fi

APK=""
if [[ "${1:-}" == *.apk ]]; then
  APK="$1"; shift
else
  for f in "$ROOT"/app/release/*.apk; do
    if [[ -f "$f" && ( -z "$APK" || "$f" -nt "$APK" ) ]]; then APK="$f"; fi
  done
fi
[[ -n "$APK" ]] || die "в app/release нет APK. Соберите подписанный релиз в Android Studio."
[[ -f "$APK" ]] || die "файл не найден: $APK"

SDK="${ANDROID_HOME:-}"
if [[ -z "$SDK" && -f "$ROOT/local.properties" ]]; then
  SDK="$(sed -n 's/^sdk\.dir=//p' "$ROOT/local.properties")"
fi
BUILD_TOOLS="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1 || true)"
[[ -n "$BUILD_TOOLS" ]] || die "не найдены Android build-tools. Проверьте sdk.dir в local.properties."

CERTS="$("$BUILD_TOOLS/apksigner" verify --print-certs "$APK" 2>&1)" \
  || die "APK не подписан или подпись повреждена: $APK"
[[ "$CERTS" == *"$RELEASE_CERT_SHA256"* ]] \
  || die "APK подписан не релизным ключом (возможно, это debug-сборка): $APK"

BADGING="$("$BUILD_TOOLS/aapt2" dump badging "$APK")"
PACKAGE_LINE="${BADGING%%$'\n'*}"
field() { sed -n "s/.* $1='\([^']*\)'.*/\1/p" <<<"$PACKAGE_LINE"; }
[[ "$(field name)" == "$APPLICATION_ID" ]] || die "это APK другого приложения: $(field name)"
CODE="$(field versionCode)"
NAME="$(field versionName)"
[[ -n "$CODE" && -n "$NAME" ]] || die "не удалось прочитать версию из APK"

# В stderr, чтобы с --json в stdout оставался только JSON.
{
  echo "APK:    $APK"
  echo "Собран: $(date -r "$APK" '+%Y-%m-%d %H:%M')"
  echo "Версия: $NAME ($CODE)"
} >&2

if $DRY_RUN; then
  echo "Проверка пройдена, ничего не загружено. Команда:"
  printf '%q ' distillery release --name "$NAME" --code "$CODE" --apk "$APK" "$@"
  echo
  exit 0
fi

exec distillery release --name "$NAME" --code "$CODE" --apk "$APK" "$@"
