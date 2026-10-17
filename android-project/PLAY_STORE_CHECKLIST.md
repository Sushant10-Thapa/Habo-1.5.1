# Play Store Publishing Checklist — Habo — Habit Tracker (v1.4.0)

## App content declarations (Play Console)
- [ ] **Privacy policy URL:** host `privacy_policy.html` (e.g. GitHub Pages) and paste the public URL into *Store presence → Store listing* AND *Policy → App content → Privacy policy*. The same policy is bundled in-app at Settings → Privacy Policy.
- [ ] **Data safety:** copy answers from `DATA_SAFETY.md`.
- [ ] **Content rating:** complete the IARC questionnaire — expect *Everyone*.
- [ ] **Target audience:** 13+ (not designed for children; matches privacy policy).
- [ ] **Ads:** declare "No ads" (true for this build).
- [ ] **Health apps declaration:** Habo is a habit organizer, not a medical/health app — declare accordingly.

## Permissions (already minimal)
- [x] `POST_NOTIFICATIONS` — requested at runtime, optional, used for reminders only.
- [x] `VIBRATE`, `RECEIVE_BOOT_COMPLETED` — standard reminder support.
- [x] No `SCHEDULE_EXACT_ALARM` — reminders use WorkManager, so no exact-alarm justification is needed. Keep it that way unless you add exact alarms (which require Play declaration).

## Store listing assets
- [ ] App icon: adaptive icon with monochrome layer (already configured).
- [ ] Feature graphic 1024×500 — design one from the Today screen hero gradient.
- [ ] 2–8 phone screenshots (1080×2400 recommended): Today, Insights, Habits, Habit detail, Settings (both themes if possible).
- [ ] Short description (≤80 chars), e.g.: "Build habits that stick — streaks, ranks, focus timers and honest insights."
- [ ] Full description: highlight check-in/count/timer habits, ranks, streak freezes, widgets, privacy-first local storage.

## Release hygiene
- [ ] Sign the release AAB with your **upload key** in Play App Signing (`./gradlew bundleRelease`).
- [ ] Bump `versionCode`/`versionName` for every upload (currently 8 / 1.4.0).
- [ ] Test the release build on a real device (R8 minification is enabled).
- [ ] Internal testing track first → fix crashes → promote to production.

## Policy traps to avoid
- Don't add analytics/ads/crash SDKs without updating Data safety + privacy policy.
- Keep the in-app delete-data option working — Play reviews it.
- Don't request background location, SMS, contacts — nothing here needs them.
