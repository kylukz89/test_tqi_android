package com.tqi.rickmorty.presentation.details

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tqi.rickmorty.R
import com.tqi.rickmorty.designsystem.R as DesignR
import com.tqi.rickmorty.designsystem.Dimensions
import com.tqi.rickmorty.designsystem.components.CharacterImage
import com.tqi.rickmorty.designsystem.components.FavoriteButton
import com.tqi.rickmorty.designsystem.components.LoadingState
import com.tqi.rickmorty.designsystem.components.MessageState

@Composable
fun DetailsScreen(viewModel: DetailsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val favorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Dimensions.TOP_BAR_HORIZONTAL_PADDING.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
            Text(
                stringResource(R.string.character_details),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(Dimensions.FULL_WEIGHT),
            )
            if (state is DetailsUiState.Content) FavoriteButton(favorite, viewModel::toggleFavorite)
        }
        when (val current = state) {
            DetailsUiState.Loading -> LoadingState(Modifier.weight(Dimensions.FULL_WEIGHT))
            is DetailsUiState.Error ->
                MessageState(
                    stringResource(R.string.load_error),
                    stringResource(R.string.retry),
                    viewModel::retry,
                    Modifier.weight(Dimensions.FULL_WEIGHT),
                )
            is DetailsUiState.Content ->
                Column(
                    Modifier.weight(Dimensions.FULL_WEIGHT)
                        .verticalScroll(rememberScrollState())
                        .padding(Dimensions.DETAIL_HORIZONTAL_PADDING.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val name = current.character.name.ifBlank {
                        stringResource(DesignR.string.unknown_character_name)
                    }
                    CharacterImage(
                        current.character.imageUrl,
                        name,
                        Modifier.size(Dimensions.DETAIL_IMAGE_SIZE.dp),
                    )
                    Spacer(Modifier.height(Dimensions.DETAIL_TITLE_GAP.dp))
                    Text(
                        name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(Dimensions.DETAIL_SECTION_GAP.dp))
                    Detail(R.string.status, current.character.status)
                    Detail(R.string.species, current.character.species)
                    Detail(R.string.gender, current.character.gender)
                    Detail(R.string.origin, current.character.origin)
                    Detail(R.string.location, current.character.location)
                }
        }
    }
}

@Composable
private fun Detail(@StringRes label: Int, value: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = Dimensions.DETAIL_ROW_PADDING.dp)) {
        Text(
            stringResource(label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            value.ifBlank { stringResource(DesignR.string.unknown_character_field) },
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
