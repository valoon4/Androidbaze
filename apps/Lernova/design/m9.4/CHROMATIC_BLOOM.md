# Chromatic Bloom – Designsystem
Status: visuelle Richtung genehmigt; konkrete technische Ableitung zur Abnahme, noch kein Android-UI umgesetzt.
Ziel: lebendig und hochwertig, ruhig lesbar, konsequent offline. Keine Gamification, neuen Features oder Datenmodelländerungen im Redesign.

## 1. Semantische Farb-Tokens
sRGB, opak sofern nicht anders angegeben. Akzentfarbe ist keine Textfarbe. Rollen explizit setzen statt Material-Defaults unkontrolliert zu übernehmen. System/Hell/Dunkel bleibt persistente Einstellung.

| Rolle | Hell | Dunkel |
|---|---|---|
| background | #F8F7FF | #171724 |
| surface / card | #FFFFFF | #232336 |
| surfaceSubtle | #F1EFF9 | #1D1D30 |
| surfaceRaised | #FFFFFF | #2C2B40 |
| onSurface / onBackground | #25243A | #F6F4FF |
| onSurfaceVariant | #656575 | #BEBBD0 |
| primary / action | #5140AD | #C9B9FF |
| onPrimary | #FFFFFF | #241940 |
| primaryContainer / selectedNav | #EEE8FF | #3C315B |
| onPrimaryContainer | #5140AD | #E9DEFF |
| outline (interactive) | #777786 | #A7A2B9 |
| outlineSubtle (decorative only) | #E4E2EB | #414252 |
| progressTrack | #E4E2EB | #414252 |
| error | #A32638 | #FFB4B9 |
| onError | #FFFFFF | #4B0916 |
| successText | #17685D | #86D9C6 |
| warningText | #754715 | #FFD09A |

Mockup-inspirierte Branding-Akzente Lavender #A78BFA, Mint #66E3C1, Flieder #F3D8FF, Pfirsich #FFD6A5, Gelb #FFE9A3 sind nur Illustration/Flächen; keine Standard-CTA-Farben. Bestehendes Balanced-Bloom-Logo bleibt geometrisch und farblich unverändert. Keine automatische Material-Dynamic-Color-Umschaltung, damit Marke und modulbezogene Bedeutung konsistent bleiben.

## 2. Modulpalette und stabile Schlüssel
Die gespeicherten 12 Keys bleiben exakt erhalten. Helle Fläche und dunkle Ink-Farbe sind für Icons; helle Ink auf dunkler Fläche. Dunkle Flächen können einheitlich #2C2B40 nutzen, nach Paarprüfung. Balkenfarbe darf heller sein als Text; Completion weiterhin zusätzlich durch Text/Status markiert.

| key | Akzent (Balken/Marke) | Hell: Iconfläche | Hell: Ink | Dunkel: Ink |
|---|---|---|---|---|
| lavender | #8873DC | #EAE5FC | #5940A4 | #C9B9FF |
| mint | #299F90 | #DDF4EE | #17685D | #86D9C6 |
| apricot | #D28C41 | #FFF0DA | #754715 | #FFD09A |
| sky | #5389CF | #E2EDFF | #2B5797 | #A5C8FF |
| rose | #C96C97 | #FCE4EF | #903A67 | #F5B0D5 |
| coral | #D97569 | #FFE6E2 | #9A4037 | #FFB4AA |
| sage | #73965D | #E9F1DF | #3C642D | #C1E5A4 |
| ocean | #398CA9 | #DFEFF6 | #246078 | #93D6EF |
| lilac | #A16AB8 | #F1E3F8 | #75428E | #E3B8F4 |
| honey | #B99A38 | #FFF4CE | #735817 | #F7DB83 |
| indigo | #626FB7 | #E4E7FA | #414B96 | #B7C3FF |
| slate | #718096 | #E6EBF2 | #46566D | #C2D0E3 |

Palette lookup is centralized, unknown key => lavender/book fallback for rendering only (do not rewrite stored data). Keep current validator and import format unchanged. Progress ring: each active planned module occupies its full share of ALL active planned steps, shown as a muted module hue; completed steps fill that arc from its start in a strong, contrasting hue. Neutral track only when no steps are planned (and as rendering base). No invented colored segments, no percentages for unplanned (0 steps). Retain 99% cap for unfinished work; accessible numeric summary. Design-only contrast-adjusted progress strokes where necessary, actual module data unchanged.

## 3. Typography and sizes
Plus Jakarta Sans Regular 400 / Medium 500 / SemiBold 600 / Bold 700, locally bundled only after verifying upstream OFL/license, provenance, SHA256 and file size. Prefer static fonts or compatible variable font; no downloadable fonts or network access. System sans fallback while assets unavailable, visibly documented. No external runtime dependency. Typography in sp, respects system font scale. 
| Role | sp / line height | weight |
|---|---|---|
| display progress | 40 / 48 | 700 |
| screen title | 28 / 36 | 700 |
| section | 20 / 28 | 600 |
| card title | 16 / 24 | 600 |
| body | 16 / 24 | 400 |
| secondary | 14 / 20 | 400 |
| button | 14 / 20 | 600 |
| nav label | 12 / 16 | 500 |
| metadata | 12 / 18 | 400 |
Use tabular numerals if font supports it, otherwise stable-width progress display. Multi-line titles, no truncation of essential data; fontScale 1.0, 1.3, 2.0. No forced font scaling.

