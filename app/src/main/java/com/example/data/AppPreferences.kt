package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "wisdom_oms_prefs")

class AppPreferences(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val PHONE_NUMBER = stringPreferencesKey("phone_number")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_LOGGED_IN] ?: false }
    val selectedLanguage: Flow<String> = context.dataStore.data.map { it[Keys.SELECTED_LANGUAGE] ?: "English" }
    val phoneNumber: Flow<String> = context.dataStore.data.map { it[Keys.PHONE_NUMBER] ?: "9876543210" }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[Keys.SELECTED_LANGUAGE] = language }
    }

    suspend fun login(phone: String) {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = true
            it[Keys.PHONE_NUMBER] = phone.ifBlank { "9876543210" }
        }
    }

    suspend fun logout() {
        context.dataStore.edit {
            it[Keys.IS_LOGGED_IN] = false
        }
    }
}
