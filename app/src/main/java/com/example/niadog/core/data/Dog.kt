package com.example.niadog.core.data

import com.example.niadog.core.database.DogEntity
import com.example.niadog.core.network.NetworkDog

data class Dog(
    val id: String,
    val name: String,
    val breed: String,
    val description: String,
    val imageUrl: String
)

data class UserDog(
    val dog: Dog,
    val isFavorite: Boolean
)

fun NetworkDog.asEntity() = DogEntity(
    id = id,
    name = name,
    breed = breed,
    description = description,
    imageUrl = imageUrl
)

fun DogEntity.asExternalModel() = Dog(
    id = id,
    name = name,
    breed = breed,
    description = description,
    imageUrl = imageUrl
)
