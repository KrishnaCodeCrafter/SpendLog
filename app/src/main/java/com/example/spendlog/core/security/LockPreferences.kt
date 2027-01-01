package com.example.spendlog.core.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.lockStore by preferencesDataStore(name = "app_lock")
private val Enabled = booleanPreferencesKey("enabled")

/** Stores the optional lock setting only, never the user's PIN, biometric or session grant. */
@Singleton
class LockPreferences @Inject constructor(@ApplicationContext context: Context) {
    private val store = context.lockStore

    val preference: Flow<LockPreference> = store.data
        .map { if (it[Enabled] == true) LockPreference.ENABLED else LockPreference.DISABLED }
        .catch { error ->
            if (error is IOException) emit(LockPreference.UNAVAILABLE) else throw error
        }

    /** Call only after the current authentication challenge succeeded. */
    internal suspend fun setEnabled(enabled: Boolean) {
        store.edit { it[Enabled] = enabled }
    }
}
