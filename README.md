# Remindr v2 — Lightweight Native Android App (Kotlin + Jetpack Compose)

Built with all 3 targeted upgrades:
1. **9 Lightweight Themes (`ThemePreferenceStore` + DataStore):** Midnight Teal, Ocean Grain, Sage Olive, Charcoal Slate, Deep Pine, Dusty Rose, Daisy Meadow (vector daisies + grain), Taupe Card AMOLED (floating `#D9C5A9` pencil edit badge), and Crimson Pill Light.
2. **Main Mobile System Notifications:** `SCHEDULE_EXACT_ALARM`, `USE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `WAKE_LOCK`, `VIBRATE`, `IMPORTANCE_HIGH` channel with sound + vibration + lock-screen visibility + `"Snooze 10m"` action, `AlarmManager.setAlarmClock()` (with `setAndAllowWhileIdle` fallback), `BootCompletedReceiver`, and `"Test Notification"` inside `UrgentNotificationsSheet`.
3. **Zero-Lag Performance & Small APK:** `isMinifyEnabled = true`, `isShrinkResources = true`, `DebugProbesKt.bin` excluded, and `TopographicBackground` / grain / vector overlays memoized with `remember` + `drawWithCache`.

## Build Installable `.apk` Automatically via GitHub Actions (No Android Studio Needed)
1. Unzip this project into a folder (e.g. `D:\RemindrV2`).
2. Push all files (including `.github/workflows/build-apk.yml`) to your GitHub repo (`https://github.com/rifu4982/Remindr`).
3. Open the **Actions** tab on GitHub → wait ~3 minutes for **Build Remindr v2 APK** to finish with a green checkmark.
4. Download **Remindr-v2-Lightweight-APK** from the Artifacts section, unzip, and install `Remindr-v2-lightweight.apk` on your phone.
