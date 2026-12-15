package com.tqi.rickmorty.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tqi.rickmorty.designsystem.Dimensions
import com.tqi.rickmorty.designsystem.R as DesignR
import com.tqi.rickmorty.designsystem.components.CharacterRow
import com.tqi.rickmorty.designsystem.components.ConnectivityGate
import com.tqi.rickmorty.designsystem.components.MessageState
import com.tqi.rickmorty.designsystem.components.openConnectivitySettings
import com.tqi.rickmorty.feature.favorites.R

@Composable
fun FavoritesDestination(onOpenDetails: (Int) -> Unit) {
    FavoritesScreen(hiltViewModel(), onOpenDetails)
}

@Composable
internal fun FavoritesScreen(viewModel: FavoritesViewModel, onOpenDetails: (Int) -> Unit) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ConnectivityGate(
        isOnline = isOnline,
        onRetry = viewModel::retryConnection,
        message = stringResource(DesignR.string.no_internet_favorites_message),
        onOpenSettings = { openConnectivitySettings(context) },
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = Dimensions.SCREEN_HORIZONTAL.dp)) {
            Text(
                stringResource(R.string.favorites_title),
                modifier =
                    Modifier.padding(
                        top = Dimensions.DETAIL_TOP_PADDING.dp,
                        bottom = Dimensions.DETAIL_BOTTOM_PADDING.dp,
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )
            if (favorites.isEmpty()) {
                MessageState(
                    stringResource(R.string.no_favorites),
                    modifier = Modifier.weight(Dimensions.FULL_WEIGHT),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = Dimensions.LIST_BOTTOM_PADDING.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.SMALL_SPACING.dp),
                ) {
                    items(favorites, key = { it.id }) { character ->
                        CharacterRow(
                            character,
                            true,
                            { onOpenDetails(character.id) },
                            { viewModel.toggleFavorite(character) },
                        )
                    }
                }
            }
        }
    }
}
