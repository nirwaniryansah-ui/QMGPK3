package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnalyticsSummary
import com.example.data.ConditionStatus
import com.example.data.EmployeeCondition
import com.example.data.HazardCategory
import com.example.data.HazardReport
import com.example.data.HazardStatus
import com.example.data.HealthStatus
import com.example.data.K3DocCategory
import com.example.data.K3Document
import com.example.data.K3Repository
import com.example.data.RiskLevel
import com.example.data.SafetyNotification
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WorkShift
import com.example.util.ForwardReportPayload
import com.example.util.ReportShareHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class K3Tab(val label: String) {
    ANALYTICS("Analitik"),
    HAZARDS("Bahaya"),
    CONDITIONS("Kondisi"),
    DOCUMENTS("Dokumen"),
    EMERGENCY("Darurat")
}

enum class K3OverlayScreen {
    NONE,
    ALERTS,
    PROFILE
}

class K3ViewModel(
    private val repository: K3Repository,
    val currentUserId: String
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(K3Tab.ANALYTICS)
    val selectedTab: StateFlow<K3Tab> = _selectedTab.asStateFlow()

    private val _overlayScreen = MutableStateFlow(K3OverlayScreen.NONE)
    val overlayScreen: StateFlow<K3OverlayScreen> = _overlayScreen.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _pendingForwardPayload = MutableStateFlow<ForwardReportPayload?>(null)
    val pendingForwardPayload: StateFlow<ForwardReportPayload?> = _pendingForwardPayload.asStateFlow()

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin(currentUserId)
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = repository.isCurrentEmailAdmin()
        )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toUiStateFlow("Gagal memuat profil karyawan")

    @OptIn(ExperimentalCoroutinesApi::class)
    val hazardsState: StateFlow<UiState<List<HazardReport>>> =
        isAdmin.flatMapLatest { admin ->
            repository.observeHazards(currentUserId, isAdmin = admin)
        }.toUiStateFlow("Gagal memuat data sumber bahaya")

    @OptIn(ExperimentalCoroutinesApi::class)
    val conditionsState: StateFlow<UiState<List<EmployeeCondition>>> =
        isAdmin.flatMapLatest { admin ->
            repository.observeConditions(currentUserId, isAdmin = admin)
        }.toUiStateFlow("Gagal memuat laporan kondisi karyawan")

    @OptIn(ExperimentalCoroutinesApi::class)
    val notificationsState: StateFlow<UiState<List<SafetyNotification>>> =
        isAdmin.flatMapLatest { admin ->
            repository.observeNotifications(currentUserId, isAdmin = admin)
        }.toUiStateFlow("Gagal memuat notifikasi real-time")

    val documentsState: StateFlow<UiState<List<K3Document>>> =
        repository.observeK3Documents(currentUserId)
            .toUiStateFlow("Gagal memuat pustaka dokumen K3")

    val unreadAlertCount: StateFlow<Int> = notificationsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.count { !it.readFlag }
                else -> 0
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = 0
        )

    val analyticsState: StateFlow<AnalyticsSummary> = combine(
        hazardsState,
        conditionsState
    ) { hazardsUi, conditionsUi ->
        val hazards = (hazardsUi as? UiState.Success)?.data.orEmpty()
        val conditions = (conditionsUi as? UiState.Success)?.data.orEmpty()
        computeAnalytics(hazards, conditions)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = AnalyticsSummary()
    )

    fun selectTab(tab: K3Tab) {
        _overlayScreen.value = K3OverlayScreen.NONE
        _selectedTab.value = tab
    }

    fun openOverlay(screen: K3OverlayScreen) {
        _overlayScreen.value = screen
    }

    fun closeOverlay() {
        _overlayScreen.value = K3OverlayScreen.NONE
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun consumeFeedback() {
        _feedbackMessage.value = null
    }

    fun openForwardSheet(payload: ForwardReportPayload) {
        _pendingForwardPayload.value = payload
    }

    fun dismissForwardSheet() {
        _pendingForwardPayload.value = null
    }

    fun saveProfile(
        fullName: String,
        employeeNik: String,
        position: String,
        notificationsEnabled: Boolean,
        isExisting: Boolean,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.saveUserProfile(
                fullName = fullName,
                employeeNik = employeeNik,
                position = position,
                notificationsEnabled = notificationsEnabled,
                isExisting = isExisting
            )
            _isSubmitting.value = false
            result.onSuccess {
                _feedbackMessage.value = "Profil divisi QM-GP tersimpan ke database."
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menyimpan profil."
                onComplete(false)
            }
        }
    }

    fun saveDocument(
        existingDocId: String?,
        docNumber: String,
        title: String,
        category: K3DocCategory,
        version: String,
        summary: String,
        content: String,
        effectiveDate: String,
        referenceUrl: String,
        updatedByName: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.saveK3Document(
                existingDocId = existingDocId,
                docNumber = docNumber,
                title = title,
                category = category,
                version = version,
                summary = summary,
                content = content,
                effectiveDate = effectiveDate,
                referenceUrl = referenceUrl,
                updatedByName = updatedByName
            )
            _isSubmitting.value = false
            result.onSuccess {
                _feedbackMessage.value = if (existingDocId.isNullOrBlank()) {
                    "Dokumen K3 berhasil dipublikasikan."
                } else {
                    "Dokumen K3 berhasil diperbarui."
                }
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menyimpan dokumen (khusus Administrator)."
                onComplete(false)
            }
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            val result = repository.deleteK3Document(docId)
            result.onSuccess {
                _feedbackMessage.value = "Dokumen K3 dihapus."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menghapus dokumen."
            }
        }
    }

    fun submitHazard(
        reporterName: String,
        reporterNik: String,
        locationZone: String,
        specificSpot: String,
        category: HazardCategory,
        title: String,
        description: String,
        likelihood: Int,
        severity: Int,
        controlMeasure: String,
        hasPhotoEvidence: Boolean,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createHazardReport(
                reporterName = reporterName,
                reporterNik = reporterNik,
                locationZone = locationZone,
                specificSpot = specificSpot,
                category = category,
                title = title,
                description = description,
                likelihood = likelihood,
                severity = severity,
                controlMeasure = controlMeasure,
                hasPhotoEvidence = hasPhotoEvidence
            )
            _isSubmitting.value = false
            result.onSuccess { created ->
                _feedbackMessage.value = "Laporan bahaya tersimpan & masuk ke panel Admin."
                _pendingForwardPayload.value = ReportShareHelper.hazardPayload(
                    report = created,
                    wasJustSubmitted = true
                )
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal mengirim laporan bahaya."
                onComplete(false)
            }
        }
    }

    fun updateHazardStatus(
        hazardId: String,
        newStatus: HazardStatus,
        controlMeasure: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateHazardStatus(hazardId, newStatus, controlMeasure)
            _isSubmitting.value = false
            result.onSuccess {
                _feedbackMessage.value = "Status bahaya diperbarui ke ${newStatus.label}."
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal memperbarui status."
                onComplete(false)
            }
        }
    }

    fun deleteHazard(hazardId: String) {
        viewModelScope.launch {
            val result = repository.deleteHazardReport(hazardId)
            result.onSuccess {
                _feedbackMessage.value = "Laporan bahaya dihapus."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menghapus laporan."
            }
        }
    }

    fun submitCondition(
        employeeName: String,
        employeeNik: String,
        locationZone: String,
        shift: WorkShift,
        healthStatus: HealthStatus,
        fatigueLevel: Int,
        apdCompliant: Boolean,
        symptoms: String,
        actionTaken: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createEmployeeCondition(
                employeeName = employeeName,
                employeeNik = employeeNik,
                locationZone = locationZone,
                shift = shift,
                healthStatus = healthStatus,
                fatigueLevel = fatigueLevel,
                apdCompliant = apdCompliant,
                symptoms = symptoms,
                actionTaken = actionTaken
            )
            _isSubmitting.value = false
            result.onSuccess { created ->
                _feedbackMessage.value = "Kondisi karyawan tersimpan & masuk ke panel Admin."
                _pendingForwardPayload.value = ReportShareHelper.conditionPayload(
                    report = created,
                    wasJustSubmitted = true
                )
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menyimpan laporan kondisi."
                onComplete(false)
            }
        }
    }

    fun updateConditionStatus(
        reportId: String,
        newStatus: ConditionStatus,
        newHealthStatus: HealthStatus,
        actionTaken: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateConditionStatus(
                reportId = reportId,
                newStatus = newStatus,
                newHealthStatus = newHealthStatus,
                actionTaken = actionTaken
            )
            _isSubmitting.value = false
            result.onSuccess {
                _feedbackMessage.value = "Tindak lanjut kondisi diperbarui."
                onComplete(true)
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal memperbarui kondisi."
                onComplete(false)
            }
        }
    }

    fun deleteCondition(reportId: String) {
        viewModelScope.launch {
            val result = repository.deleteEmployeeCondition(reportId)
            result.onSuccess {
                _feedbackMessage.value = "Laporan kondisi dihapus."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menghapus laporan."
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            val result = repository.markNotificationRead(notificationId)
            result.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal menandai notifikasi."
            }
        }
    }

    fun markAllNotificationsRead(notifications: List<SafetyNotification>) {
        val unreadIds = notifications.filter { !it.readFlag && it.id.isNotBlank() }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            val result = repository.markAllNotificationsRead(unreadIds)
            result.onSuccess {
                _feedbackMessage.value = "Semua notifikasi ditandai sudah dibaca."
            }.onFailure { err ->
                _feedbackMessage.value = err.message ?: "Gagal memperbarui notifikasi."
            }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackMessage: String): StateFlow<UiState<T>> {
        return map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    private fun computeAnalytics(
        hazards: List<HazardReport>,
        conditions: List<EmployeeCondition>
    ): AnalyticsSummary {
        val openCount = hazards.count { it.statusEnum == HazardStatus.TERBUKA }
        val inProgressCount = hazards.count { it.statusEnum == HazardStatus.DALAM_PENANGANAN }
        val resolvedCount = hazards.count { it.statusEnum == HazardStatus.SELESAI }
        val criticalHighCount = hazards.count {
            it.statusEnum != HazardStatus.SELESAI &&
                (it.riskLevelEnum == RiskLevel.KRITIS || it.riskLevelEnum == RiskLevel.TINGGI)
        }

        val byCategory = HazardCategory.entries.associateWith { cat ->
            hazards.count { it.categoryEnum == cat }
        }

        val byLocation = hazards
            .groupingBy { it.locationZone.ifBlank { "Tidak ditentukan" } }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        val matrixCounts = mutableMapOf<Pair<Int, Int>, Int>()
        hazards.forEach { report ->
            val key = report.likelihoodScore.toInt().coerceIn(1, 5) to
                report.severityScore.toInt().coerceIn(1, 5)
            matrixCounts[key] = (matrixCounts[key] ?: 0) + 1
        }

        val fitCount = conditions.count { it.healthStatusEnum == HealthStatus.FIT_BEKERJA }
        val attentionCount = conditions.count { it.healthStatusEnum == HealthStatus.PERLU_PERHATIAN }
        val unfitCount = conditions.count { it.healthStatusEnum == HealthStatus.TIDAK_FIT }
        val incidentCount = conditions.count { it.healthStatusEnum == HealthStatus.INSIDEN_MEDIS }

        val apdCompliantCount = conditions.count { it.apdCompliant }
        val apdPercent = if (conditions.isEmpty()) 100 else (apdCompliantCount * 100) / conditions.size
        val avgFatigue = if (conditions.isEmpty()) 0f else conditions.map { it.fatigueLevel.toFloat() }.average().toFloat()

        val penalty = (openCount * 4) + (criticalHighCount * 10) + (unfitCount * 8) + (incidentCount * 14) + ((100 - apdPercent) / 5)
        val readiness = (100 - penalty).coerceIn(15, 100)

        return AnalyticsSummary(
            totalHazards = hazards.size,
            openHazards = openCount,
            inProgressHazards = inProgressCount,
            resolvedHazards = resolvedCount,
            criticalHighHazards = criticalHighCount,
            hazardByCategory = byCategory,
            hazardByLocation = byLocation,
            riskMatrixCounts = matrixCounts,
            totalConditions = conditions.size,
            fitCount = fitCount,
            attentionCount = attentionCount,
            unfitCount = unfitCount,
            incidentCount = incidentCount,
            apdCompliancePercent = apdPercent,
            averageFatigue = avgFatigue,
            readinessScore = readiness
        )
    }

    private companion object {
        const val TAG = "K3ViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
