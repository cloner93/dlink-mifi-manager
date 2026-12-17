package ir.milad.dlinkmifi.viewmodel

import ir.milad.dlinkmifi.data.BatteryAlertEvaluator
import ir.milad.dlinkmifi.data.ConnectedDevice
import ir.milad.dlinkmifi.data.DLinkModemApi
import ir.milad.dlinkmifi.data.DashboardInfo
import ir.milad.dlinkmifi.data.InternetConnectionInfo
import ir.milad.dlinkmifi.data.MacFilterInfo
import ir.milad.dlinkmifi.data.ModemParser
import ir.milad.dlinkmifi.data.NetworkMode
import ir.milad.dlinkmifi.data.SmsPageResponse
import ir.milad.dlinkmifi.data.TrafficStatsInfo
import ir.milad.dlinkmifi.data.UssdHistoryItem
import ir.milad.dlinkmifi.data.WifiSettingsInfo
import ir.milad.dlinkmifi.network.createModemHttpClient
import ir.milad.dlinkmifi.storage.PlatformPreferences
import ir.milad.dlinkmifi.storage.currentClockLabel
import ir.milad.dlinkmifi.storage.notifyBatteryWidgetUpdated
import ir.milad.dlinkmifi.util.getLocalIpv4Addresses
import ir.milad.dlinkmifi.util.sendBatteryAlertNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppTab {
    data object Dashboard : AppTab
    data object Sms : AppTab
    data object Ussd : AppTab
    data object Devices : AppTab
}

data class ModemUiState(
    val activeTab: AppTab = AppTab.Dashboard,
    val isDarkTheme: Boolean = true,
    val gatewayIp: String = "192.168.0.1",
    val autoRefreshEnabled: Boolean = true,
    val isConnected: Boolean = false,
    val isRefreshingDashboard: Boolean = false,
    val isUpdatingNetwork: Boolean = false,
    val isPowerActionRunning: Boolean = false,
    val dashboard: DashboardInfo? = null,
    val internetConn: InternetConnectionInfo? = null,
    val trafficStats: TrafficStatsInfo? = null,
    val lastUpdatedLabel: String = "",
    val connectionError: String? = null,
    // SMS state
    val smsPage: SmsPageResponse? = null,
    val isLoadingSms: Boolean = false,
    val isSendingSms: Boolean = false,
    // USSD state
    val ussdInput: String = "",
    val isSendingUssd: Boolean = false,
    val latestUssdReply: String? = null,
    val ussdHistory: List<UssdHistoryItem> = emptyList(),
    // Devices & Wi-Fi state
    val connectedDevices: List<ConnectedDevice> = emptyList(),
    val isLoadingDevices: Boolean = false,
    val wifiSettings: WifiSettingsInfo? = null,
    val isLoadingWifi: Boolean = false,
    val isSavingWifi: Boolean = false,
    val wifiValidationError: String? = null,
    val macFilter: MacFilterInfo? = null,
    val isUpdatingMacFilter: Boolean = false,
    val localIps: Set<String> = emptySet(),
    val trustedMacs: Set<String> = emptySet(),
    // Battery protection alert state
    val batteryLowAlertEnabled: Boolean = true,
    val batteryLowThreshold: Int = 20,
    val batteryFullProtectionEnabled: Boolean = true,
    val batteryFullThreshold: Int = 95
)

