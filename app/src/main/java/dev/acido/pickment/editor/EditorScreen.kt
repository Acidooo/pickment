package dev.acido.pickment.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.materialkolor.hct.Hct
import dev.acido.pickment.color.PaletteStyle
import dev.acido.pickment.color.SystemTones
import dev.acido.pickment.system.SystemTheme
import kotlin.math.roundToInt

private val PresetSeeds = listOf(
    0xFF6750A4, 0xFF4285F4, 0xFF00897B, 0xFF0F9D58,
    0xFFF4B400, 0xFFFF6E40, 0xFFDB4437, 0xFFEC407A,
).map { it.toInt() }

/** Hue track colors, sampled in HCT so the gradient matches what the seed will become. */
private val HueTrack = Brush.horizontalGradient(
    (0..12).map { Color(Hct.from(it * 30.0, 48.0, 50.0).toInt()) },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(vm: EditorViewModel) {
    val config = vm.config
    val colors = vm.colors
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }
    }

    // The whole screen wears the generated scheme, so every control is part of the preview.
    MaterialTheme(colorScheme = colors.colorScheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Pickment")
                            Text(
                                vm.versionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    actions = { TextButton(onClick = vm::reset) { Text("Reset") } },
                )
            },
            snackbarHost = { SnackbarHost(snackbar) },
            bottomBar = {
                ApplyBar(
                    canApply = vm.canApply,
                    onApply = vm::applyToSystem,
                    onWallpaper = vm::resetToWallpaper,
                )
            },
        ) { padding ->
            Column(Modifier.padding(padding).fillMaxSize()) {
                ComponentPreview(Modifier.padding(horizontal = 16.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Section("Accent color", Scope.System) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(28.dp).clip(CircleShape).background(Color(config.seed)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "#%06X".format(config.seed and 0xFFFFFF),
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                            HueSlider(vm.hue, vm::setHue)
                            Swatches(
                                seeds = listOf(vm.systemSeed) + PresetSeeds,
                                selected = config.seed,
                                onPick = vm::setSeed,
                            )
                            Text(
                                "First swatch is your current system color.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item {
                        Section("Style", Scope.System) {
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                PaletteStyle.entries.forEach { style ->
                                    FilterChip(
                                        selected = style == config.style,
                                        onClick = { vm.setStyle(style) },
                                        label = { Text(style.label) },
                                    )
                                }
                            }
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU &&
                                config.style in Android13Styles
                            ) {
                                Hint("This style needs Android 13+. Your system will fall back to Tonal spot.")
                            }
                        }
                    }
                    item {
                        Section("Background saturation", Scope.Preview) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Slider(
                                    value = config.backgroundSaturation,
                                    onValueChange = vm::setBackgroundSaturation,
                                    valueRange = 0f..3f,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "${(config.backgroundSaturation * 100).roundToInt()}%",
                                    modifier = Modifier.width(48.dp),
                                )
                            }
                            Hint("Android's color setting has no saturation control, so this only changes the preview for now.")
                        }
                    }
                    item {
                        Row(
                            Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Dark preview", style = MaterialTheme.typography.titleMedium)
                                Hint("Preview only. The system follows its own dark theme setting.")
                            }
                            Switch(checked = config.dark, onCheckedChange = vm::setDark)
                        }
                    }
                    item {
                        Section("Generated palettes") {
                            colors.palettes.forEach { (name, palette) ->
                                Text(name, style = MaterialTheme.typography.labelLarge)
                                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))) {
                                    SystemTones.forEach { tone ->
                                        Spacer(
                                            Modifier.weight(1f).height(32.dp).background(Color(palette.tone(tone))),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

private val Android13Styles = setOf(PaletteStyle.Content, PaletteStyle.Monochrome)

/** Whether a control is written to the system on Apply or only affects the in-app preview. */
private enum class Scope(val label: String) { System("Applies system-wide"), Preview("Preview only") }

@Composable
private fun Section(title: String, scope: Scope? = null, content: @Composable () -> Unit) {
    Column(
        Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            if (scope != null) ScopeTag(scope)
        }
        content()
    }
}

@Composable
private fun ScopeTag(scope: Scope) {
    val system = scope == Scope.System
    Text(
        scope.label,
        style = MaterialTheme.typography.labelSmall,
        color = if (system) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (system) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** Apply / wallpaper buttons, or the one-time grant instructions when the permission is missing. */
@Composable
private fun ApplyBar(canApply: Boolean, onApply: () -> Unit, onWallpaper: () -> Unit) {
    Surface(tonalElevation = 3.dp) {
        Column(
            Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (canApply) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = onWallpaper, modifier = Modifier.weight(1f)) {
                        Text("Use wallpaper")
                    }
                    Button(onClick = onApply, modifier = Modifier.weight(1f)) {
                        Text("Apply to system")
                    }
                }
            } else {
                val context = LocalContext.current
                Text("Grant permission to apply system-wide", style = MaterialTheme.typography.titleSmall)
                Hint("Run this once from a computer with ADB (or without the \"adb shell\" part in Shizuku's rish), then come back:")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        SystemTheme.GRANT_COMMAND,
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(8.dp),
                    )
                    TextButton(onClick = { context.copyToClipboard(SystemTheme.GRANT_COMMAND) }) { Text("Copy") }
                }
            }
        }
    }
}

private fun Context.copyToClipboard(text: String) {
    getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText("Grant command", text))
}

@Composable
private fun HueSlider(hue: Float, onHue: (Float) -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(16.dp)
                .clip(CircleShape)
                .background(HueTrack),
        )
        Slider(
            value = hue,
            onValueChange = onHue,
            valueRange = 0f..359.9f,
            colors = SliderDefaults.colors(
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
        )
    }
}

@Composable
private fun Swatches(seeds: List<Int>, selected: Int, onPick: (Int) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        seeds.forEach { seed ->
            val isSelected = seed == selected
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .then(
                        if (isSelected) {
                            Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        } else {
                            Modifier
                        },
                    )
                    .padding(if (isSelected) 5.dp else 0.dp)
                    .clip(CircleShape)
                    .background(Color(seed))
                    .clickable { onPick(seed) },
            )
        }
    }
}
