package com.example.game

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural retro-arcade sound synthesizer (no external audio assets required).
 */
class SoundEffects {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    fun playTap() = playToneSequence(listOf(Tone(520.0, 0.045, 0.22)))

    fun playSneakTick() = playToneSequence(listOf(Tone(340.0 + Random.nextDouble(-20.0, 40.0), 0.035, 0.12)))

    fun playHide() = playToneSequence(listOf(Tone(280.0, 0.06, 0.2), Tone(190.0, 0.06, 0.16)))

    fun playPickup() = playToneSequence(
        listOf(
            Tone(784.0, 0.055, 0.24),
            Tone(1046.5, 0.075, 0.28),
            Tone(1318.5, 0.11, 0.3)
        )
    )

    fun playUpgrade() = playToneSequence(
        listOf(
            Tone(440.0, 0.06, 0.26),
            Tone(554.37, 0.06, 0.26),
            Tone(659.25, 0.07, 0.28),
            Tone(880.0, 0.16, 0.32)
        )
    )

    fun playEvent(isPositive: Boolean) {
        if (isPositive) {
            playToneSequence(listOf(Tone(620.0, 0.07, 0.22), Tone(930.0, 0.11, 0.26)))
        } else {
            playToneSequence(listOf(Tone(290.0, 0.09, 0.26, square = true), Tone(220.0, 0.13, 0.28, square = true)))
        }
    }

    fun playTntBoom() = playToneSequence(
        listOf(
            Tone(160.0, 0.08, 0.38, noise = true),
            Tone(110.0, 0.14, 0.36, noise = true),
            Tone(75.0, 0.18, 0.28, square = true)
        )
    )

    fun playWarning() = playToneSequence(
        listOf(
            Tone(660.0, 0.07, 0.25),
            Tone(880.0, 0.09, 0.28)
        )
    )

    fun playCaught() = playToneSequence(
        listOf(
            Tone(330.0, 0.10, 0.35, square = true),
            Tone(240.0, 0.12, 0.35, square = true),
            Tone(165.0, 0.22, 0.35, square = true)
        )
    )

    fun playGadget(type: GadgetType) {
        when (type) {
            GadgetType.CAT -> playToneSequence(
                listOf(Tone(740.0, 0.09, 0.25), Tone(980.0, 0.11, 0.28), Tone(620.0, 0.10, 0.2))
            )
            GadgetType.SODA -> playToneSequence(
                listOf(Tone(420.0, 0.05, 0.2), Tone(900.0, 0.06, 0.18, noise = true), Tone(520.0, 0.09, 0.2))
            )
            GadgetType.ROUTER -> playToneSequence(
                listOf(Tone(580.0, 0.06, 0.25, square = true), Tone(290.0, 0.09, 0.25, square = true), Tone(190.0, 0.12, 0.22, square = true))
            )
            GadgetType.MOM -> playToneSequence(
                listOf(Tone(523.0, 0.08, 0.28), Tone(659.0, 0.08, 0.28), Tone(784.0, 0.12, 0.3), Tone(1046.0, 0.16, 0.32))
            )
        }
    }

    fun playBlockHit() = playToneSequence(listOf(Tone(210.0, 0.05, 0.22, noise = true)))

    fun playBlockBreak(isDiamond: Boolean) {
        if (isDiamond) {
            playToneSequence(
                listOf(
                    Tone(880.0, 0.06, 0.26),
                    Tone(1174.0, 0.07, 0.28),
                    Tone(1568.0, 0.14, 0.32)
                )
            )
        } else {
            playToneSequence(listOf(Tone(320.0, 0.05, 0.24, square = true), Tone(480.0, 0.06, 0.2)))
        }
    }

    fun playVictory() = playToneSequence(
        listOf(
            Tone(523.25, 0.10, 0.28),
            Tone(659.25, 0.10, 0.28),
            Tone(783.99, 0.12, 0.30),
            Tone(1046.5, 0.26, 0.34)
        )
    )

    fun playDefeat() = playToneSequence(
        listOf(
            Tone(392.0, 0.14, 0.28, square = true),
            Tone(349.2, 0.14, 0.28, square = true),
            Tone(311.1, 0.18, 0.30, square = true),
            Tone(261.6, 0.28, 0.30, square = true)
        )
    )

    private data class Tone(
        val freqHz: Double,
        val durationSec: Double,
        val volume: Double,
        val square: Boolean = false,
        val noise: Boolean = false
    )

    private fun playToneSequence(tones: List<Tone>) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val totalSamples = tones.sumOf { (it.durationSec * sampleRate).toInt().coerceAtLeast(1) }
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for (tone in tones) {
                    val count = (tone.durationSec * sampleRate).toInt().coerceAtLeast(1)
                    for (i in 0 until count) {
                        val env = when {
                            i < 80 -> i / 80.0
                            i > count - 180 -> ((count - i).coerceAtLeast(0)) / 180.0
                            else -> 1.0
                        }
                        val wave = when {
                            tone.noise -> Random.nextDouble(-1.0, 1.0)
                            tone.square -> if (sin(2.0 * PI * tone.freqHz * i / sampleRate) >= 0) 0.7 else -0.7
                            else -> sin(2.0 * PI * tone.freqHz * i / sampleRate)
                        }
                        val sample = (wave * env * tone.volume * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (cursor < totalSamples) {
                            pcm[cursor++] = sample.toShort()
                        }
                    }
                }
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
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (totalSamples * 1000L / sampleRate) + 40L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
