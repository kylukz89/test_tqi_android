package com.tqi.rickmorty.presentation.favorites

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.designsystem.R as DesignR
import com.tqi.rickmorty.feature.favorites.R
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class FavoritesScreenTest {
    @get:Rule val compose = createComposeRule()

    private val favorites = MutableStateFlow<List<Character>>(emptyList())
    private val isOnline = MutableStateFlow(true)
    private val viewModel =
        mockk<FavoritesViewModel>(relaxUnitFun = true) {
            every { this@mockk.favorites } returns this@FavoritesScreenTest.favorites
            every { this@mockk.isOnline } returns this@FavoritesScreenTest.isOnline
        }

    @Test
    fun rendersEmptyState() {
        val emptyLabel = RuntimeEnvironment.getApplication().getString(R.string.no_favorites)
        compose.setContent { FavoritesScreen(viewModel) {} }

        compose.onNodeWithText(emptyLabel).assertIsDisplayed()
    }

    @Test
    fun opensFavoriteAndForwardsRemoval() {
        val character =
            Character(1, "Rick Sanchez", "Alive", "Human", "", "Male", "Earth", "Earth", "")
        favorites.value = listOf(character)
        var selectedId: Int? = null

        compose.setContent { FavoritesScreen(viewModel) { selectedId = it } }

        compose.onNodeWithText(character.name).assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(character.id, selectedId) }

        val removeLabel =
            RuntimeEnvironment.getApplication().getString(DesignR.string.remove_favorite)
        compose.onNodeWithContentDescription(removeLabel).performClick()
        verify(exactly = 1) { viewModel.toggleFavorite(character) }
    }

    @Test
    fun rendersNoInternetScreenWhenOfflineAndForwardsRetry() {
        val character =
            Character(1, "Rick Sanchez", "Alive", "Human", "", "Male", "Earth", "Earth", "")
        favorites.value = listOf(character)
        isOnline.value = false

        compose.setContent { FavoritesScreen(viewModel) {} }

        compose
            .onNodeWithText(RuntimeEnvironment.getApplication().getString(DesignR.string.no_internet_title))
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                RuntimeEnvironment.getApplication().getString(DesignR.string.no_internet_favorites_message)
            )
            .assertIsDisplayed()
        compose.onNodeWithText(character.name).assertDoesNotExist()

        compose
            .onNodeWithText(RuntimeEnvironment.getApplication().getString(DesignR.string.no_internet_retry))
            .performClick()
        verify(exactly = 1) { viewModel.retryConnection() }
    }
}
