package com.tqi.rickmorty.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

private const val SELECT_FAVORITES_BY_NAME = "SELECT * FROM $FAVORITES_TABLE ORDER BY name"
private const val FAVORITE_ID_FILTER = "WHERE $FAVORITE_ID_COLUMN = :id"
private const val FAVORITE_EXISTS =
    "SELECT EXISTS(SELECT 1 FROM $FAVORITES_TABLE $FAVORITE_ID_FILTER)"
private const val SELECT_FAVORITE =
    "SELECT * FROM $FAVORITES_TABLE $FAVORITE_ID_FILTER LIMIT 1"
private const val DELETE_FAVORITE = "DELETE FROM $FAVORITES_TABLE $FAVORITE_ID_FILTER"

@Dao
interface FavoriteDao {
    @Query(SELECT_FAVORITES_BY_NAME)
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query(FAVORITE_EXISTS)
    fun observeIsFavorite(id: Int): Flow<Boolean>

    @Query(FAVORITE_EXISTS)
    suspend fun isFavorite(id: Int): Boolean

    @Query(SELECT_FAVORITE)
    suspend fun find(id: Int): FavoriteEntity?

    @Upsert suspend fun upsert(entity: FavoriteEntity)

    @Query(DELETE_FAVORITE)
    suspend fun delete(id: Int)
}
