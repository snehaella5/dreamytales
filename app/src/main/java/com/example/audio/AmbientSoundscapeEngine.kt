package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.data.SoundscapeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Real-time procedural ambient soundscape synthesizer backed by Android AudioTrack.
 * Generates soft twilight pads, filtered night rain, or lullaby music box chimes with zero external audio files.
 */
class AmbientSoundscapeEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playJob: Job? = null
    private var currentMode: SoundscapeMode = SoundscapeMode.OFF

    fun setMode(mode: SoundscapeMode) {
        if (currentMode == mode) return
        currentMode = mode
        stopPlayback()
        if (mode == SoundscapeMode.OFF) return

        playJob = scope.launch {
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val chunk = ShortArray(1024)
                var sampleIndex = 0L
                val rng = Random(42)
                var rainLP1 = 0.0
                var rainLP2 = 0.0
                val pentatonic = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.5, 659.25, 783.99)
                var noteStart = 0L
                var noteFreq = pentatonic[0]
                var noteIdx = 0

                while (isActive) {
                    for (i in chunk.indices) {
                        val t = sampleIndex.toDouble() / sampleRate
                        val rawSample = when (mode) {
                            SoundscapeMode.STARLIGHT -> {
                                val breath = 0.55 + 0.45 * sin(2.0 * PI * 0.09 * t)
                                val d = sin(2.0 * PI * 146.83 * t) * 0.28 +
                                    sin(2.0 * PI * 220.0 * t) * 0.20 +
                                    sin(2.0 * PI * 277.18 * t) * 0.14 +
                                    sin(2.0 * PI * 329.63 * t) * 0.12 +
                                    sin(2.0 * PI * 369.99 * t) * 0.08 * breath
                                d * 0.26 * (0.75 + 0.25 * sin(2.0 * PI * 0.05 * t))
                            }
                            SoundscapeMode.RAIN -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                rainLP1 = rainLP1 * 0.90 + white * 0.10
                                rainLP2 = rainLP2 * 0.78 + rainLP1 * 0.22
                                val swell = 0.75 + 0.25 * sin(2.0 * PI * 0.12 * t)
                                val droplet = if (sampleIndex % 13729L < 400L) {
                                    val dt = (sampleIndex % 13729L).toDouble() / sampleRate
                                    sin(2.0 * PI * 980.0 * dt) * exp(-dt * 40.0) * 0.08
                                } else 0.0
                                (rainLP2 * 0.85 * swell) + droplet
                            }
                            SoundscapeMode.MUSIC_BOX -> {
                                val interval = (sampleRate * 0.95).toLong()
                                if (sampleIndex - noteStart >= interval) {
                                    noteStart = sampleIndex
                                    noteIdx = (noteIdx + 1) % pentatonic.size
                                    noteFreq = pentatonic[noteIdx]
                                }
                                val dt = (sampleIndex - noteStart).toDouble() / sampleRate
                                val env = exp(-dt * 2.6)
                                val chime = sin(2.0 * PI * noteFreq * dt) * 0.65 +
                                    sin(2.0 * PI * noteFreq * 2.0 * dt) * 0.22 * exp(-dt * 5.0)
                                val bed = sin(2.0 * PI * 130.81 * t) * 0.11 + sin(2.0 * PI * 196.0 * t) * 0.08
                                (chime * env * 0.22) + bed
                            }
                            SoundscapeMode.OFF -> 0.0
                        }
                        val fadeIn = (sampleIndex.toDouble() / (sampleRate * 0.6)).coerceIn(0.0, 1.0)
                        val scaled = (rawSample * fadeIn * Short.MAX_VALUE * 0.55)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        chunk[i] = scaled.toShort()
                        sampleIndex++
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (e: Exception) {
                Log.w("Soundscape", "Ambient audio unavailable: ${e.message}")
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun stopPlayback() {
        playJob?.cancel()
        playJob = null
    }

    fun release() {
        stopPlayback()
        scope.cancel()
    }
}
