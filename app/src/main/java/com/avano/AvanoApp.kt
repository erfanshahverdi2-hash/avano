package com.avano

import android.app.Application
import com.avano.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AvanoApp : Application() {

    lateinit var container: AppContainer
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        seedContentIfEmpty()
    }

    private fun seedContentIfEmpty() {
        appScope.launch(Dispatchers.IO) {
            val dao = container.database.contentDao()
            if (dao.moduleCount() == 0) {
                val data = com.avano.data.seed.SeedContent.build()
                dao.insertModules(data.modules)
                dao.insertLessons(data.lessons)
                dao.insertQuizzes(data.quizzes)
                dao.insertExercises(data.exercises)
            }
        }
    }
}
