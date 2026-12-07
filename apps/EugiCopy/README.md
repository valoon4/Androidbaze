# EugiCopy v5 (0.5.0-debug)

Standalone Android prototype, separate from the root games build. Manually collect visible Discord accessibility texts into a local editable buffer. No account token, network permission, screenshot, OCR, automatic saving of unselected messages, or sending. The repository is public; do not commit chat contents or signing keys.

## Device test
- V1: overlay and selection worked on 07 Dec 2026, but the screenshot showed mostly UI labels and names, not message bodies.
- V2: parent and child text/content descriptions are read independently, including non-important views. Known UI labels hidden by default. No V2 device result confirmed.
- V3: tap the ✓ button to enter explicit inline selection mode. Small checkboxes are aligned along the right edge next to exposed text candidates. Tap to save immediately, untap to remove from this session, scroll normally, and use Fertig to open the buffer. ↻ refreshes visible markers. Selection ends on leaving Discord; already selected text remains stored. COPY retains the previous list mode.
- Test with non-sensitive sample DMs, including short messages, repeated texts and scrolling both directions. Check whether marker placement corresponds to actual message bodies. Verify leaving Discord removes markers, and opening the buffer preserves selections.
- V3 is experimental: longest candidate per vertical band, approximate coordinates, may expose names/UI rather than actual messages; no native Discord checkboxes. Identical texts are treated as the same selection within an inline session, and tap order is preserved (not necessarily chronological). Other chat data is not automatically stored. No device test for V3 yet. If Discord does not expose message text, the inline mode cannot recover it; a separately designed user-consented on-device OCR flow would be a possible next step.
- Buffer stored in app-private preferences, not separately encrypted. Export before uninstalling. Share only intentionally.

- V3 user test (07 Dec 2026): pasted export contains numerous individual Discord messages with sender labels, timestamps, text, reply previews, links and emojis across multiple dates. User reports good basic operation but having to select approximately 160 subsequent entries individually. Attachment contents, exact completeness and deduplication are not confirmed.
- V4: in COPY list mode, check the first desired row, then tap **Ab hier ↓ – bis zum Listenende**, or long-press the starting row. Replaces current selection with all currently displayed, non-hidden rows from that row onward; earlier rows stay unchecked. Can manually deselect afterwards. Does not fetch unloaded messages or auto-scroll Discord. Range follows displayed list order. Inline mode unchanged. V4 device test pending.

## V5 inbox / queue
- Open Inbox from the main screen. Import the stored capture buffer or paste a queue JSON. Import/replace requires confirmation if a queue already exists.
- Each recognized sender header creates a message; continuation lines are preserved. Unattributed fragments and empty messages are review entries; reply previews are context, not independent confirmed messages. UI metadata is omitted from cards but the original export remains in `source_text`. Counts are not guaranteed to match Discord. No automatic deduplication or sender attribution guesses.
- Swipe the message card horizontally or use arrows; Zufall selects an open item. Drafts autosave locally; copy does not mark done, Done is an explicit action. JSON kopieren exports the entire queue (including source and drafts) for ChatGPT; JSON import restores it. Clear all resets the queue with confirmation, not the separate capture buffer.
- Runtime file `message_queue.json` is app-private, written atomically, not a GitHub file. No real DMs or draft replies are committed. The JSON template contains only fictional sample data.
- V5 device test pending. No direct sending, no automatic AI calls, no permanent last-message cursor yet. The swipe gesture is experimental.

## Stable debug signing
The V1 and V2 APK certificates differ. Their ephemeral CI private keys are not available; an in-place migration from them cannot be guaranteed. Starting with V3, CI requires a dedicated persistent debug keystore in the repository Actions secret `EUGICOPY_DEBUG_KEYSTORE_B64`; no ephemeral fallback. The owner generates and backs up the keystore locally, then uploads it as an Actions secret (never as a Git file). See `setup-signing.sh`. This uses Android's standard debug alias/password; the private key must remain secret. Restrict CI to trusted branches and review workflows before running. Keep the same keystore for all future APKs. CI prints the public certificate fingerprint alongside the APK checksum for comparison. Back up any existing buffer before the one-time uninstall/reinstall if Android rejects the old signature.

Build from repo root: `bash gradlew -p apps/EugiCopy assembleDebug`. Local Gradle uses its normal debug keystore unless the dedicated key is placed at `~/.android/debug.keystore` in an isolated build environment. CI artifact: EugiCopy-debug-v005. CI will fail clearly if the signing secret is missing.
