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

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output directory: `games/YunoTower/build/outputs/apk/debug/`.
Build and device test of 0.0.3 not yet verified.
