package com.tqi.rickmorty.presentation.favorites

import com.tqi.rickmorty.core.model.Character
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.domain.repository.CharacterRepository
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository =
        mockk<CharacterRepository>(relaxUnitFun = true) {
            every { observeFavorites() } returns flowOf(emptyList())
        }
    private val isOnline = MutableStateFlow(false)
    private val networkMonitor =
        mockk<NetworkMonitor> {
            every { this@mockk.isOnline } returns this@FavoritesViewModelTest.isOnline
        }

    private val character =
        Character(1, "Rick Sanchez", "Alive", "Human", "", "Male", "Earth", "Earth", "")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `toggleFavorite ignores action when offline`() = runTest {
        every { networkMonitor.refresh() } returns false
        val viewModel = FavoritesViewModel(repository, networkMonitor)

        viewModel.toggleFavorite(character)
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.toggleFavorite(any()) }
    }

    @Test
    fun `toggleFavorite updates repository when online`() = runTest {
        isOnline.value = true
        every { networkMonitor.refresh() } returns true
        val viewModel = FavoritesViewModel(repository, networkMonitor)

        viewModel.toggleFavorite(character)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.toggleFavorite(character) }
    }
}
