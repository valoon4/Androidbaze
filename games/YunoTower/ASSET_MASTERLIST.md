# YUNO TOWER – Asset-Masterliste

Stand: 01.12.2026 · Basis: Gameplay v0.0.12; erster Art-Pass v0.0.13 · 118 Arbeitspakete (nicht 118 zu generierende Bilder).

## Arbeitsweise

- Eine priorisierte Liste mit stabilen IDs, A–Z-Kategorien und Status statt mehrerer konkurrierender Listen.
- Pro Schritt genau ein Asset oder eine klar abgegrenzte Aufgabe. Erst entwerfen, dann Nutzerfreigabe, dann integrieren, dann auf dem Handy testen. Keine automatische Massenproduktion.
- Status: Offen → Entwurf → Freigegeben → Integriert → Getestet. Wartet = Voraussetzung fehlt. Nur nach tatsächlicher Erledigung aktualisieren.
- Vorschlag für Sprites: transparentes PNG, quadratische Masterdatei (z. B. 512 × 512), ein gemeinsamer Blickwinkel passend zur 2D-Draufsicht, identischer Anker und konsistente sichtbare Größe. Pixelmaße und Stil werden beim ersten Asset bestätigt. Kein Hintergrund, keine Beschriftung, keine eingebauten Lebensbalken.
- Nur Rendering ändern: Wegpunkte, Reichweiten, Hitboxen, Turmpositionen, Kosten, Progression und Timing bleiben unverändert. Existierende Platzhalter bleiben als Fallback, bis Ersatz getestet ist.
- UI = dynamisches Layout/Zeichnung; FX = Effekt/Animation; Variante = vorhandenes Asset ableiten; Layout = vorhandene Bausteine zusammensetzen; QA = Test; Audio = separat produzieren. Bedingt = noch nicht entschieden. Nicht jedes Paket erfordert Bildgenerierung.
- Die Reihenfolge und Details sind ein Vorschlag, kein bereits genehmigter Stil oder zusätzliche Gameplay-Spezifikation. Spätere unbekannte Welten, Gegner, Türme und Shopitems werden ergänzt, sobald definiert. Keine neuen Mechaniken durch die Liste.

## A–Z-Legende

A Aliens · B Buildpads · C Cryocapsules · D Dekoration · E Effekte/Audio · F Fonts · G Geschosse · H HUD · I Icons · J Juice/Feedback · K Knöpfe · L Levelhintergründe · M Map-Tiles · N Nummern · O Overlays · P Panels · Q Qualitätsprüfung · R Raumschiff/Spawn · S Shop · T Türme · U Upgrades · V Verkauf · W Welten · X Extra-Varianten/Musik · Y YUNO-Branding · Z Zielbereich

