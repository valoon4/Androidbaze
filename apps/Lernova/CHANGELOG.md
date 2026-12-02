# Änderungsverlauf
## 2026-12-01 – Konzeptbaseline
- Lerntracker-Idee und Hierarchie Module/Kapitel/Lernschritte definiert.
- Variante C (hybride Vorlagen) und danach Variante A (minimalistischer Tracker) gewählt.
- Bedienprototypen, Fortschrittsregeln, Workflow und Roadmap diskutiert.
- Colorful Clarity, danach Vibrant Balance gewählt.
- Namens-/Icon-Exploration: Lernova und LumaLearn, Blüte und Karten; Balanced Bloom und Lernova bestätigt.
- Schriftliche Markenrichtung festgehalten; Produktionsassets noch offen.
- Eigenen Dokumentationsbereich unter apps/Lernova/ angelegt; keine bestehende App verändert. Keine Implementierung oder Tests.

## M1.1 – 2026-12-01
PR #86 gemergt nach Nutzerfreigabe. Visuelles Markenpaket als SVG-Entwürfe ergänzt; keine fremden Apps verändert.

## M1.2 – 2026-12-01
PR #87 gemergt nach Freigabe, Icon A bestätigt. UX-Spezifikation, Design-Tokens, statische Kontrastprüfung und HTML-Konzeptprototyp ergänzt. Keine Android-Implementierung.

## M2 – 2026-12-01
PR #88 gemergt. Eigenständiges Android-Fundament und Testquellen ergänzt. Kein Build ausgeführt, keine APK. Keine Änderungen außerhalb Lernova.

## M2.2 – 2026-12-01
PR #89 gemergt; Rundungsfehler korrigiert, 11 lokale Kotlin-Prüfungen bestanden. Build-Blocker und inaktive CI-Vorlage dokumentiert.

## M2.2 – CI, 2026-12-01
PR #90 nach Freigabe gemergt. Ausschließlich neuer Lernova-Workflow und Lernova-Dokumentation geändert.

M2.2: dritter CI-Build erfolgreich, APK-Artefakt 15523128846; Ergebnisse dokumentiert.

M2.2: abschließende Qualitätsrunde vorbereitet, Report ausgewertet, Schema-Baseline und Backup-Regeln ergänzt.

M2.2: Wrapper-Prüfsummenfehler behoben; offiziell veröffentlichte Gradle-8.9-Prüfsummen fixiert, Wrapper-Skripte und Bootstrap ergänzt. CI-Wiederholung ausstehend.

M2.2: erfolgreicher Emulator-Test und Wrapper bestätigt, OSV-Funde dokumentiert, Kotlin/KSP und transitive Buildscript-Abhängigkeiten zur erneuten Validierung aktualisiert.

M2.2: Build 7 ausgewertet; AGP/KSP-Inkompatibilität durch abgestimmte Toolchain adressiert, Validierung offen.

M2.2: Compose-Plugin-Auflösung nach Build 8 korrigiert (2.4.20, Maven-Modul); erneute Validierung erforderlich.

M2.2: Build 9 ausgewertet; Room/KSP-Kompatibilität und Commons-Lang-Sicherheitsmeldung adressiert. Validierung ausstehend.

M2.2: Build 10 vollständig erfolgreich; Room 2.8.4 und Commons Lang 3.18.0 validiert, 226 geprüfte Paketversionen ohne OSV-Funde. Ergebnisse dokumentiert.

M2.2 gemergt. M3: erste Modul-/Kapitelverwaltung samt Katalogregeln und Tests hinzugefügt; CI noch offen.

M3: erster Funktionsbuild erfolgreich validiert; 18 automatisierte Tests bestanden, OSV ohne Funde. Keine Codeänderungen erforderlich; Gerätetest offen.

M3 abgeschlossen und Nutzerabnahme dokumentiert. M4: Lernschrittverwaltung und Checklisten mit persistentem Status, Kapitelzähler und Archivschutz; Tests hinzugefügt. M7-Design-Einstellung vorgemerkt.

M4 erfolgreich abgenommen und gemergt. M5: Vorlagen-CRUD, Mehrfachanwendung, Kapitellisten per Zeilen, Vorschau, Archivschutz und atomare Kopien mit Tests.

M5: persönliche Standardvorlage, Schnellzugriff, persistente Auswahl und Grenzen für große Stapel ergänzt.

M5 vollständig CI-validiert: 29 automatisierte Tests bestanden, OSV ohne Funde, Standardvorlagen-Test erfolgreich. Keine blockierenden Buildfehler; Praxistest offen.

M5 abgenommen und gemergt. M6: Dashboard, Spectrum Ring, Modul-/Kapitelprogress, zentrale Navigation und Tests hinzugefügt.

M6: erster Dashboard-Build vollständig CI-validiert, 35 automatisierte Tests bestanden, OSV ohne Funde; praktische UI-Abnahme offen.

M6 abgeschlossen. M7.1: persistente Erscheinungsbild-Auswahl, letzter Tab/Modul/Kapitel/Archiv, ergänzte Farbtoken und Tests.

M7.1 erfolgreich abgenommen und gemergt. M7.2: lokale Titel-Suche, Statusfilter, Trefferanzahl, Reset und Tests.

M7.2 erster Build CI-validiert: 49 automatisierte Tests bestanden, OSV ohne Funde, praktische UI-Abnahme offen.

M7.2 erfolgreich abgenommen und gemergt. M7.3: Duplizieren, Undo für Lernschritte und Archivstatus, Einklappen erledigter Schritte, Tests.

M7.3.1: gemeinsame Scrollbereiche, kompakte Filter und Aktionsmenüs, schwebende Hinzufügen-Schaltflächen in Listen, kompakter Einstellungen-Zugriff.

M7.3 und M7.3.1 gemeinsam CI-validiert: 54 automatisierte Tests bestanden, OSV ohne Funde, praktische UI-Abnahme offen.

M7.3/M7.3.1 abgenommen und gemergt. M7.4: lokale Entwurfssicherung, Wiederaufnahme, scrollbare Editoren, Accessibility-Semantik und responsiver Spectrum Ring.

M7.4 erster Build CI-validiert: 58 automatisierte Tests bestanden, OSV ohne Funde; praktische UI- und Neustart-Abnahme offen.

M7.4 abgenommen und gemergt. M8: versionierte lokale Sicherung, Export/Import, Validierung, Wiederherstellung mit Vorschau und Tests.

M8 erster Build CI-validiert; Wiederherstellung zusätzlich gehärtet durch verifizierte Pflicht-Sicherheitskopie, Snapshot-Prüfung, strengere JSON-Validierung und Rollback-/Grenztests.

M8-Härtung CI-validiert: 71 automatisierte Tests bestanden, erzwungener SQLite-Rollback bestätigt, OSV ohne Funde; praktische Wiederherstellungsabnahme offen.
