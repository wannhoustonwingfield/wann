package com.example.core

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.AmbientSoundType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure offline AudioTrack synthesizer for brown noise, soft rain, and muted shutdown chime.
 * Zero external files, zero streaming, zero ads.
 */
class AmbientAudioEngine {
    private val sampleRate = 22_050
    private var playJob: Job? = null
    private var audioTrack: AudioTrack? = null

    @Volatile
    private var currentVolume: Float = 0.25f

    @Volatile
    private var currentType: AmbientSoundType = AmbientSoundType.BROWN_NOISE

    @Volatile
    private var running: Boolean = false

    val isPlaying: Boolean get() = running

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
    }

    fun setSoundType(type: AmbientSoundType) {
        currentType = type
    }

    fun start(scope: CoroutineScope, type: AmbientSoundType, volume: Float) {
        currentType = type
        currentVolume = volume.coerceIn(0f, 1f)
        if (running) return
        running = true

        playJob = scope.launch(Dispatchers.Default) {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Exception) {
                running = false
                return@launch
            }

            audioTrack = track
            try {
                track.play()
                val buffer = ShortArray(2048)
                val rng = Random(System.currentTimeMillis())
                var lastBrown = 0.0
                var rainLp1 = 0.0
                var rainLp2 = 0.0
                var rainDropEnv = 0.0

                while (isActive && running) {
                    val vol = currentVolume
                    val mode = currentType
                    for (i in buffer.indices) {
                        val white = rng.nextDouble() * 2.0 - 1.0
                        val sample = when (mode) {
                            AmbientSoundType.BROWN_NOISE -> {
                                // Smooth integrated brown noise
                                lastBrown = (lastBrown + 0.025 * white) / 1.025
                                (lastBrown * 3.2).coerceIn(-0.95, 0.95)
                            }
                            AmbientSoundType.RAIN -> {
                                // Soft low-pass filtered steady rain + occasional subtle drop
                                rainLp1 = 0.88 * rainLp1 + 0.12 * white
                                rainLp2 = 0.72 * rainLp2 + 0.28 * rainLp1
                                if (rng.nextInt(1400) == 0) {
                                    rainDropEnv = 0.22 + rng.nextDouble() * 0.18
                                }
                                rainDropEnv *= 0.992
                                ((rainLp2 * 1.15) + (white * rainDropEnv)).coerceIn(-0.95, 0.95)
                            }
                        }
                        buffer[i] = (sample * vol * 0.55 * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Exception) {
                // Safe stop
            } finally {
                try {
                    track.pause()
                    track.flush()
                    track.release()
                } catch (_: Exception) {
                }
                if (audioTrack === track) audioTrack = null
                running = false
            }
        }
    }

    fun stop() {
        running = false
        playJob?.cancel()
        playJob = null
    }

    /**
     * Gentle muted singing-bowl style chime used at 20:45 shutdown or timer completion.
     */
    fun playMutedChime(scope: CoroutineScope) {
        scope.launch(Dispatchers.Default) {
            val durationSec = 2.2
            val totalSamples = (sampleRate * durationSec).toInt()
            val samples = ShortArray(totalSamples)
            val baseFreq = 261.63 // Soft C4 muted tone
            val harmonicFreq = 392.0 // Gentle G4 fifth
            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.04).coerceAtMost(1.0)
                val decay = exp(-2.1 * t)
                val wave = 0.65 * sin(2.0 * PI * baseFreq * t) +
                    0.22 * sin(2.0 * PI * harmonicFreq * t) * exp(-1.2 * t)
                samples[i] = (wave * attack * decay * 0.35 * Short.MAX_VALUE).toInt().toShort()
            }

            val track = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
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
                    .setBufferSizeInBytes(totalSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } catch (_: Exception) {
                return@launch
            }

            try {
                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep((durationSec * 1000).toLong() + 100L)
            } catch (_: Exception) {
            } finally {
                try {
                    track.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
