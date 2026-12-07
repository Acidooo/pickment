package dev.acido.pickment.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** A small "fake phone" made of real Material 3 components, drawn with the current color scheme. */
@Composable
fun ComponentPreview(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    var switchOn by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(true) }
    var nav by remember { mutableStateOf(0) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Surface(Modifier.size(36.dp), shape = CircleShape, color = scheme.tertiaryContainer) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("A", color = scheme.onTertiaryContainer)
                            }
                        }
                    }
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text("Notification", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Your colors, live",
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = switchOn, onCheckedChange = { switchOn = it })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {}) { Text("Filled") }
                FilledTonalButton(onClick = {}) { Text("Tonal") }
                OutlinedButton(onClick = {}) { Text("Outlined") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text("Chip") })
                Checkbox(checked = checked, onCheckedChange = { checked = it })
                LinearProgressIndicator(progress = { 0.6f }, modifier = Modifier.weight(1f))
                SmallFloatingActionButton(onClick = {}) { Text("+") }
            }
            // A lightweight navigation bar: selected item gets the secondaryContainer pill, like the real one.
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                listOf("Home", "Search", "Settings").forEachIndexed { i, label ->
                    val selected = i == nav
                    Surface(
                        onClick = { nav = i },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) scheme.secondaryContainer else scheme.surfaceContainer,
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
