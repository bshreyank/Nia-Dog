package com.example.niadog.core.network

import kotlinx.serialization.Serializable

@Serializable
data class NetworkDog(
    val id: String,
    val name: String,
    val breed: String,
    val description: String,
    val imageUrl: String
)

@Serializable
data class NetworkChangeList(
    val id: String,
    val version: Int,
    val isDelete: Boolean
)
