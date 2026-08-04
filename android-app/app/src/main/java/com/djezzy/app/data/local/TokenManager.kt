package com.djezzy.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.djezzy.app.data.models.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "djezzy_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_PHONE        = stringPreferencesKey("phone")
        private val KEY_MSISDN       = stringPreferencesKey("msisdn")
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_SAVED_AT     = longPreferencesKey("saved_at")
    }

    // ── Save ──────────────────────────────────────────────────────────────────

    suspend fun saveSession(session: UserSession) {
        context.dataStore.edit { prefs ->
            prefs[KEY_PHONE]        = session.phone
            prefs[KEY_MSISDN]       = session.msisdn
            prefs[KEY_ACCESS_TOKEN] = session.accessToken
            prefs[KEY_SAVED_AT]     = session.savedAt
        }
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    val sessionFlow: Flow<UserSession?> = context.dataStore.data.map { prefs ->
        val token = prefs[KEY_ACCESS_TOKEN] ?: return@map null
        UserSession(
            phone       = prefs[KEY_PHONE]    ?: "",
            msisdn      = prefs[KEY_MSISDN]   ?: "",
            accessToken = token,
            savedAt     = prefs[KEY_SAVED_AT] ?: 0L
        )
    }

    // ── Clear ─────────────────────────────────────────────────────────────────

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
