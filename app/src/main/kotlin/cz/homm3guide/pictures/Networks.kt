// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.pictures

import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** A way to the internet. [isFree] is true for Wi-Fi and cable without a data limit. */
data class Way(val isFree: Boolean, val connector: Connector)

/** Opens a connection over one certain network, so that a download cannot move from Wi-Fi to mobile data by itself. */
fun interface Connector {
    fun open(url: URL): HttpURLConnection
}

interface Networks {
    /** The network that the device uses now, null without any. Emits again whenever it changes. */
    val way: Flow<Way?>
}

class AndroidNetworks(private val manager: ConnectivityManager) : Networks {

    override val way: Flow<Way?> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(wayOver(network, networkCapabilities))
            }

            override fun onLost(network: Network) {
                trySend(null)
            }
        }
        // Without a network there is no first call.
        trySend(manager.activeNetwork?.let { network -> manager.getNetworkCapabilities(network)?.let { wayOver(network, it) } })
        manager.registerDefaultNetworkCallback(callback)
        awaitClose { manager.unregisterNetworkCallback(callback) }
    }.distinctUntilChanged()

    private fun wayOver(network: Network, abilities: NetworkCapabilities): Way? {
        if (!abilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return null
        return Way(isFree(abilities), NetworkConnector(network))
    }

    /** Equal for the same network, so that a stronger signal does not look like another way. */
    private data class NetworkConnector(private val network: Network) : Connector {
        override fun open(url: URL): HttpURLConnection = network.openConnection(url) as HttpURLConnection
    }

    companion object {
        /** A phone that shares its mobile data is a Wi-Fi too, but it usually says that it is metered. */
        fun isFree(abilities: NetworkCapabilities): Boolean =
            (abilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || abilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) &&
                abilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }
}
