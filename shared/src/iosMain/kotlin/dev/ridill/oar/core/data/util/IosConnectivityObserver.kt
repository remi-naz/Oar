package dev.ridill.oar.core.data.util

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import platform.Network.nw_path_get_status
import platform.Network.nw_path_monitor_cancel
import platform.Network.nw_path_monitor_create
import platform.Network.nw_path_monitor_set_queue
import platform.Network.nw_path_monitor_set_update_handler
import platform.Network.nw_path_monitor_start
import platform.Network.nw_path_status_satisfiable
import platform.Network.nw_path_status_satisfied
import platform.Network.nw_path_status_t
import platform.Network.nw_path_status_unsatisfied
import platform.darwin.dispatch_queue_create

/** [ConnectivityObserver] backed by `NWPathMonitor` (the Network framework), for iOS. */
internal class IosConnectivityObserver : ConnectivityObserver {

    override fun getConnectivityStatus(): Flow<ConnectivityStatus> = callbackFlow {
        val monitor = nw_path_monitor_create()
        nw_path_monitor_set_update_handler(monitor) { path ->
            trySend(connectivityStatusFor(nw_path_get_status(path)))
        }
        // A null attribute makes a serial queue
        nw_path_monitor_set_queue(monitor, dispatch_queue_create("dev.ridill.oar.connectivity", null))
        nw_path_monitor_start(monitor)

        awaitClose {
            nw_path_monitor_cancel(monitor)
        }
    }
}

/**
 * Maps a path status to the statuses Android reports: a usable path is [ConnectivityStatus.CONNECTED];
 * one that needs a connection to be set up first (such as an on-demand VPN) has no internet yet.
 */
internal fun connectivityStatusFor(status: nw_path_status_t): ConnectivityStatus = when (status) {
    nw_path_status_satisfied -> ConnectivityStatus.CONNECTED
    nw_path_status_satisfiable -> ConnectivityStatus.NO_INTERNET
    nw_path_status_unsatisfied -> ConnectivityStatus.LOST
    else -> ConnectivityStatus.UNAVAILABLE
}
