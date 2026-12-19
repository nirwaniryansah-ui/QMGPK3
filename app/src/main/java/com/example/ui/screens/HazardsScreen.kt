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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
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
import com.example.data.HazardReport
import com.example.data.HazardStatus
import com.example.data.UiState
import com.example.data.formatK3ShortDate
import com.example.ui.components.K3EmptyState
import com.example.ui.components.RiskBadge
import com.example.ui.components.StatusPill

@Composable
fun HazardsScreen(
    hazardsState: UiState<List<HazardReport>>,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onAddHazard: () -> Unit,
    onUpdateStatus: (hazardId: String, newStatus: HazardStatus, controlMeasure: String) -> Unit,
    onDeleteHazard: (hazardId: String) -> Unit,
    onForwardHazard: (HazardReport) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStatusFilter by remember { mutableStateOf<HazardStatus?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var editingHazard by remember { mutableStateOf<HazardReport?>(null) }
    var deletingHazard by remember { mutableStateOf<HazardReport?>(null) }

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
                            "Mode Pantau Admin • Menerima seluruh laporan divisi QM-GP secara real-time"
                        } else {
                            "Laporan otomatis masuk ke panel Admin K3. Tekan Teruskan untuk kirim via WhatsApp."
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

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari bahaya, lokasi, atau kategori...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("hazard_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStatusFilter == null,
                    onClick = { selectedStatusFilter = null },
                    label = { Text("Semua") },
                    modifier = Modifier.testTag("hazard_filter_all")
                )
                HazardStatus.entries.forEach { status ->
                    FilterChip(
                        selected = selectedStatusFilter == status,
                        onClick = {
                            selectedStatusFilter = if (selectedStatusFilter == status) null else status
                        },
                        label = { Text(status.label) },
                        modifier = Modifier.testTag("hazard_filter_${status.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (hazardsState) {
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
                            icon = Icons.Rounded.WarningAmber,
                            title = "Gagal Memuat Laporan",
                            subtitle = hazardsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(hazardsState.data, selectedStatusFilter, searchQuery) {
                        hazardsState.data.filter { report ->
                            val matchesStatus = selectedStatusFilter == null || report.statusEnum == selectedStatusFilter
                            val q = searchQuery.trim()
                            val matchesSearch = q.isEmpty() ||
                                report.title.contains(q, ignoreCase = true) ||
                                report.locationZone.contains(q, ignoreCase = true) ||
                                report.specificSpot.contains(q, ignoreCase = true) ||
                                report.categoryEnum.label.contains(q, ignoreCase = true)
                            matchesStatus && matchesSearch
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
                                icon = Icons.Rounded.WarningAmber,
                                title = if (hazardsState.data.isEmpty()) "Belum Ada Temuan Bahaya" else "Tidak Ada Hasil Filter",
                                subtitle = if (hazardsState.data.isEmpty()) {
                                    "Laporkan potensi bahaya di area kerja QM-GP agar segera dimitigasi bersama."
                                } else {
                                    "Coba ubah filter status atau kata kunci pencarian Anda."
                                },
                                actionLabel = if (hazardsState.data.isEmpty()) "Laporkan Bahaya" else null,
                                onAction = if (hazardsState.data.isEmpty()) onAddHazard else null
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id.ifBlank { "${it.title}_${it.createdAt}" } }) { report ->
                                HazardReportCard(
                                    report = report,
                                    showReporter = isAdmin,
                                    onUpdateClick = { editingHazard = report },
                                    onForwardClick = { onForwardHazard(report) },
                                    onDeleteClick = { deletingHazard = report }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddHazard,
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_hazard_fab")
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_hazard)
            )
        }
    }

    editingHazard?.let { report ->
        HazardStatusUpdateDialog(
            report = report,
            isSubmitting = isSubmitting,
            onDismiss = { editingHazard = null },
            onSave = { newStatus, control ->
                onUpdateStatus(report.id, newStatus, control)
                editingHazard = null
            }
        )
    }

    deletingHazard?.let { report ->
        AlertDialog(
            onDismissRequest = { deletingHazard = null },
            title = { Text("Hapus Laporan Bahaya?") },
            text = { Text("Laporan \"${report.title}\" akan dihapus permanen dari database QM-GP.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteHazard(report.id)
                        deletingHazard = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingHazard = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun HazardReportCard(
    report: HazardReport,
    showReporter: Boolean,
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
                RiskBadge(level = report.riskLevelEnum, score = report.riskScore.toInt())
                StatusPill(status = report.statusEnum)
            }

            Text(
                text = report.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = report.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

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
                    text = "${report.locationZone} • ${report.specificSpot}",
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = report.categoryEnum.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (report.hasPhotoEvidence) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Memiliki bukti foto",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = formatK3ShortDate(report.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (showReporter && report.reporterName.isNotBlank()) {
                Text(
                    text = "Pelapor: ${report.reporterName} (${report.reporterNik})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (report.controlMeasure.isNotBlank()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mitigasi: ${report.controlMeasure}",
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
                if (report.statusEnum != HazardStatus.SELESAI) {
                    TextButton(
                        onClick = onUpdateClick,
                        modifier = Modifier.testTag("hazard_update_status_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tindak Lanjut")
                    }
                } else {
                    Text(
                        text = "Mitigasi selesai & terkunci",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onForwardClick,
                        modifier = Modifier.testTag("hazard_forward_btn")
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
private fun HazardStatusUpdateDialog(
    report: HazardReport,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (HazardStatus, String) -> Unit
) {
    var selectedStatus by remember(report.id) {
        mutableStateOf(
            if (report.statusEnum == HazardStatus.TERBUKA) HazardStatus.DALAM_PENANGANAN
            else HazardStatus.SELESAI
        )
    }
    var controlMeasure by remember(report.id) { mutableStateOf(report.controlMeasure) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Perbarui Status Mitigasi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(HazardStatus.DALAM_PENANGANAN, HazardStatus.SELESAI).forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = controlMeasure,
                    onValueChange = { controlMeasure = it.take(600) },
                    label = { Text("Tindakan Pengendalian / Hasil") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                if (selectedStatus == HazardStatus.SELESAI) {
                    Text(
                        text = "Catatan: Laporan yang ditandai Selesai akan dikunci sebagai arsip audit K3.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedStatus, controlMeasure) },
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
