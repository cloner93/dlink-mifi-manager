package ir.milad.dlinkmifi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.milad.dlinkmifi.data.ModemParser
import ir.milad.dlinkmifi.data.SmsDto
import ir.milad.dlinkmifi.ui.components.BentoCard
import ir.milad.dlinkmifi.ui.components.ConfirmActionDialog
import ir.milad.dlinkmifi.ui.icons.ModemIcons
import ir.milad.dlinkmifi.ui.theme.LocalModemColors
import ir.milad.dlinkmifi.ui.theme.LtrText
import ir.milad.dlinkmifi.viewmodel.ModemUiState

@Composable
fun SmsScreen(
    state: ModemUiState,
    onLoadPage: (Int) -> Unit,
    onSendSms: (String, String, (Boolean) -> Unit) -> Unit,
    onDeleteSms: (Int) -> Unit,
    onRunUssdFromSms: (String) -> Unit
) {
    val colors = LocalModemColors.current
    val clipboard = LocalClipboardManager.current
    var showComposeDialog by remember { mutableStateOf(false) }
    var smsToDelete by remember { mutableStateOf<SmsDto?>(null) }

    if (showComposeDialog) {
        ComposeSmsDialog(
            isSending = state.isSendingSms,
            onSend = { phone, body ->
                onSendSms(phone, body) { success ->
                    if (success) showComposeDialog = false
                }
            },
            onDismiss = { if (!state.isSendingSms) showComposeDialog = false }
        )
    }

    smsToDelete?.let { target ->
        ConfirmActionDialog(
            title = "حذف پیامک",
            message = "این پیامک برای همیشه از حافظه مودم پاک شود؟",
            confirmLabel = "حذف شود",
            onConfirm = {
                smsToDelete = null
                onDeleteSms(target.messageid)
            },
            onDismiss = { smsToDelete = null }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BentoCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "صندوق پیامک‌های سیم‌کارت",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    val total = state.smsPage?.totalRecords ?: 0
                    Text(
                        text = "تعداد کل پیامک‌ها: $total",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onLoadPage(state.smsPage?.curPage ?: 1) },
                        enabled = !state.isLoadingSms,
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Icon(
                            imageVector = ModemIcons.Refresh,
                            contentDescription = "به‌روزرسانی پیامک‌ها",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Button(
                        onClick = { showComposeDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accent,
                            contentColor = colors.onAccent
                        )
                    ) {
                        Icon(
                            imageVector = ModemIcons.Plus,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ارسال پیامک")
                    }
                }
            }
        }

        if (state.isLoadingSms && state.smsPage == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = colors.accent)
            }
        } else {
            val pageData = state.smsPage
            val items = pageData?.data.orEmpty()

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (items.isEmpty()) {
                    item {
                        BentoCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "پیامکی برای نمایش وجود ندارد.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textSecondary
                            )
                        }
                    }
                } else {
                    items(items, key = { "${it.messageid}_${it.smsDate}" }) { sms ->
                        SmsItemCard(
                            sms = sms,
                            onCopy = { clipboard.setText(AnnotatedString(sms.smsContent)) },
                            onDelete = { smsToDelete = sms },
                            onRunUssd = onRunUssdFromSms
                        )
                    }
                }
            }

            if (pageData != null && pageData.totalPage > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { onLoadPage(pageData.curPage - 1) },
                        enabled = pageData.curPage > 1 && !state.isLoadingSms,
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Icon(
                            imageVector = ModemIcons.ChevronRight,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("صفحه قبل", color = colors.textPrimary)
                    }

                    Text(
                        text = "صفحه ${pageData.curPage} از ${pageData.totalPage}",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )

                    OutlinedButton(
                        onClick = { onLoadPage(pageData.curPage + 1) },
                        enabled = pageData.curPage < pageData.totalPage && !state.isLoadingSms,
                        modifier = Modifier.heightIn(min = 48.dp),
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Text("صفحه بعد", color = colors.textPrimary)
                        Icon(
                            imageVector = ModemIcons.ChevronLeft,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmsItemCard(
    sms: SmsDto,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onRunUssd: (String) -> Unit
) {
    val colors = LocalModemColors.current
    val ussdCodes = remember(sms.smsContent) { ModemParser.extractUssdCodes(sms.smsContent) }

    BentoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                LtrText(
                    text = sms.phoneNumber.ifBlank { "ناشناس" },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.signalInfo
                )
                LtrText(
                    text = sms.smsDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = ModemIcons.Copy,
                        contentDescription = "کپی متن پیامک",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = ModemIcons.Delete,
                        contentDescription = "حذف پیامک",
                        tint = colors.destructive,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Text(
            text = sms.smsContent,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textPrimary
        )

        if (ussdCodes.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ussdCodes.forEach { code ->
                    AssistChip(
                        onClick = { onRunUssd(code) },
                        label = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("اجرای کد", style = MaterialTheme.typography.labelMedium)
                                LtrText(
                                    text = code,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.accent
                                )
                            }
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = colors.accent.copy(alpha = 0.12f),
                            labelColor = colors.textPrimary
                        ),
                        border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}

@Composable
private fun ComposeSmsDialog(
    isSending: Boolean,
    onSend: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalModemColors.current
    var phone by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        titleContentColor = colors.textPrimary,
        title = { Text("ارسال پیامک جدید", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "شماره گیرنده",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        singleLine = true,
                        enabled = !isSending,
                        placeholder = { Text("09123456789") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = "متن پیامک",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.textSecondary
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it },
                    minLines = 3,
                    maxLines = 6,
                    enabled = !isSending,
                    placeholder = { Text("متن پیام خود را بنویسید...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSend(phone, body) },
                enabled = !isSending,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accent,
                    contentColor = colors.onAccent
                )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.onAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("در حال ارسال...")
                } else {
                    Text("ارسال پیامک")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSending) {
                Text("انصراف", color = colors.textSecondary)
            }
        }
    )
}