## P1 – Spielfiguren und Türme – einzeln austauschen

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-001 | A | Standard-Zyklop | PNG | Grüner Zyklop, ein Auge; Stilanker, klare Silhouette. | Integriert |
| AS-002 | A | Speed-Alien | PNG | Oranger, schlanker Zyklop; gleicher Anker und Blickwinkel. | Integriert |
| AS-003 | A | Boss-Zyklop | Variante | Große Variante des Standardaliens, zuerst Skalierung wiederverwenden; eigene Grafik nur falls nötig. | Integriert |
| AS-004 | C | Kryokapsel | PNG | Eine geschlossene Kapsel mit einem Menschen; zehn Instanzen statt zehn Einzelbilder. | Integriert |
| AS-005 | Z | Kryostation / Basis | PNG | Leerer Stationsrahmen, Kapseln separat; zentrale/rechte Position unverändert. | Integriert |
| AS-006 | T | Kugelturm Stufe 1 | PNG | Einfache Kanone; eindeutig von Slow/Elektro unterscheidbar. | Integriert |
| AS-007 | T | Kugelturm Stufe 2 | PNG | Gleicher Sockel, sichtbar stärkerer Aufbau. | Integriert |
| AS-008 | T | Kugelturm Stufe 3 | PNG | Maximalstufe, gleiche Grundfläche. | Integriert |
| AS-009 | T | Slow-Turm Stufe 1 | PNG | Blaue/cyanfarbene Kühltechnik, kein Schadenssymbol. | Integriert |
| AS-010 | T | Slow-Turm Stufe 2 | PNG | Erkennbar stärkere Kühltechnik. | Integriert |
| AS-011 | T | Slow-Turm Stufe 3 | PNG | Maximale Kühltechnik. | Integriert |
| AS-012 | T | Elektroturm Stufe 1 | PNG | Violetter Tesla-artiger Turm, klare Silhouette. | Integriert |
| AS-013 | T | Elektroturm Stufe 2 | PNG | Stärkere Spulen, gleiche Grundfläche. | Integriert |
| AS-014 | T | Elektroturm Stufe 3 | PNG | Maximale Spulen, kein größerer Kollisionsbereich. | Integriert |
| AS-015 | B | Freier Bauplatz | PNG | Einheitliche Plattform; bestehende Position und Trefferfläche behalten. | Integriert |
| AS-016 | B | Pluszeichen Bauplatz | UI | Gut sichtbares Plus getrennt vom Sockel. | Integriert |
| AS-017 | B | Belegter Bauplatz | Variante | Sockel wiederverwenden, Plus ausblenden; nur bei Bedarf zusätzliche Textur. | Integriert |
| AS-018 | O | Auswahlring | UI | Markiert angetippten Turm oder Bauplatz ohne Geometrie zu ändern; optional. | Offen |
| AS-019 | R | Alien-Eingang | PNG | Portal/Eintrittsschleuse am vorhandenen Spawnpunkt. | Integriert |
| AS-020 | C | Leere Kryokapsel | Variante | Optionaler Verlustzustand; bisher verschwinden Kapseln, keine Logikänderung. | Offen |

## P2 – Kampf, Status und Lesbarkeit

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-021 | G | Kugel-Projektil | PNG | Kleiner heller Punkt/Tracer, sichtbare Flugrichtung ohne geänderte Flugbahn. | Integriert |
| AS-022 | G | Slow-Projektil | PNG | Cyanfarbenes Projektil, klar vom Kugelschuss unterscheidbar. | Integriert |
| AS-023 | G | Elektro-Kettenblitz | FX | Dynamische Linien zwischen realen Kettenzielen, kein statisches Ganzbild. | Integriert |
| AS-024 | E | Kugeltreffer | FX | Kurzer, kleiner Trefferblitz. | Offen |
| AS-025 | E | Slow-Einschlag | FX | Kleiner Eis-/Energiering beim Treffer. | Offen |
| AS-026 | E | Slow-Zustand am Alien | FX | Cyanfarbener Rand/Overlay; Grundsilhouette bleibt erkennbar. | Integriert |
| AS-027 | E | Elektro-Treffer | FX | Kurzer violetter Funken am Ziel. | Offen |
| AS-028 | E | Alien besiegt | FX | Kurzes Ausblenden/Partikel; rein visuell. | Offen |
| AS-029 | E | Kapselverlust | FX | Kurzer Warnimpuls; erst bei realem Verlust. | Offen |
| AS-030 | E | Boss-Treffer | Variante | Normale Trefferanimation skalieren oder verstärken. | Offen |
| AS-031 | E | Alien-Spawn | FX | Kurzer Portalimpuls. | Offen |
| AS-032 | E | Boss-Spawn | FX | Größerer Portalimpuls ohne Änderung der Spawnzeit. | Offen |
| AS-033 | H | Lebensbalken Hintergrund | UI | Dunkler, kontrastreicher Balken. | Integriert |
| AS-034 | H | Lebensbalken Füllung | UI | HP proportional, auch bei 2/3/30 HP korrekt. | Integriert |
| AS-035 | H | Turm-Stufenmarker | UI | Stufen 1–3 als gemeinsames dynamisches Label. | Integriert |
| AS-036 | O | Reichweitenring | UI | Optionaler visueller Radius für lokale Türme; Elektro als ganze Map kennzeichnen. | Offen |
| AS-037 | U | Upgrade-Effekt | FX | Kurzes Aufleuchten bei erfolgreichem Upgrade. | Offen |
| AS-038 | V | Verkaufseffekt | FX | Kleiner Rückbauimpuls bei erfolgreichem Verkauf. | Offen |
| AS-039 | J | Geldgewinn-Feedback | UI/FX | Optionales +10 beim tatsächlichen Kill. | Offen |
| AS-040 | J | Schadenszahlen | UI/FX | Optional, standardmäßig sparsam, keine visuelle Überladung. | Offen |

