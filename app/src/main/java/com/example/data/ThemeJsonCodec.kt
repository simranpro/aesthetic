package com.example.data

import com.example.model.KeyboardTheme
import com.example.model.SoundConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object ThemeJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val themeAdapter = moshi.adapter(KeyboardTheme::class.java).indent("  ")
    private val soundAdapter = moshi.adapter(SoundConfig::class.java)

    fun encodeTheme(theme: KeyboardTheme): String = themeAdapter.toJson(theme)

    fun decodeTheme(json: String): Result<KeyboardTheme> = runCatching {
        val parsed = themeAdapter.fromJson(json.trim())
            ?: error("Theme JSON is empty or invalid.")
        require(parsed.name.isNotBlank()) { "Theme name cannot be blank." }
        parsed
    }

    fun encodeSoundConfig(config: SoundConfig): String = soundAdapter.toJson(config)

    fun decodeSoundConfig(json: String): SoundConfig =
        runCatching { soundAdapter.fromJson(json) }.getOrNull() ?: SoundConfig()
}
