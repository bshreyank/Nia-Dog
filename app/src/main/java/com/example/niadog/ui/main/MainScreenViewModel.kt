package com.example.niadog.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.niadog.core.data.CompositeDogRepository
import com.example.niadog.core.data.UserDataRepository
import com.example.niadog.core.data.UserDog
import com.example.niadog.sync.SyncManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val compositeDogRepository: CompositeDogRepository,
    private val userDataRepository: UserDataRepository,
    private val syncManager: SyncManager
) : ViewModel() {

    val uiState: StateFlow<MainScreenUiState> =
        compositeDogRepository.getDogs()
            .map<List<UserDog>, MainScreenUiState>(MainScreenUiState::Success)
            .catch { emit(MainScreenUiState.Error(it)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = MainScreenUiState.Loading
            )

    val isSyncing: StateFlow<Boolean> =
        syncManager.isSyncing
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = false
            )

    init {
        requestSync()
    }

    fun toggleFavorite(dogId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            userDataRepository.setDogFavorite(dogId, isFavorite)
        }
    }

    fun requestSync() {
        syncManager.requestSync()
    }
}

sealed interface MainScreenUiState {
    object Loading : MainScreenUiState
    data class Error(val throwable: Throwable) : MainScreenUiState
    data class Success(val dogs: List<UserDog>) : MainScreenUiState
}
