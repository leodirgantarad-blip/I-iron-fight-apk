package com.example.multiplayer.api

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// File DataStore terpisah "mp_auth" (mp_auth.preferences_pb). Jangan dicampur dengan settings offline.
private val Context.mpAuthDataStore: DataStore<Preferences> by preferencesDataStore(name = "mp_auth")

data class AuthState(
    val accessToken: String,
    val refreshToken: String,
    val username: String?,
    val accountId: String?
)

class TokenStorage(context: Context) {

    private val store: DataStore<Preferences> = context.applicationContext.mpAuthDataStore

    /** Null kalau belum ada sesi tersimpan. */
    val authState: Flow<AuthState?> = store.data.map { p ->
        val access = p[KEY_ACCESS]
        val refresh = p[KEY_REFRESH]
        if (access == null || refresh == null) {
            null
        } else {
            AuthState(access, refresh, p[KEY_USERNAME], p[KEY_ACCOUNT_ID])
        }
    }

    /** username/accountId = null berarti biarkan nilai lama (dipakai saat refresh). */
    suspend fun save(accessToken: String, refreshToken: String, username: String?, accountId: String?) {
        store.edit { p ->
            p[KEY_ACCESS] = accessToken
            p[KEY_REFRESH] = refreshToken
            if (username != null) p[KEY_USERNAME] = username
            if (accountId != null) p[KEY_ACCOUNT_ID] = accountId
        }
    }

    suspend fun getAccessToken(): String? = store.data.first()[KEY_ACCESS]

    suspend fun getRefreshToken(): String? = store.data.first()[KEY_REFRESH]

    suspend fun getUsername(): String? = store.data.first()[KEY_USERNAME]

    suspend fun getAccountId(): String? = store.data.first()[KEY_ACCOUNT_ID]

    suspend fun clear() {
        store.edit { it.clear() }
    }

    private companion object {
        val KEY_ACCESS = stringPreferencesKey("access_token")
        val KEY_REFRESH = stringPreferencesKey("refresh_token")
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_ACCOUNT_ID = stringPreferencesKey("account_id")
    }
}
