package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Locale

object K3Defaults {
    const val COMPANY = "PT. TTRI"
    const val DIVISION = "QM-GP"
    const val DEPARTMENT = "Quality Management"
    const val ADMIN_EMAIL = "nirwaniryansah@gmail.com"

    val WORK_LOCATIONS = listOf(
        "KM2",
        "G9",
        "G8",
        "G7",
        "G6",
        "Q1 GRINDING TRANSFER",
        "KANTOR DIVISI QM-GP",
        "K5-6"
    )
}

enum class HazardCategory(val label: String) {
    FISIK("Fisik"),
    KIMIA("Kimia"),
    BIOLOGI("Biologi"),
    ERGONOMI("Ergonomi"),
    MEKANIK_LISTRIK("Mekanik/Listrik"),
    PSIKOSOSIAL("Psikososial");

    companion object {
        fun fromRaw(raw: String): HazardCategory =
            entries.firstOrNull { it.name == raw } ?: FISIK
    }
}

enum class RiskLevel(val label: String) {
    RENDAH("Rendah"),
    SEDANG("Sedang"),
    TINGGI("Tinggi"),
    KRITIS("Kritis");

    companion object {
        fun fromScore(likelihood: Int, severity: Int): RiskLevel {
            val score = (likelihood.coerceIn(1, 5)) * (severity.coerceIn(1, 5))
            return when {
                score >= 16 -> KRITIS
                score >= 10 -> TINGGI
                score >= 5 -> SEDANG
                else -> RENDAH
            }
        }

        fun fromRaw(raw: String): RiskLevel =
            entries.firstOrNull { it.name == raw } ?: RENDAH
    }
}

enum class HazardStatus(val label: String) {
    TERBUKA("Terbuka"),
    DALAM_PENANGANAN("Ditangani"),
    SELESAI("Selesai");

    companion object {
        fun fromRaw(raw: String): HazardStatus =
            entries.firstOrNull { it.name == raw } ?: TERBUKA
    }
}

enum class WorkShift(val label: String) {
    SHIFT_1("Shift 1 (07.00-15.00)"),
    SHIFT_2("Shift 2 (15.00-23.00)"),
    SHIFT_3("Shift 3 (23.00-07.00)"),
    NON_SHIFT("Non-Shift (08.00-17.00)");

    companion object {
        fun fromRaw(raw: String): WorkShift =
            entries.firstOrNull { it.name == raw } ?: NON_SHIFT
    }
}

enum class HealthStatus(val label: String) {
    FIT_BEKERJA("Fit Bekerja"),
    PERLU_PERHATIAN("Perlu Perhatian"),
    TIDAK_FIT("Tidak Fit"),
    INSIDEN_MEDIS("Insiden Medis");

    companion object {
        fun fromRaw(raw: String): HealthStatus =
            entries.firstOrNull { it.name == raw } ?: FIT_BEKERJA
    }
}

enum class ConditionStatus(val label: String) {
    TERCATAT("Tercatat"),
    DITINDAKLANJUTI("Ditindaklanjuti"),
    SELESAI("Selesai");

    companion object {
        fun fromRaw(raw: String): ConditionStatus =
            entries.firstOrNull { it.name == raw } ?: TERCATAT
    }
}

enum class NotificationSourceType(val label: String) {
    BAHAYA("Sumber Bahaya"),
    KONDISI_KARYAWAN("Kondisi Karyawan"),
    SISTEM_K3("Sistem K3");

    companion object {
        fun fromRaw(raw: String): NotificationSourceType =
            entries.firstOrNull { it.name == raw } ?: SISTEM_K3
    }
}

enum class NotificationSeverity(val label: String) {
    INFO("Info"),
    PERINGATAN("Peringatan"),
    KRITIS("Kritis");

    companion object {
        fun fromRaw(raw: String): NotificationSeverity =
            entries.firstOrNull { it.name == raw } ?: INFO
    }
}

enum class K3DocCategory(val label: String) {
    SOP("SOP"),
    IK("Instruksi Kerja"),
    JSA("JSA / HIRADC"),
    KEBIJAKAN("Kebijakan K3"),
    DARURAT("Tanggap Darurat"),
    APD("Panduan APD");

