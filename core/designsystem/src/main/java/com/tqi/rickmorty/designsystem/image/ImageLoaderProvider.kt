package com.tqi.rickmorty.designsystem.image

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import com.tqi.rickmorty.core.config.ImageCacheConstants
import okio.Path.Companion.toPath

private const val IMAGE_CACHE_DIRECTORY = "rick_morty_images"

fun createRickMortyImageLoader(context: Context): ImageLoader =
    ImageLoader.Builder(context)
        .memoryCache {
            MemoryCache.Builder()
                .maxSizePercent(context, ImageCacheConstants.MEMORY_CACHE_PERCENT)
                .build()
        }
        .diskCache {
            DiskCache.Builder()
                .directory(context.cacheDir.resolve(IMAGE_CACHE_DIRECTORY).absolutePath.toPath())
                .maxSizeBytes(ImageCacheConstants.MAX_DISK_CACHE_BYTES)
                .build()
        }
        .build()
