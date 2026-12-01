# M2 – technisches Fundament (erster Implementierungsschritt)
Eigenständiges Gradle-Projekt unter apps/Lernova, ohne Änderung des Root-Builds oder gemeinsamer CI. JDK 17, Gradle 8.9, Android SDK 35, AGP 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28, Room 2.6.1, Compose BOM 2024.12.01. Bewusst fest gepinnte, nicht als aktuellste behauptete Versionen; Kompatibilitäts- und Sicherheitsprüfung im Build-Gate erforderlich. minSdk 26, targetSdk 35, applicationId com.lernova.app sind technische Vorschläge. Kein Internetrecht, kein Konto, Android Auto-Backup deaktiviert; manueller Export erst M8.
## Lokaler Build
Mit installiertem Gradle 8.9 und JDK 17, Android SDK 35: im Verzeichnis apps/Lernova `gradle :app:assembleDebug :app:testDebugUnitTest`; Instrumentierung mit Emulator/Gerät: `gradle :app:connectedDebugAndroidTest`. Eigenen Wrapper inklusive JAR in M2-Build-Gate erzeugen und prüfen; nicht den Root-Wrapper ändern. Room-Schema beim ersten erfolgreichen Build generieren und versionieren. Keine destruktive Migration.
## Umfang
Fünf Room-Entitäten mit stabilen UUIDs, Fremdschlüsseln, Indizes und Cascade-Löschung; DAO-Grundoperationen, DB-Initialisierung, reine Fortschrittsfunktion, Compose-Startscreen mit Systemtheme, Basis-Vektoricon und Testquellen. Noch keine Modulverwaltung, echte Navigation, Vorlagenübernahme, Datensicherung, finale Splash-/Adaptive-Icons oder Schriftintegration. UI-Datenbestand leer; keine Beispieldaten persistiert.
## Abnahme
Build, Unit-Tests, Instrumentierung, Schemaexport, Manifestprüfung und Installation müssen noch tatsächlich ausgeführt werden. Kein APK-Artefakt und keine Testergebnisse behauptet. M2 bleibt bis Build-Gate offen.
## Wrapper-Start (aktualisiert)
Linux/CI: `bash validation/bootstrap-wrapper.sh` (curl, sha256sum erforderlich), danach `./gradlew :app:assembleDebug :app:testDebugUnitTest`. Die offiziellen Skripte und Properties sind versioniert; die JAR wird vor Verwendung anhand der veröffentlichten Gradle-8.9-SHA256 verifiziert. Binärdatei noch nicht im Repository. Windows: JAR aus offizieller gepinnter Quelle beziehen und SHA256 vor gradlew.bat prüfen. Kein Root-Wrapper verwendet.

## Aktueller Kandidat für M2.2
AGP 9.5.3, Gradle 9.6.1, Build Tools 36.0.0, JDK 17; Built-in Kotlin, Kotlin 2.4.21, KSP 2.3.14. compile/target/minSdk unverändert. Erneute CI erforderlich; frühere Versionen oben sind historisch.

Aktualisierung nach Lauf 8: Kotlin/Compose 2.4.20 statt 2.4.21, direkte Compose-Plugin-Modulauflösung. Sonstige Toolchain unverändert. CI-Erfolg noch offen.

Aktualisierung nach Lauf 9: Room 2.8.4, Commons Lang 3.18.0 im Buildscript. Datenbankversion und minSdk unverändert. Erneute CI erforderlich.