## P3 – Map-Baukasten und Umgebung

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-041 | M | Bodenplatte nahtlos | PNG | Wiederholbare Grundtextur, ruhig und kontrastarm. | Entwurf |
| AS-042 | M | Gerades Wegsegment | PNG | Nahtlose Wegtextur, bestehende Wegbreite unverändert. | Entwurf |
| AS-043 | M | Kurvenoptik | Variante | Wegtextur an bestehende Kurven anpassen, keine neue Wegführung. | Integriert |
| AS-044 | M | Wegrand / Begrenzung | PNG | Modulare Kante ohne Kollisionswirkung. | Entwurf |
| AS-045 | M | Map-Außenrahmen | PNG | Visuelle Spielfeldgrenze, keine Verkleinerung der Nutzfläche. | Offen |
| AS-046 | L | Randloop D – Hintergrund | Layout | Komposition aus vorhandenen Texturen für Level 1. | Integriert |
| AS-047 | L | Spirale B – Hintergrund | Layout | Level 2/3 teilen den gleichen visuellen Baukasten. | Integriert |
| AS-048 | L | Doppelkurve C – Hintergrund | Layout | Level 4–7 teilen dieselbe Map. | Integriert |
| AS-049 | Z | Zielzonen-Markierung | UI | Erkennbarer Eingang in die Kryostation. | Offen |
| AS-050 | Z | Stationsalarm | FX | Optionaler Warnrahmen bei Kapselverlust. | Offen |
| AS-051 | D | Sci-Fi-Kiste | PNG | Kleine nicht interaktive Deko, nur abseits der Wege. | Offen |
| AS-052 | D | Rohr / Kabel | PNG | Modulares Deko-Element. | Offen |
| AS-053 | D | Lampe | PNG | Kleine Leuchte ohne zusätzliche Blendwirkung. | Offen |
| AS-054 | D | Terminal | PNG | Deko, nicht mit antippbaren Elementen verwechselbar. | Offen |
| AS-055 | D | Warnschild / Bodenmarkierung | PNG | Nicht interaktive Kennzeichnung. | Offen |
| AS-056 | R | Portal-Leuchtzustand | FX | Optionale aktive/inaktive Darstellung aus demselben Portal. | Offen |

