package com.avano.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.avano.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Query("SELECT * FROM modules ORDER BY orderIndex ASC")
    fun observeModules(): Flow<List<ModuleEntity>>

    @Query("SELECT * FROM modules WHERE moduleId = :id")
    suspend fun module(id: String): ModuleEntity?

    @Query("SELECT * FROM lessons WHERE moduleId = :moduleId ORDER BY orderIndex ASC")
    suspend fun lessonsForModule(moduleId: String): List<LessonEntity>

    @Query("SELECT * FROM lessons WHERE moduleId = :moduleId ORDER BY orderIndex ASC")
    fun observeLessonsForModule(moduleId: String): Flow<List<LessonEntity>>

    @Query("SELECT * FROM lessons WHERE lessonId = :lessonId")
    suspend fun lesson(lessonId: String): LessonEntity?

    @Query("SELECT * FROM quiz_questions WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    suspend fun quizForLesson(lessonId: String): List<QuizQuestionEntity>

    @Query("SELECT * FROM exercises WHERE lessonId = :lessonId ORDER BY orderIndex ASC")
    suspend fun exercisesForLesson(lessonId: String): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM modules")
    suspend fun moduleCount(): Int

    @Query("SELECT COUNT(*) FROM lessons WHERE planned = 0")
    suspend fun lessonCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(items: List<ModuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(items: List<LessonEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizzes(items: List<QuizQuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(items: List<ExerciseEntity>)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    fun observeProgress(lessonId: String): Flow<LessonProgressEntity?>

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    suspend fun progress(lessonId: String): LessonProgressEntity?

    @Query("SELECT * FROM lesson_progress")
    suspend fun all(): List<LessonProgressEntity>

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE quizPassed = 1 AND exercisesDone = 1")
    suspend fun completedCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: LessonProgressEntity)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profile WHERE id = 1")
    fun observe(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun get(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ProfileEntity)
}

@Dao
interface DietDao {
    @Query("SELECT * FROM diet_plans ORDER BY createdAt DESC LIMIT 1")
    fun observeLatest(): Flow<DietPlanEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: DietPlanEntity)
}
