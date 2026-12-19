package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.EmergencyContactEntry
import com.example.data.EmergencyContactGroup
import com.example.data.ImipEmergencyDirectory
import com.example.ui.theme.RiskCritical
import com.example.ui.theme.RiskCriticalBg
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskLowBg
import com.example.util.ForwardReportPayload
import com.example.util.ReportShareHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardReportSheet(
    payload: ForwardReportPayload,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val orderedGroups: List<EmergencyContactGroup> = if (payload.isEmergencyPriority) {
        ImipEmergencyDirectory.hotline24Hour + ImipEmergencyDirectory.departmentAndDivision
    } else {
        val qmGp = ImipEmergencyDirectory.departmentAndDivision.filter { it.badge == "QM-GP" }
        val others = ImipEmergencyDirectory.departmentAndDivision.filter { it.badge != "QM-GP" }
        qmGp + others + ImipEmergencyDirectory.hotline24Hour
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (payload.wasJustSubmitted) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = RiskLowBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = RiskLow,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tersimpan & Masuk ke Panel Admin",
                                style = MaterialTheme.typography.titleSmall,
                                color = RiskLow
                            )
                            Text(
                                text = "Teruskan langsung lewat WhatsApp/Telepon agar pihak terkait segera menindaklanjuti.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Teruskan Laporan ke Pihak Terkait",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${payload.title} • ${payload.subtitle}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (payload.isEmergencyPriority) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = RiskCriticalBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Prioritas Tinggi/Kritis — disarankan segera menghubungi Hotline Darurat 24 Jam atau Supervisor di bawah.",
                        style = MaterialTheme.typography.labelMedium,
                        color = RiskCritical,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        ReportShareHelper.sendToWhatsAppPicker(context, payload.messageBody)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D),
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("forward_whatsapp_picker_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Send,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp / Grup", maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        ReportShareHelper.shareViaChooser(
                            context,
                            "Bagikan Laporan K3",
                            payload.messageBody
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("forward_share_chooser_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aplikasi Lain", maxLines = 1)
                }
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ringkasan Pesan Laporan",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        TextButton(
                            onClick = {
                                ReportShareHelper.copyToClipboard(
                                    context,
                                    "Laporan K3 QM-GP",
                                    payload.messageBody
                                )
                                onFeedback("Ringkasan laporan disalin.")
                            },
                            modifier = Modifier.testTag("forward_copy_message_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_report),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Salin")
                        }
                    }
                    Text(
                        text = payload.messageBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 8,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Text(
                text = "Kirim Langsung ke Kontak Resmi",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            orderedGroups.forEach { group ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${group.badge} • ${group.title}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (group.badge.contains("24") || group.badge.contains("GAS")) {
                            RiskCritical
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    group.contacts.forEach { contact ->
                        ForwardContactRow(
                            contact = contact,
                            onWhatsAppClick = {
                                ReportShareHelper.sendToWhatsAppContact(
                                    context = context,
                                    phoneDisplay = contact.phoneDisplay,
                                    message = payload.messageBody
                                )
                            },
                            onCallClick = {
                                ReportShareHelper.dialPhone(context, contact.phoneDisplay)
                            }
                        )
                    }
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("forward_close_btn")
            ) {
                Text("Selesai")
            }
        }
    }
}

@Composable
private fun ForwardContactRow(
    contact: EmergencyContactEntry,
    onWhatsAppClick: () -> Unit,
    onCallClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${contact.role} • ${contact.phoneDisplay}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onWhatsAppClick) {
                Icon(
                    imageVector = Icons.Rounded.Send,
                    contentDescription = stringResource(R.string.cd_send_whatsapp),
                    tint = Color(0xFF15803D),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onCallClick) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = stringResource(R.string.cd_call_contact),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
