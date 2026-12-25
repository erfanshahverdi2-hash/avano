package com.avano.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.avano.data.local.dao.*
import com.avano.data.local.entity.*

@Database(
    entities = [
        ModuleEntity::class,
        LessonEntity::class,
        QuizQuestionEntity::class,
        ExerciseEntity::class,
        LessonProgressEntity::class,
        ProfileEntity::class,
        DietPlanEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AvanoDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao
    abstract fun profileDao(): ProfileDao
    abstract fun dietDao(): DietDao

    companion object {
        @Volatile private var INSTANCE: AvanoDatabase? = null

        fun get(context: Context): AvanoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AvanoDatabase::class.java,
                    "avano.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
    }
}
