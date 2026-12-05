package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.squareup.moshi.JsonClass

enum class KeyboardBackgroundType(val label: String) {
    SOLID("Solid"),
    GRADIENT("Gradient"),
    PRESET_IMAGE("Art"),
    CUSTOM_IMAGE("Photo"),
    TRANSPARENT("Clear"),
}

enum class KeyShapeStyle(val label: String) {
    ROUNDED("Rounded"),
    PILL("Pill"),
    SQUIRCLE("Squircle"),
    SHARP("Crisp"),
    SOFT_3D("Soft 3D"),
    GLASS("Frosted"),
}

enum class KeypressAnimationStyle(val label: String) {
    RIPPLE("Ripple"),
    BOUNCE("Bounce"),
    GLOW("Glow"),
    FADE("Soft Fade"),
    SPARKLE("Sparkle"),
    SCALE_PRESS("Tactile Press"),
}

enum class PopupShapeStyle(val label: String) {
    BUBBLE("Bubble"),
    ROUNDED_CARD("Card"),
    PILL("Pill"),
    TEARDROP("Drop"),
}

enum class PopupAnimationStyle(val label: String) {
    POP("Pop"),
    BOUNCE("Bounce"),
    SLIDE_UP("Slide Up"),
    FADE("Fade"),
    NONE("Instant"),
}

@JsonClass(generateAdapter = true)
data class KeyVisualOverride(
    val backgroundColor: Long,
    val textColor: Long,
)

/**
 * Scalable, self-contained keyboard theme specification designed for both local Room storage
 * and JSON export/import / future community marketplace sharing.
 */
