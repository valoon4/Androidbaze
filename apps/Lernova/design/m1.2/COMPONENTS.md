# Komponentenregeln
## Layout
16 dp Seitenabstand, 12 dp zwischen Karten, 16 dp Innenabstand, 24 dp zwischen Abschnitten. Keine feste Kartenhöhe bei Textumbruch. Systemleisten/IME-Inset berücksichtigen. Keine horizontalen Scrollflächen für Hauptinhalt; bei großen Displays Maximalbreite 640 dp als Vorschlag. Systemschriftgröße respektieren; bei 200% keine abgeschnittenen Labels.
## Typografie
Screen 28sp/700, Abschnitt 20sp/600, Karte 16sp/600, Body 16sp/400, Sekundär 14sp/400, Caption 12sp/400, Fortschritt 32sp/700. Plus Jakarta Sans bevorzugt, Lizenz und lokale Fontintegration in M2 prüfen. Dark/Light/System in Einstellungen.
## Komponenten
- Topbar: Titel, Zurück auf Detailseiten, Überlauf für Bearbeiten/Archiv/Löschen. Keine Aktionen ausschließlich über Wischen.
- Bottom Navigation: Übersicht, Module, Vorlagen mit Text und Icon; ausgewählt zusätzlich durch Form/Markierung; auf tiefen Editoren/Details ausblenden, damit Inhalt Platz hat.
- Modulkarte: Icon, Titel, Kapitelzahl, erledigte/gesamte Schritte, Prozent oder Noch nicht geplant, Balken. Ganze Karte öffnet Modul; Überlauf getrennte Touchfläche. Modulfarbe nur als Akzent, Text neutral.
- Kapitelkarte: Titel, Anzahl, Status, Balken; direkte Navigation.
- Schritt: 24dp Checkbox, gesamte Zeile mindestens 48dp; ein Tipp toggelt, Text bleibt lesbar; separate Bearbeitung über Überlauf/Sortiermodus, keine Mehrdeutigkeit. Checkbox mit zugänglichem Namen und Status.
- Fortschritt: neutraler Rest, farbige Balken; Spectrum Ring = Anteile erledigter Schritte am gesamten aktiven Pensum. Textwert und Zahlen stets sichtbar. Keine 100%-Anzeige bei leeren Listen; bei gerundeten 99.5–99.99% max. 99%, solange offen.
- Buttons: primäre Aktion je Ansicht, sekundär Text/Outline. 48dp Mindestziel, disabled mit Begründung soweit nötig. FAB nicht über Listen/IME.
- Dialog: destruktive Aktion mit konkretem Objekt und Anzahl betroffener Kinder, Abbrechen voreingestellt. Snackbar Rückgängig für reversible Aktionen; keine alleinige Möglichkeit bei endgültigem Löschen.
- Sortieren: Drag-Griff plus zugängliche Nach-oben/unten-Aktionen; keine Drag-Pflicht.
- Feedback: 120ms Haken, 220ms Balken, 180ms Übergang; Systemanimationseinstellung respektieren. Kein Konfetti/Streak.
## Farben
Tokens JSON ist Arbeitsquelle; Akzentfarben nicht für kleinen Text einsetzen. Dark-Modulkarten: neutrale dunkle Fläche mit farbigem Icon/Balken, helle Beschriftung. Progress/Status nicht ausschließlich farbig. Reale Geräteprüfung bleibt offen.
