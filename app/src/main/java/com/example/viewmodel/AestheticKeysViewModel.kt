package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KeySoundEngine
import com.example.data.AestheticKeysDatabase
import com.example.data.AppPreferences
import com.example.data.ThemePresets
import com.example.data.ThemeRepository
import com.example.model.HapticStrength
import com.example.model.KeyboardTheme
import com.example.model.SoundConfig
import com.example.model.SoundProfile
import com.example.model.SpecialKeyType
import com.example.model.ThemeCategory
import java.util.UUID
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AestheticKeysUiState(
    val allThemes: List<KeyboardTheme> = emptyList(),
    val activeTheme: KeyboardTheme = ThemePresets.curatedThemes().first(),
    val soundConfig: SoundConfig = SoundConfig(),
    val darkModeEnabled: Boolean = false,
    val searchQuery: String = "",
    val selectedCategory: ThemeCategory? = null,
    val isReady: Boolean = false,
) {
    val featuredThemes: List<KeyboardTheme>
        get() = allThemes.filter { it.isFeatured }

    val trendingThemes: List<KeyboardTheme>
        get() = allThemes.filter { it.isTrending }

    val recentlyAddedThemes: List<KeyboardTheme>
        get() = allThemes.sortedByDescending { it.createdAt }.take(8)

    val favoriteThemes: List<KeyboardTheme>
        get() = allThemes.filter { it.isFavorite }

    val communityThemes: List<KeyboardTheme>
        get() = allThemes.filter { it.isCommunityTheme }

    val userCreatedThemes: List<KeyboardTheme>
        get() = allThemes.filter { it.isUserCreated }

    val filteredThemes: List<KeyboardTheme>
        get() {
            val q = searchQuery.trim()
            return allThemes.filter { theme ->
                val matchesCat = selectedCategory == null || theme.matchesCategory(selectedCategory)
                val matchesQuery = q.isEmpty() ||
                    theme.name.contains(q, ignoreCase = true) ||
                    theme.subtitle.contains(q, ignoreCase = true) ||
                    theme.authorName.contains(q, ignoreCase = true) ||
                    theme.authorHandle.contains(q, ignoreCase = true) ||
                    theme.primaryCategory.displayName.contains(q, ignoreCase = true) ||
                    theme.secondaryCategories.any {
                        ThemeCategory.fromName(it).displayName.contains(q, ignoreCase = true)
                    }
                matchesCat && matchesQuery
            }
        }
}

class AestheticKeysViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AestheticKeysDatabase.getInstance(application)
    private val preferences = AppPreferences(application)
    private val repository = ThemeRepository(database.themeDao(), preferences)
    val soundEngine = KeySoundEngine(application)

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<ThemeCategory?>(null)

    private val _studioDraft = MutableStateFlow(ThemePresets.curatedThemes().first())
    val studioDraft: StateFlow<KeyboardTheme> = _studioDraft.asStateFlow()

    private val _selectedStudioKeyId = MutableStateFlow<String?>("Q")
    val selectedStudioKeyId: StateFlow<String?> = _selectedStudioKeyId.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents = _snackbarEvents.asSharedFlow()

    val uiState: StateFlow<AestheticKeysUiState> = combine(
        repository.allThemes,
        repository.activeThemeId,
        repository.soundConfig,
        repository.darkModeEnabled,
        combine(searchQuery, selectedCategory) { q, cat -> q to cat },
    ) { themes, activeId, sound, dark, filterPair ->
        val fallback = ThemePresets.curatedThemes().first()
        val resolvedActive = themes.firstOrNull { it.id == activeId }
            ?: themes.firstOrNull()
            ?: fallback
        AestheticKeysUiState(
            allThemes = themes,
            activeTheme = resolvedActive,
            soundConfig = sound,
            darkModeEnabled = dark,
            searchQuery = filterPair.first,
            selectedCategory = filterPair.second,
            isReady = themes.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AestheticKeysUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensurePresetsSeeded()
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: ThemeCategory?) {
        selectedCategory.value = category
    }

    fun applyTheme(theme: KeyboardTheme) {
        viewModelScope.launch {
            repository.applyTheme(theme.id)
            _snackbarEvents.tryEmit("Applied \"${theme.name}\"")
        }
    }

    fun toggleFavorite(theme: KeyboardTheme) {
        viewModelScope.launch {
            repository.toggleFavorite(theme)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkModeEnabled(!uiState.value.darkModeEnabled)
        }
    }

    fun openThemeInStudio(theme: KeyboardTheme) {
        _studioDraft.value = theme
    }

    fun startNewThemeFromScratch() {
        val blank = ThemePresets.createBlankStarter(
            id = "user_${UUID.randomUUID()}",
            name = "My Aesthetic Vibe",
        )
        _studioDraft.value = blank
    }

    fun updateStudioDraft(transform: (KeyboardTheme) -> KeyboardTheme) {
        _studioDraft.update(transform)
    }

    fun selectStudioKey(keyId: String?) {
        _selectedStudioKeyId.value = keyId
    }

    fun saveStudioDraft(applyImmediately: Boolean = true) {
        val draft = _studioDraft.value
        val toSave = draft.copy(
            name = draft.name.trim().ifBlank { "Custom Aesthetic" },
            isUserCreated = true,
            authorName = if (draft.isUserCreated) draft.authorName else "You",
            authorHandle = if (draft.isUserCreated) draft.authorHandle else "@you",
            createdAt = if (draft.isUserCreated) draft.createdAt else System.currentTimeMillis(),
            id = if (draft.id.startsWith("preset_")) "user_${UUID.randomUUID()}" else draft.id,
        )
        viewModelScope.launch {
            val saved = repository.saveTheme(toSave)
            _studioDraft.value = saved
            if (applyImmediately) {
                repository.applyTheme(saved.id)
            }
            _snackbarEvents.tryEmit("Saved \"${saved.name}\" locally")
        }
    }

    fun duplicateTheme(source: KeyboardTheme, openInStudio: Boolean = false) {
        viewModelScope.launch {
            val copy = repository.duplicateTheme(source)
            if (openInStudio) {
                _studioDraft.value = copy
            }
            _snackbarEvents.tryEmit("Duplicated as \"${copy.name}\"")
        }
    }

    fun deleteTheme(theme: KeyboardTheme) {
        viewModelScope.launch {
            repository.deleteTheme(theme.id)
            if (uiState.value.activeTheme.id == theme.id) {
                repository.applyTheme(ThemePresets.DEFAULT_ACTIVE_THEME_ID)
            }
            _snackbarEvents.tryEmit("Removed \"${theme.name}\"")
        }
    }

    fun exportThemeJson(theme: KeyboardTheme): String = repository.exportThemeToJson(theme)

    fun importThemeJson(rawJson: String, onSuccess: (KeyboardTheme) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.importThemeFromJson(rawJson)
            result.onSuccess { imported ->
                _studioDraft.value = imported
                repository.applyTheme(imported.id)
                _snackbarEvents.tryEmit("Imported & applied \"${imported.name}\"")
                onSuccess(imported)
            }.onFailure { err ->
                _snackbarEvents.tryEmit(err.message ?: "Could not import theme JSON")
            }
        }
    }

    fun updateSoundConfig(transform: (SoundConfig) -> SoundConfig) {
        val updated = transform(uiState.value.soundConfig)
        viewModelScope.launch {
            repository.saveSoundConfig(updated)
        }
    }

    fun playKeyFeedback(keyType: SpecialKeyType) {
        soundEngine.playKeyFeedback(uiState.value.soundConfig, keyType)
    }

    fun previewSoundProfile(profile: SoundProfile) {
        val cfg = uiState.value.soundConfig
        soundEngine.previewProfile(profile, cfg.masterVolume, cfg.customSoundUri)
    }

    fun previewHaptic(strength: HapticStrength) {
        soundEngine.previewHaptic(strength)
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }
}
