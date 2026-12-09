package com.example.ucp2_ternakku.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(name = "ternakku_auth_prefs")

class TokenManager(private val context: Context) {

    @Volatile
    private var cachedToken: String? = null

    @Volatile
    private var isCacheInitialized: Boolean = false

    val tokenFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }

    val usernameFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[KEY_USERNAME]
    }

    val emailFlow: Flow<String?> = context.authDataStore.data.map { prefs ->
        prefs[KEY_EMAIL]
    }

    suspend fun getToken(): String? {
        val token = tokenFlow.first()
        cachedToken = token
        isCacheInitialized = true
        return token
    }

    fun getTokenBlocking(): String? {
        if (isCacheInitialized) return cachedToken
        return runBlocking { getToken() }
    }

    suspend fun saveSession(
        token: String,
        userId: String,
        username: String,
        email: String
    ) {
        context.authDataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            prefs[KEY_USER_ID] = userId
            prefs[KEY_USERNAME] = username
            prefs[KEY_EMAIL] = email
        }
        cachedToken = token
        isCacheInitialized = true
    }

    suspend fun clearSession() {
        context.authDataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_EMAIL)
        }
        cachedToken = null
        isCacheInitialized = true
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
    }
}
