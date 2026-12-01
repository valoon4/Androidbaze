# Statische Kontrastprüfung
Berechnet aus sRGB-Tokenwerten nach WCAG-Formel, Ziel 4,5:1 für normalen Text. Keine Geräteprüfung.
| Modus | Paar | Verhältnis | Ergebnis |
|---|---|---:|---|
| light | text/background | 14.09:1 | OK |
| light | text/surface | 15.09:1 | OK |
| light | secondary/background | 5.34:1 | OK |
| light | secondary/surface | 5.72:1 | OK |
| light | onAction/action | 7.82:1 | OK |
| light | onError/error | 7.26:1 | OK |
| dark | text/background | 16.50:1 | OK |
| dark | text/surface | 14.19:1 | OK |
| dark | secondary/background | 9.18:1 | OK |
| dark | secondary/surface | 7.90:1 | OK |
| dark | onAction/action | 8.07:1 | OK |
| dark | onError/error | 9.25:1 | OK |

Markenakzente werden nicht als kleiner Text verwendet. Visuelle Kontrolle der Komponenten, Icons, Balken und Touchflächen auf Geräten bleibt erforderlich.
