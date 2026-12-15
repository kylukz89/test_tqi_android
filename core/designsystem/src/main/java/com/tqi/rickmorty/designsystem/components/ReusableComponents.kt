package com.tqi.rickmorty.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.designsystem.Colors
import com.tqi.rickmorty.designsystem.Dimensions
import com.tqi.rickmorty.designsystem.R

@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(placeholder) },
        shape = RoundedCornerShape(Dimensions.SEARCH_RADIUS.dp),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
    )
}

@Composable
fun CharacterImage(url: String, name: String, modifier: Modifier = Modifier) {
    val imageModifier = modifier.clip(RoundedCornerShape(Dimensions.IMAGE_RADIUS.dp))
    if (url.isBlank()) {
        ImageErrorState(imageModifier)
        return
    }
    val context = LocalContext.current
    val request =
        ImageRequest.Builder(context).data(url).memoryCacheKey(url).diskCacheKey(url).build()
    SubcomposeAsyncImage(
        model = request,
        contentDescription = name,
        contentScale = ContentScale.Crop,
        modifier = imageModifier,
        loading = { ImageLoadingState() },
        error = { ImageErrorState() },
    )
}

@Composable
private fun ImageLoadingState() {
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(Dimensions.IMAGE_LOADING_SIZE.dp),
            strokeWidth = Dimensions.PROGRESS_STROKE_WIDTH.dp,
        )
    }
}

@Composable
private fun ImageErrorState(modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(R.string.image_error),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription =
                stringResource(if (isFavorite) R.string.remove_favorite else R.string.favorite),
            tint =
                if (isFavorite) Colors.FavoritePink else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun CharacterRow(
    character: Character,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
) {
    val name = character.name.ifBlank { stringResource(R.string.unknown_character_name) }
    val unknown = stringResource(R.string.unknown_character_field)
    Surface(
        shape = RoundedCornerShape(Dimensions.CARD_RADIUS.dp),
        tonalElevation = Dimensions.CARD_ELEVATION.dp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(Dimensions.CARD_PADDING.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CharacterImage(
                character.imageUrl,
                name,
                Modifier.size(Dimensions.IMAGE_SIZE.dp),
            )
            Column(
                Modifier.weight(Dimensions.FULL_WEIGHT)
                    .padding(horizontal = Dimensions.CARD_PADDING.dp)
            ) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(Dimensions.TEXT_GAP.dp))
                Text(
                    stringResource(
                        R.string.character_summary,
                        character.status.ifBlank { unknown },
                        character.species.ifBlank { unknown },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FavoriteButton(isFavorite, onFavoriteClick)
        }
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun MessageState(
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().padding(Dimensions.STATE_PADDING.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(message, style = MaterialTheme.typography.titleMedium)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(Dimensions.STATE_ACTION_GAP.dp))
            OutlinedButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}
