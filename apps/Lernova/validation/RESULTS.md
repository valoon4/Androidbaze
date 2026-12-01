# M2.2 – Validierungsprotokoll, 2026-12-01
Basis: main 684f21e50d81d5c64657be25cee5cac1ae113980. Progress.kt aus GitHub abgerufen und in lokaler Umgebung mit Kotlin/JVM 1.9.0 und OpenJDK 21.0.12 kompiliert. Separater Check-Harness, nicht Gradle/JUnit. Erster Lauf 10/11: 12,5% ergab 12 statt 13 (round ties-to-even). Umstellung auf roundToInt, erneuter Lauf 11/11 bestanden: empty, zero, full, weighted, near full, new step, invalid, negative, empty aggregate, overflow, half rounding. JUnit-Testquellen entsprechend ergänzt, nicht ausgeführt.
## Blocker
Kein Gradle, Android SDK oder adb im lokalen Container; GitHub-Host via git nicht auflösbar. Kein Android-Build, keine APK, kein Room-Schemaexport, keine Instrumentierung, keine Abhängigkeits-/Sicherheitsprüfung. Kein Wrapper erzeugt. GitHub-Workflows müssen unter .github/workflows/ liegen; ausdrückliche Zustimmung für eine neue ausschließlich Lernova betreffende Workflow-Datei außerhalb apps/Lernova/ erforderlich. Inaktive Vorlage in diesem Ordner, nicht ausgeführt. Vor Aktivierung Actions-Versionen/Runner prüfen und möglichst auf geprüfte SHAs pinnen. Geräte-/Emulatortests separat erforderlich.
## Gate
M2.2 bleibt offen bis Android-Build, Gradle-Unit-Tests, Lint, Schemaexport, Manifestprüfung und Installation/Instrumentierung nachgewiesen sind. Keine anderen Apps oder gemeinsamen Dateien verändert.

## CI erster Lauf
Run 46709012847: JDK und Gradle erfolgreich eingerichtet; SDK-Schritt fehlgeschlagen (sdkmanager: command not found, Exit 127). Build und Tests übersprungen, keine APK. Explizites Android-SDK-Setup ergänzt; Wiederholung erforderlich. Warnungen zu veralteten Actions/Node-Versionen noch zu prüfen.

## CI zweiter Lauf
Run 46709239908: SDK-CLI vorhanden, Setup-Action scheitert an ihrem Standardpaket `tools` (nicht mehr verfügbar). Action-Metadaten v3 geprüft: packages ist überschreibbar. Explizit platform-tools, platforms;android-35 und build-tools;35.0.0 gesetzt. Keine Kompilierung oder Tests in diesem Lauf; erneuter Lauf erforderlich.

## CI dritter Lauf – erfolgreich
Run 46713974735, Head 6ab2f3138aeaf689043933b29546716062f30391: SDK-Setup, assembleDebug, testDebugUnitTest und lintDebug erfolgreich; BUILD SUCCESSFUL in 2m49s. APK-Signaturprüfung erfolgreich, Manifest ohne INTERNET; einzige im Log ausgegebene uses-permission: com.lernova.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION. Room-Schema 1.json vorhanden (noch nicht versioniert). Artefakte: lernova-debug 15523128846 (8468728 Bytes ZIP), lernova-validation-reports 15522873898. Keine Instrumentierung, Installation, vollständige Sicherheitsprüfung oder Wrapper-Verifikation. Actions/Node-Deprecations bleiben offen. Quelle: https://github.com/valoon4/Androidbaze/actions/runs/46713974735

## Qualitätsrunde
Run 46715818240: 10 JUnit-Tests, 0 Fehler/ignoriert; Lint 0 Fehler, 11 Warnungen. Schema aus Report 15524108295 inhaltlich übertragen (Hash f3778afac8d8a2bfe282d6af46a4b651), CI prüft unveränderten Export. Backup-Regeln für Cloud und Transfer ergänzt. Actions auf überprüfte Commit-Referenzen aktualisiert. CI erzeugt Wrapper und testet ihn; binäre Wrapper-JAR kann über aktuellen Connector nicht direkt gelesen werden, muss nach Artefaktübernahme versioniert werden. Android API 33 Instrumentierung und OSV-Abfrage der aufgelösten Maven-Abhängigkeiten hinzugefügt, Ergebnisse noch offen. Keine vollständige APK-Sicherheitsanalyse.
