package com.example.niadog.core.data

import com.example.niadog.core.datastore.UserPreferencesDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserDataRepository {
    val favoriteDogIds: Flow<Set<String>>
    val onboardingCompleted: Flow<Boolean>
    val lastSyncVersion: Flow<Int>
    suspend fun setDogFavorite(dogId: String, isFavorite: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun updateLastSyncVersion(version: Int)
}

@Singleton
class OfflineFirstUserDataRepository @Inject constructor(
    private val preferencesDataSource: UserPreferencesDataSource
) : UserDataRepository {

    override val favoriteDogIds: Flow<Set<String>> = preferencesDataSource.favoriteDogIds
    override val onboardingCompleted: Flow<Boolean> = preferencesDataSource.onboardingCompleted
    override val lastSyncVersion: Flow<Int> = preferencesDataSource.lastSyncVersion

    override suspend fun setDogFavorite(dogId: String, isFavorite: Boolean) {
        preferencesDataSource.setDogFavorite(dogId, isFavorite)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        preferencesDataSource.setOnboardingCompleted(completed)
    }

    override suspend fun updateLastSyncVersion(version: Int) {
        preferencesDataSource.updateLastSyncVersion(version)
    }
}
