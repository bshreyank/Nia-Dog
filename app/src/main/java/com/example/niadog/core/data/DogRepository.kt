package com.example.niadog.core.data

import com.example.niadog.core.database.DogDao
import com.example.niadog.core.network.DogNetworkDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface Syncable {
    suspend fun syncWith(currentSyncVersion: Int, updateSyncVersion: suspend (Int) -> Unit): Boolean
}

interface DogRepository : Syncable {
    fun getDogs(): Flow<List<Dog>>
}

@Singleton
class OfflineFirstDogRepository @Inject constructor(
    private val dogDao: DogDao,
    private val network: DogNetworkDataSource,
) : DogRepository {

    override fun getDogs(): Flow<List<Dog>> =
        dogDao.getDogs().map { entities -> entities.map { it.asExternalModel() } }

    override suspend fun syncWith(
        currentSyncVersion: Int,
        updateSyncVersion: suspend (Int) -> Unit
    ): Boolean {
        return try {
            // 1. Fetch change list from network
            val changeList = network.getDogChangeList(currentSyncVersion)
            if (changeList.isEmpty()) return true

            val (deleted, updated) = changeList.partition { it.isDelete }

            // 2. Delete removed items
            if (deleted.isNotEmpty()) {
                dogDao.deleteDogs(deleted.map { it.id })
            }

            // 3. Fetch full content for changed items
            if (updated.isNotEmpty()) {
                val updatedIds = updated.map { it.id }
                updatedIds.chunked(10).forEach { idsChunk ->
                    val networkDogs = network.getDogs(idsChunk)
                    dogDao.upsertDogs(networkDogs.map { it.asEntity() })
                }
            }

            // 4. Update the sync version
            val latestVersion = changeList.maxOf { it.version }
            updateSyncVersion(latestVersion)

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
