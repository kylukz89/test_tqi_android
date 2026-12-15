package com.tqi.rickmorty.core.config

object PagingConstants {
    const val FIRST_PAGE = 1
    const val PAGE_STEP = 1
    const val PAGE_SIZE = 20
    const val PREFETCH_DISTANCE = 1
    const val NEXT_PAGE_DELAY_MS = 1_500L
}

object NetworkConstants {
    const val TIMEOUT_SECONDS = 15L
    const val HTTP_NOT_FOUND = 404
    const val HTTP_TOO_MANY_REQUESTS = 429
}

object UiConstants {
    const val SEARCH_DEBOUNCE_MS = 300L
    const val STATE_TIMEOUT_MS = 5_000L
    const val SPLASH_DURATION_MS = 1_500L
}

object DatabaseConstants {
    const val VERSION = 1
}

object ImageCacheConstants {
    const val MEMORY_CACHE_PERCENT = 0.25
    const val MAX_DISK_CACHE_BYTES = 52_428_800L
}
