# YUNO TOWER

Version 0.0.4 — first Level 1 movement and defeat prototype.

- App launcher icon: simple green alien vector.
- Main menu → Spielen → four worlds → ten levels each (40 total).
- All world menus are visible; only World 1 Level 1 is playable at first.
- World 1 Level 1 starts a simple real-time simulation: ten green cyclops polygons move left to right toward ten blue capsule rectangles. Each arrival removes one capsule; after the tenth, GAME OVER and Retry. No towers or combat yet. Other levels remain placeholders.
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

Level 1 user decision: exactly ten human capsules and exactly ten aliens walk through until game over. Prototype defaults (not final design): one spawn per second, four seconds travel, straight route, immediate capsule loss on arrival, automatic start, retry resets all ten, leaving/re-entering or activity recreation restarts the simulation. No carry-back mechanic yet. Still open: real map/pathfinding, theft/recovery details, victory rules, towers, economy, alien motive and campaign capsule persistence.

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output directory: `games/YunoTower/build/outputs/apk/debug/`.
Dedicated debug APK workflow: `.github/workflows/yuno-tower-debug.yml`. Build and device test of 0.0.4 not yet verified.
