package com.example.niadog.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dogs")
data class DogEntity(
    @PrimaryKey val id: String,
    val name: String,
    val breed: String,
    val description: String,
    val imageUrl: String
)
