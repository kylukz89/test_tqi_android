package com.tqi.rickmorty.presentation.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.tqi.rickmorty.core.config.UiConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CharactersViewModel
@Inject
constructor(
    private val repository: CharacterRepository,
    private val networkMonitor: NetworkMonitor,
) : ViewModel() {
    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query.asStateFlow()
    val characters: Flow<PagingData<Character>> =
        query
            .debounce(UiConstants.SEARCH_DEBOUNCE_MS.milliseconds)
            .distinctUntilChanged()
            .flatMapLatest { repository.characters(it) }
            .cachedIn(viewModelScope)
    val favoriteIds: StateFlow<Set<Int>> =
        repository
            .observeFavorites()
            .map { list -> list.map { it.id }.toSet() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(UiConstants.STATE_TIMEOUT_MS),
                emptySet(),
            )

    fun onQueryChanged(value: String) {
        query.value = value
    }

    fun toggleFavorite(character: Character) {
        if (!networkMonitor.refresh()) return
        viewModelScope.launch { repository.toggleFavorite(character) }
    }
}
