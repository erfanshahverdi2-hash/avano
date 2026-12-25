package com.avano.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Records the user's voice to an app-private AAC file and plays it back.
 * Files live under filesDir/recordings so no storage permission is required.
 */
class VoiceRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var current: File? = null

    val isRecording: Boolean get() = recorder != null

    /** Start recording; returns the target file, or null on failure. */
    fun start(): File? {
        if (recorder != null) return current
        val dir = File(context.filesDir, "recordings").apply { mkdirs() }
        val name = "rec_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date()) + ".m4a"
        val file = File(dir, name)
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()
        return try {
            mr.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = mr
            current = file
            file
        } catch (e: Exception) {
            runCatching { mr.release() }
            recorder = null
            null
        }
    }

    /** Stop recording; returns the saved file (or null). */
    fun stop(): File? {
        val mr = recorder ?: return current
        val file = current
        return try {
            runCatching { mr.stop() }
            file
        } finally {
            runCatching { mr.release() }
            recorder = null
        }
    }

    fun cancel() {
        runCatching { recorder?.stop() }
        runCatching { recorder?.release() }
        recorder = null
        current?.delete()
        current = null
    }

    fun release() = cancel()

    companion object {
        fun listRecordings(context: Context): List<File> {
            val dir = File(context.filesDir, "recordings")
            return dir.listFiles()?.filter { it.length() > 0 }?.sortedByDescending { it.lastModified() }
                ?: emptyList()
        }
    }
}

/** Simple MediaPlayer wrapper for one-shot playback of a recorded file. */
class AudioPlayer {
    private var player: MediaPlayer? = null

    val isPlaying: Boolean get() = player?.isPlaying == true

    fun play(file: File, onFinished: () -> Unit = {}) {
        stop()
        player = MediaPlayer().apply {
            runCatching {
                setDataSource(file.absolutePath)
                setOnCompletionListener { onFinished() }
                prepare()
                start()
            }
        }
    }

    fun stop() {
        player?.apply {
            runCatching { if (isPlaying) stop() }
            runCatching { release() }
        }
        player = null
    }

    fun release() = stop()
}
