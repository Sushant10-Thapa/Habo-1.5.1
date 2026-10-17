# Habo 1.3.0 — Aesthetic Timer release

## New
- Two-second motivational launch experience.
- Check, Count, and Timer habit modes.
- Start, pause, resume, reset, and persisted timer progress.
- Timer success and streak credit only after the configured goal is reached.
- Pending, Success, Failed, and Skipped daily outcomes.
- 30-day habit scores and success/skip/fail donut analytics.
- Skip-neutral streak semantics and failed-day streak breaks.
- Refined rank progression, smart next-step guidance, and clearer daily momentum.

## Design
- Complete midnight-wellness palette with lavender, mint, amber, and coral states.
- Reworked Today, Insights, Habit Detail, Create/Edit, Habits, Settings, splash, dialogs, timer, empty states, and navigation.
- Larger touch targets, stronger contrast, and more consistent rounded surfaces.

## Data and security
- Non-destructive Room migration from schema 2 to 3.
- Existing counter habits migrate to Count mode and completed records migrate to Success.
- Backup format v2 adds timer and outcome fields while accepting safe legacy v1 backups.
- Existing OWASP-aligned local-first protections remain in place.
- Restore Data was removed from Settings.
