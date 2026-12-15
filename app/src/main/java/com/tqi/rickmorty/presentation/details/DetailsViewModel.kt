package com.tqi.rickmorty.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.tqi.rickmorty.core.config.UiConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.domain.repository.CharacterRepository
import com.tqi.rickmorty.presentation.navigation.DetailsRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailsUiState {
    data object Loading : DetailsUiState

    data class Content(val character: Character) : DetailsUiState

    data class Error(val message: String) : DetailsUiState
}

@HiltViewModel
class DetailsViewModel
@Inject
constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CharacterRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val id = savedStateHandle.toRoute<DetailsRoute>().id
    private val _state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val state: StateFlow<DetailsUiState> = _state
    val isFavorite: StateFlow<Boolean> =
        repository
            .observeIsFavorite(id)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(UiConstants.STATE_TIMEOUT_MS),
                false,
            )

    init {
        observeConnectivity()
        load()
    }

    fun retry() {
        if (!networkMonitor.refresh()) return
        load()
    }

    fun toggleFavorite() {
        if (!networkMonitor.refresh()) return
        val character = (_state.value as? DetailsUiState.Content)?.character ?: return
        viewModelScope.launch { repository.toggleFavorite(character) }
    }

    private fun observeConnectivity() {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                if (online && _state.value is DetailsUiState.Error) {
                    load()
                }
            }
        }
    }

    private fun load() {
        viewModelScope.launch {
            _state.value = DetailsUiState.Loading
            runCatching { repository.getCharacter(id) }
                .onSuccess { _state.value = DetailsUiState.Content(it) }
                .onFailure {
                    if (it is CancellationException) throw it
                    _state.value = DetailsUiState.Error(it.message.orEmpty())
                }
        }
    }
}
