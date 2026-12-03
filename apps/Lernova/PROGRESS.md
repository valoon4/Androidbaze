# Projektstand – 2026-12-01
## Erarbeitet
Produktidee, hybrides Vorlagensystem, minimalistischer Umfang, Struktur Module/Kapitel/Schritte, konzeptionelle Interaktionsprototypen, Fortschrittsvarianten, Navigation und Roadmap. Drei Colorful-Clarity-Varianten verglichen; Vibrant Balance ausgewählt. Namens- und Icon-Auswahl verengt; Lernova + Balanced Bloom bestätigt. Erste schriftliche Marken-Spezifikation erstellt.
## Nicht erledigt
Produktionsicon, finale geometrische Varianten, tatsächliches Brand-Board/Splashscreen/UI-Assets, technische Implementierung, APK, Tests, Markenprüfung. Konzeptgrafik nicht als Binärdatei übertragen. Keine Aussagen zu funktionierender App.
## Nächster Schritt
M1 visuelles Markenpaket finalisieren, Nutzerfreigabe einholen, anschließend Designsystem und M2 konkretisieren. Bei jeder Änderung Roadmap, Entscheidungen, Changelog und diese Datei synchron halten. Dokumentationsstand ist kein Implementierungsstand.

## M1.1 – zur Prüfung
Drei SVG-Iconvarianten, Brand-Board, Vordergrund-/Monochrom-Studien, zwei Splashscreen-Entwürfe und vier statische UI-Screens unter design/m1.1/ erstellt. A empfohlen, Freigabe offen. Keine Android-Implementierung oder Gerätetests.

## M1.2
PR #87 gemergt, Balanced Bloom A bestätigt. UI-Tokens, Komponenten, Flows, Zustände, Abnahmeplan, statische Kontrastprüfung und lokaler HTML-Konzeptprototyp erstellt. M1.2 zur Freigabe; keine Android-Implementierung oder Gerätetests.

## M2 – erster Implementierungsschritt
PR #88 gemergt nach Freigabe. Eigenständiges Gradle-Projekt, Room-Schema/DAO, Compose-Startscreen, Fortschrittsfunktion und Testquellen hinzugefügt. Build-Gate offen; keine APK und keine ausgeführten Tests.

## M2.2 – Teilvalidierung
PR #89 gemergt. Kotlin/JVM Fortschrittsprüfung 10/11 vor, 11/11 nach Rundungsfix. Android-Build und Tests blockiert; keine APK. Siehe validation/RESULTS.md.

## M2.2 – CI
PR #90 gemergt. Dedizierter Lernova-Workflow eingerichtet; Build-Ergebnis und Artefakte noch nicht verifiziert. Instrumentierung, Wrapper und Sicherheitsprüfung bleiben offen.

M2.2: dritter CI-Lauf 46713974735 erfolgreich; APK und Reports verfügbar. Instrumentierung, Geräteinstallation, Wrapper, Schema-Versionierung und Sicherheitsprüfung offen. PR #91 noch nicht gemergt.

M2.2 Qualitätsrunde: 10/10 JUnit-Tests aus Report bestätigt, 0 Lint-Fehler/11 Warnungen. Schema-Baseline, Backup-Regeln, gepinnte Actions, Wrapper-Erzeugung, Instrumentierung und OSV-Audit ergänzt. Neuer CI-Lauf noch nicht validiert; Wrapper-Dateien noch nicht eingecheckt.

M2.2: Wrapper-Prüfsummenfehler aus Run 46717157226 korrigiert. Skripte und Properties versioniert, JAR über verifizierenden Bootstrap bereitgestellt; JAR selbst noch nicht im Git-Tree. Instrumentierung und OSV weiter offen.

M2.2 Run 46718314844: Build, Wrapper, Schema und Android-Instrumentierung bestanden. OSV 15 betroffene Paketversionen/61 Meldungen; Remediation-Kandidaten und Scope-Bericht ergänzt. Neuer CI-Lauf erforderlich; keine Sicherheitsfreigabe.

M2.2: siebter Lauf an KSP/AGP-Inkompatibilität gescheitert. AGP/Gradle/Build-Tools abgestimmt und Built-in-Kotlin-Migration vorbereitet. Sicherheitsprüfung und vollständige erneute Validierung offen.

