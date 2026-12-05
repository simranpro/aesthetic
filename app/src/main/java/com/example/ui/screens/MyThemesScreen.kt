package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.KeyboardTheme
import com.example.ui.components.ApplyThemePill
import com.example.ui.components.MiniKeyboardThumbnail
import com.example.viewmodel.AestheticKeysUiState

private enum class VaultFilter(val label: String) {
    CREATED("My Creations"),
    FAVORITES("Favorites"),
    ALL("All Saved"),
}

@Composable
fun MyThemesScreen(
    uiState: AestheticKeysUiState,
    onApplyTheme: (KeyboardTheme) -> Unit,
    onEditTheme: (KeyboardTheme) -> Unit,
    onDuplicateTheme: (KeyboardTheme) -> Unit,
    onDeleteTheme: (KeyboardTheme) -> Unit,
    onCreateFromScratch: () -> Unit,
    onExportThemeJson: (KeyboardTheme) -> String,
    onImportThemeJson: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var filter by remember { mutableStateOf(VaultFilter.CREATED) }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    .orEmpty()
                onImportThemeJson(json)
            }.onFailure {
                onShowMessage("Failed to import JSON theme")
            }
        }
    }

    val displayedThemes = when (filter) {
        VaultFilter.CREATED -> uiState.userCreatedThemes
        VaultFilter.FAVORITES -> uiState.favoriteThemes
        VaultFilter.ALL -> uiState.allThemes
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("my_themes_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "vault_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    Text(
                        text = "My Themes",
                        style = MaterialTheme.typography.displayMedium,
                    )
                    Text(
                        text = "Saved locally on device · Export & remix anytime",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onCreateFromScratch,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_create_scratch_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Create New")
                    }
                    OutlinedButton(
                        onClick = { importFileLauncher.launch(arrayOf("application/json", "text/plain")) },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vault_import_json_button"),
                    ) {
                        Icon(Icons.Outlined.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VaultFilter.entries.forEach { tab ->
                        val selected = filter == tab
                        FilterChip(
                            selected = selected,
                            onClick = { filter = tab },
                            label = { Text(tab.label) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }
        }

        if (displayedThemes.isEmpty()) {
            item(key = "empty_vault") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = if (filter == VaultFilter.CREATED) "No custom themes yet" else "No favorites yet",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = if (filter == VaultFilter.CREATED) {
                                "Tap Create New to craft a theme from scratch, or duplicate any marketplace style."
                            } else {
                                "Tap the heart on any marketplace theme to keep it in your quick favorites."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(displayedThemes, key = { "vault_${it.id}" }) { theme ->
                VaultThemeRowCard(
                    theme = theme,
                    isActive = theme.id == uiState.activeTheme.id,
                    onApply = { onApplyTheme(theme) },
                    onEdit = { onEditTheme(theme) },
                    onDuplicate = { onDuplicateTheme(theme) },
                    onExportCopy = {
                        clipboard.setText(AnnotatedString(onExportThemeJson(theme)))
                        onShowMessage("Copied \"${theme.name}\" JSON to clipboard")
                    },
                    onDelete = if (theme.isUserCreated) {
                        { onDeleteTheme(theme) }
                    } else null,
                )
            }
        }
    }
}

@Composable
private fun VaultThemeRowCard(
    theme: KeyboardTheme,
    isActive: Boolean,
    onApply: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onExportCopy: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.6.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            MiniKeyboardThumbnail(
                theme = theme,
                height = 110.dp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = theme.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${theme.primaryCategory.displayName} · ${theme.authorHandle}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ApplyThemePill(isActive = isActive, onClick = onApply)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Edit ${theme.name}",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onDuplicate) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = "Duplicate ${theme.name}",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onExportCopy) {
                    Icon(
                        imageVector = Icons.Outlined.FileUpload,
                        contentDescription = "Copy ${theme.name} JSON",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete ${theme.name}",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
