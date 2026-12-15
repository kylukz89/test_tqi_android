package com.tqi.rickmorty.data.repository

import androidx.paging.PagingSource
import com.tqi.rickmorty.core.config.NetworkConstants
import com.tqi.rickmorty.core.config.PagingConstants
import com.tqi.rickmorty.core.network.RateLimitedException
import com.tqi.rickmorty.data.remote.RickMortyApi
import com.tqi.rickmorty.data.remote.dto.CharacterDto
import com.tqi.rickmorty.data.remote.dto.CharacterPageDto
import com.tqi.rickmorty.data.remote.dto.NamedDto
import com.tqi.rickmorty.data.remote.dto.PageInfoDto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import kotlin.time.Duration.Companion.milliseconds

private const val CHARACTER_ID = 1
private const val NEXT_PAGE = 2
private const val UNKNOWN_QUERY = "unknown"
private const val FAKE_ERROR_BODY = "error"
private const val PLAIN_TEXT_MEDIA_TYPE = "text/plain"
private const val FAKE_NEXT_PAGE_URL = "https://rickandmortyapi.com/api/character?page=$NEXT_PAGE"
private const val FAKE_IMAGE_URL = "https://image"
private const val CHARACTER_NAME = "Rick Sanchez"
private const val CHARACTER_STATUS = "Alive"
private const val CHARACTER_SPECIES = "Human"
private const val CHARACTER_GENDER = "Male"
private const val CHARACTER_PLANET = "Earth"

class CharacterPagingSourceTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `append waits before requesting the next page and cancellation prevents the call`() =
        runTest {
            val api = FakeApi()
            val source = CharacterPagingSource(api, "")
            source.load(PagingSource.LoadParams.Refresh(null, PagingConstants.PAGE_SIZE, false))
            val appendParams =
                PagingSource.LoadParams.Append(NEXT_PAGE, PagingConstants.PAGE_SIZE, false)

            val cancelled = async { source.load(appendParams) }
            runCurrent()
            cancelled.cancel()
            cancelled.join()

            val append = async { source.load(appendParams) }
            advanceTimeBy(PagingConstants.NEXT_PAGE_DELAY_MS.milliseconds)
            assertEquals(listOf(PagingConstants.FIRST_PAGE), api.requestedPages)
            runCurrent()
            append.await()
            assertEquals(listOf(PagingConstants.FIRST_PAGE, NEXT_PAGE), api.requestedPages)
        }

    @Test
    fun `maps api response and follows next page`() = runTest {
        val source = CharacterPagingSource(FakeApi(), "")
        val result =
            source.load(PagingSource.LoadParams.Refresh(null, PagingConstants.PAGE_SIZE, false))
                as PagingSource.LoadResult.Page

        assertEquals(CHARACTER_ID, result.data.single().id)
        assertEquals(NEXT_PAGE, result.nextKey)
    }

    @Test
    fun `turns rate limit into domain failure`() = runTest {
        val source =
            CharacterPagingSource(FakeApi(errorCode = NetworkConstants.HTTP_TOO_MANY_REQUESTS), "")
        val result =
            source.load(PagingSource.LoadParams.Refresh(null, PagingConstants.PAGE_SIZE, false))
                as PagingSource.LoadResult.Error

        assertTrue(result.throwable is RateLimitedException)
    }

    @Test
    fun `empty search result handles api 404 as empty page`() = runTest {
        val source =
            CharacterPagingSource(
                FakeApi(errorCode = NetworkConstants.HTTP_NOT_FOUND),
                UNKNOWN_QUERY,
            )
        val result =
            source.load(PagingSource.LoadParams.Refresh(null, PagingConstants.PAGE_SIZE, false))
                as PagingSource.LoadResult.Page

        assertTrue(result.data.isEmpty())
    }
}

private class FakeApi(private val errorCode: Int? = null) : RickMortyApi {
    val requestedPages = mutableListOf<Int>()

    override suspend fun characters(page: Int, name: String?): Response<CharacterPageDto> {
        requestedPages.add(page)
        errorCode?.let {
            return Response.error(
                it,
                FAKE_ERROR_BODY.toResponseBody(PLAIN_TEXT_MEDIA_TYPE.toMediaType()),
            )
        }
        return Response.success(
            CharacterPageDto(
                PageInfoDto(FAKE_NEXT_PAGE_URL),
                listOf(buildCharacter(CHARACTER_ID)),
            )
        )
    }

    override suspend fun character(id: Int): Response<CharacterDto> =
        Response.success(buildCharacter(id))

    private fun buildCharacter(id: Int) =
        CharacterDto(
            id,
            CHARACTER_NAME,
            CHARACTER_STATUS,
            CHARACTER_SPECIES,
            "",
            CHARACTER_GENDER,
            NamedDto(CHARACTER_PLANET),
            NamedDto(CHARACTER_PLANET),
            FAKE_IMAGE_URL,
        )
}