M2.2: achter Lauf an Compose-Marker-Auflösung gescheitert. Kotlin/Compose 2.4.20 und direkte Modulauflösung vorbereitet; neuer Build und OSV offen.

M2.2: neunter Lauf mit 218 geprüften Paketversionen und einer neuen OSV-Meldung; ursprüngliche 60 IDs nicht erneut gemeldet. Room/KSP-Codegenerierung fehlgeschlagen. Room 2.8.4 und Commons Lang 3.18.0 als gezielte Korrekturen eingetragen; erneute CI offen.

M2.2: zehnter Lauf 46750974541 vollständig grün, OSV 226 Paketversionen/0 Funde, Android-Instrumentierung und Room-Schema bestanden. Technische CI-Freigabe erreicht; physischer Smartphone-Test und eingecheckte Wrapper-JAR weiterhin offen. PR #91 wartet auf Nutzerfreigabe; Dokumentationscommit separat zu validieren.

M2.2: PR #91 nach erfolgreichem Lauf 46753009001 gemergt; Nutzer akzeptiert vorläufig verifizierten Wrapper-Bootstrap. Physischer Gerätetest offen. M3 erster Implementierungsschritt: lokale Modul-/Kapitelverwaltung, Bearbeiten, Sortieren, Archiv/Wiederherstellung, bestätigtes Löschen. UI- und CI-Validierung noch offen.

M3: erster Funktionsbuild 46754913639 vollständig grün; 16 Unit- und 2 Instrumentierungstests, 0 Fehler; OSV 226/0, Lint 0 Fehler/12 Versionswarnungen. APK bereitgestellt. Praktischer Geräte-/UX-Test und PR #92 Freigabe offen.

M3: Nutzer meldet erfolgreichen Smartphone-Praxistest und genehmigt PR #92. Letzter CI-Lauf 46756742762 erfolgreich; PR #92 gemergt (da95e949f1f4b1a06bd3a50c7de588ec357cf272). M4 begonnen: individuelle Lernschritte CRUD, Reihenfolge, persistente Checkboxen, lokale Kapitelanzeige und Archivschutz implementiert; CI und Geräteabnahme offen.

M4: Nutzer meldet erfolgreichen Praxistest und genehmigt PR #93; CI 46759121919 vollständig erfolgreich, OSV 226/0, PR gemergt. M5 begonnen: Vorlagenverwaltung, Kopieren in mehrere Kapitel, Kombination, Stapelerstellung, Vorschau und Dublettenentscheidung implementiert. CI/UX offen.

M5 erster CI-Lauf 46863754980 vollständig erfolgreich, OSV 226/0. Standardvorlage und Schnellzugriff implementiert, zweiter CI-Lauf ausstehend.

M5: vollständiger zweiter CI-Lauf 46865040549 erfolgreich, 24 Unit-/5 Instrumentierungstests bestanden, OSV 226/0, Lint 0 Fehler/13 Warnungen. Standardvorlagen-Persistenztest bestanden. APK bereitgestellt. UI-/Prozessneustart-Praxistest und PR #94 Freigabe offen; Dokumentationscommit erneut zu validieren.

M5: Nutzer meldet erfolgreichen Praxistest und genehmigt PR #94; letzter CI-Lauf 46867629361 erfolgreich, OSV 226/0, Merge bb99240fe9787e033d11b2d8722f18ff90a68a00. M6 begonnen: transaktionale Dashboard-Snapshots, gewichtete Fortschrittsregeln, Spectrum Ring, Modul-/Kapitelanzeigen und zentrale Navigation implementiert. CI und UX-Abnahme offen.

M6 erster CI-Lauf 46869595201 erfolgreich, 29 Unit-/6 Instrumentierungstests bestanden, OSV 226/0, Lint 0 Fehler/13 Warnungen. APK bereitgestellt. Spectrum-Ring-Darstellung und Navigation auf physischem Gerät abnehmen; PR #95 offen. Dokumentationscommit erneut zu validieren.

