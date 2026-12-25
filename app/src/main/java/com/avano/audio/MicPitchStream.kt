package com.avano.audio

import android.Manifest
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LivePitch(val freqHz: Double?, val note: NoteInfo?, val rms: Float)

/**
 * Streams microphone frames, runs [PitchDetector] on each and reports live pitch.
 * The caller must hold RECORD_AUDIO permission before calling [start].
 */
class MicPitchStream(
    private val scope: CoroutineScope,
    private val sampleRate: Int = 44100,
    private val frameSize: Int = 2048
) {
    private var job: Job? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    fun start(onPitch: (LivePitch) -> Unit) {
        if (job != null) return
        job = scope.launch {
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(frameSize * 2)

            val record = try {
                AudioRecord(
                    MediaRecorder.AudioSource.VOICE_RECOGNITION,
                    sampleRate, AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT, minBuf
                )
            } catch (e: SecurityException) {
                return@launch
            }
            if (record.state != AudioRecord.STATE_INITIALIZED) {
                record.release(); return@launch
            }

            val shorts = ShortArray(frameSize)
            val floats = FloatArray(frameSize)
            record.startRecording()
            try {
                while (isActive) {
                    val read = record.read(shorts, 0, frameSize)
                    if (read <= 0) { delay(5); continue }
                    var sumSq = 0.0
                    for (i in 0 until read) {
                        val v = shorts[i] / 32768f
                        floats[i] = v
                        sumSq += v * v
                    }
                    val rms = kotlin.math.sqrt(sumSq / read).toFloat()
                    val freq = if (rms > 0.01f) PitchDetector.detect(floats.copyOf(read), sampleRate) else null
                    onPitch(LivePitch(freq, freq?.let { NoteNames.nearest(it) }, rms))
                }
            } finally {
                runCatching { record.stop() }
                runCatching { record.release() }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
