package com.example.niadog.core.di

import com.example.niadog.core.data.DogRepository
import com.example.niadog.core.data.OfflineFirstDogRepository
import com.example.niadog.core.data.OfflineFirstUserDataRepository
import com.example.niadog.core.data.UserDataRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {
    @Binds
    fun bindsDogRepository(
        dogRepository: OfflineFirstDogRepository
    ): DogRepository

    @Binds
    fun bindsUserDataRepository(
        userDataRepository: OfflineFirstUserDataRepository
    ): UserDataRepository
}
