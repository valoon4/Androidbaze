# YUNO TOWER

Version 0.0.2 — basic native Android menu UI only.

- Main menu: YUNO TOWER → Spielen.
- World selection: exactly four selectable worlds (Welt 1–4), with back navigation.
- Each world opens an empty placeholder page with a back button. All four are accessible for UI testing; no progression, level counts or world themes decided.
- Default Android widgets; no custom visual design, game mechanics, assets, permissions or network access.
- The initial 0.0.1 was a blank black-screen app.

User decision (30.11.2026): keep the initial UI simple and plan four worlds. The placeholder names, German menu labels and native navigation are implementation defaults, not final design choices.

Goal: develop an original Android tower defense game inspired by the gameplay of TowerMadness, incrementally. Engine and game design are not yet decided.

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with an installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output: `games/YunoTower/build/outputs/apk/debug/YunoTower-debug.apk` (check output directory for actual filename).
Build and device test of 0.0.2 not yet verified.
