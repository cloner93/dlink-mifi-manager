package ir.milad.dlinkmifi.storage

expect class PlatformPreferences() {
    var gatewayIp: String
    var isDarkTheme: Boolean
    var autoRefreshEnabled: Boolean
    var cachedBatteryPercent: Int
    var cachedNetworkType: String
    var cachedLastUpdated: String
    var cachedConnectedClients: Int
    var cachedSignalDbm: String
    var cachedDataOpen: Boolean
    var cachedTotalTraffic: String
    var cachedIsOnline: Boolean

    var batteryLowAlertEnabled: Boolean
    var batteryLowThreshold: Int
    var batteryFullProtectionEnabled: Boolean
    var batteryFullThreshold: Int
    var lastBatteryAlertZone: String

    var isGuestWifiActive: Boolean
    var savedPrimarySsid: String
    var savedPrimaryPassword: String
    var savedPrimaryMaxClients: Int
    var savedPrimaryHidden: Boolean
    var trustedMacsCsv: String
}

expect fun notifyBatteryWidgetUpdated()

expect fun currentClockLabel(): String
