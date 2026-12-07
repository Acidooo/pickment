# Pickment

Customize Material You colors (accent, background saturation and more) on Android 12+.

**Status:** color editor with live preview, plus **Apply to system** (accent color + palette style) and **Use wallpaper** to go back. Background saturation and dark preview are preview-only for now.

## Stack

Kotlin, Jetpack Compose, Material 3, [material-color-utilities](https://github.com/jordond/MaterialKolor) for scheme generation, single module, minSdk 31.

## Build

```sh
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`. Requires JDK 17+ and the Android SDK.

## Permission (one-time)

Applying system colors needs `WRITE_SECURE_SETTINGS`, granted once over ADB:

```sh
adb shell pm grant dev.acido.pickment android.permission.WRITE_SECURE_SETTINGS
```