M6: Nutzer bestätigt erfolgreichen Praxistest, 24/24 Checklistenpunkte markiert, Freigabe #95; CI 46870671099 erfolgreich, OSV 226/0, Merge c9f5ae036f31bc25c4780a3d3aa393d54a887389. M7.1 begonnen: Erscheinungsbild und persistente Navigation implementiert; CI/UX offen.

M7.1: Nutzer meldet erfolgreichen Praxistest (20/20 abgehakt) und genehmigt #96; CI 46872419547 für 4eb4db8709cc6b28e27e484959385a8dc61882bb erfolgreich, OSV 226/0, Merge 10744f88ed1e52d663715a119a942ca304269a57. M7.2 Suche/Filter implementiert, CI und Geräteabnahme offen.

M7.2: CI 46875972308 erfolgreich, 42 Unit- und 7 Instrumentierungstests bestanden, OSV 226/0, Lint 0 Fehler/15 Warnungen. APK extrahiert und Artefaktprüfsummen verifiziert. Praktische Suche/Filter/Dashboard-Abnahme offen. PR #97 offen, Dokumentationscommit erneut zu validieren.

M7.2: Nutzer meldet erfolgreichen Praxistest und genehmigt #97; 23/24 Checklistenpunkte markiert, Mehrwortsuche unmarkiert (automatisierter Test vorhanden). CI 46894509111 erfolgreich, OSV 226/0, Merge 26f92565cabe8fe9de22c2c38b44796ccd08c472. M7.3 erste Implementierung: Kopien, Schritt-Undo, Archiv-Undo und Einklappen; CI offen.

M7.3 CI 46897008326 erfolgreich (alle Schritte), OSV 226/0. M7.3.1 verbindlich aufgenommen und implementiert, gemeinsame Scrolllisten, kompakte Aktionen, FAB, sichtbarer Undo-Hinweis außerhalb Scrollliste. Neuer CI-Lauf ausstehend.

M7.3 + M7.3.1: CI 46898838072 erfolgreich, 46 Unit-/8 Instrumentierungstests bestanden, OSV 226/0, Lint 0 Fehler/15 Warnungen. APK extrahiert, vier Artefaktprüfsummen verifiziert. Praktische gemeinsame Abnahme offen; PR #98 offen, Dokumentationscommit erneut zu validieren.

M7.3/M7.3.1: Nutzer meldet erfolgreiche gemeinsame Praxistests und genehmigt #98; CI 46900365290 vollständig erfolgreich, OSV 226/0, Merge 0105fd89ae4d2ac0e3b2d5e40b0e7ae3165c4d32. M7.4 erste Implementierung: persistente Texteingabeentwürfe, Baseline-Prüfung, scrollbare Editoren, Radio-/Löschsemantik und responsiver Ring. CI/physische Abnahme offen.

M7.4: CI 46910813225 erfolgreich, 49 Unit-/9 Instrumentierungstests bestanden, OSV 226/0, Lint 0 Fehler/17 Warnungen. APK extrahiert, vier ZIP-Prüfsummen verifiziert. Praxisabnahme (insbesondere Prozessneustart, Editor, Tastatur, Konflikte) offen; PR #99 offen, Dokumentationscommit erneut zu validieren.

M7.4: Nutzer meldet erfolgreichen Praxistest und genehmigt PR #99. CI 46912697587 für 3d879d00edd44e695443b4c320f2a0fe271030d0 vollständig erfolgreich, OSV 226/0; bereits gemergt als c62ce6155e85ef83db615ae15ba3345eeac4a7f8. M8 erste Implementierung: versionierter JSON-Export/Import, Validierung, Vorschau, bestätigter transaktionaler Ersatz, lokale Einstellungen. CI und Praxisabnahme offen.

M8 erster CI-Lauf 46916840674 erfolgreich: 56 Unit-/10 Instrumentierungstests, OSV 226/0, Lint 0 Fehler/18 Warnungen, alle vier ZIP-Digests verifiziert. Strengere Restore-Sicherheitsprüfung und 5 zusätzliche Tests ergänzt. Neuer CI-Lauf und Geräteabnahme ausstehend.

