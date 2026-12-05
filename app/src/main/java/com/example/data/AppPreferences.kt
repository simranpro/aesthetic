package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SoundConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.aestheticDataStore by preferencesDataStore(name = "aesthetic_keys_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val SOUND_CONFIG_JSON = stringPreferencesKey("sound_config_json")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    }

    val activeThemeId: Flow<String> = context.aestheticDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_THEME_ID] ?: ThemePresets.DEFAULT_ACTIVE_THEME_ID
    }

    val soundConfig: Flow<SoundConfig> = context.aestheticDataStore.data.map { prefs ->
        val raw = prefs[Keys.SOUND_CONFIG_JSON]
        if (raw.isNullOrBlank()) SoundConfig() else ThemeJsonCodec.decodeSoundConfig(raw)
    }

    val darkModeEnabled: Flow<Boolean> = context.aestheticDataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE_ENABLED] ?: false
    }

    suspend fun setActiveThemeId(themeId: String) {
        context.aestheticDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME_ID] = themeId
        }
    }

    suspend fun saveSoundConfig(config: SoundConfig) {
        context.aestheticDataStore.edit { prefs ->
            prefs[Keys.SOUND_CONFIG_JSON] = ThemeJsonCodec.encodeSoundConfig(config)
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.aestheticDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE_ENABLED] = enabled
        }
    }
}
