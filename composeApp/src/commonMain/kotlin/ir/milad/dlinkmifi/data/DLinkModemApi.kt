package ir.milad.dlinkmifi.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.encodeURLParameter
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.put

@Serializable
private data class SendSmsPayload(
    val pnumber: String,
    val content: String
)

@Serializable
private data class DeleteSmsItem(
    val id: Int,
    val curpage: Int
)

@Serializable
private data class ChangeWifiPayload(
    val username: String,
    val password: String,
    val maxcount: String,
    val iswifihot: String,
    val wifitype: Int,
    val bandtype: Int,
    val isHide: Int,
    val isClose: Int
)

class DLinkModemApi(
    private val client: HttpClient,
    private val gatewayProvider: () -> String
) {

    private fun baseUrl(): String {
        val host = gatewayProvider().trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        return "http://${host.ifBlank { "192.168.0.1" }}"
    }

    suspend fun fetchDashboard(): DashboardInfo {
        val text = client.get("${baseUrl()}/jsonp_dashboard?callback=cb").bodyAsText()
        return ModemParser.parseDashboard(text)
    }

    suspend fun fetchInternetConnection(): InternetConnectionInfo {
        val text = client.get("${baseUrl()}/jsonp_internetconn?callback=cb").bodyAsText()
        return ModemParser.parseInternetConnection(text)
    }

    suspend fun setInternetConnection(
        mode: NetworkMode,
        roaming: Boolean,
        dataOpen: Boolean
    ) {
        val roamingFlag = if (roaming) 1 else 0
        val dataFlag = if (dataOpen) 1 else 0
        val payload = "%7Btype:${mode.code},roaming:$roamingFlag,isdataopen:$dataFlag%7D"
        client.get("${baseUrl()}/postnetwork?callback=cb&postnetwork=$payload").bodyAsText()
    }

    suspend fun fetchTrafficStats(): TrafficStatsInfo {
        val text = client.get("${baseUrl()}/jsonp_statistics?callback=cb").bodyAsText()
        return ModemParser.parseTrafficStats(text)
    }

    suspend fun clearTrafficStats() {
        client.get("${baseUrl()}/triffic_clear?callback=cb").bodyAsText()
    }

    suspend fun fetchConnectedDevices(): List<ConnectedDevice> {
        val text = client.get("${baseUrl()}/jsonp_device_management_all?callback=cb").bodyAsText()
        return ModemParser.parseConnectedDevices(text)
    }

    suspend fun fetchSmsPage(pageIndex: Int): SmsPageResponse {
        val safePage = pageIndex.coerceAtLeast(1)
        val text = client.get("${baseUrl()}/PageList?callback=cb&pageIndex=$safePage").bodyAsText()
        return ModemParser.parseSmsPage(text)
    }

    suspend fun sendSms(phoneNumber: String, content: String): Boolean {
        val jsonPayload = ModemParser.json.encodeToString(
            SendSmsPayload(
                pnumber = phoneNumber.trim(),
                content = content
            )
        )
        val encoded = jsonPayload.encodeURLParameter()
        val submitText = client.get("${baseUrl()}/PostMessageList?callback=cb&MessageList=$encoded").bodyAsText()
        if (ModemParser.parseStateInt(submitText) != 1) {
            return false
        }
        repeat(12) {
            delay(2500)
            val statusText = client.get("${baseUrl()}/messageback?callback=cb").bodyAsText()
            when (ModemParser.parseStateString(statusText)) {
                "1" -> return true
                "0" -> return false
            }
        }
        return false
    }

    suspend fun deleteSms(messageId: Int, currentPage: Int): Boolean {
        val items = listOf(DeleteSmsItem(id = messageId, curpage = currentPage))
        val encoded = ModemParser.json.encodeToString(items).encodeURLParameter()
        val text = client.get("${baseUrl()}/DeleteList?callback=cb&deleList=$encoded").bodyAsText()
        return ModemParser.parseStateInt(text) == 1
    }

    suspend fun sendUssd(code: String): String {
        val sanitized = code.trim().replace("#", "%23")
        val payload = "%7B%22ussdnumber%22:%22$sanitized%22%7D"
        val submitText = client.get("${baseUrl()}/ussd?callback=cb&ussdparam=$payload").bodyAsText()
        if (ModemParser.parseStateInt(submitText) != 1) {
            error("ارسال کد دستوری توسط مودم رد شد.")
        }
        repeat(12) {
            delay(2500)
            val replyText = client.get("${baseUrl()}/ussdback?callback=cb").bodyAsText()
            val state = ModemParser.parseStateString(replyText)
            if (state.isNotBlank()) {
                return state
            }
        }
        error("پاسخی از شبکه دریافت نشد.")
    }

    suspend fun rebootModem() {
        client.get("${baseUrl()}/jsonp_reset?callback=cb").bodyAsText()
    }

    suspend fun powerOffModem() {
        client.get("${baseUrl()}/jsonp_power_off?callback=cb").bodyAsText()
    }

    suspend fun fetchWifiSettings(): WifiSettingsInfo {
        val text = client.get("${baseUrl()}/jsonp_uapxb_wlan_security_settings?callback=cb").bodyAsText()
        return ModemParser.parseWifiSettings(text)
    }

    suspend fun updateWifiSettings(
        ssid: String,
        password: String,
        maxClients: Int,
        isHidden: Boolean,
        current: WifiSettingsInfo?
    ): Boolean {
        val payload = ChangeWifiPayload(
            username = ssid.trim(),
            password = password.trim(),
            maxcount = maxClients.coerceIn(1, 10).toString(),
            iswifihot = current?.isBroadcast?.ifBlank { "1" } ?: "1",
            wifitype = 4,
            bandtype = current?.bandType ?: 0,
            isHide = if (isHidden) 1 else 0,
            isClose = 1
        )
        val encoded = ModemParser.json.encodeToString(payload).encodeURLParameter()
        val text = client.get("${baseUrl()}/changeWifi?callback=cb&wifiparam=$encoded").bodyAsText()
        return ModemParser.parseStateInt(text) == 1
    }

    suspend fun fetchMacFilter(): MacFilterInfo {
        val text = client.get("${baseUrl()}/jsonp_macfilterslist?callback=cb").bodyAsText()
        return ModemParser.parseMacFilter(text)
    }

    suspend fun updateMacFilter(blockedMacs: List<String>): MacFilterInfo {
        val cleanList = blockedMacs
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(10)
        val payloadJson = buildJsonArray {
            for (i in 0 until 10) {
                addJsonObject {
                    put("id", i)
                    put("mac", cleanList.getOrElse(i) { "" })
                }
            }
            addJsonObject {
                put("macstatus", if (cleanList.isEmpty()) 0 else 2)
            }
        }.toString()
        val encoded = payloadJson.encodeURLParameter()
        client.get("${baseUrl()}/wirelessmacfilters?callback=cb&macfiltersparm=$encoded").bodyAsText()
        return fetchMacFilter()
    }
}