class ModemController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val prefs = PlatformPreferences()
    private val client = createModemHttpClient()
    private val api = DLinkModemApi(client) { prefs.gatewayIp }

    private val _state = MutableStateFlow(
        ModemUiState(
            isDarkTheme = prefs.isDarkTheme,
            gatewayIp = prefs.gatewayIp,
            autoRefreshEnabled = prefs.autoRefreshEnabled,
            localIps = getLocalIpv4Addresses(),
            trustedMacs = parseTrustedMacs(prefs.trustedMacsCsv),
            batteryLowAlertEnabled = prefs.batteryLowAlertEnabled,
            batteryLowThreshold = prefs.batteryLowThreshold,
            batteryFullProtectionEnabled = prefs.batteryFullProtectionEnabled,
            batteryFullThreshold = prefs.batteryFullThreshold
        )
    )
    val state: StateFlow<ModemUiState> = _state.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private var autoRefreshJob: Job? = null

    init {
        refreshDashboard(silent = false)
        startAutoRefreshLoop()
    }

    fun selectTab(tab: AppTab) {
        _state.update { it.copy(activeTab = tab) }
        when (tab) {
            AppTab.Dashboard -> refreshDashboard(silent = true)
            AppTab.Sms -> if (_state.value.smsPage == null) loadSmsPage(1)
            AppTab.Ussd -> Unit
            AppTab.Devices -> {
                loadDevices()
                loadWifiSettings()
                loadMacFilter()
            }
        }
    }

    fun toggleTheme() {
        val next = !_state.value.isDarkTheme
        prefs.isDarkTheme = next
        _state.update { it.copy(isDarkTheme = next) }
    }

    fun updateGatewayIp(newIp: String) {
        val cleaned = newIp.trim().ifBlank { "192.168.0.1" }
        prefs.gatewayIp = cleaned
        _state.update { it.copy(gatewayIp = cleaned) }
        emitMessage("آدرس مودم به $cleaned تغییر یافت")
        refreshDashboard(silent = false)
    }

    fun toggleAutoRefresh() {
        val next = !_state.value.autoRefreshEnabled
        prefs.autoRefreshEnabled = next
        _state.update { it.copy(autoRefreshEnabled = next) }
        if (next) startAutoRefreshLoop() else autoRefreshJob?.cancel()
    }

    private fun startAutoRefreshLoop() {
        autoRefreshJob?.cancel()
        if (!_state.value.autoRefreshEnabled) return
        autoRefreshJob = scope.launch {
            while (true) {
                delay(6000)
                if (_state.value.activeTab == AppTab.Dashboard && !_state.value.isRefreshingDashboard) {
                    refreshDashboard(silent = true)
                }
            }
        }
    }

    fun refreshDashboard(silent: Boolean = false) {
        scope.launch {
            if (!silent) {
                _state.update { it.copy(isRefreshingDashboard = true, connectionError = null) }
            }
            try {
                val dashDeferred = async { api.fetchDashboard() }
                val connDeferred = async { api.fetchInternetConnection() }
                val statsDeferred = async { api.fetchTrafficStats() }

                val dash = dashDeferred.await()
                val conn = connDeferred.await()
                val stats = statsDeferred.await()
                val now = currentClockLabel()

                prefs.cachedBatteryPercent = dash.batteryLevel
                prefs.cachedNetworkType = dash.networkType
                prefs.cachedConnectedClients = dash.connectedClients
                prefs.cachedSignalDbm = dash.strengthDbm
                prefs.cachedDataOpen = conn.isDataOpen
                prefs.cachedTotalTraffic = stats.total
                prefs.cachedIsOnline = true
                prefs.cachedLastUpdated = now
                notifyBatteryWidgetUpdated()
                BatteryAlertEvaluator.evaluateAndNotify(dash.batteryLevel, prefs)

                _state.update {
                    it.copy(
                        isConnected = true,
                        isRefreshingDashboard = false,
                        dashboard = dash,
                        internetConn = conn,
                        trafficStats = stats,
                        lastUpdatedLabel = now,
                        connectionError = null
                    )
                }
            } catch (e: Exception) {
                prefs.cachedIsOnline = false
                notifyBatteryWidgetUpdated()
                _state.update {
                    it.copy(
                        isConnected = false,
                        isRefreshingDashboard = false,
                        connectionError = "اتصال به مودم (${_state.value.gatewayIp}) برقرار نشد. از اتصال به وای‌فای مودم مطمئن شوید."
                    )
                }
            }
        }
    }

    fun updateNetworkSettings(
        mode: NetworkMode? = null,
        roaming: Boolean? = null,
        dataOpen: Boolean? = null
    ) {
        val current = _state.value.internetConn ?: return
        if (_state.value.isUpdatingNetwork) return
        val nextMode = mode ?: current.netMode
        val nextRoaming = roaming ?: current.isRoaming
        val nextDataOpen = dataOpen ?: current.isDataOpen

        scope.launch {
            _state.update { it.copy(isUpdatingNetwork = true) }
            try {
                api.setInternetConnection(nextMode, nextRoaming, nextDataOpen)
                delay(450)
                val updated = api.fetchInternetConnection()
                _state.update { it.copy(internetConn = updated, isUpdatingNetwork = false) }
                emitMessage("تنظیمات شبکه با موفقیت اعمال شد")
            } catch (e: Exception) {
                _state.update { it.copy(isUpdatingNetwork = false) }
                emitMessage("خطا در اعمال تنظیمات شبکه")
            }
        }
    }

    fun clearTrafficStats() {
        scope.launch {
            try {
                api.clearTrafficStats()
                val stats = api.fetchTrafficStats()
                _state.update { it.copy(trafficStats = stats) }
                emitMessage("آمار مصرف اینترنت صفر شد")
            } catch (e: Exception) {
                emitMessage("خطا در صفر کردن آمار مصرف")
            }
        }
    }

    fun rebootModem() {
        scope.launch {
            _state.update { it.copy(isPowerActionRunning = true) }
            try {
                api.rebootModem()
                _state.update { it.copy(isPowerActionRunning = false, isConnected = false) }
                emitMessage("دستور راه‌اندازی مجدد به مودم ارسال شد")
            } catch (e: Exception) {
                _state.update { it.copy(isPowerActionRunning = false) }
                emitMessage("خطا در ارسال دستور راه‌اندازی مجدد")
            }
        }
    }

    fun powerOffModem() {
        scope.launch {
            _state.update { it.copy(isPowerActionRunning = true) }
            try {
                api.powerOffModem()
                _state.update { it.copy(isPowerActionRunning = false, isConnected = false) }
                emitMessage("دستور خاموش شدن مودم ارسال شد")
            } catch (e: Exception) {
                _state.update { it.copy(isPowerActionRunning = false) }
                emitMessage("خطا در ارسال دستور خاموش کردن")
            }
        }
    }

    fun loadSmsPage(page: Int) {
        scope.launch {
            _state.update { it.copy(isLoadingSms = true) }
            try {
                val res = api.fetchSmsPage(page)
                _state.update { it.copy(smsPage = res, isLoadingSms = false, isConnected = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoadingSms = false) }
                emitMessage("دریافت پیامک‌ها ناموفق بود")
            }
        }
    }

    fun sendSms(phoneNumber: String, content: String, onDone: (Boolean) -> Unit) {
        if (phoneNumber.isBlank() || content.isBlank()) {
            emitMessage("شماره گیرنده و متن پیامک را وارد کنید")
            onDone(false)
            return
        }
        scope.launch {
            _state.update { it.copy(isSendingSms = true) }
            try {
                val ok = api.sendSms(phoneNumber, content)
                _state.update { it.copy(isSendingSms = false) }
                emitMessage(if (ok) "پیامک با موفقیت ارسال شد" else "ارسال پیامک ناموفق بود")
                onDone(ok)
            } catch (e: Exception) {
                _state.update { it.copy(isSendingSms = false) }
                emitMessage("خطا در ارسال پیامک")
                onDone(false)
            }
        }
    }

    fun deleteSms(messageId: Int) {
        val currentPage = _state.value.smsPage?.curPage ?: 1
        scope.launch {
            try {
                api.deleteSms(messageId, currentPage)
                emitMessage("پیامک حذف شد")
                loadSmsPage(currentPage)
            } catch (e: Exception) {
                emitMessage("حذف پیامک ناموفق بود")
            }
        }
    }

    fun updateUssdInput(value: String) {
        _state.update { it.copy(ussdInput = value) }
    }

    fun openUssdWithCode(code: String, sendImmediately: Boolean = false) {
        _state.update { it.copy(activeTab = AppTab.Ussd, ussdInput = code) }
        if (sendImmediately) {
            sendUssd(code)
        }
    }

    fun sendUssd(codeOverride: String? = null) {
        val code = (codeOverride ?: _state.value.ussdInput).trim()
        if (code.isBlank()) {
            emitMessage("کد دستوری را وارد کنید")
            return
        }
        if (_state.value.isSendingUssd) return

        scope.launch {
            _state.update { it.copy(isSendingUssd = true, ussdInput = code) }
            try {
                val reply = api.sendUssd(code)
                val entry = UssdHistoryItem(
                    code = code,
                    reply = reply,
                    timestampLabel = currentClockLabel(),
                    isSuccess = true
                )
                _state.update {
                    it.copy(
                        isSendingUssd = false,
                        latestUssdReply = reply,
                        ussdHistory = listOf(entry) + it.ussdHistory
                    )
                }
            } catch (e: Exception) {
                val errText = e.message ?: "خطا در اجرای کد دستوری"
                val entry = UssdHistoryItem(
                    code = code,
                    reply = errText,
                    timestampLabel = currentClockLabel(),
                    isSuccess = false
                )
                _state.update {
                    it.copy(
                        isSendingUssd = false,
                        latestUssdReply = errText,
                        ussdHistory = listOf(entry) + it.ussdHistory
                    )
                }
                emitMessage(errText)
            }
        }
    }

    fun loadDevices() {
        scope.launch {
            _state.update { it.copy(isLoadingDevices = true, localIps = getLocalIpv4Addresses()) }
            try {
                val devices = api.fetchConnectedDevices()
                _state.update { it.copy(connectedDevices = devices, isLoadingDevices = false, isConnected = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoadingDevices = false) }
                emitMessage("دریافت لیست دستگاه‌ها ناموفق بود")
            }
        }
    }

    fun loadWifiSettings() {
        scope.launch {
            _state.update { it.copy(isLoadingWifi = true, wifiValidationError = null) }
            try {
                val wifi = api.fetchWifiSettings()
                _state.update { it.copy(wifiSettings = wifi, isLoadingWifi = false, isConnected = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoadingWifi = false) }
                emitMessage("دریافت تنظیمات وای‌فای ناموفق بود")
            }
        }
    }

    fun loadMacFilter() {
        scope.launch {
            try {
                val filter = api.fetchMacFilter()
                _state.update { it.copy(macFilter = filter) }
            } catch (_: Exception) {
            }
        }
    }

    fun clearWifiValidationError() {
        _state.update { it.copy(wifiValidationError = null) }
    }

    fun saveWifiSettings(ssid: String, password: String, maxClients: Int, isHidden: Boolean) {
        val validationError = ModemParser.validateWifiCredentials(ssid, password)
        if (validationError != null) {
            _state.update { it.copy(wifiValidationError = validationError) }
            return
        }
        if (_state.value.isSavingWifi) return

        val currentWifi = _state.value.wifiSettings
        scope.launch {
            _state.update { it.copy(isSavingWifi = true, wifiValidationError = null) }
            try {
                val ok = api.updateWifiSettings(ssid, password, maxClients, isHidden, currentWifi)
                if (ok) {
                    val updated = WifiSettingsInfo(
                        ssid = ssid.trim(),
                        password = password.trim(),
                        maxClients = maxClients.coerceIn(1, 10),
                        isBroadcast = currentWifi?.isBroadcast ?: "1",
                        bandType = currentWifi?.bandType ?: 0,
                        wifiType = 4,
                        isHidden = isHidden
                    )
                    _state.update { it.copy(wifiSettings = updated, isSavingWifi = false) }
                    emitMessage("تنظیمات وای‌فای ذخیره شد؛ در صورت قطع اتصال، با نام و رمز جدید به مودم وصل شوید.")
                    delay(1200)
                    refreshDashboard(silent = true)
                } else {
                    _state.update { it.copy(isSavingWifi = false) }
                    emitMessage("مودم تغییرات وای‌فای را ثبت نکرد.")
                }
            } catch (e: Exception) {
                _state.update { it.copy(isSavingWifi = false) }
                emitMessage("تنظیمات وای‌فای ارسال شد؛ در صورت تغییر نام یا رمز، با اطلاعات جدید به وای‌فای وصل شوید.")
            }
        }
    }

    fun toggleTrustedDevice(mac: String) {
        val clean = mac.trim().lowercase()
        if (clean.isBlank()) return
        val current = _state.value.trustedMacs
        val updated = if (clean in current) current - clean else current + clean
        prefs.trustedMacsCsv = updated.joinToString(",")
        _state.update { it.copy(trustedMacs = updated) }
        emitMessage(
            if (clean in updated) "دستگاه به فهرست دستگاه‌های خودی اضافه شد"
            else "دستگاه از فهرست دستگاه‌های خودی حذف شد"
        )
    }

    fun blockAllUntrustedGuests() {
        val existing = _state.value.macFilter?.blockedMacs.orEmpty()
        val guestMacs = _state.value.connectedDevices
            .filter { dev ->
                dev.ip !in _state.value.localIps &&
                    dev.mac.isNotBlank() &&
                    dev.mac.lowercase() !in _state.value.trustedMacs &&
                    existing.none { it.equals(dev.mac, ignoreCase = true) }
            }
            .map { it.mac.trim().lowercase() }
            .filter { ModemParser.validateMacAddress(it) == null }
            .distinct()

        if (guestMacs.isEmpty()) {
            emitMessage("دستگاه مهمانِ مسدودنشده‌ای متصل نیست.")
            return
        }
        val merged = (existing + guestMacs).distinct().take(10)
        applyMacFilterList(merged, "دسترسی دستگاه‌های مهمان قطع و مسدود شد")
    }

    fun blockDeviceMac(rawMac: String) {
        val cleanMac = rawMac.trim().lowercase()
        val macErr = ModemParser.validateMacAddress(cleanMac)
        if (macErr != null) {
            emitMessage(macErr)
            return
        }
        val isSelf = _state.value.connectedDevices.any {
            it.mac.equals(cleanMac, ignoreCase = true) && it.ip in _state.value.localIps
        }
        if (isSelf) {
            emitMessage("برای جلوگیری از قطع دسترسی، امکان مسدود کردن دستگاه خودتان وجود ندارد.")
            return
        }
        val existing = _state.value.macFilter?.blockedMacs.orEmpty()
        if (existing.any { it.equals(cleanMac, ignoreCase = true) }) {
            emitMessage("این دستگاه از قبل در لیست مسدودشده‌ها قرار دارد.")
            return
        }
        if (existing.size >= 10) {
            emitMessage("ظرفیت لیست سیاه مودم (حداکثر ۱۰ دستگاه) پر شده است.")
            return
        }
        applyMacFilterList(existing + cleanMac, "دستگاه در لیست سیاه مودم مسدود شد")
    }

    fun unblockDeviceMac(mac: String) {
        val existing = _state.value.macFilter?.blockedMacs.orEmpty()
        val updated = existing.filterNot { it.equals(mac, ignoreCase = true) }
        applyMacFilterList(updated, "مسدودیت دستگاه برداشته شد")
    }

    private fun applyMacFilterList(macs: List<String>, successMsg: String) {
        if (_state.value.isUpdatingMacFilter) return
        scope.launch {
            _state.update { it.copy(isUpdatingMacFilter = true) }
            try {
                val updated = api.updateMacFilter(macs)
                _state.update { it.copy(macFilter = updated, isUpdatingMacFilter = false) }
                emitMessage(successMsg)
                delay(700)
                loadDevices()
            } catch (e: Exception) {
                _state.update { it.copy(isUpdatingMacFilter = false) }
                emitMessage("خطا در به‌روزرسانی لیست مسدودیت مودم")
            }
        }
    }

    fun updateBatteryProtectionSettings(
        lowEnabled: Boolean? = null,
        lowThreshold: Int? = null,
        fullEnabled: Boolean? = null,
        fullThreshold: Int? = null
    ) {
        lowEnabled?.let { prefs.batteryLowAlertEnabled = it }
        lowThreshold?.let { prefs.batteryLowThreshold = it }
        fullEnabled?.let { prefs.batteryFullProtectionEnabled = it }
        fullThreshold?.let { prefs.batteryFullThreshold = it }
        prefs.lastBatteryAlertZone = "NORMAL"

        _state.update {
            it.copy(
                batteryLowAlertEnabled = prefs.batteryLowAlertEnabled,
                batteryLowThreshold = prefs.batteryLowThreshold,
                batteryFullProtectionEnabled = prefs.batteryFullProtectionEnabled,
                batteryFullThreshold = prefs.batteryFullThreshold
            )
        }
        _state.value.dashboard?.let { dash ->
            BatteryAlertEvaluator.evaluateAndNotify(dash.batteryLevel, prefs)
        }
    }

    fun sendTestBatteryNotification() {
        val levelText = _state.value.dashboard?.batteryPercentText ?: "--%"
        sendBatteryAlertNotification(
            title = "اعلان آزمایشی سلامت باتری مودم",
            message = "سیستم هشدار شارژ مودم فعال است. شارژ فعلی مودم: $levelText"
        )
        emitMessage("اعلان آزمایشی ارسال شد")
    }

    private fun emitMessage(msg: String) {
        _messages.trySend(msg)
    }

    fun dispose() {
        autoRefreshJob?.cancel()
        client.close()
    }

    private fun parseTrustedMacs(csv: String): Set<String> =
        csv.split(",")
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toSet()
}
