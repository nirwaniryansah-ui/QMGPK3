package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import com.example.data.HazardCategory
import com.example.data.K3Defaults
import com.example.data.RiskLevel
import com.example.ui.components.RiskBadge
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HazardFormSheet(
    defaultLocation: String,
    reporterName: String,
    reporterNik: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        locationZone: String,
        specificSpot: String,
        category: HazardCategory,
        title: String,
        description: String,
        likelihood: Int,
        severity: Int,
        controlMeasure: String,
        hasPhotoEvidence: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var locationZone by remember { mutableStateOf(defaultLocation.ifBlank { K3Defaults.WORK_LOCATIONS.first() }) }
    var locationExpanded by remember { mutableStateOf(false) }
    var specificSpot by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(HazardCategory.FISIK) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var controlMeasure by remember { mutableStateOf("") }
    var likelihood by remember { mutableFloatStateOf(3f) }
    var severity by remember { mutableFloatStateOf(3f) }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> selectedPhotoUri = uri }
    )

    val lInt = likelihood.roundToInt().coerceIn(1, 5)
    val sInt = severity.roundToInt().coerceIn(1, 5)
    val riskScore = lInt * sInt
    val riskLevel = RiskLevel.fromScore(lInt, sInt)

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
                        text = "Identifikasi Sumber Bahaya",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pelapor: $reporterName ($reporterNik) • QM-GP",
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

            ExposedDropdownMenuBox(
                expanded = locationExpanded,
                onExpandedChange = { locationExpanded = !locationExpanded }
            ) {
                OutlinedTextField(
                    value = locationZone,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Zona Lokasi Kerja") },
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

            OutlinedTextField(
                value = specificSpot,
                onValueChange = { specificSpot = it.take(120) },
                label = { Text("Titik Spesifik (mis. Meja Uji #2, Panel Listrik)") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hazard_spot_input")
            )

            Text(
                text = "Kategori Bahaya",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HazardCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(120) },
                label = { Text("Judul Sumber Bahaya") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hazard_title_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it.take(1000) },
                label = { Text("Deskripsi Potensi Bahaya & Dampak") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hazard_desc_input")
            )

            // Live 5x5 Risk Assessment Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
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
                        Text(
                            text = "Penilaian Risiko (L × S)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        RiskBadge(level = riskLevel, score = riskScore)
                    }
                    Column {
                        Text(
                            text = "Kemungkinan (Likelihood): $lInt / 5",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = likelihood,
                            onValueChange = { likelihood = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                    }
                    Column {
                        Text(
                            text = "Keparahan (Severity): $sInt / 5",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Slider(
                            value = severity,
                            onValueChange = { severity = it },
                            valueRange = 1f..5f,
                            steps = 3
                        )
                    }
                }
            }

            OutlinedTextField(
                value = controlMeasure,
                onValueChange = { controlMeasure = it.take(600) },
                label = { Text("Rekomendasi Tindakan Pengendalian") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hazard_photo_picker_btn"),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(
                    imageVector = if (selectedPhotoUri != null) Icons.Rounded.CheckCircle else Icons.Rounded.AddAPhoto,
                    contentDescription = stringResource(R.string.cd_pick_photo),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (selectedPhotoUri != null) "Bukti Foto Terlampir" else "Lampirkan Bukti Foto (Opsional)"
                )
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
                    validationError = when {
                        specificSpot.trim().length < 2 -> "Titik lokasi spesifik minimal 2 karakter."
                        title.trim().length < 3 -> "Judul sumber bahaya minimal 3 karakter."
                        description.trim().length < 5 -> "Deskripsi potensi bahaya minimal 5 karakter."
                        else -> null
                    }
                    if (validationError == null) {
                        onSubmit(
                            locationZone,
                            specificSpot,
                            category,
                            title,
                            description,
                            lInt,
                            sInt,
                            controlMeasure,
                            selectedPhotoUri != null
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_hazard_btn"),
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
                Text("Kirim Laporan & Notifikasi")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