@JsonClass(generateAdapter = true)
data class KeyboardTheme(
    val id: String,
    val name: String,
    val subtitle: String = "Custom aesthetic keyboard",
    val category: String = ThemeCategory.LAVENDER.name,
    val secondaryCategories: List<String> = emptyList(),
    // Community & Marketplace metadata (ready for future cloud sharing)
    val schemaVersion: Int = 1,
    val authorName: String = "Aesthetic Studio",
    val authorHandle: String = "@aesthetickeys",
    val isCommunityTheme: Boolean = false,
    val isUserCreated: Boolean = false,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val isFavorite: Boolean = false,
    val likesCount: Int = 0,
    val downloadsCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),

    // Keyboard Background
    val backgroundType: String = KeyboardBackgroundType.GRADIENT.name,
    val backgroundColor: Long = 0xFFF4ECFA,
    val backgroundGradientEnd: Long = 0xFFFDEEF4,
    val backgroundPresetId: String? = null,
    val backgroundImageUri: String? = null,
    val backgroundOpacity: Float = 1f,

    // Standard Key Styling
    val keyBackgroundColor: Long = 0xFFFFFFFF,
    val keyTextColor: Long = 0xFF2B2038,
    val keyPressedBackgroundColor: Long = 0xFFE9D8F7,
    val keyOpacity: Float = 0.96f,

    // Special Key Styling
    val spacebarBgColor: Long = 0xFFFFFFFF,
    val spacebarTextColor: Long = 0xFF6B5A7E,
    val spacebarLabel: String = "aesthetic",
    val enterBgColor: Long = 0xFFA274C4,
    val enterTextColor: Long = 0xFFFFFFFF,
    val shiftBgColor: Long = 0xFFEEE4F7,
    val shiftTextColor: Long = 0xFF47335C,
    val backspaceBgColor: Long = 0xFFFCE4EE,
    val backspaceTextColor: Long = 0xFF8C3B5E,
    val emojiBgColor: Long = 0xFFEEE4F7,
    val emojiTextColor: Long = 0xFF47335C,
    val toolbarBgColor: Long = 0xCCF8F3FC,
    val toolbarIconColor: Long = 0xFF6B5780,

    // Individual Key Overrides (keyId e.g. "Q", "A", "SPACE", "ENTER")
    val keyOverrides: Map<String, KeyVisualOverride> = emptyMap(),

    // Key Shape & Border
    val keyShape: String = KeyShapeStyle.ROUNDED.name,
    val keyCornerRadiusDp: Float = 10f,
    val keyBorderWidthDp: Float = 0.8f,
    val keyBorderColor: Long = 0xFFE6D8F0,

    // Typography
    val fontFamilyId: String = "plus_jakarta",
    val fontWeightLevel: Int = 500, // 300..800
    val fontSizeSp: Float = 16f,

    // Key Geometry & Overall Keyboard Dimensions
    val keyHeightDp: Float = 44f,
    val keyWidthScale: Float = 1.0f, // 0.85..1.05
    val keyHorizontalGapDp: Float = 4.5f,
    val keyVerticalGapDp: Float = 7f,
    val keyboardHeightScale: Float = 1.0f, // 0.82..1.20
    val keyboardWidthFraction: Float = 1.0f, // 0.85..1.0

    // Popup Appearance & Animation
    val popupEnabled: Boolean = true,
    val popupBgColor: Long = 0xFFFFFFFF,
    val popupTextColor: Long = 0xFF2B2038,
    val popupShape: String = PopupShapeStyle.BUBBLE.name,
    val popupAnimation: String = PopupAnimationStyle.BOUNCE.name,

    // Shadows, Glow & Keypress Animation
    val keyShadowElevationDp: Float = 2.5f,
    val keyGlowEnabled: Boolean = false,
    val keyGlowColor: Long = 0xFFCC99F5,
    val keyGlowRadiusDp: Float = 8f,
    val keypressAnimation: String = KeypressAnimationStyle.BOUNCE.name,
) {
    val primaryCategory: ThemeCategory
        get() = ThemeCategory.fromName(category)

    val bgTypeEnum: KeyboardBackgroundType
        get() = runCatching { KeyboardBackgroundType.valueOf(backgroundType) }
            .getOrDefault(KeyboardBackgroundType.GRADIENT)

    val keyShapeEnum: KeyShapeStyle
        get() = runCatching { KeyShapeStyle.valueOf(keyShape) }
            .getOrDefault(KeyShapeStyle.ROUNDED)

    val keypressAnimationEnum: KeypressAnimationStyle
        get() = runCatching { KeypressAnimationStyle.valueOf(keypressAnimation) }
            .getOrDefault(KeypressAnimationStyle.BOUNCE)

    val popupShapeEnum: PopupShapeStyle
        get() = runCatching { PopupShapeStyle.valueOf(popupShape) }
            .getOrDefault(PopupShapeStyle.BUBBLE)

    val popupAnimationEnum: PopupAnimationStyle
        get() = runCatching { PopupAnimationStyle.valueOf(popupAnimation) }
            .getOrDefault(PopupAnimationStyle.BOUNCE)

    fun matchesCategory(target: ThemeCategory): Boolean {
        if (target == ThemeCategory.COMMUNITY) return isCommunityTheme
        return primaryCategory == target ||
            secondaryCategories.any { ThemeCategory.fromName(it) == target }
    }
}

fun Long.toComposeColor(): Color = Color(this.toULong() shl 32)

fun Color.toArgbLong(): Long {
    val a = (alpha * 255f).toInt().coerceIn(0, 255)
    val r = (red * 255f).toInt().coerceIn(0, 255)
    val g = (green * 255f).toInt().coerceIn(0, 255)
    val b = (blue * 255f).toInt().coerceIn(0, 255)
    return ((a.toLong() shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()) and 0xFFFFFFFFL
}

enum class PresetArtwork(
    val id: String,
    val label: String,
    @DrawableRes val drawableRes: Int,
) {
    COQUETTE_SILK("coquette_silk", "Coquette Silk", R.drawable.img_theme_coquette_1796479047703),
    LAVENDER_GLASS("lavender_glass", "Lavender Glass", R.drawable.img_theme_lavender_dream_1796479046646),
    GALAXY_VELVET("galaxy_velvet", "Velvet Galaxy", R.drawable.img_theme_galaxy_velvet_1796479048977),
    KAWAII_SAKURA("kawaii_sakura", "Sakura Petals", R.drawable.img_theme_kawaii_sakura_1796479047765);

    companion object {
        fun fromId(id: String?): PresetArtwork? =
            entries.firstOrNull { it.id == id }
    }
}
