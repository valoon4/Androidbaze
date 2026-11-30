# YUNO TOWER

Version 0.0.5 — Level 1 perimeter-map prototype.

- App launcher icon: simple green alien vector.
- Main menu → Spielen → four worlds → ten levels each (40 total).
- All world menus are visible; only World 1 Level 1 is playable at first.
- World 1 Level 1 starts a simple real-time simulation: ten green cyclops polygons follow a perimeter route toward ten blue capsule rectangles in the center. Each arrival removes one capsule; after the tenth, GAME OVER and Retry. No towers or combat yet. Other levels remain placeholders.
- Sequential unlocks: victory unlocks the next level, including the first level of the next world after level 10. Completed levels remain replayable. Progress is stored locally across restarts.
- The temporary debug victory button from 0.0.3 is removed so defeat cannot unlock a level. The victory unlock method remains reserved for future combat. Exiting a level does not unlock anything.
- Original 0.0.1 was a blank screen; 0.0.2 added main menu and four-world selection.

User decisions (30.11.2026): keep UI simple; four worlds, ten levels each; first level startable and remaining levels unlockable; simple alien app logo; use debug APKs for future device testing.
Implementation defaults: sequential progression across worlds, placeholder German labels, visible locked world menus, local save. Actual game mechanics and engine remain to be decided.

## Lore and prototype direction (30.11.2026)

Confirmed by the user:
- Humanity has only ten surviving humans left, preserved in ten cryocapsules (Kryokapseln).
- The player has a security system that can construct defensive towers to protect the last humans.
- The enemy concept is cyclops aliens trying to steal the cryocapsules.
- Gameplay and logic come first: use deliberately simple, ugly polygon placeholder shapes for moving entities; polish visuals only after the mechanics work.

Level 1 user decision: exactly ten human capsules and exactly ten aliens walk through until game over. Prototype defaults (not final design): one spawn per second, sixteen seconds travel, constant speed along the perimeter route, immediate capsule loss on arrival, automatic start, retry resets all ten, leaving/re-entering or activity recreation restarts the simulation. No carry-back mechanic yet. Still open: further map geometry/pathfinding, theft/recovery details, victory rules, towers, economy, alien motive and campaign capsule persistence.

## Confirmed map assignments (30.11.2026)

The user selected the following designs from the four-map concept board (The Creeps!-inspired layouts):
- World 1, Level 1 = D (Randloop): rectangular perimeter route, entrance upper left, central cryocapsule station. Purpose: tutorial explaining the controls. Implemented as an open clockwise route with a final inward leg from the left to reach the station; a closed loop would never reach the goal. The tutorial controls themselves are not yet defined or implemented.
- World 1, Level 2 = B (Spiralweg): clockwise inward spiral, entrance upper left, central station, buildable areas between path segments. Layout decision recorded; not yet implemented.
- World 1, Level 3 = C (Doppelkurve): upper-left entrance, winding double bend across the board, station on the right, buildable space inside and around curves. Layout decision recorded; not yet implemented.
- A (S-Kurve) is not assigned to a level.

Visuals must remain deliberately simple and low-fidelity (flat colors, polygons and rectangles) until the mechanics work; generate polished game assets later. No tower positions, types, prices or wave counts shown in the concept board were approved by the user. Landscape orientation and the exact coordinates/travel time of the first prototype are implementation defaults.

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output directory: `games/YunoTower/build/outputs/apk/debug/`.
Dedicated debug APK workflow: `.github/workflows/yuno-tower-debug.yml`. Build and device test of 0.0.5 not yet verified.
