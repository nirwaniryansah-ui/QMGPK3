package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.K3DocCategory
import com.example.data.K3Document
import com.example.data.UiState
import com.example.data.formatK3ShortDate
import com.example.ui.components.K3EmptyState

@Composable
fun DocumentsScreen(
    documentsState: UiState<List<K3Document>>,
    isAdmin: Boolean,
    isSubmitting: Boolean,
    onSaveDocument: (
        existingDocId: String?,
        docNumber: String,
        title: String,
        category: K3DocCategory,
        version: String,
        summary: String,
        content: String,
        effectiveDate: String,
        referenceUrl: String,
        onDone: (Boolean) -> Unit
    ) -> Unit,
    onDeleteDocument: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf<K3DocCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var readingDoc by remember { mutableStateOf<K3Document?>(null) }
    var editingDoc by remember { mutableStateOf<K3Document?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var deletingDoc by remember { mutableStateOf<K3Document?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
        ) {
            if (isAdmin) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mode Administrator Aktif: Anda dapat menambah, memperbarui, dan menghapus dokumen K3.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari SOP, JSA, nomor dokumen K3...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("doc_search_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Semua") }
                )
                K3DocCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (documentsState) {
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
                            icon = Icons.Rounded.Description,
                            title = "Gagal Memuat Dokumen K3",
                            subtitle = documentsState.message
                        )
                    }
                }
                is UiState.Success -> {
                    val filtered = remember(documentsState.data, selectedCategory, searchQuery) {
                        documentsState.data.filter { doc ->
                            val matchesCat = selectedCategory == null || doc.categoryEnum == selectedCategory
                            val q = searchQuery.trim()
                            val matchesSearch = q.isEmpty() ||
                                doc.title.contains(q, ignoreCase = true) ||
                                doc.docNumber.contains(q, ignoreCase = true) ||
                                doc.summary.contains(q, ignoreCase = true)
                            matchesCat && matchesSearch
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
                                icon = Icons.Rounded.Description,
                                title = if (documentsState.data.isEmpty()) "Pustaka Dokumen K3 Kosong" else "Tidak Ada Dokumen Sesuai Filter",
                                subtitle = if (documentsState.data.isEmpty()) {
                                    if (isAdmin) {
                                        "Tambahkan SOP, Instruksi Kerja, JSA inspeksi slab baja, atau panduan APD untuk seluruh karyawan QM-GP."
                                    } else {
                                        "Dokumen resmi K3 akan tampil di sini setelah diunggah oleh Administrator PT. TTRI."
                                    }
                                } else {
                                    "Coba ubah kategori atau kata kunci pencarian dokumen."
                                },
                                actionLabel = if (isAdmin && documentsState.data.isEmpty()) "Tambah Dokumen K3" else null,
                                onAction = if (isAdmin && documentsState.data.isEmpty()) {
                                    { showCreateSheet = true }
                                } else null
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filtered, key = { it.id.ifBlank { "${it.docNumber}_${it.title}" } }) { doc ->
                                K3DocumentCard(
                                    doc = doc,
                                    isAdmin = isAdmin,
                                    onReadClick = { readingDoc = doc },
                                    onEditClick = { editingDoc = doc },
                                    onDeleteClick = { deletingDoc = doc }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_document_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah dokumen K3"
                )
            }
        }
    }

    readingDoc?.let { doc ->
        DocumentReaderSheet(
            doc = doc,
            isAdmin = isAdmin,
            onDismiss = { readingDoc = null },
            onEditClick = {
                readingDoc = null
                editingDoc = doc
            }
        )
    }

    if (showCreateSheet || editingDoc != null) {
        DocumentEditorSheet(
            existingDoc = editingDoc,
            isSubmitting = isSubmitting,
            onDismiss = {
                showCreateSheet = false
                editingDoc = null
            },
            onSubmit = { docNumber, title, cat, version, summary, content, effectiveDate, refUrl ->
                onSaveDocument(
                    editingDoc?.id,
                    docNumber,
                    title,
                    cat,
                    version,
                    summary,
                    content,
                    effectiveDate,
                    refUrl
                ) { ok ->
                    if (ok) {
                        showCreateSheet = false
                        editingDoc = null
                    }
                }
            }
        )
    }

    deletingDoc?.let { doc ->
        AlertDialog(
            onDismissRequest = { deletingDoc = null },
            title = { Text("Hapus Dokumen K3?") },
            text = { Text("Dokumen \"${doc.docNumber} - ${doc.title}\" akan dihapus untuk semua karyawan.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteDocument(doc.id)
                        deletingDoc = null
                    }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deletingDoc = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun K3DocumentCard(
    doc: K3Document,
    isAdmin: Boolean,
    onReadClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Surface(
        onClick = onReadClick,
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
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${doc.categoryEnum.label.uppercase()} • ${doc.docNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = doc.version,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }

            Text(
                text = doc.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = doc.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Berlaku: ${doc.effectiveDate} • ${formatK3ShortDate(doc.updatedAt)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isAdmin) {
                    Row {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit dokumen",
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentReaderSheet(
    doc: K3Document,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${doc.categoryEnum.label} • ${doc.docNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            Text(
                text = doc.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "${doc.version} • Berlaku ${doc.effectiveDate} • Oleh ${doc.updatedByName}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = doc.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Text(
                text = doc.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            val refUrl = doc.referenceUrl.trim()
            if (refUrl.startsWith("https://") || refUrl.startsWith("http://")) {
                OutlinedButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(refUrl)))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buka Lampiran / Tautan Resmi")
                }
            }

            if (isAdmin) {
                Button(
                    onClick = onEditClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Perbarui Dokumen (Admin)")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentEditorSheet(
    existingDoc: K3Document?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (
        docNumber: String,
        title: String,
        category: K3DocCategory,
        version: String,
        summary: String,
        content: String,
        effectiveDate: String,
        referenceUrl: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var docNumber by remember(existingDoc) { mutableStateOf(existingDoc?.docNumber ?: "SOP-K3-QMGP-") }
    var title by remember(existingDoc) { mutableStateOf(existingDoc?.title ?: "") }
    var category by remember(existingDoc) { mutableStateOf(existingDoc?.categoryEnum ?: K3DocCategory.SOP) }
    var version by remember(existingDoc) { mutableStateOf(existingDoc?.version ?: "Rev. 1.0") }
    var effectiveDate by remember(existingDoc) { mutableStateOf(existingDoc?.effectiveDate ?: "2026-12-19") }
    var summary by remember(existingDoc) { mutableStateOf(existingDoc?.summary ?: "") }
    var content by remember(existingDoc) { mutableStateOf(existingDoc?.content ?: "") }
    var referenceUrl by remember(existingDoc) { mutableStateOf(existingDoc?.referenceUrl ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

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
                Text(
                    text = if (existingDoc == null) "Tambah Dokumen K3" else "Perbarui Dokumen K3",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = docNumber,
                    onValueChange = { docNumber = it.take(60) },
                    label = { Text("Nomor Dokumen") },
                    singleLine = true,
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = version,
                    onValueChange = { version = it.take(20) },
                    label = { Text("Versi") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Text("Kategori Dokumen", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                K3DocCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(140) },
                label = { Text("Judul Dokumen") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = effectiveDate,
                onValueChange = { effectiveDate = it.take(40) },
                label = { Text("Tanggal Berlaku") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it.take(400) },
                label = { Text("Ringkasan Singkat") },
                minLines = 2,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it.take(6000) },
                label = { Text("Isi Panduan / Prosedur Lengkap") },
                minLines = 5,
                maxLines = 10,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = referenceUrl,
                onValueChange = { referenceUrl = it.take(500) },
                label = { Text("Tautan PDF / Drive Resmi (Opsional)") },
                placeholder = { Text("https://...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val cleanUrl = referenceUrl.trim()
                    validationError = when {
                        docNumber.trim().length < 2 -> "Nomor dokumen minimal 2 karakter."
                        title.trim().length < 3 -> "Judul dokumen minimal 3 karakter."
                        summary.trim().length < 5 -> "Ringkasan minimal 5 karakter."
                        content.trim().length < 10 -> "Isi dokumen minimal 10 karakter."
                        cleanUrl.isNotEmpty() && !cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://") ->
                            "Tautan referensi harus diawali https:// atau http://"
                        else -> null
                    }
                    if (validationError == null) {
                        onSubmit(docNumber, title, category, version, summary, content, effectiveDate, cleanUrl)
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_document_btn")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(if (existingDoc == null) "Publikasikan Dokumen" else "Simpan Pembaruan")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
