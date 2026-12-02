# Chromatic Bloom – Icon-System

Goal: replace textual/emoji glyphs with consistent, handcrafted local vector icons in Compose or VectorDrawable. No icon-font, remote downloads, heavy icon package, or additional permission. Draw on 24x24 grid; ~2dp rounded stroke/joins, consistent optical weight, padding 2dp, no tiny detail; filled/duotone active variants where useful. Module tiles 48x48dp, radius14dp, glyph24dp. Use semantic role names, not color names as icons. Palette from CHROMATIC_BLOOM.md. 

## Module icons: preserve existing persistent keys
| key | visual motif | semantics |
|---|---|---|
| book | open book, center fold | general learning |
| brain | stylized symmetrical brain | psychology / cognition |
| chart | three rising rounded columns | statistics / analysis |
| leaf | curved leaf with vein | biology / nature |
| science | atom, two ellipses and nucleus | science |
| language | overlapping speech bubbles | language |
| star | rounded five-point star | free category / favorite subject (not favorite functionality) |

No new persisted keys in this milestone; existing imports and stored icon assignments retain meaning. No emoji fallback in normal rendering; use book fallback only for unknown/legacy visual values. Module accent independent from symbol. For preview select, role selected and accessible name; text labels on icon picker. Retain all 12 colors.

## Interface icons
| Role | outline/active geometry | accessible action |
|---|---|---|
| overview | house or dashboard grid / filled variant | Übersicht |
| modules | layered rounded rectangles / filled | Module |
| templates | document with lines / filled | Vorlagen |
| settings | gear | Einstellungen |
| back | arrow left | Zurück |
| forward | chevron right | Öffnen (decorative inside labelled row) |
| search | magnifier | Suchen |
| clear | x in circle | Suche löschen |
| filter | funnel | Filter |
| add | plus | Modul/Kapitel/Lernschritt/Vorlage hinzufügen |
| more | vertical dots | Weitere Aktionen |
| edit | pencil | Bearbeiten |
| duplicate | overlapping sheets | Duplizieren |
| archive/unarchive | archive box / return arrow | Archivieren/Wiederherstellen |
| delete | trash | Löschen |
| move up/down | directional arrows | Nach oben/unten verschieben |
| undo | curved back arrow | Rückgängig |
| expand/collapse | chevron | Ein-/Ausklappen |
| check | checkmark within Material checkbox | Erledigt (state semantics) |
| close | x | Schließen |
| import/export | file down/up | Sicherung importieren/exportieren |
| info/error | circle i / alert | status description, not redundant |
All icons with 48dp minimum target for actions. Only meaningful standalone icon buttons have contentDescription; decorative icons have null. Preserve existing contextual actions, do not remove them because absent in mockup. Action menus for secondary operations; long-press never only access route. Navigation labels always visible, active indicator plus selected state. Use vector tests or preview gallery to inspect all sizes 18/24/32dp, 1x and 2x font scales, themes and all module colors.

## Brand
Keep existing Balanced Bloom A four-petal geometry from design/m1.1/bloom-a.svg. Do not copy the generated mockup's incidental logo differences. App icon adaptive mask and launcher/splash production review in M9.5. No unrelated brand rename.