## 4. Geometry / motion
Spacing scale 4,8,12,16,20,24,32 dp. Screen inset 16 dp (24 on wide screens), card internal 16, vertical gap 12. Cards radius 20dp, inputs 14dp, buttons 14dp, pill nav indicator 18dp, icon tiles 48dp radius 14dp; glyph 24dp. Touch targets >=48x48dp including icon buttons. FAB 56dp, bottom/end margin 16dp; retain 88dp list reserve and inset handling. 0–2dp tonal elevation; subtle 1dp border only if needed, no continuous blur/glow or expensive full-screen shaders. Ring max210dp adaptive to available width, track approx 14dp. Use real layout constraints.
Motion: check/tint 120ms, progress 180–220ms, transitions <=220ms, no animation loops, no artificial delays, honor system animator/reduced-motion behavior; verify on device. No animation required for completion semantics. 

## 5. Component contract
Proposed paths under app/src/main/java/com/lernova/app/ui/design/; names are implementation contracts, not existing classes.
| Component | Purpose / invariant |
|---|---|
| BloomTheme, BloomTokens, ModuleAccent | Central colors, shapes, typography and mapping; preserve Appearance selection |
| BloomIcon, ModuleIconTile | Local vector paths, independent color/icon, description only for meaningful icon-only action |
| BloomTopBar, BloomBottomBar | Consistent labels, actual selected state, back, settings; retain saved route and tab restoration |
| BloomCard, ModuleCard, ChapterCard, TemplateCard | Shared layout, title, status, numbers, progress, separate accessible actions; no nested ambiguous click targets |
| BloomProgressRing, BloomProgressBar, ProgressSummary | Reuse domain calculations; two-tone module arcs, neutral empty ring, TalkBack summary |
| BloomSearch, FilterControl, BloomFab | Existing query/filter semantics, clear button, disabled reorder in filtered list, FAB on writable views only |
| BloomStepRow | Native checkbox semantics, whole-row toggle without intercepting secondary edit actions, checked state not color only |
| BloomEditor, BloomDialog, BloomNotice | Preserve draft keys/baseline, save/discard, confirmations, undo, keyboard-safe scrolling, backup and import gating |
| BloomEmptyState, BloomErrorState | Clear text and meaningful next action; no new dependencies |
Prefer Compose Material3 controls with explicit theme/tokens, custom vector geometry and restrained decoration; no raster screenshot as UI, no clickable text glyphs as icons.

## 6. Accessibility gates
Normal text >=4.5:1, large text >=3:1, meaningful non-text controls/selection outlines >=3:1 against adjacent background (WCAG AA design target). Decorative border #777786 on white ratio 4.40:1 not approved as body text; #656575 secondary text instead. Calculated selected pairs: primary/white 7.82:1; background/onBackground 14.18:1; background/secondary 5.38:1; selectedNav/onSelected 6.56:1; dark background/text 16.30:1; dark background/secondary 9.46:1; dark primary/onPrimary 9.21:1. These are computed token checks, not a full app accessibility audit. All module ink pairs, progress fills/tracks, disabled states and actual composited backgrounds must be tested before acceptance. Use outline or textual value where pastel progress lacks contrast. TalkBack roles, meaningful labels, reading order, no duplicate decorative descriptions, focus retention after actions. Test landscape and small display, long German names, keyboard, 200% font, dark/light/system. Preserve 48dp hit targets.

## M9.4.1 implementation clarification
Progress foregrounds use the corresponding light/dark Ink tokens instead of the original brand accents; brand accents remain stored palette metadata. Intended >=3:1 vs surface and track, automated tests pending. Spectrum Ring originally used neutral uncompleted track; superseded by the user-approved two-tone module allocation in M9.4.2. Existing layouts and 88dp reserve unchanged; default shape and text sizes centralised. Vector assets local and no extra icon package. Complete active nav icon styling, card/layout polish and remaining labelled action decoration follow subsequent M9.4 stages. See FONT_PROVENANCE.md.

## M9.4.2 – Spectrum Ring refinement (user approved)
Every planned active module has an exact proportional full arc and a completed overlay, both beginning at the same angle. The underlying arc remains visible at zero completion. No gap, rounded cap, artificial minimum or weight by time. Workload here means count of equally weighted planned steps, not estimated duration. Dark mode uses a subdued darker tint with a bright completed foreground. Module cards use the matching muted track. Legend explains segment size and completion; numeric counts remain accessible. Adjacent modules of the same selected color may not be visually separable, but cards and individual underlying geometry retain their identity. Pastel open colors intentionally have lower contrast to surface; completed/open contrast >=3:1 tested, full accessibility/device review still required.

| key | open light | open dark |
|---|---|---|
| lavender | #D9D1F1 | #5B567A |
| mint | #C5E3DD | #456167 |
| apricot | #EEDCC2 | #6E5E58 |
| rose | #EFD0DF | #6A536C |
| sky | #CCDBF3 | #4F5B7A |
| coral | #F3D2CD | #6E545D |
| sage | #D4E0CA | #59655B |
| ocean | #C9DEE7 | #496075 |
| lilac | #E2D0EB | #645677 |
| honey | #EEE1B8 | #6B6250 |
| indigo | #D0D4EE | #55597A |
| slate | #D3D9E2 | #595E71 |
