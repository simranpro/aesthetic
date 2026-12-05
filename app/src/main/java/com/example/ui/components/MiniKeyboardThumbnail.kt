package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.KeyShapeStyle
import com.example.model.KeyboardTheme
import com.example.model.toComposeColor
import com.example.ui.theme.KeyboardFontOption

/**
 * High-craft miniature keyboard preview used inside Marketplace and Vault theme cards
 * so every card shows an authentic visual rendering of the theme's backdrop, keys, and font.
 */
@Composable
fun MiniKeyboardThumbnail(
    theme: KeyboardTheme,
    modifier: Modifier = Modifier,
    height: Dp = 112.dp,
) {
    val fontOption = remember(theme.fontFamilyId) { KeyboardFontOption.fromId(theme.fontFamilyId) }
    val keyBg = theme.keyBackgroundColor.toComposeColor().copy(alpha = theme.keyOpacity.coerceIn(0.45f, 1f))
    val keyText = theme.keyTextColor.toComposeColor()
    val borderColor = theme.keyBorderColor.toComposeColor()
    val keyRadius = when (theme.keyShapeEnum) {
        KeyShapeStyle.PILL -> 12.dp
        KeyShapeStyle.SHARP -> 2.dp
        else -> (theme.keyCornerRadiusDp * 0.45f).coerceIn(3f, 8f).dp
    }
    val keyShape = RoundedCornerShape(keyRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        KeyboardBackgroundLayer(
            theme = theme,
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 7.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Bottom),
        ) {
            // Subtle top toolbar bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(theme.toolbarBgColor.toComposeColor()),
            )

            // Row 1
            MiniKeyRow(
                keys = listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
                keyBg = keyBg,
                keyText = keyText,
                borderColor = borderColor,
                keyShape = keyShape,
                fontFamily = fontOption.fontFamily,
            )
            // Row 2
            MiniKeyRow(
                keys = listOf("A", "S", "D", "F", "G", "H", "J", "K", "L"),
                keyBg = keyBg,
                keyText = keyText,
                borderColor = borderColor,
                keyShape = keyShape,
                fontFamily = fontOption.fontFamily,
                horizontalInset = 5.dp,
            )
            // Row 3 (bottom special keys)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.3f)
                        .height(17.dp)
                        .clip(keyShape)
                        .background(theme.shiftBgColor.toComposeColor())
                        .border(0.5.dp, borderColor, keyShape),
                )
                Box(
                    modifier = Modifier
                        .weight(4.6f)
                        .height(17.dp)
                        .clip(keyShape)
                        .background(theme.spacebarBgColor.toComposeColor())
                        .border(0.5.dp, borderColor, keyShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = theme.spacebarLabel.take(10),
                        fontSize = 7.sp,
                        fontFamily = fontOption.fontFamily,
                        fontWeight = FontWeight.Medium,
                        color = theme.spacebarTextColor.toComposeColor(),
                        maxLines = 1,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.6f)
                        .height(17.dp)
                        .clip(keyShape)
                        .background(theme.enterBgColor.toComposeColor()),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "↵",
                        fontSize = 8.sp,
                        color = theme.enterTextColor.toComposeColor(),
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniKeyRow(
    keys: List<String>,
    keyBg: Color,
    keyText: Color,
    borderColor: Color,
    keyShape: RoundedCornerShape,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    horizontalInset: Dp = 0.dp,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalInset),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
    ) {
        keys.forEach { ch ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(18.dp)
                    .clip(keyShape)
                    .background(keyBg)
                    .border(0.5.dp, borderColor, keyShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = ch,
                    fontFamily = fontFamily,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = keyText,
                    maxLines = 1,
                )
            }
        }
    }
}
