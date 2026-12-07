First scaffold build.

- Kotlin + Jetpack Compose + Material 3 (dynamic color), Android 12+
- Main screen shows your device's current Material You palette and app color roles
- Declares `WRITE_SECURE_SETTINGS` for upcoming system color changes. Grant once with:
  `adb shell pm grant dev.acido.pickment android.permission.WRITE_SECURE_SETTINGS`

Debug-signed APK.
