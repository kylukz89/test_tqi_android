package com.tqi.rickmorty.data.remote.dto

import com.tqi.rickmorty.core.model.Character
import kotlinx.serialization.Serializable

@Serializable
data class CharacterPageDto(
    val info: PageInfoDto? = null,
    val results: List<CharacterDto?>? = null,
)

@Serializable data class PageInfoDto(val next: String? = null)

@Serializable
data class CharacterDto(
    val id: Int? = null,
    val name: String? = null,
    val status: String? = null,
    val species: String? = null,
    val type: String? = null,
    val gender: String? = null,
    val origin: NamedDto? = null,
    val location: NamedDto? = null,
    val image: String? = null,
) {
    fun toDomain(): Character? {
        val characterId = id?.takeIf { it > 0 } ?: return null
        return Character(
            id = characterId,
            name = name.orEmpty(),
            status = status.orEmpty(),
            species = species.orEmpty(),
            type = type.orEmpty(),
            gender = gender.orEmpty(),
            origin = origin?.name.orEmpty(),
            location = location?.name.orEmpty(),
            imageUrl = image.orEmpty(),
        )
    }
}

@Serializable data class NamedDto(val name: String? = null)
