package com.tqi.rickmorty.designsystem.components

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tqi.rickmorty.core.network.NetworkMonitor
import com.tqi.rickmorty.designsystem.Dimensions
import com.tqi.rickmorty.designsystem.R

/** Provides the global [NetworkMonitor] across Compose feature modules without coupling to `:app`. */
val LocalNetworkMonitor = staticCompositionLocalOf<NetworkMonitor?> { null }

/**
 * Reusable global gate that swaps or overlays [content] with [NoInternetScreen] whenever
 * [isOnline] is false. Set [preserveContentWhenOffline] to true when wrapping a navigation host
 * whose back stack and scroll position should survive transient disconnects.
 */
@Composable
fun ConnectivityGate(
    isOnline: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.no_internet_title),
    message: String = stringResource(R.string.no_internet_message),
    onOpenSettings: (() -> Unit)? = null,
    preserveContentWhenOffline: Boolean = false,
    content: @Composable () -> Unit,
) {
    if (!preserveContentWhenOffline) {
        if (isOnline) {
            content()
        } else {
            NoInternetScreen(
                onRetry = onRetry,
                modifier = modifier,
                title = title,
                message = message,
                onOpenSettings = onOpenSettings,
            )
        }
        return
    }

    Box(modifier.fillMaxSize()) {
        content()
        if (!isOnline) {
            NoInternetScreen(
                onRetry = onRetry,
                modifier =
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Main)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    },
                title = title,
                message = message,
                onOpenSettings = onOpenSettings,
            )
        }
    }
}

/** Reusable full-screen offline state displayed when internet is turned off or unavailable. */
@Composable
fun NoInternetScreen(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = stringResource(R.string.no_internet_title),
    message: String = stringResource(R.string.no_internet_message),
    retryLabel: String = stringResource(R.string.no_internet_retry),
    onOpenSettings: (() -> Unit)? = null,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(Dimensions.STATE_PADDING.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier =
                    Modifier.size(Dimensions.OFFLINE_ICON_CONTAINER_SIZE.dp)
                        .clip(CircleShape)
                        .background(
                            MaterialTheme.colorScheme.error.copy(
                                alpha = Dimensions.OFFLINE_BADGE_ALPHA
                            )
                        ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.WifiOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(Dimensions.OFFLINE_ICON_SIZE.dp),
                )
            }
            Spacer(Modifier.height(Dimensions.OFFLINE_TITLE_GAP.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Dimensions.OFFLINE_MESSAGE_GAP.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Dimensions.OFFLINE_ACTIONS_GAP.dp))
            Button(onClick = onRetry) { Text(retryLabel) }
            if (onOpenSettings != null) {
                Spacer(Modifier.height(Dimensions.OFFLINE_BUTTON_GAP.dp))
                OutlinedButton(onClick = onOpenSettings) {
                    Text(stringResource(R.string.no_internet_settings))
                }
            }
        }
    }
}

/** Opens the system connectivity panel or wireless settings if available on the device. */
fun openConnectivitySettings(context: Context) {
    val action =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_INTERNET_CONNECTIVITY
        } else {
            Settings.ACTION_WIRELESS_SETTINGS
        }
    val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure {
            val fallback =
                Intent(Settings.ACTION_WIRELESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(fallback) }
        }
}