## P4 – HUD, Buttons und Menüs im Level

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-057 | F | UI-Schrift | Font | Lesbare, lizenzierte Schrift oder Android-Systemfont; keine generierten Textbilder. | Integriert |
| AS-058 | N | Zahlenstil | UI | Geld, Level, Wellen, HP: gut lesbare einheitliche Typografie. | Integriert |
| AS-059 | H | HUD-Hintergrund | UI | Schlanker Streifen, Spielfeld bleibt unverändert. | Integriert |
| AS-060 | I | Geld-Icon | PNG | Kleine Münze/Dollar; nicht mit Shop-Währung gleichsetzen. | Offen |
| AS-061 | I | Kapsel-Icon | Variante | Miniatur aus AS-004. | Offen |
| AS-062 | I | Wellen-Icon | PNG | Einfaches Wellensymbol. | Offen |
| AS-063 | I | Alien-Zähler-Icon | Variante | Miniatur aus AS-001. | Offen |
| AS-064 | I | Kugelturm-Icon | Variante | Aus AS-006 ableiten. | Offen |
| AS-065 | I | Slow-Turm-Icon | Variante | Aus AS-009 ableiten. | Offen |
| AS-066 | I | Elektroturm-Icon | Variante | Aus AS-012 ableiten. | Offen |
| AS-067 | I | Upgrade-Icon | PNG | Klarer Aufwärtspfeil. | Offen |
| AS-068 | I | Verkaufen-Icon | PNG | Klar erkennbares Rückgabesymbol. | Offen |
| AS-069 | I | Schloss-Icon | PNG | Für gesperrte Welten und Levels. | Offen |
| AS-070 | K | Button-Grundstil | UI | Normal, gedrückt, deaktiviert aus einer Komponentenfamilie. | Integriert |
| AS-071 | H | Speed-Button | UI | 1x/2x/4x als dynamischer Text, bestehender Zyklus. | Integriert |
| AS-072 | H | Welle-starten-Button | UI | Normal und nächste Welle mit gleichem Stil. | Integriert |
| AS-073 | H | Retry-Button | UI | Erneut versuchen. | Integriert |
| AS-074 | H | Weiter-Button | UI | Zur Levelauswahl nach Sieg. | Integriert |
| AS-075 | H | Zurück-Button | UI | Bestehende Navigation. | Integriert |
| AS-076 | P | Turmauswahl-Panel | UI | Zeigt nur bereits freigeschaltete Türme, Preise live. | Offen |
| AS-077 | P | Turminfo-Panel | UI | Aktuelle Stufe, Werte, Upgrade- und Verkaufspreis dynamisch. | Offen |
| AS-078 | U | Upgrade-Button | UI | Preis und Maximalstufe dynamisch. | Offen |
| AS-079 | V | Verkaufs-Button | UI | Rückerstattung dynamisch. | Entwurf |
| AS-080 | O | Sieg-Overlay | UI | Nur bei echtem Sieg; vorhandene Aktionen behalten. | Integriert |
| AS-081 | O | Game-over-Overlay | UI | Nur bei tatsächlicher Niederlage. | Integriert |
| AS-082 | H | Bosswellen-Anzeige | UI | Klare Kennzeichnung der Bosswelle. | Integriert |
| AS-083 | H | Tutorial-Hinweis | UI | Bestehende Hinweise lesbar gestalten. | Integriert |
| AS-084 | J | Button-Feedback | FX | Kurzer Druckeffekt; kein zusätzlicher Klick. | Offen |

## P5 – Branding, Weltauswahl und Shop

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-085 | Y | YUNO TOWER Logo | PNG | Eigenständiger Schriftzug, später nach Stilfestlegung. | Offen |
| AS-086 | Y | App-Icon final | PNG | Nutzerfreigegebenes Crayon-Original als Launcher-WebP eingebunden; hochauflösende Adaptive-Variante offen. | Integriert |
| AS-087 | Y | Titelbild / Hauptmenü-Hintergrund | PNG | Querformat, ruhige Fläche für Menü. | Offen |
| AS-088 | W | Welt 1 – Panel | PNG | Erste Welt, Thema noch final festzulegen. | Offen |
| AS-089 | W | Welt 2 – Panel | Bedingt | Erst wenn Weltthema bekannt ist. | Wartet |
| AS-090 | W | Welt 3 – Panel | Bedingt | Erst wenn Weltthema bekannt ist. | Wartet |
| AS-091 | W | Welt 4 – Panel | Bedingt | Erst wenn Weltthema bekannt ist. | Wartet |
| AS-092 | W | Welt gesperrt | UI | Gemeinsame Sperr-Overlay-Komponente. | Offen |
| AS-093 | W | Welt abgeschlossen | UI | Optionaler Abschlussmarker nach vorhandener Progression. | Offen |
| AS-094 | K | Levelbutton | UI | Gemeinsame Vorlage für 40 Levelnummern. | Integriert |
| AS-095 | O | Level abgeschlossen | UI | Marker aus bestehendem Fortschritt; keine neuen Sterne-Regeln. | Offen |
| AS-096 | O | Level gesperrt | UI | Sperrstatus aus vorhandener Progression. | Offen |
| AS-097 | S | Shop-Icon | PNG | Eindeutiger Shop-Zugang in Weltauswahl. | Offen |
| AS-098 | S | Shop-Hintergrund | PNG | Eigenständige ruhige Menüfläche. | Offen |
| AS-099 | S | Shop-Slot / Itemkarte | UI | Ein gemeinsames Layout für drei Items. | Offen |
| AS-100 | S | Shop-Item 1 | Bedingt | Icon erst nach Definition des Items. | Wartet |
| AS-101 | S | Shop-Item 2 | Bedingt | Icon erst nach Definition des Items. | Wartet |
| AS-102 | S | Shop-Item 3 | Bedingt | Icon erst nach Definition des Items. | Wartet |
| AS-103 | S | Shop-Währungsicon | Bedingt | Erst nach Entscheidung zur Shop-Währung. | Wartet |
| AS-104 | S | Preis-/Kaufstatus | Bedingt | Erst nach Kauf-/Besitzregeln; kein neues System implizieren. | Wartet |

