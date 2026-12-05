package com.example.ui.screens

import android.content.Intent
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.HapticStrength
import com.example.model.KeyboardTheme
import com.example.model.SoundConfig
import com.example.model.SoundProfile
import com.example.model.SpecialKeyType
import com.example.ui.components.LiveKeyboardPreview
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundStudioScreen(
    activeTheme: KeyboardTheme,
    soundConfig: SoundConfig,
    onUpdateSoundConfig: ((SoundConfig) -> SoundConfig) -> Unit,
    onKeyFeedback: (SpecialKeyType) -> Unit,
    onPreviewProfile: (SoundProfile) -> Unit,
    onPreviewHaptic: (HapticStrength) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Zero-permission SAF Audio Picker for Custom Sound Import
    val customAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val fileName = runCatching {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIdx >= 0) cursor.getString(nameIdx) else null
                }
            }.getOrNull() ?: "Imported Sound"

            onUpdateSoundConfig {
                it.copy(
                    soundEnabled = true,
                    activeProfile = SoundProfile.CUSTOM.name,
                    customSoundUri = uri.toString(),
                    customSoundName = fileName,
                )
            }
            onShowMessage("Imported custom sound \"$fileName\"")
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("sound_studio_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header
        item(key = "sound_header") {
            Column {
                Text(
                    text = "Sound Studio",
                    style = MaterialTheme.typography.displayMedium,
                )
                Text(
                    text = "Sculpt ASMR typing acoustics, custom audio & tactile haptics.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Master Controls Card (Enable/Disable + Volume)
        item(key = "master_audio_card") {
            val halo = Brush.linearGradient(
                listOf(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                ),
            )
            Surface(
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(halo)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (soundConfig.soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Keypress Sound",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = if (soundConfig.soundEnabled) {
                                        "Active: ${soundConfig.activeProfileEnum.displayName}"
                                    } else {
                                        "Muted — tap toggle to enable"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = soundConfig.soundEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSoundConfig { it.copy(soundEnabled = enabled) }
                            },
                            modifier = Modifier.testTag("sound_enable_switch"),
                        )
                    }

                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Master Volume", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "${(soundConfig.masterVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = soundConfig.masterVolume,
                            enabled = soundConfig.soundEnabled,
                            onValueChange = { v ->
                                onUpdateSoundConfig { it.copy(masterVolume = v) }
                            },
                            onValueChangeFinished = {
                                onPreviewProfile(soundConfig.activeProfileEnum)
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("sound_volume_slider"),
                        )
                    }
                }
            }
        }

        // Live Sound & Haptic Keyboard Test Deck
        item(key = "live_sound_deck") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "LIVE SOUND TEST DECK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Tap letters, Space, Enter & Emoji",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LiveKeyboardPreview(
                        theme = activeTheme,
                        showTypingBar = false,
                        compactMode = true,
                        onKeyFeedback = onKeyFeedback,
                    )
                }
            }
        }

        // 8 Built-In Sound Profiles Grid
        item(key = "sound_profiles_title") {
            Column {
                Text(
                    text = "Signature Sound Packs",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Tap a pack to apply or hit play to preview.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val profilePairs = SoundProfile.selectableProfiles.chunked(2)
        items(profilePairs.size, key = { idx -> "sound_row_$idx" }) { rowIdx ->
            val pair = profilePairs[rowIdx]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { profile ->
                    val selected = soundConfig.activeProfileEnum == profile
                    SoundProfileCard(
                        profile = profile,
                        selected = selected,
                        onSelect = {
                            onUpdateSoundConfig {
                                it.copy(soundEnabled = true, activeProfile = profile.name)
                            }
                            onPreviewProfile(profile)
                        },
                        onPreview = { onPreviewProfile(profile) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Custom Sound Import Card
        item(key = "custom_sound_import") {
            val isCustomActive = soundConfig.activeProfileEnum == SoundProfile.CUSTOM
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (isCustomActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = if (isCustomActive) 1.5.dp else 1.dp,
                    color = if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AudioFile,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Custom Sound Import", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = soundConfig.customSoundName
                                        ?: "Import .wav, .mp3, or .ogg tap sound from device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (!soundConfig.customSoundUri.isNullOrBlank()) {
                            IconButton(
                                onClick = { onPreviewProfile(SoundProfile.CUSTOM) },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Preview custom sound",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { customAudioLauncher.launch(arrayOf("audio/*")) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_custom_sound_button"),
                        ) {
                            Text(
                                if (soundConfig.customSoundUri == null) "Import Audio File" else "Replace Audio",
                            )
                        }
                        if (!soundConfig.customSoundUri.isNullOrBlank() && !isCustomActive) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateSoundConfig {
                                        it.copy(soundEnabled = true, activeProfile = SoundProfile.CUSTOM.name)
                                    }
                                    onPreviewProfile(SoundProfile.CUSTOM)
                                },
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("Use Custom")
                            }
                        }
                    }
                }
            }
        }

        // Individual Special-Key Sound Settings
        item(key = "special_key_sounds") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Special-Key Acoustics",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Assign unique sounds to individual control keys.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                SpecialKeySoundRow(
                    keyType = SpecialKeyType.SPACEBAR,
                    assignedProfileName = soundConfig.spacebarSound,
                    onSelect = { profileName ->
                        onUpdateSoundConfig { it.copy(spacebarSound = profileName) }
                        onKeyFeedback(SpecialKeyType.SPACEBAR)
                    },
                    onPreview = { onKeyFeedback(SpecialKeyType.SPACEBAR) },
                )
                SpecialKeySoundRow(
                    keyType = SpecialKeyType.ENTER,
                    assignedProfileName = soundConfig.enterSound,
                    onSelect = { profileName ->
                        onUpdateSoundConfig { it.copy(enterSound = profileName) }
                        onKeyFeedback(SpecialKeyType.ENTER)
                    },
                    onPreview = { onKeyFeedback(SpecialKeyType.ENTER) },
                )
                SpecialKeySoundRow(
                    keyType = SpecialKeyType.BACKSPACE,
                    assignedProfileName = soundConfig.backspaceSound,
                    onSelect = { profileName ->
                        onUpdateSoundConfig { it.copy(backspaceSound = profileName) }
                        onKeyFeedback(SpecialKeyType.BACKSPACE)
                    },
                    onPreview = { onKeyFeedback(SpecialKeyType.BACKSPACE) },
                )
                SpecialKeySoundRow(
                    keyType = SpecialKeyType.SHIFT,
                    assignedProfileName = soundConfig.shiftSound,
                    onSelect = { profileName ->
                        onUpdateSoundConfig { it.copy(shiftSound = profileName) }
                        onKeyFeedback(SpecialKeyType.SHIFT)
                    },
                    onPreview = { onKeyFeedback(SpecialKeyType.SHIFT) },
                )
                SpecialKeySoundRow(
                    keyType = SpecialKeyType.EMOJI,
                    assignedProfileName = soundConfig.emojiSound,
                    onSelect = { profileName ->
                        onUpdateSoundConfig { it.copy(emojiSound = profileName) }
                        onKeyFeedback(SpecialKeyType.EMOJI)
                    },
                    onPreview = { onKeyFeedback(SpecialKeyType.EMOJI) },
                )
            }
        }

        // Haptic Feedback Studio
        item(key = "haptics_section") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 2.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Vibration,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Haptic Feedback", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tactile vibration response per tap",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = soundConfig.hapticEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSoundConfig { it.copy(hapticEnabled = enabled) }
                                if (enabled) onPreviewHaptic(soundConfig.hapticStrengthEnum)
                            },
                            modifier = Modifier.testTag("haptic_enable_switch"),
                        )
                    }

                    if (soundConfig.hapticEnabled) {
                        Text(
                            text = "Tactile Intensity",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HapticStrength.entries.forEach { strength ->
                                val selected = soundConfig.hapticStrengthEnum == strength
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onUpdateSoundConfig { it.copy(hapticStrength = strength.name) }
                                        onPreviewHaptic(strength)
                                    },
                                    label = { Text(strength.label) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                )
                            }
                        }

                        StudioToggleRow(
                            title = "Special Keys Only",
                            subtitle = "Vibrate only on Spacebar, Enter, Shift & Backspace",
                            checked = soundConfig.hapticOnSpecialKeysOnly,
                            onCheckedChange = { onlySpecial ->
                                onUpdateSoundConfig { it.copy(hapticOnSpecialKeysOnly = onlySpecial) }
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundProfileCard(
    profile: SoundProfile,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onSelect,
        modifier = modifier.testTag("sound_profile_${profile.name.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.6.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = if (selected) 3.dp else 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                ) {
                    Text(
                        text = profile.badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .clickable(onClick = onPreview),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Outlined.GraphicEq else Icons.Rounded.PlayArrow,
                        contentDescription = "Preview ${profile.displayName}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = profile.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SpecialKeySoundRow(
    keyType: SpecialKeyType,
    assignedProfileName: String?,
    onSelect: (String?) -> Unit,
    onPreview: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = SoundProfile.fromName(assignedProfileName)?.displayName ?: "Match Main Pack"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = keyType.label, style = MaterialTheme.typography.titleSmall)
                Text(
                    text = currentLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Box {
                IconButton(onClick = onPreview) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Preview ${keyType.label} sound",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Match Main Pack") },
                        trailingIcon = if (assignedProfileName == null) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        onClick = {
                            expanded = false
                            onSelect(null)
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Silent (Muted)") },
                        trailingIcon = if (assignedProfileName == SoundProfile.SILENT.name) {
                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        onClick = {
                            expanded = false
                            onSelect(SoundProfile.SILENT.name)
                        },
                    )
                    SoundProfile.selectableProfiles.forEach { prof ->
                        DropdownMenuItem(
                            text = { Text(prof.displayName) },
                            trailingIcon = if (assignedProfileName == prof.name) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            onClick = {
                                expanded = false
                                onSelect(prof.name)
                            },
                        )
                    }
                }
            }
        }
    }
}
