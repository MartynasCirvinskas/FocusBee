# 🐝 FocusBee

> Stay focused. One session at a time.

A clean, minimal **Pomodoro focus timer** for Android, built with **Kotlin** and **Jetpack Compose**.

## Features

- ⏱ 25-minute focus sessions with automatic break switching
- ☕ 5-minute short breaks and 15-minute long breaks after every 4 sessions
- 🔢 Session counter tracking your progress
- ⚙️ Customizable durations (focus / short break / long break)
- 🔔 Foreground notification keeping timer alive in background
- 🎨 Material 3 design with dynamic color (Android 12+)
- 🌙 System dark/light mode support

## Screenshots

*(Coming soon — run on Android Studio emulator or device)*

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| Persistence | DataStore Preferences |
| Navigation | Compose Navigation |
| Min SDK | Android 8.0 (API 26) |
| Target SDK | Android 15 (API 35) |

## Getting Started

1. Clone this repo
2. Open in **Android Studio Hedgehog** or newer
3. Click **Run** on a device or emulator (API 26+)

```bash
git clone https://github.com/MartynasCirvinskas/FocusBee.git
cd FocusBee
```

## Project Structure

```
app/src/main/java/com/focusbee/app/
├── MainActivity.kt
├── FocusBeeApp.kt           # NavHost
├── timer/
│   ├── TimerState.kt        # Data model + enums
│   ├── TimerViewModel.kt    # Business logic
│   └── TimerScreen.kt       # Main UI
├── settings/
│   ├── SettingsStore.kt     # DataStore persistence
│   └── SettingsScreen.kt    # Settings UI
├── about/
│   └── AboutScreen.kt
├── service/
│   └── TimerService.kt      # Foreground notification service
└── ui/theme/
    ├── Color.kt
    ├── Type.kt
    └── Theme.kt
```

## License

MIT — free to use, fork, and modify.
