package com.avano.audio

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class PitchDetectorTest {

    private fun sine(freqHz: Double, sampleRate: Int, n: Int): FloatArray {
        val out = FloatArray(n)
        for (i in 0 until n) out[i] = sin(2 * PI * freqHz * i / sampleRate).toFloat()
        return out
    }

    @Test
    fun `detects 200Hz sine within tolerance`() {
        val sr = 44100
        val buf = sine(200.0, sr, 2048)
        val f = PitchDetector.detect(buf, sr)
        assertNotNull(f)
        assertTrue("got $f", kotlin.math.abs(f!! - 200.0) < 5.0)
    }

    @Test
    fun `detects 440Hz sine within tolerance`() {
        val sr = 44100
        val buf = sine(440.0, sr, 2048)
        val f = PitchDetector.detect(buf, sr)
        assertNotNull(f)
        assertTrue("got $f", kotlin.math.abs(f!! - 440.0) < 5.0)
    }
}
