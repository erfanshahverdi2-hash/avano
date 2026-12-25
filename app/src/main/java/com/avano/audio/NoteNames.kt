package com.avano.audio

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.roundToInt
import kotlin.math.pow

data class NoteInfo(val name: String, val octave: Int, val centsOff: Int, val freqHz: Double) {
    val label: String get() = "$name$octave"
}

/** Map a frequency to the nearest equal-tempered note (A4 = 440 Hz) + cents offset. */
object NoteNames {
    private val NAMES = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")

    fun nearest(freq: Double): NoteInfo? {
        if (freq <= 0 || freq.isNaN() || freq.isInfinite()) return null
        val midi = 69.0 + 12.0 * log2(freq / 440.0)
        val rounded = midi.roundToInt()
        val cents = ((midi - rounded) * 100).roundToInt()
        val name = NAMES[((rounded % 12) + 12) % 12]
        val octave = (rounded / 12) - 1
        return NoteInfo(name, octave, cents, freq)
    }

    fun freqOf(semitonesFromA4: Int): Double = 440.0 * 2.0.pow(semitonesFromA4 / 12.0)

    /** true if |cents| within tolerance, used for pass/fail on pitch exercises. */
    fun inTune(freq: Double, targetHz: Double, toleranceCents: Int = 40): Boolean {
        if (freq <= 0 || targetHz <= 0) return false
        val cents = abs((1200.0 * log2(freq / targetHz)).toInt())
        return cents <= toleranceCents
    }
}
