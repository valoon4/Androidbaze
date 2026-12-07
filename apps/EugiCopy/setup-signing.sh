#!/usr/bin/env bash
# Run locally from a trusted machine with Java and authenticated GitHub CLI.
set -euo pipefail
umask 077
dir="$HOME/.eugicopy"
key="$dir/debug.keystore"
mkdir -p "$dir"
if [[ ! -f "$key" ]]; then
  keytool -genkeypair -keystore "$key" -storetype JKS -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=EugiCopy Debug,O=Local Development,C=DE"
fi
keytool -list -v -keystore "$key" -storepass android -alias androiddebugkey
gh auth status
base64 < "$key" | tr -d '\r\n' | gh secret set EUGICOPY_DEBUG_KEYSTORE_B64 --repo valoon4/Androidbaze
printf 'Keep a secure backup of %s; do not commit it.\n' "$key"
