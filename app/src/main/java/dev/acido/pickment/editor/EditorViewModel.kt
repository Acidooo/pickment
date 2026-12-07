package dev.acido.pickment.editor

import android.app.Application
import android.content.res.Configuration
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.materialkolor.hct.Hct
import dev.acido.pickment.color.ColorConfig
import dev.acido.pickment.color.PaletteStyle
import dev.acido.pickment.color.generateColors

class EditorViewModel(app: Application) : AndroidViewModel(app) {

    /** e.g. "v0.2.0 (2)", read from the installed package so it always matches the APK. */
    val versionLabel: String = app.packageManager.getPackageInfo(app.packageName, 0)
        .let { "v${it.versionName} (${it.longVersionCode})" }

    /** The device's current Material You seed, approximated by its accent1 tone 50. */
    val systemSeed: Int = app.getColor(android.R.color.system_accent1_500)

    private val systemDark: Boolean =
        app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    var config by mutableStateOf(ColorConfig(seed = systemSeed, dark = systemDark))
        private set

    val colors by derivedStateOf { generateColors(config) }

    val hue: Float get() = Hct.fromInt(config.seed).hue.toFloat()

    fun setSeed(argb: Int) {
        config = config.copy(seed = argb)
    }

    /** Moves the seed around the hue wheel, keeping it colorful enough to drive every style. */
    fun setHue(hue: Float) {
        val current = Hct.fromInt(config.seed)
        val chroma = maxOf(current.chroma, 48.0)
        setSeed(Hct.from(hue.toDouble(), chroma, 50.0).toInt())
    }

    fun setStyle(style: PaletteStyle) {
        config = config.copy(style = style)
    }

    fun setBackgroundSaturation(value: Float) {
        config = config.copy(backgroundSaturation = value)
    }

    fun setDark(dark: Boolean) {
        config = config.copy(dark = dark)
    }

    fun reset() {
        config = ColorConfig(seed = systemSeed, dark = config.dark)
    }
}
