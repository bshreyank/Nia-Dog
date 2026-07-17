package com.example.niadog.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DogDao {
    @Query("SELECT * FROM dogs")
    fun getDogs(): Flow<List<DogEntity>>

    @Query("SELECT * FROM dogs WHERE id = :id")
    fun getDog(id: String): Flow<DogEntity?>

    @Upsert
    suspend fun upsertDogs(dogs: List<DogEntity>)

    @Query("DELETE FROM dogs WHERE id IN (:ids)")
    suspend fun deleteDogs(ids: List<String>)
}
