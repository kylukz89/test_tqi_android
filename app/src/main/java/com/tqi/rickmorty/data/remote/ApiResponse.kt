package com.tqi.rickmorty.data.remote

import com.tqi.rickmorty.core.network.InvalidApiResponseException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response

internal suspend fun <T : Any> readApiBody(request: suspend () -> Response<T>): T {
    val response = try {
        request()
    } catch (error: SerializationException) {
        throw InvalidApiResponseException(error)
    }
    if (!response.isSuccessful) throw HttpException(response)
    return response.body() ?: throw InvalidApiResponseException()
}
