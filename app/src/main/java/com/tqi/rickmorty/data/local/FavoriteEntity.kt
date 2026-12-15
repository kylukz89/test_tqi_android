package com.tqi.rickmorty.data.local

import androidx.room.Entity
import com.tqi.rickmorty.core.model.Character

internal const val FAVORITES_TABLE = "favorites"
internal const val FAVORITE_ID_COLUMN = "id"

@Entity(tableName = FAVORITES_TABLE, primaryKeys = [FAVORITE_ID_COLUMN])
data class FavoriteEntity(
    val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val type: String,
    val gender: String,
    val origin: String,
    val location: String,
    val imageUrl: String,
) {
    fun toDomain() = Character(id, name, status, species, type, gender, origin, location, imageUrl)

    companion object {
        fun fromDomain(character: Character) =
            FavoriteEntity(
                character.id,
                character.name,
                character.status,
                character.species,
                character.type,
                character.gender,
                character.origin,
                character.location,
                character.imageUrl,
            )
    }
}
