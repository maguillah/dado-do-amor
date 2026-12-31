package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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
 * Motor de áudio 100% offline e gratuito.
 * Sintetiza música romântica suave (estilo caixinha de música / piano elétrico quente)
 * e efeitos sonoros delicados diretamente via AudioTrack, sem MP3 externos ou internet.
 */
class SoundEngine {

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var isAppActive: Boolean = true

    private var musicJob: Job? = null

    fun setMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        updateMusicLoop()
    }

    fun isMusicEnabled(): Boolean = musicEnabled

    fun setAppActive(active: Boolean) {
        isAppActive = active
        updateMusicLoop()
    }

    private fun updateMusicLoop() {
        if (musicEnabled && isAppActive) {
            if (musicJob?.isActive != true) {
                startMusicLoop()
            }
        } else {
            musicJob?.cancel()
            musicJob = null
        }
    }

    private fun startMusicLoop() {
        musicJob = scope.launch {
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)

            val track = runCatching {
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.play()
                val loopPcm = buildRomanticMusicLoop()
                val chunkSize = 1024
                var offset = 0
                while (isActive && musicEnabled && isAppActive) {
                    val remaining = loopPcm.size - offset
                    val toWrite = minOf(chunkSize, remaining)
                    track.write(loopPcm, offset, toWrite)
                    offset += toWrite
                    if (offset >= loopPcm.size) offset = 0
                }
            } catch (_: Throwable) {
                // Ignora falhas transitórias de áudio em dispositivos sem saída disponível
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
            }
        }
    }

    /**
     * Compõe uma progressão romântica suave de ~12.8 segundos:
     * Fmaj7 -> Dm7 -> Bbmaj7 -> Csus4/C7 com timbre delicado de caixinha de música.
     */
    private fun buildRomanticMusicLoop(): ShortArray {
        val bpm = 75.0
        val beatSec = 60.0 / bpm // 0.8s
        val totalBeats = 16
        val totalSamples = (totalBeats * beatSec * sampleRate).toInt()
        val mix = FloatArray(totalSamples)

        // Frequências em Hz
        val f3 = 174.61; val g3 = 196.00; val a3 = 220.00; val bb3 = 233.08
        val c4 = 261.63; val d4 = 293.66; val e4 = 329.63; val f4 = 349.23
        val g4 = 392.00; val a4 = 440.00; val bb4 = 466.16; val c5 = 523.25
        val d5 = 587.33; val e5 = 659.25

        // Pads suaves (baixo e terças)
        addPadChord(mix, 0.0 * beatSec, 4.0 * beatSec, doubleArrayOf(f3, a3, c4, e4), 0.055f)
        addPadChord(mix, 4.0 * beatSec, 4.0 * beatSec, doubleArrayOf(d4 / 2, a3, c4, f4), 0.055f)
        addPadChord(mix, 8.0 * beatSec, 4.0 * beatSec, doubleArrayOf(bb3 / 2, f3, a3, d4), 0.055f)
        addPadChord(mix, 12.0 * beatSec, 4.0 * beatSec, doubleArrayOf(c4 / 2, g3, bb3, e4), 0.055f)

        // Melodia delicada estilo caixinha de música / celesta
        val melody = listOf(
            0.0 to a4, 0.5 to c5, 1.0 to e5, 2.0 to d5, 2.5 to c5, 3.0 to a4,
            4.0 to f4, 4.5 to a4, 5.0 to c5, 6.0 to d5, 7.0 to c5,
            8.0 to d5, 8.5 to f4, 9.0 to a4, 10.0 to c5, 10.5 to bb4, 11.0 to a4,
            12.0 to g4, 12.5 to c5, 13.0 to e5, 14.0 to d5, 14.5 to c5, 15.0 to g4
        )
        for ((beat, freq) in melody) {
            addMusicBoxNote(mix, beat * beatSec, 2.3 * beatSec, freq, 0.09f)
        }

        // Arpejo bem baixinho
        val arps = listOf(
            0.0 to f4, 1.0 to c4, 2.0 to e4, 3.0 to c4,
            4.0 to d4, 5.0 to a3, 6.0 to f4, 7.0 to a3,
            8.0 to bb3, 9.0 to f3, 10.0 to d4, 11.0 to f3,
            12.0 to c4, 13.0 to g3, 14.0 to e4, 15.0 to g3
        )
        for ((beat, freq) in arps) {
            addMusicBoxNote(mix, beat * beatSec, 1.8 * beatSec, freq, 0.045f)
        }

        // Pequeno crossfade nas pontas para loop imperceptível
        val fadeSamples = (0.08 * sampleRate).toInt()
        for (i in 0 until fadeSamples) {
            val factor = i.toFloat() / fadeSamples
            mix[i] *= factor
            mix[totalSamples - 1 - i] *= factor
        }

        return mixToPcm(mix)
    }

    private fun addMusicBoxNote(
        mix: FloatArray,
        startSec: Double,
        durationSec: Double,
        freq: Double,
        amp: Float
    ) {
        val start = (startSec * sampleRate).toInt()
        val count = (durationSec * sampleRate).toInt()
        val attack = (0.012 * sampleRate).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val idx = start + i
            if (idx >= mix.size) break
            val t = i.toDouble() / sampleRate
            val env = if (i < attack) i.toFloat() / attack else exp(-t * 2.1).toFloat()
            val sample = (
                0.78 * sin(2.0 * PI * freq * t) +
                0.16 * sin(2.0 * PI * freq * 2.0 * t) * exp(-t * 4.0) +
                0.06 * sin(2.0 * PI * freq * 3.0 * t) * exp(-t * 6.0)
            ).toFloat()
            mix[idx] += sample * env * amp
        }
    }

    private fun addPadChord(
        mix: FloatArray,
        startSec: Double,
        durationSec: Double,
        freqs: DoubleArray,
        amp: Float
    ) {
        val start = (startSec * sampleRate).toInt()
        val count = (durationSec * sampleRate).toInt()
        val fade = (0.45 * sampleRate).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val idx = start + i
            if (idx >= mix.size) break
            val t = i.toDouble() / sampleRate
            val env = when {
                i < fade -> i.toFloat() / fade
                i > count - fade -> (count - i).toFloat() / fade
                else -> 1f
            }
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            mix[idx] += (sum / freqs.size).toFloat() * env * amp
        }
    }

    fun playDiceRoll() {
        playEffect {
            val duration = 0.92
            val mix = FloatArray((duration * sampleRate).toInt())
            // Toques suaves de dado rolando em madeira acolchoada
            val clickTimes = doubleArrayOf(0.04, 0.12, 0.21, 0.30, 0.41, 0.54, 0.69)
            val random = Random(42)
            for ((index, time) in clickTimes.withIndex()) {
                val start = (time * sampleRate).toInt()
                val clickLen = (0.045 * sampleRate).toInt()
                val baseFreq = 240.0 + index * 22.0
                val volume = 0.22f - index * 0.015f
                for (i in 0 until clickLen) {
                    val idx = start + i
                    if (idx >= mix.size) break
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 68.0).toFloat()
                    val tone = sin(2.0 * PI * baseFreq * t) + 0.25 * (random.nextFloat() * 2f - 1f)
                    mix[idx] += tone.toFloat() * env * volume
                }
            }
            // Brilho dourado suave no final da rolagem
            addMusicBoxNote(mix, 0.68, 0.24, 659.25, 0.11f)
            addMusicBoxNote(mix, 0.74, 0.18, 880.0, 0.09f)
            mix
        }
    }

    fun playSuccess() {
        playEffect {
            val mix = FloatArray((1.35 * sampleRate).toInt())
            val notes = listOf(0.0 to 523.25, 0.08 to 659.25, 0.16 to 783.99, 0.26 to 1046.50)
            for ((t, f) in notes) {
                addMusicBoxNote(mix, t, 0.95, f, 0.19f)
            }
            mix
        }
    }

    fun playHint() {
        playEffect {
            val mix = FloatArray((0.75 * sampleRate).toInt())
            addMusicBoxNote(mix, 0.0, 0.45, 587.33, 0.14f)
            addMusicBoxNote(mix, 0.14, 0.55, 440.0, 0.12f)
            mix
        }
    }

    fun playFaceLit(side: Int) {
        playEffect {
            val mix = FloatArray((0.95 * sampleRate).toInt())
            val scale = doubleArrayOf(523.25, 587.33, 659.25, 783.99, 880.0, 1046.50)
            val root = scale[(side - 1).coerceIn(0, 5)]
            addMusicBoxNote(mix, 0.0, 0.85, root, 0.18f)
            addMusicBoxNote(mix, 0.06, 0.8, root * 1.5, 0.10f)
            mix
        }
    }

    fun playHoldPulse(progress: Float) {
        playEffect {
            val mix = FloatArray((0.18 * sampleRate).toInt())
            val freq = 340.0 + progress.coerceIn(0f, 1f) * 320.0
            addMusicBoxNote(mix, 0.0, 0.17, freq, 0.11f)
            mix
        }
    }

    fun playExplosion() {
        playEffect {
            val duration = 2.4
            val mix = FloatArray((duration * sampleRate).toInt())
            val random = Random(7)

            // Crescendo suave de tensão antes da abertura (0 -> 0.55s)
            val swellSamples = (0.55 * sampleRate).toInt()
            for (i in 0 until swellSamples) {
                val p = i.toFloat() / swellSamples
                val t = i.toDouble() / sampleRate
                val f = 130.0 + p * 260.0
                mix[i] += sin(2.0 * PI * f * t).toFloat() * p * p * 0.16f
            }

            // Explosão mágica cintilante (0.55s em diante)
            val burstStart = swellSamples
            val burstLen = (1.1 * sampleRate).toInt()
            for (i in 0 until burstLen) {
                val idx = burstStart + i
                if (idx >= mix.size) break
                val t = i.toDouble() / sampleRate
                val subEnv = exp(-t * 4.5).toFloat()
                val noiseEnv = exp(-t * 7.5).toFloat()
                val warmBass = sin(2.0 * PI * (92.0 * exp(-t * 1.2) + 46.0) * t)
                val shimmerNoise = (random.nextFloat() * 2f - 1f) * noiseEnv * 0.11f
                mix[idx] += (warmBass.toFloat() * subEnv * 0.28f) + shimmerNoise
            }

            // Cascata de acordes mágicos dourados
            val sparkleChord = listOf(
                0.55 to 523.25, 0.60 to 659.25, 0.66 to 783.99,
                0.74 to 987.77, 0.84 to 1046.50, 0.96 to 1318.51,
                1.10 to 1567.98
            )
            for ((t, f) in sparkleChord) {
                addMusicBoxNote(mix, t, 1.35, f, 0.14f)
            }
            mix
        }
    }

    private fun playEffect(generator: () -> FloatArray) {
        if (!isAppActive) return
        scope.launch {
            val pcm = mixToPcm(generator())
            val bufferBytes = (pcm.size * 2).coerceAtLeast(1024)
            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            try {
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (pcm.size.toLong() * 1000L / sampleRate) + 120L
                kotlinx.coroutines.delay(sleepMs)
            } catch (_: Throwable) {
                // Ignora falhas de hardware de áudio silenciosamente
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun mixToPcm(mix: FloatArray): ShortArray {
        val out = ShortArray(mix.size)
        for (i in mix.indices) {
            val clamped = mix[i].coerceIn(-0.98f, 0.98f)
            out[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    fun release() {
        musicJob?.cancel()
        musicJob = null
        scope.cancel()
    }
}
