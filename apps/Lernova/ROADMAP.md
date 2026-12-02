# Roadmap
| Meilenstein | Ziel | Status |
|---|---|---|
| M0 | Produktkonzept, Anforderungen, Produktregeln | Kern bestätigt; Detailfreigabe offen |
| M1 | Designsystem, Name, Icon, Splashscreen, Screens | Name/Richtung/Icon bestätigt; visuelles Paket offen |
| M2 | Eigenständiges technisches Fundament, Datenmodell, lokale Speicherung | Nicht begonnen |
| M3 | Module und Kapitel, Bearbeiten/Sortieren/Archiv | Nicht begonnen |
| M4 | Lernschritte und Checklisten | Nicht begonnen |
| M5 | Vorlagen und Stapelerstellung | Nicht begonnen |
| M6 | Fortschritt und Dashboard | Nicht begonnen |
| M7 | Suche, Filter, Rückgängig, Navigation, Animationen | Nicht begonnen |
| M8 | Export, Import, Wiederherstellung | Nicht begonnen |
| M9 | Qualität, Sicherheit, Accessibility, Geräte-/UX-Tests | Nicht begonnen |
Nächster Schritt: finales visuelles Markenpaket (2–3 Balanced-Bloom-Endvarianten, Splashscreen, Mini-Brand-Board, erste UI-Screens); danach Designfreigabe und technische Entscheidungen. Keine Termine oder Implementierungsfortschritte erfinden. PRs separat prüfen; keine fremden Apps ändern.

## M1-Untermeilensteine
- M1.1 Visuelles Markenpaket: Entwürfe erstellt, Freigabe offen.
- M1.2 UI-/Designsystem und UX-Details: noch offen.

M1.1: Icon A bestätigt, PR #87 gemergt. M1.2: Spezifikation und Prototyp zur Freigabe. M2 danach.

M1.2 genehmigt und gemergt. M2.1 Projekt-/Datenfundament erstellt; M2.2 Build-Gate (Wrapper, Schemaexport, Unit-/Gerätetests, APK) offen. M3 erst nach erfolgreichem Gate.

M2.1 gemergt. M2.2: reine Fortschrittslogik lokal geprüft; Android-Build-Gate offen, separater CI-Workflow benötigt ausdrückliche Pfadfreigabe.

M2.2: dedizierter CI-Workflow eingerichtet, tatsächliche Build-/Testresultate ausstehend; Gerätetest und Wrapper weiterhin offen.

M2.2: Android-Build, Gradle-Unit-Tests, Lint, Schemaerzeugung, APK-Signatur und INTERNET-Manifestprüfung erfolgreich in Run 46713974735. Verbleibendes Gate: Instrumentierung, Installation, Wrapper, Schema-Versionierung und Sicherheitsprüfung.

M2.2: vollständiges CI-Gate in Lauf 46750974541 bestanden, inklusive OSV ohne Funde. Restpunkte: physische Installation, Wrapper-JAR dauerhaft versionieren bzw. Bootstrap ausdrücklich akzeptieren, Nutzerfreigabe PR #91. Keine vollständige APK-Sicherheitsfreigabe.

M2.2 abgeschlossen nach Nutzerfreigabe PR #91 (CI erfolgreich, Bootstrap vorläufig akzeptiert). M3 begonnen: CRUD, Sortierung, Archiv, lokaler Katalog. M3-Abnahme nach CI und praktischer UX-Prüfung; M4–M9 unverändert.

M3 abgeschlossen: erfolgreicher Nutzer-Praxistest und CI, PR #92 gemergt. M4 begonnen: Lernschritte/Checklisten. M7 verbindlich ergänzen: eigene persistente Erscheinungsbild-Einstellung mit System (Standard), Hell, Dunkel, unabhängig vom System bei manueller Wahl; Wechsel ohne Datenverlust. Keine Vorziehung in M4.

