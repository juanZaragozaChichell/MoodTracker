# MoodTracker

With the pace of life we live, it is important to build self-awareness about how we feel and what might be influencing those feelings.

To keep that process simple, I built **MoodTracker**: an Android app to track my mood every day.

MoodTracker stores everything locally, so your data stays yours. It also lets you export your entries as CSV if you want to run deeper analysis elsewhere.

Entries are split across `objective_metrics.csv`, `mood_before_reflection.csv`, `daily_reflections.csv`, and `mood_after_reflection.csv`.

## Features
- **Daily mood check-in**: Four-step Material 3 Compose flow for objective metrics, pre-reflection mood, a short reflection, and post-reflection mood.
- **Local-first storage**: Data is saved in separate human-readable CSV files inside app internal storage.
- **CSV export bundle**: Quick export through the Android share sheet as a zip with the split CSVs plus a merged CSV.
- **Private search**: Local-only search across reflections, events, food notes, weather, dates, and recorded values.
- **Smart reminders**: Daily notification around 22:00 if the day's entry is still missing.
- **Catch-up prompt**: Automatic prompt on app launch if no entry was found for yesterday.
- **Interactive Analytics**: Correlation scatter plot with normalization and touch-to-inspect tooltips.

## What You Can Track
- **Before reflection mood**: Happy and Cheerful (range -5 to +5).
- **Daily reflection**: A short text reflection, capped at 280 characters.
- **After reflection mood**: Happy and Cheerful again, so you can compare perception before and after reflection.
- **Vitality**: Sleep Quality and Energy Level (range 0 to 100), plus an Exercise toggle.
- **Social/Anxiety**: Anxiety (0 to 5) and Desired Social Battery (-5 to +5).
- **Weather tag**: Sunny, Cloudy, Rainy, or Snowy.
- **Contextual notes**: Free-text fields for special events and food/drinks.

## Analytics
- **Custom range**: Select how many days to analyze.
- **Metric Correlation**: A unified scatter plot where objective metrics, before/after mood, and mood change can be compared.
- **Touch Inspection**: Tap any data point to view the exact metric name, date, and original raw value.

## Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose (Material 3)
- **Navigation**: Navigation Compose
- **Architecture**: MVVM with ViewModel + StateFlow
- **Storage**: Internal file storage + FileProvider for secure CSV sharing
- **Visuals**: Custom Compose Canvas scatter plot implementation

## Requirements
- **Android Studio**: Hedgehog (2023.1.1) or newer recommended
- **JDK**: Version 17
- **Android SDK**: Compile SDK 34
- **Minimum OS**: Android API 26 (Oreo)

## Run the Project
1. Open the project in Android Studio.
2. Let Gradle sync dependencies.
3. Run the `app` module on an emulator or physical device.

**Optional build from terminal:**
```bash
./gradlew assembleDebug
```

## Privacy
This app is **local-first by design**: it does not require a backend, cloud account, or internet connection to function. Your personal mood data never leaves your device unless you choose to export it.
