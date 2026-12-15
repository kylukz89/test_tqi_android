package com.tqi.rickmorty.data.repository

import androidx.paging.testing.asSnapshot
import com.tqi.rickmorty.core.config.PagingConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.data.local.FavoriteDao
import com.tqi.rickmorty.data.local.FavoriteEntity
import com.tqi.rickmorty.data.remote.RickMortyApi
import com.tqi.rickmorty.data.remote.dto.CharacterDto
import com.tqi.rickmorty.data.remote.dto.CharacterPageDto
import com.tqi.rickmorty.data.remote.dto.NamedDto
import com.tqi.rickmorty.data.remote.dto.PageInfoDto
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.Response

class CharacterRepositoryImplTest {
    private val api = mockk<RickMortyApi>()
    private val dao = mockk<FavoriteDao>()
    private val repository = CharacterRepositoryImpl(api, dao)

    private val character =
        Character(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            origin = "Earth",
            location = "Citadel of Ricks",
            imageUrl = "https://example.test/rick.jpeg",
        )
    private val dto =
        CharacterDto(
            id = character.id,
            name = character.name,
            status = character.status,
            species = character.species,
            type = character.type,
            gender = character.gender,
            origin = NamedDto(character.origin),
            location = NamedDto(character.location),
            image = character.imageUrl,
        )

    @Test
    fun searchForwardsQueryAndMapsPagedResults() = runTest {
        val query = "Rick"
        coEvery { api.characters(PagingConstants.FIRST_PAGE, query) } returns
            Response.success(CharacterPageDto(PageInfoDto(), listOf(dto)))

        assertEquals(listOf(character), repository.characters(query).asSnapshot())
        coVerify(exactly = 1) { api.characters(PagingConstants.FIRST_PAGE, query) }
    }

    @Test
    fun getCharacterMapsApiResponse() = runTest {
        coEvery { api.character(character.id) } returns Response.success(dto)

        assertEquals(character, repository.getCharacter(character.id))
        coVerify(exactly = 1) { api.character(character.id) }
    }

    @Test
    fun getCharacterPropagatesNetworkFailure() = runTest {
        val failure = IOException("Connection lost")
        coEvery { api.character(character.id) } throws failure

        val thrown = runCatching { repository.getCharacter(character.id) }.exceptionOrNull()

        assertSame(failure, thrown)
    }

    @Test
    fun observeFavoritesMapsRoomEntities() = runTest {
        every { dao.observeAll() } returns flowOf(listOf(FavoriteEntity.fromDomain(character)))

        assertEquals(listOf(character), repository.observeFavorites().first())
    }

    @Test
    fun observeIsFavoritePropagatesUpdates() = runTest {
        every { dao.observeIsFavorite(character.id) } returns flowOf(false, true, false)

        assertEquals(
            listOf(false, true, false),
            repository.observeIsFavorite(character.id).toList(),
        )
    }

    @Test
    fun toggleFavoriteInsertsCharacterWhenAbsent() = runTest {
        val entity = FavoriteEntity.fromDomain(character)
        coEvery { dao.isFavorite(character.id) } returns false
        coEvery { dao.upsert(entity) } just Runs

        repository.toggleFavorite(character)

        coVerify(exactly = 1) { dao.upsert(entity) }
        coVerify(exactly = 0) { dao.delete(any()) }
    }

    @Test
    fun toggleFavoriteDeletesCharacterWhenPresent() = runTest {
        coEvery { dao.isFavorite(character.id) } returns true
        coEvery { dao.delete(character.id) } just Runs

        repository.toggleFavorite(character)

        coVerify(exactly = 1) { dao.delete(character.id) }
        coVerify(exactly = 0) { dao.upsert(any()) }
    }
}
