package com.tqi.rickmorty.core.network

import java.io.IOException

class RateLimitedException : IOException()

class HttpStatusException(val statusCode: Int) : IOException()

class InvalidApiResponseException(cause: Throwable? = null) : IOException(cause)
