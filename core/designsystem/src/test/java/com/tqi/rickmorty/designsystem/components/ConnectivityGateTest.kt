package com.tqi.rickmorty.designsystem.components

import android.app.Application
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tqi.rickmorty.designsystem.R
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ConnectivityGateTest {
    @get:Rule val compose = createComposeRule()

    private val context
        get() = RuntimeEnvironment.getApplication()

    @Test
    fun rendersContentWhenOnlineAndSwapsToOfflineScreenWhenDisconnected() {
        var online by mutableStateOf(true)
        var retries = 0

        compose.setContent {
            ConnectivityGate(isOnline = online, onRetry = { retries++ }) {
                Text("Protected content")
            }
        }

        compose.onNodeWithText("Protected content").assertIsDisplayed()

        online = false

        compose.onNodeWithText("Protected content").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.no_internet_title)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.no_internet_message)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.no_internet_retry)).performClick()
        assertEquals(1, retries)
    }

    @Test
    fun preserveContentWhenOfflineOverlaysNoInternetScreenAndForwardsRetry() {
        var retries = 0

        compose.setContent {
            ConnectivityGate(
                isOnline = false,
                onRetry = { retries++ },
                message = context.getString(R.string.no_internet_favorites_message),
                preserveContentWhenOffline = true,
            ) {
                Text("Preserved content")
            }
        }

        compose.onNodeWithText(context.getString(R.string.no_internet_title)).assertIsDisplayed()
        compose
            .onNodeWithText(context.getString(R.string.no_internet_favorites_message))
            .assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.no_internet_retry)).performClick()
        assertEquals(1, retries)
    }
}
