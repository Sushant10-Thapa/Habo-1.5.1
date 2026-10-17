# Habo 1.5.0 — release review

## Automated verification in this environment
- Debug APK and minified unsigned release APK compiled successfully with JDK 17, Gradle 8.11.1 and AGP 8.10.1.
- Compile SDK / target SDK: 36; minimum SDK: 26.
- 52 JVM unit tests passed, 0 failed/errors/skipped (11 suites). Tests include habit validation, reminder planning and existing domain rules.
- Release lint: 0 errors, 79 warnings. Warnings are not waived as proof of quality; see the included lint report and review them before submission.
- Final release APK ZIP alignment checked with zipalign -c -P 16. Arm64/x86_64 native library ELF LOAD alignment checked as 16 KB. Recheck the signed bundle with Play's validation.
- Merged release manifest has no INTERNET, FOREGROUND_SERVICE or exact-alarm permission. Removed unused inherited foreground service. Notifications remain optional. This is a manifest/dependency review, not a complete penetration test.
- Browser design demo: 88 layout/state checks across 320×568, 390×844, 768×1024 and 1440×900 in light/dark. Interaction checks cover validation, create, search, edit, delete-cancel, archive and appearance dialog. These are HTML preview checks, NOT native Compose instrumentation tests.

## Not tested here — required device QA
No Android emulator/device was available. Before uploading:
- Test actual welcome → create → Today → library → edit/archive/delete, first install and an upgrade from your current signed release. Export a backup first.
- Check counts, timer completion/backgrounding, skipped/missed/reset records, statistics, widgets, import/export and delete-all-data.
- Test notification allow/deny/re-enable, custom times/days, edits/deletions, reboot, timezone/DST change and battery restrictions. WorkManager delivery is approximate, not guaranteed at the exact minute.
- Test Android 8 through current Android, small phone/tablet/landscape, keyboard visible, large font/display size, TalkBack, dark mode, gesture and three-button navigation. HTML checks cannot establish native accessibility.
- Run Play Console internal/closed testing and Pre-launch report; resolve crashes/ANRs and accessibility/security findings.

## Play Console steps still needed — not a publication guarantee
1. Use your existing package name and signing/upload key. Increase versionCode above the highest already uploaded. Generate a signed **AAB**, enable/configure Play App Signing and protect your credentials.
2. Confirm the target API requirement again on upload. This project targets API 36. Official requirements: https://support.google.com/googleplay/android-developer/answer/11926878?hl=en
3. Host the included privacy policy at an active, publicly accessible non-geofenced non-PDF HTTPS URL. Verify contact email and all statements are accurate, add the URL in Play Console and ensure the in-app policy remains accessible. Policy text alone in the ZIP is not sufficient. Official User Data policy: https://support.google.com/googleplay/android-developer/answer/10144311?hl=en
4. Complete Data safety based on actual app and SDK behaviour. Local-only storage does not excuse inaccurate declarations. Review import/export and any future added SDKs. This build does not add accounts, advertising or analytics.
5. Complete app access (no sign-in required), ads, content rating, target audience and other declarations Play presents; review health-app declarations if applicable. Avoid medical claims or misleading guarantees.
6. If your personal developer account is subject to the new-account testing requirement, run a closed test with at least 12 opted-in testers continuously for 14 days and apply for production access: https://support.google.com/googleplay/android-developer/answer/14151465?hl=en
7. Upload the supplied icon and feature graphic in their correct slots. Use real device screenshots. Check all copy, developer identity/verification, contact details, IP/trademark rights and whether the Habo name/logo conflicts with other brands; no trademark clearance was performed.
8. Review every warning from Play Console and its current policies before production. No source change can guarantee approval or prevent future suspension; account standing, declarations, actual behaviour and Google's review also determine the outcome.
