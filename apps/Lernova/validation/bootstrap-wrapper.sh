#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
jar=gradle/wrapper/gradle-wrapper.jar
expected=498495120a03b9a6ab5d155f5de3c8f0d986a449153702fb80fc80e134484f17
if [[ ! -f "$jar" ]]; then
  tmp="$(mktemp "${jar}.XXXXXX")"
  trap 'rm -f "$tmp"' EXIT
  curl --fail --location --silent --show-error --retry 3 --proto '=https' 'https://raw.githubusercontent.com/gradle/gradle/d536ef36a19186ccc596d8817123e5445f30fef8/gradle/wrapper/gradle-wrapper.jar' -o "$tmp"
  printf '%s  %s\n' "$expected" "$tmp" | sha256sum --check -
  mv "$tmp" "$jar"
fi
printf '%s  %s\n' "$expected" "$jar" | sha256sum --check -
