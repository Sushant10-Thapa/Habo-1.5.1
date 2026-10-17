# Habo 1.3.0 — OWASP-aligned security review

## Release posture
Habo is local-first, requests no Internet permission, blocks cleartext traffic, disables Android backups, and keeps export files inside the app's cache until the user explicitly shares one.

## OWASP Mobile Top 10 controls
1. **Credential usage:** The app has no accounts, passwords, API tokens, or embedded secrets.
2. **Supply chain:** Dependencies remain pinned through the Gradle version catalog; release builds use shrinking and obfuscation.
3. **Authentication/authorization:** No remote identity or privileged server action exists. Android component exposure is minimized.
4. **Input/output validation:** Backup input is bounded to 10 MiB, 2,000 habits, and 100,000 records. All enum, date, timer, count, relation, length, and range values are validated. CSV formula prefixes are neutralized.
5. **Communication:** No Internet permission is declared and cleartext traffic is disabled.
6. **Privacy:** Habit content stays in Room/DataStore on-device. Notifications use private lock-screen visibility. Automatic cloud backup is disabled.
7. **Binary protections:** Release builds disable Java and native debugging and enable R8/resource shrinking.
8. **Configuration:** FileProvider is non-exported and restricted to `cache/exports/`; the widget receiver remains non-exported.
9. **Storage:** Database and preferences use Android app-private storage. Generated exports are cleared before creating a new export.
10. **Cryptography:** The app does not implement custom cryptography or invent key storage.

## 1.3.0-specific review
- Added a Room 2→3 migration instead of destructive fallback.
- Timer uses monotonic elapsed time (`SystemClock.elapsedRealtime`) and bounds goals to 1–360 minutes.
- Timer progress is periodically persisted, while a successful record is written only after the goal is reached.
- Success/fail/skip values are enum-validated; `completed` must match `SUCCESS` during backup parsing.
- Legacy version-1 backups are parsed with safe defaults for new fields.
- The user-facing Restore Data action was removed; strict parsing remains internal for compatibility.

## Residual risks
- A rooted or compromised device can access app-private data.
- User-initiated CSV/JSON sharing moves data outside the app's trust boundary.
- Final release signing-key protection and dependency vulnerability monitoring remain release-engineering responsibilities.
