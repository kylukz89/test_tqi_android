package com.tqi.rickmorty

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import com.tqi.rickmorty.designsystem.image.createRickMortyImageLoader
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RickMortyApplication : Application(), SingletonImageLoader.Factory {
    override fun newImageLoader(context: Context): ImageLoader = createRickMortyImageLoader(context)
}
