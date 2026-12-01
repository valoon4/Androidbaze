# Technische Planung – noch nicht bestätigt
Vorschlag: eigenständiges Android-Projekt unter apps/Lernova/, Kotlin, Jetpack Compose, Room/SQLite, lokale Speicherung, kein Konto/Netzwerk/Tracking. Keine Abhängigkeit von anderen Apps, keine Root-Gradle-Integration. Build-Konfiguration, Paketname, minSdk, Versionen, Lizenz und Testgeräte später festlegen. Keine Code-Implementierung erfolgt.
## Datenmodell (Entwurf)
Module(id, name, colorKey, iconKey, sortOrder, archived); Chapter(id, moduleId, title, sortOrder); LearningStep(id, chapterId, title, sortOrder, completed); Template(id, title); TemplateStep(id, templateId, title, sortOrder). Stabile IDs, Fremdschlüssel, transaktionale Stapelerstellung. Vorlagen in unabhängige Schritte kopieren. Fortschritt aus gespeicherten Zuständen ableiten, nicht redundant als Prozentwert persistieren. Einstellungen und Navigation/Entwürfe lokal speichern. Datenverlust durch Migrationen/Import verhindern; versionierter Backup-Export über Android-Dateiauswahl. Details in M2 entscheiden.
## Qualität
Unit-Tests für Fortschritt, Vorlagenkopien und Grenzfälle; Datenbank-/Migrationstests; UI-Tests für Navigation, Eingabe, Rückgängig und Wiederherstellung; Offline-/Gerätetests, Sicherheitsprüfung, Datenschutz und Accessibility. Keine Tests ausgeführt, da bisher nur Dokumentation.

## M2 Implementierungsstand
Room-Entitäten, DAO, Datenbankversion 1, Application-lazy DB und Compose-Startscreen implementiert. Progress als reine Funktion. Siehe TECHNICAL_SETUP.md. Build und Datenbanktests ausstehend; keine destruktiven Migrationen. Weitere Repository-/Transaktionsschicht bei den jeweiligen Features.
