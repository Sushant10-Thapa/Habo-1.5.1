# 1.5.0 — UI refresh

Added welcome route, compact two-step habit form, searchable habits library and redesigned Today; reduced spacing, validated saves, individual reminder planning, offline typography and API 36 build. See root release review for test scope.

# Changelog — Habo — Habit Tracker

## 1.4.0 (versionCode 8) — Professional upgrade & Play Store readiness

### Fixed
- **Accent Color now works end-to-end.** Root cause: the picked color was saved to
  DataStore but the theme never read it — the color scheme was hardcoded. The theme
  now observes the accent flow and rebuilds instantly; the choice persists across
  restarts and applies before the first content frame (covered by the splash).
- **Weekly View toggle** actually shows/hides the week strip on the Today screen.
- **Week Starts on Monday** now drives the week strip and weekly stats (previously
  Monday was hardcoded).
- **Streak Freezes** were display-only; they now forgive up to N consecutive
  *unmarked* days without breaking streaks (explicitly failed days still break them),
  and the freeze count is editable in Settings.
- **Show Milestone Animation** setting now gates the rank-unlock celebration dialog.
- **Settings feedback:** export/backup/restore results were silently swallowed;
  they now surface in a snackbar.
- **Light-theme contrast:** hardcoded dark hero/insights cards with white text
  replaced by theme-derived surfaces that adapt to light and dark.
- Removed dead `NotificationWorker` (unused duplicate reminder path).
- Lint errors fixed: explicit `POST_NOTIFICATIONS` guards before every `notify()`.

### Added
- **Full Material 3 tonal theme engine** (`AccentPalette`): every accent color is
  expanded into primary/container/secondary/tertiary tones with guaranteed
  WCAG AA contrast (unit-tested for all 12 accents, light + dark).
- **Material You dynamic color** on Android 12+ (Settings → Dynamic Color).
  Picking an accent manually pauses dynamic color; enabling dynamic overrides accent.
- **Typography:** Inter via Google Fonts downloadable fonts (graceful fallback to
  system font), with a complete, rebalanced Material 3 type scale.
- **Onboarding:** 4-page first-run flow with value proposition, notification
  permission request, and a one-tap "create my first habit" path.
- **Streak-risk notifications:** the daily reminder leads with
  "Don't lose your N-day streak" when a streak ≥ 3 is at risk.
- **Remind Until Completed** now schedules one bounded follow-up reminder 3 hours
  later if habits are still open.
- **Terms of Use** and **Open Source Licenses** in-app screens (Settings → About).
- **Delete All My Data** (Settings → Data): confirmation dialog, wipes the database,
  preferences and reminders — Play data-deletion policy ready.
- Version name in Settings is read from `BuildConfig` (no more stale string).
- Unit tests: `AccentPaletteTest` (7), `StreakCalculatorTest` (7),
  `WeekStartTest` (3), `PaletteDumpTest` (visual-verification helper).

### Changed
- App label: "Habo — Habit Tracker"; splash shortened to 1.1s and now accent-driven.
- Every screen now reads `MaterialTheme.colorScheme.primary` instead of a hardcoded
  purple, so accent and dynamic color re-theme the whole app at once.
- Insights score hero restyled to a theme surface with theme text colors.
- Manifest: predictive back enabled; version 1.4.0 (8).
- Privacy policy refreshed: correct date, real contact, data-deletion section.