## P6 – Polish, Qualität, Audio und spätere Erweiterungen

| ID | A–Z | Asset / Aufgabe | Typ | Abnahmekriterium | Status |
|---|---|---|---|---|---|
| AS-105 | Q | Mobile-Lesbarkeitstest | QA | Assets bei realer Handygröße und in allen drei Maplayouts prüfen. | Offen |
| AS-106 | Q | Asset-Technikprüfung | QA | Transparenz, Zuschnitt, gemeinsamer Anker, Speicherbedarf und 1x/2x/4x prüfen. | Offen |
| AS-107 | J | Sieg-/Verlust-Feedback | FX | Optionale kurze Animation, ohne Eingabe zu blockieren. | Offen |
| AS-108 | X | Weitere Alienvarianten / Skins | Bedingt | Erst bei neuen Gegnertypen oder ausdrücklich gewünschten Skins. | Wartet |
| AS-109 | X | Weitere Map-/Welttexturen | Bedingt | Erst nach Festlegung der späteren Welten. | Wartet |
| AS-110 | P | Tooltip-/Info-Panel | Bedingt | Nur wenn zusätzliche Erklärungen nötig werden. | Wartet |
| AS-111 | E | SFX: Kugelschuss / Treffer | Audio | Getrennte kurze Soundeffekte; Lautstärke später regelbar. | Offen |
| AS-112 | E | SFX: Slow-Schuss / Treffer | Audio | Unterscheidbarer dezenter Klang. | Offen |
| AS-113 | E | SFX: Elektroblitz | Audio | Kurzer elektrischer Impuls, keine Dauerschleife. | Offen |
| AS-114 | E | SFX: Bauen / Upgrade / Verkauf | Audio | Drei kurze Bestätigungssounds. | Offen |
| AS-115 | E | SFX: Alienverlust / Kapselverlust | Audio | Zwei klar unterscheidbare Signale. | Offen |
| AS-116 | E | SFX: UI-Klick / Wellenstart | Audio | Zwei sparsame Signale. | Offen |
| AS-117 | E | SFX: Sieg / Niederlage | Audio | Zwei kurze Jingles. | Offen |
| AS-118 | X | Musik: Hauptmenü / Gameplay | Audio | Zwei optionale Loops; Weltvarianten später. | Offen |

## Umsetzungshinweis 0.0.13

Die erste Crayon-Version verwendet zur Laufzeit erzeugte, transparente Bitmap-Sprites statt einzelner PNG-Dateien; die Spalte Typ beschreibt den ursprünglich geplanten Export. Boden und Weg sind eine gecachte Map-Grafik, noch kein modularer Tile-Baukasten. Das App-Icon nutzt ab 0.0.14 das vom Nutzer freigegebene generierte Crayon-Bild (96 × 96 WebP), noch kein finales Adaptive Icon. Der native Turmdialog wurde nicht neu gestaltet. Kein Paket ist auf dem Gerät getestet.

## Nächster Schritt

Nutzerentscheidung: Stil C (Kinderzeichnung/Crayon); erster breiter Art-Pass statt Einzelfreigaben. Procedural bitmap sprites and paper UI integrated in 0.0.13; test APK on device before marking anything Getestet. Audio, optional effects and unspecified shop items remain open.

## Kryokapsel-Redesign – Nutzerfreigabe 01.12.2026

- AS-004: Variante 3 (unten links, eisblaue Kapsel mit seitlichen Kühlleitungen) als Standard für neun Menschen freigegeben.
- AS-119: Variante 4 (unten rechts, rosa Herz-Kapsel) als besonderer zehnter Mensch freigegeben. Diese Kapsel bleibt bis zum letzten Kapselverlust bestehen. Keine zusätzlichen HP oder Fähigkeiten beschlossen.
- Beide neuen Grafiken sind freigegebene Konzepte, noch nicht als einzelne Sprites exportiert oder integriert. Die bisherige prozedurale Kapsel bleibt bis dahin im Build.
- Nächstes Design: AS-005 Kryostation als leerer Rahmen für separat gerenderte Kapseln; vier Konzepte zur Auswahl.

