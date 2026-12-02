# M9.4 – konkrete Implementierungs- und Abnahmeroadmap

Nutzerfreigabe: Chromatic Bloom Zielrichtung und Vorziehen von M9.4. Reihenfolge M9.1 -> M9.4 -> M9.2 -> M9.3 -> M9.5 -> M9.6. M9.1 CI des Guava-Fix noch offen; PR #101 bleibt unverändert. Design-Dokumentation separat vom M8-Main, keine UI-Implementierung, kein Merge ohne Freigabe. Vor dem ersten Implementierungs-PR aktuellen main nach M9.1 übernehmen; Roadmap dort konsolidieren. Die folgenden Stufen sind Vorschläge zur technischen Umsetzung, nicht behaupteter Fortschritt.

| Stufe | Inhalt | betroffene Bereiche | Abnahme |
|---|---|---|---|
| M9.4.0 | verbindliche Spezifikation, Token-/Icon-Verträge | DESIGN_SYSTEM.md, BRAND_IDENTITY.md, DECISIONS.md, design/m9.4 | Review Design, getrennte Dokumentationsabnahme |
| M9.4.1 | Foundations | MainActivity.kt, ui/design/BloomTheme.kt, BloomTokens.kt, BloomIcons.kt, lokale Font-Ressourcen und Lizenz | Hell/Dunkel/System, 12 Farben/7 Symbole, alle UI-Icons, Kontrasttest, Font-Provenienz, bestehende Daten unverändert |
| M9.4.2 | App-Shell und Übersicht | DashboardScreen.kt, LernovaRoot, SearchControls.kt, gemeinsame Cards/Progress/Navigation | Ring korrekt bei 0/Teil/100/Archiv, Tab/Route erhalten, Settings erreichbar, Suche/Filter unverändert |
| M9.4.3 | Module, Kapitel, Lernschritte | CatalogScreen.kt, LearningStepsScreen.kt, ScrollingList.kt, DraftEditor.kt | CRUD, Archiv/Undo, Duplizieren/Sortieren, offene/erledigte Schritte, Batch/Template, Draft-Schutz, IME, FAB/Scroll |
| M9.4.4 | Vorlagen, Dialoge, Einstellungen, Backup | TemplatesScreen.kt, BackupDialog.kt, DraftEditor.kt, SearchControls.kt | Standardvorlage, Mehrfachanwendung, Export/Import, Pflicht-Sicherheitskopie und Fehler-/Bestätigungsdialoge vollständig erhalten |
| M9.4.5 | Design-QA und Polishing | alle UI-Bereiche; neue Tests/validation docs | Screenshot-Vergleich (hell/dunkel, echte Android-Ansichten), TalkBack, 200% Schrift, Gerätepraxistest, CI und Regression |

## Durchgängige technische Regeln
Keine Room-Migration, keine neuen persistent keys, keine Änderung von Backup v1, Berechtigungen, Domain-Fortschritt oder Such-/Archivregeln. Keine Änderungen anderer Apps, kein Workflow-Änderungsbedarf vorausgesetzt. Vor jeder Stufe tatsächlichen Code lesen. Vorhandene ScrollingList (gemeinsamer Scrollbereich, IME, FAB-Freiraum, Undo-Hinweis) beibehalten, nicht durch verschachtelte Scrollcontainer ersetzen. Draft/rememberSaveable/StateFlow-Identität und Navigation stabil halten. Bestehende Funktionen in Mockup nicht sichtbar? Trotzdem erhalten. Keine ungeprüfte neue Abhängigkeit; falls UI-Testbibliothek nötig, eigene Begründung und OSV-Prüfung. Offline-Fonts, lokale Vektoren; keine Fontdownloads, Tracker, Werbung, Internetpermission.

## Testmatrix je PR
- Build + bestehende Unit- und Android-13-Instrumentierungstests; Lint, Schema unverändert, APK-Signatur/Manifest, erweiterte OSV nach M9.1. Geänderte UI benötigt zusätzlich tatsächliche Interaktionstests (nicht nur statische Stringchecks); wo Infrastruktur fehlt, dokumentierter manueller Test statt vorgetäuschtem automatisiertem Ergebnis.
- Gezielte Token-Kontrasttests, alle Palette-/Icon-Keys und Fallbacks, Fortschrittsring actual data; Regression für bestehenden Suchfilter, Template-/Draft- und Backup-Verhalten.
- Emulator API33, physisches Nutzergerät Galaxy A32 5G (Android 13/4GB laut früheren Projektangaben; aktuelles Gerät beim Test bestätigen); 320/360/411dp, Querformat, 1x/1.3x/2x Schrift, beide Themes. Keine Layoutüberlappung/abgeschnittenen Aktionen, 48dp Touch, TalkBack.
- Screenshot-Set je Stufe, identische Seed-Daten, echter Zustand 12/19, unplanbar/archiviert, lange Namen, leere Liste, Fehlermeldungen, Editoren, Tastatur; keine generierten Mockups als Nachweis.
- Ein PR pro Stufe, ausschließlich Lernova, verifizierte Debug-APK bei relevantem UI-Praxistest, Nutzerfreigabe vor Merge. Keine ungeprüfte Änderung von Schrift oder Layout in weiteren Stufen.
- M9.4 Abschluss erst nach erfolgreich getesteten Ansichten und regressionsfreier Benutzerabnahme. M9.2/M9.3 danach auf tatsächlich überarbeitetem Build. Release-Scan und Signatur M9.5; Datenschutz-/Backup-Verschlüsselungsentscheidung weiter offen.
