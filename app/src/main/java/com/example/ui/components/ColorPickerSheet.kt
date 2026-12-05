package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.toArgbLong
import com.example.model.toComposeColor
import android.graphics.Color as AndroidColor

val CURATED_AESTHETIC_SWATCHES = listOf(
    0xFFFFFFFF, 0xFFFCF9F7, 0xFFF4ECFA, 0xFFFDEEF4,
    0xFFE9D8F7, 0xFFD9B8F5, 0xFFA274C4, 0xFF6A418C,
    0xFFFFD6E3, 0xFFF5A9C4, 0xFFD97298, 0xFF963B5E,
    0xFFF6EFE6, 0xFFE5D4C0, 0xFFC29B74, 0xFF6B523E,
    0xFFE8F5EE, 0xFF92C2A0, 0xFFE5F0FF, 0xFF7B9CE8,
    0xFF2B2038, 0xFF191424, 0xFF111116, 0xFF49E8FF,
    0xFFFF52C6, 0xFF53F29B, 0xFFD4AD7E, 0xFF9C2548,
)

@Composable
fun ColorSwatchRowItem(
    label: String,
    colorLong: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("color_row_${label.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = String.format("#%06X", (colorLong and 0xFFFFFFL)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(colorLong.toComposeColor())
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AestheticColorPickerSheet(
    title: String,
    initialColor: Long,
    onColorSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val startCompose = remember(initialColor) { initialColor.toComposeColor() }
    val initialHsv = remember(initialColor) {
        FloatArray(3).also { hsv ->
            AndroidColor.colorToHSV(startCompose.toArgb(), hsv)
        }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialColor) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialColor) { mutableFloatStateOf(initialHsv[2]) }
    var alpha by remember(initialColor) { mutableFloatStateOf(startCompose.alpha) }
    var hexInput by remember(initialColor) {
        mutableStateOf(String.format("#%06X", (initialColor and 0xFFFFFFL)))
    }

    fun currentColor(): Color {
        val rgb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, value))
        return Color(rgb).copy(alpha = alpha)
    }

    fun syncFromColorLong(colorLong: Long) {
        val c = colorLong.toComposeColor()
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(c.toArgb(), hsv)
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
        alpha = c.alpha
        hexInput = String.format("#%06X", (colorLong and 0xFFFFFFL))
        onColorSelected(colorLong)
    }

    val liveColor = currentColor()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(liveColor)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = String.format("#%08X", liveColor.toArgbLong()),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Done")
                }
            }

            // Hue Spectrum Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Hue", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Red,
                                    Color.Yellow,
                                    Color.Green,
                                    Color.Cyan,
                                    Color.Blue,
                                    Color.Magenta,
                                    Color.Red,
                                ),
                            ),
                        ),
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        val updated = currentColor().toArgbLong()
                        hexInput = String.format("#%06X", (updated and 0xFFFFFFL))
                        onColorSelected(updated)
                    },
                    valueRange = 0f..360f,
                )
            }

            // Saturation & Brightness side-by-side sliders
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Saturation", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            val updated = currentColor().toArgbLong()
                            hexInput = String.format("#%06X", (updated and 0xFFFFFFL))
                            onColorSelected(updated)
                        },
                        valueRange = 0f..1f,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lightness", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(
                        value = value,
                        onValueChange = {
                            value = it
                            val updated = currentColor().toArgbLong()
                            hexInput = String.format("#%06X", (updated and 0xFFFFFFL))
                            onColorSelected(updated)
                        },
                        valueRange = 0.04f..1f,
                    )
                }
            }

            // Opacity Slider
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Opacity", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${(alpha * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = alpha,
                    onValueChange = {
                        alpha = it
                        onColorSelected(currentColor().toArgbLong())
                    },
                    valueRange = 0.15f..1f,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary),
                )
            }

            // Hex Input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { text ->
                        hexInput = text.take(9)
                        val clean = text.trim().removePrefix("#")
                        if (clean.length == 6 || clean.length == 8) {
                            runCatching {
                                val parsed = if (clean.length == 6) {
                                    0xFF000000L or clean.toLong(16)
                                } else {
                                    clean.toLong(16)
                                }
                                syncFromColorLong(parsed)
                            }
                        }
                    },
                    label = { Text("Hex Color") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Apply")
                }
            }

            // Curated Aesthetic Palette Swatches
            Text(
                text = "Curated Aesthetic Swatches",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CURATED_AESTHETIC_SWATCHES.forEach { swatch ->
                    val isSelected = (swatch and 0xFFFFFFL) == (liveColor.toArgbLong() and 0xFFFFFFL)
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(swatch.toComposeColor())
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape,
                            )
                            .clickable { syncFromColorLong(swatch) },
                    )
                }
            }
        }
    }
}
