# YUNO TOWER

Version 0.0.3 — basic native Android menu and campaign progression prototype.

- App launcher icon: simple green alien vector.
- Main menu → Spielen → four worlds → ten levels each (40 total).
- All world menus are visible; only World 1 Level 1 is playable at first.
- Placeholder level screen loads the selected world/level. No actual gameplay, maps, towers, enemies or custom visual design yet.
- Sequential unlocks: victory unlocks the next level, including the first level of the next world after level 10. Completed levels remain replayable. Progress is stored locally across restarts.
- Debug-only victory simulation button tests unlocks without gameplay. Exiting a level does not unlock anything.
- Original 0.0.1 was a blank screen; 0.0.2 added main menu and four-world selection.

User decisions (30.11.2026): keep UI simple; four worlds, ten levels each; first level startable and remaining levels unlockable; simple alien app logo; use debug APKs for future device testing.
Implementation defaults: sequential progression across worlds, placeholder German labels, visible locked world menus, local save, temporary debug-only test button. Actual game mechanics and engine remain to be decided.

## Lore and prototype direction (30.11.2026)

Confirmed by the user:
- Humanity has only ten surviving humans left, preserved in ten cryocapsules (Kryokapseln).
- The player has a security system that can construct defensive towers to protect the last humans.
- The enemy concept is cyclops aliens trying to steal the cryocapsules.
- Gameplay and logic come first: use deliberately simple, ugly polygon placeholder shapes for moving entities; polish visuals only after the mechanics work.

Still open: why the aliens want the capsules, map layout, movement/pathfinding, theft and recovery rules, exact win/loss conditions, tower types, economy, and how capsule counts relate to campaign progression. Do not treat any of these as finalized.

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output directory: `games/YunoTower/build/outputs/apk/debug/`.
Build and device test of 0.0.3 not yet verified.
