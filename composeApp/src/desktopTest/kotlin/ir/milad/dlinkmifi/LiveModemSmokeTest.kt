package ir.milad.dlinkmifi

import ir.milad.dlinkmifi.data.DLinkModemApi
import ir.milad.dlinkmifi.network.createModemHttpClient
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

class LiveModemSmokeTest {
    @Test
    fun fetchesLiveDashboardWifiAndMacFilterWhenConnectedToModem() = runBlocking {
        if (System.getenv("LIVE_MODEM_TEST") != "1") return@runBlocking
        val client = createModemHttpClient()
        try {
            val api = DLinkModemApi(client) { "192.168.0.1" }
            val dash = api.fetchDashboard()
            val wifi = api.fetchWifiSettings()
            val macFilter = api.fetchMacFilter()
            assertTrue(dash.batteryLevel in 0..100)
            assertTrue(dash.imei.isNotBlank())
            assertTrue(wifi.ssid.isNotBlank())
            assertTrue(wifi.maxClients in 1..10)
            assertTrue(macFilter.blockedMacs.size <= 10)
        } finally {
            client.close()
        }
    }
}
