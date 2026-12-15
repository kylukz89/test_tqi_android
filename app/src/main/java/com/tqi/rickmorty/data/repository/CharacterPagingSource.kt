package com.tqi.rickmorty.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.tqi.rickmorty.core.config.NetworkConstants
import com.tqi.rickmorty.core.config.PagingConstants
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.HttpStatusException
import com.tqi.rickmorty.core.network.InvalidApiResponseException
import com.tqi.rickmorty.core.network.RateLimitedException
import com.tqi.rickmorty.data.remote.RickMortyApi
import com.tqi.rickmorty.data.remote.readApiBody
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import retrofit2.HttpException
import kotlin.time.Duration.Companion.milliseconds

class CharacterPagingSource(private val api: RickMortyApi, private val query: String) :
    PagingSource<Int, Character>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: PagingConstants.FIRST_PAGE
        return try {
            if (params is LoadParams.Append && page > PagingConstants.FIRST_PAGE) {
                delay(PagingConstants.NEXT_PAGE_DELAY_MS.milliseconds)
            }
            val response = readApiBody {
                api.characters(page, query.trim().takeIf { it.isNotEmpty() })
            }
            val results = response.results ?: throw InvalidApiResponseException()
            val characters = results.mapNotNull { it?.toDomain() }.distinctBy(Character::id)
            if (results.isNotEmpty() && characters.isEmpty()) throw InvalidApiResponseException()
            LoadResult.Page(
                characters,
                if (page == PagingConstants.FIRST_PAGE) null else page - PagingConstants.PAGE_STEP,
                if (response.info?.next.isNullOrBlank()) null else page + PagingConstants.PAGE_STEP,
            )
        } catch (error: HttpException) {
            when (error.code()) {
                NetworkConstants.HTTP_NOT_FOUND ->
                    if (query.isNotBlank()) LoadResult.Page(emptyList(), null, null)
                    else LoadResult.Error(HttpStatusException(NetworkConstants.HTTP_NOT_FOUND))
                NetworkConstants.HTTP_TOO_MANY_REQUESTS -> LoadResult.Error(RateLimitedException())
                else -> LoadResult.Error(HttpStatusException(error.code()))
            }
        } catch (error: IOException) {
            LoadResult.Error(error)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            LoadResult.Error(error)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? =
        state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(PagingConstants.PAGE_STEP)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(PagingConstants.PAGE_STEP)
        }
}
