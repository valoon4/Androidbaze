#!/usr/bin/env bash
set -euo pipefail
APK=app/build/outputs/apk/debug/app-debug.apk
OUT=app/build/security
mkdir -p "$OUT"
test -s "$APK"
# MobSF v4.6.6; digest verified against run 46931068485 pull log and report artifact.
IMAGE=opensecurity/mobile-security-framework-mobsf@sha256:1108d19cf0e1dd1350f049d94f39c64fa9c029f4b5f17ef1dc33b489a149371e
docker pull --platform linux/amd64 "$IMAGE"
docker image inspect "$IMAGE" --format '{{range .RepoDigests}}{{println .}}{{end}}' | grep -Fx "$IMAGE" >/dev/null
printf '%s\n' "$IMAGE" > "$OUT/mobsf-image.txt"
KEY=$(python3 -c 'import secrets; print(secrets.token_hex(32))')
echo "::add-mask::$KEY"
NAME=lernova-mobsf
cleanup() { docker rm -f "$NAME" >/dev/null 2>&1 || true; }
trap cleanup EXIT
# No repository bind mounts, no credentials, no published ports, no external traffic.
docker run -d --name "$NAME" --network none --cap-drop ALL \
    --security-opt no-new-privileges --pids-limit 1024 \
    -e MOBSF_API_KEY="$KEY" -e MOBSF_API_ONLY=1 -e MOBSF_ASYNC_ANALYSIS=0 \
    -e MOBSF_VT_ENABLED=0 -e MOBSF_VT_UPLOAD=0 -e MOBSF_DOMAIN_MALWARE_SCAN=0 \
    "$IMAGE" >/dev/null
docker exec -i "$NAME" sh -c 'cat > /tmp/lernova.apk' < "$APK"
api() { docker exec "$NAME" curl --fail --silent --show-error --connect-timeout 5 --max-time 1800 -H "Authorization: $KEY" "$@"; }
ready=0
for attempt in $(seq 1 90); do
    if api http://127.0.0.1:8000/api/v1/scans >/dev/null 2>&1; then ready=1; break; fi
    sleep 5
done
if [ "$ready" != 1 ]; then echo "MobSF API not ready"; exit 1; fi
api -F 'file=@/tmp/lernova.apk;filename=lernova.apk' http://127.0.0.1:8000/api/v1/upload > "$OUT/mobsf-upload.json"
HASH=$(python3 -c 'import json,sys,re; d=json.load(open(sys.argv[1])); h=d["hash"]; assert re.fullmatch(r"[a-f0-9]{32}",h); print(h)' "$OUT/mobsf-upload.json")
LOCAL_MD5=$(md5sum "$APK" | cut -d' ' -f1)
test "$HASH" = "$LOCAL_MD5"
api -X POST -d "hash=$HASH" -d scan_type=apk -d file_name=lernova.apk http://127.0.0.1:8000/api/v1/scan > "$OUT/mobsf-scan.json"
api -X POST -d "hash=$HASH" http://127.0.0.1:8000/api/v1/report_json > "$OUT/mobsf-report.json"
python3 - "$OUT/mobsf-report.json" "$APK" <<'PY'
import hashlib, json, pathlib, sys
r = json.loads(pathlib.Path(sys.argv[1]).read_text())
assert isinstance(r, dict) and not r.get("error"), "Missing or failed MobSF report"
assert r.get("package_name") == "com.lernova.app", "Unexpected package"
assert r.get("sha256", "").lower() == hashlib.sha256(pathlib.Path(sys.argv[2]).read_bytes()).hexdigest(), "APK SHA256 mismatch"
for field in ("manifest_analysis", "code_analysis", "certificate_analysis"):
    assert field in r, f"Report section missing: {field}"
print("MobSF report identity and required sections verified. Manual finding triage required.")
PY
