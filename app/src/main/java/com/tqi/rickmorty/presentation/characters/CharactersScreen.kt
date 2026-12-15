package com.tqi.rickmorty.presentation.characters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.tqi.rickmorty.R
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.RateLimitedException
import com.tqi.rickmorty.designsystem.Dimensions
import com.tqi.rickmorty.designsystem.components.CharacterRow
import com.tqi.rickmorty.designsystem.components.LoadingState
import com.tqi.rickmorty.designsystem.components.MessageState
import com.tqi.rickmorty.designsystem.components.SearchBar
import kotlinx.coroutines.flow.filterNotNull

@Composable
fun CharactersScreen(
    viewModel: CharactersViewModel,
    isOnline: Boolean = true,
    onOpenDetails: (Int) -> Unit,
) {
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val items = viewModel.characters.collectAsLazyPagingItems()
    LaunchedEffect(isOnline) {
        if (isOnline && items.loadState.refresh is LoadState.Error) {
            items.retry()
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = Dimensions.SCREEN_HORIZONTAL.dp)) {
        SearchBar(
            query,
            viewModel::onQueryChanged,
            stringResource(R.string.search_characters),
            Modifier.padding(
                top = Dimensions.SEARCH_VERTICAL.dp,
                bottom = Dimensions.SEARCH_VERTICAL.dp,
            ),
        )
        when (val state = items.loadState.refresh) {
            is LoadState.Loading -> LoadingState(Modifier.weight(Dimensions.FULL_WEIGHT))
            is LoadState.Error ->
                MessageState(
                    if (state.error is RateLimitedException)
                        stringResource(R.string.rate_limit_error)
                    else stringResource(R.string.load_error),
                    stringResource(R.string.retry),
                    items::retry,
                    Modifier.weight(Dimensions.FULL_WEIGHT),
                )
            is LoadState.NotLoading ->
                if (items.itemCount == 0) {
                    MessageState(
                        stringResource(R.string.no_characters),
                        modifier = Modifier.weight(Dimensions.FULL_WEIGHT),
                    )
                } else {
                    CharacterList(
                        items,
                        favoriteIds,
                        onOpenDetails,
                        viewModel::toggleFavorite,
                        Modifier.weight(Dimensions.FULL_WEIGHT),
                    )
                }
        }
    }
}

@Composable
private fun CharacterList(
    items: LazyPagingItems<Character>,
    favoriteIds: Set<Int>,
    onOpenDetails: (Int) -> Unit,
    onFavorite: (Character) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(items, listState, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow {
                    val lastIndex = items.itemCount - 1
                    val lastCharacter = items.itemSnapshotList.items.lastOrNull()
                    val append = items.loadState.append
                    val layout = listState.layoutInfo
                    if (
                        lastCharacter != null &&
                            append is LoadState.NotLoading &&
                            !append.endOfPaginationReached &&
                            layout.visibleItemsInfo.any {
                                it.index == lastIndex &&
                                    it.key == lastCharacter.id &&
                                    it.offset < layout.viewportEndOffset &&
                                    it.offset + it.size > layout.viewportStartOffset
                            }
                    )
                        lastIndex
                    else null
                }
                .filterNotNull()
                .collect { index -> items[index] }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(Dimensions.SMALL_SPACING.dp),
    ) {
        items(items.itemCount, key = items.itemKey { it.id }) { index ->
            items.peek(index)?.let { character ->
                CharacterRow(
                    character,
                    character.id in favoriteIds,
                    { onOpenDetails(character.id) },
                    { onFavorite(character) },
                )
            }
        }
        if (items.loadState.append is LoadState.Loading)
            item {
                Box(
                    Modifier.fillMaxWidth().padding(Dimensions.CARD_PADDING.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        val appendError = items.loadState.append as? LoadState.Error
        if (appendError != null)
            item {
                Row(
                    Modifier.fillMaxWidth().padding(Dimensions.CARD_PADDING.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (appendError.error is RateLimitedException)
                            stringResource(R.string.rate_limit_error)
                        else stringResource(R.string.pagination_error),
                        Modifier.weight(Dimensions.FULL_WEIGHT),
                    )
                    TextButton(onClick = items::retry) { Text(stringResource(R.string.retry)) }
                }
            }
    }
}