    companion object {
        fun fromRaw(raw: String): K3DocCategory =
            entries.firstOrNull { it.name == raw } ?: SOP
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val employeeNik: String = "",
    val division: String = K3Defaults.DIVISION,
    val department: String = K3Defaults.DEPARTMENT,
    val company: String = K3Defaults.COMPANY,
    val position: String = "",
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HazardReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val participantUids: List<String> = emptyList(),
    val reporterName: String = "",
    val reporterNik: String = "",
    val division: String = K3Defaults.DIVISION,
    val department: String = K3Defaults.DEPARTMENT,
    val locationZone: String = "",
    val specificSpot: String = "",
    val hazardCategory: String = HazardCategory.FISIK.name,
    val title: String = "",
    val description: String = "",
    val likelihoodScore: Long = 1L,
    val severityScore: Long = 1L,
    val riskScore: Long = 1L,
    val riskLevel: String = RiskLevel.RENDAH.name,
    val controlMeasure: String = "",
    val status: String = HazardStatus.TERBUKA.name,
    val hasPhotoEvidence: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: HazardCategory get() = HazardCategory.fromRaw(hazardCategory)
    val riskLevelEnum: RiskLevel get() = RiskLevel.fromRaw(riskLevel)
    val statusEnum: HazardStatus get() = HazardStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class EmployeeCondition(
    @DocumentId val id: String = "",
    val userId: String = "",
    val participantUids: List<String> = emptyList(),
    val employeeName: String = "",
    val employeeNik: String = "",
    val division: String = K3Defaults.DIVISION,
    val department: String = K3Defaults.DEPARTMENT,
    val locationZone: String = "",
    val shift: String = WorkShift.NON_SHIFT.name,
    val healthStatus: String = HealthStatus.FIT_BEKERJA.name,
    val fatigueLevel: Long = 1L,
    val apdCompliant: Boolean = true,
    val symptoms: String = "",
    val actionTaken: String = "",
    val status: String = ConditionStatus.TERCATAT.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val shiftEnum: WorkShift get() = WorkShift.fromRaw(shift)
    val healthStatusEnum: HealthStatus get() = HealthStatus.fromRaw(healthStatus)
    val statusEnum: ConditionStatus get() = ConditionStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class SafetyNotification(
    @DocumentId val id: String = "",
    val userId: String = "",
    val participantUids: List<String> = emptyList(),
    val sourceType: String = NotificationSourceType.SISTEM_K3.name,
    val sourceId: String = "",
    val severity: String = NotificationSeverity.INFO.name,
    val title: String = "",
    val message: String = "",
    val locationZone: String = "",
    val division: String = K3Defaults.DIVISION,
    val department: String = K3Defaults.DEPARTMENT,
    val readFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val sourceTypeEnum: NotificationSourceType get() = NotificationSourceType.fromRaw(sourceType)
    val severityEnum: NotificationSeverity get() = NotificationSeverity.fromRaw(severity)
}

@Keep
@IgnoreExtraProperties
data class K3Document(
    @DocumentId val id: String = "",
    val docNumber: String = "",
    val title: String = "",
    val category: String = K3DocCategory.SOP.name,
    val version: String = "Rev. 1.0",
    val summary: String = "",
    val content: String = "",
    val effectiveDate: String = "",
    val referenceUrl: String = "",
    val updatedByUid: String = "",
    val updatedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: K3DocCategory get() = K3DocCategory.fromRaw(category)
}

data class AnalyticsSummary(
    val totalHazards: Int = 0,
    val openHazards: Int = 0,
    val inProgressHazards: Int = 0,
    val resolvedHazards: Int = 0,
    val criticalHighHazards: Int = 0,
    val hazardByCategory: Map<HazardCategory, Int> = emptyMap(),
    val hazardByLocation: List<Pair<String, Int>> = emptyList(),
    val riskMatrixCounts: Map<Pair<Int, Int>, Int> = emptyMap(),
    val totalConditions: Int = 0,
    val fitCount: Int = 0,
    val attentionCount: Int = 0,
    val unfitCount: Int = 0,
    val incidentCount: Int = 0,
    val apdCompliancePercent: Int = 100,
    val averageFatigue: Float = 0f,
    val readinessScore: Int = 100
)

fun formatK3Timestamp(timestamp: Timestamp?): String {
    val ts = timestamp ?: return "Baru saja"
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(ts.toDate())
}

fun formatK3ShortDate(timestamp: Timestamp?): String {
    val ts = timestamp ?: return "Baru"
    val formatter = SimpleDateFormat("dd MMM, HH:mm", Locale.forLanguageTag("id-ID"))
    return formatter.format(ts.toDate())
}
