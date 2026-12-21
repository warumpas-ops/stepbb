<p align="center">
  <img src="screenshots/icon.png" alt="StepBB Icon" width="96" />
</p>

<h1 align="center">StepBB</h1>

<p align="center">
  A minimal, battery-friendly, offline step counter built specifically for the <strong>BlackBerry Q5</strong> (720×720 square screen, Android 4.3 / API 18).
</p>

<p align="center">
  <a href="https://github.com/warumpas-ops/stepbb/releases/latest">Download Latest APK (v1.1.0)</a>
</p>

---

## Previews

### Main Screen, Trends & Calibration
![StepBB Overview](screenshots/overview.png)

### Settings (Draggable Arc Goal & Body Calibration)
![StepBB Settings](screenshots/settings.png)

---

## Features

- **Always-On Background Counting:** Runs as an Android foreground service (`StepService`) with a live permanent notification showing today's steps, km, and goal progress.
- **7-Day History Strip:** Tap any of the last 7 days on the home screen to view steps, distance, calories, and active walking minutes (`km · kcal · Xm`).
- **Trends & Streaks:** View your current goal streak (`Xd streak`), best day, 30-day total, and switch between **Today (Hourly)** and **30 Days** bar charts.
- **Draggable Arc Goal:** Set your daily step target (`1,000`–`25,000` in 500-step increments) with live distance and calorie estimates.
- **Offline Body Calibration:** Set your **Height (cm)** and **Weight (kg)** in Settings for personalized stride length (`km`) and calorie (`kcal`) calculations.
- **Power & Sensitivity Modes:**
  - **Sensitivity:** `Low`, `Normal`, or `High` accelerometer step threshold.
  - **Power Mode:** `Eco (~20 Hz)` for everyday Q5 battery life or `Balanced (~50 Hz)` for brisk walking/jogging.
- **Daily Recap & Midnight Reset:**
  - Optional evening summary notification at your chosen time (default `21:00`).
  - Automatic `00:00` midnight rollover refreshes the live notification to `0` for the new day.
  - Automatic **start on boot** (`BOOT_COMPLETED`) once opened once after installation.
- **Automatic SD Card Backup:** Saves step history and calibration offline to `/mnt/sdcard/StepBB/stepbb_backup.json` and restores automatically if reinstalled.

---

## Installation (BlackBerry Q5 / BB10)

1. Download `StepBB-v1.1.0.apk` from the [Releases](https://github.com/warumpas-ops/stepbb/releases) page.
2. Open the `.apk` on your BlackBerry Q5 and install it.
3. Launch **StepBB** once to start the background step counter and schedule daily rollovers.

---

## Building from Source

Requires Android SDK (API 18 / 34 build tools) and JDK 17:

```powershell
.\gradlew.bat assembleRelease
```

The signed release APK is output to `app/build/outputs/apk/release/app-release.apk`.
