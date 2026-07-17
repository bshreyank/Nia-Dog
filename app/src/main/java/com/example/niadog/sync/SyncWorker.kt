package com.example.niadog.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.niadog.core.data.DogRepository
import com.example.niadog.core.data.UserDataRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val dogRepository: DogRepository,
    private val userDataRepository: UserDataRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val currentVersion = userDataRepository.lastSyncVersion.first()
        val success = dogRepository.syncWith(
            currentSyncVersion = currentVersion,
            updateSyncVersion = { newVersion ->
                userDataRepository.updateLastSyncVersion(newVersion)
            }
        )
        return if (success) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
