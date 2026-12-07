Pickment 0.3.1: fixes "App not installed" when updating.

Every build is now signed with the same debug key, so future versions install over each other.
One-time step: uninstall the older Pickment first (0.2.0 / 0.3.0 used a different key), install this APK, then re-run the grant command:

    adb shell pm grant dev.acido.pickment android.permission.WRITE_SECURE_SETTINGS

Includes everything from 0.3.0:
- "Apply to system" writes your accent color and palette style to Android's Material You setting, so the system recolors
- "Use wallpaper" hands colors back to the wallpaper
- If the permission is missing, the app shows the ADB command with a Copy button
- Each control is tagged "Applies system-wide" or "Preview only"

Debug-signed APK.
