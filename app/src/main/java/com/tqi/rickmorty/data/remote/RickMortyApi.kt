package com.tqi.rickmorty.data.remote

import com.tqi.rickmorty.data.remote.dto.CharacterDto
import com.tqi.rickmorty.data.remote.dto.CharacterPageDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

private const val CHARACTERS_PATH = "character"
private const val PAGE_QUERY = "page"
private const val NAME_QUERY = "name"
private const val CHARACTER_ID_PATH_PARAMETER = "id"
private const val CHARACTER_PATH = "$CHARACTERS_PATH/{$CHARACTER_ID_PATH_PARAMETER}"

interface RickMortyApi {
    @GET(CHARACTERS_PATH)
    suspend fun characters(
        @Query(PAGE_QUERY) page: Int,
        @Query(NAME_QUERY) name: String?,
    ): Response<CharacterPageDto>

    @GET(CHARACTER_PATH)
    suspend fun character(@Path(CHARACTER_ID_PATH_PARAMETER) id: Int): Response<CharacterDto>
}
