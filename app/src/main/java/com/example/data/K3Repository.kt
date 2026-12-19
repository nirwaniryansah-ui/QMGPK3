package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class K3Repository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna wajib masuk dengan akun Google sebelum mengakses database K3.")
    }

    fun isCurrentEmailAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(K3Defaults.ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeIsAdmin(userId: String): Flow<Boolean> {
        return db.collection("admins").document(userId)
            .snapshots()
            .map { snapshot -> snapshot.exists() || isCurrentEmailAdmin() }
            .catch { emit(isCurrentEmailAdmin()) }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                logIfActiveUser(error, userId, OperationType.GET, path)
                throw error
            }
    }

    fun observeHazards(userId: String, isAdmin: Boolean = false): Flow<List<HazardReport>> {
        val path = "hazard_reports"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereArrayContains("participantUids", userId)
        }
        return query
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    HazardReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveUser(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeConditions(userId: String, isAdmin: Boolean = false): Flow<List<EmployeeCondition>> {
        val path = "employee_conditions"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereArrayContains("participantUids", userId)
        }
        return query
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    EmployeeCondition::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveUser(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeNotifications(userId: String, isAdmin: Boolean = false): Flow<List<SafetyNotification>> {
        val path = "safety_notifications"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereArrayContains("participantUids", userId)
        }
        return query
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    SafetyNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveUser(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeK3Documents(userId: String): Flow<List<K3Document>> {
        val path = "k3_documents"
        return db.collection(path)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    K3Document::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                logIfActiveUser(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveUserProfile(
        fullName: String,
        employeeNik: String,
        position: String,
        notificationsEnabled: Boolean,
        isExisting: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = fullName.trim().take(80)
            val cleanNik = employeeNik.trim().take(30)
            val cleanPos = position.trim().take(60)
            require(cleanName.length >= 2) { "Nama lengkap minimal 2 karakter." }
            require(cleanNik.length >= 2) { "NIK karyawan minimal 2 karakter." }
            require(cleanPos.length >= 2) { "Jabatan minimal 2 karakter." }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            if (isExisting) {
                docRef.update(
                    mapOf(
                        "fullName" to cleanName,
                        "employeeNik" to cleanNik,
                        "division" to K3Defaults.DIVISION,
                        "department" to K3Defaults.DEPARTMENT,
                        "company" to K3Defaults.COMPANY,
                        "position" to cleanPos,
                        "notificationsEnabled" to notificationsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "fullName" to cleanName,
                        "employeeNik" to cleanNik,
                        "division" to K3Defaults.DIVISION,
                        "department" to K3Defaults.DEPARTMENT,
                        "company" to K3Defaults.COMPANY,
                        "position" to cleanPos,
                        "notificationsEnabled" to notificationsEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveK3Document(
        existingDocId: String?,
        docNumber: String,
        title: String,
        category: K3DocCategory,
        version: String,
        summary: String,
        content: String,
        effectiveDate: String,
        referenceUrl: String,
        updatedByName: String
    ): Result<Unit> {
        var docPath = "k3_documents"
        return try {
            val uid = requireUserId()
            val cleanNumber = docNumber.trim().take(60)
            val cleanTitle = title.trim().take(140)
            val cleanVersion = version.trim().take(20)
            val cleanSummary = summary.trim().take(400)
            val cleanContent = content.trim().take(6000)
            val cleanDate = effectiveDate.trim().take(40)
            val cleanUrl = referenceUrl.trim().take(500)
            val cleanAuthor = updatedByName.trim().ifBlank { "Administrator K3" }.take(80)

            require(cleanNumber.length >= 2) { "Nomor dokumen minimal 2 karakter." }
            require(cleanTitle.length >= 3) { "Judul dokumen minimal 3 karakter." }
            require(cleanVersion.isNotEmpty()) { "Versi dokumen wajib diisi." }
            require(cleanSummary.length >= 5) { "Ringkasan minimal 5 karakter." }
            require(cleanContent.length >= 10) { "Isi dokumen minimal 10 karakter." }
            require(cleanDate.length >= 4) { "Tanggal berlaku wajib diisi." }
            if (cleanUrl.isNotEmpty()) {
                require(cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://")) {
                    "Tautan referensi harus diawali https:// atau http://"
                }
            }

            if (existingDocId.isNullOrBlank()) {
                val docRef = db.collection("k3_documents").document()
                docPath = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "docNumber" to cleanNumber,
                    "title" to cleanTitle,
                    "category" to category.name,
                    "version" to cleanVersion,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "effectiveDate" to cleanDate,
                    "updatedByUid" to uid,
                    "updatedByName" to cleanAuthor,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanUrl.isNotEmpty()) {
                    payload["referenceUrl"] = cleanUrl
                }
                docRef.set(payload).await()
            } else {
                val docRef = db.collection("k3_documents").document(existingDocId)
                docPath = docRef.path
                val payload = mutableMapOf<String, Any>(
                    "docNumber" to cleanNumber,
                    "title" to cleanTitle,
                    "category" to category.name,
                    "version" to cleanVersion,
                    "summary" to cleanSummary,
                    "content" to cleanContent,
                    "effectiveDate" to cleanDate,
                    "referenceUrl" to cleanUrl,
                    "updatedByUid" to uid,
                    "updatedByName" to cleanAuthor,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (existingDocId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun deleteK3Document(docId: String): Result<Unit> {
        val docPath = "k3_documents/$docId"
        return try {
            requireUserId()
            require(docId.isNotBlank()) { "ID dokumen tidak valid." }
            db.collection("k3_documents").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createHazardReport(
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
        hasPhotoEvidence: Boolean
    ): Result<HazardReport> {
        var docPath = "hazard_reports"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanSpot = specificSpot.trim().take(120)
            val cleanDesc = description.trim().take(1000)
            val cleanControl = controlMeasure.trim().take(600)
            val cleanReporter = reporterName.trim().ifBlank { "Petugas QM-GP" }.take(80)
            val cleanNik = reporterNik.trim().ifBlank { "TTRI-QM" }.take(30)
            val cleanLoc = locationZone.trim().take(100)
            val l = likelihood.coerceIn(1, 5)
            val s = severity.coerceIn(1, 5)
            val riskScore = l * s
            val riskLevel = RiskLevel.fromScore(l, s)

            require(cleanTitle.length >= 3) { "Judul bahaya minimal 3 karakter." }
            require(cleanSpot.length >= 2) { "Titik lokasi spesifik minimal 2 karakter." }
            require(cleanDesc.length >= 5) { "Deskripsi bahaya minimal 5 karakter." }
            require(cleanLoc.length >= 2) { "Zona lokasi kerja wajib dipilih." }

            val hazardRef = db.collection("hazard_reports").document()
            val notifRef = db.collection("safety_notifications").document()
            docPath = hazardRef.path

            val batch = db.batch()
            batch.set(
                hazardRef,
                mapOf(
                    "userId" to uid,
                    "participantUids" to listOf(uid),
                    "reporterName" to cleanReporter,
                    "reporterNik" to cleanNik,
                    "division" to K3Defaults.DIVISION,
                    "department" to K3Defaults.DEPARTMENT,
                    "locationZone" to cleanLoc,
                    "specificSpot" to cleanSpot,
                    "hazardCategory" to category.name,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "likelihoodScore" to l.toLong(),
                    "severityScore" to s.toLong(),
                    "riskScore" to riskScore.toLong(),
                    "riskLevel" to riskLevel.name,
                    "controlMeasure" to cleanControl,
                    "status" to HazardStatus.TERBUKA.name,
                    "hasPhotoEvidence" to hasPhotoEvidence,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val notifSeverity = when (riskLevel) {
                RiskLevel.KRITIS -> NotificationSeverity.KRITIS
                RiskLevel.TINGGI -> NotificationSeverity.PERINGATAN
                else -> NotificationSeverity.INFO
            }
            val notifTitle = "Bahaya ${riskLevel.label}: $cleanTitle".take(120)
            val notifMsg = "Zona: $cleanLoc ($cleanSpot). Skor risiko $riskScore (${category.label}) • Pelapor: $cleanReporter.".take(400)
            batch.set(
                notifRef,
                mapOf(
                    "userId" to uid,
                    "participantUids" to listOf(uid),
                    "sourceType" to NotificationSourceType.BAHAYA.name,
                    "sourceId" to hazardRef.id,
                    "severity" to notifSeverity.name,
                    "title" to notifTitle,
                    "message" to notifMsg,
                    "locationZone" to cleanLoc,
                    "division" to K3Defaults.DIVISION,
                    "department" to K3Defaults.DEPARTMENT,
                    "readFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            val now = Timestamp.now()
            Result.success(
                HazardReport(
                    id = hazardRef.id,
                    userId = uid,
                    participantUids = listOf(uid),
                    reporterName = cleanReporter,
                    reporterNik = cleanNik,
                    division = K3Defaults.DIVISION,
                    department = K3Defaults.DEPARTMENT,
                    locationZone = cleanLoc,
                    specificSpot = cleanSpot,
                    hazardCategory = category.name,
                    title = cleanTitle,
                    description = cleanDesc,
                    likelihoodScore = l.toLong(),
                    severityScore = s.toLong(),
                    riskScore = riskScore.toLong(),
                    riskLevel = riskLevel.name,
                    controlMeasure = cleanControl,
                    status = HazardStatus.TERBUKA.name,
                    hasPhotoEvidence = hasPhotoEvidence,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateHazardStatus(
        hazardId: String,
        newStatus: HazardStatus,
        controlMeasure: String
    ): Result<Unit> {
        var docPath = "hazard_reports/$hazardId"
        return try {
            requireUserId()
            require(hazardId.isNotBlank()) { "ID laporan tidak valid." }
            val docRef = db.collection("hazard_reports").document(hazardId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "status" to newStatus.name,
                    "controlMeasure" to controlMeasure.trim().take(600),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHazardReport(hazardId: String): Result<Unit> {
        val docPath = "hazard_reports/$hazardId"
        return try {
            requireUserId()
            require(hazardId.isNotBlank()) { "ID laporan tidak valid." }
            db.collection("hazard_reports").document(hazardId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createEmployeeCondition(
        employeeName: String,
        employeeNik: String,
        locationZone: String,
        shift: WorkShift,
        healthStatus: HealthStatus,
        fatigueLevel: Int,
        apdCompliant: Boolean,
        symptoms: String,
        actionTaken: String
    ): Result<EmployeeCondition> {
        var docPath = "employee_conditions"
        return try {
            val uid = requireUserId()
            val cleanName = employeeName.trim().take(80)
            val cleanNik = employeeNik.trim().ifBlank { "TTRI-QM" }.take(30)
            val cleanLoc = locationZone.trim().take(100)
            val cleanSymptoms = symptoms.trim().take(500)
            val cleanAction = actionTaken.trim().take(500)
            val fatigue = fatigueLevel.coerceIn(1, 5)

            require(cleanName.length >= 2) { "Nama karyawan minimal 2 karakter." }
            require(cleanLoc.length >= 2) { "Zona lokasi kerja wajib dipilih." }

            val reportRef = db.collection("employee_conditions").document()
            docPath = reportRef.path
            val batch = db.batch()
            batch.set(
                reportRef,
                mapOf(
                    "userId" to uid,
                    "participantUids" to listOf(uid),
                    "employeeName" to cleanName,
                    "employeeNik" to cleanNik,
                    "division" to K3Defaults.DIVISION,
                    "department" to K3Defaults.DEPARTMENT,
                    "locationZone" to cleanLoc,
                    "shift" to shift.name,
                    "healthStatus" to healthStatus.name,
                    "fatigueLevel" to fatigue.toLong(),
                    "apdCompliant" to apdCompliant,
                    "symptoms" to cleanSymptoms,
                    "actionTaken" to cleanAction,
                    "status" to ConditionStatus.TERCATAT.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            val shouldNotify = healthStatus != HealthStatus.FIT_BEKERJA || fatigue >= 4 || !apdCompliant
            if (shouldNotify) {
                val notifRef = db.collection("safety_notifications").document()
                val severity = when {
                    healthStatus == HealthStatus.INSIDEN_MEDIS || healthStatus == HealthStatus.TIDAK_FIT -> NotificationSeverity.KRITIS
                    !apdCompliant || fatigue >= 4 || healthStatus == HealthStatus.PERLU_PERHATIAN -> NotificationSeverity.PERINGATAN
                    else -> NotificationSeverity.INFO
                }
                val apdNote = if (!apdCompliant) " • APD tidak lengkap" else ""
                val title = "Kondisi ${healthStatus.label}: $cleanName".take(120)
                val msg = "Zona: $cleanLoc • Kelelahan $fatigue/5$apdNote.".take(400)
                batch.set(
                    notifRef,
                    mapOf(
                        "userId" to uid,
                        "participantUids" to listOf(uid),
                        "sourceType" to NotificationSourceType.KONDISI_KARYAWAN.name,
                        "sourceId" to reportRef.id,
                        "severity" to severity.name,
                        "title" to title,
                        "message" to msg,
                        "locationZone" to cleanLoc,
                        "division" to K3Defaults.DIVISION,
                        "department" to K3Defaults.DEPARTMENT,
                        "readFlag" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            val now = Timestamp.now()
            Result.success(
                EmployeeCondition(
                    id = reportRef.id,
                    userId = uid,
                    participantUids = listOf(uid),
                    employeeName = cleanName,
                    employeeNik = cleanNik,
                    division = K3Defaults.DIVISION,
                    department = K3Defaults.DEPARTMENT,
                    locationZone = cleanLoc,
                    shift = shift.name,
                    healthStatus = healthStatus.name,
                    fatigueLevel = fatigue.toLong(),
                    apdCompliant = apdCompliant,
                    symptoms = cleanSymptoms,
                    actionTaken = cleanAction,
                    status = ConditionStatus.TERCATAT.name,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateConditionStatus(
        reportId: String,
        newStatus: ConditionStatus,
        newHealthStatus: HealthStatus,
        actionTaken: String
    ): Result<Unit> {
        val docPath = "employee_conditions/$reportId"
        return try {
            requireUserId()
            require(reportId.isNotBlank()) { "ID laporan tidak valid." }
            db.collection("employee_conditions").document(reportId).update(
                mapOf(
                    "status" to newStatus.name,
                    "healthStatus" to newHealthStatus.name,
                    "actionTaken" to actionTaken.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEmployeeCondition(reportId: String): Result<Unit> {
        val docPath = "employee_conditions/$reportId"
        return try {
            requireUserId()
            require(reportId.isNotBlank()) { "ID laporan tidak valid." }
            db.collection("employee_conditions").document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        val docPath = "safety_notifications/$notificationId"
        return try {
            requireUserId()
            require(notificationId.isNotBlank()) { "ID notifikasi tidak valid." }
            db.collection("safety_notifications").document(notificationId).update(
                mapOf(
                    "readFlag" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(unreadIds: List<String>): Result<Unit> {
        return try {
            requireUserId()
            if (unreadIds.isEmpty()) return Result.success(Unit)
            val batch = db.batch()
            unreadIds.take(400).forEach { id ->
                val ref = db.collection("safety_notifications").document(id)
                batch.update(
                    ref,
                    mapOf(
                        "readFlag" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "safety_notifications")
            Result.failure(e)
        }
    }

    private fun logIfActiveUser(
        error: Throwable,
        expectedUid: String,
        operationType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: error
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
