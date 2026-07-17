package com.example.niadog.core.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CompositeDogRepository @Inject constructor(
    private val dogRepository: DogRepository,
    private val userDataRepository: UserDataRepository
) {
    fun getDogs(): Flow<List<UserDog>> =
        combine(
            dogRepository.getDogs(),
            userDataRepository.favoriteDogIds
        ) { dogs, favorites ->
            dogs.map { dog ->
                UserDog(
                    dog = dog,
                    isFavorite = dog.id in favorites
                )
            }
        }
}
