package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardCapslock
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.model.KeyShapeStyle
import com.example.model.KeyboardBackgroundType
import com.example.model.KeyboardTheme
import com.example.model.KeypressAnimationStyle
import com.example.model.PopupAnimationStyle
import com.example.model.PopupShapeStyle
import com.example.model.PresetArtwork
import com.example.model.SpecialKeyType
import com.example.model.toComposeColor
import com.example.ui.theme.KeyboardFontOption
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

private val ROW_1_ALPHA = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P")
private val ROW_2_ALPHA = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L")
private val ROW_3_ALPHA = listOf("Z", "X", "C", "V", "B", "N", "M")

private val ROW_1_NUM = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val ROW_2_NUM = listOf("@", "#", "$", "_", "&", "-", "+", "(", ")")
private val ROW_3_NUM = listOf("*", "\"", "'", ":", ";", "!", "?")

private val EMOJI_STRIP = listOf("✨", "🎀", "🌸", "💜", "🫧", "🦋", "🤍", "🌙", "🍓", "💫")

@Composable
fun LiveKeyboardPreview(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier,
    showTypingBar: Boolean = true,
    compactMode: Boolean = false,
    selectableKeyMode: Boolean = false,
    selectedKeyId: String? = null,
    onSelectKeyId: ((String) -> Unit)? = null,
    onKeyFeedback: (SpecialKeyType) -> Unit = {},
    onToolbarCustomizeClick: (() -> Unit)? = null,
    onToolbarSoundClick: (() -> Unit)? = null,
) {
    var typedText by remember { mutableStateOf("") }
    var isUpperCase by remember { mutableStateOf(false) }
    var isNumbersMode by remember { mutableStateOf(false) }
    var showEmojiTray by remember { mutableStateOf(false) }
    var activePopupKey by remember { mutableStateOf<String?>(null) }
    var activePopupDisplay by remember { mutableStateOf("") }
    var popupTriggerCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(popupTriggerCounter) {
        if (popupTriggerCounter > 0) {
            delay(260L)
            activePopupKey = null
        }
    }

    val fontOption = remember(theme.fontFamilyId) { KeyboardFontOption.fromId(theme.fontFamilyId) }
    val fontWeight = remember(theme.fontWeightLevel) {
        when {
            theme.fontWeightLevel <= 350 -> FontWeight.Light
            theme.fontWeightLevel <= 450 -> FontWeight.Normal
            theme.fontWeightLevel <= 550 -> FontWeight.Medium
            theme.fontWeightLevel <= 650 -> FontWeight.SemiBold
            theme.fontWeightLevel <= 750 -> FontWeight.Bold
            else -> FontWeight.ExtraBold
        }
    }

    val heightMultiplier = if (compactMode) 0.84f else theme.keyboardHeightScale.coerceIn(0.82f, 1.2f)
    val keyHeight = (theme.keyHeightDp.coerceIn(34f, 56f) * heightMultiplier).dp
    val hGap = theme.keyHorizontalGapDp.coerceIn(2f, 9f).dp
    val vGap = (theme.keyVerticalGapDp.coerceIn(3f, 12f) * heightMultiplier).dp
    val widthFraction = theme.keyboardWidthFraction.coerceIn(0.84f, 1f)
    val keyFontSize = (theme.fontSizeSp.coerceIn(11f, 22f) * (if (compactMode) 0.9f else 1f)).sp

    fun handleKeyTap(keyId: String, display: String, keyType: SpecialKeyType, onAction: () -> Unit) {
        onKeyFeedback(keyType)
        if (selectableKeyMode && onSelectKeyId != null) {
            onSelectKeyId(keyId)
        }
        if (theme.popupEnabled && keyType == SpecialKeyType.LETTER) {
            activePopupKey = keyId
            activePopupDisplay = display
            popupTriggerCounter++
        }
        onAction()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_keyboard_preview"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showTypingBar) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(widthFraction)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (typedText.isEmpty()) "Tap keys below to test vibe, animation & sound…" else typedText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = fontOption.fontFamily,
                            fontWeight = fontWeight,
                        ),
                        color = if (typedText.isEmpty()) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (typedText.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear preview text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { typedText = "" },
                        )
                    }
                }
            }
        }

        // Keyboard Chassis
        Box(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(24.dp),
                ),
        ) {
            // Background Layer
            KeyboardBackgroundLayer(
                theme = theme,
                modifier = Modifier.matchParentSize(),
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 6.dp,
                        vertical = (8f * heightMultiplier).dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(vGap),
            ) {
                // Toolbar Row
                KeyboardToolbarRow(
                    theme = theme,
                    showEmojiTray = showEmojiTray,
                    onEmojiToggle = {
                        onKeyFeedback(SpecialKeyType.TOOLBAR)
                        showEmojiTray = !showEmojiTray
                    },
                    onPasteClick = {
                        onKeyFeedback(SpecialKeyType.TOOLBAR)
                        typedText += "✨ "
                    },
                    onCustomizeClick = {
                        onKeyFeedback(SpecialKeyType.TOOLBAR)
                        onToolbarCustomizeClick?.invoke()
                    },
                    onSoundClick = {
                        onKeyFeedback(SpecialKeyType.TOOLBAR)
                        onToolbarSoundClick?.invoke()
                    },
                )

                // Quick Emoji Strip when toggled
                AnimatedVisibility(visible = showEmojiTray) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        EMOJI_STRIP.forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onKeyFeedback(SpecialKeyType.EMOJI)
                                        typedText += emoji
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }

                // Row 1
                val row1 = if (isNumbersMode) ROW_1_NUM else ROW_1_ALPHA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(hGap),
                ) {
                    row1.forEach { rawKey ->
                        val display = if (!isNumbersMode && !isUpperCase) rawKey.lowercase() else rawKey
                        KeyCap(
                            keyId = rawKey,
                            label = display,
                            theme = theme,
                            fontOption = fontOption,
                            fontWeight = fontWeight,
                            fontSize = keyFontSize,
                            keyHeight = keyHeight,
                            isSelected = selectableKeyMode && selectedKeyId == rawKey,
                            showPopup = activePopupKey == rawKey && theme.popupEnabled,
                            popupText = activePopupDisplay,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                handleKeyTap(rawKey, display, SpecialKeyType.LETTER) {
                                    typedText += display
                                }
                            },
                        )
                    }
                }

                // Row 2
                val row2 = if (isNumbersMode) ROW_2_NUM else ROW_2_ALPHA
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(hGap),
                ) {
                    row2.forEach { rawKey ->
                        val display = if (!isNumbersMode && !isUpperCase) rawKey.lowercase() else rawKey
                        KeyCap(
                            keyId = rawKey,
                            label = display,
                            theme = theme,
                            fontOption = fontOption,
                            fontWeight = fontWeight,
                            fontSize = keyFontSize,
                            keyHeight = keyHeight,
                            isSelected = selectableKeyMode && selectedKeyId == rawKey,
                            showPopup = activePopupKey == rawKey && theme.popupEnabled,
                            popupText = activePopupDisplay,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                handleKeyTap(rawKey, display, SpecialKeyType.LETTER) {
                                    typedText += display
                                }
                            },
                        )
                    }
                }

                // Row 3: Shift + Letters + Backspace
                val row3 = if (isNumbersMode) ROW_3_NUM else ROW_3_ALPHA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(hGap),
                ) {
                    SpecialKeyCap(
                        keyId = "SHIFT",
                        icon = Icons.Rounded.KeyboardCapslock,
                        contentDescription = "Shift",
                        bgColor = theme.keyOverrides["SHIFT"]?.backgroundColor?.toComposeColor()
                            ?: theme.shiftBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["SHIFT"]?.textColor?.toComposeColor()
                            ?: theme.shiftTextColor.toComposeColor(),
                        theme = theme,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "SHIFT",
                        isActiveToggle = isUpperCase,
                        modifier = Modifier.weight(1.42f),
                        onClick = {
                            handleKeyTap("SHIFT", "⇧", SpecialKeyType.SHIFT) {
                                isUpperCase = !isUpperCase
                            }
                        },
                    )

                    row3.forEach { rawKey ->
                        val display = if (!isNumbersMode && !isUpperCase) rawKey.lowercase() else rawKey
                        KeyCap(
                            keyId = rawKey,
                            label = display,
                            theme = theme,
                            fontOption = fontOption,
                            fontWeight = fontWeight,
                            fontSize = keyFontSize,
                            keyHeight = keyHeight,
                            isSelected = selectableKeyMode && selectedKeyId == rawKey,
                            showPopup = activePopupKey == rawKey && theme.popupEnabled,
                            popupText = activePopupDisplay,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                handleKeyTap(rawKey, display, SpecialKeyType.LETTER) {
                                    typedText += display
                                }
                            },
                        )
                    }

                    SpecialKeyCap(
                        keyId = "BACKSPACE",
                        icon = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Backspace",
                        bgColor = theme.keyOverrides["BACKSPACE"]?.backgroundColor?.toComposeColor()
                            ?: theme.backspaceBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["BACKSPACE"]?.textColor?.toComposeColor()
                            ?: theme.backspaceTextColor.toComposeColor(),
                        theme = theme,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "BACKSPACE",
                        modifier = Modifier.weight(1.42f),
                        onClick = {
                            handleKeyTap("BACKSPACE", "⌫", SpecialKeyType.BACKSPACE) {
                                if (typedText.isNotEmpty()) {
                                    typedText = typedText.dropLast(1)
                                }
                            }
                        },
                    )
                }

                // Row 4: 123 + Emoji + Spacebar + Enter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(hGap),
                ) {
                    SpecialKeyCap(
                        keyId = "NUM",
                        label = if (isNumbersMode) "ABC" else "123",
                        contentDescription = "Toggle numbers",
                        bgColor = theme.keyOverrides["NUM"]?.backgroundColor?.toComposeColor()
                            ?: theme.shiftBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["NUM"]?.textColor?.toComposeColor()
                            ?: theme.shiftTextColor.toComposeColor(),
                        theme = theme,
                        fontOption = fontOption,
                        fontWeight = fontWeight,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "NUM",
                        modifier = Modifier.weight(1.45f),
                        onClick = {
                            handleKeyTap("NUM", "123", SpecialKeyType.SHIFT) {
                                isNumbersMode = !isNumbersMode
                            }
                        },
                    )

                    SpecialKeyCap(
                        keyId = "EMOJI",
                        icon = Icons.Rounded.SentimentSatisfiedAlt,
                        contentDescription = "Emoji",
                        bgColor = theme.keyOverrides["EMOJI"]?.backgroundColor?.toComposeColor()
                            ?: theme.emojiBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["EMOJI"]?.textColor?.toComposeColor()
                            ?: theme.emojiTextColor.toComposeColor(),
                        theme = theme,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "EMOJI",
                        isActiveToggle = showEmojiTray,
                        modifier = Modifier.weight(1.15f),
                        onClick = {
                            handleKeyTap("EMOJI", "☺", SpecialKeyType.EMOJI) {
                                showEmojiTray = !showEmojiTray
                            }
                        },
                    )

                    SpecialKeyCap(
                        keyId = "SPACE",
                        label = theme.spacebarLabel.ifBlank { "space" },
                        contentDescription = "Spacebar",
                        bgColor = theme.keyOverrides["SPACE"]?.backgroundColor?.toComposeColor()
                            ?: theme.spacebarBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["SPACE"]?.textColor?.toComposeColor()
                            ?: theme.spacebarTextColor.toComposeColor(),
                        theme = theme,
                        fontOption = fontOption,
                        fontWeight = fontWeight,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "SPACE",
                        modifier = Modifier.weight(4.3f),
                        onClick = {
                            handleKeyTap("SPACE", " ", SpecialKeyType.SPACEBAR) {
                                typedText += " "
                            }
                        },
                    )

                    SpecialKeyCap(
                        keyId = "ENTER",
                        icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
                        contentDescription = "Enter",
                        bgColor = theme.keyOverrides["ENTER"]?.backgroundColor?.toComposeColor()
                            ?: theme.enterBgColor.toComposeColor(),
                        fgColor = theme.keyOverrides["ENTER"]?.textColor?.toComposeColor()
                            ?: theme.enterTextColor.toComposeColor(),
                        theme = theme,
                        keyHeight = keyHeight,
                        isSelected = selectableKeyMode && selectedKeyId == "ENTER",
                        modifier = Modifier.weight(1.85f),
                        onClick = {
                            handleKeyTap("ENTER", "↵", SpecialKeyType.ENTER) {
                                typedText = if (typedText.isEmpty()) "Aesthetic Keys ✨" else ""
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun KeyboardBackgroundLayer(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier,
) {
    val opacity = theme.backgroundOpacity.coerceIn(0.15f, 1f)
    val startColor = theme.backgroundColor.toComposeColor()
    val endColor = theme.backgroundGradientEnd.toComposeColor()

    Box(modifier = modifier) {
        when (theme.bgTypeEnum) {
            KeyboardBackgroundType.SOLID -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(startColor.copy(alpha = opacity)),
                )
            }
            KeyboardBackgroundType.GRADIENT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    startColor.copy(alpha = opacity),
                                    endColor.copy(alpha = opacity),
                                ),
                            ),
                        ),
                )
            }
            KeyboardBackgroundType.PRESET_IMAGE -> {
                val preset = PresetArtwork.fromId(theme.backgroundPresetId)
                if (preset != null) {
                    Image(
                        painter = painterResource(id = preset.drawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = opacity,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(startColor.copy(alpha = opacity), endColor.copy(alpha = opacity)),
                                ),
                            ),
                    )
                }
            }
            KeyboardBackgroundType.CUSTOM_IMAGE -> {
                if (!theme.backgroundImageUri.isNullOrBlank()) {
                    AsyncImage(
                        model = Uri.parse(theme.backgroundImageUri),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = opacity,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(startColor.copy(alpha = opacity), endColor.copy(alpha = opacity)),
                                ),
                            ),
                    )
                }
            }
            KeyboardBackgroundType.TRANSPARENT -> {
                // Soft translucent frosted shimmer to visually show transparency against app canvas
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    startColor.copy(alpha = (opacity * 0.45f).coerceIn(0.08f, 0.55f)),
                                    endColor.copy(alpha = (opacity * 0.35f).coerceIn(0.08f, 0.45f)),
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun KeyboardToolbarRow(
    theme: KeyboardTheme,
    showEmojiTray: Boolean,
    onEmojiToggle: () -> Unit,
    onPasteClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onSoundClick: () -> Unit,
) {
    val bg = theme.toolbarBgColor.toComposeColor()
    val tint = theme.toolbarIconColor.toComposeColor()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ToolbarIcon(
            icon = Icons.Outlined.EmojiEmotions,
            contentDescription = "Emoji tray",
            tint = if (showEmojiTray) MaterialTheme.colorScheme.primary else tint,
            onClick = onEmojiToggle,
        )
        ToolbarIcon(
            icon = Icons.Outlined.ContentPaste,
            contentDescription = "Insert sparkle",
            tint = tint,
            onClick = onPasteClick,
        )
        Text(
            text = theme.name,
            style = MaterialTheme.typography.labelSmall,
            color = tint.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        ToolbarIcon(
            icon = Icons.Outlined.GraphicEq,
            contentDescription = "Sound studio",
            tint = tint,
            onClick = onSoundClick,
        )
        ToolbarIcon(
            icon = Icons.Outlined.Tune,
            contentDescription = "Customize theme",
            tint = tint,
            onClick = onCustomizeClick,
        )
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun KeyCap(
    keyId: String,
    label: String,
    theme: KeyboardTheme,
    fontOption: KeyboardFontOption,
    fontWeight: FontWeight,
    fontSize: androidx.compose.ui.unit.TextUnit,
    keyHeight: Dp,
    isSelected: Boolean,
    showPopup: Boolean,
    popupText: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val override = theme.keyOverrides[keyId]
    val bgColor = (override?.backgroundColor ?: theme.keyBackgroundColor).toComposeColor()
    val textColor = (override?.textColor ?: theme.keyTextColor).toComposeColor()

    AnimatedKeyContainer(
        bgColor = bgColor,
        pressedBgColor = theme.keyPressedBackgroundColor.toComposeColor(),
        theme = theme,
        keyHeight = keyHeight,
        isSelected = isSelected,
        showPopup = showPopup,
        popupText = popupText,
        fontOption = fontOption,
        fontWeight = fontWeight,
        modifier = modifier.testTag("key_$keyId"),
        onClick = onClick,
    ) {
        Text(
            text = label,
            fontFamily = fontOption.fontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun SpecialKeyCap(
    keyId: String,
    bgColor: Color,
    fgColor: Color,
    theme: KeyboardTheme,
    keyHeight: Dp,
    contentDescription: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null,
    fontOption: KeyboardFontOption = KeyboardFontOption.PLUS_JAKARTA,
    fontWeight: FontWeight = FontWeight.Medium,
    isSelected: Boolean = false,
    isActiveToggle: Boolean = false,
    onClick: () -> Unit,
) {
    val effectiveBg = if (isActiveToggle) bgColor.copy(alpha = 1f) else bgColor
    AnimatedKeyContainer(
        bgColor = effectiveBg,
        pressedBgColor = theme.keyPressedBackgroundColor.toComposeColor(),
        theme = theme,
        keyHeight = keyHeight,
        isSelected = isSelected,
        showPopup = false,
        popupText = "",
        fontOption = fontOption,
        fontWeight = fontWeight,
        modifier = modifier.testTag("key_$keyId"),
        onClick = onClick,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fgColor,
                modifier = Modifier.size(18.dp),
            )
        } else if (label != null) {
            Text(
                text = label,
                fontFamily = fontOption.fontFamily,
                fontWeight = fontWeight,
                fontSize = 12.sp,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@Composable
private fun AnimatedKeyContainer(
    bgColor: Color,
    pressedBgColor: Color,
    theme: KeyboardTheme,
    keyHeight: Dp,
    isSelected: Boolean,
    showPopup: Boolean,
    popupText: String,
    fontOption: KeyboardFontOption,
    fontWeight: FontWeight,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var tapPulse by remember { mutableIntStateOf(0) }
    val burstProgress = remember { Animatable(0f) }

    LaunchedEffect(tapPulse) {
        if (tapPulse > 0) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(290))
        }
    }

    val animStyle = theme.keypressAnimationEnum
    val targetScale = when {
        isPressed && animStyle == KeypressAnimationStyle.BOUNCE -> 0.88f
        isPressed && animStyle == KeypressAnimationStyle.SCALE_PRESS -> 0.93f
        isPressed -> 0.95f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = if (animStyle == KeypressAnimationStyle.BOUNCE) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            tween(90)
        },
        label = "key_scale",
    )

    val fadeAlpha by animateFloatAsState(
        targetValue = if (isPressed && animStyle == KeypressAnimationStyle.FADE) 0.58f else 1f,
        animationSpec = tween(110),
        label = "key_fade",
    )

    val shape = resolveKeyShape(theme)
    val effectiveFill = (if (isPressed) pressedBgColor else bgColor).copy(
        alpha = (bgColor.alpha * theme.keyOpacity.coerceIn(0.25f, 1f)).coerceIn(0.18f, 1f),
    )
    val borderColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        theme.keyBorderColor.toComposeColor()
    }
    val borderWidth = if (isSelected) 2.2.dp else theme.keyBorderWidthDp.coerceIn(0f, 3f).dp
    val shadowElev = theme.keyShadowElevationDp.coerceIn(0f, 10f).dp
    val glowColor = theme.keyGlowColor.toComposeColor()
    val glowRadiusPx = theme.keyGlowRadiusDp.coerceIn(2f, 20f)
    val widthScale = theme.keyWidthScale.coerceIn(0.84f, 1.04f)

    Box(
        modifier = modifier
            .height(keyHeight)
            .zIndex(if (showPopup) 10f else 0f),
        contentAlignment = Alignment.Center,
    ) {
        // Keycap Surface
        Box(
            modifier = Modifier
                .fillMaxWidth(widthScale)
                .height(keyHeight)
                .scale(scale)
                .alpha(fadeAlpha)
                .drawBehind {
                    if (theme.keyGlowEnabled || (animStyle == KeypressAnimationStyle.GLOW && burstProgress.value in 0.01f..0.99f)) {
                        val pulseAlpha = if (animStyle == KeypressAnimationStyle.GLOW && burstProgress.value in 0.01f..0.99f) {
                            (1f - burstProgress.value) * 0.65f
                        } else {
                            0.36f
                        }
                        drawRoundRect(
                            brush = Brush.radialGradient(
                                colors = listOf(glowColor.copy(alpha = pulseAlpha), Color.Transparent),
                                center = center,
                                radius = size.maxDimension * 0.72f + glowRadiusPx.dp.toPx(),
                            ),
                            cornerRadius = CornerRadius(theme.keyCornerRadiusDp.dp.toPx()),
                        )
                    }
                    if (theme.keyShapeEnum == KeyShapeStyle.SOFT_3D) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.14f),
                            topLeft = Offset(0f, 2.5.dp.toPx()),
                            size = size,
                            cornerRadius = CornerRadius(theme.keyCornerRadiusDp.dp.toPx()),
                        )
                    }
                }
                .then(
                    if (shadowElev > 0.2.dp && theme.keyShapeEnum != KeyShapeStyle.GLASS) {
                        Modifier.shadow(shadowElev, shape, clip = false)
                    } else {
                        Modifier
                    }
                )
                .clip(shape)
                .background(effectiveFill)
                .then(
                    if (theme.keyShapeEnum == KeyShapeStyle.GLASS) {
                        Modifier.background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.34f), Color.Transparent),
                            ),
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (borderWidth > 0.dp) {
                        Modifier.border(borderWidth, borderColor, shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        tapPulse++
                        onClick()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            content()

            // Animated ripple / sparkle overlay on tap
            if (burstProgress.value in 0.01f..0.99f) {
                val p = burstProgress.value
                if (animStyle == KeypressAnimationStyle.RIPPLE) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = glowColor.copy(alpha = (1f - p) * 0.45f),
                            radius = size.maxDimension * 0.75f * p,
                            center = center,
                        )
                    }
                } else if (animStyle == KeypressAnimationStyle.SPARKLE) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sparkleColor = glowColor.copy(alpha = (1f - p) * 0.9f)
                        for (i in 0 until 5) {
                            val angle = (i * 72.0) * (Math.PI / 180.0)
                            val dist = size.minDimension * 0.45f * p
                            val cx = center.x + (cos(angle) * dist).toFloat()
                            val cy = center.y + (sin(angle) * dist).toFloat()
                            drawCircle(
                                color = sparkleColor,
                                radius = (3.dp.toPx()) * (1f - p * 0.5f),
                                center = Offset(cx, cy),
                            )
                        }
                    }
                }
            }
        }

        // Key Popup Preview Bubble
        val enterAnim = when (theme.popupAnimationEnum) {
            PopupAnimationStyle.POP -> scaleIn(initialScale = 0.75f, animationSpec = tween(90)) + fadeIn(tween(80))
            PopupAnimationStyle.BOUNCE -> scaleIn(
                initialScale = 0.65f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            ) + fadeIn(tween(70))
            PopupAnimationStyle.SLIDE_UP -> slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(100)) + fadeIn(tween(90))
            PopupAnimationStyle.FADE -> fadeIn(tween(110))
            PopupAnimationStyle.NONE -> fadeIn(tween(1))
        }
        val exitAnim = when (theme.popupAnimationEnum) {
            PopupAnimationStyle.SLIDE_UP -> slideOutVertically(targetOffsetY = { it / 3 }, animationSpec = tween(110)) + fadeOut(tween(110))
            PopupAnimationStyle.NONE -> fadeOut(tween(1))
            else -> scaleOut(targetScale = 0.85f, animationSpec = tween(110)) + fadeOut(tween(110))
        }

        AnimatedVisibility(
            visible = showPopup && popupText.isNotEmpty(),
            enter = enterAnim,
            exit = exitAnim,
            modifier = Modifier
                .offset(y = -(keyHeight + 6.dp))
                .zIndex(20f),
        ) {
            val popupShape = when (theme.popupShapeEnum) {
                PopupShapeStyle.BUBBLE -> CircleShape
                PopupShapeStyle.ROUNDED_CARD -> RoundedCornerShape(12.dp)
                PopupShapeStyle.PILL -> RoundedCornerShape(50)
                PopupShapeStyle.TEARDROP -> RoundedCornerShape(
                    topStart = 20.dp,
                    topEnd = 20.dp,
                    bottomEnd = 16.dp,
                    bottomStart = 4.dp,
                )
            }
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 46.dp)
                    .shadow(6.dp, popupShape)
                    .clip(popupShape)
                    .background(theme.popupBgColor.toComposeColor())
                    .border(1.dp, theme.keyBorderColor.toComposeColor(), popupShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = popupText,
                    fontFamily = fontOption.fontFamily,
                    fontWeight = fontWeight,
                    fontSize = 21.sp,
                    color = theme.popupTextColor.toComposeColor(),
                )
            }
        }
    }
}

private fun resolveKeyShape(theme: KeyboardTheme): Shape {
    val radius = theme.keyCornerRadiusDp.coerceIn(0f, 24f).dp
    return when (theme.keyShapeEnum) {
        KeyShapeStyle.ROUNDED -> RoundedCornerShape(radius)
        KeyShapeStyle.PILL -> RoundedCornerShape(50)
        KeyShapeStyle.SQUIRCLE -> RoundedCornerShape((radius.value * 1.25f).coerceAtMost(18f).dp)
        KeyShapeStyle.SHARP -> RoundedCornerShape(3.dp)
        KeyShapeStyle.SOFT_3D -> RoundedCornerShape(radius)
        KeyShapeStyle.GLASS -> RoundedCornerShape(radius)
    }
}
