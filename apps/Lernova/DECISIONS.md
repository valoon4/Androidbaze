# Entscheidungsregister
| ID | Entscheidung | Status |
|---|---|---|
| D001 | Fächer/Module, Kapitel und beliebige individuelle Schritte mit Fortschrittsanzeige | Nutzeranforderung |
| D002 | Variante C: Vorlagen plus individuelle Schritte | Bestätigt |
| D003 | Variante A: minimalistischer Lerntracker statt Lernplattform | Bestätigt |
| D004 | Colorful Clarity – Vibrant Balance | Bestätigt |
| D005 | Balanced Bloom (Blüte) | Bestätigt |
| D006 | Name Lernova | Bestätigt |
| D007 | Eigener isolierter Bereich im Repository Androidbaze; andere Apps unangetastet | Bestätigt |
| D008 | Drei Navigationstabs und schrittgewichteter Fortschritt | Vorschlag |
| D009 | Native Offline-Architektur mit Kotlin/Compose/Room | Vorschlag |
| D010 | Exakte Blütenform, Farbzuordnung, Schrift, Splashscreen | Arbeitsrichtung; visuelle Freigabe offen |
| D011 | Lokales Backup, Modulpalette und Komfortfunktionen | Vorschlag |
Entscheidungen D001–D007 stammen aus den Nutzerentscheidungen im Projektgespräch. D008–D011 sind keine ausdrücklichen Nutzerfreigaben. Änderungen künftig mit Datum, Begründung und Status dokumentieren.

D012 (Vorschlag): Icon A Balanced als skalierbare flache Vektorfassung; Deep Ink #25243A, Aktionsakzent #5140AD. Variantenwahl offen.

D012: Icon A durch Nutzer bestätigt; Farbrollen bleiben Vorschläge. D013 (Vorschlag): Navigation/UX und Tokens nach design/m1.2; Fortschritts- und Filterregeln, Import zunächst Ersetzen statt Zusammenführen.

D013: M1.2 durch PR-Freigabe bestätigt. D014 (technischer Vorschlag): separates Gradle-Projekt, JDK 17, minSdk 26, SDK 35, Paket com.lernova.app; gepinnte Versionen siehe TECHNICAL_SETUP.md. Buildprüfung offen.

D015 (Arbeitsentscheidung): halbe Prozentwerte kaufmännisch aufrunden (12,5 → 13), bei offenen Schritten weiterhin max. 99%. D016 (offen): dedizierte Lernova-CI-Datei außerhalb des App-Ordners nur nach ausdrücklicher Genehmigung.

D016: Nutzer genehmigte ausdrücklich neue .github/workflows/lernova-debug-apk.yml; alle anderen bestehenden Workflows und Apps bleiben unverändert.

M2.2: Nutzer akzeptiert prüfsummengeschützten Bootstrap vorläufig und genehmigt Merge #91. M3 Implementierungsvorschlag: explizite Speichern-Dialoge mit zustandsstabilen Entwürfen, 120 Zeichen Namensgrenze, Pfeiltasten zur Sortierung, Archiv schreibgeschützt für Kapitel, dauerhafte Löschung nur nach Bestätigung. Diese Details sind noch nicht explizit freigegeben.

Nutzer bestätigt M3-Praxistest und genehmigt #92. Nutzer beauftragt individuelle Dunkelmodus-Einstellung für M7 (System/Hell/Dunkel). M4 technische Entscheidungen: max. 500 Zeichen pro Lernschritt, bestätigtes Löschen, Sortierung über Pfeile, gesamte Checkbox-Zeile anklickbar, Kapitelstatus als erledigt/gesamt und Balken; kein globales Dashboard (M6). Diese Implementierungsdetails zur UX-Abnahme.

Nutzer bestätigt M4-Praxistest und genehmigt #93. M5: explizite Vorschau, standardmäßig exakt gleiche getrimmte Titel überspringen (Groß-/Kleinschreibung bleibt relevant), alternativ bewusst beibehalten; max. 200 Zeilen pro Stapel bzw. Vorlage. Vorlagenkopien unabhängig, neue Schritte offen, leere Vorlagen Entwürfe. Umsetzung zur Abnahme.

M5 Standardvorlage: genau eine optional gewählte Vorlage, lokale SharedPreferences (kein Schemawechsel), keine automatische Anwendung ohne Bestätigung. Leere/fehlende Vorlage nicht auswählbar. Löschen entfernt Auswahl. Kombinierte Schritte maximal 1000, Stapel maximal 10000 potentielle Kopien und 200 Zielkapitel zum Schutz kleiner Geräte. Backup-Einstellung in M8 berücksichtigen.

Nutzer bestätigt M5-Praxistest und Freigabe #94. M6: Ringsegment proportional zur Anzahl geplanter Schritte im Modul, deckende Farbe nur für erledigte Schritte, helle Farbe für offene Schritte; keine künstlichen Segmentlücken. Leere Kapitel nicht als erledigt zählen. Transaktionaler Room-Snapshot ohne Schemaänderung. Navigation hält tabbezogenen Saveable-State, vollständige Prozess-/Screen-Restaurierung bleibt M7.