## Kryostation und nächster Asset-Pass

AS-005: Vier Crayon-Stationsrahmen entworfen; Nutzer akzeptiert die Richtung, ohne eine konkrete Variante zu wählen. Finale Auswahl/Integration noch offen. Nächster Entwurf: Kugelturm AS-006–008, drei zusammengehörige Upgrade-Stufen mit identischem Sockel und gleicher Grundfläche. Keine Gameplayänderungen.

## 0.0.21 – Kryokapseln integriert

AS-004 und AS-119: freigegebene Originalkonzepte 3 und 4 als transparente 48px-WebP-Sprites in `src/main/res/drawable-nodpi/` eingebunden. Neun blaue Standardkapseln, rosa Spezialkapsel im festen zehnten Slot bis zum letzten Verlust. Geräteprüfung offen. AS-005 Stationsauswahl und AS-006–008 Kugelturmvarianten noch nicht final gewählt; Nutzer möchte zuerst vier Grunddesigns zur Auswahl, dann drei Upgrade-Stufen aus dem gewählten Design. Keine automatische Auswahl.

## Geräteprüfung 0.0.21 – 03.12.2026

AS-004 / AS-119: Screenshot von W1 L1 nach Sieg bestätigt die Darstellung von neun blauen Kapseln und einer rosa Spezialkapsel. Sichtprüfung auf diesem Layout bestanden; Verlustreihenfolge und andere Layouts noch nicht getestet. Keine ausdrückliche finale Designfreigabe nach Handytest. Vorschlag: Kapseln optisch vergrößern und grauen Stationsrahmen ersetzen; noch nicht entschieden.

## Neues visuelles Feedback – 03.12.2026

Nutzer akzeptiert die Turmoptik aus dem zuletzt generierten vollständigen Level-1-Mockup als erste Version (noch keine separaten Sprites exportiert). Bisherige UI abgelehnt; Menschenkapseln deutlich zu klein. Vorschlag des Nutzers: Level 1 auf eine direkte Straße von A nach B vereinfachen. Nächster Entwurf zeigt das gesamte Spielfeld inklusive neuer UI, deutlich größerer 9+1-Kapseln und der akzeptierten Turmoptik. Keine Änderung an der APK in diesem Schritt.

## Auswahl Tutorial-Mockup A–D – 03.12.2026

- A: gerader Straßenverlauf von Portal zu Menschen, aber keine Türme auf der Straße.
- C: sichtbare Mensch-/Kapselgröße gefällt endlich.
- B: UI/HUD-Optik bevorzugt.
- Straße breiter gestalten; Kryostationscontainer weiterhin nicht akzeptiert.
- Genau 9 blaue + 1 rosa Kapsel; die 12 dargestellten Kapseln der KI-Mockups sind ein Fehler, keine neue Regel.
- Größere scrollbare Spielfläche als Nutzeridee diskutieren; noch keine Kamera- oder Zoomimplementierung beschlossen. Keine APK-Änderung.

## 0.0.22 – freigegebener Level-1-Entwurf

Nutzerfreigabe 03.12.2026: letzter Mockup mit genau einer geraden Straße A→B, acht Bauplätzen neben dem Weg, großer Station mit 9+1-Kapseln, blauem Icon-HUD. AS-005/015/019: leerer Stationsrahmen, Portal und Bauplatzgrafik aus dem freigegebenen Mockup als `tutorial_atlas.webp` integriert (nur neues Tutorial); Kapseln separat und dynamisch, deutlich vergrößert. AS-059/071–075: neue kompakte blaue HUD-/Kontrolloptik, Zahlen und Icons statt langer Labels. Straße, Hintergrund und Deko sind programmatisch nachgebildet. Turmsprites bleiben vorläufig prozedural; keine neuen Upgrade-Grafiken oder Kamera implementiert. Geräteprüfung offen; APK-Build und Tests separat nachweisen.
