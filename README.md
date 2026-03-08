# MoodTracker

With the pace of life we live, it is important to build self-awareness about how we feel and what might be influencing those feelings.

To keep that process simple, I built MoodTracker: an Android app to track my mood every day.

MoodTracker stores everything locally, so your data stays yours. It also lets you export your entries as CSV if you want to run deeper analysis elsewhere.

## Features

- Daily mood check-in with a clean, scrollable Compose UI.
- Local-first storage in a CSV file (`mood_tracker.csv`) inside app internal storage.
- CSV export through Android share sheet.
- Reminder notification (daily around 22:00) if today is still missing.
- Catch-up prompt for yesterday when no entry is found.
- Analytics screen for the last `N` days with an interactive chart.

## What You Can Track

- Core mood: `Happy` and `Cheerful` (range `-5` to `+5`).
- Vitality: `Sleep Quality` and `Energy Level` (range `0` to `100`), plus `Exercise` toggle.
- Social/anxiety context: `Anxiety` (`0` to `5`) and `Desired Social Battery` (`-5` to `+5`).
- Weather tag: Sunny, Cloudy, Rainy, or Snowy.
- Free-text notes for special events and food/drinks.

## Analytics

- Select how many days to analyze.
- View a combined metric correlation chart.
- Tap any point to inspect metric name, date, and raw value.
- Metrics with different ranges are normalized to a shared `-5` to `+5` scale for easier comparison.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose
- Android `ViewModel` + `StateFlow`
- Internal file storage + `FileProvider` for secure export sharing

## Requirements

- Android Studio (latest stable recommended)
- Android SDK `34`
- Minimum Android version: API `26`

## Run the Project

1. Open the project in Android Studio.
2. Let Gradle sync dependencies.
3. Run the `app` module on an emulator/device.

Optional build from terminal:

```bash
./gradlew assembleDebug
```

## Privacy

This app is local-first by design: it does not require a backend or cloud account.
