package com.avano.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

/** Learning level used across modules, lessons and exercises. */
enum class Level {
    BEGINNER, INTERMEDIATE, ADVANCED, PROFESSIONAL;

    val labelFa: String
        get() = when (this) {
            BEGINNER -> "مبتدی"
            INTERMEDIATE -> "آماتور"
            ADVANCED -> "نیمه‌حرفه‌ای"
            PROFESSIONAL -> "حرفه‌ای"
        }
}

/** Type of a practice exercise — drives which UI/interaction is shown. */
enum class ExerciseType {
    READING,        // read a passage aloud (record)
    LISTENING,      // listen and identify
    PITCH,          // match a target pitch (live detection)
    RECORDING,      // free recording + self review
    RHYTHM,         // rhythm / pacing drill
    DUBBING,        // dub a line to a prompt
    TONGUE_TWISTER, // articulation drill
    BREATH,         // breath-control drill
    NOTE_READING    // identify written notes
}

@Entity(tableName = "modules")
data class ModuleEntity(
    @PrimaryKey val moduleId: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val level: Level,
    val orderIndex: Int,
    val accentHex: String,
    val iconKey: String
)

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey val lessonId: String,
    val moduleId: String,
    val title: String,
    val body: String,
    val level: Level,
    val orderIndex: Int,
    val estMinutes: Int,
    /** true = roadmap entry shown as "به‌زودی" (content for a future version), always locked. */
    val planned: Boolean = false
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey val questionId: String,
    val lessonId: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val orderIndex: Int
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val exerciseId: String,
    val moduleId: String,
    val lessonId: String,
    val title: String,
    val instructions: String,
    val type: ExerciseType,
    val level: Level,
    val orderIndex: Int,
    val targetFreqHz: Double? = null,
    val targetNote: String? = null,
    val passage: String? = null
)

@Entity(tableName = "lesson_progress")
data class LessonProgressEntity(
    @PrimaryKey val lessonId: String,
    val quizPassed: Boolean = false,
    val exercisesDone: Boolean = false,
    val bestScore: Int = 0,
    val updatedAt: Long = 0L
) {
    val completed: Boolean get() = quizPassed && exercisesDone
}

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val gender: String = "unspecified", // male | female | unspecified
    val age: Int = 30,
    val heightCm: Int = 170,
    val weightKg: Int = 70,
    val activity: String = "moderate", // sedentary | light | moderate | active | athlete
    val goal: String = "maintain",     // lose | maintain | gain
    val allergies: String = "",
    val notes: String = ""
)

@Entity(tableName = "diet_plans")
data class DietPlanEntity(
    @PrimaryKey(autoGenerate = true) val planId: Long = 0,
    val totalCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val mealsJson: String,
    val source: String, // OFFLINE | AI
    val createdAt: Long
)

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString("\u0001")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split("\u0001")
}