M4 abgeschlossen (Nutzerabnahme und Merge #93). M5 erste Implementierung: Vorlagen/Mehrfachanwendung/Stapel. Standardvorlage und Schnellzugriff noch offen; M6 unverändert.

M5: Standardvorlage und Schnellzugriff in Kapiteln sowie bei Stapelerstellung ergänzt. Abnahme nach neuem CI und Gerätetest.

M5 abgeschlossen nach Nutzerabnahme und Merge #94. M6 Implementierung: Übersicht, Spectrum Ring, gewichteter Fortschritt, Archiv-Ausschluss, unplanbare/ungeplante Kapitel, Modul-/Kapitelanzeigen, Navigation Übersicht/Module/Vorlagen. M7 weiterhin individuelle Designeinstellung und UX.

M6 abgeschlossen. M7 in kleine Abnahmerunden aufgeteilt: M7.1 Erscheinungsbild und persistente Ansicht; M7.2 Suche/Filter; M7.3 Rückgängig/Duplizieren/einklappbare Schritte; M7.4 Entwurfs-/Tastatur-/Barrierefreiheits- und visuelle Qualitätsrunde. M8 berücksichtigt lokale Einstellungen bei Backup. M7.1 CI offen.

M7.1 abgeschlossen. M7.2: lokale Suche nach Modul- und Kapitelnamen, kombinierbare Statusfilter in Übersicht/Modulverwaltung/Archiv, Trefferzahlen und Reset, Sortieraktionen bei gefilterten Listen deaktiviert. M7.3 und M7.4 unverändert.

M7.2 abgeschlossen nach Nutzerfreigabe. M7.3 erste Runde: Duplizieren von Modulen, Kapiteln, Lernschritten, Vorlagen; Rückgängig für Schrittstatus/-löschung und Archivstatus; Einklappen. Weitere Undo-Fälle und UX-Abnahme prüfen.

M7.3.1 verbindlich (Nutzerwunsch): Scroll- und Platzoptimierung vor M7.4. Gemeinsamer LazyColumn-Scrollbereich für Kopf und Inhalte in Modul-/Kapitel-/Archiv-/Schritt-/Vorlagenlisten, kompakte Suche/Filter, FAB, Aktionsmenüs, Tastaturabstand und Geräteabnahme. Dashboard bereits durchgehend scrollbar, Dialoge bereits scrollbar. M7.3.1 auf PR #98, gemeinsamer Praxistest vor Merge.

M7.3/M7.3.1 abgeschlossen. M7.4: lokale Texteingabeentwürfe in Modul-/Kapitel-/Schritt-/Vorlageneditor und Kapitelstapel, Wiederöffnung beim erneuten Aufruf des Editors, Verwerfen/Speichern, Baseline-Schutz, Tastatur-/Barrierefreiheitsverbesserungen, UX-Praxistest. Vollständige Dialog-/Auswahl-/Scrollwiederherstellung nicht Teil dieser ersten Implementierung. M8 Backup-Umfang für Entwürfe gesondert entscheiden.

M7 abgeschlossen nach Nutzerabnahme. M8: lokaler Export/Import über Android-Dokumentauswahl, JSON v1, vollständige Datenhierarchie, Fortschritt, Archiv, Vorlagen und Erscheinungsbild/Standardvorlage, Vorabprüfung, Vorschau und ausdrückliche Ersatzbestätigung. Keine automatische Zusammenführung. M9 abschließende Sicherheit und QA.


## M9 – Verbindliche Abschluss-Roadmap (Nutzerfreigabe 02.12.2026)
M9 beginnt nach bestätigtem M8-Merge. Vorbereitung auf separatem Zweig erlaubt keine Freigabe oder Veröffentlichung.
- M9.1 Statische Sicherheitsanalyse: MobSF-APK-Bericht, Quellcode/Manifest/Dateiverarbeitung, vollständige Abhängigkeiten und SBOM, Native-Code, Datenschutz, Befundtriage. Abnahme: reproduzierbarer Scan und nachvollziehbare Behandlung aller relevanten Befunde.
- M9.2 Dynamische Sicherheitsanalyse: isolierte Android-Umgebung, Netzwerk-, Dateizugriffs- und Laufzeitprüfung, Datenunterbrechungen.
- M9.3 Performance und Stabilität: Start, RAM, große Lernpläne/Importe, Scrollen, Langzeitstabilität, physisches leistungsschwächeres Gerät.
- M9.4 UX/Design: Typografie, Symbole, Animationen, Kontrast, große Schrift, TalkBack, Tastatur und Navigation.
- M9.5 Release-Härtung: dauerhafte Signatur, nicht-debuggable Release, Installations-/Updateprüfung, Play-Protect-Warnungen untersuchen, Schlüssel nie im Repository.
- M9.6 Finale Release-Abnahme: Regression, Datenschutzinformationen, Lizenzen und Namensprüfung, Version 1.0.0 erst nach ausdrücklicher Freigabe.
Release-Gates: keine unbehandelten hohen/kritischen Befunde; keine unerklärten Netzwerkaktivitäten oder unnötigen Berechtigungen; zuverlässige Wiederherstellung ohne reproduzierbaren Datenverlust; Performance und barrierearme Bedienung praktisch bestätigt; dauerhafte Release-Signatur und erfolgreiches Installations-/Updateverfahren; finaler Regressionstest. Kein Release allein aufgrund von OSV.
M9.1 Vorprüfung: validation/M9.1-SECURITY.md. MobSF und vollständige statische Prüfung offen.
