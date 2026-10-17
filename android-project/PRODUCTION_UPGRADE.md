# Habo 1.1.0 — Production Upgrade

## What changed

### Critical fixes
- Replaced the crashing Statistics route (`TODO()`) with the working Insights screen.
- Removed a local fake `HiltAndroidApp` annotation that prevented Dagger Hilt from initializing correctly.
- Fixed the invalid Quick Add preset type in the habit editor.
- Fixed weekly/custom day selection and validation.
- Fixed habit editing so creation date, ordering, archive state, and other existing fields are preserved.
- Fixed backup restore by remapping old habit IDs to newly inserted habit IDs before restoring records.
- Replaced duplicate Today data collectors with one reactive pipeline.
- Corrected Gradle/AGP compatibility (Gradle 8.7, AGP 8.5.2, Java 17).
- Removed machine-specific Gradle and Android SDK files from the release package.

### Daily-use and retention features
- New Today dashboard with a daily momentum score.
- Smart “best next step” suggestion.
- All / Pending / Done filters.
- One-tap check-ins with Undo.
- Counter habits now support both increment and decrement.
- “Finish all” quick action for the last habits of the day.
- Schedule-aware streaks for weekdays, weekends, weekly, and custom habits.
- Schedule-aware 30-day consistency calculations.
- Weekly trend chart and behavioral insights.
- Starter habit templates with sensible goals, reminders, and cues.
- Per-habit reminder time editor.
- Daily reminder scheduling now respects the selected reminder time.
- Android 13+ notification permission handling.
- Widget check-ins now respect schedules and counter targets.
- Achievement celebrations only fire for newly unlocked milestones.

### UI system
- Redesigned Today and Insights screens for a cleaner production layout.
- Standard Material 3 bottom navigation.
- Consistent light, dark, and system themes using `MaterialTheme.colorScheme`.
- 44dp+ primary interaction targets and clearer contrast/hierarchy.

## Build

1. Open this folder in the latest stable Android Studio.
2. Use JDK 17.
3. Let Gradle sync and download dependencies.
4. Run:

```bash
./gradlew testDebugUnitTest assembleDebug
```

The APK will be created at `app/build/outputs/apk/debug/app-debug.apk`.

## Validation performed

- Parsed all Android XML resources.
- Checked balanced Kotlin structure for every changed Kotlin file.
- Added unit tests for weekday, custom-day, and weekend-skipping schedule rules.
- Checked the redesigned Today and Insights layouts at 390 × 844 with no horizontal/vertical overflow or overlapping elements.

A full Gradle build could not run in the editing sandbox because external network access was unavailable for downloading the Gradle 8.7 distribution. Run the command above once Android Studio has internet access.
