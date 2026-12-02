"""Produce a scoped Maven SBOM and native APK inventory; not a full Gradle/JDK SBOM."""
import hashlib
import json
import pathlib
import zipfile
from urllib.parse import quote

base = pathlib.Path("app/build")
out = base / "security"
out.mkdir(parents=True, exist_ok=True)
rows = json.loads((base / "audit-dependencies.json").read_text())
grouped = {}
for item in rows:
    key = (item["name"], item["version"])
    grouped.setdefault(key, set()).add(item["scope"])
assert any(name == "androidx.room:room-compiler" for name, _ in grouped), "Missing KSP compiler"
components = []
for (name, version), scopes in sorted(grouped.items()):
    group, artifact = name.split(":", 1)
    purl = f"pkg:maven/{quote(group, safe='')}/{quote(artifact, safe='')}@{quote(version, safe='')}"
    components.append({
        "type": "library", "group": group, "name": artifact, "version": version,
        "bom-ref": purl, "purl": purl,
        "properties": [{"name": "lernova:gradle:configuration", "value": s} for s in sorted(scopes)]
    })
sbom = {"bomFormat": "CycloneDX", "specVersion": "1.5", "version": 1,
        "metadata": {"component": {"type": "application", "name": "Lernova", "version": "0.1.0"}},
        "components": components}
(out / "maven-sbom.cdx.json").write_text(json.dumps(sbom, indent=2))
apk = base / "outputs/apk/debug/app-debug.apk"
if apk.exists():
    with zipfile.ZipFile(apk) as z:
        native = [{"path": n, "sha256": hashlib.sha256(z.read(n)).hexdigest(), "bytes": z.getinfo(n).file_size}
                  for n in sorted(z.namelist()) if n.startswith("lib/") and n.endswith(".so")]
        dex = [{"path": n, "sha256": hashlib.sha256(z.read(n)).hexdigest(), "bytes": z.getinfo(n).file_size}
               for n in sorted(z.namelist()) if n.startswith("classes") and n.endswith(".dex")]
    (out / "apk-code-inventory.json").write_text(json.dumps({"native": native, "dex": dex}, indent=2))
print(f"Maven inventory: {len(components)} unique package versions")
