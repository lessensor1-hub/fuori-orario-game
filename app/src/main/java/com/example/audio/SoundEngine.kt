package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEngine {

    private val sampleRate = 22050
    private val executor = Executors.newFixedThreadPool(2)

    // Pentatonic major frequencies (C5 -> E6) for rewarding combo chimes
    private val comboScaleHz = doubleArrayOf(
        523.25, 587.33, 659.25, 783.99, 880.00, 1046.50, 1174.66, 1318.51
    )

    private val switchOuterPcm = synthesizeSweep(340.0, 540.0, 0.055, 0.28)
    private val switchInnerPcm = synthesizeSweep(520.0, 320.0, 0.055, 0.28)
    private val shieldReadyPcm = synthesizeChord(doubleArrayOf(523.25, 783.99, 1046.50), 0.24, 0.26)
    private val shieldBreakPcm = synthesizeImpact(180.0, 65.0, 0.20, 0.34)
    private val portalFlipPcm = synthesizeSweep(420.0, 880.0, 0.14, 0.28)
    private val softHitPcm = synthesizeImpact(210.0, 110.0, 0.14, 0.26)
    private val gameOverPcm = synthesizeDescendingArpeggio(doubleArrayOf(392.0, 329.63, 261.63), 0.36, 0.28)
    private val newRecordPcm = synthesizeAscendingArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50), 0.42, 0.28)
    private val comboPcms = comboScaleHz.map { freq ->
        synthesizeBell(freq, 0.13, 0.28)
    }

    fun playOrbitSwitch(toOuter: Boolean) {
        playBuffer(if (toOuter) switchOuterPcm else switchInnerPcm)
    }

    fun playShardCollect(combo: Int) {
        val index = (combo - 1).coerceIn(0, comboPcms.lastIndex)
        playBuffer(comboPcms[index])
    }

    fun playShieldReady() = playBuffer(shieldReadyPcm)

    fun playShieldBreak() = playBuffer(shieldBreakPcm)

    fun playPortalFlip() = playBuffer(portalFlipPcm)

    fun playSoftHit() = playBuffer(softHitPcm)

    fun playGameOver(isNewRecord: Boolean) {
        playBuffer(if (isNewRecord) newRecordPcm else gameOverPcm)
    }

    fun release() {
        runCatching { executor.shutdownNow() }
    }

    private fun playBuffer(pcm: ShortArray) {
        if (executor.isShutdown) return
        executor.execute {
            runCatching {
                val bufferBytes = pcm.size * 2
                val minBytes = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferBytes)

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
                    .setBufferSizeInBytes(minBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                try {
                    if (track.state == AudioTrack.STATE_INITIALIZED) {
                        track.write(pcm, 0, pcm.size)
                        track.play()
                        val durationMs = ((pcm.size.toDouble() / sampleRate) * 1000.0).toLong() + 40L
                        Thread.sleep(durationMs)
                    }
                } finally {
                    runCatching {
                        if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                            track.stop()
                        }
                    }
                    runCatching { track.release() }
                }
            }
        }
    }

    private fun synthesizeSweep(
        startHz: Double,
        endHz: Double,
        durationSec: Double,
        gain: Double
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * t) * exp(-2.2 * t)
            val sample = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeBell(freqHz: Double, durationSec: Double, gain: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
            val decay = exp(-6.0 * progress)
            val wave = 0.72 * sin(2.0 * PI * freqHz * t) + 0.28 * sin(2.0 * PI * freqHz * 2.0 * t)
            val sample = (wave * attack * decay * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeChord(freqs: DoubleArray, durationSec: Double, gain: Double): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val norm = 1.0 / freqs.size
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val attack = (i / (sampleRate * 0.015)).coerceAtMost(1.0)
            val decay = exp(-3.6 * progress)
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t)
            }
            val sample = (sum * norm * attack * decay * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeImpact(
        startHz: Double,
        endHz: Double,
        durationSec: Double,
        gain: Double
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * t
            phase += 2.0 * PI * freq / sampleRate
            val decay = exp(-5.0 * t)
            val wave = 0.75 * sin(phase) + 0.25 * sin(phase * 2.7)
            val sample = (wave * decay * gain * Short.MAX_VALUE).toInt()
            out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun synthesizeAscendingArpeggio(
        notes: DoubleArray,
        totalDurationSec: Double,
        gain: Double
    ): ShortArray {
        val count = (sampleRate * totalDurationSec).toInt().coerceAtLeast(1)
        val out = ShortArray(count)
        val noteLen = count / notes.size
        for (n in notes.indices) {
            val start = n * noteLen
            val end = if (n == notes.lastIndex) count else (n + 1) * noteLen
            val freq = notes[n]
            for (i in start until end) {
                val localIdx = i - start
                val localT = localIdx.toDouble() / (end - start)
                val t = localIdx.toDouble() / sampleRate
                val env = (localIdx / (sampleRate * 0.008)).coerceAtMost(1.0) * exp(-3.5 * localT)
                val wave = 0.75 * sin(2.0 * PI * freq * t) + 0.25 * sin(2.0 * PI * freq * 2.0 * t)
                val sample = (wave * env * gain * Short.MAX_VALUE).toInt()
                out[i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return out
    }

    private fun synthesizeDescendingArpeggio(
        notes: DoubleArray,
        totalDurationSec: Double,
        gain: Double
    ): ShortArray = synthesizeAscendingArpeggio(notes, totalDurationSec, gain)
}
