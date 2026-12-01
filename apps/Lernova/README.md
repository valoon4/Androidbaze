# Lernova
Minimalistischer, methodenunabhängiger Lerntracker für Android. Lernstoff strukturieren, individuelle Lernschritte abhaken, Bearbeitungsfortschritt sichtbar machen.
Stand: 2026-12-01, Konzeptphase; keine Implementierung.

## Dokumentation
- [Produktkonzept](PRODUCT_CONCEPT.md)
- [Anforderungen](REQUIREMENTS.md)
- [Marke](BRAND_IDENTITY.md)
- [Designsystem](DESIGN_SYSTEM.md)
- [Architektur](ARCHITECTURE.md)
- [Roadmap](ROADMAP.md)
- [Entscheidungen](DECISIONS.md)
- [Fortschritt](PROGRESS.md)
- [Änderungsverlauf](CHANGELOG.md)

## Isolation
Alle Lernova-Dateien ausschließlich unter apps/Lernova/. Keine Änderungen an anderen Apps, Root-Gradle, gemeinsamen Workflows oder Skripten ohne separate ausdrückliche Genehmigung. Eigenständiges Build-Projekt ist vorgeschlagen. Änderungen per separatem PR; Fortschritt, Entscheidungen und Tests bei jedem Meilenstein aktualisieren. Keine privaten Lerndaten oder Geheimnisse in diesem öffentlichen Repository.

## M2 – Android-Fundament
Eigenständiges Gradle-Projekt in diesem Ordner. [Technische Einrichtung und Build-Gate](TECHNICAL_SETUP.md). Frühere Konzeptstatus-Angaben sind historisch; Implementierung begonnen, Build noch nicht validiert.
