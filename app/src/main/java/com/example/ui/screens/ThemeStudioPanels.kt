package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KeyShapeStyle
import com.example.model.KeyVisualOverride
import com.example.model.KeyboardBackgroundType
import com.example.model.KeyboardTheme
import com.example.model.KeypressAnimationStyle
import com.example.model.PopupAnimationStyle
import com.example.model.PopupShapeStyle
import com.example.model.PresetArtwork
import com.example.model.ThemeCategory
import com.example.ui.components.ColorSwatchRowItem
import com.example.ui.theme.KeyboardFontOption
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioBackgroundPanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onPickColor: (title: String, initial: Long, onSelected: (Long) -> Unit) -> Unit,
    onLaunchPhotoPicker: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Theme Identity
        OutlinedTextField(
            value = draft.name,
            onValueChange = { value -> onUpdate { it.copy(name = value.take(36)) } },
            label = { Text("Theme Name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("studio_theme_name_input"),
        )

        StudioSectionLabel("Category")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ThemeCategory.entries, key = { it.name }) { cat ->
                val selected = draft.primaryCategory == cat
                FilterChip(
                    selected = selected,
                    onClick = { onUpdate { it.copy(category = cat.name) } },
                    label = { Text(cat.displayName) },
                    shape = RoundedCornerShape(50),
                )
            }
        }

        StudioSectionLabel("Background Style")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KeyboardBackgroundType.entries.forEach { bgType ->
                val selected = draft.bgTypeEnum == bgType
                FilterChip(
                    selected = selected,
                    onClick = {
                        onUpdate { current ->
                            val presetId = if (bgType == KeyboardBackgroundType.PRESET_IMAGE && current.backgroundPresetId == null) {
                                PresetArtwork.LAVENDER_GLASS.id
                            } else {
                                current.backgroundPresetId
                            }
                            current.copy(
                                backgroundType = bgType.name,
                                backgroundPresetId = presetId,
                            )
                        }
                    },
                    label = { Text(bgType.label) },
                    shape = RoundedCornerShape(50),
                )
            }
        }

        when (draft.bgTypeEnum) {
            KeyboardBackgroundType.SOLID, KeyboardBackgroundType.TRANSPARENT -> {
                ColorSwatchRowItem(
                    label = "Backdrop Color",
                    colorLong = draft.backgroundColor,
                    onClick = {
                        onPickColor("Backdrop Color", draft.backgroundColor) { color ->
                            onUpdate { it.copy(backgroundColor = color) }
                        }
                    },
                )
            }
            KeyboardBackgroundType.GRADIENT -> {
                ColorSwatchRowItem(
                    label = "Gradient Start",
                    colorLong = draft.backgroundColor,
                    onClick = {
                        onPickColor("Gradient Start", draft.backgroundColor) { color ->
                            onUpdate { it.copy(backgroundColor = color) }
                        }
                    },
                )
                ColorSwatchRowItem(
                    label = "Gradient End",
                    colorLong = draft.backgroundGradientEnd,
                    onClick = {
                        onPickColor("Gradient End", draft.backgroundGradientEnd) { color ->
                            onUpdate { it.copy(backgroundGradientEnd = color) }
                        }
                    },
                )
            }
            KeyboardBackgroundType.PRESET_IMAGE -> {
                StudioSectionLabel("Editorial Art Backdrops")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(PresetArtwork.entries, key = { it.id }) { art ->
                        val selected = draft.backgroundPresetId == art.id
                        Box(
                            modifier = Modifier
                                .size(width = 112.dp, height = 74.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clickable {
                                    onUpdate {
                                        it.copy(
                                            backgroundType = KeyboardBackgroundType.PRESET_IMAGE.name,
                                            backgroundPresetId = art.id,
                                        )
                                    }
                                },
                        ) {
                            Image(
                                painter = painterResource(id = art.drawableRes),
                                contentDescription = art.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.42f))
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = art.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
            KeyboardBackgroundType.CUSTOM_IMAGE -> {
                OutlinedButton(
                    onClick = onLaunchPhotoPicker,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("upload_background_photo_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (draft.backgroundImageUri.isNullOrBlank()) {
                            "Choose Background Photo"
                        } else {
                            "Change Background Photo"
                        },
                    )
                }
            }
        }

        StudioSliderRow(
            label = "Keyboard Transparency / Opacity",
            valueText = "${(draft.backgroundOpacity * 100).roundToInt()}%",
            value = draft.backgroundOpacity,
            valueRange = 0.18f..1f,
            onValueChange = { v -> onUpdate { it.copy(backgroundOpacity = v) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioKeysStylePanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onPickColor: (title: String, initial: Long, onSelected: (Long) -> Unit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ColorSwatchRowItem(
            label = "Key Background",
            colorLong = draft.keyBackgroundColor,
            onClick = {
                onPickColor("Key Background", draft.keyBackgroundColor) { c ->
                    onUpdate { it.copy(keyBackgroundColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Key Text Color",
            colorLong = draft.keyTextColor,
            onClick = {
                onPickColor("Key Text Color", draft.keyTextColor) { c ->
                    onUpdate { it.copy(keyTextColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Pressed Key Color",
            colorLong = draft.keyPressedBackgroundColor,
            onClick = {
                onPickColor("Pressed Key Color", draft.keyPressedBackgroundColor) { c ->
                    onUpdate { it.copy(keyPressedBackgroundColor = c) }
                }
            },
        )

        StudioSliderRow(
            label = "Keycap Opacity",
            valueText = "${(draft.keyOpacity * 100).roundToInt()}%",
            value = draft.keyOpacity,
            valueRange = 0.30f..1f,
            onValueChange = { v -> onUpdate { it.copy(keyOpacity = v) } },
        )

        StudioSectionLabel("Key Shape")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KeyShapeStyle.entries.forEach { shape ->
                val selected = draft.keyShapeEnum == shape
                FilterChip(
                    selected = selected,
                    onClick = { onUpdate { it.copy(keyShape = shape.name) } },
                    label = { Text(shape.label) },
                    shape = RoundedCornerShape(50),
                )
            }
        }

        StudioSliderRow(
            label = "Corner Roundness",
            valueText = "${draft.keyCornerRadiusDp.roundToInt()} dp",
            value = draft.keyCornerRadiusDp,
            valueRange = 0f..22f,
            onValueChange = { v -> onUpdate { it.copy(keyCornerRadiusDp = v) } },
        )

        StudioSliderRow(
            label = "Border Thickness",
            valueText = String.format("%.1f dp", draft.keyBorderWidthDp),
            value = draft.keyBorderWidthDp,
            valueRange = 0f..2.5f,
            onValueChange = { v -> onUpdate { it.copy(keyBorderWidthDp = v) } },
        )

        ColorSwatchRowItem(
            label = "Key Border Color",
            colorLong = draft.keyBorderColor,
            onClick = {
                onPickColor("Key Border Color", draft.keyBorderColor) { c ->
                    onUpdate { it.copy(keyBorderColor = c) }
                }
            },
        )
    }
}

@Composable
fun StudioSpecialKeysPanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onPickColor: (title: String, initial: Long, onSelected: (Long) -> Unit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSectionLabel("Spacebar")
        OutlinedTextField(
            value = draft.spacebarLabel,
            onValueChange = { text -> onUpdate { it.copy(spacebarLabel = text.take(20)) } },
            label = { Text("Spacebar Caption") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        ColorSwatchRowItem(
            label = "Spacebar Background",
            colorLong = draft.spacebarBgColor,
            onClick = {
                onPickColor("Spacebar Background", draft.spacebarBgColor) { c ->
                    onUpdate { it.copy(spacebarBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Spacebar Text",
            colorLong = draft.spacebarTextColor,
            onClick = {
                onPickColor("Spacebar Text", draft.spacebarTextColor) { c ->
                    onUpdate { it.copy(spacebarTextColor = c) }
                }
            },
        )

        StudioSectionLabel("Enter Button")
        ColorSwatchRowItem(
            label = "Enter Background",
            colorLong = draft.enterBgColor,
            onClick = {
                onPickColor("Enter Background", draft.enterBgColor) { c ->
                    onUpdate { it.copy(enterBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Enter Icon Color",
            colorLong = draft.enterTextColor,
            onClick = {
                onPickColor("Enter Icon Color", draft.enterTextColor) { c ->
                    onUpdate { it.copy(enterTextColor = c) }
                }
            },
        )

        StudioSectionLabel("Shift & Backspace")
        ColorSwatchRowItem(
            label = "Shift Background",
            colorLong = draft.shiftBgColor,
            onClick = {
                onPickColor("Shift Background", draft.shiftBgColor) { c ->
                    onUpdate { it.copy(shiftBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Shift Icon Color",
            colorLong = draft.shiftTextColor,
            onClick = {
                onPickColor("Shift Icon Color", draft.shiftTextColor) { c ->
                    onUpdate { it.copy(shiftTextColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Backspace Background",
            colorLong = draft.backspaceBgColor,
            onClick = {
                onPickColor("Backspace Background", draft.backspaceBgColor) { c ->
                    onUpdate { it.copy(backspaceBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Backspace Icon Color",
            colorLong = draft.backspaceTextColor,
            onClick = {
                onPickColor("Backspace Icon Color", draft.backspaceTextColor) { c ->
                    onUpdate { it.copy(backspaceTextColor = c) }
                }
            },
        )

        StudioSectionLabel("Emoji & Toolbar")
        ColorSwatchRowItem(
            label = "Emoji Background",
            colorLong = draft.emojiBgColor,
            onClick = {
                onPickColor("Emoji Background", draft.emojiBgColor) { c ->
                    onUpdate { it.copy(emojiBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Emoji Icon Color",
            colorLong = draft.emojiTextColor,
            onClick = {
                onPickColor("Emoji Icon Color", draft.emojiTextColor) { c ->
                    onUpdate { it.copy(emojiTextColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Toolbar Strip Background",
            colorLong = draft.toolbarBgColor,
            onClick = {
                onPickColor("Toolbar Background", draft.toolbarBgColor) { c ->
                    onUpdate { it.copy(toolbarBgColor = c) }
                }
            },
        )
        ColorSwatchRowItem(
            label = "Toolbar Buttons Color",
            colorLong = draft.toolbarIconColor,
            onClick = {
                onPickColor("Toolbar Icons", draft.toolbarIconColor) { c ->
                    onUpdate { it.copy(toolbarIconColor = c) }
                }
            },
        )
    }
}

@Composable
fun StudioTypographyPanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioSectionLabel("Font Family")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyboardFontOption.entries.forEach { option ->
                val selected = draft.fontFamilyId == option.id
                Surface(
                    onClick = { onUpdate { it.copy(fontFamilyId = option.id) } },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = option.displayName,
                                fontFamily = option.fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${option.vibeLabel} · Aa Bb Qwerty 123",
                                fontFamily = option.fontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Selected font",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        StudioSliderRow(
            label = "Font Weight",
            valueText = when {
                draft.fontWeightLevel <= 350 -> "Light"
                draft.fontWeightLevel <= 450 -> "Regular"
                draft.fontWeightLevel <= 550 -> "Medium"
                draft.fontWeightLevel <= 650 -> "SemiBold"
                draft.fontWeightLevel <= 750 -> "Bold"
                else -> "ExtraBold"
            },
            value = draft.fontWeightLevel.toFloat(),
            valueRange = 300f..800f,
            steps = 4,
            onValueChange = { v -> onUpdate { it.copy(fontWeightLevel = v.roundToInt()) } },
        )

        StudioSliderRow(
            label = "Font Size",
            valueText = "${draft.fontSizeSp.roundToInt()} sp",
            value = draft.fontSizeSp,
            valueRange = 12f..21f,
            onValueChange = { v -> onUpdate { it.copy(fontSizeSp = v) } },
        )
    }
}

@Composable
fun StudioLayoutPanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StudioSliderRow(
            label = "Key Height",
            valueText = "${draft.keyHeightDp.roundToInt()} dp",
            value = draft.keyHeightDp,
            valueRange = 36f..54f,
            onValueChange = { v -> onUpdate { it.copy(keyHeightDp = v) } },
        )
        StudioSliderRow(
            label = "Key Width Fill",
            valueText = "${(draft.keyWidthScale * 100).roundToInt()}%",
            value = draft.keyWidthScale,
            valueRange = 0.85f..1.02f,
            onValueChange = { v -> onUpdate { it.copy(keyWidthScale = v) } },
        )
        StudioSliderRow(
            label = "Horizontal Key Spacing",
            valueText = String.format("%.1f dp", draft.keyHorizontalGapDp),
            value = draft.keyHorizontalGapDp,
            valueRange = 2f..8.5f,
            onValueChange = { v -> onUpdate { it.copy(keyHorizontalGapDp = v) } },
        )
        StudioSliderRow(
            label = "Vertical Row Spacing",
            valueText = String.format("%.1f dp", draft.keyVerticalGapDp),
            value = draft.keyVerticalGapDp,
            valueRange = 3f..11f,
            onValueChange = { v -> onUpdate { it.copy(keyVerticalGapDp = v) } },
        )
        StudioSliderRow(
            label = "Overall Keyboard Height",
            valueText = "${(draft.keyboardHeightScale * 100).roundToInt()}%",
            value = draft.keyboardHeightScale,
            valueRange = 0.84f..1.18f,
            onValueChange = { v -> onUpdate { it.copy(keyboardHeightScale = v) } },
        )
        StudioSliderRow(
            label = "Overall Keyboard Width",
            valueText = "${(draft.keyboardWidthFraction * 100).roundToInt()}%",
            value = draft.keyboardWidthFraction,
            valueRange = 0.86f..1.0f,
            onValueChange = { v -> onUpdate { it.copy(keyboardWidthFraction = v) } },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioEffectsPanel(
    draft: KeyboardTheme,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onPickColor: (title: String, initial: Long, onSelected: (Long) -> Unit) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        StudioSectionLabel("Keypress Animation")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KeypressAnimationStyle.entries.forEach { style ->
                val selected = draft.keypressAnimationEnum == style
                FilterChip(
                    selected = selected,
                    onClick = { onUpdate { it.copy(keypressAnimation = style.name) } },
                    label = { Text(style.label) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        StudioSectionLabel("Keypress Popup")
        StudioToggleRow(
            title = "Show Key Preview Popup",
            subtitle = "Floating bubble above tapped letter keys",
            checked = draft.popupEnabled,
            onCheckedChange = { enabled -> onUpdate { it.copy(popupEnabled = enabled) } },
        )

        if (draft.popupEnabled) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PopupShapeStyle.entries.forEach { shape ->
                    FilterChip(
                        selected = draft.popupShapeEnum == shape,
                        onClick = { onUpdate { it.copy(popupShape = shape.name) } },
                        label = { Text(shape.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
            StudioSectionLabel("Popup Animation")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PopupAnimationStyle.entries.forEach { anim ->
                    FilterChip(
                        selected = draft.popupAnimationEnum == anim,
                        onClick = { onUpdate { it.copy(popupAnimation = anim.name) } },
                        label = { Text(anim.label) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
            ColorSwatchRowItem(
                label = "Popup Background",
                colorLong = draft.popupBgColor,
                onClick = {
                    onPickColor("Popup Background", draft.popupBgColor) { c ->
                        onUpdate { it.copy(popupBgColor = c) }
                    }
                },
            )
            ColorSwatchRowItem(
                label = "Popup Letter Color",
                colorLong = draft.popupTextColor,
                onClick = {
                    onPickColor("Popup Letter Color", draft.popupTextColor) { c ->
                        onUpdate { it.copy(popupTextColor = c) }
                    }
                },
            )
        }

        StudioSectionLabel("Shadows & Luminous Glow")
        StudioSliderRow(
            label = "Key Shadow Elevation",
            valueText = String.format("%.1f dp", draft.keyShadowElevationDp),
            value = draft.keyShadowElevationDp,
            valueRange = 0f..9f,
            onValueChange = { v -> onUpdate { it.copy(keyShadowElevationDp = v) } },
        )
        StudioToggleRow(
            title = "Key Glow Halo",
            subtitle = "Soft neon or pastel luminescence behind keys",
            checked = draft.keyGlowEnabled,
            onCheckedChange = { enabled -> onUpdate { it.copy(keyGlowEnabled = enabled) } },
        )
        if (draft.keyGlowEnabled) {
            ColorSwatchRowItem(
                label = "Glow Color",
                colorLong = draft.keyGlowColor,
                onClick = {
                    onPickColor("Glow Color", draft.keyGlowColor) { c ->
                        onUpdate { it.copy(keyGlowColor = c) }
                    }
                },
            )
            StudioSliderRow(
                label = "Glow Spread Radius",
                valueText = "${draft.keyGlowRadiusDp.roundToInt()} dp",
                value = draft.keyGlowRadiusDp,
                valueRange = 3f..18f,
                onValueChange = { v -> onUpdate { it.copy(keyGlowRadiusDp = v) } },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioIndividualKeyPanel(
    draft: KeyboardTheme,
    selectedKeyId: String?,
    onSelectKeyId: (String) -> Unit,
    onUpdate: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onPickColor: (title: String, initial: Long, onSelected: (Long) -> Unit) -> Unit,
) {
    val activeKey = selectedKeyId ?: "Q"
    val existing = draft.keyOverrides[activeKey]
    val effectiveBg = existing?.backgroundColor ?: draft.keyBackgroundColor
    val effectiveText = existing?.textColor ?: draft.keyTextColor

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Editing Key: \"$activeKey\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "Tap any key on the live keyboard above to paint it individually.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                }
                if (existing != null) {
                    TextButton(
                        onClick = {
                            onUpdate { it.copy(keyOverrides = it.keyOverrides - activeKey) }
                        },
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset")
                    }
                }
            }
        }

        ColorSwatchRowItem(
            label = "Key \"$activeKey\" Background",
            colorLong = effectiveBg,
            onClick = {
                onPickColor("Key $activeKey Background", effectiveBg) { c ->
                    onUpdate { current ->
                        val prev = current.keyOverrides[activeKey]
                        val updated = KeyVisualOverride(
                            backgroundColor = c,
                            textColor = prev?.textColor ?: current.keyTextColor,
                        )
                        current.copy(keyOverrides = current.keyOverrides + (activeKey to updated))
                    }
                }
            },
        )

        ColorSwatchRowItem(
            label = "Key \"$activeKey\" Text Color",
            colorLong = effectiveText,
            onClick = {
                onPickColor("Key $activeKey Text", effectiveText) { c ->
                    onUpdate { current ->
                        val prev = current.keyOverrides[activeKey]
                        val updated = KeyVisualOverride(
                            backgroundColor = prev?.backgroundColor ?: current.keyBackgroundColor,
                            textColor = c,
                        )
                        current.copy(keyOverrides = current.keyOverrides + (activeKey to updated))
                    }
                }
            },
        )

        if (draft.keyOverrides.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StudioSectionLabel("Customized Keys (${draft.keyOverrides.size})")
                TextButton(onClick = { onUpdate { it.copy(keyOverrides = emptyMap()) } }) {
                    Text("Clear All")
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                draft.keyOverrides.keys.forEach { keyId ->
                    FilterChip(
                        selected = keyId == activeKey,
                        onClick = { onSelectKeyId(keyId) },
                        label = { Text(keyId) },
                        shape = RoundedCornerShape(50),
                    )
                }
            }
        }
    }
}

@Composable
fun StudioSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    steps: Int = 0,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
            )
        }
    }
}

@Composable
fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
