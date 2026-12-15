package com.tqi.rickmorty.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable data object CharactersRoute

@Serializable data object FavoritesRoute

@Serializable data class DetailsRoute(val id: Int)
