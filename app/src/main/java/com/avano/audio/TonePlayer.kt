package com.avano.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin

/** Minimal sine-tone generator for solfège / ear-training playback (no assets needed). */
class TonePlayer(private val sampleRate: Int = 44100) {

    private var track: AudioTrack? = null

    fun play(freqHz: Double, durationMs: Int = 600) {
        stop()
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        val buffer = ShortArray(numSamples)
        val amp = 0.30
        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            // short attack/release envelope to avoid clicks
            val env = envelope(i, numSamples)
            buffer[i] = (sin(2 * PI * freqHz * t) * amp * env * Short.MAX_VALUE).toInt().toShort()
        }
        val at = AudioTrack.Builder()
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
            .setBufferSizeInBytes(buffer.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        at.write(buffer, 0, buffer.size)
        at.play()
        track = at
    }

    private fun envelope(i: Int, n: Int): Double {
        val edge = (n * 0.05).coerceAtLeast(1.0)
        return when {
            i < edge -> i / edge
            i > n - edge -> (n - i) / edge
            else -> 1.0
        }
    }

    fun stop() {
        track?.apply {
            runCatching { if (playState == AudioTrack.PLAYSTATE_PLAYING) stop() }
            runCatching { release() }
        }
        track = null
    }
}
