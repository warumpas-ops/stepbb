# StepBB

A lightweight, always-on pedometer and daily step tracker built specifically for the **BlackBerry Q5** (`720×720`, BB10 Android 4.3 Runtime / API 18).

> **Latest Release:** [StepBB v1.1.0 APK](https://github.com/warumpas-ops/stepbb/releases/tag/v1.1.0)

---

## Screenshots

| Main Tracker | Trends & Streaks |
| :---: | :---: |
| <img src="screenshots/main.png" width="320" alt="Main Screen" /> | <img src="screenshots/trends.png" width="320" alt="Trends Screen" /> |

| Settings — Goal Arc & Sensor | Settings — Calibration & Auto-Rollover |
| :---: | :---: |
| <img src="screenshots/settings.png" width="320" alt="Settings Goal & Sensor" /> | <img src="screenshots/calibration.png" width="320" alt="Settings Calibration & Rollover" /> |

---

## Features

- **Always-On Background Counting:** Uses a persistent foreground service (`StepService`) with an ongoing notification so steps keep counting even when the app window is closed.
- **7-Day History Strip:** Tap any day in the top strip to inspect steps, distance, calories, and active walking minutes.
- **Active Walking Minutes:** Tracks continuous walking time alongside `km` and `kcal`.
- **Trends & Streaks:** View your current goal streak, all-time best day, 30-day total, and switch between **Today (Hourly)** and **30 Days** bar charts.
- **Draggable Goal Arc:** Adjust your daily step target (`1,000`–`25,000`) smoothly with live distance and calorie estimates.
- **Body Calibration:** Set your **Height (cm)** and **Weight (kg)** for personalized stride length and calorie calculations.
- **Sensor & Battery Tuning:** Switch between **Low / Normal / High** step sensitivity and **Eco (~20 Hz)** / **Balanced (~50 Hz)** accelerometer sampling.
- **Daily Recap Notification:** Optional scheduled evening notification summarizing your steps, distance, calories, and goal progress.
- **Auto-Start & Midnight Rollover:** Automatically starts on phone boot (`BOOT_COMPLETED`) and resets the live notification at `00:00`.
- **Automatic Backup:** Mirrors step history and settings to `/mnt/sdcard/StepBB` so your data survives app reinstalls.

---

## Installation

1. Download `StepBB-v1.1.0.apk` from [Releases](https://github.com/warumpas-ops/stepbb/releases/tag/v1.1.0).
2. Install the APK on your BlackBerry Q5 (or Android 4.3+ device).
3. **Open StepBB once** after installing to start the background service and register boot/midnight alarms.

---

## Build from Source

```bash
./gradlew assembleRelease
```

Targets `minSdkVersion 18` / `targetSdkVersion 18` with zero external runtime dependencies.
