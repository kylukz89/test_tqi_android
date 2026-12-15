package com.tqi.rickmorty.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.tqi.rickmorty.core.config.PagingConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.InvalidApiResponseException
import com.tqi.rickmorty.data.local.FavoriteDao
import com.tqi.rickmorty.data.local.FavoriteEntity
import com.tqi.rickmorty.data.remote.RickMortyApi
import com.tqi.rickmorty.data.remote.readApiBody
import com.tqi.rickmorty.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CharacterRepositoryImpl(private val api: RickMortyApi, private val favorites: FavoriteDao) :
    CharacterRepository {
    override fun characters(query: String): Flow<PagingData<Character>> =
        Pager(
                PagingConfig(
                    pageSize = PagingConstants.PAGE_SIZE,
                    initialLoadSize = PagingConstants.PAGE_SIZE,
                    prefetchDistance = PagingConstants.PREFETCH_DISTANCE,
                    enablePlaceholders = false,
                )
            ) {
                CharacterPagingSource(api, query)
            }
            .flow

    override fun observeFavorites(): Flow<List<Character>> =
        favorites.observeAll().map { it.map(FavoriteEntity::toDomain) }

    override fun observeIsFavorite(id: Int): Flow<Boolean> = favorites.observeIsFavorite(id)

    override suspend fun getCharacter(id: Int): Character =
        readApiBody { api.character(id) }.toDomain()?.takeIf { it.id == id }
            ?: throw InvalidApiResponseException()

    override suspend fun toggleFavorite(character: Character) {
        if (favorites.isFavorite(character.id)) favorites.delete(character.id)
        else favorites.upsert(FavoriteEntity.fromDomain(character))
    }
}
