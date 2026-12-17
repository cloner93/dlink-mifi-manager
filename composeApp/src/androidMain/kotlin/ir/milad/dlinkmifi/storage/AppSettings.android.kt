package ir.milad.dlinkmifi.storage

import android.content.Context
import android.content.SharedPreferences
import ir.milad.dlinkmifi.network.AndroidContextHolder
import ir.milad.dlinkmifi.widget.ModemBatteryWidgetProvider
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

actual class PlatformPreferences actual constructor() {
    private val prefs: SharedPreferences? =
        AndroidContextHolder.appContext?.getSharedPreferences("dlink_mifi_prefs", Context.MODE_PRIVATE)

    actual var gatewayIp: String
        get() = prefs?.getString("gateway_ip", "192.168.0.1") ?: "192.168.0.1"
        set(value) { prefs?.edit()?.putString("gateway_ip", value)?.apply() }

    actual var isDarkTheme: Boolean
        get() = prefs?.getBoolean("is_dark_theme", true) ?: true
        set(value) { prefs?.edit()?.putBoolean("is_dark_theme", value)?.apply() }

    actual var autoRefreshEnabled: Boolean
        get() = prefs?.getBoolean("auto_refresh", true) ?: true
        set(value) { prefs?.edit()?.putBoolean("auto_refresh", value)?.apply() }

    actual var cachedBatteryPercent: Int
        get() = prefs?.getInt("cached_battery", -1) ?: -1
        set(value) { prefs?.edit()?.putInt("cached_battery", value)?.apply() }

    actual var cachedNetworkType: String
        get() = prefs?.getString("cached_network", "") ?: ""
        set(value) { prefs?.edit()?.putString("cached_network", value)?.apply() }

    actual var cachedLastUpdated: String
        get() = prefs?.getString("cached_updated", "") ?: ""
        set(value) { prefs?.edit()?.putString("cached_updated", value)?.apply() }

    actual var cachedConnectedClients: Int
        get() = prefs?.getInt("cached_clients", -1) ?: -1
        set(value) { prefs?.edit()?.putInt("cached_clients", value)?.apply() }

    actual var cachedSignalDbm: String
        get() = prefs?.getString("cached_signal_dbm", "") ?: ""
        set(value) { prefs?.edit()?.putString("cached_signal_dbm", value)?.apply() }

    actual var cachedDataOpen: Boolean
        get() = prefs?.getBoolean("cached_data_open", false) ?: false
        set(value) { prefs?.edit()?.putBoolean("cached_data_open", value)?.apply() }

    actual var cachedTotalTraffic: String
        get() = prefs?.getString("cached_total_traffic", "") ?: ""
        set(value) { prefs?.edit()?.putString("cached_total_traffic", value)?.apply() }

    actual var cachedIsOnline: Boolean
        get() = prefs?.getBoolean("cached_is_online", false) ?: false
        set(value) { prefs?.edit()?.putBoolean("cached_is_online", value)?.apply() }

    actual var batteryLowAlertEnabled: Boolean
        get() = prefs?.getBoolean("bat_low_enabled", true) ?: true
        set(value) { prefs?.edit()?.putBoolean("bat_low_enabled", value)?.apply() }

    actual var batteryLowThreshold: Int
        get() = prefs?.getInt("bat_low_threshold", 20) ?: 20
        set(value) { prefs?.edit()?.putInt("bat_low_threshold", value)?.apply() }

    actual var batteryFullProtectionEnabled: Boolean
        get() = prefs?.getBoolean("bat_full_enabled", true) ?: true
        set(value) { prefs?.edit()?.putBoolean("bat_full_enabled", value)?.apply() }

    actual var batteryFullThreshold: Int
        get() = prefs?.getInt("bat_full_threshold", 95) ?: 95
        set(value) { prefs?.edit()?.putInt("bat_full_threshold", value)?.apply() }

    actual var lastBatteryAlertZone: String
        get() = prefs?.getString("bat_alert_zone", "NORMAL") ?: "NORMAL"
        set(value) { prefs?.edit()?.putString("bat_alert_zone", value)?.apply() }

    actual var isGuestWifiActive: Boolean
        get() = prefs?.getBoolean("guest_wifi_active", false) ?: false
        set(value) { prefs?.edit()?.putBoolean("guest_wifi_active", value)?.apply() }

    actual var savedPrimarySsid: String
        get() = prefs?.getString("saved_primary_ssid", "") ?: ""
        set(value) { prefs?.edit()?.putString("saved_primary_ssid", value)?.apply() }

    actual var savedPrimaryPassword: String
        get() = prefs?.getString("saved_primary_pass", "") ?: ""
        set(value) { prefs?.edit()?.putString("saved_primary_pass", value)?.apply() }

    actual var savedPrimaryMaxClients: Int
        get() = prefs?.getInt("saved_primary_max", 10) ?: 10
        set(value) { prefs?.edit()?.putInt("saved_primary_max", value)?.apply() }

    actual var savedPrimaryHidden: Boolean
        get() = prefs?.getBoolean("saved_primary_hidden", false) ?: false
        set(value) { prefs?.edit()?.putBoolean("saved_primary_hidden", value)?.apply() }

    actual var trustedMacsCsv: String
        get() = prefs?.getString("trusted_macs_csv", "") ?: ""
        set(value) { prefs?.edit()?.putString("trusted_macs_csv", value)?.apply() }
}

actual fun notifyBatteryWidgetUpdated() {
    AndroidContextHolder.appContext?.let { ctx ->
        ModemBatteryWidgetProvider.updateAllWidgets(ctx)
    }
}

actual fun currentClockLabel(): String =
    SimpleDateFormat("HH:mm", Locale.US).format(Date())
