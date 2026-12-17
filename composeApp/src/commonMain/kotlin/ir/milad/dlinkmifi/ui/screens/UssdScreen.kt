package ir.milad.dlinkmifi.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.milad.dlinkmifi.ui.components.BentoCard
import ir.milad.dlinkmifi.ui.icons.ModemIcons
import ir.milad.dlinkmifi.ui.theme.LocalModemColors
import ir.milad.dlinkmifi.ui.theme.LtrText
import ir.milad.dlinkmifi.viewmodel.ModemUiState

@Composable
fun UssdScreen(
    state: ModemUiState,
    onUssdInputChange: (String) -> Unit,
    onSendUssd: () -> Unit,
    onSelectHistoryCode: (String) -> Unit
) {
    val colors = LocalModemColors.current
    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BentoCard(
            modifier = Modifier.fillMaxWidth(),
            title = "ارسال کد دستوری (USSD)",
            icon = ModemIcons.Dialpad
        ) {
            Text(
                text = "کد دستوری مورد نظر را وارد کرده و دکمه اجرا را بزنید تا پاسخ شبکه مخابراتی دریافت شود.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    OutlinedTextField(
                        value = state.ussdInput,
                        onValueChange = onUssdInputChange,
                        singleLine = true,
                        enabled = !state.isSendingUssd,
                        placeholder = { Text("*100*10#") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onSendUssd,
                    enabled = !state.isSendingUssd && state.ussdInput.isNotBlank(),
                    modifier = Modifier.heightIn(min = 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accent,
                        contentColor = colors.onAccent
                    )
                ) {
                    if (state.isSendingUssd) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colors.onAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("در انتظار پاسخ...")
                    } else {
                        Icon(
                            imageVector = ModemIcons.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("اجرا")
                    }
                }
            }
        }

        if (state.latestUssdReply != null) {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                title = "آخرین پاسخ دریافتی",
                trailing = {
                    IconButton(
                        onClick = { clipboard.setText(AnnotatedString(state.latestUssdReply)) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = ModemIcons.Copy,
                            contentDescription = "کپی پاسخ",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            ) {
                Text(
                    text = state.latestUssdReply,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.ussdHistory.isNotEmpty()) {
                item {
                    Text(
                        text = "تاریخچه همین نشست",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textSecondary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(state.ussdHistory) { item ->
                    BentoCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LtrText(
                                text = item.code,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (item.isSuccess) colors.accent else colors.destructive
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LtrText(
                                    text = item.timestampLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.textSecondary
                                )
                                OutlinedButton(
                                    onClick = { onSelectHistoryCode(item.code) },
                                    modifier = Modifier.heightIn(min = 36.dp),
                                    border = BorderStroke(1.dp, colors.border)
                                ) {
                                    Text("تکرار", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                                }
                            }
                        }
                        Text(
                            text = item.reply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
