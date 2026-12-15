package com.tqi.rickmorty.presentation.navigation

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tqi.rickmorty.R
import com.tqi.rickmorty.designsystem.R as DesignR
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class MainNavigationTest {
    @get:Rule val compose = createComposeRule()

    private val context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun showsOfflineScreenGloballyAndValidatesWhenTryingToUseFavorites() {
        var online by mutableStateOf(false)
        var retries = 0

        compose.setContent {
            MainNavigation(
                isOnline = online,
                onRetryConnectivity = {
                    retries++
                    online
                },
            )
        }

        compose.onNodeWithText(context.getString(DesignR.string.no_internet_title)).assertIsDisplayed()
        compose
            .onNodeWithText(context.getString(DesignR.string.no_internet_message))
            .assertIsDisplayed()

        compose.onNodeWithText(context.getString(R.string.favorites_tab)).performClick()
        assertEquals(1, retries)

        compose
            .onNodeWithText(context.getString(DesignR.string.no_internet_favorites_message))
            .assertIsDisplayed()

        compose.onNodeWithText(context.getString(DesignR.string.no_internet_retry)).performClick()
        assertEquals(2, retries)
    }
}
