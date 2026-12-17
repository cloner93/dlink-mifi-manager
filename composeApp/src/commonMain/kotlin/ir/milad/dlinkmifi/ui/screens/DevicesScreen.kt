package ir.milad.dlinkmifi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.milad.dlinkmifi.data.ConnectedDevice
import ir.milad.dlinkmifi.data.ModemParser
import ir.milad.dlinkmifi.ui.components.BentoCard
import ir.milad.dlinkmifi.ui.components.ConfirmActionDialog
import ir.milad.dlinkmifi.ui.components.MetricChip
import ir.milad.dlinkmifi.ui.icons.ModemIcons
import ir.milad.dlinkmifi.ui.theme.LocalModemColors
import ir.milad.dlinkmifi.ui.theme.LtrText
import ir.milad.dlinkmifi.util.generateQrMatrix
import ir.milad.dlinkmifi.viewmodel.ModemUiState

@Composable
fun DevicesScreen(
    state: ModemUiState,
    onRefreshDevices: () -> Unit,
    onSaveWifiSettings: (ssid: String, password: String, maxClients: Int, isHidden: Boolean) -> Unit,
    onClearWifiError: () -> Unit,
    onToggleTrustedMac: (String) -> Unit,
    onBlockAllGuests: () -> Unit,
    onBlockMac: (String) -> Unit,
    onUnblockMac: (String) -> Unit,
    onSaveGatewayIp: (String) -> Unit,
    onToggleAutoRefresh: () -> Unit
) {
    val colors = LocalModemColors.current
    val clipboard = LocalClipboardManager.current

    val wifi = state.wifiSettings
    var ssidDraft by remember(wifi?.ssid) { mutableStateOf(wifi?.ssid ?: state.dashboard?.wifiSsid.orEmpty()) }
    var passwordDraft by remember(wifi?.password) { mutableStateOf(wifi?.password.orEmpty()) }
    var maxClientsDraft by remember(wifi?.maxClients) { mutableIntStateOf(wifi?.maxClients ?: 10) }
    var isHiddenDraft by remember(wifi?.isHidden) { mutableStateOf(wifi?.isHidden ?: false) }
    var showWifiPassword by remember { mutableStateOf(false) }
    var showConfirmWifiDialog by remember { mutableStateOf(false) }

    var showQrCode by remember { mutableStateOf(false) }
    var showConfirmBlockAllGuests by remember { mutableStateOf(false) }

    var deviceToBlock by remember { mutableStateOf<ConnectedDevice?>(null) }
    var macToUnblock by remember { mutableStateOf<String?>(null) }
    var manualMacDraft by remember { mutableStateOf("") }

    var gatewayDraft by remember(state.gatewayIp) { mutableStateOf(state.gatewayIp) }

    val blockedList = state.macFilter?.blockedMacs.orEmpty()
    val guestDevices = remember(state.connectedDevices, state.localIps, state.trustedMacs, blockedList) {
        state.connectedDevices.filter { dev ->
            dev.ip !in state.localIps &&
                dev.mac.isNotBlank() &&
                dev.mac.lowercase() !in state.trustedMacs &&
                blockedList.none { it.equals(dev.mac, ignoreCase = true) }
        }
    }

    if (showConfirmWifiDialog) {
        ConfirmActionDialog(
            title = "اعمال تغییرات وای‌فای",
            message = "پس از ذخیره، وای‌فای مودم مجدداً راه‌اندازی می‌شود و دستگاه‌ها باید با تنظیمات جدید دوباره متصل شوند. ادامه می‌دهید؟",
            confirmLabel = "ذخیره و اعمال شود",
            isDestructive = false,
            onConfirm = {
                showConfirmWifiDialog = false
                onSaveWifiSettings(ssidDraft, passwordDraft, maxClientsDraft, isHiddenDraft)
            },
            onDismiss = { showConfirmWifiDialog = false }
        )
    }

    if (showConfirmBlockAllGuests) {
        ConfirmActionDialog(
            title = "قطع دسترسی همه مهمان‌ها",
            message = "تمامی ${guestDevices.size} دستگاه غیرخودی (مهمان/ناشناس) در لیست سیاه مودم مسدود می‌شوند و فقط دستگاه فعلی شما و دستگاه‌های خودی متصل می‌مانند. ادامه می‌دهید؟",
            confirmLabel = "مسدودسازی مهمان‌ها",
            isDestructive = true,
            onConfirm = {
                showConfirmBlockAllGuests = false
                onBlockAllGuests()
            },
            onDismiss = { showConfirmBlockAllGuests = false }
        )
    }

    deviceToBlock?.let { target ->
        ConfirmActionDialog(
            title = "مسدودسازی دستگاه",
            message = "آیا مطمئن هستید که می‌خواهید اتصال این دستگاه (${target.mac}) به وای‌فای مودم را مسدود کنید؟",
            confirmLabel = "مسدود شود",
            isDestructive = true,
            onConfirm = {
                deviceToBlock = null
                onBlockMac(target.mac)
            },
            onDismiss = { deviceToBlock = null }
        )
    }

    macToUnblock?.let { targetMac ->
        ConfirmActionDialog(
            title = "رفع مسدودیت دستگاه",
            message = "اجازه اتصال مجدد به نشانی سخت‌افزاری ($targetMac) داده شود؟",
            confirmLabel = "رفع مسدودیت",
            isDestructive = false,
            onConfirm = {
                macToUnblock = null
                onUnblockMac(targetMac)
            },
            onDismiss = { macToUnblock = null }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "تنظیمات نام و رمز وای‌فای",
                icon = ModemIcons.Wifi,
                trailing = {
                    if (state.isLoadingWifi) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.accent
                        )
                    }
                }
            ) {
                Text(
                    text = "نام شبکه وای‌فای (SSID)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = ssidDraft,
                        onValueChange = {
                            ssidDraft = it
                            onClearWifiError()
                        },
                        singleLine = true,
                        enabled = !state.isSavingWifi,
                        placeholder = { Text("dlink_DWR-930M") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "رمز عبور وای‌فای (۸ تا ۶۰ کاراکتر انگلیسی)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = passwordDraft,
                            onValueChange = {
                                passwordDraft = it
                                onClearWifiError()
                            },
                            singleLine = true,
                            enabled = !state.isSavingWifi,
                            visualTransformation = if (showWifiPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    IconButton(
                        onClick = { showWifiPassword = !showWifiPassword },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (showWifiPassword) ModemIcons.EyeOff else ModemIcons.Eye,
                            contentDescription = if (showWifiPassword) "مخفی کردن رمز" else "نمایش رمز",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (passwordDraft.isNotBlank()) {
                                clipboard.setText(AnnotatedString(passwordDraft))
                            }
                        },
                        enabled = passwordDraft.isNotBlank(),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = ModemIcons.Copy,
                            contentDescription = "کپی رمز وای‌فای",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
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
                            text = "مخفی کردن نام وای‌فای",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "پنهان کردن شبکه از لیست جست‌وجوی اطرافیان",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = isHiddenDraft,
                        enabled = !state.isSavingWifi,
                        onCheckedChange = { isHiddenDraft = it },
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
                            text = "حداکثر دستگاه متصل همزمان",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "محدودیت تعداد کاربران وای‌فای (۱ تا ۱۰)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (maxClientsDraft > 1) maxClientsDraft -= 1 },
                            enabled = maxClientsDraft > 1 && !state.isSavingWifi,
                            modifier = Modifier.size(48.dp),
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Text("-", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                        LtrText(
                            text = maxClientsDraft.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.accent
                        )
                        OutlinedButton(
                            onClick = { if (maxClientsDraft < 10) maxClientsDraft += 1 },
                            enabled = maxClientsDraft < 10 && !state.isSavingWifi,
                            modifier = Modifier.size(48.dp),
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Text("+", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary)
                        }
                    }
                }

                if (state.wifiValidationError != null) {
                    Text(
                        text = state.wifiValidationError,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.destructive
                    )
                }

                Button(
                    onClick = {
                        val precheck = ModemParser.validateWifiCredentials(ssidDraft, passwordDraft)
                        if (precheck != null) {
                            onSaveWifiSettings(ssidDraft, passwordDraft, maxClientsDraft, isHiddenDraft)
                        } else {
                            showConfirmWifiDialog = true
                        }
                    },
                    enabled = !state.isSavingWifi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    if (state.isSavingWifi) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("در حال اعمال تنظیمات وای‌فای...")
                    } else {
                        Text("ذخیره تغییرات وای‌فای")
                    }
                }
            }
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "بارکد اتصال سریع به وای‌فای",
                icon = ModemIcons.QrCode,
                trailing = {
                    OutlinedButton(
                        onClick = { showQrCode = !showQrCode },
                        enabled = wifi != null && wifi.ssid.isNotBlank(),
                        modifier = Modifier.heightIn(min = 44.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text(
                            text = if (showQrCode) "بستن بارکد" else "نمایش بارکد",
                            color = colors.textPrimary
                        )
                    }
                }
            ) {
                Text(
                    text = "مهمان تنها با اسکن بارکد و بدون نیاز به تایپ رمز وصل می‌شود (بدون تغییر رمز و قطع شدن وسایل شما). پس از پایان کار مهمان، از فهرست پایین روی دکمه مسدود کردن بزنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                if (showQrCode && wifi != null && wifi.ssid.isNotBlank() && wifi.password.isNotBlank()) {
                    val qrPayload = remember(wifi.ssid, wifi.password, wifi.isHidden) {
                        ModemParser.buildWifiQrPayload(wifi.ssid, wifi.password, wifi.isHidden)
                    }
                    val matrix = remember(qrPayload) { generateQrMatrix(qrPayload) }
                    if (matrix.isNotEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                modifier = Modifier.size(210.dp)
                            ) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp)
                                ) {
                                    val rows = matrix.size
                                    val cols = matrix.firstOrNull()?.size ?: 0
                                    if (rows > 0 && cols > 0) {
                                        val cellW = size.width / cols
                                        val cellH = size.height / rows
                                        for (y in 0 until rows) {
                                            for (x in 0 until cols) {
                                                if (matrix[y][x]) {
                                                    drawRect(
                                                        color = Color(0xFF0F172A),
                                                        topLeft = Offset(x * cellW, y * cellH),
                                                        size = Size(cellW + 0.5f, cellH + 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            LtrText(
                                text = wifi.ssid + if (wifi.isHidden) " (Hidden)" else "",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.signalInfo
                            )
                        }
                    }
                }
            }
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "دستگاه‌های متصل به وای‌فای مودم",
                icon = ModemIcons.Devices,
                trailing = {
                    OutlinedButton(
                        onClick = onRefreshDevices,
                        enabled = !state.isLoadingDevices,
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Icon(
                            imageVector = ModemIcons.Refresh,
                            contentDescription = "به‌روزرسانی دستگاه‌ها",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            ) {
                val dash = state.dashboard
                val maxLimit = wifi?.maxClients
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricChip(
                        label = "نام شبکه فعلی",
                        value = wifi?.ssid?.ifBlank { null } ?: dash?.wifiSsid ?: "--",
                        modifier = Modifier.weight(1.2f)
                    )
                    MetricChip(
                        label = "امنیت",
                        value = dash?.wifiSecurity ?: "--",
                        modifier = Modifier.weight(1f)
                    )
                    MetricChip(
                        label = "متصل / سقف",
                        value = "${state.connectedDevices.size}/${maxLimit ?: "--"}",
                        modifier = Modifier.weight(0.8f)
                    )
                }

                if (maxLimit != null && state.connectedDevices.size >= maxLimit) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.warning.copy(alpha = 0.16f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "ظرفیت اتصال همزمان وای‌فای ($maxLimit دستگاه) تکمیل شده است؛ برای اتصال دستگاه‌های بیشتر، سقف دستگاه متصل را در بخش بالا افزایش دهید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.warning
                        )
                    }
                }

                if (guestDevices.isNotEmpty()) {
                    Button(
                        onClick = { showConfirmBlockAllGuests = true },
                        enabled = !state.isUpdatingMacFilter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.destructive,
                            contentColor = colors.onDestructive
                        )
                    ) {
                        Text("قطع دسترسی همه مهمان‌ها (${guestDevices.size} دستگاه غیرخودی)")
                    }
                }
            }
        }

        if (state.isLoadingDevices && state.connectedDevices.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.accent)
                }
            }
        } else if (state.connectedDevices.isEmpty()) {
            item {
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "در حال حاضر دستگاه متصلی در لیست مودم ثبت نشده است.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary
                    )
                }
            }
        } else {
            itemsIndexed(state.connectedDevices) { idx, dev ->
                val isSelf = dev.ip in state.localIps
                val isTrusted = dev.mac.lowercase() in state.trustedMacs
                val isBlocked = blockedList.any { it.equals(dev.mac, ignoreCase = true) }
                BentoCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "دستگاه شماره ${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            LtrText(
                                text = dev.ip.ifBlank { "--" },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.signalInfo
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "نشانی سخت‌افزاری",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            LtrText(
                                text = dev.mac.uppercase().ifBlank { "--" },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = colors.textPrimary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        when {
                            isSelf -> Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.accent.copy(alpha = 0.16f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "این دستگاه (شما)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            isTrusted -> Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.accent.copy(alpha = 0.16f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "دستگاه خودی",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.accent,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            else -> Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.warning.copy(alpha = 0.16f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "مهمان / ناشناس",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.warning,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isSelf && !isBlocked && dev.mac.isNotBlank()) {
                                if (isTrusted) {
                                    TextButton(
                                        onClick = { onToggleTrustedMac(dev.mac) },
                                        modifier = Modifier.heightIn(min = 44.dp)
                                    ) {
                                        Text("حذف از خودی", color = colors.textSecondary)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onToggleTrustedMac(dev.mac) },
                                        modifier = Modifier.heightIn(min = 44.dp),
                                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.7f))
                                    ) {
                                        Text("خودی است", color = colors.accent)
                                    }
                                }
                            }

                            if (!isSelf) {
                                if (isBlocked) {
                                    OutlinedButton(
                                        onClick = { macToUnblock = dev.mac },
                                        enabled = !state.isUpdatingMacFilter,
                                        modifier = Modifier.heightIn(min = 44.dp),
                                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.7f))
                                    ) {
                                        Text("رفع مسدودیت", color = colors.accent)
                                    }
                                } else if (!isTrusted) {
                                    OutlinedButton(
                                        onClick = { deviceToBlock = dev },
                                        enabled = !state.isUpdatingMacFilter && dev.mac.isNotBlank(),
                                        modifier = Modifier.heightIn(min = 44.dp),
                                        border = BorderStroke(1.dp, colors.destructive.copy(alpha = 0.7f))
                                    ) {
                                        Text("مسدود کردن", color = colors.destructive)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "لیست سیاه (دستگاه‌های مسدودشده)",
                icon = ModemIcons.Shield,
                trailing = {
                    if (state.isUpdatingMacFilter) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.accent
                        )
                    }
                }
            ) {
                Text(
                    text = "دستگاه‌هایی که در این فهرست باشند، حتی با داشتن رمز وای‌فای اجازه اتصال به مودم را نخواهند داشت (حداکثر ۱۰ دستگاه).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                if (blockedList.isEmpty()) {
                    Text(
                        text = "در حال حاضر هیچ دستگاهی مسدود نیست.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        blockedList.forEach { mac ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.cardElevated)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                LtrText(
                                    text = mac.uppercase(),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.textPrimary
                                )
                                OutlinedButton(
                                    onClick = { macToUnblock = mac },
                                    enabled = !state.isUpdatingMacFilter,
                                    modifier = Modifier.heightIn(min = 40.dp),
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Text("رفع مسدودیت", color = colors.textPrimary)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = manualMacDraft,
                            onValueChange = { manualMacDraft = it },
                            singleLine = true,
                            enabled = !state.isUpdatingMacFilter,
                            placeholder = { Text("40:4D:8E:6D:80:7D") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            onBlockMac(manualMacDraft)
                            if (ModemParser.validateMacAddress(manualMacDraft) == null) {
                                manualMacDraft = ""
                            }
                        },
                        enabled = !state.isUpdatingMacFilter && manualMacDraft.isNotBlank(),
                        modifier = Modifier.heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.destructive,
                            contentColor = colors.onDestructive
                        )
                    ) {
                        Text("افزودن")
                    }
                }
            }
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "تنظیمات اتصال برنامه به مودم",
                icon = ModemIcons.Settings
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
                            text = "به‌روزرسانی خودکار داشبورد",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = "دریافت وضعیت باتری و آنتن هر ۶ ثانیه",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Switch(
                        checked = state.autoRefreshEnabled,
                        onCheckedChange = { onToggleAutoRefresh() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onAccent,
                            checkedTrackColor = colors.accent
                        )
                    )
                }

                Text(
                    text = "آدرس پنل مودم (پیش‌فرض: 192.168.0.1)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = gatewayDraft,
                            onValueChange = { gatewayDraft = it },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = { onSaveGatewayIp(gatewayDraft) },
                        modifier = Modifier.heightIn(min = 52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Text("ذخیره آدرس")
                    }
                }
            }
        }
    }
}
