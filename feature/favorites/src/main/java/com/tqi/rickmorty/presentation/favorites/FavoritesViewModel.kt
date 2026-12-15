package com.tqi.rickmorty.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tqi.rickmorty.core.config.UiConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class FavoritesViewModel
@Inject
constructor(
    private val repository: CharacterRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val favorites: StateFlow<List<Character>> =
        repository
            .observeFavorites()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(UiConstants.STATE_TIMEOUT_MS),
                emptyList(),
            )

    fun retryConnection() {
        networkMonitor.refresh()
    }

    fun toggleFavorite(character: Character) {
        if (!networkMonitor.refresh()) return
        viewModelScope.launch { repository.toggleFavorite(character) }
    }
}
