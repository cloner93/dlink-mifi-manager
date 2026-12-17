package ir.milad.dlinkmifi.storage

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.prefs.Preferences

actual class PlatformPreferences actual constructor() {
    private val prefs: Preferences = Preferences.userRoot().node("ir/milad/dlinkmifi")

    actual var gatewayIp: String
        get() = prefs.get("gateway_ip", "192.168.0.1")
        set(value) { prefs.put("gateway_ip", value) }

    actual var isDarkTheme: Boolean
        get() = prefs.getBoolean("is_dark_theme", true)
        set(value) { prefs.putBoolean("is_dark_theme", value) }

    actual var autoRefreshEnabled: Boolean
        get() = prefs.getBoolean("auto_refresh", true)
        set(value) { prefs.putBoolean("auto_refresh", value) }

    actual var cachedBatteryPercent: Int
        get() = prefs.getInt("cached_battery", -1)
        set(value) { prefs.putInt("cached_battery", value) }

    actual var cachedNetworkType: String
        get() = prefs.get("cached_network", "")
        set(value) { prefs.put("cached_network", value) }

    actual var cachedLastUpdated: String
        get() = prefs.get("cached_updated", "")
        set(value) { prefs.put("cached_updated", value) }

    actual var cachedConnectedClients: Int
        get() = prefs.getInt("cached_clients", -1)
        set(value) { prefs.putInt("cached_clients", value) }

    actual var cachedSignalDbm: String
        get() = prefs.get("cached_signal_dbm", "")
        set(value) { prefs.put("cached_signal_dbm", value) }

    actual var cachedDataOpen: Boolean
        get() = prefs.getBoolean("cached_data_open", false)
        set(value) { prefs.putBoolean("cached_data_open", value) }

    actual var cachedTotalTraffic: String
        get() = prefs.get("cached_total_traffic", "")
        set(value) { prefs.put("cached_total_traffic", value) }

    actual var cachedIsOnline: Boolean
        get() = prefs.getBoolean("cached_is_online", false)
        set(value) { prefs.putBoolean("cached_is_online", value) }

    actual var batteryLowAlertEnabled: Boolean
        get() = prefs.getBoolean("bat_low_enabled", true)
        set(value) { prefs.putBoolean("bat_low_enabled", value) }

    actual var batteryLowThreshold: Int
        get() = prefs.getInt("bat_low_threshold", 20)
        set(value) { prefs.putInt("bat_low_threshold", value) }

    actual var batteryFullProtectionEnabled: Boolean
        get() = prefs.getBoolean("bat_full_enabled", true)
        set(value) { prefs.putBoolean("bat_full_enabled", value) }

    actual var batteryFullThreshold: Int
        get() = prefs.getInt("bat_full_threshold", 95)
        set(value) { prefs.putInt("bat_full_threshold", value) }

    actual var lastBatteryAlertZone: String
        get() = prefs.get("bat_alert_zone", "NORMAL")
        set(value) { prefs.put("bat_alert_zone", value) }

    actual var isGuestWifiActive: Boolean
        get() = prefs.getBoolean("guest_wifi_active", false)
        set(value) { prefs.putBoolean("guest_wifi_active", value) }

    actual var savedPrimarySsid: String
        get() = prefs.get("saved_primary_ssid", "")
        set(value) { prefs.put("saved_primary_ssid", value) }

    actual var savedPrimaryPassword: String
        get() = prefs.get("saved_primary_pass", "")
        set(value) { prefs.put("saved_primary_pass", value) }

    actual var savedPrimaryMaxClients: Int
        get() = prefs.getInt("saved_primary_max", 10)
        set(value) { prefs.putInt("saved_primary_max", value) }

    actual var savedPrimaryHidden: Boolean
        get() = prefs.getBoolean("saved_primary_hidden", false)
        set(value) { prefs.putBoolean("saved_primary_hidden", value) }

    actual var trustedMacsCsv: String
        get() = prefs.get("trusted_macs_csv", "")
        set(value) { prefs.put("trusted_macs_csv", value) }
}

actual fun notifyBatteryWidgetUpdated() = Unit

actual fun currentClockLabel(): String =
    SimpleDateFormat("HH:mm", Locale.US).format(Date())
