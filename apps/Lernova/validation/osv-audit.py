import json
import pathlib
import urllib.request
import sys
import time

base = pathlib.Path("app/build")
deps = json.loads((base / "audit-dependencies.json").read_text())
grouped = {}
for d in deps:
    key = (d["name"], d["version"])
    entry = grouped.setdefault(key, {"name": d["name"], "version": d["version"], "scopes": []})
    if d.get("scope") not in entry["scopes"]:
        entry["scopes"].append(d.get("scope"))
deps = list(grouped.values())
if not deps:
    raise RuntimeError("Empty inventory")
findings = []
for start in range(0, len(deps), 100):
    batch = deps[start:start+100]
    data = {"queries": [{"package": {"ecosystem": "Maven", "name": d["name"]}, "version": d["version"]} for d in batch]}
    req = urllib.request.Request("https://api.osv.dev/v1/querybatch", json.dumps(data).encode(), {"Content-Type": "application/json"})
    for attempt in range(3):
        try:
            with urllib.request.urlopen(req, timeout=60) as response:
                results = json.load(response)["results"]
            break
        except Exception:
            if attempt == 2:
                raise
            time.sleep(2 ** attempt)
    if len(results) != len(batch):
        raise RuntimeError("Incomplete OSV response")
    for dep, result in zip(batch, results):
        if result.get("next_page_token"):
            raise RuntimeError("Paginated result requires further review")
        if result.get("vulns"):
            findings.append({"dependency": dep, "advisories": result["vulns"]})
report = {"scanned": len(deps), "findings": findings}
(base / "osv-results.json").write_text(json.dumps(report, indent=2))
print(json.dumps(report, indent=2))
sys.exit(1 if findings else 0)
