package ir.milad.dlinkmifi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.milad.dlinkmifi.data.NetworkMode
import ir.milad.dlinkmifi.ui.components.StatusPill
import ir.milad.dlinkmifi.ui.icons.ModemIcons
import ir.milad.dlinkmifi.ui.screens.DashboardScreen
import ir.milad.dlinkmifi.ui.screens.DevicesScreen
import ir.milad.dlinkmifi.ui.screens.SmsScreen
import ir.milad.dlinkmifi.ui.screens.UssdScreen
import ir.milad.dlinkmifi.ui.theme.LocalModemColors
import ir.milad.dlinkmifi.ui.theme.LtrText
import ir.milad.dlinkmifi.ui.theme.ModemTheme
import ir.milad.dlinkmifi.viewmodel.AppTab
import ir.milad.dlinkmifi.viewmodel.ModemController
import ir.milad.dlinkmifi.viewmodel.ModemUiState

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val icon: ImageVector
)

private val navItems = listOf(
    NavItem(AppTab.Dashboard, "داشبورد", ModemIcons.Dashboard),
    NavItem(AppTab.Sms, "پیامک‌ها", ModemIcons.Sms),
    NavItem(AppTab.Ussd, "کد دستوری", ModemIcons.Dialpad),
    NavItem(AppTab.Devices, "وای‌فای", ModemIcons.Wifi)
)

@Composable
fun ModemAppContent(controller: ModemController) {
    val state by controller.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(controller) {
        controller.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    ModemTheme(darkTheme = state.isDarkTheme) {
        val colors = LocalModemColors.current

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .windowInsetsPadding(WindowInsets.systemBars)
        ) {
            val isDesktopOrTablet = maxWidth >= 720.dp

            Scaffold(
                containerColor = colors.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    ModemTopBar(
                        state = state,
                        onToggleTheme = controller::toggleTheme,
                        onManualRefresh = {
                            when (state.activeTab) {
                                AppTab.Dashboard -> controller.refreshDashboard(silent = false)
                                AppTab.Sms -> controller.loadSmsPage(state.smsPage?.curPage ?: 1)
                                AppTab.Ussd -> controller.refreshDashboard(silent = true)
                                AppTab.Devices -> {
                                    controller.loadDevices()
                                    controller.loadWifiSettings()
                                    controller.loadMacFilter()
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isDesktopOrTablet) {
                        NavigationBar(
                            containerColor = colors.card,
                            tonalElevation = 0.dp
                        ) {
                            navItems.forEach { item ->
                                val selected = state.activeTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { controller.selectTab(item.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = colors.accent,
                                        selectedTextColor = colors.accent,
                                        unselectedIconColor = colors.textSecondary,
                                        unselectedTextColor = colors.textSecondary,
                                        indicatorColor = colors.accent.copy(alpha = 0.14f)
                                    )
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isDesktopOrTablet) {
                        DesktopSidebar(
                            state = state,
                            onSelectTab = controller::selectTab
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (state.activeTab) {
                            AppTab.Dashboard -> DashboardScreen(
                                state = state,
                                onRetryConnect = { controller.refreshDashboard(silent = false) },
                                onToggleMobileData = { enabled -> controller.updateNetworkSettings(dataOpen = enabled) },
                                onToggleRoaming = { enabled -> controller.updateNetworkSettings(roaming = enabled) },
                                onSelectNetworkMode = { mode: NetworkMode -> controller.updateNetworkSettings(mode = mode) },
                                onClearTraffic = controller::clearTrafficStats,
                                onRebootModem = controller::rebootModem,
                                onPowerOffModem = controller::powerOffModem,
                                onUpdateBatteryAlerts = controller::updateBatteryProtectionSettings,
                                onSendTestBatteryAlert = controller::sendTestBatteryNotification
                            )

                            AppTab.Sms -> SmsScreen(
                                state = state,
                                onLoadPage = controller::loadSmsPage,
                                onSendSms = controller::sendSms,
                                onDeleteSms = controller::deleteSms,
                                onRunUssdFromSms = { code -> controller.openUssdWithCode(code, sendImmediately = true) }
                            )

                            AppTab.Ussd -> UssdScreen(
                                state = state,
                                onUssdInputChange = controller::updateUssdInput,
                                onSendUssd = { controller.sendUssd() },
                                onSelectHistoryCode = { code -> controller.openUssdWithCode(code, sendImmediately = true) }
                            )

                            AppTab.Devices -> DevicesScreen(
                                state = state,
                                onRefreshDevices = {
                                    controller.loadDevices()
                                    controller.loadWifiSettings()
                                    controller.loadMacFilter()
                                },
                                onSaveWifiSettings = controller::saveWifiSettings,
                                onClearWifiError = controller::clearWifiValidationError,
                                onToggleTrustedMac = controller::toggleTrustedDevice,
                                onBlockAllGuests = controller::blockAllUntrustedGuests,
                                onBlockMac = controller::blockDeviceMac,
                                onUnblockMac = controller::unblockDeviceMac,
                                onSaveGatewayIp = controller::updateGatewayIp,
                                onToggleAutoRefresh = controller::toggleAutoRefresh
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModemTopBar(
    state: ModemUiState,
    onToggleTheme: () -> Unit,
    onManualRefresh: () -> Unit
) {
    val colors = LocalModemColors.current
    Surface(
        color = colors.card,
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "مدیریت مودم جیبی",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    StatusPill(
                        isConnected = state.isConnected,
                        label = if (state.isConnected) "متصل به DWR-930M" else "عدم اتصال"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = ModemIcons.ThemeToggle,
                            contentDescription = "تغییر تم روشن و تاریک",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onManualRefresh,
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (state.isRefreshingDashboard) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = colors.accent
                            )
                        } else {
                            Icon(
                                imageVector = ModemIcons.Refresh,
                                contentDescription = "به‌روزرسانی دستی",
                                tint = colors.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun DesktopSidebar(
    state: ModemUiState,
    onSelectTab: (AppTab) -> Unit
) {
    val colors = LocalModemColors.current
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(232.dp)
                .fillMaxHeight()
                .background(colors.card)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            navItems.forEach { item ->
                val selected = state.activeTab == item.tab
                NavigationDrawerItem(
                    selected = selected,
                    onClick = { onSelectTab(item.tab) },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = colors.accent.copy(alpha = 0.16f),
                        selectedIconColor = colors.accent,
                        selectedTextColor = colors.accent,
                        unselectedContainerColor = colors.card,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.cardElevated)
                    .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "نشانی مودم",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
                LtrText(
                    text = "http://${state.gatewayIp}",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.signalInfo
                )
                state.dashboard?.batteryPercentText?.let { bat ->
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "شارژ مودم: $bat",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.accent
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(colors.border.copy(alpha = 0.6f))
        )
    }
}
