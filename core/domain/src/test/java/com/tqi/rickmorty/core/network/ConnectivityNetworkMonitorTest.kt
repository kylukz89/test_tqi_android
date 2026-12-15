@file:Suppress("DEPRECATION")

package com.tqi.rickmorty.core.network

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.NetworkInfo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowNetwork
import org.robolectric.shadows.ShadowNetworkCapabilities
import org.robolectric.shadows.ShadowNetworkInfo

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ConnectivityNetworkMonitorTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    @Test
    fun `isOnline is false when active network is absent`() {
        shadowOf(connectivityManager).clearAllNetworks()

        val monitor = ConnectivityNetworkMonitor(context)

        assertFalse(monitor.isOnline.value)
        assertFalse(monitor.refresh())
        monitor.unregister()
    }

    @Test
    fun `isOnline is false when network has internet capability without validation`() {
        val network = ShadowNetwork.newInstance(ConnectivityManager.TYPE_WIFI)
        val networkInfo =
            ShadowNetworkInfo.newInstance(
                NetworkInfo.DetailedState.CONNECTED,
                ConnectivityManager.TYPE_WIFI,
                0,
                true,
                NetworkInfo.State.CONNECTED,
            )
        val capabilities = ShadowNetworkCapabilities.newInstance()
        shadowOf(capabilities).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        shadowOf(connectivityManager).apply {
            clearAllNetworks()
            addNetwork(network, networkInfo)
            setActiveNetworkInfo(networkInfo)
            setNetworkCapabilities(network, capabilities)
        }

        val monitor = ConnectivityNetworkMonitor(context)

        assertFalse(monitor.isOnline.value)
        monitor.unregister()
    }

    @Test
    fun `isOnline becomes true when active network has validated internet and updates on refresh`() {
        val shadowCm = shadowOf(connectivityManager)
        shadowCm.clearAllNetworks()
        val monitor = ConnectivityNetworkMonitor(context)
        assertFalse(monitor.isOnline.value)

        val network = ShadowNetwork.newInstance(ConnectivityManager.TYPE_WIFI)
        val networkInfo =
            ShadowNetworkInfo.newInstance(
                NetworkInfo.DetailedState.CONNECTED,
                ConnectivityManager.TYPE_WIFI,
                0,
                true,
                NetworkInfo.State.CONNECTED,
            )
        val capabilities = ShadowNetworkCapabilities.newInstance()
        shadowOf(capabilities).apply {
            addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
        shadowCm.addNetwork(network, networkInfo)
        shadowCm.setActiveNetworkInfo(networkInfo)
        shadowCm.setNetworkCapabilities(network, capabilities)

        assertTrue(monitor.refresh())
        assertTrue(monitor.isOnline.value)

        shadowCm.clearAllNetworks()
        assertFalse(monitor.refresh())
        assertFalse(monitor.isOnline.value)
        monitor.unregister()
    }
}
