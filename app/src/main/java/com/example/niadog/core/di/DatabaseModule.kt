package com.example.niadog.core.di

import android.content.Context
import androidx.room.Room
import com.example.niadog.core.database.DogDao
import com.example.niadog.core.database.DogDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDogDatabase(
        @ApplicationContext context: Context
    ): DogDatabase = Room.databaseBuilder(
        context,
        DogDatabase::class.java,
        "dog-database"
    ).build()

    @Provides
    fun provideDogDao(database: DogDatabase): DogDao = database.dogDao()
}
