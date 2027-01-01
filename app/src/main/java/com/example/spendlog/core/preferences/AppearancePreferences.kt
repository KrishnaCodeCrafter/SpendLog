package com.example.spendlog.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.appearanceStore by preferencesDataStore(name = "appearance")
private val DarkMode = booleanPreferencesKey("dark_mode")

/** Non-financial preferences only; financial records never enter this store. */
@Singleton
class AppearancePreferences @Inject constructor(@ApplicationContext context: Context) {
    private val store = context.appearanceStore

    val darkMode: Flow<Boolean> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> preferences[DarkMode] ?: true }

    suspend fun setDarkMode(dark: Boolean) {
        store.edit { it[DarkMode] = dark }
    }
}