M8-Härtung: CI 46922594832 erfolgreich, 58 Unit-/13 Instrumentierungstests bestanden, erzwungener SQLite-Rollback und Schutz vor veraltetem Snapshot bestanden, OSV 226/0, Lint 0 Fehler/18 Warnungen. APK extrahiert, vier ZIP-Prüfsummen lokal verifiziert. Praktische SAF-/Pflicht-Sicherungs-/Restore-Abnahme offen; PR #100 offen, Dokumentationscommit erneut zu validieren.

M9.1: final CI 46972957338 and 46972957317 passed, verified 58 unit + 13 instrumentation tests, OSV 243/0, Guava 33.8.0-jre all five scopes, no old version; MobSF digest pinned/confirmed, unchanged findings score64. PR #101 merged d9f4cb2ebd0856723aa66aa1e1d99be4d9146bb9. Static debug scope accepted, release/debug/native/privacy residual risks remain. M9.4.0 PR #102 merged. M9.4.1 implemented central Chromatic Bloom theme, 12 module palette tokens/contrast-adjusted progress, local variable Plus Jakarta Sans/OFL, local vector resources and replacement of main glyph icons; 5 unit + 2 instrumentation tests added. CI/device validation pending; dashboard/layout redesign follows M9.4.2, full detail screen polish M9.4.3/4. No domain, schema, permission, backup format or dependency changes.

M9.4.1: Nutzer meldet erfolgreichen Praxistest, alle 21 Checklistenpunkte markiert; PR #103 nach CI 46975687307/46975687142 gemergt als 8d3252caaf2658251c5f111b0b59d93ca7af2853. M9.4.2 begonnen: BloomAppShell mit originaler transparenter Wortmarke, Settings und barrierearmem Tab-Bar-Pill; BloomDashboard mit Hero, neutralem proportionalem Spectrum Ring, adaptiven Statistiken, Modul-Karten, Suche/Filter und Leerzustand. 4 Geometrie-Unit-Tests und 2 echte Compose-Instrumentierungstests ergänzt; Compose UI Test JUnit4 als reine androidTest-Abhängigkeit über bestehende BOM; CI/OSV/MobSF müssen neue Testabhängigkeiten bestätigen. Keine produktive Bibliothek, keine Daten-/Schema-/Backup-/Berechtigungsänderung. Keine echten Screenshots oder Geräteabnahme bisher.

M9.4.2 Nachtrag: Nutzer genehmigt zweistufigen Spectrum Ring vor Merge von PR #104. Alle geplanten Module erhalten ihren proportionalen Gesamtbogen, gedämpft offen / kräftig erledigt, Legende und passende Dashboard-Karten-Tracks. Geometrie-, Kontrast- und Compose-Pixeltests ergänzt. Vorherige CI-Ergebnisse 84/84, OSV 256/0 gelten nur für d86d6bb. Neue CI- und Praxisabnahme offen.

M9.4.2 inklusive Spectrum Ring 2.0: Nutzerabnahme 03.12.2026 (10/10 Ring-Prüfpunkte), PR #104 gemergt als a19cfd65f42a5a837722750b0013426a5050bbe1, CI 46987071761 und 46987071721 Versuch 2 erfolgreich, 89 Tests, OSV 256/0. M9.4.3 erster Implementierungsstand: Modulkarten, Kapitelkarten, Lernschritte, Aktionsleisten, adaptive Suche und visuelle Farb-/Symbolauswahl; 2 Unit- und 2 Compose-Tests ergänzt, CI/Praxistest offen. Keine Domain-/Schema-/Berechtigungsänderung.

M9.4.3: Nutzer meldet erfolgreichen Praxistest, PR #105 gemergt als e6d3492882e10c8e812d82234bcf5d603f619fe7; beide finalen CI-Läufe 47114914289/47114914139 erfolgreich, 93 Tests, OSV 256/0 gemäß dokumentierter Auswertung. M9.4.4: einheitliche Bloom-Dialoge, Vorlagenkarten, Erscheinungsbild-Karten, Editoren mit expliziter Entwurfspause, strukturierte Backup-Aktionen und Wiederherstellungsvorschau, vier neue Compose-Tests. CI/Praxistest offen; keine Änderungen an Domain, Backupformat, Datenbankschema, Berechtigungen oder Abhängigkeiten.
