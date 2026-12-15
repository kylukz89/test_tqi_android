package com.tqi.rickmorty.presentation

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tqi.rickmorty.R
import com.tqi.rickmorty.designsystem.R as DesignR
import com.tqi.rickmorty.presentation.details.DetailsScreen
import com.tqi.rickmorty.presentation.details.DetailsUiState
import com.tqi.rickmorty.presentation.details.DetailsViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class DetailsScreenTest {
    @get:Rule val compose = createComposeRule()

    private val context
        get() = RuntimeEnvironment.getApplication()

    private val state = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    private val favorite = MutableStateFlow(false)
    private val viewModel =
        mockk<DetailsViewModel>(relaxUnitFun = true) {
            every { this@mockk.state } returns this@DetailsScreenTest.state
            every { isFavorite } returns favorite
            every { retry() } returns mockk()
        }

    @Test
    fun rendersCharacterAndForwardsFavoriteAndBackActions() {
        state.value = DetailsUiState.Content(screenCharacter)
        var wentBack = false

        compose.setContent { DetailsScreen(viewModel) { wentBack = true } }

        compose.onNodeWithText(screenCharacter.name).assertIsDisplayed()
        compose
            .onNodeWithContentDescription(context.getString(DesignR.string.favorite))
            .performClick()
        verify(exactly = 1) { viewModel.toggleFavorite() }

        favorite.value = true
        compose
            .onNodeWithContentDescription(context.getString(DesignR.string.remove_favorite))
            .assertIsDisplayed()
        compose.onNodeWithContentDescription(context.getString(R.string.back)).performClick()
        compose.runOnIdle { assertTrue(wentBack) }
    }

    @Test
    fun rendersErrorAndForwardsRetry() {
        state.value = DetailsUiState.Error("Network error")
        compose.setContent { DetailsScreen(viewModel) {} }

        compose.onNodeWithText(context.getString(R.string.load_error)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.retry)).performClick()
        verify(exactly = 1) { viewModel.retry() }
    }
}
