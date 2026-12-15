package com.tqi.rickmorty.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Observes and validates active internet connectivity across the application. */
interface NetworkMonitor {
    val isOnline: StateFlow<Boolean>

    /** Re-evaluates the current network state immediately and updates [isOnline]. */
    fun refresh(): Boolean
}

/**
 * [NetworkMonitor] backed by [ConnectivityManager] that requires both internet capability and
 * validated connectivity so networks without real internet access are treated as offline.
 */
class ConnectivityNetworkMonitor(context: Context) : NetworkMonitor {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE)
            as? ConnectivityManager

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    override val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private var callbackRegistered = false

    private val networkCallback =
        object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                refresh()
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities,
            ) {
                if (network == connectivityManager?.activeNetwork) {
                    _isOnline.value = networkCapabilities.hasValidatedInternet()
                } else {
                    refresh()
                }
            }

            override fun onBlockedStatusChanged(network: Network, blocked: Boolean) {
                if (blocked && network == connectivityManager?.activeNetwork) {
                    _isOnline.value = false
                } else {
                    refresh()
                }
            }

            override fun onLost(network: Network) {
                refresh()
            }

            override fun onUnavailable() {
                refresh()
            }
        }

    init {
        registerCallback()
    }

    override fun refresh(): Boolean {
        val online = checkCurrentConnectivity()
        _isOnline.value = online
        return online
    }

    fun unregister() {
        val manager = connectivityManager ?: return
        if (!callbackRegistered) return
        runCatching { manager.unregisterNetworkCallback(networkCallback) }
        callbackRegistered = false
    }

    private fun registerCallback() {
        val manager = connectivityManager ?: return
        runCatching {
            manager.registerDefaultNetworkCallback(networkCallback)
            callbackRegistered = true
        }
    }

    private fun checkCurrentConnectivity(): Boolean {
        val manager = connectivityManager ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasValidatedInternet()
    }
}

internal fun NetworkCapabilities.hasValidatedInternet(): Boolean =
    hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
        hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
