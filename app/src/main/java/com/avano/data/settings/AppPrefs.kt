package com.avano.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

data class AiSettings(
    val enabled: Boolean = false,
    val baseUrl: String = "https://api.openai.com/v1",
    val apiKey: String = "",
    val model: String = "gpt-4o-mini"
)

private val Context.dataStore by preferencesDataStore(name = "avano_settings")

class AppPrefs(private val context: Context) {

    private object Keys {
        val ENABLED = booleanPreferencesKey("ai_enabled")
        val BASE_URL = stringPreferencesKey("ai_base_url")
        val API_KEY = stringPreferencesKey("ai_api_key")
        val MODEL = stringPreferencesKey("ai_model")
    }

    val aiSettingsFlow: Flow<AiSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            AiSettings(
                enabled = p[Keys.ENABLED] ?: false,
                baseUrl = p[Keys.BASE_URL] ?: "https://api.openai.com/v1",
                apiKey = p[Keys.API_KEY] ?: "",
                model = p[Keys.MODEL] ?: "gpt-4o-mini"
            )
        }

    suspend fun aiSettings(): AiSettings = aiSettingsFlow.first()

    suspend fun setEnabled(v: Boolean) = context.dataStore.edit { it[Keys.ENABLED] = v }
    suspend fun setBaseUrl(v: String) = context.dataStore.edit { it[Keys.BASE_URL] = v }
    suspend fun setApiKey(v: String) = context.dataStore.edit { it[Keys.API_KEY] = v }
    suspend fun setModel(v: String) = context.dataStore.edit { it[Keys.MODEL] = v }
}
