package com.avano.ai

import com.avano.data.local.entity.ExerciseType
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

/** DTOs for the strict-JSON lesson the AI admin panel asks the model to produce. */
data class GenQuestion(
    val prompt: String,
    val options: List<String>,
    @SerializedName("correctIndex") val correctIndex: Int
)

data class GenExercise(
    val title: String,
    val instructions: String,
    val type: String,
    val passage: String? = null,
    @SerializedName("targetNote") val targetNote: String? = null
)

data class GenLesson(
    val title: String,
    val body: String,
    val questions: List<GenQuestion>?,
    val exercises: List<GenExercise>?
)

object LessonJson {
    private val gson = Gson()

    /** Extract the first JSON object from a possibly fenced markdown response, then parse. */
    fun parse(raw: String): GenLesson? {
        val json = extractJsonObject(raw) ?: return null
        return runCatching { gson.fromJson(json, GenLesson::class.java) }
            .getOrNull()?.takeIf { it.title.isNotBlank() && it.body.isNotBlank() }
    }

    private fun extractJsonObject(text: String): String? {
        val start = text.indexOf('{')
        if (start == -1) return null
        var depth = 0
        var inString = false
        var escaped = false
        for (i in start until text.length) {
            val c = text[i]
            when {
                escaped -> escaped = false
                c == '\\' && inString -> escaped = true
                c == '"' -> inString = !inString
                !inString && c == '{' -> depth++
                !inString && c == '}' -> {
                    depth--
                    if (depth == 0) return text.substring(start, i + 1)
                }
            }
        }
        return null
    }

    fun toExerciseType(value: String?): ExerciseType = when (value?.lowercase()) {
        "pitch" -> ExerciseType.PITCH
        "listening", "ear" -> ExerciseType.LISTENING
        "note_reading", "note" -> ExerciseType.NOTE_READING
        "dubbing" -> ExerciseType.DUBBING
        "tongue_twister", "twister" -> ExerciseType.TONGUE_TWISTER
        "breath" -> ExerciseType.BREATH
        "rhythm" -> ExerciseType.RHYTHM
        "reading" -> ExerciseType.READING
        else -> ExerciseType.RECORDING
    }
}
