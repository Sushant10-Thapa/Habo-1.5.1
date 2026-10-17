# Google Play — Data Safety Form Answers

Use these answers when filling the **Data safety** section in Play Console for
`com.hostel.habo_minimalhabittracker`.

## Summary
Habo stores everything **on-device**. No data is collected, transmitted, or shared.

## Question-by-question

| Question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No** |
| Data collected | None |
| Data shared with third parties | None |
| Is data encrypted in transit? | Not applicable — no data leaves the device |
| Can users request that their data be deleted? | **Yes** — in-app, Settings → Delete All My Data (no request needed; instant and local). Contact email: sushantxetri113@gmail.com |
| Data processed ephemerally? | Not applicable |
| Is collection optional / required? | Not applicable — nothing is collected |

## Notes for the reviewer
- Notifications permission is optional and used only for user-configured habit reminders.
- CSV/JSON export writes files only when the user explicitly taps Export or Backup, via the system share sheet.
- No analytics, ads, crash-reporting, or account system is present in this build.
- If you later add Firebase/Crashlytics/ads, you MUST update this form and the privacy policy before release.
