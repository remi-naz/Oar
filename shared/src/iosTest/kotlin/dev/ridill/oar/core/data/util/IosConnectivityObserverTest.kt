package dev.ridill.oar.core.data.util

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import platform.Network.nw_path_status_invalid
import platform.Network.nw_path_status_satisfiable
import platform.Network.nw_path_status_satisfied
import platform.Network.nw_path_status_unsatisfied
import kotlin.test.Test
import kotlin.test.assertEquals

class IosConnectivityObserverTest {

    @Test
    fun pathStatuses_mapToAndroidStatuses() {
        assertEquals(ConnectivityStatus.CONNECTED, connectivityStatusFor(nw_path_status_satisfied))
        assertEquals(ConnectivityStatus.NO_INTERNET, connectivityStatusFor(nw_path_status_satisfiable))
        assertEquals(ConnectivityStatus.LOST, connectivityStatusFor(nw_path_status_unsatisfied))
        assertEquals(ConnectivityStatus.UNAVAILABLE, connectivityStatusFor(nw_path_status_invalid))
    }

    @Test
    fun monitor_reportsTheCurrentPath() = runTest {
        // NWPathMonitor sends the current path as soon as it starts
        IosConnectivityObserver().getConnectivityStatus().first()
    }
}
