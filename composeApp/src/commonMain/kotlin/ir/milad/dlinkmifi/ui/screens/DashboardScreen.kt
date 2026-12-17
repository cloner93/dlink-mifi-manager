package ir.milad.dlinkmifi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.milad.dlinkmifi.data.DashboardInfo
import ir.milad.dlinkmifi.data.InternetConnectionInfo
import ir.milad.dlinkmifi.data.NetworkMode
import ir.milad.dlinkmifi.data.TrafficStatsInfo
import ir.milad.dlinkmifi.ui.components.BentoCard
import ir.milad.dlinkmifi.ui.components.ConfirmActionDialog
import ir.milad.dlinkmifi.ui.components.MetricChip
import ir.milad.dlinkmifi.ui.components.SignalBarsIndicator
import ir.milad.dlinkmifi.ui.icons.ModemIcons
import ir.milad.dlinkmifi.ui.theme.LocalModemColors
import ir.milad.dlinkmifi.ui.theme.LtrText
import ir.milad.dlinkmifi.viewmodel.ModemUiState

private enum class PendingPowerAction {
    CLEAR_TRAFFIC, REBOOT, POWER_OFF
}

@Composable
fun DashboardScreen(
    state: ModemUiState,
    onRetryConnect: () -> Unit,
    onToggleMobileData: (Boolean) -> Unit,
    onToggleRoaming: (Boolean) -> Unit,
    onSelectNetworkMode: (NetworkMode) -> Unit,
    onClearTraffic: () -> Unit,
    onRebootModem: () -> Unit,
    onPowerOffModem: () -> Unit,
    onUpdateBatteryAlerts: (lowEnabled: Boolean?, lowThreshold: Int?, fullEnabled: Boolean?, fullThreshold: Int?) -> Unit,
    onSendTestBatteryAlert: () -> Unit
) {
    val colors = LocalModemColors.current
    var pendingAction by remember { mutableStateOf<PendingPowerAction?>(null) }

    when (pendingAction) {
        PendingPowerAction.CLEAR_TRAFFIC -> ConfirmActionDialog(
            title = "صفر کردن آمار مصرف",
            message = "آیا مطمئن هستید که می‌خواهید شمارنده ترافیک دانلود و آپلود مودم را صفر کنید؟",
            confirmLabel = "بله، صفر شود",
            onConfirm = {
                pendingAction = null
                onClearTraffic()
            },
            onDismiss = { pendingAction = null }
        )

        PendingPowerAction.REBOOT -> ConfirmActionDialog(
            title = "راه‌اندازی مجدد مودم",
            message = "اتصال اینترنت و وای‌فای مودم برای حدود یک دقیقه قطع خواهد شد. ادامه می‌دهید؟",
            confirmLabel = "ری‌استارت شود",
            onConfirm = {
                pendingAction = null
                onRebootModem()
            },
            onDismiss = { pendingAction = null }
        )

        PendingPowerAction.POWER_OFF -> ConfirmActionDialog(
            title = "خاموش کردن کامل مودم",
            message = "مودم به‌طور کامل خاموش می‌شود و برای روشن کردن مجدد باید دکمه روی دستگاه را فشار دهید.",
            confirmLabel = "خاموش شود",
            onConfirm = {
                pendingAction = null
                onPowerOffModem()
            },
            onDismiss = { pendingAction = null }
        )

        null -> Unit
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.connectionError != null) {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = state.connectionError,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.destructive
                )
                Button(
                    onClick = onRetryConnect,
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    Text("تلاش مجدد برای اتصال")
                }
            }
        }

        val dash = state.dashboard
        val conn = state.internetConn
        val stats = state.trafficStats

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 760.dp
            if (isWide) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BatteryBentoCard(
                            dash = dash,
                            state = state,
                            modifier = Modifier.weight(1f)
                        )
                        SignalBentoCard(dash = dash, modifier = Modifier.weight(1.35f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NetworkControlsCard(
                            conn = conn,
                            isUpdating = state.isUpdatingNetwork,
                            onToggleData = onToggleMobileData,
                            onToggleRoaming = onToggleRoaming,
                            onSelectMode = onSelectNetworkMode,
                            modifier = Modifier.weight(1.2f)
                        )
                        TrafficBentoCard(
                            stats = stats,
                            onRequestClear = { pendingAction = PendingPowerAction.CLEAR_TRAFFIC },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    BatteryProtectionCard(
                        state = state,
                        onUpdateBatteryAlerts = onUpdateBatteryAlerts,
                        onSendTestBatteryAlert = onSendTestBatteryAlert
                    )
                    SystemSummaryCard(
                        dash = dash,
                        lastUpdated = state.lastUpdatedLabel,
                        isPowerBusy = state.isPowerActionRunning,
                        onRequestReboot = { pendingAction = PendingPowerAction.REBOOT },
                        onRequestPowerOff = { pendingAction = PendingPowerAction.POWER_OFF }
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BatteryBentoCard(
                        dash = dash,
                        state = state,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SignalBentoCard(dash = dash, modifier = Modifier.fillMaxWidth())
                    NetworkControlsCard(
                        conn = conn,
                        isUpdating = state.isUpdatingNetwork,
                        onToggleData = onToggleMobileData,
                        onToggleRoaming = onToggleRoaming,
                        onSelectMode = onSelectNetworkMode,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TrafficBentoCard(
                        stats = stats,
                        onRequestClear = { pendingAction = PendingPowerAction.CLEAR_TRAFFIC },
                        modifier = Modifier.fillMaxWidth()
                    )
                    BatteryProtectionCard(
                        state = state,
                        onUpdateBatteryAlerts = onUpdateBatteryAlerts,
                        onSendTestBatteryAlert = onSendTestBatteryAlert
                    )
                    SystemSummaryCard(
                        dash = dash,
                        lastUpdated = state.lastUpdatedLabel,
                        isPowerBusy = state.isPowerActionRunning,
                        onRequestReboot = { pendingAction = PendingPowerAction.REBOOT },
                        onRequestPowerOff = { pendingAction = PendingPowerAction.POWER_OFF }
                    )
                }
            }
        }
    }
}

@Composable
private fun BatteryBentoCard(
    dash: DashboardInfo?,
    state: ModemUiState,
    modifier: Modifier = Modifier
) {
    val colors = LocalModemColors.current
    val level = dash?.batteryLevel ?: 0
    val ringColor = when {
        dash == null -> colors.border
        level >= 35 -> colors.accent
        level >= 16 -> colors.warning
        else -> colors.destructive
    }
    val statusNote = when {
        dash == null -> "در انتظار دریافت اطلاعات..."
        level >= 80 -> "شارژ باتری در وضعیت عالی"
        level >= 35 -> "شارژ باتری مناسب"
        level >= 16 -> "شارژ رو به کاهش است"
        else -> "شارژ بحرانی؛ مودم را به شارژر وصل کنید"
    }

    val isFullWarning = dash != null && state.batteryFullProtectionEnabled && level >= state.batteryFullThreshold
    val isLowWarning = dash != null && state.batteryLowAlertEnabled && level <= state.batteryLowThreshold

    BentoCard(
        modifier = modifier,
        title = "وضعیت شارژ باتری",
        icon = ModemIcons.Battery
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = colors.cardElevated
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = (level.coerceIn(0, 100) / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                LtrText(
                    text = if (dash != null) "$level%" else "--%",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = statusNote,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricChip(
                        label = "مدت روشن بودن",
                        value = dash?.uptime ?: "--:--:--",
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        label = "دستگاه‌های متصل",
                        value = dash?.connectedClients?.toString() ?: "--",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (isFullWarning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.warning.copy(alpha = 0.16f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "شارژ باتری به سقف محافظت (${state.batteryFullThreshold}٪) رسیده است؛ برای جلوگیری از باد کردن باتری، شارژر را جدا کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.warning
                )
            }
        } else if (isLowWarning) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.destructive.copy(alpha = 0.16f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "شارژ باتری به آستانه هشدار (${state.batteryLowThreshold}٪) رسیده است؛ مودم را به شارژر وصل کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.destructive
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BatteryProtectionCard(
    state: ModemUiState,
    onUpdateBatteryAlerts: (lowEnabled: Boolean?, lowThreshold: Int?, fullEnabled: Boolean?, fullThreshold: Int?) -> Unit,
    onSendTestBatteryAlert: () -> Unit
) {
    val colors = LocalModemColors.current
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        title = "هشدار شارژ و محافظت از سلامت باتری",
        icon = ModemIcons.Bell,
        trailing = {
            OutlinedButton(
                onClick = onSendTestBatteryAlert,
                modifier = Modifier.heightIn(min = 40.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Text("اعلان آزمایشی", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "هشدار کمبود شارژ باتری",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "ارسال اعلان هنگام رسیدن شارژ به ${state.batteryLowThreshold}٪ یا کمتر",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = state.batteryLowAlertEnabled,
                onCheckedChange = { onUpdateBatteryAlerts(it, null, null, null) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accent
                )
            )
        }

        if (state.batteryLowAlertEnabled) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(15, 20, 25).forEach { pct ->
                    val selected = state.batteryLowThreshold == pct
                    Surface(
                        onClick = { onUpdateBatteryAlerts(null, pct, null, null) },
                        modifier = Modifier.heightIn(min = 40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) colors.warning.copy(alpha = 0.2f) else colors.cardElevated,
                        border = BorderStroke(1.dp, if (selected) colors.warning else colors.border)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            LtrText(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) colors.warning else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "محافظت از باتری در شارژ کامل",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "هشدار جدا کردن شارژر در ${state.batteryFullThreshold}٪ برای جلوگیری از باد کردن باتری",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = state.batteryFullProtectionEnabled,
                onCheckedChange = { onUpdateBatteryAlerts(null, null, it, null) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accent
                )
            )
        }

        if (state.batteryFullProtectionEnabled) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(85, 90, 95, 100).forEach { pct ->
                    val selected = state.batteryFullThreshold == pct
                    Surface(
                        onClick = { onUpdateBatteryAlerts(null, null, null, pct) },
                        modifier = Modifier.heightIn(min = 40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) colors.accent.copy(alpha = 0.18f) else colors.cardElevated,
                        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            LtrText(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) colors.accent else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignalBentoCard(
    dash: DashboardInfo?,
    modifier: Modifier = Modifier
) {
    val colors = LocalModemColors.current
    BentoCard(
        modifier = modifier,
        title = "اپراتور و کیفیت آنتن",
        icon = ModemIcons.Signal,
        trailing = {
            SignalBarsIndicator(level = dash?.strengthLevel ?: 0)
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "اپراتور و نسل شبکه",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                LtrText(
                    text = dash?.networkType?.ifBlank { "No Service" } ?: "--",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.signalInfo
                )
            }
            if (dash?.hasSim == false) {
                Text(
                    text = "سیم‌کارت شناسایی نشد",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.destructive
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricChip(
                label = "قدرت سیگنال",
                value = dash?.strengthDbm ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "کیفیت SINR",
                value = dash?.sinr?.takeIf { it.isNotBlank() }?.let { "$it dB" } ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "باند فرکانسی",
                value = dash?.band?.takeIf { it.isNotBlank() }?.let { "B$it" } ?: "--",
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricChip(
                label = "نشانی اینترنتی مودم",
                value = dash?.wanIp ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "نام وای‌فای مودم",
                value = dash?.wifiSsid ?: "--",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NetworkControlsCard(
    conn: InternetConnectionInfo?,
    isUpdating: Boolean,
    onToggleData: (Boolean) -> Unit,
    onToggleRoaming: (Boolean) -> Unit,
    onSelectMode: (NetworkMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalModemColors.current
    BentoCard(
        modifier = modifier,
        title = "تنظیمات اتصال دیتا و شبکه",
        trailing = {
            if (isUpdating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = colors.accent
                )
            }
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "دیتای سیم‌کارت",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = if (conn?.isDataOpen == true) "متصل به اینترنت همراه" else "دیتای سیم‌کارت خاموش است",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = conn?.isDataOpen ?: false,
                enabled = conn != null && !isUpdating,
                onCheckedChange = onToggleData,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accent
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "رومینگ داده",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "فعال‌سازی دیتا هنگام رومینگ شبکه",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = conn?.isRoaming ?: false,
                enabled = conn != null && !isUpdating,
                onCheckedChange = onToggleRoaming,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = colors.onAccent,
                    checkedTrackColor = colors.accent
                )
            )
        }

        Text(
            text = "حالت انتخاب شبکه مخابراتی",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val orderedModes = listOf(NetworkMode.AUTO_4G, NetworkMode.PREFER_3G, NetworkMode.ONLY_2G)
            orderedModes.forEach { mode ->
                val selected = conn?.netMode == mode
                Surface(
                    onClick = { if (conn != null && !isUpdating) onSelectMode(mode) },
                    enabled = conn != null && !isUpdating,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.accent.copy(alpha = 0.18f) else colors.cardElevated,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (selected) colors.accent else colors.border
                    )
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = mode.labelFa,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.accent else colors.textPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TrafficBentoCard(
    stats: TrafficStatsInfo?,
    onRequestClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalModemColors.current
    BentoCard(
        modifier = modifier,
        title = "آمار مصرف اینترنت",
        trailing = {
            OutlinedButton(
                onClick = onRequestClear,
                enabled = stats != null,
                modifier = Modifier.heightIn(min = 40.dp),
                border = BorderStroke(1.dp, colors.border)
            ) {
                Text("صفر کردن آمار", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricChip(
                label = "دریافت (دانلود)",
                value = stats?.downloaded ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "ارسال (آپلود)",
                value = stats?.uploaded ?: "--",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricChip(
                label = "مجموع ترافیک",
                value = stats?.total ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "سرعت لحظه‌ای",
                value = stats?.speed ?: "--",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SystemSummaryCard(
    dash: DashboardInfo?,
    lastUpdated: String,
    isPowerBusy: Boolean,
    onRequestReboot: () -> Unit,
    onRequestPowerOff: () -> Unit
) {
    val colors = LocalModemColors.current
    BentoCard(
        modifier = Modifier.fillMaxWidth(),
        title = "کنترل سخت‌افزار و مشخصات مودم",
        trailing = {
            if (lastUpdated.isNotBlank()) {
                LtrText(
                    text = "به‌روزرسانی $lastUpdated",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricChip(
                label = "نسخه نرم‌افزار",
                value = dash?.swVersion ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "نسخه سخت‌افزار",
                value = dash?.hwVersion ?: "--",
                modifier = Modifier.weight(1f)
            )
            MetricChip(
                label = "شناسه دستگاه",
                value = dash?.imei ?: "--",
                modifier = Modifier.weight(1.4f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRequestReboot,
                enabled = !isPowerBusy,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.7f))
            ) {
                Icon(
                    imageVector = ModemIcons.Restart,
                    contentDescription = null,
                    tint = colors.warning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("راه‌اندازی مجدد مودم", color = colors.textPrimary)
            }

            Button(
                onClick = onRequestPowerOff,
                enabled = !isPowerBusy,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.destructive,
                    contentColor = colors.onDestructive
                )
            ) {
                Icon(
                    imageVector = ModemIcons.PowerOff,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("خاموش کردن مودم")
            }
        }
    }
}