M6 Nutzerabnahme 24/24 und Merge #95. M7.1: System/Hell/Dunkel in lokalen SharedPreferences; Navigation speichert Tab, Modul, Kapitel und Archivmodus, ungültige IDs fallen auf gültigen Elternbereich zurück. Keine dauerhafte Speicherung ungespeicherter Dialogentwürfe in dieser Runde; folgt M7.4. Einstellungen über Textzugriff im Kopfbereich; keine neue Bibliothek oder Datenbankschemaänderung.

M7.2: Suchwörter unabhängig von Groß-/Kleinschreibung als Teilstrings, alle Wörter müssen innerhalb eines Modulnamens bzw. Modul-/Kapitelnamenspaares vorkommen. Suche und Statusfilter werden UND-verknüpft; Modulstatus basiert auf gesamtem Modul, nicht gefilterten Kapiteln. Ungeplant = keine Lernschritte, offen = geplant aber nicht vollständig abgeschlossen (auch 100% mit ungeplanten Kapiteln), abgeschlossen = komplett geplant und erledigt. Archiv bleibt separater Bereich. Dashboard-Gesamtwerte bleiben unabhängig von Suche/Filter. Reihenfolge bei gefilterter Liste nicht veränderbar, damit versteckte Einträge nicht unbemerkt verschoben werden. Suche zunächst nur Titel, keine Volltextsuche in Lernschritten oder Vorlagen. Keine neue Bibliothek/Schemaänderung.

M7.3: Kopien erhalten neue IDs, Reihenfolge und Titel (Module/Kapitel/Vorlagen mit Kopie-Suffix), alle kopierten Lernschritte offen, Modul-Kopien aktiv. Undo zunächst ein flüchtiger Vorgang in der aktuellen Ansicht, kein globaler Verlauf; Schrittstatus/-löschung und Archivstatus. Löschung ganzer Module/Kapitel/Vorlagen weiterhin Bestätigung ohne Undo. Eingeklappte Schritte zählen weiterhin; Sortierung während Einklappen deaktiviert. Keine Schemaänderung.

M7.3.1: Kopf inklusive Suche scrollt mit, Navigation bleibt fest; FAB nur bei schreibbaren Listen, 88dp unterer Listenabstand, Undo-Hinweis bleibt sichtbar. Keine neuen Abhängigkeiten. Statische Layout-Regressionsprüfungen ersetzen keine echten UI-/Tastaturtests. M7.3.1 im bestehenden PR #98, keine separate Merge-Freigabe vorausgesetzt.

M7.4: private SharedPreferences lernova_drafts, getrennt von Room; pro Editor/Ziel ein Textentwurf. Kein automatischer DB-Commit; Speichern/Verwerfen löscht Entwurf, außerhalb des Dialogs schließen bewahrt ihn. Baseline schützt gegen geänderte Titel; Vorlagen gegen geänderten Namen/Schritttext. Modulfarben/-symbole und Stapelauswahl nicht persistent, keine globale Entwurfsliste. Wiederaufnahme beim erneuten Öffnen des Editors, nicht automatisch beim Appstart. SharedPreferences apply asynchron, keine harte Absturzgarantie. Keine externe Bibliothek/Schemaänderung.

M8: JSON v1, unverschlüsselt, maximal 16 MiB/100000 Zeilen. Validierung von IDs, Elternbeziehungen, Titeln, Farben, Symbolen, Reihenfolge, Version und Standardvorlage vor Ersatz. Datenbankersatz in einer Room-Transaktion; Einstellungen und Entwurfsbereinigung anschließend separat, nicht Teil derselben Transaktion. Entwürfe und Navigation nicht exportiert; nach erfolgreichem Restore löschen/zur Übersicht. Nutzer muss vorherige Sicherung selbst wählen. Kein Cloudzugang oder neue Berechtigungen; Android-Dokumentanbieter bestimmt Speicherort. Keine Schemaänderung.

M8-Härtung: Ersatzimport erfordert vorherige Sicherheitskopie, deren Bytes und dekodierter Inhalt nach Schreibvorgang erneut gelesen und geprüft werden. Der Datenbank-Snapshot wird innerhalb der Ersatztransaktion erneut verglichen. Importdatei darf nicht als identische URI für Sicherheitskopie genutzt werden. Entwürfe bleiben nicht im Export enthalten; Einstellungen und Entwurfsbereinigung weiterhin getrennt von DB-Transaktion. Strikte JSON-Vorprüfung begrenzt Tiefe, Schlüsselanzahl, doppelte Schlüssel und Arraygröße. Keine neue Bibliothek.

M9.4: Nutzer hat Vorziehen nach M9.1 und vor M9.2/M9.3 sowie Chromatic Bloom als finale visuelle Zielrichtung bestätigt. Verbindliche Ziel-Spezifikation in design/m9.4. Dokumentation auf separatem Zweig vom bestätigten M8-Main; PR #101 bleibt unverändert. Kein UI-Umbau und kein Merge allein durch Konzeptfreigabe. Tokens konkretisiert aus Mockup plus Kontrast-/Funktionsanforderungen; bestehende Modulfarb- und Icon-Keys, Datenbankschema, Backup v1, Navigation und Lernlogik bleiben erhalten. Abweichungen: kein dekorativer Fortschrittsring, keine erfundenen Vorlagenkategorien oder Karteikartenfunktion, keine unlesbaren Pastelltexte, keine dauerhaften Blur-/Glow-Effekte. Schriftdateien erst nach Lizenz-/Herkunftsprüfung lokal einbinden.
