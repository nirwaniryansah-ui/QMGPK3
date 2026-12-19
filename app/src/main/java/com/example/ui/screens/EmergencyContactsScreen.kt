package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EmergencyContactEntry
import com.example.data.EmergencyContactGroup
import com.example.data.ImipEmergencyDirectory
import com.example.ui.theme.RiskCritical
import com.example.ui.theme.RiskCriticalBg

@Composable
fun EmergencyContactsScreen(
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF991B1B), Color(0xFFDC2626))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "KONTAK DARURAT KAWASAN IMIP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "IMIP园区紧急电话 • Siaga 24 Jam (PT. TTRI QM-GP)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "Ketuk ikon telepon untuk langsung memanggil nomor darurat.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Hotline Darurat 24 Jam Kawasan IMIP",
                    style = MaterialTheme.typography.titleSmall,
                    color = RiskCritical,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(ImipEmergencyDirectory.hotline24Hour) { group ->
                val groupIcon = when {
                    group.title.contains("Kebakaran", true) -> Icons.Rounded.LocalFireDepartment
                    group.title.contains("Klinik", true) -> Icons.Rounded.LocalHospital
                    group.title.contains("Lalu Lintas", true) -> Icons.Rounded.Traffic
                    else -> Icons.Rounded.LocalGasStation
                }
                EmergencyGroupCard(
                    group = group,
                    icon = groupIcon,
                    isUrgent = true,
                    onDial = { dialPhone(context, it) },
                    onCopy = { name, number ->
                        copyPhone(context, name, number)
                        onCopiedMessage("Nomor $name ($number) disalin.")
                    }
                )
            }

            item {
                Text(
                    text = "Kontak Keselamatan, HSE & Divisi Inspeksi QM-GP",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(ImipEmergencyDirectory.departmentAndDivision) { group ->
                EmergencyGroupCard(
                    group = group,
                    icon = Icons.Rounded.Security,
                    isUrgent = false,
                    onDial = { dialPhone(context, it) },
                    onCopy = { name, number ->
                        copyPhone(context, name, number)
                        onCopiedMessage("Nomor $name ($number) disalin.")
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun EmergencyGroupCard(
    group: EmergencyContactGroup,
    icon: ImageVector,
    isUrgent: Boolean,
    onDial: (String) -> Unit,
    onCopy: (String, String) -> Unit
) {
    val accent = if (isUrgent) RiskCritical else MaterialTheme.colorScheme.primary
    val accentBg = if (isUrgent) RiskCriticalBg else MaterialTheme.colorScheme.primaryContainer

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = group.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentBg
                ) {
                    Text(
                        text = group.badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                group.contacts.forEach { contact ->
                    EmergencyContactRow(
                        contact = contact,
                        isUrgent = isUrgent,
                        onDial = { onDial(contact.phoneDial) },
                        onCopy = { onCopy(contact.name, contact.phoneDisplay) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmergencyContactRow(
    contact: EmergencyContactEntry,
    isUrgent: Boolean,
    onDial: () -> Unit,
    onCopy: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = contact.role,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = contact.note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = contact.phoneDisplay,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isUrgent) RiskCritical else MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onCopy,
                modifier = Modifier.testTag("copy_phone_${contact.phoneDial}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = "Salin nomor ${contact.name}",
                    modifier = Modifier.size(19.dp)
                )
            }
            FilledTonalIconButton(
                onClick = onDial,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isUrgent) RiskCritical else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("dial_phone_${contact.phoneDial}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Telepon ${contact.name}",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun dialPhone(context: Context, digits: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
        context.startActivity(intent)
    }
}

private fun copyPhone(context: Context, label: String, number: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, number))
}
