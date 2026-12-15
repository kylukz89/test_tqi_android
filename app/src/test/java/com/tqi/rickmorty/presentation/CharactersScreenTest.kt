package com.tqi.rickmorty.presentation

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import com.tqi.rickmorty.R
import com.tqi.rickmorty.presentation.characters.CharactersScreen
import com.tqi.rickmorty.presentation.characters.CharactersViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class CharactersScreenTest {
    @get:Rule val compose = createComposeRule()

    private val loaded = LoadStates(
        refresh = LoadState.NotLoading(endOfPaginationReached = false),
        prepend = LoadState.NotLoading(endOfPaginationReached = true),
        append = LoadState.NotLoading(endOfPaginationReached = true),
    )

    private val viewModel =
        mockk<CharactersViewModel>(relaxUnitFun = true) {
            every { searchQuery } returns MutableStateFlow("")
            every { favoriteIds } returns MutableStateFlow(emptySet())
        }

    @Test
    fun rendersCharacterAndOpensDetailsWithItsId() {
        every { viewModel.characters } returns
            flowOf(PagingData.from(listOf(screenCharacter), sourceLoadStates = loaded))
        var selectedId: Int? = null

        compose.setContent { CharactersScreen(viewModel) { selectedId = it } }

        compose.onNodeWithText(screenCharacter.name).assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(screenCharacter.id, selectedId) }
    }

    @Test
    fun rendersEmptyStateAndForwardsSearchInput() {
        every { viewModel.characters } returns
            flowOf(PagingData.empty(sourceLoadStates = loaded))
        val emptyLabel = RuntimeEnvironment.getApplication().getString(R.string.no_characters)
        val query = "Morty"

        compose.setContent { CharactersScreen(viewModel) {} }

        compose.onNodeWithText(emptyLabel).assertIsDisplayed()
        compose.onNode(hasSetTextAction()).performTextInput(query)
        verify(exactly = 1) { viewModel.onQueryChanged(query) }
    }
}
