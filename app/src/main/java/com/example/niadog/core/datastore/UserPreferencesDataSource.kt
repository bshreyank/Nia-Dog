package com.example.niadog.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore

    object Keys {
        val FAVORITE_DOG_IDS = stringSetPreferencesKey("favorite_dog_ids")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_SYNC_VERSION = intPreferencesKey("last_sync_version")
    }

    val favoriteDogIds: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[Keys.FAVORITE_DOG_IDS] ?: emptySet()
    }

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val lastSyncVersion: Flow<Int> = dataStore.data.map { preferences ->
        preferences[Keys.LAST_SYNC_VERSION] ?: 0
    }

    suspend fun setDogFavorite(dogId: String, isFavorite: Boolean) {
        dataStore.edit { preferences ->
            val current = preferences[Keys.FAVORITE_DOG_IDS] ?: emptySet()
            val updated = if (isFavorite) {
                current + dogId
            } else {
                current - dogId
            }
            preferences[Keys.FAVORITE_DOG_IDS] = updated
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateLastSyncVersion(version: Int) {
        dataStore.edit { preferences ->
            preferences[Keys.LAST_SYNC_VERSION] = version
        }
    }
}
