package dev.acido.pickment.color

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.materialkolor.dynamiccolor.ColorSpec.SpecVersion
import com.materialkolor.dynamiccolor.DynamicScheme
import com.materialkolor.hct.Hct
import com.materialkolor.palettes.TonalPalette
import com.materialkolor.scheme.SchemeContent
import com.materialkolor.scheme.SchemeExpressive
import com.materialkolor.scheme.SchemeFruitSalad
import com.materialkolor.scheme.SchemeMonochrome
import com.materialkolor.scheme.SchemeNeutral
import com.materialkolor.scheme.SchemeRainbow
import com.materialkolor.scheme.SchemeTonalSpot
import com.materialkolor.scheme.SchemeVibrant

/**
 * The palette styles Android's own theme picker offers. [systemName] is the value Android uses for
 * `android.theme.customization.theme_style`, which step 3 will write.
 */
enum class PaletteStyle(val label: String, val systemName: String) {
    TonalSpot("Tonal spot", "TONAL_SPOT"),
    Neutral("Neutral", "SPRITZ"),
    Vibrant("Vibrant", "VIBRANT"),
    Expressive("Expressive", "EXPRESSIVE"),
    Rainbow("Rainbow", "RAINBOW"),
    FruitSalad("Fruit salad", "FRUIT_SALAD"),
    Content("Content", "CONTENT"),
    Monochrome("Monochrome", "MONOCHROMATIC"),
}

/** Everything the editor controls. */
data class ColorConfig(
    val seed: Int,
    val style: PaletteStyle = PaletteStyle.TonalSpot,
    /** Multiplier for the chroma of the neutral (background/surface) palettes. 1 = the style's default. */
    val backgroundSaturation: Float = 1f,
    val dark: Boolean = false,
)

/** A generated scheme: the Compose color scheme plus the raw tonal palettes for display. */
class GeneratedColors(
    val colorScheme: ColorScheme,
    val palettes: List<Pair<String, TonalPalette>>,
)

/** Tones Android exposes as system_accentN_* / system_neutralN_* (0, 10, 50, 100 ... 1000 → tone 100 ... 0). */
val SystemTones = listOf(100, 99, 95, 90, 80, 70, 60, 50, 40, 30, 20, 10, 0)

// Android 12–15 generate system colors with the 2021 spec, so match it for an honest preview.
private val Spec = SpecVersion.SPEC_2021

fun generateColors(config: ColorConfig): GeneratedColors {
    val source = Hct.fromInt(config.seed)
    val base = baseScheme(config.style, source, config.dark)
    val satFactor = config.backgroundSaturation.toDouble()
    val neutral = base.neutralPalette.scaledChroma(satFactor)
    val neutralVariant = base.neutralVariantPalette.scaledChroma(satFactor)

    val scheme = DynamicScheme(
        sourceColorHct = source,
        variant = base.variant,
        isDark = config.dark,
        contrastLevel = 0.0,
        specVersion = Spec,
        primaryPalette = base.primaryPalette,
        secondaryPalette = base.secondaryPalette,
        tertiaryPalette = base.tertiaryPalette,
        neutralPalette = neutral,
        neutralVariantPalette = neutralVariant,
    )

    return GeneratedColors(
        colorScheme = scheme.toColorScheme(),
        palettes = listOf(
            "Accent 1" to scheme.primaryPalette,
            "Accent 2" to scheme.secondaryPalette,
            "Accent 3" to scheme.tertiaryPalette,
            "Neutral 1" to scheme.neutralPalette,
            "Neutral 2" to scheme.neutralVariantPalette,
        ),
    )
}

private fun baseScheme(style: PaletteStyle, source: Hct, dark: Boolean): DynamicScheme = when (style) {
    PaletteStyle.TonalSpot -> SchemeTonalSpot(source, dark, 0.0, Spec)
    PaletteStyle.Neutral -> SchemeNeutral(source, dark, 0.0, Spec)
    PaletteStyle.Vibrant -> SchemeVibrant(source, dark, 0.0, Spec)
    PaletteStyle.Expressive -> SchemeExpressive(source, dark, 0.0, Spec)
    PaletteStyle.Rainbow -> SchemeRainbow(source, dark, 0.0, Spec)
    PaletteStyle.FruitSalad -> SchemeFruitSalad(source, dark, 0.0, Spec)
    PaletteStyle.Content -> SchemeContent(source, dark, 0.0, Spec)
    PaletteStyle.Monochrome -> SchemeMonochrome(source, dark, 0.0, Spec)
}

private fun TonalPalette.scaledChroma(factor: Double): TonalPalette =
    if (factor == 1.0) this else TonalPalette.fromHueAndChroma(hue, chroma * factor)

private fun Int.c() = Color(this)

private fun DynamicScheme.toColorScheme(): ColorScheme {
    val base = if (isDark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = primary.c(),
        onPrimary = onPrimary.c(),
        primaryContainer = primaryContainer.c(),
        onPrimaryContainer = onPrimaryContainer.c(),
        inversePrimary = inversePrimary.c(),
        secondary = secondary.c(),
        onSecondary = onSecondary.c(),
        secondaryContainer = secondaryContainer.c(),
        onSecondaryContainer = onSecondaryContainer.c(),
        tertiary = tertiary.c(),
        onTertiary = onTertiary.c(),
        tertiaryContainer = tertiaryContainer.c(),
        onTertiaryContainer = onTertiaryContainer.c(),
        background = background.c(),
        onBackground = onBackground.c(),
        surface = surface.c(),
        onSurface = onSurface.c(),
        surfaceVariant = surfaceVariant.c(),
        onSurfaceVariant = onSurfaceVariant.c(),
        surfaceTint = surfaceTint.c(),
        inverseSurface = inverseSurface.c(),
        inverseOnSurface = inverseOnSurface.c(),
        error = error.c(),
        onError = onError.c(),
        errorContainer = errorContainer.c(),
        onErrorContainer = onErrorContainer.c(),
        outline = outline.c(),
        outlineVariant = outlineVariant.c(),
        scrim = scrim.c(),
        surfaceBright = surfaceBright.c(),
        surfaceContainer = surfaceContainer.c(),
        surfaceContainerHigh = surfaceContainerHigh.c(),
        surfaceContainerHighest = surfaceContainerHighest.c(),
        surfaceContainerLow = surfaceContainerLow.c(),
        surfaceContainerLowest = surfaceContainerLowest.c(),
        surfaceDim = surfaceDim.c(),
    )
}
