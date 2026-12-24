package com.traveo.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "traveo_session"
)

data class UserSession(
    val accessToken: String,
    val userId: String,
    val displayName: String,
    val email: String? = null,
    val phoneNumber: String? = null
)

/**
 * Persists authenticated user session state using Jetpack DataStore Preferences.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val USER_ID = stringPreferencesKey("user_id")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
    }

    val sessionFlow: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[Keys.ACCESS_TOKEN] ?: return@map null
        val userId = prefs[Keys.USER_ID] ?: return@map null
        UserSession(
            accessToken = token,
            userId = userId,
            displayName = prefs[Keys.DISPLAY_NAME].orEmpty(),
            email = prefs[Keys.EMAIL],
            phoneNumber = prefs[Keys.PHONE_NUMBER]
        )
    }

    val isLoggedIn: Flow<Boolean> = sessionFlow.map { it != null }

    suspend fun getAccessToken(): String? =
        context.sessionDataStore.data.map { it[Keys.ACCESS_TOKEN] }.first()

    suspend fun saveSession(session: UserSession) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS_TOKEN] = session.accessToken
            prefs[Keys.USER_ID] = session.userId
            prefs[Keys.DISPLAY_NAME] = session.displayName
            session.email?.let { prefs[Keys.EMAIL] = it } ?: prefs.remove(Keys.EMAIL)
            session.phoneNumber?.let { prefs[Keys.PHONE_NUMBER] = it } ?: prefs.remove(Keys.PHONE_NUMBER)
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
