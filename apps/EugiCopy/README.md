# EugiCopy v2 (0.2.0-debug)

Standalone Android prototype, separate from the root games build. Manually collect multiple visible Discord text nodes into a local editable buffer. No account token, network permission, screenshot, automatic collection, or sending. The repository is public; do not commit chat contents.

## Test on Android 7+
1. Install EugiCopy-debug-v002.apk. Open EugiCopy and enable its accessibility service in system settings after reading the permission explanation.
2. Open a Discord DM with non-sensitive sample messages. Tap COPY at the right edge.
3. Verify that the list contains the actual visible messages. Select multiple rows, append, scroll and repeat. For older messages use prepend.
4. Open buffer from the selection panel or app, review/edit, save and copy/share explicitly. Reopen to check persistence. Clear and disable the accessibility service when finished.
5. Check whether COPY disappears outside Discord and whether the preview contains sender labels, timestamps, navigation text or duplicates.

Only exposed visible accessibility nodes can be read. V2 is not a Discord message parser: rows may include UI labels or combine messages, author attribution is not guaranteed, no automatic dedup across pages (intentional to preserve repeated messages), no inline selection directly inside Discord, no AI integration. If messages are inaccessible, report the symptom; no security bypass. Android may restrict accessibility for sideloaded apps. V1 device test (07 Dec 2026): overlay and selection appear, but visible Discord message bodies were absent from the shown rows. V2 collects visible parent and child text/content descriptions independently and includes non-important accessibility views; known UI labels are hidden by default, reversible. V2 device test pending. Saved rows persist while scrolling; scroll manually after saving each selection. Debug signing keys may differ across CI runs; export any existing buffer before uninstalling if Android rejects the update. Data is stored in app-private preferences; not encrypted separately. Sharing/clipboard exposes selected data to the chosen destination; review before sharing.

Build from repo root: `bash gradlew -p apps/EugiCopy assembleDebug`. Debug APK output: `apps/EugiCopy/app/build/outputs/apk/debug/app-debug.apk`. Dedicated CI artifact EugiCopy-debug-v002.
