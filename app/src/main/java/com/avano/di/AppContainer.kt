package com.avano.di

import android.content.Context
import com.avano.ai.AiClient
import com.avano.data.local.AvanoDatabase
import com.avano.data.repository.ContentRepository
import com.avano.data.repository.ProgressRepository
import com.avano.data.repository.ProfileRepository
import com.avano.data.settings.AppPrefs

/**
 * Manual dependency container (service locator). Chosen over Hilt to keep the
 * build simple and avoid annotation-processor wiring for a first version.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val db: AvanoDatabase by lazy { AvanoDatabase.get(appContext) }

    val prefs: AppPrefs by lazy { AppPrefs(appContext) }
    val aiClient: AiClient by lazy { AiClient(prefs) }

    val contentRepository: ContentRepository by lazy {
        ContentRepository(db.contentDao(), db.progressDao())
    }
    val progressRepository: ProgressRepository by lazy {
        ProgressRepository(db.progressDao())
    }
    val profileRepository: ProfileRepository by lazy {
        ProfileRepository(db.profileDao(), db.dietDao())
    }

    val database: AvanoDatabase get() = db
}
