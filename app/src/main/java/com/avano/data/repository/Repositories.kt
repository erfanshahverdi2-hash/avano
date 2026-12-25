package com.avano.data.repository

import com.avano.data.local.dao.ContentDao
import com.avano.data.local.dao.ProgressDao
import com.avano.data.local.entity.ExerciseEntity
import com.avano.data.local.entity.LessonEntity
import com.avano.data.local.entity.LessonProgressEntity
import com.avano.data.local.entity.Level
import com.avano.data.local.entity.ModuleEntity
import com.avano.data.local.entity.QuizQuestionEntity
import kotlinx.coroutines.flow.Flow


/** Derived availability state for a lesson, used to enforce the learning gate. */
enum class LessonState { LOCKED, READY, IN_PROGRESS, COMPLETED }

data class LessonWithState(
    val lesson: LessonEntity,
    val state: LessonState
)

class ContentRepository constructor(
    private val contentDao: ContentDao,
    private val progressDao: ProgressDao
) {
    fun observeModules(): Flow<List<ModuleEntity>> = contentDao.observeModules()
    suspend fun module(id: String): ModuleEntity? = contentDao.module(id)

    fun observeLessons(moduleId: String): Flow<List<LessonEntity>> =
        contentDao.observeLessonsForModule(moduleId)

    suspend fun lesson(lessonId: String): LessonEntity? = contentDao.lesson(lessonId)
    suspend fun quizForLesson(lessonId: String): List<QuizQuestionEntity> =
        contentDao.quizForLesson(lessonId)
    suspend fun exercisesForLesson(lessonId: String): List<ExerciseEntity> =
        contentDao.exercisesForLesson(lessonId)

    suspend fun moduleProgressSummary(moduleId: String): Pair<Int, Int> {
        val lessons = contentDao.lessonsForModule(moduleId)
        val done = lessons.count { progressDao.progress(it.lessonId)?.completed == true }
        return done to lessons.size
    }

    /** Overall completion across every module: (completedLessons, totalLessons, totalModules). */
    suspend fun overallProgress(): Triple<Int, Int, Int> {
        val total = contentDao.lessonCount()
        val completed = progressDao.completedCount()
        val modules = contentDao.moduleCount()
        return Triple(completed, total, modules)
    }

    /**
     * AI-admin: persist a generated lesson (body + quiz + exercises) into the offline
     * library. It is appended after the last ready lesson and before the roadmap
     * (planned) block, and is immediately unlocked if the previous ready lesson is done.
     */
    suspend fun addGeneratedLesson(
        module: ModuleEntity,
        title: String,
        body: String,
        level: Level,
        questions: List<QuizQuestionEntity>,
        exercises: List<ExerciseEntity>
    ): String {
        val existing = contentDao.lessonsForModule(module.moduleId)
        val ready = existing.filter { !it.planned }
        val nextOrder = (ready.maxOfOrNull { it.orderIndex } ?: -1) + 1
        val lessonId = "gen-${module.moduleId}-${System.currentTimeMillis()}"
        contentDao.insertLessons(
            listOf(LessonEntity(lessonId, module.moduleId, title, body, level, nextOrder, 10, planned = false))
        )
        if (questions.isNotEmpty())
            contentDao.insertQuizzes(questions.mapIndexed { i, q -> q.copy(lessonId = lessonId, orderIndex = i) })
        if (exercises.isNotEmpty())
            contentDao.insertExercises(
                exercises.mapIndexed { i, e -> e.copy(moduleId = module.moduleId, lessonId = lessonId, orderIndex = i) }
            )
        return lessonId
    }

    /**
     * Gate rule: lesson[0] is always open; lesson[i] is open only when lesson[i-1]
     * is completed (quiz passed AND exercises done).
     */
    suspend fun lessonsWithState(moduleId: String): List<LessonWithState> {
        val lessons = contentDao.lessonsForModule(moduleId).sortedBy { it.orderIndex }
        val result = mutableListOf<LessonWithState>()
        var previousCompleted = true // first lesson unlocked
        for (l in lessons) {
            val p = progressDao.progress(l.lessonId)
            val state = when {
                l.planned -> LessonState.LOCKED
                p?.completed == true -> LessonState.COMPLETED
                !previousCompleted -> LessonState.LOCKED
                p != null -> LessonState.IN_PROGRESS
                else -> LessonState.READY
            }
            result += LessonWithState(l, state)
            previousCompleted = p?.completed == true
        }
        return result
    }

    suspend fun isLessonUnlocked(lessonId: String): Boolean {
        val lesson = contentDao.lesson(lessonId) ?: return false
        val ordered = contentDao.lessonsForModule(lesson.moduleId).sortedBy { it.orderIndex }
        val idx = ordered.indexOfFirst { it.lessonId == lessonId }
        if (idx <= 0) return true
        val prev = ordered[idx - 1]
        return progressDao.progress(prev.lessonId)?.completed == true
    }
}

class ProgressRepository constructor(
    private val progressDao: ProgressDao
) {
    fun observeProgress(lessonId: String): Flow<LessonProgressEntity?> =
        progressDao.observeProgress(lessonId)

    suspend fun get(lessonId: String): LessonProgressEntity? = progressDao.progress(lessonId)

    suspend fun markQuizPassed(lessonId: String, score: Int) {
        val cur = progressDao.progress(lessonId) ?: LessonProgressEntity(lessonId)
        progressDao.upsert(
            cur.copy(
                quizPassed = true,
                bestScore = maxOf(cur.bestScore, score),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markExercisesDone(lessonId: String) {
        val cur = progressDao.progress(lessonId) ?: LessonProgressEntity(lessonId)
        progressDao.upsert(cur.copy(exercisesDone = true, updatedAt = System.currentTimeMillis()))
    }
}
