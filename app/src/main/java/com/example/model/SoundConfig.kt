package com.example.model

import com.squareup.moshi.JsonClass

enum class SoundProfile(
    val displayName: String,
    val subtitle: String,
    val badge: String,
) {
    SOFT_TYPING("Soft Typing", "Whisper-quiet silicone thock", "Cozy"),
    MECHANICAL("Mechanical", "Crisp tactile linear switch", "ASMR"),
    BUBBLE_POP("Bubble Pop", "Playful pastel water bloop", "Cute"),
    TYPEWRITER("Typewriter", "Vintage brass key clack", "Retro"),
    PIANO_CLICKS("Piano Clicks", "Pentatonic soft ivory chime", "Musical"),
    CARTOON_CLICKS("Cartoon Clicks", "Bouncy comic boop accents", "Fun"),
    GLASS_TAPPING("Glass Tapping", "Delicate crystal prism clink", "Luxury"),
    DIGITAL("Digital", "Clean futuristic synth blip", "Cyber"),
    CUSTOM("Custom Audio", "Your imported sound file", "Custom"),
    SILENT("Silent", "No audio for this key", "Muted");

    companion object {
        val selectableProfiles: List<SoundProfile> = listOf(
            SOFT_TYPING,
            MECHANICAL,
            BUBBLE_POP,
            TYPEWRITER,
            PIANO_CLICKS,
            CARTOON_CLICKS,
            GLASS_TAPPING,
            DIGITAL,
        )

        fun fromName(name: String?): SoundProfile? =
            entries.firstOrNull { it.name == name }
    }
}

enum class HapticStrength(val label: String, val durationMs: Long, val amplitude: Int) {
    LIGHT("Whisper", 10L, 45),
    MEDIUM("Balanced", 18L, 110),
    CRISP("Crisp", 24L, 180),
    HEAVY("Deep", 36L, 255);

    companion object {
        fun fromName(name: String): HapticStrength =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}

enum class SpecialKeyType(val label: String) {
    LETTER("Standard Key"),
    SPACEBAR("Spacebar"),
    ENTER("Enter"),
    BACKSPACE("Backspace"),
    SHIFT("Shift"),
    EMOJI("Emoji"),
    TOOLBAR("Toolbar"),
}

@JsonClass(generateAdapter = true)
data class SoundConfig(
    val soundEnabled: Boolean = true,
    val masterVolume: Float = 0.78f,
    val activeProfile: String = SoundProfile.SOFT_TYPING.name,
    val customSoundUri: String? = null,
    val customSoundName: String? = null,
    // Nullable overrides per special key (null = inherit activeProfile)
    val spacebarSound: String? = SoundProfile.MECHANICAL.name,
    val enterSound: String? = SoundProfile.PIANO_CLICKS.name,
    val backspaceSound: String? = SoundProfile.SOFT_TYPING.name,
    val shiftSound: String? = null,
    val emojiSound: String? = SoundProfile.BUBBLE_POP.name,
    // Haptic Feedback
    val hapticEnabled: Boolean = true,
    val hapticStrength: String = HapticStrength.MEDIUM.name,
    val hapticOnSpecialKeysOnly: Boolean = false,
) {
    val activeProfileEnum: SoundProfile
        get() = SoundProfile.fromName(activeProfile) ?: SoundProfile.SOFT_TYPING

    val hapticStrengthEnum: HapticStrength
        get() = HapticStrength.fromName(hapticStrength)

    fun resolveProfileFor(keyType: SpecialKeyType): SoundProfile {
        val overrideName = when (keyType) {
            SpecialKeyType.SPACEBAR -> spacebarSound
            SpecialKeyType.ENTER -> enterSound
            SpecialKeyType.BACKSPACE -> backspaceSound
            SpecialKeyType.SHIFT -> shiftSound
            SpecialKeyType.EMOJI -> emojiSound
            else -> null
        }
        return SoundProfile.fromName(overrideName) ?: activeProfileEnum
    }
}
