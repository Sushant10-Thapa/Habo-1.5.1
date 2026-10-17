# Habo 1.5.0 — compact UI refresh

Start with `android-project/` in Android Studio. This is the complete Android source, not just mockups. The supplied Preview APK is for testing only; it is not a Play Store upload.

## What changed
- Real branded welcome screen, shown once after this upgrade; reopen from Settings. Quick tour remains optional.
- Two-step Create/Edit Habit: name, tracking type, count/timer goals, icon and colour, schedule, optional reminder and note.
- Today: compact week strip, progress summary, filters, count controls, timers and check-ins.
- Habits: all active habits regardless of today's schedule, search, type filters and edit/archive/delete actions.
- Tighter spacing: buttons follow short forms instead of sitting across a large blank gap; compact cards and full-width bottom navigation.
- Scrollable forms and wrapping choices for smaller screens, keyboard insets, light/dark themes, outlined icons and offline system typography.
- Validation and save errors are visible; navigation waits for saving. Individual reminder times are now scheduled. Android may delay WorkManager reminders; these are not exact alarms.
- Existing Room schema/version unchanged. Existing data migration still requires device testing.

## Fix “SDK location not found” on your computer
The SDK path is specific to your machine and is intentionally NOT shipped in local.properties.
1. Open Android Studio → Tools → SDK Manager. Copy **Android SDK Location**.
2. Install Android SDK Platform 36 and Build Tools 36.0.0. Use **JDK 17** for Gradle.
3. From the extracted android-project folder run:

```bash
chmod +x gradlew configure-sdk.sh
./configure-sdk.sh "$HOME/Android/Sdk"
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Replace `$HOME/Android/Sdk` with the actual SDK Manager path if different. The helper writes local.properties automatically. Alternatively create that file with `sdk.dir=/your/actual/Android/Sdk`. Do not paste the sandbox SDK path from build logs. If Android Studio cannot run Gradle, check its Gradle JDK setting and sync again.

## Preview versus release
- Debug installs as **Habo Preview**, package `com.hostel.habo_minimalhabittracker.preview`. It can coexist with the original app and starts with a separate empty database. Do not uninstall your original app or clear its data to test this build.
- Release preserves `com.hostel.habo_minimalhabittracker`. Version 1.5.0 / code 9: increase the code if 9 or higher was already uploaded.
- Create a **signed Android App Bundle** in Android Studio using your OWN existing upload key and the matching Play listing. No signing credentials are included. Do not upload the debug APK.
- For an upgrade test of real existing data, build with your original signing setup on a test device, after exporting a backup. Never replace an installed release with a differently signed debug build.

## Design and store assets
- `assets/habo-icon-512.png`: 512 × 512 opaque PNG.
- `assets/habo-feature-1024x500.png`: 1024 × 500 opaque PNG.
- Editable SVG logo masters and banner HTML are included.
- `habo-ui-demo.html` is a self-contained **browser design demo**, not the Android app. It uses sample data and has no persistence; timer, insights and notification actions are illustrative. Open locally in a browser. URL examples: `?screen=today`, `?screen=habits`, `?screen=create`, `?screen=create&step=2&custom=1&reminder=1`, `?dark=1`.
- `previews/` and `habo-ui-overview.png` are **design previews, not Android device screenshots**. Do not use them as Play Store app screenshots. Capture the actual app on a device/emulator.

## Verification and publication
Read RELEASE-REVIEW.md and verification/summary.json. Build success is not proof of device behaviour or Play approval. Older audit/release documents retained in the project describe earlier versions, not a fresh security certification of this release.
