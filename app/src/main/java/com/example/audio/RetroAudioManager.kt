package com.example.audio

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
import kotlin.math.sin

enum class SfxType {
    CLICK, SLASH, FIREBALL, HIT, HEAL, LEVEL_UP, CHEST, DODGE, BOSS_PHASE
}

/**
 * Synthesized 16-bit SNES-style retro audio & vibration feedback manager.
 */
class RetroAudioManager(context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    @Volatile var bgmVolume: Int = 65
    @Volatile var sfxVolume: Int = 85
    @Volatile var vibrationEnabled: Boolean = true

    private var bgmJob: Job? = null
    private val sampleRate = 22050

    fun playSfx(type: SfxType) {
        val vol = sfxVolume
        if (vol <= 0) return
        scope.launch {
            runCatching {
                val pcm = generateSfxPcm(type, vol / 100f)
                playPcmBuffer(pcm)
            }
        }
    }

    fun vibrate(durationMs: Long = 35L) {
        if (!vibrationEnabled) return
        runCatching {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(durationMs)
            }
        }
    }

    fun startBgm() {
        if (bgmJob?.isActive == true) return
        val melodyNotes = floatArrayOf(
            293.66f, 349.23f, 440.00f, 392.00f,
            349.23f, 329.63f, 293.66f, 220.00f,
            293.66f, 349.23f, 523.25f, 440.00f,
            392.00f, 349.23f, 329.63f, 293.66f
        )
        bgmJob = scope.launch {
            var idx = 0
            while (isActive) {
                val vol = bgmVolume
                if (vol > 0) {
                    runCatching {
                        val freq = melodyNotes[idx % melodyNotes.size]
                        val pcm = generateTonePcm(freq, 0.26f, (vol / 100f) * 0.16f, square = false)
                        playPcmBuffer(pcm)
                    }
                }
                idx++
                delay(320L)
            }
        }
    }

    fun stopBgm() {
        bgmJob?.cancel()
        bgmJob = null
    }

    private fun generateSfxPcm(type: SfxType, volume: Float): ShortArray {
        return when (type) {
            SfxType.CLICK -> generateTonePcm(660f, 0.05f, volume * 0.35f, square = true)
            SfxType.SLASH -> generateSweepPcm(520f, 180f, 0.12f, volume * 0.45f)
            SfxType.FIREBALL -> generateSweepPcm(280f, 640f, 0.18f, volume * 0.45f)
            SfxType.HIT -> generateSweepPcm(190f, 70f, 0.11f, volume * 0.50f)
            SfxType.DODGE -> generateSweepPcm(240f, 420f, 0.09f, volume * 0.30f)
            SfxType.HEAL -> generateArpeggioPcm(floatArrayOf(523f, 659f, 784f), 0.07f, volume * 0.38f)
            SfxType.CHEST -> generateArpeggioPcm(floatArrayOf(587f, 740f, 880f, 1174f), 0.06f, volume * 0.40f)
            SfxType.LEVEL_UP -> generateArpeggioPcm(floatArrayOf(440f, 554f, 659f, 880f, 1108f), 0.09f, volume * 0.45f)
            SfxType.BOSS_PHASE -> generateSweepPcm(120f, 480f, 0.32f, volume * 0.50f)
        }
    }

    private fun generateTonePcm(freq: Float, durationSec: Float, amp: Float, square: Boolean): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = 1f - (i.toFloat() / count)
            val s = sin(2.0 * PI * freq * t).toFloat()
            val wave = if (square) (if (s >= 0f) 1f else -1f) else s
            out[i] = (wave * env * amp * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSweepPcm(startFreq: Float, endFreq: Float, durationSec: Float, amp: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toFloat() / count
            val freq = startFreq + (endFreq - startFreq) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = (1f - frac)
            val wave = if (sin(phase) >= 0.0) 1f else -1f
            out[i] = (wave * env * amp * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateArpeggioPcm(freqs: FloatArray, noteDur: Float, amp: Float): ShortArray {
        val perNote = (sampleRate * noteDur).toInt().coerceAtLeast(1)
        val out = ShortArray(perNote * freqs.size)
        freqs.forEachIndexed { n, f ->
            val chunk = generateTonePcm(f, noteDur, amp, square = true)
            chunk.copyInto(out, destinationOffset = n * perNote)
        }
        return out
    }

    private fun playPcmBuffer(pcm: ShortArray) {
        val byteLen = pcm.size * 2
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
            .setBufferSizeInBytes(byteLen.coerceAtLeast(AudioTrack.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val ms = (pcm.size * 1000L / sampleRate) + 40L
        Thread.sleep(ms)
        runCatching {
            track.stop()
            track.release()
        }
    }
}
