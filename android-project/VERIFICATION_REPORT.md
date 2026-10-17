# Verification Report — Habo — Habit Tracker v1.4.0

Verified on: October 5, 2026 · Toolchain: JDK 17 (Temurin), Android SDK 35, Gradle 8.7, AGP 8.6.1

## Build
| Task | Result |
| --- | --- |
| `assembleDebug` | ✅ BUILD SUCCESSFUL — `app-debug.apk` (19 MB) |
| `assembleRelease` (R8 minify + resource shrink) | ✅ BUILD SUCCESSFUL — `app-release-unsigned.apk` (1.8 MB) |
| `lintDebug` | ✅ 0 errors, 103 warnings (dependency-version notices, spell-check, unused resources — none affect correctness) |

> Note: the release APK is unsigned by design. Sign it with your upload key
> (`./gradlew bundleRelease` + Play App Signing) before uploading.

## Unit tests — 32 tests, 0 failures
| Suite | Tests | Covers |
| --- | --- | --- |
| AccentPaletteTest | 7 | **Regression for the accent-color bug** — every one of the 12 accents produces AA-contrast-safe light & dark palettes; derivation is deterministic; hero gradients stay dark enough for white text; hue is preserved |
| StreakCalculatorTest | 7 | Streak counting, freeze bridging, freeze exhaustion, skip semantics, explicit-failure always breaks |
| WeekStartTest | 3 | Monday-first / Sunday-first week math |
| HabitScoreTest, StreakRankTest, HabitOutcomeTest, HabitScheduleTest (pre-existing) | 15 | Scores, ranks, outcomes, scheduling — all still green after the upgrade |

## Static verification of the redesign
- A visual matrix of all 12 accents × light/dark was rendered from the **actual generated
  palettes** (see `theme_preview.png` delivered alongside): contrast-safe primaries,
  cohesive hero gradients, correct on-colors in both themes.
- WCAG: primary/on-primary ≥ 4.5:1 and container pairs ≥ 7:1 are enforced by unit tests,
  not by eyeballing.

## Bugs found & fixed during the audit
1. Accent color saved but never applied (theme ignored DataStore) — **fixed**, regression-tested.
2. Weekly View toggle ignored — **fixed**.
3. Week-start preference ignored (Monday hardcoded) — **fixed**.
4. Streak freezes displayed but never used in streak math — **implemented** (bridging semantics).
5. Remind-until-completed stored but never scheduled anything — **implemented** (one bounded 3-hour follow-up).
6. Milestone-animation setting ignored — **fixed**.
7. Export/backup/restore results invisible to the user — snackbar feedback added.
8. Dead duplicate reminder worker + 3 lint `MissingPermission` errors — removed/guarded.
9. Hardcoded dark cards with white text on light theme — theme-derived now.

## Not verifiable in this environment (do these before release)
- **Compose UI / instrumented tests** (`connectedDebugAndroidTest`) need an emulator or
  device; none was available here. Run them in Android Studio.
- **On-device visual QA**: open each screen in light + dark, try 2–3 accents, and toggle
  Dynamic Color on Android 12+.
- **TalkBack pass**: interactive elements have content descriptions in code, but do one
  manual pass on a device.
- **Inter font download** happens at runtime via Google Play services; on devices without
  it the system font is used automatically (verified fallback logic, not the download).
