package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class ArcadeAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true
    @Volatile var vibrationEnabled: Boolean = true

    private var musicJob: Job? = null
    private val sampleRate = 22050

    fun startMusicLoop() {
        if (!musicEnabled || musicJob?.isActive == true) return
        musicJob = scope.launch {
            val melody = floatArrayOf(
                261.63f, 329.63f, 392.00f, 523.25f,
                392.00f, 329.63f, 293.66f, 349.23f,
                440.00f, 392.00f, 329.63f, 261.63f,
            )
            var index = 0
            while (isActive && musicEnabled) {
                playTone(
                    freqStart = melody[index % melody.size],
                    freqEnd = melody[index % melody.size],
                    durationMs = 240,
                    volume = 0.045f,
                    soft = true,
                )
                index++
                delay(340)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun setMusicState(enabled: Boolean) {
        musicEnabled = enabled
        if (enabled) startMusicLoop() else stopMusic()
    }

    fun playButtonClick() {
        if (sfxEnabled) scope.launch { playTone(520f, 700f, 45, 0.14f) }
        vibrate(14L, 50)
    }

    fun playBlockPlace(combo: Int) {
        if (!sfxEnabled) {
            vibrate(18L, 80)
            return
        }
        scope.launch {
            val base = 240f + (combo.coerceAtMost(10) * 32f)
            playTone(base, base * 1.18f, 95, 0.22f)
        }
        vibrate(18L, 85)
    }

    fun playPerfectStack(combo: Int) {
        if (sfxEnabled) {
            scope.launch {
                val semitones = (combo - 1).coerceIn(0, 12)
                val freq = 440f * Math.pow(2.0, semitones / 12.0).toFloat()
                playTone(freq, freq * 1.02f, 110, 0.24f)
                delay(55)
                playTone(freq * 1.25f, freq * 1.5f, 150, 0.22f)
            }
        }
        vibrate(32L, 140)
    }

    fun playSliceFall() {
        if (sfxEnabled) scope.launch { playTone(300f, 120f, 120, 0.12f) }
    }

    fun playCoinCollect() {
        if (sfxEnabled) {
            scope.launch {
                playTone(987f, 987f, 70, 0.18f)
                delay(50)
                playTone(1318f, 1360f, 130, 0.20f)
            }
        }
        vibrate(16L, 70)
    }

    fun playLevelComplete() {
        if (sfxEnabled) {
            scope.launch {
                val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
                for (n in notes) {
                    playTone(n, n, 120, 0.22f)
                    delay(95)
                }
            }
        }
        vibrate(60L, 180)
    }

    fun playGameOver() {
        if (sfxEnabled) {
            scope.launch {
                playTone(330f, 260f, 160, 0.20f)
                delay(120)
                playTone(246f, 160f, 280, 0.22f)
            }
        }
        vibrate(95L, 200)
    }

    private fun playTone(
        freqStart: Float,
        freqEnd: Float,
        durationMs: Int,
        volume: Float,
        soft: Boolean = false,
    ) {
        val count = (sampleRate * (durationMs / 1000f)).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = if (soft) {
                sin(PI * t).toFloat()
            } else {
                exp((-3.8 * t)).toFloat() * (1f - (1f - t * 20f).coerceAtLeast(0f))
            }
            val wave = if (soft) sin(phase) else sin(phase) * 0.78 + sin(phase * 2.0) * 0.22
            val sample = (wave * env * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
        }

        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 30L)
            track.release()
        } catch (_: Throwable) {
            // Audio unavailable in headless environments — safely ignore
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Ignore haptic errors gracefully
        }
    }

    fun release() {
        stopMusic()
    }
}
