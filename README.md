# My Counter App

A simple Android counter app built with Kotlin, demonstrating modern Android development practices.

## Features

- **Counter Display** - Shows the current count in large, readable text
- **Increment/Decrement** - Buttons to increase or decrease the counter
- **Reset** - Reset counter back to zero
- **Detail Screen** - View details about your current count with contextual messages
- **MVVM Architecture** - Uses ViewModel + LiveData for reactive UI

## Tech Stack

- **Language**: Kotlin
- **Min SDK**: 24 (Android 7.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: MVVM
- **UI**: Material Design 3 (Material You)
- **Components**:
  - AndroidX AppCompat
  - ViewModel & LiveData
  - View Binding
  - ConstraintLayout
  - Navigation Component

## Project Structure

```
app/
└── src/main/
    ├── java/com/example/myapp/
    │   ├── MainActivity.kt       # Main screen with counter UI
    │   ├── MainViewModel.kt      # ViewModel managing counter state
    │   └── DetailActivity.kt     # Detail screen showing count info
    └── res/
        ├── layout/
        │   ├── activity_main.xml
        │   └── activity_detail.xml
        └── values/
            ├── strings.xml
            ├── colors.xml
            └── themes.xml
```

## Building

Open in Android Studio and run, or build via command line:

```bash
./gradlew assembleDebug
```
