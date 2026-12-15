package com.tqi.rickmorty.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tqi.rickmorty.R
import com.tqi.rickmorty.core.config.UiConstants
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.designsystem.R as DesignR
import com.tqi.rickmorty.designsystem.components.ConnectivityGate
import com.tqi.rickmorty.designsystem.components.LocalNetworkMonitor
import com.tqi.rickmorty.designsystem.components.NoInternetScreen
import com.tqi.rickmorty.designsystem.components.openConnectivitySettings
import com.tqi.rickmorty.presentation.characters.CharactersScreen
import com.tqi.rickmorty.presentation.characters.CharactersViewModel
import com.tqi.rickmorty.presentation.details.DetailsScreen
import com.tqi.rickmorty.presentation.details.DetailsViewModel
import com.tqi.rickmorty.presentation.favorites.FavoritesDestination
import com.tqi.rickmorty.presentation.theme.AppBackground
import com.tqi.rickmorty.presentation.theme.PortalGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ConnectivityViewModel @Inject constructor(val networkMonitor: NetworkMonitor) : ViewModel() {
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    fun refreshConnectivity(): Boolean = networkMonitor.refresh()
}

@Composable
fun RickMortyApp(connectivityViewModel: ConnectivityViewModel = hiltViewModel()) {
    val isOnline by connectivityViewModel.isOnline.collectAsStateWithLifecycle()
    var splashVisible by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(UiConstants.SPLASH_DURATION_MS.milliseconds)
        splashVisible = false
    }
    CompositionLocalProvider(LocalNetworkMonitor provides connectivityViewModel.networkMonitor) {
        if (splashVisible) {
            SplashScreen()
        } else {
            MainNavigation(
                isOnline = isOnline,
                onRetryConnectivity = { connectivityViewModel.refreshConnectivity() },
            )
        }
    }
}

@Composable
private fun SplashScreen() {
    Column(
        Modifier.fillMaxSize().background(AppBackground),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            stringResource(R.string.brand_rick),
            color = PortalGreen,
            style = MaterialTheme.typography.displaySmall,
        )
        Text(
            stringResource(R.string.brand_morty),
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
        )
    }
}

@Composable
internal fun MainNavigation(
    isOnline: Boolean,
    onRetryConnectivity: () -> Boolean,
    navController: NavHostController = rememberNavController(),
) {
    val entry by navController.currentBackStackEntryAsState()
    val destination = entry?.destination
    val context = LocalContext.current

    var hasBeenOnline by rememberSaveable { mutableStateOf(isOnline) }
    var pendingFavoritesTab by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(isOnline) {
        if (isOnline) {
            hasBeenOnline = true
        }
    }

    LaunchedEffect(hasBeenOnline) {
        if (hasBeenOnline && pendingFavoritesTab && destination?.hasRoute<FavoritesRoute>() != true) {
            navController.navigateToTab(FavoritesRoute)
            pendingFavoritesTab = false
        }
    }

    val isFavoritesSelected =
        if (hasBeenOnline) destination?.hasRoute<FavoritesRoute>() == true else pendingFavoritesTab
    val showBottomBar = destination?.hasRoute<DetailsRoute>() != true
    val offlineMessage =
        stringResource(
            if (isFavoritesSelected) DesignR.string.no_internet_favorites_message
            else DesignR.string.no_internet_message
        )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = !isFavoritesSelected,
                        onClick = {
                            pendingFavoritesTab = false
                            onRetryConnectivity()
                            if (hasBeenOnline) {
                                navController.navigateToTab(CharactersRoute)
                            }
                        },
                        icon = { Icon(Icons.Default.Person, null) },
                        label = { Text(stringResource(R.string.characters_tab)) },
                    )
                    NavigationBarItem(
                        selected = isFavoritesSelected,
                        onClick = {
                            pendingFavoritesTab = true
                            onRetryConnectivity()
                            if (hasBeenOnline) {
                                navController.navigateToTab(FavoritesRoute)
                            }
                        },
                        icon = { Icon(Icons.Default.FavoriteBorder, null) },
                        label = { Text(stringResource(R.string.favorites_tab)) },
                    )
                }
            }
        }
    ) { padding ->
        val contentModifier = Modifier.padding(padding)
        if (!hasBeenOnline) {
            NoInternetScreen(
                onRetry = { onRetryConnectivity() },
                modifier = contentModifier,
                message = offlineMessage,
                onOpenSettings = { openConnectivitySettings(context) },
            )
        } else {
            ConnectivityGate(
                isOnline = isOnline,
                onRetry = { onRetryConnectivity() },
                modifier = contentModifier,
                message = offlineMessage,
                onOpenSettings = { openConnectivitySettings(context) },
                preserveContentWhenOffline = true,
            ) {
                NavHost(navController, startDestination = CharactersRoute) {
                    composable<CharactersRoute> {
                        CharactersScreen(hiltViewModel<CharactersViewModel>(), isOnline = isOnline) {
                            navController.navigate(DetailsRoute(it))
                        }
                    }
                    composable<FavoritesRoute> {
                        FavoritesDestination { navController.navigate(DetailsRoute(it)) }
                    }
                    composable<DetailsRoute> {
                        DetailsScreen(hiltViewModel<DetailsViewModel>()) {
                            navController.popBackStack()
                        }
                    }
                }
            }
        }
    }
}

private fun <T : Any> NavHostController.navigateToTab(route: T) {
    navigate(route) {
        popUpTo(CharactersRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
