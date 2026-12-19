package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ConditionStatus
import com.example.data.EmployeeCondition
import com.example.data.HealthStatus
import com.example.data.UiState
import com.example.data.formatK3ShortDate
import com.example.ui.components.ConditionStatusPill
import com.example.ui.components.HealthBadge
import com.example.ui.components.K3EmptyState
import com.example.ui.theme.RiskHigh
import com.example.ui.theme.RiskHighBg
import com.example.ui.theme.RiskLow
import com.example.ui.theme.RiskLowBg

@Composable
fun ConditionsScreen(
    conditionsState: UiState<List<EmployeeCondition>>,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onAddCondition: () -> Unit,
    onUpdateCondition: (reportId: String, newStatus: ConditionStatus, newHealth: HealthStatus, actionTaken: String) -> Unit,
    onDeleteCondition: (reportId: String) -> Unit,
    onForwardCondition: (EmployeeCondition) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedHealthFilter by remember { mutableStateOf<HealthStatus?>(null) }
    var editingReport by remember { mutableStateOf<EmployeeCondition?>(null) }
    var deletingReport by remember { mutableStateOf<EmployeeCondition?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isAdmin) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Rounded.Shield else Icons.Rounded.Share,
                        contentDescription = null,
                        tint = if (isAdmin) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isAdmin) {
                            "Mode Pantau Admin • Menerima seluruh laporan kondisi karyawan QM-GP"
                        } else {
                            "Data otomatis masuk ke panel Admin K3. Tekan Teruskan untuk kirim via WhatsApp."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAdmin) {
                            MaterialTheme.colorScheme.onTertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedHealthFilter == null,
                    onClick = { selectedHealthFilter = null },
                    label = { Text("Semua") }
                )
                HealthStatus.entries.forEach { health ->
                    FilterChip(
                        selected = selectedHealthFilter == health,
                        onClick = {
                            selectedHealthFilter = if (selectedHealthFilter == health) null else health
                        },
                        label = { Text(health.label) }
                    )
                }
            }

            when (conditionsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        K3EmptyState(
                            icon = Icons.Rounded.HealthAndSafety,
                            title = "Gagal Memuat Kondisi Karyawan",
                            subtitle = conditionsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(conditionsState.data, selectedHealthFilter) {
                        conditionsState.data.filter { report ->
                            selectedHealthFilter == null || report.healthStatusEnum == selectedHealthFilter
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            K3EmptyState(
                                icon = Icons.Rounded.HealthAndSafety,
                                title = if (conditionsState.data.isEmpty()) "Belum Ada Laporan Kondisi" else "Tidak Ada Data Sesuai Filter",
                                subtitle = if (conditionsState.data.isEmpty()) {
                                    "Catat kesiapan kerja, tingkat kelelahan, dan kepatuhan APD karyawan di setiap shift."
                                } else {
                                    "Pilih filter status kesehatan lain untuk melihat seluruh laporan."
                                },
                                actionLabel = if (conditionsState.data.isEmpty()) "Laporkan Kondisi" else null,
                                onAction = if (conditionsState.data.isEmpty()) onAddCondition else null
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id.ifBlank { "${it.employeeNik}_${it.createdAt}" } }) { report ->
                                ConditionCard(
                                    report = report,
                                    onUpdateClick = { editingReport = report },
                                    onForwardClick = { onForwardCondition(report) },
                                    onDeleteClick = { deletingReport = report }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddCondition,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_condition_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_condition)
            )
        }
    }

    editingReport?.let { report ->
        ConditionFollowUpDialog(
            report = report,
            isSubmitting = isSubmitting,
            onDismiss = { editingReport = null },
            onSave = { newStatus, newHealth, action ->
                onUpdateCondition(report.id, newStatus, newHealth, action)
                editingReport = null
            }
        )
    }

    deletingReport?.let { report ->
        AlertDialog(
            onDismissRequest = { deletingReport = null },
            title = { Text("Hapus Laporan Kondisi?") },
            text = { Text("Laporan atas nama ${report.employeeName} akan dihapus dari database.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCondition(report.id)
                        deletingReport = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingReport = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ConditionCard(
    report: EmployeeCondition,
    onUpdateClick: () -> Unit,
    onForwardClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HealthBadge(health = report.healthStatusEnum)
                ConditionStatusPill(status = report.statusEnum)
            }

            Column {
                Text(
                    text = report.employeeName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "NIK: ${report.employeeNik}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (report.apdCompliant) RiskLowBg else RiskHighBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (report.apdCompliant) Icons.Rounded.VerifiedUser else Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = if (report.apdCompliant) RiskLow else RiskHigh,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (report.apdCompliant) "APD Lengkap" else "APD Kurang",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (report.apdCompliant) RiskLow else RiskHigh
                        )
                    }
                }
                Text(
                    text = "Kelelahan: ${report.fatigueLevel}/5",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = report.locationZone,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = report.shiftEnum.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatK3ShortDate(report.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (report.symptoms.isNotBlank()) {
                Text(
                    text = "Keluhan: ${report.symptoms}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (report.actionTaken.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tindak lanjut: ${report.actionTaken}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (report.statusEnum != ConditionStatus.SELESAI) {
                    TextButton(onClick = onUpdateClick) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Update Status")
                    }
                } else {
                    Text(
                        text = "Selesai & terverifikasi",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onForwardClick,
                        modifier = Modifier.testTag("condition_forward_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_forward_report),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_item),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConditionFollowUpDialog(
    report: EmployeeCondition,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (ConditionStatus, HealthStatus, String) -> Unit
) {
    var selectedStatus by remember(report.id) {
        mutableStateOf(
            if (report.statusEnum == ConditionStatus.TERCATAT) ConditionStatus.DITINDAKLANJUTI
            else ConditionStatus.SELESAI
        )
    }
    var selectedHealth by remember(report.id) { mutableStateOf(report.healthStatusEnum) }
    var actionTaken by remember(report.id) { mutableStateOf(report.actionTaken) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tindak Lanjut Kondisi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${report.employeeName} (${report.employeeNik})",
                    style = MaterialTheme.typography.titleSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ConditionStatus.DITINDAKLANJUTI, ConditionStatus.SELESAI).forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) }
                        )
                    }
                }
                Text("Status Kesehatan Terbaru", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HealthStatus.entries.forEach { h ->
                        FilterChip(
                            selected = selectedHealth == h,
                            onClick = { selectedHealth = h },
                            label = { Text(h.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = actionTaken,
                    onValueChange = { actionTaken = it.take(500) },
                    label = { Text("Catatan Penanganan / Hasil") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStatus, selectedHealth, actionTaken) },
                enabled = !isSubmitting
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
