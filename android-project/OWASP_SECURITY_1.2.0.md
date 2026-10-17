# Habo 1.2.0 — OWASP-aligned security hardening

This release applies relevant OWASP Top 10 and OWASP Mobile principles to this local-first Android app. It reduces common risks; it is not a formal security certification.

## Controls applied

1. **Broken access control** — the FileProvider and widget receiver are not exported; only the launcher activity is exported. Widget mutations use an explicit immutable PendingIntent and reject missing, archived, or unscheduled habits.
2. **Cryptographic failures / sensitive data exposure** — Android cloud backup is disabled, files remain in private app storage, shared exports use one temporary read-only content URI, and lock-screen notifications hide habit details.
3. **Injection** — Room queries remain parameterized. CSV exports neutralize spreadsheet formula prefixes. Backup JSON uses strict types, lengths, ranges, date checks, allowed values, and relationship validation.
4. **Insecure design** — imports are limited to 10 MiB, 2,000 habits, and 100,000 records. Restore is atomic, so a failed import leaves no partial dataset.
5. **Security misconfiguration** — cleartext traffic is disabled in both the manifest and network security configuration. Release builds explicitly disable Java and native debugging.
6. **Vulnerable and outdated components** — dependencies are pinned in the Gradle version catalog; no dynamic versions or untrusted repositories are used. Keep Android Studio dependency alerts enabled for future updates.
7. **Identification and authentication failures** — not applicable: this version has no accounts, login, tokens, or remote user identity.
8. **Software and data integrity failures** — release shrinking/obfuscation stays enabled, restore data is validated before an atomic write, and signing credentials are not stored in source.
9. **Security logging and monitoring failures** — stack traces and internal exception details are not exposed through production UI or logs.
10. **Server-side request forgery** — not applicable: the app contains no network client and requests no Internet permission; cleartext is still blocked defensively.

## Additional privacy notes

- Habits are stored inside Android's application sandbox.
- Export remains an explicit user action through Android's share sheet.
- No analytics, advertising SDK, WebView, remote API, embedded secret, or background upload was added.
- If future versions store medical information or account credentials, add an encrypted database/key-management design before release.
