#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
jar=gradle/wrapper/gradle-wrapper.jar
expected=497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7
if [[ ! -f "$jar" ]]; then
  tmp="$(mktemp "${jar}.XXXXXX")"
  trap 'rm -f "$tmp"' EXIT
  curl --fail --location --silent --show-error --retry 3 --proto '=https' 'https://raw.githubusercontent.com/gradle/gradle/309d128bd9fe8c0b71311878fc660b9cbaa07c51/gradle/wrapper/gradle-wrapper.jar' -o "$tmp"
  printf '%s  %s\n' "$expected" "$tmp" | sha256sum --check -
  mv "$tmp" "$jar"
fi
printf '%s  %s\n' "$expected" "$jar" | sha256sum --check -
