package dev.acido.pickment.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import dev.acido.pickment.color.PaletteStyle
import org.json.JSONObject

/**
 * Writes Android's own Material You settings (Settings.Secure theme_customization_overlay_packages),
 * the same JSON the system wallpaper & style picker writes. SystemUI watches it and recolors
 * the whole device. Needs WRITE_SECURE_SETTINGS, granted once over ADB.
 *
 * Only the seed color and palette style can be expressed here; everything else in the editor is preview-only.
 */
object SystemTheme {
    private const val SETTING = "theme_customization_overlay_packages"

    private const val KEY_SYSTEM_PALETTE = "android.theme.customization.system_palette"
    private const val KEY_ACCENT_COLOR = "android.theme.customization.accent_color"
    private const val KEY_THEME_STYLE = "android.theme.customization.theme_style"
    private const val KEY_COLOR_SOURCE = "android.theme.customization.color_source"
    private const val KEY_COLOR_INDEX = "android.theme.customization.color_index"
    private const val KEY_COLOR_BOTH = "android.theme.customization.color_both"
    private const val KEY_TIMESTAMP = "_applied_timestamp"

    private const val SOURCE_PRESET = "preset"
    private const val SOURCE_WALLPAPER = "home_wallpaper"

    const val GRANT_COMMAND =
        "adb shell pm grant dev.acido.pickment android.permission.WRITE_SECURE_SETTINGS"

    fun hasPermission(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    /** Raw current value, for display/debugging. */
    fun current(context: Context): String? =
        Settings.Secure.getString(context.contentResolver, SETTING)

    /** True if the system is currently using a fixed (preset) color rather than the wallpaper. */
    fun isPresetActive(context: Context): Boolean =
        readJson(context).optString(KEY_COLOR_SOURCE) == SOURCE_PRESET

    /** Recolors the system with [seed] and [style]. Other keys already in the setting are kept. */
    fun apply(context: Context, seed: Int, style: PaletteStyle): Result<Unit> = write(context) { json ->
        val hex = "%06X".format(seed and 0xFFFFFF)
        json.put(KEY_SYSTEM_PALETTE, hex)
        json.put(KEY_ACCENT_COLOR, hex)
        json.put(KEY_THEME_STYLE, style.systemName)
        json.put(KEY_COLOR_SOURCE, SOURCE_PRESET)
        json.put(KEY_COLOR_BOTH, "1")
        json.remove(KEY_COLOR_INDEX)
    }

    /** Hands color choice back to the wallpaper, the system default. */
    fun resetToWallpaper(context: Context): Result<Unit> = write(context) { json ->
        json.remove(KEY_SYSTEM_PALETTE)
        json.remove(KEY_ACCENT_COLOR)
        json.remove(KEY_THEME_STYLE)
        json.remove(KEY_COLOR_INDEX)
        json.put(KEY_COLOR_SOURCE, SOURCE_WALLPAPER)
        json.put(KEY_COLOR_BOTH, "1")
    }

    private fun write(context: Context, edit: (JSONObject) -> Unit): Result<Unit> = runCatching {
        check(hasPermission(context)) { "WRITE_SECURE_SETTINGS not granted" }
        val json = readJson(context)
        edit(json)
        // A fresh timestamp guarantees the value changes, so SystemUI always re-applies.
        json.put(KEY_TIMESTAMP, System.currentTimeMillis())
        val ok = Settings.Secure.putString(context.contentResolver, SETTING, json.toString())
        check(ok) { "System refused the setting" }
    }

    private fun readJson(context: Context): JSONObject =
        current(context)?.takeIf { it.isNotBlank() }
            ?.let { runCatching { JSONObject(it) }.getOrNull() }
            ?: JSONObject()
}
