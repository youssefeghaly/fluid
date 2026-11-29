# Fluid

Fluid is a native Android TV launcher built in Kotlin. It replaces the stock TV home screen with a minimal grid, a compact settings page, app hiding/reordering, and a built-in clock screensaver.

![Fluid home](docs/final-red-contour.png)

## Features

- Pure-black home screen with a centered app grid.
- Wi-Fi, Settings, and clock in the top-right.
- Settings opens a small **Android / Fluid** menu.
- Long-press an icon for the right-side panel: Reorder, Hide/Unhide, App info.
- Hide apps without uninstalling them.
- **Background activities** toggle = Developer options → Don't keep activities.
- Accessibility Home interceptor for TVs where the stock launcher keeps HOME priority.
- **Fluid Clock** screensaver: digital time with lowercase am/pm.
- No wallpaper, analytics, crash reporting, or network permission.

![Fluid settings](docs/final-settings4.png)

## Install

Download [Fluid-1.0.apk](dist/Fluid-1.0.apk), then:

```sh
adb connect <TV-IP>:5555
adb install -r Fluid-1.0.apk
```

Grant secure-settings access once so the Background activities toggle can write Developer options:

```sh
adb shell pm grant com.youssef.fluid android.permission.WRITE_SECURE_SETTINGS
```

Enable **Make default launcher** in Fluid settings → Accessibility → **Fluid Home Fix** if your TV refuses to make Fluid the default HOME app. Pressing Home then returns to Fluid.

### Clock screensaver

Open Android TV settings → **Device Preferences / System → Screen saver** → **Fluid Clock**.

## Build

Requirements: JDK 19, Android SDK 35.

```sh
./gradlew :app:assembleRelease
```

Release signing is optional. Put a `keystore.properties` in the project root and a keystore at the configured path to sign with your own key. Both are ignored by git.

## Notes

- Tested on a Sony Bravia (Android 11, 1080p).
- Package: `com.youssef.fluid`; minSdk 26; targetSdk 35.
- Fluid is not guaranteed to become the system default launcher on every Android TV. The accessibility interceptor is the fallback.
- The app does not use root.

![Fluid Clock](docs/clock-screensaver-actual.png)

## Status

Personal project. API/behavior may change. No license has been chosen yet.
