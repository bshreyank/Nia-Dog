package com.example.niadog.core.network

interface DogNetworkDataSource {
    suspend fun getDogChangeList(afterVersion: Int): List<NetworkChangeList>
    suspend fun getDogs(ids: List<String>): List<NetworkDog>
}
