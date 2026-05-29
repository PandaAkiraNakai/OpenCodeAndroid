package io.github.pandaakira.opencodeandroid.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "opencode_settings")

data class SelectedTheme(
    val name: String = "",
    val specJson: String = "",
) {
    val isCustom: Boolean get() = specJson.isNotBlank()
}

class Settings(private val context: Context) {

    private object Keys {
        val SERVER_URL = stringPreferencesKey("server_url")
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD = stringPreferencesKey("password")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val CHROME = booleanPreferencesKey("chrome")
        val LAST_SESSION_ID = stringPreferencesKey("last_session_id")
        val THEME_NAME = stringPreferencesKey("theme_name")
        val THEME_SPEC = stringPreferencesKey("theme_spec")
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val SELECTED_AGENT = stringPreferencesKey("selected_agent")
    }

    val serverUrl: Flow<String> = context.dataStore.data.map { it[Keys.SERVER_URL] ?: "" }
    val username: Flow<String> = context.dataStore.data.map { it[Keys.USERNAME] ?: "opencode" }
    val password: Flow<String> = context.dataStore.data.map { it[Keys.PASSWORD] ?: "" }
    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_THEME] ?: true }
    val chrome: Flow<Boolean> = context.dataStore.data.map { it[Keys.CHROME] ?: true }
    val lastSessionId: Flow<String> = context.dataStore.data.map { it[Keys.LAST_SESSION_ID] ?: "" }
    val selectedTheme: Flow<SelectedTheme> = context.dataStore.data.map {
        SelectedTheme(
            name = it[Keys.THEME_NAME] ?: "",
            specJson = it[Keys.THEME_SPEC] ?: "",
        )
    }
    val selectedModel: Flow<String> = context.dataStore.data.map { it[Keys.SELECTED_MODEL] ?: "" }
    val selectedAgent: Flow<String> = context.dataStore.data.map { it[Keys.SELECTED_AGENT] ?: "" }

    suspend fun setServerUrl(url: String) {
        context.dataStore.edit { it[Keys.SERVER_URL] = url }
    }

    suspend fun setCredentials(username: String, password: String) {
        context.dataStore.edit {
            it[Keys.USERNAME] = username
            it[Keys.PASSWORD] = password
        }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = dark }
    }

    suspend fun setChrome(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CHROME] = enabled }
    }

    suspend fun setLastSessionId(id: String) {
        context.dataStore.edit { it[Keys.LAST_SESSION_ID] = id }
    }

    suspend fun saveTheme(name: String, specJson: String) {
        context.dataStore.edit {
            it[Keys.THEME_NAME] = name
            it[Keys.THEME_SPEC] = specJson
        }
    }

    suspend fun clearTheme() {
        context.dataStore.edit {
            it.remove(Keys.THEME_NAME)
            it.remove(Keys.THEME_SPEC)
        }
    }

    suspend fun setSelectedModel(model: String) {
        context.dataStore.edit { it[Keys.SELECTED_MODEL] = model }
    }

    suspend fun setSelectedAgent(agent: String) {
        context.dataStore.edit { it[Keys.SELECTED_AGENT] = agent }
    }

    fun isConfigured(): Flow<Boolean> = context.dataStore.data.map {
        !it[Keys.SERVER_URL].isNullOrBlank() && !it[Keys.PASSWORD].isNullOrBlank()
    }
}
