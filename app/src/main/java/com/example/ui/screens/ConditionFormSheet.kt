package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HealthStatus
import com.example.data.K3Defaults
import com.example.data.WorkShift
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConditionFormSheet(
    defaultLocation: String,
    defaultName: String,
    defaultNik: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        employeeName: String,
        employeeNik: String,
        locationZone: String,
        shift: WorkShift,
        healthStatus: HealthStatus,
        fatigueLevel: Int,
        apdCompliant: Boolean,
        symptoms: String,
        actionTaken: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var employeeName by remember { mutableStateOf(defaultName) }
    var employeeNik by remember { mutableStateOf(defaultNik) }
    var locationZone by remember { mutableStateOf(defaultLocation.ifBlank { K3Defaults.WORK_LOCATIONS.first() }) }
    var locationExpanded by remember { mutableStateOf(false) }
    var shift by remember { mutableStateOf(WorkShift.SHIFT_1) }
    var healthStatus by remember { mutableStateOf(HealthStatus.FIT_BEKERJA) }
    var fatigue by remember { mutableFloatStateOf(2f) }
    var apdCompliant by remember { mutableStateOf(true) }
    var symptoms by remember { mutableStateOf("") }
    var actionTaken by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val fatigueInt = fatigue.roundToInt().coerceIn(1, 5)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Laporan Kondisi Karyawan",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Divisi QM-GP • Departemen Quality Management",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
            }

            OutlinedTextField(
                value = employeeName,
                onValueChange = { employeeName = it.take(80) },
                label = { Text("Nama Karyawan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("condition_name_input")
            )

            OutlinedTextField(
                value = employeeNik,
                onValueChange = { employeeNik = it.take(30) },
                label = { Text("NIK Karyawan") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("condition_nik_input")
            )

            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = !locationExpanded }
            ) {
                OutlinedTextField(
                    value = locationZone,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Lokasi Kerja Saat Ini") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = locationExpanded,
                    onDismissRequest = { locationExpanded = false }
                ) {
                    K3Defaults.WORK_LOCATIONS.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc) },
                            onClick = {
                                locationZone = loc
                                locationExpanded = false
                            }
                        )
                    }
                }
            }

            Text("Shift Kerja", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkShift.entries.forEach { s ->
                    FilterChip(
                        selected = shift == s,
                        onClick = { shift = s },
                        label = { Text(s.label) }
                    )
                }
            }

            Text("Status Kesehatan & Kesiapan", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HealthStatus.entries.forEach { h ->
                    FilterChip(
                        selected = healthStatus == h,
                        onClick = { healthStatus = h },
                        label = { Text(h.label) }
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Tingkat Kelelahan: $fatigueInt / 5",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Slider(
                            value = fatigue,
                            onValueChange = { fatigue = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kepatuhan APD Lengkap",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Helm, kacamata, sarung tangan, masker/sepatu safety",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = apdCompliant,
                            onCheckedChange = { apdCompliant = it }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it.take(500) },
                label = { Text("Keluhan / Catatan Kondisi (Opsional)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = actionTaken,
                onValueChange = { actionTaken = it.take(500) },
                label = { Text("Tindak Lanjut Awal (Opsional)") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            if (healthStatus != HealthStatus.FIT_BEKERJA || fatigueInt >= 4 || !apdCompliant) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Notifikasi real-time otomatis dikirim ke feed Alert K3 karena kondisi memerlukan perhatian.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (validationError != null) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Button(
                onClick = {
                    validationError = if (employeeName.trim().length < 2) {
                        "Nama karyawan minimal 2 karakter."
                    } else {
                        null
                    }
                    if (validationError == null) {
                        onSubmit(
                            employeeName,
                            employeeNik,
                            locationZone,
                            shift,
                            healthStatus,
                            fatigueInt,
                            apdCompliant,
                            symptoms,
                            actionTaken
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_condition_btn"),
                shape = MaterialTheme.shapes.medium
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Simpan Laporan Kondisi")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
