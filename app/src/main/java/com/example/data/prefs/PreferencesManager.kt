package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "apni_himmat_prefs")

class PreferencesManager(private val context: Context) {
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyLanguage = stringPreferencesKey("language_code")
    private val keyOnboardingDone = booleanPreferencesKey("onboarding_done")
    private val keyFounderPhotoBase64 = stringPreferencesKey("founder_photo_base64")
    private val keyCustomLogoBase64 = stringPreferencesKey("custom_logo_base64")
    private val keyCustomDisplayName = stringPreferencesKey("custom_display_name")
    private val keyCustomBio = stringPreferencesKey("custom_bio")
    private val keyLocalUserId = stringPreferencesKey("local_user_id")

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyDarkMode] ?: true
    }

    val languageFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "en"
    }

    val onboardingDoneFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[keyOnboardingDone] ?: false
    }

    val founderPhotoBase64Flow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyFounderPhotoBase64] ?: ""
    }

    val customLogoBase64Flow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyCustomLogoBase64] ?: ""
    }

    val customDisplayNameFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyCustomDisplayName] ?: ""
    }

    val customBioFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyCustomBio] ?: ""
    }

    val localUserIdFlow: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[keyLocalUserId] ?: ""
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[keyDarkMode] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[keyLanguage] = code }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[keyOnboardingDone] = done }
    }

    suspend fun setFounderPhotoBase64(base64: String) {
        context.dataStore.edit { it[keyFounderPhotoBase64] = base64 }
    }

    suspend fun setCustomLogoBase64(base64: String) {
        context.dataStore.edit { it[keyCustomLogoBase64] = base64 }
    }

    suspend fun setProfileDetails(displayName: String, bio: String) {
        context.dataStore.edit {
            it[keyCustomDisplayName] = displayName
            it[keyCustomBio] = bio
        }
    }

    suspend fun ensureLocalUserId(generated: String) {
        context.dataStore.edit { prefs ->
            if (prefs[keyLocalUserId].isNullOrBlank()) {
                prefs[keyLocalUserId] = generated
            }
        }
    }
}
