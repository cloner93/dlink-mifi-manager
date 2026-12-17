package ir.milad.dlinkmifi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import ir.milad.dlinkmifi.MainActivity
import ir.milad.dlinkmifi.R
import ir.milad.dlinkmifi.data.BatteryAlertEvaluator
import ir.milad.dlinkmifi.data.DLinkModemApi
import ir.milad.dlinkmifi.network.AndroidContextHolder
import ir.milad.dlinkmifi.network.createModemHttpClient
import ir.milad.dlinkmifi.storage.PlatformPreferences
import ir.milad.dlinkmifi.storage.currentClockLabel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

class ModemBatteryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        AndroidContextHolder.appContext = context.applicationContext
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                fetchAndStoreWidgetState(context)
            } finally {
                updateWidgetViews(context, appWidgetManager, appWidgetIds)
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        AndroidContextHolder.appContext = context.applicationContext
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val pendingResult = goAsync()
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ModemBatteryWidgetProvider::class.java))
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fetchAndStoreWidgetState(context)
                } finally {
                    updateWidgetViews(context, manager, ids)
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "ir.milad.dlinkmifi.ACTION_REFRESH_WIDGET"

        private const val COLOR_GREEN = 0xFF22C55E.toInt()
        private const val COLOR_RED = 0xFFEF4444.toInt()
        private const val COLOR_SKY = 0xFF38BDF8.toInt()
        private const val COLOR_AMBER = 0xFFF59E0B.toInt()
        private const val COLOR_MUTED = 0xFF94A3B8.toInt()

        suspend fun fetchAndStoreWidgetState(context: Context) {
            AndroidContextHolder.appContext = context.applicationContext
            val prefs = PlatformPreferences()
            val client = createModemHttpClient()
            try {
                val api = DLinkModemApi(client) { prefs.gatewayIp }
                coroutineScope {
                    val dashDef = async { api.fetchDashboard() }
                    val connDef = async { api.fetchInternetConnection() }
                    val statsDef = async { api.fetchTrafficStats() }

                    val dash = dashDef.await()
                    val conn = connDef.await()
                    val stats = statsDef.await()

                    prefs.cachedBatteryPercent = dash.batteryLevel
                    prefs.cachedNetworkType = dash.networkType
                    prefs.cachedConnectedClients = dash.connectedClients
                    prefs.cachedSignalDbm = dash.strengthDbm
                    prefs.cachedDataOpen = conn.isDataOpen
                    prefs.cachedTotalTraffic = stats.total
                    prefs.cachedIsOnline = true
                    prefs.cachedLastUpdated = currentClockLabel()
                    BatteryAlertEvaluator.evaluateAndNotify(dash.batteryLevel, prefs)
                }
            } catch (_: Exception) {
                prefs.cachedIsOnline = false
            } finally {
                client.close()
            }
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ModemBatteryWidgetProvider::class.java))
            if (ids.isNotEmpty()) {
                updateWidgetViews(context, manager, ids)
            }
        }

        fun updateWidgetViews(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val prefs = PlatformPreferences()
            val battery = prefs.cachedBatteryPercent
            val network = prefs.cachedNetworkType
            val signal = prefs.cachedSignalDbm
            val clients = prefs.cachedConnectedClients
            val dataOpen = prefs.cachedDataOpen
            val totalTraffic = prefs.cachedTotalTraffic
            val isOnline = prefs.cachedIsOnline
            val updated = prefs.cachedLastUpdated

            val openAppIntent = Intent(context, MainActivity::class.java)
            val openAppPending = PendingIntent.getActivity(
                context,
                1001,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val refreshIntent = Intent(context, ModemBatteryWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                1002,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_modem_battery)
                views.setOnClickPendingIntent(R.id.widget_root, openAppPending)
                views.setOnClickPendingIntent(R.id.btn_widget_refresh, refreshPending)

                if (battery in 0..100) {
                    views.setTextViewText(R.id.tv_widget_percent, "$battery%")
                    views.setProgressBar(R.id.pb_widget_battery, 100, battery, false)

                    val showGreen = battery >= 35
                    val showAmber = battery in 16..34
                    val showRed = battery <= 15

                    views.setViewVisibility(R.id.pb_widget_battery, if (showGreen) View.VISIBLE else View.GONE)
                    views.setViewVisibility(R.id.pb_widget_battery_amber, if (showAmber) View.VISIBLE else View.GONE)
                    views.setViewVisibility(R.id.pb_widget_battery_red, if (showRed) View.VISIBLE else View.GONE)

                    views.setProgressBar(R.id.pb_widget_battery_amber, 100, battery, false)
                    views.setProgressBar(R.id.pb_widget_battery_red, 100, battery, false)
                } else {
                    views.setTextViewText(R.id.tv_widget_percent, "--%")
                    views.setProgressBar(R.id.pb_widget_battery, 100, 0, false)
                    views.setViewVisibility(R.id.pb_widget_battery, View.VISIBLE)
                    views.setViewVisibility(R.id.pb_widget_battery_amber, View.GONE)
                    views.setViewVisibility(R.id.pb_widget_battery_red, View.GONE)
                }

                if (isOnline) {
                    val netLabel = buildString {
                        append(network.ifBlank { "متصل به مودم" })
                        if (signal.isNotBlank()) {
                            append("  •  ")
                            append(signal)
                        }
                    }
                    views.setTextViewText(R.id.tv_widget_network, netLabel)
                    views.setTextColor(R.id.tv_widget_network, COLOR_SKY)
                } else if (updated.isNotBlank()) {
                    views.setTextViewText(R.id.tv_widget_network, "عدم اتصال به مودم (آخرین وضعیت)")
                    views.setTextColor(R.id.tv_widget_network, COLOR_AMBER)
                } else {
                    views.setTextViewText(R.id.tv_widget_network, "در انتظار اتصال به وای‌فای مودم")
                    views.setTextColor(R.id.tv_widget_network, COLOR_MUTED)
                }

                views.setTextViewText(
                    R.id.tv_widget_clients,
                    if (clients >= 0) "$clients دستگاه" else "--"
                )

                if (updated.isNotBlank() || isOnline) {
                    views.setTextViewText(R.id.tv_widget_data_state, if (dataOpen) "روشن" else "خاموش")
                    views.setTextColor(R.id.tv_widget_data_state, if (dataOpen) COLOR_GREEN else COLOR_RED)
                } else {
                    views.setTextViewText(R.id.tv_widget_data_state, "--")
                    views.setTextColor(R.id.tv_widget_data_state, COLOR_MUTED)
                }

                views.setTextViewText(
                    R.id.tv_widget_traffic,
                    totalTraffic.ifBlank { "--" }
                )

                val footerText = if (updated.isNotBlank()) "به‌روزرسانی $updated" else "برای دریافت وضعیت لمس کنید"
                views.setTextViewText(R.id.tv_widget_updated, footerText)

                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
