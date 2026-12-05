package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.HapticStrength
import com.example.model.SoundConfig
import com.example.model.SoundProfile
import com.example.model.SpecialKeyType
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Low-latency synthesized acoustic key sound & haptic engine.
 * Synthesizes distinct PCM audio signatures for each built-in Sound Studio profile,
 * supports user-imported custom sound URIs via MediaPlayer, and triggers device haptics.
 */
class KeySoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val sampleRate = 22050
    private val audioExecutor = Executors.newSingleThreadExecutor()
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private var pianoStep = 0

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    fun playKeyFeedback(
        config: SoundConfig,
        keyType: SpecialKeyType = SpecialKeyType.LETTER,
    ) {
        if (config.hapticEnabled) {
            val shouldVibrate = !config.hapticOnSpecialKeysOnly || keyType != SpecialKeyType.LETTER
            if (shouldVibrate) {
                triggerHaptic(config.hapticStrengthEnum)
            }
        }
        if (!config.soundEnabled || config.masterVolume <= 0.01f) return

        val profile = config.resolveProfileFor(keyType)
        if (profile == SoundProfile.SILENT) return

        playProfile(
            profile = profile,
            volume = config.masterVolume,
            customUri = config.customSoundUri,
            keyType = keyType,
        )
    }

    fun previewProfile(
        profile: SoundProfile,
        volume: Float,
        customUri: String? = null,
    ) {
        if (profile == SoundProfile.SILENT) return
        playProfile(
            profile = profile,
            volume = volume.coerceIn(0.1f, 1f),
            customUri = customUri,
            keyType = SpecialKeyType.LETTER,
        )
    }

    fun previewHaptic(strength: HapticStrength) {
        triggerHaptic(strength)
    }

    private fun playProfile(
        profile: SoundProfile,
        volume: Float,
        customUri: String?,
        keyType: SpecialKeyType,
    ) {
        if (profile == SoundProfile.CUSTOM && !customUri.isNullOrBlank()) {
            playCustomSound(customUri, volume)
            return
        }

        val effectiveProfile = if (profile == SoundProfile.CUSTOM) SoundProfile.SOFT_TYPING else profile
        val pitchFactor = when (keyType) {
            SpecialKeyType.SPACEBAR -> 0.80f
            SpecialKeyType.ENTER -> 1.15f
            SpecialKeyType.BACKSPACE -> 0.90f
            SpecialKeyType.SHIFT -> 1.08f
            SpecialKeyType.EMOJI -> 1.24f
            else -> 1.0f
        }
        val cacheKey = if (effectiveProfile == SoundProfile.PIANO_CLICKS) {
            val step = pianoStep
            pianoStep = (pianoStep + 1) % 6
            "${effectiveProfile.name}_$step"
        } else {
            "${effectiveProfile.name}_${keyType.name}"
        }

        val samples = pcmCache.getOrPut(cacheKey) {
            synthesize(effectiveProfile, pitchFactor, pianoStep)
        }

        audioExecutor.execute {
            playPcmSamples(samples, volume)
        }
    }

    private fun playCustomSound(uriString: String, volume: Float) {
        audioExecutor.execute {
            runCatching {
                val player = MediaPlayer()
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                player.setDataSource(appContext, Uri.parse(uriString))
                player.setVolume(volume, volume)
                player.setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                }
                player.setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    true
                }
                player.prepare()
                player.start()
            }
        }
    }

    private fun playPcmSamples(samples: ShortArray, volume: Float) {
        runCatching {
            val byteSize = samples.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteSize)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.setVolume(volume.coerceIn(0f, 1f))
            track.play()
            val durationMs = ((samples.size.toFloat() / sampleRate) * 1000L).toLong() + 30L
            Thread.sleep(durationMs.coerceIn(45L, 260L))
            track.stop()
            track.release()
        }
    }

    private fun synthesize(profile: SoundProfile, pitchFactor: Float, step: Int): ShortArray {
        val durationSec = when (profile) {
            SoundProfile.SOFT_TYPING -> 0.042
            SoundProfile.MECHANICAL -> 0.055
            SoundProfile.BUBBLE_POP -> 0.075
            SoundProfile.TYPEWRITER -> 0.068
            SoundProfile.PIANO_CLICKS -> 0.145
            SoundProfile.CARTOON_CLICKS -> 0.080
            SoundProfile.GLASS_TAPPING -> 0.115
            SoundProfile.DIGITAL -> 0.060
            else -> 0.045
        }
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        val rng = Random(profile.ordinal * 997 + step * 31)

        // Pentatonic scale for Piano Clicks (C5, D5, E5, G5, A5, C6)
        val pentatonic = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val sample = when (profile) {
                SoundProfile.SOFT_TYPING -> {
                    val env = exp(-t * 95.0)
                    val thock = sin(2.0 * PI * (240.0 * pitchFactor) * t) * 0.72
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 210.0) * 0.28
                    (thock + noise) * env
                }
                SoundProfile.MECHANICAL -> {
                    val clickEnv = exp(-t * 260.0)
                    val bodyEnv = exp(-t * 72.0)
                    val click = (sin(2.0 * PI * (2350.0 * pitchFactor) * t) + (rng.nextDouble() * 2.0 - 1.0) * 0.5) * clickEnv * 0.55
                    val thock = sin(2.0 * PI * (380.0 * pitchFactor) * t) * bodyEnv * 0.65
                    click + thock
                }
                SoundProfile.BUBBLE_POP -> {
                    val env = exp(-t * 48.0) * (1.0 - exp(-t * 420.0))
                    val freq = (360.0 + t * 5200.0) * pitchFactor
                    sin(2.0 * PI * freq * t) * env * 0.92
                }
                SoundProfile.TYPEWRITER -> {
                    val snapEnv = exp(-t * 170.0)
                    val metalEnv = exp(-t * 58.0)
                    val noise = (rng.nextDouble() * 2.0 - 1.0) * snapEnv * 0.68
                    val clack = sin(2.0 * PI * (1480.0 * pitchFactor) * t) * metalEnv * 0.42 +
                        sin(2.0 * PI * (610.0 * pitchFactor) * t) * snapEnv * 0.35
                    noise + clack
                }
                SoundProfile.PIANO_CLICKS -> {
                    val baseFreq = pentatonic[step % pentatonic.size] * pitchFactor
                    val env = exp(-t * 24.0) * (1.0 - exp(-t * 500.0))
                    val fundamental = sin(2.0 * PI * baseFreq * t) * 0.68
                    val harmonic2 = sin(2.0 * PI * baseFreq * 2.0 * t) * 0.24 * exp(-t * 36.0)
                    val harmonic3 = sin(2.0 * PI * baseFreq * 3.0 * t) * 0.10 * exp(-t * 55.0)
                    (fundamental + harmonic2 + harmonic3) * env
                }
                SoundProfile.CARTOON_CLICKS -> {
                    val env = exp(-t * 40.0)
                    val freq = (480.0 + sin(t * 90.0) * 280.0 + t * 2400.0) * pitchFactor
                    sin(2.0 * PI * freq * t) * env * 0.85
                }
                SoundProfile.GLASS_TAPPING -> {
                    val env = exp(-t * 34.0)
                    val f1 = 2280.0 * pitchFactor
                    val f2 = 3420.0 * pitchFactor
                    val f3 = 5120.0 * pitchFactor
                    (sin(2.0 * PI * f1 * t) * 0.55 +
                        sin(2.0 * PI * f2 * t) * 0.30 * exp(-t * 48.0) +
                        sin(2.0 * PI * f3 * t) * 0.18 * exp(-t * 80.0)) * env
                }
                SoundProfile.DIGITAL -> {
                    val env = exp(-t * 68.0)
                    val freq = (1180.0 - t * 3600.0).coerceAtLeast(520.0) * pitchFactor
                    val raw = sin(2.0 * PI * freq * t)
                    val softSquare = (raw * 1.4).coerceIn(-0.9, 0.9)
                    softSquare * env * 0.65
                }
                else -> 0.0
            }
            buffer[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.78).toInt().toShort()
        }
        return buffer
    }

    private fun triggerHaptic(strength: HapticStrength) {
        val vib = vibrator ?: return
        runCatching {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(strength.durationMs, strength.amplitude))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(strength.durationMs)
            }
        }
    }

    fun release() {
        audioExecutor.shutdownNow()
    }
}
