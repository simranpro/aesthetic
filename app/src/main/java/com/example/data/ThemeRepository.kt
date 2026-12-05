package com.example.data

import com.example.model.KeyboardTheme
import com.example.model.SoundConfig
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ThemeRepository(
    private val themeDao: ThemeDao,
    private val appPreferences: AppPreferences,
) {
    val allThemes: Flow<List<KeyboardTheme>> = themeDao.observeAllThemes().map { entities ->
        entities.mapNotNull { entity ->
            ThemeJsonCodec.decodeTheme(entity.themeJson).getOrNull()?.copy(
                isFavorite = entity.isFavorite,
            )
        }
    }

    val activeThemeId: Flow<String> = appPreferences.activeThemeId
    val soundConfig: Flow<SoundConfig> = appPreferences.soundConfig
    val darkModeEnabled: Flow<Boolean> = appPreferences.darkModeEnabled

    suspend fun ensurePresetsSeeded() {
        if (themeDao.countThemes() == 0) {
            val entities = ThemePresets.curatedThemes().map { it.toEntity() }
            themeDao.upsertThemes(entities)
        }
    }

    suspend fun applyTheme(themeId: String) {
        appPreferences.setActiveThemeId(themeId)
    }

    suspend fun saveTheme(theme: KeyboardTheme): KeyboardTheme {
        val normalized = theme.copy(
            id = theme.id.ifBlank { "user_${UUID.randomUUID()}" },
            createdAt = if (theme.createdAt <= 0L) System.currentTimeMillis() else theme.createdAt,
        )
        themeDao.upsertTheme(normalized.toEntity())
        return normalized
    }

    suspend fun duplicateTheme(source: KeyboardTheme): KeyboardTheme {
        val copy = source.copy(
            id = "user_${UUID.randomUUID()}",
            name = "${source.name} Copy",
            authorName = "You",
            authorHandle = "@you",
            isUserCreated = true,
            isCommunityTheme = false,
            isFeatured = false,
            isTrending = false,
            createdAt = System.currentTimeMillis(),
        )
        themeDao.upsertTheme(copy.toEntity())
        return copy
    }

    suspend fun toggleFavorite(theme: KeyboardTheme) {
        val updated = theme.copy(isFavorite = !theme.isFavorite)
        themeDao.updateFavorite(
            id = updated.id,
            isFavorite = updated.isFavorite,
            updatedJson = ThemeJsonCodec.encodeTheme(updated),
        )
    }

    suspend fun deleteTheme(themeId: String) {
        themeDao.deleteThemeById(themeId)
    }

    fun exportThemeToJson(theme: KeyboardTheme): String = ThemeJsonCodec.encodeTheme(theme)

    suspend fun importThemeFromJson(rawJson: String): Result<KeyboardTheme> {
        val decoded = ThemeJsonCodec.decodeTheme(rawJson)
        return decoded.map { parsed ->
            val imported = parsed.copy(
                id = "import_${UUID.randomUUID()}",
                isUserCreated = true,
                createdAt = System.currentTimeMillis(),
            )
            themeDao.upsertTheme(imported.toEntity())
            imported
        }
    }

    suspend fun saveSoundConfig(config: SoundConfig) {
        appPreferences.saveSoundConfig(config)
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        appPreferences.setDarkModeEnabled(enabled)
    }

    private fun KeyboardTheme.toEntity(): ThemeEntity = ThemeEntity(
        id = id,
        name = name,
        category = category,
        isUserCreated = isUserCreated,
        isFavorite = isFavorite,
        isCommunityTheme = isCommunityTheme,
        createdAt = createdAt,
        themeJson = ThemeJsonCodec.encodeTheme(this),
    )
}
