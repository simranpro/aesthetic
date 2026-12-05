package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.model.KeyboardBackgroundType
import com.example.model.KeyboardTheme
import com.example.model.SpecialKeyType
import com.example.ui.components.AestheticColorPickerSheet
import com.example.ui.components.LiveKeyboardPreview

private enum class StudioTab(val label: String) {
    BACKGROUND("Background"),
    KEYS("Keys"),
    SPECIAL("Special"),
    FONTS("Typography"),
    LAYOUT("Layout"),
    EFFECTS("Effects"),
    SINGLE_KEY("Single Key"),
}

private data class ColorPickerRequest(
    val title: String,
    val initialColor: Long,
    val onSelected: (Long) -> Unit,
)

@Composable
fun ThemeStudioScreen(
    draft: KeyboardTheme,
    selectedKeyId: String?,
    onSelectKeyId: (String?) -> Unit,
    onUpdateDraft: ((KeyboardTheme) -> KeyboardTheme) -> Unit,
    onSaveAndApply: () -> Unit,
    onNewFromScratch: () -> Unit,
    onDuplicate: () -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Unit,
    onKeyFeedback: (SpecialKeyType) -> Unit,
    onOpenSoundStudio: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var activeTab by remember { mutableStateOf(StudioTab.BACKGROUND) }
    var colorPickerRequest by remember { mutableStateOf<ColorPickerRequest?>(null) }
    var showTransferDialog by remember { mutableStateOf(false) }
    var importText by remember { mutableStateOf("") }

    // Zero-permission Android Photo Picker for custom keyboard background photos
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onUpdateDraft {
                it.copy(
                    backgroundType = KeyboardBackgroundType.CUSTOM_IMAGE.name,
                    backgroundImageUri = uri.toString(),
                )
            }
            onShowMessage("Background photo updated")
        }
    }

    // SAF JSON Export Launcher
    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(onExportJson().toByteArray(Charsets.UTF_8))
                }
                onShowMessage("Exported theme JSON file")
            }.onFailure {
                onShowMessage("Could not export JSON file")
            }
        }
    }

    // SAF JSON Import Launcher
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val text = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    .orEmpty()
                onImportJson(text)
            }.onFailure {
                onShowMessage("Could not read theme file")
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("theme_studio_screen"),
    ) {
        // Studio Header & Creator Action Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Theme Studio",
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = draft.name.ifBlank { "Untitled Vibe" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onNewFromScratch,
                    modifier = Modifier.testTag("studio_new_theme_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Create new theme from scratch",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onDuplicate,
                    modifier = Modifier.testTag("studio_duplicate_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Duplicate theme",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = { showTransferDialog = true },
                    modifier = Modifier.testTag("studio_export_import_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = "Export or import theme JSON",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                Button(
                    onClick = onSaveAndApply,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("studio_save_apply_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Save")
                }
            }
        }

        // Pinned Live Interactive Keyboard Preview (always visible as controls adjust)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
        ) {
            LiveKeyboardPreview(
                theme = draft,
                showTypingBar = true,
                compactMode = true,
                selectableKeyMode = activeTab == StudioTab.SINGLE_KEY,
                selectedKeyId = selectedKeyId,
                onSelectKeyId = { onSelectKeyId(it) },
                onKeyFeedback = onKeyFeedback,
                onToolbarSoundClick = onOpenSoundStudio,
                modifier = Modifier.padding(10.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Studio Customization Category Tabs
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.testTag("studio_tabs_row"),
        ) {
            items(StudioTab.entries, key = { it.name }) { tab ->
                val selected = activeTab == tab
                FilterChip(
                    selected = selected,
                    onClick = { activeTab = tab },
                    label = { Text(tab.label) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    modifier = Modifier.testTag("studio_tab_${tab.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Control Panel (scrollable independently below the pinned keyboard)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 104.dp),
        ) {
            val openColorPicker: (String, Long, (Long) -> Unit) -> Unit = { title, initial, cb ->
                colorPickerRequest = ColorPickerRequest(title, initial, cb)
            }

            when (activeTab) {
                StudioTab.BACKGROUND -> StudioBackgroundPanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                    onPickColor = openColorPicker,
                    onLaunchPhotoPicker = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
                StudioTab.KEYS -> StudioKeysStylePanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                    onPickColor = openColorPicker,
                )
                StudioTab.SPECIAL -> StudioSpecialKeysPanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                    onPickColor = openColorPicker,
                )
                StudioTab.FONTS -> StudioTypographyPanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                )
                StudioTab.LAYOUT -> StudioLayoutPanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                )
                StudioTab.EFFECTS -> StudioEffectsPanel(
                    draft = draft,
                    onUpdate = onUpdateDraft,
                    onPickColor = openColorPicker,
                )
                StudioTab.SINGLE_KEY -> StudioIndividualKeyPanel(
                    draft = draft,
                    selectedKeyId = selectedKeyId,
                    onSelectKeyId = { onSelectKeyId(it) },
                    onUpdate = onUpdateDraft,
                    onPickColor = openColorPicker,
                )
            }
        }
    }

    // Color Picker Modal Sheet
    colorPickerRequest?.let { req ->
        AestheticColorPickerSheet(
            title = req.title,
            initialColor = req.initialColor,
            onColorSelected = { color ->
                req.onSelected(color)
                colorPickerRequest = req.copy(initialColor = color)
            },
            onDismiss = { colorPickerRequest = null },
        )
    }

    // Export & Import JSON Dialog (ready for future community sharing)
    if (showTransferDialog) {
        AlertDialog(
            onDismissRequest = { showTransferDialog = false },
            title = { Text("Export & Import Theme") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Share your theme as a portable JSON file or paste a community theme JSON below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                val safeName = draft.name.lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "_")
                                    .trim('_')
                                    .ifBlank { "aesthetic_theme" }
                                exportFileLauncher.launch("${safeName}.json")
                                showTransferDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save File")
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(onExportJson()))
                                onShowMessage("Copied theme JSON to clipboard")
                                showTransferDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy JSON")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            importFileLauncher.launch(arrayOf("application/json", "text/plain"))
                            showTransferDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Import Theme .json File")
                    }

                    OutlinedTextField(
                        value = importText,
                        onValueChange = { importText = it },
                        label = { Text("Or paste theme JSON") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = importText.isNotBlank(),
                    onClick = {
                        onImportJson(importText)
                        importText = ""
                        showTransferDialog = false
                    },
                ) {
                    Text("Import Pasted")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTransferDialog = false }) {
                    Text("Close")
                }
            },
        )
    }
}
