# YUNO TOWER

Version 0.0.1 — deliberately empty Android app. Black screen only, no game mechanics, assets, permissions or network access.

Goal: develop an original Android tower defense game inspired by the gameplay of TowerMadness, incrementally. Engine and game design are not yet decided.

Standalone project; does not replace the Androidbaze root build target.
Build from the repository root with an installed Android SDK 35 and JDK 17:

```sh
bash gradlew -p games/YunoTower assembleDebug
```

APK output: `games/YunoTower/build/outputs/apk/debug/YunoTower-debug.apk` (check output directory for actual filename).
Build and device test not yet verified.
