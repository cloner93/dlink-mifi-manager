package ir.milad.dlinkmifi.data

import kotlinx.serialization.Serializable

enum class NetworkMode(val code: Int, val labelFa: String) {
    ONLY_2G(0, "فقط 2G"),
    PREFER_3G(1, "3G / 2G"),
    AUTO_4G(2, "4G خودکار");

    companion object {
        fun fromCode(code: Int): NetworkMode =
            entries.firstOrNull { it.code == code } ?: AUTO_4G
    }
}

data class DashboardInfo(
    val batteryPercentText: String,
    val batteryLevel: Int,
    val uptime: String,
    val connectedClients: Int,
    val hwVersion: String,
    val swVersion: String,
    val imei: String,
    val iccid: String,
    val wanIp: String,
    val hasSim: Boolean,
    val macAddress: String,
    val networkType: String,
    val networkMask: String,
    val strengthDbm: String,
    val strengthLevel: Int,
    val sinr: String,
    val band: String,
    val wifiSsid: String,
    val wifiSecurity: String,
    val serialNumber: String
)

data class InternetConnectionInfo(
    val isDataOpen: Boolean,
    val isRoaming: Boolean,
    val hasSim: Boolean,
    val netMode: NetworkMode
)

data class TrafficStatsInfo(
    val hasSim: Boolean,
    val downloaded: String,
    val uploaded: String,
    val speed: String,
    val total: String
)

data class ConnectedDevice(
    val ip: String,
    val mac: String
)

data class WifiSettingsInfo(
    val ssid: String,
    val password: String,
    val maxClients: Int,
    val isBroadcast: String = "1",
    val bandType: Int = 0,
    val wifiType: Int = 1,
    val isHidden: Boolean = false
)

data class MacFilterInfo(
    val isDenyEnabled: Boolean,
    val blockedMacs: List<String>
)

@Serializable
data class SmsDto(
    val smsContent: String = "",
    val phoneNumber: String = "",
    val smsDate: String = "",
    val messageid: Int = 0,
    val classid: Int = 0,
    val singleCount: String = "1",
    val smstype: String = "1"
)

@Serializable
data class SmsPageResponse(
    val curPage: Int = 1,
    val totalRecords: Int = 0,
    val totalPage: Int = 1,
    val data: List<SmsDto> = emptyList()
)

@Serializable
data class StateIntResponse(
    val state: Int = 0
)

@Serializable
data class StateStringResponse(
    val state: String = ""
)

data class UssdHistoryItem(
    val code: String,
    val reply: String,
    val timestampLabel: String,
    val isSuccess: Boolean
)
