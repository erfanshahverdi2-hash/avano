package com.avano.audio

/**
 * YIN pitch detector (de Cheveigné & Kawahara, 2002) — a standard, well-tested
 * autocorrelation-family algorithm for fundamental-frequency estimation.
 * Operates on a monophonic FloatArray window; returns Hz or null if unvoiced.
 */
object PitchDetector {

    fun detect(buffer: FloatArray, sampleRate: Int, threshold: Float = 0.15f): Double? {
        val n = buffer.size
        if (n < 64) return null
        val half = n / 2
        val yin = FloatArray(half)

        // 1) Difference function d(tau)
        for (tau in 0 until half) {
            var sum = 0f
            for (i in 0 until half) {
                val diff = buffer[i] - buffer[i + tau]
                sum += diff * diff
            }
            yin[tau] = sum
        }

        // 2) Cumulative mean normalized difference
        yin[0] = 1f
        var runningSum = 0f
        for (tau in 1 until half) {
            runningSum += yin[tau]
            yin[tau] = if (runningSum == 0f) 1f else yin[tau] * tau / runningSum
        }

        // 3) Absolute threshold
        var tauEstimate = -1
        var tau = 2
        while (tau < half) {
            if (yin[tau] < threshold) {
                while (tau + 1 < half && yin[tau + 1] < yin[tau]) tau++
                tauEstimate = tau
                break
            }
            tau++
        }
        if (tauEstimate == -1) {
            // fallback: global minimum
            var min = Float.MAX_VALUE; var minTau = -1
            for (tau in 2 until half) if (yin[tau] < min) { min = yin[tau]; minTau = tau }
            if (minTau == -1 || min > 0.6f) return null
            tauEstimate = minTau
        }

        // 4) Parabolic interpolation for sub-sample accuracy
        val betterTau = parabolic(yin, tauEstimate)
        if (betterTau <= 0f) return null
        return sampleRate / betterTau.toDouble()
    }

    private fun parabolic(arr: FloatArray, x: Int): Float {
        if (x < 1 || x >= arr.size - 1) return x.toFloat()
        val s0 = arr[x - 1]; val s1 = arr[x]; val s2 = arr[x + 1]
        val denominator = 2f * (2f * s1 - s2 - s0)
        return if (denominator == 0f) x.toFloat()
        else x + (s2 - s0) / denominator
    }
}
