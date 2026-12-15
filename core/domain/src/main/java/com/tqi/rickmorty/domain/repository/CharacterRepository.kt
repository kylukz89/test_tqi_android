package com.tqi.rickmorty.domain.repository

import androidx.paging.PagingData
import com.tqi.rickmorty.core.model.Character
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun characters(query: String): Flow<PagingData<Character>>

    fun observeFavorites(): Flow<List<Character>>

    fun observeIsFavorite(id: Int): Flow<Boolean>

    suspend fun getCharacter(id: Int): Character

    suspend fun toggleFavorite(character: Character)
}
